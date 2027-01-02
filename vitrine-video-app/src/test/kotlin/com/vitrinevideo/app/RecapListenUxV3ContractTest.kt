package com.vitrinevideo.app

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrat d'intégration UX & PERFORMANCE V3 (Phase 2) — bouton ÉCOUTE-MOI.
 *
 * - Voix Sandbox originales inchangées : les MP3 FR/EN livrés dans les assets
 *   ont exactement les empreintes SHA-256 de la Sandbox (zéro ré-encodage,
 *   zéro régénération).
 * - Bouton natif ÉCOUTE-MOI en revue de scène 1 uniquement : ordre
 *   VOIR GRAND → ÉCOUTE-MOI → vidéo, lecture/pause/reprise/réécoute sur le
 *   même bouton (architecture bouton seul validée en maquette), vidéo en
 *   pause au lancement de la narration, VOIR GRAND pausant la narration en
 *   conservant la position.
 * - Main animée centrée et réduite de 50 % (Phase A) : visuelle uniquement,
 *   jamais tactile, synchronisée aux états réels du lecteur (visible en
 *   pause/prêt/terminé, invisible en lecture et hors scène 1, jamais
 *   désactivée définitivement), désactivée si les animations système sont
 *   coupées.
 * - Préparation audio hors thread principal (ioExec) y compris le pont
 *   guide audio : aucun MediaPlayer.prepare() bloquant au toucher.
 * - Flash QUITTER : la garde PendingTransitionGuard est armée sur l'écran
 *   réel des modèles du secteur ; aucun masquage immédiat de l'overlay.
 */
class RecapListenUxV3ContractTest {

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

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun segment(source: String, start: String, end: String): String {
        val from = source.indexOf(start)
        assertTrue("start not found: $start", from >= 0)
        val to = source.indexOf(end, from + start.length)
        assertTrue("end not found: $end after $start", to >= 0)
        return source.substring(from, to)
    }

    @Test
    fun originalSandboxVoicesAreShippedUntouched() {
        val fr = findFile(
            "assets/mockup/v17/previsualisation/audio/vo-recap-scene1.mp3"
        )
        val en = findFile(
            "assets/mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3"
        )
        assertEquals(
            "71d45cf0008d4ae30ff5dac79b077c0ae06f3b8a600b90fc2ff8e3c8adf94e2e",
            sha256(fr)
        )
        assertEquals(
            "3099a927a9fbc51d9ef2fafb48e0a9948ea20858fcd892d877df2876c147c4d7",
            sha256(en)
        )
    }

    @Test
    fun ecouteButtonIsSceneOneOnlyAndBeforePlayer() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")

        // Ordre VOIR GRAND → ÉCOUTE-MOI → vidéo dans la revue native.
        val voirIdx = main.indexOf("body.addView(\n            revVoirGrandBtn,")
        val ecouteIdx = main.indexOf("body.addView(\n            revEcouteWrap,")
        val playerIdx = main.indexOf("body.addView(playerFrame, playerLp)")
        assertTrue(voirIdx >= 0 && ecouteIdx >= 0 && playerIdx >= 0)
        assertTrue(voirIdx < ecouteIdx && ecouteIdx < playerIdx)

        // Visible seulement en scène 1, GONE (aucun espace) sinon.
        val open = segment(main, "fun openSceneReview(", "fun toggleReviewPlayPause()")
        assertTrue(open.contains("if (sceneIndex == 0)"))
        assertTrue(open.contains("revEcouteWrap.visibility = View.VISIBLE"))
        assertTrue(open.contains("revEcouteWrap.visibility = View.GONE"))

        // Libellé selon la langue active.
        assertTrue(main.contains("if (fr()) \"ÉCOUTE-MOI\" else \"LISTEN TO ME\""))
        assertTrue(main.contains("if (fr()) \"Écoute en cours…\" else \"Playing…\""))
        assertTrue(main.contains("if (fr()) \"Réécouter\" else \"Listen again\""))

