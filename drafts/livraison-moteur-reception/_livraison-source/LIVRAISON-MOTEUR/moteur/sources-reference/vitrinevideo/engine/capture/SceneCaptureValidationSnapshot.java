package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: SceneCaptureValidator.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b2\b\u0086\b\u0018\u00002\u00020\u0001B}\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\f\u0012\u0006\u0010\u000e\u001a\u00020\f\u0012\u0006\u0010\u000f\u001a\u00020\u0006\u0012\u0006\u0010\u0010\u001a\u00020\u0006\u0012\u0006\u0010\u0011\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u0006\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0006¢\u0006\u0004\b\u0014\u0010\u0015J\t\u0010*\u001a\u00020\u0003HÆ\u0003J\t\u0010+\u001a\u00020\u0003HÆ\u0003J\t\u0010,\u001a\u00020\u0006HÆ\u0003J\t\u0010-\u001a\u00020\u0006HÆ\u0003J\t\u0010.\u001a\u00020\u0006HÆ\u0003J\t\u0010/\u001a\u00020\nHÆ\u0003J\t\u00100\u001a\u00020\fHÆ\u0003J\t\u00101\u001a\u00020\fHÆ\u0003J\t\u00102\u001a\u00020\fHÆ\u0003J\t\u00103\u001a\u00020\u0006HÆ\u0003J\t\u00104\u001a\u00020\u0006HÆ\u0003J\t\u00105\u001a\u00020\u0003HÆ\u0003J\u0010\u00106\u001a\u0004\u0018\u00010\u0006HÆ\u0003¢\u0006\u0002\u0010'J\t\u00107\u001a\u00020\u0006HÆ\u0003J\u009c\u0001\u00108\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\f2\b\b\u0002\u0010\r\u001a\u00020\f2\b\b\u0002\u0010\u000e\u001a\u00020\f2\b\b\u0002\u0010\u000f\u001a\u00020\u00062\b\b\u0002\u0010\u0010\u001a\u00020\u00062\b\b\u0002\u0010\u0011\u001a\u00020\u00032\n\b\u0002\u0010\u0012\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\u0013\u001a\u00020\u0006HÆ\u0001¢\u0006\u0002\u00109J\u0013\u0010:\u001a\u00020\u00062\b\u0010;\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010<\u001a\u00020\fHÖ\u0001J\t\u0010=\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001aR\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\r\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u000e\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010 R\u0011\u0010\u000f\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\u001aR\u0011\u0010\u0010\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b$\u0010\u001aR\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u0017R\u0015\u0010\u0012\u001a\u0004\u0018\u00010\u0006¢\u0006\n\n\u0002\u0010(\u001a\u0004\b&\u0010'R\u0011\u0010\u0013\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001a¨\u0006>"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneCaptureValidationSnapshot;", "", "sceneId", "", "filePath", "fileExists", "", "fileReadable", "fileNonEmpty", "durationUs", "", "width", "", "height", "rotation", "hasVideoStream", "audioPresent", "sha256", "fromRealCamera", "metadataUsable", "<init>", "(Ljava/lang/String;Ljava/lang/String;ZZZJIIIZZLjava/lang/String;Ljava/lang/Boolean;Z)V", "getSceneId", "()Ljava/lang/String;", "getFilePath", "getFileExists", "()Z", "getFileReadable", "getFileNonEmpty", "getDurationUs", "()J", "getWidth", "()I", "getHeight", "getRotation", "getHasVideoStream", "getAudioPresent", "getSha256", "getFromRealCamera", "()Ljava/lang/Boolean;", "Ljava/lang/Boolean;", "getMetadataUsable", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "copy", "(Ljava/lang/String;Ljava/lang/String;ZZZJIIIZZLjava/lang/String;Ljava/lang/Boolean;Z)Lcom/vitrinevideo/engine/capture/SceneCaptureValidationSnapshot;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneCaptureValidationSnapshot {
    private final boolean audioPresent;
    private final long durationUs;
    private final boolean fileExists;
    private final boolean fileNonEmpty;
    private final String filePath;
    private final boolean fileReadable;
    private final Boolean fromRealCamera;
    private final boolean hasVideoStream;
    private final int height;
    private final boolean metadataUsable;
    private final int rotation;
    private final String sceneId;
    private final String sha256;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component10, reason: from getter */
    public final boolean getHasVideoStream() {
        return this.hasVideoStream;
    }

    /* renamed from: component11, reason: from getter */
    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    /* renamed from: component12, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component13, reason: from getter */
    public final Boolean getFromRealCamera() {
        return this.fromRealCamera;
    }

    /* renamed from: component14, reason: from getter */
    public final boolean getMetadataUsable() {
        return this.metadataUsable;
    }

    /* renamed from: component2, reason: from getter */
    public final String getFilePath() {
        return this.filePath;
    }

    /* renamed from: component3, reason: from getter */
    public final boolean getFileExists() {
        return this.fileExists;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getFileReadable() {
        return this.fileReadable;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getFileNonEmpty() {
        return this.fileNonEmpty;
    }

    /* renamed from: component6, reason: from getter */
    public final long getDurationUs() {
        return this.durationUs;
    }

    /* renamed from: component7, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component8, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component9, reason: from getter */
    public final int getRotation() {
        return this.rotation;
    }

    public final SceneCaptureValidationSnapshot copy(String sceneId, String filePath, boolean fileExists, boolean fileReadable, boolean fileNonEmpty, long durationUs, int width, int height, int rotation, boolean hasVideoStream, boolean audioPresent, String sha256, Boolean fromRealCamera, boolean metadataUsable) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        return new SceneCaptureValidationSnapshot(sceneId, filePath, fileExists, fileReadable, fileNonEmpty, durationUs, width, height, rotation, hasVideoStream, audioPresent, sha256, fromRealCamera, metadataUsable);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneCaptureValidationSnapshot)) {
            return false;
        }
        SceneCaptureValidationSnapshot sceneCaptureValidationSnapshot = (SceneCaptureValidationSnapshot) other;
        return Intrinsics.areEqual(this.sceneId, sceneCaptureValidationSnapshot.sceneId) && Intrinsics.areEqual(this.filePath, sceneCaptureValidationSnapshot.filePath) && this.fileExists == sceneCaptureValidationSnapshot.fileExists && this.fileReadable == sceneCaptureValidationSnapshot.fileReadable && this.fileNonEmpty == sceneCaptureValidationSnapshot.fileNonEmpty && this.durationUs == sceneCaptureValidationSnapshot.durationUs && this.width == sceneCaptureValidationSnapshot.width && this.height == sceneCaptureValidationSnapshot.height && this.rotation == sceneCaptureValidationSnapshot.rotation && this.hasVideoStream == sceneCaptureValidationSnapshot.hasVideoStream && this.audioPresent == sceneCaptureValidationSnapshot.audioPresent && Intrinsics.areEqual(this.sha256, sceneCaptureValidationSnapshot.sha256) && Intrinsics.areEqual(this.fromRealCamera, sceneCaptureValidationSnapshot.fromRealCamera) && this.metadataUsable == sceneCaptureValidationSnapshot.metadataUsable;
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((((((((((this.sceneId.hashCode() * 31) + this.filePath.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.fileExists)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.fileReadable)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.fileNonEmpty)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationUs)) * 31) + this.width) * 31) + this.height) * 31) + this.rotation) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.hasVideoStream)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.audioPresent)) * 31) + this.sha256.hashCode()) * 31;
        Boolean bool = this.fromRealCamera;
        return ((iHashCode + (bool == null ? 0 : bool.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.metadataUsable);
    }

    public String toString() {
        return "SceneCaptureValidationSnapshot(sceneId=" + this.sceneId + ", filePath=" + this.filePath + ", fileExists=" + this.fileExists + ", fileReadable=" + this.fileReadable + ", fileNonEmpty=" + this.fileNonEmpty + ", durationUs=" + this.durationUs + ", width=" + this.width + ", height=" + this.height + ", rotation=" + this.rotation + ", hasVideoStream=" + this.hasVideoStream + ", audioPresent=" + this.audioPresent + ", sha256=" + this.sha256 + ", fromRealCamera=" + this.fromRealCamera + ", metadataUsable=" + this.metadataUsable + ")";
    }

    public SceneCaptureValidationSnapshot(String sceneId, String filePath, boolean z, boolean z2, boolean z3, long j, int i, int i2, int i3, boolean z4, boolean z5, String sha256, Boolean bool, boolean z6) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        this.sceneId = sceneId;
        this.filePath = filePath;
        this.fileExists = z;
        this.fileReadable = z2;
        this.fileNonEmpty = z3;
        this.durationUs = j;
        this.width = i;
        this.height = i2;
        this.rotation = i3;
        this.hasVideoStream = z4;
        this.audioPresent = z5;
        this.sha256 = sha256;
        this.fromRealCamera = bool;
        this.metadataUsable = z6;
    }

    public /* synthetic */ SceneCaptureValidationSnapshot(String str, String str2, boolean z, boolean z2, boolean z3, long j, int i, int i2, int i3, boolean z4, boolean z5, String str3, Boolean bool, boolean z6, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, z, z2, z3, j, i, i2, i3, z4, z5, str3, (i4 & 4096) != 0 ? null : bool, (i4 & 8192) != 0 ? true : z6);
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final String getFilePath() {
        return this.filePath;
    }

    public final boolean getFileExists() {
        return this.fileExists;
    }

    public final boolean getFileReadable() {
        return this.fileReadable;
    }

    public final boolean getFileNonEmpty() {
        return this.fileNonEmpty;
    }

    public final long getDurationUs() {
        return this.durationUs;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getRotation() {
        return this.rotation;
    }

    public final boolean getHasVideoStream() {
        return this.hasVideoStream;
    }

    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final Boolean getFromRealCamera() {
        return this.fromRealCamera;
    }

    public final boolean getMetadataUsable() {
        return this.metadataUsable;
    }
}
