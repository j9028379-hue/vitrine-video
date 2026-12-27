package com.vitrinevideo.engine.api;

import android.content.Context;
import androidx.media3.transformer.ExportException;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.capabilities.EngineCapabilities;
import com.vitrinevideo.engine.capabilities.UnsupportedCapabilityException;
import com.vitrinevideo.engine.capture.CapturePermissionsSnapshot;
import com.vitrinevideo.engine.capture.GuidedCaptureSession;
import com.vitrinevideo.engine.capture.GuidedCaptureValidationException;
import com.vitrinevideo.engine.capture.GuidedCaptureValidator;
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor;
import com.vitrinevideo.engine.export.Media3RenderPipeline;
import com.vitrinevideo.engine.form.AssembledTemplateJob;
import com.vitrinevideo.engine.form.TemplateFormValidationException;
import com.vitrinevideo.engine.form.TemplateJobAssembler;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import com.vitrinevideo.engine.pkg.TemplatePackageException;
import com.vitrinevideo.engine.pkg.TemplatePackageLoader;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import com.vitrinevideo.engine.video.CodecProbeSummary;
import com.vitrinevideo.engine.video.LowRamEncoderFactory;
import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONException;

/* compiled from: VitrineRenderEngine.kt */
@Metadata(d1 = {"\u0000\u0098\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0003\n\u0002\b\n\u0018\u00002\u00020\u0001B\u0019\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\u0018\u0010\n\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\r0\f0\u000bJ\u0006\u0010\u000e\u001a\u00020\u000fJ\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013J\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00130\f2\u0006\u0010\u0015\u001a\u00020\u0016JX\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\r2\u0012\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\r0\u001d2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001f0\u000b2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020!2\u000e\b\u0002\u0010#\u001a\b\u0012\u0004\u0012\u00020$0\u000bJ\u0086\u0001\u0010%\u001a\u00020&2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\r2\u0012\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\r0\u001d2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001f0\u000b2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020!2\u000e\b\u0002\u0010#\u001a\b\u0012\u0004\u0012\u00020$0\u000b2\n\b\u0002\u0010'\u001a\u0004\u0018\u00010(2\u000e\b\u0002\u0010)\u001a\b\u0012\u0004\u0012\u00020\r0*2\u000e\b\u0002\u0010+\u001a\b\u0012\u0004\u0012\u00020\r0*H\u0007Jl\u0010,\u001a\u00020&2\u0006\u0010-\u001a\u00020!2\u0006\u0010.\u001a\u00020!2\u0006\u0010\u001b\u001a\u00020\r2\u0012\u0010\u001c\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\r0\u001d2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u001f0\u000b2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020!2\u000e\b\u0002\u0010#\u001a\b\u0012\u0004\u0012\u00020$0\u000b2\n\b\u0002\u0010'\u001a\u0004\u0018\u00010(J\u001a\u0010/\u001a\u00020&2\u0006\u0010\u0015\u001a\u00020\u00162\n\b\u0002\u0010'\u001a\u0004\u0018\u00010(J\u0006\u00100\u001a\u000201J\u001a\u00102\u001a\u00020&2\u0006\u0010\u0012\u001a\u00020\u00132\n\b\u0002\u0010'\u001a\u0004\u0018\u00010(J\"\u00103\u001a\u0002042\u0006\u0010 \u001a\u00020!2\u0006\u00105\u001a\u0002062\b\u0010'\u001a\u0004\u0018\u00010(H\u0003J[\u00107\u001a\u0002042\u0006\u0010 \u001a\u00020!2\u0006\u00108\u001a\u00020\r2\u0006\u00109\u001a\u00020\r2\u0006\u0010:\u001a\u00020\r2\b\u0010'\u001a\u0004\u0018\u00010(2\n\b\u0002\u0010;\u001a\u0004\u0018\u00010$2\n\b\u0002\u0010<\u001a\u0004\u0018\u00010\r2\n\b\u0002\u0010=\u001a\u0004\u0018\u00010\rH\u0002¢\u0006\u0002\u0010>J\u0010\u0010?\u001a\u0002012\u0006\u0010 \u001a\u00020!H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006@"}, d2 = {"Lcom/vitrinevideo/engine/api/VitrineRenderEngine;", "", "context", "Landroid/content/Context;", "config", "Lcom/vitrinevideo/engine/api/EngineConfig;", "<init>", "(Landroid/content/Context;Lcom/vitrinevideo/engine/api/EngineConfig;)V", "activePipeline", "Lcom/vitrinevideo/engine/export/Media3RenderPipeline;", "supportedCapabilities", "", "Lkotlin/Pair;", "", "probeDeviceCodecs", "Lcom/vitrinevideo/engine/video/CodecProbeSummary;", "validateOnly", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "request", "Lcom/vitrinevideo/engine/api/RenderRequest;", "validateGuidedSession", "session", "Lcom/vitrinevideo/engine/capture/GuidedCaptureSession;", "validatePackageJob", "Lcom/vitrinevideo/engine/form/AssembledTemplateJob;", "pkg", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "sessionId", "responses", "", "captures", "Lcom/vitrinevideo/engine/capture/SceneCaptureDescriptor;", "outputDir", "Ljava/io/File;", "rotationDbFile", "visitedScreens", "", "renderPackage", "Lcom/vitrinevideo/engine/api/RenderOutcome;", "listener", "Lcom/vitrinevideo/engine/api/RenderListener;", "rejectedPreviousSessionIds", "", "rejectedPreviousCaptureSha256s", "renderZipPackage", "templateZip", "packageStorageRoot", "renderGuidedSession", "cancel", "", "render", "failFromThrowable", "Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "t", "", "fail", "stage", "code", "message", "errorCode", "causeClass", "causeChain", "(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/vitrinevideo/engine/api/RenderListener;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)Lcom/vitrinevideo/engine/api/RenderOutcome$Failure;", "sweepOrphanedTempDirs", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineRenderEngine {
    private Media3RenderPipeline activePipeline;
    private final EngineConfig config;
    private final Context context;

    public final RenderOutcome renderPackage(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        return renderPackage$default(this, pkg, sessionId, responses, captures, outputDir, rotationDbFile, null, null, null, null, 960, null);
    }

    public final RenderOutcome renderPackage(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        return renderPackage$default(this, pkg, sessionId, responses, captures, outputDir, rotationDbFile, visitedScreens, null, null, null, 896, null);
    }

    public final RenderOutcome renderPackage(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens, RenderListener renderListener) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        return renderPackage$default(this, pkg, sessionId, responses, captures, outputDir, rotationDbFile, visitedScreens, renderListener, null, null, 768, null);
    }

    public final RenderOutcome renderPackage(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens, RenderListener renderListener, Set<String> rejectedPreviousSessionIds) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        return renderPackage$default(this, pkg, sessionId, responses, captures, outputDir, rotationDbFile, visitedScreens, renderListener, rejectedPreviousSessionIds, null, 512, null);
    }

    public VitrineRenderEngine(Context context, EngineConfig config) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(config, "config");
        this.context = context;
        this.config = config;
    }

    /*  JADX ERROR: NullPointerException in pass: InitCodeVariables
        java.lang.NullPointerException: Cannot invoke "jadx.core.dex.instructions.args.SSAVar.getPhiList()" because "resultVar" is null
        	at jadx.core.dex.visitors.InitCodeVariables.collectConnectedVars(InitCodeVariables.java:119)
        	at jadx.core.dex.visitors.InitCodeVariables.setCodeVar(InitCodeVariables.java:82)
        	at jadx.core.dex.visitors.InitCodeVariables.initCodeVar(InitCodeVariables.java:74)
        	at jadx.core.dex.visitors.InitCodeVariables.initCodeVars(InitCodeVariables.java:48)
        	at jadx.core.dex.visitors.InitCodeVariables.visit(InitCodeVariables.java:29)
        */
    public /* synthetic */ VitrineRenderEngine(android.content.Context r19, com.vitrinevideo.engine.api.EngineConfig r20, int r21, kotlin.jvm.internal.DefaultConstructorMarker r22) {
        /*
            r18 = this;
            r0 = r21 & 2
            if (r0 == 0) goto L21
            com.vitrinevideo.engine.api.EngineConfig r0 = new com.vitrinevideo.engine.api.EngineConfig
            r1 = r0
            r16 = 4095(0xfff, float:5.738E-42)
            r17 = 0
            r2 = 0
            r4 = 0
            r5 = 0
            r6 = 0
            r7 = 0
            r8 = 0
            r9 = 0
            r10 = 0
            r11 = 0
            r12 = 0
            r13 = 0
            r15 = 0
            r1.<init>(r2, r4, r5, r6, r7, r8, r9, r10, r11, r12, r13, r15, r16, r17)
            r1 = r18
            r2 = r19
            goto L27
        L21:
            r1 = r18
            r2 = r19
            r0 = r20
        L27:
            r1.<init>(r2, r0)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.api.VitrineRenderEngine.<init>(android.content.Context, com.vitrinevideo.engine.api.EngineConfig, int, kotlin.jvm.internal.DefaultConstructorMarker):void");
    }

    public final List<Pair<String, String>> supportedCapabilities() {
        return EngineCapabilities.INSTANCE.catalogSummary();
    }

    public final CodecProbeSummary probeDeviceCodecs() {
        return LowRamEncoderFactory.INSTANCE.probeDeviceCodecs();
    }

    public final RenderPlan validateOnly(RenderRequest request) {
        Intrinsics.checkNotNullParameter(request, "request");
        RenderPlan partition$default = UniversalJsonInterpreter.parsePartition$default(UniversalJsonInterpreter.INSTANCE, request.getPartitionJsonFile(), null, 2, null);
        File audioProfileJsonFile = request.getAudioProfileJsonFile();
        PreFlightValidator.validate$default(PreFlightValidator.INSTANCE, this.context, request, partition$default, audioProfileJsonFile != null ? UniversalJsonInterpreter.parseAudioProfile$default(UniversalJsonInterpreter.INSTANCE, audioProfileJsonFile, null, 2, null) : null, this.config, null, 32, null);
        return partition$default;
    }

    public final Pair<RenderPlan, RenderRequest> validateGuidedSession(GuidedCaptureSession session) {
        Intrinsics.checkNotNullParameter(session, "session");
        Pair pairValidateAndMap$default = GuidedCaptureValidator.validateAndMap$default(GuidedCaptureValidator.INSTANCE, session, this.config, null, 4, null);
        RenderPlan renderPlan = (RenderPlan) pairValidateAndMap$default.component1();
        RenderRequest renderRequest = (RenderRequest) pairValidateAndMap$default.component2();
        File audioProfileJsonFile = renderRequest.getAudioProfileJsonFile();
        PreFlightValidator.validate$default(PreFlightValidator.INSTANCE, this.context, renderRequest, renderPlan, audioProfileJsonFile != null ? UniversalJsonInterpreter.parseAudioProfile$default(UniversalJsonInterpreter.INSTANCE, audioProfileJsonFile, null, 2, null) : null, this.config, null, 32, null);
        return TuplesKt.to(renderPlan, renderRequest);
    }

    public final AssembledTemplateJob validatePackageJob(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens) throws JSONException, NoSuchAlgorithmException, IOException {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        AssembledTemplateJob assembledTemplateJobAssemble = TemplateJobAssembler.INSTANCE.assemble(pkg, sessionId, responses, captures, outputDir, rotationDbFile, (128 & 64) != 0 ? CollectionsKt.emptyList() : visitedScreens, (128 & 128) != 0 ? new CapturePermissionsSnapshot(false, false, 3, null) : null, (128 & 256) != 0 ? SetsKt.emptySet() : null, (128 & 512) != 0 ? SetsKt.emptySet() : null);
        PreFlightValidator.validate$default(PreFlightValidator.INSTANCE, this.context, assembledTemplateJobAssemble.getRenderRequest(), pkg.getRenderPlan(), pkg.getAudioProfile(), this.config, null, 32, null);
        return assembledTemplateJobAssemble;
    }

    public static /* synthetic */ RenderOutcome renderPackage$default(VitrineRenderEngine vitrineRenderEngine, LoadedTemplatePackage loadedTemplatePackage, String str, Map map, List list, File file, File file2, List list2, RenderListener renderListener, Set set, Set set2, int i, Object obj) {
        return vitrineRenderEngine.renderPackage(loadedTemplatePackage, str, map, list, file, file2, (i & 64) != 0 ? CollectionsKt.emptyList() : list2, (i & 128) != 0 ? null : renderListener, (i & 256) != 0 ? SetsKt.emptySet() : set, (i & 512) != 0 ? SetsKt.emptySet() : set2);
    }

    public final RenderOutcome renderPackage(LoadedTemplatePackage pkg, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens, RenderListener listener, Set<String> rejectedPreviousSessionIds, Set<String> rejectedPreviousCaptureSha256s) {
        Intrinsics.checkNotNullParameter(pkg, "pkg");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        Intrinsics.checkNotNullParameter(rejectedPreviousSessionIds, "rejectedPreviousSessionIds");
        Intrinsics.checkNotNullParameter(rejectedPreviousCaptureSha256s, "rejectedPreviousCaptureSha256s");
        if (listener != null) {
            try {
                listener.onProgress(new RenderProgress(RenderStage.PREFLIGHT, 2, "Assemblage et validation du RenderJob"));
            } catch (TemplateFormValidationException e) {
                String code = e.getCode();
                String message = e.getMessage();
                if (message == null) {
                    message = "Réponses ou captures invalides";
                }
                return fail$default(this, outputDir, "FORM_AND_JOB_CONTRACT", code, message, listener, null, null, null, 224, null);
            } catch (TemplatePackageException e2) {
                String code2 = e2.getCode();
                String message2 = e2.getMessage();
                if (message2 == null) {
                    message2 = "Paquet gabarit invalide";
                }
                return fail$default(this, outputDir, "TEMPLATE_PACKAGE", code2, message2, listener, null, null, null, 224, null);
            } catch (Throwable th) {
                return failFromThrowable(outputDir, th, listener);
            }
        }
        AssembledTemplateJob assembledTemplateJobAssemble = TemplateJobAssembler.INSTANCE.assemble(pkg, sessionId, responses, captures, outputDir, rotationDbFile, (128 & 64) != 0 ? CollectionsKt.emptyList() : visitedScreens, (128 & 128) != 0 ? new CapturePermissionsSnapshot(false, false, 3, null) : null, (128 & 256) != 0 ? SetsKt.emptySet() : rejectedPreviousSessionIds, (128 & 512) != 0 ? SetsKt.emptySet() : rejectedPreviousCaptureSha256s);
        outputDir.mkdirs();
        File file = new File(outputDir, "job.json");
        String string = assembledTemplateJobAssemble.getJobJson().toString(2);
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        FilesKt.writeText$default(file, string, null, 2, null);
        return renderGuidedSession(assembledTemplateJobAssemble.getGuidedSession(), listener);
    }

    public final RenderOutcome renderZipPackage(File templateZip, File packageStorageRoot, String sessionId, Map<String, String> responses, List<SceneCaptureDescriptor> captures, File outputDir, File rotationDbFile, List<Integer> visitedScreens, RenderListener listener) {
        Intrinsics.checkNotNullParameter(templateZip, "templateZip");
        Intrinsics.checkNotNullParameter(packageStorageRoot, "packageStorageRoot");
        Intrinsics.checkNotNullParameter(sessionId, "sessionId");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(captures, "captures");
        Intrinsics.checkNotNullParameter(outputDir, "outputDir");
        Intrinsics.checkNotNullParameter(rotationDbFile, "rotationDbFile");
        Intrinsics.checkNotNullParameter(visitedScreens, "visitedScreens");
        if (listener != null) {
            try {
                listener.onProgress(new RenderProgress(RenderStage.PREFLIGHT, 1, "Import et vérification SHA-256 du paquet ZIP"));
            } catch (TemplatePackageException e) {
                String code = e.getCode();
                String message = e.getMessage();
                if (message == null) {
                    message = "Paquet ZIP invalide";
                }
                return fail$default(this, outputDir, "TEMPLATE_PACKAGE", code, message, listener, null, null, null, 224, null);
            } catch (Throwable th) {
                return failFromThrowable(outputDir, th, listener);
            }
        }
        return renderPackage$default(this, TemplatePackageLoader.importZip$default(TemplatePackageLoader.INSTANCE, templateZip, packageStorageRoot, null, 4, null), sessionId, responses, captures, outputDir, rotationDbFile, visitedScreens, listener, null, null, 768, null);
    }

    public static /* synthetic */ RenderOutcome renderGuidedSession$default(VitrineRenderEngine vitrineRenderEngine, GuidedCaptureSession guidedCaptureSession, RenderListener renderListener, int i, Object obj) {
        if ((i & 2) != 0) {
            renderListener = null;
        }
        return vitrineRenderEngine.renderGuidedSession(guidedCaptureSession, renderListener);
    }

    public final RenderOutcome renderGuidedSession(GuidedCaptureSession session, RenderListener listener) {
        Intrinsics.checkNotNullParameter(session, "session");
        if (listener != null) {
            try {
                listener.onProgress(new RenderProgress(RenderStage.PREFLIGHT, 2, "Validation du contrat capture guidée"));
            } catch (UnsupportedCapabilityException e) {
                File outputDir = session.getOutputDir();
                String message = e.getMessage();
                if (message == null) {
                    message = "Capacité non supportée";
                }
                return fail$default(this, outputDir, "CAPABILITY_CHECK", "UNSUPPORTED_CAPABILITY", message, listener, null, null, null, 224, null);
            } catch (GuidedCaptureValidationException e2) {
                File outputDir2 = session.getOutputDir();
                String code = e2.getCode();
                String message2 = e2.getMessage();
                if (message2 == null) {
                    message2 = "Session de capture invalide";
                }
                return fail$default(this, outputDir2, "GUIDED_CAPTURE_CONTRACT", code, message2, listener, null, null, null, 224, null);
            } catch (Throwable th) {
                return failFromThrowable(session.getOutputDir(), th, listener);
            }
        }
        return render((RenderRequest) GuidedCaptureValidator.validateAndMap$default(GuidedCaptureValidator.INSTANCE, session, this.config, null, 4, null).component2(), listener);
    }

    public final void cancel() {
        Media3RenderPipeline media3RenderPipeline = this.activePipeline;
        if (media3RenderPipeline != null) {
            media3RenderPipeline.cancel();
        }
    }

    public static /* synthetic */ RenderOutcome render$default(VitrineRenderEngine vitrineRenderEngine, RenderRequest renderRequest, RenderListener renderListener, int i, Object obj) {
        if ((i & 2) != 0) {
            renderListener = null;
        }
        return vitrineRenderEngine.render(renderRequest, renderListener);
    }

    /* JADX WARN: Removed duplicated region for block: B:158:0x0450  */
    /* JADX WARN: Removed duplicated region for block: B:172:0x048b  */
    /* JADX WARN: Removed duplicated region for block: B:180:0x04b8  */
    /* JADX WARN: Removed duplicated region for block: B:188:0x04e3  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x0128 A[Catch: InterruptedException -> 0x0400, ExportVerificationException -> 0x0406, PreFlightException -> 0x040f, UnsupportedCapabilityException -> 0x0418, all -> 0x0421, TRY_ENTER, TRY_LEAVE, TryCatch #0 {all -> 0x0421, blocks: (B:19:0x006f, B:37:0x00c1, B:40:0x00c8, B:43:0x00ee, B:80:0x0275, B:82:0x0289, B:49:0x0128, B:36:0x00b7), top: B:196:0x006f }] */
    /* JADX WARN: Unreachable blocks removed: 1, instructions: 1 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.api.RenderOutcome render(com.vitrinevideo.engine.api.RenderRequest r83, final com.vitrinevideo.engine.api.RenderListener r84) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 1284
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.api.VitrineRenderEngine.render(com.vitrinevideo.engine.api.RenderRequest, com.vitrinevideo.engine.api.RenderListener):com.vitrinevideo.engine.api.RenderOutcome");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit render$lambda$6(RenderListener renderListener, int i) {
        int i2 = ((i * 58) / 100) + 30;
        if (renderListener != null) {
            renderListener.onProgress(new RenderProgress(RenderStage.VIDEO_RENDER, i2, "Encodage MP4 (" + i + "%)"));
        }
        return Unit.INSTANCE;
    }

    private final RenderOutcome.Failure failFromThrowable(File outputDir, Throwable t, RenderListener listener) {
        Class<?> cls;
        ExportException.CodecInfo codecInfo;
        String name = null;
        ExportException exportException = t instanceof ExportException ? (ExportException) t : null;
        Integer numValueOf = exportException != null ? Integer.valueOf(exportException.errorCode) : null;
        String simpleName = numValueOf != null ? "EXPORT_" + numValueOf : t.getClass().getSimpleName();
        String str = exportException != null ? "VIDEO_RENDER" : "ENGINE";
        StringBuilder sb = new StringBuilder();
        Throwable cause = t;
        for (int i = 0; cause != null && i < 6; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(cause.getClass().getSimpleName());
            String message = cause.getMessage();
            if (message != null) {
                sb.append(": ");
                sb.append(message);
            }
            cause = cause.getCause();
        }
        if (exportException != null && (codecInfo = exportException.codecInfo) != null) {
            sb.append(" | codec=");
            sb.append(codecInfo.toString());
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        Intrinsics.checkNotNull(simpleName);
        String message2 = t.getMessage();
        if (message2 == null) {
            message2 = "Erreur interne moteur";
        }
        String str2 = message2;
        Throwable cause2 = t.getCause();
        if (cause2 != null && (cls = cause2.getClass()) != null) {
            name = cls.getName();
        }
        return fail(outputDir, str, simpleName, str2, listener, numValueOf, name, string);
    }

    static /* synthetic */ RenderOutcome.Failure fail$default(VitrineRenderEngine vitrineRenderEngine, File file, String str, String str2, String str3, RenderListener renderListener, Integer num, String str4, String str5, int i, Object obj) {
        return vitrineRenderEngine.fail(file, str, str2, str3, renderListener, (i & 32) != 0 ? null : num, (i & 64) != 0 ? null : str4, (i & 128) != 0 ? null : str5);
    }

    private final RenderOutcome.Failure fail(File outputDir, String stage, String code, String message, RenderListener listener, Integer errorCode, String causeClass, String causeChain) {
        RenderError renderError = new RenderError(null, stage, code, message, errorCode, causeClass, causeChain, 1, null);
        try {
            Result.Companion companion = Result.INSTANCE;
            VitrineRenderEngine vitrineRenderEngine = this;
            outputDir.mkdirs();
            File file = new File(outputDir, "erreur.json");
            String string = renderError.toSchemaErrorJson().toString(2);
            Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            FilesKt.writeText$default(file, string, null, 2, null);
            File file2 = new File(outputDir, "erreur_detail.json");
            String string2 = renderError.toJson().toString(2);
            Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
            FilesKt.writeText$default(file2, string2, null, 2, null);
            Result.m792constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        RenderOutcome.Failure failure = new RenderOutcome.Failure(renderError);
        if (listener != null) {
            listener.onFailed(failure);
        }
        return failure;
    }

    private final void sweepOrphanedTempDirs(File outputDir) {
        File[] fileArrListFiles;
        if (outputDir.exists() && (fileArrListFiles = outputDir.listFiles()) != null) {
            ArrayList<File> arrayList = new ArrayList();
            for (File file : fileArrListFiles) {
                if (file.isDirectory()) {
                    String name = file.getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    if (StringsKt.startsWith$default(name, ".vitrine_work_", false, 2, (Object) null)) {
                        arrayList.add(file);
                    }
                }
            }
            for (File file2 : arrayList) {
                Intrinsics.checkNotNull(file2);
                FilesKt.deleteRecursively(file2);
            }
        }
    }
}
