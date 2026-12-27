package com.vitrinevideo.engine.graphics;

import kotlin.Metadata;

/* compiled from: WaveCurveEvaluator.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0013\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J;\u0010\u0015\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000b¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/graphics/CharTransform;", "", "dxPx", "", "dyPx", "rotationDeg", "scale", "alpha", "<init>", "(FFFFF)V", "getDxPx", "()F", "getDyPx", "getRotationDeg", "getScale", "getAlpha", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CharTransform {
    private final float alpha;
    private final float dxPx;
    private final float dyPx;
    private final float rotationDeg;
    private final float scale;

    public static /* synthetic */ CharTransform copy$default(CharTransform charTransform, float f, float f2, float f3, float f4, float f5, int i, Object obj) {
        if ((i & 1) != 0) {
            f = charTransform.dxPx;
        }
        if ((i & 2) != 0) {
            f2 = charTransform.dyPx;
        }
        float f6 = f2;
        if ((i & 4) != 0) {
            f3 = charTransform.rotationDeg;
        }
        float f7 = f3;
        if ((i & 8) != 0) {
            f4 = charTransform.scale;
        }
        float f8 = f4;
        if ((i & 16) != 0) {
            f5 = charTransform.alpha;
        }
        return charTransform.copy(f, f6, f7, f8, f5);
    }

    /* renamed from: component1, reason: from getter */
    public final float getDxPx() {
        return this.dxPx;
    }

    /* renamed from: component2, reason: from getter */
    public final float getDyPx() {
        return this.dyPx;
    }

    /* renamed from: component3, reason: from getter */
    public final float getRotationDeg() {
        return this.rotationDeg;
    }

    /* renamed from: component4, reason: from getter */
    public final float getScale() {
        return this.scale;
    }

    /* renamed from: component5, reason: from getter */
    public final float getAlpha() {
        return this.alpha;
    }

    public final CharTransform copy(float dxPx, float dyPx, float rotationDeg, float scale, float alpha) {
        return new CharTransform(dxPx, dyPx, rotationDeg, scale, alpha);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CharTransform)) {
            return false;
        }
        CharTransform charTransform = (CharTransform) other;
        return Float.compare(this.dxPx, charTransform.dxPx) == 0 && Float.compare(this.dyPx, charTransform.dyPx) == 0 && Float.compare(this.rotationDeg, charTransform.rotationDeg) == 0 && Float.compare(this.scale, charTransform.scale) == 0 && Float.compare(this.alpha, charTransform.alpha) == 0;
    }

    public int hashCode() {
        return (((((((Float.floatToIntBits(this.dxPx) * 31) + Float.floatToIntBits(this.dyPx)) * 31) + Float.floatToIntBits(this.rotationDeg)) * 31) + Float.floatToIntBits(this.scale)) * 31) + Float.floatToIntBits(this.alpha);
    }

    public String toString() {
        return "CharTransform(dxPx=" + this.dxPx + ", dyPx=" + this.dyPx + ", rotationDeg=" + this.rotationDeg + ", scale=" + this.scale + ", alpha=" + this.alpha + ")";
    }

    public CharTransform(float f, float f2, float f3, float f4, float f5) {
        this.dxPx = f;
        this.dyPx = f2;
        this.rotationDeg = f3;
        this.scale = f4;
        this.alpha = f5;
    }

    public final float getDxPx() {
        return this.dxPx;
    }

    public final float getDyPx() {
        return this.dyPx;
    }

    public final float getRotationDeg() {
        return this.rotationDeg;
    }

    public final float getScale() {
        return this.scale;
    }

    public final float getAlpha() {
        return this.alpha;
    }
}
