package com.vitrinevideo.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrats statiques C2/C3/C4 reliant le pont JS, la page questions et le
 * relais natif. Les tests comportementaux du stockage durable vivent dans
 * UiCheckpointPersistenceTest ; ceux-ci garantissent que le câblage (appels,
 * ordre de démarrage, gardes de frappe) ne régresse pas silencieusement.
 */
class BridgeCheckpointContractTest {

    private fun sourceFile(relative: String): File {
        val candidates = listOf(
            File("src/main/$relative"),
            File("vitrine-video-app/src/main/$relative")
        )
        val f = candidates.firstOrNull { it.isFile }
            ?: error("Fichier introuvable: $relative depuis ${File(".").absolutePath}")
        return f
    }

    private fun bridgeText(): String =
        sourceFile("assets/mockup/v17/android-v17-bridge.js").readText()

    private fun mainActivityText(): String =
        sourceFile("kotlin/com/vitrinevideo/app/MainActivity.kt").readText()

    private fun sessionManagerText(): String =
        sourceFile("kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt").readText()

    @Test
    fun bridgeSavesDurableUiCheckpointThroughNative() {
        val bridge = bridgeText()
        assertTrue(bridge.contains("callNative('saveUiCheckpoint'"))
        // Le scroll fait partie du checkpoint (C4).
        assertTrue(bridge.contains("scrollY: Math.round(window.scrollY || 0)"))
        // Flush aux disparitions de page et avant chaque navigation.
        assertTrue(bridge.contains("if (document.hidden) persistUiCheckpoint();"))
        assertTrue(bridge.contains("window.addEventListener('pagehide', () => persistUiCheckpoint());"))
        assertTrue(
            bridge.contains(
                "function navigate(path, extra = {}) {\n    persistState();\n    persistUiCheckpoint();"
            )
        )
    }

    @Test
    fun restoreNeverOverwritesFocusedOrFilledFields() {
        val bridge = bridgeText()
        // put() (réponses) et la boucle restoredUi.inputs (champs restaurés)
        // gardent tous deux le champ focussé (composition IME) et les champs
        // déjà remplis : aucun caractère ne peut être écrasé pendant la frappe.
        val occurrences = bridge.split("document.activeElement !== input").size - 1 +
            bridge.split("document.activeElement === input").size - 1
        assertTrue(
            "gardes de restauration présentes (put + inputs), trouvé: $occurrences",
            occurrences >= 2
        )
        assertTrue(bridge.contains("!input.value && document.activeElement !== input"))
    }

    @Test
    fun formVisibilityDomWritesAreSkippedWhenUnchanged() {
        val bridge = bridgeText()
        assertTrue(bridge.contains("let lastFormVisibilitySignature = null;"))
        assertTrue(bridge.contains("visibilitySignature !== lastFormVisibilitySignature"))
        // L'audit retourné reste calculé à chaque appel (contrat inchangé).
        assertTrue(bridge.contains("lastFormVisibilityAudit = {"))
    }

    @Test
    fun nativeBridgeExposesSaveUiCheckpoint() {
        val main = mainActivityText()
        assertTrue(main.contains("fun saveUiCheckpoint(uiStateJson: String)"))
        assertTrue(main.contains("sessionManager.saveUiCheckpoint(uiStateJson)"))
    }

    @Test
    fun startupPushesRestoreBeforeMarkingNativeRestoreComplete() {
        val main = mainActivityText()
        val onWebReady = main.substring(
            main.indexOf("fun onWebReady()"),
            main.indexOf("fun onWebReady()") + 3000
        )
        val restoreIdx = onWebReady.indexOf("restoreSessionUi(")
        val completeIdx = onWebReady.indexOf("markNativeRestoreComplete()")
        assertTrue("restoreSessionUi poussé dans onWebReady", restoreIdx >= 0)
        assertTrue("markNativeRestoreComplete présent", completeIdx >= 0)
        assertTrue(
            "la restauration doit précéder le signal de fin",
            restoreIdx < completeIdx
        )
    }

    @Test
    fun initialUrlUsesUiCheckpointWhenAvailable() {
        val main = mainActivityText()
        assertTrue(main.contains("uiRestoreInitialUrl() ?: AssetWebViewClient.ENTRY_URL"))
        assertTrue(main.contains("private fun routeUrlForCheckpoint"))
        assertTrue(main.contains("private fun buildUiRestorePayload"))
    }

    @Test
    fun sessionManagerPersistsUiCheckpointAtomically() {
        val manager = sessionManagerText()
        assertTrue(manager.contains("fun saveUiCheckpoint(uiStateJson: String)"))
        assertTrue(manager.contains("fun loadUiCheckpoint(): JSONObject?"))
        assertTrue(manager.contains("writeJsonAtomically(activeCheckpointFile"))
        assertTrue(manager.contains("writeJsonAtomically(uiCheckpointFile"))
        assertTrue(manager.contains("tryRestoreUiCheckpointIdentity()"))
    }

    @Test
    fun questionsPageDefersSavingAndFlushesOnPagehide() {
        val suite = sourceFile("assets/mockup/v17/suite/suite.js").readText()
        assertTrue(suite.contains("saveTimer=setTimeout(saveAnswers,120)"))
        assertTrue(suite.contains("window.addEventListener('pagehide'"))
        // Aucune reconstruction du formulaire pendant la frappe : les champs
        // sont créés par un passage unique au chargement de la page.
        assertEquals(1, suite.split("for(const item of fields)").size - 1)
    }

    @Test
    fun entranceAnimationIsShortenedWithoutLosingTheEffect() {
        val css = sourceFile("assets/mockup/v17/etapes/etapes.css").readText()
        assertTrue(css.contains("animation:rise .22s ease both"))
        assertFalse(css.contains("animation:rise .45s ease both"))
        assertTrue(css.contains("@keyframes rise{from{opacity:0;transform:translateY(10px)}to{opacity:1;transform:none}}"))
    }
}
