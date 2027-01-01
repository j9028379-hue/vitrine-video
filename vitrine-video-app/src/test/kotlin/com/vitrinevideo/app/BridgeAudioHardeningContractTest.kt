package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * P0 correctif voix — mécanisme commun de lecture fiable des voix intégrées :
 * - le serveur d'assets sert les MP3 depuis des tranches mémoire exactes
 *   (200/206/416/HEAD inchangés) et journalise chaque requête audio
 *   (tag VitrineAudioServe) pour prouver sur appareil ce que le pipeline
 *   média demande et ce qui lui est répondu ;
 * - le bridge durcit TOUTES les voix HTMLAudio des écrans en un seul point
 *   (rejeu unique après réinitialisation du chargement, annulé par une pause
 *   explicite de la page ; échec propagé tel quel ensuite), maintient l'écran
 *   allumé pendant la lecture et journalise play/pause/ended/error.
 * Aucune interface n'est modifiée par ce contrat.
 */
class BridgeAudioHardeningContractTest {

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

    private fun assetWebRequestHandlerText(): String {
        val candidates = listOf(
            File("src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt"),
            File("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt")
        )
        val f = candidates.firstOrNull { it.isFile }
            ?: error("AssetWebRequestHandler.kt introuvable depuis ${File(".").absolutePath}")
        return f.readText()
    }

    @Test
    fun audioAssetsServedFromExactMemorySlices() {
        val handler = assetWebRequestHandlerText()
        assertTrue(
            "les voix intégrées passent par buildAudioPayload",
            handler.contains("private fun buildAudioPayload(")
        )
        assertTrue(
            "tranche mémoire exacte servie au pipeline média",
            handler.contains("ByteArrayInputStream(bytes, parsed.start.toInt(), length.toInt())")
        )
        assertFalse(
            "l'ancien chemin à flux vivant BoundedInputStream ne sert plus l'audio",
            handler.contains("buildRangePayload(assetPath, mime, encoding, rangeHeader, isHead)")
        )
        assertTrue(
            "en-tête no-transform conservé sur les réponses audio 200",
            handler.contains("\"Cache-Control\" to \"no-transform\"")
        )
    }

    @Test
    fun audioRequestsAreLoggedForDeviceDiagnosis() {
        val handler = assetWebRequestHandlerText()
        assertTrue("chaque requête audio est journalisée", handler.contains("\"VitrineAudioServe\""))
        assertTrue(
            "la plage demandée est journalisée avec le statut servi",
            handler.contains("range=\${rangeHeader ?: \"-\"}") &&
                handler.contains("status=\${payload.statusCode}")
        )
    }

    @Test
    fun bridgeHardensEveryHtmlAudioVoiceInOnePlace() {
        val bridge = assetText("android-v17-bridge.js")
        assertTrue(
            "durcissement installé une seule fois",
            bridge.contains("__vitrineAudioHardeningInstalled")
        )
        assertTrue(
            "rejeu unique du premier play() rejeté",
            bridge.contains("HTMLMediaElement.prototype.play")
        )
        assertTrue(
            "réinitialisation du chargement avant rejeu",
            bridge.contains("media.load()")
        )
        assertTrue(
            "une pause explicite de la page annule le rejeu (pas de reprise contre l'utilisateur)",
            bridge.contains("pauseIntent")
        )
        assertTrue(
            "écran maintenu allumé pendant toute lecture audio (pont natif)",
            bridge.contains("setKeepScreenOn")
        )
        assertTrue(
            "diagnostic unifié des événements média vers logcat",
            bridge.contains("logAudioDiag") && bridge.contains("[VV_AUDIO] ")
        )
        assertTrue(
            "le durcissement ne touche que les éléments AUDIO, jamais les vidéos",
            bridge.contains("media.tagName !== 'AUDIO'")
        )
    }
}
