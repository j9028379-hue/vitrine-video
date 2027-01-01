package com.vitrinevideo.engine.api

import android.app.ActivityManager
import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.ExportException
import com.vitrinevideo.engine.audio.AndroidSqliteRotationStore
import com.vitrinevideo.engine.audio.PcmTrackDecoder
import com.vitrinevideo.engine.audio.TrackRotationCoordinator
import com.vitrinevideo.engine.capabilities.EngineCapabilities
import com.vitrinevideo.engine.capabilities.UnsupportedCapabilityException
import com.vitrinevideo.engine.capture.GuidedCaptureSession
import com.vitrinevideo.engine.capture.GuidedCaptureValidationException
import com.vitrinevideo.engine.capture.GuidedCaptureValidator
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.export.ExportVerificationException
import com.vitrinevideo.engine.export.Media3RenderPipeline
import com.vitrinevideo.engine.export.PostRenderVerifier
import com.vitrinevideo.engine.form.AssembledTemplateJob
import com.vitrinevideo.engine.form.TemplateFormValidationException
import com.vitrinevideo.engine.form.TemplateJobAssembler
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplatePackageException
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.timeline.PreFlightException
import com.vitrinevideo.engine.timeline.PreFlightValidator
import com.vitrinevideo.engine.timeline.FrameLedger
import com.vitrinevideo.engine.motion.DevicePerfClassifier
import com.vitrinevideo.engine.motion.MotionPlanRewriter
import com.vitrinevideo.engine.motion.MotionProfileStore
import com.vitrinevideo.engine.motion.MotionRegistry
import com.vitrinevideo.engine.motion.PerformanceClass
import java.io.File
import java.util.UUID

/**
 * Standalone, UI-free, template-agnostic Android video rendering engine for VITRINE VIDÉO.
 * Consumes either raw [RenderRequest] or validated in-app [GuidedCaptureSession].
 */
