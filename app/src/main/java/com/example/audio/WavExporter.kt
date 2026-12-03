package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.TrackState
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WavExportResult(
    val fileName: String,
    val displayLocation: String,
    val shareUri: Uri?,
    val durationSeconds: Float,
    val fileSizeBytes: Long
)

/**
 * Offline 44.1 kHz 16-bit Stereo PCM WAV renderer using the exact same MasterAudioBus DSP engine.
 * Zero storage permissions required (uses MediaStore on Android 10+ and app-scoped storage + FileProvider).
 */
object WavExporter {

    fun renderSongToWavBytes(
        tracks: List<TrackState>,
        bpm: Int,
        totalBars: Int
    ): Pair<ByteArray, Float> {
        val safeBpm = bpm.coerceIn(60, 200)
        val lastActiveBar = tracks
            .flatMap { it.bars.entries }
            .filter { !it.value.isEmpty }
            .maxOfOrNull { it.key }
            ?: (totalBars.coerceAtMost(4) - 1)

        val barsToRender = (lastActiveBar + 1).coerceIn(1, totalBars.coerceAtLeast(1))
        val samplesPerStep = (SAMPLE_RATE * 60.0) / safeBpm / 4.0
        val stepDurationSec = samplesPerStep / SAMPLE_RATE
        val totalSteps = barsToRender * 16
        val songFrames = (totalSteps * samplesPerStep).toInt()
        // Add 1.2s tail for natural reverb & sustain decay
        val tailFrames = (SAMPLE_RATE * 1.2).toInt()
        val totalFrames = songFrames + tailFrames

        val bus = MasterAudioBus(maxVoices = 64)
        val anySolo = tracks.any { it.isSolo }

        // Precompute step -> frame trigger map
        val stepFrames = IntArray(totalSteps) { step -> (step * samplesPerStep).toInt() }
        var nextStepToTrigger = 0

        val dataBytesSize = totalFrames * 4 // stereo * 2 bytes/sample
        val out = ByteArrayOutputStream(44 + dataBytesSize)
        writeWavHeader(out, totalFrames)

        val blockFrames = 512
        val pcmBlock = ShortArray(blockFrames * 2)
        val byteBlock = ByteArray(blockFrames * 4)

        var frameCursor = 0
        while (frameCursor < totalFrames) {
            val framesThisBlock = minOf(blockFrames, totalFrames - frameCursor)
            // Trigger any steps falling inside this render window
            while (nextStepToTrigger < totalSteps && stepFrames[nextStepToTrigger] < frameCursor + framesThisBlock) {
                val barIndex = nextStepToTrigger / 16
                val stepInBar = nextStepToTrigger % 16
                tracks.forEachIndexed { idx, track ->
                    val audible = if (anySolo) track.isSolo && !track.isMuted else !track.isMuted
                    if (!audible || track.volume <= 0.01f) return@forEachIndexed
                    val pattern = track.bars[barIndex] ?: return@forEachIndexed
                    val pan = when {
                        track.timbre.isDrumKit || track.timbre.category.name == "BASS" -> 0f
                        tracks.size <= 1 -> 0f
                        else -> (((idx % 4) - 1.5f) / 4.5f)
                    }
                    for (note in pattern.notes) {
                        if (note.clampedStep == stepInBar) {
                            val durSec = note.clampedDuration * stepDurationSec * 0.94
                            val gain = (track.volume * note.velocity).coerceIn(0.05f, 1.0f)
                            bus.triggerNote(track.timbre, note.midiNote, gain, durSec, pan)
                        }
                    }
                }
                nextStepToTrigger++
            }

            bus.renderStereoFrames(pcmBlock, framesThisBlock)
            var bPos = 0
            for (i in 0 until framesThisBlock * 2) {
                val sample = pcmBlock[i].toInt()
                byteBlock[bPos++] = (sample and 0xFF).toByte()
                byteBlock[bPos++] = ((sample shr 8) and 0xFF).toByte()
            }
            out.write(byteBlock, 0, framesThisBlock * 4)
            frameCursor += framesThisBlock
        }

        val durationSec = totalFrames.toFloat() / SAMPLE_RATE.toFloat()
        return out.toByteArray() to durationSec
    }

    fun exportToDevice(
        context: Context,
        tracks: List<TrackState>,
        bpm: Int,
        totalBars: Int
    ): WavExportResult {
        val (wavBytes, durationSec) = renderSongToWavBytes(tracks, bpm, totalBars)
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "MusicDJ_${timestamp}.wav"

        // Always save a shareable copy in app cache for FileProvider sharing
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val cacheFile = File(exportDir, fileName)
        FileOutputStream(cacheFile).use { it.write(wavBytes) }
        val shareUri = try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
        } catch (_: Throwable) {
            null
        }

        val displayLocation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/MusicDJ")
                put(MediaStore.Audio.Media.IS_MUSIC, 1)
            }
            val resolver = context.contentResolver
            val mediaUri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            if (mediaUri != null) {
                resolver.openOutputStream(mediaUri)?.use { it.write(wavBytes) }
                "Music/MusicDJ/$fileName"
            } else {
                cacheFile.absolutePath
            }
        } else {
            val musicDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: exportDir
            musicDir.mkdirs()
            val outFile = File(musicDir, fileName)
            FileOutputStream(outFile).use { it.write(wavBytes) }
            "Music/$fileName"
        }

        return WavExportResult(
            fileName = fileName,
            displayLocation = displayLocation,
            shareUri = shareUri,
            durationSeconds = durationSec,
            fileSizeBytes = wavBytes.size.toLong()
        )
    }

    private fun writeWavHeader(out: ByteArrayOutputStream, totalFrames: Int) {
        val channels = 2
        val bitsPerSample = 16
        val byteRate = SAMPLE_RATE * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = totalFrames * blockAlign
        val chunkSize = 36 + dataSize

        fun writeAscii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(chunkSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16) // PCM fmt chunk size
        writeShortLE(1) // PCM audio format
        writeShortLE(channels)
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(blockAlign)
        writeShortLE(bitsPerSample)
        writeAscii("data")
        writeIntLE(dataSize)
    }
}
