package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * P0 correctif voix — mécanisme commun de lecture fiable des voix intégrées :
 * - le serveur d'assets sert les MP3 depuis des tranches mémoire exactes
 *   (200/206/416/HEAD inchangés), enveloppées du préfixe virtuel qui absorbe
 *   le skip(rangeStart) réappliqué par Android WebView aux réponses 206
 *   (cause prouvée des coupures en cours de lecture malgré des réponses
 *   RFC 206 correctes : wry#1864, Pine#381) ; chaque requête audio est
 *   journalisée (tag VitrineAudioServe + miroir fichier borné) ;
 * - le bridge pilote TOUTES les voix HTMLAudio par une machine à états
 *   explicite (IDLE → LOADING → READY → PLAYING → PAUSED → ENDED / ERROR) :
 *   tentatives sérialisées par jeton, pause utilisateur jamais reprise
 *   automatiquement, erreurs transitoires absorbées avant les pages avec
 *   reprise bornée à la position conservée, watchdog anti-stall, reprise
 *   contrôlée après arrière-plan, sessions journalisées (VitrineAudioDiag).
 * Aucune interface n'est modifiée par ce contrat. Les transitions elles-mêmes
 * sont exercées par le harnais d'exécution (HTMLMediaElement factice).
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
    fun audioAssetsServedFromExactMemorySlicesWithRangePrefix() {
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
        assertTrue(
            "le préfixe virtuel absorbe le double-saut Chromium sur les 206 (audio + vidéo)",
            handler.contains("RangePrefixInputStream(parsed.start") &&
                handler.contains("shouldApplyRangePrefix(rangeHeader)")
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
        assertTrue(
            "miroir fichier borné des diagnostics (récupération sur appareil)",
            handler.contains("AudioDiagFile.append(context")
        )
    }

    @Test
    fun bridgeDrivesEveryHtmlAudioVoiceByExplicitStateMachine() {
        val bridge = assetText("android-v17-bridge.js")
        assertTrue(
            "machine à états installée une seule fois",
            bridge.contains("__vitrineAudioMachineInstalled")
        )
        assertTrue(
            "états explicites IDLE/LOADING/READY/PLAYING/PAUSED/ENDED/ERROR",
            bridge.contains("'PLAYING'") && bridge.contains("'PAUSED'") &&
                bridge.contains("'ENDED'") && bridge.contains("'ERROR'") &&
                bridge.contains("'LOADING'")
        )
        assertTrue(
            "tentatives play() sérialisées par jeton",
            bridge.contains("m.token++") && bridge.contains("tentative supplantée")
        )
        assertTrue(
            "reprise bornée (budget de 2) après réinitialisation du chargement",
            bridge.contains("m.recoveries >= 2") && bridge.contains("nativeLoad.call(media)")
        )
        assertTrue(
            "erreurs transitoires absorbées avant les gestionnaires des pages",
            bridge.contains("stopPropagation")
        )
        assertTrue(
            "watchdog anti-stall (aucun progrès pendant PLAYING)",
            bridge.contains("stallWatchdog")
        )
        assertTrue(
            "reprise contrôlée après arrière-plan, jamais après une pause utilisateur",
            bridge.contains("visibilitychange") && bridge.contains("systemPaused") &&
                bridge.contains("pauseIntent")
        )
        assertTrue(
            "écran maintenu allumé pendant la lecture (pont natif)",
            bridge.contains("setKeepScreenOn")
        )
        assertTrue(
            "sessions journalisées avec identifiant vers logcat",
            bridge.contains("logAudioDiag") && bridge.contains("[VV_AUDIO] ") &&
                bridge.contains("'s=' + m.session")
        )
        assertTrue(
            "la machine ne touche que les éléments AUDIO, jamais les vidéos",
            bridge.contains("media.tagName !== 'AUDIO'")
        )
    }
}
