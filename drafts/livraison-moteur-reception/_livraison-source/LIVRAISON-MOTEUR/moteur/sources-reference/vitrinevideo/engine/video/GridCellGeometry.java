package com.vitrinevideo.engine.video;

import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;

/* compiled from: GridCellGeometry.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\"\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00052\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/video/GridCellGeometry;", "", "<init>", "()V", "samplingSpan", "Lkotlin/Pair;", "", "rows", "", "columns", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GridCellGeometry {
    public static final GridCellGeometry INSTANCE = new GridCellGeometry();

    private GridCellGeometry() {
    }

    public final Pair<Float, Float> samplingSpan(int rows, int columns) {
        if (rows <= 0) {
            throw new IllegalArgumentException("rows must be positive".toString());
        }
        if (columns <= 0) {
            throw new IllegalArgumentException("columns must be positive".toString());
        }
        if (rows > columns) {
            return TuplesKt.to(Float.valueOf(1.0f), Float.valueOf(columns / rows));
        }
        return TuplesKt.to(Float.valueOf(rows / columns), Float.valueOf(1.0f));
    }
}
