package com.vitrinevideo.engine.audio;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J#\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00052\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\b¢\u0006\u0002\u0010\tJ+\u0010\n\u001a\u00020\u000b2\b\u0010\u0006\u001a\u0004\u0018\u00010\u00052\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\b2\u0006\u0010\f\u001a\u00020\u0005¢\u0006\u0002\u0010\r¨\u0006\u000e"}, d2 = {"Lcom/vitrinevideo/engine/audio/StrictMusicRotation;", "", "<init>", "()V", "next", "", "lastDeliveredTrack", "approvedNumbers", "", "(Ljava/lang/Integer;Ljava/util/List;)I", "assertSuccess", "", "candidate", "(Ljava/lang/Integer;Ljava/util/List;I)V", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class StrictMusicRotation {
    public static final StrictMusicRotation INSTANCE = new StrictMusicRotation();

    private StrictMusicRotation() {
    }

    public final int next(Integer lastDeliveredTrack, List<Integer> approvedNumbers) {
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        return CyclicRotationAlgorithm.INSTANCE.nextTrackNumber(lastDeliveredTrack, approvedNumbers);
    }

    public final void assertSuccess(Integer lastDeliveredTrack, List<Integer> approvedNumbers, int candidate) {
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        int next = next(lastDeliveredTrack, approvedNumbers);
        if (candidate == next) {
            return;
        }
        throw new IllegalArgumentException(("Rotation stricte violée: attendu=" + next + ", reçu=" + candidate).toString());
    }
}
