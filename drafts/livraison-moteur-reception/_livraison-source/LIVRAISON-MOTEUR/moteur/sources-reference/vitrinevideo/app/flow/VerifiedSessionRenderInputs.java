package com.vitrinevideo.app.flow;

import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: SessionLifecycleManager.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010$\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\b\u0013\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u0005\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\n¢\u0006\u0004\b\f\u0010\rJ\t\u0010\u0017\u001a\u00020\u0003HÆ\u0003J\u0015\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u0005HÆ\u0003J\u000f\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\b0\u0007HÆ\u0003J\u000f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00030\nHÆ\u0003J\u000f\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00030\nHÆ\u0003JY\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u0014\b\u0002\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u00052\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n2\u000e\b\u0002\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\nHÆ\u0001J\u0013\u0010\u001d\u001a\u00020\u001e2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010 \u001a\u00020!HÖ\u0001J\t\u0010\"\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u001d\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0017\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\n¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015¨\u0006#"}, d2 = {"Lcom/vitrinevideo/app/flow/VerifiedSessionRenderInputs;", "", "creationId", "", "responses", "", "descriptors", "", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "rejectedPreviousSessionIds", "", "rejectedPreviousCaptureSha256s", "<init>", "(Ljava/lang/String;Ljava/util/Map;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)V", "getCreationId", "()Ljava/lang/String;", "getResponses", "()Ljava/util/Map;", "getDescriptors", "()Ljava/util/List;", "getRejectedPreviousSessionIds", "()Ljava/util/Set;", "getRejectedPreviousCaptureSha256s", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class VerifiedSessionRenderInputs {
    private final String creationId;
    private final List<SceneCaptureDescriptor> descriptors;
    private final Set<String> rejectedPreviousCaptureSha256s;
    private final Set<String> rejectedPreviousSessionIds;
    private final Map<String, String> responses;

    public static /* synthetic */ VerifiedSessionRenderInputs copy$default(VerifiedSessionRenderInputs verifiedSessionRenderInputs, String str, Map map, List list, Set set, Set set2, int i, Object obj) {
        if ((i & 1) != 0) {
            str = verifiedSessionRenderInputs.creationId;
        }
        if ((i & 2) != 0) {
            map = verifiedSessionRenderInputs.responses;
        }
        Map map2 = map;
        if ((i & 4) != 0) {
            list = verifiedSessionRenderInputs.descriptors;
        }
        List list2 = list;
        if ((i & 8) != 0) {
            set = verifiedSessionRenderInputs.rejectedPreviousSessionIds;
        }
        Set set3 = set;
        if ((i & 16) != 0) {
            set2 = verifiedSessionRenderInputs.rejectedPreviousCaptureSha256s;
        }
        return verifiedSessionRenderInputs.copy(str, map2, list2, set3, set2);
    }

    /* renamed from: component1, reason: from getter */
    public final String getCreationId() {
        return this.creationId;
    }

    public final Map<String, String> component2() {
        return this.responses;
    }

    public final List<SceneCaptureDescriptor> component3() {
        return this.descriptors;
    }

    public final Set<String> component4() {
        return this.rejectedPreviousSessionIds;
    }

    public final Set<String> component5() {
        return this.rejectedPreviousCaptureSha256s;
    }

    public final VerifiedSessionRenderInputs copy(String creationId, Map<String, String> responses, List<SceneCaptureDescriptor> descriptors, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s) {
        Intrinsics.checkNotNullParameter(creationId, "creationId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(descriptors, "descriptors");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        return new VerifiedSessionRenderInputs(creationId, responses, descriptors, rejectedPreviousSessionIds, rejectedPreviousCaptureSha256s);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VerifiedSessionRenderInputs)) {
            return false;
        }
        VerifiedSessionRenderInputs verifiedSessionRenderInputs = (VerifiedSessionRenderInputs) other;
        return Intrinsics.areEqual(this.creationId, verifiedSessionRenderInputs.creationId) && Intrinsics.areEqual(this.responses, verifiedSessionRenderInputs.responses) && Intrinsics.areEqual(this.descriptors, verifiedSessionRenderInputs.descriptors) && Intrinsics.areEqual(this.rejectedPreviousSessionIds, verifiedSessionRenderInputs.rejectedPreviousSessionIds) && Intrinsics.areEqual(this.rejectedPreviousCaptureSha256s, verifiedSessionRenderInputs.rejectedPreviousCaptureSha256s);
    }

    public int hashCode() {
        return (((((((this.creationId.hashCode() * 31) + this.responses.hashCode()) * 31) + this.descriptors.hashCode()) * 31) + this.rejectedPreviousSessionIds.hashCode()) * 31) + this.rejectedPreviousCaptureSha256s.hashCode();
    }

    public String toString() {
        return "VerifiedSessionRenderInputs(creationId=" + this.creationId + ", responses=" + this.responses + ", descriptors=" + this.descriptors + ", rejectedPreviousSessionIds=" + this.rejectedPreviousSessionIds + ", rejectedPreviousCaptureSha256s=" + this.rejectedPreviousCaptureSha256s + ")";
    }

    public VerifiedSessionRenderInputs(String creationId, Map<String, String> responses, List<SceneCaptureDescriptor> descriptors, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s) {
        Intrinsics.checkNotNullParameter(creationId, "creationId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(descriptors, "descriptors");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        this.creationId = creationId;
        this.responses = responses;
        this.descriptors = descriptors;
        this.rejectedPreviousSessionIds = rejectedPreviousSessionIds;
        this.rejectedPreviousCaptureSha256s = rejectedPreviousCaptureSha256s;
    }

    public final String getCreationId() {
        return this.creationId;
    }

    public final Map<String, String> getResponses() {
        return this.responses;
    }

    public final List<SceneCaptureDescriptor> getDescriptors() {
        return this.descriptors;
    }

    public final Set<String> getRejectedPreviousSessionIds() {
        return this.rejectedPreviousSessionIds;
    }

    public final Set<String> getRejectedPreviousCaptureSha256s() {
        return this.rejectedPreviousCaptureSha256s;
    }
}
