package com.vitrinevideo.app.flow;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: AppCaptureContract.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/vitrinevideo/app/flow/CaptureSource;", "", "<init>", "(Ljava/lang/String;I)V", "CAMERAX_REAL", "TECHNICAL_FIXTURE", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CaptureSource {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ CaptureSource[] $VALUES;
    public static final CaptureSource CAMERAX_REAL = new CaptureSource("CAMERAX_REAL", 0);
    public static final CaptureSource TECHNICAL_FIXTURE = new CaptureSource("TECHNICAL_FIXTURE", 1);

    private static final /* synthetic */ CaptureSource[] $values() {
        return new CaptureSource[]{CAMERAX_REAL, TECHNICAL_FIXTURE};
    }

    public static EnumEntries<CaptureSource> getEntries() {
        return $ENTRIES;
    }

    private CaptureSource(String str, int i) {
    }

    static {
        CaptureSource[] captureSourceArr$values = $values();
        $VALUES = captureSourceArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(captureSourceArr$values);
    }

    public static CaptureSource valueOf(String str) {
        return (CaptureSource) Enum.valueOf(CaptureSource.class, str);
    }

    public static CaptureSource[] values() {
        return (CaptureSource[]) $VALUES.clone();
    }
}
