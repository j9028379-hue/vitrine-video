package com.vitrinevideo.engine.interpreter;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0015\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BI\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\n0\u0007\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0003\u0012\b\b\u0002\u0010\f\u001a\u00020\u0003¢\u0006\u0004\b\r\u0010\u000eJ\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0005HÆ\u0003J\u000f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\b0\u0007HÆ\u0003J\u000f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\n0\u0007HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003JQ\u0010\u001e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\n0\u00072\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u001f\u001a\u00020 2\b\u0010!\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\"\u001a\u00020\u0003HÖ\u0001J\t\u0010#\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0017\u0010\t\u001a\b\u0012\u0004\u0012\u00020\n0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0014R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0010R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0010¨\u0006$"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/GridLayoutSpec;", "", "dividerPx", "", "backgroundColorHex", "", "viewports", "", "Lcom/vitrinevideo/engine/interpreter/ViewportSpec;", "cellCuts", "Lcom/vitrinevideo/engine/interpreter/GridCellCut;", "rows", "columns", "<init>", "(ILjava/lang/String;Ljava/util/List;Ljava/util/List;II)V", "getDividerPx", "()I", "getBackgroundColorHex", "()Ljava/lang/String;", "getViewports", "()Ljava/util/List;", "getCellCuts", "getRows", "getColumns", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class GridLayoutSpec {
    private final String backgroundColorHex;
    private final List<GridCellCut> cellCuts;
    private final int columns;
    private final int dividerPx;
    private final int rows;
    private final List<ViewportSpec> viewports;

    public static /* synthetic */ GridLayoutSpec copy$default(GridLayoutSpec gridLayoutSpec, int i, String str, List list, List list2, int i2, int i3, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            i = gridLayoutSpec.dividerPx;
        }
        if ((i4 & 2) != 0) {
            str = gridLayoutSpec.backgroundColorHex;
        }
        String str2 = str;
        if ((i4 & 4) != 0) {
            list = gridLayoutSpec.viewports;
        }
        List list3 = list;
        if ((i4 & 8) != 0) {
            list2 = gridLayoutSpec.cellCuts;
        }
        List list4 = list2;
        if ((i4 & 16) != 0) {
            i2 = gridLayoutSpec.rows;
        }
        int i5 = i2;
        if ((i4 & 32) != 0) {
            i3 = gridLayoutSpec.columns;
        }
        return gridLayoutSpec.copy(i, str2, list3, list4, i5, i3);
    }

    /* renamed from: component1, reason: from getter */
    public final int getDividerPx() {
        return this.dividerPx;
    }

    /* renamed from: component2, reason: from getter */
    public final String getBackgroundColorHex() {
        return this.backgroundColorHex;
    }

    public final List<ViewportSpec> component3() {
        return this.viewports;
    }

    public final List<GridCellCut> component4() {
        return this.cellCuts;
    }

    /* renamed from: component5, reason: from getter */
    public final int getRows() {
        return this.rows;
    }

    /* renamed from: component6, reason: from getter */
    public final int getColumns() {
        return this.columns;
    }

    public final GridLayoutSpec copy(int dividerPx, String backgroundColorHex, List<ViewportSpec> viewports, List<GridCellCut> cellCuts, int rows, int columns) {
        Intrinsics.checkNotNullParameter(backgroundColorHex, "backgroundColorHex");
        Intrinsics.checkNotNullParameter(viewports, "viewports");
        Intrinsics.checkNotNullParameter(cellCuts, "cellCuts");
        return new GridLayoutSpec(dividerPx, backgroundColorHex, viewports, cellCuts, rows, columns);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GridLayoutSpec)) {
            return false;
        }
        GridLayoutSpec gridLayoutSpec = (GridLayoutSpec) other;
        return this.dividerPx == gridLayoutSpec.dividerPx && Intrinsics.areEqual(this.backgroundColorHex, gridLayoutSpec.backgroundColorHex) && Intrinsics.areEqual(this.viewports, gridLayoutSpec.viewports) && Intrinsics.areEqual(this.cellCuts, gridLayoutSpec.cellCuts) && this.rows == gridLayoutSpec.rows && this.columns == gridLayoutSpec.columns;
    }

    public int hashCode() {
        return (((((((((this.dividerPx * 31) + this.backgroundColorHex.hashCode()) * 31) + this.viewports.hashCode()) * 31) + this.cellCuts.hashCode()) * 31) + this.rows) * 31) + this.columns;
    }

    public String toString() {
        return "GridLayoutSpec(dividerPx=" + this.dividerPx + ", backgroundColorHex=" + this.backgroundColorHex + ", viewports=" + this.viewports + ", cellCuts=" + this.cellCuts + ", rows=" + this.rows + ", columns=" + this.columns + ")";
    }

    public GridLayoutSpec(int i, String backgroundColorHex, List<ViewportSpec> viewports, List<GridCellCut> cellCuts, int i2, int i3) {
        Intrinsics.checkNotNullParameter(backgroundColorHex, "backgroundColorHex");
        Intrinsics.checkNotNullParameter(viewports, "viewports");
        Intrinsics.checkNotNullParameter(cellCuts, "cellCuts");
        this.dividerPx = i;
        this.backgroundColorHex = backgroundColorHex;
        this.viewports = viewports;
        this.cellCuts = cellCuts;
        this.rows = i2;
        this.columns = i3;
    }

    public final int getDividerPx() {
        return this.dividerPx;
    }

    public /* synthetic */ GridLayoutSpec(int i, String str, List list, List list2, int i2, int i3, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, (i4 & 2) != 0 ? "#111111" : str, list, list2, (i4 & 16) != 0 ? 2 : i2, (i4 & 32) != 0 ? 2 : i3);
    }

    public final String getBackgroundColorHex() {
        return this.backgroundColorHex;
    }

    public final List<ViewportSpec> getViewports() {
        return this.viewports;
    }

    public final List<GridCellCut> getCellCuts() {
        return this.cellCuts;
    }

    public final int getRows() {
        return this.rows;
    }

    public final int getColumns() {
        return this.columns;
    }
}
