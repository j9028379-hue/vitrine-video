package com.vitrinevideo.engine.api;

import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\b\n\u0002\b\u0010\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BU\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\u0003¢\u0006\u0004\b\r\u0010\u000eJ\u0006\u0010\u001b\u001a\u00020\u001cJ\u0006\u0010\u001d\u001a\u00020\u001cJ\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\t\u0010!\u001a\u00020\u0003HÆ\u0003J\t\u0010\"\u001a\u00020\u0003HÆ\u0003J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\u0010\u0010%\u001a\u0004\u0018\u00010\u000bHÆ\u0003¢\u0006\u0002\u0010\u0018J\u000b\u0010&\u001a\u0004\u0018\u00010\u0003HÆ\u0003Jl\u0010'\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00032\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u0003HÆ\u0001¢\u0006\u0002\u0010(J\u0013\u0010)\u001a\u00020*2\b\u0010+\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010,\u001a\u00020\u000bHÖ\u0001J\t\u0010-\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0010R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0010R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0010R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0010R\u0015\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\n\n\u0002\u0010\u0019\u001a\u0004\b\u0017\u0010\u0018R\u0013\u0010\f\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0010¨\u0006."}, d2 = {"Lcom/vitrinevideo/engine/api/RenderResult;", "", NotificationCompat.CATEGORY_STATUS, "", "templateId", "templateVersion", "runId", "outputFileName", "outputPath", "sha256", "musicId", "", "musicCredit", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;)V", "getStatus", "()Ljava/lang/String;", "getTemplateId", "getTemplateVersion", "getRunId", "getOutputFileName", "getOutputPath", "getSha256", "getMusicId", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getMusicCredit", "toJson", "Lorg/json/JSONObject;", "toSchemaResultJson", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;)Lcom/vitrinevideo/engine/api/RenderResult;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderResult {
    private final String musicCredit;
    private final Integer musicId;
    private final String outputFileName;
    private final String outputPath;
    private final String runId;
    private final String sha256;
    private final String status;
    private final String templateId;
    private final String templateVersion;

    /* renamed from: component1, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component3, reason: from getter */
    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    /* renamed from: component4, reason: from getter */
    public final String getRunId() {
        return this.runId;
    }

    /* renamed from: component5, reason: from getter */
    public final String getOutputFileName() {
        return this.outputFileName;
    }

    /* renamed from: component6, reason: from getter */
    public final String getOutputPath() {
        return this.outputPath;
    }

    /* renamed from: component7, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component8, reason: from getter */
    public final Integer getMusicId() {
        return this.musicId;
    }

    /* renamed from: component9, reason: from getter */
    public final String getMusicCredit() {
        return this.musicCredit;
    }

    public final RenderResult copy(String status, String templateId, String templateVersion, String runId, String outputFileName, String outputPath, String sha256, Integer musicId, String musicCredit) {
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(runId, "runId");
        Intrinsics.checkNotNullParameter(outputFileName, "outputFileName");
        Intrinsics.checkNotNullParameter(outputPath, "outputPath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        return new RenderResult(status, templateId, templateVersion, runId, outputFileName, outputPath, sha256, musicId, musicCredit);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderResult)) {
            return false;
        }
        RenderResult renderResult = (RenderResult) other;
        return Intrinsics.areEqual(this.status, renderResult.status) && Intrinsics.areEqual(this.templateId, renderResult.templateId) && Intrinsics.areEqual(this.templateVersion, renderResult.templateVersion) && Intrinsics.areEqual(this.runId, renderResult.runId) && Intrinsics.areEqual(this.outputFileName, renderResult.outputFileName) && Intrinsics.areEqual(this.outputPath, renderResult.outputPath) && Intrinsics.areEqual(this.sha256, renderResult.sha256) && Intrinsics.areEqual(this.musicId, renderResult.musicId) && Intrinsics.areEqual(this.musicCredit, renderResult.musicCredit);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((this.status.hashCode() * 31) + this.templateId.hashCode()) * 31) + this.templateVersion.hashCode()) * 31) + this.runId.hashCode()) * 31) + this.outputFileName.hashCode()) * 31) + this.outputPath.hashCode()) * 31) + this.sha256.hashCode()) * 31;
        Integer num = this.musicId;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        String str = this.musicCredit;
        return iHashCode2 + (str != null ? str.hashCode() : 0);
    }

    public String toString() {
        return "RenderResult(status=" + this.status + ", templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", runId=" + this.runId + ", outputFileName=" + this.outputFileName + ", outputPath=" + this.outputPath + ", sha256=" + this.sha256 + ", musicId=" + this.musicId + ", musicCredit=" + this.musicCredit + ")";
    }

    public RenderResult(String status, String templateId, String templateVersion, String runId, String outputFileName, String outputPath, String sha256, Integer num, String str) {
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(runId, "runId");
        Intrinsics.checkNotNullParameter(outputFileName, "outputFileName");
        Intrinsics.checkNotNullParameter(outputPath, "outputPath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        this.status = status;
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.runId = runId;
        this.outputFileName = outputFileName;
        this.outputPath = outputPath;
        this.sha256 = sha256;
        this.musicId = num;
        this.musicCredit = str;
    }

    public /* synthetic */ RenderResult(String str, String str2, String str3, String str4, String str5, String str6, String str7, Integer num, String str8, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? "COMPLETED" : str, str2, str3, str4, str5, str6, str7, num, str8);
    }

    public final String getStatus() {
        return this.status;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    public final String getRunId() {
        return this.runId;
    }

    public final String getOutputFileName() {
        return this.outputFileName;
    }

    public final String getOutputPath() {
        return this.outputPath;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final Integer getMusicId() {
        return this.musicId;
    }

    public final String getMusicCredit() {
        return this.musicCredit;
    }

    public final JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, this.status);
        jSONObject.put("template_id", this.templateId);
        jSONObject.put("template_version", this.templateVersion);
        jSONObject.put("run_id", this.runId);
        jSONObject.put("output", this.outputFileName);
        jSONObject.put("output_path", this.outputPath);
        jSONObject.put("sha256", this.sha256);
        Integer num = this.musicId;
        if (num != null) {
            jSONObject.put("music_id", num.intValue());
        }
        String str = this.musicCredit;
        if (str != null) {
            jSONObject.put("music_credit", str);
        }
        return jSONObject;
    }

    public final JSONObject toSchemaResultJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(NotificationCompat.CATEGORY_STATUS, this.status);
        jSONObject.put("template_id", this.templateId);
        jSONObject.put("run_id", this.runId);
        jSONObject.put("sha256", this.sha256);
        jSONObject.put("output", this.outputFileName);
        Integer num = this.musicId;
        if (num != null) {
            jSONObject.put("music_id", num.intValue());
        }
        return jSONObject;
    }
}
