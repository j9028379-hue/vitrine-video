package com.vitrinevideo.engine.export

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.transformer.*
import com.vitrinevideo.engine.interpreter.LayeredMontageSpec
import com.vitrinevideo.engine.timeline.LayeredTimelineScheduler
import com.vitrinevideo.engine.timeline.Media3SourceClipWindowCalculator
import com.vitrinevideo.engine.video.LayeredClipGlEffect
import com.vitrinevideo.engine.video.LayeredVideoCompositorSettings
import com.vitrinevideo.engine.api.EngineConfig
import com.vitrinevideo.engine.audio.VitrineAudioProcessor
import com.vitrinevideo.engine.audio.BeautyT1CaptureAudioComposer
import com.vitrinevideo.engine.audio.AudioMixTelemetry
import com.vitrinevideo.engine.audio.LayeredCaptureAudioComposer
import com.vitrinevideo.engine.audio.UniversalCaptureAudioComposer
import com.vitrinevideo.engine.graphics.CaptureSource
import com.vitrinevideo.engine.graphics.MontageStills
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay
import com.vitrinevideo.engine.graphics.VitrineDeclarativeFinalOverlay
import com.vitrinevideo.engine.graphics.VitrineTemporalFrameOverlay
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.timeline.PreFlightReport
import com.vitrinevideo.engine.timeline.TimelineEngine
import com.vitrinevideo.engine.video.LowRamEncoderFactory
import com.vitrinevideo.engine.video.RenderProfile
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Media3 gives up after 10 s without a written image: too short for an entry-level phone (EXPORT_7002 in an earlier version). */
private const val MAX_SILENCE_BETWEEN_SAMPLES_MS = 60_000L

/**
 * Orchestrates Media3 Transformer with a single EditedMediaItemSequence (1 hardware decoder at a time):
 * - Builds per-shot EditedMediaItems from `sc.shots` (supporting multi-plan T1/T5 and 1-shot T3/T4)
 * - Runs VitrineSceneGlEffect directly on the decoded frame (aspect-preserving crop/zoom/2x2/transitions)
 *   without pre-cropping via Presentation
 * - Applies band-bounded VitrineBitmapTextOverlay with pre-baked glyph cache
 * - Mixes audio in O(1) memory via VitrineAudioProcessor
 */
