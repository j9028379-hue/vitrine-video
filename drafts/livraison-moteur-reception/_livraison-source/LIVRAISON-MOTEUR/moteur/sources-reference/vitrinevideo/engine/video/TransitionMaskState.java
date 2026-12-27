package com.vitrinevideo.engine.video;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.interpreter.TransitionType;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TransitionGeometry.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b!\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001Bm\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\b\b\u0002\u0010\t\u001a\u00020\u0005\u0012\b\b\u0002\u0010\n\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0005\u0012\b\b\u0002\u0010\f\u001a\u00020\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u000f\u0012\b\b\u0002\u0010\u0010\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0005¢\u0006\u0004\b\u0012\u0010\u0013J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\t\u0010$\u001a\u00020\u0005HÆ\u0003J\u000f\u0010%\u001a\b\u0012\u0004\u0012\u00020\b0\u0007HÆ\u0003J\t\u0010&\u001a\u00020\u0005HÆ\u0003J\t\u0010'\u001a\u00020\u0005HÆ\u0003J\t\u0010(\u001a\u00020\u0005HÆ\u0003J\t\u0010)\u001a\u00020\rHÆ\u0003J\t\u0010*\u001a\u00020\u000fHÆ\u0003J\t\u0010+\u001a\u00020\u0005HÆ\u0003J\t\u0010,\u001a\u00020\u0005HÆ\u0003Js\u0010-\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u00052\b\b\u0002\u0010\u000b\u001a\u00020\u00052\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\u00052\b\b\u0002\u0010\u0011\u001a\u00020\u0005HÆ\u0001J\u0013\u0010.\u001a\u00020\u000f2\b\u0010/\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00100\u001a\u000201HÖ\u0001J\t\u00102\u001a\u00020\rHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0017R\u0011\u0010\n\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0017R\u0011\u0010\u000b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0017R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0010\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0017R\u0011\u0010\u0011\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0017¨\u00063"}, d2 = {"Lcom/vitrinevideo/engine/video/TransitionMaskState;", "", "type", "Lcom/vitrinevideo/engine/interpreter/TransitionType;", "progressQ", "", "rects", "", "Lcom/vitrinevideo/engine/video/NormalizedRect;", "diagonalTopX", "diagonalBottomX", "alphaIncoming", "direction", "", "slideWhip", "", "slideProgress", "blurRadius", "<init>", "(Lcom/vitrinevideo/engine/interpreter/TransitionType;FLjava/util/List;FFFLjava/lang/String;ZFF)V", "getType", "()Lcom/vitrinevideo/engine/interpreter/TransitionType;", "getProgressQ", "()F", "getRects", "()Ljava/util/List;", "getDiagonalTopX", "getDiagonalBottomX", "getAlphaIncoming", "getDirection", "()Ljava/lang/String;", "getSlideWhip", "()Z", "getSlideProgress", "getBlurRadius", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TransitionMaskState {
    private final float alphaIncoming;
    private final float blurRadius;
    private final float diagonalBottomX;
    private final float diagonalTopX;
    private final String direction;
    private final float progressQ;
    private final List<NormalizedRect> rects;
    private final float slideProgress;
    private final boolean slideWhip;
    private final TransitionType type;

    /* renamed from: component1, reason: from getter */
    public final TransitionType getType() {
        return this.type;
    }

    /* renamed from: component10, reason: from getter */
    public final float getBlurRadius() {
        return this.blurRadius;
    }

    /* renamed from: component2, reason: from getter */
    public final float getProgressQ() {
        return this.progressQ;
    }

    public final List<NormalizedRect> component3() {
        return this.rects;
    }

    /* renamed from: component4, reason: from getter */
    public final float getDiagonalTopX() {
        return this.diagonalTopX;
    }

    /* renamed from: component5, reason: from getter */
    public final float getDiagonalBottomX() {
        return this.diagonalBottomX;
    }

    /* renamed from: component6, reason: from getter */
    public final float getAlphaIncoming() {
        return this.alphaIncoming;
    }

    /* renamed from: component7, reason: from getter */
    public final String getDirection() {
        return this.direction;
    }

    /* renamed from: component8, reason: from getter */
    public final boolean getSlideWhip() {
        return this.slideWhip;
    }

    /* renamed from: component9, reason: from getter */
    public final float getSlideProgress() {
        return this.slideProgress;
    }

    public final TransitionMaskState copy(TransitionType type, float progressQ, List<NormalizedRect> rects, float diagonalTopX, float diagonalBottomX, float alphaIncoming, String direction, boolean slideWhip, float slideProgress, float blurRadius) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(rects, "rects");
        Intrinsics.checkNotNullParameter(direction, "direction");
        return new TransitionMaskState(type, progressQ, rects, diagonalTopX, diagonalBottomX, alphaIncoming, direction, slideWhip, slideProgress, blurRadius);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TransitionMaskState)) {
            return false;
        }
        TransitionMaskState transitionMaskState = (TransitionMaskState) other;
        return this.type == transitionMaskState.type && Float.compare(this.progressQ, transitionMaskState.progressQ) == 0 && Intrinsics.areEqual(this.rects, transitionMaskState.rects) && Float.compare(this.diagonalTopX, transitionMaskState.diagonalTopX) == 0 && Float.compare(this.diagonalBottomX, transitionMaskState.diagonalBottomX) == 0 && Float.compare(this.alphaIncoming, transitionMaskState.alphaIncoming) == 0 && Intrinsics.areEqual(this.direction, transitionMaskState.direction) && this.slideWhip == transitionMaskState.slideWhip && Float.compare(this.slideProgress, transitionMaskState.slideProgress) == 0 && Float.compare(this.blurRadius, transitionMaskState.blurRadius) == 0;
    }

    public int hashCode() {
        return (((((((((((((((((this.type.hashCode() * 31) + Float.floatToIntBits(this.progressQ)) * 31) + this.rects.hashCode()) * 31) + Float.floatToIntBits(this.diagonalTopX)) * 31) + Float.floatToIntBits(this.diagonalBottomX)) * 31) + Float.floatToIntBits(this.alphaIncoming)) * 31) + this.direction.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.slideWhip)) * 31) + Float.floatToIntBits(this.slideProgress)) * 31) + Float.floatToIntBits(this.blurRadius);
    }

    public String toString() {
        return "TransitionMaskState(type=" + this.type + ", progressQ=" + this.progressQ + ", rects=" + this.rects + ", diagonalTopX=" + this.diagonalTopX + ", diagonalBottomX=" + this.diagonalBottomX + ", alphaIncoming=" + this.alphaIncoming + ", direction=" + this.direction + ", slideWhip=" + this.slideWhip + ", slideProgress=" + this.slideProgress + ", blurRadius=" + this.blurRadius + ")";
    }

    public TransitionMaskState(TransitionType type, float f, List<NormalizedRect> rects, float f2, float f3, float f4, String direction, boolean z, float f5, float f6) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(rects, "rects");
        Intrinsics.checkNotNullParameter(direction, "direction");
        this.type = type;
        this.progressQ = f;
        this.rects = rects;
        this.diagonalTopX = f2;
        this.diagonalBottomX = f3;
        this.alphaIncoming = f4;
        this.direction = direction;
        this.slideWhip = z;
        this.slideProgress = f5;
        this.blurRadius = f6;
    }

    public final TransitionType getType() {
        return this.type;
    }

    public final float getProgressQ() {
        return this.progressQ;
    }

    public /* synthetic */ TransitionMaskState(TransitionType transitionType, float f, List list, float f2, float f3, float f4, String str, boolean z, float f5, float f6, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(transitionType, f, (i & 4) != 0 ? CollectionsKt.emptyList() : list, (i & 8) != 0 ? 0.0f : f2, (i & 16) != 0 ? 0.0f : f3, (i & 32) != 0 ? 1.0f : f4, (i & 64) != 0 ? TtmlNode.RIGHT : str, (i & 128) != 0 ? false : z, (i & 256) != 0 ? 0.0f : f5, (i & 512) != 0 ? 0.0f : f6);
    }

    public final List<NormalizedRect> getRects() {
        return this.rects;
    }

    public final float getDiagonalTopX() {
        return this.diagonalTopX;
    }

    public final float getDiagonalBottomX() {
        return this.diagonalBottomX;
    }

    public final float getAlphaIncoming() {
        return this.alphaIncoming;
    }

    public final String getDirection() {
        return this.direction;
    }

    public final boolean getSlideWhip() {
        return this.slideWhip;
    }

    public final float getSlideProgress() {
        return this.slideProgress;
    }

    public final float getBlurRadius() {
        return this.blurRadius;
    }
}
