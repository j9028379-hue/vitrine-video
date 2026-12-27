package com.vitrinevideo.engine.interpreter;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005HÆ\u0003J#\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00030\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b¨\u0006\u0015"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/GridCellCut;", "", "atFrame", "", "order", "", "<init>", "(ILjava/util/List;)V", "getAtFrame", "()I", "getOrder", "()Ljava/util/List;", "component1", "component2", "copy", "equals", "", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class GridCellCut {
    private final int atFrame;
    private final List<Integer> order;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ GridCellCut copy$default(GridCellCut gridCellCut, int i, List list, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = gridCellCut.atFrame;
        }
        if ((i2 & 2) != 0) {
            list = gridCellCut.order;
        }
        return gridCellCut.copy(i, list);
    }

    /* renamed from: component1, reason: from getter */
    public final int getAtFrame() {
        return this.atFrame;
    }

    public final List<Integer> component2() {
        return this.order;
    }

    public final GridCellCut copy(int atFrame, List<Integer> order) {
        Intrinsics.checkNotNullParameter(order, "order");
        return new GridCellCut(atFrame, order);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GridCellCut)) {
            return false;
        }
        GridCellCut gridCellCut = (GridCellCut) other;
        return this.atFrame == gridCellCut.atFrame && Intrinsics.areEqual(this.order, gridCellCut.order);
    }

    public int hashCode() {
        return (this.atFrame * 31) + this.order.hashCode();
    }

    public String toString() {
        return "GridCellCut(atFrame=" + this.atFrame + ", order=" + this.order + ")";
    }

    public GridCellCut(int i, List<Integer> order) {
        Intrinsics.checkNotNullParameter(order, "order");
        this.atFrame = i;
        this.order = order;
    }

    public final int getAtFrame() {
        return this.atFrame;
    }

    public final List<Integer> getOrder() {
        return this.order;
    }
}
