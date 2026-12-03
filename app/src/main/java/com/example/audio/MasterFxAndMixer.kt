package com.example.audio

import com.example.model.TimbreId
import kotlin.math.tanh

/**
 * Shared stereo polyphonic mixer + Master Delay + Schroeder Reverb + Soft Limiter.
 * Used identically by both the real-time AudioTrack thread and the offline WAV exporter.
 */
class MasterAudioBus(private val maxVoices: Int = 64) {

    private val voices = ArrayList<SynthVoice>(maxVoices)

    // Stereo ping-pong delay (approx 240ms L / 320ms R)
    private val delayBufL = FloatArray(10584)
    private val delayBufR = FloatArray(14112)
    private var delayPosL = 0
    private var delayPosR = 0

    // Lightweight 4-comb + 2-allpass stereo Schroeder Reverb
    private val combL1 = CombFilter(1557, 0.76f)
    private val combL2 = CombFilter(1617, 0.75f)
    private val combR1 = CombFilter(1491, 0.76f)
    private val combR2 = CombFilter(1422, 0.75f)
    private val allpassL = AllpassFilter(225, 0.5f)
    private val allpassR = AllpassFilter(341, 0.5f)

    @Synchronized
    fun triggerNote(
        timbre: TimbreId,
        midiNote: Int,
        gain: Float,
        gateDurationSec: Double,
        pan: Float = 0f
    ) {
        if (voices.size >= maxVoices) {
            voices.removeAt(0)
        }
        voices.add(
            SynthVoice(
                timbre = timbre,
                midiNote = midiNote,
                gain = gain,
                gateDurationSec = gateDurationSec,
                pan = pan.coerceIn(-0.8f, 0.8f)
            )
        )
    }

    @Synchronized
    fun clearVoices() {
        voices.clear()
    }

    @Synchronized
    fun renderStereoFrames(outInterleavedPcm: ShortArray, frameCount: Int) {
        for (i in 0 until frameCount) {
            var dryL = 0f
            var dryR = 0f
            var revSend = 0f
            var delSendL = 0f
            var delSendR = 0f

            var vIdx = voices.size - 1
            while (vIdx >= 0) {
                val voice = voices[vIdx]
                val s = voice.nextSample()
                if (!voice.isActive) {
                    voices.removeAt(vIdx)
                } else {
                    val panL = (1f - voice.pan) * 0.5f + 0.25f
                    val panR = (1f + voice.pan) * 0.5f + 0.25f
                    dryL += s * panL
                    dryR += s * panR
                    revSend += s * voice.reverbSend
                    delSendL += s * voice.delaySend
                    delSendR += s * voice.delaySend * 0.85f
                }
                vIdx--
            }

            // Ping-pong delay
            val dOutL = delayBufL[delayPosL]
            val dOutR = delayBufR[delayPosR]
            delayBufL[delayPosL] = (delSendL + dOutR * 0.34f).coerceIn(-2f, 2f)
            delayBufR[delayPosR] = (delSendR + dOutL * 0.34f).coerceIn(-2f, 2f)
            delayPosL = (delayPosL + 1) % delayBufL.size
            delayPosR = (delayPosR + 1) % delayBufR.size

            // Schroeder Reverb
            val revIn = revSend * 0.28f
            val rL = allpassL.process(combL1.process(revIn) + combL2.process(revIn))
            val rR = allpassR.process(combR1.process(revIn) + combR2.process(revIn))

            // Mix + warm soft limiter
            val mixL = tanh(((dryL + dOutL * 0.36f + rL * 0.38f) * 0.65).toDouble())
            val mixR = tanh(((dryR + dOutR * 0.36f + rR * 0.38f) * 0.65).toDouble())

            outInterleavedPcm[i * 2] = (mixL * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
            outInterleavedPcm[i * 2 + 1] = (mixR * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
        }
    }

    private class CombFilter(size: Int, private val feedback: Float) {
        private val buf = FloatArray(size)
        private var pos = 0
        private var damp = 0f

        fun process(input: Float): Float {
            val out = buf[pos]
            damp = out * 0.72f + damp * 0.28f
            buf[pos] = (input + damp * feedback).coerceIn(-2f, 2f)
            pos = (pos + 1) % buf.size
            return out
        }
    }

    private class AllpassFilter(size: Int, private val feedback: Float) {
        private val buf = FloatArray(size)
        private var pos = 0

        fun process(input: Float): Float {
            val delayed = buf[pos]
            val out = -input + delayed
            buf[pos] = (input + delayed * feedback).coerceIn(-2f, 2f)
            pos = (pos + 1) % buf.size
            return out
        }
    }
}
