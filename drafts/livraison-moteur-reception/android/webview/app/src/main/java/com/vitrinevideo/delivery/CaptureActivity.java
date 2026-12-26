package com.vitrinevideo.delivery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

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
        else finishWithError("Permissions caméra et micro requises");
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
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
        showButtons(true, false, false);
        setStatus("Scène S" + scene + " — préparation de la caméra…");
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        return button;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void setStatus(String value) { main.post(() -> status.setText(value)); }

    private void showButtons(boolean mainVisible, boolean acceptVisible, boolean retakeVisible) {
        main.post(() -> {
            mainButton.setVisibility(mainVisible ? View.VISIBLE : View.GONE);
            acceptButton.setVisibility(acceptVisible ? View.VISIBLE : View.GONE);
            retakeButton.setVisibility(retakeVisible ? View.VISIBLE : View.GONE);
        });
    }

    private void init() {
        if (finishing) return;
        recorder = new CameraXSceneRecorder(this, this);
        player = new VitrineMediaPlayer(this);
        countdown = new RecordingCountdown(stage, () -> true);
        recorder.bindPreview(previewView, this);
        prepareScene();
    }

    private void prepareScene() {
        currentTake = null;
        recordingNow = false;
        previewView.setVisibility(View.VISIBLE);
        textureView.setVisibility(View.GONE);
        recorder.bindPreview(previewView, this);
        showButtons(true, false, false);
        mainButton.setText("FILMER S" + scene + " (" + durationSec + " s)");
        mainButton.setOnClickListener(view -> {
            if (recordingNow) {
                recorder.cancelActiveRecording();
                return;
            }
            countdown.start(() -> {
                if (!hasPermissions() || finishing) return kotlin.Unit.INSTANCE;
                File directory = new File(getFilesDir(), "captures");
                if (!directory.exists()) directory.mkdirs();
                recorder.startRecording(scene - 1, "S" + scene, durationSec, directory, this);
                recordingNow = true;
                mainButton.setText("ANNULER LA PRISE");
                return kotlin.Unit.INSTANCE;
            });
        });
        setStatus("Scène S" + scene + " — durée cible " + durationSec + " s.");
    }

    @Override public void onCameraReady() { setStatus("Caméra prête."); }

    @Override
    public void onCameraError(String code, String message) {
        recordingNow = false;
        finishWithError(code + ": " + message);
    }

    @Override
    public void onRecordingTick(long elapsedMs, long targetMs) {
        setStatus("● ON FILME  " + (elapsedMs / 1000.0) + " s / " + (targetMs / 1000.0) + " s");
    }

    @Override
    public void onRecordingAborted() {
        recordingNow = false;
        showButtons(true, false, false);
        mainButton.setText("FILMER À NOUVEAU");
        setStatus("Prise annulée — tu peux refilmer.");
    }

    @Override
    public void onRecordingFinished(CapturedSceneTake take) {
        recordingNow = false;
        currentTake = take;
        main.post(() -> showReview(take));
    }

    private void showReview(CapturedSceneTake take) {
        if (finishing) return;
        previewView.setVisibility(View.GONE);
        textureView.setVisibility(View.VISIBLE);
        player.playFile(new File(take.getFilePath()), textureView, true, true,
                new VitrineMediaPlayer.Listener() {
                    @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
                    @Override public void onPlaybackError(String message) { setStatus("Erreur de lecture : " + message); }
                });
        showButtons(false, true, true);
        acceptButton.setText("ACCEPTER S" + scene);
        acceptButton.setOnClickListener(view -> {
            player.pause();
            finishWithTake(take);
        });
        retakeButton.setOnClickListener(view -> {
            player.pause();
            prepareScene();
        });
        setStatus("Relecture de S" + scene + " — garde-la ou refais-la.");
    }

    private void finishWithTake(CapturedSceneTake take) {
        if (finishing) return;
        finishing = true;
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
        setResult(RESULT_OK, result);
        finish();
    }

    private void finishWithError(String message) {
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
        if (countdown != null && countdown.getRunning()) countdown.cancel();
        if (recordingNow && recorder != null) recorder.cancelActiveRecording();
        finishWithError("Capture annulée");
    }

    @Override
    protected void onDestroy() {
        finishing = true;
        if (countdown != null) countdown.cancel();
        if (recorder != null) recorder.unbind();
        if (player != null) player.release();
        super.onDestroy();
    }
}
