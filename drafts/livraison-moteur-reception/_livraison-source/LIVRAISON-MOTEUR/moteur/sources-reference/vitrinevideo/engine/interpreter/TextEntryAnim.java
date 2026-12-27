package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.capabilities.CapabilityId;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0019\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012¨\u0006\u0013"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TextEntryAnim;", "", "wireName", "", "capability", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "<init>", "(Ljava/lang/String;ILjava/lang/String;Lcom/vitrinevideo/engine/capabilities/CapabilityId;)V", "getWireName", "()Ljava/lang/String;", "getCapability", "()Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "COUPE", "FONDU", "VAGUE", "SLIDE_POP", "PLUME", "LEVER", "VAGUE_REVEAL", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TextEntryAnim {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ TextEntryAnim[] $VALUES;
    private final CapabilityId capability;
    private final String wireName;
    public static final TextEntryAnim COUPE = new TextEntryAnim("COUPE", 0, "coupe", CapabilityId.TEXT_ANIM_COUPE);
    public static final TextEntryAnim FONDU = new TextEntryAnim("FONDU", 1, "fondu", CapabilityId.TEXT_ANIM_FONDU);
    public static final TextEntryAnim VAGUE = new TextEntryAnim("VAGUE", 2, "vague", CapabilityId.TEXT_ANIM_VAGUE_CHAR);
    public static final TextEntryAnim SLIDE_POP = new TextEntryAnim("SLIDE_POP", 3, "slide_pop", CapabilityId.TEXT_ANIM_SLIDE_POP);
    public static final TextEntryAnim PLUME = new TextEntryAnim("PLUME", 4, "plume", CapabilityId.TEXT_ANIM_PLUME);
    public static final TextEntryAnim LEVER = new TextEntryAnim("LEVER", 5, "lever", CapabilityId.TEXT_ANIM_LEVER);
    public static final TextEntryAnim VAGUE_REVEAL = new TextEntryAnim("VAGUE_REVEAL", 6, "vague_reveal", CapabilityId.TEXT_ANIM_VAGUE_REVEAL);

    private static final /* synthetic */ TextEntryAnim[] $values() {
        return new TextEntryAnim[]{COUPE, FONDU, VAGUE, SLIDE_POP, PLUME, LEVER, VAGUE_REVEAL};
    }

    public static EnumEntries<TextEntryAnim> getEntries() {
        return $ENTRIES;
    }

    private TextEntryAnim(String str, int i, String str2, CapabilityId capabilityId) {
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
        TextEntryAnim[] textEntryAnimArr$values = $values();
        $VALUES = textEntryAnimArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(textEntryAnimArr$values);
    }

    public static TextEntryAnim valueOf(String str) {
        return (TextEntryAnim) Enum.valueOf(TextEntryAnim.class, str);
    }

    public static TextEntryAnim[] values() {
        return (TextEntryAnim[]) $VALUES.clone();
    }
}
