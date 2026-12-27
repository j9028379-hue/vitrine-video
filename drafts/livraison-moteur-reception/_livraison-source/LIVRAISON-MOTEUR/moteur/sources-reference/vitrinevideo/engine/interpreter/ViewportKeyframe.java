package com.vitrinevideo.engine.interpreter;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0003¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J'\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\t¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/ViewportKeyframe;", "", NotificationCompat.CATEGORY_PROGRESS, "", "cx", "cy", "<init>", "(DDD)V", "getProgress", "()D", "getCx", "getCy", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ViewportKeyframe {
    private final double cx;
    private final double cy;
    private final double progress;

    public static /* synthetic */ ViewportKeyframe copy$default(ViewportKeyframe viewportKeyframe, double d, double d2, double d3, int i, Object obj) {
        if ((i & 1) != 0) {
            d = viewportKeyframe.progress;
        }
        double d4 = d;
        if ((i & 2) != 0) {
            d2 = viewportKeyframe.cx;
        }
        double d5 = d2;
        if ((i & 4) != 0) {
            d3 = viewportKeyframe.cy;
        }
        return viewportKeyframe.copy(d4, d5, d3);
    }

    /* renamed from: component1, reason: from getter */
    public final double getProgress() {
        return this.progress;
    }

    /* renamed from: component2, reason: from getter */
    public final double getCx() {
        return this.cx;
    }

    /* renamed from: component3, reason: from getter */
    public final double getCy() {
        return this.cy;
    }

    public final ViewportKeyframe copy(double progress, double cx, double cy) {
        return new ViewportKeyframe(progress, cx, cy);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ViewportKeyframe)) {
            return false;
        }
        ViewportKeyframe viewportKeyframe = (ViewportKeyframe) other;
        return Double.compare(this.progress, viewportKeyframe.progress) == 0 && Double.compare(this.cx, viewportKeyframe.cx) == 0 && Double.compare(this.cy, viewportKeyframe.cy) == 0;
    }

    public int hashCode() {
        return (((EngineConfig$$ExternalSyntheticBackport0.m(this.progress) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.cx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.cy);
    }

    public String toString() {
        return "ViewportKeyframe(progress=" + this.progress + ", cx=" + this.cx + ", cy=" + this.cy + ")";
    }

    public ViewportKeyframe(double d, double d2, double d3) {
        this.progress = d;
        this.cx = d2;
        this.cy = d3;
    }

    public /* synthetic */ ViewportKeyframe(double d, double d2, double d3, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(d, d2, (i & 4) != 0 ? 0.5d : d3);
    }

    public final double getProgress() {
        return this.progress;
    }

    public final double getCx() {
        return this.cx;
    }

    public final double getCy() {
        return this.cy;
    }
}
