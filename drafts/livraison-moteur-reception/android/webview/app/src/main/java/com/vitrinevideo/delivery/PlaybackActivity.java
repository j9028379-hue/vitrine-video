package com.vitrinevideo.delivery;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.vitrinevideo.app.player.VitrineMediaPlayer;

import java.io.File;

/** Native MP4 playback surface for the explicit native playback bridge operation. */
public final class PlaybackActivity extends AppCompatActivity {
    public static final String EXTRA_FILE_PATH = "filePath";
    private LinearLayout root;
    private VitrineMediaPlayer player;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        String path = getIntent().getStringExtra(EXTRA_FILE_PATH);
        File file = path == null ? null : new File(path);
        if (file == null || !file.isFile()) {
            finish();
            return;
        }

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        TextureView texture = new TextureView(this);
        root.addView(texture, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setText("Lecture du MP4");
        root.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        Button toggle = new Button(this);
        toggle.setText("PAUSE / LIRE");
        toggle.setOnClickListener(view -> {
            if (player == null) return;
            try { player.togglePlayPause(); }
            catch (Throwable error) { Log.w("VitrinePlayback", "Toggle failed", error); }
        });
        Button replay = new Button(this);
        replay.setText("SON");
        replay.setOnClickListener(view -> {
            if (player == null) return;
            try { player.replayWithSound(); }
            catch (Throwable error) { Log.w("VitrinePlayback", "Replay failed", error); }
        });
        Button close = new Button(this);
        close.setText("FERMER");
        close.setOnClickListener(view -> finish());
        controls.addView(toggle);
        controls.addView(replay);
        controls.addView(close);
        root.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            androidx.core.graphics.Insets system = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            root.setPadding(system.left, system.top, system.right, system.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);

        try {
            player = new VitrineMediaPlayer(this);
            player.playFile(file, texture, true, true, new VitrineMediaPlayer.Listener() {
                @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
                @Override public void onPlaybackError(String message) {
                    Log.e("VitrinePlayback", "Playback error: " + message);
                    status.setText("Lecture impossible : " + message);
                }
            });
        } catch (Throwable error) {
            Log.e("VitrinePlayback", "Unable to start playback", error);
            status.setText("Lecture impossible : " + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()));
        }
    }

    @Override
    protected void onPause() {
        if (player != null) {
            try { player.pause(); }
            catch (Throwable error) { Log.w("VitrinePlayback", "Pause failed", error); }
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (player != null) {
            try { player.release(); }
            catch (Throwable error) { Log.w("VitrinePlayback", "Release failed", error); }
        }
        super.onDestroy();
    }
}
