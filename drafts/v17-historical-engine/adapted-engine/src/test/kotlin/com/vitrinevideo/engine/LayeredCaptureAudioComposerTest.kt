package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.LayeredCaptureAudioComposer
import com.vitrinevideo.engine.interpreter.LayeredMontageParser
import com.vitrinevideo.engine.timeline.LayeredTimelineScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import kotlin.math.PI
import kotlin.math.sin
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

    @Test
    fun visualSourceRateNeverChangesVoicePitchOrStemDuration() {
        val source = javaClass.getResourceAsStream("/beauty-t2/official-plan.json")!!
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val original = LayeredTimelineScheduler.schedule(LayeredMontageParser.parse(source))
        for (visualRate in listOf(0.5, 1.5)) {
            val firstLane = original.lanes.first().toMutableList()
            firstLane[0] = firstLane[0].copy(sourceRate = visualRate)
            val alteredSchedule = original.copy(lanes = listOf(firstLane) + original.lanes.drop(1))
            val pcm = sinePcm("voice-$visualRate.pcm", 8 * 48_000, 440.0)
            val output = File(tmp.root, "voice-$visualRate.wav")

            LayeredCaptureAudioComposer.writeVoiceWavFromPcm(output, alteredSchedule, mapOf("S4" to pcm))

            assertEquals(44L + 900L * 1_600L * 4L, output.length())
            assertEquals(440, estimateFrequency(output, firstLane[0].outputStartFrame))
        }
    }

    private fun sinePcm(name: String, frames: Int, frequencyHz: Double): File =
        File(tmp.root, name).apply {
            RandomAccessFile(this, "rw").use { file ->
                repeat(frames) { frame ->
                    val sample = (sin(2.0 * PI * frequencyHz * frame / 48_000.0) * 12_000).toInt()
                    file.write(sample and 0xff)
                    file.write((sample ushr 8) and 0xff)
                    file.write(sample and 0xff)
                    file.write((sample ushr 8) and 0xff)
                }
            }
        }

    private fun estimateFrequency(wav: File, videoFrame: Int): Int {
        val start = 44L + videoFrame * 1_600L * 4L
        val samples = 4_800
        var crossings = 0
        RandomAccessFile(wav, "r").use { file ->
            file.seek(start)
            var previous = readSample(file)
            repeat(samples - 1) {
                val current = readSample(file)
                if (previous <= 0 && current > 0) crossings++
                previous = current
            }
        }
        val frequency = crossings * 48_000.0 / samples
        assertTrue("unexpected voice frequency $frequency Hz", kotlin.math.abs(frequency - 440.0) <= 10.0)
        return frequency.toInt()
    }

    private fun readSample(file: RandomAccessFile): Int {
        val lo = file.read()
        val hi = file.read()
        file.skipBytes(2)
        return ((lo and 0xff) or ((hi and 0xff) shl 8)).toShort().toInt()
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
