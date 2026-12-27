package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.view.View
import android.webkit.WebView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.app.flow.LatestPrivateVideoStore
import com.vitrinevideo.app.flow.LocalTestEntitlementStore
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.V10UiCheckpointStore
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Exercises the real WebView -> JavascriptInterface -> main Handler startup order in an isolated cache sandbox. */
@RunWith(AndroidJUnit4::class)
class V10CheckpointStartupOrderInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun evaluate(webView: WebView, javascript: String): String {
        val result = AtomicReference<String>()
        val latch = CountDownLatch(1)
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(javascript) { value -> result.set(value); latch.countDown() }
        }
        check(latch.await(10, TimeUnit.SECONDS)) { "Timed out evaluating V10 startup JavaScript" }
        return result.get().orEmpty().trim('"')
    }

    private fun waitFor(timeoutSeconds: Long = 30, condition: () -> Boolean) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
        while (System.nanoTime() < deadline) {
            if (condition()) return
            Thread.sleep(100)
        }
        error("Timed out waiting for V10 Android startup/restore condition")
    }

    private fun root(slot: String): File = File(instrumentation.targetContext.cacheDir, "v10-instrumentation/$slot")

    private fun start(slot: String): Pair<Activity, WebView> {
        val context = instrumentation.targetContext
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_TEST_STORAGE_SLOT, slot)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = MainActivity::class.java.getDeclaredField("webView")
            .apply { isAccessible = true }.get(activity) as WebView
        return activity to webView
    }

    private fun waitForRestored(webView: WebView) {
        waitFor {
            evaluate(webView, "String(window.__vitrineNativeRestoreComplete===true)") == "true" &&
                evaluate(webView, "String(!!window.__vitrineOfficial)") == "true"
        }
    }

    @Test
    fun startupScreenNotificationsCannotReplacePreviouslySavedDraftBeforeRestoreCompletes() {
        val slot = "checkpoint-" + UUID.randomUUID().toString().take(12)
        val files = root(slot)
        val manager = SessionLifecycleManager(files)
        assertEquals(false, manager.initialize())
        manager.selectTemplate("COMMERCE-T2")
        manager.updateResponses(mapOf("nom" to "Boutique Kandi", "produit" to "Sac tissé"))
        manager.recordUiScreen("s-questions")
        val saved = JSONObject().apply {
            put("screenId", "s-questions")
            put("lang", "en")
            put("sector", "commerce")
            put("format", "t2")
            put("templateId", "COMMERCE-T2")
            put("sceneIndex", 0)
            put("inputs", JSONObject().put("q-nom", "Boutique Kandi").put("q-produit", "Sac tissé"))
        }.toString()
        V10UiCheckpointStore(files).recordState(manager.creationId, saved)
        var activity: Activity? = null
        try {
            val (started, webView) = start(slot)
            activity = started
            waitForRestored(webView)
            assertEquals("s-questions", evaluate(webView, "document.querySelector('.screen.is-active').id"))
            assertEquals("Boutique Kandi", evaluate(webView, "document.querySelector('#q-nom').value"))
            assertEquals("Sac tissé", evaluate(webView, "document.querySelector('#q-produit').value"))

            // Let the initial MutationObserver and any onPageFinished callbacks drain.
            Thread.sleep(500)
            val store = V10UiCheckpointStore(files)
            assertEquals("s-questions", store.screenForSession(manager.creationId))
            assertEquals("Boutique Kandi", JSONObject(store.stateJsonForSession(manager.creationId)!!)
                .getJSONObject("inputs").getString("q-nom"))

            // Once restoration is acknowledged, a real subsequent UI navigation persists normally.
            evaluate(webView, "window.__vitrineOfficial.goTo('s-sector',false); 'ok'")
            waitFor { store.screenForSession(manager.creationId) == "s-sector" }
            assertEquals("Boutique Kandi", JSONObject(store.stateJsonForSession(manager.creationId)!!)
                .getJSONObject("inputs").getString("q-nom"))
        } finally {
            activity?.let { instrumentation.runOnMainSync { it.finish() } }
            files.deleteRecursively() // only this UUID-scoped test cache directory
        }
    }

    @Test
    fun reopeningFinalResultKeepsPrivateMp4CreditsAndUnlockAndOpensNativePlayerOnTap() {
        val slot = "final-video-" + UUID.randomUUID().toString().take(12)
        val files = root(slot)
        val videoId = UUID.randomUUID().toString()
        val video = File(files, "vitrine_exports/$videoId/Film.mp4")
        video.parentFile?.mkdirs()
        instrumentation.targetContext.assets.open("mockup/v10/assets/video/accueil-motion.mp4").use { source ->
            video.outputStream().use { output -> source.copyTo(output) }
        }
        val latestStore = LatestPrivateVideoStore(files)
        latestStore.record(video, videoId, "COMMERCE-T2", 1234L)
        val entitlements = LocalTestEntitlementStore(File(files, "local_test/entitlements.properties"))
        val reservation = entitlements.beginOutput("unlock-preview-0001", videoId)
        assertEquals("reserved", reservation.status)
        assertEquals(true, entitlements.finishOperation("unlock-preview-0001", success = true))
        assertEquals(2, entitlements.snapshot().creditsRemaining)
        val savedUi = JSONObject().apply {
            put("screenId", "s-result")
            put("lang", "en")
            put("sector", "commerce")
            put("format", "t2")
            put("templateId", "COMMERCE-T2")
            put("sceneIndex", 0)
            put("inputs", JSONObject().put("q-nom", "Boutique Kandi"))
        }.toString()
        V10UiCheckpointStore(files).recordState(videoId, savedUi)

        var first: Activity? = null
        var reopened: Activity? = null
        try {
            val (initial, initialWebView) = start(slot)
            first = initial
            waitForRestored(initialWebView)
            assertEquals("s-result", evaluate(initialWebView, "document.querySelector('.screen.is-active').id"))
            instrumentation.runOnMainSync { initial.finish() }
            first = null

            val (activity, webView) = start(slot)
            reopened = activity
            waitForRestored(webView)
            assertEquals("s-result", evaluate(webView, "document.querySelector('.screen.is-active').id"))
            assertEquals("2", evaluate(webView, "document.querySelector('#credit-digit-t').textContent"))
            assertEquals("true", evaluate(webView, "String(document.querySelector('#result-play')!==null)"))
            assertTrue("the indexed final private MP4 must remain in place", video.isFile && video.length() > 0L)
            assertEquals(video.canonicalFile, latestStore.latest()!!.file.canonicalFile)

            // The result screen asks the user to tap Play; that command opens the native player and autoplays.
            evaluate(webView, "document.querySelector('#result-play').click(); 'ok'")
            val finalOverlay = MainActivity::class.java.getDeclaredField("finalOverlay")
                .apply { isAccessible = true }.get(activity) as View
            waitFor { finalOverlay.visibility == View.VISIBLE }
            val player = MainActivity::class.java.getDeclaredField("mediaPlayer")
                .apply { isAccessible = true }.get(activity)
            val exo = player.javaClass.getDeclaredField("player").apply { isAccessible = true }
            waitFor(20) {
                val playing = AtomicReference(false)
                instrumentation.runOnMainSync {
                    val instance = exo.get(player)
                    playing.set(instance != null && instance.javaClass.getMethod("isPlaying").invoke(instance) as Boolean)
                }
                playing.get()
            }
            assertEquals(2, entitlements.snapshot().creditsRemaining)
            val unlockedProbe = entitlements.beginOutput("unlock-probe-0001", videoId)
            assertEquals("free", unlockedProbe.source)
            entitlements.finishOperation("unlock-probe-0001", success = false)
        } finally {
            listOfNotNull(first, reopened).forEach { instrumentation.runOnMainSync { it.finish() } }
            files.deleteRecursively() // only this UUID-scoped test cache directory
        }
    }
}