        // Pilule orange, marine en lecture (mêmes teintes que la Sandbox).
        assertTrue(main.contains("pillDrawable(\"#FF6B05\")"))
        assertTrue(main.contains("pillDrawable(if (state.isPlaying) \"#141D54\" else \"#FF6B05\")"))
    }

    @Test
    fun audioNeverOverlapsVideoAndStaysIsolated() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")

        // Lancement de la narration : la vidéo est mise en pause. La main
        // n'est plus masquée définitivement au toucher (Phase A) : elle suit
        // l'état réel du lecteur via updateEcouteUi.
        val toggle = segment(main, "fun toggleRecapAudio()", "fun pauseRecapAudio()")
        assertFalse(toggle.contains("dismissRecapHand()"))
        assertFalse(main.contains("recapHandDismissed"))
        assertTrue(toggle.contains("ioExec.execute { recapPlayer().togglePlayPause() }"))
        assertTrue(toggle.contains("if (!recapPlaying) runCatching { mediaPlayer.pause() }"))

        // VOIR GRAND : pause de la narration, position conservée (pause()).
        assertTrue(main.contains("pauseRecapAudio()\n            enterNativeFullscreen("))

        // Vidéo qui (re)démarre : narration en pause (position conservée).
        assertTrue(main.contains("if (isPlaying) pauseRecapAudio()"))

        // Instance dédiée, isolée d'ExoPlayer ; jamais le lecteur partagé.
        val player = segment(main, "fun recapPlayer()", "fun recapAssetPath()")
        assertTrue(player.contains("GuideAudioPlayer(this)"))
        assertFalse(player.contains("guideAudioPlayer"))

        // Voix originales par langue, mêmes chemins que la Sandbox V17.
        val path = segment(main, "fun recapAssetPath()", "fun prepareRecapAudio()")
        assertTrue(path.contains("\"mockup/v17/previsualisation/audio/vo-recap-scene1.mp3\""))
        assertTrue(path.contains("\"mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3\""))

        // Sortie de revue : arrêt propre et réutilisable, aucune release().
        val stop = segment(main, "fun stopRecapAudio()", "fun updateEcouteUi(")
        assertTrue(stop.contains("it.stopAndReset()"))
        assertFalse(stop.contains(".release()"))
        assertTrue(main.contains("if (target != OverlayState.REVIEW) stopRecapAudio()"))
    }

    @Test
    fun recapPathIsAcceptedByGuideAudioNormalizer() {
        val guide = read("kotlin/com/vitrinevideo/app/audio/GuideAudioPlayer.kt")
        assertTrue(
            guide.contains(
                "PREFIX_RECAP = \"mockup/v17/previsualisation/audio/\""
            )
        )
        assertTrue(guide.contains("candidate.startsWith(PREFIX_RECAP)"))
    }

    @Test
    fun handGuideIsCenteredVisualOnlyReducedByHalfAndSyncedToAudioState() {
        val hand = read("res/drawable/ic_tap_hand.xml")
        assertTrue(hand.contains("M10,3"))
        assertTrue(hand.contains("fillColor=\"#FFFFFF\""))

        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")

        // Phase A — réduction exacte de 50 % : dp(48)/2 × dp(57)/2, même
        // position centrée et même ancrage (topMargin dp(2)), bouton inchangé.
        assertTrue(
            main.contains(
                "FrameLayout.LayoutParams(dp(48) / 2, dp(57) / 2, Gravity.TOP or Gravity.CENTER_HORIZONTAL)"
            )
        )
        assertTrue(main.contains("topMargin = dp(2)"))
        // Déplacements du geste réduits de moitié avec la main.
        assertTrue(main.contains("val restX = dp(3).toFloat() / 2f"))
        assertTrue(main.contains("val restY = dp(5).toFloat() / 2f"))
        assertTrue(main.contains("val centerShiftX = -dp(5).toFloat() / 2f"))

        // Purement visuelle : non clickable, non focusable.
        assertTrue(main.contains("isClickable = false"))
        assertTrue(main.contains("isFocusable = false"))
        assertTrue(main.contains("visibility = View.GONE"))

        // Synchronisation sur les événements réels du lecteur, aucun délai
        // simulé : lecture → invisible ; pause/prêt/terminé → elle tapote.
        val ui = segment(main, "fun updateEcouteUi(", "fun updateRecapEqAnimation()")
        assertTrue(ui.contains("if (state.isPlaying) hideRecapHand() else showRecapHand()"))

        // Jamais définitivement désactivée : plus aucun dismiss au toucher ni
        // de drapeau persistant.
        assertFalse(main.contains("recapHandDismissed"))
        assertFalse(main.contains("dismissRecapHand"))

        // Visible uniquement dans la revue scène 1 (conteneur visible) ;
        // idempotente si l'animation tourne déjà.
        val show = segment(main, "fun showRecapHand()", "fun recapPressAmount(")
        assertTrue(show.contains("revEcouteWrap.visibility != View.VISIBLE"))
        assertTrue(show.contains("if (recapHandAnimator?.isRunning == true) return"))

        // Changement de scène / sortie de revue : la main disparaît.
        val open = segment(main, "fun openSceneReview(", "fun toggleReviewPlayPause()")
        assertTrue(open.contains("hideRecapHand()"))
        val stop = segment(main, "fun stopRecapAudio()", "fun updateEcouteUi(")
        assertTrue(stop.contains("hideRecapHand()"))

        // Réduction des animations système : aucun guidage animé.
        assertTrue(main.contains("ANIMATOR_DURATION_SCALE"))
        assertTrue(main.contains("if (animatorScale == 0f)"))
    }

    @Test
    fun audioPreparationNeverJanksTheMainThread() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")

        val prepare = segment(main, "fun prepareRecapAudio()", "fun toggleRecapAudio()")
        assertTrue(prepare.contains("ioExec.execute { recapPlayer().prepare(path) }"))

        // Pont guide audio : préparation sur IO, toucher = play/pause seuls.
        val bridge = segment(main, "fun guideAudioPrepare(", "fun guideAudioGetStateJson()")
        assertTrue(bridge.contains("ioExec.execute { guideAudioPlayer.prepare(assetPath) }"))
        assertTrue(bridge.contains("ioExec.execute { guideAudioPlayer.stopAndReset() }"))
        assertFalse(bridge.contains("mainHandler.post { guideAudioPlayer.prepare"))
        assertFalse(bridge.contains("mainHandler.post { guideAudioPlayer.play"))
        assertFalse(bridge.contains("mainHandler.post { guideAudioPlayer.pause"))

        // callbacks d'état thread-safe : publication sur le thread principal.
        assertTrue(main.contains("mainHandler.post { updateEcouteUi(state) }"))
        assertTrue(main.contains("pushGuideAudioStateToWeb(state)"))
    }

    @Test
    fun quitDoesNotFlashParleFortPendingTransitionArmed() {
        val main = read("kotlin/com/vitrinevideo/app/MainActivity.kt")
        val quit = segment(main, "fun quitCurrentShootFromPreview()", "fun navigateAfterSceneAccepted")

        assertTrue(quit.contains("pendingTransitionGuard.armScreen(sectorModelsScreenId())"))
        assertTrue(quit.contains("armPendingTransition("))
        assertTrue(quit.contains("val abandoned = abandonActiveCreationSession()"))
        assertFalse(quit.contains("showOverlay(OverlayState.NONE)"))
        assertFalse(quit.contains("runCatching { mediaPlayer.release() }"))

        val dest = segment(main, "fun sectorModelsScreenId()", "fun quitCurrentShootFromPreview()")
        assertTrue(dest.contains("in TemplateCatalogue.BEAUTY_IDS"))
        assertTrue(dest.contains("startsWith(\"RESTAURATION\")"))
        assertTrue(dest.contains("\"s-formats-beaute\""))
        assertTrue(dest.contains("\"s-formats-resto\""))
        assertTrue(dest.contains("\"s-formats-commerce\""))
    }
}
