package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J'\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\t¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/ViewportSpec;", "", "cx", "", "cy", "zoom", "<init>", "(DDD)V", "getCx", "()D", "getCy", "getZoom", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ViewportSpec {
    private final double cx;
    private final double cy;
    private final double zoom;

    public static /* synthetic */ ViewportSpec copy$default(ViewportSpec viewportSpec, double d, double d2, double d3, int i, Object obj) {
        if ((i & 1) != 0) {
            d = viewportSpec.cx;
        }
        double d4 = d;
        if ((i & 2) != 0) {
            d2 = viewportSpec.cy;
        }
        double d5 = d2;
        if ((i & 4) != 0) {
            d3 = viewportSpec.zoom;
        }
        return viewportSpec.copy(d4, d5, d3);
    }

    /* renamed from: component1, reason: from getter */
    public final double getCx() {
        return this.cx;
    }

    /* renamed from: component2, reason: from getter */
    public final double getCy() {
        return this.cy;
    }

    /* renamed from: component3, reason: from getter */
    public final double getZoom() {
        return this.zoom;
    }

    public final ViewportSpec copy(double cx, double cy, double zoom) {
        return new ViewportSpec(cx, cy, zoom);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ViewportSpec)) {
            return false;
        }
        ViewportSpec viewportSpec = (ViewportSpec) other;
        return Double.compare(this.cx, viewportSpec.cx) == 0 && Double.compare(this.cy, viewportSpec.cy) == 0 && Double.compare(this.zoom, viewportSpec.zoom) == 0;
    }

    public int hashCode() {
        return (((EngineConfig$$ExternalSyntheticBackport0.m(this.cx) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.cy)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.zoom);
    }

    public String toString() {
        return "ViewportSpec(cx=" + this.cx + ", cy=" + this.cy + ", zoom=" + this.zoom + ")";
    }

    public ViewportSpec(double d, double d2, double d3) {
        this.cx = d;
        this.cy = d2;
        this.zoom = d3;
    }

    public final double getCx() {
        return this.cx;
    }

    public final double getCy() {
        return this.cy;
    }

    public final double getZoom() {
        return this.zoom;
    }
}
