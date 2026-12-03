package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.webkit.WebView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Real-device coverage of the two official interactive Beauty screens. */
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

    private fun capture(name: String) {
        val bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot()
            ?: error("Android UiAutomation returned no screenshot for $name")
        val context = instrumentation.targetContext
        val directory = File(context.getExternalFilesDir(null), "beauty-ui-evidence")
        check(directory.mkdirs() || directory.isDirectory)
        File(directory, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test
    fun capturesBothScreensAndChecksAllSpecialtyTemplateSelections() {
        val context = instrumentation.targetContext
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent) as Activity
        val webViewField = MainActivity::class.java.getDeclaredField("webView").apply { isAccessible = true }
        val webView = webViewField.get(activity) as WebView
        try {
            waitFor(webView, "String(!!window.__vitrineFlow)", "true")
            Thread.sleep(2_900) // Let the official splash auto-advance finish before entering the test flow.
            assertEquals("s-sector", evaluate(webView, "(window.__vitrineFlow.goTo('s-sector',false), 's-sector')"))
            evaluate(webView, "document.querySelector('#s-sector .card[data-sector=\\\"beaute\\\"]').click(); 'ok'")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-specialty")
            waitFor(webView, "String([...document.querySelectorAll('#s-specialty img')].every(i=>i.complete&&i.naturalWidth>0))", "true")
            assertEquals("Quelle est votre spécialité ?", evaluate(webView, "document.querySelector('.beauty-specialty-title').textContent"))
            assertEquals("3", evaluate(webView, "String(document.querySelectorAll('#s-specialty .beauty-specialty').length)"))
            Thread.sleep(450)
            capture("beauty-specialty.png")

            val specialties = listOf("coiffeur", "coiffeuse", "estheticienne")
            val formats = listOf("b1", "b2", "b4")
            for (specialty in specialties) {
                evaluate(webView, "document.querySelector('#s-specialty .beauty-specialty[data-specialty=\\\"$specialty\\\"]').click(); 'ok'")
                assertEquals("true", evaluate(webView, "document.querySelector('#s-specialty .beauty-specialty[data-specialty=\\\"$specialty\\\"]').getAttribute('aria-pressed')"))
                evaluate(webView, "document.querySelector('#specialty-next').click(); 'ok'")
                waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-formats")
                assertEquals(specialty, evaluate(webView, "window.__vitrineFlow.getState().specialty"))
                assertEquals("3", evaluate(webView, "String(document.querySelectorAll('#beauty-reference-screen .beauty-hotspot[data-format]').length)"))
                assertEquals("b1|b2|b4", evaluate(webView, "[...document.querySelectorAll('#beauty-reference-screen .beauty-hotspot[data-format]')].map(e=>e.dataset.format).join('|')"))
                waitFor(webView, "String(document.querySelector('.beauty-reference-image').complete&&document.querySelector('.beauty-reference-image').naturalWidth===861&&document.querySelector('.beauty-reference-image').naturalHeight===1827)", "true")
                assertEquals("true", evaluate(webView, "(()=>{const r=document.querySelector('.beauty-reference-art').getBoundingClientRect();return r.width<=innerWidth+1&&r.height<=innerHeight+1&&document.querySelector('#s-formats').scrollHeight<=document.querySelector('#s-formats').clientHeight+1})()"))
                Thread.sleep(450)
                if (specialty == "coiffeuse") capture("beauty-template-presentation.png")

                for (format in formats) {
                    evaluate(webView, "document.querySelector('#beauty-reference-screen .beauty-hotspot[data-format=\\\"$format\\\"]').click(); 'ok'")
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-questions")
                    assertEquals("$specialty/$format", "$specialty/${evaluate(webView, "window.__vitrineFlow.getState().format")}")
                    assertEquals(specialty, evaluate(webView, "window.__vitrineFlow.getState().specialty"))
                    evaluate(webView, "document.querySelectorAll('#s-questions input').forEach(i=>{if(!i.closest('.field').hidden&&i.required)i.value='Salon test';}); document.querySelector('#questions-next').click(); 'ok'")
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-guide-intro")
                    assertEquals(specialty, evaluate(webView, "window.__vitrineFlow.getState().specialty"))
                    assertEquals(format, evaluate(webView, "window.__vitrineFlow.getState().format"))
                    evaluate(webView, "window.__vitrineFlow.goTo('s-formats',true); 'ok'")
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-formats")
                }
                if (specialty != specialties.last()) {
                    evaluate(webView, "document.querySelector('#formats-back').click(); 'ok'")
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-specialty")
                }
            }
            val evidence = File(context.getExternalFilesDir(null), "beauty-ui-evidence")
            assertTrue(File(evidence, "beauty-specialty.png").length() > 10_000)
            assertTrue(File(evidence, "beauty-template-presentation.png").length() > 10_000)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