@OptIn(UnstableApi::class)
class Media3RenderPipeline(
    private val context: Context,
    private val config: EngineConfig
) {
    private val activeTransformer = AtomicReference<Transformer?>(null)
    private val cancelled = AtomicBoolean(false)
    @Volatile var lastAudioMixTelemetry: AudioMixTelemetry? = null
        private set

    val wasCancelled: Boolean get() = cancelled.get()

    fun cancel() {
        cancelled.set(true)
        val t = activeTransformer.get()
        if (t != null) {
            Handler(t.applicationLooper).post { t.cancel() }
        }
    }

    fun execute(
        plan: RenderPlan,
        preFlight: PreFlightReport,
        responses: Map<String, String>,
        resourcesDir: File,
        musicPcmFile: File?,
        mixConfig: AudioMixConfig,
        tempMp4Out: File,
        onProgressPercent: (Int) -> Unit,
        layeredMontageSpec: LayeredMontageSpec? = null,
        profile: RenderProfile = RenderProfile.NORMAL
    ): Boolean {
        cancelled.set(false)
        lastAudioMixTelemetry = null
        if (layeredMontageSpec != null) {
            return executeLayered(
                plan, preFlight, responses, resourcesDir, layeredMontageSpec,
                musicPcmFile, mixConfig, tempMp4Out, onProgressPercent, profile
            )
        }
        val isBeautyT2 = plan.templateId == "BEAUTE-T2"
        if (isBeautyT2) {
            require(config.audioSampleRateHz == 48_000 && config.audioChannels == 2) {
                "Beauté T2 exige une sortie audio PCM 16 bits 48 kHz stéréo"
            }
        }
        val timeline = TimelineEngine(plan)
        val effectiveMixConfig = mixConfig.copy(
            includeCaptureVoice = mixConfig.includeCaptureVoice && plan.includeCaptureAudio
        )
        // Every template takes the same road: each take is decoded, cleaned, then laid on the plan.
        val hasSeparateCaptureVoice = isBeautyT2 || effectiveMixConfig.includeCaptureVoice
        // Beauty T4 has its own 1x voice windows; other plans follow the speed of their shots.
        val isRetimed = plan.templateId != "BEAUTE-T4-ADAPTE" &&
            plan.scenes.any { scene -> scene.shots.any { it.playbackSpeed != 1.0 } }

        val editedItems = plan.scenes.flatMap { sc ->
            val cap = preFlight.validatedCaptures.getValue(sc.id)
            val shots = if (sc.shots.isNotEmpty()) sc.shots else listOf(
                com.vitrinevideo.engine.interpreter.CutSegmentSpec(
                    shotId = "${sc.id}_P1",
                    sceneId = sc.id,
                    sourceInFrame = 0,
                    sourceOutFrame = sc.endFrameExcluded - sc.startFrame,
                    outStartFrame = sc.startFrame,
                    outEndFrameExcluded = sc.endFrameExcluded
                )
            )
            shots.map { shot ->
                // Media3 requires EditedMediaItem.durationUs to describe the whole source when
                // its clipping window uses absolute source timestamps. Supplying the shot's
                // output duration here made later Beauty source windows (notably P10–P12) exceed
                // the declared item duration and left the slow-motion input/output durations
                // inconsistent. The shared calculator keeps clip timing in source time and the
                // full probed capture duration in the EditedMediaItem.
                val clipWindow = Media3SourceClipWindowCalculator.forShot(shot, timeline, cap.durationUs)
                val clipCfg = MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clipWindow.clipStartMs)
                    .setEndPositionMs(clipWindow.clipEndMs)
                    .build()
                val item = MediaItem.Builder()
                    .setUri(Uri.fromFile(cap.file))
                    .setClippingConfiguration(clipCfg)
                    .build()
                val rateEffects = if (shot.playbackSpeed == 1.0) emptyList() else listOf(
                    SpeedChangeEffect(shot.playbackSpeed.toFloat())
                )
                EditedMediaItem.Builder(item)
                    .setDurationUs(clipWindow.sourceDurationUs)
                    .setFrameRate(plan.fps)
                    .setRemoveAudio(hasSeparateCaptureVoice || !effectiveMixConfig.includeCaptureVoice)
                    .setEffects(Effects(emptyList<AudioProcessor>(), rateEffects))
                    .build()
            }
        }

        val sequence = EditedMediaItemSequence.Builder(editedItems).build()
        val captureVoiceWav = if (hasSeparateCaptureVoice) {
            File(tempMp4Out.parentFile, "${tempMp4Out.nameWithoutExtension}_capture_voice.wav").also { file ->
                if (isRetimed) {
                    BeautyT1CaptureAudioComposer.writeVoiceWav(
                        output = file,
                        workDir = tempMp4Out.parentFile ?: context.cacheDir,
                        plan = plan,
                        preFlight = preFlight,
                        sampleRateHz = config.audioSampleRateHz
                    )
                } else {
                    UniversalCaptureAudioComposer.writeVoiceWav(
                        output = file,
                        workDir = tempMp4Out.parentFile ?: context.cacheDir,
                        plan = plan,
                        preFlight = preFlight,
                        sampleRateHz = config.audioSampleRateHz
                    )
                }
            }
        } else null
        val compositionSequences = if (captureVoiceWav != null) {
            val audioItem = EditedMediaItem.Builder(
                MediaItem.Builder().setUri(Uri.fromFile(captureVoiceWav)).build()
            ).setRemoveVideo(true).build()
            listOf(sequence, EditedMediaItemSequence.Builder(listOf(audioItem)).build())
        } else listOf(sequence)
        if (hasSeparateCaptureVoice) {
            check(compositionSequences.count { audioSequence ->
                audioSequence.editedMediaItems.any { !it.removeAudio }
            } == 1) { "La composition doit avoir une seule séquence audio propriétaire" }
        }

        val sources = preFlight.captureSources()
        val stills = MontageStills.load(plan, sources)
        val videoEffects = MontageVideoEffects.build(
            plan = plan, stills = stills, responses = responses, resourcesDir = resourcesDir,
            temporalLayers = VitrineTemporalFrameOverlay.createEffect(plan, sources)
        ).effects + outputResize(plan, profile)

        val mixer = VitrineAudioProcessor(
            musicPcmFile,
            effectiveMixConfig,
            config.audioSampleRateHz,
            requireStereo48kPcm = isBeautyT2
        )
        val audioProcessors = listOf<AudioProcessor>(mixer)

        val compositionBuilder = Composition.Builder(compositionSequences)
            .setEffects(Effects(audioProcessors, videoEffects))
        if (!isBeautyT2) compositionBuilder.experimentalSetForceAudioTrack(true)
        val composition = compositionBuilder.build()

        val thread = HandlerThread("VitrineMedia3Render").apply { start() }
        val looper = thread.looper
        val latch = CountDownLatch(1)
        val errorRef = AtomicReference<Throwable?>(null)
        val fallbackUsed = AtomicBoolean(false)

        try {
            val encoderFactory = LowRamEncoderFactory.create(context, config.forProfile(profile), requireAacLc = isBeautyT2)
            val transformer = Transformer.Builder(context)
                .setLooper(looper)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .setPortraitEncodingEnabled(plan.height > plan.width)
                .experimentalSetMaxFramesInEncoder(4)
                .setMaxDelayBetweenMuxerSamplesMs(MAX_SILENCE_BETWEEN_SAMPLES_MS)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        latch.countDown()
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        errorRef.set(exportException)
                        latch.countDown()
                    }

                    override fun onFallbackApplied(
                        composition: Composition,
                        originalTransformationRequest: TransformationRequest,
                        resultingTransformationRequest: TransformationRequest
                    ) {
                        fallbackUsed.set(true)
                    }
                })
                .build()

            activeTransformer.set(transformer)
            val handler = Handler(looper)
            val progressHolder = ProgressHolder()
            val progressTicker = object : Runnable {
                override fun run() {
                    if (latch.count == 0L || cancelled.get()) return
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgressPercent(progressHolder.progress.coerceIn(0, 99))
                    }
                    handler.postDelayed(this, 200L)
                }
            }

            handler.post {
                if (!cancelled.get()) {
                    transformer.start(composition, tempMp4Out.absolutePath)
                    handler.postDelayed(progressTicker, 200L)
                } else {
                    latch.countDown()
                }
            }

            latch.await()
            if (cancelled.get()) {
                throw InterruptedException("Rendu annulé par l'appelant")
            }
            errorRef.get()?.let { throw it }
            if (isBeautyT2) {
                val telemetry = mixer.telemetrySnapshot()
                    ?: throw IllegalStateException("Beauté T2 ne dispose pas des métriques du mix voix/musique")
                require(telemetry.sampleRateHz == 48_000 && telemetry.channels == 2 &&
                    telemetry.totalDuckingHops > 0L) { // A merchant may film without speaking.
                    "Métriques de mix Beauté T2 incomplètes"
                }
                lastAudioMixTelemetry = telemetry
            }
            return !fallbackUsed.get()
        } finally {
            activeTransformer.set(null)
            thread.quitSafely()
            captureVoiceWav?.delete()
        }
    }

    /** Execute a source-authored multi-lane montage as parallel Media3 sequences. */
    private fun executeLayered(
        plan: RenderPlan,
        preFlight: PreFlightReport,
        responses: Map<String, String>,
        resourcesDir: File,
        layeredSpec: LayeredMontageSpec,
        musicPcmFile: File?,
        mixConfig: AudioMixConfig,
        tempMp4Out: File,
        onProgressPercent: (Int) -> Unit,
        profile: RenderProfile
    ): Boolean {
        require(layeredSpec.width == plan.width && layeredSpec.height == plan.height &&
            layeredSpec.fps == plan.fps && layeredSpec.totalFrames == plan.totalFrames) {
            "Le plan multicouche et le contrat de sortie ne sont pas synchronisés"
        }
        val schedule = LayeredTimelineScheduler.schedule(layeredSpec)
        require(schedule.layerCount == layeredSpec.layerCount && schedule.totalFrames == plan.totalFrames) {
            "Le scheduler n'a pas conservé toutes les couches et images sources"
        }
        val timeline = TimelineEngine(plan)
        val s4 = preFlight.validatedCaptures["S4"]
            ?: throw IllegalArgumentException("S4 est requise pour les remplissages invisibles des voies Media3")
        val fillerCapacity = kotlin.math.floor(s4.durationUs * plan.fps / 1_000_000.0).toInt()
        require(fillerCapacity > 0) { "La capture S4 est trop courte pour aligner les voies multicouches" }

        fun itemFor(
            sourceSceneId: String,
            sourceStartFrame: Int,
            sourceEndFrameExclusive: Int,
            outputStartFrame: Int,
            outputEndFrameExclusive: Int,
            sourceRate: Double,
            layer: com.vitrinevideo.engine.timeline.ScheduledVideoLayer?,
            applyImpact: Boolean
        ): EditedMediaItem {
            val cap = preFlight.validatedCaptures[sourceSceneId]
                ?: throw IllegalArgumentException("Capture source $sourceSceneId absente")
            val cut = CutSegmentSpec(
                shotId = layer?.let { "${it.segmentId}/${it.layerId}" } ?: "filler-$outputStartFrame",
                sceneId = sourceSceneId,
                sourceInFrame = sourceStartFrame,
                sourceOutFrame = sourceEndFrameExclusive,
                outStartFrame = outputStartFrame,
                outEndFrameExcluded = outputEndFrameExclusive,
                playbackSpeed = sourceRate
            )
            val window = Media3SourceClipWindowCalculator.forShot(cut, timeline, cap.durationUs)
            val clipping = MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(window.clipStartMs)
                .setEndPositionMs(window.clipEndMs)
                .build()
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(cap.file))
                .setClippingConfiguration(clipping)
                .build()
            val videoEffects = mutableListOf<Effect>()
            if (sourceRate != 1.0) videoEffects += SpeedChangeEffect(sourceRate.toFloat())
            if (layer != null) {
                videoEffects += LayeredClipGlEffect(
                    layer = layer,
                    fps = plan.fps,
                    canvasWidth = plan.width,
                    canvasHeight = plan.height,
                    impacts = layeredSpec.impacts,
                    applyImpact = applyImpact
                )
            }
            return EditedMediaItem.Builder(mediaItem)
                .setDurationUs(window.sourceDurationUs)
                .setFrameRate(plan.fps)
                .setRemoveAudio(true)
                .setEffects(Effects(emptyList<AudioProcessor>(), videoEffects))
                .build()
        }

        val sequences = schedule.lanes.mapIndexed { laneIndex, lane ->
            val items = mutableListOf<EditedMediaItem>()
            var cursor = 0
            fun addHiddenFill(endFrame: Int) {
                while (cursor < endFrame) {
                    val count = minOf(endFrame - cursor, fillerCapacity)
                    items += itemFor("S4", 0, count, cursor, cursor + count, 1.0, null, false)
                    cursor += count
                }
            }
            for (layer in lane.sortedBy { it.outputStartFrame }) {
                require(layer.outputStartFrame >= cursor) { "Couches superposées sur la même voie $laneIndex" }
                addHiddenFill(layer.outputStartFrame)
                items += itemFor(
                    sourceSceneId = layer.sourceSceneId,
                    sourceStartFrame = layer.sourceStartFrame,
                    sourceEndFrameExclusive = layer.sourceEndFrameExclusive,
                    outputStartFrame = layer.outputStartFrame,
                    outputEndFrameExclusive = layer.outputEndFrameExclusive,
                    sourceRate = layer.sourceRate,
                    layer = layer,
                    // Impacts are global source-plan events. Apply the same global-frame
                    // transform to every simultaneously composited visual lane.
                    applyImpact = true
                )
                cursor = layer.outputEndFrameExclusive
            }
            addHiddenFill(plan.totalFrames)
            require(items.isNotEmpty() && cursor == plan.totalFrames) {
                "Voie vidéo $laneIndex incomplète (${cursor}/${plan.totalFrames})"
            }
            EditedMediaItemSequence.Builder(items).build()
        }

        val isBeautyT2 = plan.templateId == "BEAUTE-T2"
        if (isBeautyT2) {
            require(config.audioSampleRateHz == 48_000 && config.audioChannels == 2) {
                "Beauté T2 exige une entrée PCM 16 bits 48 kHz stéréo"
            }
        }
        val captureVoiceWav = if (isBeautyT2) {
            // All visual sequences remain video-only to preserve the single-owner Media3
            // audio composition. Build one plan-timed PCM stem from primary CameraX source
            // layers; overlays and inactive intervals are silent by construction.
            File(tempMp4Out.parentFile, "${tempMp4Out.nameWithoutExtension}_capture_voice.wav").also { file ->
                LayeredCaptureAudioComposer.writeVoiceWav(
                    output = file,
                    workDir = tempMp4Out.parentFile ?: context.cacheDir,
                    schedule = schedule,
                    preFlight = preFlight,
                    sampleRateHz = config.audioSampleRateHz
                )
            }
        } else null
        val compositionSequences = if (captureVoiceWav != null) {
            val audioItem = EditedMediaItem.Builder(
                MediaItem.Builder().setUri(Uri.fromFile(captureVoiceWav)).build()
            ).setRemoveVideo(true).build()
            val audioSequence = EditedMediaItemSequence.Builder(listOf(audioItem)).build()
            sequences + audioSequence
        } else sequences
        if (isBeautyT2) {
            check(compositionSequences.count { sequence ->
                sequence.editedMediaItems.any { !it.removeAudio }
            } == 1) { "La composition Beauté T2 doit avoir une seule séquence audio propriétaire" }
        }
        val effectiveMixConfig = mixConfig.copy(
            includeCaptureVoice = if (isBeautyT2) true else mixConfig.includeCaptureVoice && plan.includeCaptureAudio
        )
        val mixer = VitrineAudioProcessor(
            musicPcmFile,
            effectiveMixConfig,
            config.audioSampleRateHz,
            requireStereo48kPcm = isBeautyT2
        )
        val audioProcessors = listOf<AudioProcessor>(mixer)
        val compositionVideoEffects = mutableListOf<Effect>()
        VitrineTemporalFrameOverlay.createEffect(plan, preFlight.captureSources())?.let { compositionVideoEffects += it }
        plan.textOverlay?.let { textSpec ->
            compositionVideoEffects += VitrineBitmapTextOverlay.createEffect(plan, textSpec, responses, resourcesDir)
        }
        VitrineDeclarativeFinalOverlay.createEffect(plan)?.let { compositionVideoEffects += it }
        compositionVideoEffects += outputResize(plan, profile)
        val compositionBuilder = Composition.Builder(compositionSequences)
            .setVideoCompositorSettings(LayeredVideoCompositorSettings(schedule))
            .setEffects(Effects(audioProcessors, compositionVideoEffects))
        if (!isBeautyT2) compositionBuilder.experimentalSetForceAudioTrack(true)
        val composition = compositionBuilder.build()

        val thread = HandlerThread("VitrineMedia3LayeredRender").apply { start() }
        val latch = CountDownLatch(1)
        val errorRef = AtomicReference<Throwable?>(null)
        val fallbackUsed = AtomicBoolean(false)
        try {
            val encoderFactory = LowRamEncoderFactory.create(context, config.forProfile(profile), requireAacLc = isBeautyT2)
            val transformer = Transformer.Builder(context)
                .setLooper(thread.looper)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .setPortraitEncodingEnabled(plan.height > plan.width)
                .experimentalSetMaxFramesInEncoder(4)
                .setMaxDelayBetweenMuxerSamplesMs(MAX_SILENCE_BETWEEN_SAMPLES_MS)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        latch.countDown()
                    }
                    override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                        errorRef.set(exportException)
                        latch.countDown()
                    }
                    override fun onFallbackApplied(
                        composition: Composition,
                        originalTransformationRequest: TransformationRequest,
                        resultingTransformationRequest: TransformationRequest
                    ) { fallbackUsed.set(true) }
                })
                .build()
            activeTransformer.set(transformer)
            val handler = Handler(thread.looper)
            val progress = ProgressHolder()
            val ticker = object : Runnable {
                override fun run() {
                    if (latch.count == 0L || cancelled.get()) return
                    if (transformer.getProgress(progress) == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgressPercent(progress.progress.coerceIn(0, 99))
                    }
                    handler.postDelayed(this, 200L)
                }
            }
            handler.post {
                if (!cancelled.get()) {
                    transformer.start(composition, tempMp4Out.absolutePath)
                    handler.postDelayed(ticker, 200L)
                } else latch.countDown()
            }
            latch.await()
            if (cancelled.get()) throw InterruptedException("Rendu multicouche annulé par l'appelant")
            errorRef.get()?.let { throw it }
            if (isBeautyT2) lastAudioMixTelemetry = mixer.telemetrySnapshot()
            return !fallbackUsed.get()
        } finally {
            activeTransformer.set(null)
            thread.quitSafely()
            captureVoiceWav?.delete()
        }
    }
}

/** Always last: every text and effect is already drawn at the plan size. */
@OptIn(UnstableApi::class)
private fun outputResize(plan: RenderPlan, profile: RenderProfile): List<Effect> {
    if (profile == RenderProfile.NORMAL) return emptyList()
    val (width, height) = profile.outputSize(plan.width, plan.height)
    return listOf(Presentation.createForWidthAndHeight(width, height, Presentation.LAYOUT_SCALE_TO_FIT))
}

private fun EngineConfig.forProfile(profile: RenderProfile) =
    copy(videoBitrateBps = minOf(videoBitrateBps, profile.maxVideoBitrateBps))

private fun PreFlightReport.captureSources(): Map<String, CaptureSource> =
    validatedCaptures.mapValues { (_, capture) -> CaptureSource(capture.file, capture.durationUs) }
