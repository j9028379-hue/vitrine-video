package com.vitrinevideo.app

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrat d'intégration de l'écran intermédiaire « APERÇU GRATUIT »
 * (maquette validée par le fondateur, intégration minimale et réversible).
 *
 * Parcours unique relu par ce contrat :
 *   montage vérifié → écran gratuit (source Sandbox exacte en WebView,
 *   confirmée par le garde de transition) → bouton « OK, voir ma vidéo »
 *   → lecteur final natif existant, inchangé.
 *
 * - Le moteur de montage, l'enregistrement vérifié et la rotation sont
 *   intacts : seul le point d'appel terminal change.
 * - Le bouton de la page délègue au natif UNIQUEMENT si un montage est en
 *   attente (retour booléen gardé) ; sinon le pont reprend sa navigation
 *   web — en Sandbox pure, comportement inchangé.
 * - Une seule consommation : pressions répétées sans effet, aucun double
 *   déclenchement, aucun nouveau montage, aucun crédit/Pass consommé.
 * - Fermeture de la vidéo finale : circuit existant inchangé
 *   (startFreshSession), l'écran gratuit ne réapparaît jamais.
 */
class FreePreviewIntegrationContractTest {

    private fun findFile(name: String): File {
        val roots = listOf(
            File("").absoluteFile,
            File("..").absoluteFile,
            File("../..").absoluteFile,
            File("../../..").absoluteFile
        )
        val hits = roots.flatMap { root ->
            listOf(
                File(root, name),
                File(root, "vitrine-video-app/src/main/$name")
            )
        }.filter { it.exists() }
        return hits.firstOrNull()
            ?: error("Cannot locate $name from ${File("").absoluteFile}")
    }

    private fun read(name: String): String = findFile(name).readText()

    private fun segment(source: String, start: String, end: String): String {
        val from = source.indexOf(start)
        assertTrue("start not found: $start", from >= 0)
        val to = source.indexOf(end, from + start.length)
        assertTrue("end not found: $end after $start", to >= 0)
        return source.substring(from, to)
    }

    @Test
    fun sandboxScreenCarriesValidatedTextsInBothLanguages() {
        val page = read("assets/mockup/v17/apercu-gratuit/index.html")
        // FR validé (clause ajoutée à la demande du fondateur).
        assertTrue(page.contains("Ta vidéo est prête !"))
        assertTrue(
            page.contains(
                "L’aperçu est gratuit et illimité : tu peux créer, vérifier et " +
                    "recommencer autant de vidéos que tu veux avant de publier, " +
                    "même sans connexion Internet."
            )
        )
        assertTrue(page.contains("Tu ne paies rien pour essayer."))
        assertTrue(page.contains("id=\"ok-voir-video\">OK, voir ma vidéo</button>"))
        // EN prévu, sélectionné par ?lang= (langue de l'app).
        assertTrue(page.contains("get('lang')"))
        assertTrue(page.contains("Your video is ready!"))
        assertTrue(
            page.contains(
                "even without an internet connection."
            )
        )
        assertTrue(page.contains("You pay nothing to try."))
        assertTrue(page.contains("OK, see my video"))
        // Design source conservé.
        assertTrue(page.contains("background:#072F7A"))
        assertTrue(page.contains("#FF6200"))
    }

    @Test
    fun bridgeDelegatesOkButtonToNativeOnlyWhenRenderPending() {
        val bridge = read("assets/mockup/v17/android-v17-bridge.js")
        val handler = segment(bridge, "function openFreePreviewResult()", "document.addEventListener('click'")
        assertTrue(
            handler.contains(
                "if (hasNative('showNativeFinalPlayer') && " +
                    "callNative('showNativeFinalPlayer') === true) return true;"
            )
        )
        // La délégation précède les navigations web (demo / résultat).
        assertTrue(
            handler.indexOf("showNativeFinalPlayer") <
                handler.indexOf("resultat/apercu.html")
        )
        assertTrue(handler.contains("resultat/index.html"))
        // Écran sans retour : seul le bouton fait avancer.
        assertTrue(bridge.contains("'s-free-preview'"))
        assertTrue(bridge.contains("NO_BACK_SCREENS"))
    }

    @Test
    fun montageCompletionOpensFreePreviewInsteadOfFinalDirectly() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")
        val launch = segment(
            main,
            "private fun launchRealMontageRender",
            "/** Merchant wording for a render stage"
        )
        assertTrue(launch.contains("runOnUiThread { showFreePreview(result, mp4File) }"))
        assertFalse(launch.contains("showFinalPlayer(result, mp4File, \"\")"))
        // Finalisation vérifiée et rotation inchangées avant la bascule.
        assertTrue(launch.contains("sha256File(mp4File)"))
        assertTrue(launch.contains("registerFinalVideo("))
        assertTrue(launch.contains("validateAfterVerifiedMp4(plan)"))
    }

    @Test
    fun freePreviewNavigationIsGuardedAndSingleShot() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")

        val show = segment(main, "private fun showFreePreview(", "private fun showFinalPlayer(")
        assertTrue(show.contains("pendingTransitionGuard.armScreen(\"s-free-preview\")"))
        assertTrue(show.contains("armPendingTransition("))
        assertTrue(show.contains("apercu-gratuit/index.html?lang=\$lang"))
        assertTrue(show.contains("location.replace('\$url')"))
        assertTrue(show.contains("pendingFreePreviewResult = success"))
        assertTrue(show.contains("freePreviewFinalShown = false"))
        // Aucune consommation commerciale sur ce parcours gratuit.
        assertFalse(show.contains("credit"))
        assertFalse(show.contains("Credit"))

        val bridgeMethod = segment(
            main,
            "fun showNativeFinalPlayer(): Boolean",
            "@JavascriptInterface\n        fun onWebReady()"
        )
        assertTrue(bridgeMethod.contains("if (freePreviewFinalShown) return true"))
        assertTrue(bridgeMethod.contains("pendingFreePreviewResult ?: return false"))
        assertTrue(bridgeMethod.contains("pendingFreePreviewResult = null"))
        assertTrue(bridgeMethod.contains("mainHandler.post { showFinalPlayer(pending, mp4, \"\") }"))
        assertTrue(bridgeMethod.contains("return true"))
    }

    @Test
    fun closingFinalVideoKeepsExistingFreshSessionPath() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")
        // Le circuit de fermeture validé est inchangé : retour/bouton depuis
        // la finale -> startFreshSession (sélection des secteurs), sans
        // réapparition de l'écran gratuit.
        assertTrue(main.contains("OverlayState.FINAL_PLAYER -> startFreshSession()"))
        assertTrue(main.contains("setOnClickListener { startFreshSession() }"))
        val fresh = segment(main, "private fun startFreshSession()", "private fun setupBackNavigation()")
        assertTrue(fresh.contains("armScreen(\"s-sector\")"))
        assertFalse(fresh.contains("s-free-preview"))
        assertFalse(fresh.contains("showFreePreview"))
    }
}
