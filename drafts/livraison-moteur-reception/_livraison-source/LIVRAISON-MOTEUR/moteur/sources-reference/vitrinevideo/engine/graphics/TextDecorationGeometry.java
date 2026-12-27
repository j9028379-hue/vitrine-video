package com.vitrinevideo.engine.graphics;

import kotlin.Metadata;

/* compiled from: TextDecorationGeometry.kt */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u001d\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\t¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextDecorationGeometry;", "", "<init>", "()V", "strikethroughWidthPx", "", "fontSizePx", "configuredPx", "", "(FLjava/lang/Double;)F", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TextDecorationGeometry {
    public static final TextDecorationGeometry INSTANCE = new TextDecorationGeometry();

    private TextDecorationGeometry() {
    }

    public final float strikethroughWidthPx(float fontSizePx, Double configuredPx) {
        Float f = null;
        if (configuredPx != null) {
            Float fValueOf = Float.valueOf((float) configuredPx.doubleValue());
            float fFloatValue = fValueOf.floatValue();
            if (fFloatValue > 0.0f && !Float.isInfinite(fFloatValue) && !Float.isNaN(fFloatValue)) {
                f = fValueOf;
            }
        }
        return f != null ? f.floatValue() : Math.max(4.0f, fontSizePx * 0.08f);
    }
}
