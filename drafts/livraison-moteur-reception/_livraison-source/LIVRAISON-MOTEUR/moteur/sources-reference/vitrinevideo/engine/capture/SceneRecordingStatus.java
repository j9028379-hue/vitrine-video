package com.vitrinevideo.engine.capture;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneRecordingStatus;", "", "<init>", "(Ljava/lang/String;I)V", "NOT_STARTED", "RECORDING", "COMPLETED", "INTERRUPTED", "FAILED", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class SceneRecordingStatus {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ SceneRecordingStatus[] $VALUES;
    public static final SceneRecordingStatus NOT_STARTED = new SceneRecordingStatus("NOT_STARTED", 0);
    public static final SceneRecordingStatus RECORDING = new SceneRecordingStatus("RECORDING", 1);
    public static final SceneRecordingStatus COMPLETED = new SceneRecordingStatus("COMPLETED", 2);
    public static final SceneRecordingStatus INTERRUPTED = new SceneRecordingStatus("INTERRUPTED", 3);
    public static final SceneRecordingStatus FAILED = new SceneRecordingStatus("FAILED", 4);

    private static final /* synthetic */ SceneRecordingStatus[] $values() {
        return new SceneRecordingStatus[]{NOT_STARTED, RECORDING, COMPLETED, INTERRUPTED, FAILED};
    }

    public static EnumEntries<SceneRecordingStatus> getEntries() {
        return $ENTRIES;
    }

    private SceneRecordingStatus(String str, int i) {
    }

    static {
        SceneRecordingStatus[] sceneRecordingStatusArr$values = $values();
        $VALUES = sceneRecordingStatusArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(sceneRecordingStatusArr$values);
    }

    public static SceneRecordingStatus valueOf(String str) {
        return (SceneRecordingStatus) Enum.valueOf(SceneRecordingStatus.class, str);
    }

    public static SceneRecordingStatus[] values() {
        return (SceneRecordingStatus[]) $VALUES.clone();
    }
}
