package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0013\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J;\u0010\u0015\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000b¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/WaveKeyframe;", "", "ageRefFrames", "", "dxPx", "dyPx", "rotationDeg", "scale", "<init>", "(DDDDD)V", "getAgeRefFrames", "()D", "getDxPx", "getDyPx", "getRotationDeg", "getScale", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class WaveKeyframe {
    private final double ageRefFrames;
    private final double dxPx;
    private final double dyPx;
    private final double rotationDeg;
    private final double scale;

    /* renamed from: component1, reason: from getter */
    public final double getAgeRefFrames() {
        return this.ageRefFrames;
    }

    /* renamed from: component2, reason: from getter */
    public final double getDxPx() {
        return this.dxPx;
    }

    /* renamed from: component3, reason: from getter */
    public final double getDyPx() {
        return this.dyPx;
    }

    /* renamed from: component4, reason: from getter */
    public final double getRotationDeg() {
        return this.rotationDeg;
    }

    /* renamed from: component5, reason: from getter */
    public final double getScale() {
        return this.scale;
    }

    public final WaveKeyframe copy(double ageRefFrames, double dxPx, double dyPx, double rotationDeg, double scale) {
        return new WaveKeyframe(ageRefFrames, dxPx, dyPx, rotationDeg, scale);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WaveKeyframe)) {
            return false;
        }
        WaveKeyframe waveKeyframe = (WaveKeyframe) other;
        return Double.compare(this.ageRefFrames, waveKeyframe.ageRefFrames) == 0 && Double.compare(this.dxPx, waveKeyframe.dxPx) == 0 && Double.compare(this.dyPx, waveKeyframe.dyPx) == 0 && Double.compare(this.rotationDeg, waveKeyframe.rotationDeg) == 0 && Double.compare(this.scale, waveKeyframe.scale) == 0;
    }

    public int hashCode() {
        return (((((((EngineConfig$$ExternalSyntheticBackport0.m(this.ageRefFrames) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.dxPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.dyPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.rotationDeg)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.scale);
    }

    public String toString() {
        return "WaveKeyframe(ageRefFrames=" + this.ageRefFrames + ", dxPx=" + this.dxPx + ", dyPx=" + this.dyPx + ", rotationDeg=" + this.rotationDeg + ", scale=" + this.scale + ")";
    }

    public WaveKeyframe(double d, double d2, double d3, double d4, double d5) {
        this.ageRefFrames = d;
        this.dxPx = d2;
        this.dyPx = d3;
        this.rotationDeg = d4;
        this.scale = d5;
    }

    public final double getAgeRefFrames() {
        return this.ageRefFrames;
    }

    public final double getDxPx() {
        return this.dxPx;
    }

    public final double getDyPx() {
        return this.dyPx;
    }

    public final double getRotationDeg() {
        return this.rotationDeg;
    }

    public final double getScale() {
        return this.scale;
    }
}
