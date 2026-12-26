package com.vitrinevideo.delivery;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.api.RenderProgress;
import com.vitrinevideo.engine.api.RenderListener;
import com.vitrinevideo.engine.api.VitrineRenderEngine;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/** WebView host and native bridge for the frozen delivery engine. */
public final class DeliveryMainActivity extends AppCompatActivity {
    private static final int REQUEST_CAPTURE = 101;
    private static final int REQUEST_SHARE = 102;
    private static final int REQUEST_LEGACY_STORAGE = 103;
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9_-]{8,80}");

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private WebView webView;
    private float insetTopCss;
    private float insetRightCss;
    private float insetBottomCss;
    private float insetLeftCss;
    private float insetKeyboardCss;
    private CaptureStore store;
    private CreditLedger creditLedger;
    private VitrineRenderEngine engine;
    private volatile boolean destroyed;

    private String pendingCaptureRequestId = "";
    private int pendingCaptureScene;
    private String pendingCaptureCreationId = "";
    private boolean captureLaunched;

    private volatile String currentRenderRequestId = "";
    private volatile String currentRenderFilePath = "";
    private volatile String currentRenderVideoId = "";
    private String pendingOutputVideoId = "";
    private String pendingOutputAction = "";
    private String pendingOutputRequestId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureEdgeToEdge();
        store = new CaptureStore(this);
        creditLedger = new CreditLedger(this);
        engine = new VitrineRenderEngine(this, new EngineConfig());
        buildWebView();
        setupBackNavigation();
        if (Build.VERSION.SDK_INT < 29
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_LEGACY_STORAGE);
        }
    }

    private void buildWebView() {
        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);
        setContentView(webView);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(false);
        settings.setSupportZoom(false);
        webView.addJavascriptInterface(new NativeBridge(), "__vitrineNative");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return overrideNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return overrideNavigation(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // A new document does not inherit JavaScript variables. Reapply
                // the real WindowInsets after every in-app navigation.
                pushSystemInsetsToWeb();
            }
        });
        setupWindowInsets();
        // The root document is the model-preview page, not the application entry.
        // Start at the language step so a cold start follows the validated journey.
        webView.loadUrl("file:///android_asset/etapes/index.html?ecran=langue&lang=fr");
    }

    private void configureEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
        }
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(webView, (view, insets) -> {
            androidx.core.graphics.Insets system = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            androidx.core.graphics.Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            float density = getResources().getDisplayMetrics().density;
            if (density <= 0) density = 1;
            insetTopCss = system.top / density;
            insetRightCss = system.right / density;
            insetBottomCss = system.bottom / density;
            insetLeftCss = system.left / density;
            insetKeyboardCss = Math.max(0, keyboard.bottom - system.bottom) / density;
            pushSystemInsetsToWeb();
            return insets;
        });
        ViewCompat.requestApplyInsets(webView);
    }

    private void pushSystemInsetsToWeb() {
        if (webView == null) return;
        String script = "window.VitrineNativeCallback&&typeof window.VitrineNativeCallback.applySystemInsets==='function'"
                + "&&window.VitrineNativeCallback.applySystemInsets("
                + insetTopCss + "," + insetRightCss + "," + insetBottomCss + ","
                + insetLeftCss + "," + insetKeyboardCss + ");";
        webView.evaluateJavascript(script, null);
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleAndroidBack();
            }
        });
    }

    private void handleAndroidBack() {
        if (webView == null || destroyed) {
            finish();
            return;
        }
        // Use the same route decision as the visible Back buttons. In particular,
        // result/review/loading screens never fall through to Activity.finish().
        String script = "(function(){if(window.VitrineNativeCallback&&typeof window.VitrineNativeCallback.handleAndroidBack==='function')"
                + "{return window.VitrineNativeCallback.handleAndroidBack();}return 'EXIT_APP';})()";
        webView.evaluateJavascript(script, value -> {
            if (destroyed || isFinishing()) return;
            String result = value == null ? "" : value;
            if (result.contains("EXIT_APP")) finish();
        });
    }

    private boolean overrideNavigation(Uri uri) {
        String path = uri.getPath();
        if ("file".equals(uri.getScheme()) && path != null && path.startsWith("/android_asset/")) return false;
        if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (Exception ignored) { }
        }
        // Never load a remote document into the WebView holding the native bridge.
        return true;
    }

    /** Called on the JavaBridge thread; all UI and engine handoff stays on main/io. */
    public final class NativeBridge {
        @JavascriptInterface
        public void request(String json) {
            if (json == null || destroyed) return;
            try {
                JSONObject request = new JSONObject(json);
                main.post(() -> handleRequest(request));
            } catch (Exception error) {
                main.post(() -> sendError(new JSONObject(), "bridge", error.getMessage()));
            }
        }

        @JavascriptInterface
        public boolean hasPermissions() {
            return ContextCompat.checkSelfPermission(DeliveryMainActivity.this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(DeliveryMainActivity.this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void handleRequest(JSONObject request) {
        String operation = request.optString("operation", "");
        try {
            switch (operation) {
                case "choix":
                    handleChoice(request);
                    break;
                case "reponses":
                    handleResponses(request);
                    break;
                case "filmer":
                case "refaire":
                    openCapture(request, operation.equals("refaire"));
                    break;
                case "lancer-montage":
                    startRender(request);
                    break;
                case "relire":
                    openReview(request);
                    break;
                case "lecture":
                    openPlayback(request);
                    break;
                case "enregistrer":
                    beginOutput(request, false);
                    break;
                case "partager":
                    beginOutput(request, true);
                    break;
                case "reset":
                    resetCreation();
                    break;
                case "annuler-rendu":
                    engine.cancel();
                    break;
                default:
                    // Navigation-only intents remain valid in the WebView.
                    break;
            }
        } catch (Throwable error) {
            String kind = operation.equals("filmer") || operation.equals("refaire") ? "capture" : "render";
            Log.e("VitrineDelivery", operation + " failed", error);
            sendError(request, kind, error.getMessage());
        }
    }

    private void handleChoice(JSONObject request) throws Exception {
        String templateId = request.optString("templateId", "");
        if (templateId.isEmpty()) return;
        if (!templateId.equals(store.templateId())) {
            for (CaptureRecord record : store.all()) {
                if (record.file().isFile()) //noinspection ResultOfMethodCallIgnored
                    record.file().delete();
            }
            store.clearCaptures();
            store.setResponses(new java.util.HashMap<>());
            store.creationId("");
            creditLedger.cancel(pendingOutputVideoId);
            pendingOutputVideoId = "";
            pendingOutputAction = "";
            pendingOutputRequestId = "";
            currentRenderRequestId = "";
            currentRenderFilePath = "";
            currentRenderVideoId = "";
            deleteRenderOutputs();
        }
        store.templateId(templateId);
        ensureCreation(request);
    }

    private void handleResponses(JSONObject request) throws Exception {
        PackContract.Contract contract = PackContract.load(this, request);
        Map<String, String> responses = contract.responses(request);
        store.templateId(contract.templateId);
        store.setResponses(responses);
        ensureCreation(request);
    }

    private String ensureCreation(JSONObject request) {
        String value = request.optString("creationId", "");
        if (!SAFE_ID.matcher(value).matches()) value = store.creationId();
        if (!SAFE_ID.matcher(value).matches()) value = UUID.randomUUID().toString();
        store.creationId(value);
        return value;
    }

    private void openCapture(JSONObject request, boolean retake) throws Exception {
        if (captureLaunched) throw new Exception("Une capture est déjà en cours");
        int scene = request.optInt("scene", 0);
        if (scene < 1 || scene > 4) throw new Exception("Scène invalide");
        PackContract.Contract contract = PackContract.load(this, request);
        String creationId = ensureCreation(request);
        String requestId = request.optString("requestId", "");
        if (requestId.isEmpty()) throw new Exception("requestId requis");
        if (retake) {
            CaptureRecord previous = store.get(scene);
            if (previous != null) {
                store.remove(scene);
                // The retake contract invalidates the previous take.  Keep the
                // other three scenes untouched.
                if (previous.file().isFile()) //noinspection ResultOfMethodCallIgnored
                    previous.file().delete();
            }
        }
        pendingCaptureRequestId = requestId;
        pendingCaptureScene = scene;
        pendingCaptureCreationId = creationId;
        captureLaunched = true;
        Intent intent = new Intent(this, CaptureActivity.class)
                .putExtra(CaptureActivity.EXTRA_REQUEST_ID, requestId)
                .putExtra(CaptureActivity.EXTRA_SCENE, scene)
                .putExtra(CaptureActivity.EXTRA_DURATION_SEC, contract.durationSec(scene))
                .putExtra(CaptureActivity.EXTRA_CREATION_ID, creationId);
        try {
            startActivityForResult(intent, REQUEST_CAPTURE);
        } catch (Throwable error) {
            // A failed launch must not leave the one-shot guard set forever.
            captureLaunched = false;
            pendingCaptureRequestId = "";
            pendingCaptureScene = 0;
            pendingCaptureCreationId = "";
            Log.e("VitrineCapture", "Unable to launch CaptureActivity", error);
            sendCaptureError(requestId, error.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CAPTURE) {
            String expectedRequestId = pendingCaptureRequestId;
            String resultRequestId = data == null ? null : data.getStringExtra(CaptureActivity.EXTRA_REQUEST_ID);
            // A late result from an older capture must not clear a newer launch.
            if (expectedRequestId.isEmpty()
                    || (resultRequestId != null && !resultRequestId.isEmpty()
                    && !expectedRequestId.equals(resultRequestId))) {
                Log.w("VitrineCapture", "Ignoring a late capture result");
                return;
            }
            String requestId = expectedRequestId;
            captureLaunched = false;
            if (resultCode != RESULT_OK || data == null) {
                String message = data == null ? "Capture annulée" : data.getStringExtra(CaptureActivity.EXTRA_ERROR);
                sendCaptureError(requestId, message);
                clearPendingCapture();
                return;
            }
            try {
                CaptureRecord record = recordFromResult(data);
                record.requestId = requestId;
                record.creationId = pendingCaptureCreationId;
                record.videoId = videoId(record.creationId, record.scene, record.sha256);
                record.validated = false;
                store.put(record);
                JSONObject payload = new JSONObject()
                        .put("operation", "video-scene")
                        .put("requestId", requestId)
                        .put("creationId", record.creationId)
                        .put("scene", record.scene)
                        .put("videoId", record.videoId)
                        .put("videoUri", fileUri(record.file()))
                        .put("posterUri", JSONObject.NULL)
                        .put("validated", false);
                sendToWeb(payload);
            } catch (Throwable error) {
                Log.e("VitrineCapture", "Invalid capture result", error);
                sendCaptureError(requestId, error.getMessage());
            } finally {
                clearPendingCapture();
            }
            return;
        }
        if (requestCode == REQUEST_SHARE) {
            finishOutput(resultCode == RESULT_OK, resultCode == RESULT_OK ? null : "Partage annulé");
        }
    }

    private CaptureRecord recordFromResult(Intent data) throws Exception {
        CaptureRecord record = new CaptureRecord();
        record.scene = data.getIntExtra(CaptureActivity.EXTRA_SCENE, 0);
        record.sceneId = data.getStringExtra(CaptureActivity.EXTRA_SCENE_ID);
        record.filePath = data.getStringExtra(CaptureActivity.EXTRA_FILE_PATH);
        record.durationUs = data.getLongExtra(CaptureActivity.EXTRA_DURATION_US, 0);
        record.width = data.getIntExtra(CaptureActivity.EXTRA_WIDTH, 0);
        record.height = data.getIntExtra(CaptureActivity.EXTRA_HEIGHT, 0);
        record.rotation = data.getIntExtra(CaptureActivity.EXTRA_ROTATION, 0);
        record.audioPresent = data.getBooleanExtra(CaptureActivity.EXTRA_AUDIO, false);
        record.sha256 = data.getStringExtra(CaptureActivity.EXTRA_SHA256);
        record.recordedAtEpochMs = data.getLongExtra(CaptureActivity.EXTRA_RECORDED_AT, 0);
        if (record.scene < 1 || record.scene > 4 || record.scene != pendingCaptureScene
                || record.sceneId == null || record.filePath == null || record.sha256 == null
                || !record.sha256.matches("[0-9a-fA-F]{64}") || record.durationUs <= 0) {
            throw new Exception("Métadonnées de prise invalides");
        }
        File file = new File(record.filePath).getCanonicalFile();
        File captures = new File(getFilesDir(), "captures").getCanonicalFile();
        String captureRoot = captures.getPath() + File.separator;
        if (!file.getPath().startsWith(captureRoot) || !file.isFile()) {
            throw new Exception("Fichier de prise hors du stockage privé");
        }
        record.filePath = file.getAbsolutePath();
        if (!PackContract.sha256(file).equalsIgnoreCase(record.sha256)) {
            throw new Exception("SHA-256 de la prise incorrect");
        }
        return record;
    }

    private void clearPendingCapture() {
        captureLaunched = false;
        pendingCaptureRequestId = "";
        pendingCaptureScene = 0;
        pendingCaptureCreationId = "";
    }

    private void sendCaptureError(String requestId, String message) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", "capture")
                    .put("requestId", requestId == null ? JSONObject.NULL : requestId)
                    .put("message", message == null || message.isEmpty() ? "La capture n’a pas abouti" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private void startRender(JSONObject request) throws Exception {
        String requestId = request.optString("requestId", "");
        if (requestId.isEmpty()) throw new Exception("requestId requis");
        currentRenderRequestId = requestId;
        PackContract.Contract contract = PackContract.load(this, request);
        List<CaptureRecord> records = store.all();
        if (records.size() != 4) throw new Exception("Les quatre prises validées sont requises");
        Set<Integer> validated = new HashSet<>();
        JSONArray scenes = request.optJSONArray("validatedScenes");
        if (scenes != null) for (int i = 0; i < scenes.length(); i++) validated.add(scenes.getInt(i));
        if (validated.size() != 4) throw new Exception("Valider les quatre scènes avant le montage");
        Map<String, String> responses = store.responses();
        if (responses.isEmpty()) responses = contract.responses(request);
        store.setResponses(responses);
        final Map<String, String> renderResponses = responses;
        String creationId = ensureCreation(request);
        File pack = contract.copyPackage(this,
                new File(new File(getFilesDir(), "packages"), new File(contract.asset).getName()),
                request.optString("packSha256", ""));
        List<SceneCaptureDescriptor> descriptors = new ArrayList<>();
        for (CaptureRecord record : records) {
            if (!validated.contains(record.scene)) throw new Exception("Scène non validée : " + record.scene);
            record.validated = true;
            store.put(record);
            descriptors.add(record.toDescriptor(creationId, contract.templateId, contract.version));
        }
        File outputDirectory = new File(getFilesDir(), "delivery-render");
        if (!outputDirectory.exists()) outputDirectory.mkdirs();
        File rotation = new File(getFilesDir(), "vitrine_music_rotation.db");
        List<Integer> visited = new ArrayList<>();
        for (int i = 0; i < 4; i++) visited.add(i);
        AtomicBoolean finished = new AtomicBoolean(false);
        RenderListener listener = new RenderListener() {
            @Override public void onProgress(RenderProgress progress) {
                if (finished.get() || !requestId.equals(currentRenderRequestId)) return;
                try {
                    sendToWeb(new JSONObject()
                            .put("operation", "progression")
                            .put("requestId", requestId)
                            .put("progress", progress.getPercent())
                            .put("stage", String.valueOf(progress.getStage()))
                            .put("message", progress.getMessage()));
                } catch (Exception ignored) { }
            }

            @Override public void onCompleted(RenderOutcome.Success success) {
                if (!finished.compareAndSet(false, true)) return;
                handleRenderSuccess(requestId, success);
            }

            @Override public void onFailed(RenderOutcome.Failure failure) {
                if (!finished.compareAndSet(false, true)) return;
                handleRenderFailure(requestId, failure);
            }
        };
        sendToWeb(new JSONObject()
                .put("operation", "progression")
                .put("requestId", requestId)
                .put("progress", 0));
        io.execute(() -> {
            try {
                RenderOutcome outcome = engine.renderZipPackage(
                        pack, new File(getFilesDir(), "packages"), creationId, renderResponses,
                        descriptors, outputDirectory, rotation, visited, listener);
                if (outcome instanceof RenderOutcome.Success) {
                    if (finished.compareAndSet(false, true)) handleRenderSuccess(requestId, (RenderOutcome.Success) outcome);
                } else if (outcome instanceof RenderOutcome.Failure) {
                    if (finished.compareAndSet(false, true)) handleRenderFailure(requestId, (RenderOutcome.Failure) outcome);
                }
            } catch (Throwable error) {
                if (finished.compareAndSet(false, true)) {
                    handleRenderError(requestId, error.getClass().getSimpleName(), error.getMessage());
                }
            }
        });
    }

    private void handleRenderSuccess(String requestId, RenderOutcome.Success success) {
        if (!requestId.equals(currentRenderRequestId) || destroyed) return;
        try {
            String path = success.getResult().getOutputPath();
            File file = new File(path).getCanonicalFile();
            if (!file.isFile() || file.length() == 0) throw new Exception("MP4 final absent");
            String actualSha = PackContract.sha256(file);
            if (!actualSha.equalsIgnoreCase(success.getResult().getSha256())) {
                throw new Exception("SHA-256 du MP4 final incorrect");
            }
            currentRenderFilePath = file.getAbsolutePath();
            String creationId = store.creationId();
            currentRenderVideoId = finalVideoId(creationId, actualSha);
            double duration = success.getReport() == null ? 0 : success.getReport().getDurationSec();
            String aspect = success.getReport() == null ? "9:16"
                    : success.getReport().getWidth() + ":" + success.getReport().getHeight();
            sendToWeb(new JSONObject()
                    .put("operation", "video-finale")
                    .put("requestId", requestId)
                    .put("creationId", creationId)
                    .put("videoId", currentRenderVideoId)
                    .put("videoUri", fileUri(file))
                    .put("posterUri", JSONObject.NULL)
                    .put("duration", duration)
                    .put("aspectRatio", aspect)
                    .put("progress", 100)
                    .put("credits", creditLedger.credits()));
        } catch (Exception error) {
            handleRenderError(requestId, "OUTPUT_VERIFY", error.getMessage());
        }
    }

    private void handleRenderFailure(String requestId, RenderOutcome.Failure failure) {
        if (failure == null || failure.getError() == null) {
            handleRenderError(requestId, "RENDER_FAILED", "Échec du rendu");
            return;
        }
        handleRenderError(requestId, failure.getError().getCode(), failure.getError().getMessage());
    }

    private void handleRenderError(String requestId, String code, String message) {
        if (destroyed) return;
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", "render")
                    .put("requestId", requestId)
                    .put("code", code == null ? "RENDER_FAILED" : code)
                    .put("message", message == null || message.isEmpty() ? "Le rendu a échoué" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private void openReview(JSONObject request) throws Exception {
        String videoId = request.optString("videoId", "");
        CaptureRecord record = null;
        for (CaptureRecord candidate : store.all()) if (candidate.videoId.equals(videoId)) record = candidate;
        if (record == null && request.optInt("scene", 0) >= 1) record = store.get(request.optInt("scene", 0));
        if (record == null) throw new Exception("Aucune prise à relire");
        openNativePlayer(record.file());
    }

    private void openPlayback(JSONObject request) throws Exception {
        String videoId = request.optString("videoId", currentRenderVideoId);
        for (CaptureRecord candidate : store.all()) {
            if (candidate.videoId.equals(videoId)) {
                openNativePlayer(candidate.file());
                return;
            }
        }
        openNativePlayer(resolveFinalFile(videoId));
    }

    private void openNativePlayer(File file) throws Exception {
        if (file == null || !file.isFile()) throw new Exception("Vidéo introuvable");
        try {
            startActivity(new Intent(this, PlaybackActivity.class)
                    .putExtra(PlaybackActivity.EXTRA_FILE_PATH, file.getAbsolutePath()));
        } catch (Throwable error) {
            Log.e("VitrinePlayback", "Unable to open native playback", error);
            throw new Exception(error.getMessage() == null ? "Lecture impossible" : error.getMessage(), error);
        }
    }

    private File latestRender() {
        File[] files = new File(getFilesDir(), "delivery-render").listFiles((dir, name) -> name.endsWith(".mp4"));
        if (files == null || files.length == 0) return null;
        File latest = files[0];
        for (File file : files) if (file.lastModified() > latest.lastModified()) latest = file;
        return latest;
    }

    /** Resolve only the final MP4 whose deterministic id matches the request. */
    private File resolveFinalFile(String requestedVideoId) throws Exception {
        if (requestedVideoId == null || requestedVideoId.isEmpty()) {
            throw new Exception("Identifiant de vidéo finale requis");
        }
        File file = null;
        if (requestedVideoId.equals(currentRenderVideoId) && !currentRenderFilePath.isEmpty()) {
            file = new File(currentRenderFilePath).getCanonicalFile();
        }
        if (file == null || !file.isFile()) file = latestRender();
        if (file == null || !file.isFile()) throw new Exception("Vidéo finale introuvable");
        File renderRoot = new File(getFilesDir(), "delivery-render").getCanonicalFile();
        String root = renderRoot.getPath() + File.separator;
        if (!file.getCanonicalPath().startsWith(root)) throw new Exception("Vidéo finale hors du stockage privé");
        String actualId = finalVideoId(store.creationId(), PackContract.sha256(file));
        if (!requestedVideoId.equals(actualId)) throw new Exception("Identifiant de vidéo finale incorrect");
        currentRenderFilePath = file.getAbsolutePath();
        currentRenderVideoId = actualId;
        return file;
    }

    private void beginOutput(JSONObject request, boolean share) throws Exception {
        String requestedVideoId = request.optString("videoId", "");
        if (requestedVideoId.isEmpty()) requestedVideoId = currentRenderVideoId;
        File file = resolveFinalFile(requestedVideoId);
        String videoId = currentRenderVideoId;
        CreditLedger.Status status = creditLedger.begin(videoId);
        if (status != CreditLedger.Status.RESERVED && status != CreditLedger.Status.FREE) {
            sendOutputResult(request.optString("requestId", ""), videoId, share ? "partager" : "enregistrer",
                    status == CreditLedger.Status.NO_CREDIT ? "no_credit" : "error", null);
            return;
        }
        // FREE still performs the requested export; complete() only avoids the
        // debit because this videoId was already unlocked.
        pendingOutputVideoId = videoId;
        pendingOutputAction = share ? "partager" : "enregistrer";
        pendingOutputRequestId = request.optString("requestId", "");
        if (share) shareFile(file); else saveFile(file);
    }

    private void shareFile(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("video/mp4")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send, "Partager la vidéo");
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(chooser, REQUEST_SHARE);
        } catch (Exception error) {
            finishOutput(false, error.getMessage());
        }
    }

    private void saveFile(File file) {
        io.execute(() -> {
            try {
                if (Build.VERSION.SDK_INT >= 29) saveModern(file);
                else saveLegacy(file);
                main.post(() -> finishOutput(true, null));
            } catch (Exception error) {
                main.post(() -> finishOutput(false, error.getMessage()));
            }
        });
    }

    private void saveModern(File file) throws Exception {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "Vitrine-" + currentRenderVideoId + ".mp4");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Vitrine");
        Uri collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        Uri destination = getContentResolver().insert(collection, values);
        if (destination == null) throw new Exception("Stockage MediaStore indisponible");
        boolean complete = false;
        try (InputStream input = new FileInputStream(file); OutputStream output = getContentResolver().openOutputStream(destination)) {
            if (output == null) throw new Exception("Impossible d’ouvrir la destination");
            copy(input, output);
            complete = true;
        } finally {
            if (!complete) getContentResolver().delete(destination, null, null);
        }
    }

    private void saveLegacy(File file) throws Exception {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) throw new Exception("Permission de stockage requise");
        File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Vitrine");
        if (!directory.exists() && !directory.mkdirs()) throw new Exception("Dossier Movies/Vitrine indisponible");
        File destination = new File(directory, "Vitrine-" + currentRenderVideoId + ".mp4");
        try (InputStream input = new FileInputStream(file); OutputStream output = new FileOutputStream(destination)) {
            copy(input, output);
        }
    }

    private static void copy(InputStream input, OutputStream output) throws Exception {
        byte[] buffer = new byte[32 * 1024];
        int count;
        while ((count = input.read(buffer)) >= 0) if (count > 0) output.write(buffer, 0, count);
    }

    private void finishOutput(boolean success, String error) {
        String videoId = pendingOutputVideoId;
        String action = pendingOutputAction;
        String requestId = pendingOutputRequestId;
        pendingOutputVideoId = "";
        pendingOutputAction = "";
        pendingOutputRequestId = "";
        if (videoId.isEmpty()) return;
        boolean completed = creditLedger.complete(videoId, success);
        if (!completed) {
            sendOutputResult(requestId, videoId, action, "error", error);
            return;
        }
        sendOutputResult(requestId, videoId, action, success ? "success" : "cancelled", error);
    }

    private void sendOutputResult(String requestId, String videoId, String action, String status, String error) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "sortie")
                    .put("requestId", requestId)
                    .put("videoId", videoId)
                    .put("action", action)
                    .put("status", status)
                    .put("credits", creditLedger.credits())
                    .put("message", error == null ? JSONObject.NULL : error));
        } catch (Exception ignored) { }
    }

    private void resetCreation() {
        engine.cancel();
        String interruptedVideo = pendingOutputVideoId;
        for (CaptureRecord record : store.all()) {
            if (record.file().isFile()) //noinspection ResultOfMethodCallIgnored
                record.file().delete();
        }
        store.clearAll();
        currentRenderRequestId = "";
        currentRenderFilePath = "";
        currentRenderVideoId = "";
        clearPendingCapture();
        pendingOutputVideoId = "";
        pendingOutputAction = "";
        pendingOutputRequestId = "";
        creditLedger.cancel(interruptedVideo);
        deleteRenderOutputs();
    }

    private void deleteRenderOutputs() {
        File[] outputs = new File(getFilesDir(), "delivery-render").listFiles();
        if (outputs != null) {
            for (File output : outputs) {
                if (output.isFile()) //noinspection ResultOfMethodCallIgnored
                    output.delete();
            }
        }
    }

    private String finalVideoId(String creationId, String sha) {
        return UUID.nameUUIDFromBytes((creationId + ":final:" + sha).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String videoId(String creationId, int scene, String sha) {
        return UUID.nameUUIDFromBytes((creationId + ":" + scene + ":" + sha).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String fileUri(File file) throws Exception {
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file).toString();
    }

    private void sendError(JSONObject request, String kind, String message) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", kind)
                    .put("requestId", request.has("requestId") && !request.isNull("requestId")
                            ? request.optString("requestId") : JSONObject.NULL)
                    .put("message", message == null || message.isEmpty() ? "Opération impossible" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private void sendToWeb(JSONObject payload) {
        if (destroyed || webView == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            main.post(() -> sendToWeb(payload));
            return;
        }
        String quoted = JSONObject.quote(payload.toString());
        webView.evaluateJavascript("window.__vitrineNativeReceive && window.__vitrineNativeReceive(" + quoted + ");", null);
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            ViewCompat.requestApplyInsets(webView);
            pushSystemInsetsToWeb();
        }
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        if (engine != null) {
            try { engine.cancel(); } catch (Throwable error) { Log.w("VitrineDelivery", "Engine cancellation failed", error); }
        }
        io.shutdownNow();
        if (webView != null) {
            webView.removeJavascriptInterface("__vitrineNative");
            webView.destroy();
        }
        super.onDestroy();
    }
}
