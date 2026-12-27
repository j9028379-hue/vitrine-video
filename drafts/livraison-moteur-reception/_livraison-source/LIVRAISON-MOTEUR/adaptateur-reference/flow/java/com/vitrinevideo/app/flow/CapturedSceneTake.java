package com.vitrinevideo.app.flow;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.capture.SceneCaptureValidationSnapshot;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0016\n\u0002\u0018\u0002\n\u0002\b\u0012\b\u0086\b\u0018\u00002\u00020\u0001Bg\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\u0005\u0012\u0006\u0010\u000f\u001a\u00020\u0010\u0012\u0006\u0010\u0011\u001a\u00020\r\u0012\u0006\u0010\u0012\u001a\u00020\b¢\u0006\u0004\b\u0013\u0010\u0014J\u0006\u0010&\u001a\u00020'J\t\u0010(\u001a\u00020\u0003HÆ\u0003J\t\u0010)\u001a\u00020\u0005HÆ\u0003J\t\u0010*\u001a\u00020\u0005HÆ\u0003J\t\u0010+\u001a\u00020\bHÆ\u0003J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0003HÆ\u0003J\t\u0010.\u001a\u00020\u0003HÆ\u0003J\t\u0010/\u001a\u00020\rHÆ\u0003J\t\u00100\u001a\u00020\u0005HÆ\u0003J\t\u00101\u001a\u00020\u0010HÆ\u0003J\t\u00102\u001a\u00020\rHÆ\u0003J\t\u00103\u001a\u00020\bHÆ\u0003J\u0081\u0001\u00104\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u00032\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\r2\b\b\u0002\u0010\u0012\u001a\u00020\bHÆ\u0001J\u0013\u00105\u001a\u00020\r2\b\u00106\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00107\u001a\u00020\u0003HÖ\u0001J\t\u00108\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0016R\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0016R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0016R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u000e\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0018R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\u0011\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b$\u0010 R\u0011\u0010\u0012\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u001b¨\u00069"}, d2 = {"Lcom/vitrinevideo/app/flow/CapturedSceneTake;", "", "sceneIndex", "", "sceneId", "", "filePath", "durationUs", "", "width", "height", "rotation", "audioPresent", "", "sha256", "source", "Lcom/vitrinevideo/app/flow/CaptureSource;", "validatedByMerchant", "recordedAtEpochMs", "<init>", "(ILjava/lang/String;Ljava/lang/String;JIIIZLjava/lang/String;Lcom/vitrinevideo/app/flow/CaptureSource;ZJ)V", "getSceneIndex", "()I", "getSceneId", "()Ljava/lang/String;", "getFilePath", "getDurationUs", "()J", "getWidth", "getHeight", "getRotation", "getAudioPresent", "()Z", "getSha256", "getSource", "()Lcom/vitrinevideo/app/flow/CaptureSource;", "getValidatedByMerchant", "getRecordedAtEpochMs", "snapshot", "Lcom/vitrinevideo/engine/capture/SceneCaptureValidationSnapshot;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "copy", "equals", "other", "hashCode", "toString", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CapturedSceneTake {
    private final boolean audioPresent;
    private final long durationUs;
    private final String filePath;
    private final int height;
    private final long recordedAtEpochMs;
    private final int rotation;
    private final String sceneId;
    private final int sceneIndex;
    private final String sha256;
    private final CaptureSource source;
    private final boolean validatedByMerchant;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final int getSceneIndex() {
        return this.sceneIndex;
    }

    /* renamed from: component10, reason: from getter */
    public final CaptureSource getSource() {
        return this.source;
    }

    /* renamed from: component11, reason: from getter */
    public final boolean getValidatedByMerchant() {
        return this.validatedByMerchant;
    }

    /* renamed from: component12, reason: from getter */
    public final long getRecordedAtEpochMs() {
        return this.recordedAtEpochMs;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component3, reason: from getter */
    public final String getFilePath() {
        return this.filePath;
    }

    /* renamed from: component4, reason: from getter */
    public final long getDurationUs() {
        return this.durationUs;
    }

    /* renamed from: component5, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component6, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component7, reason: from getter */
    public final int getRotation() {
        return this.rotation;
    }

    /* renamed from: component8, reason: from getter */
    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    /* renamed from: component9, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    public final CapturedSceneTake copy(int sceneIndex, String sceneId, String filePath, long durationUs, int width, int height, int rotation, boolean audioPresent, String sha256, CaptureSource source, boolean validatedByMerchant, long recordedAtEpochMs) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(source, "source");
        return new CapturedSceneTake(sceneIndex, sceneId, filePath, durationUs, width, height, rotation, audioPresent, sha256, source, validatedByMerchant, recordedAtEpochMs);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CapturedSceneTake)) {
            return false;
        }
        CapturedSceneTake capturedSceneTake = (CapturedSceneTake) other;
        return this.sceneIndex == capturedSceneTake.sceneIndex && Intrinsics.areEqual(this.sceneId, capturedSceneTake.sceneId) && Intrinsics.areEqual(this.filePath, capturedSceneTake.filePath) && this.durationUs == capturedSceneTake.durationUs && this.width == capturedSceneTake.width && this.height == capturedSceneTake.height && this.rotation == capturedSceneTake.rotation && this.audioPresent == capturedSceneTake.audioPresent && Intrinsics.areEqual(this.sha256, capturedSceneTake.sha256) && this.source == capturedSceneTake.source && this.validatedByMerchant == capturedSceneTake.validatedByMerchant && this.recordedAtEpochMs == capturedSceneTake.recordedAtEpochMs;
    }

    public int hashCode() {
        return (((((((((((((((((((((this.sceneIndex * 31) + this.sceneId.hashCode()) * 31) + this.filePath.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationUs)) * 31) + this.width) * 31) + this.height) * 31) + this.rotation) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.audioPresent)) * 31) + this.sha256.hashCode()) * 31) + this.source.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.validatedByMerchant)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.recordedAtEpochMs);
    }

    public String toString() {
        return "CapturedSceneTake(sceneIndex=" + this.sceneIndex + ", sceneId=" + this.sceneId + ", filePath=" + this.filePath + ", durationUs=" + this.durationUs + ", width=" + this.width + ", height=" + this.height + ", rotation=" + this.rotation + ", audioPresent=" + this.audioPresent + ", sha256=" + this.sha256 + ", source=" + this.source + ", validatedByMerchant=" + this.validatedByMerchant + ", recordedAtEpochMs=" + this.recordedAtEpochMs + ")";
    }

    public CapturedSceneTake(int i, String sceneId, String filePath, long j, int i2, int i3, int i4, boolean z, String sha256, CaptureSource source, boolean z2, long j2) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(filePath, "filePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(source, "source");
        this.sceneIndex = i;
        this.sceneId = sceneId;
        this.filePath = filePath;
        this.durationUs = j;
        this.width = i2;
        this.height = i3;
        this.rotation = i4;
        this.audioPresent = z;
        this.sha256 = sha256;
        this.source = source;
        this.validatedByMerchant = z2;
        this.recordedAtEpochMs = j2;
    }

    public final int getSceneIndex() {
        return this.sceneIndex;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final String getFilePath() {
        return this.filePath;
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

    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final CaptureSource getSource() {
        return this.source;
    }

    public final boolean getValidatedByMerchant() {
        return this.validatedByMerchant;
    }

    public final long getRecordedAtEpochMs() {
        return this.recordedAtEpochMs;
    }

    public final SceneCaptureValidationSnapshot snapshot() {
        File file = new File(this.filePath);
        String str = this.sceneId;
        String str2 = this.filePath;
        boolean zExists = file.exists();
        boolean zCanRead = file.canRead();
        boolean z = file.length() > 0;
        long j = this.durationUs;
        int i = this.width;
        int i2 = this.height;
        return new SceneCaptureValidationSnapshot(str, str2, zExists, zCanRead, z, j, i, i2, this.rotation, i > 0 && i2 > 0, this.audioPresent, this.sha256, Boolean.valueOf(this.source == CaptureSource.CAMERAX_REAL), false, 8192, null);
    }
}
