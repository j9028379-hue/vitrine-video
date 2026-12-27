package com.vitrinevideo.engine.pkg;

import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec;
import com.vitrinevideo.engine.form.RenderJobSchemaConstraints;
import com.vitrinevideo.engine.form.TemplateFormSpec;
import com.vitrinevideo.engine.interpreter.AudioProfileSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import java.io.File;
import java.io.IOException;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* compiled from: TemplatePackageModels.kt */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u001d\n\u0002\u0010\u000e\n\u0002\b\u001c\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0099\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011\u0012\u0006\u0010\u0012\u001a\u00020\u0013\u0012\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015\u0012\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018\u0012\b\u0010\u0019\u001a\u0004\u0018\u00010\u001a\u0012\b\u0010\u001b\u001a\u0004\u0018\u00010\u001c¢\u0006\u0004\b\u001d\u0010\u001eJ\u000e\u0010C\u001a\u00020\u00032\u0006\u0010D\u001a\u00020:J\t\u0010E\u001a\u00020\u0003HÆ\u0003J\t\u0010F\u001a\u00020\u0003HÆ\u0003J\t\u0010G\u001a\u00020\u0003HÆ\u0003J\u000b\u0010H\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010I\u001a\u00020\u0003HÆ\u0003J\t\u0010J\u001a\u00020\u0003HÆ\u0003J\u000b\u0010K\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010L\u001a\u00020\u000bHÆ\u0003J\t\u0010M\u001a\u00020\rHÆ\u0003J\t\u0010N\u001a\u00020\u000fHÆ\u0003J\u000b\u0010O\u001a\u0004\u0018\u00010\u0011HÆ\u0003J\t\u0010P\u001a\u00020\u0013HÆ\u0003J\u000f\u0010Q\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015HÆ\u0003J\u000b\u0010R\u001a\u0004\u0018\u00010\u0018HÆ\u0003J\u000b\u0010S\u001a\u0004\u0018\u00010\u001aHÆ\u0003J\u000b\u0010T\u001a\u0004\u0018\u00010\u001cHÆ\u0003J»\u0001\u0010U\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\r2\b\b\u0002\u0010\u000e\u001a\u00020\u000f2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\b\u0002\u0010\u0012\u001a\u00020\u00132\u000e\b\u0002\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u00152\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u00182\n\b\u0002\u0010\u0019\u001a\u0004\u0018\u00010\u001a2\n\b\u0002\u0010\u001b\u001a\u0004\u0018\u00010\u001cHÆ\u0001J\u0013\u0010V\u001a\u00020W2\b\u0010X\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010Y\u001a\u00020ZHÖ\u0001J\t\u0010[\u001a\u00020:HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010 R\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b#\u0010 R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010 R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010 R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b&\u0010 R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b'\u0010(R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b)\u0010*R\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b+\u0010,R\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u0011¢\u0006\b\n\u0000\u001a\u0004\b-\u0010.R\u0011\u0010\u0012\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b/\u00100R\u0017\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00160\u0015¢\u0006\b\n\u0000\u001a\u0004\b1\u00102R\u0013\u0010\u0017\u001a\u0004\u0018\u00010\u0018¢\u0006\b\n\u0000\u001a\u0004\b3\u00104R\u0013\u0010\u0019\u001a\u0004\u0018\u00010\u001a¢\u0006\b\n\u0000\u001a\u0004\b5\u00106R\u0013\u0010\u001b\u001a\u0004\u0018\u00010\u001c¢\u0006\b\n\u0000\u001a\u0004\b7\u00108R\u0011\u00109\u001a\u00020:8F¢\u0006\u0006\u001a\u0004\b;\u0010<R\u0011\u0010=\u001a\u00020:8F¢\u0006\u0006\u001a\u0004\b>\u0010<R\u0011\u0010?\u001a\u00020:8F¢\u0006\u0006\u001a\u0004\b@\u0010<R\u0011\u0010A\u001a\u00020:8F¢\u0006\u0006\u001a\u0004\bB\u0010<¨\u0006\\"}, d2 = {"Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "", "packageDir", "Ljava/io/File;", "manifestFile", "partitionFile", "audioProfileFile", "formFile", "captureGuideFile", "jobSchemaFile", "manifest", "Lcom/vitrinevideo/engine/pkg/TemplatePackageManifest;", "catalogueEntry", "Lcom/vitrinevideo/engine/pkg/TemplateCatalogueEntry;", "renderPlan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "audioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "formSpec", "Lcom/vitrinevideo/engine/form/TemplateFormSpec;", "captureGuides", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureGuideSpec;", "jobSchemaConstraints", "Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;", "templateSchemaJson", "Lorg/json/JSONObject;", "approvalSummary", "Lcom/vitrinevideo/engine/pkg/TemplateApprovalSummary;", "<init>", "(Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Lcom/vitrinevideo/engine/pkg/TemplatePackageManifest;Lcom/vitrinevideo/engine/pkg/TemplateCatalogueEntry;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;Lcom/vitrinevideo/engine/form/TemplateFormSpec;Ljava/util/List;Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;Lorg/json/JSONObject;Lcom/vitrinevideo/engine/pkg/TemplateApprovalSummary;)V", "getPackageDir", "()Ljava/io/File;", "getManifestFile", "getPartitionFile", "getAudioProfileFile", "getFormFile", "getCaptureGuideFile", "getJobSchemaFile", "getManifest", "()Lcom/vitrinevideo/engine/pkg/TemplatePackageManifest;", "getCatalogueEntry", "()Lcom/vitrinevideo/engine/pkg/TemplateCatalogueEntry;", "getRenderPlan", "()Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "getAudioProfile", "()Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "getFormSpec", "()Lcom/vitrinevideo/engine/form/TemplateFormSpec;", "getCaptureGuides", "()Ljava/util/List;", "getJobSchemaConstraints", "()Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;", "getTemplateSchemaJson", "()Lorg/json/JSONObject;", "getApprovalSummary", "()Lcom/vitrinevideo/engine/pkg/TemplateApprovalSummary;", "templateId", "", "getTemplateId", "()Ljava/lang/String;", "version", "getVersion", "sector", "getSector", "title", "getTitle", "resolvePackageRelative", "relPath", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class LoadedTemplatePackage {
    private final TemplateApprovalSummary approvalSummary;
    private final AudioProfileSpec audioProfile;
    private final File audioProfileFile;
    private final File captureGuideFile;
    private final List<SceneCaptureGuideSpec> captureGuides;
    private final TemplateCatalogueEntry catalogueEntry;
    private final File formFile;
    private final TemplateFormSpec formSpec;
    private final RenderJobSchemaConstraints jobSchemaConstraints;
    private final File jobSchemaFile;
    private final TemplatePackageManifest manifest;
    private final File manifestFile;
    private final File packageDir;
    private final File partitionFile;
    private final RenderPlan renderPlan;
    private final JSONObject templateSchemaJson;

    /* renamed from: component1, reason: from getter */
    public final File getPackageDir() {
        return this.packageDir;
    }

    /* renamed from: component10, reason: from getter */
    public final RenderPlan getRenderPlan() {
        return this.renderPlan;
    }

    /* renamed from: component11, reason: from getter */
    public final AudioProfileSpec getAudioProfile() {
        return this.audioProfile;
    }

    /* renamed from: component12, reason: from getter */
    public final TemplateFormSpec getFormSpec() {
        return this.formSpec;
    }

    public final List<SceneCaptureGuideSpec> component13() {
        return this.captureGuides;
    }

    /* renamed from: component14, reason: from getter */
    public final RenderJobSchemaConstraints getJobSchemaConstraints() {
        return this.jobSchemaConstraints;
    }

    /* renamed from: component15, reason: from getter */
    public final JSONObject getTemplateSchemaJson() {
        return this.templateSchemaJson;
    }

    /* renamed from: component16, reason: from getter */
    public final TemplateApprovalSummary getApprovalSummary() {
        return this.approvalSummary;
    }

    /* renamed from: component2, reason: from getter */
    public final File getManifestFile() {
        return this.manifestFile;
    }

    /* renamed from: component3, reason: from getter */
    public final File getPartitionFile() {
        return this.partitionFile;
    }

    /* renamed from: component4, reason: from getter */
    public final File getAudioProfileFile() {
        return this.audioProfileFile;
    }

    /* renamed from: component5, reason: from getter */
    public final File getFormFile() {
        return this.formFile;
    }

    /* renamed from: component6, reason: from getter */
    public final File getCaptureGuideFile() {
        return this.captureGuideFile;
    }

    /* renamed from: component7, reason: from getter */
    public final File getJobSchemaFile() {
        return this.jobSchemaFile;
    }

    /* renamed from: component8, reason: from getter */
    public final TemplatePackageManifest getManifest() {
        return this.manifest;
    }

    /* renamed from: component9, reason: from getter */
    public final TemplateCatalogueEntry getCatalogueEntry() {
        return this.catalogueEntry;
    }

    public final LoadedTemplatePackage copy(File packageDir, File manifestFile, File partitionFile, File audioProfileFile, File formFile, File captureGuideFile, File jobSchemaFile, TemplatePackageManifest manifest, TemplateCatalogueEntry catalogueEntry, RenderPlan renderPlan, AudioProfileSpec audioProfile, TemplateFormSpec formSpec, List<SceneCaptureGuideSpec> captureGuides, RenderJobSchemaConstraints jobSchemaConstraints, JSONObject templateSchemaJson, TemplateApprovalSummary approvalSummary) {
        Intrinsics.checkNotNullParameter(packageDir, "packageDir");
        Intrinsics.checkNotNullParameter(manifestFile, "manifestFile");
        Intrinsics.checkNotNullParameter(partitionFile, "partitionFile");
        Intrinsics.checkNotNullParameter(formFile, "formFile");
        Intrinsics.checkNotNullParameter(captureGuideFile, "captureGuideFile");
        Intrinsics.checkNotNullParameter(manifest, "manifest");
        Intrinsics.checkNotNullParameter(catalogueEntry, "catalogueEntry");
        Intrinsics.checkNotNullParameter(renderPlan, "renderPlan");
        Intrinsics.checkNotNullParameter(formSpec, "formSpec");
        Intrinsics.checkNotNullParameter(captureGuides, "captureGuides");
        return new LoadedTemplatePackage(packageDir, manifestFile, partitionFile, audioProfileFile, formFile, captureGuideFile, jobSchemaFile, manifest, catalogueEntry, renderPlan, audioProfile, formSpec, captureGuides, jobSchemaConstraints, templateSchemaJson, approvalSummary);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LoadedTemplatePackage)) {
            return false;
        }
        LoadedTemplatePackage loadedTemplatePackage = (LoadedTemplatePackage) other;
        return Intrinsics.areEqual(this.packageDir, loadedTemplatePackage.packageDir) && Intrinsics.areEqual(this.manifestFile, loadedTemplatePackage.manifestFile) && Intrinsics.areEqual(this.partitionFile, loadedTemplatePackage.partitionFile) && Intrinsics.areEqual(this.audioProfileFile, loadedTemplatePackage.audioProfileFile) && Intrinsics.areEqual(this.formFile, loadedTemplatePackage.formFile) && Intrinsics.areEqual(this.captureGuideFile, loadedTemplatePackage.captureGuideFile) && Intrinsics.areEqual(this.jobSchemaFile, loadedTemplatePackage.jobSchemaFile) && Intrinsics.areEqual(this.manifest, loadedTemplatePackage.manifest) && Intrinsics.areEqual(this.catalogueEntry, loadedTemplatePackage.catalogueEntry) && Intrinsics.areEqual(this.renderPlan, loadedTemplatePackage.renderPlan) && Intrinsics.areEqual(this.audioProfile, loadedTemplatePackage.audioProfile) && Intrinsics.areEqual(this.formSpec, loadedTemplatePackage.formSpec) && Intrinsics.areEqual(this.captureGuides, loadedTemplatePackage.captureGuides) && Intrinsics.areEqual(this.jobSchemaConstraints, loadedTemplatePackage.jobSchemaConstraints) && Intrinsics.areEqual(this.templateSchemaJson, loadedTemplatePackage.templateSchemaJson) && Intrinsics.areEqual(this.approvalSummary, loadedTemplatePackage.approvalSummary);
    }

    public int hashCode() {
        int iHashCode = ((((this.packageDir.hashCode() * 31) + this.manifestFile.hashCode()) * 31) + this.partitionFile.hashCode()) * 31;
        File file = this.audioProfileFile;
        int iHashCode2 = (((((iHashCode + (file == null ? 0 : file.hashCode())) * 31) + this.formFile.hashCode()) * 31) + this.captureGuideFile.hashCode()) * 31;
        File file2 = this.jobSchemaFile;
        int iHashCode3 = (((((((iHashCode2 + (file2 == null ? 0 : file2.hashCode())) * 31) + this.manifest.hashCode()) * 31) + this.catalogueEntry.hashCode()) * 31) + this.renderPlan.hashCode()) * 31;
        AudioProfileSpec audioProfileSpec = this.audioProfile;
        int iHashCode4 = (((((iHashCode3 + (audioProfileSpec == null ? 0 : audioProfileSpec.hashCode())) * 31) + this.formSpec.hashCode()) * 31) + this.captureGuides.hashCode()) * 31;
        RenderJobSchemaConstraints renderJobSchemaConstraints = this.jobSchemaConstraints;
        int iHashCode5 = (iHashCode4 + (renderJobSchemaConstraints == null ? 0 : renderJobSchemaConstraints.hashCode())) * 31;
        JSONObject jSONObject = this.templateSchemaJson;
        int iHashCode6 = (iHashCode5 + (jSONObject == null ? 0 : jSONObject.hashCode())) * 31;
        TemplateApprovalSummary templateApprovalSummary = this.approvalSummary;
        return iHashCode6 + (templateApprovalSummary != null ? templateApprovalSummary.hashCode() : 0);
    }

    public String toString() {
        return "LoadedTemplatePackage(packageDir=" + this.packageDir + ", manifestFile=" + this.manifestFile + ", partitionFile=" + this.partitionFile + ", audioProfileFile=" + this.audioProfileFile + ", formFile=" + this.formFile + ", captureGuideFile=" + this.captureGuideFile + ", jobSchemaFile=" + this.jobSchemaFile + ", manifest=" + this.manifest + ", catalogueEntry=" + this.catalogueEntry + ", renderPlan=" + this.renderPlan + ", audioProfile=" + this.audioProfile + ", formSpec=" + this.formSpec + ", captureGuides=" + this.captureGuides + ", jobSchemaConstraints=" + this.jobSchemaConstraints + ", templateSchemaJson=" + this.templateSchemaJson + ", approvalSummary=" + this.approvalSummary + ")";
    }

    public LoadedTemplatePackage(File packageDir, File manifestFile, File partitionFile, File file, File formFile, File captureGuideFile, File file2, TemplatePackageManifest manifest, TemplateCatalogueEntry catalogueEntry, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec, TemplateFormSpec formSpec, List<SceneCaptureGuideSpec> captureGuides, RenderJobSchemaConstraints renderJobSchemaConstraints, JSONObject jSONObject, TemplateApprovalSummary templateApprovalSummary) {
        Intrinsics.checkNotNullParameter(packageDir, "packageDir");
        Intrinsics.checkNotNullParameter(manifestFile, "manifestFile");
        Intrinsics.checkNotNullParameter(partitionFile, "partitionFile");
        Intrinsics.checkNotNullParameter(formFile, "formFile");
        Intrinsics.checkNotNullParameter(captureGuideFile, "captureGuideFile");
        Intrinsics.checkNotNullParameter(manifest, "manifest");
        Intrinsics.checkNotNullParameter(catalogueEntry, "catalogueEntry");
        Intrinsics.checkNotNullParameter(renderPlan, "renderPlan");
        Intrinsics.checkNotNullParameter(formSpec, "formSpec");
        Intrinsics.checkNotNullParameter(captureGuides, "captureGuides");
        this.packageDir = packageDir;
        this.manifestFile = manifestFile;
        this.partitionFile = partitionFile;
        this.audioProfileFile = file;
        this.formFile = formFile;
        this.captureGuideFile = captureGuideFile;
        this.jobSchemaFile = file2;
        this.manifest = manifest;
        this.catalogueEntry = catalogueEntry;
        this.renderPlan = renderPlan;
        this.audioProfile = audioProfileSpec;
        this.formSpec = formSpec;
        this.captureGuides = captureGuides;
        this.jobSchemaConstraints = renderJobSchemaConstraints;
        this.templateSchemaJson = jSONObject;
        this.approvalSummary = templateApprovalSummary;
    }

    public final File getPackageDir() {
        return this.packageDir;
    }

    public final File getManifestFile() {
        return this.manifestFile;
    }

    public final File getPartitionFile() {
        return this.partitionFile;
    }

    public final File getAudioProfileFile() {
        return this.audioProfileFile;
    }

    public final File getFormFile() {
        return this.formFile;
    }

    public final File getCaptureGuideFile() {
        return this.captureGuideFile;
    }

    public final File getJobSchemaFile() {
        return this.jobSchemaFile;
    }

    public final TemplatePackageManifest getManifest() {
        return this.manifest;
    }

    public final TemplateCatalogueEntry getCatalogueEntry() {
        return this.catalogueEntry;
    }

    public final RenderPlan getRenderPlan() {
        return this.renderPlan;
    }

    public final AudioProfileSpec getAudioProfile() {
        return this.audioProfile;
    }

    public final TemplateFormSpec getFormSpec() {
        return this.formSpec;
    }

    public final List<SceneCaptureGuideSpec> getCaptureGuides() {
        return this.captureGuides;
    }

    public final RenderJobSchemaConstraints getJobSchemaConstraints() {
        return this.jobSchemaConstraints;
    }

    public final JSONObject getTemplateSchemaJson() {
        return this.templateSchemaJson;
    }

    public final TemplateApprovalSummary getApprovalSummary() {
        return this.approvalSummary;
    }

    public final String getTemplateId() {
        return this.catalogueEntry.getTemplateId();
    }

    public final String getVersion() {
        return this.catalogueEntry.getVersion();
    }

    public final String getSector() {
        return this.catalogueEntry.getSector();
    }

    public final String getTitle() {
        return this.catalogueEntry.getTitle();
    }

    public final File resolvePackageRelative(String relPath) throws IOException {
        Intrinsics.checkNotNullParameter(relPath, "relPath");
        if (new File(relPath).isAbsolute() || StringsKt.contains$default((CharSequence) relPath, (CharSequence) "..", false, 2, (Object) null)) {
            throw new TemplatePackageException("UNSAFE_PATH", "Chemin hors paquet interdit: " + relPath);
        }
        File canonicalFile = this.packageDir.getCanonicalFile();
        File canonicalFile2 = new File(canonicalFile, relPath).getCanonicalFile();
        String path = canonicalFile.getPath();
        Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
        String str = StringsKt.trimEnd(path, File.separatorChar) + File.separatorChar;
        if (!Intrinsics.areEqual(canonicalFile2.getPath(), canonicalFile.getPath())) {
            String path2 = canonicalFile2.getPath();
            Intrinsics.checkNotNullExpressionValue(path2, "getPath(...)");
            if (!StringsKt.startsWith$default(path2, str, false, 2, (Object) null)) {
                throw new TemplatePackageException("UNSAFE_PATH", "Évasion de répertoire interdite: " + relPath);
            }
        }
        Intrinsics.checkNotNull(canonicalFile2);
        return canonicalFile2;
    }
}
