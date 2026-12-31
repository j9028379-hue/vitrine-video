package com.vitrinevideo.app

import com.vitrinevideo.app.flow.BeautyCameraPromptCustomizer
import com.vitrinevideo.app.flow.TemplateCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * V21.2 corrective — visibilité du paragraphe de consigne dans l'overlay caméra.
 * Beauty : masqué (View.GONE) pour les 9 identités × 4 scènes (dont les 3 modèles
 * Coiffeur / Coiffeuse / Esthéticienne × 4 scènes = 12 situations).
 * Commerce et Restauration : affichage conservé, aucune modification.
 */
class BeautyCameraOverlayVisibilityTest {

    @Test
    fun beautySectorHidesCameraPromptForAllNineIdentitiesAndFourScenes() {
        assertEquals(9, TemplateCatalogue.BEAUTY_IDS.size)
        for (beautyId in TemplateCatalogue.BEAUTY_IDS.sorted()) {
            assertTrue("Beauty identity must hide prompt: $beautyId",
                BeautyCameraPromptCustomizer.shouldHideCameraPrompt(beautyId))
            for (sceneIndex in 0 until 4) {
                // Le titre « Scène X / 4 » et les commandes restent gérés par
                // openSceneCamera() ; seul camPromptText passe en View.GONE.
                assertTrue(BeautyCameraPromptCustomizer.shouldHideCameraPrompt(beautyId))
                // Les données du guide restent intactes pour le montage/lecture.
                assertTrue(BeautyCameraPromptCustomizer.promptFor(beautyId, sceneIndex, true).isNotBlank())
                assertTrue(BeautyCameraPromptCustomizer.promptFor(beautyId, sceneIndex, false).isNotBlank())
            }
        }
    }

    @Test
    fun commerceAndRestaurationKeepCameraPromptVisible() {
        val nonBeautyIds = listOf(
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            TemplateCatalogue.RESTAURATION_T1,
            TemplateCatalogue.RESTAURATION_T2,
            TemplateCatalogue.RESTAURATION_T3,
            TemplateCatalogue.RESTAURATION_T5
        )
        for (templateId in nonBeautyIds) {
            assertFalse("Non-Beauty sector must keep prompt: $templateId",
                BeautyCameraPromptCustomizer.shouldHideCameraPrompt(templateId))
            for (sceneIndex in 0 until 4) {
                assertFalse(BeautyCameraPromptCustomizer.shouldHideCameraPrompt(templateId))
            }
        }
    }
}
