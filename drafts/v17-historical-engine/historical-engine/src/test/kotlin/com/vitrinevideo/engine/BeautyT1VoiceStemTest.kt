package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.BeautyT1CaptureAudioComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** Synthetic-tone engineering fixture only; it is not speech or evidence of human intelligibility. */
class BeautyT1VoiceStemTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun syntheticSceneVoicesStayInTheirWindowsKeepPitchAndAllowMusicOnlyScene() {
        val sampleRate = 48_000
        val fps = 30
        val pcmFiles = mapOf(
            "S1" to syntheticVoice("S1.pcm", 180, sampleRate, 440.0),
            "S2" to syntheticVoice("S2.pcm", 210, sampleRate, 440.0),
            "S4" to syntheticVoice("S4.pcm", 210, sampleRate, 440.0)
        )
        val windows = listOf(
            BeautyT1CaptureAudioComposer.VoiceWindow("S1", 0, 180, 0, 180),
            BeautyT1CaptureAudioComposer.VoiceWindow("S2", 0, 210, 180, 420),
            // S3 deliberately has no recorded audio; its output remains a silent voice stem.
            BeautyT1CaptureAudioComposer.VoiceWindow("S3", 0, 210, 420, 630),
            BeautyT1CaptureAudioComposer.VoiceWindow("S4", 0, 210, 630, 900)
        )
        val wav = tmp.newFile("beauty-voice-stem.wav")
        BeautyT1CaptureAudioComposer.writeVoiceWavFromPcm(wav, fps, 900, windows, pcmFiles, sampleRate)

        val data = wav.readBytes()
        val totalFrames = 900 * sampleRate / fps
        assertEquals(44L + totalFrames.toLong() * 4L, data.size.toLong())
        val samples = ShortArray(totalFrames * 2)
        for (i in samples.indices) {
            samples[i] = (((data[44 + i * 2].toInt() and 0xff) or
                (data[45 + i * 2].toInt() shl 8))).toShort()
        }
        assertTrue("S1 synthetic voice is present", rms(samples, 0, 6 * sampleRate) > 0.03)
        assertTrue("S2 synthetic voice is present after visual-speed timing", rms(samples, 6 * sampleRate, 14 * sampleRate) > 0.03)
        assertEquals("S3 remains clean silence rather than blocking the music-only scene", 0.0,
            rms(samples, 14 * sampleRate, 21 * sampleRate), 0.0)
        assertTrue("S4 synthetic voice is present after visual-speed timing", rms(samples, 21 * sampleRate, 30 * sampleRate) > 0.03)

        val estimatedHz = estimateFrequency(samples, 7 * sampleRate, 8 * sampleRate)
        assertTrue("WSOLA time stretch should preserve synthetic 440 Hz pitch, got $estimatedHz Hz",
            kotlin.math.abs(estimatedHz - 440.0) < 5.0)
    }

    private fun syntheticVoice(name: String, sourceFrames: Int, sampleRate: Int, frequency: Double) =
        tmp.newFile(name).apply {
            val frameCount = sourceFrames * sampleRate / 30
            outputStream().use { out ->
                for (frame in 0 until frameCount) {
                    val t = frame / sampleRate.toDouble()
                    // A modulated harmonic tone exercises speech-like envelopes, not intelligible speech.
                    val envelope = 0.62 + 0.30 * sin(2.0 * PI * 3.2 * t)
                    val value = (sin(2.0 * PI * frequency * t) * envelope * 9_000).toInt().toShort().toInt()
                    repeat(2) {
                        out.write(value and 0xff)
                        out.write((value ushr 8) and 0xff)
                    }
                }
            }
        }

    private fun rms(samples: ShortArray, startFrame: Int, endFrame: Int): Double {
        var sum = 0.0
        var count = 0
        for (frame in startFrame until endFrame) for (channel in 0..1) {
            val value = samples[frame * 2 + channel] / 32768.0
            sum += value * value
            count++
        }
        return sqrt(sum / count)
    }

    private fun estimateFrequency(samples: ShortArray, startFrame: Int, endFrame: Int): Double {
        var crossings = 0
        for (frame in startFrame + 1 until endFrame) {
            if (samples[(frame - 1) * 2] <= 0 && samples[frame * 2] > 0) crossings++
        }
        return crossings.toDouble() * 48_000 / (endFrame - startFrame)
    }
}
