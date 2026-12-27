package com.vitrinevideo.preuve;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.TextureView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.vitrinevideo.app.camera.CameraXSceneRecorder;
import com.vitrinevideo.app.camera.RecordingCountdown;
import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.app.player.VitrineMediaPlayer;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderListener;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.api.RenderProgress;
import com.vitrinevideo.engine.api.VitrineRenderEngine;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.capture.SceneRecordingStatus;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * PREUVE D'INTÉGRATION — n'utilise QUE le dossier LIVRAISON-MOTEUR :
 *   vitrine-engine.jar            (le moteur, gelé)
 *   vitrine-capture-chain.jar     (caméra + compte à rebours + lecteur, compilés)
 *   assets (via ../assets-runtime): pack RESTAURATION-T1 (musique CHIFFRÉE) + coffres + shaders + config
 *
 * Déroulé : permissions → preview → [compte à rebours → FILMER → relecture → ACCEPTER/REFAIRE] ×4
 * → renderZipPackage(...) sur thread de travail → progression (8 étapes) → lecture du MP4 final.
 *
 * Toutes les signatures utilisées ci-dessous sont extraites du bytecode par javap [OBS].
 */
public class ProofActivity extends AppCompatActivity implements CameraXSceneRecorder.Callback {

    private static final String TAG = "VitrinePreuve";
    private static final String TEMPLATE_ID = "RESTAURATION-T1";
    private static final String TEMPLATE_VERSION = "1.0.0";                 // catalogue/catalogue.json [OBS]
    private static final String ASSET_PACK = "packages/RESTAURATION-T1-1.0.0.zip";
    // Durées par scène — capture-guide/ecrans.json du pack [OBS]
    private static final int[] SCENE_DURATIONS = {6, 8, 7, 9};
    private static final int PERMISSIONS_CODE = 42;

    private final Handler main = new Handler(Looper.getMainLooper());

    // UI (construite en code — la preuve n'a pas de layout XML)
    private FrameLayout stage;
    private PreviewView previewView;
    private TextureView textureView;
    private TextView status;
    private Button mainBtn, acceptBtn, retakeBtn;

    // Chaîne de capture (vitrine-capture-chain.jar) et moteur (vitrine-engine.jar)
    private CameraXSceneRecorder recorder;
    private RecordingCountdown countdown;
    private VitrineMediaPlayer player;
    private VitrineRenderEngine engine;

    private int scene = 0;                 // 0..3
    private boolean recordingNow = false;
    private boolean engineReady = false;
    private final CapturedSceneTake[] takes = new CapturedSceneTake[4];

