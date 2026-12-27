package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import com.vitrinevideo.engine.capabilities.CapabilityId;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u001f\n\u0002\u0010\u0006\n\u0002\b\u001c\b\u0086\b\u0018\u00002\u00020\u0001BÛ\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f\u0012\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011\u0012\u0006\u0010\u0012\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0014\u0012\u0006\u0010\u0015\u001a\u00020\u0003\u0012\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00180\u0017\u0012\f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\f\u0012\u000e\b\u0002\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u001b0\f\u0012\b\b\u0002\u0010\u001c\u001a\u00020\u0003\u0012\u000e\b\u0002\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\f\u0012\b\b\u0002\u0010\u001f\u001a\u00020 \u0012\b\b\u0002\u0010!\u001a\u00020\u0003¢\u0006\u0004\b\"\u0010#J\t\u0010C\u001a\u00020\u0003HÆ\u0003J\t\u0010D\u001a\u00020\u0003HÆ\u0003J\t\u0010E\u001a\u00020\u0003HÆ\u0003J\t\u0010F\u001a\u00020\u0007HÆ\u0003J\t\u0010G\u001a\u00020\u0007HÆ\u0003J\t\u0010H\u001a\u00020\u0007HÆ\u0003J\t\u0010I\u001a\u00020\u0007HÆ\u0003J\u000f\u0010J\u001a\b\u0012\u0004\u0012\u00020\r0\fHÆ\u0003J\u000f\u0010K\u001a\b\u0012\u0004\u0012\u00020\u000f0\fHÆ\u0003J\u000b\u0010L\u001a\u0004\u0018\u00010\u0011HÆ\u0003J\t\u0010M\u001a\u00020\u0003HÆ\u0003J\t\u0010N\u001a\u00020\u0014HÆ\u0003J\t\u0010O\u001a\u00020\u0003HÆ\u0003J\u000f\u0010P\u001a\b\u0012\u0004\u0012\u00020\u00180\u0017HÆ\u0003J\u000f\u0010Q\u001a\b\u0012\u0004\u0012\u00020\u00030\fHÆ\u0003J\u000f\u0010R\u001a\b\u0012\u0004\u0012\u00020\u001b0\fHÆ\u0003J\t\u0010S\u001a\u00020\u0003HÆ\u0003J\u000f\u0010T\u001a\b\u0012\u0004\u0012\u00020\u001e0\fHÆ\u0003J\t\u0010U\u001a\u00020 HÆ\u0003J\t\u0010V\u001a\u00020\u0003HÆ\u0003J÷\u0001\u0010W\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\b\b\u0002\u0010\t\u001a\u00020\u00072\b\b\u0002\u0010\n\u001a\u00020\u00072\u000e\b\u0002\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f2\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u00112\b\b\u0002\u0010\u0012\u001a\u00020\u00032\b\b\u0002\u0010\u0013\u001a\u00020\u00142\b\b\u0002\u0010\u0015\u001a\u00020\u00032\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00180\u00172\u000e\b\u0002\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\f2\u000e\b\u0002\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u001b0\f2\b\b\u0002\u0010\u001c\u001a\u00020\u00032\u000e\b\u0002\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\f2\b\b\u0002\u0010\u001f\u001a\u00020 2\b\b\u0002\u0010!\u001a\u00020\u0003HÆ\u0001J\u0013\u0010X\u001a\u00020 2\b\u0010Y\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010Z\u001a\u00020\u0007HÖ\u0001J\t\u0010[\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b&\u0010%R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b'\u0010%R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b*\u0010)R\u0011\u0010\t\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b+\u0010)R\u0011\u0010\n\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b,\u0010)R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f¢\u0006\b\n\u0000\u001a\u0004\b-\u0010.R\u0017\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f¢\u0006\b\n\u0000\u001a\u0004\b/\u0010.R\u0013\u0010\u0010\u001a\u0004\u0018\u00010\u0011¢\u0006\b\n\u0000\u001a\u0004\b0\u00101R\u0011\u0010\u0012\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b2\u0010%R\u0011\u0010\u0013\u001a\u00020\u0014¢\u0006\b\n\u0000\u001a\u0004\b3\u00104R\u0011\u0010\u0015\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b5\u0010%R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00180\u0017¢\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u0017\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\f¢\u0006\b\n\u0000\u001a\u0004\b8\u0010.R\u0017\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u001b0\f¢\u0006\b\n\u0000\u001a\u0004\b9\u0010.R\u0011\u0010\u001c\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b:\u0010%R\u0017\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001e0\f¢\u0006\b\n\u0000\u001a\u0004\b;\u0010.R\u0011\u0010\u001f\u001a\u00020 ¢\u0006\b\n\u0000\u001a\u0004\b<\u0010=R\u0011\u0010!\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b>\u0010%R\u0011\u0010?\u001a\u00020@8F¢\u0006\u0006\u001a\u0004\bA\u0010B¨\u0006\\"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "", "templateId", "", "version", "statusLabel", "fps", "", "width", "height", "totalFrames", "scenes", "", "Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "transitions", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "textOverlay", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "colorMode", "colorGrading", "Lcom/vitrinevideo/engine/interpreter/ColorGradingSpec;", "audioProfileId", "requiredCapabilities", "", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "unknownCapabilities", "frameStyleCuts", "Lcom/vitrinevideo/engine/interpreter/FrameStyleCut;", "cutMode", "visualEffects", "Lcom/vitrinevideo/engine/interpreter/VisualEffectSpec;", "includeCaptureAudio", "", "sourcePlanJson", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIILjava/util/List;Ljava/util/List;Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;Ljava/lang/String;Lcom/vitrinevideo/engine/interpreter/ColorGradingSpec;Ljava/lang/String;Ljava/util/Set;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/util/List;ZLjava/lang/String;)V", "getTemplateId", "()Ljava/lang/String;", "getVersion", "getStatusLabel", "getFps", "()I", "getWidth", "getHeight", "getTotalFrames", "getScenes", "()Ljava/util/List;", "getTransitions", "getTextOverlay", "()Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "getColorMode", "getColorGrading", "()Lcom/vitrinevideo/engine/interpreter/ColorGradingSpec;", "getAudioProfileId", "getRequiredCapabilities", "()Ljava/util/Set;", "getUnknownCapabilities", "getFrameStyleCuts", "getCutMode", "getVisualEffects", "getIncludeCaptureAudio", "()Z", "getSourcePlanJson", "durationSec", "", "getDurationSec", "()D", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "component20", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderPlan {
    private final String audioProfileId;
    private final ColorGradingSpec colorGrading;
    private final String colorMode;
    private final String cutMode;
    private final int fps;
    private final List<FrameStyleCut> frameStyleCuts;
    private final int height;
    private final boolean includeCaptureAudio;
    private final Set<CapabilityId> requiredCapabilities;
    private final List<SceneSpec> scenes;
    private final String sourcePlanJson;
    private final String statusLabel;
    private final String templateId;
    private final TextOverlaySpec textOverlay;
    private final int totalFrames;
    private final List<TransitionSpec> transitions;
    private final List<String> unknownCapabilities;
    private final String version;
    private final List<VisualEffectSpec> visualEffects;
    private final int width;

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component10, reason: from getter */
    public final TextOverlaySpec getTextOverlay() {
        return this.textOverlay;
    }

    /* renamed from: component11, reason: from getter */
    public final String getColorMode() {
        return this.colorMode;
    }

    /* renamed from: component12, reason: from getter */
    public final ColorGradingSpec getColorGrading() {
        return this.colorGrading;
    }

    /* renamed from: component13, reason: from getter */
    public final String getAudioProfileId() {
        return this.audioProfileId;
    }

    public final Set<CapabilityId> component14() {
        return this.requiredCapabilities;
    }

    public final List<String> component15() {
        return this.unknownCapabilities;
    }

    public final List<FrameStyleCut> component16() {
        return this.frameStyleCuts;
    }

    /* renamed from: component17, reason: from getter */
    public final String getCutMode() {
        return this.cutMode;
    }

    public final List<VisualEffectSpec> component18() {
        return this.visualEffects;
    }

    /* renamed from: component19, reason: from getter */
    public final boolean getIncludeCaptureAudio() {
        return this.includeCaptureAudio;
    }

    /* renamed from: component2, reason: from getter */
    public final String getVersion() {
        return this.version;
    }

    /* renamed from: component20, reason: from getter */
    public final String getSourcePlanJson() {
        return this.sourcePlanJson;
    }

    /* renamed from: component3, reason: from getter */
    public final String getStatusLabel() {
        return this.statusLabel;
    }

    /* renamed from: component4, reason: from getter */
    public final int getFps() {
        return this.fps;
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
    public final int getTotalFrames() {
        return this.totalFrames;
    }

    public final List<SceneSpec> component8() {
        return this.scenes;
    }

    public final List<TransitionSpec> component9() {
        return this.transitions;
    }

    public final RenderPlan copy(String templateId, String version, String statusLabel, int fps, int width, int height, int totalFrames, List<SceneSpec> scenes, List<TransitionSpec> transitions, TextOverlaySpec textOverlay, String colorMode, ColorGradingSpec colorGrading, String audioProfileId, Set<? extends CapabilityId> requiredCapabilities, List<String> unknownCapabilities, List<FrameStyleCut> frameStyleCuts, String cutMode, List<VisualEffectSpec> visualEffects, boolean includeCaptureAudio, String sourcePlanJson) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(statusLabel, "statusLabel");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        Intrinsics.checkNotNullParameter(transitions, "transitions");
        Intrinsics.checkNotNullParameter(colorMode, "colorMode");
        Intrinsics.checkNotNullParameter(colorGrading, "colorGrading");
        Intrinsics.checkNotNullParameter(audioProfileId, "audioProfileId");
        Intrinsics.checkNotNullParameter(requiredCapabilities, "requiredCapabilities");
        Intrinsics.checkNotNullParameter(unknownCapabilities, "unknownCapabilities");
        Intrinsics.checkNotNullParameter(frameStyleCuts, "frameStyleCuts");
        Intrinsics.checkNotNullParameter(cutMode, "cutMode");
        Intrinsics.checkNotNullParameter(visualEffects, "visualEffects");
        Intrinsics.checkNotNullParameter(sourcePlanJson, "sourcePlanJson");
        return new RenderPlan(templateId, version, statusLabel, fps, width, height, totalFrames, scenes, transitions, textOverlay, colorMode, colorGrading, audioProfileId, requiredCapabilities, unknownCapabilities, frameStyleCuts, cutMode, visualEffects, includeCaptureAudio, sourcePlanJson);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderPlan)) {
            return false;
        }
        RenderPlan renderPlan = (RenderPlan) other;
        return Intrinsics.areEqual(this.templateId, renderPlan.templateId) && Intrinsics.areEqual(this.version, renderPlan.version) && Intrinsics.areEqual(this.statusLabel, renderPlan.statusLabel) && this.fps == renderPlan.fps && this.width == renderPlan.width && this.height == renderPlan.height && this.totalFrames == renderPlan.totalFrames && Intrinsics.areEqual(this.scenes, renderPlan.scenes) && Intrinsics.areEqual(this.transitions, renderPlan.transitions) && Intrinsics.areEqual(this.textOverlay, renderPlan.textOverlay) && Intrinsics.areEqual(this.colorMode, renderPlan.colorMode) && Intrinsics.areEqual(this.colorGrading, renderPlan.colorGrading) && Intrinsics.areEqual(this.audioProfileId, renderPlan.audioProfileId) && Intrinsics.areEqual(this.requiredCapabilities, renderPlan.requiredCapabilities) && Intrinsics.areEqual(this.unknownCapabilities, renderPlan.unknownCapabilities) && Intrinsics.areEqual(this.frameStyleCuts, renderPlan.frameStyleCuts) && Intrinsics.areEqual(this.cutMode, renderPlan.cutMode) && Intrinsics.areEqual(this.visualEffects, renderPlan.visualEffects) && this.includeCaptureAudio == renderPlan.includeCaptureAudio && Intrinsics.areEqual(this.sourcePlanJson, renderPlan.sourcePlanJson);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((((this.templateId.hashCode() * 31) + this.version.hashCode()) * 31) + this.statusLabel.hashCode()) * 31) + this.fps) * 31) + this.width) * 31) + this.height) * 31) + this.totalFrames) * 31) + this.scenes.hashCode()) * 31) + this.transitions.hashCode()) * 31;
        TextOverlaySpec textOverlaySpec = this.textOverlay;
        return ((((((((((((((((((((iHashCode + (textOverlaySpec == null ? 0 : textOverlaySpec.hashCode())) * 31) + this.colorMode.hashCode()) * 31) + this.colorGrading.hashCode()) * 31) + this.audioProfileId.hashCode()) * 31) + this.requiredCapabilities.hashCode()) * 31) + this.unknownCapabilities.hashCode()) * 31) + this.frameStyleCuts.hashCode()) * 31) + this.cutMode.hashCode()) * 31) + this.visualEffects.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.includeCaptureAudio)) * 31) + this.sourcePlanJson.hashCode();
    }

    public String toString() {
        return "RenderPlan(templateId=" + this.templateId + ", version=" + this.version + ", statusLabel=" + this.statusLabel + ", fps=" + this.fps + ", width=" + this.width + ", height=" + this.height + ", totalFrames=" + this.totalFrames + ", scenes=" + this.scenes + ", transitions=" + this.transitions + ", textOverlay=" + this.textOverlay + ", colorMode=" + this.colorMode + ", colorGrading=" + this.colorGrading + ", audioProfileId=" + this.audioProfileId + ", requiredCapabilities=" + this.requiredCapabilities + ", unknownCapabilities=" + this.unknownCapabilities + ", frameStyleCuts=" + this.frameStyleCuts + ", cutMode=" + this.cutMode + ", visualEffects=" + this.visualEffects + ", includeCaptureAudio=" + this.includeCaptureAudio + ", sourcePlanJson=" + this.sourcePlanJson + ")";
    }

    /* JADX WARN: Multi-variable type inference failed */
    public RenderPlan(String templateId, String version, String statusLabel, int i, int i2, int i3, int i4, List<SceneSpec> scenes, List<TransitionSpec> transitions, TextOverlaySpec textOverlaySpec, String colorMode, ColorGradingSpec colorGrading, String audioProfileId, Set<? extends CapabilityId> requiredCapabilities, List<String> unknownCapabilities, List<FrameStyleCut> frameStyleCuts, String cutMode, List<VisualEffectSpec> visualEffects, boolean z, String sourcePlanJson) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(statusLabel, "statusLabel");
        Intrinsics.checkNotNullParameter(scenes, "scenes");
        Intrinsics.checkNotNullParameter(transitions, "transitions");
        Intrinsics.checkNotNullParameter(colorMode, "colorMode");
        Intrinsics.checkNotNullParameter(colorGrading, "colorGrading");
        Intrinsics.checkNotNullParameter(audioProfileId, "audioProfileId");
        Intrinsics.checkNotNullParameter(requiredCapabilities, "requiredCapabilities");
        Intrinsics.checkNotNullParameter(unknownCapabilities, "unknownCapabilities");
        Intrinsics.checkNotNullParameter(frameStyleCuts, "frameStyleCuts");
        Intrinsics.checkNotNullParameter(cutMode, "cutMode");
        Intrinsics.checkNotNullParameter(visualEffects, "visualEffects");
        Intrinsics.checkNotNullParameter(sourcePlanJson, "sourcePlanJson");
        this.templateId = templateId;
        this.version = version;
        this.statusLabel = statusLabel;
        this.fps = i;
        this.width = i2;
        this.height = i3;
        this.totalFrames = i4;
        this.scenes = scenes;
        this.transitions = transitions;
        this.textOverlay = textOverlaySpec;
        this.colorMode = colorMode;
        this.colorGrading = colorGrading;
        this.audioProfileId = audioProfileId;
        this.requiredCapabilities = requiredCapabilities;
        this.unknownCapabilities = unknownCapabilities;
        this.frameStyleCuts = frameStyleCuts;
        this.cutMode = cutMode;
        this.visualEffects = visualEffects;
        this.includeCaptureAudio = z;
        this.sourcePlanJson = sourcePlanJson;
    }

    public /* synthetic */ RenderPlan(String str, String str2, String str3, int i, int i2, int i3, int i4, List list, List list2, TextOverlaySpec textOverlaySpec, String str4, ColorGradingSpec colorGradingSpec, String str5, Set set, List list3, List list4, String str6, List list5, boolean z, String str7, int i5, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, (i5 & 4) != 0 ? "" : str3, i, i2, i3, i4, list, list2, textOverlaySpec, str4, (i5 & 2048) != 0 ? new ColorGradingSpec(str4, false, false, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, 0, 126, null) : colorGradingSpec, str5, set, list3, (32768 & i5) != 0 ? CollectionsKt.emptyList() : list4, (65536 & i5) != 0 ? "" : str6, (131072 & i5) != 0 ? CollectionsKt.emptyList() : list5, (262144 & i5) != 0 ? true : z, (i5 & 524288) != 0 ? "" : str7);
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final String getVersion() {
        return this.version;
    }

    public final String getStatusLabel() {
        return this.statusLabel;
    }

    public final int getFps() {
        return this.fps;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final int getTotalFrames() {
        return this.totalFrames;
    }

    public final List<SceneSpec> getScenes() {
        return this.scenes;
    }

    public final List<TransitionSpec> getTransitions() {
        return this.transitions;
    }

    public final TextOverlaySpec getTextOverlay() {
        return this.textOverlay;
    }

    public final String getColorMode() {
        return this.colorMode;
    }

    public final ColorGradingSpec getColorGrading() {
        return this.colorGrading;
    }

    public final String getAudioProfileId() {
        return this.audioProfileId;
    }

    public final Set<CapabilityId> getRequiredCapabilities() {
        return this.requiredCapabilities;
    }

    public final List<String> getUnknownCapabilities() {
        return this.unknownCapabilities;
    }

    public final List<FrameStyleCut> getFrameStyleCuts() {
        return this.frameStyleCuts;
    }

    public final String getCutMode() {
        return this.cutMode;
    }

    public final List<VisualEffectSpec> getVisualEffects() {
        return this.visualEffects;
    }

    public final boolean getIncludeCaptureAudio() {
        return this.includeCaptureAudio;
    }

    public final String getSourcePlanJson() {
        return this.sourcePlanJson;
    }

    public final double getDurationSec() {
        return this.totalFrames / this.fps;
    }
}
