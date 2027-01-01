package com.vitrinevideo.app

import com.vitrinevideo.app.flow.BeautyCameraPromptCustomizer
import com.vitrinevideo.app.flow.TemplateCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Correctif fondateur (UI caméra) — suppression du badge technique en haut à
 * gauche et de TOUTES les consignes affichées sur les écrans caméra, sur tous
 * les secteurs (Commerce, Restauration, Beauté/Coiffure/Esthétique), pour les
 * 4 scènes. Seule l'identification de la scène (« Scène X / 4 ») subsiste comme
 * intitulé ; le bouton orange de démarrage, l'aperçu, « CAMÉRA PRÊTE » et le
 * compteur restent intacts. Les données de consigne des guides ne sont pas
 * modifiées : seul leur affichage dans l'overlay caméra est supprimé.
 */
class BeautyCameraOverlayVisibilityTest {

    @Test
    fun beautyPromptDataRemainsIntactForAllNineIdentitiesAndFourScenes() {
        assertEquals(9, TemplateCatalogue.BEAUTY_IDS.size)
        for (beautyId in TemplateCatalogue.BEAUTY_IDS.sorted()) {
            // Logique historique conservée dans le customizer (plus aucun
            // affichage : le bandeau a été supprimé pour tous les secteurs).
            assertTrue(
                BeautyCameraPromptCustomizer.shouldHideCameraPrompt(beautyId)
            )
            for (sceneIndex in 0 until 4) {
                // Les données du guide restent intactes pour le montage/lecture.
                assertTrue(BeautyCameraPromptCustomizer.promptFor(beautyId, sceneIndex, true).isNotBlank())
                assertTrue(BeautyCameraPromptCustomizer.promptFor(beautyId, sceneIndex, false).isNotBlank())
            }
        }
    }

    @Test
    fun cameraOverlayHasNoInstructionBannerAndNoTopLeftBadgeOnAnySector() {
        val main = mainActivitySource()
        // Aucun composant d'affichage des consignes ne subsiste dans l'overlay
        // caméra (ni sa vue, ni son texte, ni sa visibilité conditionnelle).
        assertFalse("bandeau de consigne encore présent dans MainActivity", main.contains("camPromptText"))
        assertFalse("badge technique haut-gauche encore présent", main.contains("camBackBtn"))
        assertFalse("texte de consigne encore assigné à l'overlay", main.contains("spec.onScreenPrompt"))
        // L'identification de la scène reste affichée, seule comme intitulé.
        assertTrue(main.contains("camSceneBadge.text"))
        // Éléments conservés intacts : indicateur prêt, bouton orange et durée.
        assertTrue(main.contains("CAMÉRA PRÊTE"))
        assertTrue(main.contains("DÉMARRER L'ENREGISTREMENT"))
        assertTrue(main.contains("targetDurationSec = spec.durationSec"))
    }

    private fun mainActivitySource(): String {
        val candidates = listOf(
            File("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt"),
            File("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Impossible de localiser MainActivity.kt depuis ${File(".").absolutePath}")
        return file.readText()
    }
}
