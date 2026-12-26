package com.vitrinevideo.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Device-side proof that the APK carries the eight operational packages. */
@RunWith(AndroidJUnit4::class)
class ShippedTemplatesInstrumentedTest {

    private val context: android.content.Context = ApplicationProvider.getApplicationContext()

    private fun load(asset: String) = TemplatePackageLoader.importZip(
        File(context.cacheDir, "v17_${asset}_${System.nanoTime()}.zip").also { target ->
            context.assets.open("packages/$asset").use { input ->
                target.outputStream().use { input.copyTo(it) }
            }
        },
        File(context.cacheDir, "v17_pkg_${asset.removeSuffix(".zip")}_${System.nanoTime()}"),
        File(context.cacheDir, "v17_music_${asset.removeSuffix(".zip")}_${System.nanoTime()}")
    )

    @Test
    fun everyOperationalTemplateLoadsInTheUniversalEngine() {
        val expectations = mapOf(
            "COMMERCE-T1-2.0.0.zip" to "COMMERCE-T1",
            "COMMERCE-T2-1.0.0.zip" to "COMMERCE-T2",
            "COMMERCE-T3-1.0.0.zip" to "COMMERCE-T3",
            "COMMERCE-T4-1.0.0.zip" to "COMMERCE-T4",
            "RESTAURATION-T1-1.0.0.zip" to "RESTAURATION-T1",
            "RESTAURATION-T2-1.0.0.zip" to "RESTAURATION-T2",
            "RESTAURATION-T3-1.0.0.zip" to "RESTAURATION-T3",
            "RESTAURATION-T5-1.0.0.zip" to "RESTAURATION-T5"
        )
        assertEquals(expectations.keys, context.assets.list("packages").orEmpty().toSet())
        for ((asset, templateId) in expectations) {
            val pkg = load(asset)
            assertEquals(templateId, pkg.templateId)
            assertEquals(4, pkg.captureGuides.size)
            assertTrue("$templateId must declare a render plan", pkg.renderPlan.totalFrames > 0)
            assertTrue(TemplateCatalogue.isSupported(templateId))
        }
    }

    @Test
    fun v17GuideAndBeautyGuardAreTheDeliveredSurfaces() {
        val guide = context.assets.open("mockup/v17/scenes/guide.html")
            .bufferedReader().use { it.readText() }
        assertTrue(guide.contains("id=\"guide-back\""))
        assertTrue(guide.contains("guide-audio-toggle"))
        val adapter = context.assets.open("livraison-moteur-adapter.js")
            .bufferedReader().use { it.readText() }
        assertTrue(adapter.contains("RESTAURATION-T5"))
        assertTrue(adapter.contains("sector === 'beaute'"))
        assertFalse(context.assets.list("packages").orEmpty().any { it.contains("BEAUTE", true) })
    }
}
