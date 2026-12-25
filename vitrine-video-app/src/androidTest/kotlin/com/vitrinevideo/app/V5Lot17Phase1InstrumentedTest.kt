package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.webkit.WebView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Real Android/WebView evidence for the six Lot 17 source screens.
 *
 * Each page is the original top-level HTML document. The test stops on the
 * original Commerce model's "Écoute bien" page; it does not open questions,
 * camera, scenes, montage, result, Pass, payment, or compilation.
 */
@RunWith(AndroidJUnit4::class)
class V5Lot17Phase1InstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private val sourceHashes = mapOf(
        "etapes/index.html" to "8be5a6cf6067ceed953f7e318bed0ffc0da1be85d99aac4d65eefbbbd393e286",
        "etapes/etapes.css" to "b68dc41a3b31dae62c79105f4fd377d9630fb22b28103e928cc28d5c5a05da8a",
        "etapes/etapes.js" to "ea25369815307d4fb0de05f72ddcca15af683f0d227e4850ecaa58baed6174d3",
        "parcours/index.html" to "92739aeeeeaf39e5bb9eaa82c39b96afc143f0506240c599d8987964f5cc7747",
        "parcours/parcours.css" to "a594b1475f4a846201ca314ce9cdc8da5bd4b613c00a8ae723af3f02791d36f6",
        "parcours/parcours.js" to "149a1d8d1789e7ff27c857535aeef501537749c26dea6c02b5f2cda9bdab97f0",
        "presentations/index.html" to "bbc94112c83df59d6bf3fff3d9c6249725fce622dba3078dba8d80bf5145a7cd",
        "presentations/presentation.css" to "fc0625b3253b742cb473ee466610f635840f226978e68aed40de72f108a60826",
        "presentations/presentation.js" to "492919e7721e3034ad638d4141216ed0dc965aa134f3ae6b3da195d6cc28bce2",
        "formats/index.html" to "a49758e295d9114428f43fd11653aef05c3b317681396d3f4ef33511b5161374",
        "formats/formats.css" to "d32a6f7e4b3bdb6e839d36f5f92158a5e571a4def330f95f2052928186e22b63",
        "formats/formats.js" to "5970ad9888fba4e5052b8cf7e9e9983f2b7f966a9f032825aa1b05c78e65ed9a",
        "index.html" to "c1d8388361ec8de504fb2328ba24c0baab5f60a5fefda2cf3adad3f7d532511b",
        "style.css" to "aa2b687ac3c7779c7a0cb6a5bda693149d3e3fae48995f8ead078d3d0525955a",
        "preview.js" to "c52cf2ff373f15083becbdc395b77d65c92230a671a444ccad85b0a1e7afaf7c"
    )

    private fun evaluateRaw(webView: WebView, javascript: String): String {
        val result = AtomicReference<String>()
        val latch = CountDownLatch(1)
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(javascript) { value ->
                result.set(value)
                latch.countDown()
            }
        }
        check(latch.await(15, TimeUnit.SECONDS)) { "Timed out evaluating Lot 17 WebView JavaScript" }
        return result.get().orEmpty()
    }

    private fun evaluate(webView: WebView, javascript: String): String =
        evaluateRaw(webView, javascript).trim('"')

    private fun waitFor(webView: WebView, expression: String, expected: String, timeoutSeconds: Long = 60) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
        var actual = ""
        while (System.nanoTime() < deadline) {
            actual = evaluate(webView, expression)
            if (actual == expected) return
            Thread.sleep(120)
        }
        error("Timed out waiting for $expression == $expected; got $actual")
    }

    /**
     * HTML audio can receive the click before WebView has finished reading the
     * bundled MP3 metadata. Wait for metadata, then retry play while retaining
     * the original page's click handler as the first and authoritative action.
     * The current-time fallback also records a clip that reached its end between
     * two polling ticks as real playback rather than a false timeout.
     */
    private fun playHtmlAudio(webView: WebView, buttonSelector: String, audioSelector: String) {
        val selector = JSONObject.quote(audioSelector)
        waitFor(
            webView,
            "String(document.querySelector($selector)?.readyState >= 1)",
            "true",
            45
        )
        tap(webView, buttonSelector)
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(45)
        var attempts = 0
        var playing = "false"
        while (System.nanoTime() < deadline) {
            playing = evaluate(
                webView,
                "String((() => { const audio=document.querySelector($selector); return !!audio && (!audio.paused || audio.currentTime > 0); })())"
            )
            if (playing == "true") return
            if (attempts % 8 == 0) {
                evaluate(
                    webView,
                    "(() => { const audio=document.querySelector($selector); if (audio) audio.play().catch(() => {}); return 'retry'; })()"
                )
            }
            attempts += 1
            Thread.sleep(120)
        }
        val details = runCatching {
            evaluate(
                webView,
                "JSON.stringify((() => { const audio=document.querySelector($selector); return audio ? {paused:audio.paused,ended:audio.ended,readyState:audio.readyState,networkState:audio.networkState,currentTime:audio.currentTime,error:audio.error?.code||0,src:audio.currentSrc} : null; })())"
            )
        }.getOrDefault("<audio-unavailable>")
        error("Timed out waiting for HTML audio playback on $audioSelector; playing=$playing details=$details")
    }

    private fun webView(activity: Activity): WebView = MainActivity::class.java
        .getDeclaredField("webView")
        .apply { isAccessible = true }
        .get(activity) as WebView

    /** Injects a real touchscreen down/up pair at the visible WebView element center. */
    private fun tap(webView: WebView, selector: String) {
        evaluate(webView, "(() => { const el=document.querySelector(${JSONObject.quote(selector)}); if(!el) return ''; el.scrollIntoView({block:'center'}); return 'scrolled'; })()")
        Thread.sleep(350L)
        val rect = evaluate(webView, """(() => { const el=document.querySelector(${JSONObject.quote(selector)}); if(!el) return ''; const r=el.getBoundingClientRect(); return [r.left,r.top,r.width,r.height].join(','); })()""")
            .split(',')
            .mapNotNull { it.toFloatOrNull() }
        check(rect.size == 4) { "Cannot find visible WebView target $selector" }
        val location = IntArray(2)
        var scale = 1f
        instrumentation.runOnMainSync {
            webView.getLocationOnScreen(location)
            scale = webView.scale.takeIf { it > 0f } ?: 1f
        }
        val x = location[0] + (rect[0] + rect[2] / 2f) * scale
        val y = location[1] + (rect[1] + rect[3] / 2f) * scale
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0).apply {
            source = InputDevice.SOURCE_TOUCHSCREEN
        }
        val up = MotionEvent.obtain(downTime, downTime + 70L, MotionEvent.ACTION_UP, x, y, 0).apply {
            source = InputDevice.SOURCE_TOUCHSCREEN
        }
        try {
            check(instrumentation.uiAutomation.injectInputEvent(down, true)) { "Android rejected touch down for $selector" }
            SystemClock.sleep(70L)
            check(instrumentation.uiAutomation.injectInputEvent(up, true)) { "Android rejected touch up for $selector" }
        } finally {
            down.recycle()
            up.recycle()
        }
    }

    private fun checkpoint(root: File, label: String) {
        File(root, "progress.log").appendText("${System.currentTimeMillis()} $label\n")
    }

    private fun capture(root: File, name: String): File {
        checkpoint(root, "capture:start:$name")
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
            ?: error("UiAutomation did not return an Android display screenshot for $name")
        val file = File(root, name)
        file.parentFile?.mkdirs()
        file.outputStream().use { output ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                "Could not encode Android screenshot $name as PNG"
            }
        }
        bitmap.recycle()
        check(file.isFile && file.length() > 0L) { "Android screenshot is empty: $file" }
        checkpoint(root, "capture:written:$name:${file.length()}")
        val decoded = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Android screenshot is not a decodable PNG: $file")
        check(decoded.width > 0 && decoded.height > 0) { "Android screenshot has invalid dimensions: $file" }
        decoded.recycle()
        return file
    }

    private fun resourcePaths(webView: WebView): List<String> = evaluate(webView,
        "Array.from(performance.getEntriesByType('resource')).map(entry => new URL(entry.name).pathname).filter(path => path.startsWith('/mockup/v17/')).join('|')"
    ).split('|').filter(String::isNotBlank).distinct()

    private fun assertNoHorizontalOverflow(webView: WebView, label: String) {
        val values = evaluate(webView,
            "[document.documentElement.clientWidth,document.documentElement.scrollWidth,document.documentElement.clientHeight,document.documentElement.scrollHeight].join(',')"
        ).split(',').map { it.toFloatOrNull() ?: 0f }
        assertEquals("$label must report a non-zero viewport", true, values.size == 4 && values[0] > 0 && values[2] > 0)
        assertTrue("$label has horizontal clipping/overflow: $values", values[1] <= values[0] + 1.5f)
    }

    private fun screenshotEntry(
        name: String,
        screen: String,
        sourceHtml: String,
        sourceCss: String,
        sourceJs: String,
        file: File,
        webView: WebView,
        entries: JSONArray
    ) {
        Thread.sleep(450L)
        assertNoHorizontalOverflow(webView, screen)
        val image = capture(file, name)
        val resources = resourcePaths(webView)
        val display = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val webViewPackage = WebView.getCurrentWebViewPackage()
        entries.put(JSONObject().apply {
            put("file", image.name)
            put("screen", screen)
            put("route", evaluate(webView, "location.pathname + location.search"))
            put("source_html", "mockup/v17/$sourceHtml")
            put("source_css", "mockup/v17/$sourceCss")
            put("source_js", "mockup/v17/$sourceJs")
            put("resource_paths", JSONArray(resources))
            put("display_width_px", display.widthPixels)
            put("display_height_px", display.heightPixels)
            put("density", display.density.toDouble())
            put("density_dpi", display.densityDpi)
            put("api", Build.VERSION.SDK_INT)
            put("webview_package", webViewPackage?.packageName ?: "unknown")
            put("webview_version", webViewPackage?.versionName ?: "unknown")
        })
    }

    @Test
    fun capturesRealAndroidLot17OriginalCommercePathAndStopsBeforeScenes() {
        val context = instrumentation.targetContext
        val slot = "v17-original-" + System.currentTimeMillis().toString().takeLast(12)
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_TEST_STORAGE_SLOT, slot)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        var webView = webView(activity)
        fun refreshWebView() { webView = webView(activity) }
        val root = File(context.cacheDir, "v5-lot17-phase1/captures")
        root.deleteRecursively()
        check(root.mkdirs() || root.isDirectory) { "Could not create Android evidence directory: $root" }
        val entries = JSONArray()
        val commit = InstrumentationRegistry.getArguments().getString("v17_commit") ?: "unknown"
        checkpoint(root, "test:start")
        try {
            waitFor(webView, "String(window.__vitrineOfficialLot17BridgeInstalled===true)", "true", 45)
            checkpoint(root, "ready:bridge")
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true", 45)
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/etapes/index.html') && new URLSearchParams(location.search).get('ecran')==='langue')", "true", 60)
            refreshWebView()
            screenshotEntry(
                "01-langue.png", "s-lang",
                "etapes/index.html", "etapes/etapes.css", "etapes/etapes.js", root, webView, entries
            )
            checkpoint(root, "screen:01:done")

            checkpoint(root, "tap:lang-next:start")
            tap(webView, "[data-action='next']")
            checkpoint(root, "tap:lang-next:done")
            waitFor(webView, "String(new URLSearchParams(location.search).get('ecran')==='accueil')", "true")
            refreshWebView()
            checkpoint(root, "route:accueil")
            waitFor(webView, "String(!!document.querySelector('.welcome-art .welcome-base'))", "true")
            playHtmlAudio(webView, "#listen", "#audio")
            evaluate(webView, "document.querySelector('#audio').pause(); 'paused'")
            screenshotEntry(
                "02-accueil.png", "s-intro",
                "etapes/index.html?ecran=accueil&lang=fr", "etapes/etapes.css", "etapes/etapes.js", root, webView, entries
            )
            checkpoint(root, "screen:02:done")

            tap(webView, "[data-action='next']")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/parcours/index.html') && new URLSearchParams(location.search).get('ecran')==='secteurs')", "true")
            refreshWebView()
            waitFor(webView, "String(document.querySelector('.card img')?.complete===true && document.querySelector('.card img')?.naturalWidth>0)", "true")
            screenshotEntry(
                "03-secteur.png", "s-sector",
                "parcours/index.html?ecran=secteurs&lang=fr", "parcours/parcours.css", "parcours/parcours.js", root, webView, entries
            )
            checkpoint(root, "screen:03:done")

            tap(webView, ".card:first-child .choose")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/presentations/index.html') && new URLSearchParams(location.search).get('ecran')==='commerce')", "true")
            refreshWebView()
            waitFor(webView, "String((document.querySelector('#presentation-heading')?.textContent||'').trim().length>0)", "true")
            playHtmlAudio(webView, "#presentation-listen", "#presentation-track")
            evaluate(webView, "document.querySelector('#presentation-track').pause(); 'paused'")
            screenshotEntry(
                "04-commerce-presentation.png", "s-presentation-commerce",
                "presentations/index.html?ecran=commerce&lang=fr", "presentations/presentation.css", "presentations/presentation.js", root, webView, entries
            )
            checkpoint(root, "screen:04:done")

            tap(webView, "#presentation-next")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/formats/index.html') && new URLSearchParams(location.search).get('secteur')==='commerce')", "true")
            refreshWebView()
            waitFor(webView, "String(document.querySelector('.vv-card img')?.complete===true && document.querySelector('.vv-card img')?.naturalWidth>0)", "true")
            screenshotEntry(
                "05-modeles-commerce.png", "s-formats-commerce",
                "formats/index.html?secteur=commerce&lang=fr", "formats/formats.css", "formats/formats.js", root, webView, entries
            )
            checkpoint(root, "screen:05:done")

            checkpoint(root, "tap:format:start")
            tap(webView, ".vv-card:first-child .vv-choose")
            checkpoint(root, "tap:format:done")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/index.html') && new URLSearchParams(location.search).get('format')==='t1')", "true")
            refreshWebView()
            checkpoint(root, "route:montre")
            waitFor(webView, "String((document.querySelector('#hero-title')?.textContent||'').trim().length>0)", "true")
            playHtmlAudio(webView, "#listen", "#track")
            evaluate(webView, "document.querySelector('#track').pause(); 'paused'")
            screenshotEntry(
                "06-ecoute-t1.png", "s-montre",
                "index.html?format=t1&lang=fr", "style.css", "preview.js", root, webView, entries
            )
            checkpoint(root, "screen:06:done")

            assertEquals("/mockup/v17/index.html", evaluate(webView, "location.pathname"))
            assertEquals("t1", evaluate(webView, "new URLSearchParams(location.search).get('format')"))
            assertEquals("false", evaluate(webView, "String(!!document.querySelector('#questions, #s-capture, #s-result, #s-abonnement'))"))
            val finalResources = resourcePaths(webView)
            assertTrue("The original preview.js was not loaded", finalResources.any { it.endsWith("/mockup/v17/preview.js") })
            assertTrue("The original root voice was not requested", finalResources.any { it.endsWith("/mockup/v17/assets/audio/fr/vo-montre-t1.mp3") })

            val index = File(root, "index.json")
            index.writeText(JSONObject().apply {
                put("artifact_kind", "android_runtime_screenshots")
                put("mission", "Lot 17 original source execution")
                put("status", "STOPPED_BEFORE_SCENES")
                put("commit", commit)
                put("variant", context.packageName)
                put("package", context.packageName)
                put("api", Build.VERSION.SDK_INT)
                put("density", context.resources.displayMetrics.density.toDouble())
                put("density_dpi", context.resources.displayMetrics.densityDpi)
                put("webview_package", WebView.getCurrentWebViewPackage()?.packageName ?: "unknown")
                put("webview_version", WebView.getCurrentWebViewPackage()?.versionName ?: "unknown")
                put("source_archive_sha256", "d518d9775a4c76e8c7aeba270af9c7a930594e13038303cacf75d09758663eb8")
                put("source_archive_bytes", 103490431)
                put("source_hashes", JSONObject(sourceHashes))
                put("screens", entries)
            }.toString(2))
            assertTrue(index.isFile && index.length() > 0L)
        } catch (failure: Throwable) {
            val currentUrl = runCatching { evaluate(webView, "location.href") }.getOrDefault("<url-unavailable>")
            val mediaDebug = runCatching {
                evaluate(webView, """JSON.stringify(Array.from(document.querySelectorAll('audio')).map(audio => ({src:audio.src,paused:audio.paused,readyState:audio.readyState,networkState:audio.networkState,currentTime:audio.currentTime,error:audio.error?.code||0})))""")
            }.getOrDefault("<media-unavailable>")
            File(root, "failure.txt").writeText("${failure.stackTraceToString()}\ncurrent_url=$currentUrl\nmedia_detail=$mediaDebug\n")
            throw failure
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
