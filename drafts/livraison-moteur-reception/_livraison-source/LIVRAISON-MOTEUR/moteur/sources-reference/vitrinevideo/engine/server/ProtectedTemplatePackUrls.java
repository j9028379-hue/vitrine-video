package com.vitrinevideo.engine.server;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0019\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\b\u0018\u0000 \"2\u00020\u0001:\u0001\"BC\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\u0004\b\n\u0010\u000bJ\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u0017\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u001a\u001a\u0004\u0018\u00010\u0003HÆ\u0003JS\u0010\u001b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u0003HÆ\u0001J\u0013\u0010\u001c\u001a\u00020\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001f\u001a\u00020 HÖ\u0001J\t\u0010!\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\rR\u0013\u0010\u0006\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\rR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\rR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\rR\u0013\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\r¨\u0006#"}, d2 = {"Lcom/vitrinevideo/engine/server/ProtectedTemplatePackUrls;", "", "templateId", "", "templateVersion", "partitionJsonUrl", "audioProfileJsonUrl", "fontUrl", "fontRelPath", "guideJsonUrl", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getTemplateId", "()Ljava/lang/String;", "getTemplateVersion", "getPartitionJsonUrl", "getAudioProfileJsonUrl", "getFontUrl", "getFontRelPath", "getGuideJsonUrl", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ProtectedTemplatePackUrls {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String audioProfileJsonUrl;
    private final String fontRelPath;
    private final String fontUrl;
    private final String guideJsonUrl;
    private final String partitionJsonUrl;
    private final String templateId;
    private final String templateVersion;

    public static /* synthetic */ ProtectedTemplatePackUrls copy$default(ProtectedTemplatePackUrls protectedTemplatePackUrls, String str, String str2, String str3, String str4, String str5, String str6, String str7, int i, Object obj) {
        if ((i & 1) != 0) {
            str = protectedTemplatePackUrls.templateId;
        }
        if ((i & 2) != 0) {
            str2 = protectedTemplatePackUrls.templateVersion;
        }
        String str8 = str2;
        if ((i & 4) != 0) {
            str3 = protectedTemplatePackUrls.partitionJsonUrl;
        }
        String str9 = str3;
        if ((i & 8) != 0) {
            str4 = protectedTemplatePackUrls.audioProfileJsonUrl;
        }
        String str10 = str4;
        if ((i & 16) != 0) {
            str5 = protectedTemplatePackUrls.fontUrl;
        }
        String str11 = str5;
        if ((i & 32) != 0) {
            str6 = protectedTemplatePackUrls.fontRelPath;
        }
        String str12 = str6;
        if ((i & 64) != 0) {
            str7 = protectedTemplatePackUrls.guideJsonUrl;
        }
        return protectedTemplatePackUrls.copy(str, str8, str9, str10, str11, str12, str7);
    }

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    /* renamed from: component3, reason: from getter */
    public final String getPartitionJsonUrl() {
        return this.partitionJsonUrl;
    }

    /* renamed from: component4, reason: from getter */
    public final String getAudioProfileJsonUrl() {
        return this.audioProfileJsonUrl;
    }

    /* renamed from: component5, reason: from getter */
    public final String getFontUrl() {
        return this.fontUrl;
    }

    /* renamed from: component6, reason: from getter */
    public final String getFontRelPath() {
        return this.fontRelPath;
    }

    /* renamed from: component7, reason: from getter */
    public final String getGuideJsonUrl() {
        return this.guideJsonUrl;
    }

    public final ProtectedTemplatePackUrls copy(String templateId, String templateVersion, String partitionJsonUrl, String audioProfileJsonUrl, String fontUrl, String fontRelPath, String guideJsonUrl) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonUrl, "partitionJsonUrl");
        Intrinsics.checkNotNullParameter(fontUrl, "fontUrl");
        Intrinsics.checkNotNullParameter(fontRelPath, "fontRelPath");
        return new ProtectedTemplatePackUrls(templateId, templateVersion, partitionJsonUrl, audioProfileJsonUrl, fontUrl, fontRelPath, guideJsonUrl);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ProtectedTemplatePackUrls)) {
            return false;
        }
        ProtectedTemplatePackUrls protectedTemplatePackUrls = (ProtectedTemplatePackUrls) other;
        return Intrinsics.areEqual(this.templateId, protectedTemplatePackUrls.templateId) && Intrinsics.areEqual(this.templateVersion, protectedTemplatePackUrls.templateVersion) && Intrinsics.areEqual(this.partitionJsonUrl, protectedTemplatePackUrls.partitionJsonUrl) && Intrinsics.areEqual(this.audioProfileJsonUrl, protectedTemplatePackUrls.audioProfileJsonUrl) && Intrinsics.areEqual(this.fontUrl, protectedTemplatePackUrls.fontUrl) && Intrinsics.areEqual(this.fontRelPath, protectedTemplatePackUrls.fontRelPath) && Intrinsics.areEqual(this.guideJsonUrl, protectedTemplatePackUrls.guideJsonUrl);
    }

    public int hashCode() {
        int iHashCode = ((((this.templateId.hashCode() * 31) + this.templateVersion.hashCode()) * 31) + this.partitionJsonUrl.hashCode()) * 31;
        String str = this.audioProfileJsonUrl;
        int iHashCode2 = (((((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + this.fontUrl.hashCode()) * 31) + this.fontRelPath.hashCode()) * 31;
        String str2 = this.guideJsonUrl;
        return iHashCode2 + (str2 != null ? str2.hashCode() : 0);
    }

    public String toString() {
        return "ProtectedTemplatePackUrls(templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", partitionJsonUrl=" + this.partitionJsonUrl + ", audioProfileJsonUrl=" + this.audioProfileJsonUrl + ", fontUrl=" + this.fontUrl + ", fontRelPath=" + this.fontRelPath + ", guideJsonUrl=" + this.guideJsonUrl + ")";
    }

    public ProtectedTemplatePackUrls(String templateId, String templateVersion, String partitionJsonUrl, String str, String fontUrl, String fontRelPath, String str2) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonUrl, "partitionJsonUrl");
        Intrinsics.checkNotNullParameter(fontUrl, "fontUrl");
        Intrinsics.checkNotNullParameter(fontRelPath, "fontRelPath");
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.partitionJsonUrl = partitionJsonUrl;
        this.audioProfileJsonUrl = str;
        this.fontUrl = fontUrl;
        this.fontRelPath = fontRelPath;
        this.guideJsonUrl = str2;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    public final String getPartitionJsonUrl() {
        return this.partitionJsonUrl;
    }

    public final String getAudioProfileJsonUrl() {
        return this.audioProfileJsonUrl;
    }

    public final String getFontUrl() {
        return this.fontUrl;
    }

    public final String getFontRelPath() {
        return this.fontRelPath;
    }

    public final String getGuideJsonUrl() {
        return this.guideJsonUrl;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/ProtectedTemplatePackUrls$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/ProtectedTemplatePackUrls;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final ProtectedTemplatePackUrls fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            JSONObject jSONObject2 = jSONObject.getJSONObject("urls");
            String string = jSONObject.getString("template_id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = jSONObject.getString("template_version");
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            String string3 = jSONObject2.getString("partition_json");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String strOptString = jSONObject2.optString("audio_profile_json", "");
            Intrinsics.checkNotNull(strOptString);
            String str = strOptString.length() > 0 ? strOptString : null;
            String string4 = jSONObject2.getString("font_url");
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            String string5 = jSONObject2.getString("font_rel_path");
            Intrinsics.checkNotNullExpressionValue(string5, "getString(...)");
            String strOptString2 = jSONObject2.optString("guide_json", "");
            Intrinsics.checkNotNull(strOptString2);
            return new ProtectedTemplatePackUrls(string, string2, string3, str, string4, string5, strOptString2.length() > 0 ? strOptString2 : null);
        }
    }
}
