package com.vitrinevideo.engine.timeline;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TimelineEngine.kt */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0016\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001BA\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u000e\u0010\n\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0007HÆ\u0003J\t\u0010\u001f\u001a\u00020\tHÆ\u0003J\u0011\u0010 \u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u000bHÆ\u0003J\u000b\u0010!\u001a\u0004\u0018\u00010\rHÆ\u0003JO\u0010\"\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\u0010\b\u0002\u0010\n\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u000b2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\rHÆ\u0001J\u0013\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010&\u001a\u00020\u0003HÖ\u0001J\t\u0010'\u001a\u00020(HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0019\u0010\n\u001a\n\u0012\u0004\u0012\u00020\u0003\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0013\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001b¨\u0006)"}, d2 = {"Lcom/vitrinevideo/engine/timeline/FrameTimelineState;", "", "frameIndex", "", "presentationTimeUs", "", "scene", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "shot", "Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "gridOrder", "", "activeTransition", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "<init>", "(IJLcom/vitrinevideo/engine/interpreter/SceneSpec;Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;Ljava/util/List;Lcom/vitrinevideo/engine/interpreter/TransitionSpec;)V", "getFrameIndex", "()I", "getPresentationTimeUs", "()J", "getScene", "()Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "getShot", "()Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "getGridOrder", "()Ljava/util/List;", "getActiveTransition", "()Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class FrameTimelineState {
    private final TransitionSpec activeTransition;
    private final int frameIndex;
    private final List<Integer> gridOrder;
    private final long presentationTimeUs;
    private final SceneSpec scene;
    private final CutSegmentSpec shot;

    public static /* synthetic */ FrameTimelineState copy$default(FrameTimelineState frameTimelineState, int i, long j, SceneSpec sceneSpec, CutSegmentSpec cutSegmentSpec, List list, TransitionSpec transitionSpec, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = frameTimelineState.frameIndex;
        }
        if ((i2 & 2) != 0) {
            j = frameTimelineState.presentationTimeUs;
        }
        long j2 = j;
        if ((i2 & 4) != 0) {
            sceneSpec = frameTimelineState.scene;
        }
        SceneSpec sceneSpec2 = sceneSpec;
        if ((i2 & 8) != 0) {
            cutSegmentSpec = frameTimelineState.shot;
        }
        CutSegmentSpec cutSegmentSpec2 = cutSegmentSpec;
        if ((i2 & 16) != 0) {
            list = frameTimelineState.gridOrder;
        }
        List list2 = list;
        if ((i2 & 32) != 0) {
            transitionSpec = frameTimelineState.activeTransition;
        }
        return frameTimelineState.copy(i, j2, sceneSpec2, cutSegmentSpec2, list2, transitionSpec);
    }

    /* renamed from: component1, reason: from getter */
    public final int getFrameIndex() {
        return this.frameIndex;
    }

    /* renamed from: component2, reason: from getter */
    public final long getPresentationTimeUs() {
        return this.presentationTimeUs;
    }

    /* renamed from: component3, reason: from getter */
    public final SceneSpec getScene() {
        return this.scene;
    }

    /* renamed from: component4, reason: from getter */
    public final CutSegmentSpec getShot() {
        return this.shot;
    }

    public final List<Integer> component5() {
        return this.gridOrder;
    }

    /* renamed from: component6, reason: from getter */
    public final TransitionSpec getActiveTransition() {
        return this.activeTransition;
    }

    public final FrameTimelineState copy(int frameIndex, long presentationTimeUs, SceneSpec scene, CutSegmentSpec shot, List<Integer> gridOrder, TransitionSpec activeTransition) {
        Intrinsics.checkNotNullParameter(scene, "scene");
        Intrinsics.checkNotNullParameter(shot, "shot");
        return new FrameTimelineState(frameIndex, presentationTimeUs, scene, shot, gridOrder, activeTransition);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FrameTimelineState)) {
            return false;
        }
        FrameTimelineState frameTimelineState = (FrameTimelineState) other;
        return this.frameIndex == frameTimelineState.frameIndex && this.presentationTimeUs == frameTimelineState.presentationTimeUs && Intrinsics.areEqual(this.scene, frameTimelineState.scene) && Intrinsics.areEqual(this.shot, frameTimelineState.shot) && Intrinsics.areEqual(this.gridOrder, frameTimelineState.gridOrder) && Intrinsics.areEqual(this.activeTransition, frameTimelineState.activeTransition);
    }

    public int hashCode() {
        int iM = ((((((this.frameIndex * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.presentationTimeUs)) * 31) + this.scene.hashCode()) * 31) + this.shot.hashCode()) * 31;
        List<Integer> list = this.gridOrder;
        int iHashCode = (iM + (list == null ? 0 : list.hashCode())) * 31;
        TransitionSpec transitionSpec = this.activeTransition;
        return iHashCode + (transitionSpec != null ? transitionSpec.hashCode() : 0);
    }

    public String toString() {
        return "FrameTimelineState(frameIndex=" + this.frameIndex + ", presentationTimeUs=" + this.presentationTimeUs + ", scene=" + this.scene + ", shot=" + this.shot + ", gridOrder=" + this.gridOrder + ", activeTransition=" + this.activeTransition + ")";
    }

    public FrameTimelineState(int i, long j, SceneSpec scene, CutSegmentSpec shot, List<Integer> list, TransitionSpec transitionSpec) {
        Intrinsics.checkNotNullParameter(scene, "scene");
        Intrinsics.checkNotNullParameter(shot, "shot");
        this.frameIndex = i;
        this.presentationTimeUs = j;
        this.scene = scene;
        this.shot = shot;
        this.gridOrder = list;
        this.activeTransition = transitionSpec;
    }

    public final int getFrameIndex() {
        return this.frameIndex;
    }

    public final long getPresentationTimeUs() {
        return this.presentationTimeUs;
    }

    public final SceneSpec getScene() {
        return this.scene;
    }

    public final CutSegmentSpec getShot() {
        return this.shot;
    }

    public final List<Integer> getGridOrder() {
        return this.gridOrder;
    }

    public final TransitionSpec getActiveTransition() {
        return this.activeTransition;
    }
}
