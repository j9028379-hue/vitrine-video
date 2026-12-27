package com.vitrinevideo.engine.server;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b!\b\u0086\b\u0018\u0000 -2\u00020\u0001:\u0001-BW\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\b\u0010\t\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u000b\u001a\u00020\b\u0012\b\b\u0002\u0010\f\u001a\u00020\r¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\t\u0010!\u001a\u00020\u0003HÆ\u0003J\u0010\u0010\"\u001a\u0004\u0018\u00010\bHÆ\u0003¢\u0006\u0002\u0010\u0016J\u000b\u0010#\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010$\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010%\u001a\u00020\bHÆ\u0003J\t\u0010&\u001a\u00020\rHÆ\u0003Jn\u0010'\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u000b\u001a\u00020\b2\b\b\u0002\u0010\f\u001a\u00020\rHÆ\u0001¢\u0006\u0002\u0010(J\u0013\u0010)\u001a\u00020\r2\b\u0010*\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010+\u001a\u00020\bHÖ\u0001J\t\u0010,\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0011R\u0015\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\n\n\u0002\u0010\u0017\u001a\u0004\b\u0015\u0010\u0016R\u0013\u0010\t\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0011R\u0013\u0010\n\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0011R\u0011\u0010\u000b\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001d¨\u0006."}, d2 = {"Lcom/vitrinevideo/engine/server/LocalExportAuthorization;", "", "exportId", "", "clientExportId", "exportLeaseHmac", "expiresAt", "musicId", "", "musicRelPath", "trackUrl", "creditsRemaining", "idempotentReplay", "", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;IZ)V", "getExportId", "()Ljava/lang/String;", "getClientExportId", "getExportLeaseHmac", "getExpiresAt", "getMusicId", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getMusicRelPath", "getTrackUrl", "getCreditsRemaining", "()I", "getIdempotentReplay", "()Z", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;IZ)Lcom/vitrinevideo/engine/server/LocalExportAuthorization;", "equals", "other", "hashCode", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class LocalExportAuthorization {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String clientExportId;
    private final int creditsRemaining;
    private final String expiresAt;
    private final String exportId;
    private final String exportLeaseHmac;
    private final boolean idempotentReplay;
    private final Integer musicId;
    private final String musicRelPath;
    private final String trackUrl;

    /* renamed from: component1, reason: from getter */
    public final String getExportId() {
        return this.exportId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getClientExportId() {
        return this.clientExportId;
    }

    /* renamed from: component3, reason: from getter */
    public final String getExportLeaseHmac() {
        return this.exportLeaseHmac;
    }

    /* renamed from: component4, reason: from getter */
    public final String getExpiresAt() {
        return this.expiresAt;
    }

    /* renamed from: component5, reason: from getter */
    public final Integer getMusicId() {
        return this.musicId;
    }

    /* renamed from: component6, reason: from getter */
    public final String getMusicRelPath() {
        return this.musicRelPath;
    }

    /* renamed from: component7, reason: from getter */
    public final String getTrackUrl() {
        return this.trackUrl;
    }

    /* renamed from: component8, reason: from getter */
    public final int getCreditsRemaining() {
        return this.creditsRemaining;
    }

    /* renamed from: component9, reason: from getter */
    public final boolean getIdempotentReplay() {
        return this.idempotentReplay;
    }

    public final LocalExportAuthorization copy(String exportId, String clientExportId, String exportLeaseHmac, String expiresAt, Integer musicId, String musicRelPath, String trackUrl, int creditsRemaining, boolean idempotentReplay) {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(clientExportId, "clientExportId");
        Intrinsics.checkNotNullParameter(exportLeaseHmac, "exportLeaseHmac");
        Intrinsics.checkNotNullParameter(expiresAt, "expiresAt");
        return new LocalExportAuthorization(exportId, clientExportId, exportLeaseHmac, expiresAt, musicId, musicRelPath, trackUrl, creditsRemaining, idempotentReplay);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LocalExportAuthorization)) {
            return false;
        }
        LocalExportAuthorization localExportAuthorization = (LocalExportAuthorization) other;
        return Intrinsics.areEqual(this.exportId, localExportAuthorization.exportId) && Intrinsics.areEqual(this.clientExportId, localExportAuthorization.clientExportId) && Intrinsics.areEqual(this.exportLeaseHmac, localExportAuthorization.exportLeaseHmac) && Intrinsics.areEqual(this.expiresAt, localExportAuthorization.expiresAt) && Intrinsics.areEqual(this.musicId, localExportAuthorization.musicId) && Intrinsics.areEqual(this.musicRelPath, localExportAuthorization.musicRelPath) && Intrinsics.areEqual(this.trackUrl, localExportAuthorization.trackUrl) && this.creditsRemaining == localExportAuthorization.creditsRemaining && this.idempotentReplay == localExportAuthorization.idempotentReplay;
    }

    public int hashCode() {
        int iHashCode = ((((((this.exportId.hashCode() * 31) + this.clientExportId.hashCode()) * 31) + this.exportLeaseHmac.hashCode()) * 31) + this.expiresAt.hashCode()) * 31;
        Integer num = this.musicId;
        int iHashCode2 = (iHashCode + (num == null ? 0 : num.hashCode())) * 31;
        String str = this.musicRelPath;
        int iHashCode3 = (iHashCode2 + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.trackUrl;
        return ((((iHashCode3 + (str2 != null ? str2.hashCode() : 0)) * 31) + this.creditsRemaining) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.idempotentReplay);
    }

    public String toString() {
        return "LocalExportAuthorization(exportId=" + this.exportId + ", clientExportId=" + this.clientExportId + ", exportLeaseHmac=" + this.exportLeaseHmac + ", expiresAt=" + this.expiresAt + ", musicId=" + this.musicId + ", musicRelPath=" + this.musicRelPath + ", trackUrl=" + this.trackUrl + ", creditsRemaining=" + this.creditsRemaining + ", idempotentReplay=" + this.idempotentReplay + ")";
    }

    public LocalExportAuthorization(String exportId, String clientExportId, String exportLeaseHmac, String expiresAt, Integer num, String str, String str2, int i, boolean z) {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(clientExportId, "clientExportId");
        Intrinsics.checkNotNullParameter(exportLeaseHmac, "exportLeaseHmac");
        Intrinsics.checkNotNullParameter(expiresAt, "expiresAt");
        this.exportId = exportId;
        this.clientExportId = clientExportId;
        this.exportLeaseHmac = exportLeaseHmac;
        this.expiresAt = expiresAt;
        this.musicId = num;
        this.musicRelPath = str;
        this.trackUrl = str2;
        this.creditsRemaining = i;
        this.idempotentReplay = z;
    }

    public /* synthetic */ LocalExportAuthorization(String str, String str2, String str3, String str4, Integer num, String str5, String str6, int i, boolean z, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, str4, num, str5, str6, i, (i2 & 256) != 0 ? false : z);
    }

    public final String getExportId() {
        return this.exportId;
    }

    public final String getClientExportId() {
        return this.clientExportId;
    }

    public final String getExportLeaseHmac() {
        return this.exportLeaseHmac;
    }

    public final String getExpiresAt() {
        return this.expiresAt;
    }

    public final Integer getMusicId() {
        return this.musicId;
    }

    public final String getMusicRelPath() {
        return this.musicRelPath;
    }

    public final String getTrackUrl() {
        return this.trackUrl;
    }

    public final int getCreditsRemaining() {
        return this.creditsRemaining;
    }

    public final boolean getIdempotentReplay() {
        return this.idempotentReplay;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/LocalExportAuthorization$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/LocalExportAuthorization;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final LocalExportAuthorization fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            String string = jSONObject.getString("export_id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = jSONObject.getString("client_export_id");
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            String string3 = jSONObject.getString("export_lease_hmac");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String strOptString = jSONObject.optString("expires_at", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            Integer numValueOf = jSONObject.isNull("music_id") ? null : Integer.valueOf(jSONObject.optInt("music_id"));
            String strOptString2 = jSONObject.optString("music_rel_path", "");
            Intrinsics.checkNotNull(strOptString2);
            if (strOptString2.length() <= 0) {
                strOptString2 = null;
            }
            String strOptString3 = jSONObject.optString("track_url", "");
            Intrinsics.checkNotNull(strOptString3);
            return new LocalExportAuthorization(string, string2, string3, strOptString, numValueOf, strOptString2, strOptString3.length() > 0 ? strOptString3 : null, jSONObject.optInt("credits_remaining", 0), jSONObject.optBoolean("idempotent", false));
        }
    }
}
