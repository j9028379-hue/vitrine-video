package com.vitrinevideo.delivery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.vitrinevideo.app.camera.CameraXSceneRecorder;
import com.vitrinevideo.app.camera.RecordingCountdown;
import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.app.flow.SessionLifecycleManager;
import com.vitrinevideo.app.flow.TemplateCatalogue;
import com.vitrinevideo.app.flow.TemplatePackageRepository;
import com.vitrinevideo.app.player.VitrineMediaPlayer;
import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;

import org.json.JSONObject;

import java.io.File;
import java.util.List;

/** Native camera/countdown/review surface used by the WebView delivery flow. */
public final class CaptureActivity extends AppCompatActivity implements CameraXSceneRecorder.Callback {
    public static final String EXTRA_REQUEST_ID = "requestId";
    public static final String EXTRA_SCENE = "scene";
    public static final String EXTRA_DURATION_SEC = "durationSec";
    public static final String EXTRA_CREATION_ID = "creationId";
    public static final String EXTRA_ERROR = "error";
    public static final String EXTRA_SCENE_ID = "sceneId";
    public static final String EXTRA_FILE_PATH = "filePath";
    public static final String EXTRA_DURATION_US = "durationUs";
    public static final String EXTRA_WIDTH = "width";
    public static final String EXTRA_HEIGHT = "height";
    public static final String EXTRA_ROTATION = "rotation";
    public static final String EXTRA_AUDIO = "audioPresent";
    public static final String EXTRA_SHA256 = "sha256";
    public static final String EXTRA_RECORDED_AT = "recordedAtEpochMs";
    public static final String EXTRA_TEMPLATE_ID = "templateId";
    public static final String EXTRA_LANGUAGE = "language";
    public static final String EXTRA_ACCEPTED = "accepted";
    public static final String EXTRA_ADVANCE = "advance";
    public static final String EXTRA_GUIDE_SCENE = "guideScene";
    public static final String EXTRA_RETAKE = "retake";
    public static final String EXTRA_RETAKE_REQUEST = "retakeRequest";
    /** V17 returns the real take to the Web review instead of opening the historical native review. */
    public static final String EXTRA_WEB_REVIEW = "webReview";

    private static final int PERMISSIONS_CODE = 42;
    private final Handler main = new Handler(Looper.getMainLooper());

    private enum OverlayState {
        NONE,
        CAMERA,
        REVIEW,
        RENDERING,
        FINAL_PLAYER
    }

    private FrameLayout rootContainer;
    private FrameLayout cameraOverlay;
    private LinearLayout reviewOverlay;
    private LinearLayout camRootCol;
    private PreviewView camPreviewView;
    private TextView camSceneBadge;
    private TextView camPromptText;
    private TextView camTimerText;
    private ProgressBar camProgressBar;
    private TextView camRecIndicator;
    private Button camActionBtn;
    private Button camBackBtn;
    private LinearLayout camPermissionPanel;
    private TextView camPermissionMsg;
    private Button camPermissionAllowBtn;
    private Button camPermissionBackBtn;

    private LinearLayout revHeaderContainer;
    private LinearLayout revFooterContainer;
    private TextView revHeaderTitle;
    private TextView revHeaderBadge;
    private TextView revMainTitle;
    private TextView revSummaryText;
    private TextureView revTextureView;
    private Button revCenterPlayBtn;
    private SeekBar revSeekBar;
    private TextView revTimeText;
    private Button revSoundBtn;
    private Button revPauseBtn;
    private TextView revValidationNote;
    private Button revRedoBtn;
    private Button revNextBtn;

