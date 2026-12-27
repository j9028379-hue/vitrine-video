package com.vitrinevideo.app.audio;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import androidx.media3.common.MimeTypes;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.app.MainActivity$$ExternalSyntheticApiModelOutline0;
import com.vitrinevideo.app.audio.GuideAudioBackend;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0010\u0010\u0016\u001a\u00020\r2\u0006\u0010\u0017\u001a\u00020\u0018H\u0016J\b\u0010\u0019\u001a\u00020\u0015H\u0016J\b\u0010\u001a\u001a\u00020\u0015H\u0016J\u0010\u0010\u001b\u001a\u00020\u00152\u0006\u0010\u001c\u001a\u00020\rH\u0016J\b\u0010\u001d\u001a\u00020\rH\u0016J\u0010\u0010\u001e\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020 H\u0016J\b\u0010!\u001a\u00020\"H\u0016J\b\u0010#\u001a\u00020\u0015H\u0016J\b\u0010$\u001a\u00020\u0015H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/vitrinevideo/app/audio/AndroidMediaPlayerGuideBackend;", "Lcom/vitrinevideo/app/audio/GuideAudioBackend;", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "audioManager", "Landroid/media/AudioManager;", "mediaPlayer", "Landroid/media/MediaPlayer;", "callbacks", "Lcom/vitrinevideo/app/audio/GuideAudioBackend$Callbacks;", "generation", "", "focusRequest", "Landroid/media/AudioFocusRequest;", "cachedAssetFile", "Ljava/io/File;", "focusListener", "Landroid/media/AudioManager$OnAudioFocusChangeListener;", "setCallbacks", "", "loadAsset", "assetPath", "", TtmlNode.START, "pause", "seekTo", "positionMs", "currentPositionMs", "setVolume", "volume", "", "requestAudioFocus", "", "abandonAudioFocus", "releasePlayer", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AndroidMediaPlayerGuideBackend implements GuideAudioBackend {
    private final AudioManager audioManager;
    private File cachedAssetFile;
    private GuideAudioBackend.Callbacks callbacks;
    private final Context context;
    private final AudioManager.OnAudioFocusChangeListener focusListener;
    private AudioFocusRequest focusRequest;
    private long generation;
    private MediaPlayer mediaPlayer;

    public AndroidMediaPlayerGuideBackend(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        Object systemService = context.getSystemService(MimeTypes.BASE_TYPE_AUDIO);
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        this.audioManager = (AudioManager) systemService;
        this.focusListener = new AudioManager.OnAudioFocusChangeListener() { // from class: com.vitrinevideo.app.audio.AndroidMediaPlayerGuideBackend$$ExternalSyntheticLambda9
            @Override // android.media.AudioManager.OnAudioFocusChangeListener
            public final void onAudioFocusChange(int i) {
                AndroidMediaPlayerGuideBackend.focusListener$lambda$0(this.f$0, i);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void focusListener$lambda$0(AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend, int i) {
        GuideAudioBackend.Callbacks callbacks = androidMediaPlayerGuideBackend.callbacks;
        if (callbacks != null) {
            callbacks.onAudioFocusChange(i);
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void setCallbacks(GuideAudioBackend.Callbacks callbacks) {
        Intrinsics.checkNotNullParameter(callbacks, "callbacks");
        this.callbacks = callbacks;
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public long loadAsset(String assetPath) throws IllegalArgumentException {
        FileOutputStream fileOutputStreamOpen;
        Intrinsics.checkNotNullParameter(assetPath, "assetPath");
        releasePlayer();
        final long j = this.generation + 1;
        this.generation = j;
        MediaPlayer mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(1).build());
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.vitrinevideo.app.audio.AndroidMediaPlayerGuideBackend$$ExternalSyntheticLambda10
            @Override // android.media.MediaPlayer.OnCompletionListener
            public final void onCompletion(MediaPlayer mediaPlayer2) {
                AndroidMediaPlayerGuideBackend.loadAsset$lambda$3$lambda$1(j, this, mediaPlayer2);
            }
        });
        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.vitrinevideo.app.audio.AndroidMediaPlayerGuideBackend$$ExternalSyntheticLambda8
            @Override // android.media.MediaPlayer.OnErrorListener
            public final boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                return AndroidMediaPlayerGuideBackend.loadAsset$lambda$3$lambda$2(j, this, mediaPlayer2, i, i2);
            }
        });
        try {
            try {
                fileOutputStreamOpen = this.context.getAssets().openFd(assetPath);
            } catch (Throwable th) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    mediaPlayer.release();
                    Result.m792constructorimpl(Unit.INSTANCE);
                } catch (Throwable th2) {
                    Result.Companion companion2 = Result.INSTANCE;
                    Result.m792constructorimpl(ResultKt.createFailure(th2));
                }
                throw th;
            }
        } catch (FileNotFoundException unused) {
            File file = new File(this.context.getCacheDir(), "guide_audio_cache");
            file.mkdirs();
            File file2 = new File(file, StringsKt.substringAfterLast$default(assetPath, '/', (String) null, 2, (Object) null));
            fileOutputStreamOpen = this.context.getAssets().open(assetPath);
            try {
                InputStream inputStream = fileOutputStreamOpen;
                fileOutputStreamOpen = new FileOutputStream(file2);
                try {
                    Intrinsics.checkNotNull(inputStream);
                    ByteStreamsKt.copyTo$default(inputStream, fileOutputStreamOpen, 0, 2, null);
                    CloseableKt.closeFinally(fileOutputStreamOpen, null);
                    CloseableKt.closeFinally(fileOutputStreamOpen, null);
                    this.cachedAssetFile = file2;
                    mediaPlayer.setDataSource(file2.getAbsolutePath());
                } finally {
                }
            } finally {
            }
        }
        try {
            AssetFileDescriptor assetFileDescriptor = fileOutputStreamOpen;
            mediaPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getLength());
            Unit unit = Unit.INSTANCE;
            CloseableKt.closeFinally(fileOutputStreamOpen, null);
            mediaPlayer.prepare();
            this.mediaPlayer = mediaPlayer;
            return RangesKt.coerceAtLeast(mediaPlayer.getDuration(), 0L);
        } finally {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void loadAsset$lambda$3$lambda$1(long j, AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend, MediaPlayer mediaPlayer) {
        GuideAudioBackend.Callbacks callbacks;
        if (j != androidMediaPlayerGuideBackend.generation || (callbacks = androidMediaPlayerGuideBackend.callbacks) == null) {
            return;
        }
        callbacks.onCompletion();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean loadAsset$lambda$3$lambda$2(long j, AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend, MediaPlayer mediaPlayer, int i, int i2) {
        GuideAudioBackend.Callbacks callbacks;
        if (j != androidMediaPlayerGuideBackend.generation || (callbacks = androidMediaPlayerGuideBackend.callbacks) == null) {
            return true;
        }
        callbacks.onError("Guide audio playback error (" + i + "/" + i2 + ")");
        return true;
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void start() throws IllegalStateException {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer == null || mediaPlayer.isPlaying()) {
            return;
        }
        mediaPlayer.start();
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void pause() throws IllegalStateException {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
            return;
        }
        mediaPlayer.pause();
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void seekTo(long positionMs) throws IllegalStateException {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer == null) {
            return;
        }
        int iCoerceAtLeast = RangesKt.coerceAtLeast((int) positionMs, 0);
        if (Build.VERSION.SDK_INT >= 26) {
            mediaPlayer.seekTo(iCoerceAtLeast, 3);
        } else {
            mediaPlayer.seekTo(iCoerceAtLeast);
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public long currentPositionMs() {
        Object objM792constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend = this;
            objM792constructorimpl = Result.m792constructorimpl(Long.valueOf(this.mediaPlayer != null ? r2.getCurrentPosition() : 0L));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = 0L;
        }
        return ((Number) objM792constructorimpl).longValue();
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void setVolume(float volume) {
        Unit unit;
        float fCoerceIn = RangesKt.coerceIn(volume, 0.0f, 1.0f);
        try {
            Result.Companion companion = Result.INSTANCE;
            AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend = this;
            MediaPlayer mediaPlayer = this.mediaPlayer;
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(fCoerceIn, fCoerceIn);
                unit = Unit.INSTANCE;
            } else {
                unit = null;
            }
            Result.m792constructorimpl(unit);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public boolean requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            AudioFocusRequest audioFocusRequestBuild = MainActivity$$ExternalSyntheticApiModelOutline0.m(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(1).build()).setAcceptsDelayedFocusGain(false).setOnAudioFocusChangeListener(this.focusListener).build();
            this.focusRequest = audioFocusRequestBuild;
            if (this.audioManager.requestAudioFocus(audioFocusRequestBuild) != 1) {
                return false;
            }
        } else if (this.audioManager.requestAudioFocus(this.focusListener, 3, 1) != 1) {
            return false;
        }
        return true;
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            AudioFocusRequest audioFocusRequest = this.focusRequest;
            if (audioFocusRequest != null) {
                this.audioManager.abandonAudioFocusRequest(audioFocusRequest);
            }
            this.focusRequest = null;
            return;
        }
        this.audioManager.abandonAudioFocus(this.focusListener);
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend
    public void releasePlayer() {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        this.generation++;
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer != null) {
            try {
                Result.Companion companion = Result.INSTANCE;
                AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend = this;
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                Result.m792constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            try {
                Result.Companion companion3 = Result.INSTANCE;
                AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend2 = this;
                mediaPlayer.reset();
                Result.m792constructorimpl(Unit.INSTANCE);
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                Result.m792constructorimpl(ResultKt.createFailure(th2));
            }
            try {
                Result.Companion companion5 = Result.INSTANCE;
                AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend3 = this;
                mediaPlayer.release();
                objM792constructorimpl = Result.m792constructorimpl(Unit.INSTANCE);
            } catch (Throwable th3) {
                Result.Companion companion6 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th3));
            }
            Result.m791boximpl(objM792constructorimpl);
        }
        this.mediaPlayer = null;
        File file = this.cachedAssetFile;
        if (file != null) {
            try {
                Result.Companion companion7 = Result.INSTANCE;
                AndroidMediaPlayerGuideBackend androidMediaPlayerGuideBackend4 = this;
                objM792constructorimpl2 = Result.m792constructorimpl(Boolean.valueOf(file.delete()));
            } catch (Throwable th4) {
                Result.Companion companion8 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th4));
            }
            Result.m791boximpl(objM792constructorimpl2);
        }
        this.cachedAssetFile = null;
    }
}
