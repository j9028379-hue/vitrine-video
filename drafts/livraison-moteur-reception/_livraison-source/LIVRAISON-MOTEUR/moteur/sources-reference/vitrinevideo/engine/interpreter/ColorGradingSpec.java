package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.scheduling.WorkQueueKt;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u001f\b\u0086\b\u0018\u00002\u00020\u0001BQ\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u000b\u001a\u00020\f¢\u0006\u0004\b\r\u0010\u000eJ\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0005HÆ\u0003J\t\u0010!\u001a\u00020\u0005HÆ\u0003J\u000b\u0010\"\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010#\u001a\u00020\tHÆ\u0003J\u000b\u0010$\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010%\u001a\u00020\fHÆ\u0003JS\u0010&\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\b\u001a\u00020\t2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u000b\u001a\u00020\fHÆ\u0001J\u0013\u0010'\u001a\u00020\u00052\b\u0010(\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010)\u001a\u00020\fHÖ\u0001J\t\u0010*\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0012R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0010R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0013\u0010\n\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0010R\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u001a\u001a\u00020\u00058F¢\u0006\u0006\u001a\u0004\b\u001a\u0010\u0012R\u0011\u0010\u001b\u001a\u00020\u00058F¢\u0006\u0006\u001a\u0004\b\u001c\u0010\u0012R\u0011\u0010\u001d\u001a\u00020\u00058F¢\u0006\u0006\u001a\u0004\b\u001e\u0010\u0012¨\u0006+"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/ColorGradingSpec;", "", "mode", "", "addedTint", "", "decorativeBorder", "tintHex", "tintOpacity", "", "borderColorHex", "borderWidthPx", "", "<init>", "(Ljava/lang/String;ZZLjava/lang/String;DLjava/lang/String;I)V", "getMode", "()Ljava/lang/String;", "getAddedTint", "()Z", "getDecorativeBorder", "getTintHex", "getTintOpacity", "()D", "getBorderColorHex", "getBorderWidthPx", "()I", "isNativeColorPreserved", "shouldRenderAddedTint", "getShouldRenderAddedTint", "shouldRenderDecorativeBorder", "getShouldRenderDecorativeBorder", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ColorGradingSpec {
    private final boolean addedTint;
    private final String borderColorHex;
    private final int borderWidthPx;
    private final boolean decorativeBorder;
    private final String mode;
    private final String tintHex;
    private final double tintOpacity;

    public ColorGradingSpec() {
        this(null, false, false, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, 0, WorkQueueKt.MASK, null);
    }

    /* renamed from: component1, reason: from getter */
    public final String getMode() {
        return this.mode;
    }

    /* renamed from: component2, reason: from getter */
    public final boolean getAddedTint() {
        return this.addedTint;
    }

    /* renamed from: component3, reason: from getter */
    public final boolean getDecorativeBorder() {
        return this.decorativeBorder;
    }

    /* renamed from: component4, reason: from getter */
    public final String getTintHex() {
        return this.tintHex;
    }

    /* renamed from: component5, reason: from getter */
    public final double getTintOpacity() {
        return this.tintOpacity;
    }

    /* renamed from: component6, reason: from getter */
    public final String getBorderColorHex() {
        return this.borderColorHex;
    }

    /* renamed from: component7, reason: from getter */
    public final int getBorderWidthPx() {
        return this.borderWidthPx;
    }

    public final ColorGradingSpec copy(String mode, boolean addedTint, boolean decorativeBorder, String tintHex, double tintOpacity, String borderColorHex, int borderWidthPx) {
        Intrinsics.checkNotNullParameter(mode, "mode");
        return new ColorGradingSpec(mode, addedTint, decorativeBorder, tintHex, tintOpacity, borderColorHex, borderWidthPx);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ColorGradingSpec)) {
            return false;
        }
        ColorGradingSpec colorGradingSpec = (ColorGradingSpec) other;
        return Intrinsics.areEqual(this.mode, colorGradingSpec.mode) && this.addedTint == colorGradingSpec.addedTint && this.decorativeBorder == colorGradingSpec.decorativeBorder && Intrinsics.areEqual(this.tintHex, colorGradingSpec.tintHex) && Double.compare(this.tintOpacity, colorGradingSpec.tintOpacity) == 0 && Intrinsics.areEqual(this.borderColorHex, colorGradingSpec.borderColorHex) && this.borderWidthPx == colorGradingSpec.borderWidthPx;
    }

    public int hashCode() {
        int iHashCode = ((((this.mode.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.addedTint)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.decorativeBorder)) * 31;
        String str = this.tintHex;
        int iHashCode2 = (((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.tintOpacity)) * 31;
        String str2 = this.borderColorHex;
        return ((iHashCode2 + (str2 != null ? str2.hashCode() : 0)) * 31) + this.borderWidthPx;
    }

    public String toString() {
        return "ColorGradingSpec(mode=" + this.mode + ", addedTint=" + this.addedTint + ", decorativeBorder=" + this.decorativeBorder + ", tintHex=" + this.tintHex + ", tintOpacity=" + this.tintOpacity + ", borderColorHex=" + this.borderColorHex + ", borderWidthPx=" + this.borderWidthPx + ")";
    }

    public ColorGradingSpec(String mode, boolean z, boolean z2, String str, double d, String str2, int i) {
        Intrinsics.checkNotNullParameter(mode, "mode");
        this.mode = mode;
        this.addedTint = z;
        this.decorativeBorder = z2;
        this.tintHex = str;
        this.tintOpacity = d;
        this.borderColorHex = str2;
        this.borderWidthPx = i;
    }

    public /* synthetic */ ColorGradingSpec(String str, boolean z, boolean z2, String str2, double d, String str3, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this((i2 & 1) != 0 ? "source_native" : str, (i2 & 2) != 0 ? false : z, (i2 & 4) != 0 ? false : z2, (i2 & 8) != 0 ? null : str2, (i2 & 16) != 0 ? AudioStats.AUDIO_AMPLITUDE_NONE : d, (i2 & 32) == 0 ? str3 : null, (i2 & 64) == 0 ? i : 0);
    }

    public final String getMode() {
        return this.mode;
    }

    public final boolean getAddedTint() {
        return this.addedTint;
    }

    public final boolean getDecorativeBorder() {
        return this.decorativeBorder;
    }

    public final String getTintHex() {
        return this.tintHex;
    }

    public final double getTintOpacity() {
        return this.tintOpacity;
    }

    public final String getBorderColorHex() {
        return this.borderColorHex;
    }

    public final int getBorderWidthPx() {
        return this.borderWidthPx;
    }

    public final boolean isNativeColorPreserved() {
        return Intrinsics.areEqual(this.mode, "source_native") && !this.addedTint;
    }

    public final boolean getShouldRenderAddedTint() {
        String str;
        return this.addedTint && this.tintOpacity > AudioStats.AUDIO_AMPLITUDE_NONE && (str = this.tintHex) != null && !StringsKt.isBlank(str);
    }

    public final boolean getShouldRenderDecorativeBorder() {
        return this.decorativeBorder && this.borderWidthPx > 0;
    }
}
