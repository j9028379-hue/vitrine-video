package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0018\n\u0002\u0018\u0002\n\u0002\b\u0015\b\u0086\b\u0018\u0000 ?2\u00020\u0001:\u0001?B\u007f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b\u0012\u0006\u0010\r\u001a\u00020\u000b\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u0012\b\b\u0002\u0010\u0010\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0012\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u000f\u0012\b\b\u0002\u0010\u0014\u001a\u00020\t¢\u0006\u0004\b\u0015\u0010\u0016J\u0006\u0010*\u001a\u00020+J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0003HÆ\u0003J\t\u0010.\u001a\u00020\u0003HÆ\u0003J\t\u0010/\u001a\u00020\u0003HÆ\u0003J\t\u00100\u001a\u00020\u0003HÆ\u0003J\t\u00101\u001a\u00020\tHÆ\u0003J\t\u00102\u001a\u00020\u000bHÆ\u0003J\t\u00103\u001a\u00020\u000bHÆ\u0003J\t\u00104\u001a\u00020\u000bHÆ\u0003J\t\u00105\u001a\u00020\u000fHÆ\u0003J\t\u00106\u001a\u00020\u0003HÆ\u0003J\t\u00107\u001a\u00020\u0012HÆ\u0003J\t\u00108\u001a\u00020\u000fHÆ\u0003J\t\u00109\u001a\u00020\tHÆ\u0003J\u0095\u0001\u0010:\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u000b2\b\b\u0002\u0010\r\u001a\u00020\u000b2\b\b\u0002\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\u00032\b\b\u0002\u0010\u0011\u001a\u00020\u00122\b\b\u0002\u0010\u0013\u001a\u00020\u000f2\b\b\u0002\u0010\u0014\u001a\u00020\tHÆ\u0001J\u0013\u0010;\u001a\u00020\u000f2\b\u0010<\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010=\u001a\u00020\u000bHÖ\u0001J\t\u0010>\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0018R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0018R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\r\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010 R\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b#\u0010$R\u0011\u0010\u0010\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010\u0018R\u0011\u0010\u0011\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0011\u0010\u0013\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b(\u0010$R\u0011\u0010\u0014\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001e¨\u0006@"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "", "sessionId", "", "templateId", "templateVersion", "sceneId", "localVideoPath", "durationUs", "", "width", "", "height", "rotation", "audioPresent", "", "sha256", "recordingStatus", "Lcom/vitrinevideo/engine/capture/SceneRecordingStatus;", "validatedByMerchant", "recordedAtEpochMs", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JIIIZLjava/lang/String;Lcom/vitrinevideo/engine/capture/SceneRecordingStatus;ZJ)V", "getSessionId", "()Ljava/lang/String;", "getTemplateId", "getTemplateVersion", "getSceneId", "getLocalVideoPath", "getDurationUs", "()J", "getWidth", "()I", "getHeight", "getRotation", "getAudioPresent", "()Z", "getSha256", "getRecordingStatus", "()Lcom/vitrinevideo/engine/capture/SceneRecordingStatus;", "getValidatedByMerchant", "getRecordedAtEpochMs", "toJson", "Lorg/json/JSONObject;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "copy", "equals", "other", "hashCode", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneCaptureDescriptor {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final boolean audioPresent;
    private final long durationUs;
    private final int height;
    private final String localVideoPath;
    private final long recordedAtEpochMs;
    private final SceneRecordingStatus recordingStatus;
    private final int rotation;
    private final String sceneId;
    private final String sessionId;
    private final String sha256;
    private final String templateId;
    private final String templateVersion;
    private final boolean validatedByMerchant;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getSessionId() {
        return this.sessionId;
    }

    /* renamed from: component10, reason: from getter */
    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    /* renamed from: component11, reason: from getter */
    public final String getSha256() {
        return this.sha256;
    }

    /* renamed from: component12, reason: from getter */
    public final SceneRecordingStatus getRecordingStatus() {
        return this.recordingStatus;
    }

    /* renamed from: component13, reason: from getter */
    public final boolean getValidatedByMerchant() {
        return this.validatedByMerchant;
    }

    /* renamed from: component14, reason: from getter */
    public final long getRecordedAtEpochMs() {
        return this.recordedAtEpochMs;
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
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component5, reason: from getter */
    public final String getLocalVideoPath() {
        return this.localVideoPath;
    }

    /* renamed from: component6, reason: from getter */
    public final long getDurationUs() {
        return this.durationUs;
    }

    /* renamed from: component7, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component8, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component9, reason: from getter */
    public final int getRotation() {
        return this.rotation;
    }

    public final SceneCaptureDescriptor copy(String sessionId, String templateId, String templateVersion, String sceneId, String localVideoPath, long durationUs, int width, int height, int rotation, boolean audioPresent, String sha256, SceneRecordingStatus recordingStatus, boolean validatedByMerchant, long recordedAtEpochMs) {
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(localVideoPath, "localVideoPath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(recordingStatus, "recordingStatus");
        return new SceneCaptureDescriptor(sessionId, templateId, templateVersion, sceneId, localVideoPath, durationUs, width, height, rotation, audioPresent, sha256, recordingStatus, validatedByMerchant, recordedAtEpochMs);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneCaptureDescriptor)) {
            return false;
        }
        SceneCaptureDescriptor sceneCaptureDescriptor = (SceneCaptureDescriptor) other;
        return Intrinsics.areEqual(this.sessionId, sceneCaptureDescriptor.sessionId) && Intrinsics.areEqual(this.templateId, sceneCaptureDescriptor.templateId) && Intrinsics.areEqual(this.templateVersion, sceneCaptureDescriptor.templateVersion) && Intrinsics.areEqual(this.sceneId, sceneCaptureDescriptor.sceneId) && Intrinsics.areEqual(this.localVideoPath, sceneCaptureDescriptor.localVideoPath) && this.durationUs == sceneCaptureDescriptor.durationUs && this.width == sceneCaptureDescriptor.width && this.height == sceneCaptureDescriptor.height && this.rotation == sceneCaptureDescriptor.rotation && this.audioPresent == sceneCaptureDescriptor.audioPresent && Intrinsics.areEqual(this.sha256, sceneCaptureDescriptor.sha256) && this.recordingStatus == sceneCaptureDescriptor.recordingStatus && this.validatedByMerchant == sceneCaptureDescriptor.validatedByMerchant && this.recordedAtEpochMs == sceneCaptureDescriptor.recordedAtEpochMs;
    }

    public int hashCode() {
        return (((((((((((((((((((((((((this.sessionId.hashCode() * 31) + this.templateId.hashCode()) * 31) + this.templateVersion.hashCode()) * 31) + this.sceneId.hashCode()) * 31) + this.localVideoPath.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationUs)) * 31) + this.width) * 31) + this.height) * 31) + this.rotation) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.audioPresent)) * 31) + this.sha256.hashCode()) * 31) + this.recordingStatus.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.validatedByMerchant)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.recordedAtEpochMs);
    }

    public String toString() {
        return "SceneCaptureDescriptor(sessionId=" + this.sessionId + ", templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", sceneId=" + this.sceneId + ", localVideoPath=" + this.localVideoPath + ", durationUs=" + this.durationUs + ", width=" + this.width + ", height=" + this.height + ", rotation=" + this.rotation + ", audioPresent=" + this.audioPresent + ", sha256=" + this.sha256 + ", recordingStatus=" + this.recordingStatus + ", validatedByMerchant=" + this.validatedByMerchant + ", recordedAtEpochMs=" + this.recordedAtEpochMs + ")";
    }

    public SceneCaptureDescriptor(String sessionId, String templateId, String templateVersion, String sceneId, String localVideoPath, long j, int i, int i2, int i3, boolean z, String sha256, SceneRecordingStatus recordingStatus, boolean z2, long j2) {
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(localVideoPath, "localVideoPath");
        Intrinsics.checkNotNullParameter(sha256, "sha256");
        Intrinsics.checkNotNullParameter(recordingStatus, "recordingStatus");
        this.sessionId = sessionId;
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.sceneId = sceneId;
        this.localVideoPath = localVideoPath;
        this.durationUs = j;
        this.width = i;
        this.height = i2;
        this.rotation = i3;
        this.audioPresent = z;
        this.sha256 = sha256;
        this.recordingStatus = recordingStatus;
        this.validatedByMerchant = z2;
        this.recordedAtEpochMs = j2;
    }

    public final String getSessionId() {
        return this.sessionId;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final String getLocalVideoPath() {
        return this.localVideoPath;
    }

    public final long getDurationUs() {
        return this.durationUs;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getRotation() {
        return this.rotation;
    }

    public final boolean getAudioPresent() {
        return this.audioPresent;
    }

    public /* synthetic */ SceneCaptureDescriptor(String str, String str2, String str3, String str4, String str5, long j, int i, int i2, int i3, boolean z, String str6, SceneRecordingStatus sceneRecordingStatus, boolean z2, long j2, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, str4, str5, j, i, i2, i3, z, (i4 & 1024) != 0 ? "" : str6, (i4 & 2048) != 0 ? SceneRecordingStatus.COMPLETED : sceneRecordingStatus, (i4 & 4096) != 0 ? true : z2, (i4 & 8192) != 0 ? 0L : j2);
    }

    public final String getSha256() {
        return this.sha256;
    }

    public final SceneRecordingStatus getRecordingStatus() {
        return this.recordingStatus;
    }

    public final boolean getValidatedByMerchant() {
        return this.validatedByMerchant;
    }

    public final long getRecordedAtEpochMs() {
        return this.recordedAtEpochMs;
    }

    public final JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("session_id", this.sessionId);
        jSONObject.put("template_id", this.templateId);
        jSONObject.put("template_version", this.templateVersion);
        jSONObject.put("scene_id", this.sceneId);
        jSONObject.put("local_video_path", this.localVideoPath);
        jSONObject.put("duration_us", this.durationUs);
        jSONObject.put("width", this.width);
        jSONObject.put("height", this.height);
        jSONObject.put("rotation", this.rotation);
        jSONObject.put("audio_present", this.audioPresent);
        if (this.sha256.length() > 0) {
            jSONObject.put("sha256", this.sha256);
        }
        jSONObject.put("recording_status", this.recordingStatus.name());
        jSONObject.put("validated_by_merchant", this.validatedByMerchant);
        jSONObject.put("recorded_at_epoch_ms", this.recordedAtEpochMs);
        return jSONObject;
    }

    /* compiled from: GuidedCaptureContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "json", "Lorg/json/JSONObject;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final SceneCaptureDescriptor fromJson(JSONObject json) throws JSONException {
            Object objM792constructorimpl;
            Intrinsics.checkNotNullParameter(json, "json");
            String string = json.getString("session_id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = json.getString("template_id");
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            String strOptString = json.optString("template_version", "1.0.0");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String string3 = json.getString("scene_id");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String string4 = json.getString("local_video_path");
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            long j = json.getLong("duration_us");
            int i = json.getInt("width");
            int i2 = json.getInt("height");
            int iOptInt = json.optInt("rotation", 0);
            boolean zOptBoolean = json.optBoolean("audio_present", false);
            String strOptString2 = json.optString("sha256", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            try {
                Result.Companion companion = Result.INSTANCE;
                Companion companion2 = this;
                String strOptString3 = json.optString("recording_status", "COMPLETED");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                objM792constructorimpl = Result.m792constructorimpl(SceneRecordingStatus.valueOf(strOptString3));
            } catch (Throwable th) {
                Result.Companion companion3 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            SceneRecordingStatus sceneRecordingStatus = SceneRecordingStatus.COMPLETED;
            if (Result.m798isFailureimpl(objM792constructorimpl)) {
                objM792constructorimpl = sceneRecordingStatus;
            }
            return new SceneCaptureDescriptor(string, string2, strOptString, string3, string4, j, i, i2, iOptInt, zOptBoolean, strOptString2, (SceneRecordingStatus) objM792constructorimpl, json.optBoolean("validated_by_merchant", true), json.optLong("recorded_at_epoch_ms", 0L));
        }
    }
}
