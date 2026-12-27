package com.vitrinevideo.engine.server;

import com.vitrinevideo.engine.capture.GuidedCaptureSession;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010$\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J:\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0014\b\u0002\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000e0\rJL\u0010\u000f\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0012\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00110\r2\u0012\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000b0\r2\u0014\b\u0002\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000e0\rJ\u0016\u0010\u0014\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u0015\u001a\u00020\u000bJ.\u0010\u0016\u001a\u00020\u00052\u0006\u0010\u0017\u001a\u00020\u000b2\u0006\u0010\u0018\u001a\u00020\u000b2\u0006\u0010\u0019\u001a\u00020\u000e2\u0006\u0010\u001a\u001a\u00020\u000e2\u0006\u0010\u001b\u001a\u00020\u001cJ*\u0010\u001d\u001a\u00020\u00052\u0006\u0010\u0017\u001a\u00020\u000b2\u0006\u0010\u001e\u001a\u00020\u000b2\u0006\u0010\u001f\u001a\u00020\u001c2\n\b\u0002\u0010\u0006\u001a\u0004\u0018\u00010\u0007¨\u0006 "}, d2 = {"Lcom/vitrinevideo/engine/server/ServerSessionPayloadBuilder;", "", "<init>", "()V", "buildCreateSessionJson", "Lorg/json/JSONObject;", "session", "Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "mode", "Lcom/vitrinevideo/engine/server/RenderJobMode;", "previewSessionId", "", "fileSizesByScene", "", "", "buildSubmitCapturesJson", "uploadTargets", "Lcom/vitrinevideo/engine/server/SceneUploadTarget;", "shaByScene", "sizeBytesByScene", "buildAuthorizeLocalExportJson", "clientExportId", "buildConfirmLocalExportJson", "exportId", "outputSha256", "sizeBytes", "renderDurationMs", "usedHardwareEncoder", "", "buildFailOrFallbackJson", "reason", "requestServerFallback", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class ServerSessionPayloadBuilder {
    public static final ServerSessionPayloadBuilder INSTANCE = new ServerSessionPayloadBuilder();

    private ServerSessionPayloadBuilder() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ JSONObject buildCreateSessionJson$default(ServerSessionPayloadBuilder serverSessionPayloadBuilder, GuidedCaptureSession guidedCaptureSession, RenderJobMode renderJobMode, String str, Map map, int i, Object obj) {
        if ((i & 2) != 0) {
            renderJobMode = RenderJobMode.FINAL_EXPORT;
        }
        if ((i & 4) != 0) {
            str = null;
        }
        if ((i & 8) != 0) {
            map = MapsKt.emptyMap();
        }
        return serverSessionPayloadBuilder.buildCreateSessionJson(guidedCaptureSession, renderJobMode, str, map);
    }

    public final JSONObject buildCreateSessionJson(GuidedCaptureSession session, RenderJobMode mode, String previewSessionId, Map<String, Long> fileSizesByScene) throws JSONException {
        Intrinsics.checkNotNullParameter(session, "session");
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(fileSizesByScene, "fileSizesByScene");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("session_id", session.getSessionId());
        jSONObject.put("template_id", session.getTemplateId());
        jSONObject.put("template_version", session.getTemplateVersion());
        jSONObject.put("mode", mode.getWireValue());
        String str = previewSessionId;
        if (str != null && str.length() != 0) {
            jSONObject.put("preview_session_id", previewSessionId);
        }
        if (!fileSizesByScene.isEmpty()) {
            jSONObject.put("file_sizes", new JSONObject(fileSizesByScene));
        }
        jSONObject.put("responses", new JSONObject(session.getResponses()));
        return jSONObject;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ JSONObject buildSubmitCapturesJson$default(ServerSessionPayloadBuilder serverSessionPayloadBuilder, GuidedCaptureSession guidedCaptureSession, Map map, Map map2, Map map3, int i, Object obj) {
        if ((i & 8) != 0) {
            map3 = MapsKt.emptyMap();
        }
        return serverSessionPayloadBuilder.buildSubmitCapturesJson(guidedCaptureSession, map, map2, map3);
    }

    public final JSONObject buildSubmitCapturesJson(GuidedCaptureSession session, Map<String, SceneUploadTarget> uploadTargets, Map<String, String> shaByScene, Map<String, Long> sizeBytesByScene) throws JSONException {
        Intrinsics.checkNotNullParameter(session, "session");
        Intrinsics.checkNotNullParameter(uploadTargets, "uploadTargets");
        Intrinsics.checkNotNullParameter(shaByScene, "shaByScene");
        Intrinsics.checkNotNullParameter(sizeBytesByScene, "sizeBytesByScene");
        JSONArray jSONArray = new JSONArray();
        for (SceneCaptureDescriptor sceneCaptureDescriptor : session.getCaptures()) {
            SceneUploadTarget sceneUploadTarget = uploadTargets.get(sceneCaptureDescriptor.getSceneId());
            if (sceneUploadTarget == null) {
                throw new IllegalArgumentException("Missing R2 upload target for scene " + sceneCaptureDescriptor.getSceneId());
            }
            String sha256 = shaByScene.get(sceneCaptureDescriptor.getSceneId());
            if (sha256 == null) {
                sha256 = sceneCaptureDescriptor.getSha256();
            }
            if (sha256.length() != 64) {
                throw new IllegalArgumentException(("Missing SHA-256 for scene " + sceneCaptureDescriptor.getSceneId()).toString());
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("scene_id", sceneCaptureDescriptor.getSceneId());
            jSONObject.put("r2_key", sceneUploadTarget.getR2Key());
            jSONObject.put("sha256", sha256);
            Long l = sizeBytesByScene.get(sceneCaptureDescriptor.getSceneId());
            if (l != null) {
                jSONObject.put("size_bytes", l.longValue());
            }
            jSONObject.put("duration_us", sceneCaptureDescriptor.getDurationUs());
            jSONObject.put("width", sceneCaptureDescriptor.getWidth());
            jSONObject.put("height", sceneCaptureDescriptor.getHeight());
            jSONObject.put("rotation", sceneCaptureDescriptor.getRotation());
            jSONObject.put("audio_present", sceneCaptureDescriptor.getAudioPresent());
            jSONArray.put(jSONObject);
        }
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("captures", jSONArray);
        jSONObject2.put("responses", new JSONObject(session.getResponses()));
        return jSONObject2;
    }

    public final JSONObject buildAuthorizeLocalExportJson(GuidedCaptureSession session, String clientExportId) throws JSONException {
        Intrinsics.checkNotNullParameter(session, "session");
        Intrinsics.checkNotNullParameter(clientExportId, "clientExportId");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("client_export_id", clientExportId);
        jSONObject.put("session_id", session.getSessionId());
        jSONObject.put("template_id", session.getTemplateId());
        jSONObject.put("template_version", session.getTemplateVersion());
        jSONObject.put("responses", new JSONObject(session.getResponses()));
        return jSONObject;
    }

    public final JSONObject buildConfirmLocalExportJson(String exportId, String outputSha256, long sizeBytes, long renderDurationMs, boolean usedHardwareEncoder) throws JSONException {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(outputSha256, "outputSha256");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("export_id", exportId);
        jSONObject.put("output_sha256", outputSha256);
        jSONObject.put("size_bytes", sizeBytes);
        jSONObject.put("render_duration_ms", renderDurationMs);
        jSONObject.put("used_hardware_encoder", usedHardwareEncoder);
        return jSONObject;
    }

    public static /* synthetic */ JSONObject buildFailOrFallbackJson$default(ServerSessionPayloadBuilder serverSessionPayloadBuilder, String str, String str2, boolean z, GuidedCaptureSession guidedCaptureSession, int i, Object obj) {
        if ((i & 8) != 0) {
            guidedCaptureSession = null;
        }
        return serverSessionPayloadBuilder.buildFailOrFallbackJson(str, str2, z, guidedCaptureSession);
    }

    public final JSONObject buildFailOrFallbackJson(String exportId, String reason, boolean requestServerFallback, GuidedCaptureSession session) throws JSONException {
        Intrinsics.checkNotNullParameter(exportId, "exportId");
        Intrinsics.checkNotNullParameter(reason, "reason");
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("export_id", exportId);
        jSONObject.put("reason", StringsKt.take(reason, 400));
        jSONObject.put("request_server_fallback", requestServerFallback);
        if (requestServerFallback && session != null) {
            jSONObject.put("responses", new JSONObject(session.getResponses()));
        }
        return jSONObject;
    }
}
