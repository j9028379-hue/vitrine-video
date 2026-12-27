package com.vitrinevideo.app.camera;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.video.FallbackStrategy;
import androidx.camera.video.FileOutputOptions;
import androidx.camera.video.PendingRecording;
import androidx.camera.video.Quality;
import androidx.camera.video.QualitySelector;
import androidx.camera.video.Recorder;
import androidx.camera.video.Recording;
import androidx.camera.video.VideoCapture;
import androidx.camera.video.VideoRecordEvent;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.util.Consumer;
import androidx.lifecycle.LifecycleOwner;
import androidx.media3.common.C;
import com.google.common.util.concurrent.ListenableFuture;
import com.vitrinevideo.app.flow.CaptureSource;
import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.engine.capture.AndroidMediaExtractorProbe;
import com.vitrinevideo.engine.capture.ProbedMediaMetadata;
import com.vitrinevideo.engine.capture.SceneCaptureValidationError;
import com.vitrinevideo.engine.capture.SceneCaptureValidationSnapshot;
import com.vitrinevideo.engine.capture.SceneCaptureValidator;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: CameraXSceneRecorder.kt */
@Metadata(d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 )2\u00020\u0001:\u0002()B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\u0006\u0010\u0016\u001a\u00020\u0012J\u0006\u0010\u0017\u001a\u00020\u0012J\u0016\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001dJ\u0006\u0010\u001e\u001a\u00020\u0019J.\u0010\u001f\u001a\u00020\u00192\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020!2\u0006\u0010%\u001a\u00020&2\u0006\u0010\u001c\u001a\u00020\u001dJ\u0006\u0010'\u001a\u00020\u0019R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u000e\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/vitrinevideo/app/camera/CameraXSceneRecorder;", "", "context", "Landroid/content/Context;", "lifecycleOwner", "Landroidx/lifecycle/LifecycleOwner;", "<init>", "(Landroid/content/Context;Landroidx/lifecycle/LifecycleOwner;)V", "mainHandler", "Landroid/os/Handler;", "cameraProvider", "Landroidx/camera/lifecycle/ProcessCameraProvider;", "videoCapture", "Landroidx/camera/video/VideoCapture;", "Landroidx/camera/video/Recorder;", "activeRecording", "Landroidx/camera/video/Recording;", "discardCurrentRecording", "", "stopRequested", "watchdogRunnable", "Ljava/lang/Runnable;", "hasPermissions", "isRecording", "bindPreview", "", "previewView", "Landroidx/camera/view/PreviewView;", "callback", "Lcom/vitrinevideo/app/camera/CameraXSceneRecorder$Callback;", "unbind", "startRecording", "sceneIndex", "", "sceneId", "", "targetDurationSec", "capturesDir", "Ljava/io/File;", "cancelActiveRecording", "Callback", "Companion", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class CameraXSceneRecorder {
    private static final long MIN_STORAGE_BYTES = 41943040;
    private static final long WARMUP_HEADROOM_NS = 250000000;
    private Recording activeRecording;
    private ProcessCameraProvider cameraProvider;
    private final Context context;
    private boolean discardCurrentRecording;
    private final LifecycleOwner lifecycleOwner;
    private final Handler mainHandler;
    private boolean stopRequested;
    private VideoCapture<Recorder> videoCapture;
    private Runnable watchdogRunnable;

    /* compiled from: CameraXSceneRecorder.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\u0018\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H&J\u0018\u0010\b\u001a\u00020\u00032\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH&J\u0010\u0010\f\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\u000eH&J\b\u0010\u000f\u001a\u00020\u0003H&¨\u0006\u0010"}, d2 = {"Lcom/vitrinevideo/app/camera/CameraXSceneRecorder$Callback;", "", "onCameraReady", "", "onCameraError", "code", "", "message", "onRecordingTick", "elapsedMs", "", "targetMs", "onRecordingFinished", "take", "Lcom/vitrinevideo/app/flow/CapturedSceneTake;", "onRecordingAborted", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public interface Callback {
        void onCameraError(String code, String message);

        void onCameraReady();

        void onRecordingAborted();

        void onRecordingFinished(CapturedSceneTake take);

        void onRecordingTick(long elapsedMs, long targetMs);
    }

    public CameraXSceneRecorder(Context context, LifecycleOwner lifecycleOwner) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(lifecycleOwner, "lifecycleOwner");
        this.context = context;
        this.lifecycleOwner = lifecycleOwner;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public final boolean hasPermissions() {
        return (ContextCompat.checkSelfPermission(this.context, "android.permission.CAMERA") == 0) && (ContextCompat.checkSelfPermission(this.context, "android.permission.RECORD_AUDIO") == 0);
    }

    public final boolean isRecording() {
        return this.activeRecording != null;
    }

    public final void bindPreview(final PreviewView previewView, final Callback callback) {
        Intrinsics.checkNotNullParameter(previewView, "previewView");
        Intrinsics.checkNotNullParameter(callback, "callback");
        if (!hasPermissions()) {
            callback.onCameraError("PERMISSIONS_MISSING", "Autorisations caméra et microphone requises.");
        } else {
            final ListenableFuture<ProcessCameraProvider> companion = ProcessCameraProvider.INSTANCE.getInstance(this.context);
            companion.addListener(new Runnable() { // from class: com.vitrinevideo.app.camera.CameraXSceneRecorder$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    CameraXSceneRecorder.bindPreview$lambda$1(companion, this, callback, previewView);
                }
            }, ContextCompat.getMainExecutor(this.context));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void bindPreview$lambda$1(ListenableFuture listenableFuture, CameraXSceneRecorder cameraXSceneRecorder, Callback callback, PreviewView previewView) {
        CameraSelector cameraSelector;
        try {
            ProcessCameraProvider processCameraProvider = (ProcessCameraProvider) listenableFuture.get();
            cameraXSceneRecorder.cameraProvider = processCameraProvider;
            CameraSelector DEFAULT_BACK_CAMERA = CameraSelector.DEFAULT_BACK_CAMERA;
            Intrinsics.checkNotNullExpressionValue(DEFAULT_BACK_CAMERA, "DEFAULT_BACK_CAMERA");
            if (processCameraProvider.hasCamera(DEFAULT_BACK_CAMERA)) {
                cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
            } else {
                CameraSelector DEFAULT_FRONT_CAMERA = CameraSelector.DEFAULT_FRONT_CAMERA;
                Intrinsics.checkNotNullExpressionValue(DEFAULT_FRONT_CAMERA, "DEFAULT_FRONT_CAMERA");
                if (!processCameraProvider.hasCamera(DEFAULT_FRONT_CAMERA)) {
                    callback.onCameraError("NO_CAMERA_FOUND", "Aucune caméra disponible sur cet appareil.");
                    return;
                }
                cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;
            }
            Intrinsics.checkNotNull(cameraSelector);
            Preview previewBuild = new Preview.Builder().setTargetRotation(0).build();
            previewBuild.setSurfaceProvider(previewView.getSurfaceProvider());
            Intrinsics.checkNotNullExpressionValue(previewBuild, "also(...)");
            QualitySelector qualitySelectorFrom = QualitySelector.from(Quality.HD, FallbackStrategy.higherQualityOrLowerThan(Quality.SD));
            Intrinsics.checkNotNullExpressionValue(qualitySelectorFrom, "from(...)");
            Recorder recorderBuild = new Recorder.Builder().setQualitySelector(qualitySelectorFrom).build();
            Intrinsics.checkNotNullExpressionValue(recorderBuild, "build(...)");
            VideoCapture<Recorder> videoCaptureBuild = new VideoCapture.Builder(recorderBuild).setTargetRotation(0).build();
            Intrinsics.checkNotNullExpressionValue(videoCaptureBuild, "build(...)");
            cameraXSceneRecorder.videoCapture = videoCaptureBuild;
            processCameraProvider.unbindAll();
            processCameraProvider.bindToLifecycle(cameraXSceneRecorder.lifecycleOwner, cameraSelector, previewBuild, videoCaptureBuild);
            callback.onCameraReady();
        } catch (Throwable th) {
            String message = th.getMessage();
            if (message == null) {
                message = "Impossible d'initialiser la caméra.";
            }
            callback.onCameraError("CAMERA_INIT_FAILED", message);
        }
    }

    public final void unbind() {
        Unit unit;
        cancelActiveRecording();
        try {
            Result.Companion companion = Result.INSTANCE;
            CameraXSceneRecorder cameraXSceneRecorder = this;
            ProcessCameraProvider processCameraProvider = this.cameraProvider;
            if (processCameraProvider != null) {
                processCameraProvider.unbindAll();
                unit = Unit.INSTANCE;
            } else {
                unit = null;
            }
            Result.m792constructorimpl(unit);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        this.videoCapture = null;
    }

    public final void startRecording(final int sceneIndex, final String sceneId, int targetDurationSec, File capturesDir, final Callback callback) {
        Object objM792constructorimpl;
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(capturesDir, "capturesDir");
        Intrinsics.checkNotNullParameter(callback, "callback");
        if (this.activeRecording != null) {
            return;
        }
        if (!hasPermissions()) {
            callback.onCameraError("PERMISSIONS_MISSING", "Autorisations caméra et microphone requises.");
            return;
        }
        VideoCapture<Recorder> videoCapture = this.videoCapture;
        if (videoCapture == null) {
            callback.onCameraError("CAMERA_NOT_READY", "La caméra n'est pas prête.");
            return;
        }
        capturesDir.mkdirs();
        try {
            Result.Companion companion = Result.INSTANCE;
            CameraXSceneRecorder cameraXSceneRecorder = this;
            objM792constructorimpl = Result.m792constructorimpl(Long.valueOf(new StatFs(capturesDir.getAbsolutePath()).getAvailableBytes()));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        Long lValueOf = Long.valueOf(capturesDir.getUsableSpace());
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = lValueOf;
        }
        long jLongValue = ((Number) objM792constructorimpl).longValue();
        if (1 <= jLongValue && jLongValue < MIN_STORAGE_BYTES) {
            callback.onCameraError("INSUFFICIENT_STORAGE", "Espace de stockage insuffisant (" + (jLongValue / 1048576) + " Mo libres, minimum 40 Mo requis).");
            return;
        }
        final File file = new File(capturesDir, sceneId + "_take_" + System.currentTimeMillis() + ".mp4");
        FileOutputOptions fileOutputOptionsBuild = new FileOutputOptions.Builder(file).build();
        Intrinsics.checkNotNullExpressionValue(fileOutputOptionsBuild, "build(...)");
        long j = (long) targetDurationSec;
        final long j2 = 1000 * j;
        final long j3 = WARMUP_HEADROOM_NS + (j * C.NANOS_PER_SECOND);
        this.discardCurrentRecording = false;
        this.stopRequested = false;
        PendingRecording pendingRecordingPrepareRecording = ((Recorder) videoCapture.getOutput()).prepareRecording(this.context, fileOutputOptionsBuild);
        Intrinsics.checkNotNullExpressionValue(pendingRecordingPrepareRecording, "prepareRecording(...)");
        if (ContextCompat.checkSelfPermission(this.context, "android.permission.RECORD_AUDIO") == 0) {
            pendingRecordingPrepareRecording = pendingRecordingPrepareRecording.withAudioEnabled();
        }
        final Runnable runnable = new Runnable() { // from class: com.vitrinevideo.app.camera.CameraXSceneRecorder$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                CameraXSceneRecorder.startRecording$lambda$5(this.f$0);
            }
        };
        this.watchdogRunnable = runnable;
        this.mainHandler.postDelayed(runnable, 3500 + j2);
        this.activeRecording = pendingRecordingPrepareRecording.start(ContextCompat.getMainExecutor(this.context), new Consumer() { // from class: com.vitrinevideo.app.camera.CameraXSceneRecorder$$ExternalSyntheticLambda2
            @Override // androidx.core.util.Consumer
            public final void accept(Object obj) throws NoSuchAlgorithmException, IOException {
                CameraXSceneRecorder.startRecording$lambda$6(j2, callback, this, j3, runnable, file, sceneId, sceneIndex, (VideoRecordEvent) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startRecording$lambda$5(CameraXSceneRecorder cameraXSceneRecorder) {
        Recording recording = cameraXSceneRecorder.activeRecording;
        if (recording == null || cameraXSceneRecorder.stopRequested) {
            return;
        }
        cameraXSceneRecorder.stopRequested = true;
        if (recording != null) {
            recording.stop();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startRecording$lambda$6(long j, Callback callback, CameraXSceneRecorder cameraXSceneRecorder, long j2, Runnable runnable, File file, String str, int i, VideoRecordEvent videoRecordEvent) throws NoSuchAlgorithmException, IOException {
        if (videoRecordEvent instanceof VideoRecordEvent.Status) {
            long recordedDurationNanos = ((VideoRecordEvent.Status) videoRecordEvent).getRecordingStats().getRecordedDurationNanos();
            callback.onRecordingTick(RangesKt.coerceAtMost(recordedDurationNanos / 1000000, j), j);
            if (cameraXSceneRecorder.stopRequested || cameraXSceneRecorder.discardCurrentRecording || recordedDurationNanos < j2) {
                return;
            }
            cameraXSceneRecorder.stopRequested = true;
            Recording recording = cameraXSceneRecorder.activeRecording;
            if (recording != null) {
                recording.stop();
                return;
            }
            return;
        }
        if (videoRecordEvent instanceof VideoRecordEvent.Finalize) {
            cameraXSceneRecorder.mainHandler.removeCallbacks(runnable);
            cameraXSceneRecorder.watchdogRunnable = null;
            cameraXSceneRecorder.activeRecording = null;
            if (cameraXSceneRecorder.discardCurrentRecording) {
                file.delete();
                callback.onRecordingAborted();
                return;
            }
            VideoRecordEvent.Finalize finalize = (VideoRecordEvent.Finalize) videoRecordEvent;
            if (finalize.hasError()) {
                file.delete();
                callback.onCameraError("RECORDING_ENCODE_ERROR", "Échec d'enregistrement caméra (code=" + finalize.getError() + ").");
                return;
            }
            ProbedMediaMetadata probedMediaMetadataProbe = AndroidMediaExtractorProbe.INSTANCE.probe(file);
            if (probedMediaMetadataProbe == null || !probedMediaMetadataProbe.getHasVideo() || probedMediaMetadataProbe.getWidth() <= 0 || probedMediaMetadataProbe.getHeight() <= 0) {
                file.delete();
                callback.onCameraError("INCOMPLETE_RECORDING", "Vidéo capturée invalide ou corrompue pour " + str + ".");
                return;
            }
            long recordedDurationNanos2 = finalize.getRecordingStats().getRecordedDurationNanos() / 1000;
            if (probedMediaMetadataProbe.getDurationUs() > 0) {
                recordedDurationNanos2 = probedMediaMetadataProbe.getDurationUs();
            }
            String strSha256File = PreFlightValidator.INSTANCE.sha256File(file);
            SceneCaptureValidator sceneCaptureValidator = SceneCaptureValidator.INSTANCE;
            String absolutePath = file.getAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
            SceneCaptureValidationError sceneCaptureValidationErrorValidate$default = SceneCaptureValidator.validate$default(sceneCaptureValidator, new SceneCaptureValidationSnapshot(str, absolutePath, file.exists(), file.canRead(), file.length() > 0, recordedDurationNanos2, probedMediaMetadataProbe.getWidth(), probedMediaMetadataProbe.getHeight(), probedMediaMetadataProbe.getRotation(), probedMediaMetadataProbe.getHasVideo(), probedMediaMetadataProbe.getHasAudio(), strSha256File, true, false, 8192, null), j * 1000, false, 4, null);
            if (sceneCaptureValidationErrorValidate$default != null) {
                file.delete();
                callback.onCameraError(sceneCaptureValidationErrorValidate$default.getCode(), sceneCaptureValidationErrorValidate$default.getMessage() + " Recommence la prise.");
                return;
            }
            String absolutePath2 = file.getAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(absolutePath2, "getAbsolutePath(...)");
            callback.onRecordingFinished(new CapturedSceneTake(i, str, absolutePath2, recordedDurationNanos2, probedMediaMetadataProbe.getWidth(), probedMediaMetadataProbe.getHeight(), probedMediaMetadataProbe.getRotation(), probedMediaMetadataProbe.getHasAudio(), strSha256File, CaptureSource.CAMERAX_REAL, false, System.currentTimeMillis()));
        }
    }

    public final void cancelActiveRecording() {
        Runnable runnable = this.watchdogRunnable;
        if (runnable != null) {
            this.mainHandler.removeCallbacks(runnable);
        }
        this.watchdogRunnable = null;
        Recording recording = this.activeRecording;
        if (recording != null) {
            this.discardCurrentRecording = true;
            this.stopRequested = true;
            if (recording != null) {
                recording.stop();
            }
        }
    }
}
