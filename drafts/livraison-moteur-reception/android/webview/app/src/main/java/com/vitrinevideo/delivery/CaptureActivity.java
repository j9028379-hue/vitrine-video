package com.vitrinevideo.delivery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.vitrinevideo.app.camera.CameraXSceneRecorder;
import com.vitrinevideo.app.camera.RecordingCountdown;
import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.app.player.VitrineMediaPlayer;

import java.io.File;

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

    private static final int PERMISSIONS_CODE = 42;
    private final Handler main = new Handler(Looper.getMainLooper());

    private LinearLayout root;
    private FrameLayout stage;
    private PreviewView previewView;
    private TextureView textureView;
    private TextView status;
    private Button mainButton;
    private Button acceptButton;
    private Button retakeButton;

    private CameraXSceneRecorder recorder;
    private RecordingCountdown countdown;
    private VitrineMediaPlayer player;
    private CapturedSceneTake currentTake;
    private int scene = 1;
    private int durationSec = 6;
    private boolean recordingNow;
    private boolean finishing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        scene = getIntent().getIntExtra(EXTRA_SCENE, 1);
        durationSec = getIntent().getIntExtra(EXTRA_DURATION_SEC, 0);
        if (scene < 1 || scene > 4 || durationSec <= 0) {
            finishWithError("Scène ou durée de capture invalide");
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
        else onCameraError("PERMISSIONS_DENIED", "Permissions caméra et micro requises");
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0B10"));
        int padding = dp(12);
        root.setPadding(padding, padding, padding, padding);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(14);
        status.setPadding(0, dp(8), 0, dp(8));
        root.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        stage = new FrameLayout(this);
        previewView = new PreviewView(this);
        textureView = new TextureView(this);
        textureView.setVisibility(View.GONE);
        stage.addView(previewView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        stage.addView(textureView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        mainButton = button("FILMER");
        acceptButton = button("ACCEPTER");
        retakeButton = button("REFAIRE");
        controls.addView(mainButton, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        controls.addView(acceptButton, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        controls.addView(retakeButton, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            androidx.core.graphics.Insets system = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            root.setPadding(dp(12) + system.left, dp(12) + system.top,
                    dp(12) + system.right, dp(12) + system.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
        showButtons(true, false, false);
        setStatus("Scène S" + scene + " — préparation de la caméra…");
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        return button;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void setStatus(String value) {
        main.post(() -> {
            if (status != null && !finishing) status.setText(value);
        });
    }

    private void showButtons(boolean mainVisible, boolean acceptVisible, boolean retakeVisible) {
        main.post(() -> {
            mainButton.setVisibility(mainVisible ? View.VISIBLE : View.GONE);
            acceptButton.setVisibility(acceptVisible ? View.VISIBLE : View.GONE);
            retakeButton.setVisibility(retakeVisible ? View.VISIBLE : View.GONE);
        });
    }

    private void init() {
        if (finishing) return;
        try {
            recorder = new CameraXSceneRecorder(this, this);
            player = new VitrineMediaPlayer(this);
            countdown = new RecordingCountdown(stage, () -> true);
            // Bind once. prepareScene() is also used by Retake and must not bind
            // a second CameraX provider/use-case set on the same PreviewView.
            recorder.bindPreview(previewView, this);
            prepareScene();
        } catch (Throwable error) {
            onCameraError("CAMERA_INIT_FAILED", error.getMessage());
        }
    }

    private void prepareScene() {
        if (finishing) return;
        if (recorder == null) {
            onCameraError("CAMERA_NOT_READY", "La caméra n'est pas initialisée.");
            return;
        }
        currentTake = null;
        recordingNow = false;
        previewView.setVisibility(View.VISIBLE);
        textureView.setVisibility(View.GONE);
        showButtons(true, false, false);
        mainButton.setText("FILMER S" + scene + " (" + durationSec + " s)");
        mainButton.setOnClickListener(view -> {
            if (finishing) return;
            if (recordingNow) {
                try { recorder.cancelActiveRecording(); }
                catch (Throwable error) { onCameraError("RECORDING_CANCEL_FAILED", error.getMessage()); }
                return;
            }
            if (countdown == null) {
                onCameraError("COUNTDOWN_UNAVAILABLE", "Le compte à rebours est indisponible.");
                return;
            }
            try {
                countdown.start(() -> {
                    if (!hasPermissions() || finishing) return kotlin.Unit.INSTANCE;
                    try {
                        File directory = new File(getFilesDir(), "captures");
                        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory()) {
                            throw new Exception("Impossible de créer le dossier de captures");
                        }
                        recordingNow = true;
                        recorder.startRecording(scene - 1, "S" + scene, durationSec, directory, this);
                        if (!finishing && recordingNow) {
                            mainButton.setText("ANNULER LA PRISE");
                            setStatus("Enregistrement de la scène S" + scene + "…");
                        }
                    } catch (Throwable error) {
                        recordingNow = false;
                        onCameraError("RECORDING_START_FAILED", error.getMessage());
                    }
                    return kotlin.Unit.INSTANCE;
                });
            } catch (Throwable error) {
                onCameraError("COUNTDOWN_FAILED", error.getMessage());
            }
        });
        setStatus("Scène S" + scene + " — durée cible " + durationSec + " s.");
    }

    @Override public void onCameraReady() {
        if (!finishing) setStatus("Caméra prête.");
    }

    @Override
    public void onCameraError(String code, String message) {
        recordingNow = false;
        String detail = (code == null || code.isEmpty() ? "CAMERA_ERROR" : code)
                + ": " + (message == null || message.isEmpty() ? "Erreur caméra" : message);
        Log.e("VitrineCapture", detail);
        main.post(() -> {
            if (finishing) return;
            Toast.makeText(this, detail, Toast.LENGTH_LONG).show();
            finishWithError(detail);
        });
    }

    @Override
    public void onRecordingTick(long elapsedMs, long targetMs) {
        if (!finishing) setStatus("● ON FILME  " + (elapsedMs / 1000.0) + " s / " + (targetMs / 1000.0) + " s");
    }

    @Override
    public void onRecordingAborted() {
        recordingNow = false;
        main.post(() -> {
            if (finishing) return;
            showButtons(true, false, false);
            mainButton.setText("FILMER À NOUVEAU");
            setStatus("Prise annulée — tu peux refilmer.");
        });
    }

    @Override
    public void onRecordingFinished(CapturedSceneTake take) {
        recordingNow = false;
        if (take == null) {
            onCameraError("EMPTY_CAPTURE", "Aucune prise valide n'a été produite.");
            return;
        }
        currentTake = take;
        main.post(() -> {
            if (finishing) return;
            try { showReview(take); }
            catch (Throwable error) {
                Log.e("VitrineCapture", "Unable to show recording review", error);
                setStatus("La prise est conservée. La relecture est indisponible.");
                showButtons(false, true, true);
            }
        });
    }

    private void showReview(CapturedSceneTake take) {
        if (finishing || take == null) return;
        currentTake = take;
        previewView.setVisibility(View.GONE);
        textureView.setVisibility(View.VISIBLE);
        showButtons(false, true, true);
        acceptButton.setText("ACCEPTER S" + scene);
        acceptButton.setOnClickListener(view -> {
            pausePlayer();
            finishWithTake(take);
        });
        retakeButton.setOnClickListener(view -> {
            pausePlayer();
            prepareScene();
        });
        setStatus("Relecture de S" + scene + " — garde-la ou refais-la.");
        try {
            if (player == null) throw new Exception("Lecteur non initialisé");
            player.playFile(new File(take.getFilePath()), textureView, true, true,
                    new VitrineMediaPlayer.Listener() {
                        @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
                        @Override public void onPlaybackError(String message) {
                            Log.e("VitrinePlayback", "Playback error: " + message);
                            setStatus("Lecture impossible : " + message + " — la prise est conservée.");
                        }
                    });
        } catch (Throwable error) {
            // A valid take must remain acceptable/retakeable if ExoPlayer cannot
            // initialize on this device; never turn that into a process crash.
            Log.e("VitrinePlayback", "Unable to start recording review", error);
            setStatus("La prise est conservée. La lecture est indisponible ; Accepter ou Refaire reste disponible.");
        }
    }

    private void pausePlayer() {
        if (player == null) return;
        try { player.pause(); }
        catch (Throwable error) { Log.w("VitrinePlayback", "Unable to pause player", error); }
    }

    private void finishWithTake(CapturedSceneTake take) {
        if (finishing) return;
        try {
            Intent result = new Intent()
                    .putExtra(EXTRA_REQUEST_ID, getIntent().getStringExtra(EXTRA_REQUEST_ID))
                    .putExtra(EXTRA_CREATION_ID, getIntent().getStringExtra(EXTRA_CREATION_ID))
                    .putExtra(EXTRA_SCENE, scene)
                    .putExtra(EXTRA_SCENE_ID, take.getSceneId())
                    .putExtra(EXTRA_FILE_PATH, take.getFilePath())
                    .putExtra(EXTRA_DURATION_US, take.getDurationUs())
                    .putExtra(EXTRA_WIDTH, take.getWidth())
                    .putExtra(EXTRA_HEIGHT, take.getHeight())
                    .putExtra(EXTRA_ROTATION, take.getRotation())
                    .putExtra(EXTRA_AUDIO, take.getAudioPresent())
                    .putExtra(EXTRA_SHA256, take.getSha256())
                    .putExtra(EXTRA_RECORDED_AT, take.getRecordedAtEpochMs());
            finishing = true;
            setResult(RESULT_OK, result);
            finish();
        } catch (Throwable error) {
            Log.e("VitrineCapture", "Unable to return capture metadata", error);
            finishWithError("CAPTURE_RESULT_FAILED: " + error.getMessage());
        }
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
        try {
            if (countdown != null && countdown.isRunning()) countdown.cancel();
        } catch (Throwable error) { Log.w("VitrineCapture", "Unable to cancel countdown", error); }
        try {
            if (recordingNow && recorder != null) recorder.cancelActiveRecording();
        } catch (Throwable error) { Log.w("VitrineCapture", "Unable to cancel recording", error); }
        finishWithError("Capture annulée");
    }

    @Override
    protected void onDestroy() {
        finishing = true;
        try { if (countdown != null) countdown.cancel(); }
        catch (Throwable error) { Log.w("VitrineCapture", "Countdown cleanup failed", error); }
        try { if (recorder != null) recorder.unbind(); }
        catch (Throwable error) { Log.w("VitrineCapture", "Camera cleanup failed", error); }
        try { if (player != null) player.release(); }
        catch (Throwable error) { Log.w("VitrinePlayback", "Player cleanup failed", error); }
        super.onDestroy();
    }
}
