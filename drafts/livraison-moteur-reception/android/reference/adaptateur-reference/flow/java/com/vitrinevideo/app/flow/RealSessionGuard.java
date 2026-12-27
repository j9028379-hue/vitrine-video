package com.vitrinevideo.app.flow;

import com.vitrinevideo.engine.capture.CaptureDurationPolicy;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.capture.SceneCaptureValidationError;
import com.vitrinevideo.engine.capture.SceneCaptureValidationSnapshot;
import com.vitrinevideo.engine.capture.SceneCaptureValidator;
import com.vitrinevideo.engine.capture.SceneRecordingStatus;
import com.vitrinevideo.engine.form.TemplateFormValidationException;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J^\u0010\u0004\u001a \u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u0006\u0012\n\u0012\b\u0012\u0004\u0012\u00020\t0\b0\u00052\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u00072\u0012\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u00070\u00062\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\b¨\u0006\u0012"}, d2 = {"Lcom/vitrinevideo/app/flow/RealSessionGuard;", "", "<init>", "()V", "verifyAndBuildDescriptors", "Lkotlin/Pair;", "", "", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "mode", "Lcom/vitrinevideo/app/flow/AppExecutionMode;", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "sessionId", "responses", "takes", "Lcom/vitrinevideo/app/flow/CapturedSceneTake;", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class RealSessionGuard {
    public static final RealSessionGuard INSTANCE = new RealSessionGuard();

    private RealSessionGuard() {
    }

    public final Pair<Map<String, String>, List<SceneCaptureDescriptor>> verifyAndBuildDescriptors(AppExecutionMode mode, LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<CapturedSceneTake> takes) throws IOException {
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(takes, "takes");
        if (mode != AppExecutionMode.REAL_APPLICATION) {
            throw new RealSessionViolationException("INVALID_MODE_FOR_PRODUCTION_FLOW", "Le parcours commercial exige AppExecutionMode.REAL_APPLICATION.");
        }
        try {
            Map<String, String> mapValidateAgainstPackage = MockupResponseMapper.INSTANCE.validateAgainstPackage(pkg, responses);
            List<SceneSpec> scenes = pkg.getRenderPlan().getScenes();
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(scenes, 10));
            Iterator<T> it = scenes.iterator();
            while (it.hasNext()) {
                arrayList.add(((SceneSpec) it.next()).getId());
            }
            ArrayList arrayList2 = arrayList;
            List<CapturedSceneTake> list = takes;
            LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(list, 10)), 16));
            for (Object obj : list) {
                linkedHashMap.put(((CapturedSceneTake) obj).getSceneId(), obj);
            }
            if (!Intrinsics.areEqual(linkedHashMap.keySet(), CollectionsKt.toSet(arrayList2)) || takes.size() != arrayList2.size()) {
                throw new RealSessionViolationException("INCOMPLETE_SCENES", "Toutes les scènes (" + arrayList2 + ") doivent être filmées et validées avant le montage.");
            }
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();
            ArrayList arrayList3 = new ArrayList();
            for (SceneSpec sceneSpec : pkg.getRenderPlan().getScenes()) {
                CapturedSceneTake capturedSceneTake = (CapturedSceneTake) MapsKt.getValue(linkedHashMap, sceneSpec.getId());
                if (capturedSceneTake.getSource() != CaptureSource.CAMERAX_REAL) {
                    throw new RealSessionViolationException("SYNTHETIC_SCENE_REJECTED", "La scène " + sceneSpec.getId() + " ne provient pas de la caméra réelle CameraX.");
                }
                if (!capturedSceneTake.getValidatedByMerchant()) {
                    throw new RealSessionViolationException("SCENE_NOT_VALIDATED", "La scène " + sceneSpec.getId() + " n'a pas été acceptée par le commerçant.");
                }
                File file = new File(capturedSceneTake.getFilePath());
                if (!file.exists() || !file.isFile() || file.length() == 0 || !file.canRead()) {
                    throw new RealSessionViolationException("CAPTURE_FILE_UNAVAILABLE", "Vidéo introuvable ou illisible pour " + sceneSpec.getId() + " (" + capturedSceneTake.getFilePath() + ").");
                }
                String canonicalPath = file.getCanonicalPath();
                Intrinsics.checkNotNull(canonicalPath);
                if (!linkedHashSet.add(canonicalPath)) {
                    throw new RealSessionViolationException("DUPLICATE_SCENE_FILE", "Chaque scène doit avoir sa propre prise vidéo (" + sceneSpec.getId() + ").");
                }
                if (!StringsKt.isBlank(capturedSceneTake.getSha256())) {
                    String lowerCase = capturedSceneTake.getSha256().toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                    if (linkedHashSet2.add(lowerCase)) {
                        SceneCaptureValidationError sceneCaptureValidationErrorValidate = SceneCaptureValidator.INSTANCE.validate(new SceneCaptureValidationSnapshot(sceneSpec.getId(), capturedSceneTake.getFilePath(), file.exists(), file.canRead(), file.length() > 0, capturedSceneTake.getDurationUs(), capturedSceneTake.getWidth(), capturedSceneTake.getHeight(), capturedSceneTake.getRotation(), capturedSceneTake.getWidth() > 0 && capturedSceneTake.getHeight() > 0, capturedSceneTake.getAudioPresent(), capturedSceneTake.getSha256(), Boolean.valueOf(capturedSceneTake.getSource() == CaptureSource.CAMERAX_REAL), false, 8192, null), CaptureDurationPolicy.INSTANCE.requiredDurationUs(sceneSpec, pkg.getRenderPlan().getFps()), CaptureDurationPolicy.INSTANCE.allowsFrozenTail(sceneSpec));
                        if (sceneCaptureValidationErrorValidate != null) {
                            throw new RealSessionViolationException(sceneCaptureValidationErrorValidate.getCode(), sceneCaptureValidationErrorValidate.getMessage());
                        }
                        String templateId = pkg.getTemplateId();
                        String version = pkg.getVersion();
                        String id = sceneSpec.getId();
                        String filePath = capturedSceneTake.getFilePath();
                        long durationUs = capturedSceneTake.getDurationUs();
                        int width = capturedSceneTake.getWidth();
                        int height = capturedSceneTake.getHeight();
                        int rotation = capturedSceneTake.getRotation();
                        boolean audioPresent = capturedSceneTake.getAudioPresent();
                        Map<String, String> map = mapValidateAgainstPackage;
                        String lowerCase2 = capturedSceneTake.getSha256().toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                        arrayList3.add(new SceneCaptureDescriptor(sessionId, templateId, version, id, filePath, durationUs, width, height, rotation, audioPresent, lowerCase2, SceneRecordingStatus.COMPLETED, true, capturedSceneTake.getRecordedAtEpochMs()));
                        linkedHashSet = linkedHashSet;
                        linkedHashSet2 = linkedHashSet2;
                        linkedHashMap = linkedHashMap;
                        mapValidateAgainstPackage = map;
                    }
                }
                throw new RealSessionViolationException("INVALID_OR_DUPLICATE_HASH", "Empreinte SHA-256 manquante ou dupliquée pour " + sceneSpec.getId() + ".");
            }
            return TuplesKt.to(mapValidateAgainstPackage, arrayList3);
        } catch (TemplateFormValidationException e) {
            String code = e.getCode();
            String message = e.getMessage();
            if (message == null) {
                message = "Réponses commerciales incomplètes";
            }
            throw new RealSessionViolationException(code, message);
        }
    }
}
