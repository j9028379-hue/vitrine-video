package com.vitrinevideo.app.audio;

import com.vitrinevideo.app.audio.GuideAudioBackend;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.scheduling.WorkQueueKt;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u000b\n\u0002\u0010\b\n\u0002\b\b\u0018\u0000 .2\u00020\u0001:\u0001.B+\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007¢\u0006\u0004\b\n\u0010\u000bJ\u0006\u0010\u0012\u001a\u00020\bJ\u000e\u0010\u0013\u001a\u00020\b2\u0006\u0010\u0014\u001a\u00020\u0015J\u0006\u0010\u0016\u001a\u00020\bJ\u0006\u0010\u0017\u001a\u00020\bJ\u0006\u0010\u0018\u001a\u00020\bJ\u000e\u0010\u0019\u001a\u00020\b2\u0006\u0010\u001a\u001a\u00020\u001bJ\u000e\u0010\u001c\u001a\u00020\b2\u0006\u0010\u001d\u001a\u00020\u001bJ\u0006\u0010\u001e\u001a\u00020\tJ\u0006\u0010\u001f\u001a\u00020\tJ\u0006\u0010 \u001a\u00020\tJ\u0006\u0010!\u001a\u00020\tJ\b\u0010\"\u001a\u00020\tH\u0016J\u0010\u0010#\u001a\u00020\t2\u0006\u0010$\u001a\u00020\u0015H\u0016J\u0010\u0010%\u001a\u00020\t2\u0006\u0010&\u001a\u00020'H\u0016J\b\u0010(\u001a\u00020\tH\u0002J&\u0010)\u001a\u00020\t2\u0006\u0010*\u001a\u00020\u00102\b\b\u0002\u0010+\u001a\u00020\u00102\n\b\u0002\u0010,\u001a\u0004\u0018\u00010\u0015H\u0002J\b\u0010-\u001a\u00020\tH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006/"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioController;", "Lcom/vitrinevideo/app/audio/GuideAudioBackend$Callbacks;", "backend", "Lcom/vitrinevideo/app/audio/GuideAudioBackend;", "ticker", "Lcom/vitrinevideo/app/audio/GuideAudioTicker;", "onStateChanged", "Lkotlin/Function1;", "Lcom/vitrinevideo/app/audio/GuideAudioState;", "", "<init>", "(Lcom/vitrinevideo/app/audio/GuideAudioBackend;Lcom/vitrinevideo/app/audio/GuideAudioTicker;Lkotlin/jvm/functions/Function1;)V", "lock", "", "state", "resumeOnFocusGain", "", "released", "currentState", "prepare", "rawAssetPath", "", "play", "pause", "togglePlayPause", "seekTo", "targetMs", "", "seekBy", "deltaMs", "onHostPause", "onHostResume", "stopAndReset", "release", "onCompletion", "onError", "message", "onAudioFocusChange", "focusChange", "", "onTick", "stopInternal", "clearAsset", "emit", "error", "emitState", "Companion", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class GuideAudioController implements GuideAudioBackend.Callbacks {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String PREFIX_MOCKUP = "mockup/assets/audio/";
    private static final String PREFIX_RELATIVE = "assets/audio/";
    private static final long TICK_INTERVAL_MS = 150;
    private final GuideAudioBackend backend;
    private final Object lock;
    private final Function1<GuideAudioState, Unit> onStateChanged;
    private boolean released;
    private boolean resumeOnFocusGain;
    private GuideAudioState state;
    private final GuideAudioTicker ticker;

    /* JADX WARN: Multi-variable type inference failed */
    public GuideAudioController(GuideAudioBackend backend, GuideAudioTicker ticker, Function1<? super GuideAudioState, Unit> onStateChanged) {
        Intrinsics.checkNotNullParameter(backend, "backend");
        Intrinsics.checkNotNullParameter(ticker, "ticker");
        Intrinsics.checkNotNullParameter(onStateChanged, "onStateChanged");
        this.backend = backend;
        this.ticker = ticker;
        this.onStateChanged = onStateChanged;
        this.lock = new Object();
        this.state = new GuideAudioState(null, 0L, 0L, false, false, false, null, WorkQueueKt.MASK, null);
        backend.setCallbacks(this);
    }

    /* compiled from: GuideAudioPlayer.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010\t\u001a\u0004\u0018\u00010\u00072\b\u0010\n\u001a\u0004\u0018\u00010\u0007R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioController$Companion;", "", "<init>", "()V", "TICK_INTERVAL_MS", "", "PREFIX_MOCKUP", "", "PREFIX_RELATIVE", "normalizeAssetPath", "rawPath", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final String normalizeAssetPath(String rawPath) {
            String str = rawPath;
            if (str != null && !StringsKt.isBlank(str)) {
                String string = StringsKt.trim((CharSequence) str).toString();
                int iIndexOf$default = StringsKt.indexOf$default((CharSequence) string, '?', 0, false, 6, (Object) null);
                if (iIndexOf$default >= 0) {
                    string = string.substring(0, iIndexOf$default);
                    Intrinsics.checkNotNullExpressionValue(string, "substring(...)");
                }
                int iIndexOf$default2 = StringsKt.indexOf$default((CharSequence) string, '#', 0, false, 6, (Object) null);
                if (iIndexOf$default2 >= 0) {
                    string = string.substring(0, iIndexOf$default2);
                    Intrinsics.checkNotNullExpressionValue(string, "substring(...)");
                }
                String str2 = string;
                int iIndexOf$default3 = StringsKt.indexOf$default((CharSequence) str2, "://", 0, false, 6, (Object) null);
                if (iIndexOf$default3 >= 0) {
                    int iIndexOf$default4 = StringsKt.indexOf$default((CharSequence) str2, '/', iIndexOf$default3 + 3, false, 4, (Object) null);
                    if (iIndexOf$default4 >= 0) {
                        string = string.substring(iIndexOf$default4 + 1);
                        Intrinsics.checkNotNullExpressionValue(string, "substring(...)");
                    } else {
                        string = "";
                    }
                }
                String strTrimStart = StringsKt.trimStart(string, '/');
                if (StringsKt.startsWith$default(strTrimStart, GuideAudioController.PREFIX_RELATIVE, false, 2, (Object) null)) {
                    strTrimStart = "mockup/" + strTrimStart;
                }
                if (!StringsKt.contains$default((CharSequence) strTrimStart, (CharSequence) "..", false, 2, (Object) null) && StringsKt.startsWith$default(strTrimStart, GuideAudioController.PREFIX_MOCKUP, false, 2, (Object) null) && StringsKt.endsWith(strTrimStart, ".mp3", true)) {
                    return strTrimStart;
                }
            }
            return null;
        }
    }

    public final GuideAudioState currentState() {
        GuideAudioState guideAudioState;
        synchronized (this.lock) {
            if (this.state.isPlaying() && this.state.isPrepared()) {
                long jCoerceIn = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                if (jCoerceIn != this.state.getPositionMs()) {
                    GuideAudioState guideAudioState2 = this.state;
                    this.state = guideAudioState2.copy((123 & 1) != 0 ? guideAudioState2.assetPath : null, (123 & 2) != 0 ? guideAudioState2.durationMs : 0L, (123 & 4) != 0 ? guideAudioState2.positionMs : jCoerceIn, (123 & 8) != 0 ? guideAudioState2.isPlaying : false, (123 & 16) != 0 ? guideAudioState2.isEnded : false, (123 & 32) != 0 ? guideAudioState2.isPrepared : false, (123 & 64) != 0 ? guideAudioState2.errorMessage : null);
                }
            }
            guideAudioState = this.state;
        }
        return guideAudioState;
    }

    public final GuideAudioState prepare(String rawAssetPath) {
        GuideAudioState guideAudioState;
        Intrinsics.checkNotNullParameter(rawAssetPath, "rawAssetPath");
        synchronized (this.lock) {
            if (this.released) {
                guideAudioState = this.state;
            } else {
                String strNormalizeAssetPath = INSTANCE.normalizeAssetPath(rawAssetPath);
                if (strNormalizeAssetPath == null) {
                    stopInternal$default(this, true, false, "Invalid guide audio path", 2, null);
                    guideAudioState = this.state;
                } else if (this.state.isPrepared() && Intrinsics.areEqual(this.state.getAssetPath(), strNormalizeAssetPath) && this.state.getErrorMessage() == null) {
                    emitState();
                    guideAudioState = this.state;
                } else {
                    stopInternal$default(this, true, false, null, 4, null);
                    try {
                        long jCoerceAtLeast = RangesKt.coerceAtLeast(this.backend.loadAsset(strNormalizeAssetPath), 0L);
                        this.backend.setVolume(1.0f);
                        this.state = new GuideAudioState(strNormalizeAssetPath, jCoerceAtLeast, 0L, false, false, true, null);
                        emitState();
                        guideAudioState = this.state;
                    } catch (Throwable th) {
                        String message = th.getMessage();
                        if (message == null) {
                            message = "Unable to load guide audio";
                        }
                        stopInternal$default(this, true, false, message, 2, null);
                        guideAudioState = this.state;
                    }
                }
            }
        }
        return guideAudioState;
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x0030 A[Catch: all -> 0x00d3, TryCatch #0 {, blocks: (B:4:0x0005, B:6:0x0009, B:7:0x000d, B:9:0x0015, B:10:0x0019, B:12:0x0021, B:14:0x002c, B:15:0x0030, B:17:0x0038, B:18:0x003c, B:20:0x0046, B:22:0x0050, B:25:0x007a, B:27:0x0085, B:28:0x00a0, B:24:0x0060), top: B:34:0x0005 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.app.audio.GuideAudioState play() {
        /*
            Method dump skipped, instructions count: 214
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.audio.GuideAudioController.play():com.vitrinevideo.app.audio.GuideAudioState");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit play$lambda$3$lambda$2(GuideAudioController guideAudioController) {
        guideAudioController.onTick();
        return Unit.INSTANCE;
    }

    public final GuideAudioState pause() {
        GuideAudioState guideAudioState;
        synchronized (this.lock) {
            this.resumeOnFocusGain = false;
            if (this.state.isPrepared()) {
                this.ticker.stop();
                long jCoerceIn = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                if (this.state.isPlaying()) {
                    this.backend.pause();
                }
                this.backend.abandonAudioFocus();
                GuideAudioState guideAudioState2 = this.state;
                this.state = guideAudioState2.copy((123 & 1) != 0 ? guideAudioState2.assetPath : null, (123 & 2) != 0 ? guideAudioState2.durationMs : 0L, (123 & 4) != 0 ? guideAudioState2.positionMs : jCoerceIn, (123 & 8) != 0 ? guideAudioState2.isPlaying : false, (123 & 16) != 0 ? guideAudioState2.isEnded : false, (123 & 32) != 0 ? guideAudioState2.isPrepared : false, (123 & 64) != 0 ? guideAudioState2.errorMessage : null);
                emitState();
                guideAudioState = this.state;
            } else {
                guideAudioState = this.state;
            }
        }
        return guideAudioState;
    }

    public final GuideAudioState togglePlayPause() {
        GuideAudioState guideAudioStatePause;
        synchronized (this.lock) {
            guideAudioStatePause = this.state.isPlaying() ? pause() : play();
        }
        return guideAudioStatePause;
    }

    public final GuideAudioState seekTo(long targetMs) {
        GuideAudioState guideAudioState;
        synchronized (this.lock) {
            if (this.released || !this.state.isPrepared()) {
                guideAudioState = this.state;
            } else {
                long jCoerceAtLeast = RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L);
                long jCoerceIn = RangesKt.coerceIn(targetMs, 0L, jCoerceAtLeast);
                if (jCoerceAtLeast > 0 && jCoerceIn >= jCoerceAtLeast) {
                    this.ticker.stop();
                    this.resumeOnFocusGain = false;
                    if (this.state.isPlaying()) {
                        this.backend.pause();
                    }
                    this.backend.seekTo(jCoerceAtLeast);
                    this.backend.abandonAudioFocus();
                    GuideAudioState guideAudioState2 = this.state;
                    this.state = guideAudioState2.copy((123 & 1) != 0 ? guideAudioState2.assetPath : null, (123 & 2) != 0 ? guideAudioState2.durationMs : 0L, (123 & 4) != 0 ? guideAudioState2.positionMs : jCoerceAtLeast, (123 & 8) != 0 ? guideAudioState2.isPlaying : false, (123 & 16) != 0 ? guideAudioState2.isEnded : true, (123 & 32) != 0 ? guideAudioState2.isPrepared : false, (123 & 64) != 0 ? guideAudioState2.errorMessage : null);
                    emitState();
                    guideAudioState = this.state;
                } else {
                    this.backend.seekTo(jCoerceIn);
                    GuideAudioState guideAudioState3 = this.state;
                    this.state = guideAudioState3.copy((123 & 1) != 0 ? guideAudioState3.assetPath : null, (123 & 2) != 0 ? guideAudioState3.durationMs : 0L, (123 & 4) != 0 ? guideAudioState3.positionMs : jCoerceIn, (123 & 8) != 0 ? guideAudioState3.isPlaying : false, (123 & 16) != 0 ? guideAudioState3.isEnded : false, (123 & 32) != 0 ? guideAudioState3.isPrepared : false, (123 & 64) != 0 ? guideAudioState3.errorMessage : null);
                    emitState();
                    guideAudioState = this.state;
                }
            }
        }
        return guideAudioState;
    }

    public final GuideAudioState seekBy(long deltaMs) {
        long positionMs;
        GuideAudioState guideAudioStateSeekTo;
        synchronized (this.lock) {
            if (this.state.isPrepared()) {
                if (this.state.isEnded()) {
                    positionMs = this.state.getDurationMs();
                } else if (this.state.isPlaying()) {
                    positionMs = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                } else {
                    positionMs = this.state.getPositionMs();
                }
                guideAudioStateSeekTo = seekTo(positionMs + deltaMs);
            } else {
                guideAudioStateSeekTo = this.state;
            }
        }
        return guideAudioStateSeekTo;
    }

    public final void onHostPause() {
        synchronized (this.lock) {
            if (this.state.isPlaying()) {
                pause();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void onHostResume() {
        synchronized (this.lock) {
            if (!this.released && this.state.isPrepared()) {
                emitState();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void stopAndReset() {
        synchronized (this.lock) {
            stopInternal$default(this, true, true, null, 4, null);
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void release() {
        synchronized (this.lock) {
            if (!this.released) {
                this.released = true;
                stopInternal$default(this, true, false, null, 4, null);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend.Callbacks
    public void onCompletion() {
        synchronized (this.lock) {
            if (!this.released && this.state.isPrepared()) {
                this.ticker.stop();
                this.resumeOnFocusGain = false;
                this.backend.abandonAudioFocus();
                GuideAudioState guideAudioState = this.state;
                this.state = guideAudioState.copy((123 & 1) != 0 ? guideAudioState.assetPath : null, (123 & 2) != 0 ? guideAudioState.durationMs : 0L, (123 & 4) != 0 ? guideAudioState.positionMs : guideAudioState.getDurationMs(), (123 & 8) != 0 ? guideAudioState.isPlaying : false, (123 & 16) != 0 ? guideAudioState.isEnded : true, (123 & 32) != 0 ? guideAudioState.isPrepared : false, (123 & 64) != 0 ? guideAudioState.errorMessage : null);
                emitState();
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend.Callbacks
    public void onError(String message) {
        Intrinsics.checkNotNullParameter(message, "message");
        synchronized (this.lock) {
            if (!this.released) {
                stopInternal$default(this, false, false, message, 2, null);
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // com.vitrinevideo.app.audio.GuideAudioBackend.Callbacks
    public void onAudioFocusChange(int focusChange) {
        synchronized (this.lock) {
            if (!this.released && this.state.isPrepared()) {
                if (focusChange != -3) {
                    if (focusChange != -2) {
                        if (focusChange == -1) {
                            this.resumeOnFocusGain = false;
                            if (this.state.isPlaying()) {
                                this.ticker.stop();
                                long jCoerceIn = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                                this.backend.pause();
                                this.backend.abandonAudioFocus();
                                GuideAudioState guideAudioState = this.state;
                                this.state = guideAudioState.copy((123 & 1) != 0 ? guideAudioState.assetPath : null, (123 & 2) != 0 ? guideAudioState.durationMs : 0L, (123 & 4) != 0 ? guideAudioState.positionMs : jCoerceIn, (123 & 8) != 0 ? guideAudioState.isPlaying : false, (123 & 16) != 0 ? guideAudioState.isEnded : false, (123 & 32) != 0 ? guideAudioState.isPrepared : false, (123 & 64) != 0 ? guideAudioState.errorMessage : null);
                                emitState();
                            }
                        } else if (focusChange == 1) {
                            this.backend.setVolume(1.0f);
                            if (this.resumeOnFocusGain && !this.state.isPlaying() && !this.state.isEnded()) {
                                this.resumeOnFocusGain = false;
                                this.backend.start();
                                GuideAudioState guideAudioState2 = this.state;
                                this.state = guideAudioState2.copy((123 & 1) != 0 ? guideAudioState2.assetPath : null, (123 & 2) != 0 ? guideAudioState2.durationMs : 0L, (123 & 4) != 0 ? guideAudioState2.positionMs : 0L, (123 & 8) != 0 ? guideAudioState2.isPlaying : true, (123 & 16) != 0 ? guideAudioState2.isEnded : false, (123 & 32) != 0 ? guideAudioState2.isPrepared : false, (123 & 64) != 0 ? guideAudioState2.errorMessage : null);
                                this.ticker.start(TICK_INTERVAL_MS, new Function0() { // from class: com.vitrinevideo.app.audio.GuideAudioController$$ExternalSyntheticLambda1
                                    @Override // kotlin.jvm.functions.Function0
                                    public final Object invoke() {
                                        return GuideAudioController.onAudioFocusChange$lambda$15$lambda$14(this.f$0);
                                    }
                                });
                                emitState();
                            }
                        }
                    } else if (this.state.isPlaying()) {
                        this.ticker.stop();
                        long jCoerceIn2 = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                        this.backend.pause();
                        this.resumeOnFocusGain = true;
                        GuideAudioState guideAudioState3 = this.state;
                        this.state = guideAudioState3.copy((123 & 1) != 0 ? guideAudioState3.assetPath : null, (123 & 2) != 0 ? guideAudioState3.durationMs : 0L, (123 & 4) != 0 ? guideAudioState3.positionMs : jCoerceIn2, (123 & 8) != 0 ? guideAudioState3.isPlaying : false, (123 & 16) != 0 ? guideAudioState3.isEnded : false, (123 & 32) != 0 ? guideAudioState3.isPrepared : false, (123 & 64) != 0 ? guideAudioState3.errorMessage : null);
                        emitState();
                    }
                } else if (this.state.isPlaying()) {
                    this.backend.setVolume(0.3f);
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit onAudioFocusChange$lambda$15$lambda$14(GuideAudioController guideAudioController) {
        guideAudioController.onTick();
        return Unit.INSTANCE;
    }

    private final void onTick() {
        synchronized (this.lock) {
            if (!this.released && this.state.isPrepared() && this.state.isPlaying()) {
                long jCoerceIn = RangesKt.coerceIn(this.backend.currentPositionMs(), 0L, RangesKt.coerceAtLeast(this.state.getDurationMs(), 0L));
                if (jCoerceIn != this.state.getPositionMs()) {
                    GuideAudioState guideAudioState = this.state;
                    this.state = guideAudioState.copy((123 & 1) != 0 ? guideAudioState.assetPath : null, (123 & 2) != 0 ? guideAudioState.durationMs : 0L, (123 & 4) != 0 ? guideAudioState.positionMs : jCoerceIn, (123 & 8) != 0 ? guideAudioState.isPlaying : false, (123 & 16) != 0 ? guideAudioState.isEnded : false, (123 & 32) != 0 ? guideAudioState.isPrepared : false, (123 & 64) != 0 ? guideAudioState.errorMessage : null);
                    emitState();
                }
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    static /* synthetic */ void stopInternal$default(GuideAudioController guideAudioController, boolean z, boolean z2, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            z2 = true;
        }
        if ((i & 4) != 0) {
            str = null;
        }
        guideAudioController.stopInternal(z, z2, str);
    }

    private final void stopInternal(boolean clearAsset, boolean emit, String error) {
        GuideAudioState guideAudioStateCopy;
        this.ticker.stop();
        this.resumeOnFocusGain = false;
        this.backend.abandonAudioFocus();
        this.backend.releasePlayer();
        if (clearAsset) {
            guideAudioStateCopy = new GuideAudioState(null, 0L, 0L, false, false, false, error, 63, null);
        } else {
            GuideAudioState guideAudioState = this.state;
            guideAudioStateCopy = guideAudioState.copy((123 & 1) != 0 ? guideAudioState.assetPath : null, (123 & 2) != 0 ? guideAudioState.durationMs : 0L, (123 & 4) != 0 ? guideAudioState.positionMs : 0L, (123 & 8) != 0 ? guideAudioState.isPlaying : false, (123 & 16) != 0 ? guideAudioState.isEnded : false, (123 & 32) != 0 ? guideAudioState.isPrepared : false, (123 & 64) != 0 ? guideAudioState.errorMessage : error);
        }
        this.state = guideAudioStateCopy;
        if (emit) {
            emitState();
        }
    }

    private final void emitState() {
        this.onStateChanged.invoke(this.state);
    }
}
