package com.vitrinevideo.engine.api;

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

/* compiled from: RenderRequest.kt */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010$\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0010\"\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b2\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BÙ\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\u0006\u0012\u0006\u0010\b\u001a\u00020\u0006\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\n\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f\u0012\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f\u0012\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u000f\u0012\u0006\u0010\u0011\u001a\u00020\u0006\u0012\u0006\u0010\u0012\u001a\u00020\u0006\u0012\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\u0006\u0012\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0015\u001a\u00020\u0003\u0012\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017\u0012\u000e\b\u0002\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017\u0012\n\b\u0002\u0010\u0019\u001a\u0004\u0018\u00010\u001a\u0012\n\b\u0002\u0010\u001b\u001a\u0004\u0018\u00010\u001c¢\u0006\u0004\b\u001d\u0010\u001eJ\t\u0010:\u001a\u00020\u0003HÆ\u0003J\t\u0010;\u001a\u00020\u0003HÆ\u0003J\t\u0010<\u001a\u00020\u0006HÆ\u0003J\u000b\u0010=\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\t\u0010>\u001a\u00020\u0006HÆ\u0003J\u0015\u0010?\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\nHÆ\u0003J\u000f\u0010@\u001a\b\u0012\u0004\u0012\u00020\r0\fHÆ\u0003J\u000f\u0010A\u001a\b\u0012\u0004\u0012\u00020\u000f0\fHÆ\u0003J\u0010\u0010B\u001a\u0004\u0018\u00010\u000fHÆ\u0003¢\u0006\u0002\u0010,J\t\u0010C\u001a\u00020\u0006HÆ\u0003J\t\u0010D\u001a\u00020\u0006HÆ\u0003J\u000b\u0010E\u001a\u0004\u0018\u00010\u0006HÆ\u0003J\u000b\u0010F\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010G\u001a\u00020\u0003HÆ\u0003J\u000f\u0010H\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017HÆ\u0003J\u000f\u0010I\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017HÆ\u0003J\u000b\u0010J\u001a\u0004\u0018\u00010\u001aHÆ\u0003J\u000b\u0010K\u001a\u0004\u0018\u00010\u001cHÆ\u0003Jò\u0001\u0010L\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\n\b\u0002\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\b\u001a\u00020\u00062\u0014\b\u0002\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\n2\u000e\b\u0002\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f2\u000e\b\u0002\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u000f2\b\b\u0002\u0010\u0011\u001a\u00020\u00062\b\b\u0002\u0010\u0012\u001a\u00020\u00062\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\u00062\n\b\u0002\u0010\u0014\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0015\u001a\u00020\u00032\u000e\b\u0002\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00030\u00172\u000e\b\u0002\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00030\u00172\n\b\u0002\u0010\u0019\u001a\u0004\u0018\u00010\u001a2\n\b\u0002\u0010\u001b\u001a\u0004\u0018\u00010\u001cHÆ\u0001¢\u0006\u0002\u0010MJ\u0013\u0010N\u001a\u00020O2\b\u0010P\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010Q\u001a\u00020\u000fHÖ\u0001J\t\u0010R\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b!\u0010 R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0013\u0010\u0007\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b$\u0010#R\u0011\u0010\b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b%\u0010#R\u001d\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\n¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f¢\u0006\b\n\u0000\u001a\u0004\b(\u0010)R\u0017\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u000f0\f¢\u0006\b\n\u0000\u001a\u0004\b*\u0010)R\u0015\u0010\u0010\u001a\u0004\u0018\u00010\u000f¢\u0006\n\n\u0002\u0010-\u001a\u0004\b+\u0010,R\u0011\u0010\u0011\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b.\u0010#R\u0011\u0010\u0012\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b/\u0010#R\u0013\u0010\u0013\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b0\u0010#R\u0013\u0010\u0014\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b1\u0010 R\u0011\u0010\u0015\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b2\u0010 R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017¢\u0006\b\n\u0000\u001a\u0004\b3\u00104R\u0017\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00030\u0017¢\u0006\b\n\u0000\u001a\u0004\b5\u00104R\u0013\u0010\u0019\u001a\u0004\u0018\u00010\u001a¢\u0006\b\n\u0000\u001a\u0004\b6\u00107R\u0013\u0010\u001b\u001a\u0004\u0018\u00010\u001c¢\u0006\b\n\u0000\u001a\u0004\b8\u00109¨\u0006S"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderRequest;", "", "templateId", "", "templateVersion", "partitionJsonFile", "Ljava/io/File;", "audioProfileJsonFile", "resourcesDir", "responses", "", "captures", "", "Lcom/vitrinevideo/engine/api/CaptureClip;", "visitedScreens", "", "expectedScreenCount", "outputDir", "rotationDbFile", "manifestJsonFile", "jobJsonRaw", "sessionId", "rejectedPreviousSessionIds", "", "rejectedPreviousCaptureSha256s", "preparsedPlan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "preparsedAudioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/lang/Integer;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;)V", "getTemplateId", "()Ljava/lang/String;", "getTemplateVersion", "getPartitionJsonFile", "()Ljava/io/File;", "getAudioProfileJsonFile", "getResourcesDir", "getResponses", "()Ljava/util/Map;", "getCaptures", "()Ljava/util/List;", "getVisitedScreens", "getExpectedScreenCount", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getOutputDir", "getRotationDbFile", "getManifestJsonFile", "getJobJsonRaw", "getSessionId", "getRejectedPreviousSessionIds", "()Ljava/util/Set;", "getRejectedPreviousCaptureSha256s", "getPreparsedPlan", "()Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "getPreparsedAudioProfile", "()Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "copy", "(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ljava/lang/Integer;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;)Lcom/vitrinevideo/engine/api/RenderRequest;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderRequest {
    private final File audioProfileJsonFile;
    private final List<CaptureClip> captures;
    private final Integer expectedScreenCount;
    private final String jobJsonRaw;
    private final File manifestJsonFile;
    private final File outputDir;
    private final File partitionJsonFile;
    private final AudioProfileSpec preparsedAudioProfile;
    private final RenderPlan preparsedPlan;
    private final Set<String> rejectedPreviousCaptureSha256s;
    private final Set<String> rejectedPreviousSessionIds;
    private final File resourcesDir;
    private final Map<String, String> responses;
    private final File rotationDbFile;
    private final String sessionId;
    private final String templateId;
    private final String templateVersion;
    private final List<Integer> visitedScreens;

    /* renamed from: component1, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    /* renamed from: component10, reason: from getter */
    public final File getOutputDir() {
        return this.outputDir;
    }

    /* renamed from: component11, reason: from getter */
    public final File getRotationDbFile() {
        return this.rotationDbFile;
    }

    /* renamed from: component12, reason: from getter */
    public final File getManifestJsonFile() {
        return this.manifestJsonFile;
    }

    /* renamed from: component13, reason: from getter */
    public final String getJobJsonRaw() {
        return this.jobJsonRaw;
    }

    /* renamed from: component14, reason: from getter */
    public final String getSessionId() {
        return this.sessionId;
    }

    public final Set<String> component15() {
        return this.rejectedPreviousSessionIds;
    }

    public final Set<String> component16() {
        return this.rejectedPreviousCaptureSha256s;
    }

    /* renamed from: component17, reason: from getter */
    public final RenderPlan getPreparsedPlan() {
        return this.preparsedPlan;
    }

    /* renamed from: component18, reason: from getter */
    public final AudioProfileSpec getPreparsedAudioProfile() {
        return this.preparsedAudioProfile;
    }

    /* renamed from: component2, reason: from getter */
    public final String getTemplateVersion() {
        return this.templateVersion;
    }

    /* renamed from: component3, reason: from getter */
    public final File getPartitionJsonFile() {
        return this.partitionJsonFile;
    }

    /* renamed from: component4, reason: from getter */
    public final File getAudioProfileJsonFile() {
        return this.audioProfileJsonFile;
    }

    /* renamed from: component5, reason: from getter */
    public final File getResourcesDir() {
        return this.resourcesDir;
    }

    public final Map<String, String> component6() {
        return this.responses;
    }

    public final List<CaptureClip> component7() {
        return this.captures;
    }

    public final List<Integer> component8() {
        return this.visitedScreens;
    }

    /* renamed from: component9, reason: from getter */
    public final Integer getExpectedScreenCount() {
        return this.expectedScreenCount;
    }

    public final RenderRequest copy(String templateId, String templateVersion, File partitionJsonFile, File audioProfileJsonFile, File resourcesDir, Map<String, String> responses, List<CaptureClip> captures, List<Integer> visitedScreens, Integer expectedScreenCount, File outputDir, File rotationDbFile, File manifestJsonFile, String jobJsonRaw, String sessionId, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s, RenderPlan preparsedPlan, AudioProfileSpec preparsedAudioProfile) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonFile, "partitionJsonFile");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        return new RenderRequest(templateId, templateVersion, partitionJsonFile, audioProfileJsonFile, resourcesDir, responses, captures, visitedScreens, expectedScreenCount, outputDir, rotationDbFile, manifestJsonFile, jobJsonRaw, sessionId, rejectedPreviousSessionIds, rejectedPreviousCaptureSha256s, preparsedPlan, preparsedAudioProfile);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderRequest)) {
            return false;
        }
        RenderRequest renderRequest = (RenderRequest) other;
        return Intrinsics.areEqual(this.templateId, renderRequest.templateId) && Intrinsics.areEqual(this.templateVersion, renderRequest.templateVersion) && Intrinsics.areEqual(this.partitionJsonFile, renderRequest.partitionJsonFile) && Intrinsics.areEqual(this.audioProfileJsonFile, renderRequest.audioProfileJsonFile) && Intrinsics.areEqual(this.resourcesDir, renderRequest.resourcesDir) && Intrinsics.areEqual(this.responses, renderRequest.responses) && Intrinsics.areEqual(this.captures, renderRequest.captures) && Intrinsics.areEqual(this.visitedScreens, renderRequest.visitedScreens) && Intrinsics.areEqual(this.expectedScreenCount, renderRequest.expectedScreenCount) && Intrinsics.areEqual(this.outputDir, renderRequest.outputDir) && Intrinsics.areEqual(this.rotationDbFile, renderRequest.rotationDbFile) && Intrinsics.areEqual(this.manifestJsonFile, renderRequest.manifestJsonFile) && Intrinsics.areEqual(this.jobJsonRaw, renderRequest.jobJsonRaw) && Intrinsics.areEqual(this.sessionId, renderRequest.sessionId) && Intrinsics.areEqual(this.rejectedPreviousSessionIds, renderRequest.rejectedPreviousSessionIds) && Intrinsics.areEqual(this.rejectedPreviousCaptureSha256s, renderRequest.rejectedPreviousCaptureSha256s) && Intrinsics.areEqual(this.preparsedPlan, renderRequest.preparsedPlan) && Intrinsics.areEqual(this.preparsedAudioProfile, renderRequest.preparsedAudioProfile);
    }

    public int hashCode() {
        int iHashCode = ((((this.templateId.hashCode() * 31) + this.templateVersion.hashCode()) * 31) + this.partitionJsonFile.hashCode()) * 31;
        File file = this.audioProfileJsonFile;
        int iHashCode2 = (((((((((iHashCode + (file == null ? 0 : file.hashCode())) * 31) + this.resourcesDir.hashCode()) * 31) + this.responses.hashCode()) * 31) + this.captures.hashCode()) * 31) + this.visitedScreens.hashCode()) * 31;
        Integer num = this.expectedScreenCount;
        int iHashCode3 = (((((iHashCode2 + (num == null ? 0 : num.hashCode())) * 31) + this.outputDir.hashCode()) * 31) + this.rotationDbFile.hashCode()) * 31;
        File file2 = this.manifestJsonFile;
        int iHashCode4 = (iHashCode3 + (file2 == null ? 0 : file2.hashCode())) * 31;
        String str = this.jobJsonRaw;
        int iHashCode5 = (((((((iHashCode4 + (str == null ? 0 : str.hashCode())) * 31) + this.sessionId.hashCode()) * 31) + this.rejectedPreviousSessionIds.hashCode()) * 31) + this.rejectedPreviousCaptureSha256s.hashCode()) * 31;
        RenderPlan renderPlan = this.preparsedPlan;
        int iHashCode6 = (iHashCode5 + (renderPlan == null ? 0 : renderPlan.hashCode())) * 31;
        AudioProfileSpec audioProfileSpec = this.preparsedAudioProfile;
        return iHashCode6 + (audioProfileSpec != null ? audioProfileSpec.hashCode() : 0);
    }

    public String toString() {
        return "RenderRequest(templateId=" + this.templateId + ", templateVersion=" + this.templateVersion + ", partitionJsonFile=" + this.partitionJsonFile + ", audioProfileJsonFile=" + this.audioProfileJsonFile + ", resourcesDir=" + this.resourcesDir + ", responses=" + this.responses + ", captures=" + this.captures + ", visitedScreens=" + this.visitedScreens + ", expectedScreenCount=" + this.expectedScreenCount + ", outputDir=" + this.outputDir + ", rotationDbFile=" + this.rotationDbFile + ", manifestJsonFile=" + this.manifestJsonFile + ", jobJsonRaw=" + this.jobJsonRaw + ", sessionId=" + this.sessionId + ", rejectedPreviousSessionIds=" + this.rejectedPreviousSessionIds + ", rejectedPreviousCaptureSha256s=" + this.rejectedPreviousCaptureSha256s + ", preparsedPlan=" + this.preparsedPlan + ", preparsedAudioProfile=" + this.preparsedAudioProfile + ")";
    }

    public RenderRequest(String templateId, String templateVersion, File partitionJsonFile, File file, File resourcesDir, Map<String, String> responses, List<CaptureClip> captures, List<Integer> visitedScreens, Integer num, File outputDir, File rotationDbFile, File file2, String str, String sessionId, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(templateVersion, "templateVersion");
        Intrinsics.checkNotNullParameter(partitionJsonFile, "partitionJsonFile");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        this.templateId = templateId;
        this.templateVersion = templateVersion;
        this.partitionJsonFile = partitionJsonFile;
        this.audioProfileJsonFile = file;
        this.resourcesDir = resourcesDir;
        this.responses = responses;
        this.captures = captures;
        this.visitedScreens = visitedScreens;
        this.expectedScreenCount = num;
        this.outputDir = outputDir;
        this.rotationDbFile = rotationDbFile;
        this.manifestJsonFile = file2;
        this.jobJsonRaw = str;
        this.sessionId = sessionId;
        this.rejectedPreviousSessionIds = rejectedPreviousSessionIds;
        this.rejectedPreviousCaptureSha256s = rejectedPreviousCaptureSha256s;
        this.preparsedPlan = renderPlan;
        this.preparsedAudioProfile = audioProfileSpec;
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

    public final Map<String, String> getResponses() {
        return this.responses;
    }

    public final List<CaptureClip> getCaptures() {
        return this.captures;
    }

    public /* synthetic */ RenderRequest(String str, String str2, File file, File file2, File file3, Map map, List list, List list2, Integer num, File file4, File file5, File file6, String str3, String str4, Set set, Set set2, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, file, file2, file3, map, list, (i & 128) != 0 ? CollectionsKt.emptyList() : list2, (i & 256) != 0 ? null : num, file4, file5, (i & 2048) != 0 ? null : file6, (i & 4096) != 0 ? null : str3, (i & 8192) != 0 ? "" : str4, (i & 16384) != 0 ? SetsKt.emptySet() : set, (32768 & i) != 0 ? SetsKt.emptySet() : set2, (65536 & i) != 0 ? null : renderPlan, (i & 131072) != 0 ? null : audioProfileSpec);
    }

    public final List<Integer> getVisitedScreens() {
        return this.visitedScreens;
    }

    public final Integer getExpectedScreenCount() {
        return this.expectedScreenCount;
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

    public final String getJobJsonRaw() {
        return this.jobJsonRaw;
    }

    public final String getSessionId() {
        return this.sessionId;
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
