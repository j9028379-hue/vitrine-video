package com.vitrinevideo.engine.pkg;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplatePackageModels.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0006\n\u0002\b-\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0083\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\u0006\u0010\f\u001a\u00020\u0003\u0012\u0006\u0010\r\u001a\u00020\u0003\u0012\u0006\u0010\u000e\u001a\u00020\u0003\u0012\u0006\u0010\u000f\u001a\u00020\u0003\u0012\u0006\u0010\u0010\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0012\u001a\u00020\u0003¢\u0006\u0004\b\u0013\u0010\u0014J\t\u0010&\u001a\u00020\u0003HÆ\u0003J\t\u0010'\u001a\u00020\u0003HÆ\u0003J\t\u0010(\u001a\u00020\u0003HÆ\u0003J\t\u0010)\u001a\u00020\u0003HÆ\u0003J\t\u0010*\u001a\u00020\u0003HÆ\u0003J\t\u0010+\u001a\u00020\tHÆ\u0003J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0003HÆ\u0003J\t\u0010.\u001a\u00020\u0003HÆ\u0003J\t\u0010/\u001a\u00020\u0003HÆ\u0003J\t\u00100\u001a\u00020\u0003HÆ\u0003J\t\u00101\u001a\u00020\u0003HÆ\u0003J\t\u00102\u001a\u00020\u0003HÆ\u0003J\t\u00103\u001a\u00020\u0003HÆ\u0003J\t\u00104\u001a\u00020\u0003HÆ\u0003J\u009f\u0001\u00105\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u00032\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\u00032\b\b\u0002\u0010\r\u001a\u00020\u00032\b\b\u0002\u0010\u000e\u001a\u00020\u00032\b\b\u0002\u0010\u000f\u001a\u00020\u00032\b\b\u0002\u0010\u0010\u001a\u00020\u00032\b\b\u0002\u0010\u0011\u001a\u00020\u00032\b\b\u0002\u0010\u0012\u001a\u00020\u0003HÆ\u0001J\u0013\u00106\u001a\u0002072\b\u00108\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00109\u001a\u00020:HÖ\u0001J\t\u0010;\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0016R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0016R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0016R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0016R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0016R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0016R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0016R\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u0016R\u0011\u0010\u000e\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0016R\u0011\u0010\u000f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0016R\u0011\u0010\u0010\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\u0016R\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010\u0016R\u0011\u0010\u0012\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u0016¨\u0006<"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplateCatalogueEntry;", "", "templateId", "", "version", "title", "sector", NotificationCompat.CATEGORY_STATUS, "durationSec", "", "format", "contratRelPath", "audioRelPath", "formRelPath", "captureGuideRelPath", "jobSchemaRelPath", "validationRelPath", "templateSchemaRelPath", "renderResultSchemaRelPath", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getTemplateId", "()Ljava/lang/String;", "getVersion", "getTitle", "getSector", "getStatus", "getDurationSec", "()D", "getFormat", "getContratRelPath", "getAudioRelPath", "getFormRelPath", "getCaptureGuideRelPath", "getJobSchemaRelPath", "getValidationRelPath", "getTemplateSchemaRelPath", "getRenderResultSchemaRelPath", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplateCatalogueEntry {
    private final String audioRelPath;
    private final String captureGuideRelPath;
    private final String contratRelPath;
    private final double durationSec;
    private final String formRelPath;
    private final String format;
    private final String jobSchemaRelPath;
    private final String renderResultSchemaRelPath;
    private final String sector;
    private final String status;
    private final String templateId;
    private final String templateSchemaRelPath;
    private final String title;
    private final String validationRelPath;
    private final String version;

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component10, reason: from getter */
    public final String getFormRelPath() {
        return this.formRelPath;
    }

    /* renamed from: component11, reason: from getter */
    public final String getCaptureGuideRelPath() {
        return this.captureGuideRelPath;
    }

    /* renamed from: component12, reason: from getter */
    public final String getJobSchemaRelPath() {
        return this.jobSchemaRelPath;
    }

    /* renamed from: component13, reason: from getter */
    public final String getValidationRelPath() {
        return this.validationRelPath;
    }

    /* renamed from: component14, reason: from getter */
    public final String getTemplateSchemaRelPath() {
        return this.templateSchemaRelPath;
    }

    /* renamed from: component15, reason: from getter */
    public final String getRenderResultSchemaRelPath() {
        return this.renderResultSchemaRelPath;
    }

    /* renamed from: component2, reason: from getter */
    public final String getVersion() {
        return this.version;
    }

    /* renamed from: component3, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* renamed from: component4, reason: from getter */
    public final String getSector() {
        return this.sector;
    }

    /* renamed from: component5, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component6, reason: from getter */
    public final double getDurationSec() {
        return this.durationSec;
    }

    /* renamed from: component7, reason: from getter */
    public final String getFormat() {
        return this.format;
    }

    /* renamed from: component8, reason: from getter */
    public final String getContratRelPath() {
        return this.contratRelPath;
    }

    /* renamed from: component9, reason: from getter */
    public final String getAudioRelPath() {
        return this.audioRelPath;
    }

    public final TemplateCatalogueEntry copy(String templateId, String version, String title, String sector, String status, double durationSec, String format, String contratRelPath, String audioRelPath, String formRelPath, String captureGuideRelPath, String jobSchemaRelPath, String validationRelPath, String templateSchemaRelPath, String renderResultSchemaRelPath) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(sector, "sector");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(format, "format");
        Intrinsics.checkNotNullParameter(contratRelPath, "contratRelPath");
        Intrinsics.checkNotNullParameter(audioRelPath, "audioRelPath");
        Intrinsics.checkNotNullParameter(formRelPath, "formRelPath");
        Intrinsics.checkNotNullParameter(captureGuideRelPath, "captureGuideRelPath");
        Intrinsics.checkNotNullParameter(jobSchemaRelPath, "jobSchemaRelPath");
        Intrinsics.checkNotNullParameter(validationRelPath, "validationRelPath");
        Intrinsics.checkNotNullParameter(templateSchemaRelPath, "templateSchemaRelPath");
        Intrinsics.checkNotNullParameter(renderResultSchemaRelPath, "renderResultSchemaRelPath");
        return new TemplateCatalogueEntry(templateId, version, title, sector, status, durationSec, format, contratRelPath, audioRelPath, formRelPath, captureGuideRelPath, jobSchemaRelPath, validationRelPath, templateSchemaRelPath, renderResultSchemaRelPath);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateCatalogueEntry)) {
            return false;
        }
        TemplateCatalogueEntry templateCatalogueEntry = (TemplateCatalogueEntry) other;
        return Intrinsics.areEqual(this.templateId, templateCatalogueEntry.templateId) && Intrinsics.areEqual(this.version, templateCatalogueEntry.version) && Intrinsics.areEqual(this.title, templateCatalogueEntry.title) && Intrinsics.areEqual(this.sector, templateCatalogueEntry.sector) && Intrinsics.areEqual(this.status, templateCatalogueEntry.status) && Double.compare(this.durationSec, templateCatalogueEntry.durationSec) == 0 && Intrinsics.areEqual(this.format, templateCatalogueEntry.format) && Intrinsics.areEqual(this.contratRelPath, templateCatalogueEntry.contratRelPath) && Intrinsics.areEqual(this.audioRelPath, templateCatalogueEntry.audioRelPath) && Intrinsics.areEqual(this.formRelPath, templateCatalogueEntry.formRelPath) && Intrinsics.areEqual(this.captureGuideRelPath, templateCatalogueEntry.captureGuideRelPath) && Intrinsics.areEqual(this.jobSchemaRelPath, templateCatalogueEntry.jobSchemaRelPath) && Intrinsics.areEqual(this.validationRelPath, templateCatalogueEntry.validationRelPath) && Intrinsics.areEqual(this.templateSchemaRelPath, templateCatalogueEntry.templateSchemaRelPath) && Intrinsics.areEqual(this.renderResultSchemaRelPath, templateCatalogueEntry.renderResultSchemaRelPath);
    }

    public int hashCode() {
        return (((((((((((((((((((((((((((this.templateId.hashCode() * 31) + this.version.hashCode()) * 31) + this.title.hashCode()) * 31) + this.sector.hashCode()) * 31) + this.status.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationSec)) * 31) + this.format.hashCode()) * 31) + this.contratRelPath.hashCode()) * 31) + this.audioRelPath.hashCode()) * 31) + this.formRelPath.hashCode()) * 31) + this.captureGuideRelPath.hashCode()) * 31) + this.jobSchemaRelPath.hashCode()) * 31) + this.validationRelPath.hashCode()) * 31) + this.templateSchemaRelPath.hashCode()) * 31) + this.renderResultSchemaRelPath.hashCode();
    }

    public String toString() {
        return "TemplateCatalogueEntry(templateId=" + this.templateId + ", version=" + this.version + ", title=" + this.title + ", sector=" + this.sector + ", status=" + this.status + ", durationSec=" + this.durationSec + ", format=" + this.format + ", contratRelPath=" + this.contratRelPath + ", audioRelPath=" + this.audioRelPath + ", formRelPath=" + this.formRelPath + ", captureGuideRelPath=" + this.captureGuideRelPath + ", jobSchemaRelPath=" + this.jobSchemaRelPath + ", validationRelPath=" + this.validationRelPath + ", templateSchemaRelPath=" + this.templateSchemaRelPath + ", renderResultSchemaRelPath=" + this.renderResultSchemaRelPath + ")";
    }

    public TemplateCatalogueEntry(String templateId, String version, String title, String sector, String status, double d, String format, String contratRelPath, String audioRelPath, String formRelPath, String captureGuideRelPath, String jobSchemaRelPath, String validationRelPath, String templateSchemaRelPath, String renderResultSchemaRelPath) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(sector, "sector");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(format, "format");
        Intrinsics.checkNotNullParameter(contratRelPath, "contratRelPath");
        Intrinsics.checkNotNullParameter(audioRelPath, "audioRelPath");
        Intrinsics.checkNotNullParameter(formRelPath, "formRelPath");
        Intrinsics.checkNotNullParameter(captureGuideRelPath, "captureGuideRelPath");
        Intrinsics.checkNotNullParameter(jobSchemaRelPath, "jobSchemaRelPath");
        Intrinsics.checkNotNullParameter(validationRelPath, "validationRelPath");
        Intrinsics.checkNotNullParameter(templateSchemaRelPath, "templateSchemaRelPath");
        Intrinsics.checkNotNullParameter(renderResultSchemaRelPath, "renderResultSchemaRelPath");
        this.templateId = templateId;
        this.version = version;
        this.title = title;
        this.sector = sector;
        this.status = status;
        this.durationSec = d;
        this.format = format;
        this.contratRelPath = contratRelPath;
        this.audioRelPath = audioRelPath;
        this.formRelPath = formRelPath;
        this.captureGuideRelPath = captureGuideRelPath;
        this.jobSchemaRelPath = jobSchemaRelPath;
        this.validationRelPath = validationRelPath;
        this.templateSchemaRelPath = templateSchemaRelPath;
        this.renderResultSchemaRelPath = renderResultSchemaRelPath;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getVersion() {
        return this.version;
    }

    public final String getTitle() {
        return this.title;
    }

    public final String getSector() {
        return this.sector;
    }

    public final String getStatus() {
        return this.status;
    }

    public final double getDurationSec() {
        return this.durationSec;
    }

    public final String getFormat() {
        return this.format;
    }

    public final String getContratRelPath() {
        return this.contratRelPath;
    }

    public final String getAudioRelPath() {
        return this.audioRelPath;
    }

    public final String getFormRelPath() {
        return this.formRelPath;
    }

    public final String getCaptureGuideRelPath() {
        return this.captureGuideRelPath;
    }

    public final String getJobSchemaRelPath() {
        return this.jobSchemaRelPath;
    }

    public final String getValidationRelPath() {
        return this.validationRelPath;
    }

    public /* synthetic */ TemplateCatalogueEntry(String str, String str2, String str3, String str4, String str5, double d, String str6, String str7, String str8, String str9, String str10, String str11, String str12, String str13, String str14, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, str4, str5, d, str6, str7, str8, str9, str10, str11, str12, (i & 8192) != 0 ? "schemas/template.json" : str13, (i & 16384) != 0 ? "schemas/render-result.json" : str14);
    }

    public final String getTemplateSchemaRelPath() {
        return this.templateSchemaRelPath;
    }

    public final String getRenderResultSchemaRelPath() {
        return this.renderResultSchemaRelPath;
    }
}
