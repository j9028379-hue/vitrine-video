package com.vitrinevideo.engine.api;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: RenderContracts.kt */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u000b\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000b¨\u0006\f"}, d2 = {"Lcom/vitrinevideo/engine/api/RenderStage;", "", "<init>", "(Ljava/lang/String;I)V", "PREFLIGHT", "INTERPRETER", "CAPABILITY_CHECK", "TIMELINE", "AUDIO_DECODE", "VIDEO_RENDER", "POST_VERIFY", "FINALIZE", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class RenderStage {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ RenderStage[] $VALUES;
    public static final RenderStage PREFLIGHT = new RenderStage("PREFLIGHT", 0);
    public static final RenderStage INTERPRETER = new RenderStage("INTERPRETER", 1);
    public static final RenderStage CAPABILITY_CHECK = new RenderStage("CAPABILITY_CHECK", 2);
    public static final RenderStage TIMELINE = new RenderStage("TIMELINE", 3);
    public static final RenderStage AUDIO_DECODE = new RenderStage("AUDIO_DECODE", 4);
    public static final RenderStage VIDEO_RENDER = new RenderStage("VIDEO_RENDER", 5);
    public static final RenderStage POST_VERIFY = new RenderStage("POST_VERIFY", 6);
    public static final RenderStage FINALIZE = new RenderStage("FINALIZE", 7);

    private static final /* synthetic */ RenderStage[] $values() {
        return new RenderStage[]{PREFLIGHT, INTERPRETER, CAPABILITY_CHECK, TIMELINE, AUDIO_DECODE, VIDEO_RENDER, POST_VERIFY, FINALIZE};
    }

    public static EnumEntries<RenderStage> getEntries() {
        return $ENTRIES;
    }

    private RenderStage(String str, int i) {
    }

    static {
        RenderStage[] renderStageArr$values = $values();
        $VALUES = renderStageArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(renderStageArr$values);
    }

    public static RenderStage valueOf(String str) {
        return (RenderStage) Enum.valueOf(RenderStage.class, str);
    }

    public static RenderStage[] values() {
        return (RenderStage[]) $VALUES.clone();
    }
}
