package com.vitrinevideo.engine.form;

import com.vitrinevideo.engine.capture.CaptureDurationPolicy;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.capture.SceneRecordingStatus;
import com.vitrinevideo.engine.interpreter.BeautyT1ContractParser;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: TemplateJobAssembler.kt */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010$\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0082\u0001\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u000b2\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\r2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00102\u000e\b\u0002\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00130\r2\b\b\u0002\u0010\u0014\u001a\u00020\u00152\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\t0\u00172\u000e\b\u0002\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\t0\u0017J.\u0010\u0019\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u000b2\u0006\u0010\u0006\u001a\u00020\u00072\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\t0\u000bJ.\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u000e0\r2\u0006\u0010\u0006\u001a\u00020\u00072\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\r2\n\b\u0002\u0010\u001b\u001a\u0004\u0018\u00010\t¨\u0006\u001c"}, d2 = {"Lcom/vitrinevideo/engine/form/TemplateJobAssembler;", "", "<init>", "()V", "assemble", "Lcom/vitrinevideo/engine/form/AssembledTemplateJob;", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "sessionId", "", "rawResponses", "", "captures", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "outputDir", "Ljava/io/File;", "rotationDbFile", "visitedScreens", "", "permissions", "Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;", "rejectedPreviousSessionIds", "", "rejectedPreviousCaptureSha256s", "validateResponses", "validateCaptures", "expectedSessionId", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplateJobAssembler {
    public static final TemplateJobAssembler INSTANCE = new TemplateJobAssembler();

    private TemplateJobAssembler() {
    }

    /* JADX WARN: Removed duplicated region for block: B:58:0x0211  */
    /* JADX WARN: Removed duplicated region for block: B:70:0x02b7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.form.AssembledTemplateJob assemble(com.vitrinevideo.engine.pkg.LoadedTemplatePackage r29, java.lang.String r30, java.util.Map<java.lang.String, java.lang.String> r31, java.util.List<com.vitrinevideo.engine.capture.SceneCaptureDescriptor> r32, java.io.File r33, java.io.File r34, java.util.List<java.lang.Integer> r35, com.vitrinevideo.engine.capture.CapturePermissionsSnapshot r36, java.util.Set<java.lang.String> r37, java.util.Set<java.lang.String> r38) throws org.json.JSONException, java.security.NoSuchAlgorithmException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 750
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.form.TemplateJobAssembler.assemble(com.vitrinevideo.engine.pkg.LoadedTemplatePackage, java.lang.String, java.util.Map, java.util.List, java.io.File, java.io.File, java.util.List, com.vitrinevideo.engine.capture.CapturePermissionsSnapshot, java.util.Set, java.util.Set):com.vitrinevideo.engine.form.AssembledTemplateJob");
    }

    public final Map<String, String> validateResponses(LoadedTemplatePackage pkg, Map<String, String> rawResponses) {
        Set<String> requiredResponses;
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(rawResponses, "rawResponses");
        Set<String> setKeys = pkg.getFormSpec().keys();
        RenderJobSchemaConstraints jobSchemaConstraints = pkg.getJobSchemaConstraints();
        if (jobSchemaConstraints != null && !jobSchemaConstraints.getAllowedResponseKeys().isEmpty()) {
            setKeys = jobSchemaConstraints.getAllowedResponseKeys();
        }
        if (jobSchemaConstraints != null && !jobSchemaConstraints.getAdditionalResponsesAllowed()) {
            for (String str : rawResponses.keySet()) {
                if (!setKeys.contains(str)) {
                    throw new TemplateFormValidationException("UNKNOWN_RESPONSE_KEY", "Clé de réponse non autorisée par schemas/render-job.json: '" + str + "'");
                }
            }
        }
        Set setCreateSetBuilder = SetsKt.createSetBuilder();
        setCreateSetBuilder.addAll(pkg.getFormSpec().requiredKeys());
        if (jobSchemaConstraints != null && (requiredResponses = jobSchemaConstraints.getRequiredResponses()) != null) {
            setCreateSetBuilder.addAll(requiredResponses);
        }
        Set setBuild = SetsKt.build(setCreateSetBuilder);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        List<TemplateFormQuestion> questions = pkg.getFormSpec().getQuestions();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(questions, 10));
        Iterator<T> it = questions.iterator();
        while (it.hasNext()) {
            arrayList.add(((TemplateFormQuestion) it.next()).getKey());
        }
        for (String str2 : CollectionsKt.distinct(CollectionsKt.plus((Collection) arrayList, (Iterable) setKeys))) {
            String str3 = rawResponses.get(str2);
            if (setBuild.contains(str2) && (str3 == null || StringsKt.isBlank(str3))) {
                throw new TemplateFormValidationException("MISSING_REQUIRED_RESPONSE", "Réponse obligatoire absente ou vide pour le champ '" + str2 + "'");
            }
            LinkedHashMap linkedHashMap2 = linkedHashMap;
            if (str3 == null) {
                str3 = "";
            }
            linkedHashMap2.put(str2, str3);
        }
        return linkedHashMap;
    }

    public static /* synthetic */ List validateCaptures$default(TemplateJobAssembler templateJobAssembler, LoadedTemplatePackage loadedTemplatePackage, List list, String str, int i, Object obj) {
        if ((i & 4) != 0) {
            str = null;
        }
        return templateJobAssembler.validateCaptures(loadedTemplatePackage, list, str);
    }

    public final List<SceneCaptureDescriptor> validateCaptures(LoadedTemplatePackage pkg, List<SceneCaptureDescriptor> captures, String expectedSessionId) throws NoSuchAlgorithmException, IOException {
        Regex regex;
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(captures, "captures");
        List<SceneSpec> scenes = pkg.getRenderPlan().getScenes();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(scenes, 10));
        Iterator<T> it = scenes.iterator();
        while (it.hasNext()) {
            arrayList.add(((SceneSpec) it.next()).getId());
        }
        ArrayList arrayList2 = arrayList;
        RenderJobSchemaConstraints jobSchemaConstraints = pkg.getJobSchemaConstraints();
        List<String> requiredSceneIds = jobSchemaConstraints != null ? jobSchemaConstraints.getRequiredSceneIds() : null;
        if (requiredSceneIds == null) {
            requiredSceneIds = CollectionsKt.emptyList();
        }
        if (!requiredSceneIds.isEmpty() && !Intrinsics.areEqual(requiredSceneIds, arrayList2)) {
            throw new TemplateFormValidationException("SCHEMA_SCENE_MISMATCH", "Scènes du schéma (" + requiredSceneIds + ") != partition (" + arrayList2 + ")");
        }
        List<SceneCaptureDescriptor> list = captures;
        LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(list, 10)), 16));
        for (Object obj : list) {
            linkedHashMap.put(((SceneCaptureDescriptor) obj).getSceneId(), obj);
        }
        if (captures.size() == arrayList2.size() && (Intrinsics.areEqual(CollectionsKt.toList(linkedHashMap.keySet()), arrayList2) || Intrinsics.areEqual(linkedHashMap.keySet(), CollectionsKt.toSet(arrayList2)))) {
            RenderJobSchemaConstraints jobSchemaConstraints2 = pkg.getJobSchemaConstraints();
            if (jobSchemaConstraints2 == null || (regex = jobSchemaConstraints2.getSha256Regex()) == null) {
                regex = new Regex("^[0-9a-f]{64}$");
            }
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();
            ArrayList arrayList3 = new ArrayList();
            for (SceneSpec sceneSpec : pkg.getRenderPlan().getScenes()) {
                SceneCaptureDescriptor sceneCaptureDescriptor = (SceneCaptureDescriptor) MapsKt.getValue(linkedHashMap, sceneSpec.getId());
                String str = expectedSessionId;
                if (str != null && !StringsKt.isBlank(str) && !Intrinsics.areEqual(sceneCaptureDescriptor.getSessionId(), expectedSessionId)) {
                    throw new TemplateFormValidationException("CROSS_SESSION_CAPTURE_REJECTED", "Capture " + sceneSpec.getId() + " appartient à la session " + sceneCaptureDescriptor.getSessionId() + " != " + expectedSessionId);
                }
                if (!Intrinsics.areEqual(sceneCaptureDescriptor.getTemplateId(), pkg.getTemplateId()) && !BeautyT1ContractParser.INSTANCE.isCompatiblePackageIdentity(pkg.getTemplateId(), sceneCaptureDescriptor.getTemplateId())) {
                    throw new TemplateFormValidationException("CAPTURE_TEMPLATE_MISMATCH", "Capture " + sceneSpec.getId() + " associée au gabarit " + sceneCaptureDescriptor.getTemplateId() + " != " + pkg.getTemplateId());
                }
                if (sceneCaptureDescriptor.getRecordingStatus() != SceneRecordingStatus.COMPLETED || !sceneCaptureDescriptor.getValidatedByMerchant()) {
                    throw new TemplateFormValidationException("CAPTURE_NOT_VALIDATED", "Capture " + sceneSpec.getId() + " non validée par le commerçant");
                }
                File file = new File(sceneCaptureDescriptor.getLocalVideoPath());
                if (!file.exists() || !file.isFile() || file.length() == 0 || !file.canRead()) {
                    throw new TemplateFormValidationException("CAPTURE_UNREADABLE", "Fichier capture introuvable ou illisible pour " + sceneSpec.getId() + ": " + sceneCaptureDescriptor.getLocalVideoPath());
                }
                String canonicalPath = file.getCanonicalPath();
                Intrinsics.checkNotNull(canonicalPath);
                if (!linkedHashSet2.add(canonicalPath)) {
                    throw new TemplateFormValidationException("DUPLICATE_CAPTURE_FILE", "Même fichier vidéo réutilisé pour " + sceneSpec.getId());
                }
                String strSha256File = PreFlightValidator.INSTANCE.sha256File(file);
                if (sceneCaptureDescriptor.getSha256().length() > 0 && !StringsKt.equals(sceneCaptureDescriptor.getSha256(), strSha256File, true)) {
                    throw new TemplateFormValidationException("CAPTURE_SHA_MISMATCH", "SHA-256 capture " + sceneSpec.getId() + " incohérent");
                }
                String lowerCase = strSha256File.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                if (!regex.matches(lowerCase)) {
                    throw new TemplateFormValidationException("CAPTURE_SHA_FORMAT", "Format SHA-256 invalide pour " + sceneSpec.getId() + ": " + lowerCase);
                }
                if (!linkedHashSet.add(lowerCase)) {
                    throw new TemplateFormValidationException("DUPLICATE_CAPTURE_HASH", "Même contenu vidéo détecté sur " + sceneSpec.getId());
                }
                long jRequiredDurationUs = CaptureDurationPolicy.INSTANCE.requiredDurationUs(sceneSpec, pkg.getRenderPlan().getFps());
                if (!CaptureDurationPolicy.INSTANCE.allowsFrozenTail(sceneSpec) && sceneCaptureDescriptor.getDurationUs() > 0 && sceneCaptureDescriptor.getDurationUs() + CaptureDurationPolicy.DURATION_TOLERANCE_US < jRequiredDurationUs) {
                    long j = 1000;
                    throw new TemplateFormValidationException("CAPTURE_TOO_SHORT", "Durée capture " + sceneSpec.getId() + " insuffisante (" + (sceneCaptureDescriptor.getDurationUs() / j) + " ms < " + (jRequiredDurationUs / j) + " ms)");
                }
                arrayList3.add(sceneCaptureDescriptor.copy((15357 & 1) != 0 ? sceneCaptureDescriptor.sessionId : null, (15357 & 2) != 0 ? sceneCaptureDescriptor.templateId : pkg.getTemplateId(), (15357 & 4) != 0 ? sceneCaptureDescriptor.templateVersion : null, (15357 & 8) != 0 ? sceneCaptureDescriptor.sceneId : null, (15357 & 16) != 0 ? sceneCaptureDescriptor.localVideoPath : null, (15357 & 32) != 0 ? sceneCaptureDescriptor.durationUs : 0L, (15357 & 64) != 0 ? sceneCaptureDescriptor.width : 0, (15357 & 128) != 0 ? sceneCaptureDescriptor.height : 0, (15357 & 256) != 0 ? sceneCaptureDescriptor.rotation : 0, (15357 & 512) != 0 ? sceneCaptureDescriptor.audioPresent : false, (15357 & 1024) != 0 ? sceneCaptureDescriptor.sha256 : lowerCase, (15357 & 2048) != 0 ? sceneCaptureDescriptor.recordingStatus : null, (15357 & 4096) != 0 ? sceneCaptureDescriptor.validatedByMerchant : false, (15357 & 8192) != 0 ? sceneCaptureDescriptor.recordedAtEpochMs : 0L));
            }
            return arrayList3;
        }
        ArrayList arrayList4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        Iterator<T> it2 = list.iterator();
        while (it2.hasNext()) {
            arrayList4.add(((SceneCaptureDescriptor) it2.next()).getSceneId());
        }
        throw new TemplateFormValidationException("CAPTURES_SCENE_COVERAGE_ERROR", "Captures fournies (" + arrayList4 + ") != scènes attendues (" + arrayList2 + ")");
    }
}
