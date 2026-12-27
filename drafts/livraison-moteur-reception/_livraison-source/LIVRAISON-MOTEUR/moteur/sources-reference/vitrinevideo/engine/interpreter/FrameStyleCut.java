package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0012\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B3\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u000e\b\u0002\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t¢\u0006\u0004\b\u000b\u0010\fJ\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0005HÆ\u0003J\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0007HÆ\u0003¢\u0006\u0002\u0010\u0012J\u000f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\n0\tHÆ\u0003J>\u0010\u001a\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00072\u000e\b\u0002\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tHÆ\u0001¢\u0006\u0002\u0010\u001bJ\u0013\u0010\u001c\u001a\u00020\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÖ\u0001J\t\u0010 \u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0015\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\n\n\u0002\u0010\u0013\u001a\u0004\b\u0011\u0010\u0012R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015¨\u0006!"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/FrameStyleCut;", "", "atFrame", "", TtmlNode.TAG_STYLE, "", "zoom", "", "viewports", "", "Lcom/vitrinevideo/engine/interpreter/ViewportSpec;", "<init>", "(ILjava/lang/String;Ljava/lang/Double;Ljava/util/List;)V", "getAtFrame", "()I", "getStyle", "()Ljava/lang/String;", "getZoom", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getViewports", "()Ljava/util/List;", "component1", "component2", "component3", "component4", "copy", "(ILjava/lang/String;Ljava/lang/Double;Ljava/util/List;)Lcom/vitrinevideo/engine/interpreter/FrameStyleCut;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class FrameStyleCut {
    private final int atFrame;
    private final String style;
    private final List<ViewportSpec> viewports;
    private final Double zoom;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ FrameStyleCut copy$default(FrameStyleCut frameStyleCut, int i, String str, Double d, List list, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = frameStyleCut.atFrame;
        }
        if ((i2 & 2) != 0) {
            str = frameStyleCut.style;
        }
        if ((i2 & 4) != 0) {
            d = frameStyleCut.zoom;
        }
        if ((i2 & 8) != 0) {
            list = frameStyleCut.viewports;
        }
        return frameStyleCut.copy(i, str, d, list);
    }

    /* renamed from: component1, reason: from getter */
    public final int getAtFrame() {
        return this.atFrame;
    }

    /* renamed from: component2, reason: from getter */
    public final String getStyle() {
        return this.style;
    }

    /* renamed from: component3, reason: from getter */
    public final Double getZoom() {
        return this.zoom;
    }

    public final List<ViewportSpec> component4() {
        return this.viewports;
    }

    public final FrameStyleCut copy(int atFrame, String style, Double zoom, List<ViewportSpec> viewports) {
        Intrinsics.checkNotNullParameter(style, "style");
        Intrinsics.checkNotNullParameter(viewports, "viewports");
        return new FrameStyleCut(atFrame, style, zoom, viewports);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FrameStyleCut)) {
            return false;
        }
        FrameStyleCut frameStyleCut = (FrameStyleCut) other;
        return this.atFrame == frameStyleCut.atFrame && Intrinsics.areEqual(this.style, frameStyleCut.style) && Intrinsics.areEqual((Object) this.zoom, (Object) frameStyleCut.zoom) && Intrinsics.areEqual(this.viewports, frameStyleCut.viewports);
    }

    public int hashCode() {
        int iHashCode = ((this.atFrame * 31) + this.style.hashCode()) * 31;
        Double d = this.zoom;
        return ((iHashCode + (d == null ? 0 : d.hashCode())) * 31) + this.viewports.hashCode();
    }

    public String toString() {
        return "FrameStyleCut(atFrame=" + this.atFrame + ", style=" + this.style + ", zoom=" + this.zoom + ", viewports=" + this.viewports + ")";
    }

    public FrameStyleCut(int i, String style, Double d, List<ViewportSpec> viewports) {
        Intrinsics.checkNotNullParameter(style, "style");
        Intrinsics.checkNotNullParameter(viewports, "viewports");
        this.atFrame = i;
        this.style = style;
        this.zoom = d;
        this.viewports = viewports;
    }

    public final int getAtFrame() {
        return this.atFrame;
    }

    public final String getStyle() {
        return this.style;
    }

    public final Double getZoom() {
        return this.zoom;
    }

    public /* synthetic */ FrameStyleCut(int i, String str, Double d, List list, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, str, (i2 & 4) != 0 ? null : d, (i2 & 8) != 0 ? CollectionsKt.emptyList() : list);
    }

    public final List<ViewportSpec> getViewports() {
        return this.viewports;
    }
}
