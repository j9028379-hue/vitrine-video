package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * « Voir grand » — contrat des prévisualisations scènes 1–4 et finale.
 *
 * L'immersion réutilise le même élément `<video>`, la même source et le
 * même état de lecture : seule une classe CSS (`is-full`) bascule, le
 * pont relaie l'ouverture/fermeture au natif pour masquer les barres
 * système, et le Retour Android ferme d'abord l'immersion. Ces tests
 * verrouillent ce câblage et l'isolation vis-à-vis de la validation,
 * du montage et de la navigation.
 */
class FullscreenVoirGrandContractTest {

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

    private fun bridgeText(): String =
        text("assets/mockup/v17/android-v17-bridge.js")

    private fun segment(source: String, start: String, end: String): String {
        val a = source.indexOf(start)
        val b = source.indexOf(end, a)
        assertTrue("repère introuvable: $start", a >= 0 && b > a)
        return source.substring(a, b)
    }

    @Test
    fun sceneReviewHasVoirGrandButtonWithMagnifierAndOrangeBack() {
        val html = text("assets/mockup/v17/previsualisation/vue.html")
        val js = text("assets/mockup/v17/previsualisation/vue.js")

        // Bouton loupe+ « Voir grand » superposé au lecteur, RETOUR assorti.
        assertTrue(html.contains("class=\"see-big\" id=\"open-full\""))
        assertTrue(html.contains("<circle cx=\"10.5\" cy=\"10.5\" r=\"6.5\"/>"))
        assertTrue(html.contains("M15.3 15.3 20 20M10.5 8v5M8 10.5h5"))
        assertTrue(html.contains(">Voir grand</span>"))
        assertTrue(html.contains("class=\"leave-big\" id=\"close-full\""))
        assertTrue(html.contains(">RETOUR</span>"))
        assertFalse(html.contains("Voir en grand"))

        // Libellés posés par le script (FR/EN) et garde anti-double-appui.
        assertTrue(js.contains("fr?'Voir grand':'View full screen'"))
        assertTrue(js.contains("fr?'RETOUR':'BACK'"))
        assertTrue(js.contains("if(open===full||(open&&!ready))return false"))
        assertTrue(js.contains("if(!ready)setFull(false)"))

        // Même lecteur : une seule bascule de classe, aucun rechargement.
        assertTrue(js.contains("page.classList.toggle('is-full',open)"))
        assertTrue(js.contains("document.dispatchEvent(new CustomEvent('vitrine:review-fullscreen'"))
        assertTrue(js.contains("closeFullscreen:()=>setFull(false)"))
    }

    @Test
    fun finalPreviewHasVoirGrandButtonInsideVideoFrame() {
        val html = text("assets/mockup/v17/resultat/index.html")
        val js = text("assets/mockup/v17/resultat/resultat.js")

        assertTrue(html.contains("class=\"see-big\" id=\"open-full\""))
        assertTrue(html.contains("<circle cx=\"10.5\" cy=\"10.5\" r=\"6.5\"/>"))
        assertTrue(html.contains(">Voir grand</span>"))
        assertTrue(html.contains(">RETOUR</span>"))
        assertFalse(html.contains("Voir en grand"))

        // Le bouton est dans la zone vidéo (avant RETOUR), pas sous la vidéo.
        val frame = html.indexOf("id=\"video-frame\"")
        val open = html.indexOf("id=\"open-full\"")
        val close = html.indexOf("id=\"close-full\"")
        assertTrue("open-full doit suivre video-frame", frame in 0 until open)
        assertTrue("open-full doit précéder close-full", open < close)

        assertTrue(js.contains("en?'View full screen':'Voir grand'"))
        assertTrue(js.contains("en?'BACK':'RETOUR'"))
        assertTrue(js.contains("if(open===full||(open&&!usable))return false"))
        // En immersion, « Voir grand » disparaît (RETOUR prend sa place).
        assertTrue(js.contains("$('open-full').hidden=!usable||full;"))
        assertTrue(js.contains("root.classList.toggle('is-full',open)"))
        assertTrue(js.contains("new CustomEvent('vitrine:result-fullscreen'"))
        assertTrue(js.contains("closeFullscreen:()=>setFull(false)"))
    }

