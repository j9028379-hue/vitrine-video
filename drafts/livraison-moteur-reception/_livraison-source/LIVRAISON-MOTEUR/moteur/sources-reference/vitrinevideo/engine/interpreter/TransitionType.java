package com.vitrinevideo.engine.interpreter;

import com.vitrinevideo.engine.capabilities.CapabilityId;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0019\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0019\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013j\u0002\b\u0014j\u0002\b\u0015j\u0002\b\u0016j\u0002\b\u0017j\u0002\b\u0018j\u0002\b\u0019j\u0002\b\u001aj\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001d¨\u0006\u001e"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/TransitionType;", "", "wireName", "", "capability", "Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "<init>", "(Ljava/lang/String;ILjava/lang/String;Lcom/vitrinevideo/engine/capabilities/CapabilityId;)V", "getWireName", "()Ljava/lang/String;", "getCapability", "()Lcom/vitrinevideo/engine/capabilities/CapabilityId;", "CUT", "QUATRE_VOLETS", "CASE_VERS_PLEIN_CADRE", "BALAYAGE_DIAGONAL", "WIPE_DIRECTIONNEL", "CROSSFADE", "RADIAL_IRIS", "DIAGONAL_PUSH", "SPLIT_SLIDE", "PUNCH", "LAMELLES_OUVERTURE", "LAMELLES_FERMETURE", "ECLAT_COLORE", "PAPIER_OBLIQUE", "POUSSEE_VOILE", "FENTE_HORIZONTALE", "TRANCHE_PIP", "BANDE_OBLIQUE_RECUL", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TransitionType {
    private static final /* synthetic */ EnumEntries $ENTRIES;
    private static final /* synthetic */ TransitionType[] $VALUES;
    private final CapabilityId capability;
    private final String wireName;
    public static final TransitionType CUT = new TransitionType("CUT", 0, "cut_sec", CapabilityId.TRANSITION_CUT);
    public static final TransitionType QUATRE_VOLETS = new TransitionType("QUATRE_VOLETS", 1, "quatre_volets", CapabilityId.TRANSITION_QUATRE_VOLETS);
    public static final TransitionType CASE_VERS_PLEIN_CADRE = new TransitionType("CASE_VERS_PLEIN_CADRE", 2, "case_vers_plein_cadre", CapabilityId.TRANSITION_CASE_VERS_PLEIN_CADRE);
    public static final TransitionType BALAYAGE_DIAGONAL = new TransitionType("BALAYAGE_DIAGONAL", 3, "balayage_diagonal", CapabilityId.TRANSITION_BALAYAGE_DIAGONAL);
    public static final TransitionType WIPE_DIRECTIONNEL = new TransitionType("WIPE_DIRECTIONNEL", 4, "wipe_directionnel", CapabilityId.TRANSITION_WIPE_DIRECTIONNEL);
    public static final TransitionType CROSSFADE = new TransitionType("CROSSFADE", 5, "fondu_court_crossfade", CapabilityId.TRANSITION_CROSSFADE);
    public static final TransitionType RADIAL_IRIS = new TransitionType("RADIAL_IRIS", 6, "radial_iris", CapabilityId.TRANSITION_RADIAL_IRIS);
    public static final TransitionType DIAGONAL_PUSH = new TransitionType("DIAGONAL_PUSH", 7, "diagonal_push", CapabilityId.TRANSITION_DIAGONAL_PUSH);
    public static final TransitionType SPLIT_SLIDE = new TransitionType("SPLIT_SLIDE", 8, "split_slide", CapabilityId.TRANSITION_SPLIT_SLIDE);
    public static final TransitionType PUNCH = new TransitionType("PUNCH", 9, "punch_cut", CapabilityId.TRANSITION_PUNCH);
    public static final TransitionType LAMELLES_OUVERTURE = new TransitionType("LAMELLES_OUVERTURE", 10, "lamelles_ouverture", CapabilityId.TRANSITION_LAMELLES_OUVERTURE);
    public static final TransitionType LAMELLES_FERMETURE = new TransitionType("LAMELLES_FERMETURE", 11, "lamelles_fermeture", CapabilityId.TRANSITION_LAMELLES_FERMETURE);
    public static final TransitionType ECLAT_COLORE = new TransitionType("ECLAT_COLORE", 12, "eclat_colore", CapabilityId.TRANSITION_ECLAT_COLORE);
    public static final TransitionType PAPIER_OBLIQUE = new TransitionType("PAPIER_OBLIQUE", 13, "papier_oblique", CapabilityId.TRANSITION_PAPIER_OBLIQUE);
    public static final TransitionType POUSSEE_VOILE = new TransitionType("POUSSEE_VOILE", 14, "poussee_voile", CapabilityId.TRANSITION_POUSSEE_VOILE);
    public static final TransitionType FENTE_HORIZONTALE = new TransitionType("FENTE_HORIZONTALE", 15, "fente_horizontale", CapabilityId.TRANSITION_FENTE_HORIZONTALE);
    public static final TransitionType TRANCHE_PIP = new TransitionType("TRANCHE_PIP", 16, "tranche_pip", CapabilityId.TRANSITION_TRANCHE_PIP);
    public static final TransitionType BANDE_OBLIQUE_RECUL = new TransitionType("BANDE_OBLIQUE_RECUL", 17, "bande_oblique_recul", CapabilityId.TRANSITION_BANDE_OBLIQUE_RECUL);

    private static final /* synthetic */ TransitionType[] $values() {
        return new TransitionType[]{CUT, QUATRE_VOLETS, CASE_VERS_PLEIN_CADRE, BALAYAGE_DIAGONAL, WIPE_DIRECTIONNEL, CROSSFADE, RADIAL_IRIS, DIAGONAL_PUSH, SPLIT_SLIDE, PUNCH, LAMELLES_OUVERTURE, LAMELLES_FERMETURE, ECLAT_COLORE, PAPIER_OBLIQUE, POUSSEE_VOILE, FENTE_HORIZONTALE, TRANCHE_PIP, BANDE_OBLIQUE_RECUL};
    }

    public static EnumEntries<TransitionType> getEntries() {
        return $ENTRIES;
    }

    private TransitionType(String str, int i, String str2, CapabilityId capabilityId) {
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
        TransitionType[] transitionTypeArr$values = $values();
        $VALUES = transitionTypeArr$values;
        $ENTRIES = EnumEntriesKt.enumEntries(transitionTypeArr$values);
    }

    public static TransitionType valueOf(String str) {
        return (TransitionType) Enum.valueOf(TransitionType.class, str);
    }

    public static TransitionType[] values() {
        return (TransitionType[]) $VALUES.clone();
    }
}
