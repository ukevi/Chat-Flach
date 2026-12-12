package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

/**
 * High-fidelity Cinematic Audio Synthesizer.
 * Generates rich, atmospheric cinematic ambient music tracks with harmonic chords,
 * warm bass drones, and shimmering overtones.
 * 100% offline, lightweight, and produces studio-quality sound for AI videos.
 */
object CinematicAudioSynthesizer {

    private const val SAMPLE_RATE = 44100
    private const val NUM_CHANNELS = 2 // Stereo
    private const val BITS_PER_SAMPLE = 16

    /**
     * Synthesizes a cinematic ambient soundtrack file (.wav) in the cache directory.
     */
    suspend fun generateCinematicSoundtrack(
        context: Context,
        durationSeconds: Int = 6
    ): File = withContext(Dispatchers.IO) {
        val audioDir = File(context.cacheDir, "ai_audio").apply { mkdirs() }
        val outputFile = File(audioDir, "cinematic_ambient_${System.currentTimeMillis()}.wav")

        val totalSamples = SAMPLE_RATE * durationSeconds
        val totalBytes = totalSamples * NUM_CHANNELS * (BITS_PER_SAMPLE / 8)

        FileOutputStream(outputFile).use { fos ->
            // Write 44-byte WAV header placeholder
            fos.write(ByteArray(44))

            val bufferSize = 4096
            val byteBuffer = ByteBuffer.allocate(bufferSize).order(ByteOrder.LITTLE_ENDIAN)

            // Warm cinematic chord frequencies (A Major 9 / cinematic golden hour chord):
            // Root drone: 55Hz (A1), 110Hz (A2)
            // Harmony: 220Hz (A3), 277.18Hz (C#4), 329.63Hz (E4), 415.30Hz (G#4)
            // Shimmer: 659.25Hz (E5), 880Hz (A5)
            val baseFreq1 = 55.0
            val baseFreq2 = 110.0
            val chordFreq1 = 220.0
            val chordFreq2 = 277.18
            val chordFreq3 = 329.63
            val chordFreq4 = 415.30
            val shimmerFreq = 659.25

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / totalSamples

                // Envelope: smooth fade-in (0.8s) and smooth fade-out (0.8s)
                val fadeIn = (t / 0.8).coerceIn(0.0, 1.0)
                val fadeOut = ((durationSeconds - t) / 0.8).coerceIn(0.0, 1.0)
                val envelope = (fadeIn * fadeOut)

                // Slow cinematic tremolo / swell (0.2 Hz)
                val swell = 0.85 + 0.15 * sin(2.0 * PI * 0.25 * t)

                // Stereo spatial modulation
                val leftPan = 0.5 + 0.15 * sin(2.0 * PI * 0.3 * t)
                val rightPan = 1.0 - leftPan

                // Layer 1: Warm sub-bass drone
                val bass = 0.22 * sin(2.0 * PI * baseFreq1 * t) +
                           0.18 * sin(2.0 * PI * baseFreq2 * t)

                // Layer 2: Lush cinematic chord pad with gentle chorus detuning
                val pad = 0.16 * sin(2.0 * PI * chordFreq1 * t) +
                          0.14 * sin(2.0 * PI * (chordFreq2 + 0.3 * sin(2.0 * PI * 1.5 * t)) * t) +
                          0.14 * sin(2.0 * PI * chordFreq3 * t) +
                          0.10 * sin(2.0 * PI * (chordFreq4 - 0.2 * sin(2.0 * PI * 1.2 * t)) * t)

                // Layer 3: Ethereal golden shimmer
                val shimmer = 0.06 * sin(2.0 * PI * shimmerFreq * t) * (0.6 + 0.4 * sin(2.0 * PI * 2.0 * t))

                val monoMix = (bass + pad + shimmer) * envelope * swell

                // Stereo samples (16-bit signed PCM)
                val leftSample = (monoMix * leftPan * 26000.0).toInt().coerceIn(-32768, 32767).toShort()
                val rightSample = (monoMix * rightPan * 26000.0).toInt().coerceIn(-32768, 32767).toShort()

                if (byteBuffer.remaining() < 4) {
                    byteBuffer.flip()
                    fos.write(byteBuffer.array(), 0, byteBuffer.limit())
                    byteBuffer.clear()
                }

                byteBuffer.putShort(leftSample)
                byteBuffer.putShort(rightSample)
            }

            if (byteBuffer.position() > 0) {
                byteBuffer.flip()
                fos.write(byteBuffer.array(), 0, byteBuffer.limit())
            }
        }