    @Test
    fun fullscreenStylesKeepVideoUndistortedAndButtonsOrange() {
        val vueCss = text("assets/mockup/v17/previsualisation/vue.css")
        val resCss = text("assets/mockup/v17/resultat/resultat.css")

        // Immersion pleine page, même vidéo : object-fit contain partout.
        assertTrue(vueCss.contains(".review.is-full .player{position:fixed;inset:0"))
        assertTrue(vueCss.contains(".player video{position:absolute;inset:0;width:100%;height:100%;object-fit:contain}"))
        assertTrue(resCss.contains("html #result-screen.is-full .video-frame video{object-fit:contain!important}"))

        // RETOUR orange sur les deux pages.
        assertTrue(vueCss.contains(".leave-big{position:absolute;z-index:3;"))
        assertTrue(resCss.contains(".leave-big{position:absolute;z-index:1;"))
        assertTrue("RETOUR scène orange", vueCss.contains("background:#ff6200;color:#FFFFFF"))
        assertTrue("RETOUR finale orange", resCss.contains("background:#ff6200;color:#FFFFFF"))

        // Finale : « Voir grand » superposé à la vidéo, icône visible.
        assertTrue(resCss.contains("html #result-screen .see-big{position:absolute!important;"))
        assertFalse(
            "l'icône loupe+ ne doit plus être masquée sur la finale",
            resCss.contains("html #result-screen .see-big svg{display:none")
        )
    }

    @Test
    fun bridgeRelaysFullscreenToNativeAndAndroidBackClosesItFirst() {
        val bridge = bridgeText()
        val main = mainActivityText()

        // Le pont relaie l'événement JS vers le bridge natif (garde hasNative).
        assertTrue(bridge.contains("callNative('setVideoFullscreen', !!event.detail?.open)"))
        // …et le Retour Android ferme l'immersion avant toute navigation :
        // closeFullscreen() ne renvoie vrai que si l'immersion était ouverte.
        val back = segment(bridge, "function handleBackRoutes()", "const current = state.screenId")
        assertTrue(back.contains("vitrineResultat?.closeFullscreen?.()"))
        assertTrue(back.contains("vitrineReview?.closeFullscreen?.()"))
        assertTrue(back.contains("return 'HANDLED'"))

        // Natif : masquage des barres système, ré-application après pause.
        assertTrue(main.contains("fun setVideoFullscreen(open: Boolean)"))
        assertTrue(main.contains("private var videoFullscreen: Boolean = false"))
        assertTrue(main.contains("controller.hide(WindowInsetsCompat.Type.systemBars())"))
        assertTrue(main.contains("controller.show(WindowInsetsCompat.Type.systemBars())"))
        assertTrue(main.contains("if (videoFullscreen) applyVideoFullscreenBars(true)"))
    }

    @Test
    fun fullscreenNeverTriggersValidationEditingOrNavigation() {
        val vueJs = text("assets/mockup/v17/previsualisation/vue.js")
        val resJs = text("assets/mockup/v17/resultat/resultat.js")

        val vueFull = segment(vueJs, "function setFull(open)", "\$('open-full').onclick")
        assertFalse(vueFull.contains("vitrine:review-action"))
        assertFalse(vueFull.contains("setCapture"))
        assertFalse(vueFull.contains("location."))

        val resFull = segment(resJs, "function setFull(open)", "\$('open-full').addEventListener")
        assertFalse(resFull.contains("vitrine:result-action"))
        assertFalse(resFull.contains("setRenderResult"))
        assertFalse(resFull.contains("location."))
    }
}
