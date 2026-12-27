package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.interpreter.AudioProfileSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\\\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010$\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b6\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001Bß\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\t\u001a\u00020\u0007\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\u0006\u0010\u000b\u001a\u00020\u0007\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u0007\u0012\u0012\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e\u0012\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010\u0012\b\b\u0002\u0010\u0012\u001a\u00020\u0013\u0012\b\b\u0002\u0010\u0014\u001a\u00020\u0015\u0012\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u0010\u0012\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0017\u0012\u000e\b\u0002\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a\u0012\u000e\b\u0002\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a\u0012\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u001d\u0012\n\b\u0002\u0010\u001e\u001a\u0004\u0018\u00010\u001f¢\u0006\u0004\b \u0010!J\t\u0010@\u001a\u00020\u0003HÆ\u0003J\t\u0010A\u001a\u00020\u0003HÆ\u0003J\t\u0010B\u001a\u00020\u0003HÆ\u0003J\t\u0010C\u001a\u00020\u0007HÆ\u0003J\u000b\u0010D\u001a\u0004\u0018\u00010\u0007HÆ\u0003J\t\u0010E\u001a\u00020\u0007HÆ\u0003J\t\u0010F\u001a\u00020\u0007HÆ\u0003J\t\u0010G\u001a\u00020\u0007HÆ\u0003J\u000b\u0010H\u001a\u0004\u0018\u00010\u0007HÆ\u0003J\u0015\u0010I\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000eHÆ\u0003J\u000f\u0010J\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010HÆ\u0003J\t\u0010K\u001a\u00020\u0013HÆ\u0003J\t\u0010L\u001a\u00020\u0015HÆ\u0003J\u000f\u0010M\u001a\b\u0012\u0004\u0012\u00020\u00170\u0010HÆ\u0003J\u0010\u0010N\u001a\u0004\u0018\u00010\u0017HÆ\u0003¢\u0006\u0002\u00107J\u000f\u0010O\u001a\b\u0012\u0004\u0012\u00020\u00030\u001aHÆ\u0003J\u000f\u0010P\u001a\b\u0012\u0004\u0012\u00020\u00030\u001aHÆ\u0003J\u000b\u0010Q\u001a\u0004\u0018\u00010\u001dHÆ\u0003J\u000b\u0010R\u001a\u0004\u0018\u00010\u001fHÆ\u0003Jú\u0001\u0010S\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\n\b\u0002\u0010\b\u001a\u0004\u0018\u00010\u00072\b\b\u0002\u0010\t\u001a\u00020\u00072\b\b\u0002\u0010\n\u001a\u00020\u00072\b\b\u0002\u0010\u000b\u001a\u00020\u00072\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u00072\u0014\b\u0002\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e2\u000e\b\u0002\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u00102\b\b\u0002\u0010\u0012\u001a\u00020\u00132\b\b\u0002\u0010\u0014\u001a\u00020\u00152\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u00102\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u00172\u000e\b\u0002\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a2\u000e\b\u0002\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a2\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\n\b\u0002\u0010\u001e\u001a\u0004\u0018\u00010\u001fHÆ\u0001¢\u0006\u0002\u0010TJ\u0013\u0010U\u001a\u00020V2\b\u0010W\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010X\u001a\u00020\u0017HÖ\u0001J\t\u0010Y\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010#R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b%\u0010#R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0013\u0010\b\u001a\u0004\u0018\u00010\u0007¢\u0006\b\n\u0000\u001a\u0004\b(\u0010'R\u0011\u0010\t\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b)\u0010'R\u0011\u0010\n\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b*\u0010'R\u0011\u0010\u000b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b+\u0010'R\u0013\u0010\f\u001a\u0004\u0018\u00010\u0007¢\u0006\b\n\u0000\u001a\u0004\b,\u0010'R\u001d\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e¢\u0006\b\n\u0000\u001a\u0004\b-\u0010.R\u0017\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00110\u0010¢\u0006\b\n\u0000\u001a\u0004\b/\u00100R\u0011\u0010\u0012\u001a\u00020\u0013¢\u0006\b\n\u0000\u001a\u0004\b1\u00102R\u0011\u0010\u0014\u001a\u00020\u0015¢\u0006\b\n\u0000\u001a\u0004\b3\u00104R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u0010¢\u0006\b\n\u0000\u001a\u0004\b5\u00100R\u0015\u0010\u0018\u001a\u0004\u0018\u00010\u0017¢\u0006\n\n\u0002\u00108\u001a\u0004\b6\u00107R\u0017\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a¢\u0006\b\n\u0000\u001a\u0004\b9\u0010:R\u0017\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00030\u001a¢\u0006\b\n\u0000\u001a\u0004\b;\u0010:R\u0013\u0010\u001c\u001a\u0004\u0018\u00010\u001d¢\u0006\b\n\u0000\u001a\u0004\b<\u0010=R\u0013\u0010\u001e\u001a\u0004\u0018\u00010\u001f¢\u0006\b\n\u0000\u001a\u0004\b>\u0010?¨\u0006Z"}, d2 = {"Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "", "sessionId", "", "templateId", "templateVersion", "partitionJsonFile", "Ljava/io/File;", "audioProfileJsonFile", "resourcesDir", "outputDir", "rotationDbFile", "manifestJsonFile", "responses", "", "captures", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "sessionState", "Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "permissions", "Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;", "visitedScreens", "", "expectedScreenCount", "rejectedPreviousSessionIds", "", "rejectedPreviousCaptureSha256s", "preparsedPlan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "preparsedAudioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/util/Map;Ljava/util/List;Lcom/vitrinevideo/engine/capture/CaptureSessionState;Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;Ljava/util/List;Ljava/lang/Integer;Ljava/util/Set;Ljava/util/Set;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;)V", "getSessionId", "()Ljava/lang/String;", "getTemplateId", "getTemplateVersion", "getPartitionJsonFile", "()Ljava/io/File;", "getAudioProfileJsonFile", "getResourcesDir", "getOutputDir", "getRotationDbFile", "getManifestJsonFile", "getResponses", "()Ljava/util/Map;", "getCaptures", "()Ljava/util/List;", "getSessionState", "()Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "getPermissions", "()Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;", "getVisitedScreens", "getExpectedScreenCount", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getRejectedPreviousSessionIds", "()Ljava/util/Set;", "getRejectedPreviousCaptureSha256s", "getPreparsedPlan", "()Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "getPreparsedAudioProfile", "()Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/util/Map;Ljava/util/List;Lcom/vitrinevideo/engine/capture/CaptureSessionState;Lcom/vitrinevideo/engine/capture/CapturePermissionsSnapshot;Ljava/util/List;Ljava/lang/Integer;Ljava/util/Set;Ljava/util/Set;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;)Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class GuidedCaptureSession {
    private final File audioProfileJsonFile;
    private final List<SceneCaptureDescriptor> captures;
    private final Integer expectedScreenCount;
    private final File manifestJsonFile;
    private final File outputDir;
    private final File partitionJsonFile;
    private final CapturePermissionsSnapshot permissions;
    private final AudioProfileSpec preparsedAudioProfile;
    private final RenderPlan preparsedPlan;
    private final Set<String> rejectedPreviousCaptureSha256s;
    private final Set<String> rejectedPreviousSessionIds;
    private final File resourcesDir;
    private final Map<String, String> responses;
    private final File rotationDbFile;
    private final String sessionId;
    private final CaptureSessionState sessionState;
    private final String templateId;
    private final String templateVersion;
    private final List<Integer> visitedScreens;

    /* renamed from: component1, reason: from getter */
    public final String getSessionId() {
        return this.sessionId;
    }

    public final Map<String, String> component10() {
        return this.responses;
    }

    public final List<SceneCaptureDescriptor> component11() {
        return this.captures;
    }

    /* renamed from: component12, reason: from getter */
    public final CaptureSessionState getSessionState() {
        return this.sessionState;
    }

    /* renamed from: component13, reason: from getter */
    public final CapturePermissionsSnapshot getPermissions() {
        return this.permissions;
    }

    public final List<Integer> component14() {
        return this.visitedScreens;
    }

    /* renamed from: component15, reason: from getter */
    public final Integer getExpectedScreenCount() {
        return this.expectedScreenCount;
    }

    public final Set<String> component16() {
        return this.rejectedPreviousSessionIds;
    }

    public final Set<String> component17() {
        return this.rejectedPreviousCaptureSha256s;
    }

    /* renamed from: component18, reason: from getter */
    public final RenderPlan getPreparsedPlan() {
        return this.preparsedPlan;
    }

    /* renamed from: component19, reason: from getter */
    public final AudioProfileSpec getPreparsedAudioProfile() {
        return this.preparsedAudioProfile;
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
    public final File getPartitionJsonFile() {
        return this.partitionJsonFile;
    }

    /* renamed from: component5, reason: from getter */
    public final File getAudioProfileJsonFile() {
        return this.audioProfileJsonFile;
    }

    /* renamed from: component6, reason: from getter */
    public final File getResourcesDir() {
        return this.resourcesDir;
    }

    /* renamed from: component7, reason: from getter */
    public final File getOutputDir() {
        return this.outputDir;
    }

    /* renamed from: component8, reason: from getter */
    public final File getRotationDbFile() {
        return this.rotationDbFile;
    }

    /* renamed from: component9, reason: from getter */
    public final File getManifestJsonFile() {
        return this.manifestJsonFile;
    }

    public final GuidedCaptureSession copy(String sessionId, String templateId, String templateVersion, File partitionJsonFile, File audioProfileJsonFile, File resourcesDir, File outputDir, File rotationDbFile, File manifestJsonFile, Map<String, String> responses, List<SceneCaptureDescriptor> captures, CaptureSessionState sessionState, CapturePermissionsSnapshot permissions, List<Integer> visitedScreens, Integer expectedScreenCount, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s, RenderPlan preparsedPlan, AudioProfileSpec preparsedAudioProfile) {
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonFile, "partitionJsonFile");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(sessionState, "sessionState");
        Intrinsics.checkNotNullParameter(permissions, "permissions");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        return new GuidedCaptureSession(sessionId, templateId, templateVersion, partitionJsonFile, audioProfileJsonFile, resourcesDir, outputDir, rotationDbFile, manifestJsonFile, responses, captures, sessionState, permissions, visitedScreens, expectedScreenCount, rejectedPreviousSessionIds, rejectedPreviousCaptureSha256s, preparsedPlan, preparsedAudioProfile);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GuidedCaptureSession)) {
            return false;
        }
        GuidedCaptureSession guidedCaptureSession = (GuidedCaptureSession) other;
        return Intrinsics.areEqual(this.sessionId, guidedCaptureSession.sessionId) && Intrinsics.areEqual(this.templateId, guidedCaptureSession.templateId) && Intrinsics.areEqual(this.templateVersion, guidedCaptureSession.templateVersion) && Intrinsics.areEqual(this.partitionJsonFile, guidedCaptureSession.partitionJsonFile) && Intrinsics.areEqual(this.audioProfileJsonFile, guidedCaptureSession.audioProfileJsonFile) && Intrinsics.areEqual(this.resourcesDir, guidedCaptureSession.resourcesDir) && Intrinsics.areEqual(this.outputDir, guidedCaptureSession.outputDir) && Intrinsics.areEqual(this.rotationDbFile, guidedCaptureSession.rotationDbFile) && Intrinsics.areEqual(this.manifestJsonFile, guidedCaptureSession.manifestJsonFile) && Intrinsics.areEqual(this.responses, guidedCaptureSession.responses) && Intrinsics.areEqual(this.captures, guidedCaptureSession.captures) && this.sessionState == guidedCaptureSession.sessionState && Intrinsics.areEqual(this.permissions, guidedCaptureSession.permissions) && Intrinsics.areEqual(this.visitedScreens, guidedCaptureSession.visitedScreens) && Intrinsics.areEqual(this.expectedScreenCount, guidedCaptureSession.expectedScreenCount) && Intrinsics.areEqual(this.rejectedPreviousSessionIds, guidedCaptureSession.rejectedPreviousSessionIds) && Intrinsics.areEqual(this.rejectedPreviousCaptureSha256s, guidedCaptureSession.rejectedPreviousCaptureSha256s) && Intrinsics.areEqual(this.preparsedPlan, guidedCaptureSession.preparsedPlan) && Intrinsics.areEqual(this.preparsedAudioProfile, guidedCaptureSession.preparsedAudioProfile);
    }

    public int hashCode() {
        int iHashCode = ((((((this.sessionId.hashCode() * 31) + this.templateId.hashCode()) * 31) + this.templateVersion.hashCode()) * 31) + this.partitionJsonFile.hashCode()) * 31;
        File file = this.audioProfileJsonFile;
        int iHashCode2 = (((((((iHashCode + (file == null ? 0 : file.hashCode())) * 31) + this.resourcesDir.hashCode()) * 31) + this.outputDir.hashCode()) * 31) + this.rotationDbFile.hashCode()) * 31;
        File file2 = this.manifestJsonFile;
        int iHashCode3 = (((((((((((iHashCode2 + (file2 == null ? 0 : file2.hashCode())) * 31) + this.responses.hashCode()) * 31) + this.captures.hashCode()) * 31) + this.sessionState.hashCode()) * 31) + this.permissions.hashCode()) * 31) + this.visitedScreens.hashCode()) * 31;
        Integer num = this.expectedScreenCount;
        int iHashCode4 = (((((iHashCode3 + (num == null ? 0 : num.hashCode())) * 31) + this.rejectedPreviousSessionIds.hashCode()) * 31) + this.rejectedPreviousCaptureSha256s.hashCode()) * 31;
        RenderPlan renderPlan = this.preparsedPlan;
        int iHashCode5 = (iHashCode4 + (renderPlan == null ? 0 : renderPlan.hashCode())) * 31;
        AudioProfileSpec audioProfileSpec = this.preparsedAudioProfile;
        return iHashCode5 + (audioProfileSpec != null ? audioProfileSpec.hashCode() : 0);
    }

    public String toString() {
        return "GuidedCaptureSession(sessionId=" + this.sessionId + ", templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", partitionJsonFile=" + this.partitionJsonFile + ", audioProfileJsonFile=" + this.audioProfileJsonFile + ", resourcesDir=" + this.resourcesDir + ", outputDir=" + this.outputDir + ", rotationDbFile=" + this.rotationDbFile + ", manifestJsonFile=" + this.manifestJsonFile + ", responses=" + this.responses + ", captures=" + this.captures + ", sessionState=" + this.sessionState + ", permissions=" + this.permissions + ", visitedScreens=" + this.visitedScreens + ", expectedScreenCount=" + this.expectedScreenCount + ", rejectedPreviousSessionIds=" + this.rejectedPreviousSessionIds + ", rejectedPreviousCaptureSha256s=" + this.rejectedPreviousCaptureSha256s + ", preparsedPlan=" + this.preparsedPlan + ", preparsedAudioProfile=" + this.preparsedAudioProfile + ")";
    }

    public GuidedCaptureSession(String sessionId, String templateId, String templateVersion, File partitionJsonFile, File file, File resourcesDir, File outputDir, File rotationDbFile, File file2, Map<String, String> responses, List<SceneCaptureDescriptor> captures, CaptureSessionState sessionState, CapturePermissionsSnapshot permissions, List<Integer> visitedScreens, Integer num, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec) {
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonFile, "partitionJsonFile");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(sessionState, "sessionState");
        Intrinsics.checkNotNullParameter(permissions, "permissions");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        this.sessionId = sessionId;
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.partitionJsonFile = partitionJsonFile;
        this.audioProfileJsonFile = file;
        this.resourcesDir = resourcesDir;
        this.outputDir = outputDir;
        this.rotationDbFile = rotationDbFile;
        this.manifestJsonFile = file2;
        this.responses = responses;
        this.captures = captures;
        this.sessionState = sessionState;
        this.permissions = permissions;
        this.visitedScreens = visitedScreens;
        this.expectedScreenCount = num;
        this.rejectedPreviousSessionIds = rejectedPreviousSessionIds;
        this.rejectedPreviousCaptureSha256s = rejectedPreviousCaptureSha256s;
        this.preparsedPlan = renderPlan;
        this.preparsedAudioProfile = audioProfileSpec;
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

    public final File getPartitionJsonFile() {
        return this.partitionJsonFile;
    }

    public final File getAudioProfileJsonFile() {
        return this.audioProfileJsonFile;
    }

    public final File getResourcesDir() {
        return this.resourcesDir;
    }

    public final File getOutputDir() {
        return this.outputDir;
    }

    public final File getRotationDbFile() {
        return this.rotationDbFile;
    }

    public final File getManifestJsonFile() {
        return this.manifestJsonFile;
    }

    public final Map<String, String> getResponses() {
        return this.responses;
    }

    public final List<SceneCaptureDescriptor> getCaptures() {
        return this.captures;
    }

    public /* synthetic */ GuidedCaptureSession(String str, String str2, String str3, File file, File file2, File file3, File file4, File file5, File file6, Map map, List list, CaptureSessionState captureSessionState, CapturePermissionsSnapshot capturePermissionsSnapshot, List list2, Integer num, Set set, Set set2, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, file, file2, file3, file4, file5, (i & 256) != 0 ? null : file6, map, list, (i & 2048) != 0 ? CaptureSessionState.READY_FOR_RENDER : captureSessionState, (i & 4096) != 0 ? new CapturePermissionsSnapshot(false, false, 3, null) : capturePermissionsSnapshot, (i & 8192) != 0 ? CollectionsKt.emptyList() : list2, (i & 16384) != 0 ? null : num, (32768 & i) != 0 ? SetsKt.emptySet() : set, (65536 & i) != 0 ? SetsKt.emptySet() : set2, (131072 & i) != 0 ? null : renderPlan, (i & 262144) != 0 ? null : audioProfileSpec);
    }

    public final CaptureSessionState getSessionState() {
        return this.sessionState;
    }

    public final CapturePermissionsSnapshot getPermissions() {
        return this.permissions;
    }

    public final List<Integer> getVisitedScreens() {
        return this.visitedScreens;
    }

    public final Integer getExpectedScreenCount() {
        return this.expectedScreenCount;
    }

    public final Set<String> getRejectedPreviousSessionIds() {
        return this.rejectedPreviousSessionIds;
    }

    public final Set<String> getRejectedPreviousCaptureSha256s() {
        return this.rejectedPreviousCaptureSha256s;
    }

    public final RenderPlan getPreparsedPlan() {
        return this.preparsedPlan;
    }

    public final AudioProfileSpec getPreparsedAudioProfile() {
        return this.preparsedAudioProfile;
    }
}
