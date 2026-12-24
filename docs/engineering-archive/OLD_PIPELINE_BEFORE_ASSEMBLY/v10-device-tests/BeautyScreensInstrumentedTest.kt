package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.webkit.WebView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Device-side smoke coverage for the official v10 WebView entry and routes. */
@RunWith(AndroidJUnit4::class)
class BeautyScreensInstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun evaluate(webView: WebView, javascript: String): String {
        val result = AtomicReference<String>()
        val latch = CountDownLatch(1)
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(javascript) { value -> result.set(value); latch.countDown() }
        }
        check(latch.await(10, TimeUnit.SECONDS)) { "Timed out evaluating WebView JavaScript" }
        return result.get().orEmpty().trim('"')
    }

    private fun waitFor(webView: WebView, expression: String, expected: String) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
        while (System.nanoTime() < deadline) {
            if (evaluate(webView, expression) == expected) return
            Thread.sleep(100)
        }
        error("Timed out waiting for $expression == $expected; got ${evaluate(webView, expression)}")
    }

    @Test
    fun v10WebViewKeepsLanguageSelectionAndRoutesToBeautySpecialties() {
        val context = instrumentation.targetContext
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = MainActivity::class.java.getDeclaredField("webView")
            .apply { isAccessible = true }.get(activity) as WebView
        try {
            waitFor(webView, "String(!!window.__vitrineOfficial)", "true")
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true")
            assertEquals("true", evaluate(webView, "document.querySelector('#s-lang')!==null"))
            assertEquals("true", evaluate(webView, "document.querySelector('#s-specialty')!==null"))

            evaluate(webView, "window.__vitrineOfficial.goTo('s-lang',false); 'ok'")
            evaluate(webView, "document.querySelector('.lang-card[data-lang=\\\"en\\\"]').click(); 'ok'")
            assertEquals("en", evaluate(webView, "window.__vitrineOfficial.state.lang"))
            evaluate(webView, "document.querySelector('#lang-next').click(); 'ok'")
            waitFor(webView, "document.querySelector('#s-intro').classList.contains('is-active')", "true")
            assertEquals("I WANT MORE CUSTOMERS", evaluate(webView, "document.querySelector('#intro-next').getAttribute('aria-label')"))
            evaluate(webView, "document.querySelector('#intro-next').click(); 'ok'")
            waitFor(webView, "document.querySelector('#s-sector').classList.contains('is-active')", "true")
            evaluate(webView, "document.querySelector('#s-sector [data-sec=\\\"beaute\\\"]').click(); 'ok'")
            waitFor(webView, "document.querySelector('#s-specialty').classList.contains('is-active')", "true")
            evaluate(webView, "document.querySelector('#s-specialty [data-specialty=\\\"coiffeuse\\\"]').click(); 'ok'")
            waitFor(webView, "document.querySelector('#s-presentation-beaute').classList.contains('is-active')", "true")
            assertEquals("coiffeuse", evaluate(webView, "window.__vitrineOfficial.state.specialty"))
            waitFor(webView, "String(document.querySelector('#beaute-pres-img').complete&&document.querySelector('#beaute-pres-img').naturalWidth>0)", "true")
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }

    @Test
    fun optimizedV10GuideAndDemoAssetsRemainPackaged() {
        val assets = instrumentation.targetContext.assets
        val names = listOf(
            "mockup/v10/assets/audio/vo-accueil-presentation.mp3",
            "mockup/v10/assets/video/accueil-motion.mp4",
            "mockup/v10/assets/images/choix-secteur-beaute.webp"
        )
        for (name in names) {
            assets.open(name).use { stream -> assertTrue("$name must not be empty", stream.read() >= 0) }
        }
    }
}
