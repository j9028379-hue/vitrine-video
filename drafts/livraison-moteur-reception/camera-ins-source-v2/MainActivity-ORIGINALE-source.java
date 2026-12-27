package com.vitrinevideo.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.media3.common.MimeTypes;
import androidx.media3.extractor.ts.PsExtractor;
import com.vitrinevideo.app.MainActivity;
import com.vitrinevideo.app.audio.GuideAudioPlayer;
import com.vitrinevideo.app.audio.GuideAudioState;
import com.vitrinevideo.app.bridge.AssetWebViewClient;
import com.vitrinevideo.app.camera.CameraXSceneRecorder;
import com.vitrinevideo.app.camera.RecordingCountdown;
import com.vitrinevideo.app.flow.CapturedSceneTake;
import com.vitrinevideo.app.flow.MockupResponseMapper;
import com.vitrinevideo.app.flow.RealSessionViolationException;
import com.vitrinevideo.app.flow.SessionLifecycleManager;
import com.vitrinevideo.app.flow.TemplateCatalogue;
import com.vitrinevideo.app.flow.TemplatePackageRepository;
import com.vitrinevideo.app.player.VitrineMediaPlayer;
import com.vitrinevideo.engine.api.RenderOutcome;
import com.vitrinevideo.engine.api.RenderProgress;
import com.vitrinevideo.engine.api.VitrineRenderEngine;
import com.vitrinevideo.engine.capture.SceneCaptureGuideSpec;
import com.vitrinevideo.engine.interpreter.BeautyT1ContractParser;
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* compiled from: MainActivity.kt */
@Metadata(d1 = {"\u0000ú\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0018\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010\u0011\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0018\u0002\n\u0002\b\u0015\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001:\u0004²\u0001³\u0001B\u0007¢\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010k\u001a\u00020l2\b\u0010m\u001a\u0004\u0018\u00010nH\u0014J\b\u0010o\u001a\u00020lH\u0002J\b\u0010p\u001a\u00020lH\u0002J\b\u0010q\u001a\u00020^H\u0002J\u0010\u0010r\u001a\u00020Z2\u0006\u0010s\u001a\u00020ZH\u0002J,\u0010t\u001a\u000e\u0012\u0004\u0012\u00020Z\u0012\u0004\u0012\u00020Z0u2\u0006\u0010v\u001a\u00020c2\u0006\u0010w\u001a\u00020Z2\u0006\u0010x\u001a\u00020ZH\u0002J&\u0010y\u001a\u00020z2\u0006\u0010{\u001a\u00020W2\n\b\u0002\u0010|\u001a\u0004\u0018\u00010W2\b\b\u0002\u0010}\u001a\u00020ZH\u0002J\b\u0010~\u001a\u00020lH\u0002J\b\u0010\u007f\u001a\u00020lH\u0002J\t\u0010\u0080\u0001\u001a\u00020lH\u0002J\t\u0010\u0081\u0001\u001a\u00020\u000bH\u0002J\t\u0010\u0082\u0001\u001a\u00020\u0010H\u0002J\t\u0010\u0083\u0001\u001a\u00020\u0010H\u0002J\t\u0010\u0084\u0001\u001a\u00020\u0010H\u0002J\t\u0010\u0085\u0001\u001a\u00020lH\u0003J\u0014\u0010\u0086\u0001\u001a\u00020l2\t\b\u0002\u0010\u0087\u0001\u001a\u00020WH\u0002J\t\u0010\u0088\u0001\u001a\u00020lH\u0002J\u0013\u0010\u0089\u0001\u001a\u00030\u008a\u00012\u0007\u0010\u008b\u0001\u001a\u00020ZH\u0002J\u0012\u0010\u008c\u0001\u001a\u00020l2\u0007\u0010\u008d\u0001\u001a\u00020\\H\u0002J\u0012\u0010\u008e\u0001\u001a\u00020l2\u0007\u0010\u008b\u0001\u001a\u00020ZH\u0002J\t\u0010\u008f\u0001\u001a\u00020lH\u0002J\t\u0010\u0090\u0001\u001a\u00020lH\u0002J\t\u0010\u0091\u0001\u001a\u00020lH\u0002J\t\u0010\u0092\u0001\u001a\u00020lH\u0002J\t\u0010\u0093\u0001\u001a\u00020lH\u0002J\u0012\u0010\u0094\u0001\u001a\u00020l2\u0007\u0010\u0095\u0001\u001a\u00020WH\u0002J\u0012\u0010\u0096\u0001\u001a\u00020l2\u0007\u0010\u0095\u0001\u001a\u00020WH\u0002J\u0012\u0010\u0097\u0001\u001a\u00020l2\u0007\u0010\u008b\u0001\u001a\u00020ZH\u0002J\t\u0010\u0098\u0001\u001a\u00020lH\u0002J\t\u0010\u0099\u0001\u001a\u00020lH\u0002J\t\u0010\u009a\u0001\u001a\u00020lH\u0002J\t\u0010\u009b\u0001\u001a\u00020lH\u0002J\u0012\u0010\u009c\u0001\u001a\u00020l2\u0007\u0010\u008b\u0001\u001a\u00020ZH\u0002J\t\u0010\u009d\u0001\u001a\u00020lH\u0002J\u0013\u0010\u009e\u0001\u001a\u00020W2\b\u0010\u009f\u0001\u001a\u00030 \u0001H\u0002J\t\u0010¡\u0001\u001a\u00020WH\u0002J\u0012\u0010¢\u0001\u001a\u00020l2\u0007\u0010£\u0001\u001a\u00020WH\u0002J%\u0010¤\u0001\u001a\u00020l2\b\u0010¥\u0001\u001a\u00030¦\u00012\u0007\u0010§\u0001\u001a\u00020`2\u0007\u0010¨\u0001\u001a\u00020WH\u0002J\t\u0010©\u0001\u001a\u00020lH\u0002J\t\u0010ª\u0001\u001a\u00020lH\u0002J\t\u0010«\u0001\u001a\u00020lH\u0002J\u0013\u0010¬\u0001\u001a\u00020l2\b\u0010\u00ad\u0001\u001a\u00030®\u0001H\u0002J\t\u0010¯\u0001\u001a\u00020lH\u0014J\t\u0010°\u0001\u001a\u00020lH\u0014J\t\u0010±\u0001\u001a\u00020lH\u0014R\u0018\u0010\u0004\u001a\n \u0006*\u0004\u0018\u00010\u00050\u0005X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0007R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u001fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010 \u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020-X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u000200X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u00107\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u00109\u001a\u00020\u001fX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010:\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010;\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010<\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010=\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010>\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020-X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010B\u001a\u000200X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010D\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010E\u001a\u00020\u001bX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010F\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010G\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010H\u001a\u00020IX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010J\u001a\u00020KX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010L\u001a\u00020MX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010N\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010P\u001a\u00020QX\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010R\u001a\u0004\u0018\u00010SX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010T\u001a\u0004\u0018\u00010UX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010V\u001a\u00020WX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010X\u001a\u00020WX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010Y\u001a\u00020ZX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010[\u001a\u00020\\X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010]\u001a\u00020^X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010_\u001a\u0004\u0018\u00010`X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010a\u001a\u00020WX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010b\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010d\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010e\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010f\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010g\u001a\u00020cX\u0082\u000e¢\u0006\u0002\n\u0000R(\u0010h\u001a\u001c\u0012\u0018\u0012\u0016\u0012\u0004\u0012\u00020W \u0006*\n\u0012\u0004\u0012\u00020W\u0018\u00010j0j0iX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006´\u0001"}, d2 = {"Lcom/vitrinevideo/app/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "<init>", "()V", "ioExec", "Ljava/util/concurrent/ExecutorService;", "kotlin.jvm.PlatformType", "Ljava/util/concurrent/ExecutorService;", "mainHandler", "Landroid/os/Handler;", "rootContainer", "Landroid/widget/FrameLayout;", "webView", "Landroid/webkit/WebView;", "cameraOverlay", "camRootCol", "Landroid/widget/LinearLayout;", "reviewOverlay", "revHeaderContainer", "revFooterContainer", "renderOverlay", "finalOverlay", "finBodyContainer", "finFooterContainer", "camPreviewView", "Landroidx/camera/view/PreviewView;", "camSceneBadge", "Landroid/widget/TextView;", "camPromptText", "camTimerText", "camProgressBar", "Landroid/widget/ProgressBar;", "camRecIndicator", "camActionBtn", "Landroid/widget/Button;", "camBackBtn", "camPermissionPanel", "camPermissionMsg", "camPermissionAllowBtn", "camPermissionBackBtn", "revHeaderTitle", "revHeaderBadge", "revMainTitle", "revSummaryText", "revTextureView", "Landroid/view/TextureView;", "revCenterPlayBtn", "revSeekBar", "Landroid/widget/SeekBar;", "revTimeText", "revSoundBtn", "revPauseBtn", "revValidationNote", "revRedoBtn", "revNextBtn", "rndTitle", "rndStageText", "rndProgressBar", "rndPercentText", "rndErrorBox", "rndErrorDetails", "rndRetryBtn", "rndBackScenesBtn", "finTitle", "finTextureView", "finPlayPauseBtn", "finSeekBar", "finTimeText", "finReplaySoundBtn", "finStatsText", "finShareBtn", "finNewVideoBtn", "cameraRecorder", "Lcom/vitrinevideo/app/camera/CameraXSceneRecorder;", "recordingCountdown", "Lcom/vitrinevideo/app/camera/RecordingCountdown;", "mediaPlayer", "Lcom/vitrinevideo/app/player/VitrineMediaPlayer;", "guideAudioPlayer", "Lcom/vitrinevideo/app/audio/GuideAudioPlayer;", "sessionManager", "Lcom/vitrinevideo/app/flow/SessionLifecycleManager;", "renderEngine", "Lcom/vitrinevideo/engine/api/VitrineRenderEngine;", "loadedPackage", "Lcom/vitrinevideo/engine/pkg/LoadedTemplatePackage;", "currentLang", "", "currentWebScreenId", "activeSceneIndex", "", "overlayState", "Lcom/vitrinevideo/app/MainActivity$OverlayState;", "isRecordingNow", "", "lastRenderedMp4", "Ljava/io/File;", "lastPublishedLocation", "insetTopCss", "", "insetRightCss", "insetBottomCss", "insetLeftCss", "insetKbCss", "permissionLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "configureEdgeToEdgeWindow", "updateSystemBarsAppearance", "fr", "dp", "v", "responsivePlayerDimensions", "Lkotlin/Pair;", "heightFraction", "minDp", "maxDp", "pillDrawable", "Landroid/graphics/drawable/GradientDrawable;", "fillHex", "strokeHex", "radiusDp", "buildLayout", "setupWindowInsets", "pushSystemInsetsToWeb", "buildCameraOverlay", "buildReviewOverlay", "buildRenderOverlay", "buildFinalOverlay", "setupWebView", "preloadTemplatePackage", "templateId", "pushSavedResponsesToWeb", "getSceneGuideSpec", "Lcom/vitrinevideo/engine/capture/SceneCaptureGuideSpec;", "sceneIndex", "showOverlay", "target", "openSceneCamera", "bindCameraPreview", "onCameraActionClick", "beginCameraRecording", "handleCameraBackClick", "returnToGuideFromCamera", "showPermissionError", "message", "showCameraFailurePanel", "openSceneReview", "toggleReviewPlayPause", "handleReviewBack", "onRetakeCurrentScene", "onAcceptCurrentScene", "returnToSceneGuide", "launchRealMontageRender", "merchantRenderStage", NotificationCompat.CATEGORY_PROGRESS, "Lcom/vitrinevideo/engine/api/RenderProgress;", "defaultMusicCredit", "showRenderError", "details", "showFinalPlayer", "success", "Lcom/vitrinevideo/engine/api/RenderOutcome$Success;", "mp4File", "publishedLocation", "shareFinalMp4", "startFreshSession", "setupBackNavigation", "pushGuideAudioStateToWeb", "state", "Lcom/vitrinevideo/app/audio/GuideAudioState;", "onResume", "onPause", "onDestroy", "OverlayState", "VitrineJsBridge", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class MainActivity extends AppCompatActivity {
    private int activeSceneIndex;
    private Button camActionBtn;
    private Button camBackBtn;
    private Button camPermissionAllowBtn;
    private Button camPermissionBackBtn;
    private TextView camPermissionMsg;
    private LinearLayout camPermissionPanel;
    private PreviewView camPreviewView;
    private ProgressBar camProgressBar;
    private TextView camPromptText;
    private TextView camRecIndicator;
    private LinearLayout camRootCol;
    private TextView camSceneBadge;
    private TextView camTimerText;
    private FrameLayout cameraOverlay;
    private CameraXSceneRecorder cameraRecorder;
    private LinearLayout finBodyContainer;
    private LinearLayout finFooterContainer;
    private Button finNewVideoBtn;
    private Button finPlayPauseBtn;
    private Button finReplaySoundBtn;
    private SeekBar finSeekBar;
    private Button finShareBtn;
    private TextView finStatsText;
    private TextureView finTextureView;
    private TextView finTimeText;
    private TextView finTitle;
    private LinearLayout finalOverlay;
    private GuideAudioPlayer guideAudioPlayer;
    private float insetBottomCss;
    private float insetKbCss;
    private float insetLeftCss;
    private float insetRightCss;
    private float insetTopCss;
    private boolean isRecordingNow;
    private File lastRenderedMp4;
    private LoadedTemplatePackage loadedPackage;
    private VitrineMediaPlayer mediaPlayer;
    private final ActivityResultLauncher<String[]> permissionLauncher;
    private RecordingCountdown recordingCountdown;
    private VitrineRenderEngine renderEngine;
    private LinearLayout renderOverlay;
    private Button revCenterPlayBtn;
    private LinearLayout revFooterContainer;
    private TextView revHeaderBadge;
    private LinearLayout revHeaderContainer;
    private TextView revHeaderTitle;
    private TextView revMainTitle;
    private Button revNextBtn;
    private Button revPauseBtn;
    private Button revRedoBtn;
    private SeekBar revSeekBar;
    private Button revSoundBtn;
    private TextView revSummaryText;
    private TextureView revTextureView;
    private TextView revTimeText;
    private TextView revValidationNote;
    private LinearLayout reviewOverlay;
    private Button rndBackScenesBtn;
    private LinearLayout rndErrorBox;
    private TextView rndErrorDetails;
    private TextView rndPercentText;
    private ProgressBar rndProgressBar;
    private Button rndRetryBtn;
    private TextView rndStageText;
    private TextView rndTitle;
    private FrameLayout rootContainer;
    private SessionLifecycleManager sessionManager;
    private WebView webView;
    private final ExecutorService ioExec = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String currentLang = "fr";
    private String currentWebScreenId = "s-splash";
    private OverlayState overlayState = OverlayState.NONE;
    private String lastPublishedLocation = "";

    /* compiled from: MainActivity.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[OverlayState.values().length];
            try {
                iArr[OverlayState.CAMERA.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[OverlayState.NONE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public MainActivity() {
        ActivityResultLauncher<String[]> activityResultLauncherRegisterForActivityResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda19
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                MainActivity.permissionLauncher$lambda$1(this.f$0, (Map) obj);
            }
        });
        Intrinsics.checkNotNullExpressionValue(activityResultLauncherRegisterForActivityResult, "registerForActivityResult(...)");
        this.permissionLauncher = activityResultLauncherRegisterForActivityResult;
    }

    public static final /* synthetic */ void access$openSceneCamera(MainActivity mainActivity, int i) {
        mainActivity.openSceneCamera(i);
    }

    public static final /* synthetic */ void access$openSceneReview(MainActivity mainActivity, int i) {
        mainActivity.openSceneReview(i);
    }

    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    /* JADX WARN: Unknown enum class pattern. Please report as an issue! */
    /* compiled from: MainActivity.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\b\b\u0082\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\b¨\u0006\t"}, d2 = {"Lcom/vitrinevideo/app/MainActivity$OverlayState;", "", "<init>", "(Ljava/lang/String;I)V", "NONE", "CAMERA", "REVIEW", "RENDERING", "FINAL_PLAYER", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final class OverlayState {
        private static final /* synthetic */ EnumEntries $ENTRIES;
        private static final /* synthetic */ OverlayState[] $VALUES;
        public static final OverlayState NONE = new OverlayState("NONE", 0);
        public static final OverlayState CAMERA = new OverlayState("CAMERA", 1);
        public static final OverlayState REVIEW = new OverlayState("REVIEW", 2);
        public static final OverlayState RENDERING = new OverlayState("RENDERING", 3);
        public static final OverlayState FINAL_PLAYER = new OverlayState("FINAL_PLAYER", 4);

        private static final /* synthetic */ OverlayState[] $values() {
            return new OverlayState[]{NONE, CAMERA, REVIEW, RENDERING, FINAL_PLAYER};
        }

        public static EnumEntries<OverlayState> getEntries() {
            return $ENTRIES;
        }

        private OverlayState(String str, int i) {
        }

        static {
            OverlayState[] overlayStateArr$values = $values();
            $VALUES = overlayStateArr$values;
            $ENTRIES = EnumEntriesKt.enumEntries(overlayStateArr$values);
        }

        public static OverlayState valueOf(String str) {
            return (OverlayState) Enum.valueOf(OverlayState.class, str);
        }

        public static OverlayState[] values() {
            return (OverlayState[]) $VALUES.clone();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:15:0x0030  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x003c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static final void permissionLauncher$lambda$1(com.vitrinevideo.app.MainActivity r1, java.util.Map r2) {
        /*
            java.util.Collection r2 = r2.values()
            java.lang.Iterable r2 = (java.lang.Iterable) r2
            boolean r0 = r2 instanceof java.util.Collection
            if (r0 == 0) goto L14
            r0 = r2
            java.util.Collection r0 = (java.util.Collection) r0
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L14
            goto L2b
        L14:
            java.util.Iterator r2 = r2.iterator()
        L18:
            boolean r0 = r2.hasNext()
            if (r0 == 0) goto L2b
            java.lang.Object r0 = r2.next()
            java.lang.Boolean r0 = (java.lang.Boolean) r0
            boolean r0 = r0.booleanValue()
            if (r0 != 0) goto L18
            goto L50
        L2b:
            com.vitrinevideo.app.camera.CameraXSceneRecorder r2 = r1.cameraRecorder
            r0 = 0
            if (r2 != 0) goto L36
            java.lang.String r2 = "cameraRecorder"
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r2)
            r2 = r0
        L36:
            boolean r2 = r2.hasPermissions()
            if (r2 == 0) goto L50
            android.widget.LinearLayout r2 = r1.camPermissionPanel
            if (r2 != 0) goto L46
            java.lang.String r2 = "camPermissionPanel"
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r2)
            goto L47
        L46:
            r0 = r2
        L47:
            r2 = 8
            r0.setVisibility(r2)
            r1.bindCameraPreview()
            goto L5e
        L50:
            boolean r2 = r1.fr()
            if (r2 == 0) goto L59
            java.lang.String r2 = "Les autorisations caméra et microphone sont obligatoires pour filmer tes 4 scènes. Aucune vidéo simulée ne sera utilisée."
            goto L5b
        L59:
            java.lang.String r2 = "Camera and microphone permissions are required to film your 4 scenes. No simulated video will be used."
        L5b:
            r1.showPermissionError(r2)
        L5e:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.MainActivity.permissionLauncher$lambda$1(com.vitrinevideo.app.MainActivity, java.util.Map):void");
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configureEdgeToEdgeWindow();
        File filesDir = getFilesDir();
        Intrinsics.checkNotNullExpressionValue(filesDir, "getFilesDir(...)");
        SessionLifecycleManager sessionLifecycleManager = new SessionLifecycleManager(filesDir, null, 2, null);
        this.sessionManager = sessionLifecycleManager;
        sessionLifecycleManager.initialize();
        MainActivity mainActivity = this;
        this.cameraRecorder = new CameraXSceneRecorder(mainActivity, this);
        this.mediaPlayer = new VitrineMediaPlayer(mainActivity);
        this.guideAudioPlayer = new GuideAudioPlayer(mainActivity, new Function1() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda10
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return MainActivity.onCreate$lambda$2(this.f$0, (GuideAudioState) obj);
            }
        });
        buildLayout();
        FrameLayout frameLayout = this.cameraOverlay;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraOverlay");
            frameLayout = null;
        }
        this.recordingCountdown = new RecordingCountdown(frameLayout, new Function0() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda11
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return Boolean.valueOf(this.f$0.fr());
            }
        });
        setupWindowInsets();
        setupWebView();
        preloadTemplatePackage$default(this, null, 1, null);
        setupBackNavigation();
        updateSystemBarsAppearance();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit onCreate$lambda$2(MainActivity mainActivity, GuideAudioState state) {
        Intrinsics.checkNotNullParameter(state, "state");
        mainActivity.pushGuideAudioStateToWeb(state);
        return Unit.INSTANCE;
    }

    private final void configureEdgeToEdgeWindow() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        if (Build.VERSION.SDK_INT >= 29) {
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateSystemBarsAppearance() {
        boolean zAreEqual;
        Window window = getWindow();
        FrameLayout frameLayout = this.rootContainer;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout = null;
        }
        WindowInsetsControllerCompat windowInsetsControllerCompat = new WindowInsetsControllerCompat(window, frameLayout);
        int i = WhenMappings.$EnumSwitchMapping$0[this.overlayState.ordinal()];
        if (i != 1) {
            zAreEqual = i != 2 ? false : Intrinsics.areEqual(this.currentWebScreenId, "s-intro");
        } else {
            zAreEqual = true;
        }
        windowInsetsControllerCompat.setAppearanceLightStatusBars(!zAreEqual);
        windowInsetsControllerCompat.setAppearanceLightNavigationBars(!zAreEqual);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final boolean fr() {
        return !Intrinsics.areEqual(this.currentLang, "en");
    }

    private final int dp(int v) {
        return (int) TypedValue.applyDimension(1, v, getResources().getDisplayMetrics());
    }

    private final Pair<Integer, Integer> responsivePlayerDimensions(float heightFraction, int minDp, int maxDp) {
        float fCoerceAtLeast = RangesKt.coerceAtLeast(getResources().getDisplayMetrics().density, 1.0f);
        float fCoerceAtMost = RangesKt.coerceAtMost((RangesKt.coerceIn((r0.heightPixels / fCoerceAtLeast) * heightFraction, minDp, maxDp) * 9.0f) / 16.0f, RangesKt.coerceAtLeast((r0.widthPixels / fCoerceAtLeast) - 48.0f, 140.0f));
        return TuplesKt.to(Integer.valueOf(MathKt.roundToInt(fCoerceAtMost * fCoerceAtLeast)), Integer.valueOf(MathKt.roundToInt(((16.0f * fCoerceAtMost) / 9.0f) * fCoerceAtLeast)));
    }

    static /* synthetic */ GradientDrawable pillDrawable$default(MainActivity mainActivity, String str, String str2, int i, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            str2 = null;
        }
        if ((i2 & 4) != 0) {
            i = 999;
        }
        return mainActivity.pillDrawable(str, str2, i);
    }

    private final GradientDrawable pillDrawable(String fillHex, String strokeHex, int radiusDp) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Color.parseColor(fillHex));
        gradientDrawable.setCornerRadius(dp(radiusDp));
        if (strokeHex != null) {
            gradientDrawable.setStroke(dp(1), Color.parseColor(strokeHex));
        }
        return gradientDrawable;
    }

    private final void buildLayout() {
        MainActivity mainActivity = this;
        FrameLayout frameLayout = new FrameLayout(mainActivity);
        frameLayout.setBackgroundColor(Color.parseColor("#FFF9F6"));
        frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        this.rootContainer = frameLayout;
        WebView webView = new WebView(mainActivity);
        webView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.webView = webView;
        FrameLayout frameLayout2 = this.rootContainer;
        FrameLayout frameLayout3 = null;
        if (frameLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout2 = null;
        }
        WebView webView2 = this.webView;
        if (webView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView2 = null;
        }
        frameLayout2.addView(webView2);
        FrameLayout frameLayoutBuildCameraOverlay = buildCameraOverlay();
        frameLayoutBuildCameraOverlay.setVisibility(8);
        this.cameraOverlay = frameLayoutBuildCameraOverlay;
        LinearLayout linearLayoutBuildReviewOverlay = buildReviewOverlay();
        linearLayoutBuildReviewOverlay.setVisibility(8);
        this.reviewOverlay = linearLayoutBuildReviewOverlay;
        LinearLayout linearLayoutBuildRenderOverlay = buildRenderOverlay();
        linearLayoutBuildRenderOverlay.setVisibility(8);
        this.renderOverlay = linearLayoutBuildRenderOverlay;
        LinearLayout linearLayoutBuildFinalOverlay = buildFinalOverlay();
        linearLayoutBuildFinalOverlay.setVisibility(8);
        this.finalOverlay = linearLayoutBuildFinalOverlay;
        FrameLayout frameLayout4 = this.rootContainer;
        if (frameLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout4 = null;
        }
        FrameLayout frameLayout5 = this.cameraOverlay;
        if (frameLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraOverlay");
            frameLayout5 = null;
        }
        frameLayout4.addView(frameLayout5);
        FrameLayout frameLayout6 = this.rootContainer;
        if (frameLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout6 = null;
        }
        LinearLayout linearLayout = this.reviewOverlay;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("reviewOverlay");
            linearLayout = null;
        }
        frameLayout6.addView(linearLayout);
        FrameLayout frameLayout7 = this.rootContainer;
        if (frameLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout7 = null;
        }
        LinearLayout linearLayout2 = this.renderOverlay;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("renderOverlay");
            linearLayout2 = null;
        }
        frameLayout7.addView(linearLayout2);
        FrameLayout frameLayout8 = this.rootContainer;
        if (frameLayout8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout8 = null;
        }
        LinearLayout linearLayout3 = this.finalOverlay;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finalOverlay");
            linearLayout3 = null;
        }
        frameLayout8.addView(linearLayout3);
        FrameLayout frameLayout9 = this.rootContainer;
        if (frameLayout9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
        } else {
            frameLayout3 = frameLayout9;
        }
        setContentView(frameLayout3);
    }

    private final void setupWindowInsets() {
        FrameLayout frameLayout = this.rootContainer;
        FrameLayout frameLayout2 = null;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
            frameLayout = null;
        }
        ViewCompat.setOnApplyWindowInsetsListener(frameLayout, new OnApplyWindowInsetsListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda27
            @Override // androidx.core.view.OnApplyWindowInsetsListener
            public final WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat windowInsetsCompat) {
                return MainActivity.setupWindowInsets$lambda$11(this.f$0, view, windowInsetsCompat);
            }
        });
        FrameLayout frameLayout3 = this.rootContainer;
        if (frameLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rootContainer");
        } else {
            frameLayout2 = frameLayout3;
        }
        ViewCompat.requestApplyInsets(frameLayout2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WindowInsetsCompat setupWindowInsets$lambda$11(MainActivity mainActivity, View view, WindowInsetsCompat insets) {
        Intrinsics.checkNotNullParameter(view, "<unused var>");
        Intrinsics.checkNotNullParameter(insets, "insets");
        Insets insets2 = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
        Intrinsics.checkNotNullExpressionValue(insets2, "getInsets(...)");
        Intrinsics.checkNotNullExpressionValue(insets.getInsets(WindowInsetsCompat.Type.ime()), "getInsets(...)");
        float fCoerceAtLeast = RangesKt.coerceAtLeast(mainActivity.getResources().getDisplayMetrics().density, 1.0f);
        mainActivity.insetTopCss = insets2.top / fCoerceAtLeast;
        mainActivity.insetRightCss = insets2.right / fCoerceAtLeast;
        mainActivity.insetBottomCss = insets2.bottom / fCoerceAtLeast;
        mainActivity.insetLeftCss = insets2.left / fCoerceAtLeast;
        mainActivity.insetKbCss = RangesKt.coerceAtLeast(r1.bottom - insets2.bottom, 0) / fCoerceAtLeast;
        LinearLayout linearLayout = mainActivity.camRootCol;
        LinearLayout linearLayout2 = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout = null;
        }
        linearLayout.setPadding(mainActivity.dp(14) + insets2.left, mainActivity.dp(12) + insets2.top, mainActivity.dp(14) + insets2.right, mainActivity.dp(16) + insets2.bottom);
        LinearLayout linearLayout3 = mainActivity.revHeaderContainer;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderContainer");
            linearLayout3 = null;
        }
        linearLayout3.setPadding(mainActivity.dp(16) + insets2.left, mainActivity.dp(12) + insets2.top, mainActivity.dp(16) + insets2.right, mainActivity.dp(8));
        LinearLayout linearLayout4 = mainActivity.revFooterContainer;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revFooterContainer");
            linearLayout4 = null;
        }
        linearLayout4.setPadding(mainActivity.dp(16) + insets2.left, mainActivity.dp(8), mainActivity.dp(16) + insets2.right, mainActivity.dp(16) + insets2.bottom);
        LinearLayout linearLayout5 = mainActivity.renderOverlay;
        if (linearLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("renderOverlay");
            linearLayout5 = null;
        }
        linearLayout5.setPadding(mainActivity.dp(24) + insets2.left, mainActivity.dp(24) + insets2.top, mainActivity.dp(24) + insets2.right, mainActivity.dp(24) + insets2.bottom);
        LinearLayout linearLayout6 = mainActivity.finBodyContainer;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finBodyContainer");
            linearLayout6 = null;
        }
        linearLayout6.setPadding(mainActivity.dp(18) + insets2.left, mainActivity.dp(12) + insets2.top, mainActivity.dp(18) + insets2.right, mainActivity.dp(12));
        LinearLayout linearLayout7 = mainActivity.finFooterContainer;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finFooterContainer");
        } else {
            linearLayout2 = linearLayout7;
        }
        linearLayout2.setPadding(mainActivity.dp(18) + insets2.left, mainActivity.dp(10), mainActivity.dp(18) + insets2.right, mainActivity.dp(16) + insets2.bottom);
        mainActivity.pushSystemInsetsToWeb();
        return insets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void pushSystemInsetsToWeb() {
        String str = "window.VitrineNativeCallback && window.VitrineNativeCallback.applySystemInsets(" + this.insetTopCss + ", " + this.insetRightCss + ", " + this.insetBottomCss + ", " + this.insetLeftCss + ", " + this.insetKbCss + ");";
        WebView webView = this.webView;
        if (webView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView = null;
        }
        webView.evaluateJavascript(str, null);
    }

    private final FrameLayout buildCameraOverlay() {
        MainActivity mainActivity = this;
        FrameLayout frameLayout = new FrameLayout(mainActivity);
        frameLayout.setBackgroundColor(Color.parseColor("#050505"));
        frameLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        frameLayout.setClickable(true);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(14), dp(14), dp(14), dp(18));
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        this.camRootCol = linearLayout;
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        Button button = new Button(mainActivity);
        button.setText("←");
        button.setTextSize(18.0f);
        button.setTextColor(-1);
        button.setBackground(pillDrawable$default(this, "#222636", null, 0, 6, null));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda24
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.handleCameraBackClick();
            }
        });
        this.camBackBtn = button;
        TextView textView = new TextView(mainActivity);
        textView.setTextSize(16.0f);
        textView.setTypeface(null, 1);
        textView.setTextColor(-1);
        textView.setGravity(17);
        textView.setText("Scène 1 / 4");
        this.camSceneBadge = textView;
        TextView textView2 = new TextView(mainActivity);
        textView2.setTextSize(13.0f);
        textView2.setTypeface(null, 1);
        textView2.setTextColor(-1);
        textView2.setBackground(pillDrawable$default(this, "#2D3347", null, 0, 6, null));
        textView2.setPadding(dp(10), dp(6), dp(10), dp(6));
        textView2.setText("CAMÉRA PRÊTE");
        this.camRecIndicator = textView2;
        Button button2 = this.camBackBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camBackBtn");
            button2 = null;
        }
        linearLayout2.addView(button2, new LinearLayout.LayoutParams(dp(46), dp(42)));
        TextView textView3 = this.camSceneBadge;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camSceneBadge");
            textView3 = null;
        }
        linearLayout2.addView(textView3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView4 = this.camRecIndicator;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView4 = null;
        }
        linearLayout2.addView(textView4, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout linearLayout3 = this.camRootCol;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout3 = null;
        }
        linearLayout3.addView(linearLayout2);
        TextView textView5 = new TextView(mainActivity);
        textView5.setTextSize(15.0f);
        textView5.setTypeface(null, 1);
        textView5.setTextColor(Color.parseColor("#FFF4E6"));
        textView5.setGravity(17);
        textView5.setPadding(dp(8), dp(8), dp(8), dp(8));
        this.camPromptText = textView5;
        LinearLayout linearLayout4 = this.camRootCol;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout4 = null;
        }
        TextView textView6 = this.camPromptText;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPromptText");
            textView6 = null;
        }
        linearLayout4.addView(textView6);
        FrameLayout frameLayout2 = new FrameLayout(mainActivity);
        frameLayout2.setBackground(pillDrawable("#0B0B10", "#33FFFFFF", 18));
        frameLayout2.setClipToOutline(true);
        PreviewView previewView = new PreviewView(mainActivity);
        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        this.camPreviewView = previewView;
        frameLayout2.addView(previewView, new FrameLayout.LayoutParams(-1, -1));
        TextView textView7 = new TextView(mainActivity);
        textView7.setText("9:16 · Micro ouvert");
        textView7.setTextSize(12.0f);
        textView7.setTypeface(null, 1);
        textView7.setTextColor(-1);
        textView7.setBackground(pillDrawable$default(this, "#80000000", null, 0, 6, null));
        textView7.setPadding(dp(10), dp(5), dp(10), dp(5));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2, 8388661);
        layoutParams.topMargin = dp(12);
        layoutParams.setMarginEnd(dp(12));
        Unit unit = Unit.INSTANCE;
        frameLayout2.addView(textView7, layoutParams);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = dp(4);
        layoutParams2.bottomMargin = dp(10);
        LinearLayout linearLayout5 = this.camRootCol;
        if (linearLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout5 = null;
        }
        linearLayout5.addView(frameLayout2, layoutParams2);
        TextView textView8 = new TextView(mainActivity);
        textView8.setTextSize(21.0f);
        textView8.setTypeface(null, 1);
        textView8.setTextColor(-1);
        textView8.setGravity(17);
        textView8.setText("00:00 / 00:06");
        this.camTimerText = textView8;
        LinearLayout linearLayout6 = this.camRootCol;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout6 = null;
        }
        TextView textView9 = this.camTimerText;
        if (textView9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
            textView9 = null;
        }
        linearLayout6.addView(textView9);
        ProgressBar progressBar = new ProgressBar(mainActivity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1000);
        progressBar.setProgress(0);
        this.camProgressBar = progressBar;
        LinearLayout linearLayout7 = this.camRootCol;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout7 = null;
        }
        ProgressBar progressBar2 = this.camProgressBar;
        if (progressBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
            progressBar2 = null;
        }
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, dp(10));
        layoutParams3.topMargin = dp(6);
        layoutParams3.bottomMargin = dp(10);
        Unit unit2 = Unit.INSTANCE;
        linearLayout7.addView(progressBar2, layoutParams3);
        Button button3 = new Button(mainActivity);
        button3.setTextSize(15.5f);
        button3.setTypeface(null, 1);
        button3.setTextColor(-1);
        button3.setBackground(pillDrawable$default(this, "#FF5F00", null, 0, 6, null));
        button3.setAllCaps(false);
        button3.setPadding(dp(16), dp(12), dp(16), dp(12));
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda25
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onCameraActionClick();
            }
        });
        this.camActionBtn = button3;
        LinearLayout linearLayout8 = this.camRootCol;
        if (linearLayout8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout8 = null;
        }
        Button button4 = this.camActionBtn;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button4 = null;
        }
        linearLayout8.addView(button4, new LinearLayout.LayoutParams(-1, dp(56)));
        LinearLayout linearLayout9 = this.camRootCol;
        if (linearLayout9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRootCol");
            linearLayout9 = null;
        }
        frameLayout.addView(linearLayout9);
        LinearLayout linearLayout10 = new LinearLayout(mainActivity);
        linearLayout10.setOrientation(1);
        linearLayout10.setGravity(17);
        linearLayout10.setBackgroundColor(Color.parseColor("#E60A1550"));
        linearLayout10.setPadding(dp(28), dp(28), dp(28), dp(28));
        linearLayout10.setVisibility(8);
        linearLayout10.setClickable(true);
        this.camPermissionPanel = linearLayout10;
        TextView textView10 = new TextView(mainActivity);
        textView10.setTextSize(16.0f);
        textView10.setTextColor(-1);
        textView10.setGravity(17);
        this.camPermissionMsg = textView10;
        Button button5 = new Button(mainActivity);
        button5.setTextSize(15.0f);
        button5.setTypeface(null, 1);
        button5.setTextColor(-1);
        button5.setBackground(pillDrawable$default(this, "#FF5F00", null, 0, 6, null));
        button5.setAllCaps(false);
        this.camPermissionAllowBtn = button5;
        Button button6 = new Button(mainActivity);
        button6.setTextSize(14.0f);
        button6.setTypeface(null, 1);
        button6.setTextColor(Color.parseColor("#0A1550"));
        button6.setBackground(pillDrawable$default(this, "#FFFFFF", null, 0, 6, null));
        button6.setAllCaps(false);
        button6.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.returnToGuideFromCamera();
            }
        });
        this.camPermissionBackBtn = button6;
        LinearLayout linearLayout11 = this.camPermissionPanel;
        if (linearLayout11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout11 = null;
        }
        TextView textView11 = this.camPermissionMsg;
        if (textView11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionMsg");
            textView11 = null;
        }
        linearLayout11.addView(textView11);
        LinearLayout linearLayout12 = this.camPermissionPanel;
        if (linearLayout12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout12 = null;
        }
        Button button7 = this.camPermissionAllowBtn;
        if (button7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionAllowBtn");
            button7 = null;
        }
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, dp(52));
        layoutParams4.topMargin = dp(18);
        Unit unit3 = Unit.INSTANCE;
        linearLayout12.addView(button7, layoutParams4);
        LinearLayout linearLayout13 = this.camPermissionPanel;
        if (linearLayout13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout13 = null;
        }
        Button button8 = this.camPermissionBackBtn;
        if (button8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionBackBtn");
            button8 = null;
        }
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, dp(48));
        layoutParams5.topMargin = dp(10);
        Unit unit4 = Unit.INSTANCE;
        linearLayout13.addView(button8, layoutParams5);
        LinearLayout linearLayout14 = this.camPermissionPanel;
        if (linearLayout14 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout14 = null;
        }
        frameLayout.addView(linearLayout14);
        return frameLayout;
    }

    private final LinearLayout buildReviewOverlay() {
        MainActivity mainActivity = this;
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Color.parseColor("#FFF9F6"));
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(16), dp(14), dp(16), dp(8));
        this.revHeaderContainer = linearLayout2;
        Button button = new Button(mainActivity);
        button.setText("←");
        button.setTextSize(18.0f);
        button.setTextColor(Color.parseColor("#0A1550"));
        button.setBackground(pillDrawable$default(this, "#FFFFFF", "#EADCD3", 0, 4, null));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.handleReviewBack();
            }
        });
        TextView textView = new TextView(mainActivity);
        textView.setTextSize(16.0f);
        textView.setTypeface(null, 1);
        textView.setTextColor(Color.parseColor("#0A1550"));
        textView.setGravity(17);
        this.revHeaderTitle = textView;
        TextView textView2 = new TextView(mainActivity);
        textView2.setTextSize(13.0f);
        textView2.setTypeface(null, 1);
        textView2.setTextColor(Color.parseColor("#D94C00"));
        textView2.setBackground(pillDrawable$default(this, "#FFE6D2", null, 0, 6, null));
        textView2.setPadding(dp(12), dp(6), dp(12), dp(6));
        this.revHeaderBadge = textView2;
        LinearLayout linearLayout3 = this.revHeaderContainer;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderContainer");
            linearLayout3 = null;
        }
        linearLayout3.addView(button, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout linearLayout4 = this.revHeaderContainer;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderContainer");
            linearLayout4 = null;
        }
        TextView textView3 = this.revHeaderTitle;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderTitle");
            textView3 = null;
        }
        linearLayout4.addView(textView3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayout5 = this.revHeaderContainer;
        if (linearLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderContainer");
            linearLayout5 = null;
        }
        TextView textView4 = this.revHeaderBadge;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderBadge");
            textView4 = null;
        }
        linearLayout5.addView(textView4);
        LinearLayout linearLayout6 = this.revHeaderContainer;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revHeaderContainer");
            linearLayout6 = null;
        }
        linearLayout.addView(linearLayout6);
        ScrollView scrollView = new ScrollView(mainActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout7 = new LinearLayout(mainActivity);
        linearLayout7.setOrientation(1);
        linearLayout7.setPadding(dp(16), dp(4), dp(16), dp(12));
        scrollView.addView(linearLayout7);
        TextView textView5 = new TextView(mainActivity);
        textView5.setTextSize(23.0f);
        textView5.setTypeface(null, 1);
        textView5.setTextColor(Color.parseColor("#0A1550"));
        textView5.setPadding(0, dp(4), 0, dp(8));
        this.revMainTitle = textView5;
        linearLayout7.addView(textView5);
        TextView textView6 = new TextView(mainActivity);
        textView6.setTextSize(14.0f);
        textView6.setTypeface(null, 1);
        textView6.setTextColor(Color.parseColor("#172153"));
        textView6.setBackground(pillDrawable$default(this, "#FFF0DC", null, 16, 2, null));
        textView6.setPadding(dp(14), dp(10), dp(14), dp(10));
        this.revSummaryText = textView6;
        linearLayout7.addView(textView6);
        FrameLayout frameLayout = new FrameLayout(mainActivity);
        frameLayout.setBackground(pillDrawable$default(this, "#030303", null, 22, 2, null));
        frameLayout.setClipToOutline(true);
        TextureView textureView = new TextureView(mainActivity);
        this.revTextureView = textureView;
        frameLayout.addView(textureView, new FrameLayout.LayoutParams(-1, -1));
        Button button2 = new Button(mainActivity);
        button2.setText("▶");
        button2.setTextSize(22.0f);
        button2.setTextColor(-1);
        button2.setBackground(pillDrawable$default(this, "#66000000", "#FFFFFF", 0, 4, null));
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.toggleReviewPlayPause();
            }
        });
        this.revCenterPlayBtn = button2;
        frameLayout.addView(button2, new FrameLayout.LayoutParams(dp(60), dp(60), 17));
        LinearLayout linearLayout8 = new LinearLayout(mainActivity);
        linearLayout8.setOrientation(0);
        linearLayout8.setGravity(16);
        linearLayout8.setBackgroundColor(Color.parseColor("#88000000"));
        linearLayout8.setPadding(dp(10), dp(6), dp(10), dp(6));
        SeekBar seekBar = new SeekBar(mainActivity);
        seekBar.setMax(1000);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.vitrinevideo.app.MainActivity$buildReviewOverlay$7$1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar sb) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    VitrineMediaPlayer vitrineMediaPlayer = this.this$0.mediaPlayer;
                    if (vitrineMediaPlayer == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
                        vitrineMediaPlayer = null;
                    }
                    vitrineMediaPlayer.seekToFraction(progress / 1000.0f);
                }
            }
        });
        this.revSeekBar = seekBar;
        TextView textView7 = new TextView(mainActivity);
        textView7.setTextSize(12.0f);
        textView7.setTextColor(-1);
        textView7.setTypeface(null, 1);
        textView7.setText("00:00 / 00:06");
        this.revTimeText = textView7;
        SeekBar seekBar2 = this.revSeekBar;
        if (seekBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revSeekBar");
            seekBar2 = null;
        }
        linearLayout8.addView(seekBar2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView8 = this.revTimeText;
        if (textView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revTimeText");
            textView8 = null;
        }
        linearLayout8.addView(textView8);
        frameLayout.addView(linearLayout8, new FrameLayout.LayoutParams(-1, -2, 80));
        Pair<Integer, Integer> pairResponsivePlayerDimensions = responsivePlayerDimensions(0.4f, PsExtractor.VIDEO_STREAM_MASK, 390);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(pairResponsivePlayerDimensions.component1().intValue(), pairResponsivePlayerDimensions.component2().intValue());
        layoutParams.gravity = 1;
        layoutParams.topMargin = dp(12);
        linearLayout7.addView(frameLayout, layoutParams);
        LinearLayout linearLayout9 = new LinearLayout(mainActivity);
        linearLayout9.setOrientation(0);
        Button button3 = new Button(mainActivity);
        button3.setTextSize(13.0f);
        button3.setTypeface(null, 1);
        button3.setTextColor(Color.parseColor("#111E52"));
        button3.setBackground(pillDrawable("#FFFFFF", "#F0E6E1", 18));
        button3.setAllCaps(false);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.buildReviewOverlay$lambda$56$lambda$55(this.f$0, view);
            }
        });
        this.revSoundBtn = button3;
        Button button4 = new Button(mainActivity);
        button4.setTextSize(13.0f);
        button4.setTypeface(null, 1);
        button4.setTextColor(Color.parseColor("#111E52"));
        button4.setBackground(pillDrawable("#FFFFFF", "#F0E6E1", 18));
        button4.setAllCaps(false);
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.toggleReviewPlayPause();
            }
        });
        this.revPauseBtn = button4;
        Button button5 = this.revSoundBtn;
        if (button5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revSoundBtn");
            button5 = null;
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
        layoutParams2.setMarginEnd(dp(6));
        Unit unit = Unit.INSTANCE;
        linearLayout9.addView(button5, layoutParams2);
        Button button6 = this.revPauseBtn;
        if (button6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revPauseBtn");
            button6 = null;
        }
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, dp(48), 1.0f);
        layoutParams3.setMarginStart(dp(6));
        Unit unit2 = Unit.INSTANCE;
        linearLayout9.addView(button6, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = dp(12);
        Unit unit3 = Unit.INSTANCE;
        linearLayout7.addView(linearLayout9, layoutParams4);
        TextView textView9 = new TextView(mainActivity);
        textView9.setTextSize(13.0f);
        textView9.setTextColor(Color.parseColor("#3A4571"));
        textView9.setGravity(17);
        textView9.setPadding(0, dp(10), 0, dp(4));
        this.revValidationNote = textView9;
        linearLayout7.addView(textView9);
        linearLayout.addView(scrollView);
        LinearLayout linearLayout10 = new LinearLayout(mainActivity);
        linearLayout10.setOrientation(1);
        linearLayout10.setPadding(dp(16), dp(8), dp(16), dp(16));
        linearLayout10.setBackgroundColor(Color.parseColor("#FFF8F4"));
        this.revFooterContainer = linearLayout10;
        Button button7 = new Button(mainActivity);
        button7.setTextSize(16.5f);
        button7.setTypeface(null, 1);
        button7.setTextColor(Color.parseColor("#0A1550"));
        button7.setBackground(pillDrawable$default(this, "#FFFFFF", "#F1E7E1", 0, 4, null));
        button7.setAllCaps(false);
        button7.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda17
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onRetakeCurrentScene();
            }
        });
        this.revRedoBtn = button7;
        Button button8 = new Button(mainActivity);
        button8.setTextSize(16.0f);
        button8.setTypeface(null, 1);
        button8.setTextColor(-1);
        button8.setBackground(pillDrawable$default(this, "#14265D", null, 0, 6, null));
        button8.setAllCaps(false);
        button8.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.onAcceptCurrentScene();
            }
        });
        this.revNextBtn = button8;
        LinearLayout linearLayout11 = this.revFooterContainer;
        if (linearLayout11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revFooterContainer");
            linearLayout11 = null;
        }
        Button button9 = this.revRedoBtn;
        if (button9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revRedoBtn");
            button9 = null;
        }
        linearLayout11.addView(button9, new LinearLayout.LayoutParams(-1, dp(50)));
        LinearLayout linearLayout12 = this.revFooterContainer;
        if (linearLayout12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revFooterContainer");
            linearLayout12 = null;
        }
        Button button10 = this.revNextBtn;
        if (button10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revNextBtn");
            button10 = null;
        }
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, dp(56));
        layoutParams5.topMargin = dp(10);
        Unit unit4 = Unit.INSTANCE;
        linearLayout12.addView(button10, layoutParams5);
        LinearLayout linearLayout13 = this.revFooterContainer;
        if (linearLayout13 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("revFooterContainer");
            linearLayout13 = null;
        }
        linearLayout.addView(linearLayout13);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void buildReviewOverlay$lambda$56$lambda$55(MainActivity mainActivity, View view) {
        VitrineMediaPlayer vitrineMediaPlayer = mainActivity.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.replayWithSound();
    }

    private final LinearLayout buildRenderOverlay() {
        MainActivity mainActivity = this;
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setBackgroundColor(Color.parseColor("#FFF9F6"));
        linearLayout.setPadding(dp(24), dp(32), dp(24), dp(32));
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        linearLayout.setClickable(true);
        TextView textView = new TextView(mainActivity);
        textView.setTextSize(23.0f);
        LinearLayout linearLayout2 = null;
        textView.setTypeface(null, 1);
        textView.setTextColor(Color.parseColor("#0A1550"));
        textView.setGravity(17);
        this.rndTitle = textView;
        TextView textView2 = new TextView(mainActivity);
        textView2.setTextSize(36.0f);
        textView2.setTypeface(null, 1);
        textView2.setTextColor(Color.parseColor("#FF5F00"));
        textView2.setGravity(17);
        textView2.setPadding(0, dp(16), 0, dp(8));
        textView2.setText("0%");
        this.rndPercentText = textView2;
        ProgressBar progressBar = new ProgressBar(mainActivity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        this.rndProgressBar = progressBar;
        TextView textView3 = new TextView(mainActivity);
        textView3.setTextSize(15.0f);
        textView3.setTextColor(Color.parseColor("#3A4571"));
        textView3.setGravity(17);
        textView3.setPadding(0, dp(12), 0, dp(18));
        this.rndStageText = textView3;
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        linearLayout3.setOrientation(1);
        linearLayout3.setBackground(pillDrawable("#FFF0EE", "#FF4D4F", 18));
        linearLayout3.setPadding(dp(16), dp(16), dp(16), dp(16));
        linearLayout3.setVisibility(8);
        this.rndErrorBox = linearLayout3;
        TextView textView4 = new TextView(mainActivity);
        textView4.setTextSize(14.0f);
        textView4.setTextColor(Color.parseColor("#8A1214"));
        this.rndErrorDetails = textView4;
        Button button = new Button(mainActivity);
        button.setTextSize(15.0f);
        button.setTypeface(null, 1);
        button.setTextColor(-1);
        button.setBackground(pillDrawable$default(this, "#FF5F00", null, 0, 6, null));
        button.setAllCaps(false);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.launchRealMontageRender();
            }
        });
        this.rndRetryBtn = button;
        Button button2 = new Button(mainActivity);
        button2.setTextSize(15.0f);
        button2.setTypeface(null, 1);
        button2.setTextColor(Color.parseColor("#0A1550"));
        button2.setBackground(pillDrawable$default(this, "#FFFFFF", "#D8CFC9", 0, 4, null));
        button2.setAllCaps(false);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda23
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.returnToSceneGuide(3);
            }
        });
        this.rndBackScenesBtn = button2;
        LinearLayout linearLayout4 = this.rndErrorBox;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
            linearLayout4 = null;
        }
        TextView textView5 = this.rndErrorDetails;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorDetails");
            textView5 = null;
        }
        linearLayout4.addView(textView5);
        LinearLayout linearLayout5 = this.rndErrorBox;
        if (linearLayout5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
            linearLayout5 = null;
        }
        Button button3 = this.rndRetryBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndRetryBtn");
            button3 = null;
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(50));
        layoutParams.topMargin = dp(14);
        Unit unit = Unit.INSTANCE;
        linearLayout5.addView(button3, layoutParams);
        LinearLayout linearLayout6 = this.rndErrorBox;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
            linearLayout6 = null;
        }
        Button button4 = this.rndBackScenesBtn;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndBackScenesBtn");
            button4 = null;
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp(48));
        layoutParams2.topMargin = dp(10);
        Unit unit2 = Unit.INSTANCE;
        linearLayout6.addView(button4, layoutParams2);
        TextView textView6 = this.rndTitle;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndTitle");
            textView6 = null;
        }
        linearLayout.addView(textView6);
        TextView textView7 = this.rndPercentText;
        if (textView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndPercentText");
            textView7 = null;
        }
        linearLayout.addView(textView7);
        ProgressBar progressBar2 = this.rndProgressBar;
        if (progressBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndProgressBar");
            progressBar2 = null;
        }
        linearLayout.addView(progressBar2, new LinearLayout.LayoutParams(-1, dp(12)));
        TextView textView8 = this.rndStageText;
        if (textView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndStageText");
            textView8 = null;
        }
        linearLayout.addView(textView8);
        LinearLayout linearLayout7 = this.rndErrorBox;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
        } else {
            linearLayout2 = linearLayout7;
        }
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        return linearLayout;
    }

    private final LinearLayout buildFinalOverlay() {
        LinearLayout linearLayout;
        MainActivity mainActivity = this;
        LinearLayout linearLayout2 = new LinearLayout(mainActivity);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackgroundColor(Color.parseColor("#FFF9F6"));
        linearLayout2.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        linearLayout2.setClickable(true);
        ScrollView scrollView = new ScrollView(mainActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout3 = new LinearLayout(mainActivity);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(dp(18), dp(18), dp(18), dp(18));
        this.finBodyContainer = linearLayout3;
        scrollView.addView(linearLayout3);
        TextView textView = new TextView(mainActivity);
        textView.setTextSize(22.0f);
        textView.setTypeface(null, 1);
        textView.setTextColor(Color.parseColor("#0A1550"));
        textView.setGravity(17);
        textView.setPadding(0, dp(4), 0, dp(10));
        this.finTitle = textView;
        LinearLayout linearLayout4 = this.finBodyContainer;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finBodyContainer");
            linearLayout4 = null;
        }
        TextView textView2 = this.finTitle;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finTitle");
            textView2 = null;
        }
        linearLayout4.addView(textView2);
        FrameLayout frameLayout = new FrameLayout(mainActivity);
        frameLayout.setBackground(pillDrawable$default(this, "#030303", null, 22, 2, null));
        frameLayout.setClipToOutline(true);
        TextureView textureView = new TextureView(mainActivity);
        this.finTextureView = textureView;
        frameLayout.addView(textureView, new FrameLayout.LayoutParams(-1, -1));
        final Button button = new Button(mainActivity);
        button.setText("⏸");
        button.setTextSize(20.0f);
        button.setTextColor(-1);
        button.setBackground(pillDrawable$default(this, "#66000000", "#FFFFFF", 0, 4, null));
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda30
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.buildFinalOverlay$lambda$88$lambda$87(this.f$0, button, view);
            }
        });
        this.finPlayPauseBtn = button;
        frameLayout.addView(button, new FrameLayout.LayoutParams(dp(58), dp(58), 17));
        LinearLayout linearLayout5 = new LinearLayout(mainActivity);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        linearLayout5.setBackgroundColor(Color.parseColor("#88000000"));
        linearLayout5.setPadding(dp(10), dp(6), dp(10), dp(6));
        SeekBar seekBar = new SeekBar(mainActivity);
        seekBar.setMax(1000);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.vitrinevideo.app.MainActivity$buildFinalOverlay$4$1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar sb) {
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    VitrineMediaPlayer vitrineMediaPlayer = this.this$0.mediaPlayer;
                    if (vitrineMediaPlayer == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
                        vitrineMediaPlayer = null;
                    }
                    vitrineMediaPlayer.seekToFraction(progress / 1000.0f);
                }
            }
        });
        this.finSeekBar = seekBar;
        TextView textView3 = new TextView(mainActivity);
        textView3.setTextSize(12.0f);
        textView3.setTextColor(-1);
        textView3.setTypeface(null, 1);
        this.finTimeText = textView3;
        SeekBar seekBar2 = this.finSeekBar;
        if (seekBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finSeekBar");
            seekBar2 = null;
        }
        linearLayout5.addView(seekBar2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView4 = this.finTimeText;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finTimeText");
            textView4 = null;
        }
        linearLayout5.addView(textView4);
        frameLayout.addView(linearLayout5, new FrameLayout.LayoutParams(-1, -2, 80));
        Pair<Integer, Integer> pairResponsivePlayerDimensions = responsivePlayerDimensions(0.42f, PsExtractor.VIDEO_STREAM_MASK, 400);
        int iIntValue = pairResponsivePlayerDimensions.component1().intValue();
        int iIntValue2 = pairResponsivePlayerDimensions.component2().intValue();
        LinearLayout linearLayout6 = this.finBodyContainer;
        if (linearLayout6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finBodyContainer");
            linearLayout6 = null;
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(iIntValue, iIntValue2);
        layoutParams.gravity = 1;
        Unit unit = Unit.INSTANCE;
        linearLayout6.addView(frameLayout, layoutParams);
        Button button2 = new Button(mainActivity);
        button2.setTextSize(14.0f);
        button2.setTypeface(null, 1);
        button2.setTextColor(Color.parseColor("#111E52"));
        button2.setBackground(pillDrawable$default(this, "#FFFFFF", "#F0E6E1", 0, 4, null));
        button2.setAllCaps(false);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.buildFinalOverlay$lambda$94$lambda$93(this.f$0, view);
            }
        });
        this.finReplaySoundBtn = button2;
        LinearLayout linearLayout7 = this.finBodyContainer;
        if (linearLayout7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finBodyContainer");
            linearLayout7 = null;
        }
        Button button3 = this.finReplaySoundBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finReplaySoundBtn");
            button3 = null;
        }
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp(46));
        layoutParams2.topMargin = dp(10);
        Unit unit2 = Unit.INSTANCE;
        linearLayout7.addView(button3, layoutParams2);
        TextView textView5 = new TextView(mainActivity);
        textView5.setTextSize(13.0f);
        textView5.setTextColor(Color.parseColor("#1B2657"));
        textView5.setBackground(pillDrawable("#FFFFFF", "#F0DBCF", 16));
        textView5.setPadding(dp(14), dp(12), dp(14), dp(12));
        this.finStatsText = textView5;
        LinearLayout linearLayout8 = this.finBodyContainer;
        if (linearLayout8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finBodyContainer");
            linearLayout8 = null;
        }
        TextView textView6 = this.finStatsText;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finStatsText");
            textView6 = null;
        }
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(10);
        Unit unit3 = Unit.INSTANCE;
        linearLayout8.addView(textView6, layoutParams3);
        linearLayout2.addView(scrollView);
        LinearLayout linearLayout9 = new LinearLayout(mainActivity);
        linearLayout9.setOrientation(1);
        linearLayout9.setPadding(dp(18), dp(10), dp(18), dp(16));
        this.finFooterContainer = linearLayout9;
        Button button4 = new Button(mainActivity);
        button4.setTextSize(16.0f);
        button4.setTypeface(null, 1);
        button4.setTextColor(-1);
        button4.setBackground(pillDrawable$default(this, "#FF5F00", null, 0, 6, null));
        button4.setAllCaps(false);
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.shareFinalMp4();
            }
        });
        this.finShareBtn = button4;
        Button button5 = new Button(mainActivity);
        button5.setTextSize(15.0f);
        button5.setTypeface(null, 1);
        button5.setTextColor(-1);
        button5.setBackground(pillDrawable$default(this, "#14265D", null, 0, 6, null));
        button5.setAllCaps(false);
        button5.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.startFreshSession();
            }
        });
        this.finNewVideoBtn = button5;
        LinearLayout linearLayout10 = this.finFooterContainer;
        if (linearLayout10 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finFooterContainer");
            linearLayout10 = null;
        }
        Button button6 = this.finShareBtn;
        if (button6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finShareBtn");
            button6 = null;
        }
        linearLayout10.addView(button6, new LinearLayout.LayoutParams(-1, dp(54)));
        LinearLayout linearLayout11 = this.finFooterContainer;
        if (linearLayout11 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finFooterContainer");
            linearLayout11 = null;
        }
        Button button7 = this.finNewVideoBtn;
        if (button7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finNewVideoBtn");
            button7 = null;
        }
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, dp(52));
        layoutParams4.topMargin = dp(8);
        Unit unit4 = Unit.INSTANCE;
        linearLayout11.addView(button7, layoutParams4);
        LinearLayout linearLayout12 = this.finFooterContainer;
        if (linearLayout12 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finFooterContainer");
            linearLayout = null;
        } else {
            linearLayout = linearLayout12;
        }
        linearLayout2.addView(linearLayout);
        return linearLayout2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void buildFinalOverlay$lambda$88$lambda$87(MainActivity mainActivity, Button button, View view) {
        VitrineMediaPlayer vitrineMediaPlayer = mainActivity.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        button.setText(vitrineMediaPlayer.togglePlayPause() ? "⏸" : "▶");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void buildFinalOverlay$lambda$94$lambda$93(MainActivity mainActivity, View view) {
        VitrineMediaPlayer vitrineMediaPlayer = mainActivity.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.replayWithSound();
    }

    private final void setupWebView() {
        WebView webView = this.webView;
        WebView webView2 = null;
        if (webView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView = null;
        }
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setTextZoom(100);
        WebView webView3 = this.webView;
        if (webView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView3 = null;
        }
        webView3.setOverScrollMode(2);
        WebView webView4 = this.webView;
        if (webView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView4 = null;
        }
        webView4.setHorizontalScrollBarEnabled(false);
        WebView webView5 = this.webView;
        if (webView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView5 = null;
        }
        webView5.setVerticalScrollBarEnabled(false);
        WebView webView6 = this.webView;
        if (webView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView6 = null;
        }
        webView6.addJavascriptInterface(new VitrineJsBridge(), "VitrineAndroid");
        WebView webView7 = this.webView;
        if (webView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView7 = null;
        }
        webView7.setWebViewClient(new AssetWebViewClient(this, new Function0() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda5
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.setupWebView$lambda$105(this.f$0);
            }
        }));
        WebView webView8 = this.webView;
        if (webView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
        } else {
            webView2 = webView8;
        }
        webView2.loadUrl(AssetWebViewClient.ENTRY_URL);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit setupWebView$lambda$105(MainActivity mainActivity) {
        mainActivity.pushSystemInsetsToWeb();
        mainActivity.pushSavedResponsesToWeb();
        return Unit.INSTANCE;
    }

    static /* synthetic */ void preloadTemplatePackage$default(MainActivity mainActivity, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            str = sessionLifecycleManager.getTemplateId();
        }
        mainActivity.preloadTemplatePackage(str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void preloadTemplatePackage(final String templateId) {
        this.ioExec.execute(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda28
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.preloadTemplatePackage$lambda$108(this.f$0, templateId);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void preloadTemplatePackage$lambda$108(MainActivity mainActivity, String str) {
        Object objM792constructorimpl;
        try {
            Result.Companion companion = Result.INSTANCE;
            TemplatePackageRepository templatePackageRepository = TemplatePackageRepository.INSTANCE;
            Context applicationContext = mainActivity.getApplicationContext();
            Intrinsics.checkNotNullExpressionValue(applicationContext, "getApplicationContext(...)");
            objM792constructorimpl = Result.m792constructorimpl(templatePackageRepository.ensureLoaded(applicationContext, str));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m799isSuccessimpl(objM792constructorimpl)) {
            LoadedTemplatePackage loadedTemplatePackage = (LoadedTemplatePackage) objM792constructorimpl;
            SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
            SessionLifecycleManager sessionLifecycleManager2 = null;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            if (!Intrinsics.areEqual(sessionLifecycleManager.getTemplateId(), str)) {
                BeautyT1ContractParser beautyT1ContractParser = BeautyT1ContractParser.INSTANCE;
                String templateId = loadedTemplatePackage.getTemplateId();
                SessionLifecycleManager sessionLifecycleManager3 = mainActivity.sessionManager;
                if (sessionLifecycleManager3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionLifecycleManager3 = null;
                }
                if (!beautyT1ContractParser.isCompatiblePackageIdentity(templateId, sessionLifecycleManager3.getTemplateId())) {
                    return;
                }
            }
            mainActivity.loadedPackage = loadedTemplatePackage;
            SessionLifecycleManager sessionLifecycleManager4 = mainActivity.sessionManager;
            if (sessionLifecycleManager4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            } else {
                sessionLifecycleManager2 = sessionLifecycleManager4;
            }
            sessionLifecycleManager2.configureForPackage(loadedTemplatePackage);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void pushSavedResponsesToWeb() {
        SessionLifecycleManager sessionLifecycleManager = this.sessionManager;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        Map<String, String> responses = sessionLifecycleManager.getResponses();
        Intrinsics.checkNotNull(responses, "null cannot be cast to non-null type kotlin.collections.Map<*, *>");
        String string = new JSONObject(responses).toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        String strQuote = JSONObject.quote(string);
        WebView webView = this.webView;
        if (webView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView = null;
        }
        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.restoreResponses(" + strQuote + ");", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0076  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x0105  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.capture.SceneCaptureGuideSpec getSceneGuideSpec(int r32) {
        /*
            Method dump skipped, instructions count: 535
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.MainActivity.getSceneGuideSpec(int):com.vitrinevideo.engine.capture.SceneCaptureGuideSpec");
    }

    private final void showOverlay(OverlayState target) {
        this.overlayState = target;
        FrameLayout frameLayout = this.cameraOverlay;
        LinearLayout linearLayout = null;
        if (frameLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraOverlay");
            frameLayout = null;
        }
        frameLayout.setVisibility(target == OverlayState.CAMERA ? 0 : 8);
        LinearLayout linearLayout2 = this.reviewOverlay;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("reviewOverlay");
            linearLayout2 = null;
        }
        linearLayout2.setVisibility(target == OverlayState.REVIEW ? 0 : 8);
        LinearLayout linearLayout3 = this.renderOverlay;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("renderOverlay");
            linearLayout3 = null;
        }
        linearLayout3.setVisibility(target == OverlayState.RENDERING ? 0 : 8);
        LinearLayout linearLayout4 = this.finalOverlay;
        if (linearLayout4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finalOverlay");
        } else {
            linearLayout = linearLayout4;
        }
        linearLayout.setVisibility(target != OverlayState.FINAL_PLAYER ? 8 : 0);
        updateSystemBarsAppearance();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void openSceneCamera(int sceneIndex) {
        String str;
        SessionLifecycleManager sessionLifecycleManager = this.sessionManager;
        Button button = null;
        LinearLayout linearLayout = null;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        if (!sessionLifecycleManager.getProgression().canOpenSceneCamera(sceneIndex)) {
            returnToSceneGuide(RangesKt.coerceAtLeast(sceneIndex - 1, 0));
            return;
        }
        this.activeSceneIndex = sceneIndex;
        SessionLifecycleManager sessionLifecycleManager2 = this.sessionManager;
        if (sessionLifecycleManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager2 = null;
        }
        sessionLifecycleManager2.onGuideVisited(sceneIndex);
        GuideAudioPlayer guideAudioPlayer = this.guideAudioPlayer;
        if (guideAudioPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
            guideAudioPlayer = null;
        }
        guideAudioPlayer.stopAndReset();
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        showOverlay(OverlayState.CAMERA);
        SceneCaptureGuideSpec sceneGuideSpec = getSceneGuideSpec(sceneIndex);
        TextView textView = this.camSceneBadge;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camSceneBadge");
            textView = null;
        }
        int i = sceneIndex + 1;
        StringBuilder sb = fr() ? new StringBuilder("Scène ") : new StringBuilder("Scene ");
        sb.append(i);
        sb.append(" / 4");
        textView.setText(sb.toString());
        TextView textView2 = this.camPromptText;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPromptText");
            textView2 = null;
        }
        textView2.setText(sceneGuideSpec.getOnScreenPrompt());
        TextView textView3 = this.camTimerText;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
            textView3 = null;
        }
        textView3.setText("00:00 / 00:" + StringsKt.padStart(String.valueOf(sceneGuideSpec.getDurationSec()), 2, '0'));
        ProgressBar progressBar = this.camProgressBar;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
            progressBar = null;
        }
        progressBar.setProgress(0);
        TextView textView4 = this.camRecIndicator;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView4 = null;
        }
        textView4.setText(fr() ? "CAMÉRA PRÊTE" : "CAMERA READY");
        TextView textView5 = this.camRecIndicator;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView5 = null;
        }
        textView5.setBackground(pillDrawable$default(this, "#2D3347", null, 0, 6, null));
        Button button2 = this.camActionBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button2 = null;
        }
        button2.setEnabled(true);
        Button button3 = this.camActionBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button3 = null;
        }
        button3.setBackground(pillDrawable$default(this, "#FF5F00", null, 0, 6, null));
        Button button4 = this.camActionBtn;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button4 = null;
        }
        if (fr()) {
            str = "DÉMARRER L'ENREGISTREMENT (" + sceneGuideSpec.getDurationSec() + " s)";
        } else {
            str = "START RECORDING (" + sceneGuideSpec.getDurationSec() + " s)";
        }
        button4.setText(str);
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        if (cameraXSceneRecorder.hasPermissions()) {
            LinearLayout linearLayout2 = this.camPermissionPanel;
            if (linearLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            } else {
                linearLayout = linearLayout2;
            }
            linearLayout.setVisibility(8);
            bindCameraPreview();
            return;
        }
        Button button5 = this.camActionBtn;
        if (button5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
        } else {
            button = button5;
        }
        button.setEnabled(false);
        this.permissionLauncher.launch(new String[]{"android.permission.CAMERA", "android.permission.RECORD_AUDIO"});
    }

    private final void bindCameraPreview() {
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        PreviewView previewView = null;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        PreviewView previewView2 = this.camPreviewView;
        if (previewView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPreviewView");
        } else {
            previewView = previewView2;
        }
        cameraXSceneRecorder.bindPreview(previewView, new CameraXSceneRecorder.Callback() { // from class: com.vitrinevideo.app.MainActivity.bindCameraPreview.1
            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onCameraReady() {
                LinearLayout linearLayout = MainActivity.this.camPermissionPanel;
                Button button = null;
                if (linearLayout == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
                    linearLayout = null;
                }
                linearLayout.setVisibility(8);
                Button button2 = MainActivity.this.camActionBtn;
                if (button2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                } else {
                    button = button2;
                }
                button.setEnabled(true);
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onCameraError(String code, String message) {
                Intrinsics.checkNotNullParameter(code, "code");
                Intrinsics.checkNotNullParameter(message, "message");
                MainActivity.this.isRecordingNow = false;
                if (Intrinsics.areEqual(code, "PERMISSIONS_MISSING")) {
                    MainActivity.this.showPermissionError(message);
                } else {
                    MainActivity.this.showCameraFailurePanel(message);
                }
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingTick(long elapsedMs, long targetMs) {
                int i = (int) (elapsedMs / 1000);
                int i2 = (int) (targetMs / 1000);
                TextView textView = MainActivity.this.camTimerText;
                ProgressBar progressBar = null;
                if (textView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
                    textView = null;
                }
                textView.setText("00:" + StringsKt.padStart(String.valueOf(i), 2, '0') + " / 00:" + StringsKt.padStart(String.valueOf(i2), 2, '0'));
                ProgressBar progressBar2 = MainActivity.this.camProgressBar;
                if (progressBar2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
                } else {
                    progressBar = progressBar2;
                }
                progressBar.setProgress(RangesKt.coerceIn((int) ((elapsedMs * 1000) / RangesKt.coerceAtLeast(targetMs, 1L)), 0, 1000));
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingFinished(CapturedSceneTake take) {
                Intrinsics.checkNotNullParameter(take, "take");
                MainActivity.this.isRecordingNow = false;
                SessionLifecycleManager sessionLifecycleManager = MainActivity.this.sessionManager;
                CameraXSceneRecorder cameraXSceneRecorder2 = null;
                if (sessionLifecycleManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionLifecycleManager = null;
                }
                sessionLifecycleManager.onSceneRecordingCompleted(take);
                CameraXSceneRecorder cameraXSceneRecorder3 = MainActivity.this.cameraRecorder;
                if (cameraXSceneRecorder3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
                } else {
                    cameraXSceneRecorder2 = cameraXSceneRecorder3;
                }
                cameraXSceneRecorder2.unbind();
                MainActivity.this.openSceneReview(take.getSceneIndex());
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingAborted() {
                String str;
                MainActivity.this.isRecordingNow = false;
                MainActivity mainActivity = MainActivity.this;
                SceneCaptureGuideSpec sceneGuideSpec = mainActivity.getSceneGuideSpec(mainActivity.activeSceneIndex);
                TextView textView = MainActivity.this.camRecIndicator;
                Button button = null;
                if (textView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                    textView = null;
                }
                textView.setText(MainActivity.this.fr() ? "PRISE ANNULÉE" : "TAKE CANCELLED");
                TextView textView2 = MainActivity.this.camRecIndicator;
                if (textView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                    textView2 = null;
                }
                textView2.setBackground(MainActivity.pillDrawable$default(MainActivity.this, "#2D3347", null, 0, 6, null));
                TextView textView3 = MainActivity.this.camTimerText;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
                    textView3 = null;
                }
                textView3.setText("00:00 / 00:" + StringsKt.padStart(String.valueOf(sceneGuideSpec.getDurationSec()), 2, '0'));
                ProgressBar progressBar = MainActivity.this.camProgressBar;
                if (progressBar == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
                    progressBar = null;
                }
                progressBar.setProgress(0);
                Button button2 = MainActivity.this.camActionBtn;
                if (button2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                    button2 = null;
                }
                button2.setEnabled(true);
                Button button3 = MainActivity.this.camActionBtn;
                if (button3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                    button3 = null;
                }
                button3.setBackground(MainActivity.pillDrawable$default(MainActivity.this, "#FF5F00", null, 0, 6, null));
                Button button4 = MainActivity.this.camActionBtn;
                if (button4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                } else {
                    button = button4;
                }
                if (MainActivity.this.fr()) {
                    str = "DÉMARRER L'ENREGISTREMENT (" + sceneGuideSpec.getDurationSec() + " s)";
                } else {
                    str = "START RECORDING (" + sceneGuideSpec.getDurationSec() + " s)";
                }
                button.setText(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onCameraActionClick() {
        RecordingCountdown recordingCountdown = null;
        CameraXSceneRecorder cameraXSceneRecorder = null;
        if (this.isRecordingNow) {
            CameraXSceneRecorder cameraXSceneRecorder2 = this.cameraRecorder;
            if (cameraXSceneRecorder2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            } else {
                cameraXSceneRecorder = cameraXSceneRecorder2;
            }
            cameraXSceneRecorder.cancelActiveRecording();
            return;
        }
        RecordingCountdown recordingCountdown2 = this.recordingCountdown;
        if (recordingCountdown2 != null) {
            if (recordingCountdown2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                recordingCountdown2 = null;
            }
            if (recordingCountdown2.getRunning()) {
                return;
            }
        }
        Button button = this.camActionBtn;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button = null;
        }
        button.setEnabled(false);
        TextView textView = this.camRecIndicator;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView = null;
        }
        textView.setText(fr() ? "PRÊT ?" : "READY?");
        TextView textView2 = this.camRecIndicator;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView2 = null;
        }
        textView2.setBackground(pillDrawable$default(this, "#2D3347", null, 0, 6, null));
        RecordingCountdown recordingCountdown3 = this.recordingCountdown;
        if (recordingCountdown3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
        } else {
            recordingCountdown = recordingCountdown3;
        }
        recordingCountdown.start(new Function0() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda29
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return MainActivity.onCameraActionClick$lambda$109(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit onCameraActionClick$lambda$109(MainActivity mainActivity) {
        mainActivity.beginCameraRecording();
        return Unit.INSTANCE;
    }

    private final void beginCameraRecording() {
        CameraXSceneRecorder cameraXSceneRecorder;
        if (this.isRecordingNow) {
            return;
        }
        final SceneCaptureGuideSpec sceneGuideSpec = getSceneGuideSpec(this.activeSceneIndex);
        SessionLifecycleManager sessionLifecycleManager = this.sessionManager;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        File fileCurrentSessionCaptureDir = sessionLifecycleManager.currentSessionCaptureDir();
        this.isRecordingNow = true;
        Button button = this.camActionBtn;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button = null;
        }
        button.setEnabled(true);
        TextView textView = this.camRecIndicator;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView = null;
        }
        textView.setText(fr() ? "● ON FILME" : "● FILMING");
        TextView textView2 = this.camRecIndicator;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
            textView2 = null;
        }
        textView2.setBackground(pillDrawable$default(this, "#D92D20", null, 0, 6, null));
        Button button2 = this.camActionBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button2 = null;
        }
        button2.setBackground(pillDrawable$default(this, "#3A4571", null, 0, 6, null));
        Button button3 = this.camActionBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
            button3 = null;
        }
        button3.setText(fr() ? "ANNULER LA PRISE" : "CANCEL TAKE");
        CameraXSceneRecorder cameraXSceneRecorder2 = this.cameraRecorder;
        if (cameraXSceneRecorder2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        } else {
            cameraXSceneRecorder = cameraXSceneRecorder2;
        }
        cameraXSceneRecorder.startRecording(this.activeSceneIndex, sceneGuideSpec.getSceneId(), sceneGuideSpec.getDurationSec(), fileCurrentSessionCaptureDir, new CameraXSceneRecorder.Callback() { // from class: com.vitrinevideo.app.MainActivity.beginCameraRecording.1
            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onCameraReady() {
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onCameraError(String code, String message) {
                Intrinsics.checkNotNullParameter(code, "code");
                Intrinsics.checkNotNullParameter(message, "message");
                MainActivity.this.isRecordingNow = false;
                MainActivity.this.showCameraFailurePanel(message);
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingTick(long elapsedMs, long targetMs) {
                int i = (int) (elapsedMs / 1000);
                int i2 = (int) (targetMs / 1000);
                TextView textView3 = MainActivity.this.camTimerText;
                ProgressBar progressBar = null;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
                    textView3 = null;
                }
                textView3.setText("00:" + StringsKt.padStart(String.valueOf(i), 2, '0') + " / 00:" + StringsKt.padStart(String.valueOf(i2), 2, '0'));
                ProgressBar progressBar2 = MainActivity.this.camProgressBar;
                if (progressBar2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
                } else {
                    progressBar = progressBar2;
                }
                progressBar.setProgress(RangesKt.coerceIn((int) ((elapsedMs * 1000) / RangesKt.coerceAtLeast(targetMs, 1L)), 0, 1000));
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingFinished(CapturedSceneTake take) {
                Intrinsics.checkNotNullParameter(take, "take");
                MainActivity.this.isRecordingNow = false;
                SessionLifecycleManager sessionLifecycleManager2 = MainActivity.this.sessionManager;
                CameraXSceneRecorder cameraXSceneRecorder3 = null;
                if (sessionLifecycleManager2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionLifecycleManager2 = null;
                }
                sessionLifecycleManager2.onSceneRecordingCompleted(take);
                CameraXSceneRecorder cameraXSceneRecorder4 = MainActivity.this.cameraRecorder;
                if (cameraXSceneRecorder4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
                } else {
                    cameraXSceneRecorder3 = cameraXSceneRecorder4;
                }
                cameraXSceneRecorder3.unbind();
                MainActivity.this.openSceneReview(take.getSceneIndex());
            }

            @Override // com.vitrinevideo.app.camera.CameraXSceneRecorder.Callback
            public void onRecordingAborted() {
                String str;
                MainActivity.this.isRecordingNow = false;
                TextView textView3 = MainActivity.this.camRecIndicator;
                Button button4 = null;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                    textView3 = null;
                }
                textView3.setText(MainActivity.this.fr() ? "PRISE ANNULÉE" : "TAKE CANCELLED");
                TextView textView4 = MainActivity.this.camRecIndicator;
                if (textView4 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                    textView4 = null;
                }
                textView4.setBackground(MainActivity.pillDrawable$default(MainActivity.this, "#2D3347", null, 0, 6, null));
                TextView textView5 = MainActivity.this.camTimerText;
                if (textView5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camTimerText");
                    textView5 = null;
                }
                textView5.setText("00:00 / 00:" + StringsKt.padStart(String.valueOf(sceneGuideSpec.getDurationSec()), 2, '0'));
                ProgressBar progressBar = MainActivity.this.camProgressBar;
                if (progressBar == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camProgressBar");
                    progressBar = null;
                }
                progressBar.setProgress(0);
                Button button5 = MainActivity.this.camActionBtn;
                if (button5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                    button5 = null;
                }
                button5.setBackground(MainActivity.pillDrawable$default(MainActivity.this, "#FF5F00", null, 0, 6, null));
                Button button6 = MainActivity.this.camActionBtn;
                if (button6 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                } else {
                    button4 = button6;
                }
                if (MainActivity.this.fr()) {
                    str = "DÉMARRER L'ENREGISTREMENT (" + sceneGuideSpec.getDurationSec() + " s)";
                } else {
                    str = "START RECORDING (" + sceneGuideSpec.getDurationSec() + " s)";
                }
                button4.setText(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void handleCameraBackClick() {
        RecordingCountdown recordingCountdown = this.recordingCountdown;
        CameraXSceneRecorder cameraXSceneRecorder = null;
        TextView textView = null;
        if (recordingCountdown != null) {
            if (recordingCountdown == null) {
                Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                recordingCountdown = null;
            }
            if (recordingCountdown.getRunning()) {
                RecordingCountdown recordingCountdown2 = this.recordingCountdown;
                if (recordingCountdown2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                    recordingCountdown2 = null;
                }
                recordingCountdown2.cancel();
                Button button = this.camActionBtn;
                if (button == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camActionBtn");
                    button = null;
                }
                button.setEnabled(true);
                TextView textView2 = this.camRecIndicator;
                if (textView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                    textView2 = null;
                }
                textView2.setText(fr() ? "CAMÉRA PRÊTE" : "CAMERA READY");
                TextView textView3 = this.camRecIndicator;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("camRecIndicator");
                } else {
                    textView = textView3;
                }
                textView.setBackground(pillDrawable$default(this, "#2D3347", null, 0, 6, null));
                return;
            }
        }
        if (this.isRecordingNow) {
            CameraXSceneRecorder cameraXSceneRecorder2 = this.cameraRecorder;
            if (cameraXSceneRecorder2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            } else {
                cameraXSceneRecorder = cameraXSceneRecorder2;
            }
            cameraXSceneRecorder.cancelActiveRecording();
            return;
        }
        returnToGuideFromCamera();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void returnToGuideFromCamera() {
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        cameraXSceneRecorder.unbind();
        returnToSceneGuide(this.activeSceneIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showPermissionError(String message) {
        LinearLayout linearLayout = this.camPermissionPanel;
        Button button = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout = null;
        }
        linearLayout.setVisibility(0);
        TextView textView = this.camPermissionMsg;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionMsg");
            textView = null;
        }
        textView.setText(message);
        Button button2 = this.camPermissionAllowBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionAllowBtn");
            button2 = null;
        }
        button2.setText(fr() ? "AUTORISER CAMÉRA & MICRO" : "ALLOW CAMERA & MIC");
        Button button3 = this.camPermissionBackBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionBackBtn");
            button3 = null;
        }
        button3.setText(fr() ? "RETOUR AU GUIDE" : "BACK TO GUIDE");
        Button button4 = this.camPermissionAllowBtn;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionAllowBtn");
        } else {
            button = button4;
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.showPermissionError$lambda$111(this.f$0, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showPermissionError$lambda$111(MainActivity mainActivity, View view) {
        if (mainActivity.shouldShowRequestPermissionRationale("android.permission.CAMERA") || mainActivity.shouldShowRequestPermissionRationale("android.permission.RECORD_AUDIO")) {
            mainActivity.permissionLauncher.launch(new String[]{"android.permission.CAMERA", "android.permission.RECORD_AUDIO"});
            return;
        }
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
        intent.setData(Uri.fromParts("package", mainActivity.getPackageName(), null));
        mainActivity.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showCameraFailurePanel(String message) {
        LinearLayout linearLayout = this.camPermissionPanel;
        Button button = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout = null;
        }
        linearLayout.setVisibility(0);
        TextView textView = this.camPermissionMsg;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionMsg");
            textView = null;
        }
        textView.setText(message);
        Button button2 = this.camPermissionAllowBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionAllowBtn");
            button2 = null;
        }
        button2.setText(fr() ? "RÉESSAYER LA CAMÉRA" : "RETRY CAMERA");
        Button button3 = this.camPermissionBackBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionBackBtn");
            button3 = null;
        }
        button3.setText(fr() ? "RETOUR AU GUIDE" : "BACK TO GUIDE");
        Button button4 = this.camPermissionAllowBtn;
        if (button4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionAllowBtn");
        } else {
            button = button4;
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.showCameraFailurePanel$lambda$112(this.f$0, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showCameraFailurePanel$lambda$112(MainActivity mainActivity, View view) {
        LinearLayout linearLayout = mainActivity.camPermissionPanel;
        CameraXSceneRecorder cameraXSceneRecorder = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
        CameraXSceneRecorder cameraXSceneRecorder2 = mainActivity.cameraRecorder;
        if (cameraXSceneRecorder2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
        } else {
            cameraXSceneRecorder = cameraXSceneRecorder2;
        }
        if (cameraXSceneRecorder.hasPermissions()) {
            mainActivity.bindCameraPreview();
        } else {
            mainActivity.permissionLauncher.launch(new String[]{"android.permission.CAMERA", "android.permission.RECORD_AUDIO"});
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:85:0x01dc  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final void openSceneReview(int r17) {
        /*
            Method dump skipped, instructions count: 555
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.MainActivity.openSceneReview(int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void toggleReviewPlayPause() {
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.togglePlayPause();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void handleReviewBack() {
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        returnToSceneGuide(this.activeSceneIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onRetakeCurrentScene() {
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        SessionLifecycleManager sessionLifecycleManager = null;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        SessionLifecycleManager sessionLifecycleManager2 = this.sessionManager;
        if (sessionLifecycleManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
        } else {
            sessionLifecycleManager = sessionLifecycleManager2;
        }
        sessionLifecycleManager.retakeScene(this.activeSceneIndex);
        returnToSceneGuide(this.activeSceneIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onAcceptCurrentScene() {
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        SessionLifecycleManager sessionLifecycleManager = this.sessionManager;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        sessionLifecycleManager.acceptScene(this.activeSceneIndex);
        int i = this.activeSceneIndex;
        if (i < 3) {
            returnToSceneGuide(i + 1);
            return;
        }
        TemplateCatalogue templateCatalogue = TemplateCatalogue.INSTANCE;
        SessionLifecycleManager sessionLifecycleManager2 = this.sessionManager;
        if (sessionLifecycleManager2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager2 = null;
        }
        if (templateCatalogue.isBeautyCaptureOnly(sessionLifecycleManager2.getTemplateId())) {
            RecordingCountdown recordingCountdown = this.recordingCountdown;
            if (recordingCountdown != null) {
                if (recordingCountdown == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                    recordingCountdown = null;
                }
                recordingCountdown.cancel();
            }
            CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
            if (cameraXSceneRecorder == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
                cameraXSceneRecorder = null;
            }
            cameraXSceneRecorder.unbind();
            showOverlay(OverlayState.NONE);
            WebView webView = this.webView;
            if (webView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("webView");
                webView = null;
            }
            webView.evaluateJavascript("window.__vitrineFlow && window.__vitrineFlow.setBeautyCaptureComplete();", null);
            return;
        }
        launchRealMontageRender();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void returnToSceneGuide(int sceneIndex) {
        RecordingCountdown recordingCountdown = this.recordingCountdown;
        if (recordingCountdown != null) {
            if (recordingCountdown == null) {
                Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                recordingCountdown = null;
            }
            recordingCountdown.cancel();
        }
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        cameraXSceneRecorder.unbind();
        showOverlay(OverlayState.NONE);
        WebView webView = this.webView;
        if (webView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("webView");
            webView = null;
        }
        webView.evaluateJavascript("window.VitrineNativeCallback && window.VitrineNativeCallback.goToSceneGuide(" + sceneIndex + ");", null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void launchRealMontageRender() {
        GuideAudioPlayer guideAudioPlayer = this.guideAudioPlayer;
        Button button = null;
        if (guideAudioPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
            guideAudioPlayer = null;
        }
        guideAudioPlayer.stopAndReset();
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.release();
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        cameraXSceneRecorder.unbind();
        showOverlay(OverlayState.RENDERING);
        SessionLifecycleManager sessionLifecycleManager = this.sessionManager;
        if (sessionLifecycleManager == null) {
            Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
            sessionLifecycleManager = null;
        }
        String strDisplayName = TemplateCatalogue.INSTANCE.displayName(sessionLifecycleManager.getTemplateId(), fr());
        TextView textView = this.rndTitle;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndTitle");
            textView = null;
        }
        StringBuilder sb = fr() ? new StringBuilder("Montage automatique : ") : new StringBuilder("Automatic editing: ");
        sb.append(strDisplayName);
        textView.setText(sb.toString());
        TextView textView2 = this.rndPercentText;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndPercentText");
            textView2 = null;
        }
        textView2.setText("0%");
        ProgressBar progressBar = this.rndProgressBar;
        if (progressBar == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndProgressBar");
            progressBar = null;
        }
        progressBar.setProgress(0);
        TextView textView3 = this.rndStageText;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndStageText");
            textView3 = null;
        }
        textView3.setText(fr() ? "Préparation de tes 4 scènes..." : "Preparing your 4 scenes...");
        LinearLayout linearLayout = this.rndErrorBox;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
        Button button2 = this.rndRetryBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndRetryBtn");
            button2 = null;
        }
        button2.setText(fr() ? "RÉESSAYER LE MONTAGE" : "RETRY RENDER");
        Button button3 = this.rndBackScenesBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndBackScenesBtn");
        } else {
            button = button3;
        }
        button.setText(fr() ? "RETOUR AUX SCÈNES" : "BACK TO SCENES");
        this.ioExec.execute(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.launchRealMontageRender$lambda$121(this.f$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:19:0x003f A[Catch: all -> 0x00ee, RealSessionViolationException -> 0x0104, TryCatch #2 {RealSessionViolationException -> 0x0104, all -> 0x00ee, blocks: (B:3:0x0007, B:6:0x000d, B:8:0x0015, B:9:0x0019, B:11:0x0023, B:13:0x002d, B:14:0x0031, B:23:0x005a, B:25:0x005f, B:26:0x0063, B:28:0x0071, B:29:0x007a, B:31:0x00ca, B:33:0x00ce, B:34:0x00d4, B:36:0x00da, B:38:0x00de, B:39:0x00e2, B:19:0x003f, B:21:0x004c, B:22:0x0050), top: B:54:0x0007 }] */
    /* JADX WARN: Type inference failed for: r3v0, types: [com.vitrinevideo.engine.api.EngineConfig, kotlin.jvm.internal.DefaultConstructorMarker] */
    /* JADX WARN: Type inference failed for: r3v1 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static final void launchRealMontageRender$lambda$121(final com.vitrinevideo.app.MainActivity r17) {
        /*
            Method dump skipped, instructions count: 282
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.MainActivity.launchRealMontageRender$lambda$121(com.vitrinevideo.app.MainActivity):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void launchRealMontageRender$lambda$121$lambda$118(RenderOutcome renderOutcome, MainActivity mainActivity) {
        RenderOutcome.Failure failure = (RenderOutcome.Failure) renderOutcome;
        Log.e("VitrineRender", "[" + failure.getError().getStage() + "/" + failure.getError().getCode() + "] " + failure.getError().getMessage());
        mainActivity.showRenderError(failure.getError().getMessage());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void launchRealMontageRender$lambda$121$lambda$119(RealSessionViolationException realSessionViolationException, MainActivity mainActivity) {
        Log.e("VitrineRender", "[" + realSessionViolationException.getCode() + "] " + realSessionViolationException.getMessage());
        String message = realSessionViolationException.getMessage();
        if (message == null) {
            message = "";
        }
        mainActivity.showRenderError(message);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void launchRealMontageRender$lambda$121$lambda$120(Throwable th, MainActivity mainActivity) {
        Log.e("VitrineRender", "unexpected render failure", th);
        String message = th.getMessage();
        if (message == null) {
            message = mainActivity.fr() ? "Le montage n'a pas pu aboutir. Réessaie." : "Rendering failed. Try again.";
        }
        mainActivity.showRenderError(message);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String merchantRenderStage(RenderProgress progress) {
        int percent = progress.getPercent();
        if (percent >= 96) {
            return fr() ? "Dernières finitions..." : "Finishing touches...";
        }
        if (percent >= 60) {
            StringBuilder sb = fr() ? new StringBuilder("Création de ta vidéo (") : new StringBuilder("Creating your video (");
            sb.append(percent);
            sb.append("%)");
            return sb.toString();
        }
        if (percent >= 15) {
            StringBuilder sb2 = fr() ? new StringBuilder("Assemblage de tes 4 scènes (") : new StringBuilder("Putting your 4 scenes together (");
            sb2.append(percent);
            sb2.append("%)");
            return sb2.toString();
        }
        StringBuilder sb3 = fr() ? new StringBuilder("Préparation de ta vidéo (") : new StringBuilder("Preparing your video (");
        sb3.append(percent);
        sb3.append("%)");
        return sb3.toString();
    }

    private final String defaultMusicCredit() {
        return fr() ? "Musique de ta publicité" : "Music in your ad";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showRenderError(String details) {
        TextView textView = this.rndStageText;
        LinearLayout linearLayout = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndStageText");
            textView = null;
        }
        textView.setText(fr() ? "Le montage n'a pas pu aboutir." : "Rendering failed.");
        TextView textView2 = this.rndErrorDetails;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorDetails");
            textView2 = null;
        }
        textView2.setText(details);
        LinearLayout linearLayout2 = this.rndErrorBox;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
        } else {
            linearLayout = linearLayout2;
        }
        linearLayout.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showFinalPlayer(RenderOutcome.Success success, File mp4File, String publishedLocation) {
        String str;
        VitrineMediaPlayer vitrineMediaPlayer;
        TextureView textureView;
        showOverlay(OverlayState.FINAL_PLAYER);
        TextView textView = this.finTitle;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finTitle");
            textView = null;
        }
        textView.setText(fr() ? "Ta publicité est prête !" : "Your ad is ready!");
        Button button = this.finReplaySoundBtn;
        if (button == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finReplaySoundBtn");
            button = null;
        }
        button.setText(fr() ? "🔊 Revoir depuis le début avec le son" : "🔊 Replay from start with sound");
        Button button2 = this.finShareBtn;
        if (button2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finShareBtn");
            button2 = null;
        }
        button2.setText(fr() ? "PARTAGER / ENREGISTRER LA VIDÉO" : "SHARE / SAVE VIDEO");
        Button button3 = this.finNewVideoBtn;
        if (button3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finNewVideoBtn");
            button3 = null;
        }
        button3.setText(fr() ? "CRÉER UNE NOUVELLE VIDÉO" : "CREATE A NEW VIDEO");
        String musicCredit = success.getResult().getMusicCredit();
        if (musicCredit == null) {
            musicCredit = defaultMusicCredit();
        }
        TextView textView2 = this.finStatsText;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finStatsText");
            textView2 = null;
        }
        if (fr()) {
            str = "Ta vidéo est prête et enregistrée sur ton téléphone.\nMusique : " + musicCredit + "\nEnregistrée dans : " + publishedLocation;
        } else {
            str = "Your video is ready and saved on your phone.\nMusic: " + musicCredit + "\nSaved to: " + publishedLocation;
        }
        textView2.setText(str);
        VitrineMediaPlayer vitrineMediaPlayer2 = this.mediaPlayer;
        if (vitrineMediaPlayer2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        } else {
            vitrineMediaPlayer = vitrineMediaPlayer2;
        }
        TextureView textureView2 = this.finTextureView;
        if (textureView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("finTextureView");
            textureView = null;
        } else {
            textureView = textureView2;
        }
        vitrineMediaPlayer.playFile(mp4File, textureView, true, true, new VitrineMediaPlayer.Listener() { // from class: com.vitrinevideo.app.MainActivity.showFinalPlayer.1
            @Override // com.vitrinevideo.app.player.VitrineMediaPlayer.Listener
            public void onProgress(long positionMs, long durationMs, boolean isPlaying) {
                int i = (int) (positionMs / 1000);
                int iCoerceAtLeast = RangesKt.coerceAtLeast((int) (durationMs / 1000), 30);
                TextView textView3 = MainActivity.this.finTimeText;
                Button button4 = null;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("finTimeText");
                    textView3 = null;
                }
                textView3.setText("00:" + StringsKt.padStart(String.valueOf(i), 2, '0') + " / 00:" + StringsKt.padStart(String.valueOf(iCoerceAtLeast), 2, '0'));
                if (durationMs > 0) {
                    SeekBar seekBar = MainActivity.this.finSeekBar;
                    if (seekBar == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("finSeekBar");
                        seekBar = null;
                    }
                    seekBar.setProgress(RangesKt.coerceIn((int) ((positionMs * 1000) / durationMs), 0, 1000));
                }
                Button button5 = MainActivity.this.finPlayPauseBtn;
                if (button5 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("finPlayPauseBtn");
                } else {
                    button4 = button5;
                }
                button4.setText(isPlaying ? "⏸" : "▶");
            }

            @Override // com.vitrinevideo.app.player.VitrineMediaPlayer.Listener
            public void onPlaybackError(String message) {
                Intrinsics.checkNotNullParameter(message, "message");
                Log.w("VitrineFinalPlayer", "playback error: " + message);
                TextView textView3 = MainActivity.this.finStatsText;
                if (textView3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("finStatsText");
                    textView3 = null;
                }
                textView3.append(MainActivity.this.fr() ? "\nImpossible de relire la vidéo ici. Tu peux quand même la partager." : "\nPlayback isn't available here. You can still share the video.");
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void shareFinalMp4() {
        File file = this.lastRenderedMp4;
        if (file != null && file.exists()) {
            Uri uriForFile = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType(MimeTypes.VIDEO_MP4);
            intent.putExtra("android.intent.extra.STREAM", uriForFile);
            intent.addFlags(1);
            startActivity(Intent.createChooser(intent, fr() ? "Partager ta publicité" : "Share your ad"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0047  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final void startFreshSession() {
        /*
            r3 = this;
            com.vitrinevideo.app.audio.GuideAudioPlayer r0 = r3.guideAudioPlayer
            r1 = 0
            if (r0 != 0) goto Lb
            java.lang.String r0 = "guideAudioPlayer"
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r0)
            r0 = r1
        Lb:
            r0.stopAndReset()
            com.vitrinevideo.app.player.VitrineMediaPlayer r0 = r3.mediaPlayer
            if (r0 != 0) goto L18
            java.lang.String r0 = "mediaPlayer"
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r0)
            r0 = r1
        L18:
            r0.release()
            com.vitrinevideo.app.flow.SessionLifecycleManager r0 = r3.sessionManager
            java.lang.String r2 = "sessionManager"
            if (r0 != 0) goto L25
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r2)
            r0 = r1
        L25:
            java.util.Map r0 = r0.getResponses()
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L47
            com.vitrinevideo.app.flow.SessionLifecycleManager r0 = r3.sessionManager
            if (r0 != 0) goto L37
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r2)
            r0 = r1
        L37:
            com.vitrinevideo.app.flow.CaptureProgressionStateMachine r0 = r0.getProgression()
            java.util.List r0 = r0.allValidatedTakes()
            java.util.Collection r0 = (java.util.Collection) r0
            boolean r0 = r0.isEmpty()
            if (r0 != 0) goto L53
        L47:
            com.vitrinevideo.app.flow.SessionLifecycleManager r0 = r3.sessionManager
            if (r0 != 0) goto L4f
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r2)
            r0 = r1
        L4f:
            r2 = 1
            com.vitrinevideo.app.flow.SessionLifecycleManager.startNewBlankSession$default(r0, r1, r2, r1)
        L53:
            com.vitrinevideo.app.MainActivity$OverlayState r0 = com.vitrinevideo.app.MainActivity.OverlayState.NONE
            r3.showOverlay(r0)
            android.webkit.WebView r0 = r3.webView
            if (r0 != 0) goto L62
            java.lang.String r0 = "webView"
            kotlin.jvm.internal.Intrinsics.throwUninitializedPropertyAccessException(r0)
            r0 = r1
        L62:
            java.lang.String r2 = "window.VitrineNativeCallback && window.VitrineNativeCallback.resetSessionToBlank('s-intro');"
            r0.evaluateJavascript(r2, r1)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.app.MainActivity.startFreshSession():void");
    }

    /* compiled from: MainActivity.kt */
    @Metadata(d1 = {"\u0000\u0011\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016¨\u0006\u0004"}, d2 = {"com/vitrinevideo/app/MainActivity$setupBackNavigation$1", "Landroidx/activity/OnBackPressedCallback;", "handleOnBackPressed", "", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    /* renamed from: com.vitrinevideo.app.MainActivity$setupBackNavigation$1, reason: invalid class name and case insensitive filesystem */
    public static final class C00441 extends OnBackPressedCallback {

        /* compiled from: MainActivity.kt */
        @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
        /* renamed from: com.vitrinevideo.app.MainActivity$setupBackNavigation$1$WhenMappings */
        public /* synthetic */ class WhenMappings {
            public static final /* synthetic */ int[] $EnumSwitchMapping$0;

            static {
                int[] iArr = new int[OverlayState.values().length];
                try {
                    iArr[OverlayState.CAMERA.ordinal()] = 1;
                } catch (NoSuchFieldError unused) {
                }
                try {
                    iArr[OverlayState.REVIEW.ordinal()] = 2;
                } catch (NoSuchFieldError unused2) {
                }
                try {
                    iArr[OverlayState.RENDERING.ordinal()] = 3;
                } catch (NoSuchFieldError unused3) {
                }
                try {
                    iArr[OverlayState.FINAL_PLAYER.ordinal()] = 4;
                } catch (NoSuchFieldError unused4) {
                }
                try {
                    iArr[OverlayState.NONE.ordinal()] = 5;
                } catch (NoSuchFieldError unused5) {
                }
                $EnumSwitchMapping$0 = iArr;
            }
        }

        C00441() {
            super(true);
        }

        @Override // androidx.activity.OnBackPressedCallback
        public void handleOnBackPressed() {
            int i = WhenMappings.$EnumSwitchMapping$0[MainActivity.this.overlayState.ordinal()];
            if (i == 1) {
                MainActivity.this.handleCameraBackClick();
                return;
            }
            if (i == 2) {
                MainActivity.this.handleReviewBack();
                return;
            }
            LinearLayout linearLayout = null;
            WebView webView = null;
            if (i == 3) {
                LinearLayout linearLayout2 = MainActivity.this.rndErrorBox;
                if (linearLayout2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("rndErrorBox");
                } else {
                    linearLayout = linearLayout2;
                }
                if (linearLayout.getVisibility() == 0) {
                    MainActivity.this.returnToSceneGuide(3);
                    return;
                }
                return;
            }
            if (i == 4) {
                MainActivity.this.startFreshSession();
                return;
            }
            if (i == 5) {
                WebView webView2 = MainActivity.this.webView;
                if (webView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("webView");
                } else {
                    webView = webView2;
                }
                final MainActivity mainActivity = MainActivity.this;
                webView.evaluateJavascript("window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'EXIT_APP';", new ValueCallback() { // from class: com.vitrinevideo.app.MainActivity$setupBackNavigation$1$$ExternalSyntheticLambda0
                    @Override // android.webkit.ValueCallback
                    public final void onReceiveValue(Object obj) {
                        MainActivity.C00441.handleOnBackPressed$lambda$0(mainActivity, (String) obj);
                    }
                });
                return;
            }
            throw new NoWhenBranchMatchedException();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void handleOnBackPressed$lambda$0(MainActivity mainActivity, String str) {
            if (str == null || !StringsKt.contains$default((CharSequence) str, (CharSequence) "EXIT_APP", false, 2, (Object) null)) {
                return;
            }
            mainActivity.finish();
        }
    }

    private final void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new C00441());
    }

    private final void pushGuideAudioStateToWeb(GuideAudioState state) {
        final String str = "window.VitrineNativeCallback && window.VitrineNativeCallback.onGuideAudioState(" + JSONObject.quote(state.toJson()) + ");";
        if (Intrinsics.areEqual(Looper.myLooper(), Looper.getMainLooper())) {
            WebView webView = this.webView;
            if (webView != null) {
                if (webView == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("webView");
                    webView = null;
                }
                webView.evaluateJavascript(str, null);
                return;
            }
            return;
        }
        this.mainHandler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$$ExternalSyntheticLambda22
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.pushGuideAudioStateToWeb$lambda$123(this.f$0, str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pushGuideAudioStateToWeb$lambda$123(MainActivity mainActivity, String str) {
        WebView webView = mainActivity.webView;
        if (webView != null) {
            if (webView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("webView");
                webView = null;
            }
            webView.evaluateJavascript(str, null);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        WebView webView = this.webView;
        LinearLayout linearLayout = null;
        if (webView != null) {
            if (webView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("webView");
                webView = null;
            }
            webView.onResume();
        }
        GuideAudioPlayer guideAudioPlayer = this.guideAudioPlayer;
        if (guideAudioPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
            guideAudioPlayer = null;
        }
        guideAudioPlayer.onHostResume();
        if (this.overlayState == OverlayState.CAMERA) {
            CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
            if (cameraXSceneRecorder == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
                cameraXSceneRecorder = null;
            }
            if (!cameraXSceneRecorder.hasPermissions() || this.isRecordingNow) {
                return;
            }
            LinearLayout linearLayout2 = this.camPermissionPanel;
            if (linearLayout2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("camPermissionPanel");
            } else {
                linearLayout = linearLayout2;
            }
            linearLayout.setVisibility(8);
            bindCameraPreview();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        WebView webView = null;
        if (this.isRecordingNow) {
            CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
            if (cameraXSceneRecorder == null) {
                Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
                cameraXSceneRecorder = null;
            }
            cameraXSceneRecorder.cancelActiveRecording();
        }
        GuideAudioPlayer guideAudioPlayer = this.guideAudioPlayer;
        if (guideAudioPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
            guideAudioPlayer = null;
        }
        guideAudioPlayer.onHostPause();
        VitrineMediaPlayer vitrineMediaPlayer = this.mediaPlayer;
        if (vitrineMediaPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
            vitrineMediaPlayer = null;
        }
        vitrineMediaPlayer.pause();
        WebView webView2 = this.webView;
        if (webView2 != null) {
            if (webView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("webView");
            } else {
                webView = webView2;
            }
            webView.onPause();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        RecordingCountdown recordingCountdown = this.recordingCountdown;
        VitrineMediaPlayer vitrineMediaPlayer = null;
        if (recordingCountdown != null) {
            if (recordingCountdown == null) {
                Intrinsics.throwUninitializedPropertyAccessException("recordingCountdown");
                recordingCountdown = null;
            }
            recordingCountdown.cancel();
        }
        super.onDestroy();
        CameraXSceneRecorder cameraXSceneRecorder = this.cameraRecorder;
        if (cameraXSceneRecorder == null) {
            Intrinsics.throwUninitializedPropertyAccessException("cameraRecorder");
            cameraXSceneRecorder = null;
        }
        cameraXSceneRecorder.unbind();
        GuideAudioPlayer guideAudioPlayer = this.guideAudioPlayer;
        if (guideAudioPlayer == null) {
            Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
            guideAudioPlayer = null;
        }
        guideAudioPlayer.release();
        VitrineMediaPlayer vitrineMediaPlayer2 = this.mediaPlayer;
        if (vitrineMediaPlayer2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaPlayer");
        } else {
            vitrineMediaPlayer = vitrineMediaPlayer2;
        }
        vitrineMediaPlayer.release();
        VitrineRenderEngine vitrineRenderEngine = this.renderEngine;
        if (vitrineRenderEngine != null) {
            vitrineRenderEngine.cancel();
        }
        this.ioExec.shutdownNow();
    }

    /* compiled from: MainActivity.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0010\t\n\u0002\b\f\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\b\u0086\u0004\u0018\u00002\u00020\u0001B\u0007¢\u0006\u0004\b\u0002\u0010\u0003J\b\u0010\u0004\u001a\u00020\u0005H\u0007J\u0010\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\bH\u0007J\u0010\u0010\t\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\bH\u0007J\b\u0010\u000b\u001a\u00020\u0005H\u0007J\b\u0010\f\u001a\u00020\u0005H\u0007J\u0010\u0010\r\u001a\u00020\u00052\u0006\u0010\u000e\u001a\u00020\u000fH\u0007J\u0010\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u000fH\u0007J\b\u0010\u0012\u001a\u00020\u0005H\u0007J\b\u0010\u0013\u001a\u00020\bH\u0007J\u0010\u0010\u0014\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\bH\u0007J\u0010\u0010\u0016\u001a\u00020\u00052\u0006\u0010\u0017\u001a\u00020\bH\u0007J\u0010\u0010\u0018\u001a\u00020\u00052\u0006\u0010\u0019\u001a\u00020\bH\u0007J\b\u0010\u001a\u001a\u00020\bH\u0007J\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001eH\u0007J\b\u0010\u001f\u001a\u00020\u001cH\u0007J\u0010\u0010 \u001a\u00020\u00052\u0006\u0010\u001d\u001a\u00020\u001eH\u0007J\u0010\u0010!\u001a\u00020\u00052\u0006\u0010\u001d\u001a\u00020\u001eH\u0007J\b\u0010\"\u001a\u00020\u0005H\u0007¨\u0006#"}, d2 = {"Lcom/vitrinevideo/app/MainActivity$VitrineJsBridge;", "", "<init>", "(Lcom/vitrinevideo/app/MainActivity;)V", "onWebReady", "", "onScreenChanged", "screenId", "", "guideAudioPrepare", "assetPath", "guideAudioPlay", "guideAudioPause", "guideAudioSeekTo", "positionMs", "", "guideAudioSeekBy", "deltaMs", "guideAudioStop", "guideAudioGetStateJson", "setLanguage", "lang", "onTemplateSelected", "templateId", "saveResponses", "jsonStr", "getSavedResponsesJson", "hasValidatedScene", "", "sceneIndex", "", "isAllScenesValidated", "openSceneCamera", "openSceneReview", "launchMontage", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public final class VitrineJsBridge {
        public VitrineJsBridge() {
        }

        @JavascriptInterface
        public final void onWebReady() {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.onWebReady$lambda$0(mainActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onWebReady$lambda$0(MainActivity mainActivity) {
            mainActivity.pushSystemInsetsToWeb();
            mainActivity.pushSavedResponsesToWeb();
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.onHostResume();
        }

        @JavascriptInterface
        public final void onScreenChanged(final String screenId) {
            Intrinsics.checkNotNullParameter(screenId, "screenId");
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.onScreenChanged$lambda$1(mainActivity, screenId);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onScreenChanged$lambda$1(MainActivity mainActivity, String str) {
            mainActivity.currentWebScreenId = str;
            if (!Intrinsics.areEqual(str, "s-capture")) {
                GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
                if (guideAudioPlayer == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                    guideAudioPlayer = null;
                }
                guideAudioPlayer.stopAndReset();
            }
            mainActivity.updateSystemBarsAppearance();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioPrepare$lambda$2(MainActivity mainActivity, String str) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.prepare(str);
        }

        @JavascriptInterface
        public final void guideAudioPrepare(final String assetPath) {
            Intrinsics.checkNotNullParameter(assetPath, "assetPath");
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioPrepare$lambda$2(mainActivity, assetPath);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioPlay$lambda$3(MainActivity mainActivity) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.play();
        }

        @JavascriptInterface
        public final void guideAudioPlay() {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioPlay$lambda$3(mainActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioPause$lambda$4(MainActivity mainActivity) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.pause();
        }

        @JavascriptInterface
        public final void guideAudioPause() {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioPause$lambda$4(mainActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioSeekTo$lambda$5(MainActivity mainActivity, long j) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.seekTo(j);
        }

        @JavascriptInterface
        public final void guideAudioSeekTo(final long positionMs) {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioSeekTo$lambda$5(mainActivity, positionMs);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioSeekBy$lambda$6(MainActivity mainActivity, long j) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.seekBy(j);
        }

        @JavascriptInterface
        public final void guideAudioSeekBy(final long deltaMs) {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioSeekBy$lambda$6(mainActivity, deltaMs);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void guideAudioStop$lambda$7(MainActivity mainActivity) {
            GuideAudioPlayer guideAudioPlayer = mainActivity.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            guideAudioPlayer.stopAndReset();
        }

        @JavascriptInterface
        public final void guideAudioStop() {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.guideAudioStop$lambda$7(mainActivity);
                }
            });
        }

        @JavascriptInterface
        public final String guideAudioGetStateJson() {
            GuideAudioPlayer guideAudioPlayer = MainActivity.this.guideAudioPlayer;
            if (guideAudioPlayer == null) {
                Intrinsics.throwUninitializedPropertyAccessException("guideAudioPlayer");
                guideAudioPlayer = null;
            }
            return guideAudioPlayer.currentState().toJson();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void setLanguage$lambda$8(MainActivity mainActivity, String str) {
            mainActivity.currentLang = Intrinsics.areEqual(str, "en") ? "en" : "fr";
        }

        @JavascriptInterface
        public final void setLanguage(final String lang) {
            Intrinsics.checkNotNullParameter(lang, "lang");
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.setLanguage$lambda$8(mainActivity, lang);
                }
            });
        }

        @JavascriptInterface
        public final void onTemplateSelected(final String templateId) {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.onTemplateSelected$lambda$9(templateId, mainActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onTemplateSelected$lambda$9(String str, MainActivity mainActivity) {
            if (TemplateCatalogue.INSTANCE.isSupported(str)) {
                SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
                if (sessionLifecycleManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionLifecycleManager = null;
                }
                sessionLifecycleManager.selectTemplate(str);
                mainActivity.loadedPackage = null;
                mainActivity.preloadTemplatePackage(str);
            }
        }

        @JavascriptInterface
        public final void saveResponses(String jsonStr) {
            Object objM792constructorimpl;
            Intrinsics.checkNotNullParameter(jsonStr, "jsonStr");
            MainActivity mainActivity = MainActivity.this;
            try {
                Result.Companion companion = Result.INSTANCE;
                VitrineJsBridge vitrineJsBridge = this;
                MockupResponseMapper mockupResponseMapper = MockupResponseMapper.INSTANCE;
                SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
                if (sessionLifecycleManager == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                    sessionLifecycleManager = null;
                }
                objM792constructorimpl = Result.m792constructorimpl(mockupResponseMapper.parseFromWebJson(jsonStr, sessionLifecycleManager.getTemplateId()));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            final Map map = (Map) (Result.m798isFailureimpl(objM792constructorimpl) ? null : objM792constructorimpl);
            if (map == null) {
                return;
            }
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity2 = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.saveResponses$lambda$11(mainActivity2, map);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void saveResponses$lambda$11(MainActivity mainActivity, Map map) {
            SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            sessionLifecycleManager.updateResponses(map);
        }

        @JavascriptInterface
        public final String getSavedResponsesJson() {
            String string;
            SessionLifecycleManager sessionLifecycleManager = MainActivity.this.sessionManager;
            SessionLifecycleManager sessionLifecycleManager2 = null;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            MainActivity mainActivity = MainActivity.this;
            synchronized (sessionLifecycleManager) {
                SessionLifecycleManager sessionLifecycleManager3 = mainActivity.sessionManager;
                if (sessionLifecycleManager3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                } else {
                    sessionLifecycleManager2 = sessionLifecycleManager3;
                }
                Map<String, String> responses = sessionLifecycleManager2.getResponses();
                Intrinsics.checkNotNull(responses, "null cannot be cast to non-null type kotlin.collections.Map<*, *>");
                string = new JSONObject(responses).toString();
                Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
            }
            return string;
        }

        @JavascriptInterface
        public final boolean hasValidatedScene(int sceneIndex) {
            boolean zHasValidatedScene;
            SessionLifecycleManager sessionLifecycleManager = MainActivity.this.sessionManager;
            SessionLifecycleManager sessionLifecycleManager2 = null;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            MainActivity mainActivity = MainActivity.this;
            synchronized (sessionLifecycleManager) {
                SessionLifecycleManager sessionLifecycleManager3 = mainActivity.sessionManager;
                if (sessionLifecycleManager3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                } else {
                    sessionLifecycleManager2 = sessionLifecycleManager3;
                }
                zHasValidatedScene = sessionLifecycleManager2.getProgression().hasValidatedScene(sceneIndex);
            }
            return zHasValidatedScene;
        }

        @JavascriptInterface
        public final boolean isAllScenesValidated() {
            boolean zIsAllScenesValidated;
            SessionLifecycleManager sessionLifecycleManager = MainActivity.this.sessionManager;
            SessionLifecycleManager sessionLifecycleManager2 = null;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            MainActivity mainActivity = MainActivity.this;
            synchronized (sessionLifecycleManager) {
                SessionLifecycleManager sessionLifecycleManager3 = mainActivity.sessionManager;
                if (sessionLifecycleManager3 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                } else {
                    sessionLifecycleManager2 = sessionLifecycleManager3;
                }
                zIsAllScenesValidated = sessionLifecycleManager2.getProgression().isAllScenesValidated();
            }
            return zIsAllScenesValidated;
        }

        @JavascriptInterface
        public final void openSceneCamera(final int sceneIndex) {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.access$openSceneCamera(mainActivity, sceneIndex);
                }
            });
        }

        @JavascriptInterface
        public final void openSceneReview(final int sceneIndex) {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.access$openSceneReview(mainActivity, sceneIndex);
                }
            });
        }

        @JavascriptInterface
        public final void launchMontage() {
            Handler handler = MainActivity.this.mainHandler;
            final MainActivity mainActivity = MainActivity.this;
            handler.post(new Runnable() { // from class: com.vitrinevideo.app.MainActivity$VitrineJsBridge$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.VitrineJsBridge.launchMontage$lambda$17(mainActivity);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void launchMontage$lambda$17(MainActivity mainActivity) {
            SessionLifecycleManager sessionLifecycleManager = mainActivity.sessionManager;
            if (sessionLifecycleManager == null) {
                Intrinsics.throwUninitializedPropertyAccessException("sessionManager");
                sessionLifecycleManager = null;
            }
            if (sessionLifecycleManager.getProgression().isAllScenesValidated()) {
                mainActivity.launchRealMontageRender();
            }
        }
    }
}
