package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.example.model.BarPattern
import com.example.model.TimbreId
import com.example.model.TrackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.min

/**
 * Sample-accurate real-time Android AudioTrack polyphonic synthesizer and step sequencer.
 * Zero external audio files, zero network calls, zero AI generation.
 */
class AudioSequencerEngine {

    private data class SongSnapshot(
        val tracks: List<TrackState> = emptyList(),
        val bpm: Int = 120,
        val totalBars: Int = 16,
        val isLooping: Boolean = true
    )

    private data class BarPreviewState(
        val active: Boolean = false,
        val loop: Boolean = true,
        val timbre: TimbreId = TimbreId.ACOUSTIC_PIANO,
        val pattern: BarPattern = BarPattern(),
        val volume: Float = 0.85f
    )

    private val bus = MasterAudioBus(maxVoices = 64)
    private val songRef = AtomicReference(SongSnapshot())
    private val previewRef = AtomicReference(BarPreviewState())

    private val isSongPlayingFlag = AtomicBoolean(false)
    private val isThreadRunning = AtomicBoolean(false)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    /** Continuous playhead position in bars (e.g. 1.5f = middle of bar 2). */
    private val _playheadBarPosition = MutableStateFlow(0f)
    val playheadBarPosition: StateFlow<Float> = _playheadBarPosition.asStateFlow()

    private val _isBarPreviewPlaying = MutableStateFlow(false)
    val isBarPreviewPlaying: StateFlow<Boolean> = _isBarPreviewPlaying.asStateFlow()

    /** Active step 0..15 while bar preview is playing, or -1 when idle. */
    private val _previewStep = MutableStateFlow(-1)
    val previewStep: StateFlow<Int> = _previewStep.asStateFlow()

    // Sequencer sample clock state (accessed on audio thread or under lock)
    @Volatile
    private var songSampleCursor: Double = 0.0
    @Volatile
    private var lastTriggeredSongStep: Int = -1
    @Volatile
    private var previewSampleCursor: Double = 0.0
    @Volatile
    private var lastTriggeredPreviewStep: Int = -1

    private var audioThread: Thread? = null

    fun ensureStarted() {
        if (isThreadRunning.compareAndSet(false, true)) {
            audioThread = Thread(::audioLoop, "MusicDJ-AudioThread").apply {
                priority = Thread.MAX_PRIORITY
                isDaemon = true
                start()
            }
        }
    }

    fun updateSong(
        tracks: List<TrackState>,
        bpm: Int,
        totalBars: Int,
        isLooping: Boolean
    ) {
        val prev = songRef.get()
        songRef.set(SongSnapshot(tracks, bpm.coerceIn(60, 200), totalBars.coerceAtLeast(1), isLooping))
        if (prev.bpm != bpm && prev.bpm > 0) {
            // Preserve current beat/bar phase when BPM changes live
            val prevSamplesPerStep = samplesPerStep(prev.bpm)
            val newSamplesPerStep = samplesPerStep(bpm)
            songSampleCursor = (songSampleCursor / prevSamplesPerStep) * newSamplesPerStep
            previewSampleCursor = (previewSampleCursor / prevSamplesPerStep) * newSamplesPerStep
        }
    }

    fun playSong() {
        ensureStarted()
        stopBarPreview()
        isSongPlayingFlag.set(true)
        _isPlaying.value = true
    }

    fun pauseSong() {
        isSongPlayingFlag.set(false)
        _isPlaying.value = false
    }

    fun stopSong() {
        isSongPlayingFlag.set(false)
        _isPlaying.value = false
        songSampleCursor = 0.0
        lastTriggeredSongStep = -1
        _playheadBarPosition.value = 0f
        bus.clearVoices()
    }

    fun seekToBar(barIndex: Int) {
        val snap = songRef.get()
        val clamped = barIndex.coerceIn(0, snap.totalBars - 1)
        songSampleCursor = clamped * 16.0 * samplesPerStep(snap.bpm)
        lastTriggeredSongStep = clamped * 16 - 1
        _playheadBarPosition.value = clamped.toFloat()
    }

    fun previewNote(
        timbre: TimbreId,
        midiNote: Int,
        durationSteps: Int = 2,
        volume: Float = 0.85f
    ) {
        ensureStarted()
        val stepSec = 60.0 / songRef.get().bpm / 4.0
        val durSec = (durationSteps.coerceIn(1, 16) * stepSec).coerceAtLeast(0.16)
        bus.triggerNote(
            timbre = timbre,
            midiNote = midiNote,
            gain = volume.coerceIn(0.1f, 1.0f),
            gateDurationSec = durSec
        )
    }

    fun startBarPreview(
        timbre: TimbreId,
        pattern: BarPattern,
        volume: Float = 0.85f,
        loop: Boolean = true
    ) {
        ensureStarted()
        pauseSong()
        bus.clearVoices()
        previewSampleCursor = 0.0
        lastTriggeredPreviewStep = -1
        previewRef.set(BarPreviewState(active = true, loop = loop, timbre = timbre, pattern = pattern, volume = volume))
        _isBarPreviewPlaying.value = true
        _previewStep.value = 0
    }

    fun updateBarPreviewPattern(timbre: TimbreId, pattern: BarPattern, volume: Float = 0.85f) {
        val current = previewRef.get()
        if (current.active) {
            previewRef.set(current.copy(timbre = timbre, pattern = pattern, volume = volume))
        }
    }

