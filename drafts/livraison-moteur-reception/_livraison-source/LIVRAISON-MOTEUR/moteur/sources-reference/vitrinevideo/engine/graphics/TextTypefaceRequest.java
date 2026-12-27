package com.vitrinevideo.engine.graphics;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TextTypefaceRequest.kt */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u001a\b\u0086\b\u0018\u0000 !2\u00020\u0001:\u0001!B9\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\n\u001a\u00020\b¢\u0006\u0004\b\u000b\u0010\fJ\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0019\u001a\u00020\bHÆ\u0003J\u000b\u0010\u001a\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\bHÆ\u0003JG\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\n\u001a\u00020\bHÆ\u0001J\u0013\u0010\u001d\u001a\u00020\b2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001f\u001a\u00020\u0006HÖ\u0001J\t\u0010 \u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u000eR\u0011\u0010\n\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0013¨\u0006\""}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextTypefaceRequest;", "", "fontPath", "", "family", "declaredWeight", "", "applyDeclaredWeight", "", "variationSettings", "syntheticBoldFallback", "<init>", "(Ljava/lang/String;Ljava/lang/String;IZLjava/lang/String;Z)V", "getFontPath", "()Ljava/lang/String;", "getFamily", "getDeclaredWeight", "()I", "getApplyDeclaredWeight", "()Z", "getVariationSettings", "getSyntheticBoldFallback", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TextTypefaceRequest {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean applyDeclaredWeight;
    private final int declaredWeight;
    private final String family;
    private final String fontPath;
    private final boolean syntheticBoldFallback;
    private final String variationSettings;

    public static /* synthetic */ TextTypefaceRequest copy$default(TextTypefaceRequest textTypefaceRequest, String str, String str2, int i, boolean z, String str3, boolean z2, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            str = textTypefaceRequest.fontPath;
        }
        if ((i2 & 2) != 0) {
            str2 = textTypefaceRequest.family;
        }
        String str4 = str2;
        if ((i2 & 4) != 0) {
            i = textTypefaceRequest.declaredWeight;
        }
        int i3 = i;
        if ((i2 & 8) != 0) {
            z = textTypefaceRequest.applyDeclaredWeight;
        }
        boolean z3 = z;
        if ((i2 & 16) != 0) {
            str3 = textTypefaceRequest.variationSettings;
        }
        String str5 = str3;
        if ((i2 & 32) != 0) {
            z2 = textTypefaceRequest.syntheticBoldFallback;
        }
        return textTypefaceRequest.copy(str, str4, i3, z3, str5, z2);
    }

    /* renamed from: component1, reason: from getter */
    public final String getFontPath() {
        return this.fontPath;
    }

    /* renamed from: component2, reason: from getter */
    public final String getFamily() {
        return this.family;
    }

    /* renamed from: component3, reason: from getter */
    public final int getDeclaredWeight() {
        return this.declaredWeight;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getApplyDeclaredWeight() {
        return this.applyDeclaredWeight;
    }

    /* renamed from: component5, reason: from getter */
    public final String getVariationSettings() {
        return this.variationSettings;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getSyntheticBoldFallback() {
        return this.syntheticBoldFallback;
    }

    public final TextTypefaceRequest copy(String fontPath, String family, int declaredWeight, boolean applyDeclaredWeight, String variationSettings, boolean syntheticBoldFallback) {
        Intrinsics.checkNotNullParameter(fontPath, "fontPath");
        Intrinsics.checkNotNullParameter(family, "family");
        return new TextTypefaceRequest(fontPath, family, declaredWeight, applyDeclaredWeight, variationSettings, syntheticBoldFallback);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TextTypefaceRequest)) {
            return false;
        }
        TextTypefaceRequest textTypefaceRequest = (TextTypefaceRequest) other;
        return Intrinsics.areEqual(this.fontPath, textTypefaceRequest.fontPath) && Intrinsics.areEqual(this.family, textTypefaceRequest.family) && this.declaredWeight == textTypefaceRequest.declaredWeight && this.applyDeclaredWeight == textTypefaceRequest.applyDeclaredWeight && Intrinsics.areEqual(this.variationSettings, textTypefaceRequest.variationSettings) && this.syntheticBoldFallback == textTypefaceRequest.syntheticBoldFallback;
    }

    public int hashCode() {
        int iHashCode = ((((((this.fontPath.hashCode() * 31) + this.family.hashCode()) * 31) + this.declaredWeight) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.applyDeclaredWeight)) * 31;
        String str = this.variationSettings;
        return ((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.syntheticBoldFallback);
    }

    public String toString() {
        return "TextTypefaceRequest(fontPath=" + this.fontPath + ", family=" + this.family + ", declaredWeight=" + this.declaredWeight + ", applyDeclaredWeight=" + this.applyDeclaredWeight + ", variationSettings=" + this.variationSettings + ", syntheticBoldFallback=" + this.syntheticBoldFallback + ")";
    }

    public TextTypefaceRequest(String fontPath, String family, int i, boolean z, String str, boolean z2) {
        Intrinsics.checkNotNullParameter(fontPath, "fontPath");
        Intrinsics.checkNotNullParameter(family, "family");
        this.fontPath = fontPath;
        this.family = family;
        this.declaredWeight = i;
        this.applyDeclaredWeight = z;
        this.variationSettings = str;
        this.syntheticBoldFallback = z2;
    }

    public final String getFontPath() {
        return this.fontPath;
    }

    public final String getFamily() {
        return this.family;
    }

    public final int getDeclaredWeight() {
        return this.declaredWeight;
    }

    public final boolean getApplyDeclaredWeight() {
        return this.applyDeclaredWeight;
    }

    public final String getVariationSettings() {
        return this.variationSettings;
    }

    public final boolean getSyntheticBoldFallback() {
        return this.syntheticBoldFallback;
    }

    /* compiled from: TextTypefaceRequest.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J \u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u000b¨\u0006\f"}, d2 = {"Lcom/vitrinevideo/engine/graphics/TextTypefaceRequest$Companion;", "", "<init>", "()V", "from", "Lcom/vitrinevideo/engine/graphics/TextTypefaceRequest;", "spec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "fontFileAvailable", "", "declaredWeight", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public static /* synthetic */ TextTypefaceRequest from$default(Companion companion, TextOverlaySpec textOverlaySpec, boolean z, int i, int i2, Object obj) {
            if ((i2 & 4) != 0) {
                i = textOverlaySpec.getFontWeight();
            }
            return companion.from(textOverlaySpec, z, i);
        }

        public final TextTypefaceRequest from(TextOverlaySpec spec, boolean fontFileAvailable, int declaredWeight) {
            String str;
            Intrinsics.checkNotNullParameter(spec, "spec");
            if (100 > declaredWeight || declaredWeight >= 901) {
                declaredWeight = spec.getFontWeight();
            }
            int i = declaredWeight;
            boolean z = fontFileAvailable && i >= 600;
            String fontRelativePath = spec.getFontRelativePath();
            String fontFamily = spec.getFontFamily();
            if (z) {
                str = "'wght' " + i;
            } else {
                str = null;
            }
            return new TextTypefaceRequest(fontRelativePath, fontFamily, i, z, str, !fontFileAvailable && i >= 600);
        }
    }
}
