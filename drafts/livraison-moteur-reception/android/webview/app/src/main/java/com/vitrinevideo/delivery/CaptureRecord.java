package com.vitrinevideo.delivery;

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.capture.SceneRecordingStatus;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

/** Serializable native capture metadata; no WebView-supplied file path is trusted. */
final class CaptureRecord {
    int scene;
    String sceneId;
    String filePath;
    String videoId;
    String requestId;
    String creationId;
    String sha256;
    long durationUs;
    long recordedAtEpochMs;
    int width;
    int height;
    int rotation;
    boolean audioPresent;
    boolean validated;

    SceneCaptureDescriptor toDescriptor(String sessionId, String templateId, String version) {
        return new SceneCaptureDescriptor(
                sessionId, templateId, version, sceneId, filePath, durationUs,
                width, height, rotation, audioPresent, sha256,
                SceneRecordingStatus.COMPLETED, validated, recordedAtEpochMs);
    }

    File file() { return new File(filePath); }

    JSONObject toJson() {
        try {
            return new JSONObject()
                    .put("scene", scene)
                    .put("sceneId", sceneId)
                    .put("filePath", filePath)
                    .put("videoId", videoId)
                    .put("requestId", requestId)
                    .put("creationId", creationId)
                    .put("sha256", sha256)
                    .put("durationUs", durationUs)
                    .put("recordedAtEpochMs", recordedAtEpochMs)
                    .put("width", width)
                    .put("height", height)
                    .put("rotation", rotation)
                    .put("audioPresent", audioPresent)
                    .put("validated", validated);
        } catch (JSONException error) {
            throw new IllegalStateException("capture metadata is not serializable", error);
        }
    }

    static CaptureRecord fromJson(JSONObject object) throws JSONException {
        CaptureRecord record = new CaptureRecord();
        record.scene = object.getInt("scene");
        record.sceneId = object.getString("sceneId");
        record.filePath = object.getString("filePath");
        record.videoId = object.getString("videoId");
        record.requestId = object.optString("requestId", "");
        record.creationId = object.optString("creationId", "");
        record.sha256 = object.getString("sha256");
        record.durationUs = object.getLong("durationUs");
        record.recordedAtEpochMs = object.getLong("recordedAtEpochMs");
        record.width = object.getInt("width");
        record.height = object.getInt("height");
        record.rotation = object.getInt("rotation");
        record.audioPresent = object.getBoolean("audioPresent");
        record.validated = object.optBoolean("validated", false);
        if (record.scene < 1 || record.scene > 4 || !record.file().isFile()) return null;
        return record;
    }
}
