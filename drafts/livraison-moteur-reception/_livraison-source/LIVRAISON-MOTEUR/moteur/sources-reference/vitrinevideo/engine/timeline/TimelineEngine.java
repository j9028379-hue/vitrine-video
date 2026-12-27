package com.vitrinevideo.engine.timeline;

import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.GridCellCut;
import com.vitrinevideo.engine.interpreter.GridLayoutSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;

/* compiled from: TimelineEngine.kt */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \u00192\u00020\u0001:\u0001\u0019B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\tJ\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\n\u001a\u00020\u000bJ\u001e\u0010\u0012\u001a\n\u0012\u0004\u0012\u00020\u000b\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00112\u0006\u0010\n\u001a\u00020\u000bJ\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u00162\u0006\u0010\n\u001a\u00020\u000bJ\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\n\u001a\u00020\u000bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007¨\u0006\u001a"}, d2 = {"Lcom/vitrinevideo/engine/timeline/TimelineEngine;", "", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;)V", "getPlan", "()Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "frameToUs", "", "frame", "", "usToFrame", "presentationTimeUs", "sceneAtFrame", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "shotAtFrame", "Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "gridOrderAtFrame", "", "shot", "transitionAtFrame", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "stateAtFrame", "Lcom/vitrinevideo/engine/timeline/FrameTimelineState;", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TimelineEngine {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final RenderPlan plan;

    public TimelineEngine(RenderPlan plan) {
        Intrinsics.checkNotNullParameter(plan, "plan");
        this.plan = plan;
    }

    public final RenderPlan getPlan() {
        return this.plan;
    }

    public final long frameToUs(int frame) {
        return (frame * 1000000) / this.plan.getFps();
    }

    public final int usToFrame(long presentationTimeUs) {
        if (presentationTimeUs <= 0) {
            return 0;
        }
        return RangesKt.coerceIn((int) Math.floor(((presentationTimeUs * this.plan.getFps()) / 1000000.0d) + 1.0E-4d), 0, this.plan.getTotalFrames() - 1);
    }

    public final SceneSpec sceneAtFrame(int frame) {
        Object next;
        Iterator<T> it = this.plan.getScenes().iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            SceneSpec sceneSpec = (SceneSpec) next;
            int startFrame = sceneSpec.getStartFrame();
            if (frame < sceneSpec.getEndFrameExcluded() && startFrame <= frame) {
                break;
            }
        }
        SceneSpec sceneSpec2 = (SceneSpec) next;
        return sceneSpec2 == null ? (SceneSpec) CollectionsKt.last((List) this.plan.getScenes()) : sceneSpec2;
    }

    public final CutSegmentSpec shotAtFrame(int frame) {
        Object next;
        SceneSpec sceneSpecSceneAtFrame = sceneAtFrame(frame);
        Iterator<T> it = sceneSpecSceneAtFrame.getShots().iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            CutSegmentSpec cutSegmentSpec = (CutSegmentSpec) next;
            int outStartFrame = cutSegmentSpec.getOutStartFrame();
            if (frame < cutSegmentSpec.getOutEndFrameExcluded() && outStartFrame <= frame) {
                break;
            }
        }
        CutSegmentSpec cutSegmentSpec2 = (CutSegmentSpec) next;
        return cutSegmentSpec2 == null ? (CutSegmentSpec) CollectionsKt.last((List) sceneSpecSceneAtFrame.getShots()) : cutSegmentSpec2;
    }

    public final List<Integer> gridOrderAtFrame(CutSegmentSpec shot, int frame) {
        List<Integer> order;
        Intrinsics.checkNotNullParameter(shot, "shot");
        GridLayoutSpec gridLayout = shot.getGridLayout();
        GridCellCut gridCellCut = null;
        if (gridLayout == null) {
            return null;
        }
        List<GridCellCut> cellCuts = gridLayout.getCellCuts();
        ListIterator<GridCellCut> listIterator = cellCuts.listIterator(cellCuts.size());
        while (true) {
            if (!listIterator.hasPrevious()) {
                break;
            }
            GridCellCut gridCellCutPrevious = listIterator.previous();
            if (gridCellCutPrevious.getAtFrame() <= frame) {
                gridCellCut = gridCellCutPrevious;
                break;
            }
        }
        GridCellCut gridCellCut2 = gridCellCut;
        if (gridCellCut2 != null && (order = gridCellCut2.getOrder()) != null) {
            return order;
        }
        GridCellCut gridCellCut3 = (GridCellCut) CollectionsKt.firstOrNull((List) gridLayout.getCellCuts());
        return gridCellCut3 != null ? gridCellCut3.getOrder() : CollectionsKt.listOf((Object[]) new Integer[]{0, 1, 2, 3});
    }

    public final TransitionSpec transitionAtFrame(int frame) {
        Object next;
        Iterator<T> it = this.plan.getTransitions().iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            TransitionSpec transitionSpec = (TransitionSpec) next;
            if (frame >= transitionSpec.getStartFrame() && frame < transitionSpec.getStartFrame() + transitionSpec.getDurationFrames()) {
                break;
            }
        }
        return (TransitionSpec) next;
    }

    public final FrameTimelineState stateAtFrame(int frame) {
        int iCoerceIn = RangesKt.coerceIn(frame, 0, this.plan.getTotalFrames() - 1);
        SceneSpec sceneSpecSceneAtFrame = sceneAtFrame(iCoerceIn);
        CutSegmentSpec cutSegmentSpecShotAtFrame = shotAtFrame(iCoerceIn);
        return new FrameTimelineState(iCoerceIn, frameToUs(iCoerceIn), sceneSpecSceneAtFrame, cutSegmentSpecShotAtFrame, gridOrderAtFrame(cutSegmentSpecShotAtFrame, iCoerceIn), transitionAtFrame(iCoerceIn));
    }

    /* compiled from: TimelineEngine.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010$\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003JD\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\u00052\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\t2\u0018\u0010\n\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\f0\u000b¨\u0006\r"}, d2 = {"Lcom/vitrinevideo/engine/timeline/TimelineEngine$Companion;", "", "<init>", "()V", "computeRunId", "", "templateId", "templateVersion", "responses", "", "captureSha256s", "", "Lkotlin/Pair;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final String computeRunId(String templateId, String templateVersion, Map<String, String> responses, List<Pair<String, String>> captureSha256s) throws NoSuchAlgorithmException {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
            Intrinsics.checkNotNullParameter(responses, "responses");
            Intrinsics.checkNotNullParameter(captureSha256s, "captureSha256s");
            StringBuilder sb = new StringBuilder();
            sb.append(templateId);
            sb.append('|');
            sb.append(templateVersion);
            sb.append('|');
            for (Map.Entry entry : MapsKt.toSortedMap(responses).entrySet()) {
                String str = (String) entry.getKey();
                String str2 = (String) entry.getValue();
                sb.append(str);
                sb.append('=');
                sb.append(str2);
                sb.append(';');
            }
            sb.append('|');
            Iterator<T> it = captureSha256s.iterator();
            while (it.hasNext()) {
                Pair pair = (Pair) it.next();
                String str3 = (String) pair.component1();
                String str4 = (String) pair.component2();
                sb.append(str3);
                sb.append(':');
                sb.append(str4);
                sb.append(',');
            }
            String string = sb.toString();
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = string.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            byte[] bArrDigest = messageDigest.digest(bytes);
            Intrinsics.checkNotNull(bArrDigest);
            return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1() { // from class: com.vitrinevideo.engine.timeline.TimelineEngine$Companion$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    return TimelineEngine.Companion.computeRunId$lambda$3(((Byte) obj).byteValue());
                }
            }, 30, (Object) null);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final CharSequence computeRunId$lambda$3(byte b) {
            String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            return str;
        }
    }
}
