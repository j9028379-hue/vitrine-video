package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0006\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b)\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u0085\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0006\u0010\t\u001a\u00020\u0006\u0012\b\b\u0002\u0010\n\u001a\u00020\u0006\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f\u0012\b\b\u0002\u0010\r\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0012\u0012\u000e\b\u0002\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014\u0012\b\b\u0002\u0010\u0016\u001a\u00020\f¢\u0006\u0004\b\u0017\u0010\u0018J\u000e\u0010-\u001a\u00020\u00062\u0006\u0010.\u001a\u00020\u0006J\u0006\u0010/\u001a\u00020\u0006J\t\u00100\u001a\u00020\u0003HÆ\u0003J\t\u00101\u001a\u00020\u0003HÆ\u0003J\t\u00102\u001a\u00020\u0006HÆ\u0003J\t\u00103\u001a\u00020\u0006HÆ\u0003J\t\u00104\u001a\u00020\u0006HÆ\u0003J\t\u00105\u001a\u00020\u0006HÆ\u0003J\t\u00106\u001a\u00020\u0006HÆ\u0003J\t\u00107\u001a\u00020\fHÆ\u0003J\t\u00108\u001a\u00020\u000eHÆ\u0003J\t\u00109\u001a\u00020\u0010HÆ\u0003J\u000b\u0010:\u001a\u0004\u0018\u00010\u0012HÆ\u0003J\u000f\u0010;\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014HÆ\u0003J\t\u0010<\u001a\u00020\fHÆ\u0003J\u0093\u0001\u0010=\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\b\b\u0002\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u00062\b\b\u0002\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u00102\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u000e\b\u0002\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u00142\b\b\u0002\u0010\u0016\u001a\u00020\fHÆ\u0001J\u0013\u0010>\u001a\u00020?2\b\u0010@\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010A\u001a\u00020\u0006HÖ\u0001J\t\u0010B\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001dR\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001dR\u0011\u0010\t\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001dR\u0011\u0010\n\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001dR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0013\u0010\u0011\u001a\u0004\u0018\u00010\u0012¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u0017\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014¢\u0006\b\n\u0000\u001a\u0004\b*\u0010+R\u0011\u0010\u0016\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b,\u0010#¨\u0006C"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "", "shotId", "", "sceneId", "sourceInFrame", "", "sourceOutFrame", "outStartFrame", "outEndFrameExcluded", "freezeTailFrames", "playbackSpeed", "", "viewport", "Lcom/vitrinevideo/engine/interpreter/ViewportSpec;", "motion", "Lcom/vitrinevideo/engine/interpreter/MotionSpec;", "gridLayout", "Lcom/vitrinevideo/engine/interpreter/GridLayoutSpec;", "viewportKeyframes", "", "Lcom/vitrinevideo/engine/interpreter/ViewportKeyframe;", "maxZoom", "<init>", "(Ljava/lang/String;Ljava/lang/String;IIIIIDLcom/vitrinevideo/engine/interpreter/ViewportSpec;Lcom/vitrinevideo/engine/interpreter/MotionSpec;Lcom/vitrinevideo/engine/interpreter/GridLayoutSpec;Ljava/util/List;D)V", "getShotId", "()Ljava/lang/String;", "getSceneId", "getSourceInFrame", "()I", "getSourceOutFrame", "getOutStartFrame", "getOutEndFrameExcluded", "getFreezeTailFrames", "getPlaybackSpeed", "()D", "getViewport", "()Lcom/vitrinevideo/engine/interpreter/ViewportSpec;", "getMotion", "()Lcom/vitrinevideo/engine/interpreter/MotionSpec;", "getGridLayout", "()Lcom/vitrinevideo/engine/interpreter/GridLayoutSpec;", "getViewportKeyframes", "()Ljava/util/List;", "getMaxZoom", "sourceFrameAtOutputFrame", "outputFrame", "requiredSourceOutFrameExclusive", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CutSegmentSpec {
    private final int freezeTailFrames;
    private final GridLayoutSpec gridLayout;
    private final double maxZoom;
    private final MotionSpec motion;
    private final int outEndFrameExcluded;
    private final int outStartFrame;
    private final double playbackSpeed;
    private final String sceneId;
    private final String shotId;
    private final int sourceInFrame;
    private final int sourceOutFrame;
    private final ViewportSpec viewport;
    private final List<ViewportKeyframe> viewportKeyframes;

    /* renamed from: component1, reason: from getter */
    public final String getShotId() {
        return this.shotId;
    }

    /* renamed from: component10, reason: from getter */
    public final MotionSpec getMotion() {
        return this.motion;
    }

    /* renamed from: component11, reason: from getter */
    public final GridLayoutSpec getGridLayout() {
        return this.gridLayout;
    }

    public final List<ViewportKeyframe> component12() {
        return this.viewportKeyframes;
    }

    /* renamed from: component13, reason: from getter */
    public final double getMaxZoom() {
        return this.maxZoom;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component3, reason: from getter */
    public final int getSourceInFrame() {
        return this.sourceInFrame;
    }

    /* renamed from: component4, reason: from getter */
    public final int getSourceOutFrame() {
        return this.sourceOutFrame;
    }

    /* renamed from: component5, reason: from getter */
    public final int getOutStartFrame() {
        return this.outStartFrame;
    }

    /* renamed from: component6, reason: from getter */
    public final int getOutEndFrameExcluded() {
        return this.outEndFrameExcluded;
    }

    /* renamed from: component7, reason: from getter */
    public final int getFreezeTailFrames() {
        return this.freezeTailFrames;
    }

    /* renamed from: component8, reason: from getter */
    public final double getPlaybackSpeed() {
        return this.playbackSpeed;
    }

    /* renamed from: component9, reason: from getter */
    public final ViewportSpec getViewport() {
        return this.viewport;
    }

    public final CutSegmentSpec copy(String shotId, String sceneId, int sourceInFrame, int sourceOutFrame, int outStartFrame, int outEndFrameExcluded, int freezeTailFrames, double playbackSpeed, ViewportSpec viewport, MotionSpec motion, GridLayoutSpec gridLayout, List<ViewportKeyframe> viewportKeyframes, double maxZoom) {
        Intrinsics.checkNotNullParameter(shotId, "shotId");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(viewport, "viewport");
        Intrinsics.checkNotNullParameter(motion, "motion");
        Intrinsics.checkNotNullParameter(viewportKeyframes, "viewportKeyframes");
        return new CutSegmentSpec(shotId, sceneId, sourceInFrame, sourceOutFrame, outStartFrame, outEndFrameExcluded, freezeTailFrames, playbackSpeed, viewport, motion, gridLayout, viewportKeyframes, maxZoom);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CutSegmentSpec)) {
            return false;
        }
        CutSegmentSpec cutSegmentSpec = (CutSegmentSpec) other;
        return Intrinsics.areEqual(this.shotId, cutSegmentSpec.shotId) && Intrinsics.areEqual(this.sceneId, cutSegmentSpec.sceneId) && this.sourceInFrame == cutSegmentSpec.sourceInFrame && this.sourceOutFrame == cutSegmentSpec.sourceOutFrame && this.outStartFrame == cutSegmentSpec.outStartFrame && this.outEndFrameExcluded == cutSegmentSpec.outEndFrameExcluded && this.freezeTailFrames == cutSegmentSpec.freezeTailFrames && Double.compare(this.playbackSpeed, cutSegmentSpec.playbackSpeed) == 0 && Intrinsics.areEqual(this.viewport, cutSegmentSpec.viewport) && Intrinsics.areEqual(this.motion, cutSegmentSpec.motion) && Intrinsics.areEqual(this.gridLayout, cutSegmentSpec.gridLayout) && Intrinsics.areEqual(this.viewportKeyframes, cutSegmentSpec.viewportKeyframes) && Double.compare(this.maxZoom, cutSegmentSpec.maxZoom) == 0;
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((((((this.shotId.hashCode() * 31) + this.sceneId.hashCode()) * 31) + this.sourceInFrame) * 31) + this.sourceOutFrame) * 31) + this.outStartFrame) * 31) + this.outEndFrameExcluded) * 31) + this.freezeTailFrames) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.playbackSpeed)) * 31) + this.viewport.hashCode()) * 31) + this.motion.hashCode()) * 31;
        GridLayoutSpec gridLayoutSpec = this.gridLayout;
        return ((((iHashCode + (gridLayoutSpec == null ? 0 : gridLayoutSpec.hashCode())) * 31) + this.viewportKeyframes.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.maxZoom);
    }

    public String toString() {
        return "CutSegmentSpec(shotId=" + this.shotId + ", sceneId=" + this.sceneId + ", sourceInFrame=" + this.sourceInFrame + ", sourceOutFrame=" + this.sourceOutFrame + ", outStartFrame=" + this.outStartFrame + ", outEndFrameExcluded=" + this.outEndFrameExcluded + ", freezeTailFrames=" + this.freezeTailFrames + ", playbackSpeed=" + this.playbackSpeed + ", viewport=" + this.viewport + ", motion=" + this.motion + ", gridLayout=" + this.gridLayout + ", viewportKeyframes=" + this.viewportKeyframes + ", maxZoom=" + this.maxZoom + ")";
    }

    public CutSegmentSpec(String shotId, String sceneId, int i, int i2, int i3, int i4, int i5, double d, ViewportSpec viewport, MotionSpec motion, GridLayoutSpec gridLayoutSpec, List<ViewportKeyframe> viewportKeyframes, double d2) {
        Intrinsics.checkNotNullParameter(shotId, "shotId");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(viewport, "viewport");
        Intrinsics.checkNotNullParameter(motion, "motion");
        Intrinsics.checkNotNullParameter(viewportKeyframes, "viewportKeyframes");
        this.shotId = shotId;
        this.sceneId = sceneId;
        this.sourceInFrame = i;
        this.sourceOutFrame = i2;
        this.outStartFrame = i3;
        this.outEndFrameExcluded = i4;
        this.freezeTailFrames = i5;
        this.playbackSpeed = d;
        this.viewport = viewport;
        this.motion = motion;
        this.gridLayout = gridLayoutSpec;
        this.viewportKeyframes = viewportKeyframes;
        this.maxZoom = d2;
    }

    public final String getShotId() {
        return this.shotId;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final int getSourceInFrame() {
        return this.sourceInFrame;
    }

    public final int getSourceOutFrame() {
        return this.sourceOutFrame;
    }

    public final int getOutStartFrame() {
        return this.outStartFrame;
    }

    public final int getOutEndFrameExcluded() {
        return this.outEndFrameExcluded;
    }

    public final int getFreezeTailFrames() {
        return this.freezeTailFrames;
    }

    public final double getPlaybackSpeed() {
        return this.playbackSpeed;
    }

    public /* synthetic */ CutSegmentSpec(String str, String str2, int i, int i2, int i3, int i4, int i5, double d, ViewportSpec viewportSpec, MotionSpec motionSpec, GridLayoutSpec gridLayoutSpec, List list, double d2, int i6, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, i, i2, i3, i4, (i6 & 64) != 0 ? 0 : i5, (i6 & 128) != 0 ? 1.0d : d, (i6 & 256) != 0 ? new ViewportSpec(0.5d, 0.5d, 1.0d) : viewportSpec, (i6 & 512) != 0 ? new MotionSpec("none", AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, null, AnalyticsListener.EVENT_DRM_SESSION_ACQUIRED, null) : motionSpec, (i6 & 1024) != 0 ? null : gridLayoutSpec, (i6 & 2048) != 0 ? CollectionsKt.emptyList() : list, (i6 & 4096) != 0 ? 1.0d : d2);
    }

    public final ViewportSpec getViewport() {
        return this.viewport;
    }

    public final MotionSpec getMotion() {
        return this.motion;
    }

    public final GridLayoutSpec getGridLayout() {
        return this.gridLayout;
    }

    public final List<ViewportKeyframe> getViewportKeyframes() {
        return this.viewportKeyframes;
    }

    public final double getMaxZoom() {
        return this.maxZoom;
    }

    public final int sourceFrameAtOutputFrame(int outputFrame) {
        int i = this.outStartFrame;
        if (outputFrame >= this.outEndFrameExcluded || i > outputFrame) {
            throw new IllegalArgumentException(("Output frame " + outputFrame + " is outside shot " + this.shotId).toString());
        }
        return this.sourceInFrame + ((int) Math.floor((outputFrame - i) * this.playbackSpeed));
    }

    public final int requiredSourceOutFrameExclusive() {
        return sourceFrameAtOutputFrame(this.outEndFrameExcluded - 1) + 1;
    }
}
