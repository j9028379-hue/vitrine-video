package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\b8\b\u0086\b\u0018\u00002\u00020\u0001BÁ\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\b\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u0012\b\b\u0002\u0010\f\u001a\u00020\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\b\u0012\b\b\u0002\u0010\u000f\u001a\u00020\b\u0012\b\b\u0002\u0010\u0010\u001a\u00020\b\u0012\b\b\u0002\u0010\u0011\u001a\u00020\b\u0012\u000e\b\u0002\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013\u0012\b\b\u0002\u0010\u0014\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0015\u001a\u00020\b\u0012\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\r0\u0013\u0012\b\b\u0002\u0010\u0017\u001a\u00020\b\u0012\b\b\u0002\u0010\u0018\u001a\u00020\b\u0012\b\b\u0002\u0010\u0019\u001a\u00020\b¢\u0006\u0004\b\u001a\u0010\u001bJ\t\u00104\u001a\u00020\u0003HÆ\u0003J\t\u00105\u001a\u00020\u0003HÆ\u0003J\t\u00106\u001a\u00020\u0006HÆ\u0003J\t\u00107\u001a\u00020\bHÆ\u0003J\t\u00108\u001a\u00020\bHÆ\u0003J\t\u00109\u001a\u00020\u000bHÆ\u0003J\t\u0010:\u001a\u00020\rHÆ\u0003J\t\u0010;\u001a\u00020\bHÆ\u0003J\t\u0010<\u001a\u00020\bHÆ\u0003J\t\u0010=\u001a\u00020\bHÆ\u0003J\t\u0010>\u001a\u00020\bHÆ\u0003J\u000f\u0010?\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013HÆ\u0003J\t\u0010@\u001a\u00020\u0003HÆ\u0003J\t\u0010A\u001a\u00020\bHÆ\u0003J\u000f\u0010B\u001a\b\u0012\u0004\u0012\u00020\r0\u0013HÆ\u0003J\t\u0010C\u001a\u00020\bHÆ\u0003J\t\u0010D\u001a\u00020\bHÆ\u0003J\t\u0010E\u001a\u00020\bHÆ\u0003JÉ\u0001\u0010F\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\b2\b\b\u0002\u0010\u000f\u001a\u00020\b2\b\b\u0002\u0010\u0010\u001a\u00020\b2\b\b\u0002\u0010\u0011\u001a\u00020\b2\u000e\b\u0002\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u00132\b\b\u0002\u0010\u0014\u001a\u00020\u00032\b\b\u0002\u0010\u0015\u001a\u00020\b2\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\r0\u00132\b\b\u0002\u0010\u0017\u001a\u00020\b2\b\b\u0002\u0010\u0018\u001a\u00020\b2\b\b\u0002\u0010\u0019\u001a\u00020\bHÆ\u0001J\u0013\u0010G\u001a\u00020\u000b2\b\u0010H\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010I\u001a\u00020\u0003HÖ\u0001J\t\u0010J\u001a\u00020\bHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001dR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\"R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0011\u0010\u000e\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\"R\u0011\u0010\u000f\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\"R\u0011\u0010\u0010\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b*\u0010\"R\u0011\u0010\u0011\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b+\u0010\"R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013¢\u0006\b\n\u0000\u001a\u0004\b,\u0010-R\u0011\u0010\u0014\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b.\u0010\u001dR\u0011\u0010\u0015\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b/\u0010\"R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\r0\u0013¢\u0006\b\n\u0000\u001a\u0004\b0\u0010-R\u0011\u0010\u0017\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b1\u0010\"R\u0011\u0010\u0018\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b2\u0010\"R\u0011\u0010\u0019\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b3\u0010\"¨\u0006K"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "", "startFrame", "", "durationFrames", "type", "Lcom/vitrinevideo/engine/interpreter/TransitionType;", "motifId", "", "direction", "slideWhip", "", "whipBlurPx", "", "sourceFamily", "sourceVariant", "sourceScene", "sourceProfile", "sourceFramesInclusive", "", "sourceDurationFrames", "sourceParametersJson", "geometryParameters", "primaryColorHex", "secondaryColorHex", "accentColorHex", "<init>", "(IILcom/vitrinevideo/engine/interpreter/TransitionType;Ljava/lang/String;Ljava/lang/String;ZDLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;ILjava/lang/String;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getStartFrame", "()I", "getDurationFrames", "getType", "()Lcom/vitrinevideo/engine/interpreter/TransitionType;", "getMotifId", "()Ljava/lang/String;", "getDirection", "getSlideWhip", "()Z", "getWhipBlurPx", "()D", "getSourceFamily", "getSourceVariant", "getSourceScene", "getSourceProfile", "getSourceFramesInclusive", "()Ljava/util/List;", "getSourceDurationFrames", "getSourceParametersJson", "getGeometryParameters", "getPrimaryColorHex", "getSecondaryColorHex", "getAccentColorHex", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TransitionSpec {
    private final String accentColorHex;
    private final String direction;
    private final int durationFrames;
    private final List<Double> geometryParameters;
    private final String motifId;
    private final String primaryColorHex;
    private final String secondaryColorHex;
    private final boolean slideWhip;
    private final int sourceDurationFrames;
    private final String sourceFamily;
    private final List<Integer> sourceFramesInclusive;
    private final String sourceParametersJson;
    private final String sourceProfile;
    private final String sourceScene;
    private final String sourceVariant;
    private final int startFrame;
    private final TransitionType type;
    private final double whipBlurPx;

    /* renamed from: component1, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component10, reason: from getter */
    public final String getSourceScene() {
        return this.sourceScene;
    }

    /* renamed from: component11, reason: from getter */
    public final String getSourceProfile() {
        return this.sourceProfile;
    }

    public final List<Integer> component12() {
        return this.sourceFramesInclusive;
    }

    /* renamed from: component13, reason: from getter */
    public final int getSourceDurationFrames() {
        return this.sourceDurationFrames;
    }

    /* renamed from: component14, reason: from getter */
    public final String getSourceParametersJson() {
        return this.sourceParametersJson;
    }

    public final List<Double> component15() {
        return this.geometryParameters;
    }

    /* renamed from: component16, reason: from getter */
    public final String getPrimaryColorHex() {
        return this.primaryColorHex;
    }

    /* renamed from: component17, reason: from getter */
    public final String getSecondaryColorHex() {
        return this.secondaryColorHex;
    }

    /* renamed from: component18, reason: from getter */
    public final String getAccentColorHex() {
        return this.accentColorHex;
    }

    /* renamed from: component2, reason: from getter */
    public final int getDurationFrames() {
        return this.durationFrames;
    }

    /* renamed from: component3, reason: from getter */
    public final TransitionType getType() {
        return this.type;
    }

    /* renamed from: component4, reason: from getter */
    public final String getMotifId() {
        return this.motifId;
    }

    /* renamed from: component5, reason: from getter */
    public final String getDirection() {
        return this.direction;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getSlideWhip() {
        return this.slideWhip;
    }

    /* renamed from: component7, reason: from getter */
    public final double getWhipBlurPx() {
        return this.whipBlurPx;
    }

    /* renamed from: component8, reason: from getter */
    public final String getSourceFamily() {
        return this.sourceFamily;
    }

    /* renamed from: component9, reason: from getter */
    public final String getSourceVariant() {
        return this.sourceVariant;
    }

    public final TransitionSpec copy(int startFrame, int durationFrames, TransitionType type, String motifId, String direction, boolean slideWhip, double whipBlurPx, String sourceFamily, String sourceVariant, String sourceScene, String sourceProfile, List<Integer> sourceFramesInclusive, int sourceDurationFrames, String sourceParametersJson, List<Double> geometryParameters, String primaryColorHex, String secondaryColorHex, String accentColorHex) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(motifId, "motifId");
        Intrinsics.checkNotNullParameter(direction, "direction");
        Intrinsics.checkNotNullParameter(sourceFamily, "sourceFamily");
        Intrinsics.checkNotNullParameter(sourceVariant, "sourceVariant");
        Intrinsics.checkNotNullParameter(sourceScene, "sourceScene");
        Intrinsics.checkNotNullParameter(sourceProfile, "sourceProfile");
        Intrinsics.checkNotNullParameter(sourceFramesInclusive, "sourceFramesInclusive");
        Intrinsics.checkNotNullParameter(sourceParametersJson, "sourceParametersJson");
        Intrinsics.checkNotNullParameter(geometryParameters, "geometryParameters");
        Intrinsics.checkNotNullParameter(primaryColorHex, "primaryColorHex");
        Intrinsics.checkNotNullParameter(secondaryColorHex, "secondaryColorHex");
        Intrinsics.checkNotNullParameter(accentColorHex, "accentColorHex");
        return new TransitionSpec(startFrame, durationFrames, type, motifId, direction, slideWhip, whipBlurPx, sourceFamily, sourceVariant, sourceScene, sourceProfile, sourceFramesInclusive, sourceDurationFrames, sourceParametersJson, geometryParameters, primaryColorHex, secondaryColorHex, accentColorHex);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TransitionSpec)) {
            return false;
        }
        TransitionSpec transitionSpec = (TransitionSpec) other;
        return this.startFrame == transitionSpec.startFrame && this.durationFrames == transitionSpec.durationFrames && this.type == transitionSpec.type && Intrinsics.areEqual(this.motifId, transitionSpec.motifId) && Intrinsics.areEqual(this.direction, transitionSpec.direction) && this.slideWhip == transitionSpec.slideWhip && Double.compare(this.whipBlurPx, transitionSpec.whipBlurPx) == 0 && Intrinsics.areEqual(this.sourceFamily, transitionSpec.sourceFamily) && Intrinsics.areEqual(this.sourceVariant, transitionSpec.sourceVariant) && Intrinsics.areEqual(this.sourceScene, transitionSpec.sourceScene) && Intrinsics.areEqual(this.sourceProfile, transitionSpec.sourceProfile) && Intrinsics.areEqual(this.sourceFramesInclusive, transitionSpec.sourceFramesInclusive) && this.sourceDurationFrames == transitionSpec.sourceDurationFrames && Intrinsics.areEqual(this.sourceParametersJson, transitionSpec.sourceParametersJson) && Intrinsics.areEqual(this.geometryParameters, transitionSpec.geometryParameters) && Intrinsics.areEqual(this.primaryColorHex, transitionSpec.primaryColorHex) && Intrinsics.areEqual(this.secondaryColorHex, transitionSpec.secondaryColorHex) && Intrinsics.areEqual(this.accentColorHex, transitionSpec.accentColorHex);
    }

    public int hashCode() {
        return (((((((((((((((((((((((((((((((((this.startFrame * 31) + this.durationFrames) * 31) + this.type.hashCode()) * 31) + this.motifId.hashCode()) * 31) + this.direction.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.slideWhip)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.whipBlurPx)) * 31) + this.sourceFamily.hashCode()) * 31) + this.sourceVariant.hashCode()) * 31) + this.sourceScene.hashCode()) * 31) + this.sourceProfile.hashCode()) * 31) + this.sourceFramesInclusive.hashCode()) * 31) + this.sourceDurationFrames) * 31) + this.sourceParametersJson.hashCode()) * 31) + this.geometryParameters.hashCode()) * 31) + this.primaryColorHex.hashCode()) * 31) + this.secondaryColorHex.hashCode()) * 31) + this.accentColorHex.hashCode();
    }

    public String toString() {
        return "TransitionSpec(startFrame=" + this.startFrame + ", durationFrames=" + this.durationFrames + ", type=" + this.type + ", motifId=" + this.motifId + ", direction=" + this.direction + ", slideWhip=" + this.slideWhip + ", whipBlurPx=" + this.whipBlurPx + ", sourceFamily=" + this.sourceFamily + ", sourceVariant=" + this.sourceVariant + ", sourceScene=" + this.sourceScene + ", sourceProfile=" + this.sourceProfile + ", sourceFramesInclusive=" + this.sourceFramesInclusive + ", sourceDurationFrames=" + this.sourceDurationFrames + ", sourceParametersJson=" + this.sourceParametersJson + ", geometryParameters=" + this.geometryParameters + ", primaryColorHex=" + this.primaryColorHex + ", secondaryColorHex=" + this.secondaryColorHex + ", accentColorHex=" + this.accentColorHex + ")";
    }

    public TransitionSpec(int i, int i2, TransitionType type, String motifId, String direction, boolean z, double d, String sourceFamily, String sourceVariant, String sourceScene, String sourceProfile, List<Integer> sourceFramesInclusive, int i3, String sourceParametersJson, List<Double> geometryParameters, String primaryColorHex, String secondaryColorHex, String accentColorHex) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(motifId, "motifId");
        Intrinsics.checkNotNullParameter(direction, "direction");
        Intrinsics.checkNotNullParameter(sourceFamily, "sourceFamily");
        Intrinsics.checkNotNullParameter(sourceVariant, "sourceVariant");
        Intrinsics.checkNotNullParameter(sourceScene, "sourceScene");
        Intrinsics.checkNotNullParameter(sourceProfile, "sourceProfile");
        Intrinsics.checkNotNullParameter(sourceFramesInclusive, "sourceFramesInclusive");
        Intrinsics.checkNotNullParameter(sourceParametersJson, "sourceParametersJson");
        Intrinsics.checkNotNullParameter(geometryParameters, "geometryParameters");
        Intrinsics.checkNotNullParameter(primaryColorHex, "primaryColorHex");
        Intrinsics.checkNotNullParameter(secondaryColorHex, "secondaryColorHex");
        Intrinsics.checkNotNullParameter(accentColorHex, "accentColorHex");
        this.startFrame = i;
        this.durationFrames = i2;
        this.type = type;
        this.motifId = motifId;
        this.direction = direction;
        this.slideWhip = z;
        this.whipBlurPx = d;
        this.sourceFamily = sourceFamily;
        this.sourceVariant = sourceVariant;
        this.sourceScene = sourceScene;
        this.sourceProfile = sourceProfile;
        this.sourceFramesInclusive = sourceFramesInclusive;
        this.sourceDurationFrames = i3;
        this.sourceParametersJson = sourceParametersJson;
        this.geometryParameters = geometryParameters;
        this.primaryColorHex = primaryColorHex;
        this.secondaryColorHex = secondaryColorHex;
        this.accentColorHex = accentColorHex;
    }

    public /* synthetic */ TransitionSpec(int i, int i2, TransitionType transitionType, String str, String str2, boolean z, double d, String str3, String str4, String str5, String str6, List list, int i3, String str7, List list2, String str8, String str9, String str10, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, i2, transitionType, (i4 & 8) != 0 ? "" : str, (i4 & 16) != 0 ? TtmlNode.RIGHT : str2, (i4 & 32) != 0 ? false : z, (i4 & 64) != 0 ? 5.0d : d, (i4 & 128) != 0 ? "" : str3, (i4 & 256) != 0 ? "" : str4, (i4 & 512) != 0 ? "" : str5, (i4 & 1024) != 0 ? "" : str6, (i4 & 2048) != 0 ? CollectionsKt.emptyList() : list, (i4 & 4096) != 0 ? 0 : i3, (i4 & 8192) != 0 ? "" : str7, (i4 & 16384) != 0 ? CollectionsKt.emptyList() : list2, (32768 & i4) != 0 ? "" : str8, (65536 & i4) != 0 ? "" : str9, (i4 & 131072) != 0 ? "" : str10);
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getDurationFrames() {
        return this.durationFrames;
    }

    public final TransitionType getType() {
        return this.type;
    }

    public final String getMotifId() {
        return this.motifId;
    }

    public final String getDirection() {
        return this.direction;
    }

    public final boolean getSlideWhip() {
        return this.slideWhip;
    }

    public final double getWhipBlurPx() {
        return this.whipBlurPx;
    }

    public final String getSourceFamily() {
        return this.sourceFamily;
    }

    public final String getSourceVariant() {
        return this.sourceVariant;
    }

    public final String getSourceScene() {
        return this.sourceScene;
    }

    public final String getSourceProfile() {
        return this.sourceProfile;
    }

    public final List<Integer> getSourceFramesInclusive() {
        return this.sourceFramesInclusive;
    }

    public final int getSourceDurationFrames() {
        return this.sourceDurationFrames;
    }

    public final String getSourceParametersJson() {
        return this.sourceParametersJson;
    }

    public final List<Double> getGeometryParameters() {
        return this.geometryParameters;
    }

    public final String getPrimaryColorHex() {
        return this.primaryColorHex;
    }

    public final String getSecondaryColorHex() {
        return this.secondaryColorHex;
    }

    public final String getAccentColorHex() {
        return this.accentColorHex;
    }
}
