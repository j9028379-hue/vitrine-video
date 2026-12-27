package com.vitrinevideo.app.flow;

import com.vitrinevideo.engine.capture.CaptureDurationPolicy;
import com.vitrinevideo.engine.capture.SceneCaptureValidationError;
import com.vitrinevideo.engine.capture.SceneCaptureValidator;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;

/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0010\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0011\u0018\u00002\u00020\u0001B!\u0012\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0006¢\u0006\u0004\b\u0007\u0010\bJ\u000e\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u0006\u0010\u001e\u001a\u00020\u001bJ\f\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020\u00140\u0003J\u000e\u0010 \u001a\u00020\u00192\u0006\u0010!\u001a\u00020\u0014J\u000e\u0010\"\u001a\u00020\u001b2\u0006\u0010!\u001a\u00020\u0014J\u000e\u0010#\u001a\u00020\u001b2\u0006\u0010$\u001a\u00020\u000fJ\u000e\u0010%\u001a\u00020\u000f2\u0006\u0010!\u001a\u00020\u0014J\u000e\u0010&\u001a\u00020\u001b2\u0006\u0010!\u001a\u00020\u0014J\u000e\u0010'\u001a\u00020\u001b2\u0006\u0010$\u001a\u00020\u000fJ\u000e\u0010(\u001a\u00020\u00192\u0006\u0010!\u001a\u00020\u0014J\u0010\u0010)\u001a\u0004\u0018\u00010\u000f2\u0006\u0010!\u001a\u00020\u0014J\f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u000f0\u0003J\u0006\u0010+\u001a\u00020\u0019J\f\u0010,\u001a\b\u0012\u0004\u0012\u00020\u00140\u0003J\u0006\u0010-\u001a\u00020\u001bR\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR*\u0010\r\u001a\u001e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u000f0\u000ej\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u000f`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0011\u001a\u001e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u000f0\u000ej\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u000f`\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00140\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010\u0015\u001a\u001a\u0012\u0004\u0012\u00020\u0004\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0018\u0012\u0004\u0012\u00020\u00190\u00170\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006."}, d2 = {"Lcom/vitrinevideo/app/flow/CaptureProgressionStateMachine;", "", "sceneIds", "", "", "executionMode", "Lcom/vitrinevideo/app/flow/AppExecutionMode;", "<init>", "(Ljava/util/List;Lcom/vitrinevideo/app/flow/AppExecutionMode;)V", "getSceneIds", "()Ljava/util/List;", "getExecutionMode", "()Lcom/vitrinevideo/app/flow/AppExecutionMode;", "takes", "Ljava/util/LinkedHashMap;", "Lcom/vitrinevideo/app/flow/CapturedSceneTake;", "Lkotlin/collections/LinkedHashMap;", "pendingTakes", "visitedScreenSet", "Ljava/util/TreeSet;", "", "sceneRequirements", "", "Lkotlin/Pair;", "", "", "configureRequirements", "", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "clearRequirements", "invalidReadySceneIndexes", "canOpenSceneCamera", "sceneIndex", "markGuideVisited", "onRecordingCompleted", "take", "acceptScene", "retakeScene", "restoreValidatedTake", "hasValidatedScene", "getReviewableTake", "allValidatedTakes", "isAllScenesValidated", "visitedScreens", "clearAll", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CaptureProgressionStateMachine {
    private final AppExecutionMode executionMode;
    private final LinkedHashMap<String, CapturedSceneTake> pendingTakes;
    private final List<String> sceneIds;
    private Map<String, Pair<Long, Boolean>> sceneRequirements;
    private final LinkedHashMap<String, CapturedSceneTake> takes;
    private final TreeSet<Integer> visitedScreenSet;

    /* JADX WARN: Multi-variable type inference failed */
    public CaptureProgressionStateMachine() {
        this(null, 0 == true ? 1 : 0, 3, 0 == true ? 1 : 0);
    }

    public CaptureProgressionStateMachine(List<String> sceneIds, AppExecutionMode executionMode) {
        Intrinsics.checkNotNullParameter(sceneIds, "sceneIds");
        Intrinsics.checkNotNullParameter(executionMode, "executionMode");
        this.sceneIds = sceneIds;
        this.executionMode = executionMode;
        this.takes = new LinkedHashMap<>();
        this.pendingTakes = new LinkedHashMap<>();
        this.visitedScreenSet = SetsKt.sortedSetOf(new Integer[0]);
        this.sceneRequirements = MapsKt.emptyMap();
    }

    public /* synthetic */ CaptureProgressionStateMachine(List list, AppExecutionMode appExecutionMode, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? CollectionsKt.listOf((Object[]) new String[]{"S1", "S2", "S3", "S4"}) : list, (i & 2) != 0 ? AppExecutionMode.REAL_APPLICATION : appExecutionMode);
    }

    public final List<String> getSceneIds() {
        return this.sceneIds;
    }

    public final AppExecutionMode getExecutionMode() {
        return this.executionMode;
    }

    public final void configureRequirements(LoadedTemplatePackage pkg) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        List<SceneSpec> scenes = pkg.getRenderPlan().getScenes();
        LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(scenes, 10)), 16));
        for (SceneSpec sceneSpec : scenes) {
            Pair pair = TuplesKt.to(sceneSpec.getId(), TuplesKt.to(Long.valueOf(CaptureDurationPolicy.INSTANCE.requiredDurationUs(sceneSpec, pkg.getRenderPlan().getFps())), Boolean.valueOf(CaptureDurationPolicy.INSTANCE.allowsFrozenTail(sceneSpec))));
            linkedHashMap.put(pair.getFirst(), pair.getSecond());
        }
        if (Intrinsics.areEqual(linkedHashMap.keySet(), CollectionsKt.toSet(this.sceneIds))) {
            this.sceneRequirements = linkedHashMap;
        }
    }

    public final void clearRequirements() {
        this.sceneRequirements = MapsKt.emptyMap();
    }

    public final List<Integer> invalidReadySceneIndexes() {
        Pair<Long, Boolean> pair;
        IntRange indices = CollectionsKt.getIndices(this.sceneIds);
        ArrayList arrayList = new ArrayList();
        for (Integer num : indices) {
            String str = this.sceneIds.get(num.intValue());
            CapturedSceneTake capturedSceneTake = this.takes.get(str);
            if (capturedSceneTake != null) {
                if (!capturedSceneTake.getValidatedByMerchant()) {
                    capturedSceneTake = null;
                }
                if (capturedSceneTake != null && (pair = this.sceneRequirements.get(str)) != null) {
                    if (SceneCaptureValidator.INSTANCE.validate(capturedSceneTake.snapshot(), pair.component1().longValue(), pair.component2().booleanValue()) != null) {
                        arrayList.add(num);
                    }
                }
            }
        }
        return arrayList;
    }

    public final boolean canOpenSceneCamera(int sceneIndex) {
        if (sceneIndex < 0 || sceneIndex >= this.sceneIds.size()) {
            return false;
        }
        if (sceneIndex == 0) {
            return true;
        }
        CapturedSceneTake capturedSceneTake = this.takes.get(this.sceneIds.get(sceneIndex - 1));
        return capturedSceneTake != null && capturedSceneTake.getValidatedByMerchant();
    }

    public final void markGuideVisited(int sceneIndex) {
        if (sceneIndex < 0 || sceneIndex >= this.sceneIds.size()) {
            return;
        }
        this.visitedScreenSet.add(Integer.valueOf((sceneIndex * 3) + 1));
    }

    public final void onRecordingCompleted(CapturedSceneTake take) {
        Intrinsics.checkNotNullParameter(take, "take");
        int size = this.sceneIds.size();
        int sceneIndex = take.getSceneIndex();
        if (sceneIndex < 0 || sceneIndex >= size || !Intrinsics.areEqual(take.getSceneId(), this.sceneIds.get(take.getSceneIndex()))) {
            throw new IllegalArgumentException("Scène invalide: " + take.getSceneIndex() + " / " + take.getSceneId());
        }
        if (this.executionMode == AppExecutionMode.REAL_APPLICATION && take.getSource() != CaptureSource.CAMERAX_REAL) {
            throw new RealSessionViolationException("SYNTHETIC_INPUT_FORBIDDEN", "Mode application réelle : les vidéos synthétiques sont interdites.");
        }
        if (!canOpenSceneCamera(take.getSceneIndex())) {
            throw new RealSessionViolationException("OUT_OF_ORDER_CAPTURE", "La scène précédente doit être validée avant " + take.getSceneId() + ".");
        }
        this.visitedScreenSet.add(Integer.valueOf((take.getSceneIndex() * 3) + 2));
        this.pendingTakes.put(take.getSceneId(), take.copy((3071 & 1) != 0 ? take.sceneIndex : 0, (3071 & 2) != 0 ? take.sceneId : null, (3071 & 4) != 0 ? take.filePath : null, (3071 & 8) != 0 ? take.durationUs : 0L, (3071 & 16) != 0 ? take.width : 0, (3071 & 32) != 0 ? take.height : 0, (3071 & 64) != 0 ? take.rotation : 0, (3071 & 128) != 0 ? take.audioPresent : false, (3071 & 256) != 0 ? take.sha256 : null, (3071 & 512) != 0 ? take.source : null, (3071 & 1024) != 0 ? take.validatedByMerchant : false, (3071 & 2048) != 0 ? take.recordedAtEpochMs : 0L));
    }

    public final CapturedSceneTake acceptScene(int sceneIndex) {
        if (!canOpenSceneCamera(sceneIndex)) {
            throw new RealSessionViolationException("PREVIOUS_SCENE_NOT_VALIDATED", "Impossible de valider " + CollectionsKt.getOrNull(this.sceneIds, sceneIndex) + " avant la scène précédente.");
        }
        String str = this.sceneIds.get(sceneIndex);
        CapturedSceneTake capturedSceneTake = this.pendingTakes.get(str);
        if (capturedSceneTake == null && (capturedSceneTake = this.takes.get(str)) == null) {
            throw new RealSessionViolationException("MISSING_PENDING_TAKE", "Aucune prise enregistrée à valider pour " + str + ".");
        }
        CapturedSceneTake capturedSceneTake2 = capturedSceneTake;
        Pair<Long, Boolean> pair = this.sceneRequirements.get(str);
        SceneCaptureValidationError sceneCaptureValidationErrorValidate = pair != null ? SceneCaptureValidator.INSTANCE.validate(capturedSceneTake2.snapshot(), pair.component1().longValue(), pair.component2().booleanValue()) : null;
        if (sceneCaptureValidationErrorValidate != null) {
            throw new RealSessionViolationException(sceneCaptureValidationErrorValidate.getCode(), sceneCaptureValidationErrorValidate.getMessage());
        }
        CapturedSceneTake capturedSceneTakeCopy = capturedSceneTake2.copy((3071 & 1) != 0 ? capturedSceneTake2.sceneIndex : 0, (3071 & 2) != 0 ? capturedSceneTake2.sceneId : null, (3071 & 4) != 0 ? capturedSceneTake2.filePath : null, (3071 & 8) != 0 ? capturedSceneTake2.durationUs : 0L, (3071 & 16) != 0 ? capturedSceneTake2.width : 0, (3071 & 32) != 0 ? capturedSceneTake2.height : 0, (3071 & 64) != 0 ? capturedSceneTake2.rotation : 0, (3071 & 128) != 0 ? capturedSceneTake2.audioPresent : false, (3071 & 256) != 0 ? capturedSceneTake2.sha256 : null, (3071 & 512) != 0 ? capturedSceneTake2.source : null, (3071 & 1024) != 0 ? capturedSceneTake2.validatedByMerchant : true, (3071 & 2048) != 0 ? capturedSceneTake2.recordedAtEpochMs : 0L);
        this.takes.put(str, capturedSceneTakeCopy);
        this.pendingTakes.remove(str);
        int i = sceneIndex * 3;
        this.visitedScreenSet.add(Integer.valueOf(i + 1));
        this.visitedScreenSet.add(Integer.valueOf(i + 2));
        this.visitedScreenSet.add(Integer.valueOf(i + 3));
        return capturedSceneTakeCopy;
    }

    public final void retakeScene(int sceneIndex) {
        if (sceneIndex < 0 || sceneIndex >= this.sceneIds.size()) {
            return;
        }
        String str = this.sceneIds.get(sceneIndex);
        this.pendingTakes.remove(str);
        this.takes.remove(str);
    }

    public final void restoreValidatedTake(CapturedSceneTake take) {
        Intrinsics.checkNotNullParameter(take, "take");
        if ((this.executionMode != AppExecutionMode.REAL_APPLICATION || take.getSource() == CaptureSource.CAMERAX_REAL) && take.getValidatedByMerchant()) {
            int size = this.sceneIds.size();
            int sceneIndex = take.getSceneIndex();
            if (sceneIndex < 0 || sceneIndex >= size) {
                return;
            }
            Pair<Long, Boolean> pair = this.sceneRequirements.get(take.getSceneId());
            if (pair != null) {
                if (SceneCaptureValidator.INSTANCE.validate(take.snapshot(), pair.component1().longValue(), pair.component2().booleanValue()) != null) {
                    return;
                }
            }
            this.takes.put(take.getSceneId(), take);
            this.visitedScreenSet.add(Integer.valueOf((take.getSceneIndex() * 3) + 1));
            this.visitedScreenSet.add(Integer.valueOf((take.getSceneIndex() * 3) + 2));
            this.visitedScreenSet.add(Integer.valueOf((take.getSceneIndex() * 3) + 3));
        }
    }

    public final boolean hasValidatedScene(int sceneIndex) {
        CapturedSceneTake capturedSceneTake;
        String str = (String) CollectionsKt.getOrNull(this.sceneIds, sceneIndex);
        return (str == null || (capturedSceneTake = this.takes.get(str)) == null || !capturedSceneTake.getValidatedByMerchant()) ? false : true;
    }

    public final CapturedSceneTake getReviewableTake(int sceneIndex) {
        String str = (String) CollectionsKt.getOrNull(this.sceneIds, sceneIndex);
        if (str == null) {
            return null;
        }
        CapturedSceneTake capturedSceneTake = this.pendingTakes.get(str);
        return capturedSceneTake == null ? this.takes.get(str) : capturedSceneTake;
    }

    public final List<CapturedSceneTake> allValidatedTakes() {
        List<String> list = this.sceneIds;
        ArrayList arrayList = new ArrayList();
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            CapturedSceneTake capturedSceneTake = this.takes.get((String) it.next());
            if (capturedSceneTake != null) {
                arrayList.add(capturedSceneTake);
            }
        }
        return arrayList;
    }

    /* JADX WARN: Removed duplicated region for block: B:24:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final boolean isAllScenesValidated() {
        /*
            r4 = this;
            java.util.List<java.lang.String> r0 = r4.sceneIds
            java.lang.Iterable r0 = (java.lang.Iterable) r0
            boolean r1 = r0 instanceof java.util.Collection
            r2 = 1
            if (r1 == 0) goto L13
            r1 = r0
            java.util.Collection r1 = (java.util.Collection) r1
            boolean r1 = r1.isEmpty()
            if (r1 == 0) goto L13
            goto L34
        L13:
            java.util.Iterator r0 = r0.iterator()
        L17:
            boolean r1 = r0.hasNext()
            if (r1 == 0) goto L34
            java.lang.Object r1 = r0.next()
            java.lang.String r1 = (java.lang.String) r1
            java.util.LinkedHashMap<java.lang.String, com.vitrinevideo.app.flow.CapturedSceneTake> r3 = r4.takes
            java.lang.Object r1 = r3.get(r1)
            com.vitrinevideo.app.flow.CapturedSceneTake r1 = (com.vitrinevideo.app.flow.CapturedSceneTake) r1
            if (r1 == 0) goto L3f
            boolean r1 = r1.getValidatedByMerchant()
            if (r1 != r2) goto L3f
            goto L17
        L34:
            java.util.List r0 = r4.invalidReadySceneIndexes()
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L3f
            goto L40
        L3f:
            r2 = 0
        L40:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.flow.CaptureProgressionStateMachine.isAllScenesValidated():boolean");
    }

    public final List<Integer> visitedScreens() {
        return CollectionsKt.toList(this.visitedScreenSet);
    }

    public final void clearAll() {
        this.takes.clear();
        this.pendingTakes.clear();
        this.visitedScreenSet.clear();
    }
}
