package com.vitrinevideo.delivery;

import android.Manifest;
import android.content.ClipData;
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
import android.webkit.WebResourceResponse;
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

import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.app.flow.SessionLifecycleManager;
import com.vitrinevideo.app.flow.TemplatePackageRepository;
import com.vitrinevideo.app.flow.VerifiedSessionRenderInputs;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.api.RenderProgress;
import com.vitrinevideo.engine.api.RenderListener;
import com.vitrinevideo.engine.api.VitrineRenderEngine;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** WebView host and native bridge for the frozen delivery engine. */
public final class DeliveryMainActivity extends AppCompatActivity {
    private static final int REQUEST_LEGACY_STORAGE = 103;
    private static final int SHARE_REQUEST_BASE = 1000;
    private static final int CAPTURE_REQUEST_BASE = 2000;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private WebView webView;
    private float insetTopCss;
    private float insetRightCss;
    private float insetBottomCss;
    private float insetLeftCss;
    private float insetKeyboardCss;
    private SessionLifecycleManager sessionManager;
    private static CreditLedger creditLedger;
    private VitrineRenderEngine engine;
    private volatile boolean renderInFlight;
    private volatile boolean renderSessionFinalized;
    private volatile boolean destroyed;
    private boolean androidBackInFlight;
    private int webNavigationGeneration;
    // Native results must survive a WebView reload/recreation. Never silently drop
    // a CameraX result while the V17 JavaScript bridge is being reinstalled.
    private final ArrayDeque<String> pendingWebMessages = new ArrayDeque<>();
    private boolean webAdapterReady;
    private boolean webMessageInFlight;

    private String pendingCaptureRequestId = "";
    private int pendingCaptureScene;
    private String pendingCaptureCreationId = "";
    private int pendingCaptureRequestCode = 0;
    private static int nextCaptureRequestCode = CAPTURE_REQUEST_BASE;
    private boolean captureLaunched;

