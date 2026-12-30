package com.vitrinevideo.app.flow

/**
 * One authoritative list of template IDs shipped in this APK. Commerce T1-T4
 * remain unchanged. Restauration T1/T2/T3/T5 are independent packages; there is
 * no Restauration T4 testimonial.
 *
 * V18.9 : les identités Beauty sont associées à trois packages sources partagés
 * (matrice copy-call) : T1 → RESTAURATION-T2 1.0.0, T2 → COMMERCE-T1 2.0.0,
 * T4 → RESTAURATION-T5 1.0.0. Ces associations permettent de réutiliser les
 * formulaires, guides et contrats des packages sources. Les formats T1 suivent
 * le parcours de rendu existant ; les formats T2/T4 restent capture-only (les
 * IDs capture-only restent listés ci-dessous). Les identités de session Beauty
 * restent distinctes des identités techniques des packages sources.
 */
object TemplateCatalogue {
    const val RESTAURATION_T1 = "RESTAURATION-T1"
    const val RESTAURATION_T2 = "RESTAURATION-T2"
    const val RESTAURATION_T3 = "RESTAURATION-T3"
    const val RESTAURATION_T5 = "RESTAURATION-T5"
    const val BEAUTY_COIFFEUR_T1 = "BEAUTE-COIFFEUR-T1"
    const val BEAUTY_COIFFEUR_T2 = "BEAUTE-COIFFEUR-T2"
    const val BEAUTY_COIFFEUR_T4 = "BEAUTE-COIFFEUR-T4"
    const val BEAUTY_COIFFEUSE_T1 = "BEAUTE-COIFFEUSE-T1"
    const val BEAUTY_COIFFEUSE_T2 = "BEAUTE-COIFFEUSE-T2"
    const val BEAUTY_COIFFEUSE_T4 = "BEAUTE-COIFFEUSE-T4"
    const val BEAUTY_ESTHETICIENNE_T1 = "BEAUTE-ESTHETICIENNE-T1"
    const val BEAUTY_ESTHETICIENNE_T2 = "BEAUTE-ESTHETICIENNE-T2"
    const val BEAUTY_ESTHETICIENNE_T4 = "BEAUTE-ESTHETICIENNE-T4"

    val SUPPORTED_IDS: Set<String> = setOf(
        "COMMERCE-T1",
        "COMMERCE-T2",
        "COMMERCE-T3",
        "COMMERCE-T4",
        RESTAURATION_T1,
        RESTAURATION_T2,
        RESTAURATION_T3,
        RESTAURATION_T5,
        BEAUTY_COIFFEUR_T1, BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUR_T4,
        BEAUTY_COIFFEUSE_T1, BEAUTY_COIFFEUSE_T2, BEAUTY_COIFFEUSE_T4,
        BEAUTY_ESTHETICIENNE_T1, BEAUTY_ESTHETICIENNE_T2, BEAUTY_ESTHETICIENNE_T4
    )

    val BEAUTY_IDS: Set<String> = setOf(
        BEAUTY_COIFFEUR_T1, BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUR_T4,
        BEAUTY_COIFFEUSE_T1, BEAUTY_COIFFEUSE_T2, BEAUTY_COIFFEUSE_T4,
        BEAUTY_ESTHETICIENNE_T1, BEAUTY_ESTHETICIENNE_T2, BEAUTY_ESTHETICIENNE_T4
    )
    /**
     * V20 — les six identités Beauty T2/T4 suivent désormais le circuit normal de
     * montage natif (comme T1). Aucune identité Beauty n'est capture-only : le
     * set est conservé (vide) pour la compatibilité des références existantes.
     */
    val BEAUTY_CAPTURE_ONLY_IDS: Set<String> = emptySet()

    fun isBeautyCaptureOnly(templateId: String): Boolean = templateId in BEAUTY_CAPTURE_ONLY_IDS

    fun isSupported(templateId: String): Boolean = templateId in SUPPORTED_IDS

    /** Merchant-facing names; internal IDs must stay out of camera/render UI. */
    fun displayName(templateId: String, french: Boolean = true): String = when (templateId) {
        "COMMERCE-T1" -> if (french) "Présentation de mon commerce" else "My business presentation"
        "COMMERCE-T2" -> if (french) "Nouvel arrivage" else "New arrival"
        "COMMERCE-T3" -> if (french) "Démonstration" else "Demonstration"
        "COMMERCE-T4" -> if (french) "Promotion" else "Special offer"
        RESTAURATION_T1 -> if (french) "Plat du jour" else "Dish of the day"
        RESTAURATION_T2 -> if (french) "Avant / Après" else "Before / After"
        RESTAURATION_T3 -> if (french) "Coulisses de préparation" else "Behind the preparation"
        RESTAURATION_T5 -> "Formule, combo et offre"
        BEAUTY_COIFFEUR_T1, BEAUTY_COIFFEUSE_T1, BEAUTY_ESTHETICIENNE_T1,
        BEAUTY_COIFFEUR_T2, BEAUTY_COIFFEUSE_T2, BEAUTY_ESTHETICIENNE_T2,
        BEAUTY_COIFFEUR_T4, BEAUTY_COIFFEUSE_T4, BEAUTY_ESTHETICIENNE_T4 ->
            if (french) "Ma vidéo beauté" else "My beauty video"
        else -> if (french) "Votre vidéo" else "Your video"
    }
}
