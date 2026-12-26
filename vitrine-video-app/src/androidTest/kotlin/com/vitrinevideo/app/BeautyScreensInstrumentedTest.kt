package com.vitrinevideo.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device-side asset proof for the navigable Beauty screens. Operational
 * capture/render refusal is exercised by the V17 JSDOM contract; this test does
 * not claim a Beauty camera or renderer run.
 */
@RunWith(AndroidJUnit4::class)
class BeautyScreensInstrumentedTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun beautyScreensRemainVisibleWithoutAnOperationalPackage() {
        val parcours = context.assets.open("mockup/v17/parcours/parcours.js")
            .bufferedReader().use { it.readText() }
        val adapter = context.assets.open("livraison-moteur-adapter.js")
            .bufferedReader().use { it.readText() }
        assertTrue(parcours.contains("id:'beaute'"))
        assertTrue(parcours.contains("formats-beaute"))
        assertTrue(adapter.contains("function beautyUnavailable()"))
        assertTrue(adapter.contains("sector === 'beaute'"))
        assertTrue(adapter.contains("String(format || '').startsWith('b')"))
        assertFalse(context.assets.list("packages").orEmpty().any { it.contains("BEAUTE", true) })
    }
}
