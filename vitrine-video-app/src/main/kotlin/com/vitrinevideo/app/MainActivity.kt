package com.vitrinevideo.app

import android.Manifest
import android.annotation.SuppressLint
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import java.net.InetAddress
import java.net.Socket
import java.util.UUID
import android.view.Gravity
import android.view.TextureView
import android.view.View
import android.view.KeyEvent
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.vitrinevideo.app.audio.GuideAudioPlayer
import com.vitrinevideo.app.audio.GuideAudioState
import com.vitrinevideo.app.bridge.AssetWebViewClient
import com.vitrinevideo.app.bridge.AudioDiagFile
import com.vitrinevideo.app.camera.CameraXSceneRecorder
import com.vitrinevideo.app.camera.RecordingCountdown
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.MockupResponseMapper
import com.vitrinevideo.app.flow.PendingTransitionGuard
import com.vitrinevideo.app.flow.RealSessionViolationException
import com.vitrinevideo.app.flow.RotationCoordinator
import com.vitrinevideo.app.flow.RotationMusicExhaustedException
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.app.flow.TemplatePackageRepository
import com.vitrinevideo.app.player.VitrineMediaPlayer
import com.vitrinevideo.engine.api.RenderListener
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.api.RenderProgress
import com.vitrinevideo.engine.api.VitrineRenderEngine
import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private enum class OverlayState {
        NONE,
        CAMERA,
        REVIEW,
        RENDERING,
        FINAL_PLAYER
    }

    private val ioExec = Executors.newSingleThreadExecutor()
    /** V21.1 — coordinatrice de génération des préchargements (anti-race asynchrone). */
    private val packageLoadCoordinator =
        com.vitrinevideo.app.flow.BeautyPackageLoadCoordinator()
    private val mainHandler = Handler(Looper.getMainLooper())

    private lateinit var rootContainer: FrameLayout
    private lateinit var webView: WebView
    private lateinit var cameraOverlay: FrameLayout
    private lateinit var camRootCol: LinearLayout
    private lateinit var reviewOverlay: LinearLayout
    private lateinit var revHeaderContainer: LinearLayout
    private lateinit var revFooterContainer: LinearLayout
    private lateinit var renderOverlay: LinearLayout
    private lateinit var finalOverlay: LinearLayout
    private lateinit var finBodyContainer: LinearLayout
    private lateinit var finFooterContainer: LinearLayout

    // Camera overlay views
    private lateinit var camPreviewView: PreviewView
    private lateinit var camSceneBadge: TextView
    private lateinit var camTimerText: TextView
    private lateinit var camProgressBar: ProgressBar
    private lateinit var camRecIndicator: TextView
    private lateinit var camActionBtn: Button
    private lateinit var camPermissionPanel: LinearLayout
    private lateinit var camPermissionMsg: TextView
    private lateinit var camPermissionAllowBtn: Button
    private lateinit var camPermissionBackBtn: Button

    // Review overlay views
    private lateinit var revHeaderTitle: TextView
    private lateinit var revHeaderBadge: TextView
    private lateinit var revMainTitle: TextView
    private lateinit var revTextureView: TextureView
    private lateinit var revCenterPlayBtn: Button
    private lateinit var revSeekBar: SeekBar
    private lateinit var revTimeText: TextView
    private lateinit var revSoundBtn: Button
    private lateinit var revPauseBtn: Button
    private lateinit var revValidationNote: TextView
    private lateinit var revRedoBtn: Button
    private lateinit var revNextBtn: Button
    private lateinit var revPlayerFrame: FrameLayout
    private lateinit var revBody: LinearLayout
    private lateinit var revScroll: ScrollView
    private lateinit var revVoirGrandBtn: LinearLayout
    private lateinit var revRetourBtn: LinearLayout
    private lateinit var revQuitBtn: LinearLayout

    // UX V3 — bouton ÉCOUTE-MOI (prévisualisation scène 1 uniquement) + guidage
    // tactile main/onde, au-dessus du lecteur, sous VOIR GRAND. Le lecteur
    // audio récap est isolé du lecteur vidéo (instance GuideAudioPlayer
    // dédiée, même moteur que les voix guide) et ne perturbe pas ExoPlayer.
    private lateinit var revEcouteWrap: FrameLayout
    private lateinit var revEcouteBtn: LinearLayout
    private lateinit var revEcouteLabel: TextView
    private lateinit var revEcouteEq: LinearLayout
    private val revEcouteEqBars = mutableListOf<View>()
    private val recapEqAnimators = mutableListOf<ObjectAnimator>()
    private lateinit var revTapHand: ImageView
    private lateinit var revTapWave: View
    private var recapHandAnimator: ValueAnimator? = null
    private var recapPlaying = false
    private var recapEnded = false
    private var recapAudioPlayer: GuideAudioPlayer? = null
    // V18 — écran natif de prévisualisation au design V17. Les boutons QUITTER
    // et VOIR EN GRAND (V17.3) sont supprimés. Le lecteur réel, le son, la
    // lecture/pause, la barre, REFAIRE et SCÈNE SUIVANTE / PASSER AU MONTAGE
    // restent les seules commandes de cet écran.

    // Render overlay views
    private lateinit var rndTitle: TextView
    private lateinit var rndStageText: TextView
    private lateinit var rndProgressBar: ProgressBar
    private lateinit var rndPercentText: TextView
    private lateinit var rndErrorBox: LinearLayout
    private lateinit var rndErrorDetails: TextView
    private lateinit var rndRetryBtn: Button
    private lateinit var rndBackScenesBtn: Button

    // Final player overlay views
    private lateinit var finTitle: TextView
    private lateinit var finTextureView: TextureView
    private lateinit var finPlayPauseBtn: Button
    private lateinit var finSeekBar: SeekBar
    private lateinit var finTimeText: TextView
    private lateinit var finPlayerFrame: FrameLayout
    private lateinit var finScroll: ScrollView
    private lateinit var finVoirGrandBtn: LinearLayout
    private lateinit var finRetourBtn: LinearLayout
    private lateinit var finReplaySoundBtn: Button
    private lateinit var finStatsText: TextView
    private lateinit var finShareBtn: Button
    private lateinit var finNewVideoBtn: Button

    private lateinit var cameraRecorder: CameraXSceneRecorder
    private lateinit var recordingCountdown: RecordingCountdown
    private lateinit var mediaPlayer: VitrineMediaPlayer
    private lateinit var guideAudioPlayer: GuideAudioPlayer
    private lateinit var sessionManager: SessionLifecycleManager
    private var renderEngine: VitrineRenderEngine? = null

    private var loadedPackage: LoadedTemplatePackage? = null
    private var currentLang: String = "fr"
    private var currentWebScreenId: String = "s-splash"
    private var activeSceneIndex: Int = 0
    private var overlayState: OverlayState = OverlayState.NONE
    private var isRecordingNow: Boolean = false
    private var lastRenderedMp4: File? = null
    private var lastPublishedLocation: String = ""

    // Verrou de double montage : création dont un montage est en cours.
    private var renderInFlightCreationId: String? = null

    // Pending camera.open host request coming from the Sandbox v17 adapter
    // (window.VitrineAndroid.handleHostRequest). Exactly one can be pending at
    // a time; it is echoed back to the web adapter via receiveCapture so the
    // adapter can correlate requestId <-> native take. Never a second channel:
    // the web only ever sees receiveCapture/invalidateCapture responses.
    private data class PendingHostCapture(val requestId: String, val scene: Int)

    // Vidéos finales réellement produites par ce processus. Le registre est persisté
    // sans donnée sensible afin que « Partager » et « Enregistrer » restent possibles
    // après un redémarrage : seuls l'empreinte, le chemin privé, la longueur, la
    // création d'origine et l'emplacement public confirmé sont conservés.
    private data class RegisteredFinalVideo(
        val videoId: String,
        val absolutePath: String,
        val lengthBytes: Long,
        val creationId: String,
        val publishedLocation: String,
        val templateId: String,
        // §3 IDEMPOTENCE : marque l'export public (ENREGISER ou PARTAGER) déjà
        // effectué pour cette publicité. Une même vidéo est débité une seule fois :
        // le premier export réussi consomme le crédit ; les opérations suivantes
        // sur la même vidéo ne provoquent aucun second débit. Persisté pour
        // résister aux interruptions, relances et doubles clics.
        val exported: Boolean = false,
        // Manifest d'intégrité par tranches : SHA-256 de chaque chunk de
        // CHUNK_SIZE octets. Il permet de vérifier que les bytes servis
        // correspondent à l'empreinte enregistrée SANS recalculer le SHA-256
        // de tout le fichier à chaque requête Range (coût proportionnel à la
        // plage demandée, niveau de protection identique).
        val chunkManifest: List<String> = emptyList(),
        val chunkSize: Int = FINAL_VIDEO_CHUNK_SIZE
    )

    companion object {
        private const val FINAL_VIDEO_CHUNK_SIZE = 1024 * 1024 // 1 MiB

        /** Digits hexadécimaux pour le formatage compat API 23+ (pas de java.util.HexFormat). */
        private val HEX_DIGITS = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f')
    }

    // Requêtes hôtes consommées, identifiées par leur requestId. Toute requête
    // est à usage unique (anti-rejeu) : le premier passage brûle l'identifiant,
    // qui vit au plus 15 minutes. Mémoire bornée (32 entrées).
    private data class ConsumedHostRequest(val requestId: String, val action: String, val scene: Int, val expiresAtMs: Long)

    private val consumedHostRequestsLock = Any()
    private val consumedHostRequests = java.util.LinkedHashMap<String, ConsumedHostRequest>()
    private val CONSUMED_HOST_REQUEST_TTL_MS = 15L * 60_000L
    private val CONSUMED_HOST_REQUEST_MAX = 32

    // À usage unique : false si le requestId a déjà été vu (rejeu, même après redémarrage de la page).
    private fun tryConsumeFreshHostRequest(requestId: String, action: String, scene: Int): Boolean =
        synchronized(consumedHostRequestsLock) {
            val now = System.currentTimeMillis()
            val iterator = consumedHostRequests.entries.iterator()
            while (iterator.hasNext()) if (iterator.next().value.expiresAtMs <= now) iterator.remove()
            while (consumedHostRequests.size >= CONSUMED_HOST_REQUEST_MAX) {
                consumedHostRequests.remove(consumedHostRequests.keys.first())
            }
            if (consumedHostRequests.containsKey(requestId)) return false
            consumedHostRequests[requestId] = ConsumedHostRequest(requestId, action, scene, now + CONSUMED_HOST_REQUEST_TTL_MS)
            true
        }

    private val finalVideoLock = Any()
    private val registeredFinalVideos = linkedMapOf<String, RegisteredFinalVideo>()

    private var pendingHostCapture: PendingHostCapture? = null

    // §3 — masque opaque maintenu jusqu'à ce que la prévisualisation de scène soit
    // chargée, pour ne pas exposer l'ancienne page (ex. « Parle fort ») pendant
    // la transition returnToSandboxPreview -> goToScenePreview. Réinitialisé dans
    // le callback onPageReady du client d'assets au chargement de la nouvelle page.
    private var pendingPreviewOverlayHide = false

    // §9 — l'overlay caméra ne doit être masqué qu'après la première image
    // décodée du lecteur de prévisualisation (et non dès le chargement de la
    // page). Tracking de la prévisualisation en attente pour valider le callback
    // natif onReviewVideoReady / onReviewVideoError : scène + videoId. Un timeout
    // borné libère l'overlay si aucune confirmation ni erreur n'arrive, afin de
    // ne pas bloquer l'application.
    private var pendingReviewScene: Int = -1
    private var pendingReviewVideoId: String = ""
    private var pendingReviewOverlayTimeout: Runnable? = null
    private val reviewOverlayTimeoutMs: Long = 20_000L

    // Correctifs flash « AVANT DE FILMER » puis écran noir — même patron que la
    // protection §9 de prévisualisation ci-dessus, appliqué aux navigations vers
    // un guide de scène (returnToSceneGuide) et au retour sélection des secteurs
    // (startFreshSession) : pendant le chargement WebView, l'écran courant reste
    // affiché tel quel (aucune surface noire, aucune ancienne page) derrière un
    // bloqueur de touches transparent ; la libération — confirmation de la
    // destination attendue (onSceneGuideReady / onScreenChanged) ou timeout
    // borné après une seule réémission — bascule alors atomiquement.
    private val pendingTransitionGuard = PendingTransitionGuard()
    private var pendingTransitionTimeout: Runnable? = null
    private var pendingTransitionReleaseAction: (() -> Unit)? = null

    // Écran intermédiaire APERÇU GRATUIT : résultat du montage vérifié en
    // attente du bouton « OK, voir ma vidéo » de la page Sandbox exacte.
    // Consommé une seule fois par showNativeFinalPlayer (pont JS).
    @Volatile private var pendingFreePreviewResult: RenderOutcome.Success? = null
    @Volatile private var pendingFreePreviewMp4: File? = null
    @Volatile private var freePreviewFinalShown = false
    // Confirmation différée de l'écran APERÇU GRATUIT : le pont confirme
    // l'écran dès son init JS, avant le premier rendu de la page. Le
    // démasquage attend donc AUSSI la fin de chargement (onPageReady) —
    // sinon l'ancienne page WebView (« Parle fort », page sous-jacente
    // pendant tout le tournage natif) transparaît ~0,3 s (mission
    // corrective V2). Timeout borné de secours si un signal n'arrive jamais.
    @Volatile private var freePreviewConfirmed = false
    @Volatile private var freePreviewPageReady = false
    private var freePreviewUncoverFallback: Runnable? = null
    private val guideTransitionTimeoutMs: Long = 4_000L
    private lateinit var navTransitionCover: FrameLayout

    private var insetTopCss: Float = 0f
    private var insetRightCss: Float = 0f
    private var insetBottomCss: Float = 0f
    private var insetLeftCss: Float = 0f
    private var insetKbCss: Float = 0f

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureEdgeToEdgeWindow()
        loadFinalOutputRegistry()

        sessionManager = SessionLifecycleManager(filesDir)
        sessionManager.initialize()

        cameraRecorder = CameraXSceneRecorder(this, this)
        mediaPlayer = VitrineMediaPlayer(this)
        guideAudioPlayer = GuideAudioPlayer(this) { state ->
            pushGuideAudioStateToWeb(state)
        }

        buildLayout()
        recordingCountdown = RecordingCountdown(cameraOverlay) { fr() }
        setupWindowInsets()
        setupWebView()
        preloadTemplatePackage()
        setupBackNavigation()
        updateSystemBarsAppearance()
    }

    @Suppress("DEPRECATION")
    private fun configureEdgeToEdgeWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    /** Masque/ré-affiche les barres système pour le mode immersif des prévisualisations. */
    private fun applyVideoFullscreenBars(open: Boolean) {
        val controller = WindowInsetsControllerCompat(window, rootContainer)
        if (open) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun updateSystemBarsAppearance() {
        val controller = WindowInsetsControllerCompat(window, rootContainer)
        val useLightTextBars = when (overlayState) {
            OverlayState.CAMERA -> true
            OverlayState.NONE -> currentWebScreenId == "s-intro"
            else -> false
        }
        controller.isAppearanceLightStatusBars = !useLightTextBars
        controller.isAppearanceLightNavigationBars = !useLightTextBars
    }

    private fun fr(): Boolean = currentLang != "en"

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

    // ---------- Voir grand natif : agrandissement du lecteur existant ----------
    // Même TextureView, même session VitrineMediaPlayer/ExoPlayer : seul le
    // conteneur change de taille. Aucun lecteur n'est arrêté, recréé ou
    // re-préparé ; source, position de lecture et son sont inchangés.
    private fun makePillButton(iconRes: Int, label: String, onClick: () -> Unit): LinearLayout {
        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = pillDrawable("#FF6200")
            setPadding(dp(16), dp(10), dp(18), dp(10))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val icon = ImageView(this).apply {
            setImageResource(iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        pill.addView(icon, LinearLayout.LayoutParams(dp(20), dp(20)).apply { marginEnd = dp(8) })
        pill.addView(TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 15.5f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.03f
        })
        return pill
    }

    private fun makeVoirGrandButton(onClick: () -> Unit): LinearLayout =
        makePillButton(
            R.drawable.ic_voir_grand,
            if (fr()) "VOIR GRAND" else "VIEW FULL SCREEN",
            onClick
        )

    private fun makeRetourButton(onClick: () -> Unit): LinearLayout =
        makePillButton(
            R.drawable.ic_retour,
            if (fr()) "RETOUR" else "BACK",
            onClick
        )

    // Bouton QUITTER de l'en-tête de prévisualisation (UX V2) : pilule rouge
    // contour/fond clair/icône de sortie, comme la référence visuelle validée.
    // L'action passe toujours par la confirmation avant tout abandon.
    private fun makeQuitButton(onClick: () -> Unit): LinearLayout {
        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = pillDrawable("#FFF5F5", "#D92B2B")
            setPadding(dp(12), dp(8), dp(15), dp(8))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_quitter)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        pill.addView(icon, LinearLayout.LayoutParams(dp(18), dp(18)).apply { marginEnd = dp(7) })
        pill.addView(TextView(this).apply {
            text = if (fr()) "Quitter" else "Quit"
            setTextColor(Color.parseColor("#D92B2B"))
            textSize = 14.5f
            setTypeface(null, Typeface.BOLD)
        })
        return pill
    }

    // Bouton ÉCOUTE-MOI : pilule orange (blanc sur orange en lecture → marine),
    // icône haut-parleur, libellé d'état et mini-égaliseur animé en lecture.
    private fun makeEcouteButton(onClick: () -> Unit): LinearLayout {
        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = pillDrawable("#FF6B05")
            setPadding(dp(16), dp(11), dp(18), dp(11))
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val icon = ImageView(this).apply {
            setImageResource(R.drawable.ic_ecoute)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        pill.addView(icon, LinearLayout.LayoutParams(dp(20), dp(20)).apply { marginEnd = dp(8) })
        revEcouteLabel = TextView(this).apply {
            text = if (fr()) "ÉCOUTE-MOI" else "LISTEN TO ME"
            setTextColor(Color.WHITE)
            textSize = 15.5f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.03f
        }
        pill.addView(revEcouteLabel)
        revEcouteEq = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }
        repeat(3) {
            val bar = View(this).apply { background = pillDrawable("#FFFFFF") }
            revEcouteEqBars.add(bar)
            revEcouteEq.addView(bar, LinearLayout.LayoutParams(dp(3), dp(14)).apply { marginStart = dp(3) })
        }
        pill.addView(
            revEcouteEq,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = dp(8) }
        )
        return pill
    }

    // ---------- UX V3 : narration scène 1 (bouton ÉCOUTE-MOI) ----------
    // Instance GuideAudioPlayer dédiée, isolée du lecteur vidéo ExoPlayer.
    // Voix originales Sandbox réutilisées à l'identique (aucun ré-encodage),
    // sélectionnées par la langue active. Toute préparation s'exécute sur
    // ioExec : le toucher ne subit jamais de MediaPlayer.prepare() bloquant
    // sur le thread principal, et l'état revient sur le thread principal via
    // le callback (mainHandler.post).

    private fun recapPlayer(): GuideAudioPlayer =
        recapAudioPlayer ?: GuideAudioPlayer(this) { state ->
            mainHandler.post { updateEcouteUi(state) }
        }.also { recapAudioPlayer = it }

    private fun recapAssetPath(): String =
        if (fr()) "mockup/v17/previsualisation/audio/vo-recap-scene1.mp3"
        else "mockup/v17/previsualisation/audio/en/vo-recap-scene1.mp3"

    private fun prepareRecapAudio() {
        val path = recapAssetPath()
        ioExec.execute { recapPlayer().prepare(path) }
    }

    private fun toggleRecapAudio() {
        // La main n'est plus masquée ici : elle suit l'état réel du lecteur
        // (invisible pendant la lecture, visible en pause — voir updateEcouteUi).
        // Jamais deux sons : si la narration va démarrer/reprendre, la vidéo
        // est mise en pause dès le toucher (retour visuel immédiat), puis la
        // lecture effective la confirme dans updateEcouteUi.
        if (!recapPlaying) runCatching { mediaPlayer.pause() }
        ioExec.execute { recapPlayer().togglePlayPause() }
    }

    private fun pauseRecapAudio() {
        if (recapPlaying) {
            val player = recapAudioPlayer ?: return
            ioExec.execute { player.pause() }
        }
    }

    private fun stopRecapAudio() {
        recapAudioPlayer?.let { ioExec.execute { it.stopAndReset() } }
        recapPlaying = false
        recapEnded = false
        if (::revEcouteBtn.isInitialized) updateEcouteUi(GuideAudioState())
        hideRecapHand()
    }

    private fun updateEcouteUi(state: GuideAudioState) {
        if (!::revEcouteBtn.isInitialized) return
        recapPlaying = state.isPlaying
        // État autoritatif : narration en lecture ⇒ vidéo en pause (même
        // session ExoPlayer, position vidéo conservée).
        if (state.isPlaying) runCatching { mediaPlayer.pause() }
        recapEnded = state.isEnded && state.isPrepared
        revEcouteBtn.background = pillDrawable(if (state.isPlaying) "#141D54" else "#FF6B05")
        revEcouteLabel.text = when {
            state.isPlaying -> if (fr()) "Écoute en cours…" else "Playing…"
            recapEnded -> if (fr()) "Réécouter" else "Listen again"
            else -> if (fr()) "ÉCOUTE-MOI" else "LISTEN TO ME"
        }
        revEcouteEq.visibility = if (state.isPlaying) View.VISIBLE else View.GONE
        updateRecapEqAnimation()
        // Phase A — la main suit les événements réels du lecteur, sans délai
        // simulé : en lecture elle disparaît ; en pause, en fin de lecture ou
        // prête (non lue) elle tapote à nouveau. La fin de lecture ne la
        // désactive jamais définitivement.
        if (state.isPlaying) hideRecapHand() else showRecapHand()
    }

    private fun updateRecapEqAnimation() {
        if (recapPlaying) {
            if (recapEqAnimators.isEmpty()) {
                val durations = listOf(620L, 840L, 510L)
                revEcouteEqBars.forEachIndexed { index, bar ->
                    val animator = ObjectAnimator.ofFloat(bar, View.SCALE_Y, 0.35f, 1f, 0.55f, 1f, 0.4f).apply {
                        duration = durations[index % durations.size]
                        repeatCount = ObjectAnimator.INFINITE
                    }
                    recapEqAnimators.add(animator)
                }
            }
            recapEqAnimators.forEach { if (!it.isStarted) it.start() }
        } else {
            recapEqAnimators.forEach { it.cancel() }
            recapEqAnimators.clear()
        }
    }

    // Main animée — chorégraphie du guidage tactile Sandbox (presse 1,6 s +
    // onde de contact), adaptée au bouton natif : superposition centrée sur
    // ÉCOUTE-MOI, purement visuelle (jamais tactile). Pilotée par l'état réel
    // du lecteur audio (voir updateEcouteUi) : visible tant que l'audio n'est
    // pas en lecture (prêt, pause, terminé), invisible pendant la lecture et
    // hors revue scène 1. Désactivée si l'utilisateur a coupé les animations.
    private fun showRecapHand() {
        if (!::revTapHand.isInitialized || !::revEcouteWrap.isInitialized) return
        if (revEcouteWrap.visibility != View.VISIBLE) return
        val animatorScale = android.provider.Settings.Global.getFloat(
            contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        if (animatorScale == 0f) {
            revTapHand.visibility = View.GONE
            revTapWave.visibility = View.GONE
            return
        }
        revTapHand.visibility = View.VISIBLE
        revTapWave.visibility = View.VISIBLE
        if (recapHandAnimator?.isRunning == true) return
        recapHandAnimator?.cancel()
        // Déplacements réduits de moitié avec la main (Phase A) pour conserver
        // le même geste relatif sur le bouton, inchangé.
        val restX = dp(3).toFloat() / 2f
        val restY = dp(5).toFloat() / 2f
        val centerShiftX = -dp(5).toFloat() / 2f
        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1600L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { anim ->
                val fraction = anim.animatedValue as Float
                val press = recapPressAmount(fraction)
                revTapHand.translationX = centerShiftX + restX * (1f - press)
                revTapHand.translationY = restY * (1f - press)
                val scale = 1f - 0.08f * press
                revTapHand.scaleX = scale
                revTapHand.scaleY = scale
                val wave = recapWaveState(fraction)
                revTapWave.scaleX = wave.first
                revTapWave.scaleY = wave.first
                revTapWave.alpha = wave.second
            }
        }
        recapHandAnimator = animator
        animator.start()
    }

    private fun recapPressAmount(fraction: Float): Float = when {
        fraction < 0.35f -> 0f
        fraction < 0.45f -> (fraction - 0.35f) / 0.10f
        fraction < 0.60f -> 1f
        fraction < 0.75f -> 1f - (fraction - 0.60f) / 0.15f
        else -> 0f
    }

    private fun recapWaveState(fraction: Float): Pair<Float, Float> = when {
        fraction < 0.48f -> 0.25f to 0f
        fraction < 0.54f -> {
            val step = (fraction - 0.48f) / 0.06f
            (0.25f + step * 0.35f) to (step * 0.95f)
        }
        fraction < 0.82f -> {
            val step = (fraction - 0.54f) / 0.28f
            (0.60f + step * 1.05f) to (0.95f * (1f - step))
        }
        else -> 1.65f to 0f
    }

    private fun hideRecapHand() {
        recapHandAnimator?.cancel()
        recapHandAnimator = null
        if (::revTapHand.isInitialized) revTapHand.visibility = View.GONE
        if (::revTapWave.isInitialized) revTapWave.visibility = View.GONE
    }

    private var fsActive = false
    private var fsPlayerFrame: FrameLayout? = null
    private var fsOriginalParent: ViewGroup? = null
    private var fsSavedPlayerIndex: Int = -1
    private var fsScrollView: ScrollView? = null
    private var fsRootLayout: LinearLayout? = null
    private var fsRootContainer: FrameLayout? = null
    private var fsRetourBtn: View? = null
    private var fsSavedPlayerLp: LinearLayout.LayoutParams? = null
    private var fsSavedSurfaceLp: FrameLayout.LayoutParams? = null
    private var fsSavedFrameBg: android.graphics.drawable.Drawable? = null
    private var fsSavedFrameClip: Boolean = true
    private var fsSavedRootBg: android.graphics.drawable.Drawable? = null
    private var fsSavedRootBgColor: Int? = null
    private var fsVoirGrandBtn: View? = null
    private var fsSavedVoirGrandVis: Int = View.VISIBLE
    private var fsVideoSurface: TextureView? = null
    private var fsSavedScrollY: Int = 0
    private var fsFrameLayoutListener: View.OnLayoutChangeListener? = null
    private var currentVideoWidth: Int = 0
    private var currentVideoHeight: Int = 0
    private var currentVideoPixelRatio: Float = 1f
    private val fsHiddenViews = mutableListOf<Pair<View, Int>>()

    private fun enterNativeFullscreen(
        playerFrame: FrameLayout,
        body: LinearLayout,
        scroll: ScrollView,
        rootLayout: LinearLayout,
        rootContainer: FrameLayout,
        retourBtn: View,
        voirGrandBtn: View,
        videoSurface: TextureView,
        extraHide: List<View>
    ) {
        if (fsActive) return
        val origLp = playerFrame.layoutParams as? LinearLayout.LayoutParams ?: return
        fsSavedPlayerLp = LinearLayout.LayoutParams(origLp)
        fsOriginalParent = playerFrame.parent as? ViewGroup
        fsSavedPlayerIndex = body.indexOfChild(playerFrame)
        fsSavedSurfaceLp = (videoSurface.layoutParams as? FrameLayout.LayoutParams)
            ?.let { FrameLayout.LayoutParams(it) }
        fsSavedFrameBg = playerFrame.background
        fsSavedFrameClip = playerFrame.clipToOutline
        // setBackgroundColor mute le ColorDrawable existant en place : on
        // sauvegarde un CLONE du fond (et sa couleur), jamais la référence.
        val bgAtEnter = rootLayout.background
        fsSavedRootBg = bgAtEnter?.constantState?.newDrawable()?.mutate() ?: bgAtEnter
        fsSavedRootBgColor = (bgAtEnter as? ColorDrawable)?.color
        fsVoirGrandBtn = voirGrandBtn
        fsSavedVoirGrandVis = voirGrandBtn.visibility
        voirGrandBtn.visibility = View.GONE
        fsVideoSurface = videoSurface
        fsSavedScrollY = scroll.scrollY
        fsScrollView = scroll
        fsRootLayout = rootLayout
        fsRootContainer = rootContainer
        fsRetourBtn = retourBtn
        fsPlayerFrame = playerFrame
        fsHiddenViews.clear()
        for (v in extraHide) {
            fsHiddenViews.add(v to v.visibility)
            v.visibility = View.GONE
        }
        for (i in 0 until body.childCount) {
            val child = body.getChildAt(i)
            if (child !== playerFrame && child !== voirGrandBtn) {
                fsHiddenViews.add(child to child.visibility)
                child.visibility = View.GONE
            }
        }
        rootLayout.setBackgroundColor(Color.BLACK)
        scroll.isEnabled = false
        scroll.scrollTo(0, 0)
        // V2 : le playerFrame est détaché de son body (dans le ScrollView,
        // où MATCH_PARENT ne garantit pas la hauteur d'écran) et rattaché
        // directement à rootContainer, au premier plan, en pleine surface.
        // Même TextureView, même session ExoPlayer : le détachement détruit
        // l'ancienne SurfaceTexture et VitrineMediaPlayer rattache la
        // nouvelle via onSurfaceTextureAvailable — aucun release/playFile.
        videoSurface.setTransform(null)
        videoSurface.scaleX = 1f
        videoSurface.scaleY = 1f
        (playerFrame.parent as? ViewGroup)?.removeView(playerFrame)
        playerFrame.background = ColorDrawable(Color.BLACK)
        playerFrame.clipToOutline = false
        rootContainer.addView(
            playerFrame,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        retourBtn.visibility = View.VISIBLE
        fsActive = true
        videoFullscreen = true
        applyVideoFullscreenBars(true)
        val listener = View.OnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
            if (right - left > 0 && bottom - top > 0) applyFullscreenVideoCrop()
        }
        fsFrameLayoutListener = listener
        playerFrame.addOnLayoutChangeListener(listener)
        playerFrame.post { applyFullscreenVideoCrop() }
    }

    private fun exitNativeFullscreen() {
        if (!fsActive) return
        val frame = fsPlayerFrame
        val listener = fsFrameLayoutListener
        if (frame != null && listener != null) {
            frame.removeOnLayoutChangeListener(listener)
        }
        fsFrameLayoutListener = null
        fsVideoSurface?.let {
            it.setTransform(null)
            it.scaleX = 1f
            it.scaleY = 1f
            fsSavedSurfaceLp?.let { saved -> it.layoutParams = FrameLayout.LayoutParams(saved) }
        }
        if (frame != null) {
            frame.background = fsSavedFrameBg
            frame.clipToOutline = fsSavedFrameClip
            (frame.parent as? ViewGroup)?.removeView(frame)
            val parent = fsOriginalParent
            if (parent != null) {
                val index = fsSavedPlayerIndex.coerceIn(0, parent.childCount)
                val savedLp = fsSavedPlayerLp
                if (savedLp != null) {
                    parent.addView(frame, index, LinearLayout.LayoutParams(savedLp))
                } else {
                    parent.addView(frame, index)
                }
            }
        }
        val savedBgColor = fsSavedRootBgColor
        if (savedBgColor != null) {
            fsRootLayout?.setBackgroundColor(savedBgColor)
        } else {
            fsRootLayout?.background = fsSavedRootBg
        }
        fsVoirGrandBtn?.visibility = fsSavedVoirGrandVis
        for ((v, vis) in fsHiddenViews) v.visibility = vis
        fsHiddenViews.clear()
        fsRetourBtn?.visibility = View.GONE
        fsScrollView?.let { sc -> sc.isEnabled = true; sc.scrollTo(0, fsSavedScrollY) }
        fsActive = false
        videoFullscreen = false
        applyVideoFullscreenBars(false)
        fsPlayerFrame = null
        fsOriginalParent = null
        fsSavedPlayerIndex = -1
        fsScrollView = null
        fsRootLayout = null
        fsRootContainer = null
        fsRetourBtn = null
        fsVoirGrandBtn = null
        fsVideoSurface = null
        fsSavedSurfaceLp = null
        fsSavedFrameBg = null
    }

    /**
     * CENTER_CROP du plein écran, calculé sur la taille vidéo réelle
     * (Player.Listener.onVideoSizeChanged relayée par VitrineMediaPlayer)
     * et les dimensions réellement mesurées du conteneur. La TextureView
     * est dimensionnée pour couvrir le cadre avec le ratio d'origine
     * (équivalent RESIZE_MODE_ZOOM de PlayerView) : aucun scale de la vue,
     * l'image n'est jamais déformée et le débordement est rogné par le
     * playerFrame parent, centre conservé.
     */
    private fun applyFullscreenVideoCrop() {
        val surface = fsVideoSurface ?: return
        val frame = fsPlayerFrame ?: return
        val frameW = frame.width
        val frameH = frame.height
        val lp = surface.layoutParams as? FrameLayout.LayoutParams ?: return
        var targetW = ViewGroup.LayoutParams.MATCH_PARENT
        var targetH = ViewGroup.LayoutParams.MATCH_PARENT
        val vw = currentVideoWidth
        val vh = currentVideoHeight
        if (vw > 0 && vh > 0 && frameW > 0 && frameH > 0) {
            val videoAspect = vw.toFloat() * currentVideoPixelRatio / vh.toFloat()
            val frameAspect = frameW.toFloat() / frameH.toFloat()
            if (videoAspect >= frameAspect) {
                targetW = (frameH.toFloat() * videoAspect).toInt().coerceAtLeast(frameW)
                targetH = frameH
            } else {
                targetW = frameW
                targetH = (frameW.toFloat() / videoAspect).toInt().coerceAtLeast(frameH)
            }
        }
        if (lp.width != targetW || lp.height != targetH || lp.gravity != Gravity.CENTER) {
            lp.width = targetW
            lp.height = targetH
            lp.gravity = Gravity.CENTER
            surface.layoutParams = lp
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (fsActive && event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
            exitNativeFullscreen()
            return true
        }
        return super.dispatchKeyEvent(event)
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
        }
        rootContainer.addView(webView)

        cameraOverlay = buildCameraOverlay().apply { visibility = View.GONE }
        reviewOverlay = buildReviewOverlay().apply { visibility = View.GONE }
        renderOverlay = buildRenderOverlay().apply { visibility = View.GONE }
        finalOverlay = buildFinalOverlay().apply { visibility = View.GONE }

        rootContainer.addView(cameraOverlay)
        rootContainer.addView(reviewOverlay)
        rootContainer.addView(renderOverlay)
        rootContainer.addView(finalOverlay)

        // Bloqueur des transitions protégées : ajouté en dernier, donc au-dessus
        // de la WebView et de tous les overlays. Mission écran noir : AUCUN fond
        // (transparent) — il absorbe seulement les touches pendant la navigation ;
        // l'écran courant reste visible tel quel jusqu'à la bascule atomique.
        navTransitionCover = FrameLayout(this).apply {
            visibility = View.GONE
            isClickable = true
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        rootContainer.addView(navTransitionCover)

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
            finBodyContainer.setPadding(
                dp(18) + sys.left,
                dp(12) + sys.top,
                dp(18) + sys.right,
                dp(12)
            )
            finFooterContainer.setPadding(
                dp(18) + sys.left,
                dp(10),
                dp(18) + sys.right,
                dp(16) + sys.bottom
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
            setBackgroundColor(Color.parseColor("#050505"))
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
        // Correctif fondateur (UI caméra) : badge technique circulaire en haut à
        // gauche supprimé (vue, conteneur et espace réservé) — seul le numéro de
        // scène reste visible dans la barre supérieure.
        camSceneBadge = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = "Scène 1 / 4"
        }
        camRecIndicator = TextView(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#2D3347")
            setPadding(dp(10), dp(6), dp(10), dp(6))
            text = "CAMÉRA PRÊTE"
        }
        topBar.addView(camSceneBadge, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        topBar.addView(camRecIndicator, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        camRootCol.addView(topBar)

        // Correctif fondateur (UI caméra) : aucun bandeau de consigne pendant le
        // tournage, sur aucun secteur — le composant d'affichage des consignes
        // est supprimé (les données du guide restent intactes dans les specs).

        // Centered 9:16 portrait PreviewView container
        val previewBox = FrameLayout(this).apply {
            background = pillDrawable("#0B0B10", "#33FFFFFF", radiusDp = 18)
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

        val ratioBadge = TextView(this).apply {
            text = "9:16 · Micro ouvert"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#80000000")
            setPadding(dp(10), dp(5), dp(10), dp(5))
        }
        previewBox.addView(
            ratioBadge,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply {
                topMargin = dp(12)
                marginEnd = dp(12)
            }
        )

        val previewLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply {
            topMargin = dp(4)
            bottomMargin = dp(10)
        }
        camRootCol.addView(previewBox, previewLp)

        camTimerText = TextView(this).apply {
            textSize = 21f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            text = "00:00 / 00:06"
        }
        camRootCol.addView(camTimerText)

        camProgressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progress = 0
        }
        camRootCol.addView(
            camProgressBar,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(10)).apply {
                topMargin = dp(6)
                bottomMargin = dp(10)
            }
        )

        camActionBtn = Button(this).apply {
            textSize = 15.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00")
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
            setBackgroundColor(Color.parseColor("#E60A1550"))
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
        camPermissionBackBtn = Button(this).apply {
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            background = pillDrawable("#FFFFFF")
            isAllCaps = false
            setOnClickListener { returnToGuideFromCamera() }
        }
        camPermissionPanel.addView(camPermissionMsg)
        camPermissionPanel.addView(camPermissionAllowBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(18) })
        camPermissionPanel.addView(camPermissionBackBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })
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
        // §9-V18.8 — le bouton Retour natif a été supprimé du header :
        // aucune vue de retour (bouton, icône ou zone tactile) ne peut
        // plus déclencher handleReviewBack() depuis le header de revue.
        revHeaderTitle = TextView(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            gravity = Gravity.CENTER
        }
        revHeaderBadge = TextView(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#D94C00"))
            background = pillDrawable("#FFE6D2")
            setPadding(dp(12), dp(6), dp(12), dp(6))
        }
        revQuitBtn = makeQuitButton { showQuitShootConfirmation() }
        revHeaderContainer.addView(revQuitBtn)
        revHeaderContainer.addView(revHeaderTitle, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        revHeaderContainer.addView(revHeaderBadge)
        root.addView(revHeaderContainer)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(12))
        }
        revScroll = scroll
        revBody = body
        scroll.addView(body)

        revMainTitle = TextView(this).apply {
            textSize = 23f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            setPadding(0, dp(4), 0, dp(8))
        }
        body.addView(revMainTitle)

        // Responsive 9:16 Video Preview Card
        val playerFrame = FrameLayout(this).apply {
            background = pillDrawable("#030303", radiusDp = 22)
            clipToOutline = true
        }
        revPlayerFrame = playerFrame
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
            FrameLayout.LayoutParams(dp(60), dp(60), Gravity.CENTER)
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
            textSize = 12f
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

        revRetourBtn = makeRetourButton { exitNativeFullscreen() }.apply { visibility = View.GONE }
        playerFrame.addView(
            revRetourBtn,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46), Gravity.TOP or Gravity.START).apply {
                leftMargin = dp(14)
                topMargin = dp(14)
            }
        )

        val (revW, revH) = responsivePlayerDimensions(heightFraction = 0.40f, minDp = 240, maxDp = 390)
        val playerLp = LinearLayout.LayoutParams(revW, revH).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
        }
        revVoirGrandBtn = makeVoirGrandButton {
            pauseRecapAudio()
            enterNativeFullscreen(revPlayerFrame, revBody, revScroll, root, rootContainer, revRetourBtn, revVoirGrandBtn, revTextureView, listOf(revHeaderContainer, revFooterContainer))
        }.apply { visibility = View.GONE }
        body.addView(
            revVoirGrandBtn,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(12)
                bottomMargin = dp(2)
            }
        )
        // UX V3 — ÉCOUTE-MOI entre VOIR GRAND et le lecteur, scène 1 seulement
        // (visibilité pilotée dans openSceneReview ; GONE ailleurs, aucun espace
        // réservé). La main et l'onde sont des superpositions visuelles dans le
        // même conteneur : elles n'interceptent jamais le toucher du bouton.
        revEcouteWrap = FrameLayout(this).apply {
            clipChildren = false
            clipToPadding = false
            visibility = View.GONE
        }
        revEcouteBtn = makeEcouteButton { toggleRecapAudio() }
        revEcouteWrap.addView(
            revEcouteBtn,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(46), Gravity.CENTER_HORIZONTAL
            )
        )
        revTapWave = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.parseColor("#FF8A3D"))
                setColor(Color.TRANSPARENT)
            }
            translationX = -dp(5).toFloat()
            isClickable = false
            isFocusable = false
            visibility = View.GONE
        }
        revEcouteWrap.addView(
            revTapWave,
            FrameLayout.LayoutParams(dp(36), dp(36), Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = -dp(10)
            }
        )
        revTapHand = ImageView(this).apply {
            setImageResource(R.drawable.ic_tap_hand)
            isClickable = false
            isFocusable = false
            visibility = View.GONE
        }
        // Phase A — main réduite de 50 % exactement (même position, même
        // orientation, bouton inchangé) : dp(48)/2 × dp(57)/2.
        revEcouteWrap.addView(
            revTapHand,
            FrameLayout.LayoutParams(dp(48) / 2, dp(57) / 2, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = dp(2)
            }
        )
        body.addView(
            revEcouteWrap,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(10)
            }
        )
        body.addView(playerFrame, playerLp)

        val mediaRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        revSoundBtn = Button(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111E52"))
            background = pillDrawable("#FFFFFF", "#F0E6E1", radiusDp = 18)
            isAllCaps = false
            setOnClickListener { mediaPlayer.replayWithSound() }
        }
        revPauseBtn = Button(this).apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111E52"))
            background = pillDrawable("#FFFFFF", "#F0E6E1", radiusDp = 18)
            isAllCaps = false
            setOnClickListener { toggleReviewPlayPause() }
        }
        mediaRow.addView(revSoundBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        mediaRow.addView(revPauseBtn, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) })
        body.addView(mediaRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })

        revValidationNote = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#3A4571"))
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(4))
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
            setOnClickListener { onRetakeCurrentScene() }
        }
        revNextBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#14265D")
            isAllCaps = false
            setOnClickListener { onAcceptCurrentScene() }
            // Flèche droite en icône vectorielle : le glyphe texte « → »
            // (U+2192) est mal rendu par la police de l'appareil (« ’n »).
            val arrowIcon = ContextCompat.getDrawable(context, R.drawable.ic_suivant)
            arrowIcon?.setBounds(0, 0, dp(20), dp(20))
            setCompoundDrawablesRelative(null, null, arrowIcon, null)
            compoundDrawablePadding = dp(8)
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
        rndPercentText = TextView(this).apply {
            textSize = 36f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FF5F00"))
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(8))
            text = "0%"
        }
        rndProgressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
        }
        rndStageText = TextView(this).apply {
            textSize = 15f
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
            textSize = 14f
            setTextColor(Color.parseColor("#8A1214"))
        }
        rndRetryBtn = Button(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00")
            isAllCaps = false
            setOnClickListener {
                rndErrorBox.visibility = View.GONE
                launchRealMontageRender()
            }
        }
        rndBackScenesBtn = Button(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            background = pillDrawable("#FFFFFF", "#D8CFC9")
            isAllCaps = false
            setOnClickListener { returnToSceneGuide(3) }
        }
        rndErrorBox.addView(rndErrorDetails)
        rndErrorBox.addView(rndRetryBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)).apply { topMargin = dp(14) })
        rndErrorBox.addView(rndBackScenesBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { topMargin = dp(10) })

        root.addView(rndTitle)
        root.addView(rndPercentText)
        root.addView(rndProgressBar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(12)))
        root.addView(rndStageText)
        root.addView(rndErrorBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return root
    }

    private fun buildFinalOverlay(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF9F6"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isClickable = true
        }

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        finScroll = scroll
        finBodyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        scroll.addView(finBodyContainer)

        finTitle = TextView(this).apply {
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#0A1550"))
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(10))
        }
        finBodyContainer.addView(finTitle)

        val playerFrame = FrameLayout(this).apply {
            background = pillDrawable("#030303", radiusDp = 22)
            clipToOutline = true
        }
        finPlayerFrame = playerFrame
        finTextureView = TextureView(this)
        playerFrame.addView(
            finTextureView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
        finPlayPauseBtn = Button(this).apply {
            text = "⏸"
            textSize = 20f
            setTextColor(Color.WHITE)
            background = pillDrawable("#66000000", "#FFFFFF")
            setOnClickListener {
                val playing = mediaPlayer.togglePlayPause()
                text = if (playing) "⏸" else "▶"
            }
        }
        playerFrame.addView(
            finPlayPauseBtn,
            FrameLayout.LayoutParams(dp(58), dp(58), Gravity.CENTER)
        )
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#88000000"))
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }
        finSeekBar = SeekBar(this).apply {
            max = 1000
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) mediaPlayer.seekToFraction(progress / 1000f)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }
        finTimeText = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }
        bar.addView(finSeekBar, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(finTimeText)
        playerFrame.addView(
            bar,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
        )

        finRetourBtn = makeRetourButton { exitNativeFullscreen() }.apply { visibility = View.GONE }
        playerFrame.addView(
            finRetourBtn,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46), Gravity.TOP or Gravity.START).apply {
                leftMargin = dp(14)
                topMargin = dp(14)
            }
        )

        val (finW, finH) = responsivePlayerDimensions(heightFraction = 0.42f, minDp = 240, maxDp = 400)
        finVoirGrandBtn = makeVoirGrandButton {
            enterNativeFullscreen(finPlayerFrame, finBodyContainer, finScroll, root, rootContainer, finRetourBtn, finVoirGrandBtn, finTextureView, listOf(finFooterContainer))
        }.apply { visibility = View.GONE }
        finBodyContainer.addView(
            finVoirGrandBtn,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(12)
                bottomMargin = dp(2)
            }
        )
        finBodyContainer.addView(
            playerFrame,
            LinearLayout.LayoutParams(finW, finH).apply {
                gravity = Gravity.CENTER_HORIZONTAL
            }
        )

        finReplaySoundBtn = Button(this).apply {
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111E52"))
            background = pillDrawable("#FFFFFF", "#F0E6E1")
            isAllCaps = false
            setOnClickListener { mediaPlayer.replayWithSound() }
        }
        finBodyContainer.addView(
            finReplaySoundBtn,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)).apply { topMargin = dp(10) }
        )

        finStatsText = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#1B2657"))
            background = pillDrawable("#FFFFFF", "#F0DBCF", radiusDp = 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        finBodyContainer.addView(
            finStatsText,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) }
        )

        root.addView(scroll)

        finFooterContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(10), dp(18), dp(16))
        }
        finShareBtn = Button(this).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#FF5F00")
            isAllCaps = false
            setOnClickListener { shareFinalMp4() }
        }
        finNewVideoBtn = Button(this).apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = pillDrawable("#14265D")
            isAllCaps = false
            setOnClickListener { startFreshSession() }
        }
        finFooterContainer.addView(finShareBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)))
        finFooterContainer.addView(finNewVideoBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(8) })
        root.addView(finFooterContainer)

        return root
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            // SÉCURITÉ WebView : permissions restrictives maintenues.
            // - allowFileAccess / allowContentAccess = false : le WebView ne
            //   accède à NEANT de fichier local ni de contenu content://.
            // - Compatibilité démontrée : TOUT le contenu est servi par
            //   shouldInterceptRequest sur l'hôte HTTPS local
            //   appassets.vitrinevideo.local (assets) et par les resolvers natifs
            //   (/vitrine-media/ prises de session, /vitrine-final/ vidéo finale
            //   enregistrée). Aucune permission générale n'est nécessaire.
            allowFileAccess = false
            allowContentAccess = false
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            textZoom = 100
        }
        webView.overScrollMode = View.OVER_SCROLL_NEVER
        webView.isHorizontalScrollBarEnabled = false
        webView.isVerticalScrollBarEnabled = false
        webView.addJavascriptInterface(VitrineJsBridge(), "VitrineAndroid")
        webView.webViewClient = AssetWebViewClient(this, {
            // APERÇU GRATUIT : fin de chargement de la page attendue — lève
            // la dernière condition du démasquage différé (voir onScreenChanged).
            if (pendingFreePreviewResult != null && !freePreviewFinalShown) {
                freePreviewPageReady = true
                maybeUncoverFreePreview()
            }
            pushSystemInsetsToWeb()
            pushSavedResponsesToWeb()
            pushCreationIdToWeb()
            // §9 — l'overlay caméra n'est PAS masqué à onPageReady (page chargée
            // != première image décodée). Il est masqué par onReviewVideoReady /
            // onReviewVideoError / timeout borné via hidePendingReviewOverlay().
        }, mediaResolver = { scene, videoId -> resolveMediaTake(scene, videoId, verifyIntegrity = false) },
            finalVideoResolver = { videoId, byteStart, byteEnd ->
                resolveRegisteredFinalVideo(videoId, byteStart, byteEnd, verifyIntegrity = false)
            })
        webView.loadUrl(uiRestoreInitialUrl() ?: AssetWebViewClient.ENTRY_URL)
    }

    private fun preloadTemplatePackage(templateId: String = sessionManager.templateId) {
        // V21.1 — capture de l'identité de session et de la génération demandées
        // au démarrage du chargement asynchrone : un résultat terminé pour une
        // génération dépassée ou une session changée ne peut jamais installer
        // un package devenu obsolète.
        val requestedTemplateId = templateId
        val generation = packageLoadCoordinator.begin(requestedTemplateId)
        ioExec.execute {
            runCatching { TemplatePackageRepository.ensureLoaded(applicationContext, templateId) }
                .onSuccess { pkg ->
                    val decision = packageLoadCoordinator.decide(
                        generation,
                        requestedTemplateId,
                        sessionManager.templateId,
                        pkg
                    )
                    when (decision) {
                        com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT -> {
                            if (com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isBeautySession(requestedTemplateId)) {
                                // Branche A — session Beauty active : la coordinatrice
                                // a déjà vérifié identité + version + plan canonique.
                                loadedPackage = pkg
                                sessionManager.configureForPackage(pkg)
                            } else {
                                // Branche B — autres secteurs : vérification identité
                                // historique conservée (compatibilité T1 réservée).
                                val identityOk = pkg.templateId == requestedTemplateId ||
                                    com.vitrinevideo.engine.interpreter.BeautyT1ContractParser.isCompatiblePackageIdentity(pkg.templateId, requestedTemplateId) ||
                                    com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isAllowedBinding(requestedTemplateId, pkg.templateId)
                                if (identityOk) {
                                    loadedPackage = pkg
                                    sessionManager.configureForPackage(pkg)
                                } else {
                                    android.util.Log.w("VitrineRouting",
                                        "STALE_LOAD_REJECTED non-Beauty id mismatch: $requestedTemplateId -> ${pkg.templateId}")
                                }
                            }
                        }
                        else -> android.util.Log.w("VitrineRouting",
                            "STALE_LOAD_REJECTED $decision $requestedTemplateId -> ${pkg.templateId}")
                    }
                }
        }
    }

    private fun pushSavedResponsesToWeb() {
        val json = JSONObject(sessionManager.responses as Map<*, *>).toString()
        val quoted = JSONObject.quote(json)
        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.restoreResponses($quoted);", null)
    }

    // Écrans restaurables après mort du processus : miroir natif de
    // RESTORABLE_SCREENS (pont JS), hors écrans résultat et aperçu gratuit.
    // Aucun registre durable du résultat final n'existe côté natif : la
    // reprise conserve alors les scènes validées et les réponses (travail
    // jamais perdu) et l'utilisateur peut relancer la génération.
    // Restauration UI à usage unique par processus : voir onWebReady.
    private var uiRestorePushed: Boolean = false

    // Mode immersif « Voir grand » ouvert sur une prévisualisation (les
    // barres système sont alors masquées ; voir setVideoFullscreen).
    private var videoFullscreen: Boolean = false

    private val restorableUiScreens = setOf(
        "s-lang", "s-intro", "s-sector", "s-specialty",
        "s-presentation-commerce", "s-formats-commerce", "s-presentation-resto", "s-formats-resto",
        "s-presentation-beaute", "s-formats-beaute", "s-montre", "s-questions",
        "s-guide-intro", "s-film-intro", "s-capture", "s-review", "s-loading",
        "s-pays", "s-abo-choix", "s-payer", "s-abonnement", "s-active-express",
        "s-active-pro", "s-renouvellement", "s-echec", "s-no-network", "s-expire"
    )

    /**
     * URL initiale de reprise (C4) : si un checkpoint UI durable correspond
     * à la session restaurée, charger directement la page de l'écran exact
     * (miroir de routeForScreen du pont) plutôt que l'accueil — ni flash
     * d'écran de démarrage, ni second chargement. Null = démarrage normal.
     */
    private fun uiRestoreInitialUrl(): String? {
        val ui = synchronized(sessionManager) { sessionManager.loadUiCheckpoint() } ?: return null
        if (ui.optString("creationId", "") != sessionManager.creationId) return null
        val screenId = ui.optString("screenId", "")
        if (screenId !in restorableUiScreens) return null
        return routeUrlForCheckpoint(screenId, ui)
    }

    /** Mêmes chemins et mêmes paramètres, dans le même ordre, que routeForScreen/route() du pont (langue d'abord). */
    private fun routeUrlForCheckpoint(screenId: String, ui: JSONObject): String? {
        val lang = ui.optString("language", ui.optString("lang", "fr")).ifBlank { "fr" }
        val format = ui.optString("format", "").ifBlank { "t1" }
        val specialty = ui.optString("specialty", "").ifBlank { "coiffeur" }
        val beautyExtra = if (ui.optString("sector", "") == "beaute") {
            "&specialite=${android.net.Uri.encode(specialty)}"
        } else {
            ""
        }
        val scene = ui.optInt("sceneIndex", 0).coerceIn(0, 3) + 1
        val country = ui.optString("country", "")
        val base = "https://${AssetWebViewClient.HOST}/mockup/v17/"
        val langParam = "lang=${android.net.Uri.encode(lang)}"
        val encFormat = android.net.Uri.encode(format)
        return when (screenId) {
            "s-lang" -> "${base}etapes/index.html?$langParam&ecran=langue"
            "s-intro" -> "${base}etapes/index.html?$langParam&ecran=accueil"
            "s-abonnement" -> "${base}etapes/index.html?$langParam&ecran=abonnement"
            "s-active-express" -> "${base}etapes/index.html?$langParam&ecran=actif-express"
            "s-active-pro" -> "${base}etapes/index.html?$langParam&ecran=actif-pro"
            "s-expire" -> "${base}etapes/index.html?$langParam&ecran=expire"
            "s-no-network" -> "${base}etapes/index.html?$langParam&ecran=hors-ligne"
            "s-echec" -> "${base}suite/index.html?$langParam&ecran=echec&format=$encFormat"
            "s-renouvellement" -> "${base}renouvellement/index.html?$langParam"
            "s-sector" -> "${base}parcours/index.html?$langParam&ecran=secteurs"
            "s-specialty" -> "${base}parcours/index.html?$langParam&ecran=specialites"
            "s-formats-beaute" -> "${base}parcours/index.html?$langParam&ecran=formats-beaute&specialite=${android.net.Uri.encode(specialty)}"
            "s-presentation-commerce" -> "${base}presentations/index.html?$langParam&ecran=commerce"
            "s-presentation-resto" -> "${base}presentations/index.html?$langParam&ecran=restauration"
            "s-presentation-beaute" -> "${base}presentations/index.html?$langParam&ecran=${android.net.Uri.encode(specialty)}"
            "s-formats-commerce" -> "${base}formats/index.html?$langParam&secteur=commerce"
            "s-formats-resto" -> "${base}formats/index.html?$langParam&secteur=restauration"
            "s-montre" -> "${base}index.html?$langParam&format=$encFormat$beautyExtra"
            "s-questions" -> "${base}suite/index.html?$langParam&ecran=questions&format=$encFormat"
            "s-guide-intro" -> "${base}avant-tournage/guide-intro.html?$langParam&format=$encFormat$beautyExtra&scene=$scene"
            "s-film-intro" -> "${base}avant-tournage/parle-fort.html?$langParam&format=$encFormat$beautyExtra&scene=$scene"
            "s-capture" -> "${base}scenes/guide.html?$langParam&format=$encFormat$beautyExtra&scene=$scene"
            "s-loading" -> "${base}suite/index.html?$langParam&ecran=chargement&format=$encFormat"
            "s-review" -> "${base}previsualisation/vue.html?$langParam&format=$encFormat$beautyExtra&scene=$scene"
            "s-pays" -> "${base}pays/index.html?$langParam"
            "s-abo-choix" -> "${base}pass/index.html?$langParam" +
                if (country.isNotBlank()) "&country=${android.net.Uri.encode(country)}" else ""
            "s-payer" -> "${base}pass/index.html?$langParam" +
                if (country.isNotBlank()) "&country=${android.net.Uri.encode(country)}&ecran=payer" else "&ecran=payer"
            else -> null
        }
    }

    /**
     * Payload de reprise (C4) pour VitrineNativeCallback.restoreSessionUi :
     * checkpoint UI + réponses (le natif fait foi, le checkpoint complète
     * pour un formulaire pas encore soumis) + prises validées décrites par
     * leurs URIs média de session. Le pont revérifie chaque prise contre
     * l'autorité native : une prise non validée ne peut pas revenir comme
     * validée. Null si le checkpoint ne correspond pas à la session courante.
     */
    private fun buildUiRestorePayload(ui: JSONObject): String? {
        val screenId = ui.optString("screenId", "")
        synchronized(sessionManager) {
            if (ui.optString("creationId", "") != sessionManager.creationId) return null
            if (screenId !in restorableUiScreens) return null
            val captures = JSONArray()
            val takes = sessionManager.progression.allValidatedTakes().sortedBy { it.sceneIndex }
            for (take in takes) {
                val scene1Based = (take.sceneIndex + 1).coerceIn(1, 4)
                val uri = mediaUriForTake(scene1Based, take) ?: continue
                val videoId = sessionManager.progression.getValidatedSceneVideoId(take.sceneIndex) ?: take.sha256
                captures.put(JSONObject().apply {
                    put("scene", scene1Based)
                    put("creationId", sessionManager.creationId)
                    put("videoId", videoId)
                    put("videoUri", uri)
                    put("validated", true)
                })
            }
            val mergedResponses = JSONObject()
            ui.optJSONObject("answers")?.let { fromUi ->
                val keys = fromUi.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    mergedResponses.put(key, fromUi.optString(key, ""))
                }
            }
            for ((key, value) in sessionManager.responses) mergedResponses.put(key, value)
            val payload = JSONObject().apply {
                put("protocolVersion", 1)
                put("uiStateJson", ui.toString())
                put("templateId", sessionManager.templateId)
                put("screenId", screenId)
                put("sceneIndex", ui.optInt("sceneIndex", 0).coerceIn(0, 3))
                put("language", ui.optString("language", ui.optString("lang", "")))
                put("sector", ui.optString("sector", ""))
                put("specialty", ui.optString("specialty", ""))
                put("format", ui.optString("format", ""))
                put("country", ui.optString("country", ""))
                put("responses", mergedResponses)
                put("validatedCaptures", captures)
            }
            return payload.toString()
        }
    }

    private fun getSceneGuideSpec(sceneIndex: Int): SceneCaptureGuideSpec {
        val pkg = loadedPackage
        // V21 — le package chargé ne peut servir de guide que s'il correspond
        // exactement (identité + version) à la session actuelle. Un cache stale
        // ou un chargement asynchrone obsolète fournirait les consignes du mauvais
        // gabarit ; on bloque la capture et on lève une erreur explicite.
        val exactBeautyPkg = if (pkg != null &&
            com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isBeautySession(sessionManager.templateId) &&
            com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isExactBinding(sessionManager.templateId, pkg)
        ) pkg else null
        if (exactBeautyPkg != null && sceneIndex in exactBeautyPkg.captureGuides.indices) {
            // V21.2 — le package source exact est validé ; seule la consigne
            // affichée sur la caméra est personnalisée pour les neuf identités Beauty.
            return com.vitrinevideo.app.flow.BeautyCameraPromptCustomizer.customize(
                beautySessionId = sessionManager.templateId,
                pkg = exactBeautyPkg,
                sceneIndex = sceneIndex,
                french = fr()
            ) ?: exactBeautyPkg.captureGuides[sceneIndex]
        }
        // §9-V18.9 — pour les neuf formats Beauty, le package source exact doit être
        // chargé et validé avant toute prise : aucun fallback de durée/promp n'est
        // autorisé. Une erreur exploitable est produite, les réponses sont conservées
        // et le chargement peut être réessayé.
        if (com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isBeautySession(sessionManager.templateId)) {
            throw IllegalStateException(
                "Package source Beauty non disponible : ${sessionManager.templateId}"
            )
        }
        val fallbackDurs = when {
            sessionManager.templateId == "COMMERCE-T1" -> listOf(8, 10, 9, 11)
            else -> listOf(6, 8, 7, 9)
        }
        // V20 — les prompts de guide fallback beauté s'appliquent à toutes les
        // sessions Beauty (T1/T2/T4), pas uniquement aux anciennes capture-only.
        val beautySession = com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isBeautySession(sessionManager.templateId)
        val fallbackPrompts = if (beautySession) {
            if (sessionManager.templateId.endsWith("-T4")) listOf(
                "CADRE ASSEZ LARGE.",
                "CHANGE DE CADRAGE POUR PRÉSENTER.",
                "APPROCHE-TOI ET RESTE STABLE.",
                "LAISSE DE LA PLACE POUR LE TEXTE DE FIN."
            ) else if (sessionManager.templateId.endsWith("-T2")) listOf(
                "MONTRE LE POINT DE DÉPART DE LA PRESTATION.",
                "FILME UN SEUL GESTE QUE L’ON PEUT BIEN SUIVRE.",
                "MONTRE DE PRÈS LE DÉTAIL À FAIRE REMARQUER.",
                "MONTRE LE RÉSULTAT SUR LA MÊME PERSONNE ET LA MÊME ZONE."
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
            !beautySession -> null
            sessionManager.templateId.endsWith("-T4") -> listOf("Découvrir", "Présenter", "Détail", "Terminer")
            sessionManager.templateId.endsWith("-T2") -> listOf("DÉPART", "GESTE", "DÉTAIL", "RÉSULTAT")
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
        if (fsActive) exitNativeFullscreen()
        // UX V3 — quitter la revue arrête la narration (instance réutilisable,
        // aucune libération du lecteur vidéo ici).
        if (target != OverlayState.REVIEW) stopRecapAudio()
        overlayState = target
        cameraOverlay.visibility = if (target == OverlayState.CAMERA) View.VISIBLE else View.GONE
        reviewOverlay.visibility = if (target == OverlayState.REVIEW) View.VISIBLE else View.GONE
        renderOverlay.visibility = if (target == OverlayState.RENDERING) View.VISIBLE else View.GONE
        finalOverlay.visibility = if (target == OverlayState.FINAL_PLAYER) View.VISIBLE else View.GONE
        updateSystemBarsAppearance()
    }

    // La création active est l'autorité : le pont la reçoit à chaque (re)chargement
    // de page (onWebReady / AssetWebViewClient.onPageReady) via VitrineNativeCallback.adoptCreationId.
    private fun pushCreationIdToWeb() {
        val quoted = JSONObject.quote(sessionManager.creationId)
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.adoptCreationId($quoted);",
            null
        )
    }

    private fun finalVideoId(value: String?): String? =
        value?.trim()?.lowercase()?.takeIf { Regex("^[0-9a-f]{64}$").matches(it) }

    /**
     * Formate des bytes en hexagone minuscule, compatible API 23+
     * (java.util.HexFormat n'existe qu'à partir d'API 33).
     */
    private fun hexOf(bytes: ByteArray): String {
        val out = StringBuilder(bytes.size * 2)
        for (byte in bytes) {
            val v = byte.toInt() and 0xFF
            out.append(HEX_DIGITS[v ushr 4])
            out.append(HEX_DIGITS[v and 0x0F])
        }
        return out.toString()
    }

    /**
     * Calcule le manifeste d'intégrité par tranches (SHA-256 de chaque chunk de
     * FINAL_VIDEO_CHUNK_SIZE octets) d'un fichier. Utilisé une seule fois à l'enregistrement
     * du résultat ; la lecture finale vérifie ensuite les tranches servies.
     */
    private fun computeFinalVideoChunkManifest(file: File): List<String> {
        val manifest = mutableListOf<String>()
        val buffer = ByteArray(FINAL_VIDEO_CHUNK_SIZE)
        file.inputStream().use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                digest.update(buffer, 0, read)
                manifest += hexOf(digest.digest())
            }
        }
        return manifest
    }

    /**
     * Vérifie que les bytes d'un fichier dans la plage [start, end] correspondent
     * au manifeste enregistré. Aucune lecture hors du registre : le fichier est
     * toujours issu d'un enregistrement confiné. Coût proportionnel à la plage
     * servie, niveau de protection équivalent au SHA-256 complet.
     */
    private fun verifyFinalVideoRange(file: File, manifest: List<String>, chunkSize: Int, start: Long, end: Long): Boolean {
        if (manifest.isEmpty() || chunkSize <= 0) return false
        val total = file.length()
        if (total <= 0L) return false
        val clampedEnd = end.coerceIn(0L, total - 1L)
        val firstChunk = (start / chunkSize.toLong()).toInt().coerceIn(0, manifest.lastIndex)
        val lastChunk = (clampedEnd / chunkSize.toLong()).toInt().coerceIn(0, manifest.lastIndex)
        val buffer = ByteArray(chunkSize)
        file.inputStream().use { input ->
            // Positionnement au début de la première tranche à vérifier
            var skip = firstChunk.toLong() * chunkSize.toLong()
            while (skip > 0L) {
                val skipped = input.skip(skip)
                if (skipped <= 0L) return false
                skip -= skipped
            }
            for (chunkIndex in firstChunk..lastChunk) {
                val read = input.read(buffer)
                if (read <= 0) return false
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                digest.update(buffer, 0, read)
                if (hexOf(digest.digest()) != manifest[chunkIndex]) return false
            }
        }
        return true
    }

    private fun finalOutputMetaFile(): File = File(filesDir, "vitrine-final-outputs.json")

    private fun isFinalOutputPathConfined(path: String): Boolean = runCatching {
        val canonical = File(path).canonicalPath
        val roots = listOfNotNull(filesDir.canonicalPath, getExternalFilesDir(null)?.canonicalPath).distinct()
        roots.any { root -> canonical.startsWith(root + File.separator) }
    }.getOrDefault(false)

    private fun loadFinalOutputRegistry() {
        runCatching {
            val file = finalOutputMetaFile()
            if (!file.isFile) return@runCatching
            val array = JSONArray(file.readText(Charsets.UTF_8))
            synchronized(finalVideoLock) {
                registeredFinalVideos.clear()
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val videoId = finalVideoId(item.optString("videoId")) ?: continue
                    val absolutePath = item.optString("absolutePath")
                    val lengthBytes = item.optLong("lengthBytes", -1L)
                    val creationId = item.optString("creationId")
                    val publishedLocation = item.optString("publishedLocation")
                    val templateId = item.optString("templateId")
                    if (absolutePath.isBlank() || lengthBytes <= 0L || templateId.isBlank() ||
                        !Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$").matches(creationId) ||
                        !isFinalOutputPathConfined(absolutePath)
                    ) continue
                    val candidate = File(absolutePath)
                    if (!candidate.isFile || candidate.length() != lengthBytes) continue
                    // SÉCURITÉ : au redémarrage, aucun résultat n'est restauré
                    // dont l'intégrité n'est pas vérifiée. La taille seule ne
                    // suffit pas : l'empreinte SHA-256 du fichier doit correspondre
                    // à l'empreinte enregistrée (videoId).
                    val actualFingerprint = runCatching {
                        com.vitrinevideo.engine.timeline.PreFlightValidator.sha256File(candidate)
                    }.getOrNull()?.lowercase()
                    if (actualFingerprint == null || actualFingerprint != videoId) continue
                    // §3 IDEMPOTENCE : le marqueur `exported` est restitué tel quel.
                    // S'il est vrai, cette publicité a déjà été exportée (et donc
                    // débité une fois). Les exportations suivantes ne redébitent
                    // pas. S'il est absent (enregistrements plus anciens), la vidéo
                    // est traitée comme non exportée.
                    val exported = item.optBoolean("exported", false)
                    // Manifeste de tranches : récupéré depuis le registre, ou
                    // recalculé si absent (enregistrements plus anciens). Le
                    // fichier est déjà vérifié par empreinte complète ci-dessus.
                    val storedChunkSize = item.optInt("chunkSize", FINAL_VIDEO_CHUNK_SIZE)
                    val storedManifest = item.optJSONArray("chunkManifest")
                    val chunkManifest = if (storedManifest != null) {
                        (0 until storedManifest.length()).map { storedManifest.optString(it) }.filter { it.isNotBlank() }
                    } else {
                        computeFinalVideoChunkManifest(candidate)
                    }
                    registeredFinalVideos[videoId] = RegisteredFinalVideo(
                        videoId = videoId,
                        absolutePath = candidate.canonicalPath,
                        lengthBytes = lengthBytes,
                        creationId = creationId,
                        publishedLocation = publishedLocation,
                        templateId = templateId,
                        exported = exported,
                        chunkManifest = chunkManifest,
                        chunkSize = if (storedChunkSize > 0) storedChunkSize else FINAL_VIDEO_CHUNK_SIZE
                    )
                }
                while (registeredFinalVideos.size > 20) {
                    registeredFinalVideos.remove(registeredFinalVideos.keys.first())
                }
            }
        }.onFailure { android.util.Log.w("VitrineFinalVideo", "final output registry ignored: ${it.message}") }
    }

    /**
     * Persiste le registre des vidéos finales par écriture ATOMIQUE et DURABLE
     * vérifiée : écriture dans un fichier temporaire, synchronisation (fsync),
     * déplacement atomique, puis RELECTURE et comparaison du contenu. Une erreur
     * de sauvegarde n'est JAMAIS simplement journalisée : la fonction retourne
     * false et l'appelant doit refuser de déclarer le rendu prêt.
     */
    private fun persistFinalOutputRegistry(): Boolean {
        synchronized(finalVideoLock) {
            return runCatching {
                val array = JSONArray()
                registeredFinalVideos.values.toList().takeLast(20).forEach { record ->
                    array.put(JSONObject().apply {
                        put("videoId", record.videoId)
                        put("absolutePath", record.absolutePath)
                        put("lengthBytes", record.lengthBytes)
                        put("creationId", record.creationId)
                        put("publishedLocation", record.publishedLocation)
                        put("templateId", record.templateId)
                        put("exported", record.exported)
                        put("chunkSize", record.chunkSize)
                        put("chunkManifest", JSONArray(record.chunkManifest))
                    })
                }
                val payload = array.toString()
                val target = finalOutputMetaFile()
                val tmp = File(filesDir, "vitrine-final-outputs.json.tmp")
                // 1) Écriture temporaire + synchronisation disque
                java.io.RandomAccessFile(tmp, "rw").use { raf ->
                    raf.setLength(0)
                    raf.write(payload.toByteArray(Charsets.UTF_8))
                    raf.fd.sync()
                }
                // 2) Déplacement atomique
                java.nio.file.Files.move(
                    tmp.toPath(),
                    target.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE
                )
                // 3) Vérification : le fichier cible existe, est lisible et le
                //    contenu relue est exactement celui qu'on a écrit.
                if (!target.isFile || target.length() != payload.toByteArray(Charsets.UTF_8).size.toLong()) {
                    throw IllegalStateException("le registre des vidéos finales n'a pas été écrit durablement")
                }
                if (target.readText(Charsets.UTF_8) != payload) {
                    throw IllegalStateException("le registre des vidéos finales relue ne correspond pas à l'état mémoire")
                }
                true
            }.getOrElse {
                android.util.Log.e("VitrineFinalVideo", "cannot persist final output registry: ${it.message}")
                false
            }
        }
    }

    private fun registerFinalVideo(
        videoId: String,
        mp4File: File,
        creationId: String,
        publishedLocation: String,
        templateId: String
    ): RegisteredFinalVideo {
        val canonicalVideoId = finalVideoId(videoId)
            ?: throw IllegalArgumentException("Empreinte de la vidéo finale invalide")
        if (!isFinalOutputPathConfined(mp4File.absolutePath)) {
            throw IllegalArgumentException("Le MP4 final est hors des emplacements autorisés")
        }
        if (!mp4File.isFile || mp4File.length() <= 0L) {
            throw IllegalArgumentException("Le MP4 final est absent ou vide")
        }
        // Manifeste d'intégrité par tranches, calculé une fois à l'enregistrement.
        val chunkManifest = computeFinalVideoChunkManifest(mp4File)
        val record = RegisteredFinalVideo(
            videoId = canonicalVideoId,
            absolutePath = mp4File.canonicalPath,
            lengthBytes = mp4File.length(),
            creationId = creationId,
            publishedLocation = publishedLocation,
            templateId = templateId,
            exported = false,
            chunkManifest = chunkManifest,
            chunkSize = FINAL_VIDEO_CHUNK_SIZE
        )
        synchronized(finalVideoLock) {
            registeredFinalVideos.remove(canonicalVideoId)
            registeredFinalVideos[canonicalVideoId] = record
            while (registeredFinalVideos.size > 20) registeredFinalVideos.remove(registeredFinalVideos.keys.first())
        }
        // SÉCURITÉ : la persistance vérifiée est une condition de prêt. Si elle
        // échoue, le rendu ne peut pas être déclaré prêt (receiveRender ready).
        if (!persistFinalOutputRegistry()) {
            synchronized(finalVideoLock) { registeredFinalVideos.remove(canonicalVideoId) }
            throw IllegalStateException("Le registre des vidéos finales n'a pas pu être persisté durablement")
        }
        lastRenderedMp4 = mp4File
        lastPublishedLocation = publishedLocation
        return record
    }

    private fun replaceFinalPublishedLocation(record: RegisteredFinalVideo, publishedLocation: String): RegisteredFinalVideo {
        val updated = record.copy(publishedLocation = publishedLocation)
        synchronized(finalVideoLock) {
            registeredFinalVideos[record.videoId] = updated
        }
        if (!persistFinalOutputRegistry()) {
            synchronized(finalVideoLock) { registeredFinalVideos[record.videoId] = record }
            throw IllegalStateException("Le registre des vidéos finales n'a pas pu être persisté durablement")
        }
        lastPublishedLocation = publishedLocation
        return updated
    }

    /**
     * §3 IDEMPOTENCE — marque l'export public (ENREGISTRER ou PARTAGER) effectué
     * pour cette publicité. Une même vidéo est débité une seule fois : le premier
     * export réussi consomme le crédit ; les exportations suivantes (ENREGISTRER
     * après PARTAGER, ou inverse) sur la même vidéo ne provoquent aucun second
     * débit.
     *
     * Retourne `true` si cet appel a marqué l'export (premier export -> le débit
     * doit être consommé), `false` si la publicité était déjà exportée (le débit
     * a déjà été consommé, aucun nouveau débit). L'opération est atomique
     * (verrou `finalVideoLock`) et persistée pour résister aux interruptions,
     * relances et doubles clics.
     */
    private fun markExported(record: RegisteredFinalVideo): Boolean {
        synchronized(finalVideoLock) {
            val current = registeredFinalVideos[record.videoId] ?: return false
            if (current.exported) return false
            val updated = current.copy(exported = true)
            registeredFinalVideos[record.videoId] = updated
            if (!persistFinalOutputRegistry()) {
                registeredFinalVideos[record.videoId] = current
                throw IllegalStateException("Le registre des vidéos finales n'a pas pu être persisté durablement après export")
            }
            return true
        }
    }

    private fun findRegisteredFinalVideo(videoId: String): RegisteredFinalVideo? {
        val canonicalVideoId = finalVideoId(videoId) ?: return null
        return synchronized(finalVideoLock) { registeredFinalVideos[canonicalVideoId] }
    }

    /**
     * Résolution sécurisée de la vidéo finale pour le service HTTPS local.
     *
     * - `verifyIntegrity = true` : vérification complète SHA-256 (partage,
     *   sauvegarde, relecture de publication).
     * - `verifyIntegrity = false` (chemin de service) : vérification par
     *   manifeste de tranches sur la plage servie [byteStart, byteEnd]. La taille
     *   seule n'est JAMAIS une preuve : les bytes effectivement servis sont
     *   comparés à l'empreinte enregistrée. Pour une requête plein fichier
     *   (byteEnd < 0), toutes les tranches sont vérifiées (niveau identique au
     *   SHA-256 complet, sans recalcul répété à chaque requête Range).
     * Aucun accès à un fichier hors session/registre : le chemin est toujours
     * issu d'un enregistrement confiné.
     */
    private fun resolveRegisteredFinalVideo(
        videoId: String,
        byteStart: Long = 0L,
        byteEnd: Long = -1L,
        verifyIntegrity: Boolean = false
    ): com.vitrinevideo.app.bridge.ResolvedMediaTake? {
        val record = findRegisteredFinalVideo(videoId) ?: return null
        return runCatching {
            if (!isFinalOutputPathConfined(record.absolutePath)) return null
            val file = File(record.absolutePath)
            if (!file.isFile || file.length() != record.lengthBytes) return null
            if (verifyIntegrity) {
                val actual = com.vitrinevideo.engine.timeline.PreFlightValidator.sha256File(file).lowercase()
                if (actual != record.videoId) return null
            } else {
                val total = file.length()
                if (total <= 0L) return null
                val start = when {
                    byteStart < 0L && byteEnd >= 0L -> (total - byteEnd).coerceAtLeast(0L) // plage de fin
                    byteStart < 0L -> 0L // fichier complet
                    else -> byteStart.coerceIn(0L, total - 1L)
                }
                val end = when {
                    byteEnd < 0L -> total - 1L
                    else -> byteEnd.coerceIn(0L, total - 1L)
                }
                if (start > end) return null
                if (!verifyFinalVideoRange(file, record.chunkManifest, record.chunkSize, start, end)) return null
            }
            com.vitrinevideo.app.bridge.ResolvedMediaTake(file.canonicalPath, file.length())
        }.getOrNull()
    }

    private fun finalVideoUriFor(videoId: String): String? =
        finalVideoId(videoId)?.let { "https://${AssetWebViewClient.HOST}/vitrine-final/$it.mp4" }

    private fun safeJsonRequestId(value: String?): Boolean =
        !value.isNullOrBlank() && value.length <= 256

    private fun sendRenderReceive(
        requestId: String?,
        creationId: String,
        renderStatus: String,
        progress: Int? = null,
        videoId: String? = null,
        videoUri: String? = null,
        durationSec: Double? = null,
        aspectRatio: String? = null
    ): Boolean {
        if (!safeJsonRequestId(requestId) || creationId.isBlank()) return false
        val payload = JSONObject().apply {
            put("requestId", requestId)
            put("creationId", creationId)
            put("renderStatus", renderStatus)
            if (progress != null) put("progress", progress.coerceIn(0, 100))
            if (videoId != null) put("videoId", videoId)
            if (videoUri != null) put("videoUri", videoUri)
            if (durationSec != null && durationSec.isFinite() && durationSec >= 0.0) put("duration", durationSec)
            if (aspectRatio != null) put("aspectRatio", aspectRatio)
        }
        val json = payload.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")
        mainHandler.post {
            webView.evaluateJavascript(
                "window.vitrineParcours && window.vitrineParcours.receiveRender($json);",
                null
            )
        }
        return true
    }

    private fun sendOutputActionReceive(
        action: String,
        status: String,
        requestId: String?,
        operationId: String,
        record: RegisteredFinalVideo
    ) {
        if ((action != "share" && action != "save") || !safeJsonRequestId(requestId)) return
        val payload = JSONObject().apply {
            put("action", action)
            put("status", status)
            put("requestId", requestId)
            put("operationId", operationId)
            put("creationId", record.creationId)
            put("videoId", record.videoId)
        }
        val json = payload.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")
        mainHandler.post {
            webView.evaluateJavascript(
                "window.vitrineParcours && window.vitrineParcours.receiveAction($json);",
                null
            )
        }
    }

    private fun sendOutputResult(status: String, record: RegisteredFinalVideo) {
        val payload = JSONObject().apply {
            put("status", status)
            put("creationId", record.creationId)
            put("videoId", record.videoId)
            put("language", currentLang)
        }
        val json = payload.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")
        mainHandler.post {
            webView.evaluateJavascript(
                "window.VitrineNativeCallback && window.VitrineNativeCallback.onOutputResult($json);",
                null
            )
        }
    }

    private fun ensurePublishedFinalVideo(record: RegisteredFinalVideo): Pair<RegisteredFinalVideo, Boolean>? {
        val verifiedLocal = resolveRegisteredFinalVideo(record.videoId, verifyIntegrity = true) ?: return null
        if (TemplatePackageRepository.verifyPublishedFinalVideo(this, record.publishedLocation, verifiedLocal.lengthBytes, record.videoId)) {
            return record to true
        }
        val file = File(verifiedLocal.absolutePath)
        val republished = runCatching {
            TemplatePackageRepository.publishFinalVideo(applicationContext, file, record.creationId, record.templateId)
        }.getOrNull() ?: return null
        val updated = replaceFinalPublishedLocation(record, republished)
        return updated to true
    }

    private fun shareRegisteredFinalVideo(record: RegisteredFinalVideo, requestId: String, operationId: String): Boolean {
        val verified = resolveRegisteredFinalVideo(record.videoId, verifyIntegrity = true) ?: return false
        val file = File(verified.absolutePath)
        val sharedUri = runCatching {
            FileProvider.getUriForFile(this@MainActivity, "$packageName.fileprovider", file)
        }.getOrElse { failure ->
            android.util.Log.e("VitrineFinalVideo", "FileProvider cannot serve the final MP4: ${failure.message}")
            return false
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, sharedUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        sendOutputActionReceive("share", "pending", requestId, operationId, record)
        try {
            startActivity(Intent.createChooser(sendIntent, if (fr()) "Partager ta publicité" else "Share your ad"))
        } catch (error: android.content.ActivityNotFoundException) {
            android.util.Log.w("VitrineFinalVideo", "no video/mp4 share handler: ${error.message}")
            return false
        }
        sendOutputActionReceive("share", "success", requestId, operationId, record)
        sendOutputResult("share_opening", record)
        return true
    }

    // Résout une requête média du WebView vers le fichier d'une prise de la SESSION
    // ACTIVE. N'ouvre jamais un fichier hors du dossier de la création courante,
    // exige l'empreinte SHA-256 de la prise, et la recalcule à chaque ouverture :
    // un octet altéré hors session est indiffusable. Appelé sur le thread d'interception WebView.
    private fun resolveMediaTake(scene1Based: Int, videoId: String, verifyIntegrity: Boolean = true): com.vitrinevideo.app.bridge.ResolvedMediaTake? {
        if (scene1Based !in 1..4) return null
        val canonicalId = videoId.lowercase()
        if (!Regex("^[0-9a-f]{64}$").matches(canonicalId)) return null
        val take = synchronized(sessionManager) { sessionManager.progression.getReviewableTake(scene1Based - 1) } ?: return null
        if (!take.sha256.equals(canonicalId, ignoreCase = true)) return null
        val file = File(take.filePath)
        val sessionDir = runCatching { File(sessionManager.sessionsRootDir, sessionManager.creationId).canonicalPath }.getOrNull() ?: return null
        val canonical = runCatching { file.canonicalPath }.getOrNull() ?: return null
        if (canonical != sessionDir && !canonical.startsWith(sessionDir + File.separator)) return null
        if (!file.isFile) return null
        val length = file.length()
        if (length <= 0L) return null
        // Intégrité octet par octet : facultative seulement pour l'annonce d'URI
        // (le consommateur revérifie systématiquement à l'ouverture et à l'acceptation).
        if (verifyIntegrity) {
            val actual = runCatching { com.vitrinevideo.engine.timeline.PreFlightValidator.sha256File(file) }.getOrNull() ?: return null
            if (!actual.equals(canonicalId, ignoreCase = true)) return null
        }
        android.util.Log.i("VitrineTransfer", "MEDIA_RESOLVED scene=$scene1Based videoId=$canonicalId size=$length path=$canonical")
        return com.vitrinevideo.app.bridge.ResolvedMediaTake(canonical, length)
    }

    // URI de lecture diffusée par le serveur média local (206/Range) ; aucune
    // autorisation de fichier n'est exposée au WebView.
    private fun mediaUriForTake(scene1Based: Int, take: com.vitrinevideo.app.flow.CapturedSceneTake): String? =
        // §6 — vérifier l'empreinte SHA-256 AVANT d'annoncer la disponibilité de
        // l'URI. Cette vérification s'exécute sur le thread de callback CameraX
        // (pas le thread d'interception WebView), donc elle ne bloque pas la
        // livraison du flux. Le flux de lecture (mediaResolver) ne recalcule pas
        // le SHA-256 à chaque requête HTTP : l'intégrité est déjà garantie par
        // la finalisation et par cette annonce vérifiée.
        resolveMediaTake(scene1Based, take.sha256, verifyIntegrity = true)
            ?.let { "https://${AssetWebViewClient.HOST}/vitrine-media/$scene1Based/${take.sha256.lowercase()}.mp4" }

    // Closes the pending camera.open request towards the Sandbox v17 adapter.
    // Exactly one terminal notification per requestId, with the adapter's
    // contract: success requires the local HTTPS media URI (served with 206 Range
    // by the session-bound resolver) and the SHA-256 videoId;
    // anything else is reported as a stable generic error, never as success.
    private fun notifyWebCaptureFinished(take: CapturedSceneTake?, outcome: String, onConfirmed: ((sceneIndex: Int) -> Unit)? = null) {
        val pending = pendingHostCapture
        if (pending == null) {
            // §2-V18.5 — chemin B : aucune demande Web capture en attente (caméra
            // ouverte nativement, par exemple après annulation puis reprise). La
            // prise CameraX est réellement finalisée : elle doit être connue des
            // deux côtés, donc la transmettre au JS via le protocole existant
            // receiveCapture (identité native réelle, identifiant vidéo SHA-256,
            // URI média authentique). Sans cette synchronisation l'adapter n'a
            // aucun enregistrement pour la scène, nativeAcceptedScene refuse la
            // scène précédente et requestCapture de la scène suivante refuse
            // d'émettre camera.open.
            val syncScene = take?.sceneIndex?.let { it + 1 } ?: 1
            if (outcome == "success" && take != null) {
                if (onConfirmed == null) {
                    android.util.Log.w("VitrineTransfer", "CAPTURE_REJECTED reason=missing_confirmation_callback scene=$syncScene")
                    return
                }
                // §5-V18.5.1 — identifiant de synchronisation unique : jamais un
                // identifiant partagé entre deux prises d'une même scène.
                val syncRequestId = "lot17-sync-" + sessionManager.creationId + "-" + java.util.UUID.randomUUID()
                android.util.Log.i("VitrineTransfer", "CAPTURE_PENDING requestId=$syncRequestId scene=$syncScene pending=null")
                val syncMediaUri = mediaUriForTake(syncScene, take)
                if (syncMediaUri.isNullOrEmpty()) {
                    android.util.Log.w("VitrineTransfer", "CAPTURE_REJECTED reason=missing_media_uri scene=$syncScene")
                    showCaptureDeliveryError(syncScene)
                    return
                }
                val syncPayload = JSONObject().apply {
                    put("requestId", syncRequestId)
                    put("creationId", sessionManager.creationId)
                    put("scene", syncScene)
                    put("status", "success")
                    put("videoId", take.sha256)
                    put("videoUri", syncMediaUri)
                    put("duration", take.durationUs / 1_000_000.0)
                }
                val syncJson = syncPayload.toString()
                    .replace("\u2028", "\\u2028")
                    .replace("\u2029", "\\u2029")
                webView.evaluateJavascript(
                    "window.vitrineParcours && window.vitrineParcours.receiveCapture($syncJson)",
                    android.webkit.ValueCallback<String> { result ->
                        val accepted = result?.trim()?.equals("true", ignoreCase = true) == true
                        android.util.Log.i("VitrineTransfer", "CAPTURE_RECEIVED requestId=$syncRequestId scene=$syncScene accepted=$accepted")
                        if (accepted) {
                            android.util.Log.i("VitrineTransfer", "CAPTURE_SYNCHRONIZED scene=$syncScene")
                            onConfirmed(take.sceneIndex)
                        } else {
                            android.util.Log.w("VitrineTransfer", "CAPTURE_REJECTED reason=js_refused_native_sync scene=$syncScene")
                            showCaptureDeliveryError(syncScene)
                        }
                    }
                )
            } else {
                // Annulation/erreur : pas de prise à synchroniser, navigation
                // native seule (historique, sans enregistrement Web). Aucun
                // identifiant de requête n'existe dans cette portée : journal
                // explicite requestId=none, jamais une fausse demande.
                android.util.Log.i("VitrineTransfer", "CAPTURE_SYNC_NATIVE_COMPLETED requestId=none scene=$syncScene")
                if (outcome != "success" && take != null && onConfirmed != null) {
                    onConfirmed(take.sceneIndex)
                }
            }
            return
        }
        pendingHostCapture = null
        val mediaUri = if (outcome == "success") take?.let { mediaUriForTake((take.sceneIndex + 1).coerceIn(1, 4), it) } else null
        val status = when {
            outcome != "success" -> outcome
            take != null && !mediaUri.isNullOrEmpty() -> "success"
            else -> "error"
        }
        val scene = take?.sceneIndex?.let { it + 1 } ?: pending.scene
        val payload = JSONObject().apply {
            put("requestId", pending.requestId)
            put("creationId", sessionManager.creationId)
            put("scene", scene)
            put("status", status)
            if (status == "success" && take != null && mediaUri != null) {
                put("videoId", take.sha256)
                put("videoUri", mediaUri)
                put("duration", take.durationUs / 1_000_000.0)
            }
        }
        val json = payload.toString()
            .replace("\u2028", "\\u2028")
            .replace("\u2029", "\\u2029")
        // §5 — confirmation réelle de réception : évaluer receiveCapture et traiter
        // son résultat booléen via le callback de evaluateJavascript. Le callback
        // Android reçoit la chaîne "true"/"false"/null. Navigation vers la
        // prévisualisation uniquement si receiveCapture a retourné true. En cas de
        // refus, erreur récupérable et la prise reste enregistrée dans le registre
        // natif (onSceneRecordingCompleted déjà appelé).
        webView.evaluateJavascript(
            "window.vitrineParcours && window.vitrineParcours.receiveCapture($json)",
            android.webkit.ValueCallback<String> { result ->
                val accepted = result?.trim()?.equals("true", ignoreCase = true) == true
                android.util.Log.i("VitrineTransfer", "CAPTURE_PAYLOAD_ACCEPTED status=$status scene=$scene accepted=$accepted")
                if (status == "success" && accepted && take != null && onConfirmed != null) {
                    onConfirmed(take.sceneIndex)
                } else if (status == "success" && !accepted) {
                    showCaptureDeliveryError(scene)
                }
            }
        )
    }

    // The web adapter keeps its own per-scene bookkeeping; on REFAIRE the native
    // host is authoritative, so the adapter must drop its provisional/accepted
    // record for exactly this scene (1-based, matching the adapter contract).
    private fun invalidateWebCapture(sceneIndex: Int) {
        val scene = (sceneIndex + 1).coerceIn(1, 4)
        webView.evaluateJavascript(
            "window.vitrineParcours && window.vitrineParcours.invalidateCapture($scene);",
            null
        )
    }

    private fun openSceneCamera(sceneIndex: Int) {
        if (!sessionManager.progression.canOpenSceneCamera(sceneIndex)) {
            returnToSceneGuide((sceneIndex - 1).coerceAtLeast(0))
            return
        }
        activeSceneIndex = sceneIndex
        sessionManager.onGuideVisited(sceneIndex)
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        showOverlay(OverlayState.CAMERA)

        val spec = getSceneGuideSpec(sceneIndex)
        camSceneBadge.text = if (fr()) "Scène ${sceneIndex + 1} / 4" else "Scene ${sceneIndex + 1} / 4"
        // Aucune consigne affichée sur l'écran caméra (tous secteurs) : seul le
        // numéro de scène ci-dessus reste visible. Les données de consigne du
        // guide ne sont pas modifiées, seul leur affichage est supprimé.
        camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
        camProgressBar.progress = 0
        camRecIndicator.text = if (fr()) "CAMÉRA PRÊTE" else "CAMERA READY"
        camRecIndicator.background = pillDrawable("#2D3347")
        camActionBtn.isEnabled = true
        camActionBtn.background = pillDrawable("#FF5F00")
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
                notifyWebCaptureFinished(null, "error")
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
                sessionManager.onSceneRecordingCompleted(take)
                // V18.4 — la caméra n'est libérée qu'au moment où le chemin de
                // finalisation prend en charge la navigation (openSceneReview),
                // jamais avant : la capture reste récupérable.
                val scene1Based = (take.sceneIndex + 1).coerceIn(1, 4)
                val registered = sessionManager.progression.getReviewableTake(take.sceneIndex)
                android.util.Log.i(
                    "VitrineTransfer",
                    "CAPTURE_FINALIZED scene=$scene1Based videoId=${take.sha256} size=${java.io.File(take.filePath).length()} registered=${registered != null}"
                )
                android.util.Log.i("VitrineTransfer", "CAPTURE_REGISTERED scene=$scene1Based videoId=${take.sha256}")
                // §5 + V17.3 — navigation vers la prévisualisation uniquement après
                // confirmation réelle que receiveCapture a accepté le payload.
                // Destination : circuit natif historique (openSceneReview), lecture
                // directe du fichier réel via VitrineMediaPlayer — pas de lecteur
                // HTML dépendant d'une URL média.
                notifyWebCaptureFinished(take, "success") { navigateScene ->
                    openSceneReview(navigateScene)
                }
            }

            override fun onRecordingAborted() {
                isRecordingNow = false
                notifyWebCaptureFinished(null, "cancelled")
                val spec = getSceneGuideSpec(activeSceneIndex)
                camRecIndicator.text = if (fr()) "PRISE ANNULÉE" else "TAKE CANCELLED"
                camRecIndicator.background = pillDrawable("#2D3347")
                camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
                camProgressBar.progress = 0
                camActionBtn.isEnabled = true
                camActionBtn.background = pillDrawable("#FF5F00")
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
            // Annulation volontaire : le bouton est désactivé jusqu'à la
            // confirmation native de finalisation (onRecordingAborted), pour
            // empêcher toute nouvelle demande pendant que CameraX termine.
            camActionBtn.isEnabled = false
            cameraRecorder.cancelActiveRecording()
            return
        }
        // The shared 3-2-1 / ON FILME ! sequence runs for every shipped template,
        // strictly between the merchant's tap and the real CameraX start, so the
        // official scene duration still begins at the actual recording start.
        if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) return
        camActionBtn.isEnabled = false
        camRecIndicator.text = if (fr()) "PRÊT ?" else "READY?"
        camRecIndicator.background = pillDrawable("#2D3347")
        recordingCountdown.start { beginCameraRecording() }
    }

    private fun beginCameraRecording() {
        // V18.3 — ne jamais lancer une seconde prise avant la finalisation réelle
        // de la précédente : isRecordingNow (indicateur UI) et l'état réel de
        // CameraX (cameraRecorder.isRecording(), actif même si le démarrage a
        // été refusé silencieusement) doivent tous deux être libres.
        if (isRecordingNow || cameraRecorder.isRecording()) return
        val spec = getSceneGuideSpec(activeSceneIndex)
        val capturesDir = sessionManager.currentSessionCaptureDir()
        isRecordingNow = true
        camActionBtn.isEnabled = true
        camRecIndicator.text = if (fr()) "● ON FILME" else "● FILMING"
        camRecIndicator.background = pillDrawable("#D92D20")
        camActionBtn.background = pillDrawable("#3A4571")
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
                    notifyWebCaptureFinished(null, "error")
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
                    sessionManager.onSceneRecordingCompleted(take)
                    // V18.4 — la caméra n'est libérée qu'au moment où le chemin de
                    // finalisation prend en charge la navigation (openSceneReview),
                    // jamais avant : la capture reste récupérable.
                    val scene1Based = (take.sceneIndex + 1).coerceIn(1, 4)
                    val registered = sessionManager.progression.getReviewableTake(take.sceneIndex)
                    android.util.Log.i(
                        "VitrineTransfer",
                        "CAPTURE_FINALIZED scene=$scene1Based videoId=${take.sha256} size=${java.io.File(take.filePath).length()} registered=${registered != null}"
                    )
                    android.util.Log.i("VitrineTransfer", "CAPTURE_REGISTERED scene=$scene1Based videoId=${take.sha256}")
                    // §5 + V17.3 — navigation vers la prévisualisation uniquement après
                    // confirmation réelle que receiveCapture a accepté le payload.
                    // Destination : circuit natif historique (openSceneReview), lecture
                    // directe du fichier réel via VitrineMediaPlayer.
                    notifyWebCaptureFinished(take, "success") { navigateScene ->
                        openSceneReview(navigateScene)
                    }
                }

                override fun onRecordingAborted() {
                    isRecordingNow = false
                    notifyWebCaptureFinished(null, "cancelled")
                    camRecIndicator.text = if (fr()) "PRISE ANNULÉE" else "TAKE CANCELLED"
                    camRecIndicator.background = pillDrawable("#2D3347")
                    camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
                    camProgressBar.progress = 0
                    // V18.3 — réactiver le bouton uniquement après la confirmation
                    // native de finalisation de l'annulation.
                    camActionBtn.isEnabled = true
                    camActionBtn.background = pillDrawable("#FF5F00")
                    camActionBtn.text = if (fr()) {
                        "DÉMARRER L'ENREGISTREMENT (${spec.durationSec} s)"
                    } else {
                        "START RECORDING (${spec.durationSec} s)"
                    }
                }
            }
        )
        // V18.3 — si CameraX a refusé silencieusement de démarrer (activeRecording
        // déjà actif ou caméra non prête), l'UI ne doit pas rester dans un état
        // « ON FILME » : on réinitialise les indicateurs et on réactive le
        // bouton pour une nouvelle tentative sur le même parcours.
        if (!cameraRecorder.isRecording()) {
            isRecordingNow = false
            camRecIndicator.text = if (fr()) "CAMÉRA PRÊTE" else "CAMERA READY"
            camRecIndicator.background = pillDrawable("#2D3347")
            camTimerText.text = "00:00 / 00:${spec.durationSec.toString().padStart(2, '0')}"
            camProgressBar.progress = 0
            camActionBtn.isEnabled = true
            camActionBtn.background = pillDrawable("#FF5F00")
            camActionBtn.text = if (fr()) {
                "DÉMARRER L'ENREGISTREMENT (${spec.durationSec} s)"
            } else {
                "START RECORDING (${spec.durationSec} s)"
            }
            android.util.Log.w("VitrineHost", "recording start refused by CameraX, capture UI reset")
        }
    }

    private fun handleCameraBackClick() {
        // V18.3 — le bouton supérieur ne doit jamais interrompre une action en
        // cours : pendant le compte à rebours ou l'enregistrement, le clic est
        // ignoré (pas d'annulation du countdown, pas d'annulation de la prise,
        // pas de désengagement de la caméra, pas de retour). Aucun retour de
        // navigation n'est introduit.
        // Lorsque la caméra est prête et qu'aucune opération n'est active, le
        // retour est consommé et on reste sur l'écran de capture.
        if (::recordingCountdown.isInitialized && recordingCountdown.isRunning) return
        if (isRecordingNow) return
        // Débrief : le retour est consommé, on reste sur l'écran de capture.
        android.util.Log.d("VitrineHost", "back consumed on capture screen (no active action)")
    }

    private fun returnToGuideFromCamera() {
        // Le débind caméra est différé à la libération de la transition
        // (returnToSceneGuide) : l'aperçu reste vivant pendant le chargement
        // du guide, aucun écran noir entre le retour et la destination.
        returnToSceneGuide(activeSceneIndex)
    }

    private fun showPermissionError(message: String) {
        camPermissionPanel.visibility = View.VISIBLE
        camPermissionMsg.text = message
        camPermissionAllowBtn.text = if (fr()) "AUTORISER CAMÉRA & MICRO" else "ALLOW CAMERA & MIC"
        camPermissionBackBtn.text = if (fr()) "RETOUR AU GUIDE" else "BACK TO GUIDE"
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
        camPermissionBackBtn.text = if (fr()) "RETOUR AU GUIDE" else "BACK TO GUIDE"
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
        guideAudioPlayer.stopAndReset()
        stopRecapAudio()
        cameraRecorder.unbind()
        showOverlay(OverlayState.REVIEW)
        // UX V3 — ÉCOUTE-MOI uniquement en scène 1 (logique Sandbox hasGuide
        // reprise) : voix d'origine pré-préparée hors du thread principal ;
        // main synchronisée à l'état réel du lecteur (Phase A).
        if (sceneIndex == 0) {
            revEcouteWrap.visibility = View.VISIBLE
            updateEcouteUi(GuideAudioState())
            prepareRecapAudio()
            showRecapHand()
        } else {
            revEcouteWrap.visibility = View.GONE
            hideRecapHand()
        }
        revVoirGrandBtn.visibility = View.GONE

        val spec = getSceneGuideSpec(sceneIndex)
        val isLast = sceneIndex == 3
        revHeaderTitle.text = if (fr()) "Scène ${sceneIndex + 1} / 4" else "Scene ${sceneIndex + 1} / 4"
        revHeaderBadge.text = if (fr()) "Vérification" else "Review"
        revMainTitle.text = if (fr()) "Regarde ta vidéo" else "Watch your video"
        // Ligne d'information technique de test (scene, durée de prise,
        // format) supprimée de l'interface (décision fondateur, 
        // mission corrective V2) : l'en-tête propre (Scène X/4 + badge de
        // statut + « Regarde ta vidéo ») suffit. Les données de la prise
        // (durée, spec) restent utilisées par le moteur ailleurs.
        revSoundBtn.text = if (fr()) "🔊 Revoir avec le son" else "🔊 Watch with sound"
        revPauseBtn.text = if (fr()) "⏸ Pause" else "⏸ Pause"
        revValidationNote.text = if (fr()) {
            "En continuant, tu valides cette prise."
        } else {
            "By continuing, you approve this take."
        }
        revRedoBtn.text = if (fr()) "↻ REFAIRE" else "↻ RETAKE"
        // V20 — aucune identité n'est capture-only : après la 4e scène, le bouton
        // passe toujours au montage natif (comme T1).
        revNextBtn.text = if (isLast) {
            if (fr()) "PASSER AU MONTAGE" else "GO TO EDITING"
        } else {
            if (fr()) "SCÈNE SUIVANTE" else "NEXT SCENE"
        }

        mediaPlayer.playFile(
            file = File(take.filePath),
            textureView = revTextureView,
            loop = true,
            autoPlay = true,
            listener = object : VitrineMediaPlayer.Listener {
                override fun onProgress(positionMs: Long, durationMs: Long, isPlaying: Boolean) {
                    if (durationMs > 0L && !fsActive) revVoirGrandBtn.visibility = View.VISIBLE
                    // UX V3 — jamais deux sons : la vidéo qui (re)démarre met la
                    // narration en pause en conservant sa position.
                    if (isPlaying) pauseRecapAudio()
                    val posS = (positionMs / 1000L).toInt()
                    val durS = (durationMs / 1000L).toInt().coerceAtLeast(spec.durationSec)
                    revTimeText.text = "00:${posS.toString().padStart(2, '0')} / 00:${durS.toString().padStart(2, '0')}"
                    if (durationMs > 0L) {
                        revSeekBar.progress = ((positionMs * 1000L) / durationMs).toInt().coerceIn(0, 1000)
                    }
                    revCenterPlayBtn.text = if (isPlaying) "⏸" else "▶"
                    revPauseBtn.text = if (isPlaying) {
                        if (fr()) "⏸ Pause" else "⏸ Pause"
                    } else {
                        if (fr()) "▶ Lecture" else "▶ Play"
                    }
                }

                override fun onVideoSize(width: Int, height: Int, pixelWidthHeightRatio: Float) {
                    currentVideoWidth = width
                    currentVideoHeight = height
                    currentVideoPixelRatio = pixelWidthHeightRatio
                    if (fsActive) applyFullscreenVideoCrop()
                }

                override fun onPlaybackError(message: String) {
                    revVoirGrandBtn.visibility = View.GONE
                    if (fsActive && fsVoirGrandBtn === revVoirGrandBtn) fsSavedVoirGrandVis = View.GONE
                    revValidationNote.text = message
                }
            }
        )
    }

    private fun toggleReviewPlayPause() {
        mediaPlayer.togglePlayPause()
    }

    private fun handleReviewBack() {
        // Retour consommé pendant la prévisualisation d'une prise : aucune
        // navigation vers le guide ou vers une scène précédente. La revue reste
        // ouverte ; la validation ou le REFAIRE sont les seules sorties.
        // §9-V18.8 — le retour est consommé sans effet sur le lecteur :
        // aucune libération, aucune pause, aucune destruction de surface.
        // Le lecteur continue de fonctionner comme si aucun retour n'avait été demandé.
        android.util.Log.d("VitrineHost", "back ignored on scene review (take preview)")
    }

    private fun onRetakeCurrentScene() {
        // Pas de libération immédiate du lecteur : returnToSceneGuide la diffère
        // à l'accusé du guide — la revue reste affichée pendant le chargement.
        sessionManager.retakeScene(activeSceneIndex)
        invalidateWebCapture(activeSceneIndex)
        returnToSceneGuide(activeSceneIndex)
    }

    private fun onAcceptCurrentScene() {
        sessionManager.acceptScene(activeSceneIndex)
        navigateAfterSceneAccepted(activeSceneIndex)
    }

    // D5 — la destination après une prise n'est PAS l'overlay REVIEW natif :
    // la Sandbox affiche sa prévisualisation validée (previsualisation/vue.html).
    // La prise reste PROVISOIRE jusqu'à l'acceptation native ; le web lit la
    // vidéo via l'URI flux HTTPS fournie par receiveCapture (206/Range).
    private fun returnToSandboxPreview(sceneIndex: Int, take: CapturedSceneTake) {
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        cameraRecorder.unbind()
        // §9 — tracking de la prévisualisation en attente avant navigation.
        // L'overlay caméra reste masqué jusqu'à la confirmation de la première
        // image décodée (onReviewVideoReady) ou d'une erreur définitive
        // (onReviewVideoError). Un timeout borné libère l'overlay pour ne pas
        // bloquer l'application. L'ancienne page n'est jamais exposée : l'overlay
        // opaque couvre la transition jusqu'au masquage confirmé.
        pendingReviewScene = (sceneIndex + 1).coerceIn(1, 4)
        pendingReviewVideoId = take.sha256.lowercase()
        pendingPreviewOverlayHide = true
        pendingReviewOverlayTimeout?.let { mainHandler.removeCallbacks(it) }
        val timeout = Runnable {
            android.util.Log.w("VitrineTransfer", "REVIEW_OVERLAY_TIMEOUT scene=$pendingReviewScene videoId=$pendingReviewVideoId")
            hidePendingReviewOverlay()
        }
        pendingReviewOverlayTimeout = timeout
        mainHandler.postDelayed(timeout, reviewOverlayTimeoutMs)
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.goToScenePreview($sceneIndex);",
            null
        )
    }

    // §9 — libère l'overlay caméra et annule le timeout de la prévisualisation en
    // attente. Appelé par onReviewVideoReady, onReviewVideoError ou le timeout
    // borné. Ne masque que l'overlay ; la page de prévisualisation est chargée.
    private fun hidePendingReviewOverlay() {
        pendingReviewOverlayTimeout?.let { mainHandler.removeCallbacks(it) }
        pendingReviewOverlayTimeout = null
        if (pendingPreviewOverlayHide) {
            pendingPreviewOverlayHide = false
            // Coordination avec les transitions protégées (guide / s-sector) :
            // si la destination est encore en cours de chargement, l'écran
            // courant reste affiché ; la libération de la transition masquera
            // les overlays atomiquement à l'accusé de destination prête.
            if (!pendingTransitionGuard.isArmed) {
                showOverlay(OverlayState.NONE)
            }
            android.util.Log.i("VitrineTransfer", "REVIEW_OVERLAY_HIDDEN")
        }
    }

    // Transitions protégées (correctifs flash puis écran noir) : pendant la
    // navigation WebView, l'écran courant reste affiché TEL QUEL (revue, caméra,
    // page courante — jamais de surface noire ; jamais l'ancienne page
    // « parle fort » : les overlays restent devant la WebView et la page WebView
    // conserve son contenu jusqu'au commit de la nouvelle page). Le bloqueur
    // transparent absorbe seulement les touches. À la libération — confirmation
    // de la destination attendue ou timeout borné après une seule réémission —
    // le nettoyage différé, le retrait du bloqueur et le masquage des overlays
    // s'enchaînent dans le même bloc synchrone : remplacement atomique, sans
    // frame noire ni frame d'ancienne page (voir PendingTransitionGuard).
    private fun armPendingTransition(token: Int, releaseAction: () -> Unit, jsAction: () -> Unit) {
        pendingTransitionReleaseAction = releaseAction
        navTransitionCover.visibility = View.VISIBLE
        schedulePendingTransitionTimeout(token, jsAction)
        jsAction()
    }

    // Nettoyage différé des transitions protégées : exécuté uniquement à la
    // libération (destination prête ou timeout borné), pour ne pas éteindre
    // l'écran conservé pendant le chargement. Idempotent et sûr.
    private fun releasePlayerAndUnbindCamera() {
        runCatching { mediaPlayer.release() }
        runCatching { cameraRecorder.unbind() }
        stopRecapAudio()
    }

    private fun schedulePendingTransitionTimeout(token: Int, jsAction: () -> Unit) {
        pendingTransitionTimeout?.let { mainHandler.removeCallbacks(it) }
        val timeout = Runnable { dispatchPendingTransitionTimeout(token, jsAction) }
        pendingTransitionTimeout = timeout
        mainHandler.postDelayed(timeout, guideTransitionTimeoutMs)
    }

    private fun dispatchPendingTransitionTimeout(token: Int, jsAction: () -> Unit) {
        when (pendingTransitionGuard.onTimeout(token)) {
            PendingTransitionGuard.TimeoutDecision.RETRY -> {
                android.util.Log.w("VitrineHost", "TRANSITION_NAV_RETRY token=$token")
                schedulePendingTransitionTimeout(token, jsAction)
                jsAction()
            }
            PendingTransitionGuard.TimeoutDecision.RELEASE -> {
                android.util.Log.w("VitrineHost", "TRANSITION_NAV_TIMEOUT_RELEASE token=$token")
                hidePendingTransitionCover()
            }
            PendingTransitionGuard.TimeoutDecision.IGNORE -> Unit
        }
    }

    private fun hidePendingTransitionCover() {
        pendingTransitionTimeout?.let { mainHandler.removeCallbacks(it) }
        pendingTransitionTimeout = null
        val releaseAction = pendingTransitionReleaseAction
        pendingTransitionReleaseAction = null
        // Nettoyage différé puis bascule atomique : tout se joue dans ce bloc
        // synchrone, aucun rendu intermédiaire n'est possible entre-temps.
        releaseAction?.invoke()
        navTransitionCover.visibility = View.GONE
        showOverlay(OverlayState.NONE)
    }

    // §5 — erreur récupérable si le payload de capture est refusé par le pont
    // (requestId, scène, URI, création ou persistance invalide). La prise reste
    // enregistrée dans le registre natif ; l'utilisateur peut refaire la scène.
    private fun showCaptureDeliveryError(scene: Int) {
        android.util.Log.w("VitrineTransfer", "CAPTURE_DELIVERY_ERROR scene=$scene — payload refusé, prise conservée")
        // V18.4 — refus de réception Web : la caméra est libérée après que le
        // chemin de finalisation a pris en charge le refus (la prise reste
        // récupérable dans le registre natif).
        runCatching { cameraRecorder.unbind() }
        android.widget.Toast.makeText(
            this,
            if (fr()) "La vidéo n'a pas pu être transmise. Tes prises sont conservées ; réessaie."
            else "The video could not be delivered. Your takes are kept; retry.",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }

    // Fermeture de session Sandbox (« Quitter ce modèle ? ») : prise en charge
    // native de la suppression des prises/checkpoint et de l'identité de
    // création ; le retour à la maquette se fait par le seul circuit existant.
    // Nettoyage vérifié de la session active (fichiers + progression +
    // identité). Aucune libération du lecteur ni navigation ici : l'appelant
    // choisit le moment de la bascule (immédiate pour la Sandbox, différée et
    // atomique via PendingTransitionGuard pour la prévisualisation native).
    private fun abandonActiveCreationSession(): Boolean {
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        // Abandon sécurisé : on ne déclare PAS l'abandon terminé tant que
        // chaque suppression n'est pas vérifiée. En cas d'échec, l'état reste
        // récupérable (création et prises intactes, lecteur toujours vivant).
        return runCatching { sessionManager.abandonActiveCreation() }
            .getOrElse { failure ->
                android.util.Log.e("VitrineHost", "quit cleanup threw: ${failure.message}", failure)
                false
            }
    }

    private fun closeActiveCreationAndExitToTemplates(): Boolean {
        if (!abandonActiveCreationSession()) {
            pushCreationIdToWeb()
            webView.evaluateJavascript(
                "window.VitrineNativeCallback && window.VitrineNativeCallback.showQuitCleanupFailed();",
                null
            )
            return false
        }
        releasePlayerAndUnbindCamera()
        pushCreationIdToWeb()
        webView.evaluateJavascript(
            "window.VitrineNativeCallback && window.VitrineNativeCallback.exitToTemplates();",
            null
        )
        return true
    }

    // UX V2 — confirmation avant abandon depuis la prévisualisation native.
    // ANNULER ne change rien (ni session, ni fichiers) ; OUI, QUITTER délègue
    // au circuit de nettoyage existant et vérifié
    // (closeActiveCreationAndExitToTemplates → abandonActiveCreation) puis
    // révèle les templates du secteur déjà sélectionné. Si le nettoyage
    // échoue, l'état reste récupérable et un message honnête s'affiche :
    // jamais de retour aux modèles avec des fichiers de session actifs.
    private fun showQuitShootConfirmation() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (fr()) "Abandonner ce tournage ?" else "Abandon this shoot?")
            .setMessage(
                if (fr()) {
                    "Attention, si vous quittez maintenant, vous perdez les vidéos que vous venez de faire. Voulez-vous vraiment sortir ?"
                } else {
                    "Warning — if you leave now, you will lose the videos you just made. Do you really want to leave?"
                }
            )
            .setNegativeButton(if (fr()) "ANNULER" else "CANCEL", null)
            .setPositiveButton(if (fr()) "OUI, QUITTER" else "YES, QUIT") { _, _ ->
                quitCurrentShootFromPreview()
            }
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(Color.parseColor("#D92B2B"))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(Color.parseColor("#111E52"))
        }
        dialog.show()
    }

    // Écran de modèles du secteur de la session, identifié par l'accusé
    // onScreenChanged de la destination (PendingTransitionGuard) : aucun
    // masquage d'overlay avant sa confirmation réelle.
    private fun sectorModelsScreenId(): String {
        val templateId = sessionManager.templateId
        return when {
            templateId in TemplateCatalogue.BEAUTY_IDS -> "s-formats-beaute"
            templateId.startsWith("RESTAURATION") -> "s-formats-resto"
            else -> "s-formats-commerce"
        }
    }

    private fun quitCurrentShootFromPreview() {
        stopRecapAudio()
        val abandoned = abandonActiveCreationSession()
        if (!abandoned) {
            AlertDialog.Builder(this)
                .setTitle(if (fr()) "Abandon impossible" else "Could not abandon")
                .setMessage(
                    if (fr()) {
                        "La suppression de cette session a échoué : ton tournage est toujours là, rien n'a été perdu. Tu peux continuer ton tournage ou réessayer."
                    } else {
                        "Session cleanup failed: your shoot is still there, nothing was lost. You can keep shooting or try again."
                    }
                )
                .setPositiveButton("OK", null)
                .show()
            return
        }
        // UX V3 — plus de flash « Parle fort » : la revue reste affichée telle
        // quelle pendant que la WebView charge les modèles du secteur ; le
        // garde arme l'attente de l'écran réel de destination, et la bascule
        // (libération différée + retrait du bloqueur + masquage des overlays,
        // dans le même bloc synchrone) n'intervient qu'à sa confirmation — ou
        // au timeout borné après une seule réémission, surface toujours
        // conservée entre-temps. Aucun écran noir, aucune ancienne page.
        val token = pendingTransitionGuard.armScreen(sectorModelsScreenId())
        armPendingTransition(
            token,
            releaseAction = { releasePlayerAndUnbindCamera() },
            jsAction = {
                pushCreationIdToWeb()
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.exitToTemplates();",
                    null
                )
            }
        )
    }

    // Navigation partagée après une acceptation native (overlay historique ou
    // dispatcher review.accept de la Sandbox) : seul acceptScene décide — le
    // web ne se déclare jamais validé.
    private fun navigateAfterSceneAccepted(sceneIndex: Int) {
        // Mission écran noir : le lecteur n'est PAS libéré ici — pour les scènes
        // 1 à 3, returnToSceneGuide diffère la libération à l'accusé du guide
        // (l'écran de revue reste visible et vivant pendant le chargement) ;
        // pour la scène 4, launchRealMontageRender libère lui-même avant
        // d'afficher l'écran de progression, dans le même bloc synchrone.
        if (sceneIndex < 3) {
            returnToSceneGuide(sceneIndex + 1)
        } else {
            // V20 — après la scène 4, le montage s'ouvre directement nativement
            // (showOverlay(RENDERING)) pour TOUS les formats, y compris les six
            // identités Beauty T2/T4 : aucune navigation retour vers le guide de
            // la scène 4, aucune ouverture de caméra, aucun appel à
            // setBeautyCaptureComplete (pont web capture-only supprimé du routage).
            launchRealMontageRender()
        }
    }

    // V18 — le montage s'ouvre nativement (navigateAfterSceneAccepted →
    // launchRealMontageRender). Cette fonction n'est plus appelée par le
    // parcours de création actif ; elle reste définie hors parcours normal.
    private fun triggerSandboxRenderRequest() {
        showOverlay(OverlayState.NONE)
        webView.evaluateJavascript(
            "window.vitrineParcours && window.vitrineParcours.requestRender(true);",
            null
        )
    }

    private fun returnToSceneGuide(sceneIndex: Int) {
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        // Correctifs flash + écran noir : ni masquage d'overlay, ni libération
        // du lecteur / débind caméra avant la navigation — l'écran courant
        // (revue ou caméra) reste visible et vivant pendant le chargement du
        // guide, et la bascule est atomique à l'accusé onSceneGuideReady de la
        // scène attendue : libération différée, retrait du bloqueur et
        // masquage des overlays dans le même bloc synchrone.
        val token = pendingTransitionGuard.armGuide(sceneIndex + 1)
        armPendingTransition(
            token,
            releaseAction = { releasePlayerAndUnbindCamera() },
            jsAction = {
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.goToSceneGuide($sceneIndex);",
                    null
                )
            }
        )
    }

    private fun launchRealMontageRender(renderRequestId: String? = null) {
        // SÉCURITÉ : jamais deux montages simultanés pour la même création.
        val creationIdAtLaunch = sessionManager.creationId
        if (renderInFlightCreationId != null && renderInFlightCreationId == creationIdAtLaunch) {
            android.util.Log.w("VitrineRender", "render already in flight for creation $creationIdAtLaunch — rejected")
            return
        }
        renderInFlightCreationId = creationIdAtLaunch
        guideAudioPlayer.stopAndReset()
        mediaPlayer.release()
        cameraRecorder.unbind()
        // V18 — écran de progression natif historique (pas la Sandbox V17).
        showOverlay(OverlayState.RENDERING)
        val selectedTemplateName = TemplateCatalogue.displayName(sessionManager.templateId, fr())
        rndTitle.text = if (fr()) "Montage automatique : $selectedTemplateName" else "Automatic editing: $selectedTemplateName"
        rndPercentText.text = "0%"
        rndProgressBar.progress = 0
        rndStageText.text = if (fr()) "Préparation de tes 4 scènes..." else "Preparing your 4 scenes..."
        rndErrorBox.visibility = View.GONE
        rndRetryBtn.text = if (fr()) "RÉESSAYER LE MONTAGE" else "RETRY RENDER"
        rndBackScenesBtn.text = if (fr()) "RETOUR AUX SCÈNES" else "BACK TO SCENES"

        ioExec.execute {
            try {
                    // V21.1 — instantané stable de la création qui demande le montage :
                    // identité de session, création et génération capturées au lancement.
                    val sessionTemplateId = sessionManager.templateId
                    val creationIdAtLoad = sessionManager.creationId
                    val mountGeneration = packageLoadCoordinator.begin(sessionTemplateId)
                    val beautySession = com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isBeautySession(sessionTemplateId)
                    // Récupération du package : pour Beauty, seul le package canonique exact
                    // (identité + version + plan) est accepté ; sinon le canonique est chargé
                    // dans une variable locale de cette création — pas d'écrasement aveugle de
                    // loadedPackage par un résultat de chargement tardif.
                    val loaded = if (beautySession) {
                        val exact = loadedPackage?.takeIf {
                            com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isExactBinding(sessionTemplateId, it) &&
                                it.renderPlan.templateId == com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.canonicalPackageId(sessionTemplateId)
                        }
                        exact ?: TemplatePackageRepository.ensureLoaded(applicationContext, sessionTemplateId)
                    } else {
                        loadedPackage?.takeIf {
                            it.templateId == sessionTemplateId ||
                                com.vitrinevideo.engine.interpreter.BeautyT1ContractParser.isCompatiblePackageIdentity(it.templateId, sessionTemplateId) ||
                                com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isAllowedBinding(sessionTemplateId, it.templateId)
                        } ?: TemplatePackageRepository.ensureLoaded(applicationContext, sessionTemplateId)
                    }
                    // V21.1 — revérification immédiate : session, création et génération
                    // inchangées. En cas de discordance : montage bloqué, erreur récupérable,
                    // trace ROUTING_REJECTED ; le package transmis au moteur est toujours validé.
                    val mountVerified = sessionManager.templateId == sessionTemplateId &&
                        sessionManager.creationId == creationIdAtLoad &&
                        packageLoadCoordinator.decide(mountGeneration, sessionTemplateId, sessionManager.templateId, loaded) ==
                        com.vitrinevideo.app.flow.PackageLoadDecision.ACCEPT
                    if (!mountVerified) {
                        renderInFlightCreationId = null
                        android.util.Log.e("VitrineRouting",
                            "ROUTING_REJECTED creation=$creationIdAtLoad session=$sessionTemplateId pkg=${loaded.templateId}")
                        runOnUiThread {
                            rndErrorDetails.text = if (fr()) {
                                "Le package de montage ne correspond pas à la session. Réessaie."
                            } else {
                                "The render package does not match this session. Retry."
                            }
                            rndErrorBox.visibility = View.VISIBLE
                            rndProgressBar.progress = 0
                            rndStageText.text = if (fr()) "Montagé bloqué" else "Render blocked"
                        }
                        return@execute
                    }
                    loadedPackage = loaded
                    // §Complément-V18.9 — la vue de validation Beauty (six champs rendus
                    // facultatifs dans cette session) est utilisée pour la validation,
                    // l'assemblage et le payload. L'identité technique reste celle de la source.
                    // Rotation globale (interrupteur §16) : profil temporaire construit sur
                    // une copie du package cible autorisé + musique globale verrouillée.
                    // Désactivé ou association refusée => repli natif explicite ci-dessous,
                    // sans aucun compteur de rotation touché. L'épuisement musical est la
                    // seule erreur qui remonte (captures conservées, FAILED_PRESERVED).
                    val rotationCoordinator = RotationCoordinator(
                        applicationContext,
                        File(filesDir, "vitrine_music_rotation.db")
                    )
                    var rotationPlan: RotationCoordinator.PreparedProduction? = null
                    if (RotationCoordinator.mode(applicationContext) != RotationCoordinator.Mode.DISABLED) {
                        try {
                            rotationPlan = rotationCoordinator.prepare(
                                departId = sessionTemplateId,
                                creationId = creationIdAtLoad,
                                rawResponses = sessionManager.responses.toMap(),
                                loadPackage = { TemplatePackageRepository.ensureLoaded(applicationContext, it) },
                                applyResponses = { sessionManager.updateResponses(it) }
                            )
                        } catch (e: RotationMusicExhaustedException) {
                            throw e
                        } catch (t: Throwable) {
                            android.util.Log.e("VitrineRender", "rotation indisponible, repli natif", t)
                            rotationPlan = null
                        }
                    }
                    val pkg = rotationPlan?.effectivePkg ?: if (beautySession) {
                        com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.beautyValidationViewForSession(sessionTemplateId, loaded)
                    } else {
                        loaded
                    }
                    val verifiedInputs = sessionManager.buildVerifiedRenderInputs(pkg)
                    // Provenance (§9) : le registre de rotation relie la session réelle
                    // (creationId, hashes des prises) au départ et à la cible autorisée.
                    rotationPlan?.let { plan ->
                        rotationCoordinator.attachCaptureHashes(
                            plan, verifiedInputs.descriptors.map { descriptor -> descriptor.sha256 }
                        )
                    }
                    // V21 — trace technique unique au point de transmission du
                    // moteur : identité de session, package chargé, version, plan
                    // de rendu et décision de routage. Aucune donnée du commerçant.
                    val renderTrace = JSONObject().apply {
                        put("creation_id", verifiedInputs.creationId)
                        put("session_template_id", sessionTemplateId)
                        put("loaded_package_id", pkg.templateId)
                        put("loaded_package_version", pkg.version)
                        put("render_plan_template_id", pkg.renderPlan.templateId)
                        put("render_plan_version", pkg.renderPlan.version)
                        put("beauty_exact_binding",
                            com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isExactBinding(sessionTemplateId, pkg))
                        put("routing_decision",
                            if (com.vitrinevideo.app.flow.BeautyTemplatePackageBinding.isExactBinding(sessionTemplateId, pkg)) "PASS" else "REJECT")
                        rotationPlan?.let { plan ->
                            put("rotation_production_id", plan.productionId)
                            put("rotation_depart_id", plan.departId)
                            put("rotation_cible_id", plan.targetId)
                            put("rotation_cellule", plan.cell.name)
                            put("rotation_musique", plan.music.logicalKey)
                        }
                    }
                    android.util.Log.i("VitrineRouting", renderTrace.toString())
                    // Checkpoint RENDERING persisté dès le démarrage du montage :
                    // une interruption (kill) reste récupérable après redémarrage.
                    sessionManager.persistActiveCheckpoint()
                val renderSessionId = verifiedInputs.creationId

                val outDir = (getExternalFilesDir("vitrine_exports") ?: File(filesDir, "vitrine_exports"))
                    .let { File(it, renderSessionId) }
                    .apply { mkdirs() }
                val rotationDb = File(filesDir, "vitrine_music_rotation.db")

                val engine = VitrineRenderEngine(applicationContext).also { renderEngine = it }
                // Rotation globale : boucle bornée au pool musical global. Le choix JSON
                // reste gelé pendant les essais ; seul un échec attribuable à l'audio
                // fait passer à la piste suivante (les échecs ne comptent jamais).
                var remainingMusicAttempts = if (rotationPlan != null) 30 else 1
                var outcome: RenderOutcome
                while (true) {
                outcome = engine.renderPackage(
                    pkg = pkg,
                    sessionId = renderSessionId,
                    responses = verifiedInputs.responses,
                    captures = verifiedInputs.descriptors,
                    outputDir = outDir,
                    rotationDbFile = rotationDb,
                    visitedScreens = (1..12).toList(),
                    rejectedPreviousSessionIds = verifiedInputs.rejectedPreviousSessionIds,
                    rejectedPreviousCaptureSha256s = verifiedInputs.rejectedPreviousCaptureSha256s,
                    externalMusicFile = rotationPlan?.music?.file,
                    externalMusicSourceStartSec = rotationPlan?.music?.sourceStartSec ?: 0.0,
                    externalMusicTrackNumber = rotationPlan?.music?.logicalIndex,
                    externalMusicCredit = rotationPlan?.music?.credit,
                    delegateMusicCommit = rotationPlan != null,
                    listener = object : RenderListener {
                        override fun onProgress(progress: RenderProgress) {
                            // V18 — progression pilotée par les callbacks RÉELS sur l'écran
                            // natif RENDERING (pas d'animation indépendante du moteur).
                            android.util.Log.d("VitrineRender", "${progress.stage} ${progress.percent}% ${progress.message}")
                            runOnUiThread {
                                rndPercentText.text = "${progress.percent}%"
                                rndProgressBar.progress = progress.percent
                                rndStageText.text = merchantRenderStage(progress)
                            }
                        }

                        override fun onCompleted(result: RenderOutcome.Success) {
                            val mp4File = File(result.result.outputPath)
                            // Media3 + MP4 vérifié + enregistrement confiné relue : seulement alors
                            // la vidéo est enregistrée et la session close. V18 : l'écran final est le
                            // lecteur natif historique (showFinalPlayer), pas resultat/index.html.
                            val finalized = runCatching {
                                val engineVideoId = finalVideoId(result.result.sha256)
                                    ?: throw IllegalStateException("Le moteur n'a pas fourni une empreinte SHA-256 finale valide")
                                // Contrôle 1 : empreinte RÉELLE recomputée sur le fichier
                                // produit, et correspondance empreinte ↔ videoId.
                                val actualFingerprint = com.vitrinevideo.engine.timeline.PreFlightValidator
                                    .sha256File(mp4File).lowercase()
                                if (actualFingerprint != engineVideoId) {
                                    throw IllegalStateException("L'empreinte du MP4 produit ne correspond pas à l'empreinte déclarée par le moteur")
                                }
                                // §2 CONFIDENTIALITÉ : la publicité générée reste dans l'espace
                                // PRIVÉ de l'application (outDir / getExternalFilesDir, déjà
                                // confiné par isFinalOutputPathConfined). Elle n'est PAS
                                // automatiquement enregistrée dans la galerie / MediaStore.
                                // L'export public (galerie ou partage) se produit UNIQUEMENT
                                // sur une action explicite de l'utilisateur :
                                //   - ENREGISTRER  -> export.save   -> ensurePublishedFinalVideo
                                //   - PARTAGER    -> share.whatsapp -> shareRegisteredFinalVideo
                                // Aucune publication automatique au moment de la génération.
                                // publishedLocation est vide : la vidéo est privée, pas encore
                                // exportée publiquement.
                                val record = registerFinalVideo(engineVideoId, mp4File, renderSessionId, "", sessionManager.templateId)
                                // Contrôle 8 : rétrouvabilité — le résultat enregistré (privé)
                                // doit être resolvable avec vérification d'intégrité.
                                if (resolveRegisteredFinalVideo(record.videoId, verifyIntegrity = true) == null) {
                                    throw IllegalStateException("Le résultat enregistré n'est pas retrouvable avec vérification d'intégrité")
                                }
                                runCatching { sessionManager.onRenderSucceededAndVerified(mp4File, "") }
                                    .onFailure { cleanupFailure ->
                                        // La vidéo finale reste servable : on conserve le résultat vérifié
                                        // et on journalise le défaut de clôture au lieu de bloquer la livraison.
                                        android.util.Log.e("VitrineRender", "session close failed after verified publish: ${cleanupFailure.message}", cleanupFailure)
                                    }
                                record
                            }
                            finalized.onSuccess { _ ->
                                // Rotation globale : validation atomique des deux compteurs
                                // après MP4 vérifié et enregistré (idempotent, §12.4).
                                rotationPlan?.let { plan ->
                                    runCatching {
                                        rotationCoordinator.validateAfterVerifiedMp4(plan)
                                        rotationCoordinator.markPublished(plan)
                                    }.onFailure { rotationFailure ->
                                        android.util.Log.e(
                                            "VitrineRender",
                                            "rotation: validation atomique échouée",
                                            rotationFailure
                                        )
                                    }
                                }
                                // Écran intermédiaire APERÇU GRATUIT (source Sandbox exacte) :
                                // son bouton délègue au lecteur final natif historique
                                // (showFinalPlayer), inchangé.
                                runOnUiThread { showFreePreview(result, mp4File) }
                            }.onFailure { failure ->
                                sessionManager.onRenderFailed()
                                android.util.Log.e("VitrineRender", "finalization/publish failed: ${failure.message}", failure)
                                runOnUiThread {
                                    showRenderError(failure.message ?: if (fr()) "Le montage n'a pas pu aboutir." else "Rendering failed.")
                                }
                            }
                        }

                        override fun onFailed(error: RenderOutcome.Failure) {
                            // Rotation : un échec musical qui sera réessayé avec la piste
                            // suivante ne marque ni échec de session ni erreur visible.
                            if (rotationPlan != null && remainingMusicAttempts > 1 &&
                                rotationCoordinator.isMusicAttributable(error)) {
                                android.util.Log.w("VitrineRender", "rotation: échec musical, tentative suivante")
                                return
                            }
                            sessionManager.onRenderFailed()
                            // Internal stage/code stays in the diagnostics log; the merchant sees
                            // l'erreur récupérable native (rndErrorBox) et garde les 4 prises pour un
                            // nouveau montage.
                            android.util.Log.e(
                                "VitrineRender",
                                "[${error.error.stage}/${error.error.code}] ${error.error.message}"
                            )
                            runOnUiThread { showRenderError(error.error.message) }
                        }
                    }
                )
                if (outcome is RenderOutcome.Success) break
                val plan = rotationPlan ?: break
                val failure = outcome as RenderOutcome.Failure
                if (!rotationCoordinator.isMusicAttributable(failure)) {
                    rotationCoordinator.markProductionFailed(plan, failure.error.code)
                    break
                }
                remainingMusicAttempts--
                if (remainingMusicAttempts <= 0) {
                    rotationCoordinator.markProductionFailed(plan, "MUSIC_CATALOG_EXHAUSTED")
                    break
                }
                val nextMusic = rotationCoordinator.excludeAndNextMusic(plan)
                if (nextMusic == null) {
                    rotationCoordinator.markProductionFailed(plan, "MUSIC_CATALOG_EXHAUSTED")
                    break
                }
                android.util.Log.w("VitrineRender", "rotation: essai musique suivante ${nextMusic.logicalKey}")
                } // while (true) — boucle de repli musical bornée
                if (outcome is RenderOutcome.Failure && rndErrorBox.visibility != View.VISIBLE) {
                    sessionManager.onRenderFailed()
                    android.util.Log.e(
                        "VitrineRender",
                        "[${outcome.error.stage}/${outcome.error.code}] ${outcome.error.message}"
                    )
                    runOnUiThread { showRenderError(outcome.error.message) }
                }
            } catch (e: RealSessionViolationException) {
                sessionManager.onRenderFailed()
                android.util.Log.e("VitrineRender", "[${e.code}] ${e.message}")
                runOnUiThread { showRenderError(e.message ?: "") }
            } catch (t: Throwable) {
                sessionManager.onRenderFailed()
                android.util.Log.e("VitrineRender", "unexpected render failure", t)
                runOnUiThread { showRenderError(t.message ?: "") }
            } finally {
                // Le montage est terminé (succès ou échec) : le verrou de
                // double montage est libéré pour cette création.
                if (renderInFlightCreationId == creationIdAtLaunch) {
                    renderInFlightCreationId = null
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

    private fun showRenderError(details: String) {
        rndStageText.text = if (fr()) "Le montage n'a pas pu aboutir." else "Rendering failed."
        rndErrorDetails.text = details
        rndErrorBox.visibility = View.VISIBLE
    }

    // Montage vérifié et enregistré : présentation de l'écran intermédiaire
    // APERÇU GRATUIT (page Sandbox exacte en WebView, langue de l'app). Même
    // garde que les autres transitions protégées : la progression reste
    // affichée pendant le chargement, bascule atomique à la confirmation de
    // l'écran réel — aucun écran noir, aucune page parasite. Aucun crédit ni
    // Pass n'est consommé ici.
    private fun showFreePreview(success: RenderOutcome.Success, mp4File: File) {
        pendingFreePreviewResult = success
        pendingFreePreviewMp4 = mp4File
        freePreviewFinalShown = false
        freePreviewConfirmed = false
        freePreviewPageReady = false
        freePreviewUncoverFallback?.let { mainHandler.removeCallbacks(it) }
        freePreviewUncoverFallback = null
        val lang = if (fr()) "fr" else "en"
        val url = "https://${AssetWebViewClient.HOST}/mockup/v17/apercu-gratuit/index.html?lang=$lang"
        val token = pendingTransitionGuard.armScreen("s-free-preview")
        armPendingTransition(
            token,
            releaseAction = { },
            jsAction = {
                freePreviewPageReady = false
                webView.evaluateJavascript("location.replace('$url');", null)
            }
        )
    }

    // Démasquage atomique de l'écran APERÇU GRATUIT uniquement lorsque la
    // confirmation d'écran ET la fin de chargement de la page sont réunies
    // (les deux signaux peuvent arriver dans n'importe quel ordre) : ni
    // l'ancienne page ni un écran noir ne sont jamais présentés.
    private fun maybeUncoverFreePreview() {
        if (pendingFreePreviewResult == null || freePreviewFinalShown) return
        if (!freePreviewConfirmed || !freePreviewPageReady) return
        freePreviewUncoverFallback?.let { mainHandler.removeCallbacks(it) }
        freePreviewUncoverFallback = null
        hidePendingTransitionCover()
    }

    private fun showFinalPlayer(success: RenderOutcome.Success, mp4File: File, publishedLocation: String) {
        showOverlay(OverlayState.FINAL_PLAYER)
        finVoirGrandBtn.visibility = View.GONE
        // Merchant-facing name, never the internal template id.
        finTitle.text = if (fr()) "Ta publicité est prête !" else "Your ad is ready!"
        finReplaySoundBtn.text = if (fr()) "🔊 Revoir depuis le début avec le son" else "🔊 Replay from start with sound"
        finShareBtn.text = if (fr()) "PARTAGER / ENREGISTRER LA VIDÉO" else "SHARE / SAVE VIDEO"
        finNewVideoBtn.text = if (fr()) "CRÉER UNE NOUVELLE VIDÉO" else "CREATE A NEW VIDEO"

        val credit = success.result.musicCredit ?: defaultMusicCredit()
        // Merchant-facing summary only: no technical format/codec diagnostics.
        // The verified-format proof stays in the engine report and the logs.
        // §2 CONFIDENTIALITÉ : après montage, la vidéo est conservée dans l'espace
        // PRIVÉ de l'application. `publishedLocation` est vide tant qu'aucun
        // export public (ENREGISTRER/PARTAGER) n'a été effectué. Le message ne
        // mentionne une emplacement public que si l'export a eu lieu.
        val privateReady = publishedLocation.isBlank()
        finStatsText.text = if (fr()) {
            ("Ta vidéo est prête et enregistrée sur ton téléphone.\n" +
                "Musique : $credit\n") +
                if (privateReady)
                    "Conservée privée dans l'appli — partage ou enregistre pour publier."
                else "Enregistrée dans : $publishedLocation"
        } else {
            ("Your video is ready and saved on your phone.\n" +
                "Music: $credit\n") +
                if (privateReady)
                    "Kept private in the app — share or save to publish."
                else "Saved to: $publishedLocation"
        }

        mediaPlayer.playFile(
            file = mp4File,
            textureView = finTextureView,
            loop = true,
            autoPlay = true,
            listener = object : VitrineMediaPlayer.Listener {
                override fun onProgress(positionMs: Long, durationMs: Long, isPlaying: Boolean) {
                    if (durationMs > 0L && !fsActive) finVoirGrandBtn.visibility = View.VISIBLE
                    val p = (positionMs / 1000L).toInt()
                    val d = (durationMs / 1000L).toInt().coerceAtLeast(30)
                    finTimeText.text = "00:${p.toString().padStart(2, '0')} / 00:${d.toString().padStart(2, '0')}"
                    if (durationMs > 0L) {
                        finSeekBar.progress = ((positionMs * 1000L) / durationMs).toInt().coerceIn(0, 1000)
                    }
                    finPlayPauseBtn.text = if (isPlaying) "⏸" else "▶"
                }

                override fun onVideoSize(width: Int, height: Int, pixelWidthHeightRatio: Float) {
                    currentVideoWidth = width
                    currentVideoHeight = height
                    currentVideoPixelRatio = pixelWidthHeightRatio
                    if (fsActive) applyFullscreenVideoCrop()
                }

                override fun onPlaybackError(message: String) {
                    finVoirGrandBtn.visibility = View.GONE
                    if (fsActive && fsVoirGrandBtn === finVoirGrandBtn) fsSavedVoirGrandVis = View.GONE
                    // Technical playback text stays in the logcat/diagnostics;
                    // the merchant only gets an actionable, plain message.
                    android.util.Log.w("VitrineFinalPlayer", "playback error: $message")
                    finStatsText.append(
                        if (fr()) "\nImpossible de relire la vidéo ici. Tu peux quand même la partager."
                        else "\nPlayback isn't available here. You can still share the video."
                    )
                }
            }
        )
    }

    private fun shareFinalMp4() {
        val file = lastRenderedMp4 ?: return
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, if (fr()) "Partager ta publicité" else "Share your ad"))
    }

    private fun startFreshSession() {
        guideAudioPlayer.stopAndReset()
        // Pas de libération immédiate du lecteur (mission écran noir) : elle est
        // différée à l'accusé s-sector dans armPendingTransition ci-dessous —
        // l'écran du résultat final reste visible pendant le chargement.
        // If user starts fresh from an incomplete draft, wipe draft temp files cleanly;
        // if coming from COMPLETED_CLEANED, sessionManager already rotated to a blank creation_id.
        if (sessionManager.responses.isNotEmpty() || sessionManager.progression.allValidatedTakes().isNotEmpty()) {
            // B1 : startNewBlankSession retourne false si la suppression des
            // artefacts échoue. L'état précédent reste intact et récupérable ;
            // on ne continue PAS le reset « comme si » réussi et on affiche une
            // erreur honnête au lieu de masquer le défaut.
            if (!sessionManager.startNewBlankSession()) {
                android.util.Log.e(
                    "VitrineSession",
                    "startFreshSession: previous draft could not be cleaned, keeping recoverable state; reset aborted"
                )
                return
            }
        }
        // La page courante peut provenir d'un résultat clôturé : pousser toujours
        // l'identifiant natif actif avant resetSessionToBlank, sinon le pont garde
        // la création terminée comme référence.
        pushCreationIdToWeb()
        // V18 — retour à la SÉLECTION DES SECTEURS de la maquette V17 (s-sector,
        // parcours/index.html?ecran=secteurs), pas à l'accueil (s-intro). Le
        // MP4 final produit est préservé ; le solde de crédits n'est pas réinitialisé.
        // Même protection que returnToSceneGuide : écran courant conservé tel
        // quel jusqu'à la confirmation s-sector, libération différée atomique.
        val token = pendingTransitionGuard.armScreen("s-sector")
        armPendingTransition(
            token,
            releaseAction = { releasePlayerAndUnbindCamera() },
            jsAction = {
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.resetSessionToBlank('s-sector');",
                    null
                )
            }
        )
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (fsActive) {
                    exitNativeFullscreen()
                    return
                }
                when (overlayState) {
                    OverlayState.CAMERA -> handleCameraBackClick()
                    OverlayState.REVIEW -> handleReviewBack()
                    OverlayState.RENDERING -> {
                        if (rndErrorBox.visibility == View.VISIBLE) {
                            returnToSceneGuide(3)
                        }
                    }
                    OverlayState.FINAL_PLAYER -> startFreshSession()
                    OverlayState.NONE -> {
                        webView.evaluateJavascript(
                            "window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'EXIT_APP';"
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
        audioDiag("lifecycle onResume")
        if (::webView.isInitialized) {
            webView.onResume()
        }
        guideAudioPlayer.onHostResume()
        // Retour d'arrière-plan : le système a pu réafficher les barres
        // pendant l'immersion — on les remasque si le mode est toujours ouvert.
        if (videoFullscreen) applyVideoFullscreenBars(true)
        if (overlayState == OverlayState.CAMERA && cameraRecorder.hasPermissions() && !isRecordingNow) {
            camPermissionPanel.visibility = View.GONE
            bindCameraPreview()
        }
    }

    override fun onPause() {
        super.onPause()
        audioDiag("lifecycle onPause")
        // Sécurité batterie : le maintien d'écran des voix off ne survit pas
        // à la mise en pause de l'activité (la reprise refera play côté JS).
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (isRecordingNow) {
            cameraRecorder.cancelActiveRecording()
        }
        guideAudioPlayer.onHostPause()
        mediaPlayer.pause()
        if (::webView.isInitialized) {
            webView.onPause()
        }
    }

    override fun onDestroy() {
        if (::recordingCountdown.isInitialized) recordingCountdown.cancel()
        super.onDestroy()
        cameraRecorder.unbind()
        guideAudioPlayer.release()
        mediaPlayer.release()
        renderEngine?.cancel()
        ioExec.shutdownNow()
    }

    // Diagnostics audio unifiés : logcat (tag VitrineAudioDiag) + miroir fichier borné.
    private fun audioDiag(line: String) {
        android.util.Log.w("VitrineAudioDiag", line)
        AudioDiagFile.append(this, line)
    }

    inner class VitrineJsBridge {
        @JavascriptInterface
        fun startNewSessionFromUi() {
            mainHandler.post { startFreshSession() }
        }

        // Écran intermédiaire APERÇU GRATUIT : le bouton « OK, voir ma vidéo »
        // de la page Sandbox ouvre le lecteur final natif existant, une seule
        // fois (pressions répétées sans effet). Retourne false si aucun
        // montage n'est en attente : le pont reprend alors sa navigation web.
        @JavascriptInterface
        fun showNativeFinalPlayer(): Boolean {
            if (freePreviewFinalShown) return true
            val pending = pendingFreePreviewResult ?: return false
            val mp4 = pendingFreePreviewMp4 ?: return false
            pendingFreePreviewResult = null
            pendingFreePreviewMp4 = null
            freePreviewFinalShown = true
            freePreviewUncoverFallback?.let { mainHandler.removeCallbacks(it) }
            freePreviewUncoverFallback = null
            mainHandler.post { showFinalPlayer(pending, mp4, "") }
            return true
        }

        @JavascriptInterface
        fun onWebReady() {
            mainHandler.post {
                pushSystemInsetsToWeb()
                pushSavedResponsesToWeb()
                pushCreationIdToWeb()
                guideAudioPlayer.onHostResume()
                // C4 — reprise après mort du processus : si un checkpoint UI
                // durable correspond à la session restaurée, le pousser au
                // pont AVANT le signal de fin de restauration. Le pont
                // revérifie tout (écran autorisé, prises validées contre
                // l'autorité native) avant de bouger quoi que ce soit ; en
                // cas de rejet, le comportement historique ci-dessous suit.
                // Garde à usage unique : ne pousser la restauration que si
                // le démarrage a réellement restauré une session inachevée
                // (reprise après mort du processus), et une seule fois par
                // processus. Sur les chargements suivants (navigation
                // normale), le checkpoint décrit encore l'écran précédent :
                // le repousser renverrait l'utilisateur en arrière à chaque
                // transition (boucle langue ↔ accueil).
                val shouldPushUiRestore = !uiRestorePushed && sessionManager.restoredAtInitialize
                if (shouldPushUiRestore) uiRestorePushed = true
                val uiCheckpoint = if (shouldPushUiRestore) {
                    synchronized(sessionManager) { sessionManager.loadUiCheckpoint() }
                } else {
                    null
                }
                val restorePayload = uiCheckpoint?.let { buildUiRestorePayload(it) }
                if (restorePayload != null) {
                    val quotedPayload = JSONObject.quote(restorePayload)
                    webView.evaluateJavascript(
                        "window.VitrineNativeCallback && window.VitrineNativeCallback.restoreSessionUi($quotedPayload);",
                        null
                    )
                }
                // Signal de fin de restauration native : le pont peut alors
                // reprendre un montage interrompu (récupération après kill) et
                // commencer à enregistrer le checkpoint UI durable.
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.markNativeRestoreComplete();",
                    null
                )
            }
        }

        @JavascriptInterface
        fun onScreenChanged(screenId: String) {
            mainHandler.post {
                currentWebScreenId = screenId
                if (screenId != "s-capture") {
                    guideAudioPlayer.stopAndReset()
                }
                if (pendingTransitionGuard.confirmScreen(screenId)) {
                    if (screenId == "s-free-preview" && pendingFreePreviewResult != null && !freePreviewFinalShown) {
                        // Confirmé à l'init JS du pont, avant le premier
                        // rendu de la page : ne pas démasquer encore (l'ancienne
                        // page « Parle fort » serait visible ~0,3 s). Le
                        // démasquage attend la fin de chargement (onPageReady) ;
                        // un timeout borné libère si ce signal n'arrive jamais.
                        freePreviewConfirmed = true
                        val fallback = Runnable {
                            if (pendingFreePreviewResult != null && !freePreviewFinalShown) {
                                android.util.Log.w("VitrineHost", "FREE_PREVIEW_UNCOVER_FALLBACK timeout=page-ready absent")
                                hidePendingTransitionCover()
                            }
                        }
                        freePreviewUncoverFallback = fallback
                        mainHandler.postDelayed(fallback, guideTransitionTimeoutMs)
                        maybeUncoverFreePreview()
                    } else {
                        hidePendingTransitionCover()
                    }
                }
                updateSystemBarsAppearance()
            }
        }

        // Voix off des écrans de présentation : diagnostic structuré des
        // événements média (logcat, aucune donnée commerciale) et maintien
        // de l'écran allumé pendant la lecture uniquement — une extinction
        // automatique met l'activité en pause et webView.onPause() coupe
        // alors toute lecture HTML en cours (coupure prématurée des voix).
        @JavascriptInterface
        fun logAudioDiag(message: String) {
            audioDiag(message)
        }

        @JavascriptInterface
        fun setKeepScreenOn(enabled: Boolean) {
            mainHandler.post {
                if (enabled) {
                    window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }

        // §9 — confirmation native de la première image décodée du lecteur de
        // prévisualisation. Masque l'overlay caméra uniquement si la notification
        // correspond à la prévisualisation en attente (scène + videoId). Ignore
        // les notifications périméées, d'une autre scène ou d'un autre fichier.
        @JavascriptInterface
        fun onReviewVideoReady(scene: Int, videoId: String) {
            mainHandler.post {
                val matches = pendingPreviewOverlayHide &&
                    pendingReviewScene == scene &&
                    pendingReviewVideoId == videoId.lowercase()
                android.util.Log.i("VitrineTransfer", "VIDEO_FIRST_FRAME_READY scene=$scene videoId=$videoId match=$matches")
                if (matches) hidePendingReviewOverlay()
            }
        }

        // §9 — erreur définitive de chargement du média : libère l'overlay et
        // présente le message de récupération (le lecteur l'affiche). La prise est
        // conservée ; aucun faux état « vidéo prête » n'est créé.
        @JavascriptInterface
        fun onReviewVideoError(scene: Int, videoId: String) {
            mainHandler.post {
                val matches = pendingPreviewOverlayHide &&
                    pendingReviewScene == scene &&
                    pendingReviewVideoId == videoId.lowercase()
                android.util.Log.w("VitrineTransfer", "VIDEO_LOAD_ERROR scene=$scene videoId=$videoId match=$matches")
                if (matches) hidePendingReviewOverlay()
            }
        }

        // Correctif flash « AVANT DE FILMER » — accusé ciblé de fin de navigation
        // vers le guide attendu (scène 1-based), émis par le pont lorsque la page
        // guide de cette scène est réellement chargée. Une confirmation d'une
        // autre scène (callback périmé) ne libère jamais la transition courante.
        @JavascriptInterface
        fun onSceneGuideReady(scene: Int) {
            mainHandler.post {
                if (pendingTransitionGuard.confirmGuide(scene)) {
                    android.util.Log.i("VitrineHost", "SCENE_GUIDE_READY scene=$scene")
                    hidePendingTransitionCover()
                }
            }
        }

        @JavascriptInterface
        fun guideAudioPrepare(assetPath: String) {
            ioExec.execute { guideAudioPlayer.prepare(assetPath) }
        }

        @JavascriptInterface
        fun guideAudioPlay() {
            ioExec.execute { guideAudioPlayer.play() }
        }

        @JavascriptInterface
        fun guideAudioPause() {
            ioExec.execute { guideAudioPlayer.pause() }
        }

        @JavascriptInterface
        fun guideAudioSeekTo(positionMs: Long) {
            ioExec.execute { guideAudioPlayer.seekTo(positionMs) }
        }

        @JavascriptInterface
        fun guideAudioSeekBy(deltaMs: Long) {
            ioExec.execute { guideAudioPlayer.seekBy(deltaMs) }
        }

        @JavascriptInterface
        fun guideAudioStop() {
            ioExec.execute { guideAudioPlayer.stopAndReset() }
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
        fun onTemplateSelected(templateId: String) {
            mainHandler.post {
                if (!com.vitrinevideo.app.flow.TemplateCatalogue.isSupported(templateId)) return@post
                sessionManager.selectTemplate(templateId)
                loadedPackage = null
                preloadTemplatePackage(templateId)
            }
        }

        // §4/PRIORITÉ 1 — expose le véritable contrat de formulaire du package actif
        // au pont V17. Transmet les clés réelles de TemplateFormSpec (key, prompt,
        // example, required, valueType) ; aucune fabrication de JSON. Si le package
        // n'est pas encore chargé (chargement asynchrone), erreur explicite : le
        // pont ignore le payload (pas de questions) et ne continue pas avec un
        // contrat incomplet/fictif. Le pont retient à chaque changement d'écran.
        @JavascriptInterface
        fun getTemplateFormJson(): String {
            val pkg = loadedPackage
            if (pkg == null) {
                android.util.Log.w("VitrineTransfer", "TEMPLATE_FORM_JSON_PENDING — package non chargé, contrat non disponible")
                return "{\"error\":\"PACKAGE_NOT_LOADED\"}"
            }
            val root = JSONObject()
            root.put("titre", pkg.formSpec.title)
            val arr = JSONArray()
            for (q in pkg.formSpec.questions) {
                val obj = JSONObject()
                obj.put("key", q.key)
                obj.put("prompt", q.prompt)
                obj.put("example", q.example)
                obj.put("required", q.required)
                obj.put("valueType", q.valueType)
                arr.put(obj)
            }
            root.put("questions", arr)
            android.util.Log.i("VitrineTransfer", "TEMPLATE_FORM_JSON_SENT template=" + pkg.templateId + " questions=" + pkg.formSpec.questions.size)
            return root.toString()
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

        // C4 — checkpoint UI durable poussé par le pont (écran exact, champs
        // en cours, scroll, paramètres du tunnel). Écriture bornée et
        // atomique dans SessionLifecycleManager ; aucune copie vidéo.
        @JavascriptInterface
        fun saveUiCheckpoint(uiStateJson: String) {
            synchronized(sessionManager) { sessionManager.saveUiCheckpoint(uiStateJson) }
        }

        // « Voir grand » : le pont relaie l'ouverture/fermeture du mode
        // immersif des prévisualisations. Même lecteur, même source — seul
        // l'habillage système change (barres masquées pendant la lecture).
        @JavascriptInterface
        fun setVideoFullscreen(open: Boolean) {
            mainHandler.post {
                videoFullscreen = open
                applyVideoFullscreenBars(open)
            }
        }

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

        @JavascriptInterface
        fun openSceneCamera(sceneIndex: Int) {
            mainHandler.post { this@MainActivity.openSceneCamera(sceneIndex) }
        }

        @JavascriptInterface
        fun openSceneReview(sceneIndex: Int) {
            mainHandler.post { this@MainActivity.openSceneReview(sceneIndex) }
        }

        @JavascriptInterface
        fun launchMontage() {
            mainHandler.post {
                if (sessionManager.progression.isAllScenesValidated()) {
                    this@MainActivity.triggerSandboxRenderRequest()
                }
            }
        }

        // Single host-request dispatcher used by the Sandbox v17 adapter
        // (android-v17-bridge.js -> callNative('handleHostRequest', json)).
        // Contract: {version: 1, action, payload}. Scene actions go through
        // native validation; render.prepare starts the historical engine only
        // after the four accepted video identities are re-checked against the
        // native session. share.whatsapp / export.save address only a registered,
        // verified final MP4. payment.request remains logged and unexecuted.
        @JavascriptInterface
        fun handleHostRequest(json: String) {
            val request = runCatching { JSONObject(json) }.getOrNull()
            if (request == null) {
                android.util.Log.w("VitrineHost", "Malformed host request dropped")
                return
            }
            val version = request.optInt("version", -1)
            val action = request.optString("action")
            val payload = request.optJSONObject("payload") ?: JSONObject()
            if (version != 1 || action.isBlank()) {
                android.util.Log.w("VitrineHost", "Unsupported host request version=$version action=$action")
                return
            }
            // La création active, seule référence de confiance pour creationId.
            val activeCreationId = sessionManager.creationId
            val claimedCreationId = payload.optString("creationId").trim()
            // Validation partagée pour TOUTES les requêtes scène (camera.open,
            // review.accept, review.retake, review.quit). La création active est la
            // seule référence de confiance : un creationId périmé ou inconnu est
            // refusé, sans exception — quitter une création exige de la désigner.
            fun validatedSceneRequest(): Pair<Int, String>? {
                val scene = payload.optInt("scene", -1)
                val requestId = payload.optString("requestId").trim()
                if (scene !in 1..4 || requestId.isEmpty() || requestId.length > 256) return null
                if (claimedCreationId != activeCreationId) return null
                return scene to requestId
            }
            // Rejeu : un requestId déjà servi par ce processus ne passe pas deux fois.
            fun gateHostRequest(requestId: String, gateAction: String, scene: Int): Boolean =
                if (tryConsumeFreshHostRequest(requestId, gateAction, scene)) {
                    true
                } else {
                    android.util.Log.w("VitrineHost", "host replay rejected action=$gateAction requestId=$requestId")
                    false
                }
            // camera.open keeps its historical message; review.* get the review one.
            fun rejectRequest(webCallback: String) {
                android.util.Log.w("VitrineHost", "scene request rejected action=$action")
                mainHandler.post {
                    webView.evaluateJavascript(
                        "window.VitrineNativeCallback && window.VitrineNativeCallback.$webCallback();",
                        null
                    )
                }
            }
            fun rejectSceneRequest() = rejectRequest("reviewAcceptFailed")
            // Le montage ne se déclenche pas depuis une simple affirmation web :
            // les quatre prises sont revérifiées contre la session native, dans
            // l'ordre, sans prise provisoire.
            fun validatedRenderRequest(): Pair<String, List<String>>? {
                val requestId = payload.optString("requestId").trim()
                if (!safeJsonRequestId(requestId) || claimedCreationId != activeCreationId) return null
                val scenes = payload.optJSONArray("scenes") ?: return null
                if (scenes.length() != 4) return null
                val seen = mutableSetOf<Int>()
                val videoIds = mutableListOf<String>()
                for (index in 0 until scenes.length()) {
                    val item = scenes.optJSONObject(index) ?: return null
                    val scene = item.optInt("scene", -1)
                    val videoId = finalVideoId(item.optString("videoId")) ?: return null
                    if (scene !in 1..4 || !seen.add(scene)) return null
                    val nativeId = synchronized(sessionManager) { sessionManager.progression.getValidatedSceneVideoId(scene - 1) }
                        ?.lowercase()
                    if (nativeId != videoId) return null
                    val hasPending = synchronized(sessionManager) { sessionManager.progression.hasPendingScene(scene - 1) }
                    if (hasPending) return null
                    videoIds += videoId
                }
                return requestId to videoIds
            }
            // Les exports parlent du résultat clos, pas du brouillon courant :
            // leur autorité est le registre persisté de MP4 vérifiés, jamais
            // l'identifiant de création actif (qui a déjà été renouvelé).
            fun validatedFinalOutputRequest(): Pair<RegisteredFinalVideo, String>? {
                val requestId = payload.optString("requestId").trim()
                val videoId = finalVideoId(payload.optString("videoId")) ?: return null
                val creationId = claimedCreationId
                if (!safeJsonRequestId(requestId) || creationId.isBlank()) return null
                if (!Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$").matches(creationId)) return null
                val record = findRegisteredFinalVideo(videoId) ?: return null
                if (record.creationId != creationId) return null
                return record to requestId
            }
            when (action) {
                "camera.open" -> {
                    val validated = validatedSceneRequest()
                    if (validated == null) {
                        rejectRequest("showCaptureUnavailable")
                        return
                    }
                    val (scene, requestId) = validated
                    if (!gateHostRequest(requestId, "camera.open", scene)) {
                        rejectRequest("showCaptureUnavailable")
                        return
                    }
                    mainHandler.post {
                        pendingHostCapture = PendingHostCapture(requestId, scene)
                        openSceneCamera(scene - 1)
                    }
                }
                // D5 — « VALIDER ET CONTINUER » : acceptation native exclusive.
                // acceptScene() vérifie la prise (ordre, source CAMERAX_REAL,
                // durée minimale SHA/validator) et persiste le checkpoint ; le
                // web ne se déclare jamais validé. Échec -> message stable côté
                // Sandbox, la prise reste provisoire.
                "review.accept" -> {
                    val validated = validatedSceneRequest()
                    if (validated == null) {
                        rejectSceneRequest()
                        return
                    }
                    val (scene, requestId) = validated
                    if (!gateHostRequest(requestId, "review.accept", scene)) {
                        rejectSceneRequest()
                        return
                    }
                    ioExec.execute {
                        val index = scene - 1
                        val integrityFailure = sessionManager.verifyTakeIntegrity(index)
                        if (integrityFailure != null) {
                            android.util.Log.w("VitrineHost", "review.accept integrity refused: $integrityFailure")
                            mainHandler.post {
                                webView.evaluateJavascript(
                                    "window.VitrineNativeCallback && window.VitrineNativeCallback.reviewAcceptFailed();",
                                    null
                                )
                            }
                            return@execute
                        }
                        mainHandler.post {
                            val acceptResult = runCatching { sessionManager.acceptScene(index) }
                            if (acceptResult.isFailure) {
                                val failure = acceptResult.exceptionOrNull()
                                android.util.Log.w(
                                    "VitrineHost",
                                    "review.accept rejected (${failure?.let { it::class.simpleName }}): ${failure?.message}"
                                )
                                webView.evaluateJavascript(
                                    "window.VitrineNativeCallback && window.VitrineNativeCallback.reviewAcceptFailed();",
                                    null
                                )
                                return@post
                            }
                            android.util.Log.i("VitrineHost", "scene $scene accepted (review.accept)")
                            navigateAfterSceneAccepted(index)
                        }
                    }
                }
                // D5 — « REFAIRE LA SCÈNE » : invalidation native (pendingTakes +
                // takes + fichier orphelin), purge de la fiche Sandbox, puis la
                // caméra historique se rouvre sur la même scène.
                "review.retake" -> {
                    val validated = validatedSceneRequest()
                    if (validated == null) {
                        rejectSceneRequest()
                        return
                    }
                    val (scene, requestId) = validated
                    if (!gateHostRequest(requestId, "review.retake", scene)) {
                        rejectSceneRequest()
                        return
                    }
                    mainHandler.post {
                        val index = scene - 1
                        mediaPlayer.release()
                        sessionManager.retakeScene(index)
                        invalidateWebCapture(index)
                        // Correlate the re-take with the same host-request channel
                        // the camera.open path uses, so the finished take is handed
                        // back to the Sandbox preview via receiveCapture.
                        pendingHostCapture = PendingHostCapture(requestId, scene)
                        openSceneCamera(index)
                    }
                }
                // D5 — « Quitter ce modèle ? » : fermeture de session native —
                // supprimée des prises et du checkpoint, identité de création
                // renouvelée. Les réponses du commerçant sont conservées.
                "review.quit" -> {
                    val validated = validatedSceneRequest()
                    if (validated == null) {
                        android.util.Log.w("VitrineHost", "review.quit rejected: creationId mismatch or invalid scene/requestId (stale id refused)")
                        return
                    }
                    val (scene, requestId) = validated
                    if (!gateHostRequest(requestId, "review.quit", scene)) {
                        android.util.Log.w("VitrineHost", "review.quit replay rejected requestId=$requestId")
                        return
                    }
                    mainHandler.post { closeActiveCreationAndExitToTemplates() }
                }
                // Le pont affiche la Sandbox suite/chargement puis demande le moteur.
                // Android le valide et le démarre ; aucun écran de rendu natif ne s'affiche.
                "render.prepare" -> {
                    val validated = validatedRenderRequest()
                    if (validated == null) {
                        val requestId = payload.optString("requestId").trim().ifBlank { null }
                        val creationId = claimedCreationId.ifBlank { activeCreationId }
                        sendRenderReceive(requestId, creationId, "error")
                        return
                    }
                    val (requestId, _) = validated
                    if (!gateHostRequest(requestId, "render.prepare", 0)) {
                        android.util.Log.w("VitrineHost", "render.prepare replay rejected requestId=$requestId")
                        return
                    }
                    mainHandler.post { this@MainActivity.launchRealMontageRender(requestId) }
                }
                "share.whatsapp" -> {
                    val validated = validatedFinalOutputRequest()
                    if (validated == null) {
                        android.util.Log.w("VitrineHost", "share.whatsapp rejected: unregistered or mismatched final video")
                        return
                    }
                    val (record, requestId) = validated
                    if (!gateHostRequest(requestId, "share.whatsapp", 0)) {
                        android.util.Log.w("VitrineHost", "share.whatsapp replay rejected requestId=$requestId")
                        return
                    }
                    val operationId = "share-${System.currentTimeMillis().toString(36)}"
                    mainHandler.post {
                        if (!shareRegisteredFinalVideo(record, requestId, operationId)) {
                            sendOutputActionReceive("share", "error", requestId, operationId, record)
                            sendOutputResult("failed", record)
                            return@post
                        }
                        // §3 IDEMPOTENCE : marque l'export public. Le débit crédit est
                        // consommé UNIQUEMENT si c'est le premier export de cette
                        // publicité (`markExported` retourne true). Un ENREGISTRER
                        // précédent (ou inverse) ne redébite pas.
                        val firstExport = runCatching { markExported(record) }.getOrElse { failure ->
                            android.util.Log.e("VitrineHost", "markExported failed for share: ${failure.message}", failure)
                            false
                        }
                        sendOutputResult(if (firstExport) "shared" else "shared_already_exported", record)
                    }
                }
                "export.save" -> {
                    val validated = validatedFinalOutputRequest()
                    if (validated == null) {
                        android.util.Log.w("VitrineHost", "export.save rejected: unregistered or mismatched final video")
                        return
                    }
                    val (record, requestId) = validated
                    if (!gateHostRequest(requestId, "export.save", 0)) {
                        android.util.Log.w("VitrineHost", "export.save replay rejected requestId=$requestId")
                        return
                    }
                    val operationId = "save-${System.currentTimeMillis().toString(36)}"
                    sendOutputActionReceive("save", "pending", requestId, operationId, record)
                    ioExec.execute {
                        val ensured = ensurePublishedFinalVideo(record)
                        if (ensured == null) {
                            val reason = "Movies/VitrineVideo verification or repair failed"
                            android.util.Log.e("VitrineHost", "export.save failed for ${record.videoId.take(12)}: $reason")
                            sendOutputActionReceive("save", "error", requestId, operationId, record)
                            sendOutputResult("failed", record)
                            return@execute
                        }
                        val (verifiedRecord, _) = ensured
                        // §3 IDEMPOTENCE : marque l'export public. Le débit crédit est
                        // consommé UNIQUEMENT si c'est le premier export de cette
                        // publicité (`markExported` retourne true). Un PARTAGER
                        // précédent (ou inverse) ne redébite pas.
                        val firstExport = runCatching { markExported(verifiedRecord) }.getOrElse { failure ->
                            android.util.Log.e("VitrineHost", "markExported failed for save: ${failure.message}", failure)
                            false
                        }
                        sendOutputActionReceive("save", "success", requestId, operationId, verifiedRecord)
                        sendOutputResult(if (firstExport) "saved" else "saved_already_exported", verifiedRecord)
                    }
                }
                "payment.request" -> {
                    // Le service d'autorisation commerciale (paiement) n'est PAS
                    // déployé. Refus explicite cohérent : aucune réponse silencieuse
                    // (le `else` ne doit JAMAIS absorber une action émise par le
                    // pont), aucun succès simulé. La réponse `error` libère le
                    // pending côté pont et ne présente aucun paiement réussi.
                    val requestId = payload.optString("requestId").trim()
                    val creationId = payload.optString("creationId").trim()
                    if (!safeJsonRequestId(requestId) || creationId.isBlank() ||
                        claimedCreationId != creationId
                    ) {
                        android.util.Log.w("VitrineHost", "payment.request rejected: unregistered or mismatched request")
                        return
                    }
                    if (!gateHostRequest(requestId, "payment.request", 0)) {
                        return
                    }
                    val result = JSONObject().apply {
                        put("requestId", requestId)
                        put("status", "error")
                        put("creationId", creationId)
                        put("language", currentLang)
                        put("message", if (fr()) "Le paiement n'est pas disponible. Nécessite l'application Android." else "Payment is not available. Requires the Android app.")
                    }
                    val json = result.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")
                    mainHandler.post {
                        webView.evaluateJavascript(
                            "window.VitrineNativeCallback && window.VitrineNativeCallback.receivePayment($json);",
                            null
                        )
                    }
                }
                else -> android.util.Log.w("VitrineHost", "Unsupported host request action=$action")
            }
        }

        // Read-only authority queries consumed by the Sandbox v17 adapter
        // (nativeSceneState / nativeAcceptedScene). 0-based sceneIndex, like the
        // rest of the native capture contract. Video ids are the SHA-256 of the
        // take file, identical to what receiveCapture reports. Empty string = none.
        @JavascriptInterface
        fun getValidatedSceneVideoId(sceneIndex: Int): String {
            synchronized(sessionManager) {
                return sessionManager.progression.getValidatedSceneVideoId(sceneIndex) ?: ""
            }
        }

        @JavascriptInterface
        fun hasPendingScene(sceneIndex: Int): Boolean {
            synchronized(sessionManager) {
                return sessionManager.progression.hasPendingScene(sceneIndex)
            }
        }

        @JavascriptInterface
        fun getReviewableSceneVideoId(sceneIndex: Int): String {
            synchronized(sessionManager) {
                return sessionManager.progression.getReviewableSceneVideoId(sceneIndex) ?: ""
            }
        }

        // ----------------------------------------------------------------------
        // FIN ABONNEMENT — SIMULATION TEST_ONLY
        // Garde obligatoire côté natif : la simulation n'est accessible que si
        // le marqueur de build IS_CANDIDATE_TEST_BUILD est activé (variante de
        // test explicitement autorisée). Dans toute autre variante (Release
        // commerciale incluse), les méthodes renvoient un refus et le bouton
        // Sandbox reste inaccessible. Aucun débit, aucun abonnement réel.
        // ----------------------------------------------------------------------

        @JavascriptInterface
        fun isCandidateTestBuild(): Boolean =
            com.vitrinevideo.app.BuildConfig.IS_CANDIDATE_TEST_BUILD

        @JavascriptInterface
        fun getTestEntitlementJson(): String {
            // Marqueur de build contrôlé : false dans toutes les variantes
            // existantes. Aucune donnée de test n'est exposée hors variante.
            if (!com.vitrinevideo.app.BuildConfig.IS_CANDIDATE_TEST_BUILD) return ""
            return JSONObject().apply {
                put("creditsRemaining", 0)
                put("pass", "expired")
            }.toString()
        }

        @JavascriptInterface
        fun expireTestPass() {
            // Double garde : la simulation ne passe que si le marqueur de build
            // est activé. Sinon, refus explicite, aucun effet.
            if (!com.vitrinevideo.app.BuildConfig.IS_CANDIDATE_TEST_BUILD) {
                android.util.Log.w("VitrineHost", "expireTestPass rejected: not a candidate test build")
                return
            }
            mainHandler.post {
                // Parcours de simulation prévu : on pousse un changement
                // d'entitlement « pass expiré », puis le pont navigue vers
                // l'écran FIN ABONNEMENT réel (etapes?ecran=expire).
                val payload = JSONObject().apply {
                    put("creditsRemaining", 0)
                    put("pass", "expired")
                }
                val quoted = JSONObject.quote(payload.toString())
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.onEntitlementChanged($quoted);",
                    null
                )
                webView.evaluateJavascript(
                    "window.VitrineNativeCallback && window.VitrineNativeCallback.navigateExpireSimulation();",
                    null
                )
            }
        }

        // ----------------------------------------------------------------------
        // §6 CONNEXION — deux états distincts ne doivent PAS être confondus :
        //   - absence d'Internet ;
        //   - Internet disponible, mais service Cloudflare indisponible.
        // État général de la connexion : privilégier les capacités Android
        // NET_CAPABILITY_INTERNET + NET_CAPABILITY_VALIDATED (robustes face aux
        // restrictions opérateurs et aux ports bloqués). Le probe TCP reste un
        // repli secondaire si VALIDATED n'est pas affichée. Le parcours de
        // création reste local et ne dépend pas d'ici.
        // ----------------------------------------------------------------------
        @JavascriptInterface
        fun getValidatedNetwork(): Boolean {
            return runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork ?: return@runCatching false
                val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
                // État général : capacité INTERNET + VALIDATED (préférée, robuste).
                if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return@runCatching false
                }
                if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                    return@runCatching true
                }
                // Repli secondaire : si VALIDATED n'est pas affichée, probe TCP.
                probeInternetReachable()
            }.getOrDefault(false)
        }

        /** Disponibilité du véritable endpoint commercial Cloudflare. Tant que le
         *  serveur n'est pas déployé : endpoint non configuré → false (état distinct
         *  « Internet disponible mais service indisponible »). Aucune API fictive. */
        @JavascriptInterface
        fun isCloudflareServiceAvailable(): Boolean {
            return runCatching {
                val endpoint = readSupportConfig().optString("cloudflare_endpoint", "").trim()
                if (endpoint.isBlank()) return@runCatching false
                probeEndpointReachable(endpoint)
            }.getOrDefault(false)
        }

        /** Connexion TCP courte vers un hôte stable : repli secondaire pour
         *  l'Internet réel (si NET_CAPABILITY_VALIDATED absente). Aucun service
         *  métier contacté. */
        private fun probeInternetReachable(): Boolean {
            val probes = listOf("1.1.1.1" to 443, "8.8.8.8" to 53)
            // Déstructuration explicite du Pair (parenthèses) : `any` passe un
            // seul élément (Pair<String, Int>) ; un lambda à deux paramètres
            // sans parenthèses serait une erreur de compilation.
            return probes.any { (host, port) ->
                runCatching {
                    val socket = Socket()
                    socket.connect(java.net.InetSocketAddress(host, port), 1500)
                    socket.close()
                    true
                }.getOrDefault(false)
            }
        }

        /** Reachabilité réelle de l'endpoint Cloudflare (probe HTTP HEAD court).
         *  Seul un code 2xx prouve que le service est réellement disponible.
         *  4xx/5xx = reachable mais NON fonctionnel : considéré comme indisponible
         *  (l'autorisation commerciale ne serait pas obtenue). */
        private fun probeEndpointReachable(endpoint: String): Boolean {
            return runCatching {
                val conn = (java.net.URL(endpoint).openConnection() as java.net.HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 1500
                    readTimeout = 1500
                    instanceFollowRedirects = false
                }
                try {
                    conn.responseCode in 200..299
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
        }

        // ----------------------------------------------------------------------
        // §5 IDENTITÉ D'INSTALLATION — identifiant local stable.
        // Généré une fois, conservé dans le stockage PRIVÉ Android, stable
        // après redémarrage/mise à jour. Distinct de l'identité commerçant et
        // de l'identité serveur. Base pour l'association future serveur.
        // Ne prétend pas empêcher la réinstallation : cette protection relève
        // de l'autorité serveur une fois le service déployé.
        // ----------------------------------------------------------------------
        @JavascriptInterface
        fun getInstallationId(): String = installationId()

        private fun installationId(): String {
            val prefs: SharedPreferences =
                getSharedPreferences("vitrine_installation", Context.MODE_PRIVATE)
            var id = prefs.getString("installation_id", null)
            if (id.isNullOrBlank()) {
                id = UUID.randomUUID().toString()
                prefs.edit().putString("installation_id", id).apply()
            }
            return id
        }

        // ----------------------------------------------------------------------
        // §7 WHATSAPP HELP — contrat de configuration Cloudflare.
        // Le numéro et la phrase de bienvenue ne sont JAMAIS codés dans l'app.
        // Ils sont lus d'un fichier de configuration privé que Cloudflare
        // peuplera via le futur service. Tant que le serveur n'est pas
        // déployé : état de repli explicite, aucun numéro inventé.
        // ----------------------------------------------------------------------
        @JavascriptInterface
        fun getSupportPromise(language: String): String {
            return runCatching {
                val config = readSupportConfig()
                val key = if (language == "en") "promise_en" else "promise_fr"
                config.optString(key, "")
            }.getOrDefault("")
        }

        @JavascriptInterface
        fun requestSupportContact() {
            mainHandler.post {
                // Sans Internet réel : dialogue d'assistance (repli).
                if (!getValidatedNetwork()) {
                    answerSupportStatus("offline")
                    return@post
                }
                val number = readSupportConfig().optString("whatsapp", "").trim()
                if (number.isBlank()) {
                    // Numéro non encore configuré (Cloudflare) : repli explicite,
                    // aucun numéro inventé, aucun succès annoncé.
                    android.util.Log.w("VitrineHost", "requestSupportContact: no WhatsApp number configured yet")
                    answerSupportStatus("unavailable")
                    return@post
                }
                runCatching {
                    val uri = Uri.parse("https://wa.me/$number")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(intent)
                    answerSupportStatus("opened")
                }.onFailure { failure ->
                    android.util.Log.e("VitrineHost", "requestSupportContact failed: ${failure.message}", failure)
                    answerSupportStatus("unavailable")
                }
            }
        }

        /** Lecture du fichier de configuration support (préparé par Cloudflare).
         *  Absent → config vide → repli explicite. */
        private fun readSupportConfig(): org.json.JSONObject {
            return runCatching {
                val file = File(filesDir, "vitrine-support-config.json")
                if (file.isFile) org.json.JSONObject(file.readText(Charsets.UTF_8))
                else org.json.JSONObject()
            }.getOrDefault(org.json.JSONObject())
        }

        /** Callback JS : status « opened » / « offline » / « unavailable » (§7). */
        private fun answerSupportStatus(status: String) {
            val quoted = JSONObject.quote(status)
            webView.evaluateJavascript(
                "window.VitrineNativeCallback && window.VitrineNativeCallback.onSupportResult($quoted);",
                null
            )
        }
    }
}
