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
        "etapes/etapes.css" to "f4816175dab6cfd63a7c9e58c7bcb9bf4a461cf03b6bb3cd3e0905d67959616a",
        "etapes/etapes.js" to "ea25369815307d4fb0de05f72ddcca15af683f0d227e4850ecaa58baed6174d3",
        "parcours/index.html" to "94bf704424360a85a9dfc4dae70662dc58ea4c232affe9f11ad574a455df7943",
        "parcours/parcours.css" to "0027a8c7cd7de9f60bc141764adbbd6cca7fc5f8203b28933f27cc360032ea74",
        "parcours/parcours.js" to "6cff6b580071354fa3e42b676efeb65075e209109300d81e9201f196ec8181ca",
        "presentations/index.html" to "804cc539ad70857a459ad1351f76557b1809fe079846528256f4b3118d226cf6",
        "presentations/presentation.css" to "364c8a10136ae3c95af0eef549af8c99958de8db99960c210a9f3235aad5ce8a",
        "presentations/presentation.js" to "fb9fa5c1c881ab2df5af31868b5aed76cd198f28edeb62c8d3a0a77ae61ffb9b",
        "formats/index.html" to "27809a8a8dba41b90163169f90db0c35653492f4ad63274a39167d7de36357f3",
        "formats/formats.css" to "d471fbfb862f00ad47a2b5b0588ce77dda9dc8dc299d495ed6cb2a2abaebf00e",
        "formats/formats.js" to "291fa977121fd90e971191afc26ad64a557bee2c2b4504c3133f32a501c7e936",
        "index.html" to "7cfa82c52a42786c570f1323760c8c1f5c0943d8d94a77dcffa5e306e868c512",
        "style.css" to "e909b47bcd5a1dfda444f823225d17782bb66bf04e7bf8b5bf446e502a804f0e",
        "preview.js" to "cca64ff11d9069b4b7888ad4e7026fdb988d6f6d7c5717db0a149ad1e1de5e0d"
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

    private fun waitFor(webView: WebView, expression: String, expected: String, timeoutSeconds: Long = 30) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
        var actual = ""
        while (System.nanoTime() < deadline) {
            actual = evaluate(webView, expression)
            if (actual == expected) return
            Thread.sleep(120)
        }
        error("Timed out waiting for $expression == $expected; got $actual")
    }

    private fun webView(activity: Activity): WebView = MainActivity::class.java
        .getDeclaredField("webView")
        .apply { isAccessible = true }
        .get(activity) as WebView

    /** Injects a real touchscreen down/up pair at the visible WebView element center. */
    private fun tap(webView: WebView, selector: String) {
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
        val webView = webView(activity)
        val root = File(context.cacheDir, "v5-lot17-phase1/captures")
        root.deleteRecursively()
        check(root.mkdirs() || root.isDirectory) { "Could not create Android evidence directory: $root" }
        val entries = JSONArray()
        val commit = InstrumentationRegistry.getArguments().getString("v17_commit") ?: "unknown"
        checkpoint(root, "test:start")
        try {
            waitFor(webView, "String(window.__vitrineV17BridgeInstalled===true)", "true", 45)
            checkpoint(root, "ready:bridge")
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true", 45)
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/etapes/index.html') && new URLSearchParams(location.search).get('ecran')==='langue')", "true", 30)
            screenshotEntry(
                "01-langue.png", "s-lang",
                "etapes/index.html", "etapes/etapes.css", "etapes/etapes.js", root, webView, entries
            )
            checkpoint(root, "screen:01:done")

            checkpoint(root, "tap:lang-next:start")
            tap(webView, "[data-action='next']")
            checkpoint(root, "tap:lang-next:done")
            waitFor(webView, "String(new URLSearchParams(location.search).get('ecran')==='accueil')", "true")
            checkpoint(root, "route:accueil")
            waitFor(webView, "String(document.querySelector('.intro-portrait img')?.complete===true && document.querySelector('.intro-portrait img')?.naturalWidth>0)", "true")
            tap(webView, "#listen")
            waitFor(webView, "String(document.querySelector('#audio') && !document.querySelector('#audio').paused)", "true", 20)
            evaluate(webView, "document.querySelector('#audio').pause(); 'paused'")
            screenshotEntry(
                "02-accueil.png", "s-intro",
                "etapes/index.html?ecran=accueil&lang=fr", "etapes/etapes.css", "etapes/etapes.js", root, webView, entries
            )
            checkpoint(root, "screen:02:done")

            tap(webView, "[data-action='next']")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/parcours/index.html') && new URLSearchParams(location.search).get('ecran')==='secteurs')", "true")
            waitFor(webView, "String(document.querySelector('.card img')?.complete===true && document.querySelector('.card img')?.naturalWidth>0)", "true")
            screenshotEntry(
                "03-secteur.png", "s-sector",
                "parcours/index.html?ecran=secteurs&lang=fr", "parcours/parcours.css", "parcours/parcours.js", root, webView, entries
            )
            checkpoint(root, "screen:03:done")

            tap(webView, ".card:first-child .choose")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/presentations/index.html') && new URLSearchParams(location.search).get('ecran')==='commerce')", "true")
            waitFor(webView, "String(document.querySelector('#illustration')?.complete===true && document.querySelector('#illustration')?.naturalWidth>0)", "true")
            tap(webView, "#presentation-listen")
            waitFor(webView, "String(document.querySelector('#presentation-track') && !document.querySelector('#presentation-track').paused)", "true", 20)
            evaluate(webView, "document.querySelector('#presentation-track').pause(); 'paused'")
            screenshotEntry(
                "04-commerce-presentation.png", "s-presentation-commerce",
                "presentations/index.html?ecran=commerce&lang=fr", "presentations/presentation.css", "presentations/presentation.js", root, webView, entries
            )
            checkpoint(root, "screen:04:done")

            tap(webView, "#presentation-next")
            waitFor(webView, "String(location.pathname.endsWith('/mockup/v17/formats/index.html') && new URLSearchParams(location.search).get('secteur')==='commerce')", "true")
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
            checkpoint(root, "route:montre")
            waitFor(webView, "String(document.querySelector('#hero-image')?.complete===true && document.querySelector('#hero-image')?.naturalWidth>0)", "true")
            tap(webView, "#listen")
            waitFor(webView, "String(document.querySelector('#track') && !document.querySelector('#track').paused)", "true", 20)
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
                put("source_archive_sha256", "8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848")
                put("source_codes_archive_sha256", "92ab8440114298dd3c0344d602d51767")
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
