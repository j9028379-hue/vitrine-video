package com.vitrinevideo.engine.server;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\b\u0086\b\u0018\u0000 &2\u00020\u0001:\u0001&BK\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0006\u0012\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\b\u001a\u00020\t\u0012\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\f0\u000b¢\u0006\u0004\b\r\u0010\u000eJ\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0006HÆ\u0003J\u000b\u0010\u001c\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\tHÆ\u0003J\u0015\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\f0\u000bHÆ\u0003JS\u0010\u001f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\b\u001a\u00020\t2\u0014\b\u0002\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\f0\u000bHÆ\u0001J\u0013\u0010 \u001a\u00020!2\b\u0010\"\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010#\u001a\u00020$HÖ\u0001J\t\u0010%\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0010R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u001d\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\f0\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018¨\u0006'"}, d2 = {"Lcom/vitrinevideo/engine/server/CreateSessionResponse;", "", "jobId", "", "sessionId", "mode", "Lcom/vitrinevideo/engine/server/RenderJobMode;", "previewSessionId", "maxSceneBytes", "", "uploadTargets", "", "Lcom/vitrinevideo/engine/server/SceneUploadTarget;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/server/RenderJobMode;Ljava/lang/String;JLjava/util/Map;)V", "getJobId", "()Ljava/lang/String;", "getSessionId", "getMode", "()Lcom/vitrinevideo/engine/server/RenderJobMode;", "getPreviewSessionId", "getMaxSceneBytes", "()J", "getUploadTargets", "()Ljava/util/Map;", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CreateSessionResponse {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String jobId;
    private final long maxSceneBytes;
    private final RenderJobMode mode;
    private final String previewSessionId;
    private final String sessionId;
    private final Map<String, SceneUploadTarget> uploadTargets;

    public static /* synthetic */ CreateSessionResponse copy$default(CreateSessionResponse createSessionResponse, String str, String str2, RenderJobMode renderJobMode, String str3, long j, Map map, int i, Object obj) {
        if ((i & 1) != 0) {
            str = createSessionResponse.jobId;
        }
        if ((i & 2) != 0) {
            str2 = createSessionResponse.sessionId;
        }
        String str4 = str2;
        if ((i & 4) != 0) {
            renderJobMode = createSessionResponse.mode;
        }
        RenderJobMode renderJobMode2 = renderJobMode;
        if ((i & 8) != 0) {
            str3 = createSessionResponse.previewSessionId;
        }
        String str5 = str3;
        if ((i & 16) != 0) {
            j = createSessionResponse.maxSceneBytes;
        }
        long j2 = j;
        if ((i & 32) != 0) {
            map = createSessionResponse.uploadTargets;
        }
        return createSessionResponse.copy(str, str4, renderJobMode2, str5, j2, map);
    }

    /* renamed from: component1, reason: from getter */
    public final String getJobId() {
        return this.jobId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSessionId() {
        return this.sessionId;
    }

    /* renamed from: component3, reason: from getter */
    public final RenderJobMode getMode() {
        return this.mode;
    }

    /* renamed from: component4, reason: from getter */
    public final String getPreviewSessionId() {
        return this.previewSessionId;
    }

    /* renamed from: component5, reason: from getter */
    public final long getMaxSceneBytes() {
        return this.maxSceneBytes;
    }

    public final Map<String, SceneUploadTarget> component6() {
        return this.uploadTargets;
    }

    public final CreateSessionResponse copy(String jobId, String sessionId, RenderJobMode mode, String previewSessionId, long maxSceneBytes, Map<String, SceneUploadTarget> uploadTargets) {
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(uploadTargets, "uploadTargets");
        return new CreateSessionResponse(jobId, sessionId, mode, previewSessionId, maxSceneBytes, uploadTargets);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CreateSessionResponse)) {
            return false;
        }
        CreateSessionResponse createSessionResponse = (CreateSessionResponse) other;
        return Intrinsics.areEqual(this.jobId, createSessionResponse.jobId) && Intrinsics.areEqual(this.sessionId, createSessionResponse.sessionId) && this.mode == createSessionResponse.mode && Intrinsics.areEqual(this.previewSessionId, createSessionResponse.previewSessionId) && this.maxSceneBytes == createSessionResponse.maxSceneBytes && Intrinsics.areEqual(this.uploadTargets, createSessionResponse.uploadTargets);
    }

    public int hashCode() {
        int iHashCode = ((((this.jobId.hashCode() * 31) + this.sessionId.hashCode()) * 31) + this.mode.hashCode()) * 31;
        String str = this.previewSessionId;
        return ((((iHashCode + (str == null ? 0 : str.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.maxSceneBytes)) * 31) + this.uploadTargets.hashCode();
    }

    public String toString() {
        return "CreateSessionResponse(jobId=" + this.jobId + ", sessionId=" + this.sessionId + ", mode=" + this.mode + ", previewSessionId=" + this.previewSessionId + ", maxSceneBytes=" + this.maxSceneBytes + ", uploadTargets=" + this.uploadTargets + ")";
    }

    public CreateSessionResponse(String jobId, String sessionId, RenderJobMode mode, String str, long j, Map<String, SceneUploadTarget> uploadTargets) {
        Intrinsics.checkNotNullParameter(jobId, "jobId");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(uploadTargets, "uploadTargets");
        this.jobId = jobId;
        this.sessionId = sessionId;
        this.mode = mode;
        this.previewSessionId = str;
        this.maxSceneBytes = j;
        this.uploadTargets = uploadTargets;
    }

    public final String getJobId() {
        return this.jobId;
    }

    public final String getSessionId() {
        return this.sessionId;
    }

    public /* synthetic */ CreateSessionResponse(String str, String str2, RenderJobMode renderJobMode, String str3, long j, Map map, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, (i & 4) != 0 ? RenderJobMode.FINAL_EXPORT : renderJobMode, (i & 8) != 0 ? null : str3, (i & 16) != 0 ? 26214400L : j, map);
    }

    public final RenderJobMode getMode() {
        return this.mode;
    }

    public final String getPreviewSessionId() {
        return this.previewSessionId;
    }

    public final long getMaxSceneBytes() {
        return this.maxSceneBytes;
    }

    public final Map<String, SceneUploadTarget> getUploadTargets() {
        return this.uploadTargets;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/CreateSessionResponse$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/CreateSessionResponse;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final CreateSessionResponse fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            JSONObject jSONObject2 = jSONObject.getJSONObject("upload_urls");
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            Iterator<String> itKeys = jSONObject2.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                JSONObject jSONObject3 = jSONObject2.getJSONObject(next);
                Intrinsics.checkNotNull(next);
                String string = jSONObject3.getString("r2_key");
                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                String string2 = jSONObject3.getString("put_url");
                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                linkedHashMap.put(next, new SceneUploadTarget(next, string, string2));
            }
            String string3 = jSONObject.getString("job_id");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String string4 = jSONObject.getString("session_id");
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            RenderJobMode renderJobModeFromWire = RenderJobMode.INSTANCE.fromWire(jSONObject.optString("mode", "final_export"));
            String strOptString = jSONObject.optString("preview_session_id", "");
            Intrinsics.checkNotNull(strOptString);
            if (strOptString.length() <= 0) {
                strOptString = null;
            }
            return new CreateSessionResponse(string3, string4, renderJobModeFromWire, strOptString, jSONObject.optLong("max_scene_bytes", 26214400L), linkedHashMap);
        }
    }
}
