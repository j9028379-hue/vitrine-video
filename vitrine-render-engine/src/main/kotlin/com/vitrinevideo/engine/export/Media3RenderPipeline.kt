package com.vitrinevideo.engine.export

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.transformer.*
import com.vitrinevideo.engine.api.EngineConfig
import com.vitrinevideo.engine.api.RenderTimingLog
import com.vitrinevideo.engine.motion.MotionProfile
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.audio.VitrineAudioProcessor
import com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay
import com.vitrinevideo.engine.graphics.VitrineDeclarativeFinalOverlay
import com.vitrinevideo.engine.graphics.VitrineTemporalFrameOverlay
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.timeline.PreFlightReport
import com.vitrinevideo.engine.timeline.TimelineEngine
import com.vitrinevideo.engine.video.LowRamEncoderFactory
import com.vitrinevideo.engine.video.VitrineSceneGlEffect
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.min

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
    private val config: EngineConfig,
    private val timingLog: RenderTimingLog? = null,
    private val motionProfile: MotionProfile? = null,
    /** §3 : plan Motion résolu, transmis au shader (VitrineSceneGlEffect). */
    private val resolvedMotionPlan: MotionRegistry.ResolvedMotionPlan? = null
) {
    private val activeTransformer = AtomicReference<Transformer?>(null)
    private val cancelled = AtomicBoolean(false)
    private var sceneGlEffect: VitrineSceneGlEffect? = null
    private val fallbackApplied = AtomicBoolean(false)
    @Volatile
    private var lastErrorDiagnostic: String = ""

    fun cancel() {
        cancelled.set(true)
        val t = activeTransformer.get()
        if (t != null) {
            Handler(t.applicationLooper).post { t.cancel() }
        }
    }

    /** Diagnostic technique structuré du dernier échec (rapport moteur, jamais l'UI commerçant). */
    fun diagnosticSnapshot(): String =
        listOf(
            lastErrorDiagnostic,
            sceneGlEffect?.diagnosticSnapshot().orEmpty(),
            "fallbackApplied=${fallbackApplied.get()}",
            "cancelled=${cancelled.get()}"
        ).filter { it.isNotBlank() }.joinToString(" ")

    fun execute(
        plan: RenderPlan,
        preFlight: PreFlightReport,
        responses: Map<String, String>,
        resourcesDir: File,
        musicPcmFile: File?,
        mixConfig: AudioMixConfig,
        tempMp4Out: File,
        onProgressPercent: (Int) -> Unit
    ): Boolean {
        cancelled.set(false)
        val timeline = TimelineEngine(plan)
        val effectiveMixConfig = mixConfig.copy(
            includeCaptureVoice = mixConfig.includeCaptureVoice && plan.includeCaptureAudio
        )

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
            val maxAvailMs = if (cap.durationUs > 0L) (cap.durationUs / 1000L) else Long.MAX_VALUE
            shots.map { shot ->
                val durUs = timeline.frameToUs(shot.outEndFrameExcluded) - timeline.frameToUs(shot.outStartFrame)
                // For rate-remapped shots, clip only the source frames that are sampled by
                // the declared output-frame mapping. The SpeedChangeEffect below restores
                // the source plan's output cadence without changing the shared timeline.
                if (shot.playbackSpeed != 1.0) {
                    val requiredSourceEnd = shot.requiredSourceOutFrameExclusive()
                    require(requiredSourceEnd <= shot.sourceOutFrame) {
                        "Plan ${shot.shotId} échantillonne au-delà de sa fenêtre source: " +
                            "$requiredSourceEnd > ${shot.sourceOutFrame}"
                    }
                }
                val clipStartMs = (timeline.frameToUs(shot.sourceInFrame) / 1000L).coerceAtLeast(0L)
                val rawEndMs = if (shot.playbackSpeed == 1.0) {
                    timeline.frameToUs(shot.sourceOutFrame) / 1000L
                } else {
                    // End the encoded-source clip at exactly output-duration × rate.
                    // The 1 ms ceiling is required by MediaItem's millisecond clipping API.
                    clipStartMs + kotlin.math.ceil(durUs * shot.playbackSpeed / 1_000.0).toLong()
                }.coerceAtLeast(clipStartMs + 1L)
                val clipEndMs = min(rawEndMs, maxAvailMs).coerceAtLeast(clipStartMs + 1L)

                val clipCfg = MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clipStartMs)
                    .setEndPositionMs(clipEndMs)
                    .build()
                val item = MediaItem.Builder()
                    .setUri(Uri.fromFile(cap.file))
                    .setClippingConfiguration(clipCfg)
                    .build()
                val rateEffects = if (shot.playbackSpeed == 1.0) emptyList() else listOf(
                    SpeedChangeEffect(shot.playbackSpeed.toFloat())
                )
                EditedMediaItem.Builder(item)
                    .setDurationUs(durUs)
                    .setFrameRate(plan.fps)
                    .setRemoveAudio(!effectiveMixConfig.includeCaptureVoice)
                    .setEffects(Effects(emptyList<AudioProcessor>(), rateEffects))
                    .build()
            }
        }

        val sequence = EditedMediaItemSequence.Builder(editedItems).build()

        val sceneEffect = VitrineSceneGlEffect(plan, resolvedMotionPlan)
        sceneGlEffect = sceneEffect
        val videoEffects = mutableListOf<Effect>(sceneEffect)
        VitrineTemporalFrameOverlay.createEffect(plan, preFlight)?.let { videoEffects += it }
        plan.textOverlay?.let { textSpec ->
            videoEffects += VitrineBitmapTextOverlay.createEffect(plan, textSpec, responses, resourcesDir, motionProfile)
        }
        VitrineDeclarativeFinalOverlay.createEffect(plan)?.let { videoEffects += it }

        val audioProcessors = listOf<AudioProcessor>(
            VitrineAudioProcessor(musicPcmFile, effectiveMixConfig, config.audioSampleRateHz)
        )

        val composition = Composition.Builder(sequence)
            .setEffects(Effects(audioProcessors, videoEffects))
            .experimentalSetForceAudioTrack(true)
            .build()

        val thread = HandlerThread("VitrineMedia3Render").apply { start() }
        val looper = thread.looper
        val latch = CountDownLatch(1)
        val errorRef = AtomicReference<Throwable?>(null)

        try {
            val encoderFactory = LowRamEncoderFactory.create(context, config)
            val transformer = Transformer.Builder(context)
                .setLooper(looper)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(encoderFactory)
                .setPortraitEncodingEnabled(plan.height > plan.width)
                .experimentalSetMaxFramesInEncoder(4)
                .addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        latch.countDown()
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        // Diagnostic structuré (§4) : code Media3 + codec dans le
                        // rapport, pile complète en logcat. Aucune donnée
                        // commerciale n'est journalisée.
                        lastErrorDiagnostic =
                            "media3ErrorCode=${exportException.errorCode} " +
                                "media3Message=${exportException.message} " +
                                "codecInfo=${exportException.codecInfo}"
                        Log.e("VitrineRender", "Transformer onError $lastErrorDiagnostic", exportException)
                        errorRef.set(exportException)
                        latch.countDown()
                    }

                    override fun onFallbackApplied(
                        composition: Composition,
                        originalTransformationRequest: TransformationRequest,
                        resultingTransformationRequest: TransformationRequest
                    ) {
                        fallbackApplied.set(true)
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
                    timingLog?.mark("transformer_start")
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
            return !fallbackApplied.get()
        } finally {
            activeTransformer.set(null)
            thread.quitSafely()
        }
    }
}
