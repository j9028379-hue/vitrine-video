package com.vitrinevideo.engine.api

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.ExportException
import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.audio.MusicAlternativeAttempt
import com.vitrinevideo.engine.audio.MusicAlternativeExhaustedException
import com.vitrinevideo.engine.audio.PcmTrackDecoder
import com.vitrinevideo.engine.audio.SharedMusicRotationStore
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
import com.vitrinevideo.engine.rotation.AndroidRotationStateStore
import com.vitrinevideo.engine.rotation.InternalMontageRecipe
import com.vitrinevideo.engine.rotation.MontageProfileRegistry
import com.vitrinevideo.engine.rotation.MusicCatalogueRegistry
import com.vitrinevideo.engine.rotation.RenderRotationCoordinator
import com.vitrinevideo.engine.rotation.TemplateMontageCompatibilityRegistry
import com.vitrinevideo.engine.rotation.MontageRotationCoverageException
import com.vitrinevideo.engine.rotation.MusicPoolBlockedException
import com.vitrinevideo.engine.rotation.RotationAssignment
import com.vitrinevideo.engine.timeline.PreFlightException
import com.vitrinevideo.engine.timeline.PreFlightValidator
import com.vitrinevideo.engine.video.RenderProfileMemory
import com.vitrinevideo.engine.video.RenderProfileRetry
import com.vitrinevideo.engine.video.RenderProfileSelector
import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/**
 * Standalone, UI-free, template-agnostic Android video rendering engine for VITRINE VIDÉO.
 * Consumes either raw [RenderRequest] or validated in-app [GuidedCaptureSession].
 */