    fun stopBarPreview() {
        val wasActive = previewRef.get().active
        previewRef.set(BarPreviewState(active = false))
        _isBarPreviewPlaying.value = false
        _previewStep.value = -1
        if (wasActive) {
            bus.clearVoices()
        }
    }

    fun release() {
        isSongPlayingFlag.set(false)
        previewRef.set(BarPreviewState(active = false))
        isThreadRunning.set(false)
        try {
            audioThread?.join(400)
        } catch (_: InterruptedException) {
        }
        audioThread = null
        bus.clearVoices()
    }

    private fun samplesPerStep(bpm: Int): Double = (SAMPLE_RATE * 60.0) / bpm.coerceIn(60, 200) / 4.0

    private fun audioLoop() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        } catch (_: Throwable) {
        }

        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val bufferBytes = (minBufBytes * 2).coerceAtLeast(4096)
        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            isThreadRunning.set(false)
            return
        }

        val blockFrames = 256
        val pcmBuffer = ShortArray(blockFrames * 2)

        try {
            audioTrack.play()
            while (isThreadRunning.get()) {
                val snap = songRef.get()
                val sps = samplesPerStep(snap.bpm)
                val stepDurationSec = sps / SAMPLE_RATE

                // 1) Process Bar Editor Preview if active
                val prevState = previewRef.get()
                if (prevState.active) {
                    val stepIndex = (previewSampleCursor / sps).toInt()
                    if (stepIndex >= 16) {
                        if (prevState.loop) {
                            previewSampleCursor -= 16.0 * sps
                            lastTriggeredPreviewStep = -1
                        } else {
                            previewRef.set(prevState.copy(active = false))
                            _isBarPreviewPlaying.value = false
                            _previewStep.value = -1
                        }
                    } else {
                        if (stepIndex != lastTriggeredPreviewStep) {
                            lastTriggeredPreviewStep = stepIndex
                            _previewStep.value = stepIndex
                            triggerBarStep(prevState.timbre, prevState.pattern, stepIndex, prevState.volume, stepDurationSec, 0f)
                        }
                        previewSampleCursor += blockFrames
                    }
                } else if (isSongPlayingFlag.get()) {
                    // 2) Process Full Song Sequencer
                    val totalSteps = snap.totalBars * 16
                    val currentStep = (songSampleCursor / sps).toInt()
                    if (currentStep >= totalSteps) {
                        if (snap.isLooping) {
                            songSampleCursor = 0.0
                            lastTriggeredSongStep = -1
                            _playheadBarPosition.value = 0f
                        } else {
                            isSongPlayingFlag.set(false)
                            _isPlaying.value = false
                            songSampleCursor = 0.0
                            lastTriggeredSongStep = -1
                            _playheadBarPosition.value = 0f
                        }
                    } else {
                        if (currentStep != lastTriggeredSongStep) {
                            lastTriggeredSongStep = currentStep
                            val barIndex = currentStep / 16
                            val stepInBar = currentStep % 16
                            triggerSongStep(snap.tracks, barIndex, stepInBar, stepDurationSec)
                        }
                        _playheadBarPosition.value = (songSampleCursor / (sps * 16.0)).toFloat()
                            .coerceIn(0f, snap.totalBars.toFloat())
                        songSampleCursor += blockFrames
                    }
                }

                // Render polyphonic synth + master FX
                bus.renderStereoFrames(pcmBuffer, blockFrames)
                audioTrack.write(pcmBuffer, 0, pcmBuffer.size)
            }
        } catch (_: Throwable) {
        } finally {
            try {
                audioTrack.stop()
                audioTrack.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun triggerSongStep(
        tracks: List<TrackState>,
        barIndex: Int,
        stepInBar: Int,
        stepDurationSec: Double
    ) {
        val anySolo = tracks.any { it.isSolo }
        val count = tracks.size.coerceAtLeast(1)
        tracks.forEachIndexed { idx, track ->
            val audible = if (anySolo) track.isSolo && !track.isMuted else !track.isMuted
            if (!audible || track.volume <= 0.01f) return@forEachIndexed
            val pattern = track.bars[barIndex] ?: return@forEachIndexed
            // Gentle stereo width for multi-track clarity (drums & bass stay centered)
            val pan = when {
                track.timbre.isDrumKit || track.timbre.category.name == "BASS" -> 0f
                count <= 1 -> 0f
                else -> (((idx % 4) - 1.5f) / 4.5f)
            }
            triggerBarStep(track.timbre, pattern, stepInBar, track.volume, stepDurationSec, pan)
        }
    }

    private fun triggerBarStep(
        timbre: TimbreId,
        pattern: BarPattern,
        stepInBar: Int,
        trackVolume: Float,
        stepDurationSec: Double,
        pan: Float
    ) {
        val notes = pattern.notes
        for (i in notes.indices) {
            val note = notes[i]
            if (note.clampedStep == stepInBar) {
                // Slight overlap factor (0.94) keeps sustained notes smooth without harsh clicks
                val durSec = note.clampedDuration * stepDurationSec * 0.94
                val gain = (trackVolume * note.velocity).coerceIn(0.05f, 1.0f)
                bus.triggerNote(
                    timbre = timbre,
                    midiNote = note.midiNote,
                    gain = gain,
                    gateDurationSec = durSec,
                    pan = pan
                )
            }
        }
    }
}
