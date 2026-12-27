package com.vitrinevideo.engine.graphics;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;

/* compiled from: TextMotionEvaluator.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0013\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J;\u0010\u0015\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000b¨\u0006\u001d"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextMotionFrame;", "", NotificationCompat.CATEGORY_PROGRESS, "", "opacity", "riseOffsetPx", "priceSettleOffsetPx", "revealWidthPx", "<init>", "(FFFFF)V", "getProgress", "()F", "getOpacity", "getRiseOffsetPx", "getPriceSettleOffsetPx", "getRevealWidthPx", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextMotionFrame {
    private final float opacity;
    private final float priceSettleOffsetPx;
    private final float progress;
    private final float revealWidthPx;
    private final float riseOffsetPx;

    public static /* synthetic */ TextMotionFrame copy$default(TextMotionFrame textMotionFrame, float f, float f2, float f3, float f4, float f5, int i, Object obj) {
        if ((i & 1) != 0) {
            f = textMotionFrame.progress;
        }
        if ((i & 2) != 0) {
            f2 = textMotionFrame.opacity;
        }
        float f6 = f2;
        if ((i & 4) != 0) {
            f3 = textMotionFrame.riseOffsetPx;
        }
        float f7 = f3;
        if ((i & 8) != 0) {
            f4 = textMotionFrame.priceSettleOffsetPx;
        }
        float f8 = f4;
        if ((i & 16) != 0) {
            f5 = textMotionFrame.revealWidthPx;
        }
        return textMotionFrame.copy(f, f6, f7, f8, f5);
    }

    /* renamed from: component1, reason: from getter */
    public final float getProgress() {
        return this.progress;
    }

    /* renamed from: component2, reason: from getter */
    public final float getOpacity() {
        return this.opacity;
    }

    /* renamed from: component3, reason: from getter */
    public final float getRiseOffsetPx() {
        return this.riseOffsetPx;
    }

    /* renamed from: component4, reason: from getter */
    public final float getPriceSettleOffsetPx() {
        return this.priceSettleOffsetPx;
    }

    /* renamed from: component5, reason: from getter */
    public final float getRevealWidthPx() {
        return this.revealWidthPx;
    }

    public final TextMotionFrame copy(float progress, float opacity, float riseOffsetPx, float priceSettleOffsetPx, float revealWidthPx) {
        return new TextMotionFrame(progress, opacity, riseOffsetPx, priceSettleOffsetPx, revealWidthPx);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextMotionFrame)) {
            return false;
        }
        TextMotionFrame textMotionFrame = (TextMotionFrame) other;
        return Float.compare(this.progress, textMotionFrame.progress) == 0 && Float.compare(this.opacity, textMotionFrame.opacity) == 0 && Float.compare(this.riseOffsetPx, textMotionFrame.riseOffsetPx) == 0 && Float.compare(this.priceSettleOffsetPx, textMotionFrame.priceSettleOffsetPx) == 0 && Float.compare(this.revealWidthPx, textMotionFrame.revealWidthPx) == 0;
    }

    public int hashCode() {
        return (((((((Float.floatToIntBits(this.progress) * 31) + Float.floatToIntBits(this.opacity)) * 31) + Float.floatToIntBits(this.riseOffsetPx)) * 31) + Float.floatToIntBits(this.priceSettleOffsetPx)) * 31) + Float.floatToIntBits(this.revealWidthPx);
    }

    public String toString() {
        return "TextMotionFrame(progress=" + this.progress + ", opacity=" + this.opacity + ", riseOffsetPx=" + this.riseOffsetPx + ", priceSettleOffsetPx=" + this.priceSettleOffsetPx + ", revealWidthPx=" + this.revealWidthPx + ")";
    }

    public TextMotionFrame(float f, float f2, float f3, float f4, float f5) {
        this.progress = f;
        this.opacity = f2;
        this.riseOffsetPx = f3;
        this.priceSettleOffsetPx = f4;
        this.revealWidthPx = f5;
    }

    public final float getProgress() {
        return this.progress;
    }

    public final float getOpacity() {
        return this.opacity;
    }

    public final float getRiseOffsetPx() {
        return this.riseOffsetPx;
    }

    public final float getPriceSettleOffsetPx() {
        return this.priceSettleOffsetPx;
    }

    public final float getRevealWidthPx() {
        return this.revealWidthPx;
    }
}