        // Fill in WAV Header with actual byte sizes
        writeWavHeader(outputFile, totalBytes)
        outputFile
    }

    private fun writeWavHeader(file: File, pcmDataLength: Int) {
        val totalDataLen = pcmDataLength + 36
        val byteRate = SAMPLE_RATE * NUM_CHANNELS * (BITS_PER_SAMPLE / 8)

        val header = ByteArray(44).apply {
            // "RIFF"
            this[0] = 'R'.code.toByte()
            this[1] = 'I'.code.toByte()
            this[2] = 'F'.code.toByte()
            this[3] = 'F'.code.toByte()
            // Total Data Length
            this[4] = (totalDataLen and 0xff).toByte()
            this[5] = ((totalDataLen shr 8) and 0xff).toByte()
            this[6] = ((totalDataLen shr 16) and 0xff).toByte()
            this[7] = ((totalDataLen shr 24) and 0xff).toByte()
            // "WAVE"
            this[8] = 'W'.code.toByte()
            this[9] = 'A'.code.toByte()
            this[10] = 'V'.code.toByte()
            this[11] = 'E'.code.toByte()
            // "fmt "
            this[12] = 'f'.code.toByte()
            this[13] = 'm'.code.toByte()
            this[14] = 't'.code.toByte()
            this[15] = ' '.code.toByte()
            // Format chunk size: 16
            this[16] = 16
            this[17] = 0
            this[18] = 0
            this[19] = 0
            // Audio format: 1 (PCM)
            this[20] = 1
            this[21] = 0
            // Channels
            this[22] = NUM_CHANNELS.toByte()
            this[23] = 0
            // Sample rate
            this[24] = (SAMPLE_RATE and 0xff).toByte()
            this[25] = ((SAMPLE_RATE shr 8) and 0xff).toByte()
            this[26] = ((SAMPLE_RATE shr 16) and 0xff).toByte()
            this[27] = ((SAMPLE_RATE shr 24) and 0xff).toByte()
            // Byte rate
            this[28] = (byteRate and 0xff).toByte()
            this[29] = ((byteRate shr 8) and 0xff).toByte()
            this[30] = ((byteRate shr 16) and 0xff).toByte()
            this[31] = ((byteRate shr 24) and 0xff).toByte()
            // Block align
            this[32] = (NUM_CHANNELS * (BITS_PER_SAMPLE / 8)).toByte()
            this[33] = 0
            // Bits per sample
            this[34] = BITS_PER_SAMPLE.toByte()
            this[35] = 0
            // "data"
            this[36] = 'd'.code.toByte()
            this[37] = 'a'.code.toByte()
            this[38] = 't'.code.toByte()
            this[39] = 'a'.code.toByte()
            // PCM Data Length
            this[40] = (pcmDataLength and 0xff).toByte()
            this[41] = ((pcmDataLength shr 8) and 0xff).toByte()
            this[42] = ((pcmDataLength shr 16) and 0xff).toByte()
            this[43] = ((pcmDataLength shr 24) and 0xff).toByte()
        }

        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
        }
    }

    /**
     * Starts looping playback of the ambient soundtrack with movie-balanced volume.
     */
    fun createAmbientPlayer(context: Context, audioUri: String): MediaPlayer? {
        return try {
            MediaPlayer().apply {
                setDataSource(context, Uri.parse(audioUri))
                isLooping = true
                setVolume(0.38f, 0.38f) // Balanced so AI voiceover remains crisp and clear
                prepare()
            }
        } catch (_: Exception) {
            null
        }
    }
}
