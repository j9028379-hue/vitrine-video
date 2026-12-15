package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class V10AndroidBindingContractTest {
    private fun repositoryFile(path: String): File {
        val candidates = listOf(File(path), File("vitrine-video-app/$path"))
        return candidates.firstOrNull { it.isFile }
            ?: error("Could not locate $path from ${File(".").absolutePath}")
    }

    @Test
    fun subsequentSceneStartCannotEnterTheMockRecordingTimer() {
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()
        val captureGuard = bridge.substringAfter("if (captureRoot) captureRoot.addEventListener(\"click\"")
            .substringBefore("  }, true);")

        assertTrue(captureGuard.contains("btn.id === \"flow-start\" && state.preRollSeen"))
        assertTrue(captureGuard.contains("event.preventDefault(); event.stopImmediatePropagation();"))
        assertTrue(captureGuard.contains("bridge.openSceneCamera(flow.scene)"))
        assertTrue(bridge.contains("state.preRollSeen = true;"))
        assertFalse(captureGuard.contains("flow.stage = \"record\""))
        assertTrue(captureGuard.contains("No recording was started"))
    }

    @Test
    fun responsiveCanvasUsesSafeInsetsWithoutBrowserOverviewScaling() {
        val html = repositoryFile("src/main/assets/mockup/v10/index.html").readText()
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()

        assertTrue(html.contains("window.__vitrineFitDevice = fitDevice"))
        assertTrue(html.contains("window.innerWidth - insets.left - insets.right"))
        assertTrue(html.contains("window.innerHeight - insets.top - insets.bottom"))
        assertTrue(bridge.contains("applySystemInsets: function (top, right, bottom, left, keyboard)"))
        assertTrue(activity.contains("loadWithOverviewMode = false"))
    }
}
