package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.webkit.WebView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.app.bridge.AndroidAssetDataSource
import com.vitrinevideo.app.bridge.AssetResponseBuilder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Real Android WebView playback completion checks for each spoken-audio family. */
@RunWith(AndroidJUnit4::class)
class V10SpokenAudioPlaybackInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun evaluate(webView: WebView, javascript: String): String {
        val result = AtomicReference<String>()
        val latch = CountDownLatch(1)
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(javascript) { value -> result.set(value); latch.countDown() }
        }
        check(latch.await(10, TimeUnit.SECONDS)) { "Timed out evaluating V10 WebView JavaScript" }
        return result.get().orEmpty().trim('"')
    }

    private fun waitFor(webView: WebView, expression: String, expected: String, timeoutSeconds: Long = 25) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
        while (System.nanoTime() < deadline) {
            if (evaluate(webView, expression) == expected) return
            Thread.sleep(150)
        }
        val guideDiagnostics = evaluate(
            webView,
            "(()=>{const a=document.querySelector('#guide-audio');if(!a)return 'guide-audio=absent';const e=a.error;return ['src='+a.currentSrc,'errorCode='+(e?e.code:'none'),'errorMessage='+(e?.message||''),'networkState='+a.networkState,'readyState='+a.readyState,'duration='+a.duration,'currentTime='+a.currentTime,'paused='+a.paused].join(';')})()"
        )
        error("Timed out waiting for $expression == $expected; got ${evaluate(webView, expression)}; guideMedia={$guideDiagnostics}")
    }

    private fun allVoiceAssetPaths(path: String = "mockup/v10/assets/audio"): List<String> {
        val assets = instrumentation.targetContext.assets
        return assets.list(path).orEmpty().flatMap { child ->
            val full = "$path/$child"
            val children = assets.list(full).orEmpty()
            if (children.isNotEmpty()) allVoiceAssetPaths(full)
            else if (child.endsWith(".mp3", ignoreCase = true)) listOf(full)
            else emptyList()
        }
    }

    private fun decodedDurationMs(assetPath: String): Long {
        val retriever = MediaMetadataRetriever()
        try {
            instrumentation.targetContext.assets.openFd(assetPath).use { fd ->
                retriever.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            return retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }
    }

    private fun playToEnd(webView: WebView, selector: String, expectedName: String, keepPlayingSeconds: Long, exercisePauseResume: Boolean = false) {
        val quotedSelector = org.json.JSONObject.quote(selector)
        val button = "document.querySelector($quotedSelector)"
        assertEquals("true", evaluate(webView, "$button!==null"))
        val srcExpression = "$button.dataset.audioSrc||''"
        val startedExpression = "$button.dataset.audioState||''"
        if (evaluate(webView, "String($startedExpression)") != "playing") {
            evaluate(webView, "$button.click(); 'started'")
        }
        waitFor(webView, "String($startedExpression)", "playing", 20)
        assertTrue("Wrong audio source for $selector: ${evaluate(webView, srcExpression)}", evaluate(webView, srcExpression).contains(expectedName))

        // An irrelevant class mutation while remaining on the screen used to reset
        // several player instances and cut their playback. Prove the WebView keeps playing.
        evaluate(webView, "document.querySelector('.screen.is-active').classList.add('instrumentation-layout-check'); 'ok'")
        Thread.sleep(TimeUnit.SECONDS.toMillis(keepPlayingSeconds))
        assertEquals("playing", evaluate(webView, "String($startedExpression)"))
        if (exercisePauseResume) {
            evaluate(webView, "$button.click(); 'paused'")
            waitFor(webView, "String($startedExpression)", "paused", 10)
            evaluate(webView, "$button.click(); 'resumed'")
            waitFor(webView, "String($startedExpression)", "playing", 10)
        }

        // A long timeout avoids mistaking slow emulation for an interrupted clip; the
        // selected asset was independently decoded and duration-checked above.
        waitFor(webView, "String($startedExpression)", "ended", 120)
    }

    @Test
    fun sceneOneGuideWebViewPlaybackReachesNaturalEndInEnglish() {
        val context = instrumentation.targetContext
        val guideAssetPath = "mockup/v10/assets/audio/en/scene1-guide.mp3"
        val guideBytes = context.assets.open(guideAssetPath).use { it.readBytes() }
        assertTrue("The exact English scene-one guide asset in the APK must be nonempty", guideBytes.isNotEmpty())
        assertTrue("The exact English scene-one guide asset must decode to a positive duration", decodedDurationMs(guideAssetPath) > 0L)

        val responseBuilder = AssetResponseBuilder(AndroidAssetDataSource(context.assets))
        val guideRangeStart = 178_068
        val lateRange = responseBuilder.build(guideAssetPath, "GET", "bytes=$guideRangeStart-")
        assertEquals(206, lateRange.statusCode)
        assertEquals("bytes $guideRangeStart-${guideBytes.lastIndex}/${guideBytes.size}", lateRange.headers["Content-Range"])
        assertArrayEquals(guideBytes.copyOfRange(guideRangeStart, guideBytes.size), lateRange.body.readBytes())

        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = MainActivity::class.java.getDeclaredField("webView")
            .apply { isAccessible = true }.get(activity) as WebView
        try {
            waitFor(webView, "String(!!window.__vitrineOfficial)", "true", 30)
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true", 30)
            evaluate(webView, "window.__vitrineOfficial.state.lang='en'; window.__vitrineOfficial.applyLanguage(); window.__vitrineOfficial.state.format='t1'; window.__vitrineOfficial.flow.template='t1'; window.__vitrineOfficial.flow.scene=0; window.__vitrineOfficial.flow.stage='guide'; window.__vitrineOfficial.goTo('s-capture',false); window.__vitrineOfficial.renderFlow(); 'ok'")
            playToEnd(webView, "#guide-audio-toggle", "en/scene1-guide.mp3", 1)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test
    fun v10VoiceAssetsDecodeAndRepresentativeWebViewVoicesReachNaturalEndInFrAndEn() {
        val paths = allVoiceAssetPaths()
        assertEquals("Expected complete V10 French/English spoken MP3 inventory", 134, paths.size)
        val durations = paths.associateWith(::decodedDurationMs)
        val invalid = durations.filterValues { it <= 0L }
        assertTrue("Unreadable/zero-duration V10 voice assets: $invalid", invalid.isEmpty())

        val context = instrumentation.targetContext
        val guideAssetPath = "mockup/v10/assets/audio/en/scene1-guide.mp3"
        val guideBytes = context.assets.open(guideAssetPath).use { it.readBytes() }
        assertTrue("The exact English scene-one guide asset in the APK must be nonempty", guideBytes.isNotEmpty())
        assertTrue("The exact English scene-one guide asset must decode to a positive duration", (durations[guideAssetPath] ?: 0L) > 0L)
        val responseBuilder = AssetResponseBuilder(AndroidAssetDataSource(context.assets))
        val fullGuideResponse = responseBuilder.build(guideAssetPath)
        assertEquals(200, fullGuideResponse.statusCode)
        assertEquals("audio/mpeg", fullGuideResponse.mimeType)
        assertEquals(guideBytes.size.toString(), fullGuideResponse.headers["Content-Length"])
        assertArrayEquals("The WebView asset responder must serve the exact packaged guide bytes", guideBytes, fullGuideResponse.body.readBytes())
        val guideRangeResponse = responseBuilder.build(guideAssetPath, "GET", "bytes=0-4095")
        assertEquals(206, guideRangeResponse.statusCode)
        assertArrayEquals(guideBytes.copyOfRange(0, 4096), guideRangeResponse.body.readBytes())
        val lateRangeStart = 178_068
        val guideLateRangeResponse = responseBuilder.build(guideAssetPath, "GET", "bytes=$lateRangeStart-")
        assertEquals(206, guideLateRangeResponse.statusCode)
        assertEquals("bytes $lateRangeStart-${guideBytes.lastIndex}/${guideBytes.size}", guideLateRangeResponse.headers["Content-Range"])
        assertArrayEquals(guideBytes.copyOfRange(lateRangeStart, guideBytes.size), guideLateRangeResponse.body.readBytes())

        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = MainActivity::class.java.getDeclaredField("webView")
            .apply { isAccessible = true }.get(activity) as WebView
        try {
            waitFor(webView, "String(!!window.__vitrineOfficial)", "true", 30)
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true", 30)
            waitFor(webView, "String(document.querySelector('#s-lang')!==null)", "true", 30)
            evaluate(webView, "window.__vitrineOfficial.goTo('s-intro',false); 'ok'")
            playToEnd(webView, "#pres-toggle", "vo-accueil-presentation.mp3", 1, exercisePauseResume = true)

            evaluate(webView, "window.__vitrineOfficial.goTo('s-presentation-commerce',false); 'ok'")
            playToEnd(webView, "#com-toggle", "vo-secteur-commerce.mp3", 1)
            evaluate(webView, "document.querySelector('#com-toggle').click(); 'replay'")
            waitFor(webView, "String(document.querySelector('#com-toggle').dataset.audioState)", "playing", 15)
            evaluate(webView, "window.__vitrineOfficial.goTo('s-sector',false); 'left-audio-screen'")
            waitFor(webView, "String(document.querySelector('#com-toggle').dataset.audioState)", "paused", 10)
            assertEquals("true", evaluate(webView, "String(document.querySelector('#com-toggle').closest('.screen').classList.contains('is-active')===false)"))
            waitFor(webView, "document.querySelector('#com-cur').textContent", "0:00", 5)
            assertEquals("true", evaluate(webView, "String(document.querySelector('#com-toggle').getAttribute('aria-pressed')==='false')"))

            evaluate(webView, "window.__vitrineOfficial.state.lang='en'; window.__vitrineOfficial.applyLanguage(); window.__vitrineOfficial.goTo('s-presentation-resto',false); 'ok'")
            playToEnd(webView, "#resto-toggle", "vo-secteur-resto.mp3", 1)

            evaluate(webView, "window.__vitrineOfficial.state.sector='beaute'; window.__vitrineOfficial.state.specialty='coiffeuse'; window.__vitrineOfficial.goTo('s-presentation-beaute',false); 'ok'")
            evaluate(webView, "document.querySelector('#beaute-pres-hot').click(); 'ok'")
            playToEnd(webView, "#beaute-toggle", "vo-presentation-beaute.mp3", 1)

            val beautyVoicePairs = listOf(
                Triple("coiffeuse", "b2", "en/vo-presentation-coiffeuse.mp3"),
                Triple("coiffeur", "b4", "en/vo-presentation-coiffeur.mp3"),
                Triple("estheticienne", "b1", "en/vo-presentation-esth.mp3"),
            )
            beautyVoicePairs.forEach { (specialty, model, asset) ->
                evaluate(webView, "window.__vitrineOfficial.state.sector='beaute'; window.__vitrineOfficial.state.specialty='$specialty'; window.__vitrineOfficial.state.format='$model'; window.__vitrineOfficial.goTo('s-formats-beaute',false); 'ok'")
                evaluate(webView, "window.__vitrineOfficial.goTo('s-montre',false); 'ok'")
                playToEnd(webView, "#montre-toggle", asset, 1)
            }

            evaluate(webView, "window.__vitrineOfficial.state.format='t1'; window.__vitrineOfficial.flow.template='t1'; window.__vitrineOfficial.flow.scene=0; window.__vitrineOfficial.flow.stage='guide'; window.__vitrineOfficial.goTo('s-capture',false); window.__vitrineOfficial.renderFlow(); 'ok'")
            playToEnd(webView, "#guide-audio-toggle", "en/scene1-guide.mp3", 1)

            evaluate(webView, "window.__vitrineOfficial.flow.stage='review'; window.__vitrineOfficial.renderFlow(); 'ok'")
            playToEnd(webView, "#flow-recap-btn", "en/vo-recap-scene1.mp3", 1)

            evaluate(webView, "window.__vitrineOfficial.goTo('s-abo-choix',false); 'ok'")
            playToEnd(webView, "#ac-toggle-express", "en/vo-pass-express.mp3", 1)
            playToEnd(webView, "#ac-toggle-pro", "en/vo-pass-pro.mp3", 1)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
