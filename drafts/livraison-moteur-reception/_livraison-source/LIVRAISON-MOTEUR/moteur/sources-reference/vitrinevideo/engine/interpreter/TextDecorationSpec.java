package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b'\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001Bi\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u0012\u0006\u0010\n\u001a\u00020\b\u0012\u0006\u0010\u000b\u001a\u00020\b\u0012\u0006\u0010\f\u001a\u00020\u0003\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u000f\u001a\u00020\b¢\u0006\u0004\b\u0010\u0010\u0011J\t\u0010\"\u001a\u00020\u0003HÆ\u0003J\t\u0010#\u001a\u00020\u0005HÆ\u0003J\t\u0010$\u001a\u00020\u0005HÆ\u0003J\t\u0010%\u001a\u00020\bHÆ\u0003J\t\u0010&\u001a\u00020\bHÆ\u0003J\t\u0010'\u001a\u00020\bHÆ\u0003J\t\u0010(\u001a\u00020\bHÆ\u0003J\t\u0010)\u001a\u00020\u0003HÆ\u0003J\u000b\u0010*\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0010\u0010+\u001a\u0004\u0018\u00010\u0005HÆ\u0003¢\u0006\u0002\u0010\u001fJ\t\u0010,\u001a\u00020\bHÆ\u0003J\u0080\u0001\u0010-\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\b2\b\b\u0002\u0010\u000b\u001a\u00020\b2\b\b\u0002\u0010\f\u001a\u00020\u00032\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u000f\u001a\u00020\bHÆ\u0001¢\u0006\u0002\u0010.J\u0013\u0010/\u001a\u0002002\b\u00101\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00102\u001a\u00020\u0005HÖ\u0001J\t\u00103\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u0011\u0010\n\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0018R\u0011\u0010\u000b\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0013R\u0013\u0010\r\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0013R\u0015\u0010\u000e\u001a\u0004\u0018\u00010\u0005¢\u0006\n\n\u0002\u0010 \u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u000f\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0018¨\u00064"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextDecorationSpec;", "", TtmlNode.ATTR_ID, "", "startFrame", "", "endFrameExcluded", "xPx", "", "yPx", "widthPx", "heightPx", "colorHex", "alternateColorHex", "colorSwitchFrame", "cornerRadiusPx", "<init>", "(Ljava/lang/String;IIDDDDLjava/lang/String;Ljava/lang/String;Ljava/lang/Integer;D)V", "getId", "()Ljava/lang/String;", "getStartFrame", "()I", "getEndFrameExcluded", "getXPx", "()D", "getYPx", "getWidthPx", "getHeightPx", "getColorHex", "getAlternateColorHex", "getColorSwitchFrame", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getCornerRadiusPx", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "copy", "(Ljava/lang/String;IIDDDDLjava/lang/String;Ljava/lang/String;Ljava/lang/Integer;D)Lcom/vitrinevideo/engine/interpreter/TextDecorationSpec;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextDecorationSpec {
    private final String alternateColorHex;
    private final String colorHex;
    private final Integer colorSwitchFrame;
    private final double cornerRadiusPx;
    private final int endFrameExcluded;
    private final double heightPx;
    private final String id;
    private final int startFrame;
    private final double widthPx;
    private final double xPx;
    private final double yPx;

    /* renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* renamed from: component10, reason: from getter */
    public final Integer getColorSwitchFrame() {
        return this.colorSwitchFrame;
    }

    /* renamed from: component11, reason: from getter */
    public final double getCornerRadiusPx() {
        return this.cornerRadiusPx;
    }

    /* renamed from: component2, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component3, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component4, reason: from getter */
    public final double getXPx() {
        return this.xPx;
    }

    /* renamed from: component5, reason: from getter */
    public final double getYPx() {
        return this.yPx;
    }

    /* renamed from: component6, reason: from getter */
    public final double getWidthPx() {
        return this.widthPx;
    }

    /* renamed from: component7, reason: from getter */
    public final double getHeightPx() {
        return this.heightPx;
    }

    /* renamed from: component8, reason: from getter */
    public final String getColorHex() {
        return this.colorHex;
    }

    /* renamed from: component9, reason: from getter */
    public final String getAlternateColorHex() {
        return this.alternateColorHex;
    }

    public final TextDecorationSpec copy(String id, int startFrame, int endFrameExcluded, double xPx, double yPx, double widthPx, double heightPx, String colorHex, String alternateColorHex, Integer colorSwitchFrame, double cornerRadiusPx) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        return new TextDecorationSpec(id, startFrame, endFrameExcluded, xPx, yPx, widthPx, heightPx, colorHex, alternateColorHex, colorSwitchFrame, cornerRadiusPx);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextDecorationSpec)) {
            return false;
        }
        TextDecorationSpec textDecorationSpec = (TextDecorationSpec) other;
        return Intrinsics.areEqual(this.id, textDecorationSpec.id) && this.startFrame == textDecorationSpec.startFrame && this.endFrameExcluded == textDecorationSpec.endFrameExcluded && Double.compare(this.xPx, textDecorationSpec.xPx) == 0 && Double.compare(this.yPx, textDecorationSpec.yPx) == 0 && Double.compare(this.widthPx, textDecorationSpec.widthPx) == 0 && Double.compare(this.heightPx, textDecorationSpec.heightPx) == 0 && Intrinsics.areEqual(this.colorHex, textDecorationSpec.colorHex) && Intrinsics.areEqual(this.alternateColorHex, textDecorationSpec.alternateColorHex) && Intrinsics.areEqual(this.colorSwitchFrame, textDecorationSpec.colorSwitchFrame) && Double.compare(this.cornerRadiusPx, textDecorationSpec.cornerRadiusPx) == 0;
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((this.id.hashCode() * 31) + this.startFrame) * 31) + this.endFrameExcluded) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.xPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.yPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.widthPx)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.heightPx)) * 31) + this.colorHex.hashCode()) * 31;
        String str = this.alternateColorHex;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        Integer num = this.colorSwitchFrame;
        return ((iHashCode2 + (num != null ? num.hashCode() : 0)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.cornerRadiusPx);
    }

    public String toString() {
        return "TextDecorationSpec(id=" + this.id + ", startFrame=" + this.startFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", xPx=" + this.xPx + ", yPx=" + this.yPx + ", widthPx=" + this.widthPx + ", heightPx=" + this.heightPx + ", colorHex=" + this.colorHex + ", alternateColorHex=" + this.alternateColorHex + ", colorSwitchFrame=" + this.colorSwitchFrame + ", cornerRadiusPx=" + this.cornerRadiusPx + ")";
    }

    public TextDecorationSpec(String id, int i, int i2, double d, double d2, double d3, double d4, String colorHex, String str, Integer num, double d5) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        this.id = id;
        this.startFrame = i;
        this.endFrameExcluded = i2;
        this.xPx = d;
        this.yPx = d2;
        this.widthPx = d3;
        this.heightPx = d4;
        this.colorHex = colorHex;
        this.alternateColorHex = str;
        this.colorSwitchFrame = num;
        this.cornerRadiusPx = d5;
    }

    public /* synthetic */ TextDecorationSpec(String str, int i, int i2, double d, double d2, double d3, double d4, String str2, String str3, Integer num, double d5, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, i, i2, d, d2, d3, d4, str2, (i3 & 256) != 0 ? null : str3, (i3 & 512) != 0 ? null : num, (i3 & 1024) != 0 ? 0.0d : d5);
    }

    public final String getId() {
        return this.id;
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final double getXPx() {
        return this.xPx;
    }

    public final double getYPx() {
        return this.yPx;
    }

    public final double getWidthPx() {
        return this.widthPx;
    }

    public final double getHeightPx() {
        return this.heightPx;
    }

    public final String getColorHex() {
        return this.colorHex;
    }

    public final String getAlternateColorHex() {
        return this.alternateColorHex;
    }

    public final Integer getColorSwitchFrame() {
        return this.colorSwitchFrame;
    }

    public final double getCornerRadiusPx() {
        return this.cornerRadiusPx;
    }
}
