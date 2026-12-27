package com.vitrinevideo.engine.video;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: LowRamEncoderFactory.kt */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B1\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\u0004\b\u0007\u0010\bJ\u000f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0003J\u000f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0003J\u000f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0003J9\u0010\u0010\u001a\u00020\u00002\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u000e\b\u0002\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u000e\b\u0002\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0001J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0014\u001a\u00020\u0015HÖ\u0001J\t\u0010\u0016\u001a\u00020\u0004HÖ\u0001R\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0017\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\n¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/engine/video/CodecProbeSummary;", "", "hardwareAvcEncoders", "", "", "softwareAvcEncoders", "hardwareAvcDecoders", "<init>", "(Ljava/util/List;Ljava/util/List;Ljava/util/List;)V", "getHardwareAvcEncoders", "()Ljava/util/List;", "getSoftwareAvcEncoders", "getHardwareAvcDecoders", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class CodecProbeSummary {
    private final List<String> hardwareAvcDecoders;
    private final List<String> hardwareAvcEncoders;
    private final List<String> softwareAvcEncoders;

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ CodecProbeSummary copy$default(CodecProbeSummary codecProbeSummary, List list, List list2, List list3, int i, Object obj) {
        if ((i & 1) != 0) {
            list = codecProbeSummary.hardwareAvcEncoders;
        }
        if ((i & 2) != 0) {
            list2 = codecProbeSummary.softwareAvcEncoders;
        }
        if ((i & 4) != 0) {
            list3 = codecProbeSummary.hardwareAvcDecoders;
        }
        return codecProbeSummary.copy(list, list2, list3);
    }

    public final List<String> component1() {
        return this.hardwareAvcEncoders;
    }

    public final List<String> component2() {
        return this.softwareAvcEncoders;
    }

    public final List<String> component3() {
        return this.hardwareAvcDecoders;
    }

    public final CodecProbeSummary copy(List<String> hardwareAvcEncoders, List<String> softwareAvcEncoders, List<String> hardwareAvcDecoders) {
        Intrinsics.checkNotNullParameter(hardwareAvcEncoders, "hardwareAvcEncoders");
        Intrinsics.checkNotNullParameter(softwareAvcEncoders, "softwareAvcEncoders");
        Intrinsics.checkNotNullParameter(hardwareAvcDecoders, "hardwareAvcDecoders");
        return new CodecProbeSummary(hardwareAvcEncoders, softwareAvcEncoders, hardwareAvcDecoders);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CodecProbeSummary)) {
            return false;
        }
        CodecProbeSummary codecProbeSummary = (CodecProbeSummary) other;
        return Intrinsics.areEqual(this.hardwareAvcEncoders, codecProbeSummary.hardwareAvcEncoders) && Intrinsics.areEqual(this.softwareAvcEncoders, codecProbeSummary.softwareAvcEncoders) && Intrinsics.areEqual(this.hardwareAvcDecoders, codecProbeSummary.hardwareAvcDecoders);
    }

    public int hashCode() {
        return (((this.hardwareAvcEncoders.hashCode() * 31) + this.softwareAvcEncoders.hashCode()) * 31) + this.hardwareAvcDecoders.hashCode();
    }

    public String toString() {
        return "CodecProbeSummary(hardwareAvcEncoders=" + this.hardwareAvcEncoders + ", softwareAvcEncoders=" + this.softwareAvcEncoders + ", hardwareAvcDecoders=" + this.hardwareAvcDecoders + ")";
    }

    public CodecProbeSummary(List<String> hardwareAvcEncoders, List<String> softwareAvcEncoders, List<String> hardwareAvcDecoders) {
        Intrinsics.checkNotNullParameter(hardwareAvcEncoders, "hardwareAvcEncoders");
        Intrinsics.checkNotNullParameter(softwareAvcEncoders, "softwareAvcEncoders");
        Intrinsics.checkNotNullParameter(hardwareAvcDecoders, "hardwareAvcDecoders");
        this.hardwareAvcEncoders = hardwareAvcEncoders;
        this.softwareAvcEncoders = softwareAvcEncoders;
        this.hardwareAvcDecoders = hardwareAvcDecoders;
    }

    public final List<String> getHardwareAvcEncoders() {
        return this.hardwareAvcEncoders;
    }

    public final List<String> getSoftwareAvcEncoders() {
        return this.softwareAvcEncoders;
    }

    public final List<String> getHardwareAvcDecoders() {
        return this.hardwareAvcDecoders;
    }
}
