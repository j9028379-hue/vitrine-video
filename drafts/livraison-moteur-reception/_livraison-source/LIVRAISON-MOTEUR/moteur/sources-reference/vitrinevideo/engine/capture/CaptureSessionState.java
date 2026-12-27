package com.vitrinevideo.engine.capture;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/vitrinevideo/engine/capture/CaptureSessionState;", "", "<init>", "(Ljava/lang/String;I)V", "RECORDING", "READY_FOR_RENDER", "INTERRUPTED", "RENDERED", "FAILED", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CaptureSessionState {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ CaptureSessionState[] $VALUES;
    public static final CaptureSessionState RECORDING = new CaptureSessionState("RECORDING", 0);
    public static final CaptureSessionState READY_FOR_RENDER = new CaptureSessionState("READY_FOR_RENDER", 1);
    public static final CaptureSessionState INTERRUPTED = new CaptureSessionState("INTERRUPTED", 2);
    public static final CaptureSessionState RENDERED = new CaptureSessionState("RENDERED", 3);
    public static final CaptureSessionState FAILED = new CaptureSessionState("FAILED", 4);

    private static final /* synthetic */ CaptureSessionState[] $values() {
        return new CaptureSessionState[]{RECORDING, READY_FOR_RENDER, INTERRUPTED, RENDERED, FAILED};
    }

    public static EnumEntries<CaptureSessionState> getEntries() {
        return $ENTRIES;
    }

    private CaptureSessionState(String str, int i) {
    }

    static {
        CaptureSessionState[] captureSessionStateArr$values = $values();
        $VALUES = captureSessionStateArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(captureSessionStateArr$values);
    }

    public static CaptureSessionState valueOf(String str) {
        return (CaptureSessionState) Enum.valueOf(CaptureSessionState.class, str);
    }

    public static CaptureSessionState[] values() {
        return (CaptureSessionState[]) $VALUES.clone();
    }
}
