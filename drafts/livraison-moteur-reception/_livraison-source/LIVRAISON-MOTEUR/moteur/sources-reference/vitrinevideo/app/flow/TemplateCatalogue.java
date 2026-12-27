package com.vitrinevideo.app.flow;

import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TemplateCatalogue.kt */
@Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\"\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u0005J\u000e\u0010\u001d\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u0005J\u0018\u0010\u001e\u001a\u00020\u00052\u0006\u0010\u001c\u001a\u00020\u00052\b\b\u0002\u0010\u001f\u001a\u00020\u001bR\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00050\u0013¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00050\u0013¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0015R\u0017\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00050\u0013¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0015¨\u0006 "}, d2 = {"Lcom/vitrinevideo/app/flow/TemplateCatalogue;", "", "<init>", "()V", "RESTAURATION_T1", "", "RESTAURATION_T2", "RESTAURATION_T3", "RESTAURATION_T5", "BEAUTY_COIFFEUR_T1", "BEAUTY_COIFFEUR_T2", "BEAUTY_COIFFEUR_T4", "BEAUTY_COIFFEUSE_T1", "BEAUTY_COIFFEUSE_T2", "BEAUTY_COIFFEUSE_T4", "BEAUTY_ESTHETICIENNE_T1", "BEAUTY_ESTHETICIENNE_T2", "BEAUTY_ESTHETICIENNE_T4", "SUPPORTED_IDS", "", "getSUPPORTED_IDS", "()Ljava/util/Set;", "BEAUTY_IDS", "getBEAUTY_IDS", "BEAUTY_CAPTURE_ONLY_IDS", "getBEAUTY_CAPTURE_ONLY_IDS", "isBeautyCaptureOnly", "", "templateId", "isSupported", "displayName", "french", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TemplateCatalogue {
    public static final TemplateCatalogue INSTANCE = new TemplateCatalogue();
    public static final String RESTAURATION_T1 = "RESTAURATION-T1";
    public static final String RESTAURATION_T2 = "RESTAURATION-T2";
    public static final String RESTAURATION_T3 = "RESTAURATION-T3";
    public static final String RESTAURATION_T5 = "RESTAURATION-T5";
    public static final String BEAUTY_COIFFEUR_T1 = "BEAUTE-COIFFEUR-T1";
    public static final String BEAUTY_COIFFEUR_T2 = "BEAUTE-COIFFEUR-T2";
    public static final String BEAUTY_COIFFEUR_T4 = "BEAUTE-COIFFEUR-T4";
    public static final String BEAUTY_COIFFEUSE_T1 = "BEAUTE-COIFFEUSE-T1";
    public static final String BEAUTY_COIFFEUSE_T2 = "BEAUTE-COIFFEUSE-T2";
    public static final String BEAUTY_COIFFEUSE_T4 = "BEAUTE-COIFFEUSE-T4";
    public static final String BEAUTY_ESTHETICIENNE_T1 = "BEAUTE-ESTHETICIENNE-T1";
    public static final String BEAUTY_ESTHETICIENNE_T2 = "BEAUTE-ESTHETICIENNE-T2";
    public static final String BEAUTY_ESTHETICIENNE_T4 = "BEAUTE-ESTHETICIENNE-T4";
    private static final Set<String> SUPPORTED_IDS = SetsKt.setOf((Object[]) new String[]{"COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4", RESTAURATION_T1, RESTAURATION_T2, RESTAURATION_T3, RESTAURATION_T5, BEAUTY_COIFFEUR_T1, BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUR_T4, BEAUTY_COIFFEUSE_T1, BEAUTY_COIFFEUSE_T2, BEAUTY_COIFFEUSE_T4, BEAUTY_ESTHETICIENNE_T1, BEAUTY_ESTHETICIENNE_T2, BEAUTY_ESTHETICIENNE_T4});
    private static final Set<String> BEAUTY_IDS = SetsKt.setOf((Object[]) new String[]{BEAUTY_COIFFEUR_T1, BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUR_T4, BEAUTY_COIFFEUSE_T1, BEAUTY_COIFFEUSE_T2, BEAUTY_COIFFEUSE_T4, BEAUTY_ESTHETICIENNE_T1, BEAUTY_ESTHETICIENNE_T2, BEAUTY_ESTHETICIENNE_T4});
    private static final Set<String> BEAUTY_CAPTURE_ONLY_IDS = SetsKt.setOf((Object[]) new String[]{BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUR_T4, BEAUTY_COIFFEUSE_T2, BEAUTY_COIFFEUSE_T4, BEAUTY_ESTHETICIENNE_T2, BEAUTY_ESTHETICIENNE_T4});

    private TemplateCatalogue() {
    }

    public final Set<String> getSUPPORTED_IDS() {
        return SUPPORTED_IDS;
    }

    public final Set<String> getBEAUTY_IDS() {
        return BEAUTY_IDS;
    }

    public final Set<String> getBEAUTY_CAPTURE_ONLY_IDS() {
        return BEAUTY_CAPTURE_ONLY_IDS;
    }

    public final boolean isBeautyCaptureOnly(String templateId) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        return BEAUTY_CAPTURE_ONLY_IDS.contains(templateId);
    }

    public final boolean isSupported(String templateId) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        return SUPPORTED_IDS.contains(templateId);
    }

    public static /* synthetic */ String displayName$default(TemplateCatalogue templateCatalogue, String str, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = true;
        }
        return templateCatalogue.displayName(str, z);
    }

    public final String displayName(String templateId, boolean french) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        return Intrinsics.areEqual(templateId, "COMMERCE-T1") ? french ? "Présentation de mon commerce" : "My business presentation" : Intrinsics.areEqual(templateId, "COMMERCE-T2") ? french ? "Nouvel arrivage" : "New arrival" : Intrinsics.areEqual(templateId, "COMMERCE-T3") ? french ? "Démonstration" : "Demonstration" : Intrinsics.areEqual(templateId, "COMMERCE-T4") ? french ? "Promotion" : "Special offer" : Intrinsics.areEqual(templateId, RESTAURATION_T1) ? french ? "Plat du jour" : "Dish of the day" : Intrinsics.areEqual(templateId, RESTAURATION_T2) ? french ? "Avant / Après" : "Before / After" : Intrinsics.areEqual(templateId, RESTAURATION_T3) ? french ? "Coulisses de préparation" : "Behind the preparation" : Intrinsics.areEqual(templateId, RESTAURATION_T5) ? "Formule, combo et offre" : (Intrinsics.areEqual(templateId, BEAUTY_COIFFEUR_T1) || Intrinsics.areEqual(templateId, BEAUTY_COIFFEUSE_T1) || Intrinsics.areEqual(templateId, BEAUTY_ESTHETICIENNE_T1)) ? french ? "Ma vidéo beauté" : "My beauty video" : BEAUTY_CAPTURE_ONLY_IDS.contains(templateId) ? french ? "Guide de capture beauté" : "Beauty capture guide" : french ? "Votre vidéo" : "Your video";
    }
}
