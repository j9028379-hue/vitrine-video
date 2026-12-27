package com.vitrinevideo.engine.pkg;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplatePackageModels.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0003JA\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0001J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\u001dHÖ\u0001J\t\u0010\u001e\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\rR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\rR\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u001f"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplatePackageManifest;", "", "schemaVersion", "", "packageId", "version", "generatedAt", "files", "", "Lcom/vitrinevideo/engine/pkg/TemplateManifestFileEntry;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "getSchemaVersion", "()Ljava/lang/String;", "getPackageId", "getVersion", "getGeneratedAt", "getFiles", "()Ljava/util/List;", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplatePackageManifest {
    private final List<TemplateManifestFileEntry> files;
    private final String generatedAt;
    private final String packageId;
    private final String schemaVersion;
    private final String version;

    public static /* synthetic */ TemplatePackageManifest copy$default(TemplatePackageManifest templatePackageManifest, String str, String str2, String str3, String str4, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            str = templatePackageManifest.schemaVersion;
        }
        if ((i & 2) != 0) {
            str2 = templatePackageManifest.packageId;
        }
        String str5 = str2;
        if ((i & 4) != 0) {
            str3 = templatePackageManifest.version;
        }
        String str6 = str3;
        if ((i & 8) != 0) {
            str4 = templatePackageManifest.generatedAt;
        }
        String str7 = str4;
        if ((i & 16) != 0) {
            list = templatePackageManifest.files;
        }
        return templatePackageManifest.copy(str, str5, str6, str7, list);
    }

    /* renamed from: component1, reason: from getter */
    public final String getSchemaVersion() {
        return this.schemaVersion;
    }

    /* renamed from: component2, reason: from getter */
    public final String getPackageId() {
        return this.packageId;
    }

    /* renamed from: component3, reason: from getter */
    public final String getVersion() {
        return this.version;
    }

    /* renamed from: component4, reason: from getter */
    public final String getGeneratedAt() {
        return this.generatedAt;
    }

    public final List<TemplateManifestFileEntry> component5() {
        return this.files;
    }

    public final TemplatePackageManifest copy(String schemaVersion, String packageId, String version, String generatedAt, List<TemplateManifestFileEntry> files) {
        Intrinsics.checkNotNullParameter(schemaVersion, "schemaVersion");
        Intrinsics.checkNotNullParameter(packageId, "packageId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(generatedAt, "generatedAt");
        Intrinsics.checkNotNullParameter(files, "files");
        return new TemplatePackageManifest(schemaVersion, packageId, version, generatedAt, files);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplatePackageManifest)) {
            return false;
        }
        TemplatePackageManifest templatePackageManifest = (TemplatePackageManifest) other;
        return Intrinsics.areEqual(this.schemaVersion, templatePackageManifest.schemaVersion) && Intrinsics.areEqual(this.packageId, templatePackageManifest.packageId) && Intrinsics.areEqual(this.version, templatePackageManifest.version) && Intrinsics.areEqual(this.generatedAt, templatePackageManifest.generatedAt) && Intrinsics.areEqual(this.files, templatePackageManifest.files);
    }

    public int hashCode() {
        return (((((((this.schemaVersion.hashCode() * 31) + this.packageId.hashCode()) * 31) + this.version.hashCode()) * 31) + this.generatedAt.hashCode()) * 31) + this.files.hashCode();
    }

    public String toString() {
        return "TemplatePackageManifest(schemaVersion=" + this.schemaVersion + ", packageId=" + this.packageId + ", version=" + this.version + ", generatedAt=" + this.generatedAt + ", files=" + this.files + ")";
    }

    public TemplatePackageManifest(String schemaVersion, String packageId, String version, String generatedAt, List<TemplateManifestFileEntry> files) {
        Intrinsics.checkNotNullParameter(schemaVersion, "schemaVersion");
        Intrinsics.checkNotNullParameter(packageId, "packageId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(generatedAt, "generatedAt");
        Intrinsics.checkNotNullParameter(files, "files");
        this.schemaVersion = schemaVersion;
        this.packageId = packageId;
        this.version = version;
        this.generatedAt = generatedAt;
        this.files = files;
    }

    public final String getSchemaVersion() {
        return this.schemaVersion;
    }

    public final String getPackageId() {
        return this.packageId;
    }

    public final String getVersion() {
        return this.version;
    }

    public final String getGeneratedAt() {
        return this.generatedAt;
    }

    public final List<TemplateManifestFileEntry> getFiles() {
        return this.files;
    }
}
