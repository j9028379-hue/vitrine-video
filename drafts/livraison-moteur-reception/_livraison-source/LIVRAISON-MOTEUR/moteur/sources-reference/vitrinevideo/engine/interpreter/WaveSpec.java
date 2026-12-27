package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B-\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006¢\u0006\u0004\b\t\u0010\nJ\u000f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0006HÆ\u0003J7\u0010\u0015\u001a\u00020\u00002\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000e¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/WaveSpec;", "", "keyframes", "", "Lcom/vitrinevideo/engine/interpreter/WaveKeyframe;", "charIntervalRefFrames", "", "linePauseRefFrames", "timeAdaptation", "<init>", "(Ljava/util/List;DDD)V", "getKeyframes", "()Ljava/util/List;", "getCharIntervalRefFrames", "()D", "getLinePauseRefFrames", "getTimeAdaptation", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class WaveSpec {
    private final double charIntervalRefFrames;
    private final List<WaveKeyframe> keyframes;
    private final double linePauseRefFrames;
    private final double timeAdaptation;

    public static /* synthetic */ WaveSpec copy$default(WaveSpec waveSpec, List list, double d, double d2, double d3, int i, Object obj) {
        if ((i & 1) != 0) {
            list = waveSpec.keyframes;
        }
        if ((i & 2) != 0) {
            d = waveSpec.charIntervalRefFrames;
        }
        double d4 = d;
        if ((i & 4) != 0) {
            d2 = waveSpec.linePauseRefFrames;
        }
        double d5 = d2;
        if ((i & 8) != 0) {
            d3 = waveSpec.timeAdaptation;
        }
        return waveSpec.copy(list, d4, d5, d3);
    }

    public final List<WaveKeyframe> component1() {
        return this.keyframes;
    }

    /* renamed from: component2, reason: from getter */
    public final double getCharIntervalRefFrames() {
        return this.charIntervalRefFrames;
    }

    /* renamed from: component3, reason: from getter */
    public final double getLinePauseRefFrames() {
        return this.linePauseRefFrames;
    }

    /* renamed from: component4, reason: from getter */
    public final double getTimeAdaptation() {
        return this.timeAdaptation;
    }

    public final WaveSpec copy(List<WaveKeyframe> keyframes, double charIntervalRefFrames, double linePauseRefFrames, double timeAdaptation) {
        Intrinsics.checkNotNullParameter(keyframes, "keyframes");
        return new WaveSpec(keyframes, charIntervalRefFrames, linePauseRefFrames, timeAdaptation);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WaveSpec)) {
            return false;
        }
        WaveSpec waveSpec = (WaveSpec) other;
        return Intrinsics.areEqual(this.keyframes, waveSpec.keyframes) && Double.compare(this.charIntervalRefFrames, waveSpec.charIntervalRefFrames) == 0 && Double.compare(this.linePauseRefFrames, waveSpec.linePauseRefFrames) == 0 && Double.compare(this.timeAdaptation, waveSpec.timeAdaptation) == 0;
    }

    public int hashCode() {
        return (((((this.keyframes.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.charIntervalRefFrames)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.linePauseRefFrames)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.timeAdaptation);
    }

    public String toString() {
        return "WaveSpec(keyframes=" + this.keyframes + ", charIntervalRefFrames=" + this.charIntervalRefFrames + ", linePauseRefFrames=" + this.linePauseRefFrames + ", timeAdaptation=" + this.timeAdaptation + ")";
    }

    public WaveSpec(List<WaveKeyframe> keyframes, double d, double d2, double d3) {
        Intrinsics.checkNotNullParameter(keyframes, "keyframes");
        this.keyframes = keyframes;
        this.charIntervalRefFrames = d;
        this.linePauseRefFrames = d2;
        this.timeAdaptation = d3;
    }

    public final List<WaveKeyframe> getKeyframes() {
        return this.keyframes;
    }

    public final double getCharIntervalRefFrames() {
        return this.charIntervalRefFrames;
    }

    public final double getLinePauseRefFrames() {
        return this.linePauseRefFrames;
    }

    public final double getTimeAdaptation() {
        return this.timeAdaptation;
    }
}
