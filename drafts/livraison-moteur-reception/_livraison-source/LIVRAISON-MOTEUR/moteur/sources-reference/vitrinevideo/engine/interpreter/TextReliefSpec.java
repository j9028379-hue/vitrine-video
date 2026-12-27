package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0016\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0005¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0005HÆ\u0003JE\u0010\u001a\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001e\u001a\u00020\u001fHÖ\u0001J\t\u0010 \u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000fR\u0011\u0010\u0007\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000fR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\rR\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000f¨\u0006!"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextReliefSpec;", "", "shadowColorRgba", "", "shadowDxPx", "", "shadowDyPx", "shadowBlurPx", "strokeColorRgba", "strokeWidthPx", "<init>", "(Ljava/lang/String;DDDLjava/lang/String;D)V", "getShadowColorRgba", "()Ljava/lang/String;", "getShadowDxPx", "()D", "getShadowDyPx", "getShadowBlurPx", "getStrokeColorRgba", "getStrokeWidthPx", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextReliefSpec {
    private final double shadowBlurPx;
    private final String shadowColorRgba;
    private final double shadowDxPx;
    private final double shadowDyPx;
    private final String strokeColorRgba;
    private final double strokeWidthPx;

    /* renamed from: component1, reason: from getter */
    public final String getShadowColorRgba() {
        return this.shadowColorRgba;
    }

    /* renamed from: component2, reason: from getter */
    public final double getShadowDxPx() {
        return this.shadowDxPx;
    }

    /* renamed from: component3, reason: from getter */
    public final double getShadowDyPx() {
        return this.shadowDyPx;
    }

    /* renamed from: component4, reason: from getter */
    public final double getShadowBlurPx() {
        return this.shadowBlurPx;
    }

    /* renamed from: component5, reason: from getter */
    public final String getStrokeColorRgba() {
        return this.strokeColorRgba;
    }

    /* renamed from: component6, reason: from getter */
    public final double getStrokeWidthPx() {
        return this.strokeWidthPx;
    }

    public final TextReliefSpec copy(String shadowColorRgba, double shadowDxPx, double shadowDyPx, double shadowBlurPx, String strokeColorRgba, double strokeWidthPx) {
        Intrinsics.checkNotNullParameter(shadowColorRgba, "shadowColorRgba");
        Intrinsics.checkNotNullParameter(strokeColorRgba, "strokeColorRgba");
        return new TextReliefSpec(shadowColorRgba, shadowDxPx, shadowDyPx, shadowBlurPx, strokeColorRgba, strokeWidthPx);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextReliefSpec)) {
            return false;
        }
        TextReliefSpec textReliefSpec = (TextReliefSpec) other;
        return Intrinsics.areEqual(this.shadowColorRgba, textReliefSpec.shadowColorRgba) && Double.compare(this.shadowDxPx, textReliefSpec.shadowDxPx) == 0 && Double.compare(this.shadowDyPx, textReliefSpec.shadowDyPx) == 0 && Double.compare(this.shadowBlurPx, textReliefSpec.shadowBlurPx) == 0 && Intrinsics.areEqual(this.strokeColorRgba, textReliefSpec.strokeColorRgba) && Double.compare(this.strokeWidthPx, textReliefSpec.strokeWidthPx) == 0;
    }

    public int hashCode() {
        return (((((((((this.shadowColorRgba.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.shadowDxPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.shadowDyPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.shadowBlurPx)) * 31) + this.strokeColorRgba.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.strokeWidthPx);
    }

    public String toString() {
        return "TextReliefSpec(shadowColorRgba=" + this.shadowColorRgba + ", shadowDxPx=" + this.shadowDxPx + ", shadowDyPx=" + this.shadowDyPx + ", shadowBlurPx=" + this.shadowBlurPx + ", strokeColorRgba=" + this.strokeColorRgba + ", strokeWidthPx=" + this.strokeWidthPx + ")";
    }

    public TextReliefSpec(String shadowColorRgba, double d, double d2, double d3, String strokeColorRgba, double d4) {
        Intrinsics.checkNotNullParameter(shadowColorRgba, "shadowColorRgba");
        Intrinsics.checkNotNullParameter(strokeColorRgba, "strokeColorRgba");
        this.shadowColorRgba = shadowColorRgba;
        this.shadowDxPx = d;
        this.shadowDyPx = d2;
        this.shadowBlurPx = d3;
        this.strokeColorRgba = strokeColorRgba;
        this.strokeWidthPx = d4;
    }

    public final String getShadowColorRgba() {
        return this.shadowColorRgba;
    }

    public final double getShadowDxPx() {
        return this.shadowDxPx;
    }

    public final double getShadowDyPx() {
        return this.shadowDyPx;
    }

    public final double getShadowBlurPx() {
        return this.shadowBlurPx;
    }

    public final String getStrokeColorRgba() {
        return this.strokeColorRgba;
    }

    public final double getStrokeWidthPx() {
        return this.strokeWidthPx;
    }
}
