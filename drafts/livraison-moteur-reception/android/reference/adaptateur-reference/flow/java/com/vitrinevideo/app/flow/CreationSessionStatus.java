package com.vitrinevideo.app.flow;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: SessionLifecycleManager.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/app/flow/CreationSessionStatus;", "", "<init>", "(Ljava/lang/String;I)V", "DRAFT", "RECORDING", "READY_FOR_RENDER", "RENDERING", "FAILED_PRESERVED", "COMPLETED_CLEANED", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CreationSessionStatus {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ CreationSessionStatus[] $VALUES;
    public static final CreationSessionStatus DRAFT = new CreationSessionStatus("DRAFT", 0);
    public static final CreationSessionStatus RECORDING = new CreationSessionStatus("RECORDING", 1);
    public static final CreationSessionStatus READY_FOR_RENDER = new CreationSessionStatus("READY_FOR_RENDER", 2);
    public static final CreationSessionStatus RENDERING = new CreationSessionStatus("RENDERING", 3);
    public static final CreationSessionStatus FAILED_PRESERVED = new CreationSessionStatus("FAILED_PRESERVED", 4);
    public static final CreationSessionStatus COMPLETED_CLEANED = new CreationSessionStatus("COMPLETED_CLEANED", 5);

    private static final /* synthetic */ CreationSessionStatus[] $values() {
        return new CreationSessionStatus[]{DRAFT, RECORDING, READY_FOR_RENDER, RENDERING, FAILED_PRESERVED, COMPLETED_CLEANED};
    }

    public static EnumEntries<CreationSessionStatus> getEntries() {
        return $ENTRIES;
    }

    private CreationSessionStatus(String str, int i) {
    }

    static {
        CreationSessionStatus[] creationSessionStatusArr$values = $values();
        $VALUES = creationSessionStatusArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(creationSessionStatusArr$values);
    }

    public static CreationSessionStatus valueOf(String str) {
        return (CreationSessionStatus) Enum.valueOf(CreationSessionStatus.class, str);
    }

    public static CreationSessionStatus[] values() {
        return (CreationSessionStatus[]) $VALUES.clone();
    }
}
