package com.vitrinevideo.app.audio;

import android.content.Context;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\b\u0018\u00002\u00020\u0001B#\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005¢\u0006\u0004\b\b\u0010\tJ\u000e\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u000eJ\u0006\u0010\u000f\u001a\u00020\u0006J\u0006\u0010\u0010\u001a\u00020\u0006J\u0006\u0010\u0011\u001a\u00020\u0006J\u000e\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u0014J\u000e\u0010\u0015\u001a\u00020\u00062\u0006\u0010\u0016\u001a\u00020\u0014J\u0006\u0010\u0017\u001a\u00020\u0006J\u0006\u0010\u0018\u001a\u00020\u0007J\u0006\u0010\u0019\u001a\u00020\u0007J\u0006\u0010\u001a\u001a\u00020\u0007J\u0006\u0010\u001b\u001a\u00020\u0007R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioPlayer;", "", "context", "Landroid/content/Context;", "onStateChanged", "Lkotlin/Function1;", "Lcom/vitrinevideo/app/audio/GuideAudioState;", "", "<init>", "(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)V", "controller", "Lcom/vitrinevideo/app/audio/GuideAudioController;", "prepare", "rawAssetPath", "", "play", "pause", "togglePlayPause", "seekTo", "positionMs", "", "seekBy", "deltaMs", "currentState", "onHostPause", "onHostResume", "stopAndReset", "release", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GuideAudioPlayer {
    private final GuideAudioController controller;

    public GuideAudioPlayer(Context context, Function1<? super GuideAudioState, Unit> onStateChanged) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(onStateChanged, "onStateChanged");
        this.controller = new GuideAudioController(new AndroidMediaPlayerGuideBackend(context), new MainLooperGuideAudioTicker(null, 1, null), onStateChanged);
    }

    public final GuideAudioState prepare(String rawAssetPath) {
        Intrinsics.checkNotNullParameter(rawAssetPath, "rawAssetPath");
        return this.controller.prepare(rawAssetPath);
    }

    public final GuideAudioState play() {
        return this.controller.play();
    }

    public final GuideAudioState pause() {
        return this.controller.pause();
    }

    public final GuideAudioState togglePlayPause() {
        return this.controller.togglePlayPause();
    }

    public final GuideAudioState seekTo(long positionMs) {
        return this.controller.seekTo(positionMs);
    }

    public final GuideAudioState seekBy(long deltaMs) {
        return this.controller.seekBy(deltaMs);
    }

    public final GuideAudioState currentState() {
        return this.controller.currentState();
    }

    public final void onHostPause() {
        this.controller.onHostPause();
    }

    public final void onHostResume() {
        this.controller.onHostResume();
    }

    public final void stopAndReset() {
        this.controller.stopAndReset();
    }

    public final void release() {
        this.controller.release();
    }
}
