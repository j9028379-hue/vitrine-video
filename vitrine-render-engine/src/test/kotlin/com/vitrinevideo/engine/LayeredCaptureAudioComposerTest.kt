package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.LayeredCaptureAudioComposer
import com.vitrinevideo.engine.interpreter.LayeredMontageParser
import com.vitrinevideo.engine.timeline.LayeredTimelineScheduler
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.RandomAccessFile

class LayeredCaptureAudioComposerTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun cameraVoiceFollowsPrimaryLayerSourceCutsAndMutedCaptureIntervalsStaySilent() {
        val source = javaClass.getResourceAsStream("/beauty-t2/official-plan.json")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val schedule = LayeredTimelineScheduler.schedule(LayeredMontageParser.parse(source))
        val s1 = constantPcm("s1.pcm", 6 * 48_000, 1_000)
        // No S2 PCM models a muted take. S3 is audible only when it is the primary layer.
        val s3 = constantPcm("s3.pcm", 7 * 48_000, 3_000)
        val output = File(tmp.root, "voice.wav")

        LayeredCaptureAudioComposer.writeVoiceWavFromPcm(output, schedule, mapOf("S1" to s1, "S3" to s3))

        assertEquals(44L + 900L * 1_600L * 4L, output.length())
        assertEquals(1_000, sampleAt(output, 70)) // S1 primary source
        assertEquals(0, sampleAt(output, 147)) // muted S2 primary source
        assertEquals(0, sampleAt(output, 280)) // S3 is an overlay at this frame, not an audio owner
        assertEquals(3_000, sampleAt(output, 350)) // S3 becomes the primary source at frame 347
    }

    private fun constantPcm(name: String, frames: Int, sample: Int): File =
        File(tmp.root, name).apply {
            RandomAccessFile(this, "rw").use { file ->
                repeat(frames) {
                    file.write(sample and 0xff)
                    file.write((sample ushr 8) and 0xff)
                    file.write(sample and 0xff)
                    file.write((sample ushr 8) and 0xff)
                }
            }
        }

    private fun sampleAt(wav: File, videoFrame: Int): Int {
        RandomAccessFile(wav, "r").use { file ->
            file.seek(44L + videoFrame * 1_600L * 4L)
            val lo = file.read()
            val hi = file.read()
            return ((lo and 0xff) or ((hi and 0xff) shl 8)).toShort().toInt()
        }
    }
}
