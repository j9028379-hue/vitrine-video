package com.vitrinevideo.app.flow;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.engine.capture.CaptureSessionState;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.interpreter.BeautyT1ContractParser;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* compiled from: SessionLifecycleManager.kt */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010%\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\"\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010$\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\u0018\u00002\u00020\u0001B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\u0006\u0010,\u001a\u00020-J\f\u0010.\u001a\b\u0012\u0004\u0012\u00020\u00160/J\f\u00100\u001a\b\u0012\u0004\u0012\u00020\u00160/J\u000e\u00101\u001a\u0002022\u0006\u00103\u001a\u00020\u0016J\u000e\u00104\u001a\u0002022\u0006\u00105\u001a\u000206J\u0006\u00107\u001a\u00020\u0003J\u000e\u00108\u001a\u00020\u00032\u0006\u00109\u001a\u00020\u0016J\u001a\u0010:\u001a\u0002022\u0012\u0010;\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00160<J\u000e\u0010=\u001a\u0002022\u0006\u0010>\u001a\u00020?J\u000e\u0010@\u001a\u0002022\u0006\u0010A\u001a\u00020BJ\u000e\u0010C\u001a\u00020B2\u0006\u0010>\u001a\u00020?J\u000e\u0010D\u001a\u0002022\u0006\u0010>\u001a\u00020?J\u000e\u0010E\u001a\u00020F2\u0006\u00105\u001a\u000206J\u0006\u0010G\u001a\u000202J\u0016\u0010H\u001a\u00020\u00162\u0006\u0010I\u001a\u00020\u00032\u0006\u0010J\u001a\u00020\u0016J\u0010\u0010K\u001a\u0002022\b\b\u0002\u00103\u001a\u00020\u0016J\u0006\u0010L\u001a\u000202J\b\u0010M\u001a\u00020-H\u0002J\u0012\u0010N\u001a\u0002022\b\u0010O\u001a\u0004\u0018\u00010\u0016H\u0002J\b\u0010P\u001a\u000202H\u0002J\b\u0010Q\u001a\u000202H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\nR\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\nR\u0011\u0010\u000f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\nR\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\nR\u0011\u0010\u0013\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\nR\u001e\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u0015\u001a\u00020\u0016@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u001e\u0010\u001a\u001a\u00020\u00162\u0006\u0010\u0015\u001a\u00020\u0016@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0019R\u001e\u0010\u001d\u001a\u00020\u001c2\u0006\u0010\u0015\u001a\u00020\u001c@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u001d\u0010 \u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00160!¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010$\u001a\u00020%¢\u0006\b\n\u0000\u001a\u0004\b&\u0010'R\u001e\u0010(\u001a\u0012\u0012\u0004\u0012\u00020\u00160)j\b\u0012\u0004\u0012\u00020\u0016`*X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010+\u001a\u0012\u0012\u0004\u0012\u00020\u00160)j\b\u0012\u0004\u0012\u00020\u0016`*X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006R"}, d2 = {"Lcom/vitrinevideo/app/flow/SessionLifecycleManager;", "", "filesDir", "Ljava/io/File;", "executionMode", "Lcom/vitrinevideo/app/flow/AppExecutionMode;", "<init>", "(Ljava/io/File;Lcom/vitrinevideo/app/flow/AppExecutionMode;)V", "sessionsRootDir", "getSessionsRootDir", "()Ljava/io/File;", "legacyCapturesRootDir", "getLegacyCapturesRootDir", "checkpointsDir", "getCheckpointsDir", "activeCheckpointFile", "getActiveCheckpointFile", "legacyCheckpointFile", "getLegacyCheckpointFile", "closedSessionsFile", "getClosedSessionsFile", "value", "", "creationId", "getCreationId", "()Ljava/lang/String;", "templateId", "getTemplateId", "Lcom/vitrinevideo/app/flow/CreationSessionStatus;", NotificationCompat.CATEGORY_STATUS, "getStatus", "()Lcom/vitrinevideo/app/flow/CreationSessionStatus;", "responses", "", "getResponses", "()Ljava/util/Map;", "progression", "Lcom/vitrinevideo/app/flow/CaptureProgressionStateMachine;", "getProgression", "()Lcom/vitrinevideo/app/flow/CaptureProgressionStateMachine;", "closedSessionIds", "Ljava/util/LinkedHashSet;", "Lkotlin/collections/LinkedHashSet;", "consumedCaptureHashes", "initialize", "", "getClosedSessionIds", "", "getConsumedCaptureHashes", "selectTemplate", "", "newTemplateId", "configureForPackage", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "currentSessionCaptureDir", "allocateSceneCaptureFile", "sceneId", "updateResponses", "newResponses", "", "onGuideVisited", "sceneIndex", "", "onSceneRecordingCompleted", "take", "Lcom/vitrinevideo/app/flow/CapturedSceneTake;", "acceptScene", "retakeScene", "buildVerifiedRenderInputs", "Lcom/vitrinevideo/app/flow/VerifiedSessionRenderInputs;", "onRenderFailed", "onRenderSucceededAndVerified", "finalMp4File", "publishedLocation", "startNewBlankSession", "persistActiveCheckpoint", "tryRestoreUnfinishedCheckpoint", "sweepOrphanedTempSessions", "keepSessionId", "loadClosedRegistry", "trimAndSaveClosedRegistry", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class SessionLifecycleManager {
    private final File activeCheckpointFile;
    private final File checkpointsDir;
    private final LinkedHashSet<String> closedSessionIds;
    private final File closedSessionsFile;
    private final LinkedHashSet<String> consumedCaptureHashes;
    private String creationId;
    private final AppExecutionMode executionMode;
    private final File filesDir;
    private final File legacyCapturesRootDir;
    private final File legacyCheckpointFile;
    private final CaptureProgressionStateMachine progression;
    private final Map<String, String> responses;
    private final File sessionsRootDir;
    private CreationSessionStatus status;
    private String templateId;

    /* compiled from: SessionLifecycleManager.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[CreationSessionStatus.values().length];
            try {
                iArr[CreationSessionStatus.DRAFT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[CreationSessionStatus.RECORDING.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[CreationSessionStatus.READY_FOR_RENDER.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[CreationSessionStatus.RENDERING.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[CreationSessionStatus.FAILED_PRESERVED.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[CreationSessionStatus.COMPLETED_CLEANED.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public SessionLifecycleManager(File filesDir, AppExecutionMode executionMode) {
        Intrinsics.checkNotNullParameter(filesDir, "filesDir");
        Intrinsics.checkNotNullParameter(executionMode, "executionMode");
        this.filesDir = filesDir;
        this.executionMode = executionMode;
        this.sessionsRootDir = new File(filesDir, "sessions_tmp");
        this.legacyCapturesRootDir = new File(filesDir, "captures");
        File file = new File(filesDir, "checkpoints");
        this.checkpointsDir = file;
        this.activeCheckpointFile = new File(file, "active_session.json");
        this.legacyCheckpointFile = new File(file, "active_t3_session.json");
        this.closedSessionsFile = new File(file, "closed_sessions.json");
        String string = UUID.randomUUID().toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        this.creationId = string;
        this.templateId = "COMMERCE-T3";
        this.status = CreationSessionStatus.DRAFT;
        this.responses = new LinkedHashMap();
        this.progression = new CaptureProgressionStateMachine(null, executionMode, 1, 0 == true ? 1 : 0);
        this.closedSessionIds = new LinkedHashSet<>();
        this.consumedCaptureHashes = new LinkedHashSet<>();
    }

    public /* synthetic */ SessionLifecycleManager(File file, AppExecutionMode appExecutionMode, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(file, (i & 2) != 0 ? AppExecutionMode.REAL_APPLICATION : appExecutionMode);
    }

    public final File getSessionsRootDir() {
        return this.sessionsRootDir;
    }

    public final File getLegacyCapturesRootDir() {
        return this.legacyCapturesRootDir;
    }

    public final File getCheckpointsDir() {
        return this.checkpointsDir;
    }

    public final File getActiveCheckpointFile() {
        return this.activeCheckpointFile;
    }

    public final File getLegacyCheckpointFile() {
        return this.legacyCheckpointFile;
    }

    public final File getClosedSessionsFile() {
        return this.closedSessionsFile;
    }

    public final String getCreationId() {
        return this.creationId;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final CreationSessionStatus getStatus() {
        return this.status;
    }

    public final Map<String, String> getResponses() {
        return this.responses;
    }

    public final CaptureProgressionStateMachine getProgression() {
        return this.progression;
    }

    public final boolean initialize() {
        this.sessionsRootDir.mkdirs();
        this.checkpointsDir.mkdirs();
        loadClosedRegistry();
        this.legacyCheckpointFile.delete();
        boolean zTryRestoreUnfinishedCheckpoint = tryRestoreUnfinishedCheckpoint();
        sweepOrphanedTempSessions(zTryRestoreUnfinishedCheckpoint ? this.creationId : null);
        if (!zTryRestoreUnfinishedCheckpoint) {
            startNewBlankSession(this.templateId);
        }
        return zTryRestoreUnfinishedCheckpoint;
    }

    public final Set<String> getClosedSessionIds() {
        return CollectionsKt.toSet(this.closedSessionIds);
    }

    public final Set<String> getConsumedCaptureHashes() {
        return CollectionsKt.toSet(this.consumedCaptureHashes);
    }

    public final void selectTemplate(String newTemplateId) {
        Intrinsics.checkNotNullParameter(newTemplateId, "newTemplateId");
        if (!TemplateCatalogue.INSTANCE.isSupported(newTemplateId)) {
            throw new IllegalArgumentException(("Gabarit non pris en charge: " + newTemplateId).toString());
        }
        if (!Intrinsics.areEqual(this.templateId, newTemplateId) || TemplateCatalogue.INSTANCE.getBEAUTY_IDS().contains(newTemplateId)) {
            startNewBlankSession(newTemplateId);
        }
    }

    public final void configureForPackage(LoadedTemplatePackage pkg) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        if (Intrinsics.areEqual(pkg.getTemplateId(), this.templateId) || BeautyT1ContractParser.INSTANCE.isCompatiblePackageIdentity(pkg.getTemplateId(), this.templateId)) {
            this.progression.configureRequirements(pkg);
            List<Integer> listInvalidReadySceneIndexes = this.progression.invalidReadySceneIndexes();
            if (listInvalidReadySceneIndexes.isEmpty()) {
                return;
            }
            Iterator<T> it = listInvalidReadySceneIndexes.iterator();
            while (it.hasNext()) {
                this.progression.retakeScene(((Number) it.next()).intValue());
            }
            this.status = CreationSessionStatus.RECORDING;
            persistActiveCheckpoint();
        }
    }

    public final File currentSessionCaptureDir() {
        File file = new File(new File(this.sessionsRootDir, this.creationId), "captures");
        file.mkdirs();
        return file;
    }

    public final File allocateSceneCaptureFile(String sceneId) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        return new File(currentSessionCaptureDir(), sceneId + "_" + System.currentTimeMillis() + ".mp4");
    }

    public final void updateResponses(Map<String, String> newResponses) {
        Intrinsics.checkNotNullParameter(newResponses, "newResponses");
        this.responses.clear();
        this.responses.putAll(newResponses);
        if (this.status == CreationSessionStatus.COMPLETED_CLEANED) {
            this.status = CreationSessionStatus.DRAFT;
        }
        persistActiveCheckpoint();
    }

    public final void onGuideVisited(int sceneIndex) {
        this.progression.markGuideVisited(sceneIndex);
    }

    public final void onSceneRecordingCompleted(CapturedSceneTake take) {
        Intrinsics.checkNotNullParameter(take, "take");
        LinkedHashSet<String> linkedHashSet = this.consumedCaptureHashes;
        String lowerCase = take.getSha256().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (linkedHashSet.contains(lowerCase)) {
            throw new RealSessionViolationException("CONSUMED_CAPTURE_HASH_REUSED", "La capture " + take.getSceneId() + " provient d'une création déjà clôturée.");
        }
        this.progression.onRecordingCompleted(take);
        this.status = CreationSessionStatus.RECORDING;
    }

    public final CapturedSceneTake acceptScene(int sceneIndex) {
        CreationSessionStatus creationSessionStatus;
        CapturedSceneTake capturedSceneTakeAcceptScene = this.progression.acceptScene(sceneIndex);
        if (this.progression.isAllScenesValidated()) {
            creationSessionStatus = CreationSessionStatus.READY_FOR_RENDER;
        } else {
            creationSessionStatus = CreationSessionStatus.RECORDING;
        }
        this.status = creationSessionStatus;
        persistActiveCheckpoint();
        return capturedSceneTakeAcceptScene;
    }

    public final void retakeScene(int sceneIndex) {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        CapturedSceneTake reviewableTake = this.progression.getReviewableTake(sceneIndex);
        String filePath = reviewableTake != null ? reviewableTake.getFilePath() : null;
        this.progression.retakeScene(sceneIndex);
        String str = filePath;
        if (str != null && !StringsKt.isBlank(str)) {
            File file = new File(filePath);
            try {
                Result.Companion companion = Result.INSTANCE;
                SessionLifecycleManager sessionLifecycleManager = this;
                objM792constructorimpl = Result.m792constructorimpl(new File(this.sessionsRootDir, this.creationId).getCanonicalPath());
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl)) {
                objM792constructorimpl = null;
            }
            String str2 = (String) objM792constructorimpl;
            try {
                Result.Companion companion3 = Result.INSTANCE;
                SessionLifecycleManager sessionLifecycleManager2 = this;
                objM792constructorimpl2 = Result.m792constructorimpl(file.getCanonicalPath());
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th2));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl2)) {
                objM792constructorimpl2 = null;
            }
            String str3 = (String) objM792constructorimpl2;
            if (str2 != null && str3 != null && StringsKt.startsWith$default(str3, str2, false, 2, (Object) null)) {
                List<CapturedSceneTake> listAllValidatedTakes = this.progression.allValidatedTakes();
                if ((listAllValidatedTakes instanceof Collection) && listAllValidatedTakes.isEmpty()) {
                    file.delete();
                } else {
                    Iterator<T> it = listAllValidatedTakes.iterator();
                    while (it.hasNext()) {
                        if (Intrinsics.areEqual(((CapturedSceneTake) it.next()).getFilePath(), filePath)) {
                            break;
                        }
                    }
                    file.delete();
                }
            }
        }
        this.status = CreationSessionStatus.RECORDING;
        persistActiveCheckpoint();
    }

    public final VerifiedSessionRenderInputs buildVerifiedRenderInputs(LoadedTemplatePackage pkg) throws IOException {
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        if (this.closedSessionIds.contains(this.creationId)) {
            throw new RealSessionViolationException("SESSION_ALREADY_CLOSED", "La session " + this.creationId + " est déjà clôturée ; démarrez une nouvelle création.");
        }
        List<CapturedSceneTake> listAllValidatedTakes = this.progression.allValidatedTakes();
        Pair<Map<String, String>, List<SceneCaptureDescriptor>> pairVerifyAndBuildDescriptors = RealSessionGuard.INSTANCE.verifyAndBuildDescriptors(this.executionMode, pkg, this.creationId, this.responses, listAllValidatedTakes);
        Map<String, String> mapComponent1 = pairVerifyAndBuildDescriptors.component1();
        List<SceneCaptureDescriptor> listComponent2 = pairVerifyAndBuildDescriptors.component2();
        try {
            Result.Companion companion = Result.INSTANCE;
            SessionLifecycleManager sessionLifecycleManager = this;
            objM792constructorimpl = Result.m792constructorimpl(currentSessionCaptureDir().getCanonicalPath());
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = null;
        }
        String str = (String) objM792constructorimpl;
        for (CapturedSceneTake capturedSceneTake : listAllValidatedTakes) {
            try {
                Result.Companion companion3 = Result.INSTANCE;
                SessionLifecycleManager sessionLifecycleManager2 = this;
                objM792constructorimpl2 = Result.m792constructorimpl(new File(capturedSceneTake.getFilePath()).getCanonicalPath());
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th2));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl2)) {
                objM792constructorimpl2 = null;
            }
            String str2 = (String) objM792constructorimpl2;
            if (str != null && str2 != null && !StringsKt.startsWith$default(str2, str, false, 2, (Object) null)) {
                throw new RealSessionViolationException("CROSS_SESSION_FILE_OWNERSHIP_VIOLATION", "La scène " + capturedSceneTake.getSceneId() + " n'appartient pas au dossier de la session courante (" + this.creationId + ").");
            }
            LinkedHashSet<String> linkedHashSet = this.consumedCaptureHashes;
            String lowerCase = capturedSceneTake.getSha256().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (linkedHashSet.contains(lowerCase)) {
                throw new RealSessionViolationException("OLD_SESSION_HASH_REUSED", "La capture " + capturedSceneTake.getSceneId() + " provient d'une création déjà terminée.");
            }
        }
        this.status = CreationSessionStatus.RENDERING;
        return new VerifiedSessionRenderInputs(this.creationId, mapComponent1, listComponent2, CollectionsKt.toSet(this.closedSessionIds), CollectionsKt.toSet(this.consumedCaptureHashes));
    }

    public final void onRenderFailed() {
        this.status = CreationSessionStatus.FAILED_PRESERVED;
        persistActiveCheckpoint();
    }

    public final String onRenderSucceededAndVerified(File finalMp4File, String publishedLocation) {
        Intrinsics.checkNotNullParameter(finalMp4File, "finalMp4File");
        Intrinsics.checkNotNullParameter(publishedLocation, "publishedLocation");
        if (!finalMp4File.exists() || !finalMp4File.isFile() || finalMp4File.length() <= 0) {
            throw new IllegalArgumentException(("Le MP4 final vérifié doit exister avant la clôture de session: " + finalMp4File.getPath()).toString());
        }
        if (StringsKt.isBlank(publishedLocation)) {
            throw new IllegalArgumentException("La sauvegarde permanente du MP4 final doit être confirmée avant la clôture de session.".toString());
        }
        String str = this.creationId;
        this.closedSessionIds.add(str);
        for (CapturedSceneTake capturedSceneTake : this.progression.allValidatedTakes()) {
            if (!StringsKt.isBlank(capturedSceneTake.getSha256())) {
                LinkedHashSet<String> linkedHashSet = this.consumedCaptureHashes;
                String lowerCase = capturedSceneTake.getSha256().toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                linkedHashSet.add(lowerCase);
            }
        }
        trimAndSaveClosedRegistry();
        FilesKt.deleteRecursively(new File(this.sessionsRootDir, str));
        FilesKt.deleteRecursively(new File(this.legacyCapturesRootDir, str));
        this.activeCheckpointFile.delete();
        this.legacyCheckpointFile.delete();
        this.progression.clearAll();
        this.responses.clear();
        this.creationId = UUID.randomUUID().toString();
        this.status = CreationSessionStatus.DRAFT;
        return str;
    }

    public static /* synthetic */ void startNewBlankSession$default(SessionLifecycleManager sessionLifecycleManager, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = sessionLifecycleManager.templateId;
        }
        sessionLifecycleManager.startNewBlankSession(str);
    }

    public final void startNewBlankSession(String newTemplateId) {
        Intrinsics.checkNotNullParameter(newTemplateId, "newTemplateId");
        String str = this.creationId;
        FilesKt.deleteRecursively(new File(this.sessionsRootDir, str));
        FilesKt.deleteRecursively(new File(this.legacyCapturesRootDir, str));
        this.activeCheckpointFile.delete();
        this.legacyCheckpointFile.delete();
        this.progression.clearAll();
        this.progression.clearRequirements();
        this.responses.clear();
        this.templateId = newTemplateId;
        this.creationId = UUID.randomUUID().toString();
        this.status = CreationSessionStatus.DRAFT;
    }

    public final void persistActiveCheckpoint() {
        CaptureSessionState captureSessionState;
        if (this.status == CreationSessionStatus.COMPLETED_CLEANED) {
            this.activeCheckpointFile.delete();
            return;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            SessionLifecycleManager sessionLifecycleManager = this;
            this.checkpointsDir.mkdirs();
            switch (WhenMappings.$EnumSwitchMapping$0[this.status.ordinal()]) {
                case 1:
                    captureSessionState = CaptureSessionState.RECORDING;
                    break;
                case 2:
                    captureSessionState = CaptureSessionState.RECORDING;
                    break;
                case 3:
                case 4:
                    captureSessionState = CaptureSessionState.READY_FOR_RENDER;
                    break;
                case 5:
                    captureSessionState = CaptureSessionState.FAILED;
                    break;
                case 6:
                    captureSessionState = CaptureSessionState.RENDERED;
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("creation_id", this.creationId);
            jSONObject.put("template_id", this.templateId);
            jSONObject.put(NotificationCompat.CATEGORY_STATUS, this.status.name());
            jSONObject.put("session_state", captureSessionState.name());
            JSONObject jSONObject2 = new JSONObject();
            for (Map.Entry<String, String> entry : this.responses.entrySet()) {
                jSONObject2.put(entry.getKey(), entry.getValue());
            }
            Unit unit = Unit.INSTANCE;
            jSONObject.put("responses", jSONObject2);
            JSONArray jSONArray = new JSONArray();
            for (CapturedSceneTake capturedSceneTake : this.progression.allValidatedTakes()) {
                JSONObject jSONObject3 = new JSONObject();
                jSONObject3.put("scene_index", capturedSceneTake.getSceneIndex());
                jSONObject3.put("scene_id", capturedSceneTake.getSceneId());
                jSONObject3.put("file_path", capturedSceneTake.getFilePath());
                jSONObject3.put("duration_us", capturedSceneTake.getDurationUs());
                jSONObject3.put("width", capturedSceneTake.getWidth());
                jSONObject3.put("height", capturedSceneTake.getHeight());
                jSONObject3.put("rotation", capturedSceneTake.getRotation());
                jSONObject3.put("audio_present", capturedSceneTake.getAudioPresent());
                jSONObject3.put("sha256", capturedSceneTake.getSha256());
                jSONObject3.put("source", capturedSceneTake.getSource().name());
                jSONObject3.put("validated_by_merchant", capturedSceneTake.getValidatedByMerchant());
                jSONObject3.put("recorded_at_epoch_ms", capturedSceneTake.getRecordedAtEpochMs());
                jSONArray.put(jSONObject3);
            }
            Unit unit2 = Unit.INSTANCE;
            jSONObject.put("captures", jSONArray);
            File file = this.activeCheckpointFile;
            String string = jSONObject.toString(2);
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            FilesKt.writeText$default(file, string, null, 2, null);
            Result.m792constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
    }

    private final boolean tryRestoreUnfinishedCheckpoint() {
        Object objM792constructorimpl;
        JSONObject jSONObject;
        boolean z;
        Object obj;
        String string;
        String strOptString;
        String strOptString2;
        Object objM792constructorimpl2;
        Object objM792constructorimpl3;
        Object objM792constructorimpl4;
        Object objM792constructorimpl5;
        String str;
        JSONArray jSONArray;
        String str2;
        int i;
        String str3 = "optString(...)";
        boolean z2 = false;
        if (!this.activeCheckpointFile.exists()) {
            return false;
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            SessionLifecycleManager sessionLifecycleManager = this;
            z = true;
            obj = null;
            jSONObject = new JSONObject(FilesKt.readText$default(this.activeCheckpointFile, null, 1, null));
            String strOptString3 = jSONObject.optString("creation_id", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            string = StringsKt.trim((CharSequence) strOptString3).toString();
            strOptString = jSONObject.optString(NotificationCompat.CATEGORY_STATUS, "");
            strOptString2 = jSONObject.optString("session_state", "");
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (!StringsKt.isBlank(string) && !this.closedSessionIds.contains(string) && !Intrinsics.areEqual(strOptString, "COMPLETED_CLEANED") && !Intrinsics.areEqual(strOptString2, "RENDERED")) {
            this.creationId = string;
            this.templateId = jSONObject.optString("template_id", "COMMERCE-T3");
            try {
                Result.Companion companion3 = Result.INSTANCE;
                Intrinsics.checkNotNull(strOptString);
                objM792constructorimpl2 = Result.m792constructorimpl(CreationSessionStatus.valueOf(strOptString));
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th2));
            }
            CreationSessionStatus creationSessionStatus = CreationSessionStatus.DRAFT;
            if (Result.m798isFailureimpl(objM792constructorimpl2)) {
                objM792constructorimpl2 = creationSessionStatus;
            }
            this.status = (CreationSessionStatus) objM792constructorimpl2;
            this.responses.clear();
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("responses");
            if (jSONObjectOptJSONObject != null) {
                Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    this.responses.put(next, jSONObjectOptJSONObject.optString(next, ""));
                }
            }
            this.progression.clearAll();
            try {
                Result.Companion companion5 = Result.INSTANCE;
                objM792constructorimpl3 = Result.m792constructorimpl(currentSessionCaptureDir().getCanonicalPath());
            } catch (Throwable th3) {
                Result.Companion companion6 = Result.INSTANCE;
                objM792constructorimpl3 = Result.m792constructorimpl(ResultKt.createFailure(th3));
            }
            if (Result.m798isFailureimpl(objM792constructorimpl3)) {
                objM792constructorimpl3 = null;
            }
            String str4 = (String) objM792constructorimpl3;
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("captures");
            if (jSONArrayOptJSONArray != null) {
                int length = jSONArrayOptJSONArray.length();
                int i2 = 0;
                while (i2 < length) {
                    JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i2);
                    String strOptString4 = jSONObject2.optString("file_path", "");
                    File file = new File(strOptString4);
                    try {
                        Result.Companion companion7 = Result.INSTANCE;
                        objM792constructorimpl4 = Result.m792constructorimpl(file.getCanonicalPath());
                    } catch (Throwable th4) {
                        Result.Companion companion8 = Result.INSTANCE;
                        objM792constructorimpl4 = Result.m792constructorimpl(ResultKt.createFailure(th4));
                    }
                    if (Result.m798isFailureimpl(objM792constructorimpl4)) {
                        objM792constructorimpl4 = obj;
                    }
                    String str5 = (String) objM792constructorimpl4;
                    boolean z3 = (str4 == null || str5 == null || !StringsKt.startsWith$default(str5, str4, z2, 2, obj)) ? z2 : z;
                    String strOptString5 = jSONObject2.optString("source", "CAMERAX_REAL");
                    try {
                        Result.Companion companion9 = Result.INSTANCE;
                        Intrinsics.checkNotNull(strOptString5);
                        objM792constructorimpl5 = Result.m792constructorimpl(CaptureSource.valueOf(strOptString5));
                    } catch (Throwable th5) {
                        Result.Companion companion10 = Result.INSTANCE;
                        objM792constructorimpl5 = Result.m792constructorimpl(ResultKt.createFailure(th5));
                    }
                    if (Result.m798isFailureimpl(objM792constructorimpl5)) {
                        objM792constructorimpl5 = obj;
                    }
                    CaptureSource captureSource = (CaptureSource) objM792constructorimpl5;
                    if (z3 && captureSource == CaptureSource.CAMERAX_REAL && file.exists() && file.length() > 0) {
                        int i3 = jSONObject2.getInt("scene_index");
                        String string2 = jSONObject2.getString("scene_id");
                        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                        Intrinsics.checkNotNull(strOptString4);
                        long jOptLong = jSONObject2.optLong("duration_us", 0L);
                        int iOptInt = jSONObject2.optInt("width", 0);
                        int iOptInt2 = jSONObject2.optInt("height", 0);
                        jSONArray = jSONArrayOptJSONArray;
                        int iOptInt3 = jSONObject2.optInt("rotation", 0);
                        boolean zOptBoolean = jSONObject2.optBoolean("audio_present", false);
                        String strOptString6 = jSONObject2.optString("sha256", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString6, str3);
                        str = str3;
                        str2 = str4;
                        i = length;
                        CapturedSceneTake capturedSceneTake = new CapturedSceneTake(i3, string2, strOptString4, jOptLong, iOptInt, iOptInt2, iOptInt3, zOptBoolean, strOptString6, captureSource, jSONObject2.optBoolean("validated_by_merchant", false), jSONObject2.optLong("recorded_at_epoch_ms", 0L));
                        LinkedHashSet<String> linkedHashSet = this.consumedCaptureHashes;
                        String lowerCase = capturedSceneTake.getSha256().toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        if (!linkedHashSet.contains(lowerCase)) {
                            this.progression.restoreValidatedTake(capturedSceneTake);
                        }
                    } else {
                        str = str3;
                        jSONArray = jSONArrayOptJSONArray;
                        str2 = str4;
                        i = length;
                    }
                    i2++;
                    str4 = str2;
                    jSONArrayOptJSONArray = jSONArray;
                    str3 = str;
                    length = i;
                    z2 = false;
                    z = true;
                    obj = null;
                }
            }
            objM792constructorimpl = Result.m792constructorimpl(Boolean.valueOf((this.responses.isEmpty() && this.progression.allValidatedTakes().isEmpty()) ? false : true));
            if (Result.m795exceptionOrNullimpl(objM792constructorimpl) != null) {
                this.activeCheckpointFile.delete();
                objM792constructorimpl = false;
            }
            return ((Boolean) objM792constructorimpl).booleanValue();
        }
        this.activeCheckpointFile.delete();
        return false;
    }

    private final void sweepOrphanedTempSessions(String keepSessionId) {
        File[] fileArrListFiles;
        File[] fileArrListFiles2;
        if (this.sessionsRootDir.exists() && (fileArrListFiles2 = this.sessionsRootDir.listFiles()) != null) {
            for (File file : fileArrListFiles2) {
                if (file.isDirectory() && !Intrinsics.areEqual(file.getName(), keepSessionId)) {
                    Intrinsics.checkNotNull(file);
                    FilesKt.deleteRecursively(file);
                }
            }
        }
        if (!this.legacyCapturesRootDir.exists() || (fileArrListFiles = this.legacyCapturesRootDir.listFiles()) == null) {
            return;
        }
        for (File file2 : fileArrListFiles) {
            if (file2.isDirectory() && !Intrinsics.areEqual(file2.getName(), keepSessionId)) {
                Intrinsics.checkNotNull(file2);
                FilesKt.deleteRecursively(file2);
            }
        }
    }

    private final void loadClosedRegistry() {
        this.closedSessionIds.clear();
        this.consumedCaptureHashes.clear();
        if (this.closedSessionsFile.exists()) {
            try {
                Result.Companion companion = Result.INSTANCE;
                SessionLifecycleManager sessionLifecycleManager = this;
                JSONObject jSONObject = new JSONObject(FilesKt.readText$default(this.closedSessionsFile, null, 1, null));
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("closed_session_ids");
                if (jSONArrayOptJSONArray != null) {
                    int length = jSONArrayOptJSONArray.length();
                    for (int i = 0; i < length; i++) {
                        String strOptString = jSONArrayOptJSONArray.optString(i, "");
                        Intrinsics.checkNotNull(strOptString);
                        if (!StringsKt.isBlank(strOptString)) {
                            this.closedSessionIds.add(strOptString);
                        }
                    }
                }
                JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("consumed_capture_sha256s");
                if (jSONArrayOptJSONArray2 != null) {
                    int length2 = jSONArrayOptJSONArray2.length();
                    for (int i2 = 0; i2 < length2; i2++) {
                        String strOptString2 = jSONArrayOptJSONArray2.optString(i2, "");
                        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                        String lowerCase = strOptString2.toLowerCase(Locale.ROOT);
                        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                        if (!StringsKt.isBlank(lowerCase)) {
                            this.consumedCaptureHashes.add(lowerCase);
                        }
                    }
                }
                Result.m792constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                Result.m792constructorimpl(ResultKt.createFailure(th));
            }
        }
    }

    private final void trimAndSaveClosedRegistry() {
        String str;
        String str2;
        while (this.closedSessionIds.size() > 100 && (str2 = (String) CollectionsKt.firstOrNull(this.closedSessionIds)) != null) {
            this.closedSessionIds.remove(str2);
        }
        while (this.consumedCaptureHashes.size() > 400 && (str = (String) CollectionsKt.firstOrNull(this.consumedCaptureHashes)) != null) {
            this.consumedCaptureHashes.remove(str);
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            SessionLifecycleManager sessionLifecycleManager = this;
            this.checkpointsDir.mkdirs();
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("closed_session_ids", new JSONArray((Collection) CollectionsKt.toList(this.closedSessionIds)));
            jSONObject.put("consumed_capture_sha256s", new JSONArray((Collection) CollectionsKt.toList(this.consumedCaptureHashes)));
            File file = this.closedSessionsFile;
            String string = jSONObject.toString(2);
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            FilesKt.writeText$default(file, string, null, 2, null);
            Result.m792constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
    }
}
