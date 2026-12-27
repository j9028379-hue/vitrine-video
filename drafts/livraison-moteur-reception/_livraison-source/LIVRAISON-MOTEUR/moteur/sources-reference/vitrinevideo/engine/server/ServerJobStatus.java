package com.vitrinevideo.engine.server;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/vitrinevideo/engine/server/ServerJobStatus;", "", "<init>", "(Ljava/lang/String;I)V", "PENDING_UPLOAD", "QUEUED", "PROCESSING", "COMPLETED", "FAILED", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class ServerJobStatus {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ ServerJobStatus[] $VALUES;
    public static final ServerJobStatus PENDING_UPLOAD = new ServerJobStatus("PENDING_UPLOAD", 0);
    public static final ServerJobStatus QUEUED = new ServerJobStatus("QUEUED", 1);
    public static final ServerJobStatus PROCESSING = new ServerJobStatus("PROCESSING", 2);
    public static final ServerJobStatus COMPLETED = new ServerJobStatus("COMPLETED", 3);
    public static final ServerJobStatus FAILED = new ServerJobStatus("FAILED", 4);

    private static final /* synthetic */ ServerJobStatus[] $values() {
        return new ServerJobStatus[]{PENDING_UPLOAD, QUEUED, PROCESSING, COMPLETED, FAILED};
    }

    public static EnumEntries<ServerJobStatus> getEntries() {
        return $ENTRIES;
    }

    private ServerJobStatus(String str, int i) {
    }

    static {
        ServerJobStatus[] serverJobStatusArr$values = $values();
        $VALUES = serverJobStatusArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(serverJobStatusArr$values);
    }

    public static ServerJobStatus valueOf(String str) {
        return (ServerJobStatus) Enum.valueOf(ServerJobStatus.class, str);
    }

    public static ServerJobStatus[] values() {
        return (ServerJobStatus[]) $VALUES.clone();
    }
}
