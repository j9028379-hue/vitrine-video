package com.vitrinevideo.app.flow;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/vitrinevideo/app/flow/AppExecutionMode;", "", "<init>", "(Ljava/lang/String;I)V", "REAL_APPLICATION", "TECHNICAL_TEST", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AppExecutionMode {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ AppExecutionMode[] $VALUES;
    public static final AppExecutionMode REAL_APPLICATION = new AppExecutionMode("REAL_APPLICATION", 0);
    public static final AppExecutionMode TECHNICAL_TEST = new AppExecutionMode("TECHNICAL_TEST", 1);

    private static final /* synthetic */ AppExecutionMode[] $values() {
        return new AppExecutionMode[]{REAL_APPLICATION, TECHNICAL_TEST};
    }

    public static EnumEntries<AppExecutionMode> getEntries() {
        return $ENTRIES;
    }

    private AppExecutionMode(String str, int i) {
    }

    static {
        AppExecutionMode[] appExecutionModeArr$values = $values();
        $VALUES = appExecutionModeArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(appExecutionModeArr$values);
    }

    public static AppExecutionMode valueOf(String str) {
        return (AppExecutionMode) Enum.valueOf(AppExecutionMode.class, str);
    }

    public static AppExecutionMode[] values() {
        return (AppExecutionMode[]) $VALUES.clone();
    }
}
