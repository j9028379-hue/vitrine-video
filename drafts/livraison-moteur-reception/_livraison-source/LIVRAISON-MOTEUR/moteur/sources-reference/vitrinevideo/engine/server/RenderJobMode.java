package com.vitrinevideo.engine.server;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: ServerSyncContract.kt */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u0011\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\n¨\u0006\f"}, d2 = {"Lcom/vitrinevideo/engine/server/RenderJobMode;", "", "wireValue", "", "<init>", "(Ljava/lang/String;ILjava/lang/String;)V", "getWireValue", "()Ljava/lang/String;", "LOCAL_DEVICE", "PREVIEW_PROXY", "FINAL_EXPORT", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class RenderJobMode {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ RenderJobMode[] $VALUES;

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE;
    private final String wireValue;
    public static final RenderJobMode LOCAL_DEVICE = new RenderJobMode("LOCAL_DEVICE", 0, "local_device");
    public static final RenderJobMode PREVIEW_PROXY = new RenderJobMode("PREVIEW_PROXY", 1, "preview_proxy");
    public static final RenderJobMode FINAL_EXPORT = new RenderJobMode("FINAL_EXPORT", 2, "final_export");

    private static final /* synthetic */ RenderJobMode[] $values() {
        return new RenderJobMode[]{LOCAL_DEVICE, PREVIEW_PROXY, FINAL_EXPORT};
    }

    public static EnumEntries<RenderJobMode> getEntries() {
        return $ENTRIES;
    }

    private RenderJobMode(String str, int i, String str2) {
        this.wireValue = str2;
    }

    public final String getWireValue() {
        return this.wireValue;
    }

    static {
        RenderJobMode[] renderJobModeArr$values = $values();
        $VALUES = renderJobModeArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(renderJobModeArr$values);
        INSTANCE = new Companion(null);
    }

    /* compiled from: ServerSyncContract.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0010\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/server/RenderJobMode$Companion;", "", "<init>", "()V", "fromWire", "Lcom/vitrinevideo/engine/server/RenderJobMode;", "value", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final RenderJobMode fromWire(String value) {
            return Intrinsics.areEqual(value, "preview_proxy") ? RenderJobMode.PREVIEW_PROXY : Intrinsics.areEqual(value, "local_device") ? RenderJobMode.LOCAL_DEVICE : RenderJobMode.FINAL_EXPORT;
        }
    }

    public static RenderJobMode valueOf(String str) {
        return (RenderJobMode) Enum.valueOf(RenderJobMode.class, str);
    }

    public static RenderJobMode[] values() {
        return (RenderJobMode[]) $VALUES.clone();
    }
}
