package com.vitrinevideo.engine.video;

import android.graphics.Color;
import android.opengl.GLES20;
import androidx.camera.video.AudioStats;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.GlObjectsProvider;
import androidx.media3.common.GlTextureInfo;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.common.util.GlProgram;
import androidx.media3.common.util.GlUtil;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BaseGlShaderProgram;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.EffectCurveEvaluator;
import com.vitrinevideo.engine.interpreter.EffectKind;
import com.vitrinevideo.engine.interpreter.EffectStage;
import com.vitrinevideo.engine.interpreter.GridLayoutSpec;
import com.vitrinevideo.engine.interpreter.MotionSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import com.vitrinevideo.engine.interpreter.TransitionType;
import com.vitrinevideo.engine.interpreter.ViewportSpec;
import com.vitrinevideo.engine.interpreter.VisualEffectSpec;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: VitrineSceneGlEffect.kt */
@Metadata(d1 = {"\u0000\u0090\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0003\u0018\u0000 E2\u00020\u0001:\u0001EB\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\u0010\u0010\u0019\u001a\u00020\u00052\u0006\u0010\u001a\u001a\u00020\u000eH\u0002J \u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020\u00152\u0006\u0010\u001f\u001a\u00020 H\u0016J\u0018\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u000e2\u0006\u0010$\u001a\u00020\u000eH\u0016J\b\u0010%\u001a\u00020\u001cH\u0002J\b\u0010&\u001a\u00020\u001cH\u0002J\u0014\u0010'\u001a\u000e\u0012\u0004\u0012\u00020)\u0012\u0004\u0012\u00020)0(H\u0002J\u0018\u0010*\u001a\u00020\u001c2\u0006\u0010+\u001a\u00020\u000e2\u0006\u0010\u001f\u001a\u00020 H\u0016J8\u0010,\u001a\u00020\u001c2\u0006\u0010+\u001a\u00020\u000e2\u0006\u0010-\u001a\u00020.2\u000e\u0010/\u001a\n\u0012\u0004\u0012\u00020\u000e\u0018\u0001002\u0006\u00101\u001a\u00020)2\u0006\u00102\u001a\u00020)H\u0002J\u0018\u00103\u001a\u00020)2\u0006\u00104\u001a\u00020\u00182\u0006\u00105\u001a\u00020\u000eH\u0002J\u0012\u00106\u001a\u00020\u000e2\b\u00107\u001a\u0004\u0018\u000108H\u0002J \u00109\u001a\u00020:2\u0006\u0010;\u001a\u00020<2\u0006\u0010=\u001a\u00020\u000e2\u0006\u0010>\u001a\u00020\u0018H\u0002J*\u0010?\u001a\u00020\u001c2\u0006\u0010@\u001a\u00020\u000b2\b\u00107\u001a\u0004\u0018\u0001082\u0006\u0010\u001a\u001a\u00020\u000e2\u0006\u0010A\u001a\u00020\u000eH\u0002J\"\u0010B\u001a\u00020C2\u0006\u0010-\u001a\u00020.2\u0006\u0010\u001a\u001a\u00020\u000e2\b\u00107\u001a\u0004\u0018\u000108H\u0002J\b\u0010D\u001a\u00020\u001cH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006F"}, d2 = {"Lcom/vitrinevideo/engine/video/VitrineSceneShaderProgram;", "Landroidx/media3/effect/BaseGlShaderProgram;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "useHdr", "", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;Z)V", "timeline", "Lcom/vitrinevideo/engine/timeline/TimelineEngine;", "mainProgram", "Landroidx/media3/common/util/GlProgram;", "copyProgram", "outWidth", "", "outHeight", "inWidth", "inHeight", "activeGlObjectsProvider", "Landroidx/media3/common/GlObjectsProvider;", "holdTextureInfo", "Landroidx/media3/common/GlTextureInfo;", "hasHoldFrame", "lastSceneId", "", "isPreTransitionCaptureFrame", "frame", "queueInputFrame", "", "glObjectsProvider", "inputTexture", "presentationTimeUs", "", "configure", "Landroidx/media3/common/util/Size;", "inputWidth", "inputHeight", "ensurePrograms", "ensureHoldTexture", "computeAspectScale", "Lkotlin/Pair;", "", "drawFrame", "inputTexId", "captureHoldFrame", "shot", "Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "gridOrder", "", "aspectScaleX", "aspectScaleY", "rgbComponent", "hex", "index", "sourceFamilyMode", "transition", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "sourceCurveValue", "", "curve", "Lorg/json/JSONArray;", "localFrame", "easing", "setSourceFamilyUniforms", "program", "mode", "evaluateShotTransform", "Lcom/vitrinevideo/engine/video/ShotTransform;", "release", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
final class VitrineSceneShaderProgram extends BaseGlShaderProgram {
    private static final String COPY_FRAGMENT_SHADER = "\n            precision mediump float;\n            uniform sampler2D uTexSampler;\n            uniform vec2 uAspectScale;\n            uniform float uMainAngleDeg;\n            uniform int uIsGrid;\n            uniform int uGridRows;\n            uniform int uGridColumns;\n            uniform float uHalfDivX;\n            uniform float uHalfDivY;\n            uniform vec4 uGridCell0;\n            uniform vec4 uGridCell1;\n            uniform vec4 uGridCell2;\n            uniform vec4 uGridCell3;\n            uniform vec4 uMainCrop;\n            uniform float uMainPanY;\n            uniform vec2 uCellSpan;\n\n            vec4 sampleCropped(vec2 localUv, float cx, float cy, float zoom, float panX, float panY, vec2 targetAspectScale) {\n                float angle = uMainAngleDeg * 0.01745329252;\n                vec2 centered = localUv - vec2(0.5);\n                localUv = vec2(centered.x * cos(angle) - centered.y * sin(angle), centered.x * sin(angle) + centered.y * cos(angle)) + vec2(0.5);\n                vec2 span = targetAspectScale / max(zoom, 0.01);\n                vec2 halfSpan = 0.5 * span;\n                vec2 center = clamp(vec2(cx + panX, cy + panY), halfSpan, max(halfSpan, vec2(1.0) - halfSpan));\n                vec2 uv = center + (localUv - vec2(0.5)) * span;\n                uv = clamp(uv, vec2(0.0), vec2(1.0));\n                return texture2D(uTexSampler, vec2(uv.x, 1.0 - uv.y));\n            }\n\n            vec4 sampleScenePixel(vec2 topDownUv) {\n                if (uIsGrid == 0) {\n                    return sampleCropped(topDownUv, uMainCrop.x, uMainCrop.y, uMainCrop.z, uMainCrop.w, uMainPanY, uAspectScale);\n                }\n                if ((uGridColumns > 1 && abs(topDownUv.x - 0.5) < uHalfDivX) ||\n                    (uGridRows > 1 && abs(topDownUv.y - 0.5) < uHalfDivY)) {\n                    return vec4(0.067, 0.067, 0.067, 1.0); // #111111\n                }\n                int col = uGridColumns > 1 && topDownUv.x >= 0.5 ? 1 : 0;\n                int row = uGridRows > 1 && topDownUv.y >= 0.5 ? 1 : 0;\n                int cell = row * uGridColumns + col;\n                vec2 cellOrigin = vec2(float(col) / float(uGridColumns), float(row) / float(uGridRows));\n                vec2 cellUv = (topDownUv - cellOrigin) * vec2(float(uGridColumns), float(uGridRows));\n                vec4 cfg = uGridCell0;\n                if (cell == 1) { cfg = uGridCell1; }\n                else if (cell == 2) { cfg = uGridCell2; }\n                else if (cell == 3) { cfg = uGridCell3; }\n                return sampleCropped(cellUv, cfg.x, cfg.y, cfg.z, 0.0, 0.0, uAspectScale * uCellSpan);\n            }\n        \n            varying vec2 vTexSamplingCoord;\n            void main() {\n                vec2 topDownUv = vec2(vTexSamplingCoord.x, 1.0 - vTexSamplingCoord.y);\n                gl_FragColor = sampleScenePixel(topDownUv);\n            }\n        ";
    private static final String FRAGMENT_SHADER = "\n            precision mediump float;\n            uniform sampler2D uTexSampler;\n            uniform vec2 uAspectScale;\n            uniform float uMainAngleDeg;\n            uniform int uIsGrid;\n            uniform int uGridRows;\n            uniform int uGridColumns;\n            uniform float uHalfDivX;\n            uniform float uHalfDivY;\n            uniform vec4 uGridCell0;\n            uniform vec4 uGridCell1;\n            uniform vec4 uGridCell2;\n            uniform vec4 uGridCell3;\n            uniform vec4 uMainCrop;\n            uniform float uMainPanY;\n            uniform vec2 uCellSpan;\n\n            vec4 sampleCropped(vec2 localUv, float cx, float cy, float zoom, float panX, float panY, vec2 targetAspectScale) {\n                float angle = uMainAngleDeg * 0.01745329252;\n                vec2 centered = localUv - vec2(0.5);\n                localUv = vec2(centered.x * cos(angle) - centered.y * sin(angle), centered.x * sin(angle) + centered.y * cos(angle)) + vec2(0.5);\n                vec2 span = targetAspectScale / max(zoom, 0.01);\n                vec2 halfSpan = 0.5 * span;\n                vec2 center = clamp(vec2(cx + panX, cy + panY), halfSpan, max(halfSpan, vec2(1.0) - halfSpan));\n                vec2 uv = center + (localUv - vec2(0.5)) * span;\n                uv = clamp(uv, vec2(0.0), vec2(1.0));\n                return texture2D(uTexSampler, vec2(uv.x, 1.0 - uv.y));\n            }\n\n            vec4 sampleScenePixel(vec2 topDownUv) {\n                if (uIsGrid == 0) {\n                    return sampleCropped(topDownUv, uMainCrop.x, uMainCrop.y, uMainCrop.z, uMainCrop.w, uMainPanY, uAspectScale);\n                }\n                if ((uGridColumns > 1 && abs(topDownUv.x - 0.5) < uHalfDivX) ||\n                    (uGridRows > 1 && abs(topDownUv.y - 0.5) < uHalfDivY)) {\n                    return vec4(0.067, 0.067, 0.067, 1.0); // #111111\n                }\n                int col = uGridColumns > 1 && topDownUv.x >= 0.5 ? 1 : 0;\n                int row = uGridRows > 1 && topDownUv.y >= 0.5 ? 1 : 0;\n                int cell = row * uGridColumns + col;\n                vec2 cellOrigin = vec2(float(col) / float(uGridColumns), float(row) / float(uGridRows));\n                vec2 cellUv = (topDownUv - cellOrigin) * vec2(float(uGridColumns), float(uGridRows));\n                vec4 cfg = uGridCell0;\n                if (cell == 1) { cfg = uGridCell1; }\n                else if (cell == 2) { cfg = uGridCell2; }\n                else if (cell == 3) { cfg = uGridCell3; }\n                return sampleCropped(cellUv, cfg.x, cfg.y, cfg.z, 0.0, 0.0, uAspectScale * uCellSpan);\n            }\n        \n            uniform sampler2D uHoldSampler;\n            uniform float uHoldZoom;\n            uniform vec4 uVeilColor;\n            uniform vec4 uGlowColor;\n            uniform vec4 uGlowGeometry;\n            uniform vec4 uBlurOverlay;\n            uniform vec4 uScrim;\n            uniform vec4 uTextScrim;\n            uniform int uTransMode;\n            uniform vec4 uTransGeometry;\n            uniform vec4 uTransColor0;\n            uniform vec4 uTransColor1;\n            uniform vec4 uTransColor2;\n            uniform int uHasHoldFrame;\n            uniform int uSourceMode;\n            uniform vec4 uSourceFlash;\n            uniform vec4 uSourceFlashColor;\n            uniform vec4 uSourceFlashGeometry;\n            uniform vec4 uSourceFlashColor0;\n            uniform vec4 uSourceFlashColor1;\n            uniform vec4 uSourceFlashColor2;\n            uniform vec4 uSourceSoft;\n            uniform vec4 uSourceSoftBlur;\n            uniform vec4 uSourceWarm;\n            uniform vec4 uSourceWarmGeometry;\n            uniform vec4 uSourceWarmColor;\n            uniform vec4 uSourceWarmBloomColor;\n            uniform vec4 uSourceRadial;\n            uniform vec4 uSourceRadialGeometry;\n            uniform vec4 uSourceWhip;\n            uniform vec4 uSourceWhipGeometry;\n            uniform vec4 uSourceRotate;\n            uniform vec4 uSourceRotateGeometry;\n            uniform vec4 uSourceSpin;\n            uniform vec4 uSourceSpinGeometry;\n            uniform vec4 uSourceMosaic;\n            uniform vec4 uSourceMosaicWidths;\n            uniform vec4 uSourceMosaicRotations;\n            uniform vec4 uSourceMosaicLast;\n            uniform vec4 uSourceCut;\n            uniform vec4 uSourceArrow;\n            uniform vec4 uSourceArrowGeometry;\n            uniform vec4 uSourceArrowColor;\n            uniform vec4 uSourceArrowGrid;\n            uniform vec4 uSourceWipe;\n            uniform vec4 uSourceWipeGeometry;\n            uniform vec4 uSourceWipeColor;\n            uniform vec4 uSourceWipeClosure0;\n            uniform vec4 uSourceWipeClosure1;\n            uniform vec4 uSourceWipeReveal0;\n            uniform vec4 uSourceWipeReveal1;\n            uniform vec4 uSourceSelective;\n            uniform vec4 uSourceSelectiveGeometry;\n            uniform vec4 uSourceSelectiveColor;\n            uniform vec4 uSourcePanel;\n            uniform vec4 uSourcePanelPhase;\n            uniform vec4 uSourcePanelRows;\n            uniform vec4 uSourcePanelColumns;\n            uniform vec2 uWhipSlide;\n            uniform float uTransParam;\n            uniform vec2 uTransDiag;\n            uniform vec4 uTransRect0;\n            uniform vec4 uTransRect1;\n            uniform vec4 uTransRect2;\n            uniform vec4 uTransRect3;\n            uniform int uApplyTint;\n            uniform vec4 uTintColor;\n            uniform int uApplyBorder;\n            uniform vec2 uBorderNorm;\n            varying vec2 vTexSamplingCoord;\n\n            bool pointInRect(vec2 p, vec4 r) {\n                return p.x >= r.x && p.x <= (r.x + r.z) && p.y >= r.y && p.y <= (r.y + r.w);\n            }\n\n            vec4 sampleWhipSource(vec2 topDownUv, bool incomingLayer) {\n                vec2 p = clamp(topDownUv, vec2(0.0), vec2(1.0));\n                if (incomingLayer) return sampleScenePixel(p);\n                return texture2D(uHoldSampler, vec2(p.x, 1.0 - p.y));\n            }\n\n            vec4 finalizeColorGrading(vec4 baseColor, vec2 topDownUv) {\n                vec4 outCol = baseColor;\n                if (uApplyTint == 1) {\n                    outCol.rgb = mix(outCol.rgb, uTintColor.rgb, clamp(uTintColor.a, 0.0, 1.0));\n                }\n                if (uApplyBorder == 1) {\n                    if (topDownUv.x < uBorderNorm.x || topDownUv.x > (1.0 - uBorderNorm.x) ||\n                        topDownUv.y < uBorderNorm.y || topDownUv.y > (1.0 - uBorderNorm.y)) {\n                        outCol = vec4(1.0, 1.0, 1.0, 1.0);\n                    }\n                }\n                return outCol;\n            }\n\n            void main() {\n                vec2 topDownUv = vec2(vTexSamplingCoord.x, 1.0 - vTexSamplingCoord.y);\n                vec4 incoming = sampleScenePixel(topDownUv);\n                vec4 composed = incoming;\n                if (uSourceMode == 16) {\n                    vec2 center = vec2(0.5, 0.5);\n                    float angle = uSourceWipe.z * 0.01745329252;\n                    vec2 delta = topDownUv - center;\n                    vec2 rotated = vec2(delta.x * cos(angle) - delta.y * sin(angle), delta.x * sin(angle) + delta.y * cos(angle));\n                    float coordinate = rotated.x + rotated.y;\n                    float feather = max(uSourceWipeGeometry.x, 0.0005);\n                    vec3 layer = sampleWhipSource(topDownUv, true).rgb;\n                    for (int strip = 0; strip < 6; strip++) {\n                        float stripIndex = float(strip);\n                        float centerX = (stripIndex + 0.5) / uSourceWipe.y;\n                        float closeProgress = strip < 4 ? uSourceWipeClosure0[strip] : uSourceWipeClosure1[strip - 4];\n                        float revealProgress = strip < 4 ? uSourceWipeReveal0[strip] : uSourceWipeReveal1[strip - 4];\n                        float gate = abs(rotated.x - centerX) - uSourceWipe.w * 0.5;\n                        float close = 1.0 - smoothstep(closeProgress - feather, closeProgress + feather, gate);\n                        float reveal = 1.0 - smoothstep(revealProgress - feather, revealProgress + feather, gate);\n                        float stripMask = max(close, reveal);\n                        vec2 stripRotatedUv = vec2(centerX + (rotated.x - centerX) / max(1.0 - closeProgress * 0.92, 0.08), rotated.y);\n                        vec2 stripDelta = stripRotatedUv - center;\n                        vec2 stripUv = center + vec2(stripDelta.x * cos(angle) + stripDelta.y * sin(angle), -stripDelta.x * sin(angle) + stripDelta.y * cos(angle));\n                        vec3 sourceFrame = sampleWhipSource(stripUv, reveal > close).rgb;\n                        layer = mix(layer, sourceFrame, stripMask);\n                    }\n                    float destinationFill = clamp(max(uSourceWipeReveal0.x, max(uSourceWipeReveal0.y, max(uSourceWipeReveal0.z, uSourceWipeReveal0.w))), 0.0, 1.0);\n                    destinationFill = max(destinationFill, max(uSourceWipeReveal1.x, uSourceWipeReveal1.y));\n                    composed.rgb = mix(layer, uSourceWipeColor.rgb, clamp(destinationFill * (1.0 - smoothstep(-0.01, 0.01, coordinate)), 0.0, 1.0));\n                } else if (uSourceMode == 2) {\n                    vec2 gridUv = fract(topDownUv * uSourceArrowGrid.xy);\n                    vec2 gridScaledUv = (gridUv - vec2(0.5)) / max(uSourceArrowGrid.z, 0.01) + vec2(0.5);\n                    vec3 held = sampleWhipSource(topDownUv, false).rgb;\n                    vec3 grid = sampleWhipSource(gridScaledUv, false).rgb;\n                    vec3 baseFrame = mix(held, grid, clamp(uSourceArrowGrid.w, 0.0, 1.0));\n                    vec2 center = vec2(0.5);\n                    float maskAngle = uSourceArrowGeometry.x * 0.01745329252;\n                    vec2 maskDelta = topDownUv - center;\n                    vec2 maskUv = vec2(maskDelta.x * cos(maskAngle) - maskDelta.y * sin(maskAngle), maskDelta.x * sin(maskAngle) + maskDelta.y * cos(maskAngle)) + center;\n                    float localY = maskUv.y - 0.5;\n                    float tip = uSourceArrowGeometry.y;\n                    float edge = -0.5 - tip + clamp(uSourceArrow.x, 0.0, 1.25) * (1.0 + 2.0 * tip) + tip * (1.0 - 2.0 * abs(localY));\n                    float feather = max(uSourceArrowGeometry.z, 0.0005);\n                    float reveal = 1.0 - smoothstep(edge - feather, edge + feather, maskUv.x);\n                    float incomingAngle = uSourceArrow.z * 0.01745329252;\n                    vec2 incomingDelta = topDownUv - center;\n                    vec2 incomingRotated = vec2(incomingDelta.x * cos(incomingAngle) - incomingDelta.y * sin(incomingAngle), incomingDelta.x * sin(incomingAngle) + incomingDelta.y * cos(incomingAngle));\n                    vec2 incomingUv = center + incomingRotated / max(uSourceArrow.y, 0.01);\n                    vec3 incomingFrame = sampleWhipSource(incomingUv, true).rgb;\n                    composed.rgb = mix(baseFrame, incomingFrame, clamp(reveal, 0.0, 1.0));\n                    float ribbonDistance = abs(maskUv.x - edge);\n                    float ribbon = 1.0 - smoothstep(uSourceArrowGeometry.w * 0.5, uSourceArrowGeometry.w * 0.5 + feather, ribbonDistance);\n                    vec3 ribbonScreen = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceArrowColor.rgb);\n                    composed.rgb = mix(composed.rgb, ribbonScreen, clamp(ribbon * uSourceArrowColor.a, 0.0, 1.0));\n                } else if (uSourceMode == 5) {\n                    bool incomingLayer = uSourceCut.x >= uSourceCut.y;\n                    composed = sampleWhipSource(topDownUv, incomingLayer);\n                } else if (uSourceMode == 10) {\n                    float stripStart = 0.0;\n                    float stripWidth = uSourceMosaicWidths.x;\n                    float stripRotation = uSourceMosaicRotations.x;\n                    float stripIndex = 0.0;\n                    if (topDownUv.x >= uSourceMosaicWidths.x) {\n                        stripStart = uSourceMosaicWidths.x;\n                        stripWidth = uSourceMosaicWidths.y;\n                        stripRotation = uSourceMosaicRotations.y;\n                        stripIndex = 1.0;\n                    }\n                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y) {\n                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y;\n                        stripWidth = uSourceMosaicWidths.z;\n                        stripRotation = uSourceMosaicRotations.z;\n                        stripIndex = 2.0;\n                    }\n                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z) {\n                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z;\n                        stripWidth = uSourceMosaicWidths.w;\n                        stripRotation = uSourceMosaicRotations.w;\n                        stripIndex = 3.0;\n                    }\n                    if (topDownUv.x >= uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z + uSourceMosaicWidths.w) {\n                        stripStart = uSourceMosaicWidths.x + uSourceMosaicWidths.y + uSourceMosaicWidths.z + uSourceMosaicWidths.w;\n                        stripWidth = uSourceMosaicLast.x;\n                        stripRotation = uSourceMosaicLast.y;\n                        stripIndex = 4.0;\n                    }\n                    float localX = clamp((topDownUv.x - stripStart) / max(stripWidth, 0.001), 0.0, 1.0);\n                    if (mod(stripIndex, 2.0) > 0.5) localX = 1.0 - localX;\n                    vec2 stripCenter = vec2(stripStart + stripWidth * 0.5, 0.5);\n                    vec2 sourceUv = vec2(stripStart + localX * stripWidth, topDownUv.y);\n                    sourceUv = stripCenter + (sourceUv - stripCenter) / max(uSourceMosaic.z, 0.01);\n                    float angle = stripRotation * 0.01745329252;\n                    vec2 local = sourceUv - stripCenter;\n                    sourceUv = stripCenter + vec2(local.x * cos(angle) - local.y * sin(angle), local.x * sin(angle) + local.y * cos(angle));\n                    vec3 mosaic = sampleScenePixel(clamp(sourceUv, vec2(0.0), vec2(1.0))).rgb;\n                    float edgeDistance = min(localX, 1.0 - localX);\n                    float fold = 1.0 - smoothstep(0.0, 0.035, edgeDistance);\n                    mosaic *= 1.0 - clamp(uSourceMosaic.w, 0.0, 1.0) * fold;\n                    float visibility = clamp(uSourceMosaic.x, 0.0, 1.0) * (1.0 - clamp(uSourceMosaic.y, 0.0, 1.0));\n                    composed.rgb = mix(incoming.rgb, mosaic, visibility);\n                } else if (uSourceMode == 17) {\n                    vec2 center = vec2(0.5, 0.5);\n                    float angle = uSourceSelectiveGeometry.x * 0.01745329252;\n                    vec2 delta = topDownUv - center;\n                    vec2 panelUv = vec2(delta.x * cos(angle) - delta.y * sin(angle), delta.x * sin(angle) + delta.y * cos(angle)) + center;\n                    float panelCoordinate = panelUv.x;\n                    float edge = -0.10 + uSourceSelective.x;\n                    float feather = max(max(uSourceSelectiveGeometry.y, uSourceSelectiveGeometry.z), 0.00001);\n                    float reveal = 1.0 - smoothstep(edge - feather, edge + feather, panelCoordinate);\n                    vec2 sourceUv = center + (topDownUv - center) / max(uSourceSelective.y, 0.01);\n                    vec3 source = sampleScenePixel(clamp(sourceUv, vec2(0.0), vec2(1.0))).rgb;\n                    float luminance = dot(source, vec3(0.2126, 0.7152, 0.0722));\n                    float cb = 0.5 - 0.168736 * source.r - 0.331264 * source.g + 0.5 * source.b;\n                    float cr = 0.5 + 0.5 * source.r - 0.418688 * source.g - 0.081312 * source.b;\n                    bool skinTone = source.r > source.g && source.g > source.b &&\n                        cb >= 0.32 && cb <= 0.52 && cr >= 0.35 && cr <= 0.62;\n                    float saturation = mix(uSourceSelective.z, uSourceSelective.w, reveal);\n                    if (skinTone) saturation = uSourceSelective.w;\n                    vec3 selective = mix(vec3(luminance), source, clamp(saturation, 0.0, 1.0));\n                    float panelStripe = 1.0 - smoothstep(feather, feather * 2.0, abs(panelCoordinate - edge));\n                    vec3 tintScreen = 1.0 - (1.0 - selective) * (1.0 - uSourceSelectiveColor.rgb);\n                    composed.rgb = mix(selective, tintScreen, clamp(panelStripe * uSourceSelectiveGeometry.w, 0.0, 1.0));\n                } else if (uSourceMode == 12) {\n                    vec2 center = uSourceRotateGeometry.zw;\n                    float angle = uSourceRotate.w * 0.01745329252;\n                    vec2 delta = topDownUv - center;\n                    vec2 rotated = vec2(delta.x * cos(angle) - delta.y * sin(angle), delta.x * sin(angle) + delta.y * cos(angle));\n                    vec2 incomingUv = center + rotated / max(uSourceRotate.x, 0.01);\n                    vec2 outgoingUv = center + rotated / max(uSourceRotate.y, 0.01);\n                    vec3 incomingFrame = sampleWhipSource(incomingUv, true).rgb;\n                    vec3 outgoingFrame = sampleWhipSource(outgoingUv, false).rgb;\n                    float distanceFromAnchor = length(topDownUv - center);\n                    float feather = max(uSourceRotateGeometry.x, uSourceRotateGeometry.y);\n                    float reveal = 1.0 - smoothstep(uSourceRotate.z - feather, uSourceRotate.z + feather, distanceFromAnchor);\n                    composed.rgb = mix(outgoingFrame, incomingFrame, clamp(reveal, 0.0, 1.0));\n                } else if (uSourceMode == 13) {\n                    bool incomingLayer = uSourceSpin.w >= uSourceSpinGeometry.z;\n                    float scale = incomingLayer ? uSourceSpin.y : uSourceSpin.x;\n                    float angle = uSourceSpin.z * 0.01745329252;\n                    vec2 center = vec2(0.5, 0.5);\n                    vec2 delta = topDownUv - center;\n                    vec2 rotated = vec2(delta.x * cos(angle) - delta.y * sin(angle), delta.x * sin(angle) + delta.y * cos(angle));\n                    vec2 radialUv = center + rotated / max(scale, 0.01);\n                    vec2 ray = radialUv - center;\n                    vec2 direction = ray / max(length(ray), 0.0001);\n                    vec3 radialAccum = vec3(0.0);\n                    for (int sampleIndex = 0; sampleIndex < 24; sampleIndex++) {\n                        float t = (float(sampleIndex) / 23.0 - 0.5) * 2.0;\n                        vec2 sampleUv = clamp(radialUv + direction * uSourceSpinGeometry.xy * t, vec2(0.0), vec2(1.0));\n                        radialAccum += sampleWhipSource(sampleUv, incomingLayer).rgb;\n                    }\n                    composed.rgb = radialAccum / 24.0;\n                } else if (uSourceMode == 14) {\n                    bool incomingLayer = uSourceWhip.w >= uSourceWhipGeometry.z;\n                    float scale = incomingLayer ? uSourceWhip.y : uSourceWhip.x;\n                    float angle = uSourceWhip.z * 0.01745329252;\n                    vec2 center = vec2(0.5, 0.5);\n                    vec2 delta = topDownUv - center;\n                    vec2 rotated = vec2(delta.x * cos(angle) - delta.y * sin(angle), delta.x * sin(angle) + delta.y * cos(angle));\n                    vec2 sourceUv = center + rotated / max(scale, 0.01);\n                    vec2 blurVector = vec2(cos(angle), sin(angle)) * uSourceWhipGeometry.xy;\n                    vec4 whip = sampleWhipSource(sourceUv, incomingLayer) * 0.36;\n                    whip += sampleWhipSource(sourceUv + blurVector, incomingLayer) * 0.16;\n                    whip += sampleWhipSource(sourceUv - blurVector, incomingLayer) * 0.16;\n                    whip += sampleWhipSource(sourceUv + blurVector * 0.5, incomingLayer) * 0.16;\n                    whip += sampleWhipSource(sourceUv - blurVector * 0.5, incomingLayer) * 0.16;\n                    composed = whip;\n                } else if (uSourceMode == 3) {\n                    vec2 center = vec2(uSourceRadial.z, uSourceRadialGeometry.x);\n                    vec2 radialUv = center + (topDownUv - center) / max(uSourceRadial.x, 0.01);\n                    vec2 ray = radialUv - center;\n                    vec2 direction = ray / max(length(ray), 0.0001);\n                    vec3 radialAccum = vec3(0.0);\n                    for (int sampleIndex = 0; sampleIndex < 24; sampleIndex++) {\n                        float t = (float(sampleIndex) / 23.0 - 0.5) * 2.0;\n                        vec2 sampleUv = clamp(radialUv + direction * uSourceRadialGeometry.yz * t, vec2(0.0), vec2(1.0));\n                        radialAccum += sampleScenePixel(sampleUv).rgb;\n                    }\n                    composed.rgb = min((radialAccum / 24.0) * uSourceRadial.y, vec3(1.0));\n                } else if (uSourceMode == 4) {\n                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uHoldZoom, 0.01) + 0.5, 0.0, 1.0);\n                    vec3 baseFrame = uSourceWarm.w < uSourceWarmGeometry.x\n                        ? texture2D(uHoldSampler, holdUv).rgb : incoming.rgb;\n                    composed.rgb = min(baseFrame * uSourceWarm.z, vec3(1.0));\n                    vec3 orangeScreen = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceWarmColor.rgb);\n                    composed.rgb = mix(composed.rgb, orangeScreen, clamp(uSourceWarm.x, 0.0, 1.0));\n                    vec2 bloomRadius = uSourceWarmGeometry.yz;\n                    vec3 bloom = incoming.rgb * 4.0;\n                    bloom += sampleScenePixel(clamp(topDownUv + vec2(bloomRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    bloom += sampleScenePixel(clamp(topDownUv - vec2(bloomRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    bloom += sampleScenePixel(clamp(topDownUv + vec2(0.0, bloomRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    bloom += sampleScenePixel(clamp(topDownUv - vec2(0.0, bloomRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    bloom += sampleScenePixel(clamp(topDownUv + bloomRadius, vec2(0.0), vec2(1.0))).rgb;\n                    bloom += sampleScenePixel(clamp(topDownUv - bloomRadius, vec2(0.0), vec2(1.0))).rgb;\n                    bloom += sampleScenePixel(clamp(topDownUv + vec2(bloomRadius.x, -bloomRadius.y), vec2(0.0), vec2(1.0))).rgb;\n                    bloom += sampleScenePixel(clamp(topDownUv + vec2(-bloomRadius.x, bloomRadius.y), vec2(0.0), vec2(1.0))).rgb;\n                    float bloomIntensity = clamp(dot(bloom / 16.0, vec3(0.2126, 0.7152, 0.0722)), 0.0, 1.0);\n                    vec3 bloomScreen = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceWarmBloomColor.rgb * bloomIntensity);\n                    composed.rgb = mix(composed.rgb, bloomScreen, clamp(uSourceWarm.y, 0.0, 1.0));\n                } else if (uSourceMode == 15) {\n                    // R4_MULTI_PANEL_MATCH_CUT uses the JSON's two ordered phases.\n                    // The rows/columns have zero border and zero gap by contract.\n                    vec2 panelUv = (topDownUv - vec2(0.5)) / max(uSourcePanel.y, 0.01) + vec2(0.5);\n                    if (uSourcePanelPhase.w < 0.5) {\n                        float count = max(uSourcePanelRows.w, 1.0);\n                        float row = min(floor(topDownUv.y * count), count - 1.0);\n                        float rowDelay = row * uSourcePanelPhase.z;\n                        float phaseDuration = max(uSourcePanelPhase.y - uSourcePanelPhase.x - uSourcePanelPhase.z * (count - 1.0), 1.0);\n                        float t = clamp((uSourcePanel.x - uSourcePanelPhase.x - rowDelay) / phaseDuration, 0.0, 1.0);\n                        float q = t < 0.5 ? 4.0 * t * t * t : 1.0 - pow(-2.0 * t + 2.0, 3.0) * 0.5;\n                        float offset = row < 0.5 ? uSourcePanelRows.x : (row < 1.5 ? uSourcePanelRows.y : uSourcePanelRows.z);\n                        panelUv.x += offset * (1.0 - q);\n                    } else {\n                        float count = max(uSourcePanelColumns.w, 1.0);\n                        float column = min(floor(topDownUv.x * count), count - 1.0);\n                        float columnDelay = column * uSourcePanelPhase.z;\n                        float phaseDuration = max(uSourcePanelPhase.y - uSourcePanelPhase.x - uSourcePanelPhase.z * (count - 1.0), 1.0);\n                        float t = clamp((uSourcePanel.x - uSourcePanelPhase.x - columnDelay) / phaseDuration, 0.0, 1.0);\n                        float q = t < 0.5 ? 4.0 * t * t * t : 1.0 - pow(-2.0 * t + 2.0, 3.0) * 0.5;\n                        float offset = column < 0.5 ? uSourcePanelColumns.x : (column < 1.5 ? uSourcePanelColumns.y : uSourcePanelColumns.z);\n                        panelUv.y += offset * (1.0 - q);\n                    }\n                    vec4 panelImage = sampleScenePixel(clamp(panelUv, vec2(0.0), vec2(1.0)));\n                    composed.rgb = mix(incoming.rgb, panelImage.rgb, clamp(uSourcePanel.z, 0.0, 1.0));\n                }\n                if (uSourceMode == 8) {\n                    // Two-layer source blend: outgoing normal base, incoming\n                    // screen overlay, with the declared scale and Gaussian radius.\n                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uSourceSoft.z, 0.01) + 0.5, 0.0, 1.0);\n                    vec2 scaledUv = (topDownUv - vec2(0.5)) / max(uSourceSoft.z, 0.01) + vec2(0.5);\n                    vec2 blurRadius = uSourceSoftBlur.xy;\n                    vec3 blurred = sampleScenePixel(clamp(scaledUv, vec2(0.0), vec2(1.0))).rgb * 4.0;\n                    blurred += sampleScenePixel(clamp(scaledUv + vec2(blurRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    blurred += sampleScenePixel(clamp(scaledUv - vec2(blurRadius.x, 0.0), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    blurred += sampleScenePixel(clamp(scaledUv + vec2(0.0, blurRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    blurred += sampleScenePixel(clamp(scaledUv - vec2(0.0, blurRadius.y), vec2(0.0), vec2(1.0))).rgb * 2.0;\n                    blurred += sampleScenePixel(clamp(scaledUv + blurRadius, vec2(0.0), vec2(1.0))).rgb;\n                    blurred += sampleScenePixel(clamp(scaledUv - blurRadius, vec2(0.0), vec2(1.0))).rgb;\n                    blurred += sampleScenePixel(clamp(scaledUv + vec2(blurRadius.x, -blurRadius.y), vec2(0.0), vec2(1.0))).rgb;\n                    blurred += sampleScenePixel(clamp(scaledUv + vec2(-blurRadius.x, blurRadius.y), vec2(0.0), vec2(1.0))).rgb;\n                    blurred /= 16.0;\n                    vec3 outgoing = texture2D(uHoldSampler, holdUv).rgb * clamp(uSourceSoft.x, 0.0, 1.0);\n                    vec3 screened = 1.0 - (1.0 - outgoing) * (1.0 - blurred);\n                    composed.rgb = mix(outgoing, screened, clamp(uSourceSoft.y, 0.0, 1.0));\n                }\n                if (uTransMode != 0) {\n                    vec2 holdUv = clamp((vTexSamplingCoord - 0.5) / max(uHoldZoom, 0.01) + 0.5, 0.0, 1.0);\n                    vec4 hold = texture2D(uHoldSampler, holdUv);\n                    if (uTransMode == 12) {\n                        // Reference dish swipe / camera whip (owner-approved T1 cut):\n                        // the two shots are one continuous strip travelling across the\n                        // canvas, and the seam is motion blurred. `p` is the smoothstep\n                        // travel over the declared frames; the outgoing frame is intact\n                        // at p = 0 and the incoming one is intact at p = 1.\n                        float p = clamp(uTransParam, 0.0, 1.0);\n                        // dir = +1 travels leftwards (incoming enters from the right),\n                        // dir = -1 travels rightwards (incoming enters from the left).\n                        float dir = uWhipSlide.x < 0.0 ? -1.0 : 1.0;\n                        float edge = dir > 0.0 ? (1.0 - p) : p;\n                        float r = uWhipSlide.y;\n                        // Same translation for both shots, one canvas apart.\n                        vec2 inUv = clamp(topDownUv + vec2(dir * p - dir, 0.0), vec2(0.0), vec2(1.0));\n                        vec2 hoUv = clamp(holdUv + vec2(dir * p, 0.0), 0.0, 1.0);\n                        vec4 inPx = sampleScenePixel(inUv);\n                        vec4 hoPx = texture2D(uHoldSampler, hoUv);\n                        if (r > 0.0) {\n                            vec4 inAcc = inPx;\n                            vec4 hoAcc = hoPx;\n                            inAcc += sampleScenePixel(clamp(inUv + vec2(r, 0.0), vec2(0.0), vec2(1.0)));\n                            hoAcc += texture2D(uHoldSampler, clamp(hoUv + vec2(r, 0.0), 0.0, 1.0));\n                            inAcc += sampleScenePixel(clamp(inUv - vec2(r, 0.0), vec2(0.0), vec2(1.0)));\n                            hoAcc += texture2D(uHoldSampler, clamp(hoUv - vec2(r, 0.0), 0.0, 1.0));\n                            inAcc += sampleScenePixel(clamp(inUv + vec2(r * 0.5, 0.0), vec2(0.0), vec2(1.0)));\n                            hoAcc += texture2D(uHoldSampler, clamp(hoUv + vec2(r * 0.5, 0.0), 0.0, 1.0));\n                            inAcc += sampleScenePixel(clamp(inUv - vec2(r * 0.5, 0.0), vec2(0.0), vec2(1.0)));\n                            hoAcc += texture2D(uHoldSampler, clamp(hoUv - vec2(r * 0.5, 0.0), 0.0, 1.0));\n                            inPx = inAcc / 5.0;\n                            hoPx = hoAcc / 5.0;\n                        }\n                        bool incomingSide = dir > 0.0 ? (topDownUv.x >= edge) : (topDownUv.x < edge);\n                        composed = incomingSide ? inPx : hoPx;\n                    } else if (uTransMode == 13) {\n                        // Source-defined Beauty T1 radial iris. The first half\n                        // grows a green aperture over the outgoing take; the second\n                        // half reveals the incoming take through the same declared centre.\n                        float p = clamp(uTransParam, 0.0, 1.0);\n                        vec2 center = uTransGeometry.xy;\n                        float aspect = max(uTransGeometry.z, 0.001);\n                        vec2 delta = (topDownUv - center) * vec2(aspect, 1.0);\n                        float distanceToCenter = length(delta);\n                        vec2 corner = max(center, 1.0 - center) * vec2(aspect, 1.0);\n                        float farRadius = length(corner) + 0.002;\n                        if (p < 0.52) {\n                            float z = smoothstep(0.0, 0.52, p);\n                            float radius = z * farRadius;\n                            float darkRadius = radius + z * (21.0 / 1280.0);\n                            composed = incoming;\n                            if (distanceToCenter <= darkRadius) composed.rgb = uTransColor1.rgb;\n                            if (distanceToCenter <= radius) composed.rgb = uTransColor0.rgb;\n                            float innerRim = 1.0 - smoothstep(0.001, 0.004, abs(distanceToCenter - radius));\n                            composed.rgb = mix(composed.rgb, uTransColor2.rgb, innerRim * step(0.001, radius));\n                        } else {\n                            float z = smoothstep(0.52, 1.0, p);\n                            float radius = z * farRadius;\n                            composed = distanceToCenter <= radius ? incoming : vec4(uTransColor0.rgb, incoming.a);\n                            float rim = 1.0 - smoothstep(0.001, 0.003, abs(distanceToCenter - radius));\n                            composed.rgb = mix(composed.rgb, uTransColor2.rgb, rim * step(0.001, radius));\n                        }\n                    } else if (uTransMode == 14) {\n                        // Source-defined T1 UI push: full-frame diagonal push with\n                        // the plan's 42 px slanted edge and 3 px accent rail.\n                        float q = clamp(uTransParam, 0.0, 1.0);\n                        float x = 1.0 + 44.0 / 720.0 - (1.0 + 88.0 / 720.0) * q;\n                        float edge = x + uTransGeometry.x - 2.0 * uTransGeometry.x * topDownUv.y;\n                        composed = topDownUv.x >= edge ? incoming : hold;\n                        float rail = 1.0 - smoothstep(uTransGeometry.y, uTransGeometry.y + 0.002, abs(topDownUv.x - edge));\n                        composed.rgb = mix(composed.rgb, uTransColor0.rgb, rail);\n                    } else if (uTransMode == 15) {\n                        // T1 split-slide: the upper and lower incoming panels travel\n                        // from opposite horizontal edges and settle into one full frame.\n                        float q = clamp(uTransParam, 0.0, 1.0);\n                        float offset = 1.0 - q;\n                        vec2 panelUv = topDownUv;\n                        panelUv.x += topDownUv.y < 0.5 ? offset : -offset;\n                        bool panelVisible = panelUv.x >= 0.0 && panelUv.x <= 1.0;\n                        composed = panelVisible ? sampleScenePixel(panelUv) : hold;\n                    } else if (uTransMode == 2) {\n                        composed = mix(hold, incoming, clamp(uTransParam, 0.0, 1.0));\n                    } else if (uTransMode == 3) {\n                        float edgeX = uTransDiag.x + (uTransDiag.y - uTransDiag.x) * topDownUv.y;\n                        composed = topDownUv.x <= edgeX ? incoming : hold;\n                    } else if (uTransMode >= 4) {\n                        float q = clamp(uTransParam, 0.0, 1.0);\n                        vec2 p = topDownUv;\n                        if (uTransMode == 4 || uTransMode == 11) {\n                            float stripe = fract((p.x + p.y * 0.72) * 7.0);\n                            float opening = q * 1.72;\n                            bool reveal = stripe < opening;\n                            vec4 slatBase = uHasHoldFrame == 1 ? hold : vec4(0.086, 0.102, 0.075, 1.0);\n                            composed = reveal ? incoming : slatBase;\n                            float radius = length(p - vec2(0.5, 0.5));\n                            float ringRadius = uTransMode == 4 ? (0.10 + 0.10 * q) : (0.20 * (1.0 - q));\n                            float theta = atan(p.y - 0.5, p.x - 0.5) + q * 6.2831853;\n                            float tick = step(0.22, fract(theta * 2.2281692));\n                            float ringBand = 1.0 - smoothstep(0.006, 0.018, abs(radius - ringRadius));\n                            float ring = ringBand * tick;\n                            composed.rgb = mix(composed.rgb, vec3(0.776, 0.969, 0.902), ring);\n                            if (uTransMode == 4) {\n                                float flash = smoothstep(0.86, 0.89, q) * (1.0 - smoothstep(0.96, 1.0, q));\n                                composed.rgb = mix(composed.rgb, vec3(1.0), flash * 0.85);\n                            } else {\n                                float fade = smoothstep(0.84, 1.0, q);\n                                composed.rgb = mix(composed.rgb, vec3(0.086, 0.102, 0.075), fade);\n                            }\n                        } else if (uTransMode == 5) {\n                            composed = mix(hold, incoming, q);\n                            if (uSourceMode != 7) {\n                                float flash = 0.22 * (1.0 - abs(2.0 * q - 1.0));\n                                composed.rgb = mix(composed.rgb, vec3(0.91, 0.44, 0.85), flash * 0.45);\n                            }\n                        } else if (uTransMode == 6) {\n                            float edge = -0.18 + 1.36 * q + (0.5 - p.y) * 0.32;\n                            float d = p.x - edge;\n                            composed = d < 0.0 ? incoming : hold;\n                            float rim = 1.0 - smoothstep(0.0, 0.012, abs(d));\n                            composed.rgb = mix(composed.rgb, vec3(0.98, 0.92, 0.88), rim * 0.75);\n                        } else if (uTransMode == 7) {\n                            composed = mix(hold, incoming, q);\n                            float veil = 0.28 * (1.0 - abs(2.0 * q - 1.0));\n                            composed.rgb = mix(composed.rgb, vec3(1.0, 0.97, 0.93), veil);\n                        } else if (uTransMode == 8) {\n                            float distanceY = abs(p.y - 0.55);\n                            float halfOpen = 0.56 * q;\n                            composed = distanceY <= halfOpen ? incoming : hold;\n                            float rim = 1.0 - smoothstep(0.0, 0.012, abs(distanceY - halfOpen));\n                            composed.rgb = mix(composed.rgb, vec3(1.0), rim * 0.8);\n                        } else if (uTransMode == 9) {\n                            vec2 d = abs(p - vec2(0.5, 0.56));\n                            float extent = 0.72 * q;\n                            bool inside = d.x < extent && d.y < extent * 1.45;\n                            composed = inside ? incoming : hold;\n                        } else {\n                            float edge = -0.35 + 1.7 * q + (0.5 - p.y) * 0.55;\n                            composed = p.x < edge ? incoming : hold;\n                            composed.rgb *= 1.0 - 0.32 * (1.0 - q);\n                        }\n                    } else {\n                        int count = int(uTransParam + 0.5);\n                        bool inside = false;\n                        if (count >= 1 && pointInRect(topDownUv, uTransRect0)) inside = true;\n                        if (count >= 2 && pointInRect(topDownUv, uTransRect1)) inside = true;\n                        if (count >= 3 && pointInRect(topDownUv, uTransRect2)) inside = true;\n                        if (count >= 4 && pointInRect(topDownUv, uTransRect3)) inside = true;\n                        composed = inside ? incoming : hold;\n                    }\n                }\n                if (uSourceMode == 7) {\n                    if (uSourceFlash.w < 1.5) {\n                        // Variant electric_light_streak+white_flash: three\n                        // declared streaks and a separate white screen-flash curve.\n                        float angle = uSourceFlashGeometry.x * 0.01745329252;\n                        vec2 normal = vec2(-sin(angle), cos(angle));\n                        float lineCoord = dot(topDownUv - vec2(0.5), normal);\n                        float width = max(uSourceFlashColor.a, 0.001);\n                        float streak = 0.0;\n                        float count = uSourceFlashGeometry.y;\n                        if (count > 0.5) streak += exp(-pow((lineCoord + 0.20) / width, 2.0));\n                        if (count > 1.5) streak += exp(-pow(lineCoord / width, 2.0));\n                        if (count > 2.5) streak += exp(-pow((lineCoord - 0.20) / width, 2.0));\n                        float streakAlpha = clamp(uSourceFlash.x * streak, 0.0, 1.0);\n                        vec3 streaked = 1.0 - (1.0 - composed.rgb) * (1.0 - uSourceFlashColor.rgb);\n                        composed.rgb = mix(composed.rgb, streaked, streakAlpha);\n                        composed.rgb = mix(composed.rgb, vec3(1.0), clamp(uSourceFlash.y, 0.0, 1.0));\n                    } else {\n                        // Variant red_blue_strobe_film_burn: pulse colors stay\n                        // distinct and are selected at the profile's own peaks.\n                        vec3 pulseColor = uSourceFlash.z <= uSourceFlashGeometry.x\n                            ? uSourceFlashColor0.rgb\n                            : (uSourceFlash.z <= uSourceFlashGeometry.y ? uSourceFlashColor1.rgb : uSourceFlashColor2.rgb);\n                        float edgeDistance = min(min(topDownUv.x, 1.0 - topDownUv.x), min(topDownUv.y, 1.0 - topDownUv.y));\n                        float blurRadius = max(uSourceFlashGeometry.w, 0.001);\n                        float edgeBurn = 1.0 - smoothstep(blurRadius * 0.25, blurRadius, edgeDistance);\n                        vec3 burned = 1.0 - (1.0 - composed.rgb) * (1.0 - pulseColor);\n                        composed.rgb = mix(composed.rgb, burned, clamp(uSourceFlash.x * edgeBurn, 0.0, 1.0));\n                    }\n                }\n                if (uVeilColor.a > 0.0) {\n                    composed.rgb = mix(composed.rgb, uVeilColor.rgb, clamp(uVeilColor.a, 0.0, 1.0));\n                }\n                if (uGlowColor.a > 0.0) {\n                    float gx = (topDownUv.x - uGlowGeometry.x) / max(uGlowGeometry.z, 0.001);\n                    float gy = (topDownUv.y - uGlowGeometry.y) / max(uGlowGeometry.w, 0.001);\n                    float glow = clamp(uGlowColor.a * exp(-2.0 * (gx * gx + gy * gy)), 0.0, 1.0);\n                    vec3 screened = 1.0 - (1.0 - composed.rgb) * (1.0 - uGlowColor.rgb);\n                    composed.rgb = mix(composed.rgb, screened, glow);\n                }\n                if (uBlurOverlay.w > 0.0) {\n                    vec4 duplicate = sampleCropped(\n                        topDownUv, uMainCrop.x, uMainCrop.y,\n                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale\n                    );\n                    vec2 radius = uBlurOverlay.yz;\n                    vec4 blurred = duplicate * 0.36;\n                    blurred += sampleCropped(topDownUv + vec2(radius.x, 0.0), uMainCrop.x, uMainCrop.y,\n                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;\n                    blurred += sampleCropped(topDownUv - vec2(radius.x, 0.0), uMainCrop.x, uMainCrop.y,\n                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;\n                    blurred += sampleCropped(topDownUv + vec2(0.0, radius.y), uMainCrop.x, uMainCrop.y,\n                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;\n                    blurred += sampleCropped(topDownUv - vec2(0.0, radius.y), uMainCrop.x, uMainCrop.y,\n                        uMainCrop.z * uBlurOverlay.x, uMainCrop.w, uMainPanY, uAspectScale) * 0.16;\n                    composed.rgb = mix(composed.rgb, blurred.rgb, clamp(uBlurOverlay.w, 0.0, 1.0));\n                }\n                if (uScrim.w > 0.0) {\n                    float sy = (topDownUv.y - uScrim.x) / max(uScrim.y, 0.001);\n                    composed.rgb *= 1.0 - uScrim.z * uScrim.w * exp(-sy * sy);\n                }\n                if (uTextScrim.z > 0.0) {\n                    float topAlpha = clamp(1.0 - topDownUv.y / 0.58, 0.0, 1.0) * uTextScrim.x;\n                    float bottomAlpha = clamp((topDownUv.y - 0.42) / 0.58, 0.0, 1.0) * uTextScrim.y;\n                    composed.rgb *= 1.0 - max(topAlpha, bottomAlpha);\n                }\n                gl_FragColor = finalizeColorGrading(composed, topDownUv);\n            }\n        ";
    private static final String SCENE_SAMPLER_FUNCTIONS = "\n            precision mediump float;\n            uniform sampler2D uTexSampler;\n            uniform vec2 uAspectScale;\n            uniform float uMainAngleDeg;\n            uniform int uIsGrid;\n            uniform int uGridRows;\n            uniform int uGridColumns;\n            uniform float uHalfDivX;\n            uniform float uHalfDivY;\n            uniform vec4 uGridCell0;\n            uniform vec4 uGridCell1;\n            uniform vec4 uGridCell2;\n            uniform vec4 uGridCell3;\n            uniform vec4 uMainCrop;\n            uniform float uMainPanY;\n            uniform vec2 uCellSpan;\n\n            vec4 sampleCropped(vec2 localUv, float cx, float cy, float zoom, float panX, float panY, vec2 targetAspectScale) {\n                float angle = uMainAngleDeg * 0.01745329252;\n                vec2 centered = localUv - vec2(0.5);\n                localUv = vec2(centered.x * cos(angle) - centered.y * sin(angle), centered.x * sin(angle) + centered.y * cos(angle)) + vec2(0.5);\n                vec2 span = targetAspectScale / max(zoom, 0.01);\n                vec2 halfSpan = 0.5 * span;\n                vec2 center = clamp(vec2(cx + panX, cy + panY), halfSpan, max(halfSpan, vec2(1.0) - halfSpan));\n                vec2 uv = center + (localUv - vec2(0.5)) * span;\n                uv = clamp(uv, vec2(0.0), vec2(1.0));\n                return texture2D(uTexSampler, vec2(uv.x, 1.0 - uv.y));\n            }\n\n            vec4 sampleScenePixel(vec2 topDownUv) {\n                if (uIsGrid == 0) {\n                    return sampleCropped(topDownUv, uMainCrop.x, uMainCrop.y, uMainCrop.z, uMainCrop.w, uMainPanY, uAspectScale);\n                }\n                if ((uGridColumns > 1 && abs(topDownUv.x - 0.5) < uHalfDivX) ||\n                    (uGridRows > 1 && abs(topDownUv.y - 0.5) < uHalfDivY)) {\n                    return vec4(0.067, 0.067, 0.067, 1.0); // #111111\n                }\n                int col = uGridColumns > 1 && topDownUv.x >= 0.5 ? 1 : 0;\n                int row = uGridRows > 1 && topDownUv.y >= 0.5 ? 1 : 0;\n                int cell = row * uGridColumns + col;\n                vec2 cellOrigin = vec2(float(col) / float(uGridColumns), float(row) / float(uGridRows));\n                vec2 cellUv = (topDownUv - cellOrigin) * vec2(float(uGridColumns), float(uGridRows));\n                vec4 cfg = uGridCell0;\n                if (cell == 1) { cfg = uGridCell1; }\n                else if (cell == 2) { cfg = uGridCell2; }\n                else if (cell == 3) { cfg = uGridCell3; }\n                return sampleCropped(cellUv, cfg.x, cfg.y, cfg.z, 0.0, 0.0, uAspectScale * uCellSpan);\n            }\n        ";
    private static final String VERTEX_SHADER = "\n            attribute vec4 aFramePosition;\n            varying vec2 vTexSamplingCoord;\n            void main() {\n                gl_Position = aFramePosition;\n                vTexSamplingCoord = vec2(aFramePosition.x * 0.5 + 0.5, aFramePosition.y * 0.5 + 0.5);\n            }\n        ";
    private GlObjectsProvider activeGlObjectsProvider;
    private GlProgram copyProgram;
    private boolean hasHoldFrame;
    private GlTextureInfo holdTextureInfo;
    private int inHeight;
    private int inWidth;
    private String lastSceneId;
    private GlProgram mainProgram;
    private int outHeight;
    private int outWidth;
    private final RenderPlan plan;
    private final TimelineEngine timeline;

    /* compiled from: VitrineSceneGlEffect.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[TransitionType.values().length];
            try {
                iArr[TransitionType.LAMELLES_OUVERTURE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[TransitionType.ECLAT_COLORE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[TransitionType.PAPIER_OBLIQUE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[TransitionType.POUSSEE_VOILE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[TransitionType.FENTE_HORIZONTALE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[TransitionType.TRANCHE_PIP.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[TransitionType.BANDE_OBLIQUE_RECUL.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public VitrineSceneShaderProgram(RenderPlan plan, boolean z) {
        super(z, 2);
        Intrinsics.checkNotNullParameter(plan, "plan");
        this.plan = plan;
        this.timeline = new TimelineEngine(plan);
        this.outWidth = plan.getWidth();
        this.outHeight = plan.getHeight();
        this.inWidth = plan.getWidth();
        this.inHeight = plan.getHeight();
    }

    private final boolean isPreTransitionCaptureFrame(int frame) {
        List<TransitionSpec> transitions = this.plan.getTransitions();
        if ((transitions instanceof Collection) && transitions.isEmpty()) {
            return false;
        }
        for (TransitionSpec transitionSpec : transitions) {
            int durationFrames = (transitionSpec.getType() == TransitionType.RADIAL_IRIS || transitionSpec.getType() == TransitionType.SPLIT_SLIDE) ? (transitionSpec.getDurationFrames() / 2) + transitionSpec.getStartFrame() : transitionSpec.getStartFrame();
            if (durationFrames > 0 && Math.max(0, durationFrames - 3) <= frame && frame < durationFrames) {
                return true;
            }
        }
        return false;
    }

    @Override // androidx.media3.effect.BaseGlShaderProgram, androidx.media3.effect.GlShaderProgram
    public void queueInputFrame(GlObjectsProvider glObjectsProvider, GlTextureInfo inputTexture, long presentationTimeUs) {
        Intrinsics.checkNotNullParameter(glObjectsProvider, "glObjectsProvider");
        Intrinsics.checkNotNullParameter(inputTexture, "inputTexture");
        this.activeGlObjectsProvider = glObjectsProvider;
        if (inputTexture.width > 0 && inputTexture.height > 0) {
            this.inWidth = inputTexture.width;
            this.inHeight = inputTexture.height;
        }
        super.queueInputFrame(glObjectsProvider, inputTexture, presentationTimeUs);
    }

    @Override // androidx.media3.effect.BaseGlShaderProgram
    public Size configure(int inputWidth, int inputHeight) throws GlUtil.GlException {
        if (inputWidth > 0 && inputHeight > 0) {
            this.inWidth = inputWidth;
            this.inHeight = inputHeight;
        }
        this.outWidth = this.plan.getWidth();
        this.outHeight = this.plan.getHeight();
        ensurePrograms();
        ensureHoldTexture();
        return new Size(this.outWidth, this.outHeight);
    }

    private final void ensurePrograms() {
        if (this.mainProgram == null) {
            GlProgram glProgram = new GlProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            glProgram.setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), 4);
            this.mainProgram = glProgram;
        }
        if (this.copyProgram == null) {
            GlProgram glProgram2 = new GlProgram(VERTEX_SHADER, COPY_FRAGMENT_SHADER);
            glProgram2.setBufferAttribute("aFramePosition", GlUtil.getNormalizedCoordinateBounds(), 4);
            this.copyProgram = glProgram2;
        }
    }

    private final void ensureHoldTexture() throws GlUtil.GlException {
        GlTextureInfo glTextureInfo;
        if (this.holdTextureInfo == null) {
            int iCreateTexture = GlUtil.createTexture(this.outWidth, this.outHeight, false);
            GlObjectsProvider glObjectsProvider = this.activeGlObjectsProvider;
            if (glObjectsProvider == null || (glTextureInfo = glObjectsProvider.createBuffersForTexture(iCreateTexture, this.outWidth, this.outHeight)) == null) {
                glTextureInfo = new GlTextureInfo(iCreateTexture, GlUtil.createFboForTexture(iCreateTexture), -1, this.outWidth, this.outHeight);
            }
            this.holdTextureInfo = glTextureInfo;
        }
    }

    private final Pair<Float, Float> computeAspectScale() {
        float fMax = this.inWidth / Math.max(1, this.inHeight);
        float fMax2 = this.outWidth / Math.max(1, this.outHeight);
        Float fValueOf = Float.valueOf(1.0f);
        if (fMax > fMax2) {
            return TuplesKt.to(Float.valueOf(fMax2 / fMax), fValueOf);
        }
        if (fMax < fMax2) {
            return TuplesKt.to(fValueOf, Float.valueOf(fMax / fMax2));
        }
        return TuplesKt.to(fValueOf, fValueOf);
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x03b1  */
    /* JADX WARN: Removed duplicated region for block: B:101:0x03d6  */
    /* JADX WARN: Removed duplicated region for block: B:103:0x03e0  */
    /* JADX WARN: Removed duplicated region for block: B:106:0x0403  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x041a  */
    /* JADX WARN: Removed duplicated region for block: B:110:0x041f  */
    /* JADX WARN: Removed duplicated region for block: B:112:0x0422 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:114:0x0460  */
    /* JADX WARN: Removed duplicated region for block: B:118:0x0480  */
    /* JADX WARN: Removed duplicated region for block: B:124:0x0495  */
    /* JADX WARN: Removed duplicated region for block: B:125:0x04a0  */
    /* JADX WARN: Removed duplicated region for block: B:127:0x04a4  */
    /* JADX WARN: Removed duplicated region for block: B:128:0x04b7  */
    /* JADX WARN: Removed duplicated region for block: B:130:0x04bb  */
    /* JADX WARN: Removed duplicated region for block: B:131:0x04ea  */
    /* JADX WARN: Removed duplicated region for block: B:135:0x050d  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x0522  */
    /* JADX WARN: Removed duplicated region for block: B:144:0x0538  */
    /* JADX WARN: Removed duplicated region for block: B:145:0x0558  */
    /* JADX WARN: Removed duplicated region for block: B:148:0x0578  */
    /* JADX WARN: Removed duplicated region for block: B:159:0x05a2  */
    /* JADX WARN: Removed duplicated region for block: B:161:0x05a5  */
    /* JADX WARN: Removed duplicated region for block: B:162:0x05c2  */
    /* JADX WARN: Removed duplicated region for block: B:165:0x05f2  */
    /* JADX WARN: Removed duplicated region for block: B:166:0x05f7  */
    /* JADX WARN: Removed duplicated region for block: B:168:0x05fa  */
    /* JADX WARN: Removed duplicated region for block: B:171:0x0605  */
    /* JADX WARN: Removed duplicated region for block: B:172:0x0637  */
    /* JADX WARN: Removed duplicated region for block: B:175:0x0651  */
    /* JADX WARN: Removed duplicated region for block: B:184:0x066a  */
    /* JADX WARN: Removed duplicated region for block: B:187:0x0684  */
    /* JADX WARN: Removed duplicated region for block: B:196:0x069d  */
    /* JADX WARN: Removed duplicated region for block: B:199:0x06b7  */
    /* JADX WARN: Removed duplicated region for block: B:210:0x06d6  */
    /* JADX WARN: Removed duplicated region for block: B:213:0x06f8  */
    /* JADX WARN: Removed duplicated region for block: B:217:0x071f  */
    /* JADX WARN: Removed duplicated region for block: B:282:0x0970  */
    /* JADX WARN: Removed duplicated region for block: B:287:0x0984  */
    /* JADX WARN: Removed duplicated region for block: B:305:0x02ea A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:307:0x0323 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:310:0x039b A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:313:0x0490 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:316:0x051d A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0214  */
    /* JADX WARN: Removed duplicated region for block: B:50:0x0227  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x02ac  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x02da  */
    /* JADX WARN: Removed duplicated region for block: B:70:0x02ef  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0303  */
    /* JADX WARN: Removed duplicated region for block: B:75:0x0313  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x032a  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0346  */
    /* JADX WARN: Removed duplicated region for block: B:84:0x034b  */
    /* JADX WARN: Removed duplicated region for block: B:87:0x036d  */
    /* JADX WARN: Removed duplicated region for block: B:91:0x038b  */
    /* JADX WARN: Removed duplicated region for block: B:97:0x03a1  */
    /* JADX WARN: Removed duplicated region for block: B:98:0x03ad  */
    @Override // androidx.media3.effect.BaseGlShaderProgram
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void drawFrame(int r28, long r29) throws org.json.JSONException, androidx.media3.common.VideoFrameProcessingException, androidx.media3.common.util.GlUtil.GlException {
        /*
            Method dump skipped, instructions count: 2594
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.video.VitrineSceneShaderProgram.drawFrame(int, long):void");
    }

    private static final float[] drawFrame$colorUniform(VitrineSceneShaderProgram vitrineSceneShaderProgram, String str) {
        return new float[]{vitrineSceneShaderProgram.rgbComponent(str, 0), vitrineSceneShaderProgram.rgbComponent(str, 1), vitrineSceneShaderProgram.rgbComponent(str, 2), 1.0f};
    }

    private final void captureHoldFrame(int inputTexId, CutSegmentSpec shot, List<Integer> gridOrder, float aspectScaleX, float aspectScaleY) throws GlUtil.GlException {
        GlTextureInfo glTextureInfo;
        int i;
        GlProgram glProgram = this.copyProgram;
        if (glProgram == null || (glTextureInfo = this.holdTextureInfo) == null || glTextureInfo.fboId == -1) {
            return;
        }
        int[] iArr = new int[1];
        GLES20.glGetIntegerv(36006, iArr, 0);
        GlUtil.focusFramebufferUsingCurrentContext(glTextureInfo.fboId, this.outWidth, this.outHeight);
        glProgram.use();
        glProgram.setSamplerTexIdUniform("uTexSampler", inputTexId, 0);
        glProgram.setFloatsUniform("uAspectScale", new float[]{aspectScaleX, aspectScaleY});
        glProgram.setFloatUniform("uMainAngleDeg", (float) shot.getMotion().getEndAngleDeg());
        GridLayoutSpec gridLayout = shot.getGridLayout();
        if (gridLayout != null && gridLayout.getViewports().size() >= gridLayout.getRows() * gridLayout.getColumns()) {
            Pair<Float, Float> pairSamplingSpan = GridCellGeometry.INSTANCE.samplingSpan(gridLayout.getRows(), gridLayout.getColumns());
            glProgram.setFloatsUniform("uCellSpan", new float[]{pairSamplingSpan.component1().floatValue(), pairSamplingSpan.component2().floatValue()});
            glProgram.setIntUniform("uIsGrid", 1);
            glProgram.setIntUniform("uGridRows", gridLayout.getRows());
            glProgram.setIntUniform("uGridColumns", gridLayout.getColumns());
            glProgram.setFloatUniform("uHalfDivX", gridLayout.getColumns() > 1 ? (gridLayout.getDividerPx() * 0.5f) / this.outWidth : 0.0f);
            glProgram.setFloatUniform("uHalfDivY", gridLayout.getRows() > 1 ? (gridLayout.getDividerPx() * 0.5f) / this.outHeight : 0.0f);
            List<Integer> list = gridOrder == null ? CollectionsKt.toList(RangesKt.until(0, gridLayout.getRows() * gridLayout.getColumns())) : gridOrder;
            int i2 = 0;
            int i3 = 4;
            while (i2 < i3) {
                ViewportSpec viewportSpec = gridLayout.getViewports().get(RangesKt.coerceIn(((i2 < 0 || i2 >= list.size()) ? Integer.valueOf(i2 % gridLayout.getViewports().size()) : list.get(i2)).intValue(), 0, CollectionsKt.getLastIndex(gridLayout.getViewports())));
                glProgram.setFloatsUniform("uGridCell" + i2, new float[]{(float) viewportSpec.getCx(), (float) viewportSpec.getCy(), (float) viewportSpec.getZoom(), 0.0f});
                i2++;
                i3 = 4;
                list = list;
            }
            float[] fArr = new float[i3];
            // fill-array-data instruction
            fArr[0] = 0.5f;
            fArr[1] = 0.5f;
            fArr[2] = 1.0f;
            fArr[3] = 0.0f;
            glProgram.setFloatsUniform("uMainCrop", fArr);
            glProgram.setFloatUniform("uMainPanY", 0.0f);
            i = 4;
        } else {
            glProgram.setFloatsUniform("uCellSpan", new float[]{1.0f, 1.0f});
            glProgram.setIntUniform("uIsGrid", 0);
            glProgram.setFloatUniform("uHalfDivX", 0.0f);
            glProgram.setFloatUniform("uHalfDivY", 0.0f);
            float[] fArr2 = {0.5f, 0.5f, 1.0f, 0.0f};
            int i4 = 0;
            for (int i5 = 4; i4 < i5; i5 = 4) {
                glProgram.setFloatsUniform("uGridCell" + i4, fArr2);
                i4++;
            }
            i = 4;
            glProgram.setFloatsUniform("uMainCrop", new float[]{(float) shot.getViewport().getCx(), (float) shot.getViewport().getCy(), (float) shot.getViewport().getZoom(), 0.0f});
            glProgram.setFloatUniform("uMainPanY", 0.0f);
        }
        glProgram.bindAttributesAndUniforms();
        GLES20.glDrawArrays(5, 0, i);
        GlUtil.checkGlError();
        GLES20.glBindFramebuffer(36160, iArr[0]);
        GLES20.glViewport(0, 0, this.outWidth, this.outHeight);
        this.hasHoldFrame = true;
    }

    private final float rgbComponent(String hex, int index) {
        Object objM792constructorimpl;
        int iRed;
        try {
            Result.Companion companion = Result.INSTANCE;
            VitrineSceneShaderProgram vitrineSceneShaderProgram = this;
            objM792constructorimpl = Result.m792constructorimpl(Integer.valueOf(Color.parseColor(hex)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
        }
        if (Result.m798isFailureimpl(objM792constructorimpl)) {
            objM792constructorimpl = null;
        }
        Integer num = (Integer) objM792constructorimpl;
        if (num == null) {
            return 0.0f;
        }
        int iIntValue = num.intValue();
        if (index == 0) {
            iRed = Color.red(iIntValue);
        } else if (index == 1) {
            iRed = Color.green(iIntValue);
        } else {
            iRed = Color.blue(iIntValue);
        }
        return iRed / 255.0f;
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private final int sourceFamilyMode(TransitionSpec transition) {
        String sourceFamily;
        if (transition == null || (sourceFamily = transition.getSourceFamily()) == null) {
            return 0;
        }
        switch (sourceFamily.hashCode()) {
            case -1798250215:
                if (sourceFamily.equals("R4_TILED_GRID_INTRO")) {
                    return 18;
                }
                break;
            case -1698560483:
                if (sourceFamily.equals("R4_WHIP_ZOOM")) {
                    return 14;
                }
                break;
            case -1654092364:
                if (sourceFamily.equals("R2_HARD_ACTION_MATCH_CUT")) {
                    return 5;
                }
                break;
            case -792598717:
                if (sourceFamily.equals("R2_DIAGONAL_ROTATING_WIPE")) {
                    return 16;
                }
                break;
            case -775202197:
                if (sourceFamily.equals("R2_SELECTIVE_COLOR_REVEAL")) {
                    return 17;
                }
                break;
            case -597030890:
                if (sourceFamily.equals("R4_ROTATING_MASK")) {
                    return 12;
                }
                break;
            case -262800097:
                if (sourceFamily.equals("R2_GEOMETRIC_ARROW_MASK")) {
                    return 2;
                }
                break;
            case 45128010:
                if (sourceFamily.equals("R4_SOFT_OVERLAY_BLEND")) {
                    return 8;
                }
                break;
            case 337249981:
                if (sourceFamily.equals("R4_KALEIDOSCOPE_MOSAIC")) {
                    return 10;
                }
                break;
            case 493889962:
                if (sourceFamily.equals("R4_BACKGROUND_FADE_TO_BLACK")) {
                    return 20;
                }
                break;
            case 673382780:
                if (sourceFamily.equals("R4_ORANGE_FLASH")) {
                    return 4;
                }
                break;
            case 902800986:
                if (sourceFamily.equals("R2_MULTI_PANEL_SPLIT")) {
                    return 19;
                }
                break;
            case 1432208362:
                if (sourceFamily.equals("R4_RADIAL_BLUR")) {
                    return 13;
                }
                break;
            case 1575391587:
                if (sourceFamily.equals("R2_FLASH_TRANSITION")) {
                    return 7;
                }
                break;
            case 2019732052:
                if (sourceFamily.equals("R2_RADIAL_ZOOM")) {
                    return 3;
                }
                break;
            case 2140127850:
                if (sourceFamily.equals("R4_MULTI_PANEL_MATCH_CUT")) {
                    return 15;
                }
                break;
        }
        if (!StringsKt.startsWith$default(sourceFamily, "R2_", false, 2, (Object) null) && !StringsKt.startsWith$default(sourceFamily, "R4_", false, 2, (Object) null)) {
            return 0;
        }
        throw new IllegalArgumentException("Unsupported source transition family: " + sourceFamily);
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private final double sourceCurveValue(JSONArray curve, int localFrame, String easing) throws JSONException {
        double dPow;
        double d;
        if (curve.length() == 0) {
            return AudioStats.AUDIO_AMPLITUDE_NONE;
        }
        JSONObject jSONObject = curve.getJSONObject(0);
        if (localFrame <= jSONObject.getInt("frame")) {
            return jSONObject.getDouble("value");
        }
        int length = curve.length();
        for (int i = 1; i < length; i++) {
            JSONObject jSONObject2 = curve.getJSONObject(i - 1);
            JSONObject jSONObject3 = curve.getJSONObject(i);
            int i2 = jSONObject2.getInt("frame");
            if (localFrame <= jSONObject3.getInt("frame")) {
                double dCoerceIn = RangesKt.coerceIn((localFrame - i2) / Math.max(1, r10 - i2), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                String lowerCase = easing.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                switch (lowerCase.hashCode()) {
                    case -2106191436:
                        if (lowerCase.equals("quintic_out")) {
                            dPow = Math.pow(1.0d - dCoerceIn, 5.0d);
                            dCoerceIn = 1.0d - dPow;
                            break;
                        }
                        break;
                    case -917508903:
                        if (lowerCase.equals("cubic_out")) {
                            double d2 = 1.0d - dCoerceIn;
                            dCoerceIn = 1.0d - ((d2 * d2) * d2);
                            break;
                        }
                        break;
                    case -514612279:
                        if (lowerCase.equals("cubic_in_out")) {
                            if (dCoerceIn < 0.5d) {
                                d = 4.0d * dCoerceIn * dCoerceIn;
                                dCoerceIn *= d;
                                break;
                            } else {
                                double d3 = (dCoerceIn * (-2.0d)) + 2.0d;
                                dCoerceIn = 1.0d - (((d3 * d3) * d3) / 2.0d);
                                break;
                            }
                        }
                        break;
                    case 180567329:
                        if (lowerCase.equals("cubic_out_then_in")) {
                            if (i != 1) {
                                d = dCoerceIn * dCoerceIn;
                                dCoerceIn *= d;
                                break;
                            }
                            double d22 = 1.0d - dCoerceIn;
                            dCoerceIn = 1.0d - ((d22 * d22) * d22);
                            break;
                        }
                        break;
                    case 552724262:
                        if (lowerCase.equals("sine_in_out")) {
                            dCoerceIn = 0.5d - (Math.cos(dCoerceIn * 3.141592653589793d) * 0.5d);
                            break;
                        }
                        break;
                    case 2094459927:
                        if (lowerCase.equals("sine_in")) {
                            dPow = Math.cos(dCoerceIn * 3.141592653589793d * 0.5d);
                            dCoerceIn = 1.0d - dPow;
                            break;
                        }
                        break;
                }
                return jSONObject2.getDouble("value") + ((jSONObject3.getDouble("value") - jSONObject2.getDouble("value")) * dCoerceIn);
            }
        }
        return curve.getJSONObject(curve.length() - 1).getDouble("value");
    }

    private final void setSourceFamilyUniforms(GlProgram program, TransitionSpec transition, int frame, int mode) throws JSONException {
        program.setIntUniform("uSourceMode", mode);
        program.setFloatsUniform("uSourcePanel", new float[]{0.0f, 1.0f, 1.0f, 0.0f});
        program.setFloatsUniform("uSourcePanelPhase", new float[]{0.0f, 1.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourcePanelRows", new float[]{0.0f, 0.0f, 0.0f, 3.0f});
        program.setFloatsUniform("uSourcePanelColumns", new float[]{0.0f, 0.0f, 0.0f, 3.0f});
        program.setFloatsUniform("uSourceFlash", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceFlashColor", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceFlashGeometry", new float[]{0.0f, 0.0f, 4.0f, 0.0f});
        program.setFloatsUniform("uSourceFlashColor0", new float[]{1.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceFlashColor1", new float[]{0.0f, 0.0f, 1.0f, 0.0f});
        program.setFloatsUniform("uSourceFlashColor2", new float[]{1.0f, 0.5f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceSoft", new float[]{1.0f, 0.0f, 1.0f, 0.0f});
        program.setFloatsUniform("uSourceSoftBlur", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWarm", new float[]{0.0f, 0.0f, 1.0f, 0.0f});
        program.setFloatsUniform("uSourceWarmGeometry", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWarmColor", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWarmBloomColor", new float[]{1.0f, 1.0f, 1.0f, 0.0f});
        program.setFloatsUniform("uSourceRadial", new float[]{1.0f, 1.0f, 0.5f, 0.0f});
        program.setFloatsUniform("uSourceRadialGeometry", new float[]{0.5f, 0.0f, 0.0f, 24.0f});
        program.setFloatsUniform("uSourceWhip", new float[]{1.0f, 1.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWhipGeometry", new float[]{0.0f, 0.0f, 4.0f, 8.0f});
        program.setFloatsUniform("uSourceRotate", new float[]{1.0f, 1.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceRotateGeometry", new float[]{0.0f, 0.0f, 0.5f, 0.5f});
        program.setFloatsUniform("uSourceSpin", new float[]{1.0f, 1.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceSpinGeometry", new float[]{0.0f, 0.0f, 5.0f, 24.0f});
        program.setFloatsUniform("uSourceMosaic", new float[]{0.0f, 0.0f, 1.08f, 0.22f});
        program.setFloatsUniform("uSourceMosaicWidths", new float[]{0.16f, 0.18f, 0.32f, 0.18f});
        program.setFloatsUniform("uSourceMosaicRotations", new float[]{-6.0f, -3.0f, 0.0f, 3.0f});
        program.setFloatsUniform("uSourceMosaicLast", new float[]{0.16f, 6.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceCut", new float[]{0.0f, 1.0f, 1.0f, 1.0f});
        program.setFloatsUniform("uSourceArrow", new float[]{0.0f, 1.0f, 0.0f, 0.34f});
        program.setFloatsUniform("uSourceArrowGeometry", new float[]{-28.0f, 0.18f, 0.002f, 0.14f});
        program.setFloatsUniform("uSourceArrowColor", new float[]{0.95f, 0.84f, 0.48f, 0.92f});
        program.setFloatsUniform("uSourceArrowGrid", new float[]{3.0f, 5.0f, 1.06f, 0.34f});
        program.setFloatsUniform("uSourceWipe", new float[]{0.0f, 6.0f, -24.0f, 0.24f});
        program.setFloatsUniform("uSourceWipeGeometry", new float[]{0.001f, 1.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWipeColor", new float[]{0.043137256f, 0.03137255f, 0.02745098f, 1.0f});
        program.setFloatsUniform("uSourceWipeClosure0", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWipeClosure1", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWipeReveal0", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceWipeReveal1", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceSelective", new float[]{0.0f, 1.0f, 0.0f, 1.0f});
        program.setFloatsUniform("uSourceSelectiveGeometry", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        program.setFloatsUniform("uSourceSelectiveColor", new float[]{0.0f, 0.0f, 0.0f, 0.0f});
        if ((mode == 15 || mode == 7 || mode == 8 || mode == 4 || mode == 3 || mode == 14 || mode == 12 || mode == 13 || mode == 10 || mode == 5 || mode == 2 || mode == 16 || mode == 17) && transition != null) {
            JSONObject jSONObject = new JSONObject(transition.getSourceParametersJson());
            if (mode == 17) {
                int startFrame = frame - transition.getStartFrame();
                JSONObject jSONObject2 = jSONObject.getJSONObject("color_panel");
                if (jSONObject.optDouble("base_saturation", -1.0d) != AudioStats.AUDIO_AMPLITUDE_NONE) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (jSONObject.optDouble("final_saturation", -1.0d) != 1.0d) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!jSONObject.optBoolean("preserve_skin_tones")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                String strOptString = jSONObject2.optString("easing", "linear");
                JSONArray jSONArray = jSONObject2.getJSONArray(NotificationCompat.CATEGORY_PROGRESS);
                Intrinsics.checkNotNullExpressionValue(jSONArray, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString);
                double dSourceCurveValue = sourceCurveValue(jSONArray, startFrame, strOptString);
                JSONArray jSONArray2 = jSONObject.getJSONArray("incoming_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray2, "getJSONArray(...)");
                double dSourceCurveValue2 = sourceCurveValue(jSONArray2, startFrame, strOptString);
                String string = jSONObject2.getString("tint");
                program.setFloatsUniform("uSourceSelective", new float[]{(float) dSourceCurveValue, (float) dSourceCurveValue2, (float) jSONObject.getDouble("base_saturation"), (float) jSONObject.getDouble("final_saturation")});
                float f = (float) jSONObject2.getDouble("feather_px");
                program.setFloatsUniform("uSourceSelectiveGeometry", new float[]{(float) jSONObject2.getDouble("angle_degrees"), f / Math.max(1, this.outWidth), f / Math.max(1, this.outHeight), (float) jSONObject2.getDouble("tint_opacity")});
                Intrinsics.checkNotNull(string);
                program.setFloatsUniform("uSourceSelectiveColor", new float[]{rgbComponent(string, 0), rgbComponent(string, 1), rgbComponent(string, 2), 1.0f});
                return;
            }
            if (mode == 16) {
                if (jSONObject.optInt("strip_count") != 6) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!Intrinsics.areEqual(jSONObject.optString("destination"), "S4_hero_frame_not_black")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame2 = frame - transition.getStartFrame();
                int i = jSONObject.getInt("strip_count");
                int iOptInt = jSONObject.optInt("strip_stagger_frames", 0);
                String strOptString2 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray3 = jSONObject.getJSONArray("rotation_degrees");
                Intrinsics.checkNotNullExpressionValue(jSONArray3, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString2);
                double dSourceCurveValue3 = sourceCurveValue(jSONArray3, startFrame2, strOptString2);
                JSONArray jSONArray4 = jSONObject.getJSONArray("closure_progress");
                JSONArray jSONArray5 = jSONObject.getJSONArray("reveal_progress");
                float[] fArr = new float[i];
                for (int i2 = 0; i2 < i; i2++) {
                    Intrinsics.checkNotNull(jSONArray4);
                    fArr[i2] = (float) sourceCurveValue(jSONArray4, startFrame2 - (i2 * iOptInt), strOptString2);
                }
                float[] fArr2 = new float[i];
                for (int i3 = 0; i3 < i; i3++) {
                    Intrinsics.checkNotNull(jSONArray5);
                    fArr2[i3] = (float) sourceCurveValue(jSONArray5, startFrame2 - (i3 * iOptInt), strOptString2);
                }
                program.setFloatsUniform("uSourceWipe", new float[]{startFrame2, i, ((float) jSONObject.optDouble("strip_angle_degrees", AudioStats.AUDIO_AMPLITUDE_NONE)) + ((float) dSourceCurveValue3), (float) jSONObject.optDouble("strip_width_normalized", AudioStats.AUDIO_AMPLITUDE_NONE)});
                program.setFloatsUniform("uSourceWipeGeometry", new float[]{((float) jSONObject.optDouble("strip_feather_px", AudioStats.AUDIO_AMPLITUDE_NONE)) / Math.max(this.outWidth, this.outHeight), iOptInt, 0.0f, 0.0f});
                program.setFloatsUniform("uSourceWipeClosure0", new float[]{fArr[0], fArr[1], fArr[2], fArr[3]});
                program.setFloatsUniform("uSourceWipeClosure1", new float[]{fArr[4], fArr[5], 0.0f, 0.0f});
                program.setFloatsUniform("uSourceWipeReveal0", new float[]{fArr2[0], fArr2[1], fArr2[2], fArr2[3]});
                program.setFloatsUniform("uSourceWipeReveal1", new float[]{fArr2[4], fArr2[5], 0.0f, 0.0f});
                String string2 = jSONObject.getString("background_color");
                Intrinsics.checkNotNull(string2);
                program.setFloatsUniform("uSourceWipeColor", new float[]{rgbComponent(string2, 0), rgbComponent(string2, 1), rgbComponent(string2, 2), 1.0f});
                return;
            }
            if (mode == 2) {
                if (!Intrinsics.areEqual(jSONObject.optString("coordinate_space"), "normalized_0_1")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                JSONObject jSONObject3 = jSONObject.getJSONObject("background_x_grid");
                JSONObject jSONObject4 = jSONObject.getJSONObject("mask");
                JSONObject jSONObject5 = jSONObject.getJSONObject("incoming_transform");
                JSONObject jSONObject6 = jSONObject.getJSONObject("ribbon");
                int startFrame3 = frame - transition.getStartFrame();
                String strOptString3 = jSONObject4.optString("easing", "linear");
                JSONArray jSONArray6 = jSONObject4.getJSONArray(NotificationCompat.CATEGORY_PROGRESS);
                Intrinsics.checkNotNullExpressionValue(jSONArray6, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString3);
                double dSourceCurveValue4 = sourceCurveValue(jSONArray6, startFrame3, strOptString3);
                JSONArray jSONArray7 = jSONObject5.getJSONArray("scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray7, "getJSONArray(...)");
                double dSourceCurveValue5 = sourceCurveValue(jSONArray7, startFrame3, strOptString3);
                JSONArray jSONArray8 = jSONObject5.getJSONArray("rotation_degrees");
                Intrinsics.checkNotNullExpressionValue(jSONArray8, "getJSONArray(...)");
                program.setFloatsUniform("uSourceArrow", new float[]{(float) dSourceCurveValue4, (float) dSourceCurveValue5, (float) sourceCurveValue(jSONArray8, startFrame3, strOptString3), (float) jSONObject3.optDouble("opacity", AudioStats.AUDIO_AMPLITUDE_NONE)});
                program.setFloatsUniform("uSourceArrowGeometry", new float[]{(float) jSONObject4.optDouble("angle_degrees", AudioStats.AUDIO_AMPLITUDE_NONE), (float) jSONObject4.optDouble("arrow_tip_ratio", AudioStats.AUDIO_AMPLITUDE_NONE), ((float) jSONObject4.optDouble("feather_px", AudioStats.AUDIO_AMPLITUDE_NONE)) / Math.max(this.outWidth, this.outHeight), (float) jSONObject6.optDouble("width_normalized", AudioStats.AUDIO_AMPLITUDE_NONE)});
                String string3 = jSONObject6.getString(TtmlNode.ATTR_TTS_COLOR);
                Intrinsics.checkNotNull(string3);
                program.setFloatsUniform("uSourceArrowColor", new float[]{rgbComponent(string3, 0), rgbComponent(string3, 1), rgbComponent(string3, 2), (float) jSONObject6.optDouble("opacity", 1.0d)});
                program.setFloatsUniform("uSourceArrowGrid", new float[]{jSONObject3.optInt("columns"), jSONObject3.optInt("rows"), (float) jSONObject3.optDouble("scale", 1.0d), (float) jSONObject3.optDouble("opacity", AudioStats.AUDIO_AMPLITUDE_NONE)});
                return;
            }
            if (mode == 5) {
                if (jSONObject.optInt("crossfade_frames", -1) != 0) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (jSONObject.optInt("cut_on_local_frame", -1) != 1) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (jSONObject.optInt("outgoing_hold_frames", -1) != 1) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (jSONObject.optInt("incoming_hold_frames", -1) != 1) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                program.setFloatsUniform("uSourceCut", new float[]{frame - transition.getStartFrame(), jSONObject.getInt("cut_on_local_frame"), jSONObject.getInt("outgoing_hold_frames"), jSONObject.getInt("incoming_hold_frames")});
                return;
            }
            if (mode == 10) {
                if (jSONObject.optInt("strip_count") != 5) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!Intrinsics.areEqual(jSONObject.optString("orientation"), "vertical")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!jSONObject.optBoolean("alternate_horizontal_mirror")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (jSONObject.optDouble("gap_px", -1.0d) != AudioStats.AUDIO_AMPLITUDE_NONE) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                JSONArray jSONArray9 = jSONObject.getJSONArray("strip_widths_normalized");
                JSONArray jSONArray10 = jSONObject.getJSONArray("strip_rotation_degrees");
                if (jSONArray9.length() != 5 || jSONArray10.length() != 5) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame4 = frame - transition.getStartFrame();
                String strOptString4 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray11 = jSONObject.getJSONArray("entry_progress");
                Intrinsics.checkNotNullExpressionValue(jSONArray11, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString4);
                float fSourceCurveValue = (float) sourceCurveValue(jSONArray11, startFrame4, strOptString4);
                JSONArray jSONArray12 = jSONObject.getJSONArray("merge_to_incoming");
                Intrinsics.checkNotNullExpressionValue(jSONArray12, "getJSONArray(...)");
                program.setFloatsUniform("uSourceMosaic", new float[]{fSourceCurveValue, (float) sourceCurveValue(jSONArray12, startFrame4, strOptString4), (float) jSONObject.optDouble("source_scale", 1.0d), (float) jSONObject.optDouble("fold_shading_opacity", AudioStats.AUDIO_AMPLITUDE_NONE)});
                float[] fArr3 = new float[4];
                for (int i4 = 0; i4 < 4; i4++) {
                    fArr3[i4] = (float) jSONArray9.getDouble(i4);
                }
                program.setFloatsUniform("uSourceMosaicWidths", fArr3);
                float[] fArr4 = new float[4];
                for (int i5 = 0; i5 < 4; i5++) {
                    fArr4[i5] = (float) jSONArray10.getDouble(i5);
                }
                program.setFloatsUniform("uSourceMosaicRotations", fArr4);
                program.setFloatsUniform("uSourceMosaicLast", new float[]{(float) jSONArray9.getDouble(4), (float) jSONArray10.getDouble(4), 0.0f, 0.0f});
                return;
            }
            if (mode == 12) {
                if (!Intrinsics.areEqual(jSONObject.optString("mask_shape"), "circle_plate")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!Intrinsics.areEqual(jSONObject.optString("anchor"), "detected_plate_center_or_frame_center")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame5 = frame - transition.getStartFrame();
                String strOptString5 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray13 = jSONObject.getJSONArray("incoming_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray13, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString5);
                double dSourceCurveValue6 = sourceCurveValue(jSONArray13, startFrame5, strOptString5);
                JSONArray jSONArray14 = jSONObject.getJSONArray("outgoing_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray14, "getJSONArray(...)");
                double dSourceCurveValue7 = sourceCurveValue(jSONArray14, startFrame5, strOptString5);
                JSONArray jSONArray15 = jSONObject.getJSONArray("radius_normalized");
                Intrinsics.checkNotNullExpressionValue(jSONArray15, "getJSONArray(...)");
                double dSourceCurveValue8 = sourceCurveValue(jSONArray15, startFrame5, strOptString5);
                JSONArray jSONArray16 = jSONObject.getJSONArray("rotation_degrees");
                Intrinsics.checkNotNullExpressionValue(jSONArray16, "getJSONArray(...)");
                double dSourceCurveValue9 = sourceCurveValue(jSONArray16, startFrame5, strOptString5);
                float fOptDouble = (float) jSONObject.optDouble("feather_px", AudioStats.AUDIO_AMPLITUDE_NONE);
                program.setFloatsUniform("uSourceRotate", new float[]{(float) dSourceCurveValue6, (float) dSourceCurveValue7, (float) dSourceCurveValue8, (float) dSourceCurveValue9});
                program.setFloatsUniform("uSourceRotateGeometry", new float[]{fOptDouble / Math.max(1, this.outWidth), fOptDouble / Math.max(1, this.outHeight), 0.5f, 0.5f});
                return;
            }
            if (mode == 13) {
                if (!Intrinsics.areEqual(jSONObject.optString("anchor"), "detected_plate_center_or_frame_center")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame6 = frame - transition.getStartFrame();
                String strOptString6 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray17 = jSONObject.getJSONArray("outgoing_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray17, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString6);
                double dSourceCurveValue10 = sourceCurveValue(jSONArray17, startFrame6, strOptString6);
                JSONArray jSONArray18 = jSONObject.getJSONArray("incoming_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray18, "getJSONArray(...)");
                double dSourceCurveValue11 = sourceCurveValue(jSONArray18, startFrame6, strOptString6);
                JSONArray jSONArray19 = jSONObject.getJSONArray("spin_degrees");
                Intrinsics.checkNotNullExpressionValue(jSONArray19, "getJSONArray(...)");
                double dSourceCurveValue12 = sourceCurveValue(jSONArray19, startFrame6, strOptString6);
                JSONArray jSONArray20 = jSONObject.getJSONArray("radial_amount_normalized");
                Intrinsics.checkNotNullExpressionValue(jSONArray20, "getJSONArray(...)");
                double dSourceCurveValue13 = sourceCurveValue(jSONArray20, startFrame6, strOptString6);
                program.setFloatsUniform("uSourceSpin", new float[]{(float) dSourceCurveValue10, (float) dSourceCurveValue11, (float) dSourceCurveValue12, startFrame6});
                float f2 = (float) dSourceCurveValue13;
                program.setFloatsUniform("uSourceSpinGeometry", new float[]{f2, f2, jSONObject.optInt("incoming_visible_from_local_frame", 0), jSONObject.optInt("radial_samples", 24)});
                return;
            }
            if (mode == 14) {
                if (!Intrinsics.areEqual(jSONObject.optString("anchor"), "detected_plate_center_or_frame_center")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame7 = frame - transition.getStartFrame();
                String strOptString7 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray21 = jSONObject.getJSONArray("outgoing_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray21, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString7);
                double dSourceCurveValue14 = sourceCurveValue(jSONArray21, startFrame7, strOptString7);
                JSONArray jSONArray22 = jSONObject.getJSONArray("incoming_scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray22, "getJSONArray(...)");
                double dSourceCurveValue15 = sourceCurveValue(jSONArray22, startFrame7, strOptString7);
                JSONArray jSONArray23 = jSONObject.getJSONArray("spin_degrees");
                Intrinsics.checkNotNullExpressionValue(jSONArray23, "getJSONArray(...)");
                double dSourceCurveValue16 = sourceCurveValue(jSONArray23, startFrame7, strOptString7);
                int iCoerceAtLeast = RangesKt.coerceAtLeast(transition.getDurationFrames() - jSONObject.optInt("sharp_landing_frames", 0), 0);
                JSONArray jSONArray24 = jSONObject.getJSONArray("directional_blur_px");
                Intrinsics.checkNotNullExpressionValue(jSONArray24, "getJSONArray(...)");
                double dSourceCurveValue17 = sourceCurveValue(jSONArray24, startFrame7, strOptString7);
                if (startFrame7 >= iCoerceAtLeast) {
                    dSourceCurveValue17 = AudioStats.AUDIO_AMPLITUDE_NONE;
                }
                program.setFloatsUniform("uSourceWhip", new float[]{(float) dSourceCurveValue14, (float) dSourceCurveValue15, (float) dSourceCurveValue16, startFrame7});
                float f3 = (float) dSourceCurveValue17;
                program.setFloatsUniform("uSourceWhipGeometry", new float[]{f3 / Math.max(1, this.outWidth), f3 / Math.max(1, this.outHeight), jSONObject.optInt("incoming_visible_from_local_frame", 0), iCoerceAtLeast});
                return;
            }
            if (mode == 3) {
                if (!Intrinsics.areEqual(jSONObject.optString("anchor"), "detected_product_center_or_frame_center")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame8 = frame - transition.getStartFrame();
                String strOptString8 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray25 = jSONObject.getJSONArray("scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray25, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString8);
                double dSourceCurveValue18 = sourceCurveValue(jSONArray25, startFrame8, strOptString8);
                JSONArray jSONArray26 = jSONObject.getJSONArray("radial_blur_px");
                Intrinsics.checkNotNullExpressionValue(jSONArray26, "getJSONArray(...)");
                double dSourceCurveValue19 = sourceCurveValue(jSONArray26, startFrame8, strOptString8);
                JSONArray jSONArray27 = jSONObject.getJSONArray("exposure_ev");
                Intrinsics.checkNotNullExpressionValue(jSONArray27, "getJSONArray(...)");
                float fPow = (float) Math.pow(2.0d, sourceCurveValue(jSONArray27, startFrame8, strOptString8));
                float f4 = (float) dSourceCurveValue19;
                program.setFloatsUniform("uSourceRadial", new float[]{(float) dSourceCurveValue18, fPow, 0.5f, f4 / Math.max(this.outWidth, this.outHeight)});
                program.setFloatsUniform("uSourceRadialGeometry", new float[]{0.5f, f4 / Math.max(1, this.outWidth), f4 / Math.max(1, this.outHeight), 24.0f});
                return;
            }
            if (mode == 4) {
                if (!Intrinsics.areEqual(jSONObject.optString("blend_mode"), "screen")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame9 = frame - transition.getStartFrame();
                String strOptString9 = jSONObject.optString("easing", "linear");
                JSONObject jSONObject7 = jSONObject.getJSONObject("orange_overlay");
                JSONObject jSONObject8 = jSONObject.getJSONObject("white_bloom");
                JSONArray jSONArray28 = jSONObject.getJSONArray("exposure_ev");
                Intrinsics.checkNotNullExpressionValue(jSONArray28, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString9);
                double dSourceCurveValue20 = sourceCurveValue(jSONArray28, startFrame9, strOptString9);
                JSONArray jSONArray29 = jSONObject7.getJSONArray("opacity");
                Intrinsics.checkNotNullExpressionValue(jSONArray29, "getJSONArray(...)");
                float fSourceCurveValue2 = (float) sourceCurveValue(jSONArray29, startFrame9, strOptString9);
                JSONArray jSONArray30 = jSONObject8.getJSONArray("opacity");
                Intrinsics.checkNotNullExpressionValue(jSONArray30, "getJSONArray(...)");
                program.setFloatsUniform("uSourceWarm", new float[]{fSourceCurveValue2, (float) sourceCurveValue(jSONArray30, startFrame9, strOptString9), (float) Math.pow(2.0d, dSourceCurveValue20), startFrame9});
                String string4 = jSONObject7.getString(TtmlNode.ATTR_TTS_COLOR);
                String string5 = jSONObject8.getString(TtmlNode.ATTR_TTS_COLOR);
                Intrinsics.checkNotNull(string4);
                program.setFloatsUniform("uSourceWarmColor", new float[]{rgbComponent(string4, 0), rgbComponent(string4, 1), rgbComponent(string4, 2), 0.0f});
                Intrinsics.checkNotNull(string5);
                program.setFloatsUniform("uSourceWarmBloomColor", new float[]{rgbComponent(string5, 0), rgbComponent(string5, 1), rgbComponent(string5, 2), 0.0f});
                float fOptDouble2 = (float) jSONObject8.optDouble("blur_px", AudioStats.AUDIO_AMPLITUDE_NONE);
                program.setFloatsUniform("uSourceWarmGeometry", new float[]{jSONObject.optInt("incoming_layer_visible_from_local_frame", 0), fOptDouble2 / Math.max(1, this.outWidth), fOptDouble2 / Math.max(1, this.outHeight), 0.0f});
                return;
            }
            if (mode == 8) {
                if (jSONObject.optInt("layers") != 2) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!Intrinsics.areEqual(jSONObject.optString("base_blend_mode"), "normal")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                if (!Intrinsics.areEqual(jSONObject.optString("overlay_blend_mode"), "screen")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                int startFrame10 = frame - transition.getStartFrame();
                String strOptString10 = jSONObject.optString("easing", "linear");
                JSONArray jSONArray31 = jSONObject.getJSONArray("outgoing_opacity");
                Intrinsics.checkNotNullExpressionValue(jSONArray31, "getJSONArray(...)");
                Intrinsics.checkNotNull(strOptString10);
                double dSourceCurveValue21 = sourceCurveValue(jSONArray31, startFrame10, strOptString10);
                JSONArray jSONArray32 = jSONObject.getJSONArray("incoming_opacity");
                Intrinsics.checkNotNullExpressionValue(jSONArray32, "getJSONArray(...)");
                double dSourceCurveValue22 = sourceCurveValue(jSONArray32, startFrame10, strOptString10);
                JSONArray jSONArray33 = jSONObject.getJSONArray("gaussian_blur_px");
                Intrinsics.checkNotNullExpressionValue(jSONArray33, "getJSONArray(...)");
                double dSourceCurveValue23 = sourceCurveValue(jSONArray33, startFrame10, strOptString10);
                JSONArray jSONArray34 = jSONObject.getJSONArray("scale");
                Intrinsics.checkNotNullExpressionValue(jSONArray34, "getJSONArray(...)");
                program.setFloatsUniform("uSourceSoft", new float[]{(float) dSourceCurveValue21, (float) dSourceCurveValue22, (float) sourceCurveValue(jSONArray34, startFrame10, strOptString10), 0.0f});
                float f5 = (float) dSourceCurveValue23;
                program.setFloatsUniform("uSourceSoftBlur", new float[]{f5 / Math.max(1, this.outWidth), f5 / Math.max(1, this.outHeight), 0.0f, 0.0f});
                return;
            }
            if (mode == 7) {
                JSONObject jSONObject9 = jSONObject.getJSONObject("variant_profiles");
                int startFrame11 = frame - transition.getStartFrame();
                String sourceVariant = transition.getSourceVariant();
                if (Intrinsics.areEqual(sourceVariant, "electric_light_streak+white_flash")) {
                    JSONObject jSONObject10 = jSONObject9.getJSONObject("electric_white");
                    JSONArray jSONArray35 = jSONObject10.getJSONArray("streak_opacity");
                    Intrinsics.checkNotNullExpressionValue(jSONArray35, "getJSONArray(...)");
                    double dSourceCurveValue24 = sourceCurveValue(jSONArray35, startFrame11, "linear");
                    JSONArray jSONArray36 = jSONObject10.getJSONArray("white_flash_opacity");
                    Intrinsics.checkNotNullExpressionValue(jSONArray36, "getJSONArray(...)");
                    double dSourceCurveValue25 = sourceCurveValue(jSONArray36, startFrame11, "linear");
                    String string6 = jSONObject10.getString("streak_color");
                    program.setFloatsUniform("uSourceFlash", new float[]{(float) dSourceCurveValue24, (float) dSourceCurveValue25, startFrame11, 1.0f});
                    Intrinsics.checkNotNull(string6);
                    program.setFloatsUniform("uSourceFlashColor", new float[]{rgbComponent(string6, 0), rgbComponent(string6, 1), rgbComponent(string6, 2), ((float) jSONObject10.getDouble("streak_glow_px")) / Math.max(this.outWidth, this.outHeight)});
                    program.setFloatsUniform("uSourceFlashGeometry", new float[]{(float) jSONObject10.getDouble("streak_angle_degrees"), jSONObject10.getInt("light_streak_count"), jSONObject.optInt("incoming_layer_visible_from_local_frame", 0), 0.0f});
                    return;
                }
                if (Intrinsics.areEqual(sourceVariant, "red_blue_strobe_film_burn")) {
                    JSONObject jSONObject11 = jSONObject9.getJSONObject("red_blue_strobe_film_burn");
                    JSONArray jSONArray37 = jSONObject11.getJSONArray("colors");
                    JSONArray jSONArray38 = jSONObject11.getJSONArray("opacity");
                    Intrinsics.checkNotNullExpressionValue(jSONArray38, "getJSONArray(...)");
                    program.setFloatsUniform("uSourceFlash", new float[]{(float) sourceCurveValue(jSONArray38, startFrame11, "linear"), jSONObject11.getInt("pulse_count"), startFrame11, 2.0f});
                    JSONArray jSONArray39 = jSONObject11.getJSONArray("opacity");
                    IntRange intRangeUntil = RangesKt.until(1, jSONArray39.length() - 1);
                    ArrayList arrayList = new ArrayList();
                    for (Integer num : intRangeUntil) {
                        int iIntValue = num.intValue();
                        double d = jSONArray39.getJSONObject(iIntValue - 1).getDouble("value");
                        double d2 = jSONArray39.getJSONObject(iIntValue).getDouble("value");
                        double d3 = jSONArray39.getJSONObject(iIntValue + 1).getDouble("value");
                        if (d2 > d && d2 > d3) {
                            arrayList.add(num);
                        }
                    }
                    if (arrayList.size() != jSONObject11.getInt("pulse_count") - 1) {
                        throw new IllegalArgumentException("Failed requirement.".toString());
                    }
                    program.setFloatsUniform("uSourceFlashGeometry", new float[]{jSONArray39.getJSONObject(((Number) r6.get(0)).intValue()).getInt("frame"), jSONArray39.getJSONObject(((Number) r6.get(1)).intValue()).getInt("frame"), 0.0f, ((float) jSONObject11.getDouble("edge_burn_blur_px")) / Math.max(this.outWidth, this.outHeight)});
                    int i6 = 0;
                    for (int i7 = 3; i6 < i7; i7 = 3) {
                        String string7 = jSONArray37.getString(i6);
                        Intrinsics.checkNotNull(string7);
                        program.setFloatsUniform("uSourceFlashColor" + i6, new float[]{rgbComponent(string7, 0), rgbComponent(string7, 1), rgbComponent(string7, 2), 0.0f});
                        i6++;
                    }
                    return;
                }
                throw new IllegalArgumentException("Unsupported R2 flash variant: " + sourceVariant);
            }
            if (!Intrinsics.areEqual(jSONObject.optString("match_anchor"), "plate_or_glass_center")) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (!Intrinsics.areEqual(jSONObject.optString("duplicate_audio"), "muted")) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (jSONObject.optDouble("gap_px", -1.0d) != AudioStats.AUDIO_AMPLITUDE_NONE) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (jSONObject.optDouble("border_px", -1.0d) != AudioStats.AUDIO_AMPLITUDE_NONE) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (jSONObject.optBoolean("separator_lines", true)) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (!jSONObject.isNull("separator_color")) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            if (!Intrinsics.areEqual(jSONObject.optString("separator_policy"), "forbidden_by_owner")) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            int startFrame12 = frame - transition.getStartFrame();
            JSONArray jSONArray40 = jSONObject.getJSONArray("subphases");
            if (jSONArray40.length() != 2) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            int i8 = startFrame12 <= jSONArray40.getJSONObject(0).getJSONArray("local_frames").getInt(1) ? 0 : 1;
            JSONObject jSONObject12 = jSONArray40.getJSONObject(i8);
            JSONArray jSONArray41 = jSONObject12.getJSONArray("local_frames");
            int i9 = jSONArray41.getInt(0);
            int i10 = jSONArray41.getInt(1);
            JSONArray jSONArrayOptJSONArray = jSONObject12.optJSONArray("row_x_offsets_normalized");
            if (jSONArrayOptJSONArray == null) {
                jSONArrayOptJSONArray = new JSONArray();
            }
            JSONArray jSONArrayOptJSONArray2 = jSONObject12.optJSONArray("column_y_offsets_normalized");
            if (jSONArrayOptJSONArray2 == null) {
                jSONArrayOptJSONArray2 = new JSONArray();
            }
            String strOptString11 = jSONObject.optString("easing", "linear");
            JSONArray jSONArray42 = jSONObject.getJSONArray("panel_scale");
            Intrinsics.checkNotNullExpressionValue(jSONArray42, "getJSONArray(...)");
            Intrinsics.checkNotNull(strOptString11);
            double dSourceCurveValue26 = sourceCurveValue(jSONArray42, startFrame12, strOptString11);
            JSONArray jSONArray43 = jSONObject.getJSONArray("panel_opacity");
            Intrinsics.checkNotNullExpressionValue(jSONArray43, "getJSONArray(...)");
            float f6 = i8;
            program.setFloatsUniform("uSourcePanel", new float[]{startFrame12, (float) dSourceCurveValue26, (float) sourceCurveValue(jSONArray43, startFrame12, strOptString11), f6});
            program.setFloatsUniform("uSourcePanelPhase", new float[]{i9, i10, jSONObject12.optInt("entry_stagger_frames", 0), f6});
            program.setFloatsUniform("uSourcePanelRows", setSourceFamilyUniforms$offsets(jSONArrayOptJSONArray));
            program.setFloatsUniform("uSourcePanelColumns", setSourceFamilyUniforms$offsets(jSONArrayOptJSONArray2));
        }
    }

    private static final float[] setSourceFamilyUniforms$offsets(JSONArray jSONArray) {
        return new float[]{(float) jSONArray.optDouble(0, AudioStats.AUDIO_AMPLITUDE_NONE), (float) jSONArray.optDouble(1, AudioStats.AUDIO_AMPLITUDE_NONE), (float) jSONArray.optDouble(2, AudioStats.AUDIO_AMPLITUDE_NONE), jSONArray.length()};
    }

    private final ShotTransform evaluateShotTransform(CutSegmentSpec shot, int frame, TransitionSpec transition) {
        Double dValueOf;
        Object next;
        double d;
        float startPanX;
        MotionSpec motion = shot.getMotion();
        double dSmoothstep = TransitionGeometry.INSTANCE.smoothstep(RangesKt.coerceIn((frame - shot.getOutStartFrame()) / Math.max(1, (shot.getOutEndFrameExcluded() - shot.getOutStartFrame()) - 1), 0.0f, 1.0f));
        double dViewportCxAt = EffectCurveEvaluator.INSTANCE.viewportCxAt(shot.getViewportKeyframes(), dSmoothstep);
        Iterator<T> it = this.plan.getVisualEffects().iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            VisualEffectSpec visualEffectSpec = (VisualEffectSpec) next;
            if (visualEffectSpec.getKind() == EffectKind.ZOOM && visualEffectSpec.getStage() == EffectStage.COMPOSITE) {
                int startFrame = visualEffectSpec.getStartFrame();
                if (frame < visualEffectSpec.getEndFrameExcluded() && startFrame <= frame) {
                    break;
                }
            }
        }
        VisualEffectSpec visualEffectSpec2 = (VisualEffectSpec) next;
        Double dValueOf2 = visualEffectSpec2 != null ? Double.valueOf(EffectCurveEvaluator.INSTANCE.rampAt(visualEffectSpec2.getZoom(), frame, visualEffectSpec2.getStartFrame(), visualEffectSpec2.getEndFrameExcluded())) : null;
        if (!shot.getViewportKeyframes().isEmpty()) {
            double dDoubleValue = dValueOf2 != null ? dValueOf2.doubleValue() : 1.0d;
            Double dValueOf3 = Double.valueOf(shot.getMaxZoom());
            dValueOf = dValueOf3.doubleValue() > AudioStats.AUDIO_AMPLITUDE_NONE ? dValueOf3 : null;
            dValueOf = Double.valueOf(Math.min(dDoubleValue, dValueOf != null ? dValueOf.doubleValue() : dDoubleValue));
        }
        float zoom = Intrinsics.areEqual(motion.getType(), "none") ? (float) shot.getViewport().getZoom() : ((float) (motion.getStartScale() + ((motion.getEndScale() - motion.getStartScale()) * dSmoothstep))) * ((float) shot.getViewport().getZoom());
        if (dValueOf != null) {
            zoom = ((float) shot.getViewport().getZoom()) * ((float) dValueOf.doubleValue());
        } else if (dValueOf2 != null) {
            zoom *= (float) dValueOf2.doubleValue();
        }
        if (Intrinsics.areEqual(motion.getType(), "none")) {
            startPanX = 0.0f;
            d = dViewportCxAt;
        } else {
            d = dViewportCxAt;
            startPanX = (float) ((motion.getStartPanX() + ((motion.getEndPanX() - motion.getStartPanX()) * dSmoothstep)) / this.outWidth);
        }
        float startPanY = Intrinsics.areEqual(motion.getType(), "none") ? 0.0f : (float) ((motion.getStartPanY() + ((motion.getEndPanY() - motion.getStartPanY()) * dSmoothstep)) / this.outHeight);
        float startAngleDeg = Intrinsics.areEqual(motion.getType(), "none") ? 0.0f : (float) (motion.getStartAngleDeg() + ((motion.getEndAngleDeg() - motion.getStartAngleDeg()) * dSmoothstep));
        if (transition != null && transition.getDurationFrames() > 1) {
            int startFrame2 = transition.getStartFrame();
            if (frame < transition.getStartFrame() + transition.getDurationFrames() && startFrame2 <= frame) {
                float fSmoothstep = TransitionGeometry.INSTANCE.smoothstep((frame - transition.getStartFrame()) / (transition.getDurationFrames() - 1));
                int i = WhenMappings.$EnumSwitchMapping$0[transition.getType().ordinal()];
                if (i == 2) {
                    zoom *= (0.01f * fSmoothstep) + 1.21f;
                    startAngleDeg += (1.0f - fSmoothstep) * 5.0f;
                } else if (i == 4) {
                    zoom *= ((1.0f - fSmoothstep) * 0.42f) + 1.0f;
                    float f = 1.0f - (fSmoothstep * 2.0f);
                    startPanX += 0.055f * f;
                    startPanY += f * 0.035f;
                } else if (i == 7) {
                    float f2 = 1.0f - fSmoothstep;
                    zoom *= (0.62f * f2) + 1.0f;
                    startAngleDeg -= f2 * 14.0f;
                }
            }
        }
        if (!shot.getViewportKeyframes().isEmpty()) {
            startPanX = ((float) d) - 0.5f;
        }
        return new ShotTransform(zoom, startPanX, startPanY, startAngleDeg);
    }

    @Override // androidx.media3.effect.BaseGlShaderProgram, androidx.media3.effect.GlShaderProgram
    public void release() throws VideoFrameProcessingException, GlUtil.GlException {
        Object objM792constructorimpl;
        super.release();
        GlProgram glProgram = this.mainProgram;
        if (glProgram != null) {
            glProgram.delete();
        }
        GlProgram glProgram2 = this.copyProgram;
        if (glProgram2 != null) {
            glProgram2.delete();
        }
        this.mainProgram = null;
        this.copyProgram = null;
        GlTextureInfo glTextureInfo = this.holdTextureInfo;
        if (glTextureInfo != null) {
            try {
                Result.Companion companion = Result.INSTANCE;
                VitrineSceneShaderProgram vitrineSceneShaderProgram = this;
                glTextureInfo.release();
                objM792constructorimpl = Result.m792constructorimpl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            Result.m791boximpl(objM792constructorimpl);
        }
        this.holdTextureInfo = null;
        this.activeGlObjectsProvider = null;
    }
}
