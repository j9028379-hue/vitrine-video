package com.vitrinevideo.app

import androidx.activity.ComponentActivity

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.view.PreviewView
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vitrinevideo.app.audio.GuideAudioController
import com.vitrinevideo.app.audio.GuideAudioPlayer
import com.vitrinevideo.app.audio.GuideAudioState
import com.vitrinevideo.app.bridge.AssetWebViewClient
import com.vitrinevideo.app.camera.CameraXSceneRecorder
import com.vitrinevideo.app.camera.RecordingCountdown
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.LatestPrivateVideoStore
import com.vitrinevideo.app.flow.LocalTestEntitlementStore
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.RealSessionViolationException
import com.vitrinevideo.app.flow.NativeSurface
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.app.flow.TemplatePackageRepository
import com.vitrinevideo.app.flow.V10UiCheckpointStore
import com.vitrinevideo.app.foundation.LocalFoundations
import com.vitrinevideo.app.foundation.connectivity.AndroidConnectivityProbe
import com.vitrinevideo.app.foundation.identity.DeviceMark
import com.vitrinevideo.app.foundation.support.SupportDesk
import com.vitrinevideo.app.foundation.support.SupportKind
import com.vitrinevideo.app.foundation.support.SupportLink
import com.vitrinevideo.app.foundation.support.SupportResult
import com.vitrinevideo.app.player.VitrineMediaPlayer
import com.vitrinevideo.engine.api.RenderListener
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.api.RenderProgress
import com.vitrinevideo.engine.api.VitrineRenderEngine
import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    companion object {
        /** Recrée le WebView après la mort du processus de rendu (cf. AssetWebViewClient.onRenderProcessGone). */
        fun recreateWebView(activity: ComponentActivity) {
            val host = activity as? MainActivity ?: return
            host.runOnUiThread {
                runCatching {
                    val old = host.webView
                    (old.parent as? android.view.ViewGroup)?.removeView(old)
                    try { old.destroy() } catch (_: Exception) {}
                    host.webView = WebView(host).apply {
                        layoutParams = android.widget.FrameLayout.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        visibility = android.view.View.INVISIBLE
                    }
                    host.rootContainer.addView(host.webView, 0)
                    host.setupWebView()
                }.onFailure { e -> android.util.Log.e("VitrineVideo", "recreateWebView failed", e) }
            }
        }
        /** Screens opened from a finished video: they are restored with that video. */
        private val RESULT_FAMILY_SCREENS = setOf(
            "s-result", "s-result-express", "s-result-pro", "s-abonnement", "s-pays", "s-abo-choix", "s-payer",
            "s-active-express", "s-active-pro", "s-renouvellement", "s-echec", "s-no-network"
        )
        private const val ACTION_SHARE_CHOSEN = "com.vitrinevideo.app.action.SHARE_CHOSEN"
        private const val EXTRA_SHARE_OPERATION_ID = "share_operation_id"
        const val EXTRA_TEST_STORAGE_SLOT = "com.vitrinevideo.app.TEST_STORAGE_SLOT"
        private val TEST_STORAGE_SLOT_PATTERN = Regex("[A-Za-z0-9_-]{8,80}")
        private val CREATION_ID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
    }

    private enum class OverlayState {
        NONE,
        CAMERA,
        REVIEW,
        RENDERING
    }

    private val ioExec = Executors.newSingleThreadExecutor()
    private val testSceneLot by lazy { com.vitrinevideo.app.flow.TestSceneLot(activityFilesDir) }
    private val mainHandler = Handler(Looper.getMainLooper())

    internal lateinit var rootContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var activityFilesDir: File
    private lateinit var cameraOverlay: FrameLayout
    private lateinit var camRootCol: LinearLayout
    private lateinit var reviewOverlay: LinearLayout
    private lateinit var revHeaderContainer: LinearLayout
    private lateinit var revFooterContainer: LinearLayout
    private lateinit var renderOverlay: LinearLayout

    // Camera overlay views
    private lateinit var camPreviewView: PreviewView
    private lateinit var camBackBtn: Button
    private lateinit var camSceneBadge: TextView
    private lateinit var camPromptText: TextView
    private lateinit var camTitleText: TextView
    private lateinit var camRatioBadge: TextView
    private lateinit var camTimerText: TextView
    private lateinit var camProgressBar: ProgressBar
    private lateinit var camRecIndicator: TextView
    private lateinit var camActionBtn: Button
    private lateinit var camPermissionPanel: LinearLayout
    private lateinit var camPermissionMsg: TextView
    private lateinit var camPermissionAllowBtn: Button

    // Review overlay views
    private lateinit var revHeaderTitle: TextView
    private lateinit var revHeaderBadge: TextView
    private lateinit var revQuitBtn: Button
    private lateinit var revPlayerFrame: FrameLayout
    private lateinit var revOpenFullBtn: Button
    private lateinit var revCloseFullBtn: Button
    private var reviewFullscreenRestore: (() -> Unit)? = null
    private lateinit var revMainTitle: TextView
    private lateinit var revSummaryText: TextView
    private lateinit var revTextureView: TextureView
    private lateinit var revCenterPlayBtn: Button
    private lateinit var revSeekBar: SeekBar
    private lateinit var revTimeText: TextView
    private lateinit var revSoundBtn: Button
    private lateinit var revPauseBtn: Button
    private lateinit var revRecapBtn: Button
    private lateinit var revValidationNote: TextView
    private lateinit var revRedoBtn: Button
    private lateinit var revNextBtn: Button

    // Render overlay views
    private lateinit var rndTitle: TextView
    private lateinit var rndStayAlert: LinearLayout
    private lateinit var rndStayTitle: TextView
    private lateinit var rndStayText: TextView
    private lateinit var rndStageText: TextView
    private lateinit var rndProgressRing: RenderProgressRingView
    private lateinit var rndPercentText: TextView
    private lateinit var rndErrorBox: LinearLayout
    private lateinit var rndErrorDetails: TextView
    private lateinit var rndQuitBtn: Button

    private lateinit var cameraRecorder: CameraXSceneRecorder
    private lateinit var recordingCountdown: RecordingCountdown
    private lateinit var mediaPlayer: VitrineMediaPlayer
    private lateinit var guideAudioPlayer: GuideAudioPlayer
    private lateinit var sessionManager: SessionLifecycleManager
    private lateinit var localTestEntitlements: LocalTestEntitlementStore
    private lateinit var foundations: LocalFoundations
    private val connectivity by lazy { AndroidConnectivityProbe(applicationContext) }
    // The Cloudflare server is not online yet: this source answers nothing. GET CloudContract.SUPPORT_PATH goes here.
    private val supportDesk by lazy { SupportDesk(filesDir, connectivity) { null } }
    private lateinit var latestPrivateVideoStore: LatestPrivateVideoStore
    private lateinit var v10UiCheckpointStore: V10UiCheckpointStore
    private var renderEngine: VitrineRenderEngine? = null

    private var loadedPackage: LoadedTemplatePackage? = null
    private var currentLang: String = "fr"
    private var currentWebScreenId: String = "s-lang"
    // WebView notifications are ignored until Android has read and applied the prior UI checkpoint.
    private var webScreenPersistenceEnabled: Boolean = false
    private var webRestoreStarted: Boolean = false
    // Native surface to reopen once the restored page is displayed.
    private var surfaceToReopen: NativeSurface = NativeSurface.NONE
    private var restoreOpensAnotherPage: Boolean = false
    private var restoredPageReady: Boolean = false
    private var webRestoreErrorDialog: android.app.AlertDialog? = null
    private var quitDialog: android.app.Dialog? = null
    private var sessionInitializationFailure: Throwable? = null
    private var activeSceneIndex: Int = 0
    private var overlayState: OverlayState = OverlayState.NONE
    private var isRecordingNow: Boolean = false
    private var lastRenderedMp4: File? = null
    private var lastRenderedCreationId: String? = null
    private var lastOutputOperationId: String? = null
    private var pendingShareOperationId: String? = null
    /** An app was chosen in the share menu; the share is finished once the merchant is back here. */
    private var chosenShareOperationId: String? = null
    private var chosenShareLabel: String = ""
    private var sharedResultPath: String? = null
    private var activityResumed: Boolean = false
    @Volatile private var pendingSaveOperationId: String? = null
    private var shareChooserReceiver: BroadcastReceiver? = null
    private var shareChooserReceiverRegistered: Boolean = false

    private var insetTopCss: Float = 0f
    private var insetRightCss: Float = 0f
    private var insetBottomCss: Float = 0f
    private var insetLeftCss: Float = 0f
    private var insetKbCss: Float = 0f

    private data class HostCaptureRequest(val requestId: String, val scene: Int)
    private data class HostActionRequest(
        val requestId: String,
        val action: String,
        val creationId: String,
        val videoId: String
    )
    private data class HostTerminalResponse(val callback: String, val payload: String)

    // All host-protocol state is owned by the main thread. A duplicate request is
    // replayed from this small terminal cache instead of opening a second camera,
    // renderer, chooser, or export operation.
    private var hostCaptureRequest: HostCaptureRequest? = null
    private var hostRenderRequestId: String? = null
    private var hostRenderProgress: Int = -1
    private var hostPaymentRequestId: String? = null
    private var hostPaymentCreationId: String? = null
    private var hostPaymentOperationId: String? = null
    private var hostPaymentPass: String? = null
    private var hostShareRequest: HostActionRequest? = null
    private var hostSaveRequest: HostActionRequest? = null
    private val hostOperationIds = mutableMapOf<String, String>()
    private val hostTerminalResponses = linkedMapOf<String, HostTerminalResponse>()

    private var pendingLegacySaveOperationId: String? = null
    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("video/mp4")
    ) { uri -> finishLegacySave(uri) }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val allGranted = grants.values.all { it } && cameraRecorder.hasPermissions()
        if (allGranted) {
            camPermissionPanel.visibility = View.GONE
            bindCameraPreview()
        } else {
            showPermissionError(
                if (fr()) {
                    "Les autorisations caméra et microphone sont obligatoires pour filmer tes 4 scènes. Aucune vidéo simulée ne sera utilisée."
                } else {
                    "Camera and microphone permissions are required to film your 4 scenes. No simulated video will be used."
                }
            )
        }
    }

    private fun resolveActivityFilesDir(): File {
        val slot = intent?.getStringExtra(EXTRA_TEST_STORAGE_SLOT)
            ?.takeIf {
                applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 &&
                    TEST_STORAGE_SLOT_PATTERN.matches(it)
            }
            ?: return filesDir
        val root = File(cacheDir, "v10-instrumentation").canonicalFile
        val isolated = File(root, slot).canonicalFile
        require(isolated.toPath().startsWith(root.toPath())) { "Invalid isolated instrumentation storage slot" }
        isolated.mkdirs()
        return isolated
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureEdgeToEdgeWindow()

        activityFilesDir = resolveActivityFilesDir()
        sessionManager = SessionLifecycleManager(activityFilesDir)
        val restoredSession = try {
            sessionManager.initialize()
        } catch (failure: Throwable) {
            sessionInitializationFailure = failure
            android.util.Log.e("VitrineSessionRestore", "Saved creation was retained but could not be restored", failure)
            false
        }
        localTestEntitlements = LocalTestEntitlementStore(File(activityFilesDir, "local_test/entitlements.properties"))
        localTestEntitlements.releaseAllPending()
        // Phone mark for the future server (anti-reinstall abuse): only its SHA-256 hash is kept, never the raw id.
        foundations = LocalFoundations.get(activityFilesDir, appVersionName()) {
            DeviceMark.of(runCatching { Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) }.getOrNull())
        }
        foundations.prepare { android.util.Log.w("VitrineLocalEvents", "Could not prepare the local identity", it) }
        recordLocalEvent("app.opened")
        // Internal storage only: work files and results are never visible to a gallery or a file explorer.
        latestPrivateVideoStore = LatestPrivateVideoStore(activityFilesDir)
        runCatching { latestPrivateVideoStore.purgeDiscarded() }
        v10UiCheckpointStore = V10UiCheckpointStore(activityFilesDir)
        // WebView persistence stays disabled until onWebReady has read and applied the prior
        // checkpoint. Startup screen notifications must never be allowed to replace it.
        latestPrivateVideoStore.latest()?.let { result ->
            lastRenderedMp4 = result.file
            lastRenderedCreationId = result.sessionId.takeIf { CREATION_ID_PATTERN.matches(it) }
                ?: result.file.parentFile?.name?.takeIf { CREATION_ID_PATTERN.matches(it) }
        }
        if (sessionInitializationFailure == null && !restoredSession && lastRenderedMp4?.let { it.isFile && it.length() > 0L } != true) {
            v10UiCheckpointStore.clear()
        }
        registerShareChooserReceiver()

        cameraRecorder = CameraXSceneRecorder(this, this)
        mediaPlayer = VitrineMediaPlayer(this)
        guideAudioPlayer = GuideAudioPlayer(this) { state ->
            pushGuideAudioStateToWeb(state)
            updateRecapAudioButton(state)
        }

        buildLayout()
        recordingCountdown = RecordingCountdown(cameraOverlay) { fr() }
        setupWindowInsets()
        sessionInitializationFailure?.let { failure ->
            showSessionInitializationFailure(failure)
            updateSystemBarsAppearance()
            return
        }
        setupWebView()
        preloadTemplatePackage()
        setupBackNavigation()
        updateSystemBarsAppearance()
    }

    private fun showSessionInitializationFailure(failure: Throwable) {
        android.util.Log.e("VitrineSessionRestore", "The existing creation checkpoint was not modified", failure)
        android.app.AlertDialog.Builder(this)
            .setTitle(if (fr()) "Reprise impossible" else "Could not restore")
            .setMessage(if (fr()) {
                "La reprise de ta création a échoué. Tes réponses, scènes et vidéos n'ont pas été supprimées ni remplacées. Ferme l'application et contacte l'assistance avant de recommencer."
            } else {
                "Your creation could not be restored. Your answers, scenes, and videos were not deleted or replaced. Close the app and contact support before starting over."
            })
            .setPositiveButton(if (fr()) "Fermer" else "Close") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    @Suppress("DEPRECATION")
    private fun configureEdgeToEdgeWindow() {
        // Protect ordinary debug and production builds from screenshots and non-secure
        // capture. The separately named candidate build permits founder QA screenshots;
        // neither setting is a defense against a second camera or a compromised device.
        if (packageName.endsWith(".candidate") || packageName.endsWith(".founderqa")) {
            // The separate founder-test package permits screenshots/screen recordings for QA.
            // Production and ordinary debug builds retain FLAG_SECURE.
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SECURE,
                android.view.WindowManager.LayoutParams.FLAG_SECURE
            )
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    private fun updateSystemBarsAppearance() {
        val controller = WindowInsetsControllerCompat(window, rootContainer)
        val useLightTextBars = when (overlayState) {
            OverlayState.CAMERA -> true
            // The active Lot 17 documents have white headers/backgrounds; keep
            // dark system-bar icons and let their own env(safe-area-inset-*)
            // rules account for the cutout without host padding.
            OverlayState.NONE -> false
            else -> false
        }
        controller.isAppearanceLightStatusBars = !useLightTextBars
        controller.isAppearanceLightNavigationBars = !useLightTextBars
    }

    private fun fr(): Boolean = currentLang != "en"

    private val poppinsRegular by lazy { Typeface.createFromAsset(assets, "fonts/vitrine-poppins-400.ttf") }
    private val poppinsBold by lazy { Typeface.createFromAsset(assets, "fonts/vitrine-poppins-700.ttf") }

    /** Same letters as the approved pages; this file also holds the arrow that some phones draw as "'n". */
    private fun usePoppins(view: View) {
        if (view is TextView) {
            view.typeface = if (view.typeface?.isBold == true) poppinsBold else poppinsRegular
            val size = view.layoutParams
            if (view is Button && size != null && size.height > 0 && size.width != ViewGroup.LayoutParams.WRAP_CONTENT) {
                // A long label gets smaller instead of being cut.
                val largest = (view.textSize / resources.displayMetrics.scaledDensity).toInt().coerceAtLeast(12)
                androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    view, 11, largest, 1, TypedValue.COMPLEX_UNIT_SP
                )
            }
        }
        if (view is ViewGroup) for (index in 0 until view.childCount) usePoppins(view.getChildAt(index))
    }

    /** Every official screen is restorable; an unknown identifier is never written to the checkpoint. */
    private fun sessionScreenCheckpointId(screenId: String): String? =
        screenId.takeIf { it in SessionLifecycleManager.RESTORABLE_UI_SCREENS }

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun responsivePlayerDimensions(heightFraction: Float, minDp: Int, maxDp: Int): Pair<Int, Int> {
        val dm = resources.displayMetrics
        val density = dm.density.coerceAtLeast(1f)
        val screenHeightDp = dm.heightPixels / density
        val screenWidthDp = dm.widthPixels / density
        val targetH = (screenHeightDp * heightFraction).coerceIn(minDp.toFloat(), maxDp.toFloat())
        val maxAllowedW = (screenWidthDp - 48f).coerceAtLeast(140f)
        val targetW = (targetH * 9f / 16f).coerceAtMost(maxAllowedW)
        val finalH = (targetW * 16f / 9f)
        return (targetW * density).roundToInt() to (finalH * density).roundToInt()
    }

    private fun pillDrawable(fillHex: String, strokeHex: String? = null, radiusDp: Int = 999): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeHex != null) setStroke(dp(1), Color.parseColor(strokeHex))
        }

    private fun gradientPillDrawable(
        startHex: String,
        endHex: String,
        radiusDp: Int = 999,
        strokeHex: String? = null
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.parseColor(startHex), Color.parseColor(endHex))
    ).apply {
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeHex != null) setStroke(dp(1), Color.parseColor(strokeHex))
    }

    private fun buildLayout() {
        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#FFF9F6"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            // Keep the initial/default screen hidden until its saved checkpoint has been
            // applied; users must not see a flash back to language/intro on resume.
            visibility = View.INVISIBLE
        }
        rootContainer.addView(webView)

        cameraOverlay = buildCameraOverlay().apply { visibility = View.GONE }
        reviewOverlay = buildReviewOverlay().apply { visibility = View.GONE }
        renderOverlay = buildRenderOverlay().apply { visibility = View.GONE }
        rootContainer.addView(cameraOverlay)
        rootContainer.addView(reviewOverlay)
        rootContainer.addView(renderOverlay)
        listOf(cameraOverlay, reviewOverlay, renderOverlay).forEach(::usePoppins)

        setContentView(rootContainer)
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { _, insets ->
            val sys = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val density = resources.displayMetrics.density.coerceAtLeast(1f)

            insetTopCss = sys.top / density
            insetRightCss = sys.right / density
            insetBottomCss = sys.bottom / density
            insetLeftCss = sys.left / density
            insetKbCss = (ime.bottom - sys.bottom).coerceAtLeast(0) / density

            // Keep native overlays strictly inside safe system bar + display cutout insets
            camRootCol.setPadding(
                dp(14) + sys.left,
                dp(12) + sys.top,
                dp(14) + sys.right,
                dp(16) + sys.bottom
            )
            revHeaderContainer.setPadding(
                dp(16) + sys.left,
                dp(12) + sys.top,
                dp(16) + sys.right,
                dp(8)
            )
            revFooterContainer.setPadding(
                dp(16) + sys.left,
                dp(8),
                dp(16) + sys.right,
                dp(16) + sys.bottom
            )
            renderOverlay.setPadding(
                dp(24) + sys.left,
                dp(24) + sys.top,
                dp(24) + sys.right,
                dp(24) + sys.bottom
            )
            pushSystemInsetsToWeb()
            insets
        }
        ViewCompat.requestApplyInsets(rootContainer)
    }

    private fun pushSystemInsetsToWeb() {
        val js = "window.VitrineNativeCallback && window.VitrineNativeCallback.applySystemInsets(" +
            "$insetTopCss, $insetRightCss, $insetBottomCss, $insetLeftCss, $insetKbCss);"
        webView.evaluateJavascript(js, null)
    }

    private fun buildCameraOverlay(): FrameLayout {
        val container = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#071558"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isClickable = true
        }

        camRootCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(18))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        camSceneBadge = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            text = "Scène 1 / 4"
        }
        camRecIndicator = TextView(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#1FFFFFFF", radiusDp = 8)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            text = "CAMÉRA PRÊTE"
        }
        // Scene 1 only: leaving Camera 1 deletes its take. No Back control on the next scenes.
        camBackBtn = Button(this).apply {
            text = "←"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = pillDrawable("#2D3347", radiusDp = 12)
            setPadding(0, 0, 0, 0)
            setOnClickListener { exitFromSceneOneCamera() }
        }
        topBar.addView(camBackBtn, LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginEnd = dp(10) })
        topBar.addView(camSceneBadge, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        topBar.addView(camRecIndicator, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        camRootCol.addView(topBar)

        camTitleText = TextView(this).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            maxLines = 2
            setPadding(0, dp(8), 0, 0)
        }
        camRootCol.addView(camTitleText)
        // The filming instruction of the template stays above the picture.
        camPromptText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.parseColor("#FFF4E6"))
            maxLines = 3
            setPadding(0, dp(2), 0, dp(6))
        }
        camRootCol.addView(camPromptText)

        // Centered 9:16 portrait PreviewView container
        val previewBox = FrameLayout(this).apply {
            background = pillDrawable("#000000", radiusDp = 16)
            clipToOutline = true
        }
        camPreviewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        previewBox.addView(
            camPreviewView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )

        camRatioBadge = TextView(this).apply {
            text = "9:16 · Micro ouvert"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#CC071558", radiusDp = 7)
            setPadding(dp(9), dp(4), dp(9), dp(4))
        }
        previewBox.addView(
            camRatioBadge,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START).apply {
                bottomMargin = dp(10)
                marginStart = dp(10)
            }
        )

        val previewLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply {
            topMargin = dp(4)
            bottomMargin = dp(10)
        }
        camRootCol.addView(previewBox, previewLp)

        camTimerText = TextView(this).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = "00:00 / 00:06"
        }
        camRootCol.addView(camTimerText)

        camProgressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progressDrawable = android.graphics.drawable.LayerDrawable(
                arrayOf(
                    pillDrawable("#2BFFFFFF", radiusDp = 4),
                    android.graphics.drawable.ClipDrawable(
                        pillDrawable("#FF5F00", radiusDp = 4),
                        Gravity.START,
                        android.graphics.drawable.ClipDrawable.HORIZONTAL
                    )
                )
            ).apply {
                setId(0, android.R.id.background)
                setId(1, android.R.id.progress)
            }
            progress = 0
        }
        camRootCol.addView(
            camProgressBar,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8)).apply {
                topMargin = dp(6)
                bottomMargin = dp(10)
            }
        )

        camActionBtn = Button(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00", radiusDp = 14)
            isAllCaps = false
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener { onCameraActionClick() }
        }
        camRootCol.addView(camActionBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)))

        container.addView(camRootCol)

        // Permission / error overlay inside camera view
        camPermissionPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#E6071558"))
            setPadding(dp(28), dp(28), dp(28), dp(28))
            visibility = View.GONE
            isClickable = true
        }
        camPermissionMsg = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        camPermissionAllowBtn = Button(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00")
            isAllCaps = false
        }
        camPermissionPanel.addView(camPermissionMsg)
        camPermissionPanel.addView(camPermissionAllowBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(18) })
        container.addView(camPermissionPanel)

        return container
    }

    private fun buildReviewOverlay(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF9F6"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isClickable = true
        }

        // Fixed top header respecting status bar inset
        revHeaderContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(8))
        }
        revHeaderTitle = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            maxLines = 1
        }
        revHeaderBadge = TextView(this).apply {
            textSize = 16f
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#D94C00"))
            background = pillDrawable("#FFE6D2")
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        // Same place as the approved mockup: top right, away from "Refaire" and "Continuer".
        revQuitBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#042459"))
            background = pillDrawable("#FFFFFF", "#F95C0F")
            isAllCaps = false
            maxLines = 1
            minWidth = 0
            minimumWidth = 0
            compoundDrawablePadding = dp(8)
            setPadding(dp(8), 0, dp(14), 0)
            setCompoundDrawablesRelativeWithIntrinsicBounds(com.vitrinevideo.app.R.drawable.ic_review_quit, 0, 0, 0)
            setOnClickListener { showQuitDialog() }
        }
        val badgeSlot = FrameLayout(this).apply {
            addView(revHeaderBadge, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        revHeaderContainer.addView(revHeaderTitle)
        revHeaderContainer.addView(badgeSlot, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(8)
            marginEnd = dp(8)
        })
        revHeaderContainer.addView(revQuitBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)))
        root.addView(revHeaderContainer)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(12))
        }
        scroll.addView(body)

        // The title row mirrors the approved Lot 16 review composition: a small
        // clapper, the title, and one decorative spark. These are native views so
        // the real take remains the only media shown below.
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(4), dp(2), dp(8))
        }
        val clapper = ImageView(this).apply {
            setImageResource(com.vitrinevideo.app.R.drawable.ic_review_clapper)
            contentDescription = null
        }
        titleRow.addView(clapper, LinearLayout.LayoutParams(dp(57), dp(55)))
        revMainTitle = TextView(this).apply {
            textSize = 29f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            gravity = Gravity.CENTER_VERTICAL
            includeFontPadding = false
            maxLines = 2
            setPadding(dp(5), 0, dp(4), 0)
        }
        titleRow.addView(revMainTitle, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val spark = TextView(this).apply {
            text = "✳"
            textSize = 28f
            setTextColor(Color.parseColor("#FF6A00"))
            includeFontPadding = false
            contentDescription = null
        }
        titleRow.addView(spark, LinearLayout.LayoutParams(dp(30), ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(titleRow)

        val summaryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillDrawable("#FFF0DC", radiusDp = 20)
            setPadding(dp(14), dp(9), dp(9), dp(9))
        }
        val summaryIcon = ImageView(this).apply {
            setImageResource(com.vitrinevideo.app.R.drawable.ic_review_video)
            contentDescription = null
        }
        summaryRow.addView(summaryIcon, LinearLayout.LayoutParams(dp(30), dp(30)))
        revSummaryText = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#172153"))
            gravity = Gravity.CENTER_VERTICAL
            includeFontPadding = false
            setPadding(dp(10), 0, dp(8), 0)
        }
        summaryRow.addView(revSummaryText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val aspectRatio = TextView(this).apply {
            text = "9:16"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = pillDrawable("#E94E00")
            setPadding(dp(9), dp(6), dp(9), dp(6))
            includeFontPadding = false
        }
        summaryRow.addView(aspectRatio, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(summaryRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(12)
        })

        // Responsive 9:16 Video Preview Card
        val playerFrame = FrameLayout(this).apply {
            background = pillDrawable("#030303", radiusDp = 22)
            clipToOutline = true
        }
        revTextureView = TextureView(this)
        playerFrame.addView(
            revTextureView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        revCenterPlayBtn = Button(this).apply {
            text = "▶"
            textSize = 22f
            setTextColor(Color.WHITE)
            background = pillDrawable("#66000000", "#FFFFFF")
            setOnClickListener { toggleReviewPlayPause() }
        }
        playerFrame.addView(
            revCenterPlayBtn,
            FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER)
        )
        val bottomControls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#88000000"))
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }
        revSeekBar = SeekBar(this).apply {
            max = 1000
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) mediaPlayer.seekToFraction(progress / 1000f)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }
        revTimeText = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            text = "00:00 / 00:06"
        }
        bottomControls.addView(revSeekBar, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        bottomControls.addView(revTimeText)
        playerFrame.addView(
            bottomControls,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
        )

        // Laid over the video, so no other button moves.
        revOpenFullBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#F95C0F", radiusDp = 14)
            isAllCaps = false
            maxLines = 2
            minWidth = 0
            minimumWidth = 0
            compoundDrawablePadding = dp(5)
            setPadding(dp(8), 0, dp(8), 0)
            setCompoundDrawablesRelativeWithIntrinsicBounds(com.vitrinevideo.app.R.drawable.ic_review_expand, 0, 0, 0)
            setOnClickListener { openReviewFullscreen() }
        }
        playerFrame.addView(
            revOpenFullBtn,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48), Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = dp(8)
                marginStart = dp(4)
                marginEnd = dp(4)
            }
        )
        revCloseFullBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#042459"))
            background = pillDrawable("#FFFFFF", radiusDp = 14)
            isAllCaps = false
            compoundDrawablePadding = dp(8)
            setPadding(dp(13), 0, dp(18), 0)
            setCompoundDrawablesRelativeWithIntrinsicBounds(com.vitrinevideo.app.R.drawable.ic_review_back, 0, 0, 0)
            visibility = View.GONE
            setOnClickListener { closeReviewFullscreen() }
        }
        playerFrame.addView(
            revCloseFullBtn,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48), Gravity.TOP or Gravity.START)
        )
        revPlayerFrame = playerFrame

        revRecapBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#F95C0F")
            isAllCaps = false
            gravity = Gravity.CENTER
            text = if (fr()) "ÉCOUTE L’AUDIO" else "LISTEN TO THE AUDIO"
            setOnClickListener { playSceneOneRecap() }
            visibility = View.GONE
        }
        body.addView(
            revRecapBtn,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(4) }
        )

        val (revW, revH) = responsivePlayerDimensions(heightFraction = 0.40f, minDp = 240, maxDp = 390)
        val playerLp = LinearLayout.LayoutParams(revW, revH).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
        }
        body.addView(playerFrame, playerLp)

        val mediaRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        revSoundBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111E52"))
            background = pillDrawable("#FFFFFF", "#F0E6E1", radiusDp = 18)
            isAllCaps = false
            maxLines = 2
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(4), dp(4), dp(4))
            compoundDrawablePadding = dp(6)
            setCompoundDrawablesRelativeWithIntrinsicBounds(com.vitrinevideo.app.R.drawable.ic_review_volume, 0, 0, 0)
            setOnClickListener { replayReviewWithSound() }
        }
        revPauseBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111E52"))
            background = pillDrawable("#FFFFFF", "#F0E6E1", radiusDp = 18)
            isAllCaps = false
            maxLines = 2
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setOnClickListener { toggleReviewPlayPause() }
        }
        mediaRow.addView(revSoundBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        mediaRow.addView(revPauseBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) })
        body.addView(mediaRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })

        // Kept as an accessible, transient error/status surface. It is hidden in
        // the approved state and becomes visible only when real playback fails.
        revValidationNote = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#8A2911"))
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(8), dp(6), dp(4))
            visibility = View.GONE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        body.addView(revValidationNote)

        root.addView(scroll)

        revFooterContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(16))
            setBackgroundColor(Color.parseColor("#FFF8F4"))
        }
        revRedoBtn = Button(this).apply {
            textSize = 16.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            background = pillDrawable("#FFFFFF", "#F1E7E1")
            isAllCaps = false
            compoundDrawablePadding = dp(8)
            setCompoundDrawablesRelativeWithIntrinsicBounds(com.vitrinevideo.app.R.drawable.ic_review_refresh, 0, 0, 0)
            setOnClickListener { onRetakeCurrentScene() }
        }
        revNextBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = gradientPillDrawable("#FF7900", "#EF4700")
            isAllCaps = false
            setOnClickListener { onAcceptCurrentScene() }
        }
        revFooterContainer.addView(revRedoBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)))
        revFooterContainer.addView(revNextBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)).apply { topMargin = dp(10) })
        root.addView(revFooterContainer)

        return root
    }

    private fun buildRenderOverlay(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#FFF9F6"))
            setPadding(dp(24), dp(32), dp(24), dp(32))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isClickable = true
        }

        rndTitle = TextView(this).apply {
            textSize = 23f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            gravity = Gravity.CENTER
        }
        rndProgressRing = RenderProgressRingView(this).apply {
            contentDescription = if (fr()) "Progression réelle du montage" else "Real render progress"
        }
        rndPercentText = TextView(this).apply {
            textSize = 34f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            gravity = Gravity.CENTER
            text = ""
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        rndStageText = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#3A4571"))
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(18))
        }

        rndErrorBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = pillDrawable("#FFF0EE", "#FF4D4F", radiusDp = 18)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            visibility = View.GONE
        }
        rndErrorDetails = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#8A1214"))
        }
        rndQuitBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00")
            isAllCaps = false
            setOnClickListener { onRenderErrorQuitClick() }
        }
        rndErrorBox.addView(rndErrorDetails)
        rndErrorBox.addView(rndQuitBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply { topMargin = dp(14) })

        val ringFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(224), dp(224)).apply {
                topMargin = dp(20)
                bottomMargin = dp(12)
            }
            addView(rndProgressRing, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
            ))
            addView(rndPercentText, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER
            ))
        }
        root.addView(rndTitle)
        root.addView(ringFrame)
        root.addView(rndStageText)
        rndStayTitle = TextView(this).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        rndStayText = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        // "Attention" stands on its own line, clearly apart from the sentence.
        rndStayAlert = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = pillDrawable("#F95C0F", radiusDp = 16)
            setPadding(dp(18), dp(14), dp(18), dp(16))
            addView(rndStayTitle)
            addView(rndStayText, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) })
        }
        root.addView(rndStayAlert, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) })
        root.addView(rndErrorBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return root
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            // Native capture/result URIs are app-owned FileProvider content URIs.
            // No arbitrary file path is exposed; the provider grants only the
            // validated session/export roots listed in file_paths.xml.
            allowContentAccess = true
            // The v10 document declares width=device-width and performs one
            // uniform 412x892 fit itself. Android's overview scaler would apply
            // a second, device-wide scale on top of that responsive fit.
            useWideViewPort = true
            loadWithOverviewMode = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            textZoom = 100
        }
        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.isHorizontalScrollBarEnabled = false
        webView.isVerticalScrollBarEnabled = false
        webView.addJavascriptInterface(VitrineJsBridge(), "VitrineAndroid")
        webView.webViewClient = AssetWebViewClient(
            this,
            localMediaRoots = mapOf(
                "exports" to File(filesDir, "vitrine_exports"),
                "captures" to File(filesDir, "captures")
            )
        ) {
            // The Lot 17 documents are loaded unchanged. The only injected code is the
            // separate Android binding, after the original page has finished executing.
            // Never push stale session answers here: that would overwrite typed UI state
            // post-restore.
            pushSystemInsetsToWeb()
            webView.evaluateJavascript(
                "(function(){if(window.__vitrineV17BridgeRequested)return;window.__vitrineV17BridgeRequested=true;var s=document.createElement('script');s.src='${AssetWebViewClient.BRIDGE_URL}';document.head.appendChild(s);})();",
                null
            )
        }
        webView.loadUrl(AssetWebViewClient.ENTRY_URL)
    }

    private fun preloadTemplatePackage(templateId: String = sessionManager.templateId) {
        ioExec.execute {
            runCatching { TemplatePackageRepository.ensureLoaded(applicationContext, templateId) }
                .onSuccess { pkg ->
                    if (sessionManager.templateId == templateId ||
                        pkg.acceptsSessionTemplateId(sessionManager.templateId)) {
                        loadedPackage = pkg
                        sessionManager.configureForPackage(pkg)
                    }
                }
        }
    }

    private fun pushSavedResponsesToWeb() {
        val json = JSONObject(sessionManager.responses as Map<*, *>).toString()
        val quoted = JSONObject.quote(json)
        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.restoreResponses($quoted);", null)
    }

    private fun restoreSessionUiInWeb() {
        try {
            val hasCreation = sessionManager.hasRestorableUiState
            val latestResult = latestPrivateVideoStore.latest()
                ?.takeIf { it.file.isFile && it.file.length() > 0L }
            val latestVideo = latestResult?.file ?: lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
            val sessionUiJson = if (hasCreation) {
                v10UiCheckpointStore.stateJsonForSession(sessionManager.creationId)
            } else if (latestVideo != null) {
                v10UiCheckpointStore.latestStateJson()
            } else {
                null
            }
            // A present but malformed checkpoint is a restoration failure, not an invitation
            // to discard the user's state or continue at the introduction.
            val savedUi = sessionUiJson?.let(::JSONObject)
            // The language belongs to the merchant, not to one creation.
            val savedLanguage = (savedUi ?: v10UiCheckpointStore.latestStateJson()?.let(::JSONObject))
                ?.let { ui -> ui.optString("language").ifBlank { ui.optString("lang") } }
                ?.takeIf { it == "fr" || it == "en" }
            savedLanguage?.let { currentLang = it }
            surfaceToReopen = if (hasCreation && hostRenderRequestId == null) sessionManager.lastNativeSurface else NativeSurface.NONE
            val savedScreen = if (hostRenderRequestId != null) {
                // A WebView navigation during an active native render must reopen the
                // official loading surface; the request correlation and native progress
                // remain authoritative until ready/error.
                "s-loading"
            } else if (hasCreation) {
                val persistedScreen = v10UiCheckpointStore.screenForSession(sessionManager.creationId)
                    ?.takeIf { it in SessionLifecycleManager.RESTORABLE_UI_SCREENS }
                    ?: sessionManager.lastUiScreenId
                when {
                    // The camera and the scene review are native: the scene guide only sits behind them.
                    surfaceToReopen == NativeSurface.CAMERA || surfaceToReopen == NativeSurface.REVIEW -> "s-capture"
                    // A render cut by Android starts again from the four validated scenes.
                    surfaceToReopen == NativeSurface.RENDERING || persistedScreen == "s-loading" ->
                        if (sessionManager.progression.isAllScenesValidated()) {
                            surfaceToReopen = NativeSurface.RENDERING
                            "s-loading"
                        } else {
                            surfaceToReopen = NativeSurface.NONE
                            "s-capture"
                        }
                    persistedScreen == "s-review" -> {
                        surfaceToReopen = NativeSurface.REVIEW
                        "s-capture"
                    }
                    persistedScreen in RESULT_FAMILY_SCREENS && latestVideo == null -> "s-sector"
                    else -> persistedScreen
                }
            } else {
                savedUi?.optString("screenId")?.takeIf { it.startsWith("s-result") } ?: "s-result"
            }
            if (!hasCreation && latestVideo == null) {
                evaluateUiCheckpoint("window.VitrineNativeCallback && window.VitrineNativeCallback.getUiCheckpointJson()")
                return
            }
            val resultCreationId = latestVideo?.let { outputCreationId(it) }
            // Result, credits and subscription screens all show the finished video, never the creation in progress.
            val showsResult = latestVideo != null && (!hasCreation || savedScreen in RESULT_FAMILY_SCREENS)
            if (surfaceToReopen != NativeSurface.NONE) savedUi?.put("sceneIndex", sessionManager.lastSceneIndex)
            val savedUiJson = savedUi?.toString()
            val state = JSONObject().apply {
                put("screenId", savedScreen)
                put("creationId", if (showsResult && resultCreationId != null) resultCreationId else sessionManager.creationId)
                put("sceneIndex", if (hasCreation) sessionManager.lastSceneIndex else (savedUi?.optInt("sceneIndex") ?: 0))
                put("templateId", savedUi?.optString("templateId")?.takeIf(String::isNotBlank)
                    ?: latestResult?.templateId?.takeIf { showsResult } ?: sessionManager.templateId)
                savedLanguage?.let { put("language", it) }
                put("allScenesValidated", sessionManager.progression.isAllScenesValidated())
                put("responses", JSONObject(sessionManager.responses as Map<*, *>))
                put("uiStateJson", savedUiJson ?: "")
                put("protocolVersion", 1)
                put("restoreLatestResult", showsResult)
                put("validatedCaptures", if (showsResult) org.json.JSONArray() else knownCapturesJson())
                if (showsResult && latestVideo != null) {
                    put("videoUrl", webVideoUri(latestVideo)?.toString()
                        ?: error("Could not create a private restore URI"))
                    put("videoId", outputVideoId(latestVideo))
                    put("renderStatus", "ready")
                }
            }
            val quoted = JSONObject.quote(state.toString())
            evaluateUiCheckpoint(
                "window.VitrineNativeCallback && window.VitrineNativeCallback.restoreSessionUi($quoted)"
            )
        } catch (failure: Throwable) {
            showWebRestoreFailure(failure)
        }
    }

    private fun evaluateUiCheckpoint(script: String) {
        webView.evaluateJavascript(script) { encodedResult ->
            try {
                val stateJson = org.json.JSONTokener(encodedResult ?: "null").nextValue() as? String
                    ?: error("V10 WebView returned no restored UI checkpoint")
                val restored = JSONObject(stateJson)
                val screenId = restored.optString("screenId")
                require(screenId.matches(Regex("s-[a-z0-9-]{1,56}"))) { "V10 WebView returned an invalid screen id" }
                // Save the actual applied WebView state before enabling ordinary writes. The
                // start screen events queued during page boot are still blocked at this point.
                v10UiCheckpointStore.recordState(sessionManager.creationId, stateJson)
                sessionManager.markUiRestoreComplete()
                restoreOpensAnotherPage = restored.optBoolean("opensAnotherPage", false)
                if (sessionManager.hasRestorableUiState) {
                    sessionScreenCheckpointId(screenId)?.let(sessionManager::recordUiScreen)
                    if (screenId == "s-capture") sessionManager.recordUiScene(restored.optInt("sceneIndex", sessionManager.lastSceneIndex))
                }
                webScreenPersistenceEnabled = true
                webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.markNativeRestoreComplete();", null)
                hostRenderRequestId?.let { requestId ->
                    if (hostRenderProgress >= 0) sendHostRenderProgress(requestId, hostRenderProgress)
                }
                webView.visibility = View.VISIBLE
                reopenNativeSurface()
            } catch (failure: Throwable) {
                showWebRestoreFailure(failure)
            }
        }
    }

    /**
     * Reopens the camera, the scene review or the interrupted render over the restored page. Runs once, after
     * the page is displayed and after the package is loaded (same single background thread).
     */
    private fun reopenNativeSurface() {
        if (surfaceToReopen == NativeSurface.NONE || !webScreenPersistenceEnabled ||
            (restoreOpensAnotherPage && !restoredPageReady)) return
        val surface = surfaceToReopen
        surfaceToReopen = NativeSurface.NONE
        val scene = sessionManager.lastSceneIndex
        ioExec.execute {
            mainHandler.post {
                if (isFinishing || isDestroyed) return@post
                when (surface) {
                    NativeSurface.CAMERA -> {
                        // Après une recréation du processus, hostCaptureRequest est
                        // vide : une nouvelle requête Web recrée la corrélation avant
                        // le prochain enregistrement CameraX.
                        if (hostCaptureRequest != null || !requestCaptureRetryFromWeb(scene)) {
                            openSceneCamera(scene)
                        }
                    }
                    NativeSurface.REVIEW -> openSceneReview(scene)
                    NativeSurface.RENDERING -> webView.evaluateJavascript(
                        "window.vitrineParcours && window.vitrineParcours.requestRender();", null
                    )
                    NativeSurface.NONE -> Unit
                }
            }
        }
    }

    /** Takes known by the page, in scene order. `validated` is false for a take still under review. */
    private fun knownCapturesJson(): org.json.JSONArray = org.json.JSONArray().apply {
        (0..3).mapNotNull { sessionManager.progression.getReviewableTake(it) }.forEach { take ->
            val file = File(take.filePath)
            val uri = webVideoUri(file)
            require(uri != null && file.isFile && file.length() > 0L) {
                "Saved capture ${take.sceneId} is no longer readable"
            }
            put(JSONObject().apply {
                put("requestId", "restored-${take.sceneId}")
                put("creationId", sessionManager.creationId)
                put("scene", take.sceneIndex + 1)
                put("validated", take.validatedByMerchant)
                put("videoId", captureVideoId(take))
                put("videoUri", uri.toString())
            })
        }
    }

    /** Opens a template in the single current creation and sends its identity, answers and scenes to the page. */
    private fun openTemplate(templateId: String) {
        if (!TemplateCatalogue.isSupported(templateId)) return
        try {
            if (finishedVideoIsWaiting() || !sessionManager.selectTemplate(templateId)) {
                // The current journey still holds its scenes: go back to it, never replace them.
                resumeCurrentJourney()
                return
            }
            discardPreviousVideo()
            loadedPackage = null
            preloadTemplatePackage(templateId)
            recordTemplateSelected()
            val opened = JSONObject().apply {
                put("protocolVersion", 1)
                put("templateId", sessionManager.templateId)
                put("creationId", sessionManager.creationId)
                put("sceneIndex", sessionManager.lastSceneIndex)
                put("responses", JSONObject(sessionManager.responses as Map<*, *>))
                put("captures", knownCapturesJson())
            }
            webView.evaluateJavascript(
                "window.VitrineNativeCallback && window.VitrineNativeCallback.onTemplateOpened(${JSONObject.quote(opened.toString())});",
                null
            )
        } catch (failure: Throwable) {
            // The merchant stays on the template list and can touch the card again.
            android.util.Log.e("VitrineSession", "Could not open the template", failure)
        }
    }

    private fun resumeCurrentJourney() {
        if (finishedVideoIsWaiting()) {
            openFinalPreviewFromWeb()
            return
        }
        val next = (0..3).firstOrNull { !sessionManager.progression.hasValidatedScene(it) } ?: 3
        if (sessionManager.progression.getReviewableTake(next) != null) openSceneReview(next) else returnToSceneGuide(next)
    }

    private fun showWebRestoreFailure(failure: Throwable) {
        webScreenPersistenceEnabled = false
        if (::webView.isInitialized) webView.visibility = View.INVISIBLE
        android.util.Log.e("VitrineUiCheckpoint", "Could not restore saved V10 UI; checkpoint retained", failure)
        if (isFinishing || isDestroyed || webRestoreErrorDialog?.isShowing == true) return
        webRestoreErrorDialog = android.app.AlertDialog.Builder(this)
            .setTitle(if (fr()) "On reprend ton parcours" else "Resuming your journey")
            .setMessage(if (fr()) {
                "Tes réponses, scènes et vidéos sont conservées ; rien n'a été effacé. Touche « Reprendre » pour continuer là où tu étais, ou ferme l'application."
            } else {
                "Your answers, scenes, and videos are kept; nothing was deleted. Tap \u201CResume\u201D to carry on where you were, or close the app."
            })
            .setPositiveButton(if (fr()) "Reprendre" else "Resume") { _, _ ->
                webRestoreErrorDialog = null
                restoreSessionUiInWeb()
            }
            .setNegativeButton(if (fr()) "Fermer" else "Close") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun getSceneGuideSpec(sceneIndex: Int): SceneCaptureGuideSpec {
        val pkg = loadedPackage
        if (pkg != null && sceneIndex in pkg.captureGuides.indices) {
            val guide = pkg.captureGuides[sceneIndex]
            return guide.copy(
                onScreenPrompt = com.vitrinevideo.app.flow.MockupResponseMapper.fillGuideSentence(
                    guide.onScreenPrompt, sessionManager.responses, sessionManager.templateId
                )
            )
        }
        val beautyCaptureOnly = com.vitrinevideo.app.flow.TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)
        val beautyT4 = com.vitrinevideo.app.flow.TemplateCatalogue.resolvesToBeautyT4(sessionManager.templateId)
        val fallbackDurs = when {
            beautyT4 -> listOf(5, 12, 7, 6)
            beautyCaptureOnly && !sessionManager.templateId.endsWith("-T2") -> listOf(6, 7, 7, 7)
            sessionManager.templateId == "COMMERCE-T1" -> listOf(8, 10, 9, 11)
            else -> listOf(6, 8, 7, 9)
        }
        val fallbackPrompts = if (beautyCaptureOnly || beautyT4) {
            if (beautyT4) listOf(
                "CADRE ASSEZ LARGE.",
                "CHANGE DE CADRAGE POUR PRÉSENTER.",
                "APPROCHE-TOI ET RESTE STABLE.",
                "LAISSE DE LA PLACE POUR LE TEXTE DE FIN."
            ) else if (sessionManager.templateId.endsWith("-T2")) listOf(
                "MONTRE TON SALON OU TON ESPACE DE BEAUTÉ.",
                "FILME NATURELLEMENT UN GESTE DE LA PRESTATION.",
                "MONTRE UN DÉTAIL DE TON TRAVAIL SANS ACCÉLÉRER.",
                "MONTRE LE RÉSULTAT ET GARDE LE TÉLÉPHONE STABLE."
            ) else listOf(
                "AVANT DE COMMENCER, MONTRE LA PERSONNE OU LA ZONE CONCERNÉE.",
                "FILME TES MAINS PENDANT LA PRESTATION.",
                "APPROCHE LE TÉLÉPHONE ET MONTRE UN DÉTAIL.",
                "MONTRE LE RÉSULTAT SUR LA MÊME PERSONNE OU ZONE."
            )
        } else listOf(
            "MONTRE TON PRODUIT EN ENTIER.",
            "MONTRE BIEN LA PARTIE À UTILISER.",
            "FAIS UNE SEULE FOIS LE GESTE CHOISI.",
            "MONTRE LE RÉSULTAT JUSQU'À LA FIN."
        )
        val beautyTitles = when {
            !beautyCaptureOnly -> null
            beautyT4 -> listOf("Découvrir", "Présenter", "Détail", "Terminer")
            sessionManager.templateId.endsWith("-T2") -> listOf("LA PRESTATION", "LE GESTE", "LE DÉTAIL", "LE RÉSULTAT")
            else -> listOf("AVANT LA PRESTATION", "LE GESTE", "LE DÉTAIL", "LE RÉSULTAT")
        }
        return SceneCaptureGuideSpec(
            sceneNumber = sceneIndex + 1,
            sceneId = "S${sceneIndex + 1}",
            durationSec = fallbackDurs[sceneIndex],
            title = beautyTitles?.get(sceneIndex) ?: "SCÈNE ${sceneIndex + 1} SUR 4",
            onScreenPrompt = fallbackPrompts[sceneIndex],
            whatToFilm = "",
            thingsToFilm = emptyList(),
            thingsToAvoid = emptyList()
        )
    }

    private fun showOverlay(target: OverlayState) {
        closeReviewFullscreen()
        overlayState = target
        cameraOverlay.visibility = if (target == OverlayState.CAMERA) View.VISIBLE else View.GONE
        reviewOverlay.visibility = if (target == OverlayState.REVIEW) View.VISIBLE else View.GONE
        renderOverlay.visibility = if (target == OverlayState.RENDERING) View.VISIBLE else View.GONE
        if (target != OverlayState.RENDERING) rootContainer.keepScreenOn = false
        sessionManager.recordNativeSurface(when (target) {
            OverlayState.NONE -> NativeSurface.NONE
            OverlayState.CAMERA -> NativeSurface.CAMERA
            OverlayState.REVIEW -> NativeSurface.REVIEW
            OverlayState.RENDERING -> NativeSurface.RENDERING
        })
        updateSystemBarsAppearance()
    }

    /** Demande une nouvelle corrélation Web avant de rouvrir CameraX. */
    private fun requestCaptureRetryFromWeb(sceneIndex: Int): Boolean {
        if (!::webView.isInitialized) return false
        webView.evaluateJavascript(
            "window.vitrineParcours && window.vitrineParcours.requestCaptureRetry(${sceneIndex + 1});",
            null
        )
        return true
    }

    private fun openSceneCamera(sceneIndex: Int) {
        if (!sessionManager.progression.canOpenSceneCamera(sceneIndex)) {
            returnToSceneGuide((sceneIndex - 1).coerceAtLeast(0))
            return
        }
        activeSceneIndex = sceneIndex
        sessionManager.recordUiScreen("s-capture")
        sessionManager.recordUiScene(sceneIndex)
        sessionManager.onGuideVisited(sceneIndex)
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        showOverlay(OverlayState.CAMERA)
        camBackBtn.visibility = if (sceneIndex == 0) View.VISIBLE else View.GONE
        camBackBtn.contentDescription = if (fr()) "Retour" else "Back"

        val spec = getSceneGuideSpec(sceneIndex)
        camSceneBadge.text = if (fr()) "Scène ${sceneIndex + 1} / 4" else "Scene ${sceneIndex + 1} / 4"
        camTitleText.text = spec.title
        camPromptText.text = spec.onScreenPrompt
        camPromptText.visibility = if (spec.onScreenPrompt.isBlank() || spec.onScreenPrompt == spec.title) View.GONE else View.VISIBLE
        camRatioBadge.text = if (fr()) "9:16 · Micro ouvert" else "9:16 · Mic on"
        camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
        camProgressBar.progress = 0
        camRecIndicator.text = if (fr()) "CAMÉRA PRÊTE" else "CAMERA READY"
        camRecIndicator.background = pillDrawable("#1FFFFFFF", radiusDp = 8)
        camActionBtn.isEnabled = true
        camActionBtn.background = pillDrawable("#FF5F00", radiusDp = 14)
        camActionBtn.text = if (fr()) {
            "DÉMARRER L'ENREGISTREMENT (${spec.durationSec} s)"
        } else {
            "START RECORDING (${spec.durationSec} s)"
        }

        if (cameraRecorder.hasPermissions()) {
            camPermissionPanel.visibility = View.GONE
            bindCameraPreview()
        } else {
            camActionBtn.isEnabled = false
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    private fun bindCameraPreview() {
        cameraRecorder.bindPreview(camPreviewView, object : CameraXSceneRecorder.Callback {
            override fun onCameraReady() {
                camPermissionPanel.visibility = View.GONE
                camActionBtn.isEnabled = true
            }

            override fun onCameraError(code: String, message: String) {
                isRecordingNow = false
                hostCaptureRequest?.let { sendHostCaptureResponse(it, "error", message = message) }
                if (code == "PERMISSIONS_MISSING") {
                    showPermissionError(message)
                } else {
                    showCameraFailurePanel(message)
                }
            }

            override fun onRecordingTick(elapsedMs: Long, targetMs: Long) {
                val elapsedSec = (elapsedMs / 1000L).toInt()
                val targetSec = (targetMs / 1000L).toInt()
                camTimerText.text = "00:${elapsedSec.toString().padStart(2, '0')} / 00:${targetSec.toString().padStart(2, '0')}"
                camProgressBar.progress = ((elapsedMs * 1000L) / targetMs.coerceAtLeast(1L)).toInt().coerceIn(0, 1000)
            }

            override fun onRecordingFinished(take: CapturedSceneTake) {
                isRecordingNow = false
                try {
                    sessionManager.onSceneRecordingCompleted(take)
                } catch (failure: Throwable) {
                    // Prise refusée par la session (ordre, empreinte déjà consommée…) :
                    // on supprime le fichier et on revient au guide — jamais de plantage.
                    android.util.Log.e("VitrineCapture", "Recorded take refused by session", failure)
                    runCatching { File(take.filePath).delete() }
                    cancelHostCapture()
                    returnToSceneGuide(take.sceneIndex)
                    return
                }
                completeHostCapture(take)
                cameraRecorder.unbind()
                openSceneReview(take.sceneIndex)
            }

            override fun onRecordingAborted() {
                isRecordingNow = false
                cancelHostCapture()
                val spec = getSceneGuideSpec(activeSceneIndex)
                camRecIndicator.text = if (fr()) "PRISE ANNULÉE" else "TAKE CANCELLED"
                camRecIndicator.background = pillDrawable("#1FFFFFFF", radiusDp = 8)
                camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
                camProgressBar.progress = 0
                camActionBtn.isEnabled = true
                camActionBtn.background = pillDrawable("#FF5F00", radiusDp = 14)
                camActionBtn.text = if (fr()) {
                    "DÉMARRER L'ENREGISTREMENT (${spec.durationSec} s)"
                } else {
                    "START RECORDING (${spec.durationSec} s)"
                }
            }
        })
    }

    private fun onCameraActionClick() {
        if (isRecordingNow) {
            cameraRecorder.cancelActiveRecording()
            return
        }
        if (hostCaptureRequest == null && requestCaptureRetryFromWeb(activeSceneIndex)) {
            // A cancelled native attempt is terminal for its request. Ask the
            // parent controller for a fresh requestId before trying CameraX again.
            return
        }
        // The shared 3-2-1 / ON FILME ! sequence runs for every shipped template,
        // strictly between the merchant's tap and the real CameraX start, so the
        // official scene duration still begins at the actual recording start.
        if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) return
        camActionBtn.isEnabled = false
        camRecIndicator.text = if (fr()) "PRÊT ?" else "READY?"
        camRecIndicator.background = pillDrawable("#1FFFFFFF", radiusDp = 8)
        recordingCountdown.start { beginCameraRecording() }
    }

    private fun beginCameraRecording() {
        if (isRecordingNow) return
        val spec = getSceneGuideSpec(activeSceneIndex)
        val capturesDir = sessionManager.currentSessionCaptureDir()
        isRecordingNow = true
        camActionBtn.isEnabled = true
        camRecIndicator.text = if (fr()) "● ON FILME" else "● FILMING"
        camRecIndicator.background = pillDrawable("#D92D20", radiusDp = 8)
        camActionBtn.background = pillDrawable("#3A4571", radiusDp = 14)
        camActionBtn.text = if (fr()) "ANNULER LA PRISE" else "CANCEL TAKE"

        cameraRecorder.startRecording(
            sceneIndex = activeSceneIndex,
            sceneId = spec.sceneId,
            targetDurationSec = spec.durationSec,
            capturesDir = capturesDir,
            callback = object : CameraXSceneRecorder.Callback {
                override fun onCameraReady() = Unit

                override fun onCameraError(code: String, message: String) {
                    isRecordingNow = false
                    hostCaptureRequest?.let { sendHostCaptureResponse(it, "error", message = message) }
                    showCameraFailurePanel(message)
                }

                override fun onRecordingTick(elapsedMs: Long, targetMs: Long) {
                    val elapsedSec = (elapsedMs / 1000L).toInt()
                    val targetSec = (targetMs / 1000L).toInt()
                    camTimerText.text = "00:${elapsedSec.toString().padStart(2, '0')} / 00:${targetSec.toString().padStart(2, '0')}"
                    camProgressBar.progress = ((elapsedMs * 1000L) / targetMs.coerceAtLeast(1L)).toInt().coerceIn(0, 1000)
                }

                override fun onRecordingFinished(take: CapturedSceneTake) {
                    isRecordingNow = false
                    if (overlayState != OverlayState.CAMERA) {
                        // The merchant left Camera 1 while the take was being closed: it is not kept.
                        File(take.filePath).delete()
                        return
                    }
                    try {
                        sessionManager.onSceneRecordingCompleted(take)
                    } catch (failure: Throwable) {
                        android.util.Log.e("VitrineCapture", "Recorded take refused by session", failure)
                        runCatching { File(take.filePath).delete() }
                        cancelHostCapture()
                        returnToSceneGuide(take.sceneIndex)
                        return
                    }
                    completeHostCapture(take)
                    cameraRecorder.unbind()
                    openSceneReview(take.sceneIndex)
                }

                override fun onRecordingAborted() {
                    isRecordingNow = false
                    cancelHostCapture()
                    camRecIndicator.text = if (fr()) "PRISE ANNULÉE" else "TAKE CANCELLED"
                    camRecIndicator.background = pillDrawable("#1FFFFFFF", radiusDp = 8)
                    camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
                    camProgressBar.progress = 0
                    camActionBtn.background = pillDrawable("#FF5F00", radiusDp = 14)
                    camActionBtn.text = if (fr()) {
                        "DÉMARRER L'ENREGISTREMENT (${spec.durationSec} s)"
                    } else {
                        "START RECORDING (${spec.durationSec} s)"
                    }
                }
            }
        )
    }

    private fun showPermissionError(message: String) {
        camPermissionPanel.visibility = View.VISIBLE
        camPermissionMsg.text = message
        camPermissionAllowBtn.text = if (fr()) "AUTORISER CAMÉRA & MICRO" else "ALLOW CAMERA & MIC"
        camPermissionAllowBtn.setOnClickListener {
            val permanentlyDenied = !shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) &&
                !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)
            if (permanentlyDenied) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            } else {
                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            }
        }
    }

    private fun showCameraFailurePanel(message: String) {
        camPermissionPanel.visibility = View.VISIBLE
        camPermissionMsg.text = message
        camPermissionAllowBtn.text = if (fr()) "RÉESSAYER LA CAMÉRA" else "RETRY CAMERA"
        camPermissionAllowBtn.setOnClickListener {
            camPermissionPanel.visibility = View.GONE
            if (cameraRecorder.hasPermissions()) {
                bindCameraPreview()
            } else {
                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
            }
        }
    }

    private fun openSceneReview(sceneIndex: Int) {
        val take = sessionManager.progression.getReviewableTake(sceneIndex)
        if (take == null) {
            returnToSceneGuide(sceneIndex)
            return
        }
        activeSceneIndex = sceneIndex
        sessionManager.recordUiScreen("s-capture")
        sessionManager.recordUiScene(sceneIndex)
        guideAudioPlayer.stopAndReset()
        cameraRecorder.unbind()
        showOverlay(OverlayState.REVIEW)

        val spec = getSceneGuideSpec(sceneIndex)
        val isLast = sceneIndex == 3
        revHeaderTitle.text = if (fr()) "Scène ${sceneIndex + 1}" else "Scene ${sceneIndex + 1}"
        revHeaderBadge.text = if (fr()) "VÉRIFICATION" else "REVIEW"
        revQuitBtn.text = if (fr()) "Quitter" else "Leave"
        revOpenFullBtn.text = if (fr()) "Voir en grand" else "Watch full screen"
        revCloseFullBtn.text = if (fr()) "Retour" else "Back"
        revMainTitle.text = if (fr()) "Regarde ta vidéo" else "Watch your video"
        val durSec = (take.durationUs / 1_000_000.0)
        revSummaryText.text = if (fr()) {
            "Scène ${sceneIndex + 1} : ${spec.title} · Ta vidéo : ${"%.1f".format(durSec)} s"
        } else {
            "Scene ${sceneIndex + 1}: ${spec.title} · Your video: ${"%.1f".format(durSec)} sec"
        }
        revSoundBtn.text = if (fr()) "Revoir avec le son" else "Watch with sound"
        revPauseBtn.text = if (fr()) "Pause" else "Pause"
        revRecapBtn.visibility = if (sceneIndex == 0) View.VISIBLE else View.GONE
        revRecapBtn.text = if (fr()) "ÉCOUTE L’AUDIO" else "LISTEN TO THE AUDIO"
        revValidationNote.text = ""
        revValidationNote.visibility = View.GONE
        revRedoBtn.text = if (fr()) "REFAIRE" else "RETAKE"
        revNextBtn.text = if (isLast && com.vitrinevideo.app.flow.TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)) {
            if (fr()) "TERMINER LES 4 SCÈNES →" else "FINISH THE 4 SCENES →"
        } else if (isLast) {
            if (fr()) "PASSER AU MONTAGE →" else "GO TO EDITING →"
        } else {
            if (fr()) "SCÈNE SUIVANTE →" else "NEXT SCENE →"
        }

        mediaPlayer.playFile(
            file = File(take.filePath),
            textureView = revTextureView,
            loop = true,
            autoPlay = true,
            listener = object : VitrineMediaPlayer.Listener {
                override fun onProgress(positionMs: Long, durationMs: Long, isPlaying: Boolean) {
                    val posS = (positionMs / 1000L).toInt()
                    val durS = (durationMs / 1000L).toInt().coerceAtLeast(spec.durationSec)
                    revTimeText.text = "00:${posS.toString().padStart(2, '0')} / 00:${durS.toString().padStart(2, '0')}"
                    if (durationMs > 0L) {
                        revSeekBar.progress = ((positionMs * 1000L) / durationMs).toInt().coerceIn(0, 1000)
                    }
                    revCenterPlayBtn.text = if (isPlaying) "⏸" else "▶"
                    revPauseBtn.text = if (isPlaying) {
                        "Pause"
                    } else {
                        if (fr()) "Lecture" else "Play"
                    }
                }

                override fun onPlaybackError(message: String) {
                    android.util.Log.w("VitrineReview", "review playback error: $message")
                    revValidationNote.text = if (fr()) {
                        "Impossible de lire ta vidéo."
                    } else {
                        "Your video could not be played."
                    }
                    revValidationNote.visibility = View.VISIBLE
                }
            }
        )
    }

    /**
     * Full screen for the scene under review. The player stays in the same parent, so its surface and the playback
     * are kept: everything around it is hidden, then put back exactly as it was.
     */
    private fun openReviewFullscreen() {
        if (overlayState != OverlayState.REVIEW || reviewFullscreenRestore != null) return
        val body = revPlayerFrame.parent as? LinearLayout ?: return
        val scroll = body.parent as? ScrollView ?: return
        val hidden = ((0 until body.childCount).map { body.getChildAt(it) }.filter { it !== revPlayerFrame } +
            listOf(revHeaderContainer, revFooterContainer, revOpenFullBtn)).map { it to it.visibility }
        val frameParams = revPlayerFrame.layoutParams
        val frameBackground = revPlayerFrame.background
        val textureParams = revTextureView.layoutParams
        val padding = listOf(body.paddingLeft, body.paddingTop, body.paddingRight, body.paddingBottom)
        val scrollY = scroll.scrollY
        // The whole 9:16 take stays visible, never stretched.
        val fit = View.OnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
            val width = minOf(right - left, (bottom - top) * 9 / 16)
            val height = width * 16 / 9
            if (width > 0 && (revTextureView.layoutParams.width != width || revTextureView.layoutParams.height != height)) {
                revTextureView.post {
                    if (reviewFullscreenRestore != null) {
                        revTextureView.layoutParams = FrameLayout.LayoutParams(width, height, Gravity.CENTER)
                    }
                }
            }
        }
        reviewFullscreenRestore = {
            revPlayerFrame.removeOnLayoutChangeListener(fit)
            hidden.forEach { (view, visibility) -> view.visibility = visibility }
            body.setPadding(padding[0], padding[1], padding[2], padding[3])
            scroll.isFillViewport = false
            revPlayerFrame.background = frameBackground
            revPlayerFrame.layoutParams = frameParams
            revTextureView.layoutParams = textureParams
            revCloseFullBtn.visibility = View.GONE
            scroll.post { scroll.scrollTo(0, scrollY) }
        }
        val margin = dp(14)
        val density = resources.displayMetrics.density
        (revCloseFullBtn.layoutParams as FrameLayout.LayoutParams).setMargins(
            margin + (insetLeftCss * density).toInt(), margin + (insetTopCss * density).toInt(), 0, 0
        )
        guideAudioPlayer.pause()
        hidden.forEach { (view, _) -> view.visibility = View.GONE }
        body.setPadding(0, 0, 0, 0)
        scroll.isFillViewport = true
        revPlayerFrame.background = pillDrawable("#000000", radiusDp = 0)
        revPlayerFrame.addOnLayoutChangeListener(fit)
        revPlayerFrame.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        revCloseFullBtn.visibility = View.VISIBLE
        setSystemBarsHidden(true)
    }

    /** Returns false when the scene was not in full screen. Nothing is validated, retaken or deleted. */
    private fun closeReviewFullscreen(): Boolean {
        val restore = reviewFullscreenRestore ?: return false
        reviewFullscreenRestore = null
        restore()
        setSystemBarsHidden(false)
        return true
    }

    private fun setSystemBarsHidden(hidden: Boolean) {
        val bars = WindowInsetsControllerCompat(window, rootContainer)
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (hidden) bars.hide(WindowInsetsCompat.Type.systemBars()) else bars.show(WindowInsetsCompat.Type.systemBars())
    }

    private fun toggleReviewPlayPause() {
        // Lot 16 requires the real take and its scene-one instruction never to
        // play together. Pausing is harmless when the recap is already stopped.
        guideAudioPlayer.pause()
        mediaPlayer.togglePlayPause()
    }

    private fun replayReviewWithSound() {
        guideAudioPlayer.pause()
        mediaPlayer.replayWithSound()
    }

    /**
     * Lot 16 source mapping, kept as two explicit language variants:
     * previsualisation/audio/vo-recap-scene1.mp3 (FR) and
     * previsualisation/audio/en/vo-recap-scene1.mp3 (EN). These are the
     * single physical Lot 17 copies also used by the official preview page;
     * no legacy mockup or example recording is used here.
     */
    private fun sceneOneRecapAssetPath(): String = if (fr()) {
        "previsualisation/audio/vo-recap-scene1.mp3"
    } else {
        "previsualisation/audio/en/vo-recap-scene1.mp3"
    }

    private fun playSceneOneRecap() {
        if (activeSceneIndex != 0 || overlayState != OverlayState.REVIEW) return
        val assetPath = sceneOneRecapAssetPath()
        val normalizedPath = GuideAudioController.normalizeAssetPath(assetPath)
        val current = guideAudioPlayer.currentState()
        if (current.assetPath == normalizedPath && current.isPlaying) {
            guideAudioPlayer.pause()
        } else {
            // The scene review video loops by default. Pause it before the narration
            // starts so the merchant never hears two sources at once. Deliberately do
            // not auto-resume the video when the narration is paused or ends.
            mediaPlayer.pause()
            if (current.assetPath != normalizedPath || !current.isPrepared) {
                guideAudioPlayer.prepare(assetPath)
            }
            val state = guideAudioPlayer.play()
            if (state.errorMessage != null) {
                revValidationNote.text = if (fr()) {
                    "Impossible de lire la consigne audio."
                } else {
                    "The audio instruction could not be played."
                }
                revValidationNote.visibility = View.VISIBLE
            }
        }
        updateRecapAudioButton(guideAudioPlayer.currentState())
    }

    private fun updateRecapAudioButton(state: GuideAudioState) {
        val update = {
            if (::revRecapBtn.isInitialized && overlayState == OverlayState.REVIEW && activeSceneIndex == 0) {
                val recapPath = GuideAudioController.normalizeAssetPath(sceneOneRecapAssetPath())
                val isRecap = state.assetPath == recapPath
                revRecapBtn.text = when {
                    isRecap && state.isPlaying -> if (fr()) "PAUSE" else "PAUSE"
                    isRecap && state.isEnded -> if (fr()) "RÉÉCOUTER L’AUDIO" else "LISTEN AGAIN"
                    else -> if (fr()) "ÉCOUTE L’AUDIO" else "LISTEN TO THE AUDIO"
                }
                revRecapBtn.background = if (isRecap && state.isPlaying) {
                    pillDrawable("#042459")
                } else {
                    pillDrawable("#F95C0F")
                }
                if (state.errorMessage != null) {
                    revValidationNote.text = if (fr()) {
                        "Impossible de lire la consigne audio."
                    } else {
                        "The audio instruction could not be played."
                    }
                    revValidationNote.visibility = View.VISIBLE
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) update() else mainHandler.post { update() }
    }

    private fun onRetakeCurrentScene() {
        mediaPlayer.release()
        cancelHostCapture()
        sessionManager.retakeScene(activeSceneIndex)
        if (::webView.isInitialized) {
            webView.evaluateJavascript(
                "window.vitrineParcours && window.vitrineParcours.invalidateCapture(${activeSceneIndex + 1});",
                null
            )
        }
        // "Refaire" goes straight back to the camera, with a fresh requestId so
        // the next CameraX completion reaches the provisional Web session.
        if (!requestCaptureRetryFromWeb(activeSceneIndex)) openSceneCamera(activeSceneIndex)
    }

    /** Back from Camera 1: leave the scenes and delete the scene 1 take. Other cameras have no Back. */
    private fun exitFromSceneOneCamera() {
        if (overlayState != OverlayState.CAMERA || activeSceneIndex != 0) return
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        cameraRecorder.unbind()
        isRecordingNow = false
        cancelHostCapture()
        sessionManager.retakeScene(0)
        showOverlay(OverlayState.NONE)
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.exitSceneJourney();",
            null
        )
    }

    /** Nothing is deleted here: the merchant first chooses "Rester" or "Quitter". */
    private fun showQuitDialog() {
        if (overlayState != OverlayState.REVIEW || isFinishing || isDestroyed || quitDialog?.isShowing == true) return
        guideAudioPlayer.pause()
        mediaPlayer.pause()
        val dialog = android.app.Dialog(this)
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = pillDrawable("#FFFFFF", "#EEF0F5", radiusDp = 22)
            setPadding(dp(20), dp(24), dp(20), dp(20))
        }
        card.addView(TextView(this).apply {
            text = if (fr()) "Quitter ce modèle ?" else "Leave this template?"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#042459"))
            gravity = Gravity.CENTER
        })
        card.addView(TextView(this).apply {
            text = if (fr()) "Les scènes déjà filmées seront supprimées." else "The scenes already filmed will be deleted."
            textSize = 16f
            setTextColor(Color.parseColor("#42597C"))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(20))
        })
        fun choice(label: String, textHex: String, fillHex: String, strokeHex: String, onChoice: () -> Unit) =
            Button(this).apply {
                text = label
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(textHex))
                background = pillDrawable(fillHex, strokeHex)
                isAllCaps = false
                setOnClickListener {
                    dialog.dismiss()
                    onChoice()
                }
            }
        val choices = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        choices.addView(
            choice(if (fr()) "Rester" else "Stay", "#FFFFFF", "#F95C0F", "#F95C0F") {},
            LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(5) }
        )
        choices.addView(
            choice(if (fr()) "Quitter" else "Leave", "#A62A20", "#FFFFFF", "#BDCCE3") { quitTemplate() },
            LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(5) }
        )
        card.addView(choices)
        usePoppins(card)
        dialog.setContentView(card)
        dialog.setOnDismissListener { quitDialog = null }
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        quitDialog = dialog
        dialog.show()
        val width = minOf(resources.displayMetrics.widthPixels - dp(40), dp(340))
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /** Confirmed "Quitter": every take is deleted, then the template list of the same sector opens. */
    private fun quitTemplate() {
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        cameraRecorder.unbind()
        cancelHostCapture()
        recordLocalEvent("creation.quit", attributes = creationDetails())
        sessionManager.quitTemplate()
        activeSceneIndex = 0
        showOverlay(OverlayState.NONE)
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.exitToTemplates();",
            null
        )
    }

    private fun onAcceptCurrentScene() {
        guideAudioPlayer.stopAndReset()
        val acceptedTake = try {
            sessionManager.acceptScene(activeSceneIndex)
        } catch (failure: Throwable) {
            // Aucun message pour le commerçant : la caméra se coupe toute seule à la
            // durée exacte du gabarit (alignement guide/partition vérifié au chargement
            // du paquet), donc une prise conforme ne peut pas être refusée ici. Ce
            // filet ne sert qu'à ne jamais planter ni figer : on repart au guide de
            // la même scène, simplement, comme une prise annulée.
            android.util.Log.e("VitrineCapture", "Scene accept refused; back to guide", failure)
            runCatching { sessionManager.retakeScene(activeSceneIndex) }
            returnToSceneGuide(activeSceneIndex)
            return
        }
        mediaPlayer.release()
        recordLocalEvent(
            "scene.accepted",
            attributes = creationDetails() + ("scene" to (activeSceneIndex + 1).toString()),
            dedupeKey = "${sessionManager.creationId}|$activeSceneIndex|${acceptedTake.sha256}"
        )
        if (activeSceneIndex < 3) {
            returnToSceneGuide(activeSceneIndex + 1)
        } else if (com.vitrinevideo.app.flow.TemplateCatalogue.isBeautyCaptureOnly(sessionManager.templateId)) {
            if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
            cameraRecorder.unbind()
            showOverlay(OverlayState.NONE)
            dispatchWebCallback(
                "(function(){var cb=window.VitrineNativeCallback; if(!cb||typeof cb.setBeautyCaptureComplete!=='function') return 'missing'; cb.setBeautyCaptureComplete(); return 'done';})()",
                3
            )
        } else {
            saveTestLot()
            // The render request is created by the parent controller only after
            // all four native accepts; Android then validates its requestId and
            // launches the existing Media3/OpenGL engine once.
            if (::webView.isInitialized) {
                webView.evaluateJavascript(
                    "window.vitrineParcours && window.vitrineParcours.requestRender(true);",
                    null
                )
                // Garde-fou : si la page cachée ne démarre pas le montage (ancien rendu
                // restauré, réponses/prises/identifiants en désaccord), l'écran de
                // vérification resterait figé sans message. Le natif lance alors
                // directement le montage depuis la session validée.
                mainHandler.postDelayed({
                    if (overlayState == OverlayState.REVIEW) {
                        android.util.Log.e("VitrineRender", "Web render request did not start; launching render natively")
                        launchRealMontageRender(java.util.UUID.randomUUID().toString())
                    }
                }, 1500L)
            } else {
                launchRealMontageRender()
            }
        }
    }

    private fun returnToSceneGuide(sceneIndex: Int) {
        activeSceneIndex = sceneIndex.coerceIn(0, 3)
        sessionManager.recordUiScreen("s-capture")
        sessionManager.recordUiScene(activeSceneIndex)
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        cameraRecorder.unbind()
        showOverlay(OverlayState.NONE)
        dispatchWebCallback(
            "(function(){var cb=window.VitrineNativeCallback; if(!cb||typeof cb.goToSceneGuide!=='function') return 'missing'; cb.goToSceneGuide($sceneIndex); return 'done';})()",
            3
        )
    }

    private fun launchRealMontageRender(hostRequestId: String? = null) {
        if (hostRequestId != null) {
            this.hostRenderRequestId = hostRequestId
            hostRenderProgress = -1
        }
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        cameraRecorder.unbind()
        showOverlay(OverlayState.RENDERING)
        // Only while a video is really being created: released on success, failure and exit.
        rootContainer.keepScreenOn = true
        rndStayTitle.text = if (fr()) "Attention" else "Careful"
        rndStayText.text = if (fr()) "N’éteins pas ton écran et ne sors pas de l’application pendant la création de la vidéo."
            else "Don’t turn off your screen or leave the app while your video is being created."
        rndStayAlert.visibility = View.VISIBLE

        val selectedTemplate = sessionManager.templateId
        val selectedTemplateName = TemplateCatalogue.displayName(selectedTemplate, fr())
        rndTitle.text = if (fr()) "Montage automatique : $selectedTemplateName" else "Automatic editing: $selectedTemplateName"
        rndPercentText.text = ""
        rndProgressRing.setProgress(-1)
        rndStageText.text = if (fr()) "Préparation de tes 4 scènes..." else "Preparing your 4 scenes..."
        rndErrorBox.visibility = View.GONE
        rndQuitBtn.text = if (fr()) "Quitter" else "Leave"

        ioExec.execute {
            try {
                val pkg = loadedPackage?.takeIf {
                    it.templateId == sessionManager.templateId ||
                        it.acceptsSessionTemplateId(sessionManager.templateId)
                } ?: TemplatePackageRepository.ensureLoaded(applicationContext, sessionManager.templateId).also {
                        loadedPackage = it
                    }
                val verifiedInputs = sessionManager.buildVerifiedRenderInputs(pkg)
                val renderSessionId = verifiedInputs.creationId
                recordLocalEvent("render.requested", attributes = creationDetails(renderSessionId, selectedTemplate))

                // Keep the canonical result in internal app-private storage. It remains
                // available for offline preview and across app updates, and is not indexed
                // in MediaStore or exposed until an explicit export/share action.
                val outDir = File(File(activityFilesDir, "vitrine_exports"), renderSessionId)
                    .apply { mkdirs() }
                val rotationDb = File(activityFilesDir, "vitrine_music_rotation.db")
                // The coordinator scans only verified real packages. This does not add a UI
                // choice; it supplies the founder-locked source inventory while the engine adds
                // its separate source-controlled internal recipe and still fails closed if the
                // effective 12-profile coverage cannot be proven.
                val rotationPackages = TemplatePackageRepository.ensureAllRotationPackages(applicationContext)

                val engine = VitrineRenderEngine(applicationContext).also { renderEngine = it }
                val outcome = engine.renderPackage(
                    pkg = pkg,
                    sessionId = renderSessionId,
                    responses = verifiedInputs.responses,
                    captures = verifiedInputs.descriptors,
                    outputDir = outDir,
                    rotationDbFile = rotationDb,
                    visitedScreens = (1..12).toList(),
                    rejectedPreviousSessionIds = verifiedInputs.rejectedPreviousSessionIds,
                    rejectedPreviousCaptureSha256s = verifiedInputs.rejectedPreviousCaptureSha256s,
                    targetTemplateId = selectedTemplate,
                    requestId = hostRequestId ?: UUID.randomUUID().toString(),
                    rotationPackages = rotationPackages,
                    listener = object : RenderListener {
                        override fun onProgress(progress: RenderProgress) {
                            // The engine's stage text is diagnostic; the merchant gets
                            // the same progress in commercial words.
                            val visiblePercent = progress.percent.coerceIn(0, 99)
                            android.util.Log.d("VitrineRender", "${progress.stage} ${progress.percent}% ${progress.message}")
                            hostRequestId?.let { sendHostRenderProgress(it, visiblePercent) }
                            runOnUiThread {
                                rndPercentText.text = "${visiblePercent}%"
                                rndProgressRing.setProgress(visiblePercent)
                                rndStageText.text = merchantRenderStage(progress.copy(percent = visiblePercent))
                            }
                        }

                        override fun onCompleted(result: RenderOutcome.Success) {
                            val mp4File = File(result.result.outputPath)
                            // A completed render is stored privately only. The user's later
                            // explicit Save action is the sole route to MediaStore.
                            val privateLocation = "private:${mp4File.absolutePath}"
                            runCatching { latestPrivateVideoStore.record(mp4File, renderSessionId, sessionManager.templateId) }
                                .onFailure { android.util.Log.e("VitrineResult", "Could not persist latest-result pointer; MP4 remains in private session storage", it) }
                            lastRenderedMp4 = mp4File
                            lastRenderedCreationId = renderSessionId
                            // Confirmed Media3 success + verified MP4 + durable app-private file:
                            // close the capture session but retain the final video for offline use.
                            val completedCreationId = sessionManager.onRenderSucceededAndVerified(mp4File, privateLocation)
                            recordLocalEvent(
                                "video.rendered",
                                attributes = creationDetails(completedCreationId, selectedTemplate),
                                dedupeKey = completedCreationId
                            )
                            lastRenderedCreationId = completedCreationId
                            val completedVideoId = hostRequestId?.let { sendHostRenderReady(it, result, mp4File, completedCreationId) }
                            runOnUiThread {
                                if (hostRequestId != null && completedVideoId != null) {
                                    showFinalResult(result, mp4File, hostRequestId, completedVideoId, completedCreationId)
                                } else {
                                    showFinalResult(result, mp4File, creationId = completedCreationId)
                                }
                            }
                        }

                        override fun onFailed(error: RenderOutcome.Failure) {
                            sessionManager.onRenderFailed()
                            recordLocalEvent("render.failed", attributes = creationDetails(renderSessionId, selectedTemplate))
                            hostRequestId?.let { sendHostRenderError(it, error.error.message) }
                            runOnUiThread {
                                // Internal stage/code stays in the diagnostics log.
                                android.util.Log.e(
                                    "VitrineRender",
                                    "[${error.error.stage}/${error.error.code}] ${error.error.message}; errorCode=${error.error.errorCode}; causeClass=${error.error.causeClass}; causeChain=${error.error.causeChain}"
                                )
                                showRenderError(error.error.message)
                            }
                        }
                    }
                )
                if (outcome is RenderOutcome.Failure && rndErrorBox.visibility != View.VISIBLE) {
                    sessionManager.onRenderFailed()
                    hostRequestId?.let { sendHostRenderError(it, outcome.error.message) }
                    runOnUiThread {
                        android.util.Log.e(
                            "VitrineRender",
                            "[${outcome.error.stage}/${outcome.error.code}] ${outcome.error.message}; errorCode=${outcome.error.errorCode}; causeClass=${outcome.error.causeClass}; causeChain=${outcome.error.causeChain}"
                        )
                        showRenderError(outcome.error.message)
                    }
                }
            } catch (e: RealSessionViolationException) {
                sessionManager.onRenderFailed()
                recordLocalEvent("render.failed", attributes = creationDetails(templateId = selectedTemplate))
                hostRequestId?.let { sendHostRenderError(it, e.message.orEmpty()) }
                runOnUiThread {
                    android.util.Log.e("VitrineRender", "[${e.code}] ${e.message}")
                    showRenderError(e.message.orEmpty())
                }
            } catch (t: Throwable) {
                sessionManager.onRenderFailed()
                recordLocalEvent("render.failed", attributes = creationDetails(templateId = selectedTemplate))
                hostRequestId?.let { sendHostRenderError(it, t.message ?: "Rendering failed") }
                runOnUiThread {
                    android.util.Log.e("VitrineRender", "unexpected render failure", t)
                    showRenderError(
                        t.message ?: if (fr()) "Ton montage est en pause." else "Your editing is paused."
                    )
                }
            }
        }
    }

    /** Merchant wording for a render stage; engine strings stay in the log. */
    private fun merchantRenderStage(progress: RenderProgress): String {
        val percent = progress.percent
        return when {
            percent >= 96 -> if (fr()) "Dernières finitions..." else "Finishing touches..."
            percent >= 60 -> if (fr()) "Création de ta vidéo ($percent%)" else "Creating your video ($percent%)"
            percent >= 15 -> if (fr()) "Assemblage de tes 4 scènes ($percent%)" else "Putting your 4 scenes together ($percent%)"
            else -> if (fr()) "Préparation de ta vidéo ($percent%)" else "Preparing your video ($percent%)"
        }
    }

    /** Neutral merchant-facing music label; never a technical template name. */
    private fun defaultMusicCredit(): String =
        if (fr()) "Musique de ta publicité" else "Music in your ad"

    private fun refreshFinalCreditLabel() {
        // The official result page owns the visible credit label.
        notifyWebEntitlements()
    }

    /**
     * Sortie de l'écran d'erreur interne (§19) : aucun bouton de réessai pour le
     * commerçant. Les 4 scènes validées sont gardées ; quitter ramène à la
     * vérification de la scène 4, d'où le parcours reprend normalement.
     */
    private fun onRenderErrorQuitClick() {
        if (overlayState == OverlayState.RENDERING) {
            rootContainer.keepScreenOn = false
            showOverlay(OverlayState.NONE)
            resumeCurrentJourney()
        }
    }

    private fun showRenderError(details: String) {
        rndStageText.text = if (fr()) "Ton montage est en pause." else "Your editing is paused."
        // The technical reason stays in the log; the merchant only needs to know that nothing is lost.
        android.util.Log.e("VitrineRender", "render_error $details")
        rndErrorDetails.text = if (fr()) "Tes 4 scènes et tes réponses sont gardées. Quitte cet écran, puis reprends ton parcours quand tu es prêt."
            else "Your 4 scenes and your answers are kept. Leave this screen, then resume your journey when you are ready."
        rndErrorBox.visibility = View.VISIBLE
        rndStayAlert.visibility = View.GONE
        renderOverlay.visibility = View.VISIBLE
        rootContainer.keepScreenOn = false
    }

    /**
     * Opens the official Lot 17 result page after native Media3/PostRenderVerifier
     * success. The page remains the only visible result UI; the private MP4 is
     * exposed to that page through the app-owned FileProvider URI.
     */
    private fun showFinalResult(
        success: RenderOutcome.Success,
        mp4File: File,
        hostRequestId: String? = null,
        hostVideoId: String? = null,
        creationId: String? = null
    ) {
        try {
            val videoUri = webVideoUri(mp4File) ?: error("Could not create a private preview URI")
            val resultCreationId = creationId ?: outputCreationId(mp4File)
            val videoId = hostVideoId ?: outputVideoId(mp4File)
            val payload = JSONObject().apply {
                put("requestId", hostRequestId ?: JSONObject.NULL)
                put("creationId", resultCreationId)
                put("videoId", videoId)
                put("videoUri", videoUri.toString())
                put("videoUrl", videoUri.toString())
                put("duration", success.report.durationSec)
                put("aspectRatio", if (success.report.height > 0) "${success.report.width}:${success.report.height}" else "9:16")
                put("credits", localTestEntitlements.snapshot().creditsRemaining)
                put("musicCredit", success.result.musicCredit ?: "")
            }
            showOverlay(OverlayState.NONE)
            val quoted = JSONObject.quote(payload.toString())
            showFinalResultWithRetry(quoted, 6)
        } catch (failure: Throwable) {
            android.util.Log.e("VitrineResult", "Could not expose verified MP4 to the official result page", failure)
            showOverlay(OverlayState.RENDERING)
            showRenderError(if (fr()) {
                "La vidéo a été créée mais sa prévisualisation n'a pas pu être ouverte."
            } else {
                "The video was created but its preview could not be opened."
            })
        }
    }

    /**
     * Appelle le pont Web avec accusé de réception : si la page n'est pas encore
     * chargée (par ex. WebView recréé après la mort du renderer), le même appel
     * est réessayé jusqu'à acquittement, au lieu d'être perdu en silence.
     */
    private fun dispatchWebCallback(js: String, attemptsLeft: Int) {
        if (!::webView.isInitialized) return
        webView.evaluateJavascript(js) { res ->
            val ok = res?.trim()?.trim('"') == "done"
            if (!ok && attemptsLeft > 0) {
                mainHandler.postDelayed({ dispatchWebCallback(js, attemptsLeft - 1) }, 700L)
            }
        }
    }

    /** Même acquittement pour le résultat final : le pont répond true seulement quand l'écran résultat est ouvert. */
    private fun showFinalResultWithRetry(quotedPayload: String, attemptsLeft: Int) {
        if (!::webView.isInitialized) return
        val js = "window.VitrineNativeCallback && window.VitrineNativeCallback.showFinalResult($quotedPayload);"
        webView.evaluateJavascript(js) { res ->
            val ok = res?.trim()?.trim('"') == "true"
            if (!ok && attemptsLeft > 0) {
                mainHandler.postDelayed({ showFinalResultWithRetry(quotedPayload, attemptsLeft - 1) }, 700L)
            }
        }
    }

    /** Kept on the phone only: nothing is sent anywhere. */
    private fun recordLocalEvent(
        eventType: String,
        operationId: String? = null,
        attributes: Map<String, String> = emptyMap(),
        dedupeKey: String? = operationId
    ) = foundations.record(eventType, operationId, attributes, dedupeKey) {
        android.util.Log.w("VitrineLocalEvents", "Could not record local event '$eventType'", it)
    }

    private fun creationDetails(
        creationId: String = sessionManager.creationId,
        templateId: String = sessionManager.templateId
    ): Map<String, String> = mapOf("creation_id" to creationId, "template_id" to templateId)

    private fun recordTemplateSelected() = recordLocalEvent(
        "template.selected",
        attributes = creationDetails(),
        dedupeKey = "${sessionManager.creationId}|${sessionManager.templateId}"
    )

    private fun appVersionName(): String =
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull() ?: "unknown"

    private fun failOutputOperation(operationId: String) {
        runCatching { localTestEntitlements.finishOperation(operationId, success = false) }
            .onFailure { android.util.Log.w("VitrineOutput", "Could not release failed operation reservation", it) }
        recordLocalEvent("output.operation_failed", operationId)
    }

    /** Stable private identity for the rendered result; output destination is not part of identity. */
    private fun outputCreationId(source: File): String {
        val sameLastRender = lastRenderedMp4 != null &&
            runCatching { lastRenderedMp4!!.canonicalFile == source.canonicalFile }.getOrDefault(false)
        val indexed = runCatching { latestPrivateVideoStore.latest() }.getOrNull()
        val known = if (sameLastRender) lastRenderedCreationId else null
        return known?.takeIf { CREATION_ID_PATTERN.matches(it) }
            ?: indexed?.takeIf { runCatching { it.file.canonicalFile == source.canonicalFile }.getOrDefault(false) }
                ?.sessionId?.takeIf { CREATION_ID_PATTERN.matches(it) }
            ?: source.parentFile?.name?.takeIf { CREATION_ID_PATTERN.matches(it) }
            ?: UUID.nameUUIDFromBytes("creation:${source.canonicalPath}".toByteArray(Charsets.UTF_8)).toString()
    }

    private fun outputVideoId(source: File): String =
        UUID.nameUUIDFromBytes("${outputCreationId(source)}:final".toByteArray(Charsets.UTF_8)).toString()

    private fun countStreamBytes(input: java.io.InputStream): Long {
        val buffer = ByteArray(32 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) return total
            if (read > 0) total += read
        }
    }

    private fun hasValidatedNetwork(): Boolean = connectivity.isOnline()

    /** Support button of the sector screen. The link comes from the phone's own copy, never from the page. */
    private fun requestSupportContact() {
        Thread({
            val result = runCatching { supportDesk.contact() }.getOrDefault(SupportResult.Unavailable)
            mainHandler.post {
                val status = when (result) {
                    is SupportResult.Open -> if (openSupport(result.link)) "opened" else "unavailable"
                    SupportResult.Offline -> "offline"
                    SupportResult.Unavailable -> "unavailable"
                }
                webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.onSupportResult('$status');", null)
            }
        }, "vitrine-support").apply { isDaemon = true }.start()
    }

    private fun openSupport(link: SupportLink): Boolean {
        if (!activityResumed) return false
        val action = when (link.kind) {
            SupportKind.PHONE -> Intent.ACTION_DIAL
            SupportKind.EMAIL -> Intent.ACTION_SENDTO
            SupportKind.WHATSAPP, SupportKind.LINK -> Intent.ACTION_VIEW
        }
        return runCatching { startActivity(Intent(action, Uri.parse(link.url))) }.isSuccess
    }

    private fun isCandidateTestBuild(): Boolean =
        (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private fun entitlementJson(): JSONObject {
        val snapshot = localTestEntitlements.snapshot()
        return JSONObject().apply {
            put("creditsRemaining", snapshot.creditsRemaining)
            put("pass", snapshot.pass ?: JSONObject.NULL)
            put("expiredPass", snapshot.expiredPass ?: JSONObject.NULL)
            put("passExpiresAtSimulatedMs", snapshot.passExpiresAtSimulatedMs)
            put("simulatedNowMs", snapshot.simulatedNowMs)
            put("expressOperationsRemaining", snapshot.expressOperationsRemaining)
            put("testOnly", true)
            put("clockAcceleration", 60)
        }
    }

    private fun notifyWebOutputResult(status: String, extra: JSONObject = JSONObject()) {
        // The paid-Pass-ended screen follows a paid Pass only; the free videos lead to the subscription screen.
        val shownStatus = if (status == "no_credit" && localTestEntitlements.snapshot().expiredPass != null) {
            "paid_pass_expired"
        } else {
            status
        }
        // A blocked tap is only a fact in the journal: it is never replayed later.
        if (status == "offline" || status == "no_credit") {
            recordLocalEvent(
                "output.blocked",
                lastOutputOperationId,
                mapOf("reason" to status) + lastRenderedMp4?.let { mapOf("video_id" to outputVideoId(it)) }.orEmpty()
            )
        }
        val result = JSONObject(extra.toString()).apply {
            put("status", shownStatus)
            val output = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
            val creationId = output?.let { outputCreationId(it) }
            put("creationId", creationId ?: JSONObject.NULL)
            put("videoId", output?.let { outputVideoId(it) } ?: JSONObject.NULL)
            put("operationId", lastOutputOperationId ?: JSONObject.NULL)
            put("entitlement", entitlementJson())
            put("returnScreen", currentWebScreenId)
        }
        if (::webView.isInitialized) {
            val quoted = JSONObject.quote(result.toString())
            webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.onOutputResult($quoted);", null)
        }
    }

    private fun notifyWebEntitlements() {
        if (::webView.isInitialized) {
            val quoted = JSONObject.quote(entitlementJson().toString())
            webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.onEntitlementChanged($quoted);", null)
        }
    }

    private fun validHostRequestId(value: String): Boolean =
        value.isNotBlank() && value.length <= 256 && value.matches(Regex("[A-Za-z0-9._:-]+"))

    private fun validHostVideoId(value: String): Boolean =
        value.isNotBlank() && value.length <= 256 && value.matches(Regex("[A-Za-z0-9._:-]+"))

    private fun sendHostCallback(callback: String, payload: JSONObject) {
        val deliver = {
            if (::webView.isInitialized) {
                // callback is selected only from this class; payload is serialized by
                // JSONObject, never interpolated from a page-provided script.
                webView.evaluateJavascript(
                    "window.vitrineParcours && typeof window.vitrineParcours.$callback === 'function' && window.vitrineParcours.$callback(${payload});",
                    null
                )
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) deliver() else mainHandler.post { deliver() }
    }

    private fun rememberHostTerminal(requestId: String, callback: String, payload: JSONObject) {
        if (!validHostRequestId(requestId)) return
        hostTerminalResponses[requestId] = HostTerminalResponse(callback, payload.toString())
        while (hostTerminalResponses.size > 96) {
            hostTerminalResponses.remove(hostTerminalResponses.keys.firstOrNull())
        }
    }

    private fun replayHostTerminal(
        requestId: String,
        callback: String,
        action: String? = null,
        scene: Int? = null,
        videoId: String? = null
    ): Boolean {
        val response = hostTerminalResponses[requestId] ?: return false
        if (response.callback != callback) return false
        val payload = runCatching { JSONObject(response.payload) }.getOrNull() ?: return false
        if (action != null && payload.optString("action") != action) return false
        if (scene != null && payload.optInt("scene", -1) != scene) return false
        if (videoId != null && payload.optString("videoId") != videoId) return false
        runCatching { sendHostCallback(response.callback, payload) }
        return true
    }

    private fun captureVideoId(take: CapturedSceneTake): String =
        "capture-${sessionManager.creationId}-${take.sceneId}-${take.sha256.take(16)}"

    private fun privateContentUri(file: File): Uri? = runCatching {
        FileProvider.getUriForFile(this, "$packageName.fileprovider", file).also { uri ->
            // WebView may read through its renderer process; grant only this
            // app's package the read capability for this specific app-owned URI.
            grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }.getOrNull()

    /**
     * HTTPS-local URL of a user video for the WebView <video> elements (final
     * result and filmed-scene previews). AssetWebViewClient serves the file
     * itself with byte ranges, exactly like the guide voices: a <video> element
     * does not read the FileProvider content:// URIs kept for the share Intent.
     */
    private fun webVideoUri(file: File): Uri? {
        val canonical = runCatching { file.canonicalFile }.getOrNull() ?: return null
        val roots = listOf(
            "exports" to File(filesDir, "vitrine_exports"),
            "captures" to File(filesDir, "captures")
        )
        for ((key, root) in roots) {
            val rootCanonical = runCatching { root.canonicalFile }.getOrNull() ?: continue
            val prefix = rootCanonical.path + File.separator
            if (canonical.path.startsWith(prefix)) {
                val encoded = canonical.path.removePrefix(prefix)
                    .split(File.separatorChar)
                    .joinToString("/") { Uri.encode(it) }
                return Uri.parse(
                    "https://${AssetWebViewClient.HOST}${AssetWebViewClient.LOCAL_MEDIA_PREFIX}$key/$encoded"
                )
            }
        }
        return null
    }

    private fun sendHostCaptureResponse(
        request: HostCaptureRequest,
        status: String,
        take: CapturedSceneTake? = null,
        message: String? = null
    ) {
        if (status !in setOf("success", "error", "cancelled")) return
        val payload = JSONObject().apply {
            put("requestId", request.requestId)
            put("creationId", sessionManager.creationId)
            put("scene", request.scene)
            put("status", status)
            if (take != null) {
                val file = File(take.filePath)
                val uri = webVideoUri(file)
                if (uri != null && file.isFile && file.length() > 0L) {
                    put("videoId", captureVideoId(take))
                    put("videoUri", uri.toString())
                    put("duration", take.durationUs / 1_000_000.0)
                    if (take.width > 0 && take.height > 0) put("aspectRatio", "${take.width}:${take.height}")
                } else {
                    put("status", "error")
                }
            }
            if (!message.isNullOrBlank()) put("errorMessage", message.take(300))
        }
        val actualStatus = payload.optString("status", status)
        payload.put("status", actualStatus)
        rememberHostTerminal(request.requestId, "receiveCapture", payload)
        sendHostCallback("receiveCapture", payload)
        if (hostCaptureRequest?.requestId == request.requestId) hostCaptureRequest = null
    }

    private fun completeHostCapture(take: CapturedSceneTake) {
        val request = hostCaptureRequest ?: return
        if (request.scene != take.sceneIndex + 1) return
        sendHostCaptureResponse(request, "success", take)
    }

    private fun cancelHostCapture(message: String? = null) {
        val request = hostCaptureRequest ?: return
        sendHostCaptureResponse(request, "cancelled", message = message)
    }

    private fun actualCaptureVideoIds(): Map<Int, String> =
        sessionManager.progression.allValidatedTakes().associate { it.sceneIndex + 1 to captureVideoId(it) }

    private fun sendTestLotStatus(status: String, extra: JSONObject = JSONObject()) {
        val payload = JSONObject.quote(extra.put("status", status).toString())
        mainHandler.post {
            webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.onTestLot($payload);", null)
        }
    }

    /** TEST_ONLY: on the way to the editing, copies the four filmed scenes aside. Nothing in the creation changes. */
    private fun saveTestLot() {
        if (!isCandidateTestBuild()) return
        val takes = (0..3).mapNotNull { sessionManager.progression.getReviewableTake(it) }
        ioExec.execute {
            runCatching { testSceneLot.save(takes) }
                .onSuccess { sendTestLotStatus("saved") }
                .onFailure {
                    android.util.Log.e("VitrineTestLot", "Could not keep the scenes", it)
                    sendTestLotStatus("error")
                }
        }
    }

    /** TEST_ONLY: the kept scenes become those of this creation; the page then asks for the usual render. */
    private fun useTestLot() {
        if (!isCandidateTestBuild() || overlayState != OverlayState.NONE) return
        val templateId = sessionManager.templateId
        ioExec.execute {
            runCatching {
                val lot = testSceneLot.load()
                check(lot.isNotEmpty()) { "No kept scenes" }
                val pkg = TemplatePackageRepository.ensureLoaded(applicationContext, templateId)
                check(sessionManager.templateId == templateId) { "The template changed" }
                loadedPackage = pkg
                synchronized(sessionManager) {
                    sessionManager.configureForPackage(pkg)
                    val short = sessionManager.progression.firstTooShort(lot)
                    if (short != null) {
                        sendTestLotStatus("short", JSONObject().put("scene", short.first.sceneIndex + 1).put("seconds", short.second))
                    } else {
                        check(sessionManager.installTestLot(lot)) { "The kept scenes are not usable" }
                        sendTestLotStatus("ready", JSONObject().apply {
                            put("creationId", sessionManager.creationId)
                            put("captures", knownCapturesJson())
                        })
                    }
                }
            }.onFailure {
                android.util.Log.e("VitrineTestLot", "Could not use the kept scenes", it)
                sendTestLotStatus("error")
            }
        }
    }

    private fun processHostCameraRequest(payload: JSONObject) {
        val requestId = payload.optString("requestId", "")
        val requestedCreationId = payload.optString("creationId", "")
        val scene = payload.optInt("scene", 0)
        if (!validHostRequestId(requestId) || scene !in 1..4 ||
            (requestedCreationId.isNotBlank() && requestedCreationId != sessionManager.creationId)) return
        if (replayHostTerminal(requestId, "receiveCapture", scene = scene)) return
        val active = hostCaptureRequest
        if (active != null) {
            if (active.requestId == requestId && active.scene == scene) return
            sendHostCaptureResponse(
                HostCaptureRequest(requestId, scene),
                "error",
                message = if (fr()) "Une autre prise est déjà en cours." else "Another capture is already active."
            )
            return
        }
        if (!sessionManager.progression.canOpenSceneCamera(scene - 1)) {
            sendHostCaptureResponse(
                HostCaptureRequest(requestId, scene),
                "error",
                message = if (fr()) "Cette scène n’est pas encore disponible." else "This scene is not available yet."
            )
            return
        }
        hostCaptureRequest = HostCaptureRequest(requestId, scene)
        try {
            if (overlayState == OverlayState.CAMERA && activeSceneIndex == scene - 1 && !isRecordingNow) {
                // The camera is already visible after a user cancellation; the new
                // correlated request only arms the next real CameraX attempt.
                onCameraActionClick()
            } else {
                openSceneCamera(scene - 1)
            }
        } catch (failure: Throwable) {
            sendHostCaptureResponse(hostCaptureRequest!!, "error", message = failure.message)
        }
    }

    private fun processHostRenderRequest(payload: JSONObject) {
        val requestId = payload.optString("requestId", "")
        val requestedCreationId = payload.optString("creationId", "")
        if (!validHostRequestId(requestId) ||
            (requestedCreationId.isNotBlank() && requestedCreationId != sessionManager.creationId)) return
        if (replayHostTerminal(requestId, "receiveRender")) return
        val active = hostRenderRequestId
        if (active != null) {
            if (active == requestId) return
            sendHostRenderError(requestId, if (fr()) "Un autre montage est déjà en cours." else "Another render is already active.")
            return
        }
        if (!sessionManager.progression.isAllScenesValidated()) {
            sendHostRenderError(requestId, if (fr()) "Les quatre scènes doivent être validées." else "All four scenes must be validated.")
            return
        }
        val expected = actualCaptureVideoIds()
        val scenes = payload.optJSONArray("scenes")
        if (scenes == null || scenes.length() != 4 || (1..4).any { scene ->
                val item = scenes.optJSONObject(scene - 1)
                item == null || item.optInt("scene", 0) != scene || item.optString("videoId", "") != expected[scene]
            }) {
            sendHostRenderError(requestId, if (fr()) "Les prises ne correspondent pas à la session native." else "The captures do not match the native session.")
            return
        }
        hostRenderRequestId = requestId
        hostRenderProgress = -1
        // Le compteur démarre à 0 % dès l'acceptation, puis suit le moteur.
        sendHostRenderProgress(requestId, 0)
        try {
            launchRealMontageRender(requestId)
        } catch (failure: Throwable) {
            sendHostRenderError(requestId, failure.message ?: "Render could not start")
        }
    }

    private fun sendHostRenderProgress(requestId: String, progress: Int) {
        val deliver = {
            val visibleProgress = progress.coerceIn(0, 99)
            if (hostRenderRequestId == requestId && visibleProgress >= hostRenderProgress) {
                hostRenderProgress = visibleProgress
                sendHostCallback("receiveRender", JSONObject().apply {
                    put("requestId", requestId)
                    put("creationId", sessionManager.creationId)
                    put("renderStatus", "rendering")
                    put("progress", hostRenderProgress)
                })
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) deliver() else mainHandler.post { deliver() }
    }

    private fun sendHostRenderError(requestId: String, message: String) {
        if (!validHostRequestId(requestId)) return
        val deliver = {
            val payload = JSONObject().apply {
                put("requestId", requestId)
                put("creationId", sessionManager.creationId)
                put("renderStatus", "error")
                put("errorMessage", message.take(300))
            }
            rememberHostTerminal(requestId, "receiveRender", payload)
            sendHostCallback("receiveRender", payload)
            if (hostRenderRequestId == requestId) {
                hostRenderRequestId = null
                hostRenderProgress = -1
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) deliver() else mainHandler.post { deliver() }
    }

    private fun sendHostRenderReady(
        requestId: String,
        success: RenderOutcome.Success,
        file: File,
        creationId: String
    ): String? {
        val uri = webVideoUri(file) ?: run {
            sendHostRenderError(requestId, if (fr()) "La vidéo rendue n’est pas lisible." else "The rendered video is not readable.")
            return null
        }
        val videoId = outputVideoId(file)
        if (!validHostVideoId(videoId)) {
            sendHostRenderError(requestId, if (fr()) "Identifiant vidéo invalide." else "Invalid video identifier.")
            return null
        }
        val payload = JSONObject().apply {
            put("requestId", requestId)
            put("creationId", creationId)
            put("renderStatus", "ready")
            put("videoId", videoId)
            put("videoUri", uri.toString())
            put("duration", success.report.durationSec)
            put("aspectRatio", if (success.report.height > 0) "${success.report.width}:${success.report.height}" else "9:16")
        }
        val deliver = {
            rememberHostTerminal(requestId, "receiveRender", payload)
            sendHostCallback("receiveRender", payload)
            if (hostRenderRequestId == requestId) {
                hostRenderRequestId = null
                hostRenderProgress = -1
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) deliver() else mainHandler.post { deliver() }
        return videoId
    }

    private fun sendHostActionResponse(request: HostActionRequest, status: String) {
        if (status !in setOf("success", "error")) return
        val operationId = hostOperationIds[request.requestId]
        val payload = JSONObject().apply {
            put("requestId", request.requestId)
            put("creationId", request.creationId)
            put("action", if (request.action == "share.whatsapp") "share" else "save")
            put("videoId", request.videoId)
            put("operationId", operationId ?: JSONObject.NULL)
            put("status", status)
        }
        rememberHostTerminal(request.requestId, "receiveAction", payload)
        sendHostCallback("receiveAction", payload)
        if (hostShareRequest?.requestId == request.requestId) hostShareRequest = null
        if (hostSaveRequest?.requestId == request.requestId) hostSaveRequest = null
        hostOperationIds.remove(request.requestId)
    }

    private fun sendHostActionPending(request: HostActionRequest) {
        sendHostCallback("receiveAction", JSONObject().apply {
            put("requestId", request.requestId)
            put("creationId", request.creationId)
            put("action", if (request.action == "share.whatsapp") "share" else "save")
            put("videoId", request.videoId)
            put("operationId", hostOperationIds[request.requestId] ?: JSONObject.NULL)
            put("status", "pending")
        })
    }

    private fun processHostActionRequest(action: String, payload: JSONObject) {
        val requestId = payload.optString("requestId", "")
        val videoId = payload.optString("videoId", "")
        val requestedCreationId = payload.optString("creationId", "")
        if (!validHostRequestId(requestId) || !validHostVideoId(videoId) ||
            (requestedCreationId.isNotBlank() && !CREATION_ID_PATTERN.matches(requestedCreationId))) return
        val callbackAction = if (action == "share.whatsapp") "share" else "save"
        if (replayHostTerminal(requestId, "receiveAction", callbackAction, videoId = videoId)) return
        val creationId = requestedCreationId.takeIf { it.isNotBlank() }
            ?: lastRenderedMp4?.let { outputCreationId(it) }
            ?: return
        if (!CREATION_ID_PATTERN.matches(creationId)) {
            sendHostActionResponse(HostActionRequest(requestId, action, creationId, videoId), "error")
            return
        }
        val request = HostActionRequest(requestId, action, creationId, videoId)
        val current = if (action == "share.whatsapp") hostShareRequest else hostSaveRequest
        if (current != null) {
            if (current == request) return
            sendHostActionResponse(request, "error")
            return
        }
        val source = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
        if (source == null || outputVideoId(source) != videoId ||
            (lastRenderedCreationId != null && creationId != lastRenderedCreationId)) {
            sendHostActionResponse(request, "error")
            return
        }
        if (action == "share.whatsapp") {
            hostShareRequest = request
            requestVideoShareForHost(request)
        } else {
            hostSaveRequest = request
            requestVideoSaveForHost(request)
        }
    }

    private fun sendHostPaymentResponse(requestId: String, status: String) {
        if (status !in setOf("success", "error", "cancelled")) return
        val payload = JSONObject().apply {
            put("requestId", requestId)
            put("creationId", hostPaymentCreationId ?: sessionManager.creationId)
            put("operationId", hostPaymentOperationId ?: JSONObject.NULL)
            put("testOnly", true)
            put("status", status)
        }
        rememberHostTerminal(requestId, "receivePayment", payload)
        sendHostCallback("receivePayment", payload)
        if (hostPaymentRequestId == requestId) {
            hostPaymentRequestId = null
            hostPaymentCreationId = null
            hostPaymentOperationId = null
            hostPaymentPass = null
        }
    }

    private fun processHostPaymentRequest(payload: JSONObject) {
        val requestId = payload.optString("requestId", "")
        val requestedCreationId = payload.optString("creationId", "")
        val pass = payload.optString("pass", "")
        val acceptedCreationId = requestedCreationId.takeIf { it.isNotBlank() }
            ?: lastRenderedCreationId
            ?: sessionManager.creationId
        val creationMatchesKnownState = acceptedCreationId == sessionManager.creationId ||
            acceptedCreationId == lastRenderedCreationId
        if (!validHostRequestId(requestId) || pass !in setOf("express", "pro") ||
            !CREATION_ID_PATTERN.matches(acceptedCreationId) || !creationMatchesKnownState) return
        if (!isCandidateTestBuild()) {
            hostPaymentCreationId = acceptedCreationId
            sendHostPaymentResponse(requestId, "error")
            hostPaymentCreationId = null
            return
        }
        if (replayHostTerminal(requestId, "receivePayment")) return
        if (hostPaymentRequestId != null) {
            if (hostPaymentRequestId == requestId) return
            sendHostPaymentResponse(requestId, "error")
            return
        }
        hostPaymentRequestId = requestId
        hostPaymentCreationId = acceptedCreationId
        hostPaymentOperationId = UUID.randomUUID().toString()
        hostPaymentPass = pass
        runCatching {
            localTestEntitlements.activatePass(pass)
            recordLocalEvent("test.pass_activated", hostPaymentOperationId, mapOf("pass" to pass))
            notifyWebEntitlements()
            sendHostPaymentResponse(requestId, "success")
        }.onFailure {
            sendHostPaymentResponse(requestId, "error")
        }
    }

    private fun processHostRequest(raw: String) {
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return
        if (root.optInt("version", -1) != 1) return
        val action = root.optString("action", "")
        val payload = root.optJSONObject("payload") ?: return
        when (action) {
            "camera.open" -> processHostCameraRequest(payload)
            "render.prepare" -> processHostRenderRequest(payload)
            "share.whatsapp", "export.save" -> processHostActionRequest(action, payload)
            "payment.request" -> processHostPaymentRequest(payload)
            else -> Unit
        }
    }

    private fun requestVideoSave() = requestVideoSaveForHost(null)

    private fun rejectHostOutput(hostRequest: HostActionRequest?) {
        hostRequest?.let { sendHostActionResponse(it, "error") }
    }

    /**
     * After a verified save, or the return from a share where an app was chosen. The video, the scenes and the
     * final preview all stay: only "Recommencer gratuitement" ends the journey.
     */
    private fun completeOutput(operationId: String) {
        refreshFinalCreditLabel()
        notifyWebEntitlements()
        recordLocalEvent("output.accepted", operationId)
    }

    private fun finishOffline(operationId: String) {
        localTestEntitlements.finishOperation(operationId, success = false)
    }

    private fun requestVideoSaveForHost(hostRequest: HostActionRequest?) {
        if (pendingSaveOperationId != null) {
            hostRequest?.let { sendHostActionResponse(it, "error") }
            return
        }
        val source = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
        if (source == null) {
            hostRequest?.let { sendHostActionResponse(it, "error") }
            notifyWebOutputResult("failed")
            return
        }
        val sourceVideoId = outputVideoId(source)
        if (hostRequest != null && hostRequest.videoId != sourceVideoId) {
            sendHostActionResponse(hostRequest, "error")
            return
        }
        val operationId = UUID.randomUUID().toString()
        lastOutputOperationId = operationId
        if (hostRequest != null) hostOperationIds[hostRequest.requestId] = operationId
        val reservation = localTestEntitlements.beginOutput(operationId, sourceVideoId)
        if (reservation.status == "no_credit") { rejectHostOutput(hostRequest); notifyWebOutputResult("no_credit"); return }
        if (reservation.status != "reserved") { rejectHostOutput(hostRequest); notifyWebOutputResult("failed"); return }
        if (!hasValidatedNetwork()) { finishOffline(operationId); rejectHostOutput(hostRequest); notifyWebOutputResult("offline"); return }
        if (hostRequest != null) sendHostActionPending(hostRequest)
        pendingSaveOperationId = operationId
        recordLocalEvent("video.save_requested", operationId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { ioExec.execute { saveVideoToMediaStore(source, operationId) } }
                .onFailure {
                    pendingSaveOperationId = null
                    failOutputOperation(operationId)
                    hostRequest?.let { sendHostActionResponse(it, "error") }
                    notifyWebOutputResult("failed")
                }
        } else {
            pendingLegacySaveOperationId = operationId
            runCatching { createDocumentLauncher.launch("Vitrine_Video_${System.currentTimeMillis()}.mp4") }
                .onFailure {
                    pendingLegacySaveOperationId = null
                    pendingSaveOperationId = null
                    failOutputOperation(operationId)
                    hostRequest?.let { sendHostActionResponse(it, "error") }
                    notifyWebOutputResult("failed")
                }
        }
    }

    private fun saveVideoToMediaStore(source: File, operationId: String) {
        var uri: Uri? = null
        try {
            val displayName = "Vitrine_${System.currentTimeMillis()}.mp4"
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/VitrineVideo")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val insertedUri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("MediaStore insert returned null")
            uri = insertedUri
            val copied = contentResolver.openOutputStream(insertedUri, "w")?.use { out ->
                source.inputStream().use { input -> input.copyTo(out, 32 * 1024) }
            } ?: error("Cannot open MediaStore output")
            check(copied == source.length()) { "MediaStore copy length mismatch" }
            val privateCopyBytes = contentResolver.openInputStream(insertedUri)?.use(::countStreamBytes)
                ?: error("Saved video could not be read back")
            check(privateCopyBytes == source.length()) { "MediaStore read-back mismatch" }
            // Visible in the gallery only from here, once the whole copy is verified.
            val publish = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
            check(contentResolver.update(insertedUri, publish, null, null) > 0) { "MediaStore publish failed" }
            val visible = contentResolver.query(insertedUri, arrayOf(MediaStore.Video.Media.SIZE), null, null, null)?.use { cursor ->
                cursor.moveToFirst() && cursor.getLong(0) == source.length()
            } ?: false
            check(visible) { "Saved video could not be verified" }
            check(localTestEntitlements.finishOperation(operationId, success = true))
            recordLocalEvent("video.saved", operationId)
            pendingSaveOperationId = null
            runOnUiThread {
                completeOutput(operationId)
                hostSaveRequest?.let { sendHostActionResponse(it, "success") }
                notifyWebOutputResult("saved")
            }
        } catch (t: Throwable) {
            uri?.let { runCatching { contentResolver.delete(it, null, null) } }
            failOutputOperation(operationId)
            pendingSaveOperationId = null
            android.util.Log.e("VitrineExport", "Explicit gallery save failed", t)
            runOnUiThread {
                hostSaveRequest?.let { sendHostActionResponse(it, "error") }
                notifyWebOutputResult("failed")
            }
        }
    }

    private fun finishLegacySave(uri: Uri?) {
        val operationId = pendingLegacySaveOperationId ?: return
        pendingLegacySaveOperationId = null
        val source = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
        if (uri == null || source == null) {
            uri?.let { runCatching { android.provider.DocumentsContract.deleteDocument(contentResolver, it) } }
            pendingSaveOperationId = null
            failOutputOperation(operationId)
            hostSaveRequest?.let { sendHostActionResponse(it, "error") }
            notifyWebOutputResult("failed")
            return
        }
        try {
            ioExec.execute {
                try {
                    val copied = contentResolver.openOutputStream(uri, "w")?.use { out ->
                        source.inputStream().use { input -> input.copyTo(out, 32 * 1024) }
                    } ?: error("Cannot open selected destination")
                    check(copied == source.length()) { "Selected destination copy length mismatch" }
                    val actualBytes = contentResolver.openInputStream(uri)?.use(::countStreamBytes)
                        ?: error("Saved document could not be read back")
                    check(actualBytes == source.length()) { "Selected destination read-back mismatch" }
                    check(localTestEntitlements.finishOperation(operationId, success = true))
                    recordLocalEvent("video.saved", operationId)
                    pendingSaveOperationId = null
                    runOnUiThread {
                        completeOutput(operationId)
                        hostSaveRequest?.let { sendHostActionResponse(it, "success") }
                        notifyWebOutputResult("saved")
                    }
                } catch (t: Throwable) {
                    // Never leave an empty or partial document behind.
                    runCatching { android.provider.DocumentsContract.deleteDocument(contentResolver, uri) }
                    failOutputOperation(operationId)
                    pendingSaveOperationId = null
                    android.util.Log.e("VitrineExport", "Explicit document save failed", t)
                    runOnUiThread {
                        hostSaveRequest?.let { sendHostActionResponse(it, "error") }
                        notifyWebOutputResult("failed")
                    }
                }
            }
        } catch (t: Throwable) {
            failOutputOperation(operationId)
            pendingSaveOperationId = null
            android.util.Log.e("VitrineExport", "Could not schedule explicit document save", t)
            hostSaveRequest?.let { sendHostActionResponse(it, "error") }
            notifyWebOutputResult("failed")
        }
    }

    private fun requestVideoShare() = requestVideoShareForHost(null)

    private fun requestVideoShareForHost(hostRequest: HostActionRequest?) {
        if (pendingShareOperationId != null || chosenShareOperationId != null) {
            hostRequest?.let { sendHostActionResponse(it, "error") }
            return
        }
        val file = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L }
        if (file == null) {
            hostRequest?.let { sendHostActionResponse(it, "error") }
            notifyWebOutputResult("failed")
            return
        }
        val sourceVideoId = outputVideoId(file)
        if (hostRequest != null && hostRequest.videoId != sourceVideoId) {
            sendHostActionResponse(hostRequest, "error")
            return
        }
        val operationId = UUID.randomUUID().toString()
        lastOutputOperationId = operationId
        if (hostRequest != null) hostOperationIds[hostRequest.requestId] = operationId
        val reservation = localTestEntitlements.beginOutput(operationId, sourceVideoId)
        if (reservation.status == "no_credit") { rejectHostOutput(hostRequest); notifyWebOutputResult("no_credit"); return }
        if (reservation.status != "reserved") { rejectHostOutput(hostRequest); notifyWebOutputResult("failed"); return }
        if (!hasValidatedNetwork()) { finishOffline(operationId); rejectHostOutput(hostRequest); notifyWebOutputResult("offline"); return }
        if (hostRequest != null) sendHostActionPending(hostRequest)
        try {
            val uri = privateContentUri(file) ?: error("Could not create a private share URI")
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri("video/mp4", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val callbackIntent = Intent(ACTION_SHARE_CHOSEN).setPackage(packageName)
                .putExtra(EXTRA_SHARE_OPERATION_ID, operationId)
            val mutableFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val callback = PendingIntent.getBroadcast(
                this,
                operationId.hashCode(),
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or mutableFlag
            )
            pendingShareOperationId = operationId
            recordLocalEvent("video.share_requested", operationId)
            startActivity(Intent.createChooser(
                sendIntent,
                if (fr()) "Partager ta publicité" else "Share your ad",
                callback.intentSender
            ))
            notifyWebOutputResult("share_opening")
        } catch (t: Throwable) {
            pendingShareOperationId = null
            failOutputOperation(operationId)
            hostRequest?.let { sendHostActionResponse(it, "error") }
            android.util.Log.e("VitrineShare", "Could not open Android share chooser", t)
            notifyWebOutputResult("failed")
        }
    }

    /** Back from the chosen app. Android does not tell whether the message was really sent. */
    private fun finishShareAfterReturn() {
        val operationId = chosenShareOperationId ?: return
        chosenShareOperationId = null
        completeOutput(operationId)
        hostShareRequest?.let { sendHostActionResponse(it, "success") }
        notifyWebOutputResult("share_selected", JSONObject().put("appLabel", chosenShareLabel))
    }

    private fun registerShareChooserReceiver() {
        if (shareChooserReceiverRegistered) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val data = intent ?: return
                val operationId = data.getStringExtra(EXTRA_SHARE_OPERATION_ID) ?: return
                if (operationId != pendingShareOperationId) return
                @Suppress("DEPRECATION")
                val chosen = if (Build.VERSION.SDK_INT >= 33) {
                    data.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT, ComponentName::class.java)
                } else {
                    data.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT) as? ComponentName
                }
                pendingShareOperationId = null
                val hostRequest = hostShareRequest
                if (chosen == null) {
                    failOutputOperation(operationId)
                    hostRequest?.let { sendHostActionResponse(it, "error") }
                    notifyWebOutputResult("share_unknown")
                    return
                }
                localTestEntitlements.finishOperation(operationId, success = true)
                recordLocalEvent("video.share_target_selected", operationId)
                // Android reports which target the user selected, not whether that app
                // ultimately delivered the video. Treat this only as a hand-off signal.
                val label = runCatching {
                    packageManager.getApplicationLabel(packageManager.getApplicationInfo(chosen.packageName, 0)).toString()
                }.getOrDefault(if (fr()) "l’application choisie" else "the selected app")
                chosenShareLabel = label
                chosenShareOperationId = operationId
                sharedResultPath = lastRenderedMp4?.path
                // Usually this activity is hidden by the chosen app and onResume finishes the share.
                mainHandler.postDelayed({ if (activityResumed) finishShareAfterReturn() }, 2_500L)
            }
        }
        shareChooserReceiver = receiver
        val filter = IntentFilter(ACTION_SHARE_CHOSEN)
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            receiver,
            filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        shareChooserReceiverRegistered = true
    }

    private fun openFinalPreviewFromWeb() {
        val file = lastRenderedMp4?.takeIf { it.isFile && it.length() > 0L } ?: return
        runCatching {
            val uri = webVideoUri(file) ?: error("Could not create a private preview URI")
            val videoId = outputVideoId(file)
            val creationId = outputCreationId(file)
            val payload = JSONObject().apply {
                put("creationId", creationId)
                put("videoId", videoId)
                put("videoUri", uri.toString())
                put("videoUrl", uri.toString())
            }
            showOverlay(OverlayState.NONE)
            showFinalResultWithRetry(JSONObject.quote(payload.toString()), 6)
        }.onFailure {
            android.util.Log.e("VitrineResult", "Could not reopen the official Lot 17 result page", it)
        }
    }

    /**
     * Start over, or a new journey opened after it: the previous video leaves the private
     * storage. A copy already saved in the gallery is not touched. A file still being copied or handed to
     * another app is removed on the next start, so nobody reads a missing file.
     */
    private fun discardPreviousVideo() {
        val previousResult = lastRenderedMp4
        runCatching {
            val stillRead = pendingSaveOperationId != null || previousResult?.path == sharedResultPath
            latestPrivateVideoStore.discardLatest(previousResult, deleteNow = !stillRead)
        }
        lastRenderedMp4 = null
        lastRenderedCreationId = null
        lastOutputOperationId = null
    }

    /** A finished video, exported or not, is never deleted by touching a template. */
    private fun finishedVideoIsWaiting(): Boolean =
        sessionManager.hasFinishedVideo && lastRenderedMp4?.let { it.isFile && it.length() > 0L } == true

    private fun startFreshSession() {
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        // Only "Recommencer gratuitement" on the final preview reaches this point: the scenes, the
        // video and the answers are deleted.
        recordLocalEvent("creation.restarted", attributes = creationDetails())
        sessionManager.quitTemplate(keepResponses = false)
        discardPreviousVideo()
        hostOperationIds.clear()
        showOverlay(OverlayState.NONE)
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.resetSessionToBlank('s-intro');",
            null
        )
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (overlayState) {
                    // Camera 1 follows its visible Back button, but the system Back never destroys anything:
                    // no effect while filming, when a take exists, or on the next cameras.
                    OverlayState.CAMERA -> if (!isRecordingNow && sessionManager.progression.getReviewableTake(0) == null) {
                        exitFromSceneOneCamera()
                    }
                    // Back only closes the full-screen scene. "Refaire" alone films it again.
                    OverlayState.REVIEW -> closeReviewFullscreen()
                    OverlayState.RENDERING -> Unit
                    OverlayState.NONE -> {
                        webView.evaluateJavascript(
                            "window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'HANDLED';"
                        ) { res ->
                            if (res != null && res.contains("EXIT_APP")) {
                                finish()
                            }
                        }
                    }
                }
            }
        })
    }

    private fun pushGuideAudioStateToWeb(state: GuideAudioState) {
        val quoted = JSONObject.quote(state.toJson())
        val js = "window.VitrineNativeCallback && window.VitrineNativeCallback.onGuideAudioState($quoted);"
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (::webView.isInitialized) {
                webView.evaluateJavascript(js, null)
            }
        } else {
            mainHandler.post {
                if (::webView.isInitialized) {
                    webView.evaluateJavascript(js, null)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activityResumed = true
        finishShareAfterReturn()
        if (::webView.isInitialized) {
            webView.onResume()
        }
        guideAudioPlayer.onHostResume()
        pendingShareOperationId?.let { operationId ->
            mainHandler.postDelayed({
                if (pendingShareOperationId == operationId) {
                    pendingShareOperationId = null
                    failOutputOperation(operationId)
                    hostShareRequest?.let { sendHostActionResponse(it, "error") }
                    notifyWebOutputResult("share_unknown")
                }
            }, 2_500L)
        }
        if (overlayState == OverlayState.CAMERA && cameraRecorder.hasPermissions() && !isRecordingNow) {
            camPermissionPanel.visibility = View.GONE
            bindCameraPreview()
        }
    }

    override fun onPause() {
        super.onPause()
        activityResumed = false
        if (isRecordingNow) {
            cameraRecorder.cancelActiveRecording()
        }
        if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) {
            // Leaving during 3-2-1 must never start a take behind another app.
            recordingCountdown.cancel()
            camActionBtn.isEnabled = true
            camRecIndicator.text = if (fr()) "CAMÉRA PRÊTE" else "CAMERA READY"
        }
        guideAudioPlayer.onHostPause()
        mediaPlayer.pause()
        if (::webView.isInitialized) {
            // Pause V10 WebView voice players on lifecycle interruption; never auto-resume
            // them on returning. The next explicit Play resumes/starts from the saved position.
            webView.evaluateJavascript("window.__vitrinePauseSpokenAudio && window.__vitrinePauseSpokenAudio();", null)
            webView.onPause()
        }
    }

    override fun onDestroy() {
        quitDialog?.dismiss()
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        if (shareChooserReceiverRegistered) {
            shareChooserReceiver?.let { runCatching { unregisterReceiver(it) } }
            shareChooserReceiverRegistered = false
        }
        super.onDestroy()
        cameraRecorder.unbind()
        guideAudioPlayer.release()
        mediaPlayer.release()
        renderEngine?.cancel()
        ioExec.shutdownNow()
    }

    inner class VitrineJsBridge {
        @JavascriptInterface
        fun handleHostRequest(requestJson: String) {
            mainHandler.post { processHostRequest(requestJson) }
        }

        @JavascriptInterface
        fun onWebReady() {
            mainHandler.post {
                if (webRestoreStarted) {
                    // A saved V17 checkpoint may have navigated to a second original
                    // document before the first evaluateJavascript callback returned.
                    // The new document is already restored by its sessionStorage marker.
                    webView.visibility = View.VISIBLE
                    restoredPageReady = true
                    if (webScreenPersistenceEnabled) {
                        // Every page is a new document: allow it to save its own state.
                        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.markNativeRestoreComplete();", null)
                    }
                    reopenNativeSurface()
                    return@post
                }
                webRestoreStarted = true
                pushSystemInsetsToWeb()
                pushSavedResponsesToWeb()
                // Always restore once. Persistence remains disabled until the async JS
                // callback confirms the applied state and native has durably recorded it.
                restoreSessionUiInWeb()
                notifyWebEntitlements()
                guideAudioPlayer.onHostResume()
            }
        }

        @JavascriptInterface
        fun onScreenChanged(screenId: String) {
            mainHandler.post {
                currentWebScreenId = screenId
                // The approved editing page takes over as soon as it is displayed; this overlay only covers its loading.
                if (screenId == "s-loading" && overlayState == OverlayState.RENDERING && rndErrorBox.visibility != View.VISIBLE) {
                    renderOverlay.visibility = View.GONE
                }
                if (webScreenPersistenceEnabled) {
                    v10UiCheckpointStore.record(sessionManager.creationId, screenId)
                    sessionScreenCheckpointId(screenId)?.let(sessionManager::recordUiScreen)
                }
                if (screenId != "s-capture") {
                    guideAudioPlayer.stopAndReset()
                }
                updateSystemBarsAppearance()
            }
        }

        @JavascriptInterface
        fun saveUiCheckpoint(stateJson: String) {
            mainHandler.post {
                if (webScreenPersistenceEnabled) {
                    runCatching { v10UiCheckpointStore.recordState(sessionManager.creationId, stateJson) }
                        .onFailure { android.util.Log.w("VitrineUiCheckpoint", "Could not save V10 UI context", it) }
                }
            }
        }

        @JavascriptInterface
        fun guideAudioPrepare(assetPath: String) {
            mainHandler.post { guideAudioPlayer.prepare(assetPath) }
        }

        @JavascriptInterface
        fun guideAudioPlay() {
            mainHandler.post { guideAudioPlayer.play() }
        }

        @JavascriptInterface
        fun guideAudioPause() {
            mainHandler.post { guideAudioPlayer.pause() }
        }

        @JavascriptInterface
        fun guideAudioSeekTo(positionMs: Long) {
            mainHandler.post { guideAudioPlayer.seekTo(positionMs) }
        }

        @JavascriptInterface
        fun guideAudioSeekBy(deltaMs: Long) {
            mainHandler.post { guideAudioPlayer.seekBy(deltaMs) }
        }

        @JavascriptInterface
        fun guideAudioStop() {
            mainHandler.post { guideAudioPlayer.stopAndReset() }
        }

        @JavascriptInterface
        fun guideAudioGetStateJson(): String {
            return guideAudioPlayer.currentState().toJson()
        }

        @JavascriptInterface
        fun setLanguage(lang: String) {
            mainHandler.post { currentLang = if (lang == "en") "en" else "fr" }
        }

        @JavascriptInterface
        fun getValidatedNetwork(): Boolean = this@MainActivity.hasValidatedNetwork()

        @JavascriptInterface
        fun getSupportPromise(lang: String): String = supportDesk.saved()?.promise?.get(lang).orEmpty()

        @JavascriptInterface
        fun requestSupportContact() {
            mainHandler.post { this@MainActivity.requestSupportContact() }
        }

        @JavascriptInterface
        fun getTestEntitlementJson(): String = this@MainActivity.entitlementJson().toString()

        @JavascriptInterface
        fun isCandidateTestBuild(): Boolean = this@MainActivity.isCandidateTestBuild()

        @JavascriptInterface
        fun resetTestGiftCredits(): String {
            if (!this@MainActivity.isCandidateTestBuild()) return this@MainActivity.entitlementJson().toString()
            localTestEntitlements.resetGiftCredits()
            recordLocalEvent("test.gift_credits_reset")
            notifyWebEntitlements()
            return this@MainActivity.entitlementJson().toString()
        }

        @JavascriptInterface
        fun activateTestPass(pass: String) {
            mainHandler.post {
                if (!this@MainActivity.isCandidateTestBuild() || pass !in setOf("express", "pro")) return@post
                localTestEntitlements.activatePass(pass)
                recordLocalEvent("test.pass_activated", attributes = mapOf("pass" to pass))
                notifyWebEntitlements()
            }
        }

        /** TEST_ONLY "Fin d'abonnement" point, removed when the server decides the end of a Pass. */
        @JavascriptInterface
        fun expireTestPass() {
            mainHandler.post {
                if (!this@MainActivity.isCandidateTestBuild()) return@post
                localTestEntitlements.expirePass()
                recordLocalEvent("test.pass_expired")
                notifyWebOutputResult("paid_pass_expired")
            }
        }

        /** TEST_ONLY lot of four scenes filmed by the tester. */
        @JavascriptInterface
        fun hasTestLot(): Boolean = this@MainActivity.isCandidateTestBuild() && testSceneLot.load().isNotEmpty()


        @JavascriptInterface
        fun useTestLot() {
            mainHandler.post { this@MainActivity.useTestLot() }
        }

        @JavascriptInterface
        fun recordUiScene(sceneIndex: Int) {
            mainHandler.post { sessionManager.recordUiScene(sceneIndex) }
        }

        @JavascriptInterface
        fun openFinalPreview() {
            mainHandler.post { openFinalPreviewFromWeb() }
        }

        @JavascriptInterface
        fun requestVideoSave() {
            mainHandler.post { this@MainActivity.requestVideoSave() }
        }

        @JavascriptInterface
        fun requestVideoShare() {
            mainHandler.post { this@MainActivity.requestVideoShare() }
        }

        @JavascriptInterface
        fun navigationBack() {
            mainHandler.post {
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.handleAndroidBack();",
                    null
                )
            }
        }

        @JavascriptInterface
        fun startNewSessionFromUi() {
            mainHandler.post { startFreshSession() }
        }

        @JavascriptInterface
        fun onTemplateSelected(templateId: String) {
            mainHandler.post {
                if (!com.vitrinevideo.app.flow.TemplateCatalogue.isSupported(templateId)) return@post
                if (finishedVideoIsWaiting() || !sessionManager.selectTemplate(templateId)) return@post
                discardPreviousVideo()
                loadedPackage = null
                preloadTemplatePackage(templateId)
                recordTemplateSelected()
            }
        }

        @JavascriptInterface
        fun setVideoFullscreen(open: Boolean) {
            mainHandler.post { setSystemBarsHidden(open) }
        }

        @JavascriptInterface
        fun quitTemplateFromUi() {
            mainHandler.post { this@MainActivity.quitTemplate() }
        }

        @JavascriptInterface
        fun openTemplate(templateId: String) {
            mainHandler.post { this@MainActivity.openTemplate(templateId) }
        }

        /** Resource evidence emitted by the separate Lot 17 Android binding. */
        @JavascriptInterface
        fun onV17ResourcesLoaded(manifestJson: String) {
            android.util.Log.i("VitrineV17", manifestJson)
        }

        @JavascriptInterface
        fun onV17OutOfScopeSelection(selection: String) {
            android.util.Log.i("VitrineV17", "out_of_scope_selection=$selection")
        }

        @JavascriptInterface
        fun onV17ReviewStop(screen: String, selectedFormat: String) {
            android.util.Log.i("VitrineV17", "founder_review_stop screen=$screen format=$selectedFormat")
        }

        @JavascriptInterface
        fun saveResponses(jsonStr: String) {
            val mapped = runCatching { MockupResponseMapper.parseFromWebJson(jsonStr, sessionManager.templateId) }.getOrNull() ?: return
            mainHandler.post { sessionManager.updateResponses(mapped) }
        }

        @JavascriptInterface
        fun getSavedResponsesJson(): String {
            synchronized(sessionManager) {
                return JSONObject(sessionManager.responses as Map<*, *>).toString()
            }
        }

        /** Form structure only: group/order/late metadata, never merchant answers or donor fields. */
        @JavascriptInterface
        fun getTemplateFormJson(): String =
            loadedPackage?.takeIf {
                it.templateId == sessionManager.templateId || it.acceptsSessionTemplateId(sessionManager.templateId)
            }?.formSpec?.toDisplayJson()?.toString()
                ?: JSONObject().put("status", "NOT_READY").toString()

        @JavascriptInterface
        fun hasValidatedScene(sceneIndex: Int): Boolean {
            synchronized(sessionManager) {
                return sessionManager.progression.hasValidatedScene(sceneIndex)
            }
        }

        @JavascriptInterface
        fun isAllScenesValidated(): Boolean {
            synchronized(sessionManager) {
                return sessionManager.progression.isAllScenesValidated()
            }
        }

        /** Identité de la prise actuellement acceptée, pour corréler la revue WebView. */
        @JavascriptInterface
        fun getValidatedSceneVideoId(sceneIndex: Int): String? {
            synchronized(sessionManager) {
                val take = sessionManager.progression.allValidatedTakes()
                    .firstOrNull { it.sceneIndex == sceneIndex } ?: return null
                return captureVideoId(take)
            }
        }

        /** Identifiant de la prise actuellement en revue, pour corréler la restauration Web. */
        @JavascriptInterface
        fun getReviewableSceneVideoId(sceneIndex: Int): String? {
            synchronized(sessionManager) {
                val take = sessionManager.progression.getReviewableTake(sceneIndex) ?: return null
                return captureVideoId(take)
            }
        }

        /** Une nouvelle prise en revue ne doit pas être confondue avec l'ancienne acceptée. */
        @JavascriptInterface
        fun hasPendingScene(sceneIndex: Int): Boolean {
            synchronized(sessionManager) {
                return sessionManager.progression.getReviewableTake(sceneIndex)?.validatedByMerchant == false
            }
        }

        @JavascriptInterface
        fun openSceneCamera(sceneIndex: Int) {
            mainHandler.post {
                runCatching { this@MainActivity.openSceneCamera(sceneIndex) }
                    .onFailure { error ->
                        android.util.Log.e("VitrineCamera", "Could not open native scene camera", error)
                        webView.evaluateJavascript(
                            "window.VitrineNativeCallback && window.VitrineNativeCallback.showCaptureUnavailable();",
                            null
                        )
                    }
            }
        }

        @JavascriptInterface
        fun openSceneReview(sceneIndex: Int) {
            mainHandler.post { this@MainActivity.openSceneReview(sceneIndex) }
        }

        @JavascriptInterface
        fun launchMontage() {
            mainHandler.post {
                if (sessionManager.progression.isAllScenesValidated()) {
                    this@MainActivity.launchRealMontageRender()
                }
            }
        }
    }
}
