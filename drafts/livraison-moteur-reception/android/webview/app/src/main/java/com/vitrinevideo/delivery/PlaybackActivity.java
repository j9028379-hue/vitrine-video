package com.vitrinevideo.delivery;

import android.graphics.Color;
import android.os.Bundle;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vitrinevideo.app.player.VitrineMediaPlayer;

import java.io.File;

/** Native MP4 playback surface for the explicit native playback bridge operation. */
public final class PlaybackActivity extends AppCompatActivity {
    public static final String EXTRA_FILE_PATH = "filePath";
    private VitrineMediaPlayer player;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String path = getIntent().getStringExtra(EXTRA_FILE_PATH);
        File file = path == null ? null : new File(path);
        if (file == null || !file.isFile()) {
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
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
        toggle.setOnClickListener(view -> player.togglePlayPause());
        Button replay = new Button(this);
        replay.setText("SON");
        replay.setOnClickListener(view -> player.replayWithSound());
        Button close = new Button(this);
        close.setText("FERMER");
        close.setOnClickListener(view -> finish());
        controls.addView(toggle);
        controls.addView(replay);
        controls.addView(close);
        root.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);

        player = new VitrineMediaPlayer(this);
        player.playFile(file, texture, true, true, new VitrineMediaPlayer.Listener() {
            @Override public void onProgress(long positionMs, long durationMs, boolean playing) { }
            @Override public void onPlaybackError(String message) { status.setText("Lecture impossible : " + message); }
        });
    }

    @Override
    protected void onPause() {
        if (player != null) player.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (player != null) player.release();
        super.onDestroy();
    }
}
