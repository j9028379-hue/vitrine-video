package com.vitrinevideo.engine.timeline;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: PreFlightValidator.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0014\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B;\u0012\u0012\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\u0004¢\u0006\u0004\b\f\u0010\rJ\u0015\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0019\u001a\u00020\nHÆ\u0003J\t\u0010\u001a\u001a\u00020\u0004HÆ\u0003JG\u0010\u001b\u001a\u00020\u00002\u0014\b\u0002\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\u0004HÆ\u0001J\u0013\u0010\u001c\u001a\u00020\n2\b\u0010\u001d\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001e\u001a\u00020\u001fHÖ\u0001J\t\u0010 \u001a\u00020\u0004HÖ\u0001R\u001d\u0010\u0002\u001a\u000e\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00050\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\u0013R\u0011\u0010\u000b\u001a\u00020\u0004¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015¨\u0006!"}, d2 = {"Lcom/vitrinevideo/engine/timeline/PreFlightReport;", "", "validatedCaptures", "", "", "Lcom/vitrinevideo/engine/timeline/ValidatedCapture;", "freeStorageBytes", "", "availableRamMb", "isLowRamDevice", "", "runId", "<init>", "(Ljava/util/Map;JJZLjava/lang/String;)V", "getValidatedCaptures", "()Ljava/util/Map;", "getFreeStorageBytes", "()J", "getAvailableRamMb", "()Z", "getRunId", "()Ljava/lang/String;", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class PreFlightReport {
    private final long availableRamMb;
    private final long freeStorageBytes;
    private final boolean isLowRamDevice;
    private final String runId;
    private final Map<String, ValidatedCapture> validatedCaptures;

    public static /* synthetic */ PreFlightReport copy$default(PreFlightReport preFlightReport, Map map, long j, long j2, boolean z, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            map = preFlightReport.validatedCaptures;
        }
        if ((i & 2) != 0) {
            j = preFlightReport.freeStorageBytes;
        }
        long j3 = j;
        if ((i & 4) != 0) {
            j2 = preFlightReport.availableRamMb;
        }
        long j4 = j2;
        if ((i & 8) != 0) {
            z = preFlightReport.isLowRamDevice;
        }
        boolean z2 = z;
        if ((i & 16) != 0) {
            str = preFlightReport.runId;
        }
        return preFlightReport.copy(map, j3, j4, z2, str);
    }

    public final Map<String, ValidatedCapture> component1() {
        return this.validatedCaptures;
    }

    /* renamed from: component2, reason: from getter */
    public final long getFreeStorageBytes() {
        return this.freeStorageBytes;
    }

    /* renamed from: component3, reason: from getter */
    public final long getAvailableRamMb() {
        return this.availableRamMb;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getIsLowRamDevice() {
        return this.isLowRamDevice;
    }

    /* renamed from: component5, reason: from getter */
    public final String getRunId() {
        return this.runId;
    }

    public final PreFlightReport copy(Map<String, ValidatedCapture> validatedCaptures, long freeStorageBytes, long availableRamMb, boolean isLowRamDevice, String runId) {
        Intrinsics.checkNotNullParameter(validatedCaptures, "validatedCaptures");
        Intrinsics.checkNotNullParameter(runId, "runId");
        return new PreFlightReport(validatedCaptures, freeStorageBytes, availableRamMb, isLowRamDevice, runId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PreFlightReport)) {
            return false;
        }
        PreFlightReport preFlightReport = (PreFlightReport) other;
        return Intrinsics.areEqual(this.validatedCaptures, preFlightReport.validatedCaptures) && this.freeStorageBytes == preFlightReport.freeStorageBytes && this.availableRamMb == preFlightReport.availableRamMb && this.isLowRamDevice == preFlightReport.isLowRamDevice && Intrinsics.areEqual(this.runId, preFlightReport.runId);
    }

    public int hashCode() {
        return (((((((this.validatedCaptures.hashCode() * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.freeStorageBytes)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.availableRamMb)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.isLowRamDevice)) * 31) + this.runId.hashCode();
    }

    public String toString() {
        return "PreFlightReport(validatedCaptures=" + this.validatedCaptures + ", freeStorageBytes=" + this.freeStorageBytes + ", availableRamMb=" + this.availableRamMb + ", isLowRamDevice=" + this.isLowRamDevice + ", runId=" + this.runId + ")";
    }

    public PreFlightReport(Map<String, ValidatedCapture> validatedCaptures, long j, long j2, boolean z, String runId) {
        Intrinsics.checkNotNullParameter(validatedCaptures, "validatedCaptures");
        Intrinsics.checkNotNullParameter(runId, "runId");
        this.validatedCaptures = validatedCaptures;
        this.freeStorageBytes = j;
        this.availableRamMb = j2;
        this.isLowRamDevice = z;
        this.runId = runId;
    }

    public final Map<String, ValidatedCapture> getValidatedCaptures() {
        return this.validatedCaptures;
    }

    public final long getFreeStorageBytes() {
        return this.freeStorageBytes;
    }

    public final long getAvailableRamMb() {
        return this.availableRamMb;
    }

    public final boolean isLowRamDevice() {
        return this.isLowRamDevice;
    }

    public final String getRunId() {
        return this.runId;
    }
}
