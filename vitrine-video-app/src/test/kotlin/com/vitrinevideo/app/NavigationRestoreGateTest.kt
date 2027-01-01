package com.vitrinevideo.app

import com.vitrinevideo.app.flow.SessionLifecycleManager
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * P0 navigation — la restauration UI (C4) ne doit jamais être rejouée
 * pendant une navigation normale : elle est réservée à la reprise après
 * mort du processus, une seule fois, et seulement si le démarrage a
 * réellement restauré une session inachevée (restoredAtInitialize).
 *
 * Scénarios couverts :
 *  - A/B (navigateur) : sélection de langue sans navigation, Continuer →
 *    accueil une seule fois — la logique d'événements est inchangée et
 *    couverte par les contrats existants ; ce fichier verrouille la garde
 *    qui empêche l'ancien checkpoint de renvoyer vers s-lang.
 *  - C : un checkpoint s-lang ne doit plus jamais être poussé sur une page
 *    de navigation normale (garde native + garde mono-document JS).
 *  - D : reprise après destruction — restoredAtInitialize distingue la
 *    reprise du démarrage normal ; les réponses/scenes restent restaurées
 *    par le checkpoint de session (inchangé).
 *  - E : écritures sérialisées — la sauvegarde la plus récente remplace
 *    toujours l'écran précédent dans le fichier checkpoint.
 */
class NavigationRestoreGateTest {

    private fun tempDir(): File = Files.createTempDirectory("vitrine-nav-gate").toFile()

    private fun uiJson(creationId: String, screenId: String): String =
        JSONObject().apply {
            put("screenId", screenId)
            put("creationId", creationId)
            put("language", "fr")
            put("sector", "beaute")
            put("specialty", "coiffeur")
            put("format", "b2")
            put("templateId", "BEAUTE-COIFFEUR-T2")
            put("sceneIndex", 0)
            put("inputs", JSONObject())
            put("answers", JSONObject())
        }.toString()

    // --- Comportemental : la marque de reprise (Test D, moitié native) ---

    @Test
    fun freshStartDoesNotMarkRestoredAtInitialize() {
        val manager = SessionLifecycleManager(tempDir())

        assertFalse(manager.initialize())
        assertFalse(manager.restoredAtInitialize)
    }

    @Test
    fun identityRestoreMarksRestoredAtInitialize() {
        val dir = tempDir()
        val first = SessionLifecycleManager(dir)
        first.saveUiCheckpoint(uiJson(first.creationId, screenId = "s-sector"))

        val restarted = SessionLifecycleManager(dir)
        assertTrue(restarted.initialize())
        assertTrue(
            "une reprise depuis le checkpoint UI doit autoriser la restauration poussée",
            restarted.restoredAtInitialize
        )
        assertEquals(first.creationId, restarted.creationId)
    }

    @Test
    fun sessionCheckpointRestoreMarksRestoredAtInitialize() {
        val dir = tempDir()
        val first = SessionLifecycleManager(dir)
        first.initialize()
        val originalId = first.creationId
        first.updateResponses(mapOf("nom" to "Studio Vitrine"))

        val restarted = SessionLifecycleManager(dir)
        assertTrue(restarted.initialize())
        assertTrue(restarted.restoredAtInitialize)
        assertEquals(originalId, restarted.creationId)
        assertEquals("Studio Vitrine", restarted.responses["nom"])
    }

    @Test
    fun newerCheckpointSaveReplacesOlderScreen() {
        // Test E (stockage) : les écritures sont sérialisées et synchrones
        // côté pont ; la dernière sauvegarde gagne toujours, jamais l'inverse.
        val manager = SessionLifecycleManager(tempDir())
        manager.saveUiCheckpoint(uiJson(manager.creationId, screenId = "s-lang"))
        assertEquals("s-lang", manager.loadUiCheckpoint()!!.optString("screenId"))

        manager.saveUiCheckpoint(uiJson(manager.creationId, screenId = "s-intro"))
        assertEquals("s-intro", manager.loadUiCheckpoint()!!.optString("screenId"))
    }

    // --- Contrats de câblage (la garde ne doit pas régresser) ---

    private fun sourceFile(relative: String): File {
        val candidates = listOf(
            File("src/main/$relative"),
            File("vitrine-video-app/src/main/$relative")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Fichier introuvable: $relative depuis ${File(".").absolutePath}")
    }

    @Test
    fun nativePushIsGatedByRestoredAtInitializeAndConsumedOnce() {
        val main = sourceFile("kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        assertTrue(
            "la restauration poussée exige une vraie reprise de démarrage",
            main.contains("!uiRestorePushed && sessionManager.restoredAtInitialize")
        )
        assertTrue(main.contains("uiRestorePushed = true"))
        // Un seul site d'appel restoreSessionUi dans tout le natif.
        val callSites = main.split("VitrineNativeCallback.restoreSessionUi(").size - 1
        assertEquals(1, callSites)
    }

    @Test
    fun sessionManagerExposesRestoreMarkerSetByInitialize() {
        val manager = sourceFile(
            "kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt"
        ).readText()
        assertTrue(manager.contains("var restoredAtInitialize: Boolean = false"))
        assertTrue(manager.contains("restoredAtInitialize = restored"))
    }

    @Test
    fun bridgeGuardsAgainstDoubleRestoreAndDoubleNavigate() {
        val bridge = sourceFile("assets/mockup/v17/android-v17-bridge.js").readText()
        assertTrue(bridge.contains("let uiRestoreConsumed = false;"))
        assertTrue(bridge.contains("if (uiRestoreConsumed) return false;"))
        assertTrue(bridge.contains("let navigationReplaceStarted = false;"))
        assertTrue(bridge.contains("if (navigationReplaceStarted) return;"))
    }

    @Test
    fun c4CheckpointSystemIsPreservedNotDeleted() {
        // La correction corrige le cycle de vie, elle ne supprime pas C4.
        val bridge = sourceFile("assets/mockup/v17/android-v17-bridge.js").readText()
        assertTrue(bridge.contains("function restoreSessionUi(raw)"))
        assertTrue(bridge.contains("callNative('saveUiCheckpoint'"))
        val manager = sourceFile(
            "kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt"
        ).readText()
        assertTrue(manager.contains("fun saveUiCheckpoint(uiStateJson: String)"))
        assertTrue(manager.contains("fun loadUiCheckpoint(): JSONObject?"))
        assertNotNull(manager) // lisibilité : les quatre substrings ci-dessus font foi
    }
}
