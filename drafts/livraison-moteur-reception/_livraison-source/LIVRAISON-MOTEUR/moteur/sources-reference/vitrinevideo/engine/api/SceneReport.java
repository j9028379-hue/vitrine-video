package com.vitrinevideo.engine.api;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0015\b\u0086\b\u0018\u00002\u00020\u0001B/\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0018\u001a\u00020\tHÆ\u0003J;\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\tHÆ\u0001J\u0013\u0010\u001a\u001a\u00020\t2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÖ\u0001J\t\u0010\u001d\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013¨\u0006\u001e"}, d2 = {"Lcom/vitrinevideo/engine/api/SceneReport;", "", "sceneId", "", "sourceSha256", "startFrame", "", "endFrameExcluded", "audioActive", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;IIZ)V", "getSceneId", "()Ljava/lang/String;", "getSourceSha256", "getStartFrame", "()I", "getEndFrameExcluded", "getAudioActive", "()Z", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneReport {
    private final boolean audioActive;
    private final int endFrameExcluded;
    private final String sceneId;
    private final String sourceSha256;
    private final int startFrame;

    public static /* synthetic */ SceneReport copy$default(SceneReport sceneReport, String str, String str2, int i, int i2, boolean z, int i3, Object obj) {
        if ((i3 & 1) != 0) {
            str = sceneReport.sceneId;
        }
        if ((i3 & 2) != 0) {
            str2 = sceneReport.sourceSha256;
        }
        String str3 = str2;
        if ((i3 & 4) != 0) {
            i = sceneReport.startFrame;
        }
        int i4 = i;
        if ((i3 & 8) != 0) {
            i2 = sceneReport.endFrameExcluded;
        }
        int i5 = i2;
        if ((i3 & 16) != 0) {
            z = sceneReport.audioActive;
        }
        return sceneReport.copy(str, str3, i4, i5, z);
    }

    /* renamed from: component1, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSourceSha256() {
        return this.sourceSha256;
    }

    /* renamed from: component3, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component4, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getAudioActive() {
        return this.audioActive;
    }

    public final SceneReport copy(String sceneId, String sourceSha256, int startFrame, int endFrameExcluded, boolean audioActive) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(sourceSha256, "sourceSha256");
        return new SceneReport(sceneId, sourceSha256, startFrame, endFrameExcluded, audioActive);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneReport)) {
            return false;
        }
        SceneReport sceneReport = (SceneReport) other;
        return Intrinsics.areEqual(this.sceneId, sceneReport.sceneId) && Intrinsics.areEqual(this.sourceSha256, sceneReport.sourceSha256) && this.startFrame == sceneReport.startFrame && this.endFrameExcluded == sceneReport.endFrameExcluded && this.audioActive == sceneReport.audioActive;
    }

    public int hashCode() {
        return (((((((this.sceneId.hashCode() * 31) + this.sourceSha256.hashCode()) * 31) + this.startFrame) * 31) + this.endFrameExcluded) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.audioActive);
    }

    public String toString() {
        return "SceneReport(sceneId=" + this.sceneId + ", sourceSha256=" + this.sourceSha256 + ", startFrame=" + this.startFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", audioActive=" + this.audioActive + ")";
    }

    public SceneReport(String sceneId, String sourceSha256, int i, int i2, boolean z) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(sourceSha256, "sourceSha256");
        this.sceneId = sceneId;
        this.sourceSha256 = sourceSha256;
        this.startFrame = i;
        this.endFrameExcluded = i2;
        this.audioActive = z;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final String getSourceSha256() {
        return this.sourceSha256;
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final boolean getAudioActive() {
        return this.audioActive;
    }
}
