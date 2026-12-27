package com.vitrinevideo.engine.pkg;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplatePackageModels.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0004\b\u0007\u0010\bJ\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0006HÆ\u0003J'\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\r¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplateManifestFileEntry;", "", "relativePath", "", "sha256", "bytes", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;J)V", "getRelativePath", "()Ljava/lang/String;", "getSha256", "getBytes", "()J", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplateManifestFileEntry {
    private final long bytes;
    private final String relativePath;
    private final String sha256;

    public static /* synthetic */ TemplateManifestFileEntry copy$default(TemplateManifestFileEntry templateManifestFileEntry, String str, String str2, long j, int i, Object obj) {
        if ((i & 1) != 0) {
            str = templateManifestFileEntry.relativePath;
        }
        if ((i & 2) != 0) {
            str2 = templateManifestFileEntry.sha256;
        }
        if ((i & 4) != 0) {
            j = templateManifestFileEntry.bytes;
        }
        return templateManifestFileEntry.copy(str, str2, j);
    }

    /* renamed from: component1, reason: from getter */
    public final String getRelativePath() {
        return this.relativePath;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component3, reason: from getter */
    public final long getBytes() {
        return this.bytes;
    }

    public final TemplateManifestFileEntry copy(String relativePath, String sha256, long bytes) {
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        return new TemplateManifestFileEntry(relativePath, sha256, bytes);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateManifestFileEntry)) {
            return false;
        }
        TemplateManifestFileEntry templateManifestFileEntry = (TemplateManifestFileEntry) other;
        return Intrinsics.areEqual(this.relativePath, templateManifestFileEntry.relativePath) && Intrinsics.areEqual(this.sha256, templateManifestFileEntry.sha256) && this.bytes == templateManifestFileEntry.bytes;
    }

    public int hashCode() {
        return (((this.relativePath.hashCode() * 31) + this.sha256.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.bytes);
    }

    public String toString() {
        return "TemplateManifestFileEntry(relativePath=" + this.relativePath + ", sha256=" + this.sha256 + ", bytes=" + this.bytes + ")";
    }

    public TemplateManifestFileEntry(String relativePath, String sha256, long j) {
        Intrinsics.checkNotNullParameter(relativePath, "relativePath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        this.relativePath = relativePath;
        this.sha256 = sha256;
        this.bytes = j;
    }

    public final String getRelativePath() {
        return this.relativePath;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final long getBytes() {
        return this.bytes;
    }
}
