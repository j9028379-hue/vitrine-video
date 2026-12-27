package com.vitrinevideo.engine.api;

import java.util.Collection;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000F\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u001f\n\u0002\u0018\u0002\n\u0002\b\u0018\b\u0086\b\u0018\u00002\u00020\u0001B©\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0006\u0010\t\u001a\u00020\u0006\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u0003\u0012\u0006\u0010\r\u001a\u00020\u0003\u0012\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f\u0012\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00030\u000f\u0012\u0006\u0010\u0012\u001a\u00020\u0013\u0012\u0006\u0010\u0014\u001a\u00020\u0013\u0012\u0006\u0010\u0015\u001a\u00020\u0016\u0012\u0006\u0010\u0017\u001a\u00020\u0016\u0012\b\b\u0002\u0010\u0018\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0019\u001a\u00020\u0013\u0012\b\b\u0002\u0010\u001a\u001a\u00020\u0013¢\u0006\u0004\b\u001b\u0010\u001cJ\u0006\u00105\u001a\u000206J\t\u00107\u001a\u00020\u0003HÆ\u0003J\t\u00108\u001a\u00020\u0003HÆ\u0003J\t\u00109\u001a\u00020\u0006HÆ\u0003J\t\u0010:\u001a\u00020\u0006HÆ\u0003J\t\u0010;\u001a\u00020\u0006HÆ\u0003J\t\u0010<\u001a\u00020\u0006HÆ\u0003J\t\u0010=\u001a\u00020\u000bHÆ\u0003J\t\u0010>\u001a\u00020\u0003HÆ\u0003J\t\u0010?\u001a\u00020\u0003HÆ\u0003J\u000f\u0010@\u001a\b\u0012\u0004\u0012\u00020\u00100\u000fHÆ\u0003J\u000f\u0010A\u001a\b\u0012\u0004\u0012\u00020\u00030\u000fHÆ\u0003J\t\u0010B\u001a\u00020\u0013HÆ\u0003J\t\u0010C\u001a\u00020\u0013HÆ\u0003J\t\u0010D\u001a\u00020\u0016HÆ\u0003J\t\u0010E\u001a\u00020\u0016HÆ\u0003J\t\u0010F\u001a\u00020\u0003HÆ\u0003J\t\u0010G\u001a\u00020\u0013HÆ\u0003J\t\u0010H\u001a\u00020\u0013HÆ\u0003JÉ\u0001\u0010I\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\b\b\u0002\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u00032\b\b\u0002\u0010\r\u001a\u00020\u00032\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u000e\b\u0002\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00030\u000f2\b\b\u0002\u0010\u0012\u001a\u00020\u00132\b\b\u0002\u0010\u0014\u001a\u00020\u00132\b\b\u0002\u0010\u0015\u001a\u00020\u00162\b\b\u0002\u0010\u0017\u001a\u00020\u00162\b\b\u0002\u0010\u0018\u001a\u00020\u00032\b\b\u0002\u0010\u0019\u001a\u00020\u00132\b\b\u0002\u0010\u001a\u001a\u00020\u0013HÆ\u0001J\u0013\u0010J\u001a\u00020\u00132\b\u0010K\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010L\u001a\u00020\u0006HÖ\u0001J\t\u0010M\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u001eR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b \u0010!R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010!R\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b#\u0010!R\u0011\u0010\t\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b$\u0010!R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b'\u0010\u001eR\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001eR\u0017\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f¢\u0006\b\n\u0000\u001a\u0004\b)\u0010*R\u0017\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00030\u000f¢\u0006\b\n\u0000\u001a\u0004\b+\u0010*R\u0011\u0010\u0012\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b,\u0010-R\u0011\u0010\u0014\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b.\u0010-R\u0011\u0010\u0015\u001a\u00020\u0016¢\u0006\b\n\u0000\u001a\u0004\b/\u00100R\u0011\u0010\u0017\u001a\u00020\u0016¢\u0006\b\n\u0000\u001a\u0004\b1\u00100R\u0011\u0010\u0018\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b2\u0010\u001eR\u0011\u0010\u0019\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b3\u0010-R\u0011\u0010\u001a\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b4\u0010-¨\u0006N"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderReport;", "", "templateId", "", "templateVersion", "width", "", "height", "fps", "frames", "durationSec", "", "codec", "videoSha256", "scenes", "", "Lcom/vitrinevideo/engine/api/SceneReport;", "activeAudioScenes", "priceDisplayed", "", "usedHardwareEncoder", "renderDurationMs", "", "peakHeapMb", "colorMode", "addedTintApplied", "decorativeBorderApplied", "<init>", "(Ljava/lang/String;Ljava/lang/String;IIIIDLjava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;ZZJJLjava/lang/String;ZZ)V", "getTemplateId", "()Ljava/lang/String;", "getTemplateVersion", "getWidth", "()I", "getHeight", "getFps", "getFrames", "getDurationSec", "()D", "getCodec", "getVideoSha256", "getScenes", "()Ljava/util/List;", "getActiveAudioScenes", "getPriceDisplayed", "()Z", "getUsedHardwareEncoder", "getRenderDurationMs", "()J", "getPeakHeapMb", "getColorMode", "getAddedTintApplied", "getDecorativeBorderApplied", "toJson", "Lorg/json/JSONObject;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderReport {
    private final List<String> activeAudioScenes;
    private final boolean addedTintApplied;
    private final String codec;
    private final String colorMode;
    private final boolean decorativeBorderApplied;
    private final double durationSec;
    private final int fps;
    private final int frames;
    private final int height;
    private final long peakHeapMb;
    private final boolean priceDisplayed;
    private final long renderDurationMs;
    private final List<SceneReport> scenes;
    private final String templateId;
    private final String templateVersion;
    private final boolean usedHardwareEncoder;
    private final String videoSha256;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    public final List<SceneReport> component10() {
        return this.scenes;
    }

    public final List<String> component11() {
        return this.activeAudioScenes;
    }

    /* renamed from: component12, reason: from getter */
    public final boolean getPriceDisplayed() {
        return this.priceDisplayed;
    }

    /* renamed from: component13, reason: from getter */
    public final boolean getUsedHardwareEncoder() {
        return this.usedHardwareEncoder;
    }

    /* renamed from: component14, reason: from getter */
    public final long getRenderDurationMs() {
        return this.renderDurationMs;
    }

    /* renamed from: component15, reason: from getter */
    public final long getPeakHeapMb() {
        return this.peakHeapMb;
    }

    /* renamed from: component16, reason: from getter */
    public final String getColorMode() {
        return this.colorMode;
    }

    /* renamed from: component17, reason: from getter */
    public final boolean getAddedTintApplied() {
        return this.addedTintApplied;
    }

    /* renamed from: component18, reason: from getter */
    public final boolean getDecorativeBorderApplied() {
        return this.decorativeBorderApplied;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    /* renamed from: component3, reason: from getter */
    public final int getWidth() {
        return this.width;
    }

    /* renamed from: component4, reason: from getter */
    public final int getHeight() {
        return this.height;
    }

    /* renamed from: component5, reason: from getter */
    public final int getFps() {
        return this.fps;
    }

    /* renamed from: component6, reason: from getter */
    public final int getFrames() {
        return this.frames;
    }

    /* renamed from: component7, reason: from getter */
    public final double getDurationSec() {
        return this.durationSec;
    }

    /* renamed from: component8, reason: from getter */
    public final String getCodec() {
        return this.codec;
    }

    /* renamed from: component9, reason: from getter */
    public final String getVideoSha256() {
        return this.videoSha256;
    }

    public final RenderReport copy(String templateId, String templateVersion, int width, int height, int fps, int frames, double durationSec, String codec, String videoSha256, List<SceneReport> scenes, List<String> activeAudioScenes, boolean priceDisplayed, boolean usedHardwareEncoder, long renderDurationMs, long peakHeapMb, String colorMode, boolean addedTintApplied, boolean decorativeBorderApplied) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(codec, "codec");
        Intrinsics.checkNotNullParameter(videoSha256, "videoSha256");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        Intrinsics.checkNotNullParameter(activeAudioScenes, "activeAudioScenes");
        Intrinsics.checkNotNullParameter(colorMode, "colorMode");
        return new RenderReport(templateId, templateVersion, width, height, fps, frames, durationSec, codec, videoSha256, scenes, activeAudioScenes, priceDisplayed, usedHardwareEncoder, renderDurationMs, peakHeapMb, colorMode, addedTintApplied, decorativeBorderApplied);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderReport)) {
            return false;
        }
        RenderReport renderReport = (RenderReport) other;
        return Intrinsics.areEqual(this.templateId, renderReport.templateId) && Intrinsics.areEqual(this.templateVersion, renderReport.templateVersion) && this.width == renderReport.width && this.height == renderReport.height && this.fps == renderReport.fps && this.frames == renderReport.frames && Double.compare(this.durationSec, renderReport.durationSec) == 0 && Intrinsics.areEqual(this.codec, renderReport.codec) && Intrinsics.areEqual(this.videoSha256, renderReport.videoSha256) && Intrinsics.areEqual(this.scenes, renderReport.scenes) && Intrinsics.areEqual(this.activeAudioScenes, renderReport.activeAudioScenes) && this.priceDisplayed == renderReport.priceDisplayed && this.usedHardwareEncoder == renderReport.usedHardwareEncoder && this.renderDurationMs == renderReport.renderDurationMs && this.peakHeapMb == renderReport.peakHeapMb && Intrinsics.areEqual(this.colorMode, renderReport.colorMode) && this.addedTintApplied == renderReport.addedTintApplied && this.decorativeBorderApplied == renderReport.decorativeBorderApplied;
    }

    public int hashCode() {
        return (((((((((((((((((((((((((((((((((this.templateId.hashCode() * 31) + this.templateVersion.hashCode()) * 31) + this.width) * 31) + this.height) * 31) + this.fps) * 31) + this.frames) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationSec)) * 31) + this.codec.hashCode()) * 31) + this.videoSha256.hashCode()) * 31) + this.scenes.hashCode()) * 31) + this.activeAudioScenes.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.priceDisplayed)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.usedHardwareEncoder)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.renderDurationMs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.peakHeapMb)) * 31) + this.colorMode.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.addedTintApplied)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.decorativeBorderApplied);
    }

    public String toString() {
        return "RenderReport(templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", width=" + this.width + ", height=" + this.height + ", fps=" + this.fps + ", frames=" + this.frames + ", durationSec=" + this.durationSec + ", codec=" + this.codec + ", videoSha256=" + this.videoSha256 + ", scenes=" + this.scenes + ", activeAudioScenes=" + this.activeAudioScenes + ", priceDisplayed=" + this.priceDisplayed + ", usedHardwareEncoder=" + this.usedHardwareEncoder + ", renderDurationMs=" + this.renderDurationMs + ", peakHeapMb=" + this.peakHeapMb + ", colorMode=" + this.colorMode + ", addedTintApplied=" + this.addedTintApplied + ", decorativeBorderApplied=" + this.decorativeBorderApplied + ")";
    }

    public RenderReport(String templateId, String templateVersion, int i, int i2, int i3, int i4, double d, String codec, String videoSha256, List<SceneReport> scenes, List<String> activeAudioScenes, boolean z, boolean z2, long j, long j2, String colorMode, boolean z3, boolean z4) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(codec, "codec");
        Intrinsics.checkNotNullParameter(videoSha256, "videoSha256");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        Intrinsics.checkNotNullParameter(activeAudioScenes, "activeAudioScenes");
        Intrinsics.checkNotNullParameter(colorMode, "colorMode");
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.width = i;
        this.height = i2;
        this.fps = i3;
        this.frames = i4;
        this.durationSec = d;
        this.codec = codec;
        this.videoSha256 = videoSha256;
        this.scenes = scenes;
        this.activeAudioScenes = activeAudioScenes;
        this.priceDisplayed = z;
        this.usedHardwareEncoder = z2;
        this.renderDurationMs = j;
        this.peakHeapMb = j2;
        this.colorMode = colorMode;
        this.addedTintApplied = z3;
        this.decorativeBorderApplied = z4;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getTemplateVersion() {
        return this.templateVersion;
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

    public final int getFrames() {
        return this.frames;
    }

    public final double getDurationSec() {
        return this.durationSec;
    }

    public final String getCodec() {
        return this.codec;
    }

    public final String getVideoSha256() {
        return this.videoSha256;
    }

    public final List<SceneReport> getScenes() {
        return this.scenes;
    }

    public final List<String> getActiveAudioScenes() {
        return this.activeAudioScenes;
    }

    public final boolean getPriceDisplayed() {
        return this.priceDisplayed;
    }

    public final boolean getUsedHardwareEncoder() {
        return this.usedHardwareEncoder;
    }

    public final long getRenderDurationMs() {
        return this.renderDurationMs;
    }

    public final long getPeakHeapMb() {
        return this.peakHeapMb;
    }

    public /* synthetic */ RenderReport(String str, String str2, int i, int i2, int i3, int i4, double d, String str3, String str4, List list, List list2, boolean z, boolean z2, long j, long j2, String str5, boolean z3, boolean z4, int i5, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, i, i2, i3, i4, d, str3, str4, list, list2, z, z2, j, j2, (i5 & 32768) != 0 ? "source_native" : str5, (i5 & 65536) != 0 ? false : z3, (i5 & 131072) != 0 ? false : z4);
    }

    public final String getColorMode() {
        return this.colorMode;
    }

    public final boolean getAddedTintApplied() {
        return this.addedTintApplied;
    }

    public final boolean getDecorativeBorderApplied() {
        return this.decorativeBorderApplied;
    }

    public final JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("template_id", this.templateId);
        jSONObject.put("template_version", this.templateVersion);
        jSONObject.put("dimensions", new JSONArray((Collection) CollectionsKt.listOf((Object[]) new Integer[]{Integer.valueOf(this.width), Integer.valueOf(this.height)})));
        jSONObject.put("fps", this.fps);
        jSONObject.put("frames", this.frames);
        jSONObject.put("duree_s", this.durationSec);
        jSONObject.put("codec", this.codec);
        jSONObject.put("sha256", this.videoSha256);
        jSONObject.put("prix_affiche", this.priceDisplayed);
        jSONObject.put("teintes_ajoutees", this.addedTintApplied);
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("mode", this.colorMode);
        jSONObject2.put("teinte_ajoutee", this.addedTintApplied);
        jSONObject2.put("bordure_decorative", this.decorativeBorderApplied);
        Unit unit = Unit.INSTANCE;
        jSONObject.put("etalonnage", jSONObject2);
        jSONObject.put("used_hardware_encoder", this.usedHardwareEncoder);
        jSONObject.put("render_duration_ms", this.renderDurationMs);
        jSONObject.put("peak_heap_mb", this.peakHeapMb);
        jSONObject.put("scenes_audio", new JSONArray((Collection) this.activeAudioScenes));
        JSONArray jSONArray = new JSONArray();
        for (SceneReport sceneReport : this.scenes) {
            JSONObject jSONObject3 = new JSONObject();
            jSONObject3.put("scene", sceneReport.getSceneId());
            jSONObject3.put("source", sceneReport.getSourceSha256());
            jSONObject3.put("debut", sceneReport.getStartFrame());
            jSONObject3.put("fin_exclue", sceneReport.getEndFrameExcluded());
            jSONObject3.put("audio_active", sceneReport.getAudioActive());
            jSONArray.put(jSONObject3);
        }
        Unit unit2 = Unit.INSTANCE;
        jSONObject.put("scenes", jSONArray);
        return jSONObject;
    }
}
