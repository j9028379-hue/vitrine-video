package com.vitrinevideo.engine.audio;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J#\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00052\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\b¢\u0006\u0002\u0010\t¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/engine/audio/CyclicRotationAlgorithm;", "", "<init>", "()V", "nextTrackNumber", "", "lastDeliveredTrack", "approvedNumbers", "", "(Ljava/lang/Integer;Ljava/util/List;)I", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CyclicRotationAlgorithm {
    public static final CyclicRotationAlgorithm INSTANCE = new CyclicRotationAlgorithm();

    private CyclicRotationAlgorithm() {
    }

    public final int nextTrackNumber(Integer lastDeliveredTrack, List<Integer> approvedNumbers) {
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        if (approvedNumbers.isEmpty()) {
            throw new IllegalArgumentException("Aucune piste approuvée dans le profil audio".toString());
        }
        if (lastDeliveredTrack == null) {
            return ((Number) CollectionsKt.first((List) approvedNumbers)).intValue();
        }
        int iIndexOf = approvedNumbers.indexOf(lastDeliveredTrack);
        return ((Number) (iIndexOf < 0 ? CollectionsKt.first((List) approvedNumbers) : approvedNumbers.get((iIndexOf + 1) % approvedNumbers.size()))).intValue();
    }
}
