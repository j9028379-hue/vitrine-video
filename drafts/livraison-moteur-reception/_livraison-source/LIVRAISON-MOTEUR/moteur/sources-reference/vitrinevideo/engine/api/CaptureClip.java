package com.vitrinevideo.engine.api;

import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderRequest.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0014\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B3\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\u0003¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\bHÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J;\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u001a\u001a\u00020\b2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u001dHÖ\u0001J\t\u0010\u001e\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\rR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\r¨\u0006\u001f"}, d2 = {"Lcom/vitrinevideo/engine/api/CaptureClip;", "", "sceneId", "", "file", "Ljava/io/File;", "expectedSha256", "validated", "", "sessionId", "<init>", "(Ljava/lang/String;Ljava/io/File;Ljava/lang/String;ZLjava/lang/String;)V", "getSceneId", "()Ljava/lang/String;", "getFile", "()Ljava/io/File;", "getExpectedSha256", "getValidated", "()Z", "getSessionId", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CaptureClip {
    private final String expectedSha256;
    private final File file;
    private final String sceneId;
    private final String sessionId;
    private final boolean validated;

    public static /* synthetic */ CaptureClip copy$default(CaptureClip captureClip, String str, File file, String str2, boolean z, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = captureClip.sceneId;
        }
        if ((i & 2) != 0) {
            file = captureClip.file;
        }
        File file2 = file;
        if ((i & 4) != 0) {
            str2 = captureClip.expectedSha256;
        }
        String str4 = str2;
        if ((i & 8) != 0) {
            z = captureClip.validated;
        }
        boolean z2 = z;
        if ((i & 16) != 0) {
            str3 = captureClip.sessionId;
        }
        return captureClip.copy(str, file2, str4, z2, str3);
    }

    /* renamed from: component1, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component2, reason: from getter */
    public final File getFile() {
        return this.file;
    }

    /* renamed from: component3, reason: from getter */
    public final String getExpectedSha256() {
        return this.expectedSha256;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getValidated() {
        return this.validated;
    }

    /* renamed from: component5, reason: from getter */
    public final String getSessionId() {
        return this.sessionId;
    }

    public final CaptureClip copy(String sceneId, File file, String expectedSha256, boolean validated, String sessionId) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(file, "file");
        Intrinsics.checkNotNullParameter(expectedSha256, "expectedSha256");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        return new CaptureClip(sceneId, file, expectedSha256, validated, sessionId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CaptureClip)) {
            return false;
        }
        CaptureClip captureClip = (CaptureClip) other;
        return Intrinsics.areEqual(this.sceneId, captureClip.sceneId) && Intrinsics.areEqual(this.file, captureClip.file) && Intrinsics.areEqual(this.expectedSha256, captureClip.expectedSha256) && this.validated == captureClip.validated && Intrinsics.areEqual(this.sessionId, captureClip.sessionId);
    }

    public int hashCode() {
        return (((((((this.sceneId.hashCode() * 31) + this.file.hashCode()) * 31) + this.expectedSha256.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.validated)) * 31) + this.sessionId.hashCode();
    }

    public String toString() {
        return "CaptureClip(sceneId=" + this.sceneId + ", file=" + this.file + ", expectedSha256=" + this.expectedSha256 + ", validated=" + this.validated + ", sessionId=" + this.sessionId + ")";
    }

    public CaptureClip(String sceneId, File file, String expectedSha256, boolean z, String sessionId) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(file, "file");
        Intrinsics.checkNotNullParameter(expectedSha256, "expectedSha256");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        this.sceneId = sceneId;
        this.file = file;
        this.expectedSha256 = expectedSha256;
        this.validated = z;
        this.sessionId = sessionId;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final File getFile() {
        return this.file;
    }

    public final String getExpectedSha256() {
        return this.expectedSha256;
    }

    public final boolean getValidated() {
        return this.validated;
    }

    public /* synthetic */ CaptureClip(String str, File file, String str2, boolean z, String str3, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, file, str2, (i & 8) != 0 ? true : z, (i & 16) != 0 ? "" : str3);
    }

    public final String getSessionId() {
        return this.sessionId;
    }
}
