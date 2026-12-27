package com.vitrinevideo.engine.preview;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: VitrinePreviewController.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0019\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BG\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u0012\u0006\u0010\n\u001a\u00020\b\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\f¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001f\u001a\u00020\bHÆ\u0003J\t\u0010 \u001a\u00020\bHÆ\u0003J\t\u0010!\u001a\u00020\bHÆ\u0003J\t\u0010\"\u001a\u00020\fHÆ\u0003J\t\u0010#\u001a\u00020\fHÆ\u0003JY\u0010$\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\b2\b\b\u0002\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\fHÆ\u0001J\u0013\u0010%\u001a\u00020&2\b\u0010'\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010(\u001a\u00020\fHÖ\u0001J\t\u0010)\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0016R\u0011\u0010\n\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0016R\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\r\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001a¨\u0006*"}, d2 = {"Lcom/vitrinevideo/engine/preview/PreviewShotItemSpec;", "", "shotId", "", "sceneId", "videoFile", "Ljava/io/File;", "clipStartMs", "", "clipEndMs", "expectedOutDurationUs", "outStartFrame", "", "outEndFrameExcluded", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;JJJII)V", "getShotId", "()Ljava/lang/String;", "getSceneId", "getVideoFile", "()Ljava/io/File;", "getClipStartMs", "()J", "getClipEndMs", "getExpectedOutDurationUs", "getOutStartFrame", "()I", "getOutEndFrameExcluded", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class PreviewShotItemSpec {
    private final long clipEndMs;
    private final long clipStartMs;
    private final long expectedOutDurationUs;
    private final int outEndFrameExcluded;
    private final int outStartFrame;
    private final String sceneId;
    private final String shotId;
    private final File videoFile;

    /* renamed from: component1, reason: from getter */
    public final String getShotId() {
        return this.shotId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component3, reason: from getter */
    public final File getVideoFile() {
        return this.videoFile;
    }

    /* renamed from: component4, reason: from getter */
    public final long getClipStartMs() {
        return this.clipStartMs;
    }

    /* renamed from: component5, reason: from getter */
    public final long getClipEndMs() {
        return this.clipEndMs;
    }

    /* renamed from: component6, reason: from getter */
    public final long getExpectedOutDurationUs() {
        return this.expectedOutDurationUs;
    }

    /* renamed from: component7, reason: from getter */
    public final int getOutStartFrame() {
        return this.outStartFrame;
    }

    /* renamed from: component8, reason: from getter */
    public final int getOutEndFrameExcluded() {
        return this.outEndFrameExcluded;
    }

    public final PreviewShotItemSpec copy(String shotId, String sceneId, File videoFile, long clipStartMs, long clipEndMs, long expectedOutDurationUs, int outStartFrame, int outEndFrameExcluded) {
        Intrinsics.checkNotNullParameter(shotId, "shotId");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(videoFile, "videoFile");
        return new PreviewShotItemSpec(shotId, sceneId, videoFile, clipStartMs, clipEndMs, expectedOutDurationUs, outStartFrame, outEndFrameExcluded);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PreviewShotItemSpec)) {
            return false;
        }
        PreviewShotItemSpec previewShotItemSpec = (PreviewShotItemSpec) other;
        return Intrinsics.areEqual(this.shotId, previewShotItemSpec.shotId) && Intrinsics.areEqual(this.sceneId, previewShotItemSpec.sceneId) && Intrinsics.areEqual(this.videoFile, previewShotItemSpec.videoFile) && this.clipStartMs == previewShotItemSpec.clipStartMs && this.clipEndMs == previewShotItemSpec.clipEndMs && this.expectedOutDurationUs == previewShotItemSpec.expectedOutDurationUs && this.outStartFrame == previewShotItemSpec.outStartFrame && this.outEndFrameExcluded == previewShotItemSpec.outEndFrameExcluded;
    }

    public int hashCode() {
        return (((((((((((((this.shotId.hashCode() * 31) + this.sceneId.hashCode()) * 31) + this.videoFile.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.clipStartMs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.clipEndMs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.expectedOutDurationUs)) * 31) + this.outStartFrame) * 31) + this.outEndFrameExcluded;
    }

    public String toString() {
        return "PreviewShotItemSpec(shotId=" + this.shotId + ", sceneId=" + this.sceneId + ", videoFile=" + this.videoFile + ", clipStartMs=" + this.clipStartMs + ", clipEndMs=" + this.clipEndMs + ", expectedOutDurationUs=" + this.expectedOutDurationUs + ", outStartFrame=" + this.outStartFrame + ", outEndFrameExcluded=" + this.outEndFrameExcluded + ")";
    }

    public PreviewShotItemSpec(String shotId, String sceneId, File videoFile, long j, long j2, long j3, int i, int i2) {
        Intrinsics.checkNotNullParameter(shotId, "shotId");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(videoFile, "videoFile");
        this.shotId = shotId;
        this.sceneId = sceneId;
        this.videoFile = videoFile;
        this.clipStartMs = j;
        this.clipEndMs = j2;
        this.expectedOutDurationUs = j3;
        this.outStartFrame = i;
        this.outEndFrameExcluded = i2;
    }

    public final String getShotId() {
        return this.shotId;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final File getVideoFile() {
        return this.videoFile;
    }

    public final long getClipStartMs() {
        return this.clipStartMs;
    }

    public final long getClipEndMs() {
        return this.clipEndMs;
    }

    public final long getExpectedOutDurationUs() {
        return this.expectedOutDurationUs;
    }

    public final int getOutStartFrame() {
        return this.outStartFrame;
    }

    public final int getOutEndFrameExcluded() {
        return this.outEndFrameExcluded;
    }
}
