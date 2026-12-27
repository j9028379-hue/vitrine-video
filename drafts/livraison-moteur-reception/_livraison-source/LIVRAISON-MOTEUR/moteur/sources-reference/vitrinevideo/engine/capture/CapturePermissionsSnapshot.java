package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\f\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u001b\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0003¢\u0006\u0004\b\u0005\u0010\u0006J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\r\u001a\u00020\u00032\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001J\t\u0010\u0011\u001a\u00020\u0012HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\b¨\u0006\u0013"}, d2 = {"Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;", "", "cameraGranted", "", "microphoneGranted", "<init>", "(ZZ)V", "getCameraGranted", "()Z", "getMicrophoneGranted", "component1", "component2", "copy", "equals", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CapturePermissionsSnapshot {
    private final boolean cameraGranted;
    private final boolean microphoneGranted;

    /* JADX WARN: Illegal instructions before constructor call */
    public CapturePermissionsSnapshot() {
        boolean z = false;
        this(z, z, 3, null);
    }

    public static /* synthetic */ CapturePermissionsSnapshot copy$default(CapturePermissionsSnapshot capturePermissionsSnapshot, boolean z, boolean z2, int i, Object obj) {
        if ((i & 1) != 0) {
            z = capturePermissionsSnapshot.cameraGranted;
        }
        if ((i & 2) != 0) {
            z2 = capturePermissionsSnapshot.microphoneGranted;
        }
        return capturePermissionsSnapshot.copy(z, z2);
    }

    /* renamed from: component1, reason: from getter */
    public final boolean getCameraGranted() {
        return this.cameraGranted;
    }

    /* renamed from: component2, reason: from getter */
    public final boolean getMicrophoneGranted() {
        return this.microphoneGranted;
    }

    public final CapturePermissionsSnapshot copy(boolean cameraGranted, boolean microphoneGranted) {
        return new CapturePermissionsSnapshot(cameraGranted, microphoneGranted);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CapturePermissionsSnapshot)) {
            return false;
        }
        CapturePermissionsSnapshot capturePermissionsSnapshot = (CapturePermissionsSnapshot) other;
        return this.cameraGranted == capturePermissionsSnapshot.cameraGranted && this.microphoneGranted == capturePermissionsSnapshot.microphoneGranted;
    }

    public int hashCode() {
        return (EngineConfig$$ExternalSyntheticBackport0.m(this.cameraGranted) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.microphoneGranted);
    }

    public String toString() {
        return "CapturePermissionsSnapshot(cameraGranted=" + this.cameraGranted + ", microphoneGranted=" + this.microphoneGranted + ")";
    }

    public CapturePermissionsSnapshot(boolean z, boolean z2) {
        this.cameraGranted = z;
        this.microphoneGranted = z2;
    }

    public /* synthetic */ CapturePermissionsSnapshot(boolean z, boolean z2, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? true : z, (i & 2) != 0 ? true : z2);
    }

    public final boolean getCameraGranted() {
        return this.cameraGranted;
    }

    public final boolean getMicrophoneGranted() {
        return this.microphoneGranted;
    }
}
