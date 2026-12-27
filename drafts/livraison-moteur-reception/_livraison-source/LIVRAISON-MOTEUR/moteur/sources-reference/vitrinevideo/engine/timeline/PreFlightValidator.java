package com.vitrinevideo.engine.timeline;

import android.content.Context;
import com.vitrinevideo.engine.api.CaptureClip;
import com.vitrinevideo.engine.api.EngineConfig;
import com.vitrinevideo.engine.api.RenderRequest;
import com.vitrinevideo.engine.capture.AndroidMediaExtractorProbe;
import com.vitrinevideo.engine.capture.CaptureDurationPolicy;
import com.vitrinevideo.engine.capture.ProbedMediaMetadata;
import com.vitrinevideo.engine.capture.VideoMetadataProbe;
import com.vitrinevideo.engine.interpreter.AudioProfileSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: PreFlightValidator.kt */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\"\n\u0000\n\u0002\u0010#\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J>\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\b\b\u0002\u0010\u0010\u001a\u00020\u0011H\u0007JR\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\f\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00170\u00192\u0006\u0010\n\u001a\u00020\u000b2\f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00170\u001b2\f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00170\u001b2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0012\u0010\u001d\u001a\u0004\u0018\u00010\u00172\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\u0018\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020\u001fH\u0002J\u0018\u0010$\u001a\u00020\u001f2\u0006\u0010%\u001a\u00020\u001f2\u0006\u0010&\u001a\u00020\u0017H\u0002J\u000e\u0010'\u001a\u00020\u00172\u0006\u0010\u001e\u001a\u00020\u001f¨\u0006("}, d2 = {"Lcom/vitrinevideo/engine/timeline/PreFlightValidator;", "", "<init>", "()V", "validate", "Lcom/vitrinevideo/engine/timeline/PreFlightReport;", "context", "Landroid/content/Context;", "request", "Lcom/vitrinevideo/engine/api/RenderRequest;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "audioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "probe", "Lcom/vitrinevideo/engine/capture/VideoMetadataProbe;", "validateSingleCapture", "Lcom/vitrinevideo/engine/timeline/ValidatedCapture;", "cap", "Lcom/vitrinevideo/engine/api/CaptureClip;", "requestSessionId", "", "rejectedPreviousHashesLower", "", "seenHashes", "", "seenPaths", "extractOwnedSessionIdFromPath", "file", "Ljava/io/File;", "verifyManifestHashes", "", "manifestFile", "rootDir", "resolveSafeRelative", "rootCanonical", "relPath", "sha256File", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class PreFlightValidator {
    public static final PreFlightValidator INSTANCE = new PreFlightValidator();

    public final PreFlightReport validate(Context context, RenderRequest request, RenderPlan plan, AudioProfileSpec audioProfileSpec, EngineConfig config) {
        Intrinsics.checkNotNullParameter(request, "request");
        Intrinsics.checkNotNullParameter(plan, "plan");
        Intrinsics.checkNotNullParameter(config, "config");
        return validate$default(this, context, request, plan, audioProfileSpec, config, null, 32, null);
    }

    private PreFlightValidator() {
    }

    public static /* synthetic */ PreFlightReport validate$default(PreFlightValidator preFlightValidator, Context context, RenderRequest renderRequest, RenderPlan renderPlan, AudioProfileSpec audioProfileSpec, EngineConfig engineConfig, VideoMetadataProbe videoMetadataProbe, int i, Object obj) {
        if ((i & 32) != 0) {
            videoMetadataProbe = AndroidMediaExtractorProbe.INSTANCE;
        }
        return preFlightValidator.validate(context, renderRequest, renderPlan, audioProfileSpec, engineConfig, videoMetadataProbe);
    }

    /* JADX WARN: Removed duplicated region for block: B:103:0x0276  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00ec  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.timeline.PreFlightReport validate(android.content.Context r23, com.vitrinevideo.engine.api.RenderRequest r24, com.vitrinevideo.engine.interpreter.RenderPlan r25, com.vitrinevideo.engine.interpreter.AudioProfileSpec r26, com.vitrinevideo.engine.api.EngineConfig r27, com.vitrinevideo.engine.capture.VideoMetadataProbe r28) throws org.json.JSONException, java.io.IOException {
        /*
            Method dump skipped, instructions count: 1332
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.timeline.PreFlightValidator.validate(android.content.Context, com.vitrinevideo.engine.api.RenderRequest, com.vitrinevideo.engine.interpreter.RenderPlan, com.vitrinevideo.engine.interpreter.AudioProfileSpec, com.vitrinevideo.engine.api.EngineConfig, com.vitrinevideo.engine.capture.VideoMetadataProbe):com.vitrinevideo.engine.timeline.PreFlightReport");
    }

    private final ValidatedCapture validateSingleCapture(CaptureClip cap, String requestSessionId, Set<String> rejectedPreviousHashesLower, RenderPlan plan, Set<String> seenHashes, Set<String> seenPaths, VideoMetadataProbe probe) throws IOException {
        if (!cap.getValidated()) {
            throw new PreFlightException("CAPTURE_NOT_VALIDATED", "Capture " + cap.getSceneId() + " non validée");
        }
        if (!StringsKt.isBlank(requestSessionId)) {
            if (!StringsKt.isBlank(cap.getSessionId()) && !Intrinsics.areEqual(cap.getSessionId(), requestSessionId)) {
                throw new PreFlightException("CROSS_SESSION_CAPTURE_REJECTED", "Capture " + cap.getSceneId() + " appartient à une ancienne session (" + cap.getSessionId() + " != " + requestSessionId + ")");
            }
            String strExtractOwnedSessionIdFromPath = extractOwnedSessionIdFromPath(cap.getFile());
            if (strExtractOwnedSessionIdFromPath != null && !Intrinsics.areEqual(strExtractOwnedSessionIdFromPath, requestSessionId)) {
                throw new PreFlightException("CROSS_SESSION_FILE_OWNERSHIP_VIOLATION", "Fichier " + cap.getFile().getPath() + " appartient au répertoire d'une autre session (" + strExtractOwnedSessionIdFromPath + " != " + requestSessionId + ")");
            }
        }
        if (!cap.getFile().exists() || !cap.getFile().isFile() || cap.getFile().length() == 0 || !cap.getFile().canRead()) {
            throw new PreFlightException("CAPTURE_MISSING", "Fichier capture introuvable, vide ou illisible: " + cap.getFile().getPath());
        }
        String canonicalPath = cap.getFile().getCanonicalPath();
        Intrinsics.checkNotNull(canonicalPath);
        if (!seenPaths.add(canonicalPath)) {
            throw new PreFlightException("DUPLICATE_CAPTURE", "Même fichier vidéo réutilisé sur " + cap.getSceneId());
        }
        String lowerCase = sha256File(cap.getFile()).toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (rejectedPreviousHashesLower.contains(lowerCase)) {
            throw new PreFlightException("OLD_SESSION_HASH_REUSED", "Vidéo déjà utilisée dans une création précédente détectée sur " + cap.getSceneId());
        }
        if (cap.getExpectedSha256().length() > 0 && !StringsKt.equals(lowerCase, cap.getExpectedSha256(), true)) {
            throw new PreFlightException("CAPTURE_SHA_MISMATCH", "Empreinte SHA-256 invalide pour " + cap.getSceneId() + ": attendu=" + cap.getExpectedSha256() + ", réel=" + lowerCase);
        }
        if (!seenHashes.add(lowerCase)) {
            throw new PreFlightException("DUPLICATE_CAPTURE", "Capture dupliquée détectée sur " + cap.getSceneId());
        }
        for (SceneSpec sceneSpec : plan.getScenes()) {
            if (Intrinsics.areEqual(sceneSpec.getId(), cap.getSceneId())) {
                long jRequiredDurationUs = CaptureDurationPolicy.INSTANCE.requiredDurationUs(sceneSpec, plan.getFps());
                ProbedMediaMetadata probedMediaMetadataProbe = probe.probe(cap.getFile());
                if (probedMediaMetadataProbe == null) {
                    throw new PreFlightException("INVALID_VIDEO_STREAM", "Fichier vidéo illisible ou conteneur MP4 corrompu pour " + cap.getSceneId());
                }
                if (!probedMediaMetadataProbe.getHasVideo() || probedMediaMetadataProbe.getWidth() <= 0 || probedMediaMetadataProbe.getHeight() <= 0) {
                    throw new PreFlightException("INVALID_VIDEO_STREAM", "Aucune piste vidéo valide dans " + cap.getSceneId());
                }
                if (!CaptureDurationPolicy.INSTANCE.allowsFrozenTail(sceneSpec) && probedMediaMetadataProbe.getDurationUs() > 0 && probedMediaMetadataProbe.getDurationUs() + CaptureDurationPolicy.DURATION_TOLERANCE_US < jRequiredDurationUs) {
                    long j = 1000;
                    throw new PreFlightException("CAPTURE_TOO_SHORT", "Capture " + cap.getSceneId() + " trop courte (" + (probedMediaMetadataProbe.getDurationUs() / j) + " ms < " + (jRequiredDurationUs / j) + " ms requis)");
                }
                return new ValidatedCapture(cap.getSceneId(), cap.getFile(), lowerCase, probedMediaMetadataProbe.getWidth(), probedMediaMetadataProbe.getHeight(), probedMediaMetadataProbe.getDurationUs(), probedMediaMetadataProbe.getHasAudio(), probedMediaMetadataProbe.getRotation());
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    private final String extractOwnedSessionIdFromPath(File file) {
        int i;
        List listSplit$default = StringsKt.split$default((CharSequence) FilesKt.getInvariantSeparatorsPath(file), new char[]{'/'}, false, 0, 6, (Object) null);
        int size = listSplit$default.size() - 1;
        for (int i2 = 0; i2 < size; i2++) {
            String str = (String) listSplit$default.get(i2);
            if ((Intrinsics.areEqual(str, "sessions_tmp") || Intrinsics.areEqual(str, "captures")) && (i = i2 + 1) < listSplit$default.size()) {
                String str2 = (String) listSplit$default.get(i);
                if (!StringsKt.isBlank(str2) && !StringsKt.endsWith(str2, ".mp4", true)) {
                    return str2;
                }
            }
        }
        return null;
    }

    private final void verifyManifestHashes(File manifestFile, File rootDir) throws JSONException, IOException {
        JSONObject jSONObject = new JSONObject(FilesKt.readText$default(manifestFile, null, 1, null));
        File canonicalFile = rootDir.getCanonicalFile();
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("files");
        if (jSONArrayOptJSONArray == null) {
            jSONArrayOptJSONArray = jSONObject.optJSONArray("fichiers");
        }
        if (jSONArrayOptJSONArray != null) {
            int length = jSONArrayOptJSONArray.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                String strOptString = jSONObject2.optString("path", "");
                if (StringsKt.isBlank(strOptString)) {
                    strOptString = jSONObject2.getString("chemin");
                }
                String str = strOptString;
                String string = jSONObject2.getString("sha256");
                long jOptLong = jSONObject2.optLong("bytes", -1L);
                Intrinsics.checkNotNull(canonicalFile);
                Intrinsics.checkNotNull(str);
                File fileResolveSafeRelative = resolveSafeRelative(canonicalFile, str);
                if (!fileResolveSafeRelative.exists()) {
                    throw new PreFlightException("MANIFEST_FILE_MISSING", "Fichier du manifeste absent: " + str);
                }
                if (jOptLong >= 0 && fileResolveSafeRelative.length() != jOptLong) {
                    throw new PreFlightException("MANIFEST_SIZE_MISMATCH", "Taille invalide pour " + str + ": attendu=" + jOptLong + ", réel=" + fileResolveSafeRelative.length());
                }
                if (!StringsKt.equals(sha256File(fileResolveSafeRelative), string, true)) {
                    throw new PreFlightException("MANIFEST_HASH_MISMATCH", "Altération détectée sur " + str);
                }
            }
            return;
        }
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("fichiers");
        if (jSONObjectOptJSONObject == null) {
            return;
        }
        Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            String string2 = jSONObjectOptJSONObject.getString(next);
            Intrinsics.checkNotNull(canonicalFile);
            Intrinsics.checkNotNull(next);
            File fileResolveSafeRelative2 = resolveSafeRelative(canonicalFile, next);
            if (!fileResolveSafeRelative2.exists()) {
                throw new PreFlightException("MANIFEST_FILE_MISSING", "Fichier du manifeste absent: " + next);
            }
            if (!StringsKt.equals(sha256File(fileResolveSafeRelative2), string2, true)) {
                throw new PreFlightException("MANIFEST_HASH_MISMATCH", "Altération détectée sur " + next);
            }
        }
    }

    private final File resolveSafeRelative(File rootCanonical, String relPath) throws IOException {
        if (new File(relPath).isAbsolute() || StringsKt.contains$default((CharSequence) relPath, (CharSequence) "..", false, 2, (Object) null)) {
            throw new PreFlightException("UNSAFE_RELATIVE_PATH", "Chemin relatif non autorisé: " + relPath);
        }
        File canonicalFile = new File(rootCanonical, relPath).getCanonicalFile();
        String path = rootCanonical.getPath();
        Intrinsics.checkNotNullExpressionValue(path, "getPath(...)");
        String str = StringsKt.trimEnd(path, File.separatorChar) + File.separatorChar;
        if (!Intrinsics.areEqual(canonicalFile.getPath(), rootCanonical.getPath())) {
            String path2 = canonicalFile.getPath();
            Intrinsics.checkNotNullExpressionValue(path2, "getPath(...)");
            if (!StringsKt.startsWith$default(path2, str, false, 2, (Object) null)) {
                throw new PreFlightException("UNSAFE_RELATIVE_PATH", "Évasion de répertoire interdite: " + relPath);
            }
        }
        Intrinsics.checkNotNull(canonicalFile);
        return canonicalFile;
    }

    public final String sha256File(File file) throws NoSuchAlgorithmException, IOException {
        Intrinsics.checkNotNullParameter(file, "file");
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] bArr = new byte[16384];
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            FileInputStream fileInputStream2 = fileInputStream;
            while (true) {
                int i = fileInputStream2.read(bArr);
                if (i > 0) {
                    messageDigest.update(bArr, 0, i);
                } else {
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(fileInputStream, null);
                    byte[] bArrDigest = messageDigest.digest();
                    Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
                    return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, new Function1() { // from class: com.vitrinevideo.engine.timeline.PreFlightValidator$$ExternalSyntheticLambda0
                        @Override // kotlin.jvm.functions.Function1
                        public final Object invoke(Object obj) {
                            return PreFlightValidator.sha256File$lambda$14(((Byte) obj).byteValue());
                        }
                    }, 30, (Object) null);
                }
            }
        } finally {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence sha256File$lambda$14(byte b) {
        String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }
}
