package com.vitrinevideo.engine.form;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;

/* compiled from: TemplateFormContract.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\"\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b0\b\u0086\b\u0018\u00002\u00020\u0001BÍ\u0001\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b\u0012\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u0010\u0012\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\t0\u000e\u0012\u0014\b\u0002\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b\u0012\u0014\b\u0002\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00100\b\u0012\b\b\u0002\u0010\u0014\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0015\u001a\u00020\f\u0012\u0014\b\u0002\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\b¢\u0006\u0004\b\u0017\u0010\u0018J\u000b\u0010-\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000b\u0010.\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u000f\u0010/\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006HÆ\u0003J\u0015\u00100\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\bHÆ\u0003J\u000f\u00101\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006HÆ\u0003J\t\u00102\u001a\u00020\fHÆ\u0003J\u000f\u00103\u001a\b\u0012\u0004\u0012\u00020\u00030\u000eHÆ\u0003J\t\u00104\u001a\u00020\u0010HÆ\u0003J\u000f\u00105\u001a\b\u0012\u0004\u0012\u00020\t0\u000eHÆ\u0003J\u0015\u00106\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\bHÆ\u0003J\u0015\u00107\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00100\bHÆ\u0003J\t\u00108\u001a\u00020\u0003HÆ\u0003J\t\u00109\u001a\u00020\fHÆ\u0003J\u0015\u0010:\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003Já\u0001\u0010;\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00032\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u00062\u0014\b\u0002\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b2\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\u00062\b\b\u0002\u0010\u000b\u001a\u00020\f2\u000e\b\u0002\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u00102\u000e\b\u0002\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\t0\u000e2\u0014\b\u0002\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b2\u0014\b\u0002\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00100\b2\b\b\u0002\u0010\u0014\u001a\u00020\u00032\b\b\u0002\u0010\u0015\u001a\u00020\f2\u0014\b\u0002\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\bHÆ\u0001J\u0013\u0010<\u001a\u00020\f2\b\u0010=\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010>\u001a\u00020\tHÖ\u0001J\t\u0010?\u001a\u00020\u0003HÖ\u0001R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001aR\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u001d\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\u0006¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001dR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0017\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u000e¢\u0006\b\n\u0000\u001a\u0004\b#\u0010$R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u0017\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\t0\u000e¢\u0006\b\n\u0000\u001a\u0004\b'\u0010$R\u001d\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001fR\u001d\u0010\u0013\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00100\b¢\u0006\b\n\u0000\u001a\u0004\b)\u0010\u001fR\u0011\u0010\u0014\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b*\u0010\u001aR\u0011\u0010\u0015\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b+\u0010\"R\u001d\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b,\u0010\u001f¨\u0006@"}, d2 = {"Lcom/vitrinevideo/engine/form/RenderJobSchemaConstraints;", "", "expectedTemplateId", "", "expectedTemplateVersion", "requiredResponses", "", "responseMinLengths", "", "", "allowedResponseKeys", "additionalResponsesAllowed", "", "requiredSceneIds", "", "sha256Regex", "Lkotlin/text/Regex;", "expectedScreenNumbers", "responseMaxLengths", "responsePatterns", "responsePayloadKey", "capturesAsObject", "captureUris", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;Ljava/util/Map;Ljava/util/Set;ZLjava/util/List;Lkotlin/text/Regex;Ljava/util/List;Ljava/util/Map;Ljava/util/Map;Ljava/lang/String;ZLjava/util/Map;)V", "getExpectedTemplateId", "()Ljava/lang/String;", "getExpectedTemplateVersion", "getRequiredResponses", "()Ljava/util/Set;", "getResponseMinLengths", "()Ljava/util/Map;", "getAllowedResponseKeys", "getAdditionalResponsesAllowed", "()Z", "getRequiredSceneIds", "()Ljava/util/List;", "getSha256Regex", "()Lkotlin/text/Regex;", "getExpectedScreenNumbers", "getResponseMaxLengths", "getResponsePatterns", "getResponsePayloadKey", "getCapturesAsObject", "getCaptureUris", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class RenderJobSchemaConstraints {
    private final boolean additionalResponsesAllowed;
    private final Set<String> allowedResponseKeys;
    private final Map<String, String> captureUris;
    private final boolean capturesAsObject;
    private final List<Integer> expectedScreenNumbers;
    private final String expectedTemplateId;
    private final String expectedTemplateVersion;
    private final Set<String> requiredResponses;
    private final List<String> requiredSceneIds;
    private final Map<String, Integer> responseMaxLengths;
    private final Map<String, Integer> responseMinLengths;
    private final Map<String, Regex> responsePatterns;
    private final String responsePayloadKey;
    private final Regex sha256Regex;

    /* renamed from: component1, reason: from getter */
    public final String getExpectedTemplateId() {
        return this.expectedTemplateId;
    }

    public final Map<String, Integer> component10() {
        return this.responseMaxLengths;
    }

    public final Map<String, Regex> component11() {
        return this.responsePatterns;
    }

    /* renamed from: component12, reason: from getter */
    public final String getResponsePayloadKey() {
        return this.responsePayloadKey;
    }

    /* renamed from: component13, reason: from getter */
    public final boolean getCapturesAsObject() {
        return this.capturesAsObject;
    }

    public final Map<String, String> component14() {
        return this.captureUris;
    }

    /* renamed from: component2, reason: from getter */
    public final String getExpectedTemplateVersion() {
        return this.expectedTemplateVersion;
    }

    public final Set<String> component3() {
        return this.requiredResponses;
    }

    public final Map<String, Integer> component4() {
        return this.responseMinLengths;
    }

    public final Set<String> component5() {
        return this.allowedResponseKeys;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getAdditionalResponsesAllowed() {
        return this.additionalResponsesAllowed;
    }

    public final List<String> component7() {
        return this.requiredSceneIds;
    }

    /* renamed from: component8, reason: from getter */
    public final Regex getSha256Regex() {
        return this.sha256Regex;
    }

    public final List<Integer> component9() {
        return this.expectedScreenNumbers;
    }

    public final RenderJobSchemaConstraints copy(String expectedTemplateId, String expectedTemplateVersion, Set<String> requiredResponses, Map<String, Integer> responseMinLengths, Set<String> allowedResponseKeys, boolean additionalResponsesAllowed, List<String> requiredSceneIds, Regex sha256Regex, List<Integer> expectedScreenNumbers, Map<String, Integer> responseMaxLengths, Map<String, Regex> responsePatterns, String responsePayloadKey, boolean capturesAsObject, Map<String, String> captureUris) {
        Intrinsics.checkNotNullParameter(requiredResponses, "requiredResponses");
        Intrinsics.checkNotNullParameter(responseMinLengths, "responseMinLengths");
        Intrinsics.checkNotNullParameter(allowedResponseKeys, "allowedResponseKeys");
        Intrinsics.checkNotNullParameter(requiredSceneIds, "requiredSceneIds");
        Intrinsics.checkNotNullParameter(sha256Regex, "sha256Regex");
        Intrinsics.checkNotNullParameter(expectedScreenNumbers, "expectedScreenNumbers");
        Intrinsics.checkNotNullParameter(responseMaxLengths, "responseMaxLengths");
        Intrinsics.checkNotNullParameter(responsePatterns, "responsePatterns");
        Intrinsics.checkNotNullParameter(responsePayloadKey, "responsePayloadKey");
        Intrinsics.checkNotNullParameter(captureUris, "captureUris");
        return new RenderJobSchemaConstraints(expectedTemplateId, expectedTemplateVersion, requiredResponses, responseMinLengths, allowedResponseKeys, additionalResponsesAllowed, requiredSceneIds, sha256Regex, expectedScreenNumbers, responseMaxLengths, responsePatterns, responsePayloadKey, capturesAsObject, captureUris);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RenderJobSchemaConstraints)) {
            return false;
        }
        RenderJobSchemaConstraints renderJobSchemaConstraints = (RenderJobSchemaConstraints) other;
        return Intrinsics.areEqual(this.expectedTemplateId, renderJobSchemaConstraints.expectedTemplateId) && Intrinsics.areEqual(this.expectedTemplateVersion, renderJobSchemaConstraints.expectedTemplateVersion) && Intrinsics.areEqual(this.requiredResponses, renderJobSchemaConstraints.requiredResponses) && Intrinsics.areEqual(this.responseMinLengths, renderJobSchemaConstraints.responseMinLengths) && Intrinsics.areEqual(this.allowedResponseKeys, renderJobSchemaConstraints.allowedResponseKeys) && this.additionalResponsesAllowed == renderJobSchemaConstraints.additionalResponsesAllowed && Intrinsics.areEqual(this.requiredSceneIds, renderJobSchemaConstraints.requiredSceneIds) && Intrinsics.areEqual(this.sha256Regex, renderJobSchemaConstraints.sha256Regex) && Intrinsics.areEqual(this.expectedScreenNumbers, renderJobSchemaConstraints.expectedScreenNumbers) && Intrinsics.areEqual(this.responseMaxLengths, renderJobSchemaConstraints.responseMaxLengths) && Intrinsics.areEqual(this.responsePatterns, renderJobSchemaConstraints.responsePatterns) && Intrinsics.areEqual(this.responsePayloadKey, renderJobSchemaConstraints.responsePayloadKey) && this.capturesAsObject == renderJobSchemaConstraints.capturesAsObject && Intrinsics.areEqual(this.captureUris, renderJobSchemaConstraints.captureUris);
    }

    public int hashCode() {
        String str = this.expectedTemplateId;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.expectedTemplateVersion;
        return ((((((((((((((((((((((((iHashCode + (str2 != null ? str2.hashCode() : 0)) * 31) + this.requiredResponses.hashCode()) * 31) + this.responseMinLengths.hashCode()) * 31) + this.allowedResponseKeys.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.additionalResponsesAllowed)) * 31) + this.requiredSceneIds.hashCode()) * 31) + this.sha256Regex.hashCode()) * 31) + this.expectedScreenNumbers.hashCode()) * 31) + this.responseMaxLengths.hashCode()) * 31) + this.responsePatterns.hashCode()) * 31) + this.responsePayloadKey.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.capturesAsObject)) * 31) + this.captureUris.hashCode();
    }

    public String toString() {
        return "RenderJobSchemaConstraints(expectedTemplateId=" + this.expectedTemplateId + ", expectedTemplateVersion=" + this.expectedTemplateVersion + ", requiredResponses=" + this.requiredResponses + ", responseMinLengths=" + this.responseMinLengths + ", allowedResponseKeys=" + this.allowedResponseKeys + ", additionalResponsesAllowed=" + this.additionalResponsesAllowed + ", requiredSceneIds=" + this.requiredSceneIds + ", sha256Regex=" + this.sha256Regex + ", expectedScreenNumbers=" + this.expectedScreenNumbers + ", responseMaxLengths=" + this.responseMaxLengths + ", responsePatterns=" + this.responsePatterns + ", responsePayloadKey=" + this.responsePayloadKey + ", capturesAsObject=" + this.capturesAsObject + ", captureUris=" + this.captureUris + ")";
    }

    public RenderJobSchemaConstraints(String str, String str2, Set<String> requiredResponses, Map<String, Integer> responseMinLengths, Set<String> allowedResponseKeys, boolean z, List<String> requiredSceneIds, Regex sha256Regex, List<Integer> expectedScreenNumbers, Map<String, Integer> responseMaxLengths, Map<String, Regex> responsePatterns, String responsePayloadKey, boolean z2, Map<String, String> captureUris) {
        Intrinsics.checkNotNullParameter(requiredResponses, "requiredResponses");
        Intrinsics.checkNotNullParameter(responseMinLengths, "responseMinLengths");
        Intrinsics.checkNotNullParameter(allowedResponseKeys, "allowedResponseKeys");
        Intrinsics.checkNotNullParameter(requiredSceneIds, "requiredSceneIds");
        Intrinsics.checkNotNullParameter(sha256Regex, "sha256Regex");
        Intrinsics.checkNotNullParameter(expectedScreenNumbers, "expectedScreenNumbers");
        Intrinsics.checkNotNullParameter(responseMaxLengths, "responseMaxLengths");
        Intrinsics.checkNotNullParameter(responsePatterns, "responsePatterns");
        Intrinsics.checkNotNullParameter(responsePayloadKey, "responsePayloadKey");
        Intrinsics.checkNotNullParameter(captureUris, "captureUris");
        this.expectedTemplateId = str;
        this.expectedTemplateVersion = str2;
        this.requiredResponses = requiredResponses;
        this.responseMinLengths = responseMinLengths;
        this.allowedResponseKeys = allowedResponseKeys;
        this.additionalResponsesAllowed = z;
        this.requiredSceneIds = requiredSceneIds;
        this.sha256Regex = sha256Regex;
        this.expectedScreenNumbers = expectedScreenNumbers;
        this.responseMaxLengths = responseMaxLengths;
        this.responsePatterns = responsePatterns;
        this.responsePayloadKey = responsePayloadKey;
        this.capturesAsObject = z2;
        this.captureUris = captureUris;
    }

    public final String getExpectedTemplateId() {
        return this.expectedTemplateId;
    }

    public final String getExpectedTemplateVersion() {
        return this.expectedTemplateVersion;
    }

    public final Set<String> getRequiredResponses() {
        return this.requiredResponses;
    }

    public final Map<String, Integer> getResponseMinLengths() {
        return this.responseMinLengths;
    }

    public final Set<String> getAllowedResponseKeys() {
        return this.allowedResponseKeys;
    }

    public final boolean getAdditionalResponsesAllowed() {
        return this.additionalResponsesAllowed;
    }

    public final List<String> getRequiredSceneIds() {
        return this.requiredSceneIds;
    }

    public final Regex getSha256Regex() {
        return this.sha256Regex;
    }

    public final List<Integer> getExpectedScreenNumbers() {
        return this.expectedScreenNumbers;
    }

    public /* synthetic */ RenderJobSchemaConstraints(String str, String str2, Set set, Map map, Set set2, boolean z, List list, Regex regex, List list2, Map map2, Map map3, String str3, boolean z2, Map map4, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, set, map, set2, z, list, regex, list2, (i & 512) != 0 ? MapsKt.emptyMap() : map2, (i & 1024) != 0 ? MapsKt.emptyMap() : map3, (i & 2048) != 0 ? "reponses" : str3, (i & 4096) != 0 ? false : z2, (i & 8192) != 0 ? MapsKt.emptyMap() : map4);
    }

    public final Map<String, Integer> getResponseMaxLengths() {
        return this.responseMaxLengths;
    }

    public final Map<String, Regex> getResponsePatterns() {
        return this.responsePatterns;
    }

    public final String getResponsePayloadKey() {
        return this.responsePayloadKey;
    }

    public final boolean getCapturesAsObject() {
        return this.capturesAsObject;
    }

    public final Map<String, String> getCaptureUris() {
        return this.captureUris;
    }
}
