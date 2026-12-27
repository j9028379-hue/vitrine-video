package com.vitrinevideo.engine.audio;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0000\bf\u0018\u00002\u00020\u0001J\u001f\u0010\u0002\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0005H&¢\u0006\u0002\u0010\u0007J\u0017\u0010\b\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¢\u0006\u0002\u0010\tJ \u0010\n\u001a\u00020\u000b2\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\u0003H&J\u0016\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00030\u000e2\u0006\u0010\u0004\u001a\u00020\u0005H\u0016¨\u0006\u000f"}, d2 = {"Lcom/vitrinevideo/engine/audio/RotationPersistence;", "", "findTrackForJob", "", "profileId", "", "runId", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Integer;", "getLastTrack", "(Ljava/lang/String;)Ljava/lang/Integer;", "recordSuccess", "", "trackNumber", "getHistory", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public interface RotationPersistence {
    Integer findTrackForJob(String profileId, String runId);

    List<Integer> getHistory(String profileId);

    Integer getLastTrack(String profileId);

    void recordSuccess(String profileId, String runId, int trackNumber);

    /* compiled from: TrackRotationStore.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public static final class DefaultImpls {
        public static List<Integer> getHistory(RotationPersistence rotationPersistence, String profileId) {
            Intrinsics.checkNotNullParameter(profileId, "profileId");
            return CollectionsKt.emptyList();
        }
    }
}
