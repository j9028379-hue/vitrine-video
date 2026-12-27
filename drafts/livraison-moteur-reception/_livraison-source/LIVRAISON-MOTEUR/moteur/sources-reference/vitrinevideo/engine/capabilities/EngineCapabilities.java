package com.vitrinevideo.engine.capabilities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: CapabilityId.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\"\u0010\t\u001a\u00020\n2\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rJ\u0018\u0010\u000f\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000e0\u00100\rR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\b¨\u0006\u0011"}, d2 = {"Lcom/vitrinevideo/engine/capabilities/EngineCapabilities;", "", "<init>", "()V", "supported", "", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "getSupported", "()Ljava/util/Set;", "assertSupported", "", "required", "unknownWireNames", "", "", "catalogSummary", "Lkotlin/Pair;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EngineCapabilities {
    public static final EngineCapabilities INSTANCE = new EngineCapabilities();
    private static final Set<CapabilityId> supported = ArraysKt.toSet(CapabilityId.values());

    private EngineCapabilities() {
    }

    public final Set<CapabilityId> getSupported() {
        return supported;
    }

    public final void assertSupported(Set<? extends CapabilityId> required, List<String> unknownWireNames) {
        Intrinsics.checkNotNullParameter(required, "required");
        Intrinsics.checkNotNullParameter(unknownWireNames, "unknownWireNames");
        ArrayList arrayList = new ArrayList();
        for (Object obj : required) {
            if (!supported.contains((CapabilityId) obj)) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(arrayList2, 10));
        Iterator it = arrayList2.iterator();
        while (it.hasNext()) {
            arrayList3.add(((CapabilityId) it.next()).getWireName());
        }
        List listPlus = CollectionsKt.plus((Collection) arrayList3, (Iterable) unknownWireNames);
        if (listPlus.isEmpty()) {
            return;
        }
        throw new UnsupportedCapabilityException(listPlus, "Capacités non prises en charge par le moteur: " + CollectionsKt.joinToString$default(listPlus, ", ", null, null, 0, null, null, 62, null));
    }

    public final List<Pair<String, String>> catalogSummary() {
        Set<CapabilityId> set = supported;
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(set, 10));
        for (CapabilityId capabilityId : set) {
            arrayList.add(TuplesKt.to(capabilityId.getWireName(), capabilityId.getDescription()));
        }
        return arrayList;
    }
}
