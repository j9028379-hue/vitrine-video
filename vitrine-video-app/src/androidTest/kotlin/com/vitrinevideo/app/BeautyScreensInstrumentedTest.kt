package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.SystemClock
import android.view.MotionEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.webkit.WebView
import com.vitrinevideo.app.flow.TemplateCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    /** Dispatches an actual DOWN/UP pair at the element's WebView viewport center. */
    private fun tap(webView: WebView, selector: String) {
        val bounds = evaluate(webView,
            "(()=>{const e=document.querySelector('$selector');if(!e)throw Error('missing $selector');const r=e.getBoundingClientRect();return [r.left+r.width/2,r.top+r.height/2,r.width,r.height].join('|')})()")
            .split('|').map(String::toFloat)
        check(bounds[2] >= 44 && bounds[3] >= 44) { "$selector is below the 44px touch target: $bounds" }
        val density = webView.resources.displayMetrics.density
        val x = bounds[0] * density
        val y = bounds[1] * density
        instrumentation.runOnMainSync {
            val downTime = SystemClock.uptimeMillis()
            webView.dispatchTouchEvent(MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0))
            webView.dispatchTouchEvent(MotionEvent.obtain(downTime, downTime + 70, MotionEvent.ACTION_UP, x, y, 0))
        }
    }

    private fun capture(name: String) {
        val bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot()
            ?: error("Android UiAutomation returned no screenshot for $name")
        for ((x, y) in listOf(
            4 to 4, bitmap.width - 5 to 4,
            4 to bitmap.height - 5, bitmap.width - 5 to bitmap.height - 5
        )) {
            val pixel = bitmap.getPixel(x, y)
            assertFalse(
                "$name has a near-black visible display corner at ($x,$y): ${Color.red(pixel)},${Color.green(pixel)},${Color.blue(pixel)}",
                Color.red(pixel) < 40 && Color.green(pixel) < 40 && Color.blue(pixel) < 40
            )
        }
        val context = instrumentation.targetContext
        val directory = File(context.filesDir, "beauty-ui-evidence")
        check(directory.mkdirs() || directory.isDirectory)
        File(directory, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test
    fun androidBeautyArtworkKeepsOriginalAndUsesUnselectedRoundedDerivative() {
        val context = instrumentation.targetContext
        val original = context.assets.open("mockup/assets/images/beauty-ui/ecran-des-presentation-gabarit-reference.png").use {
            BitmapFactory.decodeStream(it)
        }
        val derivative = context.assets.open("mockup/assets/images/beauty-ui/ecran-des-presentation-gabarit-android.png").use {
            BitmapFactory.decodeStream(it)
        }
        try {
            assertEquals(861, original.width)
            assertEquals(1827, original.height)
            assertEquals(original.width, derivative.width)
            assertEquals(original.height, derivative.height)
            assertEquals("Only the Android derivative rounds the screen corners", 0, Color.alpha(derivative.getPixel(0, 0)))
            for ((x, y) in listOf(0 to 0, 860 to 0, 0 to 1826, 860 to 1826, 10 to 10, 850 to 10, 10 to 1816, 850 to 1816)) {
                assertEquals("Android image corner must reveal the host background at ($x,$y)", 0, Color.alpha(derivative.getPixel(x, y)))
            }
            assertEquals(255, Color.alpha(derivative.getPixel(430, 900)))
            for ((x, y) in listOf(46 to 700, 46 to 800, 46 to 900, 46 to 1000)) {
                val color = derivative.getPixel(x, y)
                assertFalse("Vitrine simple still has a permanent orange border at ($x,$y)",
                    Color.red(color) > 205 && Color.green(color) < 180 && Color.blue(color) < 130)
            }
        } finally {
            original.recycle()
            derivative.recycle()
        }
    }

    @Test
    fun frenchAndEnglishLanguageChoicesPersistAndBothTouchPathsReachSector() {
        val context = instrumentation.targetContext
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = MainActivity::class.java.getDeclaredField("webView").apply { isAccessible = true }.get(activity) as WebView
        try {
            waitFor(webView, "String(!!window.__vitrineFlow)", "true")
            evaluate(webView, "localStorage.removeItem('vitrine-language'); window.__vitrineFlow.goTo('s-lang',false); 'ok'")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-lang")
            tap(webView, ".lang-card[data-lang=\\\"fr\\\"]")
            assertEquals("fr", evaluate(webView, "window.__vitrineFlow.getState().lang"))
            assertEquals("fr", evaluate(webView, "localStorage.getItem('vitrine-language')"))
            tap(webView, "#lang-next")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-intro")
            val frenchButton = evaluate(webView, "(()=>{const b=document.querySelector('#intro-next'),r=b.getBoundingClientRect();return [getComputedStyle(b).visibility,getComputedStyle(b).pointerEvents,b.type,b.getAttribute('aria-label'),b.contains(document.elementFromPoint(r.left+r.width/2,r.top+r.height/2))].join('|')})()")
            assertEquals("visible|auto|button|JE VEUX PLUS DE CLIENTS|true", frenchButton)
            tap(webView, "#intro-next")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-sector")

            evaluate(webView, "window.__vitrineFlow.goTo('s-lang',true); 'ok'")
            tap(webView, ".lang-card[data-lang=\\\"en\\\"]")
            assertEquals("en", evaluate(webView, "window.__vitrineFlow.getState().lang"))
            assertEquals("en", evaluate(webView, "localStorage.getItem('vitrine-language')"))
            tap(webView, "#lang-next")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-intro")
            assertEquals("true", evaluate(webView, "document.querySelector('#s-intro').classList.contains('is-english')"))
            assertEquals("true", evaluate(webView, "document.querySelector('#intro-next').getAttribute('aria-label')==='I WANT MORE CUSTOMERS'"))
            tap(webView, "#intro-next")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-sector")
            assertEquals("en", evaluate(webView, "localStorage.getItem('vitrine-language')"))
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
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
            evaluate(webView, "window.__vitrineFlow.goTo('s-lang',false);document.querySelector('.lang-card[data-lang=\\\"fr\\\"]').click();document.querySelector('#lang-next').click();'ok'")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-intro")
            Thread.sleep(2_900) // Let the official splash auto-advance finish before entering the test flow.
            assertEquals("s-intro", evaluate(webView, "window.__vitrineFlow.getState().screenId"))
            capture("beauty-home-intro.png")
            assertEquals("s-sector", evaluate(webView, "(window.__vitrineFlow.goTo('s-sector',false), 's-sector')"))
            evaluate(webView, "document.querySelector('#s-sector .card[data-sector=\\\"beaute\\\"]').click(); 'ok'")
            waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-specialty")
            waitFor(webView, "String([...document.querySelectorAll('#s-specialty img')].every(i=>i.complete&&i.naturalWidth>0))", "true")
            assertEquals("Quelle est votre spécialité ?", evaluate(webView, "document.querySelector('.beauty-specialty-title').textContent"))
            assertEquals("3", evaluate(webView, "String(document.querySelectorAll('#s-specialty .beauty-specialty').length)"))
            assertEquals("false|false|false", evaluate(webView, "[...document.querySelectorAll('#s-specialty .beauty-specialty')].map(e=>e.getAttribute('aria-pressed')).join('|')"))
            assertEquals("true", evaluate(webView, "document.querySelector('#specialty-next').disabled"))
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
                    val hotspotClass = when (format) { "b1" -> "t1"; "b2" -> "t2"; else -> "t3" }
                    tap(webView, "#beauty-reference-screen .beauty-hotspot--$hotspotClass")
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-questions")
                    assertEquals("$specialty/$format", "$specialty/${evaluate(webView, "window.__vitrineFlow.getState().format")}")
                    assertEquals(specialty, evaluate(webView, "window.__vitrineFlow.getState().specialty"))
                    if (format == "b1") {
                        val manager = MainActivity::class.java.getDeclaredField("sessionManager").apply { isAccessible = true }.get(activity)
                        val templateField = manager.javaClass.getDeclaredField("templateId").apply { isAccessible = true }
                        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
                        while (templateField.get(manager) != "BEAUTE-T1" && System.nanoTime() < deadline) Thread.sleep(50)
                        assertEquals("BEAUTE-T1", templateField.get(manager))
                    } else if (format == "b4") {
                        val manager = MainActivity::class.java.getDeclaredField("sessionManager").apply { isAccessible = true }.get(activity)
                        val expectedTemplateId = when (specialty) {
                            "coiffeur" -> TemplateCatalogue.BEAUTY_COIFFEUR_T4
                            "coiffeuse" -> TemplateCatalogue.BEAUTY_COIFFEUSE_T4
                            else -> TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4
                        }
                        val templateField = manager.javaClass.getDeclaredField("templateId").apply { isAccessible = true }
                        val packageField = MainActivity::class.java.getDeclaredField("loadedPackage").apply { isAccessible = true }
                        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
                        while ((templateField.get(manager) != expectedTemplateId || packageField.get(activity) == null) && System.nanoTime() < deadline) Thread.sleep(50)
                        assertEquals(expectedTemplateId, templateField.get(manager))
                        val loaded = packageField.get(activity) as? com.vitrinevideo.engine.pkg.LoadedTemplatePackage
                            ?: error("The app did not load its Beauty T4 package for $expectedTemplateId")
                        assertEquals("BEAUTE-T4-ADAPTE", loaded.templateId)
                        assertTrue(loaded.acceptsSessionTemplateId(expectedTemplateId))
                        assertEquals("beaute_t4_t1_music_cycle_v1", loaded.audioProfile?.id)
                        assertEquals(listOf(5, 12, 7, 6), loaded.captureGuides.map { it.durationSec })
                    } else if (format == "b2") {
                        assertEquals("PRÉPARE TON SERVICE", evaluate(webView, "document.querySelector('#questions-title').textContent"))
                        assertEquals("Comment s'appelle ton activité ?|Dans quelle ville travailles-tu ?|Quel est ton numéro WhatsApp ou téléphone ?|À partir de combien coûtent vos services ?", evaluate(webView, "['q-nom','q-quartier','q-whatsapp','q-prix'].map(id=>document.querySelector('#'+id).closest('.field').querySelector('label').textContent).join('|')"))
                        assertEquals("q-nom|q-quartier|q-whatsapp|q-prix", evaluate(webView, "[...document.querySelectorAll('#s-questions .fields > .field:not([hidden]) input')].map(i=>i.id).join('|')"))
                        assertEquals("Réponds à ces questions pour personnaliser ta publicité.", evaluate(webView, "document.querySelector('#s-questions .h-sub').textContent"))
                        assertEquals("||Nos services commencent à partir de...", evaluate(webView, "['q-nom','q-quartier','q-whatsapp','q-prix'].map(id=>document.getElementById(id).placeholder).join('|')"))
                        assertEquals("true|true|true|false", evaluate(webView, "['q-nom','q-quartier','q-whatsapp','q-prix'].map(id=>document.getElementById(id).required).join('|')"))
                        assertEquals("true", evaluate(webView, "['q-contact-channel','q-contact-consent','q-prix-consent'].every(id=>document.getElementById(id)===null)"))
                    }
                    if (format == "b1") {
                        evaluate(webView, "document.querySelector('#q-nom').value='Studio Kandi';document.querySelector('#q-produit').value='Tresses';document.querySelector('#q-quartier').value='';document.querySelector('#q-whatsapp').value='';document.querySelector('#q-prix').value='';document.querySelector('#questions-next').click();'ok'")
                    } else {
                        evaluate(webView, "document.querySelectorAll('#s-questions input').forEach(i=>{if(!i.closest('.field').hidden&&i.required)i.value='Salon test';}); document.querySelector('#questions-next').click(); 'ok'")
                    }
                    waitFor(webView, "window.__vitrineFlow.getState().screenId", "s-guide-intro")
                    if (format == "b1") {
                        val manager = MainActivity::class.java.getDeclaredField("sessionManager").apply { isAccessible = true }.get(activity)
                        val responsesField = manager.javaClass.getDeclaredField("responses").apply { isAccessible = true }
                        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
                        while ((responsesField.get(manager) as Map<*, *>).keys != setOf("salon", "service", "ville", "contact", "prix") && System.nanoTime() < deadline) Thread.sleep(50)
                        val saved = responsesField.get(manager) as Map<*, *>
                        assertEquals(setOf("salon", "service", "ville", "contact", "prix"), saved.keys)
                        assertEquals("Studio Kandi", saved["salon"])
                        assertEquals("Tresses", saved["service"])
                        assertEquals("", saved["ville"])
                        assertEquals("", saved["contact"])
                        assertEquals("", saved["prix"])
                    } else if (format == "b2" || format == "b4") {
                        val manager = MainActivity::class.java.getDeclaredField("sessionManager").apply { isAccessible = true }.get(activity)
                        val responsesField = manager.javaClass.getDeclaredField("responses").apply { isAccessible = true }
                        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10)
                        while ((responsesField.get(manager) as Map<*, *>).keys != setOf("salon", "ville", "contact", "prix") && System.nanoTime() < deadline) Thread.sleep(50)
                        val saved = responsesField.get(manager) as Map<*, *>
                        assertEquals(setOf("salon", "ville", "contact", "prix"), saved.keys)
                        assertEquals("Salon test", saved["salon"])
                        assertEquals("Salon test", saved["ville"])
                        assertEquals("Salon test", saved["contact"])
                        assertEquals("", saved["prix"])
                    }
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
            val evidence = File(context.filesDir, "beauty-ui-evidence")
            assertTrue(File(evidence, "beauty-specialty.png").length() > 10_000)
            assertTrue(File(evidence, "beauty-template-presentation.png").length() > 10_000)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
