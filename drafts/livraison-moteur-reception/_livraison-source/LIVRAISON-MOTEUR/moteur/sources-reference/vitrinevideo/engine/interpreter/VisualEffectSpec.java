package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b1\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u008f\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u0012\u0016\b\u0002\u0010\n\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u0003\u0012\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f\u0012\u000e\b\u0002\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f\u0012\u0016\b\u0002\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b\u0012\u0016\b\u0002\u0010\u0013\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b\u0012\u0016\b\u0002\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b\u0012\u0016\b\u0002\u0010\u0015\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b\u0012\b\b\u0002\u0010\u0016\u001a\u00020\f\u0012\b\b\u0002\u0010\u0017\u001a\u00020\f\u0012\b\b\u0002\u0010\u0018\u001a\u00020\f\u0012\b\b\u0002\u0010\u0019\u001a\u00020\f\u0012\b\b\u0002\u0010\u001a\u001a\u00020\b\u0012\b\b\u0002\u0010\u001b\u001a\u00020\u001c¢\u0006\u0004\b\u001d\u0010\u001eJ\t\u00109\u001a\u00020\u0003HÆ\u0003J\t\u0010:\u001a\u00020\u0003HÆ\u0003J\t\u0010;\u001a\u00020\u0006HÆ\u0003J\t\u0010<\u001a\u00020\bHÆ\u0003J\t\u0010=\u001a\u00020\bHÆ\u0003J\u0017\u0010>\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bHÆ\u0003J\u000b\u0010?\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000f\u0010@\u001a\b\u0012\u0004\u0012\u00020\u00100\u000fHÆ\u0003J\u000f\u0010A\u001a\b\u0012\u0004\u0012\u00020\u00100\u000fHÆ\u0003J\u0017\u0010B\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bHÆ\u0003J\u0017\u0010C\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bHÆ\u0003J\u0017\u0010D\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bHÆ\u0003J\u0017\u0010E\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bHÆ\u0003J\t\u0010F\u001a\u00020\fHÆ\u0003J\t\u0010G\u001a\u00020\fHÆ\u0003J\t\u0010H\u001a\u00020\fHÆ\u0003J\t\u0010I\u001a\u00020\fHÆ\u0003J\t\u0010J\u001a\u00020\bHÆ\u0003J\t\u0010K\u001a\u00020\u001cHÆ\u0003J\u009b\u0002\u0010L\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\u0016\b\u0002\u0010\n\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00032\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u000e\b\u0002\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u0016\b\u0002\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\u0016\b\u0002\u0010\u0013\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\u0016\b\u0002\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\u0016\b\u0002\u0010\u0015\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b2\b\b\u0002\u0010\u0016\u001a\u00020\f2\b\b\u0002\u0010\u0017\u001a\u00020\f2\b\b\u0002\u0010\u0018\u001a\u00020\f2\b\b\u0002\u0010\u0019\u001a\u00020\f2\b\b\u0002\u0010\u001a\u001a\u00020\b2\b\b\u0002\u0010\u001b\u001a\u00020\u001cHÆ\u0001J\u0013\u0010M\u001a\u00020N2\b\u0010O\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010P\u001a\u00020\bHÖ\u0001J\t\u0010Q\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b&\u0010%R\u001f\u0010\n\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u0013\u0010\r\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b)\u0010 R\u0017\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f¢\u0006\b\n\u0000\u001a\u0004\b*\u0010+R\u0017\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f¢\u0006\b\n\u0000\u001a\u0004\b,\u0010+R\u001f\u0010\u0012\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b-\u0010(R\u001f\u0010\u0013\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b.\u0010(R\u001f\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b/\u0010(R\u001f\u0010\u0015\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f\u0018\u00010\u000b¢\u0006\b\n\u0000\u001a\u0004\b0\u0010(R\u0011\u0010\u0016\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b1\u00102R\u0011\u0010\u0017\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b3\u00102R\u0011\u0010\u0018\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b4\u00102R\u0011\u0010\u0019\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b5\u00102R\u0011\u0010\u001a\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b6\u0010%R\u0011\u0010\u001b\u001a\u00020\u001c¢\u0006\b\n\u0000\u001a\u0004\b7\u00108¨\u0006R"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/VisualEffectSpec;", "", TtmlNode.ATTR_ID, "", "operation", "kind", "Lcom/vitrinevideo/engine/interpreter/EffectKind;", "startFrame", "", "endFrameExcluded", "zoom", "Lkotlin/Pair;", "", "colorHex", "opacityKeyframes", "", "Lcom/vitrinevideo/engine/interpreter/EffectKeyframe;", "alphaKeyframes", "centerStart", "centerEnd", "radiusXY", "zoomCopy", "sigmaMaxPx", "centerY", "spreadY", "strength", "visibilityRampFrames", "stage", "Lcom/vitrinevideo/engine/interpreter/EffectStage;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/EffectKind;IILkotlin/Pair;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Lkotlin/Pair;Lkotlin/Pair;Lkotlin/Pair;Lkotlin/Pair;DDDDILcom/vitrinevideo/engine/interpreter/EffectStage;)V", "getId", "()Ljava/lang/String;", "getOperation", "getKind", "()Lcom/vitrinevideo/engine/interpreter/EffectKind;", "getStartFrame", "()I", "getEndFrameExcluded", "getZoom", "()Lkotlin/Pair;", "getColorHex", "getOpacityKeyframes", "()Ljava/util/List;", "getAlphaKeyframes", "getCenterStart", "getCenterEnd", "getRadiusXY", "getZoomCopy", "getSigmaMaxPx", "()D", "getCenterY", "getSpreadY", "getStrength", "getVisibilityRampFrames", "getStage", "()Lcom/vitrinevideo/engine/interpreter/EffectStage;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class VisualEffectSpec {
    private final List<EffectKeyframe> alphaKeyframes;
    private final Pair<Double, Double> centerEnd;
    private final Pair<Double, Double> centerStart;
    private final double centerY;
    private final String colorHex;
    private final int endFrameExcluded;
    private final String id;
    private final EffectKind kind;
    private final List<EffectKeyframe> opacityKeyframes;
    private final String operation;
    private final Pair<Double, Double> radiusXY;
    private final double sigmaMaxPx;
    private final double spreadY;
    private final EffectStage stage;
    private final int startFrame;
    private final double strength;
    private final int visibilityRampFrames;
    private final Pair<Double, Double> zoom;
    private final Pair<Double, Double> zoomCopy;

    /* renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    public final Pair<Double, Double> component10() {
        return this.centerStart;
    }

    public final Pair<Double, Double> component11() {
        return this.centerEnd;
    }

    public final Pair<Double, Double> component12() {
        return this.radiusXY;
    }

    public final Pair<Double, Double> component13() {
        return this.zoomCopy;
    }

    /* renamed from: component14, reason: from getter */
    public final double getSigmaMaxPx() {
        return this.sigmaMaxPx;
    }

    /* renamed from: component15, reason: from getter */
    public final double getCenterY() {
        return this.centerY;
    }

    /* renamed from: component16, reason: from getter */
    public final double getSpreadY() {
        return this.spreadY;
    }

    /* renamed from: component17, reason: from getter */
    public final double getStrength() {
        return this.strength;
    }

    /* renamed from: component18, reason: from getter */
    public final int getVisibilityRampFrames() {
        return this.visibilityRampFrames;
    }

    /* renamed from: component19, reason: from getter */
    public final EffectStage getStage() {
        return this.stage;
    }

    /* renamed from: component2, reason: from getter */
    public final String getOperation() {
        return this.operation;
    }

    /* renamed from: component3, reason: from getter */
    public final EffectKind getKind() {
        return this.kind;
    }

    /* renamed from: component4, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component5, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final Pair<Double, Double> component6() {
        return this.zoom;
    }

    /* renamed from: component7, reason: from getter */
    public final String getColorHex() {
        return this.colorHex;
    }

    public final List<EffectKeyframe> component8() {
        return this.opacityKeyframes;
    }

    public final List<EffectKeyframe> component9() {
        return this.alphaKeyframes;
    }

    public final VisualEffectSpec copy(String id, String operation, EffectKind kind, int startFrame, int endFrameExcluded, Pair<Double, Double> zoom, String colorHex, List<EffectKeyframe> opacityKeyframes, List<EffectKeyframe> alphaKeyframes, Pair<Double, Double> centerStart, Pair<Double, Double> centerEnd, Pair<Double, Double> radiusXY, Pair<Double, Double> zoomCopy, double sigmaMaxPx, double centerY, double spreadY, double strength, int visibilityRampFrames, EffectStage stage) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(operation, "operation");
        Intrinsics.checkNotNullParameter(kind, "kind");
        Intrinsics.checkNotNullParameter(opacityKeyframes, "opacityKeyframes");
        Intrinsics.checkNotNullParameter(alphaKeyframes, "alphaKeyframes");
        Intrinsics.checkNotNullParameter(stage, "stage");
        return new VisualEffectSpec(id, operation, kind, startFrame, endFrameExcluded, zoom, colorHex, opacityKeyframes, alphaKeyframes, centerStart, centerEnd, radiusXY, zoomCopy, sigmaMaxPx, centerY, spreadY, strength, visibilityRampFrames, stage);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VisualEffectSpec)) {
            return false;
        }
        VisualEffectSpec visualEffectSpec = (VisualEffectSpec) other;
        return Intrinsics.areEqual(this.id, visualEffectSpec.id) && Intrinsics.areEqual(this.operation, visualEffectSpec.operation) && this.kind == visualEffectSpec.kind && this.startFrame == visualEffectSpec.startFrame && this.endFrameExcluded == visualEffectSpec.endFrameExcluded && Intrinsics.areEqual(this.zoom, visualEffectSpec.zoom) && Intrinsics.areEqual(this.colorHex, visualEffectSpec.colorHex) && Intrinsics.areEqual(this.opacityKeyframes, visualEffectSpec.opacityKeyframes) && Intrinsics.areEqual(this.alphaKeyframes, visualEffectSpec.alphaKeyframes) && Intrinsics.areEqual(this.centerStart, visualEffectSpec.centerStart) && Intrinsics.areEqual(this.centerEnd, visualEffectSpec.centerEnd) && Intrinsics.areEqual(this.radiusXY, visualEffectSpec.radiusXY) && Intrinsics.areEqual(this.zoomCopy, visualEffectSpec.zoomCopy) && Double.compare(this.sigmaMaxPx, visualEffectSpec.sigmaMaxPx) == 0 && Double.compare(this.centerY, visualEffectSpec.centerY) == 0 && Double.compare(this.spreadY, visualEffectSpec.spreadY) == 0 && Double.compare(this.strength, visualEffectSpec.strength) == 0 && this.visibilityRampFrames == visualEffectSpec.visibilityRampFrames && this.stage == visualEffectSpec.stage;
    }

    public int hashCode() {
        int iHashCode = ((((((((this.id.hashCode() * 31) + this.operation.hashCode()) * 31) + this.kind.hashCode()) * 31) + this.startFrame) * 31) + this.endFrameExcluded) * 31;
        Pair<Double, Double> pair = this.zoom;
        int iHashCode2 = (iHashCode + (pair == null ? 0 : pair.hashCode())) * 31;
        String str = this.colorHex;
        int iHashCode3 = (((((iHashCode2 + (str == null ? 0 : str.hashCode())) * 31) + this.opacityKeyframes.hashCode()) * 31) + this.alphaKeyframes.hashCode()) * 31;
        Pair<Double, Double> pair2 = this.centerStart;
        int iHashCode4 = (iHashCode3 + (pair2 == null ? 0 : pair2.hashCode())) * 31;
        Pair<Double, Double> pair3 = this.centerEnd;
        int iHashCode5 = (iHashCode4 + (pair3 == null ? 0 : pair3.hashCode())) * 31;
        Pair<Double, Double> pair4 = this.radiusXY;
        int iHashCode6 = (iHashCode5 + (pair4 == null ? 0 : pair4.hashCode())) * 31;
        Pair<Double, Double> pair5 = this.zoomCopy;
        return ((((((((((((iHashCode6 + (pair5 != null ? pair5.hashCode() : 0)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.sigmaMaxPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.centerY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.spreadY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.strength)) * 31) + this.visibilityRampFrames) * 31) + this.stage.hashCode();
    }

    public String toString() {
        return "VisualEffectSpec(id=" + this.id + ", operation=" + this.operation + ", kind=" + this.kind + ", startFrame=" + this.startFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", zoom=" + this.zoom + ", colorHex=" + this.colorHex + ", opacityKeyframes=" + this.opacityKeyframes + ", alphaKeyframes=" + this.alphaKeyframes + ", centerStart=" + this.centerStart + ", centerEnd=" + this.centerEnd + ", radiusXY=" + this.radiusXY + ", zoomCopy=" + this.zoomCopy + ", sigmaMaxPx=" + this.sigmaMaxPx + ", centerY=" + this.centerY + ", spreadY=" + this.spreadY + ", strength=" + this.strength + ", visibilityRampFrames=" + this.visibilityRampFrames + ", stage=" + this.stage + ")";
    }

    public VisualEffectSpec(String id, String operation, EffectKind kind, int i, int i2, Pair<Double, Double> pair, String str, List<EffectKeyframe> opacityKeyframes, List<EffectKeyframe> alphaKeyframes, Pair<Double, Double> pair2, Pair<Double, Double> pair3, Pair<Double, Double> pair4, Pair<Double, Double> pair5, double d, double d2, double d3, double d4, int i3, EffectStage stage) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(operation, "operation");
        Intrinsics.checkNotNullParameter(kind, "kind");
        Intrinsics.checkNotNullParameter(opacityKeyframes, "opacityKeyframes");
        Intrinsics.checkNotNullParameter(alphaKeyframes, "alphaKeyframes");
        Intrinsics.checkNotNullParameter(stage, "stage");
        this.id = id;
        this.operation = operation;
        this.kind = kind;
        this.startFrame = i;
        this.endFrameExcluded = i2;
        this.zoom = pair;
        this.colorHex = str;
        this.opacityKeyframes = opacityKeyframes;
        this.alphaKeyframes = alphaKeyframes;
        this.centerStart = pair2;
        this.centerEnd = pair3;
        this.radiusXY = pair4;
        this.zoomCopy = pair5;
        this.sigmaMaxPx = d;
        this.centerY = d2;
        this.spreadY = d3;
        this.strength = d4;
        this.visibilityRampFrames = i3;
        this.stage = stage;
    }

    public final String getId() {
        return this.id;
    }

    public final String getOperation() {
        return this.operation;
    }

    public final EffectKind getKind() {
        return this.kind;
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final Pair<Double, Double> getZoom() {
        return this.zoom;
    }

    public final String getColorHex() {
        return this.colorHex;
    }

    public /* synthetic */ VisualEffectSpec(String str, String str2, EffectKind effectKind, int i, int i2, Pair pair, String str3, List list, List list2, Pair pair2, Pair pair3, Pair pair4, Pair pair5, double d, double d2, double d3, double d4, int i3, EffectStage effectStage, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, effectKind, i, i2, (i4 & 32) != 0 ? null : pair, (i4 & 64) != 0 ? null : str3, (i4 & 128) != 0 ? CollectionsKt.emptyList() : list, (i4 & 256) != 0 ? CollectionsKt.emptyList() : list2, (i4 & 512) != 0 ? null : pair2, (i4 & 1024) != 0 ? null : pair3, (i4 & 2048) != 0 ? null : pair4, (i4 & 4096) != 0 ? null : pair5, (i4 & 8192) != 0 ? 0.0d : d, (i4 & 16384) != 0 ? 0.5d : d2, (32768 & i4) != 0 ? 0.15d : d3, (65536 & i4) != 0 ? 0.0d : d4, (131072 & i4) != 0 ? 0 : i3, (i4 & 262144) != 0 ? EffectStage.COMPOSITE : effectStage);
    }

    public final List<EffectKeyframe> getOpacityKeyframes() {
        return this.opacityKeyframes;
    }

    public final List<EffectKeyframe> getAlphaKeyframes() {
        return this.alphaKeyframes;
    }

    public final Pair<Double, Double> getCenterStart() {
        return this.centerStart;
    }

    public final Pair<Double, Double> getCenterEnd() {
        return this.centerEnd;
    }

    public final Pair<Double, Double> getRadiusXY() {
        return this.radiusXY;
    }

    public final Pair<Double, Double> getZoomCopy() {
        return this.zoomCopy;
    }

    public final double getSigmaMaxPx() {
        return this.sigmaMaxPx;
    }

    public final double getCenterY() {
        return this.centerY;
    }

    public final double getSpreadY() {
        return this.spreadY;
    }

    public final double getStrength() {
        return this.strength;
    }

    public final int getVisibilityRampFrames() {
        return this.visibilityRampFrames;
    }

    public final EffectStage getStage() {
        return this.stage;
    }
}
