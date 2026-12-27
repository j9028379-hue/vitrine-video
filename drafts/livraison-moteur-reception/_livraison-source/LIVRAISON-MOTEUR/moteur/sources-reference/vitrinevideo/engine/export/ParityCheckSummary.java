package com.vitrinevideo.engine.export;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GoldenParityVerifier.kt */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\u000f\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B+\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J\u000f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J3\u0010\u0012\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0001J\u0013\u0010\u0013\u001a\u00020\u00032\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\r¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/engine/export/ParityCheckSummary;", "", "passed", "", "checkedItems", "", "", "mismatches", "<init>", "(ZLjava/util/List;Ljava/util/List;)V", "getPassed", "()Z", "getCheckedItems", "()Ljava/util/List;", "getMismatches", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class ParityCheckSummary {
    private final List<String> checkedItems;
    private final List<String> mismatches;
    private final boolean passed;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ParityCheckSummary copy$default(ParityCheckSummary parityCheckSummary, boolean z, List list, List list2, int i, Object obj) {
        if ((i & 1) != 0) {
            z = parityCheckSummary.passed;
        }
        if ((i & 2) != 0) {
            list = parityCheckSummary.checkedItems;
        }
        if ((i & 4) != 0) {
            list2 = parityCheckSummary.mismatches;
        }
        return parityCheckSummary.copy(z, list, list2);
    }

    /* renamed from: component1, reason: from getter */
    public final boolean getPassed() {
        return this.passed;
    }

    public final List<String> component2() {
        return this.checkedItems;
    }

    public final List<String> component3() {
        return this.mismatches;
    }

    public final ParityCheckSummary copy(boolean passed, List<String> checkedItems, List<String> mismatches) {
        Intrinsics.checkNotNullParameter(checkedItems, "checkedItems");
        Intrinsics.checkNotNullParameter(mismatches, "mismatches");
        return new ParityCheckSummary(passed, checkedItems, mismatches);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ParityCheckSummary)) {
            return false;
        }
        ParityCheckSummary parityCheckSummary = (ParityCheckSummary) other;
        return this.passed == parityCheckSummary.passed && Intrinsics.areEqual(this.checkedItems, parityCheckSummary.checkedItems) && Intrinsics.areEqual(this.mismatches, parityCheckSummary.mismatches);
    }

    public int hashCode() {
        return (((EngineConfig$$ExternalSyntheticBackport0.m(this.passed) * 31) + this.checkedItems.hashCode()) * 31) + this.mismatches.hashCode();
    }

    public String toString() {
        return "ParityCheckSummary(passed=" + this.passed + ", checkedItems=" + this.checkedItems + ", mismatches=" + this.mismatches + ")";
    }

    public ParityCheckSummary(boolean z, List<String> checkedItems, List<String> mismatches) {
        Intrinsics.checkNotNullParameter(checkedItems, "checkedItems");
        Intrinsics.checkNotNullParameter(mismatches, "mismatches");
        this.passed = z;
        this.checkedItems = checkedItems;
        this.mismatches = mismatches;
    }

    public final boolean getPassed() {
        return this.passed;
    }

    public final List<String> getCheckedItems() {
        return this.checkedItems;
    }

    public final List<String> getMismatches() {
        return this.mismatches;
    }
}