class VitrineRenderEngine(
    private val context: Context,
    private val config: EngineConfig = EngineConfig()
) {
    private var activePipeline: Media3RenderPipeline? = null

    /** Phase 0 Motion Design : dernière mesure technique locale (null si mesure désactivée). */
    @Volatile
    var lastTimingSnapshot: RenderTimingLog.TimingSnapshot? = null
        private set

    /** Phase 0 Motion Design : ledger de frames du dernier plan mesuré (null si mesure désactivée). */
    @Volatile
    var lastFrameLedger: FrameLedger? = null
        private set

    /** Motion Design : plan de transitions résolu du dernier rendu (null sans profil applicable). */
    @Volatile
    var lastResolvedMotionPlan: MotionRegistry.ResolvedMotionPlan? = null
        private set

    fun supportedCapabilities(): List<Pair<String, String>> = EngineCapabilities.catalogSummary()

    fun probeDeviceCodecs(): com.vitrinevideo.engine.video.CodecProbeSummary =
        com.vitrinevideo.engine.video.LowRamEncoderFactory.probeDeviceCodecs()

    /**
     * Validates JSON partition, capability compatibility, audio profile, manifest and captures
     * without running the video encoder.
     */
    fun validateOnly(request: RenderRequest): RenderPlan {
        val plan = UniversalJsonInterpreter.parsePartition(request.partitionJsonFile)
        val audioProfile = request.audioProfileJsonFile?.let { UniversalJsonInterpreter.parseAudioProfile(it) }
        PreFlightValidator.validate(context, request, plan, audioProfile, config)
        return plan
    }

    /**
     * Validates an Ensemble 1 -> Ensemble 2 guided capture session before starting render.
     */
    fun validateGuidedSession(session: GuidedCaptureSession): Pair<RenderPlan, RenderRequest> {
        val (plan, request) = GuidedCaptureValidator.validateAndMap(session, config)
        val audioProfile = request.audioProfileJsonFile?.let { UniversalJsonInterpreter.parseAudioProfile(it) }
        PreFlightValidator.validate(context, request, plan, audioProfile, config)
        return plan to request
    }

    /**
     * Universally assembles and validates a RenderJob directly from a verified [LoadedTemplatePackage],
     * merchant responses, and real CameraX captures (zero template hardcoding).
     */
    fun validatePackageJob(
        pkg: LoadedTemplatePackage,
        sessionId: String,
        responses: Map<String, String>,
        captures: List<SceneCaptureDescriptor>,
        outputDir: File,
        rotationDbFile: File,
        visitedScreens: List<Int> = emptyList()
    ): AssembledTemplateJob {
        val assembled = TemplateJobAssembler.assemble(
            pkg = pkg,
            sessionId = sessionId,
            rawResponses = responses,
            captures = captures,
            outputDir = outputDir,
            rotationDbFile = rotationDbFile,
            visitedScreens = visitedScreens
        )
        PreFlightValidator.validate(context, assembled.renderRequest, pkg.renderPlan, pkg.audioProfile, config)
        return assembled
    }

    /**
     * End-to-end universal render from an imported [LoadedTemplatePackage] + responses + CameraX captures.
     */
    @JvmOverloads
    fun renderPackage(
        pkg: LoadedTemplatePackage,
        sessionId: String,
        responses: Map<String, String>,
        captures: List<SceneCaptureDescriptor>,
        outputDir: File,
        rotationDbFile: File,
        visitedScreens: List<Int> = emptyList(),
        listener: RenderListener? = null,
        rejectedPreviousSessionIds: Set<String> = emptySet(),
        rejectedPreviousCaptureSha256s: Set<String> = emptySet(),
        // Rotation globale (§12.5) : valeurs par défaut = chemin natif inchangé.
        // `externalMusicFile` remplace la sélection native ; `delegateMusicCommit`
        // empêche le moteur de committer lui-même (le coordinateur valide atomiquement).
        externalMusicFile: File? = null,
        externalMusicSourceStartSec: Double = 0.0,
        externalMusicTrackNumber: Int? = null,
        externalMusicCredit: String? = null,
        delegateMusicCommit: Boolean = false
    ): RenderOutcome {
        return try {
            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 2, "Assemblage et validation du RenderJob"))
            val assembled = TemplateJobAssembler.assemble(
                pkg = pkg,
                sessionId = sessionId,
                rawResponses = responses,
                captures = captures,
                outputDir = outputDir,
                rotationDbFile = rotationDbFile,
                visitedScreens = visitedScreens,
                rejectedPreviousSessionIds = rejectedPreviousSessionIds,
                rejectedPreviousCaptureSha256s = rejectedPreviousCaptureSha256s
            )
            File(outputDir.apply { mkdirs() }, "job.json").writeText(assembled.jobJson.toString(2))
            renderGuidedSession(
                assembled.guidedSession, listener,
                externalMusicFile, externalMusicSourceStartSec,
                externalMusicTrackNumber, externalMusicCredit, delegateMusicCommit
            )
        } catch (e: TemplateFormValidationException) {
            fail(outputDir, "FORM_AND_JOB_CONTRACT", e.code, e.message ?: "Réponses ou captures invalides", listener)
        } catch (e: TemplatePackageException) {
            fail(outputDir, "TEMPLATE_PACKAGE", e.code, e.message ?: "Paquet gabarit invalide", listener)
        } catch (t: Throwable) {
            failFromThrowable(outputDir, t, listener)
        }
    }

    /**
     * End-to-end universal render directly from a template ZIP file.
     */
    fun renderZipPackage(
        templateZip: File,
        packageStorageRoot: File,
        sessionId: String,
        responses: Map<String, String>,
        captures: List<SceneCaptureDescriptor>,
        outputDir: File,
        rotationDbFile: File,
        visitedScreens: List<Int> = emptyList(),
        listener: RenderListener? = null
    ): RenderOutcome {
        return try {
            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 1, "Import et vérification SHA-256 du paquet ZIP"))
            val pkg = TemplatePackageLoader.importZip(templateZip, packageStorageRoot)
            renderPackage(pkg, sessionId, responses, captures, outputDir, rotationDbFile, visitedScreens, listener)
        } catch (e: TemplatePackageException) {
            fail(outputDir, "TEMPLATE_PACKAGE", e.code, e.message ?: "Paquet ZIP invalide", listener)
        } catch (t: Throwable) {
            failFromThrowable(outputDir, t, listener)
        }
    }

    /**
     * Runs automatic montage & export directly from a validated guided capture session.
     */
    fun renderGuidedSession(
        session: GuidedCaptureSession,
        listener: RenderListener? = null,
        externalMusicFile: File? = null,
        externalMusicSourceStartSec: Double = 0.0,
        externalMusicTrackNumber: Int? = null,
        externalMusicCredit: String? = null,
        delegateMusicCommit: Boolean = false
    ): RenderOutcome {
        return try {
            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 2, "Validation du contrat capture guidée"))
            val (_, request) = GuidedCaptureValidator.validateAndMap(session, config)
            render(
                request, listener,
                externalMusicFile, externalMusicSourceStartSec,
                externalMusicTrackNumber, externalMusicCredit, delegateMusicCommit
            )
        } catch (e: GuidedCaptureValidationException) {
            fail(
                outputDir = session.outputDir,
                stage = "GUIDED_CAPTURE_CONTRACT",
                code = e.code,
                message = e.message ?: "Session de capture invalide",
                listener = listener
            )
        } catch (e: UnsupportedCapabilityException) {
            fail(
                outputDir = session.outputDir,
                stage = "CAPABILITY_CHECK",
                code = "UNSUPPORTED_CAPABILITY",
                message = e.message ?: "Capacité non supportée",
                listener = listener
            )
        } catch (t: Throwable) {
            failFromThrowable(session.outputDir, t, listener)
        }
    }

    fun cancel() {
        activePipeline?.cancel()
    }

    fun render(
        request: RenderRequest,
        listener: RenderListener? = null,
        externalMusicFile: File? = null,
        externalMusicSourceStartSec: Double = 0.0,
        externalMusicTrackNumber: Int? = null,
        externalMusicCredit: String? = null,
        delegateMusicCommit: Boolean = false
    ): RenderOutcome {
        val startMs = System.currentTimeMillis()
        if (config.cleanTempOnStart) {
            sweepOrphanedTempDirs(request.outputDir)
        }
        val workDir = File(request.outputDir, ".vitrine_work_${UUID.randomUUID()}")
        workDir.mkdirs()
        // Diagnostic (§4) : plan courant pour le rapport d'échec (catch final).
        var diagnosedPlan: RenderPlan? = null

        // Phase 0 Motion Design : mesure locale désactivée par défaut (aucun effet si null).
        val timing = if (config.renderTimingEnabled) RenderTimingLog() else null
        timing?.mark("render_start")

        try {
            listener?.onProgress(RenderProgress(RenderStage.INTERPRETER, 5, "Interprétation de la partition JSON"))
            val plan = if (timing != null) {
                timing.measure("interpreter") {
                    request.preparsedPlan ?: UniversalJsonInterpreter.parsePartition(request.partitionJsonFile)
                }
            } else {
                request.preparsedPlan ?: UniversalJsonInterpreter.parsePartition(request.partitionJsonFile)
            }
            diagnosedPlan = plan
            if (timing != null) {
                lastFrameLedger = FrameLedger.from(plan)
                timing.mark("plan_parsed")
            }
            // Motion Design global : profil independant du package (additif, jamais dans le ZIP).
            // Absent/illisible -> null -> comportement historique strictement conserve.
            val motionProfile = MotionProfileStore.load(context, plan.templateId)
            var effectivePlan = plan
            var resolvedMotionPlan: MotionRegistry.ResolvedMotionPlan? = null
            if (motionProfile != null) {
                // Ordre §8 : plafond effectif = min(config fondateur, capacité
                // détectée mémoire/GL ES) — jamais par nom de fabricant.
                val ceiling = DevicePerfClassifier.effectiveCeiling(
                    PerformanceClass.parseOrDefault(config.motionPerformanceCeiling),
                    deviceTotalMemBytes(context),
                    deviceGlEsVersion(context)
                )
                val resolved = MotionRegistry.resolve(motionProfile, plan, ceiling)
                lastResolvedMotionPlan = resolved
                resolvedMotionPlan = resolved
                if (resolved != null) {
                    effectivePlan = MotionPlanRewriter.apply(plan, motionProfile, resolved)
                }
            }
            val founderApprovalJson = runCatching {
                context.assets.open("config/founder-audio-approvals.json").use { stream ->
                    stream.readBytes().toString(Charsets.UTF_8)
                }
            }.getOrNull()
            val audioProfile = UniversalJsonInterpreter.resolveAudioProfileForRender(
                preparsedProfile = request.preparsedAudioProfile,
                profileFile = request.audioProfileJsonFile,
                founderApprovalJson = founderApprovalJson,
                templateId = request.templateId
            )

            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 12, "Validation intégrité captures et stockage"))
            val preFlight = if (timing != null) {
                timing.measure("preflight") {
                    PreFlightValidator.validate(context, request, plan, audioProfile, config)
                }
            } else {
                PreFlightValidator.validate(context, request, plan, audioProfile, config)
            }

            val rotationStore = AndroidSqliteRotationStore(context, request.rotationDbFile)
            val rotationCoordinator = TrackRotationCoordinator(rotationStore, request.resourcesDir)

            var musicPcmFile: File? = null
            var selectedTrackNumber: Int? = null
            var selectedTrackCredit: String? = null
            var mixConfig = audioProfile?.mix ?: AudioMixConfig(
                profileId = "default_silent_music",
                includeCaptureVoice = true
            )

            if (externalMusicFile != null) {
                // Rotation globale : le fichier musical a déjà été sélectionné, vérifié
                // (accès/SHA/décodage) et verrouillé par le coordinateur. Le moteur le
                // décode avec le même décodeur que le chemin natif ; le commit est délégué.
                listener?.onProgress(RenderProgress(RenderStage.AUDIO_DECODE, 20, "Sélection et décodage piste musicale"))
                selectedTrackNumber = externalMusicTrackNumber
                selectedTrackCredit = externalMusicCredit
                musicPcmFile = File(workDir, "music_48k_stereo.pcm")
                if (timing != null) {
                    timing.measure("audio_decode") {
                        PcmTrackDecoder.decodeTo48kStereoPcm(
                            sourceFile = externalMusicFile,
                            destPcmFile = musicPcmFile,
                            sourceStartSec = externalMusicSourceStartSec,
                            targetSampleRate = config.audioSampleRateHz,
                            targetChannels = config.audioChannels,
                            maxDurationSec = plan.durationSec + 2.0
                        )
                    }
                } else {
                    PcmTrackDecoder.decodeTo48kStereoPcm(
                        sourceFile = externalMusicFile,
                        destPcmFile = musicPcmFile,
                        sourceStartSec = externalMusicSourceStartSec,
                        targetSampleRate = config.audioSampleRateHz,
                        targetChannels = config.audioChannels,
                        maxDurationSec = plan.durationSec + 2.0
                    )
                }
            } else if (audioProfile != null) {
                listener?.onProgress(RenderProgress(RenderStage.AUDIO_DECODE, 20, "Sélection et décodage piste musicale"))
                val (track, trackFile) = rotationCoordinator.selectTrackForRender(audioProfile, preFlight.runId)
                selectedTrackNumber = track.number
                selectedTrackCredit = track.credit
                mixConfig = mixConfig.copy(
                    sourceMusicLufs = track.preMeasuredLufs,
                    sourceMusicTruePeakDbtp = track.preMeasuredTruePeakDbtp,
                    targetLufs = track.targetLufs ?: mixConfig.targetLufs,
                    truePeakMaxDbtp = mixConfig.truePeakMaxDbtp ?: mixConfig.peakLimitDb,
                    peakLimitDb = mixConfig.peakLimitDb,
                    musicFadeInMs = track.fadeInMs,
                    musicFadeOutMs = track.fadeOutMs.takeIf { it > 0 } ?: mixConfig.musicFadeOutMs,
                    musicDurationMs = (plan.durationSec * 1_000.0).toInt()
                )
                musicPcmFile = File(workDir, "music_48k_stereo.pcm")
                if (timing != null) {
                    timing.measure("audio_decode") {
                        PcmTrackDecoder.decodeTo48kStereoPcm(
                            sourceFile = trackFile,
                            destPcmFile = musicPcmFile,
                            sourceStartSec = track.sourceStartSec,
                            targetSampleRate = config.audioSampleRateHz,
                            targetChannels = config.audioChannels,
                            maxDurationSec = plan.durationSec + 2.0
                        )
                    }
                } else {
                    PcmTrackDecoder.decodeTo48kStereoPcm(
                        sourceFile = trackFile,
                        destPcmFile = musicPcmFile,
                        sourceStartSec = track.sourceStartSec,
                        targetSampleRate = config.audioSampleRateHz,
                        targetChannels = config.audioChannels,
                        maxDurationSec = plan.durationSec + 2.0
                    )
                }
            }

            val tempMp4 = File(workDir, "export_tmp.mp4")
            val pipeline = Media3RenderPipeline(context, config, timing, motionProfile, resolvedMotionPlan)
            activePipeline = pipeline

            listener?.onProgress(RenderProgress(RenderStage.VIDEO_RENDER, 30, "Rendu vidéo Media3 en cours"))
            timing?.mark("pipeline_start")
            val usedHardware = pipeline.execute(
                plan = effectivePlan,
                preFlight = preFlight,
                responses = request.responses,
                resourcesDir = request.resourcesDir,
                musicPcmFile = musicPcmFile,
                mixConfig = mixConfig,
                tempMp4Out = tempMp4
            ) { pct ->
                val scaled = 30 + (pct * 58) / 100
                listener?.onProgress(RenderProgress(RenderStage.VIDEO_RENDER, scaled, "Encodage MP4 ($pct%)"))
            }
            timing?.mark("pipeline_end")

            listener?.onProgress(RenderProgress(RenderStage.POST_VERIFY, 90, "Vérification du MP4 produit"))
            val priceDisplayed = !request.responses["prix"].isNullOrBlank()
            val report = if (timing != null) {
                timing.measure("post_verify") {
                    PostRenderVerifier.verifyAndBuildReport(
                        mp4File = tempMp4,
                        plan = plan,
                        preFlight = preFlight,
                        config = config,
                        priceDisplayed = priceDisplayed,
                        usedHardwareEncoder = usedHardware,
                        renderDurationMs = System.currentTimeMillis() - startMs
                    )
                }
            } else {
                PostRenderVerifier.verifyAndBuildReport(
                    mp4File = tempMp4,
                    plan = plan,
                    preFlight = preFlight,
                    config = config,
                    priceDisplayed = priceDisplayed,
                    usedHardwareEncoder = usedHardware,
                    renderDurationMs = System.currentTimeMillis() - startMs
                )
            }

            listener?.onProgress(RenderProgress(RenderStage.FINALIZE, 96, "Finalisation atomique"))
            timing?.mark("finalize_start")
            val finalFileName = "Film.mp4"
            val finalMp4 = File(request.outputDir, finalFileName)
            if (finalMp4.exists()) finalMp4.delete()
            if (!tempMp4.renameTo(finalMp4)) {
                tempMp4.copyTo(finalMp4, overwrite = true)
            }

            if (!delegateMusicCommit && audioProfile != null && selectedTrackNumber != null) {
                // Chemin natif uniquement : en mode rotation globale, le coordinateur
                // valide les deux compteurs atomiquement après MP4 vérifié (§12.5).
                rotationCoordinator.commitAfterVerifiedRender(
                    audioProfile.id, preFlight.runId, selectedTrackNumber,
                    audioProfile.approvedNumbers.sorted()
                )
            }

            val result = RenderResult(
                templateId = plan.templateId,
                templateVersion = plan.version,
                runId = preFlight.runId,
                outputFileName = finalFileName,
                outputPath = finalMp4.absolutePath,
                sha256 = report.videoSha256,
                musicId = selectedTrackNumber,
                musicCredit = selectedTrackCredit
            )
            File(request.outputDir, "resultat.json").writeText(result.toSchemaResultJson().toString(2))
            File(request.outputDir, "controle.json").writeText(report.toJson().toString(2))
            selectedTrackCredit?.let { File(request.outputDir, "CREDITS.txt").writeText(it) }

            listener?.onProgress(RenderProgress(RenderStage.FINALIZE, 100, "Rendu terminé"))
            timing?.mark("finalize_end")
            val outcome = RenderOutcome.Success(result, report)
            listener?.onCompleted(outcome)
            return outcome
        } catch (e: UnsupportedCapabilityException) {
            return fail(request.outputDir, "CAPABILITY_CHECK", "UNSUPPORTED_CAPABILITY", e.message ?: "Capacité non supportée", listener)
        } catch (e: PreFlightException) {
            return fail(request.outputDir, "PREFLIGHT", e.code, e.message ?: "Erreur pré-vol", listener)
        } catch (e: ExportVerificationException) {
            return fail(request.outputDir, "POST_VERIFY", e.code, e.message ?: "Erreur post-vérification", listener)
        } catch (e: InterruptedException) {
            return fail(request.outputDir, "VIDEO_RENDER", "RENDER_CANCELLED", e.message ?: "Rendu annulé", listener)
        } catch (t: Throwable) {
            val diagnostic = buildString {
                val pipe = activePipeline?.diagnosticSnapshot().orEmpty()
                if (pipe.isNotBlank()) append(pipe).append(' ')
                diagnosedPlan?.let {
                    append("plan=${it.templateId} ${it.width}x${it.height}@${it.fps} totalFrames=${it.totalFrames}")
                }
            }.trim().ifBlank { null }
            return failFromThrowable(request.outputDir, t, listener, diagnostic)
        } finally {
            if (timing != null) {
                timing.mark("render_end")
                lastTimingSnapshot = timing.snapshot()
            }
            activePipeline = null
            workDir.deleteRecursively()
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun failFromThrowable(
        outputDir: File,
        t: Throwable,
        listener: RenderListener?,
        diagnostic: String? = null
    ): RenderOutcome.Failure {
        val exportEx = t as? ExportException
        val exportCode = exportEx?.errorCode
        val code = if (exportCode != null) "EXPORT_$exportCode" else t.javaClass.simpleName
        val stage = if (exportEx != null) "VIDEO_RENDER" else "ENGINE"
        val chain = buildString {
            var cur: Throwable? = t
            var depth = 0
            while (cur != null && depth < 6) {
                if (depth > 0) append(" -> ")
                append(cur.javaClass.simpleName)
                cur.message?.let { append(": ").append(it) }
                cur = cur.cause
                depth++
            }
            exportEx?.codecInfo?.let { append(" | codec=").append(it.toString()) }
        }
        // Message commerçant compréhensible (§4/§13) : le message Media3
        // d'origine (« Video frame processing error ») reste intégralement
        // dans causeChain (premier maillon) et dans le logcat ci-dessous.
        val merchantMessage = if (exportEx != null) {
            "Le traitement vidéo n'a pas pu aboutir (code $exportCode). Tes scènes sont conservées : réessaie le montage."
        } else {
            t.message ?: "Erreur interne moteur"
        }
        android.util.Log.e(
            "VitrineRender",
            "render failed stage=$stage code=$code diagnostic=${diagnostic.orEmpty()} " +
                "causeChain=$chain",
            t
        )
        return fail(
            outputDir = outputDir,
            stage = stage,
            code = code,
            message = merchantMessage,
            listener = listener,
            errorCode = exportCode,
            causeClass = t.cause?.javaClass?.name,
            causeChain = chain,
            diagnostic = diagnostic
        )
    }

    private fun fail(
        outputDir: File,
        stage: String,
        code: String,
        message: String,
        listener: RenderListener?,
        errorCode: Int? = null,
        causeClass: String? = null,
        causeChain: String? = null,
        diagnostic: String? = null
    ): RenderOutcome.Failure {
        val err = RenderError(
            stage = stage,
            code = code,
            message = message,
            errorCode = errorCode,
            causeClass = causeClass,
            causeChain = causeChain,
            diagnostic = diagnostic
        )
        runCatching {
            outputDir.mkdirs()
            File(outputDir, "erreur.json").writeText(err.toSchemaErrorJson().toString(2))
            File(outputDir, "erreur_detail.json").writeText(err.toJson().toString(2))
        }
        val failure = RenderOutcome.Failure(err)
        listener?.onFailed(failure)
        return failure
    }

    /** Total RAM signal for [DevicePerfClassifier]; null when unavailable (neutral P1). */
    private fun deviceTotalMemBytes(context: Context): Long? = try {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        manager?.getMemoryInfo(info)
        info.totalMem.takeIf { it > 0 }
    } catch (t: Throwable) {
        null
    }

    /** GL ES version signal ("3.1" -> 3.1) for [DevicePerfClassifier]; null when unavailable. */
    private fun deviceGlEsVersion(context: Context): Double? = try {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        manager?.deviceConfigurationInfo?.glEsVersion?.toDoubleOrNull()
    } catch (t: Throwable) {
        null
    }

    private fun sweepOrphanedTempDirs(outputDir: File) {
        if (!outputDir.exists()) return
        outputDir.listFiles()?.filter { it.isDirectory && it.name.startsWith(".vitrine_work_") }?.forEach {
            it.deleteRecursively()
        }
    }
}