class VitrineRenderEngine(
    private val context: Context,
    private val config: EngineConfig = EngineConfig()
) {
    private var activePipeline: Media3RenderPipeline? = null
    private val profileMemory = RenderProfileMemory(File(context.filesDir, "engine/render-profile.properties"))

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
        targetTemplateId: String = pkg.templateId,
        requestId: String = UUID.randomUUID().toString(),
        /** Empty keeps direct/legacy callers on the existing single-package path; the Android
         * entry point passes the explicit real-package inventory to enable universal rotation. */
        rotationPackages: List<LoadedTemplatePackage> = emptyList()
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
                rejectedPreviousCaptureSha256s = rejectedPreviousCaptureSha256s,
                targetTemplateId = targetTemplateId,
                requestId = requestId
            )
            File(outputDir.apply { mkdirs() }, "job.json").writeText(assembled.jobJson.toString(2))
            render(assembled.renderRequest, listener, rotationPackages = rotationPackages, targetPackage = pkg)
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
    fun renderGuidedSession(session: GuidedCaptureSession, listener: RenderListener? = null): RenderOutcome {
        return try {
            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 2, "Validation du contrat capture guidée"))
            val (_, request) = GuidedCaptureValidator.validateAndMap(session, config)
            render(request, listener)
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
        rotationPackages: List<LoadedTemplatePackage> = emptyList(),
        targetPackage: LoadedTemplatePackage? = null
    ): RenderOutcome {
        val startMs = System.currentTimeMillis()
        if (config.cleanTempOnStart) sweepOrphanedTempDirs(request.outputDir)
        val workDir = File(request.outputDir, ".vitrine_work_${UUID.randomUUID()}").apply { mkdirs() }
        var legacyMusicStore: SharedMusicRotationStore? = null
        var legacyMusicReservationId: String? = null
        var legacyMusicTarget: String? = null
        var legacyMusicCreation: String? = null
        var legacyMusicRequest: String? = null
        var rotationCoordinator: RenderRotationCoordinator? = null
        var rotationAssignment: RotationAssignment? = null
        var rotationCommitted = false

        try {
            com.vitrinevideo.engine.graphics.EngineTypefaceFactory.loadBundled(context)
            listener?.onProgress(RenderProgress(RenderStage.INTERPRETER, 5, "Interprétation de la partition JSON"))
            val nativePlan = request.preparsedPlan ?: UniversalJsonInterpreter.parsePartition(request.partitionJsonFile)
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

            var effectiveRequest = request
            var plan = nativePlan
            var selectedTrackNumber: Int? = null
            var selectedTrackCredit: String? = null
            var selectedMusicTrackFile: File? = null
            var musicPcmFile: File? = null
            var musicAlternativeAttempts: List<MusicAlternativeAttempt> = emptyList()
            var mixConfig = audioProfile?.mix ?: AudioMixConfig(
                profileId = "default_silent_music",
                includeCaptureVoice = true
            )

            // Package renders use the founder-locked combined coordinator. It fails closed if
            // the source-controlled montage or global music coverage is not actually eligible;
            // it never repeats a native plan or silently falls back to a package-local track.
            if (targetPackage != null && rotationPackages.isNotEmpty()) {
                val globalCatalog = GlobalMusicCatalog.load(
                    context,
                    GlobalMusicCatalog.findFallbackAssetRoot(request.resourcesDir)
                )
                // The internal recipe is generated from this real target plan with its
                // source-controlled manifest/version. It is not a visible format and never
                // imports another merchant's captures or answers.
                val profileRegistry = MontageProfileRegistry.fromPackages(
                    packages = rotationPackages,
                    internalRecipes = InternalMontageRecipe.fromTargetVariants(targetPackage)
                )
                val compatibility = TemplateMontageCompatibilityRegistry(
                    profileRegistry, com.vitrinevideo.engine.rotation.AnswerSlotMaps.load(context)
                )
                val musicRegistry = MusicCatalogueRegistry(globalCatalog)
                val store = AndroidRotationStateStore(context, request.rotationDbFile)
                rotationCoordinator = RenderRotationCoordinator(compatibility, musicRegistry, store)
                val targetTemplateId = request.targetTemplateId.ifBlank { targetPackage.templateId }
                val requestId = request.requestId.ifBlank { UUID.randomUUID().toString() }
                val creationId = request.creationId.ifBlank { request.sessionId }
                var assignment = rotationCoordinator.reserve(
                    targetTemplateId = targetTemplateId,
                    targetPackage = targetPackage,
                    creationId = creationId,
                    requestId = requestId,
                    responses = request.responses,
                    requiredDurationSec = nativePlan.durationSec
                )
                // Keep the pending assignment visible to the failure cleanup even if global
                // music materialization rejects every alternative before a plan is built.
                rotationAssignment = assignment
                val takeIds = request.fourValidatedTakeIds.ifEmpty {
                    request.captures.map { it.sessionId + ":" + it.sceneId + ":" + it.expectedSha256.take(16) }
                }
                require(takeIds.size == 4 && takeIds.distinct().size == 4) {
                    "Le RenderJob doit porter exactement quatre prises validées distinctes"
                }
                val musicWorkDir = File(workDir, "global_music")
                val fallbackRoot = GlobalMusicCatalog.findFallbackAssetRoot(request.resourcesDir)
                // A damaged song never stops the merchant's video: the next readable song of the
                // same cycle is used, and the cursor will resume after the song really used.
                val playable = com.vitrinevideo.engine.rotation.MusicSongFallback.firstPlayable(
                    assignment.musicPool, assignment.music.key
                ) { song -> globalCatalog.materializeAndDecodeWithAlternatives(
                    context = context,
                    track = song.track,
                    versions = song.eligibleVersions,
                    workDir = musicWorkDir,
                    pcmWorkDir = File(workDir, "global_music_pcm"),
                    requiredDurationSec = nativePlan.durationSec,
                    fallbackAssetRoot = fallbackRoot
                ) { sourceFile, destPcmFile, version ->
                    PcmTrackDecoder.decodeTo48kStereoPcm(
                        sourceFile = sourceFile,
                        destPcmFile = destPcmFile,
                        sourceStartSec = version.startSec,
                        targetSampleRate = config.audioSampleRateHz,
                        targetChannels = config.audioChannels,
                        maxDurationSec = plan.durationSec + 2.0
                    )
                } }
                val decodedMusic = playable.value
                assignment = rotationCoordinator.useMusic(assignment, playable.song)
                rotationAssignment = assignment
                selectedTrackNumber = assignment.music.catalogueNumber
                selectedTrackCredit = assignment.music.credit
                val usedVersion = decodedMusic.version
                if (!usedVersion.sha256.equals(assignment.music.version.sha256, ignoreCase = true)) {
                    // The stable song reservation remains unchanged; only the verified audio
                    // version metadata is replaced by the successful alternative of that song.
                    assignment = assignment.copy(
                        music = assignment.music.copy(
                            assetSha256 = usedVersion.sha256,
                            sourceTemplateId = usedVersion.sourceTemplate,
                            version = usedVersion
                        )
                    )
                }
                selectedMusicTrackFile = decodedMusic.sourceFile
                musicPcmFile = decodedMusic.pcmFile
                musicAlternativeAttempts = playable.skippedAttempts + decodedMusic.attempts
                rotationAssignment = assignment
                mixConfig = mixConfig.copy(
                    sourceMusicLufs = usedVersion.lufs ?: mixConfig.sourceMusicLufs,
                    sourceMusicTruePeakDbtp = usedVersion.truePeakDbtp ?: mixConfig.sourceMusicTruePeakDbtp,
                    targetLufs = usedVersion.targetLufs ?: mixConfig.targetLufs,
                    truePeakMaxDbtp = usedVersion.trackPeakLimitDbtp ?: mixConfig.truePeakMaxDbtp ?: mixConfig.peakLimitDb,
                    peakLimitDb = usedVersion.trackPeakLimitDbtp ?: mixConfig.peakLimitDb,
                    musicFadeInMs = usedVersion.fadeInMs,
                    musicFadeOutMs = usedVersion.fadeOutMs.takeIf { it > 0 } ?: mixConfig.musicFadeOutMs
                )
                val metadata = assignment.toMetadata(takeIds, audioProfile?.id)
                plan = assignment.effectivePlan.copy(rotationMetadata = metadata)
                // Position 1 and the internal framings are the target's own plan; a borrowed montage
                // is drawn with the fonts of the package it comes from.
                val fontOwner = rotationPackages.firstOrNull { it.templateId == assignment.montage.sourceStyleTemplateId }
                effectiveRequest = request.copy(
                    montageFontsDir = fontOwner?.packageDir ?: request.resourcesDir,
                    targetTemplateId = targetTemplateId,
                    sourceStyleTemplateId = metadata.sourceStyleTemplateId,
                    montageProfileId = metadata.montageProfileId,
                    adapterId = metadata.adapterId,
                    rotationSlot = metadata.rotationSlot,
                    rotationCatalogueVersion = metadata.rotationCatalogueVersion,
                    rotationReservationId = metadata.rotationReservationId,
                    creationId = creationId,
                    requestId = requestId,
                    fourValidatedTakeIds = takeIds,
                    musicTrackId = metadata.musicTrackId,
                    musicAssetSha256 = metadata.musicAssetSha256,
                    musicLicenceId = metadata.musicLicenceId,
                    musicCatalogueVersion = metadata.musicCatalogueVersion,
                    musicRotationSlot = metadata.musicRotationSlot,
                    musicRotationReservationId = metadata.musicRotationReservationId,
                    rotationMetadata = metadata,
                    preparsedPlan = plan
                )
            }

            listener?.onProgress(RenderProgress(RenderStage.PREFLIGHT, 12, "Validation intégrité captures et stockage"))
            val preFlight = PreFlightValidator.validate(context, effectiveRequest, plan, audioProfile, config)

            // Raw/guided callers that have not supplied the package registry retain their
            // existing path, but the key includes targetTemplateId and the request is still
            // idempotent. Package renders never enter this legacy branch.
            if (audioProfile != null && rotationAssignment == null) {
                listener?.onProgress(RenderProgress(RenderStage.AUDIO_DECODE, 20, "Sélection et décodage piste musicale"))
                val globalCatalog = GlobalMusicCatalog.load(context, GlobalMusicCatalog.findFallbackAssetRoot(request.resourcesDir))
                val cycleStore = SharedMusicRotationStore(context, request.rotationDbFile)
                legacyMusicStore = cycleStore
                val legacyRunId = "${effectiveRequest.targetTemplateId}:${effectiveRequest.creationId.ifBlank { preFlight.runId }}"
                legacyMusicTarget = effectiveRequest.targetTemplateId
                legacyMusicCreation = effectiveRequest.creationId.ifBlank { preFlight.runId }
                legacyMusicRequest = effectiveRequest.requestId.ifBlank { legacyRunId }
                legacyMusicReservationId = legacyRunId
                val reservation = cycleStore.reserve(
                    targetTemplateId = legacyMusicTarget!!,
                    creationId = legacyMusicCreation!!,
                    requestId = legacyMusicRequest!!,
                    catalogHash = globalCatalog.catalogHash,
                    songNumbers = globalCatalog.tracks.map { it.number }
                )
                val selectedSong = globalCatalog.tracks.firstOrNull { it.number == reservation.trackNumber }
                    ?: throw IllegalStateException("La piste réservée ${reservation.trackNumber} n'existe pas dans le catalogue global")
                val (track, trackFile) = globalCatalog.materialize(
                    context, selectedSong, File(workDir, "legacy_music"), legacyRunId,
                    plan.durationSec, GlobalMusicCatalog.findFallbackAssetRoot(request.resourcesDir)
                )
                selectedTrackNumber = track.number
                selectedTrackCredit = track.credit
                selectedMusicTrackFile = trackFile
                mixConfig = mixConfig.copy(
                    sourceMusicLufs = track.preMeasuredLufs ?: mixConfig.sourceMusicLufs,
                    sourceMusicTruePeakDbtp = track.preMeasuredTruePeakDbtp ?: mixConfig.sourceMusicTruePeakDbtp,
                    targetLufs = track.targetLufs ?: mixConfig.targetLufs,
                    truePeakMaxDbtp = track.truePeakLimitDbtp ?: mixConfig.truePeakMaxDbtp ?: mixConfig.peakLimitDb,
                    peakLimitDb = track.truePeakLimitDbtp ?: mixConfig.peakLimitDb,
                    musicFadeInMs = track.fadeInMs,
                    musicFadeOutMs = track.fadeOutMs.takeIf { it > 0 } ?: mixConfig.musicFadeOutMs
                )
            } else if (rotationAssignment != null) {
                val selected = rotationAssignment!!.music
                mixConfig = mixConfig.copy(
                    sourceMusicLufs = selected.version.lufs ?: mixConfig.sourceMusicLufs,
                    sourceMusicTruePeakDbtp = selected.version.truePeakDbtp ?: mixConfig.sourceMusicTruePeakDbtp,
                    targetLufs = selected.version.targetLufs ?: mixConfig.targetLufs,
                    truePeakMaxDbtp = selected.version.trackPeakLimitDbtp ?: mixConfig.truePeakMaxDbtp ?: mixConfig.peakLimitDb,
                    peakLimitDb = selected.version.trackPeakLimitDbtp ?: mixConfig.peakLimitDb,
                    musicFadeInMs = selected.version.fadeInMs,
                    musicFadeOutMs = selected.version.fadeOutMs.takeIf { it > 0 } ?: mixConfig.musicFadeOutMs
                )
            }

            // Package rotation already decoded PCM inside the same-version alternative loop.
            // The legacy path keeps its existing single-source decode because it has no
            // GlobalMusicCatalog stableTrackId alternative set.
            if (musicPcmFile == null) {
                selectedMusicTrackFile?.let { source ->
                    musicPcmFile = File(workDir, "music_48k_stereo.pcm")
                    PcmTrackDecoder.decodeTo48kStereoPcm(
                        sourceFile = source,
                        destPcmFile = musicPcmFile!!,
                        sourceStartSec = 0.0,
                        targetSampleRate = config.audioSampleRateHz,
                        targetChannels = config.audioChannels,
                        maxDurationSec = plan.durationSec + 2.0
                    )
                }
            }

            val tempMp4 = File(workDir, "export_tmp.mp4")
            val pipeline = Media3RenderPipeline(context, config)
            activePipeline = pipeline
            listener?.onProgress(RenderProgress(RenderStage.VIDEO_RENDER, 30, "Rendu vidéo Media3 en cours"))
            val device = RenderProfileSelector.readDevice(context, plan.width, plan.height, plan.fps)
            val chosenProfile = RenderProfileSelector.select(device, config.lowRamThresholdMb)
            var lastPercent = 30
            val report = RenderProfileRetry.run(
                start = profileMemory.begin(chosenProfile),
                canRetry = { !pipeline.wasCancelled && isTechnicalRenderFailure(it) },
                onRetry = profileMemory::retry
            ) { profile ->
                tempMp4.delete()
                val usedHardware = pipeline.execute(
                    plan = plan,
                    preFlight = preFlight,
                    responses = effectiveRequest.responses,
                    resourcesDir = effectiveRequest.montageFontsDir,
                    musicPcmFile = musicPcmFile,
                    mixConfig = mixConfig,
                    tempMp4Out = tempMp4,
                    onProgressPercent = { pct ->
                        // A second attempt never makes the merchant's progress go backwards.
                        lastPercent = maxOf(lastPercent, 30 + (pct * 58) / 100)
                        listener?.onProgress(RenderProgress(RenderStage.VIDEO_RENDER, lastPercent, "Encodage MP4 ($pct%)"))
                    },
                    layeredMontageSpec = effectiveRequest.layeredMontageSpec,
                    profile = profile
                )

                listener?.onProgress(RenderProgress(RenderStage.POST_VERIFY, maxOf(lastPercent, 88), "Vérification du MP4 produit"))
                lastPercent = maxOf(lastPercent, 88)
                PostRenderVerifier.verifyAndBuildReport(
                    mp4File = tempMp4,
                    plan = plan,
                    preFlight = preFlight,
                    config = config,
                    priceDisplayed = !effectiveRequest.responses["prix"].isNullOrBlank(),
                    usedHardwareEncoder = usedHardware,
                    renderDurationMs = System.currentTimeMillis() - startMs,
                    profile = profile
                )
            }
            profileMemory.succeeded(chosenProfile)
            if (effectiveRequest.templateId == "BEAUTE-T2") {
                val telemetry = pipeline.lastAudioMixTelemetry
                    ?: throw IllegalStateException("Beauté T2 ne dispose pas des métriques du mix voix/musique")
                require(telemetry.sampleRateHz == 48_000 && telemetry.channels == 2 &&
                    telemetry.totalDuckingHops > 0L) { // A merchant may film without speaking.
                    "Métriques de mix Beauté T2 incomplètes"
                }
                File(effectiveRequest.outputDir, "audio-mix-telemetry.json").writeText(telemetry.toJson().toString(2))
            }

            listener?.onProgress(RenderProgress(RenderStage.FINALIZE, 96, "Finalisation atomique"))
            val finalFileName = "Film.mp4"
            val finalMp4 = File(effectiveRequest.outputDir, finalFileName)
            if (finalMp4.exists()) finalMp4.delete()
            if (!tempMp4.renameTo(finalMp4)) tempMp4.copyTo(finalMp4, overwrite = true)
            require(finalMp4.isFile && finalMp4.length() > 0L) { "MP4 final absent après finalisation" }

            val result = RenderResult(
                templateId = plan.templateId,
                templateVersion = plan.version,
                runId = preFlight.runId,
                outputFileName = finalFileName,
                outputPath = finalMp4.absolutePath,
                sha256 = report.videoSha256,
                musicId = selectedTrackNumber,
                musicCredit = selectedTrackCredit,
                rotationMetadata = effectiveRequest.rotationMetadata
            )
            File(effectiveRequest.outputDir, "resultat.json").writeText(result.toSchemaResultJson().toString(2))
            File(effectiveRequest.outputDir, "resultat.audit.json").writeText(result.toJson().toString(2))
            File(effectiveRequest.outputDir, "controle.json").writeText(report.toJson().toString(2))
            effectiveRequest.rotationMetadata?.let {
                File(effectiveRequest.outputDir, "rotation.json").writeText(it.toJson().toString(2))
            }
            if (musicAlternativeAttempts.isNotEmpty()) {
                val attemptJson = JSONObject().apply {
                    put("stableTrackId", rotationAssignment?.music?.stableTrackId ?: "")
                    put("selectedVersionSha256", rotationAssignment?.music?.version?.sha256 ?: "")
                    put("attempts", JSONArray().apply {
                        musicAlternativeAttempts.forEach { attempt ->
                            put(JSONObject().apply {
                                put("versionSha256", attempt.versionSha256)
                                put("materializedAndShaVerified", attempt.materializedAndShaVerified)
                                put("pcmDecoded", attempt.pcmDecoded)
                                attempt.failure?.let { put("failure", it) }
                            })
                        }
                    })
                }
                File(effectiveRequest.outputDir, "music-alternative-attempts.json")
                    .writeText(attemptJson.toString(2))
            }
            selectedTrackCredit?.let { File(effectiveRequest.outputDir, "CREDITS.txt").writeText(it) }

            // The durable SQLite transaction is the last step: verified MP4, verifier report,
            // audit result and private result path all exist before either cursor advances.
            rotationAssignment?.let { assignment ->
                rotationCoordinator!!.commitAfterVerifiedRender(
                    assignment = assignment,
                    resultSha256 = report.videoSha256,
                    fourValidatedTakeIds = effectiveRequest.fourValidatedTakeIds
                )
                rotationCommitted = true
                runCatching {
                    rotationCoordinator.usage(assignment)?.let { usage ->
                        File(effectiveRequest.outputDir, "rotation-memoire.json").writeText(JSONObject().apply {
                            put("montageCycle", usage.montage.number)
                            put("montagesUsed", JSONArray(usage.montage.used))
                            put("nextMontage", usage.nextMontage)
                            put("musicCycle", usage.music.number)
                            put("songsUsed", JSONArray(usage.music.used))
                            put("songsUnreadable", JSONArray(usage.music.skipped))
                            put("nextSong", usage.nextMusic)
                        }.toString(2))
                    }
                }
            }
            if (legacyMusicReservationId != null) {
                val globalCatalog = GlobalMusicCatalog.load(context, GlobalMusicCatalog.findFallbackAssetRoot(request.resourcesDir))
                legacyMusicStore!!.commit(
                    targetTemplateId = legacyMusicTarget!!,
                    creationId = legacyMusicCreation!!,
                    requestId = legacyMusicRequest!!,
                    catalogHash = globalCatalog.catalogHash,
                    songNumbers = globalCatalog.tracks.map { it.number },
                    trackNumber = selectedTrackNumber!!
                )
                legacyMusicReservationId = null
            }

            listener?.onProgress(RenderProgress(RenderStage.FINALIZE, 100, "Rendu terminé"))
            val outcome = RenderOutcome.Success(result, report)
            listener?.onCompleted(outcome)
            return outcome
        } catch (e: MontageRotationCoverageException) {
            runCatching {
                request.outputDir.mkdirs()
                File(request.outputDir, "montage-rotation-coverage-block.json")
                    .writeText(e.coverage.toJson().toString(2))
            }
            return fail(request.outputDir, "MONTAGE_ROTATION", e.code, e.message ?: e.code, listener)
        } catch (e: MusicAlternativeExhaustedException) {
            writeMusicAlternativeFailure(request.outputDir, e)
            return fail(
                request.outputDir,
                "AUDIO_DECODE",
                "MUSIC_PCM_ALTERNATIVES_EXHAUSTED",
                e.message ?: "MUSIC_PCM_ALTERNATIVES_EXHAUSTED",
                listener,
                causeClass = e.cause?.javaClass?.name,
                causeChain = e.attempts.joinToString(" | ") { attempt ->
                    "${attempt.versionSha256}:materialized=${attempt.materializedAndShaVerified},pcm=${attempt.pcmDecoded},failure=${attempt.failure ?: "PASS"}"
                }
            )
        } catch (e: MusicPoolBlockedException) {
            return fail(request.outputDir, "MUSIC_ROTATION", e.code, e.message ?: e.code, listener)
        } catch (e: UnsupportedCapabilityException) {
            return fail(request.outputDir, "CAPABILITY_CHECK", "UNSUPPORTED_CAPABILITY", e.message ?: "Capacité non supportée", listener)
        } catch (e: PreFlightException) {
            return fail(request.outputDir, "PREFLIGHT", e.code, e.message ?: "Erreur pré-vol", listener)
        } catch (e: ExportVerificationException) {
            return fail(request.outputDir, "POST_VERIFY", e.code, e.message ?: "Erreur post-vérification", listener)
        } catch (e: InterruptedException) {
            return fail(request.outputDir, "VIDEO_RENDER", "RENDER_CANCELLED", e.message ?: "Rendu annulé", listener)
        } catch (t: Throwable) {
            return failFromThrowable(request.outputDir, t, listener)
        } finally {
            if (!rotationCommitted) rotationCoordinator?.release(rotationAssignment)
            if (legacyMusicReservationId != null) {
                runCatching {
                    legacyMusicStore?.release(legacyMusicTarget!!, legacyMusicCreation!!)
                }
            }
            legacyMusicStore?.close()
            rotationCoordinator?.close()
            activePipeline = null
            profileMemory.end()
            workDir.deleteRecursively()
        }
    }

    private fun writeMusicAlternativeFailure(
        outputDir: File,
        failure: MusicAlternativeExhaustedException
    ) {
        runCatching {
            outputDir.mkdirs()
            val json = JSONObject().apply {
                put("stableTrackId", failure.stableTrackId)
                put("status", "MUSIC_PCM_ALTERNATIVES_EXHAUSTED")
                put("attempts", JSONArray().apply {
                    failure.attempts.forEach { attempt ->
                        put(JSONObject().apply {
                            put("versionSha256", attempt.versionSha256)
                            put("materializedAndShaVerified", attempt.materializedAndShaVerified)
                            put("pcmDecoded", attempt.pcmDecoded)
                            attempt.failure?.let { put("failure", it) }
                        })
                    }
                })
            }
            File(outputDir, "music-alternative-attempts.json").writeText(json.toString(2))
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun isTechnicalRenderFailure(failure: Throwable): Boolean =
        failure is ExportException || failure is ExportVerificationException || failure is OutOfMemoryError

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun failFromThrowable(
        outputDir: File,
        t: Throwable,
        listener: RenderListener?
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
            append(" | stack=")
            cur = t
            depth = 0
            while (cur != null && depth < 6) {
                if (depth > 0) append(" || ")
                append(cur.javaClass.simpleName).append("[")
                append(cur.stackTrace.take(8).joinToString(" <- ") { frame ->
                    "${frame.className}.${frame.methodName}(${frame.fileName}:${frame.lineNumber})"
                })
                append("]")
                cur = cur.cause
                depth++
            }
        }
        return fail(
            outputDir = outputDir,
            stage = stage,
            code = code,
            message = t.message ?: "Erreur interne moteur",
            listener = listener,
            errorCode = exportCode,
            causeClass = t.cause?.javaClass?.name,
            causeChain = chain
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
        causeChain: String? = null
    ): RenderOutcome.Failure {
        val err = RenderError(
            stage = stage,
            code = code,
            message = message,
            errorCode = errorCode,
            causeClass = causeClass,
            causeChain = causeChain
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

    private fun sweepOrphanedTempDirs(outputDir: File) {
        if (!outputDir.exists()) return
        outputDir.listFiles()?.filter { it.isDirectory && it.name.startsWith(".vitrine_work_") }?.forEach {
            it.deleteRecursively()
        }
    }
}
