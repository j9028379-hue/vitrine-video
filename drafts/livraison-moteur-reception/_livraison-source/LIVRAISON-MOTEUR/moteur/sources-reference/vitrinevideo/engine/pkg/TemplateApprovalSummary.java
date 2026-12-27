package com.vitrinevideo.engine.pkg;

import androidx.core.app.NotificationCompat;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplatePackageModels.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0010\b\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B7\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u0016\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0003JC\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0001J\u0013\u0010\u0019\u001a\u00020\u001a2\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001c\u001a\u00020\tHÖ\u0001J\t\u0010\u001d\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\rR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\rR\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012¨\u0006\u001e"}, d2 = {"Lcom/vitrinevideo/engine/pkg/TemplateApprovalSummary;", "", "templateId", "", "version", NotificationCompat.CATEGORY_STATUS, "approvedResultSha256", "approvedMusicIds", "", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V", "getTemplateId", "()Ljava/lang/String;", "getVersion", "getStatus", "getApprovedResultSha256", "getApprovedMusicIds", "()Ljava/util/List;", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class TemplateApprovalSummary {
    private final List<Integer> approvedMusicIds;
    private final String approvedResultSha256;
    private final String status;
    private final String templateId;
    private final String version;

    public static /* synthetic */ TemplateApprovalSummary copy$default(TemplateApprovalSummary templateApprovalSummary, String str, String str2, String str3, String str4, List list, int i, Object obj) {
        if ((i & 1) != 0) {
            str = templateApprovalSummary.templateId;
        }
        if ((i & 2) != 0) {
            str2 = templateApprovalSummary.version;
        }
        String str5 = str2;
        if ((i & 4) != 0) {
            str3 = templateApprovalSummary.status;
        }
        String str6 = str3;
        if ((i & 8) != 0) {
            str4 = templateApprovalSummary.approvedResultSha256;
        }
        String str7 = str4;
        if ((i & 16) != 0) {
            list = templateApprovalSummary.approvedMusicIds;
        }
        return templateApprovalSummary.copy(str, str5, str6, str7, list);
    }

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getVersion() {
        return this.version;
    }

    /* renamed from: component3, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component4, reason: from getter */
    public final String getApprovedResultSha256() {
        return this.approvedResultSha256;
    }

    public final List<Integer> component5() {
        return this.approvedMusicIds;
    }

    public final TemplateApprovalSummary copy(String templateId, String version, String status, String approvedResultSha256, List<Integer> approvedMusicIds) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(approvedMusicIds, "approvedMusicIds");
        return new TemplateApprovalSummary(templateId, version, status, approvedResultSha256, approvedMusicIds);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemplateApprovalSummary)) {
            return false;
        }
        TemplateApprovalSummary templateApprovalSummary = (TemplateApprovalSummary) other;
        return Intrinsics.areEqual(this.templateId, templateApprovalSummary.templateId) && Intrinsics.areEqual(this.version, templateApprovalSummary.version) && Intrinsics.areEqual(this.status, templateApprovalSummary.status) && Intrinsics.areEqual(this.approvedResultSha256, templateApprovalSummary.approvedResultSha256) && Intrinsics.areEqual(this.approvedMusicIds, templateApprovalSummary.approvedMusicIds);
    }

    public int hashCode() {
        int iHashCode = ((((this.templateId.hashCode() * 31) + this.version.hashCode()) * 31) + this.status.hashCode()) * 31;
        String str = this.approvedResultSha256;
        return ((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.approvedMusicIds.hashCode();
    }

    public String toString() {
        return "TemplateApprovalSummary(templateId=" + this.templateId + ", version=" + this.version + ", status=" + this.status + ", approvedResultSha256=" + this.approvedResultSha256 + ", approvedMusicIds=" + this.approvedMusicIds + ")";
    }

    public TemplateApprovalSummary(String templateId, String version, String status, String str, List<Integer> approvedMusicIds) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(approvedMusicIds, "approvedMusicIds");
        this.templateId = templateId;
        this.version = version;
        this.status = status;
        this.approvedResultSha256 = str;
        this.approvedMusicIds = approvedMusicIds;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getVersion() {
        return this.version;
    }

    public final String getStatus() {
        return this.status;
    }

    public final String getApprovedResultSha256() {
        return this.approvedResultSha256;
    }

    public final List<Integer> getApprovedMusicIds() {
        return this.approvedMusicIds;
    }
}
