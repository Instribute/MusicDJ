package com.example.audio

import com.example.model.DrumPad
import com.example.model.MidiUtils
import com.example.model.TimbreId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

internal const val SAMPLE_RATE = 44100
private const val TWO_PI = 2.0 * PI

/**
 * Polyphonic real-time DSP voice supporting all 25 timbres:
 * additive/subtractive oscillators, FM synthesis, Karplus-Strong plucked strings,
 * resonant SVF filters, overdrive waveshaping, vibrato LFO, and 4 synthesized drum kits.
 */
class SynthVoice(
    val timbre: TimbreId,
    val midiNote: Int,
    val gain: Float,
    gateDurationSec: Double,
    val pan: Float = 0f
) {
    var isActive: Boolean = true
        private set

    private val freq: Double = MidiUtils.midiToFrequency(midiNote)
    private val gateSamples: Int = (gateDurationSec * SAMPLE_RATE).toInt().coerceAtLeast(1800)
    private var sampleIndex: Int = 0
    private var releaseStartEnv: Float = 0f
    private var inRelease: Boolean = false
    private var releaseSamples: Int = 0

    // Oscillators & phases
    private var phase1 = 0.0
    private var phase2 = 0.21
    private var phase3 = 0.67
    private var lfoPhase = 0.0
    private var drumPhase = 0.0
    private var rngState: Int = (midiNote * 7919 + timbre.ordinal * 104729 + 31337) xor 0x5A5A5A5A

    // 2-pole State Variable Filter state
    private var svfLow = 0.0
    private var svfBand = 0.0
    private var hpPrevIn = 0.0
    private var hpPrevOut = 0.0

    // Karplus-Strong plucked string buffer (allocated only for plucked timbres)
    private var ksBuffer: FloatArray? = null
    private var ksIndex = 0
    private var ksPrev = 0f
    private var ksDamping = 0.994f

    // ADSR parameters (in samples)
    private val attackSamples: Int
    private val decaySamples: Int
    private val sustainLevel: Float
    private val releaseTotalSamples: Int

    // Send levels
    val reverbSend: Float
    val delaySend: Float

    private val drumPad: DrumPad = DrumPad.fromMidi(midiNote)

    init {
        when (timbre) {
            TimbreId.ACOUSTIC_PIANO -> {
                attackSamples = ms(4); decaySamples = ms(420); sustainLevel = 0.28f; releaseTotalSamples = ms(260)
                reverbSend = 0.24f; delaySend = 0.05f
            }
            TimbreId.ELECTRIC_PIANO -> {
                attackSamples = ms(6); decaySamples = ms(550); sustainLevel = 0.42f; releaseTotalSamples = ms(320)
                reverbSend = 0.28f; delaySend = 0.16f
            }
            TimbreId.CHURCH_ORGAN -> {
                attackSamples = ms(14); decaySamples = ms(60); sustainLevel = 0.92f; releaseTotalSamples = ms(280)
                reverbSend = 0.52f; delaySend = 0.06f
            }
            TimbreId.SYNTH_PAD -> {
                attackSamples = ms(160); decaySamples = ms(300); sustainLevel = 0.85f; releaseTotalSamples = ms(520)
                reverbSend = 0.55f; delaySend = 0.26f
            }
            TimbreId.BRIGHT_LEAD -> {
                attackSamples = ms(8); decaySamples = ms(140); sustainLevel = 0.78f; releaseTotalSamples = ms(180)
                reverbSend = 0.22f; delaySend = 0.28f
            }
            TimbreId.ACOUSTIC_GUITAR -> {
                attackSamples = ms(2); decaySamples = ms(600); sustainLevel = 0.18f; releaseTotalSamples = ms(240)
                reverbSend = 0.24f; delaySend = 0.08f
                initKarplusStrong(damping = 0.9945f, brightness = 0.72f)
            }
            TimbreId.CLEAN_ELECTRIC_GUITAR -> {
                attackSamples = ms(3); decaySamples = ms(520); sustainLevel = 0.40f; releaseTotalSamples = ms(260)
                reverbSend = 0.28f; delaySend = 0.24f
                initKarplusStrong(damping = 0.9965f, brightness = 0.88f)
            }
            TimbreId.OVERDRIVE_GUITAR -> {
                attackSamples = ms(4); decaySamples = ms(340); sustainLevel = 0.76f; releaseTotalSamples = ms(180)
                reverbSend = 0.18f; delaySend = 0.18f
                initKarplusStrong(damping = 0.9980f, brightness = 0.95f)
            }
            TimbreId.FINGERED_BASS -> {
                attackSamples = ms(8); decaySamples = ms(260); sustainLevel = 0.62f; releaseTotalSamples = ms(140)
                reverbSend = 0.06f; delaySend = 0.0f
            }
            TimbreId.SLAP_BASS -> {
                attackSamples = ms(2); decaySamples = ms(160); sustainLevel = 0.32f; releaseTotalSamples = ms(110)
                reverbSend = 0.08f; delaySend = 0.04f
            }
            TimbreId.SUB_BASS -> {
                attackSamples = ms(10); decaySamples = ms(180); sustainLevel = 0.86f; releaseTotalSamples = ms(160)
                reverbSend = 0.02f; delaySend = 0.0f
            }
            TimbreId.ACID_SYNTH_BASS -> {
                attackSamples = ms(3); decaySamples = ms(200); sustainLevel = 0.50f; releaseTotalSamples = ms(120)
                reverbSend = 0.10f; delaySend = 0.16f
            }
            TimbreId.TRUMPET -> {
                attackSamples = ms(38); decaySamples = ms(140); sustainLevel = 0.84f; releaseTotalSamples = ms(170)
                reverbSend = 0.30f; delaySend = 0.10f
            }
            TimbreId.SAXOPHONE -> {
                attackSamples = ms(42); decaySamples = ms(160); sustainLevel = 0.82f; releaseTotalSamples = ms(190)
                reverbSend = 0.34f; delaySend = 0.12f
            }
            TimbreId.BRASS_SECTION -> {
                attackSamples = ms(48); decaySamples = ms(180); sustainLevel = 0.86f; releaseTotalSamples = ms(240)
                reverbSend = 0.40f; delaySend = 0.10f
            }
            TimbreId.FLUTE -> {
                attackSamples = ms(55); decaySamples = ms(120); sustainLevel = 0.86f; releaseTotalSamples = ms(220)
                reverbSend = 0.42f; delaySend = 0.14f
            }
            TimbreId.STRINGS_ENSEMBLE -> {
                attackSamples = ms(130); decaySamples = ms(220); sustainLevel = 0.88f; releaseTotalSamples = ms(420)
                reverbSend = 0.54f; delaySend = 0.12f
            }
            TimbreId.CELLO -> {
                attackSamples = ms(95); decaySamples = ms(200); sustainLevel = 0.86f; releaseTotalSamples = ms(340)
                reverbSend = 0.42f; delaySend = 0.08f
            }
            TimbreId.PIZZICATO -> {
                attackSamples = ms(2); decaySamples = ms(210); sustainLevel = 0.0f; releaseTotalSamples = ms(140)
                reverbSend = 0.36f; delaySend = 0.08f
                initKarplusStrong(damping = 0.986f, brightness = 0.65f)
            }
            TimbreId.STANDARD_ROCK_KIT,
            TimbreId.ELECTRONIC_808_KIT,
            TimbreId.HIPHOP_KIT,
            TimbreId.PERCUSSION_KIT -> {
                attackSamples = 1; decaySamples = ms(300); sustainLevel = 0f; releaseTotalSamples = ms(60)
                reverbSend = if (drumPad == DrumPad.KICK) 0.04f else 0.22f
                delaySend = if (drumPad == DrumPad.CLAP || drumPad == DrumPad.SNARE) 0.06f else 0.0f
            }
            TimbreId.CHIPTUNE_SQUARE_LEAD -> {
                attackSamples = ms(2); decaySamples = ms(100); sustainLevel = 0.72f; releaseTotalSamples = ms(70)
                reverbSend = 0.08f; delaySend = 0.16f
            }
            TimbreId.NES_TRIANGLE_BASS -> {
                attackSamples = ms(2); decaySamples = ms(80); sustainLevel = 0.85f; releaseTotalSamples = ms(60)
                reverbSend = 0.02f; delaySend = 0.0f
            }
            TimbreId.RETRO_SFX -> {
                attackSamples = ms(1); decaySamples = ms(180); sustainLevel = 0.15f; releaseTotalSamples = ms(80)
                reverbSend = 0.14f; delaySend = 0.22f
            }
        }
    }

    private fun ms(millis: Int): Int = ((millis / 1000.0) * SAMPLE_RATE).toInt().coerceAtLeast(1)

    private fun initKarplusStrong(damping: Float, brightness: Float) {
        val period = (SAMPLE_RATE / freq.coerceIn(45.0, 2400.0)).toInt().coerceIn(16, 1200)
        val buf = FloatArray(period)
        var lp = 0f
        for (i in buf.indices) {
            val white = nextNoise()
            lp = lp + brightness * (white - lp)
            buf[i] = lp * 0.95f
        }
        ksBuffer = buf
        ksDamping = damping
    }

    private fun nextNoise(): Float {
        // Fast Xorshift32 PRNG in [-1, 1]
        var x = rngState
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        rngState = x
        return (x.toFloat() / Int.MAX_VALUE.toFloat())
    }

    fun nextSample(): Float {
        if (!isActive) return 0f

        if (timbre.isDrumKit) {
            val out = renderDrumSample()
            sampleIndex++
            return out * gain
        }

        // Compute ADSR envelope
        val env = computeAdsr()
        if (!isActive) return 0f

        val t = sampleIndex.toDouble() / SAMPLE_RATE
        val raw = when (timbre) {
            TimbreId.ACOUSTIC_PIANO -> renderAcousticPiano(t)
            TimbreId.ELECTRIC_PIANO -> renderElectricPiano(t)
            TimbreId.CHURCH_ORGAN -> renderChurchOrgan()
            TimbreId.SYNTH_PAD -> renderSynthPad(t)
            TimbreId.BRIGHT_LEAD -> renderBrightLead(t)
            TimbreId.ACOUSTIC_GUITAR -> renderKarplusString(overdrive = 0f, bodyMix = 0.30f)
            TimbreId.CLEAN_ELECTRIC_GUITAR -> renderKarplusString(overdrive = 0.15f, bodyMix = 0.15f)
            TimbreId.OVERDRIVE_GUITAR -> renderOverdriveGuitar(t)
            TimbreId.FINGERED_BASS -> renderFingeredBass(t)
            TimbreId.SLAP_BASS -> renderSlapBass(t)
            TimbreId.SUB_BASS -> renderSubBass()
            TimbreId.ACID_SYNTH_BASS -> renderAcidBass(t)
            TimbreId.TRUMPET -> renderTrumpet(t)
            TimbreId.SAXOPHONE -> renderSaxophone(t)
            TimbreId.BRASS_SECTION -> renderBrassSection(t)
            TimbreId.FLUTE -> renderFlute(t)
            TimbreId.STRINGS_ENSEMBLE -> renderStringsEnsemble(t)
            TimbreId.CELLO -> renderCello(t)
            TimbreId.PIZZICATO -> renderKarplusString(overdrive = 0f, bodyMix = 0.45f)
            TimbreId.CHIPTUNE_SQUARE_LEAD -> renderChiptuneSquare(t)
            TimbreId.NES_TRIANGLE_BASS -> renderNesTriangle()
            TimbreId.RETRO_SFX -> renderRetroSfx(t)
            else -> 0f
        }

        sampleIndex++
        return raw * env * gain
    }

    private fun computeAdsr(): Float {
        if (!inRelease && sampleIndex >= gateSamples) {
            inRelease = true
            releaseStartEnv = currentPreReleaseEnv()
            releaseSamples = 0
        }
        return if (!inRelease) {
            currentPreReleaseEnv()
        } else {
            val frac = releaseSamples.toFloat() / releaseTotalSamples.toFloat()
            releaseSamples++
            if (frac >= 1f) {
                isActive = false
                0f
            } else {
                releaseStartEnv * (1f - frac) * (1f - frac)
            }
        }
    }

    private fun currentPreReleaseEnv(): Float {
        return when {
            sampleIndex < attackSamples -> sampleIndex.toFloat() / attackSamples.toFloat()
            sampleIndex < attackSamples + decaySamples -> {
                val d = (sampleIndex - attackSamples).toFloat() / decaySamples.toFloat()
                1f - (1f - sustainLevel) * d
            }
            else -> sustainLevel
        }
    }

    // --- Helper oscillators & filters ---
    private fun advancePhase(p: Double, f: Double): Double {
        var np = p + f / SAMPLE_RATE
        if (np >= 1.0) np -= floor(np)
        return np
    }

    private fun saw(p: Double): Float = (2.0 * p - 1.0).toFloat()

    private fun pulse(p: Double, duty: Double = 0.5): Float = if (p < duty) 1f else -1f

    private fun triangle(p: Double): Float = (1.0 - 4.0 * abs(p - 0.5)).toFloat()

    private fun sine(p: Double): Float = sin(TWO_PI * p).toFloat()

    private fun svfLowpass(input: Double, cutoffHz: Double, q: Double): Float {
        val f = 2.0 * sin(PI * (cutoffHz.coerceIn(60.0, 14000.0) / SAMPLE_RATE))
        val damp = (1.0 / q.coerceIn(0.55, 8.0))
        val high = input - svfLow - damp * svfBand
        svfBand += f * high
        svfLow += f * svfBand
        // Stability clamp
        svfLow = svfLow.coerceIn(-4.0, 4.0)
        svfBand = svfBand.coerceIn(-4.0, 4.0)
        return svfLow.toFloat()
    }

    private fun svfBandpass(input: Double, cutoffHz: Double, q: Double): Float {
        svfLowpass(input, cutoffHz, q)
        return svfBand.toFloat()
    }

    private fun highpass(input: Double, alpha: Double = 0.92): Float {
        val out = alpha * (hpPrevOut + input - hpPrevIn)
        hpPrevIn = input
        hpPrevOut = out
        return out.toFloat()
    }

    // --- 1. KEYS ---
    private fun renderAcousticPiano(t: Double): Float {
        phase1 = advancePhase(phase1, freq)
        val decayH = exp(-t * 5.2)
        val body = sine(phase1) * 0.62 +
            sin(TWO_PI * phase1 * 2.0) * 0.34 * exp(-t * 2.8) +
            sin(TWO_PI * phase1 * 3.0) * 0.18 * decayH +
            sin(TWO_PI * phase1 * 4.0) * 0.09 * decayH +
            saw(phase1) * 0.14 * exp(-t * 9.0)
        val hammer = if (t < 0.012) nextNoise() * 0.22 * exp(-t * 220.0) else 0.0
        val cutoff = 650.0 + 4800.0 * exp(-t * 4.5)
        return svfLowpass(body + hammer, cutoff, 0.85) * 0.85f
    }

    private fun renderElectricPiano(t: Double): Float {
        phase1 = advancePhase(phase1, freq)
        lfoPhase = advancePhase(lfoPhase, 4.5)
        val tineIdx = 1.6 * exp(-t * 14.0)
        val warmIdx = 0.45 * exp(-t * 2.5)
        val mod = tineIdx * sin(TWO_PI * phase1 * 14.0) + warmIdx * sin(TWO_PI * phase1 * 2.0)
        val carrier = sin(TWO_PI * phase1 + mod)
        val tremolo = 0.88 + 0.12 * sin(TWO_PI * lfoPhase)
        return (carrier * tremolo * 0.82).toFloat()
    }

    private fun renderChurchOrgan(): Float {
        phase1 = advancePhase(phase1, freq)
        val sig = sin(TWO_PI * phase1 * 0.5) * 0.32 +
            sin(TWO_PI * phase1) * 0.42 +
            sin(TWO_PI * phase1 * 2.0) * 0.28 +
            sin(TWO_PI * phase1 * 3.0) * 0.16 +
            sin(TWO_PI * phase1 * 4.0) * 0.12 +
            sin(TWO_PI * phase1 * 6.0) * 0.07
        return svfLowpass(sig, 4200.0, 0.75) * 0.72f
    }

    private fun renderSynthPad(t: Double): Float {
        phase1 = advancePhase(phase1, freq * 0.994)
        phase2 = advancePhase(phase2, freq * 1.006)
        phase3 = advancePhase(phase3, freq * 0.5)
        lfoPhase = advancePhase(lfoPhase, 0.45)
        val raw = (saw(phase1) + saw(phase2) + triangle(phase3) * 0.7) * 0.34
        val cutoff = 850.0 + 1100.0 * (0.5 + 0.5 * sin(TWO_PI * lfoPhase)) * min(1.0, t * 2.5 + 0.25)
        return svfLowpass(raw, cutoff, 1.35) * 0.85f
    }

    private fun renderBrightLead(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 5.8)
        val vib = 1.0 + 0.005 * sin(TWO_PI * lfoPhase) * min(1.0, t * 4.0)
        phase1 = advancePhase(phase1, freq * vib * 0.996)
        phase2 = advancePhase(phase2, freq * vib * 1.004)
        val raw = saw(phase1) * 0.55 + pulse(phase2, 0.35) * 0.45
        val cutoff = 1800.0 + 4600.0 * exp(-t * 6.0)
        return svfLowpass(raw, cutoff, 1.8) * 0.72f
    }

    // --- 2. GUITARS ---
    private fun renderKarplusString(overdrive: Float, bodyMix: Float): Float {
        val buf = ksBuffer ?: return 0f
        val cur = buf[ksIndex]
        val filtered = 0.5f * (cur + ksPrev) * ksDamping
        ksPrev = cur
        buf[ksIndex] = filtered
        ksIndex = (ksIndex + 1) % buf.size

        phase1 = advancePhase(phase1, freq)
        val body = sine(phase1) * bodyMix * exp(-sampleIndex.toDouble() / (SAMPLE_RATE * 0.35)).toFloat()
        val combined = cur * 0.95f + body
        return if (overdrive > 0f) {
            tanh((combined * (1f + overdrive * 4f)).toDouble()).toFloat() * 0.85f
        } else {
            combined * 1.05f
        }
    }

    private fun renderOverdriveGuitar(t: Double): Float {
        val pluck = renderKarplusString(overdrive = 0f, bodyMix = 0.08f)
        phase1 = advancePhase(phase1, freq)
        phase2 = advancePhase(phase2, freq * 1.003)
        // Blended sustain harmonic + plucked transient into heavy tube overdrive + cab sim
        val sustainOsc = (saw(phase1) * 0.45 + pulse(phase2, 0.42) * 0.35) * 0.55
        val preAmp = (pluck * 2.2 + sustainOsc) * (1.8 + 0.8 * exp(-t * 5.0))
        val driven = tanh(preAmp * 2.8) * 0.85 + tanh((preAmp + 0.18) * 2.2) * 0.15
        return svfLowpass(driven, 2700.0, 1.35) * 0.78f
    }

    // --- 3. BASS ---
    private fun renderFingeredBass(t: Double): Float {
        phase1 = advancePhase(phase1, freq)
        val raw = triangle(phase1) * 0.72 + saw(phase1) * 0.28 + sin(TWO_PI * phase1 * 2.0) * 0.18
        val cutoff = 380.0 + 950.0 * exp(-t * 7.5)
        return svfLowpass(raw, cutoff, 1.1) * 1.05f
    }

    private fun renderSlapBass(t: Double): Float {
        phase1 = advancePhase(phase1, freq)
        val fmPop = 2.8 * exp(-t * 26.0) * sin(TWO_PI * phase1 * 3.0)
        val raw = sin(TWO_PI * phase1 + fmPop) * 0.75 + saw(phase1) * 0.45 * exp(-t * 10.0)
        val cutoff = 420.0 + 3400.0 * exp(-t * 15.0)
        return svfLowpass(raw, cutoff, 2.2) * 0.95f
    }

    private fun renderSubBass(): Float {
        phase1 = advancePhase(phase1, freq)
        val raw = sin(TWO_PI * phase1) * 0.92 + sin(TWO_PI * phase1 * 2.0) * 0.14
        return tanh(raw * 1.15).toFloat() * 0.95f
    }

    private fun renderAcidBass(t: Double): Float {
        phase1 = advancePhase(phase1, freq)
        val raw = saw(phase1) * 0.7 + pulse(phase1, 0.5) * 0.3
        val cutoff = 240.0 + 3600.0 * exp(-t * 10.5)
        val filtered = svfLowpass(raw, cutoff, 4.6)
        return tanh(filtered * 1.65).toFloat() * 0.85f
    }

    // --- 4. BRASS & STRINGS ---
    private fun renderTrumpet(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 5.4)
        val vib = 1.0 + 0.008 * sin(TWO_PI * lfoPhase) * min(1.0, (t - 0.08).coerceAtLeast(0.0) * 5.0)
        phase1 = advancePhase(phase1, freq * vib)
        val raw = saw(phase1) * 0.82 + pulse(phase1, 0.30) * 0.25
        val bloom = 1.0 - exp(-t * 18.0)
        val cutoff = 700.0 + 3100.0 * bloom
        return svfLowpass(raw, cutoff, 1.9) * 0.78f
    }

    private fun renderSaxophone(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 5.1)
        val vib = 1.0 + 0.009 * sin(TWO_PI * lfoPhase) * min(1.0, (t - 0.06).coerceAtLeast(0.0) * 4.0)
        phase1 = advancePhase(phase1, freq * vib)
        // Reed-like odd harmonics + soft breath
        val reed = pulse(phase1, 0.38) * 0.55 + saw(phase1) * 0.35 + sin(TWO_PI * phase1) * 0.25
        val breath = nextNoise() * 0.08 * exp(-t * 12.0)
        val cutoff = 900.0 + 1800.0 * (1.0 - exp(-t * 14.0))
        return svfLowpass(reed + breath, cutoff, 2.1) * 0.76f
    }

    private fun renderBrassSection(t: Double): Float {
        phase1 = advancePhase(phase1, freq * 0.994)
        phase2 = advancePhase(phase2, freq * 1.0)
        phase3 = advancePhase(phase3, freq * 1.007)
        val raw = (saw(phase1) + saw(phase2) + saw(phase3)) * 0.36
        val cutoff = 620.0 + 2900.0 * (1.0 - exp(-t * 12.0))
        return svfLowpass(raw, cutoff, 1.45) * 0.82f
    }

    private fun renderFlute(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 5.2)
        val vib = 1.0 + 0.007 * sin(TWO_PI * lfoPhase) * min(1.0, t * 3.5)
        phase1 = advancePhase(phase1, freq * vib)
        val tone = sin(TWO_PI * phase1) * 0.82 + sin(TWO_PI * phase1 * 2.0) * 0.16 + triangle(phase1) * 0.10
        val chiff = svfBandpass(nextNoise().toDouble(), freq * 2.2, 2.5) * 0.18 * (0.25 + 0.75 * exp(-t * 18.0))
        return (tone + chiff).toFloat() * 0.85f
    }

    private fun renderStringsEnsemble(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 4.8)
        val vib = 1.0 + 0.004 * sin(TWO_PI * lfoPhase) * min(1.0, t * 2.5)
        phase1 = advancePhase(phase1, freq * vib * 0.993)
        phase2 = advancePhase(phase2, freq * vib * 1.007)
        phase3 = advancePhase(phase3, freq * vib * 1.001)
        val raw = (saw(phase1) + saw(phase2) + saw(phase3)) * 0.34
        return svfLowpass(raw, 2300.0, 0.95) * 0.80f
    }

    private fun renderCello(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 4.6)
        val vib = 1.0 + 0.007 * sin(TWO_PI * lfoPhase) * min(1.0, (t - 0.1).coerceAtLeast(0.0) * 3.5)
        phase1 = advancePhase(phase1, freq * vib)
        phase2 = advancePhase(phase2, freq * vib * 0.998)
        val raw = saw(phase1) * 0.62 + saw(phase2) * 0.38
        return svfLowpass(raw, 1350.0, 1.35) * 0.90f
    }

    // --- 6. RETRO / CHIPTUNE ---
    private fun renderChiptuneSquare(t: Double): Float {
        lfoPhase = advancePhase(lfoPhase, 7.0)
        val vib = 1.0 + 0.005 * sin(TWO_PI * lfoPhase) * min(1.0, t * 6.0)
        phase1 = advancePhase(phase1, freq * vib)
        return pulse(phase1, 0.25) * 0.52f
    }

    private fun renderNesTriangle(): Float {
        phase1 = advancePhase(phase1, freq)
        val tri = triangle(phase1)
        // Authentic 4-bit quantized NES triangle steps (16 levels)
        return (floor(tri * 7.5f) / 7.5f) * 0.88f
    }

    private fun renderRetroSfx(t: Double): Float {
        // Arcade pitch-sweep / laser / coin character scaled by MIDI pitch
        val sweep = if (midiNote % 2 == 0) {
            freq * (1.0 + 1.4 * exp(-t * 28.0))
        } else {
            // Classic 2-tone coin jump
            if (t < 0.06) freq else freq * 1.498
        }
        phase1 = advancePhase(phase1, sweep)
        val sq = pulse(phase1, 0.5) * 0.55
        val grit = nextNoise() * 0.18 * exp(-t * 35.0)
        return (sq + grit).toFloat() * 0.72f
    }

    // --- 5. DRUMS (4 kits x 7 pads) ---
    private fun renderDrumSample(): Float {
        val t = sampleIndex.toDouble() / SAMPLE_RATE
        val kit = timbre

        return when (drumPad) {
            DrumPad.KICK -> {
                val (startHz, endHz, decayRate, durSec) = when (kit) {
                    TimbreId.ELECTRONIC_808_KIT -> Quad(135.0, 42.0, 4.2, 0.52)
                    TimbreId.HIPHOP_KIT -> Quad(155.0, 46.0, 6.2, 0.36)
                    TimbreId.PERCUSSION_KIT -> Quad(185.0, 105.0, 9.5, 0.24) // Low Conga
                    else -> Quad(165.0, 50.0, 8.2, 0.28) // Rock Kick
                }
                if (t > durSec) { isActive = false; return 0f }
                val instFreq = endHz + (startHz - endHz) * exp(-t * 34.0)
                drumPhase = advancePhase(drumPhase, instFreq)
                val body = sin(TWO_PI * drumPhase) * exp(-t * decayRate)
                val click = nextNoise() * 0.32 * exp(-t * 140.0)
                tanh((body * 1.45 + click)).toFloat() * 0.95f
            }

            DrumPad.SNARE -> {
                val (toneHz, noiseDecay, toneDecay, durSec) = when (kit) {
                    TimbreId.ELECTRONIC_808_KIT -> Quad(205.0, 14.0, 22.0, 0.24)
                    TimbreId.HIPHOP_KIT -> Quad(180.0, 18.0, 26.0, 0.20)
                    TimbreId.PERCUSSION_KIT -> Quad(340.0, 24.0, 14.0, 0.18) // High Bongo Slap
                    else -> Quad(195.0, 13.0, 19.0, 0.26)
                }
                if (t > durSec) { isActive = false; return 0f }
                drumPhase = advancePhase(drumPhase, toneHz * (1.0 + 0.4 * exp(-t * 50.0)))
                val body = sin(TWO_PI * drumPhase) * exp(-t * toneDecay) * 0.65
                val snareNoise = highpass(nextNoise().toDouble(), 0.86) * exp(-t * noiseDecay) *
                    (if (kit == TimbreId.PERCUSSION_KIT) 0.25 else 0.78)
                tanh((body + snareNoise) * 1.25).toFloat() * 0.88f
            }

            DrumPad.HIHAT_CLOSED -> {
                val durSec = if (kit == TimbreId.PERCUSSION_KIT) 0.085 else 0.065
                if (t > durSec) { isActive = false; return 0f }
                val decay = if (kit == TimbreId.ELECTRONIC_808_KIT) 55.0 else 65.0
                val metallic = metallicNoise(kit == TimbreId.PERCUSSION_KIT)
                (metallic * exp(-t * decay)).toFloat() * 0.68f
            }

            DrumPad.HIHAT_OPEN -> {
                val durSec = 0.32
                if (t > durSec) { isActive = false; return 0f }
                val metallic = metallicNoise(kit == TimbreId.PERCUSSION_KIT)
                (metallic * exp(-t * 10.5)).toFloat() * 0.65f
            }

            DrumPad.CLAP -> {
                val durSec = 0.24
                if (t > durSec) { isActive = false; return 0f }
                if (kit == TimbreId.PERCUSSION_KIT) {
                    // Claves / Rimshot
                    drumPhase = advancePhase(drumPhase, 1480.0)
                    val s = sin(TWO_PI * drumPhase) * exp(-t * 42.0)
                    return s.toFloat() * 0.85f
                }
                // Classic 3-burst staggered hand clap + reverb tail
                val burst = when {
                    t < 0.012 -> exp(-t * 200.0)
                    t < 0.024 -> exp(-(t - 0.012) * 200.0)
                    t < 0.036 -> exp(-(t - 0.024) * 180.0)
                    else -> exp(-(t - 0.036) * 16.0) * 0.85
                }
                val bp = svfBandpass(nextNoise().toDouble(), 1350.0, 1.8)
                (bp * burst * 1.35).toFloat().coerceIn(-1f, 1f) * 0.85f
            }

            DrumPad.TOM -> {
                val (startHz, endHz, decayRate) = when (kit) {
                    TimbreId.ELECTRONIC_808_KIT -> Triple(240.0, 105.0, 9.5)
                    TimbreId.HIPHOP_KIT -> Triple(190.0, 82.0, 10.0)
                    TimbreId.PERCUSSION_KIT -> Triple(560.0, 480.0, 14.0) // Cowbell / Timbale
                    else -> Triple(210.0, 95.0, 9.0)
                }
                if (t > 0.30) { isActive = false; return 0f }
                val f = endHz + (startHz - endHz) * exp(-t * 20.0)
                drumPhase = advancePhase(drumPhase, f)
                val sig = if (kit == TimbreId.PERCUSSION_KIT) {
                    (pulse(drumPhase, 0.5) * 0.45 + sin(TWO_PI * drumPhase * 1.48) * 0.45) * exp(-t * decayRate)
                } else {
                    sin(TWO_PI * drumPhase) * exp(-t * decayRate)
                }
                return tanh(sig * 1.2).toFloat() * 0.85f
            }

            DrumPad.CRASH -> {
                if (t > 0.72) { isActive = false; return 0f }
                val metallic = metallicNoise(false)
                val env = exp(-t * 4.4)
                (metallic * env).toFloat() * 0.72f
            }
        }
    }

    private fun metallicNoise(shakerStyle: Boolean): Double {
        if (shakerStyle) {
            return svfBandpass(nextNoise().toDouble(), 6200.0, 1.4).toDouble()
        }
        phase1 = advancePhase(phase1, 3140.0)
        phase2 = advancePhase(phase2, 4670.0)
        phase3 = advancePhase(phase3, 6230.0)
        val ring = pulse(phase1, 0.5) * 0.35 + pulse(phase2, 0.5) * 0.35 + pulse(phase3, 0.5) * 0.30
        val mixed = ring * 0.52 + nextNoise() * 0.48
        return highpass(mixed, 0.90).toDouble()
    }

    private data class Quad(val a: Double, val b: Double, val c: Double, val d: Double)
}
