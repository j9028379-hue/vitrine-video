package com.vitrinevideo.engine.video;

import kotlin.Metadata;

/* compiled from: VitrineSceneGlEffect.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0004\b\u0007\u0010\bJ\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J1\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0016\u001a\u00020\u0017HÖ\u0001J\t\u0010\u0018\u001a\u00020\u0019HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\n¨\u0006\u001a"}, d2 = {"Lcom/vitrinevideo/engine/video/ShotTransform;", "", "zoom", "", "panX", "panY", "angleDeg", "<init>", "(FFFF)V", "getZoom", "()F", "getPanX", "getPanY", "getAngleDeg", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
final /* data */ class ShotTransform {
    private final float angleDeg;
    private final float panX;
    private final float panY;
    private final float zoom;

    public static /* synthetic */ ShotTransform copy$default(ShotTransform shotTransform, float f, float f2, float f3, float f4, int i, Object obj) {
        if ((i & 1) != 0) {
            f = shotTransform.zoom;
        }
        if ((i & 2) != 0) {
            f2 = shotTransform.panX;
        }
        if ((i & 4) != 0) {
            f3 = shotTransform.panY;
        }
        if ((i & 8) != 0) {
            f4 = shotTransform.angleDeg;
        }
        return shotTransform.copy(f, f2, f3, f4);
    }

    /* renamed from: component1, reason: from getter */
    public final float getZoom() {
        return this.zoom;
    }

    /* renamed from: component2, reason: from getter */
    public final float getPanX() {
        return this.panX;
    }

    /* renamed from: component3, reason: from getter */
    public final float getPanY() {
        return this.panY;
    }

    /* renamed from: component4, reason: from getter */
    public final float getAngleDeg() {
        return this.angleDeg;
    }

    public final ShotTransform copy(float zoom, float panX, float panY, float angleDeg) {
        return new ShotTransform(zoom, panX, panY, angleDeg);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ShotTransform)) {
            return false;
        }
        ShotTransform shotTransform = (ShotTransform) other;
        return Float.compare(this.zoom, shotTransform.zoom) == 0 && Float.compare(this.panX, shotTransform.panX) == 0 && Float.compare(this.panY, shotTransform.panY) == 0 && Float.compare(this.angleDeg, shotTransform.angleDeg) == 0;
    }

    public int hashCode() {
        return (((((Float.floatToIntBits(this.zoom) * 31) + Float.floatToIntBits(this.panX)) * 31) + Float.floatToIntBits(this.panY)) * 31) + Float.floatToIntBits(this.angleDeg);
    }

    public String toString() {
        return "ShotTransform(zoom=" + this.zoom + ", panX=" + this.panX + ", panY=" + this.panY + ", angleDeg=" + this.angleDeg + ")";
    }

    public ShotTransform(float f, float f2, float f3, float f4) {
        this.zoom = f;
        this.panX = f2;
        this.panY = f3;
        this.angleDeg = f4;
    }

    public final float getAngleDeg() {
        return this.angleDeg;
    }

    public final float getPanX() {
        return this.panX;
    }

    public final float getPanY() {
        return this.panY;
    }

    public final float getZoom() {
        return this.zoom;
    }
}
