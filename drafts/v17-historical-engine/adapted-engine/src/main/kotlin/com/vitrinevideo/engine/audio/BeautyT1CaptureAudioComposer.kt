package com.vitrinevideo.engine.audio

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.timeline.PreFlightReport
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.roundToInt

/** Beauté T1-only CameraX voice stem. Visual speed is time-stretched without pitch-shifting. */
internal object BeautyT1CaptureAudioComposer {
    private const val CHANNELS = 2
    private const val FRAME_MS = 20
    private const val SEARCH_MS = 5
    private const val CORRELATION_STRIDE = 8

    internal data class VoiceWindow(
        val sceneId: String,
        val sourceInFrame: Int,
        val sourceOutFrameExclusive: Int,
        val outputStartFrame: Int,
        val outputEndFrameExclusive: Int
    )

    fun writeVoiceWav(
        output: File,
        workDir: File,
        plan: RenderPlan,
        preFlight: PreFlightReport,
        sampleRateHz: Int = 48_000
    ) {
        require(plan.fps > 0 && sampleRateHz % plan.fps == 0 && sampleRateHz == 48_000) {
            "Le raccord voix Beauté T1 exige une cadence compatible et du PCM 48 kHz"
        }
        val shots = plan.scenes.flatMap { scene ->
            if (scene.shots.isNotEmpty()) scene.shots else listOf(
                CutSegmentSpec(
                    shotId = "${scene.id}_P1", sceneId = scene.id,
                    sourceInFrame = 0, sourceOutFrame = scene.endFrameExcluded - scene.startFrame,
                    outStartFrame = scene.startFrame, outEndFrameExcluded = scene.endFrameExcluded
                )
            )
        }.sortedBy { it.outStartFrame }
        require(shots.isNotEmpty() && shots.all { it.playbackSpeed > 0.0 && it.playbackSpeed.isFinite() }) {
            "Prises ou vitesses source invalides pour le raccord voix Beauté T1"
        }
        for ((left, right) in shots.zipWithNext()) {
            require(left.outEndFrameExcluded <= right.outStartFrame) {
                "Fenêtres voix qui se chevauchent: ${left.shotId}/${right.shotId}"
            }
        }
        workDir.mkdirs()
        val samplesPerVideoFrame = sampleRateHz / plan.fps
        val rawByScene = mutableMapOf<String, File>()
        try {
            for (sceneId in shots.map { it.sceneId }.distinct()) {
                val capture = preFlight.validatedCaptures[sceneId]
                    ?: throw IllegalArgumentException("Capture $sceneId absente du stem Beauté T1")
                if (!capture.hasAudio) continue
                val raw = File(workDir, "beauty_t1_${sceneId}_voice_48k.pcm")
                PcmTrackDecoder.decodeTo48kStereoPcm(
                    sourceFile = capture.file, destPcmFile = raw,
                    targetSampleRate = sampleRateHz, targetChannels = CHANNELS,
                    maxDurationSec = (capture.durationUs / 1_000_000.0 + 1.0).coerceIn(1.0, 35.0)
                )
                VoiceCleaner.cleanStereoPcm16File(raw, sampleRateHz)
                rawByScene[sceneId] = raw
            }
            val windows = shots.map { shot ->
                VoiceWindow(shot.sceneId, shot.sourceInFrame, shot.sourceOutFrame,
                    shot.outStartFrame, shot.outEndFrameExcluded)
            }
            writeVoiceWavFromPcm(output, plan.fps, plan.totalFrames, joinContinuous(windows), rawByScene, sampleRateHz)
        } finally {
            rawByScene.values.forEach { it.delete() }
        }
    }

    /** A picture cut inside one continuous take must not cut the voice: such windows become one. */
    internal fun joinContinuous(windows: List<VoiceWindow>): List<VoiceWindow> =
        windows.fold(mutableListOf<VoiceWindow>()) { joined, next ->
            val last = joined.lastOrNull()
            // Source frames are whole numbers, so a slowed take can differ by one at a cut.
            if (last != null && last.sceneId == next.sceneId &&
                last.outputEndFrameExclusive == next.outputStartFrame &&
                kotlin.math.abs(last.sourceOutFrameExclusive - next.sourceInFrame) <= 1
            ) {
                joined[joined.size - 1] = last.copy(
                    sourceOutFrameExclusive = next.sourceOutFrameExclusive,
                    outputEndFrameExclusive = next.outputEndFrameExclusive
                )
            } else joined += next
            joined
        }

