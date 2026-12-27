package com.vitrinevideo.engine.audio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J8\u0010\u0004\u001a\u00020\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u00072\f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00050\u00072\u0014\b\u0002\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\n¨\u0006\u000b"}, d2 = {"Lcom/vitrinevideo/engine/audio/BalancedAvailableTrackRotationAlgorithm;", "", "<init>", "()V", "choose", "", "availableNumbers", "", "history", "randomIndex", "Lkotlin/Function1;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class BalancedAvailableTrackRotationAlgorithm {
    public static final BalancedAvailableTrackRotationAlgorithm INSTANCE = new BalancedAvailableTrackRotationAlgorithm();

    private BalancedAvailableTrackRotationAlgorithm() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ int choose$default(BalancedAvailableTrackRotationAlgorithm balancedAvailableTrackRotationAlgorithm, List list, List list2, Function1 function1, int i, Object obj) {
        if ((i & 4) != 0) {
            function1 = new Function1() { // from class: com.vitrinevideo.engine.audio.BalancedAvailableTrackRotationAlgorithm$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj2) {
                    return Integer.valueOf(BalancedAvailableTrackRotationAlgorithm.choose$lambda$0(((Integer) obj2).intValue()));
                }
            };
        }
        return balancedAvailableTrackRotationAlgorithm.choose(list, list2, function1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int choose$lambda$0(int i) {
        return RangesKt.random(RangesKt.until(0, i), Random.INSTANCE);
    }

    public final int choose(List<Integer> availableNumbers, List<Integer> history, Function1<? super Integer, Integer> randomIndex) {
        Intrinsics.checkNotNullParameter(availableNumbers, "availableNumbers");
        Intrinsics.checkNotNullParameter(history, "history");
        Intrinsics.checkNotNullParameter(randomIndex, "randomIndex");
        List listSorted = CollectionsKt.sorted(CollectionsKt.distinct(availableNumbers));
        if (listSorted.isEmpty()) {
            throw new IllegalArgumentException("Aucune piste musicale disponible".toString());
        }
        Integer num = (Integer) CollectionsKt.lastOrNull((List) history);
        ArrayList arrayList = new ArrayList();
        for (Object obj : listSorted) {
            int iIntValue = ((Number) obj).intValue();
            if (num == null || iIntValue != num.intValue()) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        if (!arrayList2.isEmpty()) {
            listSorted = arrayList2;
        }
        final List<Integer> list = history;
        Map mapEachCount = GroupingKt.eachCount(new Grouping<Integer, Integer>() { // from class: com.vitrinevideo.engine.audio.BalancedAvailableTrackRotationAlgorithm$choose$$inlined$groupingBy$1
            @Override // kotlin.collections.Grouping
            public Iterator<Integer> sourceIterator() {
                return list.iterator();
            }

            @Override // kotlin.collections.Grouping
            public Integer keyOf(Integer element) {
                return Integer.valueOf(element.intValue());
            }
        });
        List list2 = listSorted;
        Iterator it = list2.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        Integer num2 = (Integer) mapEachCount.get(Integer.valueOf(((Number) it.next()).intValue()));
        int iIntValue2 = num2 != null ? num2.intValue() : 0;
        while (it.hasNext()) {
            Integer num3 = (Integer) mapEachCount.get(Integer.valueOf(((Number) it.next()).intValue()));
            int iIntValue3 = num3 != null ? num3.intValue() : 0;
            if (iIntValue2 > iIntValue3) {
                iIntValue2 = iIntValue3;
            }
        }
        ArrayList arrayList3 = new ArrayList();
        for (Object obj2 : list2) {
            Integer num4 = (Integer) mapEachCount.get(Integer.valueOf(((Number) obj2).intValue()));
            if ((num4 != null ? num4.intValue() : 0) == iIntValue2) {
                arrayList3.add(obj2);
            }
        }
        ArrayList arrayList4 = arrayList3;
        return ((Number) arrayList4.get(randomIndex.invoke(Integer.valueOf(arrayList4.size())).intValue())).intValue();
    }
}
