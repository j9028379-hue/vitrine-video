package com.vitrinevideo.engine.server;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J'\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001J\t\u0010\u0015\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\t¨\u0006\u0016"}, d2 = {"Lcom/vitrinevideo/engine/server/SceneUploadTarget;", "", "sceneId", "", "r2Key", "presignedPutUrl", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getSceneId", "()Ljava/lang/String;", "getR2Key", "getPresignedPutUrl", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneUploadTarget {
    private final String presignedPutUrl;
    private final String r2Key;
    private final String sceneId;

    public static /* synthetic */ SceneUploadTarget copy$default(SceneUploadTarget sceneUploadTarget, String str, String str2, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = sceneUploadTarget.sceneId;
        }
        if ((i & 2) != 0) {
            str2 = sceneUploadTarget.r2Key;
        }
        if ((i & 4) != 0) {
            str3 = sceneUploadTarget.presignedPutUrl;
        }
        return sceneUploadTarget.copy(str, str2, str3);
    }

    /* renamed from: component1, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getR2Key() {
        return this.r2Key;
    }

    /* renamed from: component3, reason: from getter */
    public final String getPresignedPutUrl() {
        return this.presignedPutUrl;
    }

    public final SceneUploadTarget copy(String sceneId, String r2Key, String presignedPutUrl) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(r2Key, "r2Key");
        Intrinsics.checkNotNullParameter(presignedPutUrl, "presignedPutUrl");
        return new SceneUploadTarget(sceneId, r2Key, presignedPutUrl);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneUploadTarget)) {
            return false;
        }
        SceneUploadTarget sceneUploadTarget = (SceneUploadTarget) other;
        return Intrinsics.areEqual(this.sceneId, sceneUploadTarget.sceneId) && Intrinsics.areEqual(this.r2Key, sceneUploadTarget.r2Key) && Intrinsics.areEqual(this.presignedPutUrl, sceneUploadTarget.presignedPutUrl);
    }

    public int hashCode() {
        return (((this.sceneId.hashCode() * 31) + this.r2Key.hashCode()) * 31) + this.presignedPutUrl.hashCode();
    }

    public String toString() {
        return "SceneUploadTarget(sceneId=" + this.sceneId + ", r2Key=" + this.r2Key + ", presignedPutUrl=" + this.presignedPutUrl + ")";
    }

    public SceneUploadTarget(String sceneId, String r2Key, String presignedPutUrl) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(r2Key, "r2Key");
        Intrinsics.checkNotNullParameter(presignedPutUrl, "presignedPutUrl");
        this.sceneId = sceneId;
        this.r2Key = r2Key;
        this.presignedPutUrl = presignedPutUrl;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final String getR2Key() {
        return this.r2Key;
    }

    public final String getPresignedPutUrl() {
        return this.presignedPutUrl;
    }
}
