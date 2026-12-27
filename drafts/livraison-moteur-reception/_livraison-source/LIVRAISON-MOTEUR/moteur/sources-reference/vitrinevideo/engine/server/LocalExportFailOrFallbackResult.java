package com.vitrinevideo.engine.server;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0015\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\b\u0018\u0000 #2\u00020\u0001:\u0001#BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\u0003\u0012\u0014\b\u0002\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000b0\n¢\u0006\u0004\b\f\u0010\rJ\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0019\u001a\u00020\u0006HÆ\u0003J\u000b\u0010\u001a\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010\u001b\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0015\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000b0\nHÆ\u0003JU\u0010\u001d\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\u00032\u0014\b\u0002\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000b0\nHÆ\u0001J\u0013\u0010\u001e\u001a\u00020\u00062\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010 \u001a\u00020!HÖ\u0001J\t\u0010\"\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000fR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000fR\u0013\u0010\b\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u000fR\u001d\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u000b0\n¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016¨\u0006$"}, d2 = {"Lcom/vitrinevideo/engine/server/LocalExportFailOrFallbackResult;", "", "exportId", "", NotificationCompat.CATEGORY_STATUS, "refunded", "", "fallbackJobId", "fallbackSessionId", "uploadTargets", "", "Lcom/vitrinevideo/engine/server/SceneUploadTarget;", "<init>", "(Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V", "getExportId", "()Ljava/lang/String;", "getStatus", "getRefunded", "()Z", "getFallbackJobId", "getFallbackSessionId", "getUploadTargets", "()Ljava/util/Map;", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class LocalExportFailOrFallbackResult {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String exportId;
    private final String fallbackJobId;
    private final String fallbackSessionId;
    private final boolean refunded;
    private final String status;
    private final Map<String, SceneUploadTarget> uploadTargets;

    public static /* synthetic */ LocalExportFailOrFallbackResult copy$default(LocalExportFailOrFallbackResult localExportFailOrFallbackResult, String str, String str2, boolean z, String str3, String str4, Map map, int i, Object obj) {
        if ((i & 1) != 0) {
            str = localExportFailOrFallbackResult.exportId;
        }
        if ((i & 2) != 0) {
            str2 = localExportFailOrFallbackResult.status;
        }
        String str5 = str2;
        if ((i & 4) != 0) {
            z = localExportFailOrFallbackResult.refunded;
        }
        boolean z2 = z;
        if ((i & 8) != 0) {
            str3 = localExportFailOrFallbackResult.fallbackJobId;
        }
        String str6 = str3;
        if ((i & 16) != 0) {
            str4 = localExportFailOrFallbackResult.fallbackSessionId;
        }
        String str7 = str4;
        if ((i & 32) != 0) {
            map = localExportFailOrFallbackResult.uploadTargets;
        }
        return localExportFailOrFallbackResult.copy(str, str5, z2, str6, str7, map);
    }

    /* renamed from: component1, reason: from getter */
    public final String getExportId() {
        return this.exportId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component3, reason: from getter */
    public final boolean getRefunded() {
        return this.refunded;
    }

    /* renamed from: component4, reason: from getter */
    public final String getFallbackJobId() {
        return this.fallbackJobId;
    }

    /* renamed from: component5, reason: from getter */
    public final String getFallbackSessionId() {
        return this.fallbackSessionId;
    }

    public final Map<String, SceneUploadTarget> component6() {
        return this.uploadTargets;
    }

    public final LocalExportFailOrFallbackResult copy(String exportId, String status, boolean refunded, String fallbackJobId, String fallbackSessionId, Map<String, SceneUploadTarget> uploadTargets) {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(uploadTargets, "uploadTargets");
        return new LocalExportFailOrFallbackResult(exportId, status, refunded, fallbackJobId, fallbackSessionId, uploadTargets);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LocalExportFailOrFallbackResult)) {
            return false;
        }
        LocalExportFailOrFallbackResult localExportFailOrFallbackResult = (LocalExportFailOrFallbackResult) other;
        return Intrinsics.areEqual(this.exportId, localExportFailOrFallbackResult.exportId) && Intrinsics.areEqual(this.status, localExportFailOrFallbackResult.status) && this.refunded == localExportFailOrFallbackResult.refunded && Intrinsics.areEqual(this.fallbackJobId, localExportFailOrFallbackResult.fallbackJobId) && Intrinsics.areEqual(this.fallbackSessionId, localExportFailOrFallbackResult.fallbackSessionId) && Intrinsics.areEqual(this.uploadTargets, localExportFailOrFallbackResult.uploadTargets);
    }

    public int hashCode() {
        int iHashCode = ((((this.exportId.hashCode() * 31) + this.status.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.refunded)) * 31;
        String str = this.fallbackJobId;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.fallbackSessionId;
        return ((iHashCode2 + (str2 != null ? str2.hashCode() : 0)) * 31) + this.uploadTargets.hashCode();
    }

    public String toString() {
        return "LocalExportFailOrFallbackResult(exportId=" + this.exportId + ", status=" + this.status + ", refunded=" + this.refunded + ", fallbackJobId=" + this.fallbackJobId + ", fallbackSessionId=" + this.fallbackSessionId + ", uploadTargets=" + this.uploadTargets + ")";
    }

    public LocalExportFailOrFallbackResult(String exportId, String status, boolean z, String str, String str2, Map<String, SceneUploadTarget> uploadTargets) {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(uploadTargets, "uploadTargets");
        this.exportId = exportId;
        this.status = status;
        this.refunded = z;
        this.fallbackJobId = str;
        this.fallbackSessionId = str2;
        this.uploadTargets = uploadTargets;
    }

    public final String getExportId() {
        return this.exportId;
    }

    public final String getStatus() {
        return this.status;
    }

    public final boolean getRefunded() {
        return this.refunded;
    }

    public final String getFallbackJobId() {
        return this.fallbackJobId;
    }

    public final String getFallbackSessionId() {
        return this.fallbackSessionId;
    }

    public /* synthetic */ LocalExportFailOrFallbackResult(String str, String str2, boolean z, String str3, String str4, Map map, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, z, (i & 8) != 0 ? null : str3, (i & 16) != 0 ? null : str4, (i & 32) != 0 ? MapsKt.emptyMap() : map);
    }

    public final Map<String, SceneUploadTarget> getUploadTargets() {
        return this.uploadTargets;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/LocalExportFailOrFallbackResult$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/LocalExportFailOrFallbackResult;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final LocalExportFailOrFallbackResult fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("upload_urls");
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            if (jSONObjectOptJSONObject != null) {
                Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    JSONObject jSONObject2 = jSONObjectOptJSONObject.getJSONObject(next);
                    Intrinsics.checkNotNull(next);
                    String string = jSONObject2.getString("r2_key");
                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                    String string2 = jSONObject2.getString("put_url");
                    Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                    linkedHashMap.put(next, new SceneUploadTarget(next, string, string2));
                }
            }
            String string3 = jSONObject.getString("export_id");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String string4 = jSONObject.getString(NotificationCompat.CATEGORY_STATUS);
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            boolean zOptBoolean = jSONObject.optBoolean("refunded", false);
            String strOptString = jSONObject.optString("fallback_job_id", "");
            Intrinsics.checkNotNull(strOptString);
            if (strOptString.length() <= 0) {
                strOptString = null;
            }
            String strOptString2 = jSONObject.optString("fallback_session_id", "");
            Intrinsics.checkNotNull(strOptString2);
            return new LocalExportFailOrFallbackResult(string3, string4, zOptBoolean, strOptString, strOptString2.length() > 0 ? strOptString2 : null, linkedHashMap);
        }
    }
}
