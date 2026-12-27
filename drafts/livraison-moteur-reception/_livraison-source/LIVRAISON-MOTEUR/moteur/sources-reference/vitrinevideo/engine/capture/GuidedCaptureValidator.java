package com.vitrinevideo.engine.capture;

import android.os.StatFs;
import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.api.CaptureClip;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderRequest;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J.\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u00052\u0006\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r¨\u0006\u000e"}, d2 = {"Lcom/vitrinevideo/engine/capture/GuidedCaptureValidator;", "", "<init>", "()V", "validateAndMap", "Lkotlin/Pair;", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "Lcom/vitrinevideo/engine/api/RenderRequest;", "session", "Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "probe", "Lcom/vitrinevideo/engine/capture/VideoMetadataProbe;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GuidedCaptureValidator {
    public static final GuidedCaptureValidator INSTANCE = new GuidedCaptureValidator();

    private GuidedCaptureValidator() {
    }

    public static /* synthetic */ Pair validateAndMap$default(GuidedCaptureValidator guidedCaptureValidator, GuidedCaptureSession guidedCaptureSession, EngineConfig engineConfig, VideoMetadataProbe videoMetadataProbe, int i, Object obj) {
        GuidedCaptureValidator guidedCaptureValidator2;
        GuidedCaptureSession guidedCaptureSession2;
        AndroidMediaExtractorProbe androidMediaExtractorProbe;
        EngineConfig engineConfig2 = (i & 2) != 0 ? new EngineConfig(0L, 0, 0, false, false, false, 0, 0, 0, 0, AudioStats.AUDIO_AMPLITUDE_NONE, false, 4095, null) : engineConfig;
        if ((i & 4) != 0) {
            androidMediaExtractorProbe = AndroidMediaExtractorProbe.INSTANCE;
            guidedCaptureValidator2 = guidedCaptureValidator;
            guidedCaptureSession2 = guidedCaptureSession;
        } else {
            guidedCaptureValidator2 = guidedCaptureValidator;
            guidedCaptureSession2 = guidedCaptureSession;
            androidMediaExtractorProbe = videoMetadataProbe;
        }
        return guidedCaptureValidator2.validateAndMap(guidedCaptureSession2, engineConfig2, androidMediaExtractorProbe);
    }

    public final Pair<RenderPlan, RenderRequest> validateAndMap(GuidedCaptureSession session, EngineConfig config, VideoMetadataProbe probe) {
        Object objM792constructorimpl;
        Intrinsics.checkNotNullParameter(session, "session");
        Intrinsics.checkNotNullParameter(config, "config");
        Intrinsics.checkNotNullParameter(probe, "probe");
        if (!session.getPermissions().getCameraGranted()) {
            throw new GuidedCaptureValidationException("CAMERA_PERMISSION_DENIED", "Permission caméra refusée : impossible d'enregistrer ou de valider les scènes.", null, 4, null);
        }
        if (!session.getPermissions().getMicrophoneGranted()) {
            throw new GuidedCaptureValidationException("MICROPHONE_PERMISSION_DENIED", "Permission microphone refusée : l'audio des prises ne peut pas être capturé.", null, 4, null);
        }
        if (session.getSessionState() == CaptureSessionState.INTERRUPTED) {
            List<SceneCaptureDescriptor> captures = session.getCaptures();
            ArrayList arrayList = new ArrayList();
            for (Object obj : captures) {
                if (((SceneCaptureDescriptor) obj).getRecordingStatus() == SceneRecordingStatus.COMPLETED) {
                    arrayList.add(obj);
                }
            }
            ArrayList arrayList2 = arrayList;
            ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList2, 10));
            Iterator it = arrayList2.iterator();
            while (it.hasNext()) {
                arrayList3.add(((SceneCaptureDescriptor) it.next()).getSceneId());
            }
            throw new GuidedCaptureValidationException("SESSION_INTERRUPTED", "Session de capture interrompue ; reprise requise à partir des scènes manquantes.", arrayList3);
        }
        RenderPlan preparsedPlan = session.getPreparsedPlan();
        if (preparsedPlan == null) {
            preparsedPlan = UniversalJsonInterpreter.parsePartition$default(UniversalJsonInterpreter.INSTANCE, session.getPartitionJsonFile(), null, 2, null);
        }
        RenderPlan renderPlan = preparsedPlan;
        if (!Intrinsics.areEqual(session.getTemplateId(), renderPlan.getTemplateId())) {
            throw new GuidedCaptureValidationException("TEMPLATE_MISMATCH", "Gabarit session (" + session.getTemplateId() + ") != partition (" + renderPlan.getTemplateId() + ")", null, 4, null);
        }
        session.getOutputDir().mkdirs();
        try {
            Result.Companion companion = Result.INSTANCE;
            GuidedCaptureValidator guidedCaptureValidator = this;
            objM792constructorimpl = Result.m792constructorimpl(Long.valueOf(new StatFs(session.getOutputDir().getAbsolutePath()).getAvailableBytes()));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = 0L;
        }
        long jLongValue = ((Number) objM792constructorimpl).longValue();
        if (jLongValue <= 0) {
            jLongValue = session.getOutputDir().getUsableSpace();
        }
        if (jLongValue < config.getMinFreeStorageBytes()) {
            long j = 1048576;
            throw new GuidedCaptureValidationException("INSUFFICIENT_STORAGE", "Espace de stockage insuffisant (" + (jLongValue / j) + " Mo libres < " + (config.getMinFreeStorageBytes() / j) + " Mo)", null, 4, null);
        }
        List<SceneCaptureDescriptor> captures2 = session.getCaptures();
        LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(captures2, 10)), 16));
        for (Object obj2 : captures2) {
            linkedHashMap.put(((SceneCaptureDescriptor) obj2).getSceneId(), obj2);
        }
        ArrayList arrayList4 = new ArrayList();
        for (SceneSpec sceneSpec : renderPlan.getScenes()) {
            SceneCaptureDescriptor sceneCaptureDescriptor = (SceneCaptureDescriptor) linkedHashMap.get(sceneSpec.getId());
            if (sceneCaptureDescriptor == null) {
                throw new GuidedCaptureValidationException("SCENE_MISSING", "Scène manquante dans la session : " + sceneSpec.getId(), null, 4, null);
            }
            if (!Intrinsics.areEqual(sceneCaptureDescriptor.getSessionId(), session.getSessionId())) {
                throw new GuidedCaptureValidationException("SESSION_ID_MISMATCH", "Capture " + sceneSpec.getId() + " appartient à une autre session (" + sceneCaptureDescriptor.getSessionId() + ")", null, 4, null);
            }
            if (sceneCaptureDescriptor.getRecordingStatus() != SceneRecordingStatus.COMPLETED) {
                throw new GuidedCaptureValidationException("RECORDING_INTERRUPTED", "Enregistrement non terminé pour " + sceneSpec.getId() + " (état=" + sceneCaptureDescriptor.getRecordingStatus() + ")", null, 4, null);
            }
            File file = new File(sceneCaptureDescriptor.getLocalVideoPath());
            if (!file.exists() || file.length() == 0) {
                throw new GuidedCaptureValidationException("CORRUPT_FILE", "Fichier vidéo absent ou vide pour " + sceneSpec.getId() + ": " + sceneCaptureDescriptor.getLocalVideoPath(), null, 4, null);
            }
            ProbedMediaMetadata probedMediaMetadataProbe = probe.probe(file);
            if (probedMediaMetadataProbe == null) {
                throw new GuidedCaptureValidationException("CORRUPT_FILE", "Fichier vidéo illisible ou conteneur MP4 corrompu pour " + sceneSpec.getId(), null, 4, null);
            }
            if (!probedMediaMetadataProbe.getHasVideo() || probedMediaMetadataProbe.getWidth() <= 0 || probedMediaMetadataProbe.getHeight() <= 0) {
                throw new GuidedCaptureValidationException("CORRUPT_FILE", "Aucune piste vidéo exploitable dans " + sceneSpec.getId(), null, 4, null);
            }
            long jRequiredDurationUs = CaptureDurationPolicy.INSTANCE.requiredDurationUs(sceneSpec, renderPlan.getFps());
            boolean zAllowsFrozenTail = CaptureDurationPolicy.INSTANCE.allowsFrozenTail(sceneSpec);
            long durationUs = probedMediaMetadataProbe.getDurationUs() > 0 ? probedMediaMetadataProbe.getDurationUs() : sceneCaptureDescriptor.getDurationUs();
            if (!zAllowsFrozenTail && (durationUs <= 0 || durationUs + CaptureDurationPolicy.DURATION_TOLERANCE_US < jRequiredDurationUs)) {
                long j2 = 1000;
                throw new GuidedCaptureValidationException("INSUFFICIENT_DURATION", "Durée insuffisante pour " + sceneSpec.getId() + " (" + (durationUs / j2) + " ms < " + (jRequiredDurationUs / j2) + " ms)", null, 4, null);
            }
            arrayList4.add(new CaptureClip(sceneSpec.getId(), file, !StringsKt.isBlank(sceneCaptureDescriptor.getSha256()) ? sceneCaptureDescriptor.getSha256() : PreFlightValidator.INSTANCE.sha256File(file), sceneCaptureDescriptor.getValidatedByMerchant(), sceneCaptureDescriptor.getSessionId()));
        }
        return TuplesKt.to(renderPlan, new RenderRequest(session.getTemplateId(), session.getTemplateVersion(), session.getPartitionJsonFile(), session.getAudioProfileJsonFile(), session.getResourcesDir(), session.getResponses(), arrayList4, session.getVisitedScreens(), session.getExpectedScreenCount(), session.getOutputDir(), session.getRotationDbFile(), session.getManifestJsonFile(), null, session.getSessionId(), session.getRejectedPreviousSessionIds(), session.getRejectedPreviousCaptureSha256s(), session.getPreparsedPlan(), session.getPreparsedAudioProfile(), 4096, null));
    }
}
