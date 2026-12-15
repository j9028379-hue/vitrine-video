package com.vitrinevideo.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class V10AndroidBindingContractTest {
    private fun repositoryFile(path: String): File {
        val candidates = listOf(File(path), File("vitrine-video-app/$path"))
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate $path from ${File(".").absolutePath}")
    }

    @Test
    fun everySceneStartRoutesDirectlyToCameraXInsteadOfTheMockRecordingTimer() {
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()
        val captureGuard = bridge.substringAfter("if (captureRoot) captureRoot.addEventListener(\"click\"")
            .substringBefore("  }, true);")

        assertTrue(captureGuard.contains("if (btn.id === \"flow-start\")"))
        assertFalse(captureGuard.contains("btn.id === \"flow-start\" &&"))
        assertTrue(captureGuard.contains("event.preventDefault(); event.stopImmediatePropagation();"))
        assertTrue(captureGuard.contains("bridge.openSceneCamera(flow.scene)"))
        assertFalse(captureGuard.contains("flow.stage = \"record\""))
        assertTrue(captureGuard.contains("No recording was started"))
    }

    @Test
    fun sceneOneRecapVoiceIsAvailableInBothLanguagesOnNativeReview() {
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val assets = repositoryFile("src/main/assets").absoluteFile
        val french = File(assets, "mockup/v10/assets/audio/vo-recap-scene1.mp3")
        val english = File(assets, "mockup/v10/assets/audio/en/vo-recap-scene1.mp3")
        val nativeFrench = File(assets, "mockup/assets/audio/vo-recap-scene1.mp3")
        val nativeEnglish = File(assets, "mockup/assets/audio/en/vo-recap-scene1.mp3")

        assertTrue(french.isFile && french.length() > 0L)
        assertTrue(english.isFile && english.length() > 0L)
        assertTrue(nativeFrench.isFile && nativeFrench.length() == french.length())
        assertTrue(nativeEnglish.isFile && nativeEnglish.length() == english.length())
        assertTrue(activity.contains("private fun playSceneOneRecap()"))
        assertTrue(activity.contains("guideAudioPlayer.prepare(assetPath)"))
        assertTrue(activity.contains("revRecapBtn.visibility = if (sceneIndex == 0) View.VISIBLE else View.GONE"))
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
