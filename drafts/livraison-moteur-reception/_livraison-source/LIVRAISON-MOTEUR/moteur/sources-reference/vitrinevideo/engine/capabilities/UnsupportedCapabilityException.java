package com.vitrinevideo.engine.capabilities;

import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: CapabilityId.kt */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\u0006\u0018\u00002\u00060\u0001j\u0002`\u0002B\u001d\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0004\b\u0007\u0010\bR\u0017\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000b"}, d2 = {"Lcom/vitrinevideo/engine/capabilities/UnsupportedCapabilityException;", "Ljava/lang/IllegalArgumentException;", "Lkotlin/IllegalArgumentException;", "unsupportedCapabilities", "", "", "message", "<init>", "(Ljava/util/List;Ljava/lang/String;)V", "getUnsupportedCapabilities", "()Ljava/util/List;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class UnsupportedCapabilityException extends IllegalArgumentException {
    private final List<String> unsupportedCapabilities;

    public final List<String> getUnsupportedCapabilities() {
        return this.unsupportedCapabilities;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public UnsupportedCapabilityException(List<String> unsupportedCapabilities, String message) {
        super(message);
        Intrinsics.checkNotNullParameter(unsupportedCapabilities, "unsupportedCapabilities");
        Intrinsics.checkNotNullParameter(message, "message");
        this.unsupportedCapabilities = unsupportedCapabilities;
    }
}
