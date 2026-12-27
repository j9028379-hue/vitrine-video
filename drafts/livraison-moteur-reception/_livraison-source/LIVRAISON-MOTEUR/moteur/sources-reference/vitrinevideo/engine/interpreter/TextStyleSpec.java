package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0016\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001BA\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\b\b\u0002\u0010\t\u001a\u00020\n¢\u0006\u0004\b\u000b\u0010\fJ\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001c\u001a\u00020\nHÆ\u0003JO\u0010\u001d\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\nHÆ\u0001J\u0013\u0010\u001e\u001a\u00020\n2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010 \u001a\u00020!HÖ\u0001J\t\u0010\"\u001a\u00020#HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000eR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000eR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000eR\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015¨\u0006$"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextStyleSpec;", "", "fontSizePx", "", "maxWidthPx", "lineSpacingPx", "twoLineBaseY", "singleLineBaseY", "emRefPx", "alignTopBand", "", "<init>", "(DDDDDDZ)V", "getFontSizePx", "()D", "getMaxWidthPx", "getLineSpacingPx", "getTwoLineBaseY", "getSingleLineBaseY", "getEmRefPx", "getAlignTopBand", "()Z", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextStyleSpec {
    private final boolean alignTopBand;
    private final double emRefPx;
    private final double fontSizePx;
    private final double lineSpacingPx;
    private final double maxWidthPx;
    private final double singleLineBaseY;
    private final double twoLineBaseY;

    /* renamed from: component1, reason: from getter */
    public final double getFontSizePx() {
        return this.fontSizePx;
    }

    /* renamed from: component2, reason: from getter */
    public final double getMaxWidthPx() {
        return this.maxWidthPx;
    }

    /* renamed from: component3, reason: from getter */
    public final double getLineSpacingPx() {
        return this.lineSpacingPx;
    }

    /* renamed from: component4, reason: from getter */
    public final double getTwoLineBaseY() {
        return this.twoLineBaseY;
    }

    /* renamed from: component5, reason: from getter */
    public final double getSingleLineBaseY() {
        return this.singleLineBaseY;
    }

    /* renamed from: component6, reason: from getter */
    public final double getEmRefPx() {
        return this.emRefPx;
    }

    /* renamed from: component7, reason: from getter */
    public final boolean getAlignTopBand() {
        return this.alignTopBand;
    }

    public final TextStyleSpec copy(double fontSizePx, double maxWidthPx, double lineSpacingPx, double twoLineBaseY, double singleLineBaseY, double emRefPx, boolean alignTopBand) {
        return new TextStyleSpec(fontSizePx, maxWidthPx, lineSpacingPx, twoLineBaseY, singleLineBaseY, emRefPx, alignTopBand);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextStyleSpec)) {
            return false;
        }
        TextStyleSpec textStyleSpec = (TextStyleSpec) other;
        return Double.compare(this.fontSizePx, textStyleSpec.fontSizePx) == 0 && Double.compare(this.maxWidthPx, textStyleSpec.maxWidthPx) == 0 && Double.compare(this.lineSpacingPx, textStyleSpec.lineSpacingPx) == 0 && Double.compare(this.twoLineBaseY, textStyleSpec.twoLineBaseY) == 0 && Double.compare(this.singleLineBaseY, textStyleSpec.singleLineBaseY) == 0 && Double.compare(this.emRefPx, textStyleSpec.emRefPx) == 0 && this.alignTopBand == textStyleSpec.alignTopBand;
    }

    public int hashCode() {
        return (((((((((((EngineConfig$$ExternalSyntheticBackport0.m(this.fontSizePx) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.maxWidthPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.lineSpacingPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.twoLineBaseY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.singleLineBaseY)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.emRefPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.alignTopBand);
    }

    public String toString() {
        return "TextStyleSpec(fontSizePx=" + this.fontSizePx + ", maxWidthPx=" + this.maxWidthPx + ", lineSpacingPx=" + this.lineSpacingPx + ", twoLineBaseY=" + this.twoLineBaseY + ", singleLineBaseY=" + this.singleLineBaseY + ", emRefPx=" + this.emRefPx + ", alignTopBand=" + this.alignTopBand + ")";
    }

    public TextStyleSpec(double d, double d2, double d3, double d4, double d5, double d6, boolean z) {
        this.fontSizePx = d;
        this.maxWidthPx = d2;
        this.lineSpacingPx = d3;
        this.twoLineBaseY = d4;
        this.singleLineBaseY = d5;
        this.emRefPx = d6;
        this.alignTopBand = z;
    }

    public /* synthetic */ TextStyleSpec(double d, double d2, double d3, double d4, double d5, double d6, boolean z, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(d, d2, d3, d4, d5, d6, (i & 64) != 0 ? false : z);
    }

    public final double getFontSizePx() {
        return this.fontSizePx;
    }

    public final double getMaxWidthPx() {
        return this.maxWidthPx;
    }

    public final double getLineSpacingPx() {
        return this.lineSpacingPx;
    }

    public final double getTwoLineBaseY() {
        return this.twoLineBaseY;
    }

    public final double getSingleLineBaseY() {
        return this.singleLineBaseY;
    }

    public final double getEmRefPx() {
        return this.emRefPx;
    }

    public final boolean getAlignTopBand() {
        return this.alignTopBand;
    }
}
