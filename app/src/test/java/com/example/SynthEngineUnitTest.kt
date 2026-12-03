package com.example

import com.example.audio.MasterAudioBus
import com.example.audio.SynthVoice
import com.example.audio.WavExporter
import com.example.model.LoopPresetLibrary
import com.example.model.MidiUtils
import com.example.model.TimbreId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SynthEngineUnitTest {

    @Test
    fun all25TimbresSynthesizeNonSilentFiniteAudio() {
        assertEquals(26, TimbreId.entries.size)
        for (timbre in TimbreId.entries) {
            val voice = SynthVoice(
                timbre = timbre,
                midiNote = if (timbre.isDrumKit) 36 else 60,
                gain = 0.85f,
                gateDurationSec = 0.25
            )
            var peak = 0f
            for (i in 0 until 8000) {
                val s = voice.nextSample()
                assertTrue("Sample NaN for $timbre", !s.isNaN() && !s.isInfinite())
                val a = abs(s)
                if (a > peak) peak = a
            }
            assertTrue("Timbre $timbre produced silence", peak > 0.01f)
        }
    }

    @Test
    fun sustainedNotesRingLongerThanShortNotes() {
        val shortVoice = SynthVoice(TimbreId.STRINGS_ENSEMBLE, 64, 0.85f, gateDurationSec = 0.12)
        val longVoice = SynthVoice(TimbreId.STRINGS_ENSEMBLE, 64, 0.85f, gateDurationSec = 0.85)

        var shortSamples = 0
        while (shortVoice.isActive && shortSamples < 80000) {
            shortVoice.nextSample()
            shortSamples++
        }

        var longSamples = 0
        while (longVoice.isActive && longSamples < 80000) {
            longVoice.nextSample()
            longSamples++
        }

        assertTrue("Long sustain ($longSamples) should exceed short ($shortSamples)", longSamples > shortSamples + 20000)
    }

    @Test
    fun offlineWavExporterGeneratesValidRiffWaveWithAudio() {
        val demoTracks = LoopPresetLibrary.createDemoTracks()
        val (wavBytes, durationSec) = WavExporter.renderSongToWavBytes(
            tracks = demoTracks,
            bpm = 120,
            totalBars = 8
        )
        assertTrue(durationSec > 10f)
        assertTrue(wavBytes.size > 44)
        // Verify RIFF / WAVE header
        assertEquals("RIFF", String(wavBytes, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wavBytes, 8, 4, Charsets.US_ASCII))
        assertEquals("fmt ", String(wavBytes, 12, 4, Charsets.US_ASCII))
        assertEquals("data", String(wavBytes, 36, 4, Charsets.US_ASCII))

        // Verify audio content is non-zero
        var maxSample = 0
        for (i in 44 until minOf(wavBytes.size - 1, 200000) step 2) {
            val lo = wavBytes[i].toInt() and 0xFF
            val hi = wavBytes[i + 1].toInt()
            val pcm = (hi shl 8) or lo
            val a = abs(pcm)
            if (a > maxSample) maxSample = a
        }
        assertTrue("Rendered WAV appears silent", maxSample > 1000)
    }

    @Test
    fun guitarStandardTuningMatchesEADGBE() {
        val openNotes = MidiUtils.STANDARD_GUITAR_STRINGS.map { MidiUtils.midiToName(it.openMidi) }
        assertEquals(listOf("E4", "B3", "G3", "D3", "A2", "E2"), openNotes)
        // 12th fret on low E2 (40) should be E3 (52)
        assertEquals("E3", MidiUtils.midiToName(40 + 12))
    }

    @Test
    fun masterAudioBusMixesMultipleVoicesCleanly() {
        val bus = MasterAudioBus()
        bus.triggerNote(TimbreId.ACOUSTIC_PIANO, 60, 0.8f, 0.3)
        bus.triggerNote(TimbreId.TRUMPET, 64, 0.8f, 0.3)
        bus.triggerNote(TimbreId.ELECTRONIC_808_KIT, 36, 0.9f, 0.2)
        val buf = ShortArray(512 * 2)
        bus.renderStereoFrames(buf, 512)
        assertTrue(buf.any { it.toInt() != 0 })
    }
}
