package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage

/**
 * V21.2 — personnalisation du texte affiché sur la caméra native pour les neuf
 * identités Beauté uniquement.
 *
 * Le package source partagé (RESTAURATION-T2 / COMMERCE-T1 / RESTAURATION-T5)
 * reste intact : seule la propriété [SceneCaptureGuideSpec.onScreenPrompt] est
 * remplacée dans la couche d'affichage Android, après validation stricte de
 * l'identité Beauté et du package canonique exact (identité + version).
 *
 * Aucune durée, identifiant de scène, ressource ou donnée de montage n'est modifiée.
 */
object BeautyCameraPromptCustomizer {

    private val PROMPTS_FR = listOf(
        "Présente la prestation ou le soin que tu vas réaliser. Montre clairement la personne ou la zone concernée, avec son accord.",
        "Filme le geste principal de la prestation. Garde tes mains et ton travail bien visibles.",
        "Approche doucement le téléphone pour montrer un détail important de la prestation. Garde une image nette et stable.",
        "Montre le résultat final de la prestation sur la même personne ou la même zone. Présente-le clairement jusqu'à la fin."
    )

    private val PROMPTS_EN = listOf(
        "Present the service or treatment you are going to perform. Clearly show the person or area involved, with their consent.",
        "Film the main action during the service. Keep your hands and your work clearly visible.",
        "Move the phone closer to show an important detail of the service. Keep the image clear and steady.",
        "Show the final result of the service on the same person or area. Present it clearly until the end."
    )

    /**
     * V21.2 corrective — l'overlay caméra masque le paragraphe de consigne
     * exclusivement pour les neuf identités du secteur Beauty (Coiffure et Beauté).
     * Les secteurs Commerce et Restauration conservent leur affichage actuel.
     */
    fun shouldHideCameraPrompt(templateId: String): Boolean =
        BeautyTemplatePackageBinding.isBeautySession(templateId)

    /** Consigne professionnelle Beauty pour une identité, une scène et une langue donnés. */
    fun promptFor(beautySessionId: String, sceneIndex: Int, french: Boolean): String {
        require(BeautyTemplatePackageBinding.isBeautySession(beautySessionId)) {
            "Identité de session Beauté non autorisée: $beautySessionId"
        }
        val prompts = if (french) PROMPTS_FR else PROMPTS_EN
        return prompts.getOrElse(sceneIndex) {
            throw IllegalArgumentException("Indice de scène Beauty invalide: $sceneIndex")
        }
    }

    /**
     * Retourne le guide source avec uniquement [SceneCaptureGuideSpec.onScreenPrompt]
     * remplacé, ou `null` si la session n'est pas une identité Beauty.
     *
     * Vérifie l'identité Beauté puis le binding exact (identité + version) avant
     * toute lecture du guide : aucun fallback permissif n'est possible.
     */
    fun customize(
        beautySessionId: String,
        pkg: LoadedTemplatePackage,
        sceneIndex: Int,
        french: Boolean
    ): SceneCaptureGuideSpec? {
        if (!BeautyTemplatePackageBinding.isBeautySession(beautySessionId)) return null
        require(BeautyTemplatePackageBinding.isExactBinding(beautySessionId, pkg)) {
            "Package source exact attendu pour $beautySessionId: ${pkg.templateId} ${pkg.version}"
        }
        val source = pkg.captureGuides.getOrNull(sceneIndex) ?: return null
        return source.copy(onScreenPrompt = promptFor(beautySessionId, sceneIndex, french))
    }
}