    private CameraXSceneRecorder cameraRecorder;
    private RecordingCountdown countdown;
    private VitrineMediaPlayer mediaPlayer;
    private SessionLifecycleManager sessionManager;
    private CapturedSceneTake currentTake;
    private LoadedTemplatePackage loadedPackage;
    private OverlayState overlayState = OverlayState.NONE;
    private int scene = 1;
    private int activeSceneIndex = 0;
    private int durationSec;
    private boolean recordingNow;
    private boolean finishing;
    private boolean cameraBound;
    private boolean retakeRequested;
    private boolean webReview;
    private String currentLang = "fr";
    private String templateId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        scene = getIntent().getIntExtra(EXTRA_SCENE, 1);
        durationSec = getIntent().getIntExtra(EXTRA_DURATION_SEC, 0);
        activeSceneIndex = scene - 1;
        String language = getIntent().getStringExtra(EXTRA_LANGUAGE);
        if (language != null && !language.isEmpty()) currentLang = language;
        templateId = getIntent().getStringExtra(EXTRA_TEMPLATE_ID);
        sessionManager = DeliverySession.get(this);
        if (templateId == null || templateId.isEmpty()) templateId = sessionManager.getTemplateId();
        try {
            BaselineScope.requireOperational(templateId);
        } catch (Exception error) {
            finishWithError(error.getMessage());
            return;
        }
        String requestedCreationId = getIntent().getStringExtra(EXTRA_CREATION_ID);
        if (scene < 1 || scene > 4 || durationSec <= 0 || activeSceneIndex < 0 || activeSceneIndex > 3
                || !templateId.equals(sessionManager.getTemplateId())
                || (requestedCreationId != null && !requestedCreationId.isEmpty()
                    && !requestedCreationId.equals(sessionManager.getCreationId()))) {
            finishWithError("La session de capture a changé");
            return;
        }
        try {
            loadCapturePackage();
            durationSec = guideFor(activeSceneIndex).getDurationSec();
            retakeRequested = getIntent().getBooleanExtra(EXTRA_RETAKE_REQUEST, false);
            webReview = getIntent().getBooleanExtra(EXTRA_WEB_REVIEW, false);
            if (retakeRequested
                    && sessionManager.getProgression().getReviewableTake(activeSceneIndex) != null) {
                sessionManager.retakeScene(activeSceneIndex);
            }
            currentTake = null;
        } catch (Exception error) {
            finishWithError("CAMERA_ERROR: " + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()));
            return;
        }
        buildUi();
        if (hasPermissions()) init(); else requestPermissions(
                new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO}, PERMISSIONS_CODE);
    }

    private boolean hasPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != PERMISSIONS_CODE) return;
        if (hasPermissions()) init();
        else showPermissionError(fr()
                ? "Les autorisations caméra et microphone sont obligatoires pour filmer tes 4 scènes. Aucune vidéo simulée ne sera utilisée."
                : "Camera and microphone permissions are required to film your 4 scenes. No simulated video will be used.");
    }

    /** Load the exact pack through the frozen repository, including private music assets. */
    private void loadCapturePackage() throws Exception {
        if (loadedPackage != null) return;
        if (templateId == null || templateId.isEmpty()) throw new Exception("Modèle de pack requis");
        JSONObject request = new JSONObject().put("templateId", templateId);
        PackContract.Contract contract = PackContract.load(this, request);
        // PackContract verifies the embedded ZIP bytes before the repository
        // extracts them. The repository also extracts music_libraries to a real
        // private directory instead of passing an asset path to the engine.
        loadedPackage = TemplatePackageRepository.INSTANCE.ensureLoaded(
                getApplicationContext(), contract.templateId);
        if (!contract.templateId.equals(loadedPackage.getTemplateId())
                || !contract.version.equals(loadedPackage.getVersion())) {
            throw new Exception("Pack chargé différent du contrat");
        }
        if (loadedPackage.getCaptureGuides().size() != 4) {
            throw new Exception("Quatre guides de scène sont requis");
        }
        sessionManager.configureForPackage(loadedPackage);
    }

    private SceneCaptureGuideSpec guideFor(int sceneIndex) {
        if (loadedPackage == null) throw new IllegalStateException("Pack non chargé");
        List<SceneCaptureGuideSpec> guides = loadedPackage.getCaptureGuides();
        if (sceneIndex < 0 || sceneIndex >= guides.size()) throw new IndexOutOfBoundsException("Scène invalide");
        return guides.get(sceneIndex);
    }

    private void buildUi() {
        rootContainer = new FrameLayout(this);
        rootContainer.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cameraOverlay = buildCameraOverlay();
        reviewOverlay = buildReviewOverlay();
        rootContainer.addView(cameraOverlay);
        rootContainer.addView(reviewOverlay);
        setContentView(rootContainer);
        showOverlay(OverlayState.NONE);
        setupWindowInsets();
        setupBackNavigation();
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackPressed();
            }
        });
    }

    private void handleBackPressed() {
        if (finishing) return;
        if (overlayState == OverlayState.REVIEW) handleReviewBack();
        else handleCameraBackClick();
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootContainer, (view, insets) -> {
            androidx.core.graphics.Insets system = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            camRootCol.setPadding(dp(14) + system.left, dp(14) + system.top,
                    dp(14) + system.right, dp(18) + system.bottom);
            revHeaderContainer.setPadding(dp(16) + system.left, dp(14) + system.top,
                    dp(16) + system.right, dp(8));
            revFooterContainer.setPadding(dp(16) + system.left, dp(8),
                    dp(16) + system.right, dp(16) + system.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(rootContainer);
    }

    private boolean fr() {
        return !"en".equals(currentLang);
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private GradientDrawable pillDrawable(String fillHex) {
        return pillDrawable(fillHex, null, 999);
    }

    private GradientDrawable pillDrawable(String fillHex, String strokeHex) {
        return pillDrawable(fillHex, strokeHex, 999);
    }

    private GradientDrawable pillDrawable(String fillHex, String strokeHex, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(fillHex));
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeHex != null) drawable.setStroke(dp(1), Color.parseColor(strokeHex));
        return drawable;
    }

    private int[] responsivePlayerDimensions(float heightFraction, int minDp, int maxDp) {
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        float density = Math.max(1.0f, metrics.density);
        float screenHeightDp = metrics.heightPixels / density;
        float screenWidthDp = metrics.widthPixels / density;
        float targetH = Math.max(minDp, Math.min(maxDp, screenHeightDp * heightFraction));
        float maxAllowedW = Math.max(140.0f, screenWidthDp - 48.0f);
        float targetW = Math.min(targetH * 9.0f / 16.0f, maxAllowedW);
        float finalH = targetW * 16.0f / 9.0f;
        return new int[]{Math.round(targetW * density), Math.round(finalH * density)};
    }

    private FrameLayout buildCameraOverlay() {
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(Color.parseColor("#050505"));
        frameLayout.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        frameLayout.setClickable(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(14), dp(14), dp(18));
        root.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        camRootCol = root;

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        camBackBtn = new Button(this);
        camBackBtn.setText("←");
        camBackBtn.setTextSize(18.0f);
        camBackBtn.setTextColor(Color.WHITE);
        camBackBtn.setBackground(pillDrawable("#222636"));
        camBackBtn.setOnClickListener(view -> handleCameraBackClick());
        camSceneBadge = new TextView(this);
        camSceneBadge.setTextSize(16.0f);
        camSceneBadge.setTypeface(null, Typeface.BOLD);
        camSceneBadge.setTextColor(Color.WHITE);
        camSceneBadge.setGravity(Gravity.CENTER);
        camSceneBadge.setText("Scène 1 / 4");
        camRecIndicator = new TextView(this);
        camRecIndicator.setTextSize(13.0f);
        camRecIndicator.setTypeface(null, Typeface.BOLD);
        camRecIndicator.setTextColor(Color.WHITE);
        camRecIndicator.setBackground(pillDrawable("#2D3347"));
        camRecIndicator.setPadding(dp(10), dp(6), dp(10), dp(6));
        camRecIndicator.setText("CAMÉRA PRÊTE");
        topBar.addView(camBackBtn, new LinearLayout.LayoutParams(dp(46), dp(42)));
        topBar.addView(camSceneBadge, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        topBar.addView(camRecIndicator, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        camRootCol.addView(topBar);

        camPromptText = new TextView(this);
        camPromptText.setTextSize(15.0f);
        camPromptText.setTypeface(null, Typeface.BOLD);
        camPromptText.setTextColor(Color.parseColor("#FFF4E6"));
        camPromptText.setGravity(Gravity.CENTER);
        camPromptText.setPadding(dp(8), dp(8), dp(8), dp(8));
        camRootCol.addView(camPromptText);

        FrameLayout previewBox = new FrameLayout(this);
        previewBox.setBackground(pillDrawable("#0B0B10", "#33FFFFFF", 18));
        previewBox.setClipToOutline(true);
        camPreviewView = new PreviewView(this);
        camPreviewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        camPreviewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        previewBox.addView(camPreviewView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        // The reference keeps this badge as a local, always-visible view. It is
        // not a microphone capability indicator and must not depend on the pack.
        TextView ratioBadge = new TextView(this);
        ratioBadge.setText("9:16 · Micro ouvert");
        ratioBadge.setTextSize(12.0f);
        ratioBadge.setTypeface(null, Typeface.BOLD);
        ratioBadge.setTextColor(Color.WHITE);
        ratioBadge.setBackground(pillDrawable("#80000000"));
        ratioBadge.setPadding(dp(10), dp(5), dp(10), dp(5));
        FrameLayout.LayoutParams ratioParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        ratioParams.topMargin = dp(12);
        ratioParams.setMarginEnd(dp(12));
        previewBox.addView(ratioBadge, ratioParams);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        previewParams.topMargin = dp(4);
        previewParams.bottomMargin = dp(10);
        camRootCol.addView(previewBox, previewParams);

        camTimerText = new TextView(this);
        camTimerText.setTextSize(21.0f);
        camTimerText.setTypeface(null, Typeface.BOLD);
        camTimerText.setTextColor(Color.WHITE);
        camTimerText.setGravity(Gravity.CENTER);
        camTimerText.setText("00:00 / 00:06");
        camRootCol.addView(camTimerText);
        camProgressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        camProgressBar.setMax(1000);
        camProgressBar.setProgress(0);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(10));
        progressParams.topMargin = dp(6);
        progressParams.bottomMargin = dp(10);
        camRootCol.addView(camProgressBar, progressParams);

        camActionBtn = new Button(this);
        camActionBtn.setTextSize(15.5f);
        camActionBtn.setTypeface(null, Typeface.BOLD);
        camActionBtn.setTextColor(Color.WHITE);
        camActionBtn.setBackground(pillDrawable("#FF5F00"));
        camActionBtn.setAllCaps(false);
        camActionBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        camActionBtn.setOnClickListener(view -> onCameraActionClick());
        camRootCol.addView(camActionBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));
        frameLayout.addView(camRootCol);

        camPermissionPanel = new LinearLayout(this);
        camPermissionPanel.setOrientation(LinearLayout.VERTICAL);
        camPermissionPanel.setGravity(Gravity.CENTER);
        camPermissionPanel.setBackgroundColor(Color.parseColor("#E60A1550"));
        camPermissionPanel.setPadding(dp(28), dp(28), dp(28), dp(28));
        camPermissionPanel.setVisibility(View.GONE);
        camPermissionPanel.setClickable(true);
        camPermissionMsg = new TextView(this);
        camPermissionMsg.setTextSize(16.0f);
        camPermissionMsg.setTextColor(Color.WHITE);
        camPermissionMsg.setGravity(Gravity.CENTER);
        camPermissionAllowBtn = new Button(this);
        camPermissionAllowBtn.setTextSize(15.0f);
        camPermissionAllowBtn.setTypeface(null, Typeface.BOLD);
        camPermissionAllowBtn.setTextColor(Color.WHITE);
        camPermissionAllowBtn.setBackground(pillDrawable("#FF5F00"));
        camPermissionAllowBtn.setAllCaps(false);
        camPermissionBackBtn = new Button(this);
        camPermissionBackBtn.setTextSize(14.0f);
        camPermissionBackBtn.setTypeface(null, Typeface.BOLD);
        camPermissionBackBtn.setTextColor(Color.parseColor("#0A1550"));
        camPermissionBackBtn.setBackground(pillDrawable("#FFFFFF"));
        camPermissionBackBtn.setAllCaps(false);
        camPermissionBackBtn.setOnClickListener(view -> returnToGuideFromCamera());
        camPermissionPanel.addView(camPermissionMsg);
        LinearLayout.LayoutParams allowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        allowParams.topMargin = dp(18);
        camPermissionPanel.addView(camPermissionAllowBtn, allowParams);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        backParams.topMargin = dp(10);
        camPermissionPanel.addView(camPermissionBackBtn, backParams);
        frameLayout.addView(camPermissionPanel);
        return frameLayout;
    }

    private LinearLayout buildReviewOverlay() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#FFF9F6"));
        root.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.setClickable(true);

        revHeaderContainer = new LinearLayout(this);
        revHeaderContainer.setOrientation(LinearLayout.HORIZONTAL);
        revHeaderContainer.setGravity(Gravity.CENTER_VERTICAL);
        revHeaderContainer.setPadding(dp(16), dp(14), dp(16), dp(8));
        Button back = new Button(this);
        back.setText("←");
        back.setTextSize(18.0f);
        back.setTextColor(Color.parseColor("#0A1550"));
        back.setBackground(pillDrawable("#FFFFFF", "#EADCD3"));
        back.setOnClickListener(view -> handleReviewBack());
        revHeaderTitle = new TextView(this);
        revHeaderTitle.setTextSize(16.0f);
        revHeaderTitle.setTypeface(null, Typeface.BOLD);
        revHeaderTitle.setTextColor(Color.parseColor("#0A1550"));
        revHeaderTitle.setGravity(Gravity.CENTER);
        revHeaderBadge = new TextView(this);
        revHeaderBadge.setTextSize(13.0f);
        revHeaderBadge.setTypeface(null, Typeface.BOLD);
        revHeaderBadge.setTextColor(Color.parseColor("#D94C00"));
        revHeaderBadge.setBackground(pillDrawable("#FFE6D2"));
        revHeaderBadge.setPadding(dp(12), dp(6), dp(12), dp(6));
        revHeaderContainer.addView(back, new LinearLayout.LayoutParams(dp(42), dp(42)));
        revHeaderContainer.addView(revHeaderTitle, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        revHeaderContainer.addView(revHeaderBadge, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(revHeaderContainer);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(12));
        scrollView.addView(body);
        revMainTitle = new TextView(this);
        revMainTitle.setTextSize(23.0f);
        revMainTitle.setTypeface(null, Typeface.BOLD);
        revMainTitle.setTextColor(Color.parseColor("#0A1550"));
        revMainTitle.setPadding(0, dp(4), 0, dp(8));
        body.addView(revMainTitle);
        revSummaryText = new TextView(this);
        revSummaryText.setTextSize(14.0f);
        revSummaryText.setTypeface(null, Typeface.BOLD);
        revSummaryText.setTextColor(Color.parseColor("#172153"));
        revSummaryText.setBackground(pillDrawable("#FFF0DC", null, 16));
        revSummaryText.setPadding(dp(14), dp(10), dp(14), dp(10));
        body.addView(revSummaryText);

        FrameLayout playerFrame = new FrameLayout(this);
        playerFrame.setBackground(pillDrawable("#030303", null, 22));
        playerFrame.setClipToOutline(true);
        revTextureView = new TextureView(this);
        playerFrame.addView(revTextureView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        revCenterPlayBtn = new Button(this);
        revCenterPlayBtn.setText("▶");
        revCenterPlayBtn.setTextSize(22.0f);
        revCenterPlayBtn.setTextColor(Color.WHITE);
        revCenterPlayBtn.setBackground(pillDrawable("#66000000", "#FFFFFF"));
        revCenterPlayBtn.setOnClickListener(view -> toggleReviewPlayPause());
        playerFrame.addView(revCenterPlayBtn, new FrameLayout.LayoutParams(dp(60), dp(60), Gravity.CENTER));
        LinearLayout bottomControls = new LinearLayout(this);
        bottomControls.setOrientation(LinearLayout.HORIZONTAL);
        bottomControls.setGravity(Gravity.CENTER_VERTICAL);
        bottomControls.setBackgroundColor(Color.parseColor("#88000000"));
        bottomControls.setPadding(dp(10), dp(6), dp(10), dp(6));
        revSeekBar = new SeekBar(this);
        revSeekBar.setMax(1000);
        revSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) mediaPlayer.seekToFraction(progress / 1000.0f);
            }
        });
        revTimeText = new TextView(this);
        revTimeText.setTextSize(12.0f);
        revTimeText.setTextColor(Color.WHITE);
        revTimeText.setTypeface(null, Typeface.BOLD);
        revTimeText.setText("00:00 / 00:06");
        bottomControls.addView(revSeekBar, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        bottomControls.addView(revTimeText);
        playerFrame.addView(bottomControls, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        int[] playerSize = responsivePlayerDimensions(0.4f, 240, 390);
        LinearLayout.LayoutParams playerParams = new LinearLayout.LayoutParams(playerSize[0], playerSize[1]);
        playerParams.gravity = Gravity.CENTER_HORIZONTAL;
        playerParams.topMargin = dp(12);
        body.addView(playerFrame, playerParams);

        LinearLayout mediaRow = new LinearLayout(this);
        mediaRow.setOrientation(LinearLayout.HORIZONTAL);
        revSoundBtn = new Button(this);
        revSoundBtn.setTextSize(13.0f);
        revSoundBtn.setTypeface(null, Typeface.BOLD);
        revSoundBtn.setTextColor(Color.parseColor("#111E52"));
        revSoundBtn.setBackground(pillDrawable("#FFFFFF", "#F0E6E1", 18));
        revSoundBtn.setAllCaps(false);
        revSoundBtn.setOnClickListener(view -> {
            if (mediaPlayer != null) mediaPlayer.replayWithSound();
        });
        revPauseBtn = new Button(this);
        revPauseBtn.setTextSize(13.0f);
        revPauseBtn.setTypeface(null, Typeface.BOLD);
        revPauseBtn.setTextColor(Color.parseColor("#111E52"));
        revPauseBtn.setBackground(pillDrawable("#FFFFFF", "#F0E6E1", 18));
        revPauseBtn.setAllCaps(false);
        revPauseBtn.setOnClickListener(view -> toggleReviewPlayPause());
        LinearLayout.LayoutParams soundParams = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
        soundParams.setMarginEnd(dp(6));
        mediaRow.addView(revSoundBtn, soundParams);
        LinearLayout.LayoutParams pauseParams = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
        pauseParams.setMarginStart(dp(6));
        mediaRow.addView(revPauseBtn, pauseParams);
        LinearLayout.LayoutParams mediaParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mediaParams.topMargin = dp(12);
        body.addView(mediaRow, mediaParams);
        revValidationNote = new TextView(this);
        revValidationNote.setTextSize(13.0f);
        revValidationNote.setTextColor(Color.parseColor("#3A4571"));
        revValidationNote.setGravity(Gravity.CENTER);
        revValidationNote.setPadding(0, dp(10), 0, dp(4));
        body.addView(revValidationNote);
        root.addView(scrollView);

        revFooterContainer = new LinearLayout(this);
        revFooterContainer.setOrientation(LinearLayout.VERTICAL);
        revFooterContainer.setPadding(dp(16), dp(8), dp(16), dp(16));
        revFooterContainer.setBackgroundColor(Color.parseColor("#FFF8F4"));
        revRedoBtn = new Button(this);
        revRedoBtn.setTextSize(16.5f);
        revRedoBtn.setTypeface(null, Typeface.BOLD);
        revRedoBtn.setTextColor(Color.parseColor("#0A1550"));
        revRedoBtn.setBackground(pillDrawable("#FFFFFF", "#F1E7E1"));
        revRedoBtn.setAllCaps(false);
        revRedoBtn.setOnClickListener(view -> onRetakeCurrentScene());
        revNextBtn = new Button(this);
        revNextBtn.setTextSize(16.0f);
        revNextBtn.setTypeface(null, Typeface.BOLD);
        revNextBtn.setTextColor(Color.WHITE);
        revNextBtn.setBackground(pillDrawable("#14265D"));
        revNextBtn.setAllCaps(false);
        revNextBtn.setOnClickListener(view -> onAcceptCurrentScene());
        revFooterContainer.addView(revRedoBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)));
        LinearLayout.LayoutParams nextParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        nextParams.topMargin = dp(10);
        revFooterContainer.addView(revNextBtn, nextParams);
        root.addView(revFooterContainer);
        return root;
    }

    private void showOverlay(OverlayState target) {
        if (webReview && target == OverlayState.REVIEW) target = OverlayState.NONE;
        overlayState = target;
        cameraOverlay.setVisibility(target == OverlayState.CAMERA ? View.VISIBLE : View.GONE);
        reviewOverlay.setVisibility(target == OverlayState.REVIEW ? View.VISIBLE : View.GONE);
    }

    private void openSceneCamera(int sceneIndex) {
        if (sceneIndex < 0 || sceneIndex > 3) return;
        if (!sessionManager.getProgression().canOpenSceneCamera(sceneIndex)) {
            if (sessionManager.getProgression().getReviewableTake(sceneIndex) != null) {
                openSceneReview(sceneIndex);
            } else {
                returnToSceneGuide(Math.max(0, sceneIndex - 1));
            }
            return;
        }
        // A restored or pending take belongs to the manager's review flow.
        // Only an explicit retake request bypasses that review and opens CameraX.
        if (!retakeRequested && sessionManager.getProgression().getReviewableTake(sceneIndex) != null) {
            openSceneReview(sceneIndex);
            return;
        }
        sessionManager.onGuideVisited(sceneIndex);
        activeSceneIndex = sceneIndex;
        scene = sceneIndex + 1;
        if (mediaPlayer != null) mediaPlayer.release();
        showOverlay(OverlayState.CAMERA);
        try {
            SceneCaptureGuideSpec spec = guideFor(sceneIndex);
            camSceneBadge.setText((fr() ? "Scène " : "Scene ") + (sceneIndex + 1) + " / 4");
            camPromptText.setText(spec.getOnScreenPrompt());
            camTimerText.setText("00:00 / 00:" + pad2(spec.getDurationSec()));
            camProgressBar.setProgress(0);
            camRecIndicator.setText(fr() ? "CAMÉRA PRÊTE" : "CAMERA READY");
            camRecIndicator.setBackground(pillDrawable("#2D3347"));
            camActionBtn.setEnabled(true);
            camActionBtn.setBackground(pillDrawable("#FF5F00"));
            camActionBtn.setText(fr()
                    ? "DÉMARRER L'ENREGISTREMENT (" + spec.getDurationSec() + " s)"
                    : "START RECORDING (" + spec.getDurationSec() + " s)");
            if (cameraRecorder.hasPermissions()) {
                camPermissionPanel.setVisibility(View.GONE);
                bindCameraPreview();
            } else {
                camActionBtn.setEnabled(false);
                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                        PERMISSIONS_CODE);
            }
        } catch (RuntimeException error) {
            showCameraFailurePanel(error.getMessage());
        }
    }

    private void bindCameraPreview() {
        if (!cameraBound) {
            cameraRecorder.bindPreview(camPreviewView, new CameraXSceneRecorder.Callback() {
                @Override public void onCameraReady() {
                    camPermissionPanel.setVisibility(View.GONE);
                    camActionBtn.setEnabled(true);
                }

                @Override public void onCameraError(String code, String message) {
                    handleCameraError(code, message);
                }

                @Override public void onRecordingTick(long elapsedMs, long targetMs) {
                    updateRecordingTick(elapsedMs, targetMs);
                }

                @Override public void onRecordingFinished(CapturedSceneTake take) {
                    handleRecordingFinished(take);
                }

                @Override public void onRecordingAborted() {
                    resetCameraAfterAbort();
                }
            });
            cameraBound = true;
        }
    }

    private void onCameraActionClick() {
        if (recordingNow) {
            cameraRecorder.cancelActiveRecording();
            return;
        }
        if (countdown != null && countdown.isRunning()) return;
        camActionBtn.setEnabled(false);
        camRecIndicator.setText(fr() ? "PRÊT ?" : "READY?");
        camRecIndicator.setBackground(pillDrawable("#2D3347"));
        countdown.start(() -> {
            beginCameraRecording();
            return kotlin.Unit.INSTANCE;
        });
    }

    private void beginCameraRecording() {
        if (recordingNow) return;
        try {
            final SceneCaptureGuideSpec spec = guideFor(activeSceneIndex);
            File capturesDir = sessionManager.currentSessionCaptureDir();
            if (!capturesDir.isDirectory()) throw new Exception("Impossible de créer le dossier de captures");
            recordingNow = true;
            camActionBtn.setEnabled(true);
            camRecIndicator.setText(fr() ? "● ON FILME" : "● FILMING");
            camRecIndicator.setBackground(pillDrawable("#D92D20"));
            camActionBtn.setBackground(pillDrawable("#3A4571"));
            camActionBtn.setText(fr() ? "ANNULER LA PRISE" : "CANCEL TAKE");
            cameraRecorder.startRecording(activeSceneIndex, spec.getSceneId(), spec.getDurationSec(),
                    capturesDir, new CameraXSceneRecorder.Callback() {
                        @Override public void onCameraReady() { }
                        @Override public void onCameraError(String code, String message) {
                            handleCameraError(code, message);
                        }
                        @Override public void onRecordingTick(long elapsedMs, long targetMs) {
                            updateRecordingTick(elapsedMs, targetMs);
                        }
                        @Override public void onRecordingFinished(CapturedSceneTake take) {
                            handleRecordingFinished(take);
                        }
                        @Override public void onRecordingAborted() {
                            resetCameraAfterAbort();
                        }
                    });
        } catch (Exception error) {
            recordingNow = false;
            showCameraFailurePanel(error.getMessage());
        }
    }

    private void updateRecordingTick(long elapsedMs, long targetMs) {
        main.post(() -> {
            if (finishing || overlayState != OverlayState.CAMERA) return;
            int elapsedSec = (int) (elapsedMs / 1000L);
            int targetSec = (int) (targetMs / 1000L);
            camTimerText.setText("00:" + pad2(elapsedSec) + " / 00:" + pad2(targetSec));
            camProgressBar.setProgress((int) Math.max(0L, Math.min(1000L,
                    (elapsedMs * 1000L) / Math.max(1L, targetMs))));
        });
    }

    private void handleCameraError(String code, String message) {
        recordingNow = false;
        String detail = (code == null || code.isEmpty() ? "CAMERA_ERROR" : code)
                + ": " + (message == null || message.isEmpty() ? "Erreur caméra" : message);
        main.post(() -> {
            if (finishing) return;
            Toast.makeText(this, detail, Toast.LENGTH_LONG).show();
            if ("PERMISSIONS_MISSING".equals(code)) showPermissionError(message);
            else showCameraFailurePanel(message);
        });
    }

    private void handleRecordingFinished(CapturedSceneTake take) {
        recordingNow = false;
        if (take == null) {
            handleCameraError("EMPTY_CAPTURE", "Aucune prise valide n'a été produite.");
            return;
        }
        main.post(() -> {
            if (finishing) return;
            if (overlayState != OverlayState.CAMERA) {
                // A take closed after leaving Camera is not kept.
                //noinspection ResultOfMethodCallIgnored
                new File(take.getFilePath()).delete();
                return;
            }
            try {
                sessionManager.onSceneRecordingCompleted(take);
            } catch (Throwable error) {
                //noinspection ResultOfMethodCallIgnored
                new File(take.getFilePath()).delete();
                showCameraFailurePanel(error.getMessage());
                return;
            }
            currentTake = take;
            activeSceneIndex = take.getSceneIndex();
            scene = activeSceneIndex + 1;
            if (cameraRecorder != null) cameraRecorder.unbind();
            cameraBound = false;
            openSceneReview(activeSceneIndex);
        });
    }

    private void resetCameraAfterAbort() {
        recordingNow = false;
        main.post(() -> {
            if (finishing || overlayState != OverlayState.CAMERA) return;
            try {
                SceneCaptureGuideSpec spec = guideFor(activeSceneIndex);
                camRecIndicator.setText(fr() ? "PRISE ANNULÉE" : "TAKE CANCELLED");
                camRecIndicator.setBackground(pillDrawable("#2D3347"));
                camTimerText.setText("00:00 / 00:" + pad2(spec.getDurationSec()));
                camProgressBar.setProgress(0);
                camActionBtn.setEnabled(true);
                camActionBtn.setBackground(pillDrawable("#FF5F00"));
                camActionBtn.setText(fr()
                        ? "DÉMARRER L'ENREGISTREMENT (" + spec.getDurationSec() + " s)"
                        : "START RECORDING (" + spec.getDurationSec() + " s)");
            } catch (RuntimeException error) {
                showCameraFailurePanel(error.getMessage());
            }
        });
    }

    private void handleCameraBackClick() {
        if (countdown != null && countdown.isRunning()) {
            countdown.cancel();
            camActionBtn.setEnabled(true);
            camRecIndicator.setText(fr() ? "CAMÉRA PRÊTE" : "CAMERA READY");
            camRecIndicator.setBackground(pillDrawable("#2D3347"));
            return;
        }
        if (recordingNow) {
            cameraRecorder.cancelActiveRecording();
            return;
        }
        returnToGuideFromCamera();
    }

    private void returnToGuideFromCamera() {
        if (cameraRecorder != null) cameraRecorder.unbind();
        cameraBound = false;
        returnToSceneGuide(activeSceneIndex);
    }

    private void showPermissionError(String message) {
        camPermissionPanel.setVisibility(View.VISIBLE);
        camPermissionMsg.setText(message);
        camPermissionAllowBtn.setText(fr() ? "AUTORISER CAMÉRA & MICRO" : "ALLOW CAMERA & MIC");
        camPermissionBackBtn.setText(fr() ? "RETOUR AU GUIDE" : "BACK TO GUIDE");
        camPermissionAllowBtn.setOnClickListener(view -> {
            if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
                    || shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                        PERMISSIONS_CODE);
                return;
            }
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", getPackageName(), null));
            startActivity(intent);
        });
    }

    private void showCameraFailurePanel(String message) {
        camPermissionPanel.setVisibility(View.VISIBLE);
        camPermissionMsg.setText(message);
        camPermissionAllowBtn.setText(fr() ? "RÉESSAYER LA CAMÉRA" : "RETRY CAMERA");
        camPermissionBackBtn.setText(fr() ? "RETOUR AU GUIDE" : "BACK TO GUIDE");
        camPermissionAllowBtn.setOnClickListener(view -> {
            camPermissionPanel.setVisibility(View.GONE);
            if (cameraRecorder.hasPermissions()) bindCameraPreview();
            else requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                    PERMISSIONS_CODE);
        });
    }

    private CapturedSceneTake reviewableTake(int sceneIndex) {
        // The progression state machine is the sole owner of reviewable takes.
        return sessionManager.getProgression().getReviewableTake(sceneIndex);
    }

    private void openSceneReview(int sceneIndex) {
        if (webReview) {
            // Ne jamais afficher le player/review natif dans le parcours V17.
            // Le WebView recevra cette prise et appellera vitrineReview.setCapture.
            CapturedSceneTake webTake = reviewableTake(sceneIndex);
            if (webTake != null) finishWithTake(webTake, false, "");
            else returnToSceneGuide(sceneIndex);
            return;
        }
        CapturedSceneTake take = reviewableTake(sceneIndex);
        if (take == null) {
            returnToSceneGuide(sceneIndex);
            return;
        }
        currentTake = take;
        activeSceneIndex = sceneIndex;
        scene = sceneIndex + 1;
        if (cameraRecorder != null) cameraRecorder.unbind();
        cameraBound = false;
        showOverlay(OverlayState.REVIEW);
        final SceneCaptureGuideSpec spec = guideFor(sceneIndex);
        final boolean isLast = sceneIndex == 3;
        revHeaderTitle.setText((fr() ? "Scène " : "Scene ") + (sceneIndex + 1) + " / 4");
        revHeaderBadge.setText(fr() ? "Vérification" : "Review");
        revMainTitle.setText(fr() ? "Regarde ta vidéo" : "Watch your video");
        double duration = take.getDurationUs() / 1_000_000.0;
        String formattedDuration = String.format("%.1f", duration);
        revSummaryText.setText(fr()
                ? "Scène " + (sceneIndex + 1) + " : " + spec.getTitle() + " · Ta prise : "
                    + formattedDuration + " s · 9:16"
                : "Scene " + (sceneIndex + 1) + ": " + spec.getTitle() + " · Your take: "
                    + formattedDuration + " s · 9:16");
        revSoundBtn.setText(fr() ? "🔊 Revoir avec le son" : "🔊 Watch with sound");
        revPauseBtn.setText("⏸ Pause");
        revValidationNote.setText(fr()
                ? "En continuant, tu valides cette prise."
                : "By continuing, you approve this take.");
        revRedoBtn.setText(fr() ? "↻ REFAIRE" : "↻ RETAKE");
        if (isLast && TemplateCatalogue.INSTANCE.isBeautyCaptureOnly(templateId)) {
            revNextBtn.setText(fr() ? "TERMINER LES 4 SCÈNES →" : "FINISH THE 4 SCENES →");
        } else if (isLast) {
            revNextBtn.setText(fr() ? "PASSER AU MONTAGE →" : "GO TO EDITING →");
        } else {
            revNextBtn.setText(fr() ? "SCÈNE SUIVANTE →" : "NEXT SCENE →");
        }
        mediaPlayer.playFile(new File(take.getFilePath()), revTextureView, true, true,
                new VitrineMediaPlayer.Listener() {
                    @Override public void onProgress(long positionMs, long durationMs, boolean playing) {
                        int positionSec = (int) (positionMs / 1000L);
                        int totalSec = Math.max((int) (durationMs / 1000L), spec.getDurationSec());
                        revTimeText.setText("00:" + pad2(positionSec) + " / 00:" + pad2(totalSec));
                        if (durationMs > 0L) {
                            revSeekBar.setProgress((int) Math.max(0L, Math.min(1000L,
                                    (positionMs * 1000L) / durationMs)));
                        }
                        revCenterPlayBtn.setText(playing ? "⏸" : "▶");
                        revPauseBtn.setText(playing ? "⏸ Pause" : fr() ? "▶ Lecture" : "▶ Play");
                    }

                    @Override public void onPlaybackError(String message) {
                        revValidationNote.setText(message);
                    }
                });
    }

    private void toggleReviewPlayPause() {
        if (mediaPlayer != null) mediaPlayer.togglePlayPause();
    }

    private void handleReviewBack() {
        if (mediaPlayer != null) mediaPlayer.release();
        // Keep an unvalidated take reviewable in the WebView instead of
        // turning a simple Back action into a capture error. If the manager has
        // no take (for example after a retake), return to its guide instead.
        CapturedSceneTake take = reviewableTake(activeSceneIndex);
        if (take == null) {
            returnToSceneGuide(activeSceneIndex);
            return;
        }
        finishWithTake(take, false, "");
    }

    private void onRetakeCurrentScene() {
        if (mediaPlayer != null) mediaPlayer.release();
        try {
            sessionManager.retakeScene(activeSceneIndex);
            currentTake = null;
            retakeRequested = true;
            returnToSceneGuide(activeSceneIndex);
        } catch (Throwable error) {
            revValidationNote.setText(error.getMessage() == null ? "Reprise impossible" : error.getMessage());
        }
    }

    private void prepareScene() {
        if (finishing) return;
        currentTake = null;
        recordingNow = false;
        openSceneCamera(activeSceneIndex);
    }

    private void onAcceptCurrentScene() {
        if (webReview) {
            // La validation native est demandée par la page V17, jamais par cette
            // ancienne interface de revue.
            finishWithTake(reviewableTake(activeSceneIndex), false, "");
            return;
        }
        if (mediaPlayer != null) mediaPlayer.release();
        currentTake = reviewableTake(activeSceneIndex);
        if (currentTake == null) {
            returnToSceneGuide(activeSceneIndex);
            return;
        }
        try {
            CapturedSceneTake accepted = currentTake.getValidatedByMerchant()
                    ? currentTake : sessionManager.acceptScene(activeSceneIndex);
            String advance = activeSceneIndex < 3 ? "next-scene" : "editing";
            finishWithTake(accepted, true, advance);
        } catch (Throwable error) {
            // Validation failures stay in review; no take is silently accepted.
            revValidationNote.setText(error.getMessage() == null
                    ? "Cette prise ne peut pas être validée" : error.getMessage());
        }
    }

    private void returnToSceneGuide(int sceneIndex) {
        if (countdown != null && countdown.isRunning()) countdown.cancel();
        if (mediaPlayer != null) mediaPlayer.release();
        if (cameraRecorder != null) cameraRecorder.unbind();
        cameraBound = false;
        showOverlay(OverlayState.NONE);
        finishWithGuide(sceneIndex + 1);
    }

    private String pad2(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }

    private void init() {
        if (finishing) return;
        try {
            if (cameraRecorder == null) cameraRecorder = new CameraXSceneRecorder(this, this);
            if (mediaPlayer == null && !webReview) mediaPlayer = new VitrineMediaPlayer(this);
            if (countdown == null) countdown = new RecordingCountdown(cameraOverlay, this::fr);
            openSceneCamera(activeSceneIndex);
        } catch (Throwable error) {
            handleCameraError("CAMERA_INIT_FAILED", error.getMessage());
        }
    }

    @Override public void onCameraReady() {
        if (!finishing && camPermissionPanel != null) camPermissionPanel.setVisibility(View.GONE);
    }

    @Override public void onCameraError(String code, String message) {
        handleCameraError(code, message);
    }

    @Override public void onRecordingTick(long elapsedMs, long targetMs) {
        updateRecordingTick(elapsedMs, targetMs);
    }

    @Override public void onRecordingAborted() {
        resetCameraAfterAbort();
    }

    @Override public void onRecordingFinished(CapturedSceneTake take) {
        handleRecordingFinished(take);
    }

    private void finishWithTake(CapturedSceneTake take, boolean accepted, String advance) {
        if (finishing) return;
        // The manager, not the result extra, decides whether this take is valid.
        // Web review never asserts acceptance: DeliveryMainActivity validates it
        // later through validateScene before allowing a scene transition.
        accepted = !webReview && take != null && take.getValidatedByMerchant();
        if (take == null) {
            finishWithError("Aucune prise à retourner");
            return;
        }
        try {
            Intent result = new Intent()
                    .putExtra(EXTRA_REQUEST_ID, getIntent().getStringExtra(EXTRA_REQUEST_ID))
                    .putExtra(EXTRA_CREATION_ID, sessionManager.getCreationId())
                    .putExtra(EXTRA_SCENE, take.getSceneIndex() + 1)
                    .putExtra(EXTRA_SCENE_ID, take.getSceneId())
                    .putExtra(EXTRA_FILE_PATH, take.getFilePath())
                    .putExtra(EXTRA_DURATION_US, take.getDurationUs())
                    .putExtra(EXTRA_WIDTH, take.getWidth())
                    .putExtra(EXTRA_HEIGHT, take.getHeight())
                    .putExtra(EXTRA_ROTATION, take.getRotation())
                    .putExtra(EXTRA_AUDIO, take.getAudioPresent())
                    .putExtra(EXTRA_SHA256, take.getSha256())
                    .putExtra(EXTRA_RECORDED_AT, take.getRecordedAtEpochMs())
                    .putExtra(EXTRA_ACCEPTED, accepted)
                    .putExtra(EXTRA_WEB_REVIEW, webReview)
                    .putExtra(EXTRA_ADVANCE, advance == null ? "" : advance);
            finishing = true;
            setResult(RESULT_OK, result);
            finish();
        } catch (Throwable error) {
            finishWithError("CAPTURE_RESULT_FAILED: " + error.getMessage());
        }
    }

    private void finishWithGuide(int guideScene) {
        if (finishing) return;
        finishing = true;
        Intent result = new Intent()
                .putExtra(EXTRA_REQUEST_ID, getIntent().getStringExtra(EXTRA_REQUEST_ID))
                .putExtra(EXTRA_GUIDE_SCENE, guideScene)
                .putExtra(EXTRA_RETAKE, retakeRequested);
        setResult(RESULT_CANCELED, result);
        finish();
    }

    private void finishWithError(String message) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            main.post(() -> finishWithError(message));
            return;
        }
        if (finishing) return;
        finishing = true;
        Intent result = new Intent()
                .putExtra(EXTRA_REQUEST_ID, getIntent().getStringExtra(EXTRA_REQUEST_ID))
                .putExtra(EXTRA_ERROR, message == null ? "Capture annulée" : message);
        setResult(RESULT_CANCELED, result);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Keep the legacy entry point for older Android versions; the dispatcher
        // callback installed in buildUi() is the primary route on current Android.
        handleBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (finishing || cameraRecorder == null) return;
        if (overlayState == OverlayState.CAMERA && cameraRecorder.hasPermissions() && !recordingNow) {
            camPermissionPanel.setVisibility(View.GONE);
            // CameraX is lifecycle-bound. Rebind after a permission/settings or
            // host interruption, but never while a real recording is active.
            cameraBound = false;
            bindCameraPreview();
        }
    }

    @Override
    protected void onPause() {
        if (recordingNow && cameraRecorder != null) {
            // Le retour de l'application annule la prise courante, comme dans
            // MainActivity ; aucune capture simulée ne prend sa place.
            cameraRecorder.cancelActiveRecording();
        }
        cameraBound = false;
        if (mediaPlayer != null) mediaPlayer.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        finishing = true;
        try { if (countdown != null) countdown.cancel(); }
        catch (Throwable error) { }
        try { if (cameraRecorder != null) cameraRecorder.unbind(); }
        catch (Throwable error) { }
        try { if (mediaPlayer != null) mediaPlayer.release(); }
        catch (Throwable error) { }
        super.onDestroy();
    }
}
