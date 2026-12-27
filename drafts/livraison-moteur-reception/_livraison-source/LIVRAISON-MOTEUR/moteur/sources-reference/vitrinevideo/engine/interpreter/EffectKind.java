package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.capabilities.CapabilityId;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0019\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012¨\u0006\u0013"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/EffectKind;", "", "wireName", "", "capability", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "<init>", "(Ljava/lang/String;ILjava/lang/String;Lcom/vitrinevideo/engine/capabilities/CapabilityId;)V", "getWireName", "()Ljava/lang/String;", "getCapability", "()Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "ZOOM", "VEIL", "GLOW", "FREEZE_CROSSFADE", "BLURRED_OVERLAY", "SCRIM", "FINAL_FADE", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class EffectKind {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ EffectKind[] $VALUES;
    private final CapabilityId capability;
    private final String wireName;
    public static final EffectKind ZOOM = new EffectKind("ZOOM", 0, "zoom", CapabilityId.VIDEO_EFFECT_ZOOM);
    public static final EffectKind VEIL = new EffectKind("VEIL", 1, "color_veil", CapabilityId.VIDEO_EFFECT_COLOR_VEIL);
    public static final EffectKind GLOW = new EffectKind("GLOW", 2, "local_glow", CapabilityId.VIDEO_EFFECT_LOCAL_GLOW);
    public static final EffectKind FREEZE_CROSSFADE = new EffectKind("FREEZE_CROSSFADE", 3, "freeze_crossfade", CapabilityId.VIDEO_EFFECT_FREEZE_CROSSFADE);
    public static final EffectKind BLURRED_OVERLAY = new EffectKind("BLURRED_OVERLAY", 4, "blurred_overlay", CapabilityId.VIDEO_EFFECT_BLURRED_OVERLAY);
    public static final EffectKind SCRIM = new EffectKind("SCRIM", 5, "text_scrim", CapabilityId.VIDEO_EFFECT_TEXT_SCRIM);
    public static final EffectKind FINAL_FADE = new EffectKind("FINAL_FADE", 6, "final_fade", CapabilityId.VIDEO_EFFECT_FINAL_FADE);

    private static final /* synthetic */ EffectKind[] $values() {
        return new EffectKind[]{ZOOM, VEIL, GLOW, FREEZE_CROSSFADE, BLURRED_OVERLAY, SCRIM, FINAL_FADE};
    }

    public static EnumEntries<EffectKind> getEntries() {
        return $ENTRIES;
    }

    private EffectKind(String str, int i, String str2, CapabilityId capabilityId) {
        this.wireName = str2;
        this.capability = capabilityId;
    }

    public final CapabilityId getCapability() {
        return this.capability;
    }

    public final String getWireName() {
        return this.wireName;
    }

    static {
        EffectKind[] effectKindArr$values = $values();
        $VALUES = effectKindArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(effectKindArr$values);
    }

    public static EffectKind valueOf(String str) {
        return (EffectKind) Enum.valueOf(EffectKind.class, str);
    }

    public static EffectKind[] values() {
        return (EffectKind[]) $VALUES.clone();
    }
}
