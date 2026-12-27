package com.vitrinevideo.engine.server;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b$\b\u0086\b\u0018\u0000 42\u00020\u0001:\u00014B_\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t\u0012\u0006\u0010\f\u001a\u00020\t\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u000e\u0012\u0006\u0010\u0010\u001a\u00020\u0011¢\u0006\u0004\b\u0012\u0010\u0013J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003J\t\u0010&\u001a\u00020\u0003HÆ\u0003J\t\u0010'\u001a\u00020\u0007HÆ\u0003J\t\u0010(\u001a\u00020\tHÆ\u0003J\t\u0010)\u001a\u00020\tHÆ\u0003J\t\u0010*\u001a\u00020\tHÆ\u0003J\t\u0010+\u001a\u00020\tHÆ\u0003J\t\u0010,\u001a\u00020\u000eHÆ\u0003J\t\u0010-\u001a\u00020\u000eHÆ\u0003J\t\u0010.\u001a\u00020\u0011HÆ\u0003Jw\u0010/\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\b\b\u0002\u0010\n\u001a\u00020\t2\b\b\u0002\u0010\u000b\u001a\u00020\t2\b\b\u0002\u0010\f\u001a\u00020\t2\b\b\u0002\u0010\r\u001a\u00020\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u000e2\b\b\u0002\u0010\u0010\u001a\u00020\u0011HÆ\u0001J\u0013\u00100\u001a\u00020\u00072\b\u00101\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00102\u001a\u00020\tHÖ\u0001J\t\u00103\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0015R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\n\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001bR\u0011\u0010\u000b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001bR\u0011\u0010\f\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001bR\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u000f\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u0010\u001a\u00020\u0011¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#¨\u00065"}, d2 = {"Lcom/vitrinevideo/engine/server/PreviewDescriptor;", "", "descriptorVersion", "", "templateId", "templateVersion", "localAudioProtected", "", "width", "", "height", "fps", "totalFrames", "scenesJson", "Lorg/json/JSONArray;", "transitionsJson", "textLayoutJson", "Lorg/json/JSONObject;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZIIIILorg/json/JSONArray;Lorg/json/JSONArray;Lorg/json/JSONObject;)V", "getDescriptorVersion", "()Ljava/lang/String;", "getTemplateId", "getTemplateVersion", "getLocalAudioProtected", "()Z", "getWidth", "()I", "getHeight", "getFps", "getTotalFrames", "getScenesJson", "()Lorg/json/JSONArray;", "getTransitionsJson", "getTextLayoutJson", "()Lorg/json/JSONObject;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "copy", "equals", "other", "hashCode", "toString", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class PreviewDescriptor {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final String descriptorVersion;
    private final int fps;
    private final int height;
    private final boolean localAudioProtected;
    private final JSONArray scenesJson;
    private final String templateId;
    private final String templateVersion;
    private final JSONObject textLayoutJson;
    private final int totalFrames;
    private final JSONArray transitionsJson;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getDescriptorVersion() {
        return this.descriptorVersion;
    }

    /* renamed from: component10, reason: from getter */
    public final JSONArray getTransitionsJson() {
        return this.transitionsJson;
    }

    /* renamed from: component11, reason: from getter */
    public final JSONObject getTextLayoutJson() {
        return this.textLayoutJson;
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
    public final boolean getLocalAudioProtected() {
        return this.localAudioProtected;
    }

    /* renamed from: component5, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component6, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component7, reason: from getter */
    public final int getFps() {
        return this.fps;
    }

    /* renamed from: component8, reason: from getter */
    public final int getTotalFrames() {
        return this.totalFrames;
    }

    /* renamed from: component9, reason: from getter */
    public final JSONArray getScenesJson() {
        return this.scenesJson;
    }

    public final PreviewDescriptor copy(String descriptorVersion, String templateId, String templateVersion, boolean localAudioProtected, int width, int height, int fps, int totalFrames, JSONArray scenesJson, JSONArray transitionsJson, JSONObject textLayoutJson) {
        Intrinsics.checkNotNullParameter(descriptorVersion, "descriptorVersion");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(scenesJson, "scenesJson");
        Intrinsics.checkNotNullParameter(transitionsJson, "transitionsJson");
        Intrinsics.checkNotNullParameter(textLayoutJson, "textLayoutJson");
        return new PreviewDescriptor(descriptorVersion, templateId, templateVersion, localAudioProtected, width, height, fps, totalFrames, scenesJson, transitionsJson, textLayoutJson);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PreviewDescriptor)) {
            return false;
        }
        PreviewDescriptor previewDescriptor = (PreviewDescriptor) other;
        return Intrinsics.areEqual(this.descriptorVersion, previewDescriptor.descriptorVersion) && Intrinsics.areEqual(this.templateId, previewDescriptor.templateId) && Intrinsics.areEqual(this.templateVersion, previewDescriptor.templateVersion) && this.localAudioProtected == previewDescriptor.localAudioProtected && this.width == previewDescriptor.width && this.height == previewDescriptor.height && this.fps == previewDescriptor.fps && this.totalFrames == previewDescriptor.totalFrames && Intrinsics.areEqual(this.scenesJson, previewDescriptor.scenesJson) && Intrinsics.areEqual(this.transitionsJson, previewDescriptor.transitionsJson) && Intrinsics.areEqual(this.textLayoutJson, previewDescriptor.textLayoutJson);
    }

    public int hashCode() {
        return (((((((((((((((((((this.descriptorVersion.hashCode() * 31) + this.templateId.hashCode()) * 31) + this.templateVersion.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.localAudioProtected)) * 31) + this.width) * 31) + this.height) * 31) + this.fps) * 31) + this.totalFrames) * 31) + this.scenesJson.hashCode()) * 31) + this.transitionsJson.hashCode()) * 31) + this.textLayoutJson.hashCode();
    }

    public String toString() {
        return "PreviewDescriptor(descriptorVersion=" + this.descriptorVersion + ", templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", localAudioProtected=" + this.localAudioProtected + ", width=" + this.width + ", height=" + this.height + ", fps=" + this.fps + ", totalFrames=" + this.totalFrames + ", scenesJson=" + this.scenesJson + ", transitionsJson=" + this.transitionsJson + ", textLayoutJson=" + this.textLayoutJson + ")";
    }

    public PreviewDescriptor(String descriptorVersion, String templateId, String templateVersion, boolean z, int i, int i2, int i3, int i4, JSONArray scenesJson, JSONArray transitionsJson, JSONObject textLayoutJson) {
        Intrinsics.checkNotNullParameter(descriptorVersion, "descriptorVersion");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(scenesJson, "scenesJson");
        Intrinsics.checkNotNullParameter(transitionsJson, "transitionsJson");
        Intrinsics.checkNotNullParameter(textLayoutJson, "textLayoutJson");
        this.descriptorVersion = descriptorVersion;
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.localAudioProtected = z;
        this.width = i;
        this.height = i2;
        this.fps = i3;
        this.totalFrames = i4;
        this.scenesJson = scenesJson;
        this.transitionsJson = transitionsJson;
        this.textLayoutJson = textLayoutJson;
    }

    public final String getDescriptorVersion() {
        return this.descriptorVersion;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    public final boolean getLocalAudioProtected() {
        return this.localAudioProtected;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getFps() {
        return this.fps;
    }

    public final int getTotalFrames() {
        return this.totalFrames;
    }

    public final JSONArray getScenesJson() {
        return this.scenesJson;
    }

    public final JSONArray getTransitionsJson() {
        return this.transitionsJson;
    }

    public final JSONObject getTextLayoutJson() {
        return this.textLayoutJson;
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/PreviewDescriptor$Companion;", "", "<init>", "()V", "fromJson", "Lcom/vitrinevideo/engine/server/PreviewDescriptor;", "raw", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final PreviewDescriptor fromJson(String raw) throws JSONException {
            Intrinsics.checkNotNullParameter(raw, "raw");
            JSONObject jSONObject = new JSONObject(raw);
            JSONObject jSONObject2 = jSONObject.getJSONObject("format");
            String strOptString = jSONObject.optString("descriptor_version", "1.0");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String string = jSONObject.getString("template_id");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            String string2 = jSONObject.getString("template_version");
            Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            boolean zOptBoolean = jSONObject.optBoolean("local_audio_protected", true);
            int iOptInt = jSONObject2.optInt("width", 720);
            int iOptInt2 = jSONObject2.optInt("height", 1280);
            int iOptInt3 = jSONObject2.optInt("fps", 30);
            int iOptInt4 = jSONObject2.optInt("total_frames", 900);
            JSONArray jSONArray = jSONObject.getJSONArray("scenes");
            Intrinsics.checkNotNullExpressionValue(jSONArray, "getJSONArray(...)");
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("transitions");
            if (jSONArrayOptJSONArray == null) {
                jSONArrayOptJSONArray = new JSONArray();
            }
            JSONArray jSONArray2 = jSONArrayOptJSONArray;
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("text_layout");
            if (jSONObjectOptJSONObject == null) {
                jSONObjectOptJSONObject = new JSONObject();
            }
            return new PreviewDescriptor(strOptString, string, string2, zOptBoolean, iOptInt, iOptInt2, iOptInt3, iOptInt4, jSONArray, jSONArray2, jSONObjectOptJSONObject);
        }
    }
}