    private volatile String currentRenderRequestId = "";
    private volatile String currentRenderCreationId = "";
    private volatile String currentRenderFilePath = "";
    private volatile String currentRenderVideoId = "";
    private String pendingOutputVideoId = "";
    private String pendingOutputCreationId = "";
    private String pendingOutputAction = "";
    private String pendingOutputRequestId = "";
    private int pendingOutputRequestCode = 0;
    private static int nextShareRequestCode = SHARE_REQUEST_BASE;
    private static final String STATE_WEBVIEW = "vitrine.delivery.webview";
    private static final String STATE_CAPTURE_REQUEST_ID = "vitrine.delivery.capture.requestId";
    private static final String STATE_CAPTURE_SCENE = "vitrine.delivery.capture.scene";
    private static final String STATE_CAPTURE_CREATION_ID = "vitrine.delivery.capture.creationId";
    private static final String STATE_CAPTURE_REQUEST_CODE = "vitrine.delivery.capture.requestCode";
    private static final String STATE_CAPTURE_LAUNCHED = "vitrine.delivery.capture.launched";
    private static final String STATE_PENDING_WEB_MESSAGES = "vitrine.delivery.web.pendingMessages";
    private Bundle restoredWebViewState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureEdgeToEdge();
        if (savedInstanceState != null) {
            pendingCaptureRequestId = savedInstanceState.getString(STATE_CAPTURE_REQUEST_ID, "");
            pendingCaptureScene = savedInstanceState.getInt(STATE_CAPTURE_SCENE, 0);
            pendingCaptureCreationId = savedInstanceState.getString(STATE_CAPTURE_CREATION_ID, "");
            pendingCaptureRequestCode = savedInstanceState.getInt(STATE_CAPTURE_REQUEST_CODE, 0);
            captureLaunched = savedInstanceState.getBoolean(STATE_CAPTURE_LAUNCHED, false);
            ArrayList<String> savedWebMessages = savedInstanceState.getStringArrayList(STATE_PENDING_WEB_MESSAGES);
            if (savedWebMessages != null) pendingWebMessages.addAll(savedWebMessages);
            restoredWebViewState = savedInstanceState.getBundle(STATE_WEBVIEW);
        }
        sessionManager = DeliverySession.get(this);
        if (creditLedger == null) creditLedger = new CreditLedger(this);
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
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                // Invalidate an asynchronous Back callback if this request
                // itself caused a document navigation.
                webNavigationGeneration++;
                webAdapterReady = false;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return overrideNavigation(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return overrideNavigation(Uri.parse(url));
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return localMediaResponse(request);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // A new document does not inherit JavaScript variables. Reapply
                // the real WindowInsets and install the read-only V17 adapter after
                // every in-app navigation. The official HTML/JS files are not edited.
                pushSystemInsetsToWeb();
                injectBaselineWebAdapter();
            }
        });
        setupWindowInsets();
        // Restore the same V17 document when Android recreates the host while
        // CaptureActivity is in the foreground. A fresh language-screen load
        // would orphan the pending CameraX result and its Web request identity.
        boolean restored = restoredWebViewState != null
                && webView.restoreState(restoredWebViewState) != null;
        restoredWebViewState = null;
        if (!restored) {
            webView.loadUrl("file:///android_asset/mockup/v17/etapes/index.html?ecran=langue&lang=fr");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) {
            Bundle webState = new Bundle();
            webView.saveState(webState);
            outState.putBundle(STATE_WEBVIEW, webState);
        }
        outState.putString(STATE_CAPTURE_REQUEST_ID, pendingCaptureRequestId);
        outState.putInt(STATE_CAPTURE_SCENE, pendingCaptureScene);
        outState.putString(STATE_CAPTURE_CREATION_ID, pendingCaptureCreationId);
        outState.putInt(STATE_CAPTURE_REQUEST_CODE, pendingCaptureRequestCode);
        outState.putBoolean(STATE_CAPTURE_LAUNCHED, captureLaunched);
        outState.putStringArrayList(STATE_PENDING_WEB_MESSAGES, new ArrayList<>(pendingWebMessages));
    }

    /**
     * Install the baseline adapter without changing any validated V17 document.
     * The scripts are trusted repository assets, evaluated in a deterministic order.
     */
    private void injectBaselineWebAdapter() {
        if (webView == null || destroyed) return;
        try {
            String contracts = PackContract.readAsset(this, "pack-contracts.js");
            String transport = PackContract.readAsset(this, "livraison-moteur-native.js");
            String adapter = PackContract.readAsset(this, "livraison-moteur-adapter.js");
            String script = contracts + "\n;\n" + transport + "\n;\n" + adapter
                    + "\n;\nwindow.__vitrineBaselineAdapterReady=true;";
            WebView target = webView;
            target.evaluateJavascript(script, ignored -> {
                if (destroyed || target != webView) return;
                target.evaluateJavascript("typeof window.__vitrineNativeReceive === 'function'", ready -> {
                    if (destroyed || target != webView) return;
                    webAdapterReady = "true".equals(ready);
                    if (webAdapterReady) flushPendingWebMessages();
                    else Log.w("VitrineDelivery", "V17 JS receiver is not ready yet; native responses remain queued");
                });
            });
        } catch (Exception error) {
            Log.e("VitrineDelivery", "Cannot install the V17 baseline adapter", error);
        }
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
        // A second system Back event while the first JavaScript route is still
        // running must not produce two navigations or two Activity finishes.
        if (androidBackInFlight) return;
        androidBackInFlight = true;
        final int requestGeneration = webNavigationGeneration;
        // Fail closed while the adapter is being installed: only the V17
        // adapter itself may explicitly request EXIT_APP on the language screen.
        String script = "(function(){if(window.VitrineNativeCallback&&typeof window.VitrineNativeCallback.handleAndroidBack==='function')"
                + "{return window.VitrineNativeCallback.handleAndroidBack();}return 'HANDLED';})()";
        try {
            webView.evaluateJavascript(script, value -> {
                androidBackInFlight = false;
                if (destroyed || isFinishing() || requestGeneration != webNavigationGeneration) return;
                String result = value == null ? "" : value;
                // evaluateJavascript JSON-encodes string return values.
                if (result.equals("EXIT_APP") || result.equals("\"EXIT_APP\"")) finish();
            });
        } catch (RuntimeException error) {
            androidBackInFlight = false;
            Log.w("VitrineDelivery", "Cannot evaluate Android Back route", error);
        }
    }

    private boolean overrideNavigation(Uri uri) {
        String path = uri.getPath();
        if ("file".equals(uri.getScheme()) && path != null && path.startsWith("/android_asset/")) return false;
        if ("https".equals(uri.getScheme()) && "appassets.vitrinevideo.local".equals(uri.getHost())
                && path != null && path.startsWith("/localmedia/")) return true;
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

    private static String optionalString(JSONObject request, String key) {
        return request == null || request.isNull(key) ? "" : request.optString(key, "");
    }

    private void handleRequest(JSONObject request) {
        String operation = request.optString("operation", "");
        try {
            // Defense in depth: a compromised page cannot activate Beauty or an
            // unknown package even if it bypasses the JavaScript adapter.
            String requestedTemplate = optionalString(request, "templateId");
            if (!requestedTemplate.isEmpty()) BaselineScope.requireOperational(requestedTemplate);
            switch (operation) {
                case "choix":
                    handleChoice(request);
                    break;
                case "reponses":
                    handleResponses(request);
                    break;
                case "reprise":
                    handleResume(request);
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
                case "valider-scène":
                    validateScene(request);
                    break;
                case "lecture":
                    // Les pages V17 lisent leurs propres <video>. L'ancien
                    // PlaybackActivity n'est plus une route active du WebView.
                    sendError(request, "playback", "Utilisez le lecteur V17 de la page.");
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
            String kind = operation.equals("filmer") || operation.equals("refaire")
                    ? "capture" : operation.equals("valider-scène") ? "validation"
                    : operation.equals("relire") ? "review"
                    : operation.equals("choix") || operation.equals("reponses") || operation.equals("reprise") || operation.equals("reset")
                    ? "session" : operation.equals("enregistrer") || operation.equals("partager")
                    ? "output" : "render";
            Log.e("VitrineDelivery", operation + " failed", error);
            sendError(request, kind, error.getMessage());
        }
    }

    private void startBlankNativeSession(String templateId) throws Exception {
        sessionManager = DeliverySession.get(this);
        String previousCreationId = sessionManager.getCreationId();
        boolean preserveFinal = renderSessionFinalized
                || sessionManager.getClosedSessionIds().contains(previousCreationId);
        engine.cancel();
        sessionManager.startNewBlankSession(templateId);
        sessionManager.persistActiveCheckpoint();
        creditLedger.cancel(pendingOutputVideoId);
        pendingOutputVideoId = "";
        pendingOutputCreationId = "";
        pendingOutputAction = "";
        pendingOutputRequestId = "";
        pendingOutputRequestCode = 0;
        currentRenderRequestId = "";
        currentRenderCreationId = "";
        currentRenderFilePath = "";
        currentRenderVideoId = "";
        renderSessionFinalized = false;
        clearPendingCapture();
        deleteRenderOutputs(previousCreationId, preserveFinal);
    }

    private void handleChoice(JSONObject request) throws Exception {
        if (optionalString(request, "requestId").isEmpty()) throw new Exception("requestId requis");
        PackContract.Contract contract = PackContract.load(this, request);
        sessionManager = DeliverySession.get(this);
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty()
                && !requestedCreationId.equals(sessionManager.getCreationId())) {
            throw new Exception("La session de choix a changé");
        }
        boolean changesTemplate = !contract.templateId.equals(sessionManager.getTemplateId());
        if (changesTemplate) startBlankNativeSession(contract.templateId);
        String creationId = ensureCreation(request, changesTemplate);
        sendSession(request, contract, creationId);
    }

    private void handleResponses(JSONObject request) throws Exception {
        if (optionalString(request, "requestId").isEmpty()) throw new Exception("requestId requis");
        PackContract.Contract contract = PackContract.load(this, request);
        Map<String, String> responses = contract.responses(request);
        sessionManager = DeliverySession.get(this);
        boolean changesTemplate = !contract.templateId.equals(sessionManager.getTemplateId());
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty()
                && !requestedCreationId.equals(sessionManager.getCreationId())) {
            throw new Exception("La session de réponses a changé");
        }
        if (changesTemplate) startBlankNativeSession(contract.templateId);
        sessionManager.updateResponses(responses);
        String creationId = ensureCreation(request, changesTemplate);
        sendSession(request, contract, creationId);
    }

    private void handleResume(JSONObject request) throws Exception {
        if (optionalString(request, "requestId").isEmpty()) throw new Exception("requestId requis");
        sessionManager = DeliverySession.get(this);
        PackContract.Contract contract = PackContract.loadForTemplate(this, sessionManager.getTemplateId());
        // Unlike a new choice, resume never allocates a session. It returns the
        // checkpoint owner's current identity and its verified private takes.
        sendSession(request, contract, sessionManager.getCreationId());
    }

    private String ensureCreation(JSONObject request) throws Exception {
        return ensureCreation(request, false);
    }

    private String ensureCreation(JSONObject request, boolean allowNewSession) throws Exception {
        // The WebView never chooses the native session identity. The checkpoint
        // owner does, so two activities cannot capture into different folders.
        sessionManager = DeliverySession.get(this);
        String requested = optionalString(request, "creationId");
        String current = sessionManager.getCreationId();
        if (!requested.isEmpty() && !requested.equals(current) && !allowNewSession) {
            throw new Exception("La session Web et native ne correspondent pas");
        }
        return current;
    }

    private void sendSession(JSONObject request, PackContract.Contract contract, String creationId) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "session")
                    .put("requestId", optionalString(request, "requestId"))
                    .put("creationId", creationId)
                    .put("templateId", contract.templateId)
                    .put("formatId", contract.formatId)
                    .put("answers", contract.webFields(sessionManager.getResponses()))
                    .put("captures", sessionCapturesJson()));
        } catch (Exception error) {
            sendError(request, "session", error.getMessage());
        }
    }

    private JSONArray sessionCapturesJson() {
        JSONArray result = new JSONArray();
        if (sessionManager == null) return result;
        for (CaptureRecord record : sessionRecords(false)) {
            try {
                File file = record.file().getCanonicalFile();
                File captures = sessionManager.currentSessionCaptureDir().getCanonicalFile();
                if (!isWithin(file, captures) || !file.isFile()
                        || !PackContract.sha256(file).equalsIgnoreCase(record.sha256)) continue;
                result.put(new JSONObject()
                        .put("requestId", record.requestId)
                        .put("creationId", record.creationId)
                        .put("scene", record.scene)
                        .put("sceneId", record.sceneId)
                        .put("videoId", record.videoId)
                        .put("videoUri", fileUri(file))
                        .put("posterUri", JSONObject.NULL)
                        .put("validated", record.validated));
            } catch (Exception ignored) {
                // An unreadable/missing take is not restored into the Web state.
            }
        }
        return result;
    }

    private void openCapture(JSONObject request, boolean retake) throws Exception {
        if (captureLaunched) throw new Exception("Une capture est déjà en cours");
        int scene = request.optInt("scene", 0);
        if (scene < 1 || scene > 4) throw new Exception("Scène invalide");
        PackContract.Contract contract = PackContract.load(this, request);
        sessionManager = DeliverySession.get(this);
        if (!contract.templateId.equals(sessionManager.getTemplateId())) {
            throw new Exception("Le pack ne correspond pas à la session native");
        }
        String creationId = ensureCreation(request);
        String requestId = optionalString(request, "requestId");
        if (requestId.isEmpty()) throw new Exception("requestId requis");
        // CaptureActivity owns the single retake transition. Passing the request
        // avoids invalidating the take twice when a review is reopened.
        if (!sessionManager.getProgression().canOpenSceneCamera(scene - 1)) {
            throw new Exception("Valider la scène précédente avant cette capture");
        }
        pendingCaptureRequestId = requestId;
        pendingCaptureScene = scene;
        pendingCaptureCreationId = creationId;
        pendingCaptureRequestCode = nextCaptureRequestCode++;
        if (nextCaptureRequestCode > 1_000_000) nextCaptureRequestCode = CAPTURE_REQUEST_BASE;
        captureLaunched = true;
        try {
            Intent intent = new Intent(this, CaptureActivity.class)
                    .putExtra(CaptureActivity.EXTRA_REQUEST_ID, requestId)
                    .putExtra(CaptureActivity.EXTRA_SCENE, scene)
                    .putExtra(CaptureActivity.EXTRA_DURATION_SEC, contract.durationSec(scene))
                    .putExtra(CaptureActivity.EXTRA_CREATION_ID, creationId)
                    .putExtra(CaptureActivity.EXTRA_TEMPLATE_ID, contract.templateId)
                    .putExtra(CaptureActivity.EXTRA_LANGUAGE, request.optString("language", "fr"))
                    .putExtra(CaptureActivity.EXTRA_RETAKE_REQUEST, retake)
                    .putExtra(CaptureActivity.EXTRA_WEB_REVIEW, true);
            startActivityForResult(intent, pendingCaptureRequestCode);
        } catch (Throwable error) {
            // Include the request's creation before clearing the one-shot guard.
            Log.e("VitrineCapture", "Unable to launch CaptureActivity", error);
            sendCaptureError(requestId, error.getMessage());
            clearPendingCapture();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == pendingCaptureRequestCode && requestCode >= CAPTURE_REQUEST_BASE) {
            String expectedRequestId = pendingCaptureRequestId;
            String resultRequestId = data == null ? null : data.getStringExtra(CaptureActivity.EXTRA_REQUEST_ID);
            if (expectedRequestId.isEmpty() || pendingCaptureCreationId.isEmpty()) {
                clearPendingCapture();
                return;
            }
            if (sessionManager == null
                    || !pendingCaptureCreationId.equals(sessionManager.getCreationId())) {
                sendCaptureError(expectedRequestId, "La session de capture a changé");
                clearPendingCapture();
                return;
            }
            // A non-null result from another request is late and must not clear
            // the current launch. A null result is handled as cancellation below.
            if (resultRequestId != null && !resultRequestId.isEmpty()
                    && !expectedRequestId.equals(resultRequestId)) {
                Log.w("VitrineCapture", "Ignoring a late capture result");
                return;
            }
            String requestId = expectedRequestId;
            captureLaunched = false;
            // CaptureActivity uses RESULT_CANCELED for its guide continuation;
            // that correlated payload is not an ordinary cancellation.
            if (data != null && data.hasExtra(CaptureActivity.EXTRA_GUIDE_SCENE)) {
                if (resultRequestId == null || resultRequestId.isEmpty()) {
                    sendCaptureError(requestId, "Identifiant de capture absent du résultat guide");
                    clearPendingCapture();
                    return;
                }
                int guideScene = data.getIntExtra(CaptureActivity.EXTRA_GUIDE_SCENE, 0);
                clearPendingCapture();
                if (guideScene >= 1 && guideScene <= 4) {
                    try {
                        sendToWeb(new JSONObject()
                                .put("operation", "guide-scene")
                                .put("requestId", requestId)
                                .put("creationId", sessionManager.getCreationId())
                                .put("scene", guideScene)
                                .put("retake", data.getBooleanExtra(CaptureActivity.EXTRA_RETAKE, false)));
                    } catch (Exception ignored) { }
                }
                return;
            }
            if (resultCode != RESULT_OK || data == null) {
                String message = data == null ? "Capture annulée" : data.getStringExtra(CaptureActivity.EXTRA_ERROR);
                sendCaptureError(requestId, message);
                clearPendingCapture();
                return;
            }
            if (resultRequestId == null || resultRequestId.isEmpty()) {
                sendCaptureError(requestId, "Identifiant de capture absent du résultat");
                clearPendingCapture();
                return;
            }
            try {
                CaptureRecord record = recordFromResult(data);
                sessionManager = DeliverySession.get(this);
                CapturedSceneTake take = sessionManager.getProgression()
                        .getReviewableTake(record.scene - 1);
                String resultCreationId = data.getStringExtra(CaptureActivity.EXTRA_CREATION_ID);
                if (take == null
                        || !take.getSceneId().equals(record.sceneId)
                        || !take.getFilePath().equals(record.filePath)
                        || !take.getSha256().equalsIgnoreCase(record.sha256)
                        || resultCreationId == null
                        || !resultCreationId.equals(sessionManager.getCreationId())) {
                    throw new Exception("Prise absente ou différente de la session native");
                }
                boolean accepted = data.getBooleanExtra(CaptureActivity.EXTRA_ACCEPTED, false);
                boolean webReview = data.getBooleanExtra(CaptureActivity.EXTRA_WEB_REVIEW, false);
                if (webReview) {
                    if (accepted) throw new Exception("La revue Web ne peut pas valider une prise");
                } else if (accepted != take.getValidatedByMerchant()) {
                    throw new Exception("Validation de la prise incohérente avec la session native");
                }
                record.requestId = requestId;
                record.creationId = sessionManager.getCreationId();
                record.videoId = videoId(record.creationId, record.scene, record.sha256);
                // The manager owns validation. A newly recorded take is false;
                // reopening an already validated take must not clear that status.
                // Web review still cannot advance without a separate validation.
                record.validated = take.getValidatedByMerchant();
                JSONObject payload = new JSONObject()
                        .put("operation", "video-scene")
                        .put("requestId", requestId)
                        .put("creationId", record.creationId)
                        .put("scene", record.scene)
                        .put("sceneId", record.sceneId)
                        .put("videoId", record.videoId)
                        .put("videoUri", fileUri(new File(take.getFilePath())))
                        .put("posterUri", JSONObject.NULL)
                        .put("validated", record.validated);
                // CameraX termine seulement la prise. La page V17 la présente dans
                // sa revue ; aucun advance natif ne peut sauter cette étape.
                sendToWeb(payload);
            } catch (Throwable error) {
                Log.e("VitrineCapture", "Invalid capture result", error);
                sendCaptureError(requestId, error.getMessage());
            } finally {
                clearPendingCapture();
            }
            return;
        }
        if (requestCode == pendingOutputRequestCode && requestCode >= SHARE_REQUEST_BASE) {
            // Each chooser gets its own request code. A result from an older
            // chooser cannot complete a save or a newer share.
            if (!pendingOutputRequestId.isEmpty() && "partager".equals(pendingOutputAction)) {
                finishOutput(resultCode == RESULT_OK, resultCode == RESULT_OK ? null : "Partage annulé");
            }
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
        sessionManager = DeliverySession.get(this);
        File captures = sessionManager.currentSessionCaptureDir().getCanonicalFile();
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
        pendingCaptureRequestCode = 0;
    }

    private String errorCreationId(String kind) {
        if ("output".equals(kind)) {
            if (!pendingOutputCreationId.isEmpty()) return pendingOutputCreationId;
            if (!currentRenderCreationId.isEmpty()) return currentRenderCreationId;
        }
        if ("render".equals(kind) && !currentRenderCreationId.isEmpty()) return currentRenderCreationId;
        if (("capture".equals(kind) || "review".equals(kind) || "validation".equals(kind))
                && !pendingCaptureCreationId.isEmpty()) return pendingCaptureCreationId;
        return sessionManager == null ? "" : sessionManager.getCreationId();
    }

    private void sendCaptureError(String requestId, String message) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", "capture")
                    .put("requestId", requestId == null ? JSONObject.NULL : requestId)
                    .put("creationId", errorCreationId("capture"))
                    .put("message", message == null || message.isEmpty() ? "La capture n’a pas abouti" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private CaptureRecord recordFromTake(CapturedSceneTake take, String creationId) {
        CaptureRecord record = new CaptureRecord();
        record.scene = take.getSceneIndex() + 1;
        record.sceneId = take.getSceneId();
        record.filePath = take.getFilePath();
        record.durationUs = take.getDurationUs();
        record.width = take.getWidth();
        record.height = take.getHeight();
        record.rotation = take.getRotation();
        record.audioPresent = take.getAudioPresent();
        record.sha256 = take.getSha256();
        record.recordedAtEpochMs = take.getRecordedAtEpochMs();
        record.creationId = creationId;
        record.validated = take.getValidatedByMerchant();
        record.videoId = videoId(creationId, record.scene, record.sha256);
        return record;
    }

    /** Validate an existing manager-owned take without trusting Web metadata. */
    private void validateScene(JSONObject request) throws Exception {
        String requestId = optionalString(request, "requestId");
        int scene = request.optInt("scene", 0);
        if (requestId.isEmpty() || scene < 1 || scene > 4) {
            throw new Exception("Demande de validation invalide");
        }
        PackContract.Contract contract = PackContract.load(this, request);
        sessionManager = DeliverySession.get(this);
        if (!contract.templateId.equals(sessionManager.getTemplateId())) {
            throw new Exception("Le pack ne correspond pas à la session native");
        }
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty()
                && !requestedCreationId.equals(sessionManager.getCreationId())) {
            throw new Exception("La session de validation a changé");
        }
        LoadedTemplatePackage pkg = TemplatePackageRepository.INSTANCE.ensureLoaded(
                getApplicationContext(), contract.templateId);
        sessionManager.configureForPackage(pkg);
        CapturedSceneTake take = sessionManager.getProgression().getReviewableTake(scene - 1);
        if (take == null) throw new Exception("Aucune prise à valider pour cette scène");
        String requestedSceneId = optionalString(request, "sceneId");
        if (!requestedSceneId.isEmpty() && !requestedSceneId.equals(take.getSceneId())) {
            throw new Exception("La scène demandée ne correspond pas à la prise native");
        }
        String requestedVideoId = optionalString(request, "videoId");
        CaptureRecord requestedRecord = recordFromTake(take, sessionManager.getCreationId());
        if (!requestedVideoId.isEmpty() && !requestedVideoId.equals(requestedRecord.videoId)) {
            throw new Exception("La prise demandée ne correspond pas à la session native");
        }
        if (!take.getValidatedByMerchant()) take = sessionManager.acceptScene(scene - 1);
        CaptureRecord record = recordFromTake(take, sessionManager.getCreationId());
        File file = new File(record.filePath).getCanonicalFile();
        File captures = sessionManager.currentSessionCaptureDir().getCanonicalFile();
        String captureRoot = captures.getPath() + File.separator;
        if (!file.getPath().startsWith(captureRoot) || !file.isFile()
                || !PackContract.sha256(file).equalsIgnoreCase(record.sha256)) {
            throw new Exception("Prise hors du stockage privé ou SHA-256 incorrect");
        }
        record.requestId = requestId;
        record.validated = take.getValidatedByMerchant();
        if (!record.validated) throw new Exception("La prise n’a pas été validée par le manager");
        String advance = scene < 4 ? "next-scene" : "editing";
        sendToWeb(new JSONObject()
                .put("operation", "video-scene")
                .put("requestId", requestId)
                .put("creationId", record.creationId)
                .put("scene", record.scene)
                .put("sceneId", record.sceneId)
                .put("videoId", record.videoId)
                .put("videoUri", fileUri(file))
                .put("posterUri", JSONObject.NULL)
                .put("validated", true)
                .put("advance", advance));
    }

    private List<CaptureRecord> sessionRecords(boolean includePending) {
        List<CaptureRecord> result = new ArrayList<>();
        for (int scene = 0; scene < 4; scene++) {
            CapturedSceneTake take = includePending
                    ? sessionManager.getProgression().getReviewableTake(scene)
                    : null;
            if (take == null && !includePending) {
                for (CapturedSceneTake candidate : sessionManager.getProgression().allValidatedTakes()) {
                    if (candidate.getSceneIndex() == scene) {
                        take = candidate;
                        break;
                    }
                }
            }
            if (take != null) result.add(recordFromTake(take, sessionManager.getCreationId()));
        }
        return result;
    }

    private void startRender(JSONObject request) throws Exception {
        String requestId = optionalString(request, "requestId");
        if (requestId.isEmpty()) throw new Exception("requestId requis");
        if (renderInFlight) throw new Exception("Un montage est déjà en cours");
        sessionManager = DeliverySession.get(this);
        PackContract.Contract contract = PackContract.load(this, request);
        if (!contract.templateId.equals(sessionManager.getTemplateId())) {
            throw new Exception("Le pack ne correspond pas à la session native");
        }
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty()
                && !requestedCreationId.equals(sessionManager.getCreationId())) {
            throw new Exception("La session de rendu a changé");
        }
        List<CaptureRecord> records = sessionRecords(false);
        if (records.size() != 4) throw new Exception("Les quatre prises validées sont requises");
        for (CaptureRecord record : records) {
            if (!record.validated) throw new Exception("Scène non validée : " + record.scene);
        }
        // Do not accept scene lists or replacement responses from the page.
        // buildVerifiedRenderInputs below is the only render-input authority.
        String creationId = sessionManager.getCreationId();
        File outputDirectory = new File(renderRoot(), creationId);
        if (!outputDirectory.exists() && !outputDirectory.mkdirs() && !outputDirectory.isDirectory()) {
            throw new Exception("Impossible de préparer le dossier de rendu");
        }
        currentRenderRequestId = requestId;
        currentRenderCreationId = creationId;
        renderSessionFinalized = false;
        File rotation = new File(getFilesDir(), "vitrine_music_rotation.db");
        List<Integer> visited = new ArrayList<>();
        for (int i = 1; i <= 12; i++) visited.add(i);
        AtomicBoolean finished = new AtomicBoolean(false);
        RenderListener listener = new RenderListener() {
            @Override public void onProgress(RenderProgress progress) {
                if (finished.get() || !requestId.equals(currentRenderRequestId)) return;
                try {
                    sendToWeb(new JSONObject()
                            .put("operation", "progression")
                            .put("requestId", requestId)
                            .put("creationId", creationId)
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
        renderInFlight = true;
        sendToWeb(new JSONObject()
                .put("operation", "progression")
                .put("requestId", requestId)
                .put("creationId", creationId)
                .put("progress", 0));
        try {
            io.execute(() -> {
            try {
                LoadedTemplatePackage pkg = TemplatePackageRepository.INSTANCE.ensureLoaded(
                        getApplicationContext(), contract.templateId);
                sessionManager.configureForPackage(pkg);
                VerifiedSessionRenderInputs inputs = sessionManager.buildVerifiedRenderInputs(pkg);
                if (!creationId.equals(inputs.getCreationId())
                        || !creationId.equals(sessionManager.getCreationId())) {
                    throw new Exception("La session a changé pendant le montage");
                }
                RenderOutcome outcome = engine.renderPackage(
                        pkg, inputs.getCreationId(), inputs.getResponses(), inputs.getDescriptors(),
                        outputDirectory, rotation, visited, listener,
                        inputs.getRejectedPreviousSessionIds(), inputs.getRejectedPreviousCaptureSha256s());
                if (outcome instanceof RenderOutcome.Success) {
                    if (finished.compareAndSet(false, true)) handleRenderSuccess(requestId, (RenderOutcome.Success) outcome);
                } else if (outcome instanceof RenderOutcome.Failure) {
                    if (finished.compareAndSet(false, true)) handleRenderFailure(requestId, (RenderOutcome.Failure) outcome);
                }
            } catch (Throwable error) {
                if (finished.compareAndSet(false, true)) {
                    handleRenderError(requestId, error.getClass().getSimpleName(), error.getMessage());
                }
            } finally {
                renderInFlight = false;
            }
            });
        } catch (Throwable error) {
            renderInFlight = false;
            if (finished.compareAndSet(false, true)) {
                handleRenderError(requestId, error.getClass().getSimpleName(), error.getMessage());
            }
        }
    }

    private void handleRenderSuccess(String requestId, RenderOutcome.Success success) {
        if (requestId == null || !requestId.equals(currentRenderRequestId) || destroyed) return;
        try {
            if (success == null || success.getResult() == null) throw new Exception("Résultat de rendu absent");
            String creationId = currentRenderCreationId;
            if (creationId == null || creationId.isEmpty()
                    || !creationId.equals(sessionManager.getCreationId())) {
                throw new Exception("La session de rendu a changé");
            }
            String path = success.getResult().getOutputPath();
            if (path == null || path.isEmpty()) throw new Exception("Chemin du MP4 final absent");
            File file = new File(path).getCanonicalFile();
            File outputDirectory = new File(renderRoot(), creationId).getCanonicalFile();
            if (!isWithin(file, outputDirectory) || !"Film.mp4".equals(file.getName())
                    || !outputDirectory.equals(file.getParentFile().getCanonicalFile())) {
                throw new Exception("MP4 final hors du chemin canonique de la session");
            }
            if (!file.isFile() || file.length() == 0) throw new Exception("MP4 final absent");
            String actualSha = PackContract.sha256(file);
            if (!actualSha.equalsIgnoreCase(success.getResult().getSha256())) {
                throw new Exception("SHA-256 du MP4 final incorrect");
            }
            String videoId = finalVideoId(creationId, actualSha);
            double duration = success.getReport() == null ? 0 : success.getReport().getDurationSec();
            if (Double.isNaN(duration) || Double.isInfinite(duration) || duration < 0) duration = 0;
            String aspect = success.getReport() == null || success.getReport().getWidth() <= 0
                    || success.getReport().getHeight() <= 0 ? "9:16"
                    : success.getReport().getWidth() + ":" + success.getReport().getHeight();
            String videoUri = fileUri(file);
            JSONObject payload = new JSONObject()
                    .put("operation", "video-finale")
                    .put("requestId", requestId)
                    .put("creationId", creationId)
                    .put("videoId", videoId)
                    .put("videoUri", videoUri)
                    .put("posterUri", JSONObject.NULL)
                    .put("duration", duration)
                    .put("aspectRatio", aspect)
                    .put("progress", 100)
                    .put("credits", creditLedger.credits());

            // The frozen contract requires a published location before it can
            // consume the validated takes and close this creation session.
            String publishedLocation = TemplatePackageRepository.INSTANCE.publishFinalVideo(
                    getApplicationContext(), file, creationId, sessionManager.getTemplateId());
            if (publishedLocation == null || publishedLocation.trim().isEmpty()
                    || publishedLocation.equals(file.getAbsolutePath())
                    || publishedLocation.equals(file.getCanonicalPath())) {
                throw new Exception("Publication permanente du MP4 final non confirmée");
            }
            // The frozen manager returns the closed (old) creationId and
            // allocates a fresh UUID internally for the next DRAFT session.
            String closedCreationId = sessionManager.onRenderSucceededAndVerified(file, publishedLocation);
            if (!creationId.equals(closedCreationId)) throw new Exception("Clôture de session incohérente");
            renderSessionFinalized = true;
            currentRenderFilePath = file.getAbsolutePath();
            currentRenderVideoId = videoId;
            try {
                payload.put("nextCreationId", sessionManager.getCreationId());
            } catch (Exception ignored) { }
            sendToWeb(payload);
        } catch (Exception error) {
            if (renderSessionFinalized) {
                Log.e("VitrineRender", "Final session closed but result delivery failed", error);
            } else {
                handleRenderError(requestId, "OUTPUT_VERIFY", error.getMessage());
            }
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
        if (destroyed || requestId == null || !requestId.equals(currentRenderRequestId)) return;
        if (!renderSessionFinalized && sessionManager != null
                && currentRenderCreationId.equals(sessionManager.getCreationId())) {
            sessionManager.onRenderFailed();
        }
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", "render")
                    .put("requestId", requestId)
                    .put("creationId", currentRenderCreationId)
                    .put("code", code == null ? "RENDER_FAILED" : code)
                    .put("message", message == null || message.isEmpty() ? "Le rendu a échoué" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private void openReview(JSONObject request) throws Exception {
        sessionManager = DeliverySession.get(this);
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty()
                && !requestedCreationId.equals(sessionManager.getCreationId())) {
            throw new Exception("La session de relecture a changé");
        }
        String videoId = optionalString(request, "videoId");
        int scene = request.optInt("scene", 0);
        if (scene < 1 || scene > 4) throw new Exception("Scène de relecture invalide");
        String requestId = optionalString(request, "requestId");
        if (requestId.isEmpty()) throw new Exception("requestId requis");
        String requestedSceneId = optionalString(request, "sceneId");
        CaptureRecord record = null;
        for (CaptureRecord candidate : sessionRecords(true)) {
            boolean idMatches = videoId.isEmpty() || candidate.videoId.equals(videoId);
            boolean sceneMatches = requestedSceneId.isEmpty() || requestedSceneId.equals(candidate.sceneId);
            if (idMatches && sceneMatches && candidate.scene == scene) record = candidate;
        }
        if (record == null) throw new Exception("Aucune prise à relire");
        File file = record.file().getCanonicalFile();
        File captures = sessionManager.currentSessionCaptureDir().getCanonicalFile();
        if (!isWithin(file, captures) || !file.isFile() || file.length() == 0) {
            throw new Exception("Vidéo introuvable dans la session native");
        }
        if (!PackContract.sha256(file).equalsIgnoreCase(record.sha256)) {
            throw new Exception("SHA-256 de la relecture incorrect");
        }
        record.requestId = requestId;
        // La réponse alimente uniquement previsualisation/vue.html. Elle ne
        // contient pas d'advance : la validation native reste une action séparée.
        sendToWeb(new JSONObject()
                .put("operation", "video-scene")
                .put("requestId", requestId)
                .put("creationId", record.creationId)
                .put("scene", record.scene)
                .put("sceneId", record.sceneId)
                .put("videoId", record.videoId)
                .put("videoUri", fileUri(file))
                .put("posterUri", JSONObject.NULL)
                .put("validated", record.validated));
    }

    private File renderRoot() {
        File root = getExternalFilesDir("vitrine_exports");
        return root == null ? new File(getFilesDir(), "vitrine_exports") : root;
    }

    private boolean isWithin(File file, File root) throws Exception {
        String filePath = file.getCanonicalPath();
        String rootPath = root.getCanonicalPath();
        return filePath.equals(rootPath) || filePath.startsWith(rootPath + File.separator);
    }

    private String creationIdForRenderFile(File file, File root) throws Exception {
        String rootPath = root.getCanonicalPath() + File.separator;
        String filePath = file.getCanonicalPath();
        if (!filePath.startsWith(rootPath)) return "";
        String relative = filePath.substring(rootPath.length());
        int separator = relative.indexOf(File.separator);
        return separator > 0 ? relative.substring(0, separator) : "";
    }

    private boolean isFinalRenderFile(File file, File root) throws Exception {
        if (!file.isFile() || !"Film.mp4".equals(file.getName()) || !isWithin(file, root)) return false;
        String creationId = creationIdForRenderFile(file, root);
        if (!validCreationId(creationId)) return false;
        File expected = new File(new File(root, creationId), "Film.mp4").getCanonicalFile();
        return expected.equals(file.getCanonicalFile());
    }

    /** Resolve only the final MP4 whose deterministic id matches the request. */
    private File resolveFinalFile(String requestedVideoId) throws Exception {
        if (requestedVideoId == null || requestedVideoId.isEmpty()) {
            throw new Exception("Identifiant de vidéo finale requis");
        }
        File root = renderRoot().getCanonicalFile();
        if (requestedVideoId.equals(currentRenderVideoId) && !currentRenderFilePath.isEmpty()) {
            File current = new File(currentRenderFilePath).getCanonicalFile();
            if (isFinalRenderFile(current, root)) {
                String creationId = creationIdForRenderFile(current, root);
                String actualId = finalVideoId(creationId, PackContract.sha256(current));
                if (!requestedVideoId.equals(actualId)) {
                    throw new Exception("Identifiant de vidéo finale incorrect");
                }
                currentRenderCreationId = creationId;
                currentRenderFilePath = current.getAbsolutePath();
                currentRenderVideoId = actualId;
                return current;
            }
        }

        // A new Activity may not retain the in-memory render fields. Only the
        // exact published path is eligible; never recurse into arbitrary MP4s.
        File[] sessionDirectories = root.listFiles();
        if (sessionDirectories != null) {
            for (File directory : sessionDirectories) {
                if (!directory.isDirectory() || !validCreationId(directory.getName())) continue;
                File file = new File(directory, "Film.mp4").getCanonicalFile();
                if (!isFinalRenderFile(file, root)) continue;
                final String actualId;
                try {
                    actualId = finalVideoId(directory.getName(), PackContract.sha256(file));
                } catch (Exception ignored) {
                    continue;
                }
                if (requestedVideoId.equals(actualId)) {
                    currentRenderCreationId = directory.getName();
                    currentRenderFilePath = file.getAbsolutePath();
                    currentRenderVideoId = actualId;
                    return file;
                }
            }
        }
        throw new Exception("Vidéo finale introuvable ou identifiant incorrect");
    }

    private void beginOutput(JSONObject request, boolean share) throws Exception {
        String requestId = optionalString(request, "requestId");
        String action = share ? "partager" : "enregistrer";
        if (requestId.isEmpty()) throw new Exception("requestId requis pour la sortie");
        if (!pendingOutputVideoId.isEmpty()) {
            // A duplicate terminal callback is harmless, but a second operation
            // must never overwrite the request that owns the pending credit.
            if (requestId.equals(pendingOutputRequestId)
                    && action.equals(pendingOutputAction)
                    && optionalString(request, "videoId").equals(pendingOutputVideoId)) return;
            sendError(request, "output", "Une autre sortie est déjà en cours");
            return;
        }
        String requestedVideoId = optionalString(request, "videoId");
        if (requestedVideoId.isEmpty()) requestedVideoId = currentRenderVideoId;
        File file = resolveFinalFile(requestedVideoId);
        String videoId = currentRenderVideoId;
        String creationId = currentRenderCreationId;
        String requestedCreationId = optionalString(request, "creationId");
        if (!requestedCreationId.isEmpty() && !requestedCreationId.equals(creationId)) {
            throw new Exception("La création de la sortie ne correspond pas au MP4");
        }
        if (videoId == null || videoId.isEmpty() || creationId == null || creationId.isEmpty()) {
            throw new Exception("Session de sortie introuvable");
        }
        CreditLedger.Status status = creditLedger.begin(videoId);
        if (status != CreditLedger.Status.RESERVED && status != CreditLedger.Status.FREE) {
            sendOutputResult(requestId, creationId, videoId, action,
                    status == CreditLedger.Status.NO_CREDIT ? "no_credit" : "error", null);
            return;
        }
        // FREE still performs the requested export; complete() only avoids the
        // debit because this videoId was already unlocked.
        pendingOutputVideoId = videoId;
        pendingOutputCreationId = creationId;
        pendingOutputAction = action;
        pendingOutputRequestId = requestId;
        try {
            if (share) {
                pendingOutputRequestCode = nextShareRequestCode++;
                if (nextShareRequestCode > 1_000_000) nextShareRequestCode = SHARE_REQUEST_BASE;
                shareFile(file);
            } else {
                pendingOutputRequestCode = 0;
                saveFile(file, videoId);
            }
        } catch (Throwable error) {
            // Also covers executor rejection after the reservation was made.
            finishOutput(false, error.getMessage());
        }
    }

    private void shareFile(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent send = new Intent(Intent.ACTION_SEND).setType("video/mp4");
            send.setClipData(ClipData.newRawUri("VitrineVideo", uri));
            send.putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send, "Partager la vidéo");
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(chooser, pendingOutputRequestCode);
        } catch (Throwable error) {
            finishOutput(false, error.getMessage());
        }
    }

    private void saveFile(File file, String videoId) {
        final String outputVideoId = videoId;
        final String outputRequestId = pendingOutputRequestId;
        final String outputCreationId = pendingOutputCreationId;
        io.execute(() -> {
            try {
                if (Build.VERSION.SDK_INT >= 29) saveModern(file, outputVideoId);
                else saveLegacy(file, outputVideoId);
                main.post(() -> finishOutput(outputRequestId, outputVideoId, outputCreationId, true, null));
            } catch (Throwable error) {
                main.post(() -> finishOutput(outputRequestId, outputVideoId, outputCreationId, false, error.getMessage()));
            }
        });
    }

    private void saveModern(File file, String videoId) throws Exception {
        String expectedSha = PackContract.sha256(file);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, "Vitrine-" + videoId + ".mp4");
        values.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Vitrine");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        Uri destination = getContentResolver().insert(collection, values);
        if (destination == null) throw new Exception("Stockage MediaStore indisponible");
        boolean complete = false;
        try {
            long copied;
            try (InputStream input = new FileInputStream(file); OutputStream output = getContentResolver().openOutputStream(destination)) {
                if (output == null) throw new Exception("Impossible d’ouvrir la destination");
                copied = copy(input, output);
            }
            if (copied != file.length()) throw new Exception("Copie MediaStore incomplète");
            try (InputStream check = getContentResolver().openInputStream(destination)) {
                if (check == null || !streamMatches(check, file.length(), expectedSha)) {
                    throw new Exception("Contrôle SHA-256 MediaStore incorrect");
                }
            }
            values.clear();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            if (getContentResolver().update(destination, values, null, null) < 0) {
                throw new Exception("Commit MediaStore impossible");
            }
            complete = true;
        } finally {
            if (!complete) getContentResolver().delete(destination, null, null);
        }
    }

    private void saveLegacy(File file, String videoId) throws Exception {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) throw new Exception("Permission de stockage requise");
        File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "Vitrine");
        if (!directory.exists() && !directory.mkdirs()) throw new Exception("Dossier Movies/Vitrine indisponible");
        File destination = new File(directory, "Vitrine-" + videoId + ".mp4");
        long copied;
        try (InputStream input = new FileInputStream(file); OutputStream output = new FileOutputStream(destination)) {
            copied = copy(input, output);
        }
        boolean valid = copied == file.length() && destination.length() == file.length();
        if (valid) {
            try (InputStream check = new FileInputStream(destination)) {
                valid = streamMatches(check, file.length(), PackContract.sha256(file));
            }
        }
        if (!valid) {
            //noinspection ResultOfMethodCallIgnored
            destination.delete();
            throw new Exception("Copie de stockage incomplète ou SHA-256 incorrect");
        }
    }

    private static long copy(InputStream input, OutputStream output) throws Exception {
        byte[] buffer = new byte[32 * 1024];
        long total = 0;
        while (true) {
            int count = input.read(buffer);
            if (count < 0) return total;
            if (count == 0) continue;
            output.write(buffer, 0, count);
            total += count;
        }
    }

    private static boolean streamMatches(InputStream input, long expectedLength, String expectedSha) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[32 * 1024];
        long total = 0;
        while (true) {
            int read = input.read(buffer);
            if (read < 0) break;
            if (read == 0) continue;
            total += read;
            digest.update(buffer, 0, read);
        }
        if (total != expectedLength) return false;
        StringBuilder actual = new StringBuilder();
        for (byte value : digest.digest()) actual.append(String.format("%02x", value & 0xff));
        return actual.toString().equalsIgnoreCase(expectedSha);
    }

    private void finishOutput(boolean success, String error) {
        finishOutput(pendingOutputRequestId, pendingOutputVideoId, pendingOutputCreationId, success, error);
    }

    private void finishOutput(String expectedRequestId, String expectedVideoId, String expectedCreationId,
                              boolean success, String error) {
        // Background save callbacks carry their original identity. If a reset or
        // a newer output replaced the pending fields, this callback is late and
        // must not complete or clear the newer operation.
        if (expectedRequestId == null || expectedVideoId == null || expectedCreationId == null
                || !expectedRequestId.equals(pendingOutputRequestId)
                || !expectedVideoId.equals(pendingOutputVideoId)
                || !expectedCreationId.equals(pendingOutputCreationId)) return;
        String videoId = pendingOutputVideoId;
        String creationId = pendingOutputCreationId;
        String action = pendingOutputAction;
        String requestId = pendingOutputRequestId;
        pendingOutputVideoId = "";
        pendingOutputCreationId = "";
        pendingOutputAction = "";
        pendingOutputRequestId = "";
        pendingOutputRequestCode = 0;
        if (videoId.isEmpty() || creationId.isEmpty() || requestId.isEmpty()) return;
        boolean completed = creditLedger.complete(videoId, success);
        if (!completed) {
            sendOutputResult(requestId, creationId, videoId, action, "error", error);
            return;
        }
        sendOutputResult(requestId, creationId, videoId, action, success ? "success" : "cancelled", error);
    }

    private void sendOutputResult(String requestId, String creationId, String videoId, String action, String status, String error) {
        try {
            sendToWeb(new JSONObject()
                    .put("operation", "sortie")
                    .put("requestId", requestId)
                    .put("creationId", creationId)
                    .put("videoId", videoId)
                    .put("action", action)
                    .put("status", status)
                    .put("credits", creditLedger.credits())
                    .put("message", error == null ? JSONObject.NULL : error));
        } catch (Exception ignored) { }
    }

    private void resetCreation() throws Exception {
        sessionManager = DeliverySession.get(this);
        // The frozen manager deletes the current private session directory,
        // checkpoint and validated takes before issuing a fresh creationId.
        startBlankNativeSession(sessionManager.getTemplateId());
    }

    private void deleteRenderOutputs(String creationId, boolean preserveFinal) throws Exception {
        if (preserveFinal || !validCreationId(creationId)) return;
        File root = renderRoot().getCanonicalFile();
        File output = new File(root, creationId).getCanonicalFile();
        if (output.equals(root) || !isWithin(output, root)) return;
        // A published Film.mp4 is permanent even if an Activity was recreated
        // and the in-memory finalized flag was lost.
        if (new File(output, "Film.mp4").isFile()) return;
        deleteRecursively(output);
    }

    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) deleteRecursively(child);
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private String finalVideoId(String creationId, String sha) {
        return UUID.nameUUIDFromBytes((creationId + ":final:" + sha).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String videoId(String creationId, int scene, String sha) {
        return UUID.nameUUIDFromBytes((creationId + ":" + scene + ":" + sha).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private static final String LOCAL_MEDIA_HOST = "appassets.vitrinevideo.local";
    private static final String LOCAL_MEDIA_PREFIX = "/localmedia/";

    private boolean validCreationId(String value) {
        return value != null && value.matches(
                "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
    }

    private boolean isMp4(File file) {
        return file != null && file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4");
    }

    private String relativePath(File root, File file) throws Exception {
        String rootPath = root.getCanonicalPath() + File.separator;
        String filePath = file.getCanonicalPath();
        if (!filePath.startsWith(rootPath)) throw new Exception("Chemin vidéo hors racine");
        return filePath.substring(rootPath.length()).replace(File.separatorChar, '/');
    }

    private String localMediaUri(String kind, String relative) {
        StringBuilder uri = new StringBuilder("https://")
                .append(LOCAL_MEDIA_HOST).append(LOCAL_MEDIA_PREFIX)
                .append(kind).append('/');
        for (String segment : relative.split("/")) {
            if (!segment.isEmpty()) uri.append(Uri.encode(segment)).append('/');
        }
        if (uri.charAt(uri.length() - 1) == '/') uri.deleteCharAt(uri.length() - 1);
        return uri.toString();
    }

    /** WebView media URL; FileProvider remains the authority for native share/export. */
    private String fileUri(File file) throws Exception {
        File canonical = file.getCanonicalFile();
        if (!canonical.isFile() || canonical.length() <= 0 || !isMp4(canonical)) {
            throw new Exception("MP4 introuvable ou invalide");
        }
        File sessionsRoot = new File(getFilesDir(), "sessions_tmp").getCanonicalFile();
        if (isWithin(canonical, sessionsRoot)) {
            String[] parts = relativePath(sessionsRoot, canonical).split("/");
            if (parts.length == 3 && "captures".equals(parts[1]) && validCreationId(parts[0])
                    && sessionManager != null && parts[0].equals(sessionManager.getCreationId())) {
                return localMediaUri("captures", parts[0] + "/" + parts[2]);
            }
        }
        File exportsRoot = renderRoot().getCanonicalFile();
        if (isWithin(canonical, exportsRoot)) {
            String[] parts = relativePath(exportsRoot, canonical).split("/");
            if (parts.length == 2 && validCreationId(parts[0]) && "Film.mp4".equals(parts[1])) {
                StringBuilder relative = new StringBuilder(parts[0]);
                for (int i = 1; i < parts.length; i++) relative.append('/').append(parts[i]);
                return localMediaUri("exports", relative.toString());
            }
        }
        throw new Exception("Fichier vidéo hors des racines autorisées");
    }

    private File resolveLocalMediaFile(String path) throws Exception {
        if (path == null || !path.startsWith(LOCAL_MEDIA_PREFIX)) return null;
        String[] parts = path.substring(LOCAL_MEDIA_PREFIX.length()).split("/");
        if (parts.length < 3 || !validCreationId(parts[1])) return null;
        String kind = parts[0];
        String creationId = parts[1];
        final File root;
        if ("captures".equals(kind)) {
            if (parts.length != 3 || sessionManager == null
                    || !creationId.equals(sessionManager.getCreationId())) return null;
            root = new File(new File(getFilesDir(), "sessions_tmp"),
                    creationId + File.separator + "captures").getCanonicalFile();
        } else if ("exports".equals(kind)) {
            if (parts.length != 3 || !"Film.mp4".equals(parts[2])) return null;
            root = new File(renderRoot(), creationId).getCanonicalFile();
        } else {
            return null;
        }
        StringBuilder relative = new StringBuilder();
        for (int i = 2; i < parts.length; i++) {
            String segment = parts[i];
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)
                    || segment.contains("\\")) return null;
            if (relative.length() > 0) relative.append(File.separator);
            relative.append(segment);
        }
        File candidate = new File(root, relative.toString()).getCanonicalFile();
        if (!isWithin(candidate, root) || !candidate.isFile() || !isMp4(candidate)) return null;
        return candidate;
    }

    private WebResourceResponse localMediaResponse(WebResourceRequest request) {
        if (request == null || request.getUrl() == null) return null;
        Uri uri = request.getUrl();
        if (!"https".equals(uri.getScheme()) || !LOCAL_MEDIA_HOST.equals(uri.getHost())
                || uri.getPath() == null || !uri.getPath().startsWith(LOCAL_MEDIA_PREFIX)) return null;
        try {
            File file = resolveLocalMediaFile(uri.getPath());
            if (file == null) return textResponse(404, "Not Found", "Local media not found");
            return mp4Response(file, request);
        } catch (Exception error) {
            Log.w("VitrineDelivery", "Local media request failed", error);
            return textResponse(404, "Not Found", "Local media not found");
        }
    }

    private WebResourceResponse textResponse(int status, String reason, String message) {
        return new WebResourceResponse("text/plain", "UTF-8", status, reason,
                new HashMap<String, String>(),
                new ByteArrayInputStream(message.getBytes(StandardCharsets.UTF_8)));
    }

    private WebResourceResponse rangeNotSatisfiable(long length) {
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Range", "bytes */" + length);
        headers.put("Content-Length", "0");
        return new WebResourceResponse("text/plain", "UTF-8", 416, "Range Not Satisfiable",
                headers, new ByteArrayInputStream(new byte[0]));
    }

    private long[] parseRange(String header, long length) {
        if (header == null || !header.startsWith("bytes=") || header.indexOf(',') >= 0) return null;
        String spec = header.substring("bytes=".length()).trim();
        int dash = spec.indexOf('-');
        if (dash < 0) return null;
        String first = spec.substring(0, dash).trim();
        String last = spec.substring(dash + 1).trim();
        try {
            if (first.isEmpty()) {
                long suffix = Long.parseLong(last);
                if (suffix <= 0) return null;
                return new long[]{Math.max(0L, length - suffix), length - 1};
            }
            long start = Long.parseLong(first);
            if (start < 0 || start >= length) return null;
            long end = last.isEmpty() ? length - 1 : Long.parseLong(last);
            if (end < start) return null;
            return new long[]{start, Math.min(end, length - 1)};
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private void skipFully(InputStream input, long bytes) throws Exception {
        long remaining = bytes;
        while (remaining > 0) {
            long skipped = input.skip(remaining);
            if (skipped > 0) {
                remaining -= skipped;
            } else {
                if (input.read() < 0) throw new Exception("Unexpected end of media file");
                remaining -= 1;
            }
        }
    }

    private WebResourceResponse mp4Response(File file, WebResourceRequest request) throws Exception {
        long length = file.length();
        if (length <= 0) return textResponse(404, "Not Found", "Local media not found");
        String range = null;
        if (request.getRequestHeaders() != null) {
            for (Map.Entry<String, String> header : request.getRequestHeaders().entrySet()) {
                if ("Range".equalsIgnoreCase(header.getKey())) range = header.getValue();
            }
        }
        long start = 0;
        long end = length - 1;
        if (range != null) {
            long[] bounds = parseRange(range, length);
            if (bounds == null) return rangeNotSatisfiable(length);
            start = bounds[0];
            end = bounds[1];
        }
        HashMap<String, String> headers = new HashMap<>();
        headers.put("Accept-Ranges", "bytes");
        headers.put("Cache-Control", "private, no-store");
        headers.put("Content-Length", String.valueOf(end - start + 1));
        if (start > 0 || end < length - 1 || range != null) {
            headers.put("Content-Range", "bytes " + start + "-" + end + "/" + length);
        }
        InputStream body;
        if ("HEAD".equalsIgnoreCase(request.getMethod())) {
            body = new ByteArrayInputStream(new byte[0]);
        } else {
            FileInputStream input = new FileInputStream(file);
            try {
                skipFully(input, start);
            } catch (Exception error) {
                try { input.close(); } catch (Exception ignored) { }
                throw error;
            }
            body = new BoundedInputStream(input, end - start + 1);
        }
        boolean partial = range != null;
        return new WebResourceResponse("video/mp4", null, partial ? 206 : 200,
                partial ? "Partial Content" : "OK", headers, body);
    }

    /** A file-backed stream limited to the exact HTTP range, without loading the MP4. */
    private static final class BoundedInputStream extends InputStream {
        private final InputStream delegate;
        private long remaining;

        BoundedInputStream(InputStream delegate, long remaining) {
            this.delegate = delegate;
            this.remaining = remaining;
        }

        @Override public int read() throws java.io.IOException {
            if (remaining <= 0) return -1;
            int value = delegate.read();
            if (value >= 0) remaining -= 1;
            return value;
        }

        @Override public int read(byte[] buffer, int offset, int length) throws java.io.IOException {
            if (remaining <= 0) return -1;
            int count = delegate.read(buffer, offset, (int) Math.min((long) length, remaining));
            if (count > 0) remaining -= count;
            return count;
        }

        @Override public void close() throws java.io.IOException {
            delegate.close();
        }
    }

    private void sendError(JSONObject request, String kind, String message) {
        try {
            String requestCreationId = optionalString(request, "creationId");
            if (requestCreationId.isEmpty()) requestCreationId = errorCreationId(kind);
            sendToWeb(new JSONObject()
                    .put("operation", "erreur")
                    .put("kind", kind)
                    .put("requestId", request.has("requestId") && !request.isNull("requestId")
                            ? request.optString("requestId") : JSONObject.NULL)
                    .put("creationId", requestCreationId)
                    .put("message", message == null || message.isEmpty() ? "Opération impossible" : message)
                    .put("retryable", true));
        } catch (Exception ignored) { }
    }

    private void sendToWeb(JSONObject payload) {
        if (destroyed || payload == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            main.post(() -> sendToWeb(payload));
            return;
        }
        // Keep the response until the exact V17 document has reinstalled its
        // receiver. The previous implementation used "receiver && receive(...)"
        // and silently discarded the CameraX result when the WebView was still
        // restoring or navigating, leaving the merchant on "Parle fort !".
        pendingWebMessages.addLast(payload.toString());
        flushPendingWebMessages();
    }

    private void flushPendingWebMessages() {
        if (destroyed || webView == null || !webAdapterReady
                || webMessageInFlight || pendingWebMessages.isEmpty()) return;
        final String rawPayload = pendingWebMessages.peekFirst();
        final int generation = webNavigationGeneration;
        final String quoted = JSONObject.quote(rawPayload);
        webMessageInFlight = true;
        webView.evaluateJavascript(
                "(function(){if(typeof window.__vitrineNativeReceive!=='function')return false;"
                        + "return window.__vitrineNativeReceive(" + quoted + ")===true;})()",
                result -> {
                    if (destroyed) return;
                    webMessageInFlight = false;
                    // A document navigation began while JavaScript was running.
                    // Keep the head item and replay it after the new adapter is ready.
                    if (generation != webNavigationGeneration) return;
                    if ("true".equals(result)) {
                        pendingWebMessages.pollFirst();
                        flushPendingWebMessages();
                    } else {
                        webAdapterReady = false;
                        Log.w("VitrineDelivery", "V17 did not accept a native response; keeping it queued");
                    }
                });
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
        androidBackInFlight = false;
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
