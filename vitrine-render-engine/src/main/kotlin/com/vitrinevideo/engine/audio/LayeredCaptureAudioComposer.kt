package com.vitrinevideo.engine.audio

import com.vitrinevideo.engine.timeline.PreFlightReport
import com.vitrinevideo.engine.timeline.LayeredTimelineSchedule
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.floor
import kotlin.math.min

/** Builds the source-plan-timed CameraX voice stem for the layered T2 composition.
 * Only each shot's first (primary) source layer owns audio. Overlays and hidden lane fillers
 * never contribute audio. Missing/muted capture audio remains digital silence for its interval.
 */
internal object LayeredCaptureAudioComposer {
    fun writeVoiceWav(
        output: File,
        workDir: File,
        schedule: LayeredTimelineSchedule,
        preFlight: PreFlightReport,
        sampleRateHz: Int = 48_000
    ) {
        require(schedule.fps > 0 && sampleRateHz % schedule.fps == 0) {
            "La cadence T2 doit diviser exactement la fréquence audio"
        }
        workDir.mkdirs()
        val primaryLayers = schedule.lanes.firstOrNull().orEmpty().sortedBy { it.outputStartFrame }
        require(primaryLayers.size == 18) {
            "La voie audio primaire doit conserver les 18 segments principaux du plan T2"
        }
        val rawByScene = mutableMapOf<String, File>()
        try {
            for (sceneId in primaryLayers.map { it.sourceSceneId }.distinct()) {
                val capture = preFlight.validatedCaptures[sceneId]
                    ?: throw IllegalArgumentException("Capture $sceneId absente du stem CameraX")
                if (!capture.hasAudio) continue
                val raw = File(workDir, "capture_${sceneId}_voice_48k.pcm")
                PcmTrackDecoder.decodeTo48kStereoPcm(
                    sourceFile = capture.file,
                    destPcmFile = raw,
                    targetSampleRate = sampleRateHz,
                    targetChannels = 2,
                    maxDurationSec = (capture.durationUs / 1_000_000.0 + 1.0).coerceIn(1.0, 35.0)
                )
                VoiceCleaner.cleanStereoPcm16File(raw, sampleRateHz)
                rawByScene[sceneId] = raw
            }

            writeVoiceWavFromPcm(output, schedule, rawByScene, sampleRateHz)
        } finally {
            rawByScene.values.forEach { it.delete() }
        }
    }

    /** Pure PCM compositor exposed internally for source-time and silence regression tests. */
    internal fun writeVoiceWavFromPcm(
        output: File,
        schedule: LayeredTimelineSchedule,
        rawPcmByScene: Map<String, File>,
        sampleRateHz: Int = 48_000
    ) {
        require(schedule.fps > 0 && sampleRateHz % schedule.fps == 0) {
            "La cadence T2 doit diviser exactement la fréquence audio"
        }
        val samplesPerVideoFrame = sampleRateHz / schedule.fps
        val totalAudioFrames = schedule.totalFrames.toLong() * samplesPerVideoFrame
        SilentPcmWav.write(output, totalAudioFrames * 1_000_000L / sampleRateHz, sampleRateHz, 2)
        val primaryLayers = schedule.lanes.firstOrNull().orEmpty().sortedBy { it.outputStartFrame }
        require(primaryLayers.size == 18) {
            "La voie audio primaire doit conserver les 18 segments principaux du plan T2"
        }
        RandomAccessFile(output, "rw").use { wav ->
            for (layer in primaryLayers) {
                val source = rawPcmByScene[layer.sourceSceneId] ?: continue
                require(source.isFile && source.length() % 4L == 0L) {
                    "PCM de capture invalide pour ${layer.sourceSceneId}"
                }
                val sourceFrameCount = source.length() / 4L
                if (sourceFrameCount == 0L) continue
                writeLayer(wav, source, sourceFrameCount, layer, samplesPerVideoFrame, sampleRateHz, schedule.fps)
            }
            wav.fd.sync()
        }
    }

    private fun writeLayer(
        wav: RandomAccessFile,
        source: File,
        sourceFrameCount: Long,
        layer: com.vitrinevideo.engine.timeline.ScheduledVideoLayer,
        samplesPerVideoFrame: Int,
        sampleRateHz: Int,
        fps: Int
    ) {
        val outputFrames = (layer.outputEndFrameExclusive - layer.outputStartFrame) * samplesPerVideoFrame
        if (outputFrames <= 0) return
        val sourceStart = layer.sourceStartFrame.toDouble() * sampleRateHz / fps
        // Voice is an independent stem: visual playback speed belongs only to the
        // image track. Sampling at sourceRate changes speech duration and pitch.
        // Keep a natural 1:1 source-sample clock for every output audio sample.
        val sourceEnd = sourceStart + (outputFrames - 1)
        val firstSourceFrame = floor(sourceStart).toLong().coerceAtLeast(0L)
        val lastSourceFrameExclusive = (floor(sourceEnd).toLong() + 2L).coerceAtMost(sourceFrameCount)
        if (firstSourceFrame >= sourceFrameCount || lastSourceFrameExclusive <= firstSourceFrame) return
        val sourceBytes = ByteArray(((lastSourceFrameExclusive - firstSourceFrame) * 4L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        RandomAccessFile(source, "r").use { input ->
            input.seek(firstSourceFrame * 4L)
            input.readFully(sourceBytes)
        }
        val outputStartSample = layer.outputStartFrame.toLong() * samplesPerVideoFrame
        wav.seek(44L + outputStartSample * 4L)
        val chunk = ByteArray(16 * 1024)
        var chunkBytes = 0
        for (i in 0 until outputFrames) {
            val position = sourceStart + i
            val base = floor(position).toLong()
            val fraction = (position - base).toFloat()
            val local0 = (base - firstSourceFrame).coerceAtLeast(0L)
            val local1 = min(local0 + 1L, lastSourceFrameExclusive - firstSourceFrame - 1L)
            val s0 = (local0 * 4L).toInt()
            val s1 = (local1 * 4L).toInt()
            val l = if (position >= sourceFrameCount) 0 else interpolate(readPcm16(sourceBytes, s0), readPcm16(sourceBytes, s1), fraction)
            val r = if (position >= sourceFrameCount) 0 else interpolate(readPcm16(sourceBytes, s0 + 2), readPcm16(sourceBytes, s1 + 2), fraction)
            chunk[chunkBytes++] = (l and 0xff).toByte()
            chunk[chunkBytes++] = ((l ushr 8) and 0xff).toByte()
            chunk[chunkBytes++] = (r and 0xff).toByte()
            chunk[chunkBytes++] = ((r ushr 8) and 0xff).toByte()
            if (chunkBytes == chunk.size) {
                wav.write(chunk)
                chunkBytes = 0
            }
        }
        if (chunkBytes > 0) wav.write(chunk, 0, chunkBytes)
    }

    private fun readPcm16(data: ByteArray, offset: Int): Int {
        if (offset < 0 || offset + 1 >= data.size) return 0
        return ((data[offset].toInt() and 0xff) or (data[offset + 1].toInt() shl 8)).toShort().toInt()
    }

    private fun interpolate(a: Int, b: Int, fraction: Float): Int =
        (a + (b - a) * fraction).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
}
