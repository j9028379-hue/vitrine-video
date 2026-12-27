package com.vitrinevideo.engine.capture;

import androidx.camera.video.AudioStats;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: SceneCaptureValidator.kt */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\"\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\u0011J \u0010\u0012\u001a\u00020\u00132\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\u0011R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneCaptureValidator;", "", "<init>", "()V", "MIN_SHORT_SIDE_PX", "", "MIN_LONG_SIDE_PX", "MIN_PORTRAIT_RATIO", "", "MAX_PORTRAIT_RATIO", "validate", "Lcom/vitrinevideo/engine/capture/SceneCaptureValidationError;", "snapshot", "Lcom/vitrinevideo/engine/capture/SceneCaptureValidationSnapshot;", "requiredDurationUs", "", "allowFrozenTail", "", "requireValid", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class SceneCaptureValidator {
    public static final SceneCaptureValidator INSTANCE = new SceneCaptureValidator();
    private static final double MAX_PORTRAIT_RATIO = 0.6d;
    private static final int MIN_LONG_SIDE_PX = 720;
    private static final double MIN_PORTRAIT_RATIO = 0.52d;
    private static final int MIN_SHORT_SIDE_PX = 480;

    private SceneCaptureValidator() {
    }

    public static /* synthetic */ SceneCaptureValidationError validate$default(SceneCaptureValidator sceneCaptureValidator, SceneCaptureValidationSnapshot sceneCaptureValidationSnapshot, long j, boolean z, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        return sceneCaptureValidator.validate(sceneCaptureValidationSnapshot, j, z);
    }

    public final SceneCaptureValidationError validate(SceneCaptureValidationSnapshot snapshot, long requiredDurationUs, boolean allowFrozenTail) {
        Intrinsics.checkNotNullParameter(snapshot, "snapshot");
        if (!snapshot.getFileExists() || !snapshot.getFileReadable() || !snapshot.getFileNonEmpty()) {
            return new SceneCaptureValidationError("CAPTURE_FILE_UNAVAILABLE", "Vidéo introuvable, vide ou illisible pour " + snapshot.getSceneId() + ".");
        }
        Boolean fromRealCamera = snapshot.getFromRealCamera();
        if (fromRealCamera != null && !fromRealCamera.booleanValue()) {
            return new SceneCaptureValidationError("SYNTHETIC_SCENE_REJECTED", "La scène " + snapshot.getSceneId() + " ne provient pas de la caméra réelle.");
        }
        if (StringsKt.isBlank(snapshot.getSha256())) {
            return new SceneCaptureValidationError("INVALID_CAPTURE_HASH", "Empreinte SHA-256 manquante pour " + snapshot.getSceneId() + ".");
        }
        if (!snapshot.getMetadataUsable() || !snapshot.getHasVideoStream()) {
            return new SceneCaptureValidationError("INVALID_VIDEO_STREAM", "Aucune piste vidéo exploitable dans " + snapshot.getSceneId() + ".");
        }
        if (snapshot.getDurationUs() <= 0) {
            return new SceneCaptureValidationError("INVALID_CAPTURE_TIMESTAMPS", "Horodatages vidéo invalides pour " + snapshot.getSceneId() + ".");
        }
        int iMin = Math.min(snapshot.getWidth(), snapshot.getHeight());
        int iMax = Math.max(snapshot.getWidth(), snapshot.getHeight());
        double d = iMax > 0 ? iMin / iMax : AudioStats.AUDIO_AMPLITUDE_NONE;
        boolean z = true;
        if (snapshot.getRotation() % 180 != 90 ? snapshot.getHeight() <= snapshot.getWidth() : snapshot.getWidth() <= snapshot.getHeight()) {
            z = false;
        }
        if (iMin < MIN_SHORT_SIDE_PX || iMax < MIN_LONG_SIDE_PX || d < MIN_PORTRAIT_RATIO || d > MAX_PORTRAIT_RATIO || snapshot.getRotation() % 90 != 0 || !z) {
            return new SceneCaptureValidationError("INVALID_CAPTURE_GEOMETRY", "Résolution ou orientation inacceptables pour " + snapshot.getSceneId() + " (" + snapshot.getWidth() + "x" + snapshot.getHeight() + ", rotation " + snapshot.getRotation() + ").");
        }
        if (allowFrozenTail || snapshot.getDurationUs() + CaptureDurationPolicy.DURATION_TOLERANCE_US >= requiredDurationUs) {
            return null;
        }
        long j = 1000;
        return new SceneCaptureValidationError("CAPTURE_DURATION_TOO_SHORT", "La scène " + snapshot.getSceneId() + " dure " + (snapshot.getDurationUs() / j) + " ms (< " + (requiredDurationUs / j) + " ms requis).");
    }

    public static /* synthetic */ void requireValid$default(SceneCaptureValidator sceneCaptureValidator, SceneCaptureValidationSnapshot sceneCaptureValidationSnapshot, long j, boolean z, int i, Object obj) {
        if ((i & 4) != 0) {
            z = false;
        }
        sceneCaptureValidator.requireValid(sceneCaptureValidationSnapshot, j, z);
    }

    public final void requireValid(SceneCaptureValidationSnapshot snapshot, long requiredDurationUs, boolean allowFrozenTail) {
        Intrinsics.checkNotNullParameter(snapshot, "snapshot");
        SceneCaptureValidationError sceneCaptureValidationErrorValidate = validate(snapshot, requiredDurationUs, allowFrozenTail);
        if (sceneCaptureValidationErrorValidate != null) {
            throw new SceneCaptureValidationException(sceneCaptureValidationErrorValidate.getCode(), sceneCaptureValidationErrorValidate.getMessage());
        }
    }
}
