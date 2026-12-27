package com.vitrinevideo.engine.timeline;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.io.File;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: PreFlightValidator.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u001e\b\u0086\b\u0018\u00002\u00020\u0001BI\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\b¢\u0006\u0004\b\u000f\u0010\u0010J\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0005HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\t\u0010!\u001a\u00020\bHÆ\u0003J\t\u0010\"\u001a\u00020\bHÆ\u0003J\t\u0010#\u001a\u00020\u000bHÆ\u0003J\t\u0010$\u001a\u00020\rHÆ\u0003J\t\u0010%\u001a\u00020\bHÆ\u0003JY\u0010&\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\bHÆ\u0001J\u0013\u0010'\u001a\u00020\r2\b\u0010(\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010)\u001a\u00020\bHÖ\u0001J\t\u0010*\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0012R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\u000e\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0017¨\u0006+"}, d2 = {"Lcom/vitrinevideo/engine/timeline/ValidatedCapture;", "", "sceneId", "", "file", "Ljava/io/File;", "sha256", "width", "", "height", "durationUs", "", "hasAudio", "", "rotation", "<init>", "(Ljava/lang/String;Ljava/io/File;Ljava/lang/String;IIJZI)V", "getSceneId", "()Ljava/lang/String;", "getFile", "()Ljava/io/File;", "getSha256", "getWidth", "()I", "getHeight", "getDurationUs", "()J", "getHasAudio", "()Z", "getRotation", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ValidatedCapture {
    private final long durationUs;
    private final File file;
    private final boolean hasAudio;
    private final int height;
    private final int rotation;
    private final String sceneId;
    private final String sha256;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component2, reason: from getter */
    public final File getFile() {
        return this.file;
    }

    /* renamed from: component3, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component4, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component5, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component6, reason: from getter */
    public final long getDurationUs() {
        return this.durationUs;
    }

    /* renamed from: component7, reason: from getter */
    public final boolean getHasAudio() {
        return this.hasAudio;
    }

    /* renamed from: component8, reason: from getter */
    public final int getRotation() {
        return this.rotation;
    }

    public final ValidatedCapture copy(String sceneId, File file, String sha256, int width, int height, long durationUs, boolean hasAudio, int rotation) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(file, "file");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        return new ValidatedCapture(sceneId, file, sha256, width, height, durationUs, hasAudio, rotation);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ValidatedCapture)) {
            return false;
        }
        ValidatedCapture validatedCapture = (ValidatedCapture) other;
        return Intrinsics.areEqual(this.sceneId, validatedCapture.sceneId) && Intrinsics.areEqual(this.file, validatedCapture.file) && Intrinsics.areEqual(this.sha256, validatedCapture.sha256) && this.width == validatedCapture.width && this.height == validatedCapture.height && this.durationUs == validatedCapture.durationUs && this.hasAudio == validatedCapture.hasAudio && this.rotation == validatedCapture.rotation;
    }

    public int hashCode() {
        return (((((((((((((this.sceneId.hashCode() * 31) + this.file.hashCode()) * 31) + this.sha256.hashCode()) * 31) + this.width) * 31) + this.height) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationUs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.hasAudio)) * 31) + this.rotation;
    }

    public String toString() {
        return "ValidatedCapture(sceneId=" + this.sceneId + ", file=" + this.file + ", sha256=" + this.sha256 + ", width=" + this.width + ", height=" + this.height + ", durationUs=" + this.durationUs + ", hasAudio=" + this.hasAudio + ", rotation=" + this.rotation + ")";
    }

    public ValidatedCapture(String sceneId, File file, String sha256, int i, int i2, long j, boolean z, int i3) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(file, "file");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        this.sceneId = sceneId;
        this.file = file;
        this.sha256 = sha256;
        this.width = i;
        this.height = i2;
        this.durationUs = j;
        this.hasAudio = z;
        this.rotation = i3;
    }

    public /* synthetic */ ValidatedCapture(String str, File file, String str2, int i, int i2, long j, boolean z, int i3, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, file, str2, i, i2, j, z, (i4 & 128) != 0 ? 0 : i3);
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final File getFile() {
        return this.file;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final long getDurationUs() {
        return this.durationUs;
    }

    public final boolean getHasAudio() {
        return this.hasAudio;
    }

    public final int getRotation() {
        return this.rotation;
    }
}
