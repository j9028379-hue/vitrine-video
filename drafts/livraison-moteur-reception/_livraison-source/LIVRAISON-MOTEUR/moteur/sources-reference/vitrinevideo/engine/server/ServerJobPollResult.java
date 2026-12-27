package com.vitrinevideo.engine.server;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b#\b\u0086\b\u0018\u0000 -2\u00020\u0001:\u0001-B[\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0003¢\u0006\u0004\b\u000f\u0010\u0010J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0005HÆ\u0003J\t\u0010!\u001a\u00020\u0007HÆ\u0003J\t\u0010\"\u001a\u00020\tHÆ\u0003J\u0010\u0010#\u001a\u0004\u0018\u00010\u000bHÆ\u0003¢\u0006\u0002\u0010\u001aJ\u000b\u0010$\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010%\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010&\u001a\u0004\u0018\u00010\u0003HÆ\u0003Jf\u0010'\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0003HÆ\u0001¢\u0006\u0002\u0010(J\u0013\u0010)\u001a\u00020\t2\b\u0010*\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010+\u001a\u00020\u000bHÖ\u0001J\t\u0010,\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0015\u0010\n\u001a\u0004\u0018\u00010\u000b¢\u0006\n\n\u0002\u0010\u001b\u001a\u0004\b\u0019\u0010\u001aR\u0013\u0010\f\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0012R\u0013\u0010\r\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0012R\u0013\u0010\u000e\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0012¨\u0006."}, d2 = {"Lcom/vitrinevideo/engine/server/ServerJobPollResult;", "", "jobId", "", NotificationCompat.CATEGORY_STATUS, "Lcom/vitrinevideo/engine/server/ServerJobStatus;", "mode", "Lcom/vitrinevideo/engine/server/RenderJobMode;", "dedupCacheHit", "", "musicId", "", "sha256", "downloadUrl", "errorMessage", "<init>", "(Ljava/lang/String;Lcom/vitrinevideo/engine/server/ServerJobStatus;Lcom/vitrinevideo/engine/server/RenderJobMode;ZLjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getJobId", "()Ljava/lang/String;", "getStatus", "()Lcom/vitrinevideo/engine/server/ServerJobStatus;", "getMode", "()Lcom/vitrinevideo/engine/server/RenderJobMode;", "getDedupCacheHit", "()Z", "getMusicId", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getSha256", "getDownloadUrl", "getErrorMessage", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "(Ljava/lang/String;Lcom/vitrinevideo/engine/server/ServerJobStatus;Lcom/vitrinevideo/engine/server/RenderJobMode;ZLjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lcom/vitrinevideo/engine/server/ServerJobPollResult;", "equals", "other", "hashCode", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ServerJobPollResult {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean dedupCacheHit;
    private final String downloadUrl;
    private final String errorMessage;
    private final String jobId;
    private final RenderJobMode mode;
    private final Integer musicId;
    private final String sha256;
    private final ServerJobStatus status;

    /* renamed from: component1, reason: from getter */
    public final String getJobId() {
        return this.jobId;
    }

    /* renamed from: component2, reason: from getter */
    public final ServerJobStatus getStatus() {
        return this.status;
    }

    /* renamed from: component3, reason: from getter */
    public final RenderJobMode getMode() {
        return this.mode;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getDedupCacheHit() {
        return this.dedupCacheHit;
    }

    /* renamed from: component5, reason: from getter */
    public final Integer getMusicId() {
        return this.musicId;
    }

    /* renamed from: component6, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component7, reason: from getter */
    public final String getDownloadUrl() {
        return this.downloadUrl;
    }

    /* renamed from: component8, reason: from getter */
    public final String getErrorMessage() {
        return this.errorMessage;
    }

    public final ServerJobPollResult copy(String jobId, ServerJobStatus status, RenderJobMode mode, boolean dedupCacheHit, Integer musicId, String sha256, String downloadUrl, String errorMessage) {
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(mode, "mode");
        return new ServerJobPollResult(jobId, status, mode, dedupCacheHit, musicId, sha256, downloadUrl, errorMessage);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ServerJobPollResult)) {
            return false;
        }
        ServerJobPollResult serverJobPollResult = (ServerJobPollResult) other;
        return Intrinsics.areEqual(this.jobId, serverJobPollResult.jobId) && this.status == serverJobPollResult.status && this.mode == serverJobPollResult.mode && this.dedupCacheHit == serverJobPollResult.dedupCacheHit && Intrinsics.areEqual(this.musicId, serverJobPollResult.musicId) && Intrinsics.areEqual(this.sha256, serverJobPollResult.sha256) && Intrinsics.areEqual(this.downloadUrl, serverJobPollResult.downloadUrl) && Intrinsics.areEqual(this.errorMessage, serverJobPollResult.errorMessage);
    }

    public int hashCode() {
        int iHashCode = ((((((this.jobId.hashCode() * 31) + this.status.hashCode()) * 31) + this.mode.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.dedupCacheHit)) * 31;
        Integer num = this.musicId;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        String str = this.sha256;
        int iHashCode3 = (iHashCode2 + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.downloadUrl;
        int iHashCode4 = (iHashCode3 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.errorMessage;
        return iHashCode4 + (str3 != null ? str3.hashCode() : 0);
    }

    public String toString() {
        return "ServerJobPollResult(jobId=" + this.jobId + ", status=" + this.status + ", mode=" + this.mode + ", dedupCacheHit=" + this.dedupCacheHit + ", musicId=" + this.musicId + ", sha256=" + this.sha256 + ", downloadUrl=" + this.downloadUrl + ", errorMessage=" + this.errorMessage + ")";
    }

    public ServerJobPollResult(String jobId, ServerJobStatus status, RenderJobMode mode, boolean z, Integer num, String str, String str2, String str3) {
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(mode, "mode");
        this.jobId = jobId;
        this.status = status;
        this.mode = mode;
        this.dedupCacheHit = z;
        this.musicId = num;
        this.sha256 = str;
        this.downloadUrl = str2;
        this.errorMessage = str3;
    }

    public final String getJobId() {
        return this.jobId;
    }

    public final ServerJobStatus getStatus() {
        return this.status;
    }

    public /* synthetic */ ServerJobPollResult(String str, ServerJobStatus serverJobStatus, RenderJobMode renderJobMode, boolean z, Integer num, String str2, String str3, String str4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, serverJobStatus, (i & 4) != 0 ? RenderJobMode.FINAL_EXPORT : renderJobMode, (i & 8) != 0 ? false : z, (i & 16) != 0 ? null : num, (i & 32) != 0 ? null : str2, (i & 64) != 0 ? null : str3, (i & 128) != 0 ? null : str4);
    }

    public final RenderJobMode getMode() {
        return this.mode;
    }

    public final boolean getDedupCacheHit() {
        return this.dedupCacheHit;
    }

    public final Integer getMusicId() {
        return this.musicId;
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final String getDownloadUrl() {
        return this.downloadUrl;
    }

    public final String getErrorMessage() {
        return this.errorMessage;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/ServerJobPollResult$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/ServerJobPollResult;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final ServerJobPollResult fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            String string = jSONObject.getString("job_id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = jSONObject.getString(NotificationCompat.CATEGORY_STATUS);
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            ServerJobStatus serverJobStatusValueOf = ServerJobStatus.valueOf(string2);
            RenderJobMode renderJobModeFromWire = RenderJobMode.INSTANCE.fromWire(jSONObject.optString("mode", "final_export"));
            boolean zOptBoolean = jSONObject.optBoolean("dedup_cache_hit", false);
            Integer numValueOf = jSONObject.isNull("music_id") ? null : Integer.valueOf(jSONObject.optInt("music_id"));
            String strOptString = jSONObject.optString("sha256", "");
            Intrinsics.checkNotNull(strOptString);
            String str = strOptString.length() > 0 ? strOptString : null;
            String strOptString2 = jSONObject.optString("download_url", "");
            Intrinsics.checkNotNull(strOptString2);
            String str2 = strOptString2.length() > 0 ? strOptString2 : null;
            String strOptString3 = jSONObject.optString("error_message", "");
            Intrinsics.checkNotNull(strOptString3);
            if (strOptString3.length() <= 0) {
                strOptString3 = null;
            }
            return new ServerJobPollResult(string, serverJobStatusValueOf, renderJobModeFromWire, zOptBoolean, numValueOf, str, str2, strOptString3);
        }
    }
}
