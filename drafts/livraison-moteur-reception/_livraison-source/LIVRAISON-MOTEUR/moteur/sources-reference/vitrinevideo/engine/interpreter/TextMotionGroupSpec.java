package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b&\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001Bo\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\b\b\u0002\u0010\f\u001a\u00020\u000b\u0012\b\b\u0002\u0010\r\u001a\u00020\u000b\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u000b\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u000b¢\u0006\u0004\b\u0010\u0010\u0011J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003J\t\u0010&\u001a\u00020\u0006HÆ\u0003J\t\u0010'\u001a\u00020\u0006HÆ\u0003J\t\u0010(\u001a\u00020\u0006HÆ\u0003J\u0010\u0010)\u001a\u0004\u0018\u00010\u0006HÆ\u0003¢\u0006\u0002\u0010\u001aJ\u0010\u0010*\u001a\u0004\u0018\u00010\u000bHÆ\u0003¢\u0006\u0002\u0010\u001dJ\t\u0010+\u001a\u00020\u000bHÆ\u0003J\t\u0010,\u001a\u00020\u000bHÆ\u0003J\t\u0010-\u001a\u00020\u000bHÆ\u0003J\t\u0010.\u001a\u00020\u000bHÆ\u0003J\u0080\u0001\u0010/\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b2\b\b\u0002\u0010\f\u001a\u00020\u000b2\b\b\u0002\u0010\r\u001a\u00020\u000b2\b\b\u0002\u0010\u000e\u001a\u00020\u000b2\b\b\u0002\u0010\u000f\u001a\u00020\u000bHÆ\u0001¢\u0006\u0002\u00100J\u0013\u00101\u001a\u0002022\b\u00103\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00104\u001a\u00020\u0006HÖ\u0001J\t\u00105\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0013R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0016R\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0016R\u0015\u0010\t\u001a\u0004\u0018\u00010\u0006¢\u0006\n\n\u0002\u0010\u001b\u001a\u0004\b\u0019\u0010\u001aR\u0015\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\n\n\u0002\u0010\u001e\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\r\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u000e\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010 R\u0011\u0010\u000f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b#\u0010 ¨\u00066"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextMotionGroupSpec;", "", TtmlNode.ATTR_ID, "", "motionName", "startFrame", "", "revealEndFrame", "endFrameExcluded", "holdThroughFrame", "opacityAtEnd", "", "risePx", "priceRisePx", "scrimTop", "scrimBottom", "<init>", "(Ljava/lang/String;Ljava/lang/String;IIILjava/lang/Integer;Ljava/lang/Double;DDDD)V", "getId", "()Ljava/lang/String;", "getMotionName", "getStartFrame", "()I", "getRevealEndFrame", "getEndFrameExcluded", "getHoldThroughFrame", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getOpacityAtEnd", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getRisePx", "()D", "getPriceRisePx", "getScrimTop", "getScrimBottom", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "copy", "(Ljava/lang/String;Ljava/lang/String;IIILjava/lang/Integer;Ljava/lang/Double;DDDD)Lcom/vitrinevideo/engine/interpreter/TextMotionGroupSpec;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextMotionGroupSpec {
    private final int endFrameExcluded;
    private final Integer holdThroughFrame;
    private final String id;
    private final String motionName;
    private final Double opacityAtEnd;
    private final double priceRisePx;
    private final int revealEndFrame;
    private final double risePx;
    private final double scrimBottom;
    private final double scrimTop;
    private final int startFrame;

    /* renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* renamed from: component10, reason: from getter */
    public final double getScrimTop() {
        return this.scrimTop;
    }

    /* renamed from: component11, reason: from getter */
    public final double getScrimBottom() {
        return this.scrimBottom;
    }

    /* renamed from: component2, reason: from getter */
    public final String getMotionName() {
        return this.motionName;
    }

    /* renamed from: component3, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component4, reason: from getter */
    public final int getRevealEndFrame() {
        return this.revealEndFrame;
    }

    /* renamed from: component5, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component6, reason: from getter */
    public final Integer getHoldThroughFrame() {
        return this.holdThroughFrame;
    }

    /* renamed from: component7, reason: from getter */
    public final Double getOpacityAtEnd() {
        return this.opacityAtEnd;
    }

    /* renamed from: component8, reason: from getter */
    public final double getRisePx() {
        return this.risePx;
    }

    /* renamed from: component9, reason: from getter */
    public final double getPriceRisePx() {
        return this.priceRisePx;
    }

    public final TextMotionGroupSpec copy(String id, String motionName, int startFrame, int revealEndFrame, int endFrameExcluded, Integer holdThroughFrame, Double opacityAtEnd, double risePx, double priceRisePx, double scrimTop, double scrimBottom) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(motionName, "motionName");
        return new TextMotionGroupSpec(id, motionName, startFrame, revealEndFrame, endFrameExcluded, holdThroughFrame, opacityAtEnd, risePx, priceRisePx, scrimTop, scrimBottom);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextMotionGroupSpec)) {
            return false;
        }
        TextMotionGroupSpec textMotionGroupSpec = (TextMotionGroupSpec) other;
        return Intrinsics.areEqual(this.id, textMotionGroupSpec.id) && Intrinsics.areEqual(this.motionName, textMotionGroupSpec.motionName) && this.startFrame == textMotionGroupSpec.startFrame && this.revealEndFrame == textMotionGroupSpec.revealEndFrame && this.endFrameExcluded == textMotionGroupSpec.endFrameExcluded && Intrinsics.areEqual(this.holdThroughFrame, textMotionGroupSpec.holdThroughFrame) && Intrinsics.areEqual((Object) this.opacityAtEnd, (Object) textMotionGroupSpec.opacityAtEnd) && Double.compare(this.risePx, textMotionGroupSpec.risePx) == 0 && Double.compare(this.priceRisePx, textMotionGroupSpec.priceRisePx) == 0 && Double.compare(this.scrimTop, textMotionGroupSpec.scrimTop) == 0 && Double.compare(this.scrimBottom, textMotionGroupSpec.scrimBottom) == 0;
    }

    public int hashCode() {
        int iHashCode = ((((((((this.id.hashCode() * 31) + this.motionName.hashCode()) * 31) + this.startFrame) * 31) + this.revealEndFrame) * 31) + this.endFrameExcluded) * 31;
        Integer num = this.holdThroughFrame;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        Double d = this.opacityAtEnd;
        return ((((((((iHashCode2 + (d != null ? d.hashCode() : 0)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.risePx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.priceRisePx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.scrimTop)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.scrimBottom);
    }

    public String toString() {
        return "TextMotionGroupSpec(id=" + this.id + ", motionName=" + this.motionName + ", startFrame=" + this.startFrame + ", revealEndFrame=" + this.revealEndFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", holdThroughFrame=" + this.holdThroughFrame + ", opacityAtEnd=" + this.opacityAtEnd + ", risePx=" + this.risePx + ", priceRisePx=" + this.priceRisePx + ", scrimTop=" + this.scrimTop + ", scrimBottom=" + this.scrimBottom + ")";
    }

    public TextMotionGroupSpec(String id, String motionName, int i, int i2, int i3, Integer num, Double d, double d2, double d3, double d4, double d5) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(motionName, "motionName");
        this.id = id;
        this.motionName = motionName;
        this.startFrame = i;
        this.revealEndFrame = i2;
        this.endFrameExcluded = i3;
        this.holdThroughFrame = num;
        this.opacityAtEnd = d;
        this.risePx = d2;
        this.priceRisePx = d3;
        this.scrimTop = d4;
        this.scrimBottom = d5;
    }

    public /* synthetic */ TextMotionGroupSpec(String str, String str2, int i, int i2, int i3, Integer num, Double d, double d2, double d3, double d4, double d5, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, i, i2, i3, (i4 & 32) != 0 ? null : num, (i4 & 64) != 0 ? null : d, (i4 & 128) != 0 ? 0.0d : d2, (i4 & 256) != 0 ? 0.0d : d3, (i4 & 512) != 0 ? 0.0d : d4, (i4 & 1024) != 0 ? 0.0d : d5);
    }

    public final String getId() {
        return this.id;
    }

    public final String getMotionName() {
        return this.motionName;
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getRevealEndFrame() {
        return this.revealEndFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final Integer getHoldThroughFrame() {
        return this.holdThroughFrame;
    }

    public final Double getOpacityAtEnd() {
        return this.opacityAtEnd;
    }

    public final double getRisePx() {
        return this.risePx;
    }

    public final double getPriceRisePx() {
        return this.priceRisePx;
    }

    public final double getScrimTop() {
        return this.scrimTop;
    }

    public final double getScrimBottom() {
        return this.scrimBottom;
    }
}
