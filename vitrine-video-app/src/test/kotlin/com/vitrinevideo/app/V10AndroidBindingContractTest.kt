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
    fun productionSceneStartCallsCameraXInlineAndDoesNotInterceptMockHandlers() {
        val html = repositoryFile("src/main/assets/mockup/v10/index.html").readText()
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()
        val startHandler = html.substringAfter("const start=$(\"#flow-start\");")
            .substringBefore("const stop=$(\"#flow-stop\");")

        assertTrue(html.contains("function startNativeSceneCamera()"))
        assertTrue(html.contains("nativeBridge.openSceneCamera(flow.scene)"))
        assertTrue(startHandler.contains("startNativeSceneCamera();"))
        assertTrue(html.substringAfter("$(\"#film-intro-start\").addEventListener")
            .substringBefore("$(\"#film-intro-back\")").contains("startNativeSceneCamera()"))
        assertTrue(html.contains("showCaptureUnavailable();"))
        assertFalse(html.contains("flow.timer=setInterval"))
        assertFalse(html.contains("flow.stage=\"record\""))
        assertTrue(bridge.contains("showCaptureUnavailable: function ()"))
        assertTrue(bridge.contains("onTemplateSelectionCommitted: function ()"))
        assertFalse(bridge.contains("target.id === \"film-intro-start\""))
        assertTrue(bridge.contains("bridge.launchMontage()"))
        assertFalse(startHandler.contains("event.stopImmediatePropagation"))
    }

    @Test
    fun coldStartKeepsRestoredUiCheckpointAndUsesRegisteredBeautyCompletionCallback() {
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()
        assertTrue(activity.contains("sessionManager.initialize()"))
        assertTrue(activity.contains("private var webScreenPersistenceEnabled: Boolean = false"))
        assertTrue(activity.contains("v10UiCheckpointStore.recordState(sessionManager.creationId, stateJson)"))
        assertTrue(activity.contains("webScreenPersistenceEnabled = true"))
        assertTrue(activity.contains("sessionInitializationFailure == null && !restoredSession"))
        assertTrue(activity.contains("private fun showWebRestoreFailure(failure: Throwable)"))
        // §28 uses dispatchWebCallback with three acknowledgement attempts.
        val beautyCallback = activity.substringAfter(
            "} else if (com.vitrinevideo.app.flow.TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)) {", ""
        ).substringBefore("} else {", "")
        assertTrue(beautyCallback.contains("dispatchWebCallback("))
        assertTrue(beautyCallback.contains("cb.setBeautyCaptureComplete()"))
        assertTrue(beautyCallback.contains("3"))
        assertFalse(activity.contains("window.__vitrineFlow"))
        assertTrue(bridge.contains("setBeautyCaptureComplete: function ()"))
        assertTrue(bridge.contains("state.answers = {}"))
    }

    @Test
    fun sceneOneRecapVoiceIsAvailableInBothLanguagesOnNativeReview() {
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val assets = repositoryFile("src/main/assets").absoluteFile
        val french = File(assets, "mockup/v17/previsualisation/audio/vo-recap-scene1.mp3")
        val english = File(assets, "mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3")
        val nativeFrench = File(assets, "mockup/v17/previsualisation/audio/vo-recap-scene1.mp3")
        val nativeEnglish = File(assets, "mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3")

        assertTrue(french.isFile && french.length() > 0L)
        assertTrue(english.isFile && english.length() > 0L)
        assertTrue(nativeFrench.isFile && nativeFrench.length() == french.length())
        assertTrue(nativeEnglish.isFile && nativeEnglish.length() == english.length())
        assertTrue(activity.contains("private fun playSceneOneRecap()"))
        assertTrue(activity.contains("guideAudioPlayer.prepare(assetPath)"))
        assertTrue(activity.contains("revRecapBtn.visibility = if (sceneIndex == 0) View.VISIBLE else View.GONE"))
    }

    @Test
    fun nativeReviewUsesLot16CompositionWithoutReplacingRealTakeOrRenderFlow() {
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val recapBeforePlayer = activity.indexOf("body.addView(\n            revRecapBtn")
        val playerAfterRecap = activity.indexOf("body.addView(playerFrame, playerLp)")

        assertTrue(activity.contains("R.drawable.ic_review_clapper"))
        assertTrue(activity.contains("R.drawable.ic_review_video"))
        assertTrue(activity.contains("R.drawable.ic_review_refresh"))
        assertTrue(activity.contains("ÉCOUTE L’AUDIO"))
        assertTrue(activity.contains("LISTEN TO THE AUDIO"))
        assertTrue(activity.contains("previsualisation/audio/vo-recap-scene1.mp3"))
        assertTrue(activity.contains("previsualisation/audio/en/vo-recap-scene1.mp3"))
        assertTrue(activity.contains("\"previsualisation/audio/vo-recap-scene1.mp3\""))
        assertTrue(activity.contains("\"previsualisation/audio/en/vo-recap-scene1.mp3\""))
        assertTrue(activity.contains("file = File(take.filePath)"))
        assertTrue(activity.contains("guideAudioPlayer.pause()"))
        assertTrue(recapBeforePlayer >= 0 && recapBeforePlayer < playerAfterRecap)
        assertFalse(activity.contains("scenes/assets/video"))
        assertFalse(activity.contains("exemple='1'"))
    }

    @Test
    fun candidateAllowsQaCapturesWithoutWeakeningNormalBuildProtectionOrExposingMockCheckout() {
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()
        val html = repositoryFile("src/main/assets/mockup/v10/index.html").readText()
        val gradle = repositoryFile("build.gradle.kts").readText()

        assertTrue(gradle.contains("applicationIdSuffix = \".founderqa\""))
        assertTrue(activity.contains("packageName.endsWith(\".founderqa\")"))
        assertTrue(activity.contains("window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)"))
        assertTrue(activity.contains("window.setFlags("))
        assertTrue(bridge.contains("if (id === \"s-payer\")"))
        assertTrue(bridge.contains("goTo(\"s-abo-choix\", false)"))
        assertTrue(bridge.contains("target.id === \"pay-now\" || target.id === \"pay-later\""))
        assertTrue(html.contains("-webkit-touch-callout:none;"))
    }

    @Test
    fun responsiveCanvasUsesSafeInsetsWithoutBrowserOverviewScaling() {
        val html = repositoryFile("src/main/assets/mockup/v10/index.html").readText()
        val activity = repositoryFile("src/main/kotlin/com/vitrinevideo/app/MainActivity.kt").readText()
        val bridge = repositoryFile("src/main/assets/mockup/v10/android-v10-bridge.js").readText()

        assertTrue(html.contains("window.__vitrineFitDevice = fitDevice"))
        assertTrue(html.contains("function calculateCanvasFit(viewportWidth, viewportHeight, insets, isNativeApp, isCoarsePointer)"))
        assertTrue(html.contains("Math.min(1, availW / CANVAS_W, availH / CANVAS_H)"))
        assertTrue(html.contains("const isNativeApp = Boolean(window.VitrineAndroid)"))
        assertTrue(html.contains("html.is-native-app body"))
        assertTrue(bridge.contains("applySystemInsets: function (top, right, bottom, left, keyboard)"))
        assertTrue(activity.contains("loadWithOverviewMode = false"))
    }
}
