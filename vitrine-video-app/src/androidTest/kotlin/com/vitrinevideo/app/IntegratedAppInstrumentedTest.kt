package com.vitrinevideo.app

import android.app.Activity
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Device-side smoke test for the actual V17 launcher and bundled assets. */
@RunWith(AndroidJUnit4::class)
class IntegratedAppInstrumentedTest {

    @Test
    fun deliveryActivityLoadsV17EntryAndOperationalAssets() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val intent = Intent(context, com.vitrinevideo.delivery.DeliveryMainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val activity = instrumentation.startActivitySync(intent) as Activity
        try {
            assertEquals(context.packageName, activity.packageName)
            val assets = context.assets
            assertTrue(assets.open("mockup/v17/etapes/index.html").use { it.readBytes().isNotEmpty() })
            for (name in listOf(
                "pack-contracts.json", "pack-contracts.js",
                "livraison-moteur-native.js", "livraison-moteur-adapter.js"
            )) {
                assertTrue(name, assets.open(name).use { it.readBytes().isNotEmpty() })
            }
            val packages = assets.list("packages").orEmpty().toSet()
            assertEquals(8, packages.size)
            assertFalse(packages.any { it.contains("BEAUTE", ignoreCase = true) })
            val mockupEntries = assets.list("mockup").orEmpty()
            assertFalse(mockupEntries.contains("vitrine-video-maquette.html"))
            assertFalse(mockupEntries.contains("android-bridge.js"))
            assertFalse(mockupEntries.contains("android-host.css"))
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
