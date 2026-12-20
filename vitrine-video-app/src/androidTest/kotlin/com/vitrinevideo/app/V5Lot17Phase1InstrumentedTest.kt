package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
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
 * Real Android/WebView evidence for the Lot 17 phase-1 route only.
 *
 * This test deliberately stops on the first Commerce model's directly associated
 * "Écoute bien" screen. It does not open questions, camera, scenes, montage,
 * result, Pass or payment. Screenshots are taken from UiAutomation, not from a
 * browser preview or from an HTML asset.
 */
@RunWith(AndroidJUnit4::class)
class V5Lot17Phase1InstrumentedTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun evaluate(webView: WebView, javascript: String): String {
        val result = AtomicReference<String>()
        val latch = CountDownLatch(1)
        instrumentation.runOnMainSync {
            webView.evaluateJavascript(javascript) { value ->
                result.set(value)
                latch.countDown()
            }
        }
        check(latch.await(15, TimeUnit.SECONDS)) { "Timed out evaluating phase-1 WebView JavaScript" }
        return result.get().orEmpty().trim('"')
    }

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

    private fun capture(root: File, name: String): File {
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
        val decoded = BitmapFactory.decodeFile(file.absolutePath)
            ?: error("Android screenshot is not a decodable PNG: $file")
        check(decoded.width > 0 && decoded.height > 0) {
            "Android screenshot has invalid dimensions: $file"
        }
        decoded.recycle()
        return file
    }

    private fun screenshotEntry(
        name: String,
        route: String,
        sourceHtml: String,
        sourceCss: String,
        sourceJs: String,
        file: File,
        webView: WebView,
        entries: JSONArray
    ) {
        // Let the real WebView settle layout and local-image decode before capture.
        Thread.sleep(350)
        val display = instrumentation.targetContext.resources.displayMetrics
        val image = capture(file.parentFile!!, name)
        val webViewPackage = WebView.getCurrentWebViewPackage()
        entries.put(JSONObject().apply {
            put("file", image.name)
            put("route", route)
            put("source_html", sourceHtml)
            put("source_css", sourceCss)
            put("source_js", sourceJs)
            put("sha256_required", "computed_by_workflow")
            put("display_width_px", display.widthPixels)
            put("display_height_px", display.heightPixels)
            put("density", display.density.toDouble())
            put("density_dpi", display.densityDpi)
            put("api", Build.VERSION.SDK_INT)
            put("webview_package", webViewPackage?.packageName ?: "unknown")
            put("webview_version", webViewPackage?.versionName ?: "unknown")
            put("webview_url", evaluate(webView, "location.href"))
        })
    }

    @Test
    fun capturesRealAndroidLot17Phase1CommercePathAndStopsBeforeScenes() {
        val context = instrumentation.targetContext
        val slot = "v17-phase1-" + System.currentTimeMillis().toString().takeLast(12)
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_TEST_STORAGE_SLOT, slot)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as Activity
        val webView = webView(activity)
        // Keep evidence in the candidate's cache. The candidate is debuggable and the
        // runner exports these files with `run-as`, avoiding scoped-storage/path
        // differences while never touching a user's external media or app data.
        val root = File(context.cacheDir, "v5-lot17-phase1/captures")
        root.deleteRecursively()
        check(root.mkdirs() || root.isDirectory) { "Could not create Android evidence directory: $root" }
        val entries = JSONArray()
        val commit = InstrumentationRegistry.getArguments().getString("v17_commit") ?: "unknown"
        try {
            waitFor(webView, "String(!!window.__vitrineOfficial)", "true", 40)
            waitFor(webView, "String(window.__vitrineNativeRestoreComplete===true)", "true", 40)
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-lang", 30)
            screenshotEntry(
                "01-langue.png", "s-lang",
                "mockup/v17/source/etapes/index.html", "mockup/v17/phase1/etapes.css", "mockup/v17/source/etapes/etapes.js",
                root, webView, entries
            )

            evaluate(webView, "document.querySelector('#lang-next').click(); 'next'")
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-intro")
            waitFor(webView, "String(document.querySelector(\"#s-intro img[src*='portrait.webp']\")?.complete === true && document.querySelector(\"#s-intro img[src*='portrait.webp']\")?.naturalWidth > 0)", "true")
            screenshotEntry(
                "02-accueil.png", "s-intro",
                "mockup/v17/source/etapes/index.html?ecran=accueil", "mockup/v17/phase1/etapes.css", "mockup/v17/source/etapes/etapes.js",
                root, webView, entries
            )

            evaluate(webView, "document.querySelector('#intro-next').click(); 'next'")
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-sector")
            waitFor(webView, "String(document.querySelector('#s-sector img')?.complete === true && document.querySelector('#s-sector img')?.naturalWidth > 0)", "true")
            screenshotEntry(
                "03-secteur.png", "s-sector",
                "mockup/v17/source/parcours/index.html?ecran=secteurs", "mockup/v17/phase1/parcours.css", "mockup/v17/source/parcours/parcours.js",
                root, webView, entries
            )

            evaluate(webView, "document.querySelector('#s-sector [data-sec=\\\"commerce\\\"] .choose').click(); 'commerce'")
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-presentation-commerce")
            waitFor(webView, "String(document.querySelector('#com-art')?.complete === true && document.querySelector('#com-art')?.naturalWidth > 0)", "true")
            screenshotEntry(
                "04-commerce-presentation.png", "s-presentation-commerce",
                "mockup/v17/source/presentations/index.html?ecran=commerce", "mockup/v17/phase1/presentation.css", "mockup/v17/source/presentations/presentation.js",
                root, webView, entries
            )

            evaluate(webView, "document.querySelector('#com-next').click(); 'next'")
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-formats-commerce")
            waitFor(webView, "String(document.querySelector('#s-formats-commerce img')?.complete === true && document.querySelector('#s-formats-commerce img')?.naturalWidth > 0)", "true")
            screenshotEntry(
                "05-modeles-commerce.png", "s-formats-commerce",
                "mockup/v17/source/formats/index.html?secteur=commerce", "mockup/v17/phase1/formats.css", "mockup/v17/source/formats/formats.js",
                root, webView, entries
            )

            evaluate(webView, "document.querySelector('#s-formats-commerce [data-format=\\\"t1\\\"]').click(); 't1'")
            waitFor(webView, "document.querySelector('.screen.is-active')?.id || ''", "s-montre")
            waitFor(webView, "String(document.querySelector('#hero-image')?.complete === true && document.querySelector('#hero-image')?.naturalWidth > 0)", "true")
            screenshotEntry(
                "06-ecoute-t1.png", "s-montre",
                "mockup/v17/source/index.html?format=t1&lang=fr", "mockup/v17/phase1/style.css", "mockup/v17/source/preview.js",
                root, webView, entries
            )

            assertEquals("t1", evaluate(webView, "window.__vitrineOfficial.state.format"))
            assertEquals("s-montre", evaluate(webView, "document.querySelector('.screen.is-active').id"))
            assertEquals("false", evaluate(webView, "String(document.querySelector('#s-capture')?.classList.contains('is-active'))"))
            assertEquals("false", evaluate(webView, "String(document.querySelector('#s-result')?.classList.contains('is-active'))"))
            assertEquals("false", evaluate(webView, "String(document.querySelector('#s-abonnement')?.classList.contains('is-active'))"))

            val index = File(root, "index.json")
            index.writeText(JSONObject().apply {
                put("artifact_kind", "android_runtime_screenshots")
                put("mission", "V5 Lot 17 phase 1")
                put("status", "STOPPED_BEFORE_SCENES")
                put("commit", commit)
                put("variant", context.packageName)
                put("package", context.packageName)
                put("api", Build.VERSION.SDK_INT)
                put("density", context.resources.displayMetrics.density.toDouble())
                put("webview_package", WebView.getCurrentWebViewPackage()?.packageName ?: "unknown")
                put("webview_version", WebView.getCurrentWebViewPackage()?.versionName ?: "unknown")
                put("source_archive_sha256", "8b4477719c5c9b7d9a726735b9406fd6ff5ff30907b6c8fdd5368c1261f16848")
                put("screens", entries)
            }.toString(2))
            assertTrue(index.isFile && index.length() > 0L)
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
