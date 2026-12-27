package com.vitrinevideo.engine.preview;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: VitrinePreviewController.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u001b\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BK\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0006\u0010\t\u001a\u00020\u0006\u0012\b\b\u0002\u0010\n\u001a\u00020\u0006\u0012\b\b\u0002\u0010\u000b\u001a\u00020\u0006¢\u0006\u0004\b\f\u0010\rJ\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0006HÆ\u0003JY\u0010 \u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\b\b\u0002\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u00062\b\b\u0002\u0010\u000b\u001a\u00020\u0006HÆ\u0001J\u0013\u0010!\u001a\u00020\"2\b\u0010#\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010$\u001a\u00020\u0006HÖ\u0001J\t\u0010%\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000fR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0012R\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0012R\u0011\u0010\t\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0012R\u0011\u0010\n\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0012R\u0011\u0010\u000b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0012¨\u0006&"}, d2 = {"Lcom/vitrinevideo/engine/preview/LocalPreviewMetrics;", "", "templateId", "", "templateVersion", "totalFrames", "", "shotCount", "textUpdateCount", "sceneReplacementCount", "serverRenderCallsMade", "creditsConsumed", "<init>", "(Ljava/lang/String;Ljava/lang/String;IIIIII)V", "getTemplateId", "()Ljava/lang/String;", "getTemplateVersion", "getTotalFrames", "()I", "getShotCount", "getTextUpdateCount", "getSceneReplacementCount", "getServerRenderCallsMade", "getCreditsConsumed", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class LocalPreviewMetrics {
    private final int creditsConsumed;
    private final int sceneReplacementCount;
    private final int serverRenderCallsMade;
    private final int shotCount;
    private final String templateId;
    private final String templateVersion;
    private final int textUpdateCount;
    private final int totalFrames;

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    /* renamed from: component3, reason: from getter */
    public final int getTotalFrames() {
        return this.totalFrames;
    }

    /* renamed from: component4, reason: from getter */
    public final int getShotCount() {
        return this.shotCount;
    }

    /* renamed from: component5, reason: from getter */
    public final int getTextUpdateCount() {
        return this.textUpdateCount;
    }

    /* renamed from: component6, reason: from getter */
    public final int getSceneReplacementCount() {
        return this.sceneReplacementCount;
    }

    /* renamed from: component7, reason: from getter */
    public final int getServerRenderCallsMade() {
        return this.serverRenderCallsMade;
    }

    /* renamed from: component8, reason: from getter */
    public final int getCreditsConsumed() {
        return this.creditsConsumed;
    }

    public final LocalPreviewMetrics copy(String templateId, String templateVersion, int totalFrames, int shotCount, int textUpdateCount, int sceneReplacementCount, int serverRenderCallsMade, int creditsConsumed) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        return new LocalPreviewMetrics(templateId, templateVersion, totalFrames, shotCount, textUpdateCount, sceneReplacementCount, serverRenderCallsMade, creditsConsumed);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LocalPreviewMetrics)) {
            return false;
        }
        LocalPreviewMetrics localPreviewMetrics = (LocalPreviewMetrics) other;
        return Intrinsics.areEqual(this.templateId, localPreviewMetrics.templateId) && Intrinsics.areEqual(this.templateVersion, localPreviewMetrics.templateVersion) && this.totalFrames == localPreviewMetrics.totalFrames && this.shotCount == localPreviewMetrics.shotCount && this.textUpdateCount == localPreviewMetrics.textUpdateCount && this.sceneReplacementCount == localPreviewMetrics.sceneReplacementCount && this.serverRenderCallsMade == localPreviewMetrics.serverRenderCallsMade && this.creditsConsumed == localPreviewMetrics.creditsConsumed;
    }

    public int hashCode() {
        return (((((((((((((this.templateId.hashCode() * 31) + this.templateVersion.hashCode()) * 31) + this.totalFrames) * 31) + this.shotCount) * 31) + this.textUpdateCount) * 31) + this.sceneReplacementCount) * 31) + this.serverRenderCallsMade) * 31) + this.creditsConsumed;
    }

    public String toString() {
        return "LocalPreviewMetrics(templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", totalFrames=" + this.totalFrames + ", shotCount=" + this.shotCount + ", textUpdateCount=" + this.textUpdateCount + ", sceneReplacementCount=" + this.sceneReplacementCount + ", serverRenderCallsMade=" + this.serverRenderCallsMade + ", creditsConsumed=" + this.creditsConsumed + ")";
    }

    public LocalPreviewMetrics(String templateId, String templateVersion, int i, int i2, int i3, int i4, int i5, int i6) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.totalFrames = i;
        this.shotCount = i2;
        this.textUpdateCount = i3;
        this.sceneReplacementCount = i4;
        this.serverRenderCallsMade = i5;
        this.creditsConsumed = i6;
    }

    public /* synthetic */ LocalPreviewMetrics(String str, String str2, int i, int i2, int i3, int i4, int i5, int i6, int i7, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, i, i2, i3, i4, (i7 & 64) != 0 ? 0 : i5, (i7 & 128) != 0 ? 0 : i6);
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    public final int getTotalFrames() {
        return this.totalFrames;
    }

    public final int getShotCount() {
        return this.shotCount;
    }

    public final int getTextUpdateCount() {
        return this.textUpdateCount;
    }

    public final int getSceneReplacementCount() {
        return this.sceneReplacementCount;
    }

    public final int getServerRenderCallsMade() {
        return this.serverRenderCallsMade;
    }

    public final int getCreditsConsumed() {
        return this.creditsConsumed;
    }
}