    // ============================================================
    // Cycle de vie
    // ============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        if (hasPermissions()) {
            init();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                    PERMISSIONS_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == PERMISSIONS_CODE && hasPermissions()) {
            init();
        } else if (code == PERMISSIONS_CODE) {
            setStatus("Permissions caméra et micro requises. Relance l'app.");
        }
    }

    @Override
    protected void onDestroy() {
        if (recorder != null) recorder.unbind();
        if (player != null) player.release();
        super.onDestroy();
    }

    private boolean hasPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    // ============================================================
    // UI minimale (programmatique)
    // ============================================================

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0B10"));
        root.setPadding(dp(12), dp(12), dp(12), dp(12));

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(14);
        status.setPadding(0, dp(8), 0, dp(8));
        root.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        stage = new FrameLayout(this);
        previewView = new PreviewView(this);
        textureView = new TextureView(this);
        textureView.setVisibility(android.view.View.GONE);
        stage.addView(previewView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        stage.addView(textureView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(stage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        mainBtn = button("…");
        acceptBtn = button("ACCEPTER");
        retakeBtn = button("REFAIRE");
        controls.addView(mainBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        controls.addView(acceptBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        controls.addView(retakeBtn, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        setStatus("Preuve moteur Vitrine — pack " + TEMPLATE_ID + " (musique chiffrée). En attente des permissions…");
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(null);
        return b;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void setStatus(String s) { main.post(() -> status.setText(s)); Log.d(TAG, s); }

    private void showButtons(boolean mainB, boolean accept, boolean retake) {
        main.post(() -> {
            mainBtn.setVisibility(mainB ? android.view.View.VISIBLE : android.view.View.GONE);
            acceptBtn.setVisibility(accept ? android.view.View.VISIBLE : android.view.View.GONE);
            retakeBtn.setVisibility(retake ? android.view.View.VISIBLE : android.view.View.GONE);
        });
    }

    // ============================================================
    // Init chaîne de capture (jar livré) — réglages observés dans le code d'origine
    // ============================================================

    private void init() {
        recorder = new CameraXSceneRecorder(this, this);
        player = new VitrineMediaPlayer(this);
        engine = new VitrineRenderEngine(this, new EngineConfig());   // défauts = sentinelles [OBS]
        countdown = new RecordingCountdown(stage, () -> true);        // préuve en français
        engineReady = true;
        startScene(0);
    }

    private File capturesDir() { return new File(getFilesDir(), "captures"); }

    private void startScene(int index) {
        scene = index;
        main.post(() -> {
            textureView.setVisibility(android.view.View.GONE);
            previewView.setVisibility(android.view.View.VISIBLE);
        });
        setStatus("Scène S" + (index + 1) + "/4 — durée cible " + SCENE_DURATIONS[index] + " s. "
                + "Filme le plat / la préparation, tu peux parler pendant le tournage.");
        // bindPreview par scène — même comportement que l'adaptateur d'origine [OBS bindCameraPreview]
        recorder.bindPreview(previewView, this);
        showButtons(true, false, false);
        main.post(() -> mainBtn.setText("FILMER S" + (index + 1) + " (" + SCENE_DURATIONS[index] + " s)"));
        mainBtn.setOnClickListener(v -> {
            if (recordingNow) {
                recorder.cancelActiveRecording();
                return;
            }
            // Compte à rebours 3-2-1 (700 ms/étape, hors prise [OBS]) puis enregistrement
            countdown.start(() -> {
                recorder.startRecording(scene, "S" + (scene + 1), SCENE_DURATIONS[scene],
                        capturesDir(), this);
                recordingNow = true;
                main.post(() -> mainBtn.setText("ANNULER LA PRISE"));
                return kotlin.Unit.INSTANCE;
            });
        });
    }

    // ============================================================
    // Callbacks caméra (interface livrée — 5 méthodes [OBS])
    // ============================================================

    @Override public void onCameraReady() { setStatus("Caméra prête."); }

    @Override
    public void onCameraError(String code, String message) {
        recordingNow = false;
        showButtons(true, false, false);
        setStatus("ERREUR CAMÉRA [" + code + "] " + message);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRecordingTick(long elapsedMs, long targetMs) {
        setStatus("● ON FILME  " + (elapsedMs / 1000.0) + " s / " + (targetMs / 1000.0) + " s");
    }

    @Override
    public void onRecordingAborted() {
        recordingNow = false;
        showButtons(true, false, false);
        setStatus("Prise annulée — tu peux refilmer.");
    }

    @Override
    public void onRecordingFinished(CapturedSceneTake take) {
        // La prise arrive déjà VALIDÉE : sha256 + sonde vidéo + validation de durée [OBS chaîne livrée]
        recordingNow = false;
        takes[scene] = take;
        Log.d(TAG, "Prise S" + (scene + 1) + " : " + take.getWidth() + "x" + take.getHeight()
                + " rot=" + take.getRotation() + " audio=" + take.getAudioPresent()
                + " dur=" + (take.getDurationUs() / 1_000_000.0) + "s sha256=" + take.getSha256());
        showReview(take);
    }

    // ============================================================
    // Relecture + ACCEPTER / REFAIRE (VitrineMediaPlayer [OBS])
    // ============================================================

    private void showReview(CapturedSceneTake take) {
        main.post(() -> {
            previewView.setVisibility(android.view.View.GONE);
            textureView.setVisibility(android.view.View.VISIBLE);
        });
        setStatus("Relecture de S" + (scene + 1) + " — garde-la ou refais-la.");
        player.playFile(new File(take.getFilePath()), textureView, true, true,
                new VitrineMediaPlayer.Listener() {
                    @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
                    @Override public void onPlaybackError(String message) {
                        setStatus("Erreur de lecture : " + message);
                    }
                });
        showButtons(false, true, true);
        main.post(() -> acceptBtn.setText("ACCEPTER S" + (scene + 1)));
        acceptBtn.setOnClickListener(v -> {
            player.pause();
            if (scene < 3) {
                startScene(scene + 1);
            } else {
                startMontage();
            }
        });
        retakeBtn.setOnClickListener(v -> {
            player.pause();
            startScene(scene);
        });
    }

    // ============================================================
    // MONTAGE — renderZipPackage (signature [OBS javap]), thread de travail
    // ============================================================

    private void startMontage() {
        recorder.unbind();
        showButtons(false, false, false);
        setStatus("Montage : copie du pack + préparation…");

        try {
            File packFile = copyAssetPack();
            List<SceneCaptureDescriptor> captures = new ArrayList<>();
            String sessionId = "preuve-" + UUID.randomUUID();          // format original [?] — le moteur ne contraint pas
            for (int i = 0; i < 4; i++) captures.add(toDescriptor(sessionId, takes[i]));

            Map<String, String> responses = demoResponses();
            List<Integer> visitedScreens = new ArrayList<>();
            for (int i = 0; i < 4; i++) visitedScreens.add(i);

            File packageStorageRoot = new File(getFilesDir(), "packages");       // dépôt des ressources du pack
            File outputDir = new File(getFilesDir(), "preuve-render"); outputDir.mkdirs();
            File rotationDbFile = new File(getFilesDir(), "vitrine_music_rotation.db"); // nom d'origine [OBS bytecode]

            setStatus("Rendu en cours — 8 étapes (PREFLIGHT → … → FINALIZE)…");
            new Thread(() -> {
                try {
                    RenderOutcome outcome = engine.renderZipPackage(
                            packFile, packageStorageRoot, sessionId, responses, captures,
                            outputDir, rotationDbFile, visitedScreens, renderListener);
                    // Les callbacks UI passent par renderListener ; ce log trace juste la fin d'appel.
                    Log.d(TAG, "renderZipPackage terminé : " + outcome);
                } catch (Throwable t) {
                    Log.e(TAG, "Exception moteur", t);
                    setStatus("EXCEPTION MOTEUR : " + t);
                }
            }, "vitrine-render").start();
        } catch (Exception e) {
            setStatus("PRÉPARATION IMPOSSIBLE : " + e);
        }
    }

    private final RenderListener renderListener = new RenderListener() {
        @Override public void onProgress(RenderProgress progress) {
            // RenderStage + percent + message [OBS getters]
            setStatus("RENDU  " + progress.getStage() + "  " + progress.getPercent() + "%  " + progress.getMessage());
        }
        @Override public void onCompleted(RenderOutcome.Success success) {
            // RenderResult getters [OBS javap]
            String path = success.getResult().getOutputPath();
            String sha = success.getResult().getSha256();
            String credit = success.getResult().getMusicCredit();
            String runId = success.getResult().getRunId();
            setStatus("VIDÉO PRÊTE ✅  run=" + runId + "  musique=" + credit
                    + "\nFichier : " + path + "\nSHA-256 : " + sha);
            playFinal(new File(path));
        }
        @Override public void onFailed(RenderOutcome.Failure failure) {
            // RenderError getters [OBS javap]
            setStatus("ÉCHEC ❌  code=" + failure.getError().getCode()
                    + "  étape=" + failure.getError().getStage()
                    + "\n" + failure.getError().getMessage()
                    + "\nCause : " + failure.getError().getCauseClass());
        }
    };

    private void playFinal(File mp4) {
        main.post(() -> {
            previewView.setVisibility(android.view.View.GONE);
            textureView.setVisibility(android.view.View.VISIBLE);
        });
        player.playFile(mp4, textureView, true, true, new VitrineMediaPlayer.Listener() {
            @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
            @Override public void onPlaybackError(String message) { setStatus("Erreur de lecture : " + message); }
        });
    }

    // ============================================================
    // Données d'entrée (valeurs de démonstration — clés obligatoires du pack [OBS])
    // ============================================================

    private Map<String, String> demoResponses() {
        Map<String, String> r = new HashMap<>();
        r.put("nom", "Chez Maman Aïcha");
        r.put("produit", "Poisson braisé + attiéké");
        r.put("prix", "3 500 FCFA");
        r.put("whatsapp", "+229 97 00 00 00");
        r.put("quartier", "Cotonou, Fidjrossè");
        r.put("accroche", "Frais du jour, préparé à la commande.");
        return r;
    }

    /** Mapping CapturedSceneTake → SceneCaptureDescriptor — 14 paramètres [OBS javap]. */
    private SceneCaptureDescriptor toDescriptor(String sessionId, CapturedSceneTake take) {
        return new SceneCaptureDescriptor(
                sessionId,
                TEMPLATE_ID,
                TEMPLATE_VERSION,
                take.getSceneId(),
                take.getFilePath(),
                take.getDurationUs(),
                take.getWidth(),
                take.getHeight(),
                take.getRotation(),
                take.getAudioPresent(),
                take.getSha256(),
                SceneRecordingStatus.COMPLETED,
                true,                       // validatedByMerchant — revue acceptée
                take.getRecordedAtEpochMs());
    }

    /** Copie le zip du pack depuis assets vers un File lisible (le moteur travaille sur des File). */
    private File copyAssetPack() throws Exception {
        File packagesRoot = new File(getFilesDir(), "packages");
        packagesRoot.mkdirs();
        File out = new File(packagesRoot, "RESTAURATION-T1-1.0.0.zip");
        if (out.exists() && out.length() > 0) return out;
        try (InputStream in = getAssets().open(ASSET_PACK);
             OutputStream os = new FileOutputStream(out)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        }
        return out;
    }
}