    /** Pure PCM entry point for deterministic placement/silence/pitch regression tests. */
    internal fun writeVoiceWavFromPcm(
        output: File,
        fps: Int,
        totalFrames: Int,
        windows: List<VoiceWindow>,
        rawPcmByScene: Map<String, File>,
        sampleRateHz: Int = 48_000
    ) {
        require(fps > 0 && sampleRateHz % fps == 0 && sampleRateHz == 48_000 && totalFrames > 0)
        val samplesPerFrame = sampleRateHz / fps
        val sorted = windows.sortedBy { it.outputStartFrame }
        for (window in sorted) {
            require(window.sourceInFrame >= 0 && window.sourceOutFrameExclusive > window.sourceInFrame &&
                window.outputStartFrame >= 0 && window.outputEndFrameExclusive > window.outputStartFrame &&
                window.outputEndFrameExclusive <= totalFrames) { "Fenêtre voix invalide: $window" }
        }
        for ((left, right) in sorted.zipWithNext()) {
            require(left.outputEndFrameExclusive <= right.outputStartFrame) {
                "Fenêtres voix qui se chevauchent: $left / $right"
            }
        }
        SilentPcmWav.write(output, totalFrames.toLong() * 1_000_000L / fps, sampleRateHz, CHANNELS)
        RandomAccessFile(output, "rw").use { wav ->
            for (window in sorted) {
                val source = rawPcmByScene[window.sceneId] ?: continue // A silent scene keeps the music bed.
                require(source.isFile && source.length() % (CHANNELS * 2L) == 0L) {
                    "PCM de capture invalide pour ${window.sceneId}"
                }
                val sourceStart = window.sourceInFrame.toLong() * samplesPerFrame
                val sourceCount = (window.sourceOutFrameExclusive - window.sourceInFrame).toLong() * samplesPerFrame
                val outputStart = window.outputStartFrame.toLong() * samplesPerFrame
                val outputCount = (window.outputEndFrameExclusive - window.outputStartFrame).toLong() * samplesPerFrame
                val available = (source.length() / (CHANNELS * 2L) - sourceStart).coerceAtLeast(0L)
                val framesToRead = minOf(sourceCount, available)
                if (framesToRead <= 0L) continue
                require(framesToRead <= Int.MAX_VALUE.toLong() / CHANNELS) { "Capture trop longue pour le raccord audio" }
                val sourcePcm = ShortArray(framesToRead.toInt() * CHANNELS)
                RandomAccessFile(source, "r").use { pcm ->
                    pcm.seek(sourceStart * CHANNELS * 2L)
                    val bytes = ByteArray(sourcePcm.size * 2)
                    pcm.readFully(bytes)
                    for (i in sourcePcm.indices) {
                        sourcePcm[i] = (((bytes[i * 2 + 1].toInt()) shl 8) or (bytes[i * 2].toInt() and 0xff)).toShort()
                    }
                }
                val stretched = timeStretch(sourcePcm, outputCount.toInt(), sampleRateHz)
                wav.seek(44L + outputStart * CHANNELS * 2L)
                val bytes = ByteArray(stretched.size * 2)
                for (i in stretched.indices) {
                    val sample = stretched[i].toInt()
                    bytes[i * 2] = (sample and 0xff).toByte()
                    bytes[i * 2 + 1] = ((sample ushr 8) and 0xff).toByte()
                }
                wav.write(bytes)
            }
            wav.fd.sync()
        }
    }

    /** WSOLA-style overlap-add with correlation alignment; sample clock changes, pitch does not. */
    internal fun timeStretch(input: ShortArray, targetFrames: Int, sampleRateHz: Int = 48_000): ShortArray {
        require(input.size % CHANNELS == 0 && targetFrames >= 0 && sampleRateHz > 0)
        if (targetFrames == 0) return ShortArray(0)
        val inputFrames = input.size / CHANNELS
        if (inputFrames == 0) return ShortArray(targetFrames * CHANNELS)
        if (inputFrames == targetFrames) return input.copyOf()
        val frame = (sampleRateHz * FRAME_MS / 1000).coerceAtLeast(2)
        val hop = frame / 2
        val search = sampleRateHz * SEARCH_MS / 1000
        val output = ShortArray(targetFrames * CHANNELS)
        val firstCount = minOf(frame, inputFrames, targetFrames)
        input.copyInto(output, endIndex = firstCount * CHANNELS)
        var outputStart = hop
        var expectedSource = hop.toDouble() * inputFrames / targetFrames
        while (outputStart < targetFrames) {
            val maxSourceStart = (inputFrames - 1).coerceAtLeast(0)
            val expected = expectedSource.roundToInt().coerceIn(0, maxSourceStart)
            val low = (expected - search).coerceAtLeast(0)
            val high = minOf(expected + search, maxSourceStart)
            val overlap = minOf(hop, targetFrames - outputStart, inputFrames - low)
            var best = low
            var bestScore = Double.NEGATIVE_INFINITY
            var candidate = low
            while (candidate <= high) {
                val count = minOf(overlap, inputFrames - candidate)
                var score = 0.0
                var n = 0
                while (n < count) {
                    val outAt = (outputStart + n) * CHANNELS
                    val inAt = (candidate + n) * CHANNELS
                    val a = (output[outAt].toInt() + output[outAt + 1].toInt()).toDouble()
                    val b = (input[inAt].toInt() + input[inAt + 1].toInt()).toDouble()
                    score += a * b
                    n += CORRELATION_STRIDE
                }
                if (score > bestScore) { bestScore = score; best = candidate }
                candidate += 4
            }
            val copyCount = minOf(frame, targetFrames - outputStart, inputFrames - best)
            val blendCount = minOf(hop, copyCount, targetFrames - outputStart)
            for (n in 0 until blendCount) {
                val weight = (n.toDouble() / blendCount.coerceAtLeast(1)).toFloat()
                for (channel in 0 until CHANNELS) {
                    val outAt = (outputStart + n) * CHANNELS + channel
                    val inAt = (best + n) * CHANNELS + channel
                    val mixed = output[outAt] * (1f - weight) + input[inAt] * weight
                    output[outAt] = mixed.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            for (n in blendCount until copyCount) {
                for (channel in 0 until CHANNELS) {
                    output[(outputStart + n) * CHANNELS + channel] = input[(best + n) * CHANNELS + channel]
                }
            }
            outputStart += hop
            expectedSource += hop.toDouble() * inputFrames / targetFrames
        }
        return output
    }
}
