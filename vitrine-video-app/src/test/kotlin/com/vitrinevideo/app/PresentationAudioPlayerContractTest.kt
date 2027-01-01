package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * P0 voix off — harmonisation du lecteur de l'écran d'accueil.
 *
 * Contrat structurel (même patron qu'AppIntegrationContractTest) :
 * - le lecteur d'accueil n'expose jamais les commandes natives Android
 *   (aucun attribut `controls`) : élément audio technique invisible,
 *   bouton orange lecture/pause + barre de progression orange en dessous,
 *   comme les présentations sectorielles ;
 * - les deux lecteurs journalisent les événements média (diagnostic §3) et
 *   maintiennent l'écran allumé pendant la lecture uniquement (une
 *   extinction automatique coupe la voix via onPause natif) ;
 * - un événement `error` sans code d'erreur sur le média (artefact WebView
 *   connu) ne peut ni arrêter une lecture en cours ni s'afficher après une
 *   fin normale.
 */
class PresentationAudioPlayerContractTest {

    private fun assetsRoot(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("vitrine-video-app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Impossible de localiser src/main/assets depuis ${File(".").absolutePath}")
    }

    private fun assetText(relative: String): String {
        val f = File(assetsRoot(), "mockup/v17/$relative")
        assertTrue("Asset absent: mockup/v17/$relative", f.isFile)
        return f.readText()
    }

    private fun mainActivityText(): String {
        val candidates = listOf(
            File("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt"),
            File("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt")
        )
        val f = candidates.firstOrNull { it.isFile }
            ?: error("MainActivity.kt introuvable depuis ${File(".").absolutePath}")
        return f.readText()
    }

    @Test
    fun homePlayerHasNoNativeControls() {
        val js = assetText("etapes/etapes.js")
        assertFalse(
            "Le lecteur d'accueil ne doit jamais exposer les commandes natives Android",
            js.contains("<audio id=\"audio\" controls")
        )
        assertTrue("barre de progression présente", js.contains("id=\"listen-playbar\""))
        assertTrue("remplissage de progression présent", js.contains("id=\"listen-playbar-fill\""))
        assertTrue("temps écoulé/total présent", js.contains("id=\"listen-playbar-time\""))
        assertTrue("barres animées présentes", js.contains("class=\"listen-eq\""))
        assertTrue("icône pause présente", js.contains("listen-icon-pause"))
    }

    @Test
    fun homePlayerMirrorsPresentationMechanics() {
        val js = assetText("etapes/etapes.js")
        assertTrue("état lecture", js.contains("is-playing"))
        assertTrue("état pause", js.contains("is-paused"))
        assertTrue("libellé reprise FR", js.contains("Continuer l’écoute"))
        assertTrue("libellé lecture FR", js.contains("En écoute…"))
        assertTrue("seek tactile/clavier", js.contains("seekFromClientX"))
        assertTrue("écran maintenu en lecture", js.contains("setScreenAwake(true)"))
        assertTrue("écran libéré hors lecture", js.contains("setScreenAwake(false)"))
    }

    @Test
    fun spuriousMediaErrorCannotStopPlaybackInEitherPlayer() {
        val home = assetText("etapes/etapes.js")
        assertTrue(
            "accueil : garde error sans code",
            home.contains("if(!audio.error)return")
        )
        val presentation = assetText("presentations/presentation.js")
        assertTrue(
            "présentations : garde error sans code",
            presentation.contains("if(!track.error)return")
        )
    }

    @Test
    fun audioDiagnosticsWiredInBothPlayersAndNativeHost() {
        assertTrue(
            "accueil : traces diagnostic",
            assetText("etapes/etapes.js").contains("logAudioDiag")
        )
        assertTrue(
            "présentations : traces diagnostic",
            assetText("presentations/presentation.js").contains("logAudioDiag")
        )
        val host = mainActivityText()
        assertTrue("hôte : réception du diagnostic", host.contains("fun logAudioDiag("))
        assertTrue(
            "hôte : maintien écran pendant la lecture",
            host.contains("fun setKeepScreenOn(")
        )
    }

    @Test
    fun homePlayerCssDefinesPlaybarEqAndInvisibleAudio() {
        val css = assetText("etapes/etapes.css")
        assertTrue("piste de progression", css.contains(".listen-playbar-track"))
        assertTrue("animation des barres", css.contains("@keyframes etapes-eq-bounce"))
        assertTrue(
            "élément audio technique invisible",
            css.contains(".audio-card audio{display:none!important}")
        )
    }

    @Test
    fun presentationPlayerKeepsItsValidatedCustomControls() {
        val js = assetText("presentations/presentation.js")
        assertTrue("playbar conservée", js.contains("presentation-playbar-fill"))
        assertTrue("sync temps conservée", js.contains("syncPlayTime()"))
        assertTrue("seek conservé", js.contains("seekFromClientX"))
        val html = assetText("presentations/index.html")
        assertFalse(
            "aucun lecteur natif exposé sur les présentations",
            html.contains("id=\"presentation-track\" controls")
        )
        assertTrue("playbar HTML conservée", html.contains("id=\"presentation-playbar\""))
    }
}
