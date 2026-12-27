package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0017\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t¢\u0006\u0004\b\u000b\u0010\fJ\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0007HÆ\u0003J\t\u0010\u001a\u001a\u00020\tHÆ\u0003J\t\u0010\u001b\u001a\u00020\tHÆ\u0003JE\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\tHÆ\u0001J\u0013\u0010\u001d\u001a\u00020\t2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÖ\u0001J\t\u0010 \u001a\u00020!HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000eR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\n\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0014¨\u0006\""}, d2 = {"Lcom/vitrinevideo/engine/capture/ProbedMediaMetadata;", "", "width", "", "height", "rotation", "durationUs", "", "hasVideo", "", "hasAudio", "<init>", "(IIIJZZ)V", "getWidth", "()I", "getHeight", "getRotation", "getDurationUs", "()J", "getHasVideo", "()Z", "getHasAudio", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ProbedMediaMetadata {
    private final long durationUs;
    private final boolean hasAudio;
    private final boolean hasVideo;
    private final int height;
    private final int rotation;
    private final int width;

    public static /* synthetic */ ProbedMediaMetadata copy$default(ProbedMediaMetadata probedMediaMetadata, int i, int i2, int i3, long j, boolean z, boolean z2, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            i = probedMediaMetadata.width;
        }
        if ((i4 & 2) != 0) {
            i2 = probedMediaMetadata.height;
        }
        int i5 = i2;
        if ((i4 & 4) != 0) {
            i3 = probedMediaMetadata.rotation;
        }
        int i6 = i3;
        if ((i4 & 8) != 0) {
            j = probedMediaMetadata.durationUs;
        }
        long j2 = j;
        if ((i4 & 16) != 0) {
            z = probedMediaMetadata.hasVideo;
        }
        boolean z3 = z;
        if ((i4 & 32) != 0) {
            z2 = probedMediaMetadata.hasAudio;
        }
        return probedMediaMetadata.copy(i, i5, i6, j2, z3, z2);
    }

    /* renamed from: component1, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component2, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component3, reason: from getter */
    public final int getRotation() {
        return this.rotation;
    }

    /* renamed from: component4, reason: from getter */
    public final long getDurationUs() {
        return this.durationUs;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getHasVideo() {
        return this.hasVideo;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getHasAudio() {
        return this.hasAudio;
    }

    public final ProbedMediaMetadata copy(int width, int height, int rotation, long durationUs, boolean hasVideo, boolean hasAudio) {
        return new ProbedMediaMetadata(width, height, rotation, durationUs, hasVideo, hasAudio);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProbedMediaMetadata)) {
            return false;
        }
        ProbedMediaMetadata probedMediaMetadata = (ProbedMediaMetadata) other;
        return this.width == probedMediaMetadata.width && this.height == probedMediaMetadata.height && this.rotation == probedMediaMetadata.rotation && this.durationUs == probedMediaMetadata.durationUs && this.hasVideo == probedMediaMetadata.hasVideo && this.hasAudio == probedMediaMetadata.hasAudio;
    }

    public int hashCode() {
        return (((((((((this.width * 31) + this.height) * 31) + this.rotation) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationUs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.hasVideo)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.hasAudio);
    }

    public String toString() {
        return "ProbedMediaMetadata(width=" + this.width + ", height=" + this.height + ", rotation=" + this.rotation + ", durationUs=" + this.durationUs + ", hasVideo=" + this.hasVideo + ", hasAudio=" + this.hasAudio + ")";
    }

    public ProbedMediaMetadata(int i, int i2, int i3, long j, boolean z, boolean z2) {
        this.width = i;
        this.height = i2;
        this.rotation = i3;
        this.durationUs = j;
        this.hasVideo = z;
        this.hasAudio = z2;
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

    public final long getDurationUs() {
        return this.durationUs;
    }

    public final boolean getHasVideo() {
        return this.hasVideo;
    }

    public final boolean getHasAudio() {
        return this.hasAudio;
    }
}
