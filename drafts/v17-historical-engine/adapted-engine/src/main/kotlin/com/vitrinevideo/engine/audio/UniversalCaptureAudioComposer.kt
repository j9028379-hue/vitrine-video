package com.vitrinevideo.engine.audio

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.timeline.PreFlightReport
import java.io.File
import java.io.RandomAccessFile

/**
 * Creates a plan-timed stereo PCM stem for universal render plans that must mix
 * CameraX voice with music. Source video audio can be mono and is removed from
 * the video sequence; this stem gives Media3 one stable 48 kHz stereo audio owner.
 */
internal object UniversalCaptureAudioComposer {
    fun writeVoiceWav(
        output: File,
        workDir: File,
        plan: RenderPlan,
        preFlight: PreFlightReport,
        sampleRateHz: Int = 48_000
    ) {
        require(plan.fps > 0 && sampleRateHz % plan.fps == 0) {
            "La cadence du plan doit diviser exactement la fréquence audio"
        }
        require(sampleRateHz == 48_000) { "Le stem voix Beauté T2 exige 48 kHz" }
        val samplesPerVideoFrame = sampleRateHz / plan.fps
        val shots = plan.scenes.flatMap { scene ->
            if (scene.shots.isNotEmpty()) scene.shots else listOf(
                CutSegmentSpec(
                    shotId = "${scene.id}_P1",
                    sceneId = scene.id,
                    sourceInFrame = 0,
                    sourceOutFrame = scene.endFrameExcluded - scene.startFrame,
                    outStartFrame = scene.startFrame,
                    outEndFrameExcluded = scene.endFrameExcluded
                )
            )
        }
        require(shots.isNotEmpty()) { "Le plan universel ne contient aucune prise voix" }
        val isBeautyT4 = plan.templateId == "BEAUTE-T4-ADAPTE"
        if (!isBeautyT4) {
            require(shots.all { it.playbackSpeed == 1.0 }) {
                "Le stem voix universel ne prend pas en charge la vitesse vidéo variable"
            }
        }
        workDir.mkdirs()
        SilentPcmWav.write(
            output,
            plan.totalFrames.toLong() * 1_000_000L / plan.fps,
            sampleRateHz,
            2
        )
        val rawByScene = mutableMapOf<String, File>()
        try {
            for (sceneId in shots.map { it.sceneId }.distinct()) {
                val capture = preFlight.validatedCaptures[sceneId]
                    ?: throw IllegalArgumentException("Capture $sceneId absente du stem voix")
                if (!capture.hasAudio) continue
                val raw = File(workDir, "universal_capture_${sceneId}_voice_48k.pcm")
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

            RandomAccessFile(output, "rw").use { wav ->
                if (isBeautyT4) {
                    // Beauty T4's picture scenes are retimed to the four approved 5/12/7/6 s
                    // capture guides. Lay each CameraX voice take into the same scene window at
                    // its captured sample clock (1x); no speech stretching or guide-duration edits
                    // are needed to synchronize the scene's complete voice and images.
                    val sceneDurations = plan.scenes.map { scene ->
                        val captureUs = scene.minCaptureDurationUs
                            ?: throw IllegalArgumentException("Durée de prise absente pour ${scene.id}")
                        ((captureUs * plan.fps + 500_000L) / 1_000_000L).toInt()
                    }
                    val windows = beautyT4VoiceOutputWindows(sceneDurations, plan.totalFrames)
                    plan.scenes.zip(windows).forEach { (scene, window) ->
                        val source = rawByScene[scene.id] ?: return@forEach
                        require(source.isFile && source.length() % 4L == 0L) {
                            "PCM de capture invalide pour ${scene.id}"
                        }
                        val outputSampleStart = window.first.toLong() * samplesPerVideoFrame
                        val outputSampleCount = window.count().toLong() * samplesPerVideoFrame
                        val copyBytes = minOf(outputSampleCount, source.length() / 4L) * 4L
                        if (copyBytes <= 0L) return@forEach
                        RandomAccessFile(source, "r").use { pcm ->
                            wav.seek(44L + outputSampleStart * 4L)
                            val buffer = ByteArray(16 * 1024)
                            var remaining = copyBytes
                            while (remaining > 0L) {
                                val count = minOf(remaining, buffer.size.toLong()).toInt()
                                pcm.readFully(buffer, 0, count)
                                wav.write(buffer, 0, count)
                                remaining -= count
                            }
                        }
                    }
                    wav.fd.sync()
                    return@use
                }
                for (shot in shots) {
                    val source = rawByScene[shot.sceneId] ?: continue
                    require(source.isFile && source.length() % 4L == 0L) {
                        "PCM de capture invalide pour ${shot.sceneId}"
                    }
                    val sourceSampleStart = shot.sourceInFrame.toLong() * samplesPerVideoFrame
                    val outputSampleStart = shot.outStartFrame.toLong() * samplesPerVideoFrame
                    val outputSampleCount = (shot.outEndFrameExcluded - shot.outStartFrame).toLong() * samplesPerVideoFrame
                    require(shot.sourceInFrame >= 0 && outputSampleStart >= 0L && outputSampleCount > 0L &&
                        shot.outEndFrameExcluded <= plan.totalFrames) {
                        "Fenêtre audio hors limites pour ${shot.shotId}"
                    }
                    val availableSamples = (source.length() / 4L - sourceSampleStart).coerceAtLeast(0L)
                    val copyBytes = minOf(outputSampleCount, availableSamples) * 4L
                    if (copyBytes == 0L) continue
                    RandomAccessFile(source, "r").use { pcm ->
                        pcm.seek(sourceSampleStart * 4L)
                        wav.seek(44L + outputSampleStart * 4L)
                        val buffer = ByteArray(16 * 1024)
                        var remaining = copyBytes
                        while (remaining > 0L) {
                            val count = minOf(remaining, buffer.size.toLong()).toInt()
                            pcm.readFully(buffer, 0, count)
                            wav.write(buffer, 0, count)
                            remaining -= count
                        }
                    }
                }
                wav.fd.sync()
            }
        } finally {
            rawByScene.values.forEach { it.delete() }
        }
    }

    /** Scene-local 1x voice windows; testable without Media3. */
    internal fun beautyT4VoiceOutputWindows(sceneDurationFrames: List<Int>, totalFrames: Int): List<IntRange> {
        require(sceneDurationFrames.isNotEmpty() && sceneDurationFrames.all { it > 0 }) {
            "Durées de prises Beauté T4 absentes ou invalides"
        }
        require(sceneDurationFrames.sum() == totalFrames) {
            "Les prises CameraX Beauté T4 (${sceneDurationFrames.sum()} images) doivent couvrir " +
                "la durée musicale (${totalFrames} images) sans étirement ni coupe"
        }
        var cursor = 0
        return sceneDurationFrames.map { duration ->
            val start = cursor
            cursor += duration
            start until cursor
        }
    }
}
