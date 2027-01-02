package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Voir grand natif — correction architecturale P0. Le parcours actif après
 * capture est natif (`OverlayState.REVIEW` / `FINAL_PLAYER`, lecteur
 * `VitrineMediaPlayer` + `TextureView`), pas les pages HTML de la Sandbox :
 * le bouton doit donc vivre dans `buildReviewOverlay()` / `buildFinalOverlay()`.
 *
 * Contrats verrouillés : boutons VOIR GRAND/RETOUR dans les deux overlays
 * natifs ; disponibilité liée à la préparation réelle du média
 * (`onProgress` avec `durationMs > 0`, masqué sur `onPlaybackError`) ;
 * agrandissement du conteneur existant sans arrêt ni recréation du lecteur ;
 * Retour Android et Échap qui ferment d'abord le mode agrandi ; restauration
 * exacte de la disposition à la sortie (y compris lors d'un changement
 * d'overlay via `showOverlay`).
 */
class NativeVoirGrandContractTest {

    private fun sourceFile(relative: String): File {
        val candidates = listOf(
            File("src/main/$relative"),
            File("vitrine-video-app/src/main/$relative")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Fichier introuvable: $relative depuis ${File(".").absolutePath}")
    }

    private fun text(relative: String): String = sourceFile(relative).readText()

    private fun mainActivityText(): String =
        text("kotlin/com/vitrinevideo/app/MainActivity.kt")

    private fun segment(source: String, start: String, end: String): String {
        val a = source.indexOf(start)
        val b = source.indexOf(end, a)
        assertTrue("repère introuvable: $start", a >= 0 && b > a)
        return source.substring(a, b)
    }

    @Test
    fun reviewAndFinalOverlaysBuildVoirGrandAndRetourButtons() {
        val main = mainActivityText()
        val review = segment(main, "fun buildReviewOverlay()", "fun buildFinalOverlay()")
        val finale = segment(main, "fun buildFinalOverlay()", "fun setupWebView()")

        // Revue des scènes : bande au-dessus du lecteur + RETOUR dans le cadre.
        assertTrue(review.contains("revVoirGrandBtn = makeVoirGrandButton {"))
        assertTrue(review.contains("enterNativeFullscreen(revPlayerFrame, revBody, revScroll, root, rootContainer, revRetourBtn"))
        assertTrue(review.contains("revRetourBtn, revVoirGrandBtn, revTextureView,"))
        assertTrue(review.contains("revRetourBtn = makeRetourButton { exitNativeFullscreen() }"))
        assertTrue(review.contains("playerFrame.addView(\n            revRetourBtn,"))

        // Finale montée : même dispositif, même constructeur partagé.
        assertTrue(finale.contains("finVoirGrandBtn = makeVoirGrandButton {"))
        assertTrue(finale.contains("enterNativeFullscreen(finPlayerFrame, finBodyContainer, finScroll, root, rootContainer, finRetourBtn"))
        assertTrue(finale.contains("finRetourBtn, finVoirGrandBtn, finTextureView,"))
        assertTrue(finale.contains("finRetourBtn = makeRetourButton { exitNativeFullscreen() }"))

        // Un seul constructeur de bouton pour les deux écrans.
        // Les commandes restent des enfants superposés du conteneur vidéo
        // (play/pause central, barre + durées en bas) : elles restent
        // visibles et fonctionnelles en plein écran, jamais repoussées.
        assertTrue(review.contains("playerFrame.addView(\n            revCenterPlayBtn,"))
        assertTrue(finale.contains("playerFrame.addView(\n            finPlayPauseBtn,"))
        assertTrue(main.contains("private fun makeVoirGrandButton(onClick: () -> Unit): LinearLayout"))
        assertTrue(main.contains("\"VOIR GRAND\""))
        assertTrue(main.contains("\"RETOUR\""))
    }

    @Test
    fun buttonAvailabilityFollowsRealMediaReadiness() {
        val main = mainActivityText()
        val review = segment(main, "fun openSceneReview(", "fun toggleReviewPlayPause()")
        val finale = segment(main, "fun showFinalPlayer(", "fun shareFinalMp4()")

        // Masqué tant que le média n'est pas prêt…
        assertTrue(review.contains("revVoirGrandBtn.visibility = View.GONE"))
        assertTrue(finale.contains("finVoirGrandBtn.visibility = View.GONE"))
        // …visible dès que la durée réelle est connue (média préparé)…
        assertTrue(review.contains("if (durationMs > 0L && !fsActive) revVoirGrandBtn.visibility = View.VISIBLE"))
        assertTrue(finale.contains("if (durationMs > 0L && !fsActive) finVoirGrandBtn.visibility = View.VISIBLE"))
        // …et masqué si la lecture échoue.
        assertTrue(review.contains("revVoirGrandBtn.visibility = View.GONE\n                    if (fsActive && fsVoirGrandBtn === revVoirGrandBtn) fsSavedVoirGrandVis = View.GONE\n                    revValidationNote.text = message"))
        assertTrue(finale.contains("finVoirGrandBtn.visibility = View.GONE"))
    }

    @Test
    fun fullscreenOnlyResizesTheExistingPlayerContainer() {
        val main = mainActivityText()
        val enter = segment(main, "fun enterNativeFullscreen(", "fun exitNativeFullscreen()")
        val exit = segment(main, "fun exitNativeFullscreen()", "override fun dispatchKeyEvent")

        // V2 (run #712) : le playerFrame quitte le ScrollView (où
        // MATCH_PARENT ne garantit pas la hauteur d'écran) et est rattaché
        // directement à rootContainer en pleine surface. Parent, index et
        // LayoutParams d'origine sont sauvegardés avant le détachement.
        assertTrue(enter.contains("fsOriginalParent = playerFrame.parent as? ViewGroup"))
        assertTrue(enter.contains("fsSavedPlayerIndex = body.indexOfChild(playerFrame)"))
        assertTrue(enter.contains("(playerFrame.parent as? ViewGroup)?.removeView(playerFrame)"))
        assertTrue(enter.contains("rootContainer.addView("))
        assertFalse(enter.contains("fitH"))
        assertFalse(enter.contains("videoSurface.scaleX = videoAspect"))
        assertFalse(enter.contains("videoSurface.scaleY = screenAspect"))
        assertTrue(enter.contains("applyVideoFullscreenBars(true)"))

        // CENTER_CROP calculé sur la taille vidéo réelle (relayée par
        // VitrineMediaPlayer) et les dimensions mesurées du conteneur :
        // la TextureView couvre le cadre au ratio d'origine, centrée,
        // sans aucun scale approximatif ni déformation.
        val crop = segment(main, "fun applyFullscreenVideoCrop()", "override fun dispatchKeyEvent")
        assertTrue(crop.contains("val videoAspect = vw.toFloat() * currentVideoPixelRatio / vh.toFloat()"))
        assertTrue(crop.contains("videoAspect >= frameAspect"))
        assertTrue(crop.contains("lp.gravity = Gravity.CENTER"))
        assertFalse(crop.contains(".scaleX"))
        assertTrue(enter.contains("retourBtn.visibility = View.VISIBLE"))

        // Anomalie 1 du run #709 : VOIR GRAND est masqué explicitement à
        // l'entrée et les hooks onProgress ne peuvent plus le réafficher
        // pendant le mode agrandi (garde !fsActive testée ci-dessus).
        assertTrue(enter.contains("voirGrandBtn.visibility = View.GONE"))
        assertTrue(enter.contains("if (fsActive) return"))

        // Anomalie 2 du run #709 : setBackgroundColor mute le ColorDrawable
        // en place — la sauvegarde doit être un clone fait AVANT le passage
        // au noir, et la restauration réapplique la couleur d'origine.
        assertTrue(enter.contains("fsSavedRootBg = bgAtEnter?.constantState?.newDrawable()?.mutate() ?: bgAtEnter"))
        assertTrue(enter.contains("fsSavedRootBgColor = (bgAtEnter as? ColorDrawable)?.color"))
        assertTrue(
            "clone du fond avant le passage au noir",
            enter.indexOf("fsSavedRootBg =") < enter.indexOf("rootLayout.setBackgroundColor(Color.BLACK)")
        )

        // Aucun arrêt/recréation du lecteur, aucun nouveau rendu, aucun
        // rechargement du fichier pendant l'agrandissement.
        assertFalse(enter.contains("VitrineMediaPlayer("))
        assertFalse(enter.contains("playFile("))
        assertFalse(enter.contains(".release()"))
        assertFalse(enter.contains("TextureView(this)"))
        assertFalse(exit.contains("VitrineMediaPlayer("))
        assertFalse(exit.contains("playFile("))
        assertFalse(exit.contains(".release()"))

        // Sortie V2 : le playerFrame est retiré de rootContainer et
        // réinséré dans son parent d'origine, à son index d'origine, avec
        // ses LayoutParams d'origine ; la TextureView retrouve ses
        // paramètres et un transform identité.
        assertTrue(exit.contains("(frame.parent as? ViewGroup)?.removeView(frame)"))
        assertTrue(exit.contains("parent.addView(frame, index, LinearLayout.LayoutParams(savedLp))"))
        assertTrue(exit.contains("fsSavedSurfaceLp?.let { saved -> it.layoutParams = FrameLayout.LayoutParams(saved) }"))
        assertTrue(exit.contains("it.setTransform(null)"))
        assertTrue(exit.contains("applyVideoFullscreenBars(false)"))
        assertTrue(exit.contains("fsRootLayout?.setBackgroundColor(savedBgColor)"))
        assertTrue(exit.contains("fsVoirGrandBtn?.visibility = fsSavedVoirGrandVis"))
        assertTrue(exit.contains("if (!fsActive) return"))
    }

    @Test
    fun realVideoSizeIsRelayedFromExoPlayer() {
        // Le crop plein écran ne suppose plus un format fixe : la taille
        // réelle vient de Player.Listener.onVideoSizeChanged, relayée par
        // VitrineMediaPlayer vers les deux listeners d'overlays.
        val player = text("kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt")
        assertTrue(player.contains("override fun onVideoSizeChanged(videoSize: VideoSize)"))
        assertTrue(player.contains("videoSize.pixelWidthHeightRatio"))
        assertTrue(player.contains("fun onVideoSize(width: Int, height: Int, pixelWidthHeightRatio: Float)"))
        assertTrue(mainActivityText().contains("override fun onVideoSize(width: Int, height: Int, pixelWidthHeightRatio: Float)"))
    }

    @Test
    fun androidBackAndEscapeCloseFullscreenBeforeAnyNavigation() {
        val main = mainActivityText()
        val back = segment(main, "override fun handleOnBackPressed()", "OverlayState.NONE ->")

        assertTrue(back.contains("exitNativeFullscreen()"))
        assertTrue(
            "le mode agrandi se ferme avant le retour de revue",
            back.indexOf("fsActive") < back.indexOf("handleReviewBack()")
        )

        val escape = segment(main, "override fun dispatchKeyEvent", "private fun setupBackNavigation()")
        assertTrue(escape.contains("KEYCODE_ESCAPE"))
        assertTrue(escape.contains("exitNativeFullscreen()"))
    }

    @Test
    fun leavingOverlayAlwaysRestoresNormalLayout() {
        val main = mainActivityText()
        val show = segment(main, "private fun showOverlay(target: OverlayState)", "pushCreationIdToWeb")

        assertTrue(show.contains("if (fsActive) exitNativeFullscreen()"))
        assertTrue(
            "la restauration précède le changement d'écran",
            show.indexOf("exitNativeFullscreen()") < show.indexOf("overlayState = target")
        )
    }

    @Test
    fun pillIconsAreVectorDrawables() {
        val loupe = text("res/drawable/ic_voir_grand.xml")
        val retour = text("res/drawable/ic_retour.xml")

        assertTrue(loupe.contains("M10.5,4 a6.5,6.5"))
        assertTrue(loupe.contains("M15.3,15.3 L20,20"))
        assertTrue(loupe.contains("M10.5,8 v5"))
        assertTrue(retour.contains("M20,12 H5"))
        assertTrue(retour.contains("M12,5 L5,12 L12,19"))
    }
}
