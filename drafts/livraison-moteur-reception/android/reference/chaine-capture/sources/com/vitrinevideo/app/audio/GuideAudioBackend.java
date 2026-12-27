package com.vitrinevideo.app.audio;

import androidx.media3.extractor.text.ttml.TtmlNode;
import kotlin.Metadata;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\bf\u0018\u00002\u00020\u0001:\u0001\u0016J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH&J\b\u0010\n\u001a\u00020\u0003H&J\b\u0010\u000b\u001a\u00020\u0003H&J\u0010\u0010\f\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\u0007H&J\b\u0010\u000e\u001a\u00020\u0007H&J\u0010\u0010\u000f\u001a\u00020\u00032\u0006\u0010\u0010\u001a\u00020\u0011H&J\b\u0010\u0012\u001a\u00020\u0013H&J\b\u0010\u0014\u001a\u00020\u0003H&J\b\u0010\u0015\u001a\u00020\u0003H&¨\u0006\u0017"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioBackend;", "", "setCallbacks", "", "callbacks", "Lcom/vitrinevideo/app/audio/GuideAudioBackend$Callbacks;", "loadAsset", "", "assetPath", "", TtmlNode.START, "pause", "seekTo", "positionMs", "currentPositionMs", "setVolume", "volume", "", "requestAudioFocus", "", "abandonAudioFocus", "releasePlayer", "Callbacks", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public interface GuideAudioBackend {

    /* compiled from: GuideAudioPlayer.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\u0010\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u0006H&J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH&¨\u0006\n"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioBackend$Callbacks;", "", "onCompletion", "", "onError", "message", "", "onAudioFocusChange", "focusChange", "", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public interface Callbacks {
        void onAudioFocusChange(int focusChange);

        void onCompletion();

        void onError(String message);
    }

    void abandonAudioFocus();

    long currentPositionMs();

    long loadAsset(String assetPath);

    void pause();

    void releasePlayer();

    boolean requestAudioFocus();

    void seekTo(long positionMs);

    void setCallbacks(Callbacks callbacks);

    void setVolume(float volume);

    void start();
}
