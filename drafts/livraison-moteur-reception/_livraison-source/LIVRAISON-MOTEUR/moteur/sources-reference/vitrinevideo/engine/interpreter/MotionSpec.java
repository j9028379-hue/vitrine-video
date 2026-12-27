package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\"\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001Bi\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0005\u0012\b\b\u0002\u0010\b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\t\u001a\u00020\u0005\u0012\b\b\u0002\u0010\n\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\f\u001a\u00020\u0005\u0012\b\b\u0002\u0010\r\u001a\u00020\u0003¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0005HÆ\u0003J\t\u0010 \u001a\u00020\u0005HÆ\u0003J\t\u0010!\u001a\u00020\u0005HÆ\u0003J\t\u0010\"\u001a\u00020\u0005HÆ\u0003J\t\u0010#\u001a\u00020\u0005HÆ\u0003J\t\u0010$\u001a\u00020\u0005HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003Jm\u0010&\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u00052\b\b\u0002\u0010\u000b\u001a\u00020\u00052\b\b\u0002\u0010\f\u001a\u00020\u00052\b\b\u0002\u0010\r\u001a\u00020\u0003HÆ\u0001J\u0013\u0010'\u001a\u00020(2\b\u0010)\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010*\u001a\u00020+HÖ\u0001J\t\u0010,\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0013R\u0011\u0010\u0007\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0013R\u0011\u0010\b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0013R\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0013R\u0011\u0010\n\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0013R\u0011\u0010\u000b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0013R\u0011\u0010\f\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0013R\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0011¨\u0006-"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/MotionSpec;", "", "type", "", "startScale", "", "endScale", "startPanX", "endPanX", "startPanY", "endPanY", "startAngleDeg", "endAngleDeg", "easing", "<init>", "(Ljava/lang/String;DDDDDDDDLjava/lang/String;)V", "getType", "()Ljava/lang/String;", "getStartScale", "()D", "getEndScale", "getStartPanX", "getEndPanX", "getStartPanY", "getEndPanY", "getStartAngleDeg", "getEndAngleDeg", "getEasing", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class MotionSpec {
    private final String easing;
    private final double endAngleDeg;
    private final double endPanX;
    private final double endPanY;
    private final double endScale;
    private final double startAngleDeg;
    private final double startPanX;
    private final double startPanY;
    private final double startScale;
    private final String type;

    /* renamed from: component1, reason: from getter */
    public final String getType() {
        return this.type;
    }

    /* renamed from: component10, reason: from getter */
    public final String getEasing() {
        return this.easing;
    }

    /* renamed from: component2, reason: from getter */
    public final double getStartScale() {
        return this.startScale;
    }

    /* renamed from: component3, reason: from getter */
    public final double getEndScale() {
        return this.endScale;
    }

    /* renamed from: component4, reason: from getter */
    public final double getStartPanX() {
        return this.startPanX;
    }

    /* renamed from: component5, reason: from getter */
    public final double getEndPanX() {
        return this.endPanX;
    }

    /* renamed from: component6, reason: from getter */
    public final double getStartPanY() {
        return this.startPanY;
    }

    /* renamed from: component7, reason: from getter */
    public final double getEndPanY() {
        return this.endPanY;
    }

    /* renamed from: component8, reason: from getter */
    public final double getStartAngleDeg() {
        return this.startAngleDeg;
    }

    /* renamed from: component9, reason: from getter */
    public final double getEndAngleDeg() {
        return this.endAngleDeg;
    }

    public final MotionSpec copy(String type, double startScale, double endScale, double startPanX, double endPanX, double startPanY, double endPanY, double startAngleDeg, double endAngleDeg, String easing) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(easing, "easing");
        return new MotionSpec(type, startScale, endScale, startPanX, endPanX, startPanY, endPanY, startAngleDeg, endAngleDeg, easing);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MotionSpec)) {
            return false;
        }
        MotionSpec motionSpec = (MotionSpec) other;
        return Intrinsics.areEqual(this.type, motionSpec.type) && Double.compare(this.startScale, motionSpec.startScale) == 0 && Double.compare(this.endScale, motionSpec.endScale) == 0 && Double.compare(this.startPanX, motionSpec.startPanX) == 0 && Double.compare(this.endPanX, motionSpec.endPanX) == 0 && Double.compare(this.startPanY, motionSpec.startPanY) == 0 && Double.compare(this.endPanY, motionSpec.endPanY) == 0 && Double.compare(this.startAngleDeg, motionSpec.startAngleDeg) == 0 && Double.compare(this.endAngleDeg, motionSpec.endAngleDeg) == 0 && Intrinsics.areEqual(this.easing, motionSpec.easing);
    }

    public int hashCode() {
        return (((((((((((((((((this.type.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startScale)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.endScale)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startPanX)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.endPanX)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startPanY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.endPanY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startAngleDeg)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.endAngleDeg)) * 31) + this.easing.hashCode();
    }

    public String toString() {
        return "MotionSpec(type=" + this.type + ", startScale=" + this.startScale + ", endScale=" + this.endScale + ", startPanX=" + this.startPanX + ", endPanX=" + this.endPanX + ", startPanY=" + this.startPanY + ", endPanY=" + this.endPanY + ", startAngleDeg=" + this.startAngleDeg + ", endAngleDeg=" + this.endAngleDeg + ", easing=" + this.easing + ")";
    }

    public MotionSpec(String type, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, String easing) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(easing, "easing");
        this.type = type;
        this.startScale = d;
        this.endScale = d2;
        this.startPanX = d3;
        this.endPanX = d4;
        this.startPanY = d5;
        this.endPanY = d6;
        this.startAngleDeg = d7;
        this.endAngleDeg = d8;
        this.easing = easing;
    }

    public final String getType() {
        return this.type;
    }

    public final double getStartScale() {
        return this.startScale;
    }

    public final double getEndScale() {
        return this.endScale;
    }

    public final double getStartPanX() {
        return this.startPanX;
    }

    public final double getEndPanX() {
        return this.endPanX;
    }

    public final double getStartPanY() {
        return this.startPanY;
    }

    public final double getEndPanY() {
        return this.endPanY;
    }

    public final double getStartAngleDeg() {
        return this.startAngleDeg;
    }

    public final double getEndAngleDeg() {
        return this.endAngleDeg;
    }

    public /* synthetic */ MotionSpec(String str, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, String str2, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, (i & 2) != 0 ? 1.0d : d, (i & 4) == 0 ? d2 : 1.0d, (i & 8) != 0 ? 0.0d : d3, (i & 16) != 0 ? 0.0d : d4, (i & 32) != 0 ? 0.0d : d5, (i & 64) != 0 ? 0.0d : d6, (i & 128) != 0 ? 0.0d : d7, (i & 256) == 0 ? d8 : AudioStats.AUDIO_AMPLITUDE_NONE, (i & 512) != 0 ? "easeInOutQuad" : str2);
    }

    public final String getEasing() {
        return this.easing;
    }
}
