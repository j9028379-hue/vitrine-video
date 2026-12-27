package com.vitrinevideo.engine.graphics;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.media.MediaMetadataRetriever;
import androidx.camera.video.AudioStats;
import androidx.core.view.ViewCompat;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.effect.BitmapOverlay;
import androidx.media3.effect.OverlayEffect;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.interpreter.CutSegmentSpec;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.SceneSpec;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import com.vitrinevideo.engine.timeline.PreFlightReport;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import com.vitrinevideo.engine.timeline.ValidatedCapture;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: VitrineTemporalFrameOverlay.kt */
@Metadata(d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0007\u0018\u0000 -2\u00020\u0001:\u0001-B-\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u0005¢\u0006\u0004\b\t\u0010\nJ\u0010\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0018\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\u0018\u0010\u001c\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J(\u0010\u001d\u001a\u00020\u00182\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020\u001b2\u0006\u0010!\u001a\u00020\u001b2\u0006\u0010\"\u001a\u00020\u001bH\u0002J0\u0010#\u001a\u00020\u001f2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020%2\u0006\u0010 \u001a\u00020%2\u0006\u0010'\u001a\u00020%2\u0006\u0010(\u001a\u00020%H\u0002J\u0010\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020%H\u0002J\b\u0010,\u001a\u00020\u0018H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006."}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineTemporalFrameOverlay;", "Landroidx/media3/effect/BitmapOverlay;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "sources", "", "Lcom/vitrinevideo/engine/graphics/TemporalSource;", "backgroundFades", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;Ljava/util/List;Ljava/util/List;)V", "timeline", "Lcom/vitrinevideo/engine/timeline/TimelineEngine;", "emptyBitmap", "Landroid/graphics/Bitmap;", "frameBitmap", "canvas", "Landroid/graphics/Canvas;", "paint", "Landroid/graphics/Paint;", "getBitmap", "presentationTimeUs", "", "drawTileGrid", "", "source", "localFrame", "", "drawMultiPanel", "drawBorder", "rect", "Landroid/graphics/RectF;", "width", TtmlNode.ATTR_TTS_COLOR, "alpha", "centeredRect", TtmlNode.LEFT, "", "top", "height", "scale", "lumaFilter", "Landroid/graphics/ColorFilter;", "multiplier", "release", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineTemporalFrameOverlay extends BitmapOverlay {
    private static final String BACKGROUND_FADE = "R4_BACKGROUND_FADE_TO_BLACK";

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final long MAX_CACHE_BYTES = 67108864;
    private static final String MULTI_PANEL = "R2_MULTI_PANEL_SPLIT";
    private static final String TILE_GRID = "R4_TILED_GRID_INTRO";
    private final List<TransitionSpec> backgroundFades;
    private final Canvas canvas;
    private final Bitmap emptyBitmap;
    private final Bitmap frameBitmap;
    private final Paint paint;
    private final RenderPlan plan;
    private final List<TemporalSource> sources;
    private final TimelineEngine timeline;

    public /* synthetic */ VitrineTemporalFrameOverlay(RenderPlan renderPlan, List list, List list2, DefaultConstructorMarker defaultConstructorMarker) {
        this(renderPlan, list, list2);
    }

    private VitrineTemporalFrameOverlay(RenderPlan renderPlan, List<TemporalSource> list, List<TransitionSpec> list2) {
        this.plan = renderPlan;
        this.sources = list;
        this.backgroundFades = list2;
        this.timeline = new TimelineEngine(renderPlan);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
        this.emptyBitmap = bitmapCreateBitmap;
        Bitmap bitmapCreateBitmap2 = Bitmap.createBitmap(renderPlan.getWidth(), renderPlan.getHeight(), Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap2, "createBitmap(...)");
        this.frameBitmap = bitmapCreateBitmap2;
        this.canvas = new Canvas(bitmapCreateBitmap2);
        this.paint = new Paint(3);
    }

    @Override // androidx.media3.effect.BitmapOverlay
    public Bitmap getBitmap(long presentationTimeUs) throws JSONException {
        Object next;
        Object next2;
        int iUsToFrame = this.timeline.usToFrame(presentationTimeUs);
        Iterator<T> it = this.backgroundFades.iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
            TransitionSpec transitionSpec = (TransitionSpec) next;
            int startFrame = transitionSpec.getStartFrame();
            if (iUsToFrame < transitionSpec.getStartFrame() + transitionSpec.getDurationFrames() && startFrame <= iUsToFrame) {
                break;
            }
        }
        TransitionSpec transitionSpec2 = (TransitionSpec) next;
        Iterator<T> it2 = this.sources.iterator();
        while (true) {
            if (!it2.hasNext()) {
                next2 = null;
                break;
            }
            next2 = it2.next();
            TemporalSource temporalSource = (TemporalSource) next2;
            int startFrame2 = temporalSource.getTransition().getStartFrame();
            if (iUsToFrame < temporalSource.getEndFrameExcluded() && startFrame2 <= iUsToFrame) {
                break;
            }
        }
        TemporalSource temporalSource2 = (TemporalSource) next2;
        if (transitionSpec2 == null && temporalSource2 == null) {
            return this.emptyBitmap;
        }
        this.canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        if (transitionSpec2 != null) {
            JSONObject jSONObject = new JSONObject(transitionSpec2.getSourceParametersJson());
            int startFrame3 = iUsToFrame - transitionSpec2.getStartFrame();
            Companion companion = INSTANCE;
            JSONArray jSONArray = jSONObject.getJSONArray("background_luma_multiplier");
            Intrinsics.checkNotNullExpressionValue(jSONArray, "getJSONArray(...)");
            String string = jSONObject.getString("easing");
            Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            double dCoerceIn = RangesKt.coerceIn(companion.curveValue(jSONArray, startFrame3, string), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
            this.paint.setColorFilter(null);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(ViewCompat.MEASURED_STATE_MASK);
            this.paint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt((1.0d - dCoerceIn) * 255.0d), 0, 255));
            this.canvas.drawRect(0.0f, 0.0f, this.plan.getWidth(), this.plan.getHeight(), this.paint);
            this.paint.setAlpha(255);
        }
        if (temporalSource2 == null) {
            return this.frameBitmap;
        }
        int startFrame4 = iUsToFrame - temporalSource2.getTransition().getStartFrame();
        String sourceFamily = temporalSource2.getTransition().getSourceFamily();
        if (Intrinsics.areEqual(sourceFamily, TILE_GRID)) {
            drawTileGrid(temporalSource2, startFrame4);
        } else if (Intrinsics.areEqual(sourceFamily, MULTI_PANEL)) {
            drawMultiPanel(temporalSource2, startFrame4);
        }
        return this.frameBitmap;
    }

    private final void drawTileGrid(TemporalSource source, int localFrame) throws JSONException {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        String str;
        JSONObject parameters = source.getParameters();
        JSONObject jSONObject = parameters.getJSONObject("grid");
        JSONObject jSONObject2 = parameters.getJSONObject("entry");
        int i6 = jSONObject.getInt("columns");
        int i7 = jSONObject.getInt("rows");
        int i8 = jSONObject.getInt("gap_px");
        if (i6 != 3 || i7 != 4 || !Intrinsics.areEqual(jSONObject.getString("tile_crop"), "cover")) {
            throw new IllegalArgumentException("Profil R4_TILED_GRID_INTRO non pris en charge par la géométrie déclarée".toString());
        }
        if (!Intrinsics.areEqual(jSONObject.getString("duplicate_audio"), "muted")) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        int i9 = jSONObject2.getInt("tile_stagger_frames");
        String string = jSONObject2.getString("easing");
        JSONArray jSONArray = jSONObject2.getJSONArray("grid_scale");
        JSONArray jSONArray2 = jSONObject2.getJSONArray("tile_opacity");
        JSONArray jSONArray3 = jSONObject2.getJSONArray("luma_multiplier");
        int width = (this.plan.getWidth() - ((i6 - 1) * i8)) / i6;
        int height = (this.plan.getHeight() - ((i7 - 1) * i8)) / i7;
        int i10 = i6 * i7;
        int i11 = 0;
        while (i11 < i10) {
            int i12 = localFrame - (i11 * i9);
            if (i12 >= 0) {
                int i13 = source.getFramesByOutputLocal()[localFrame][i11];
                Bitmap bitmap = source.getFrames().get(Integer.valueOf(i13));
                if (bitmap == null) {
                    throw new IllegalStateException(("Frame T3 décalée absente: capture=" + source.getSceneId() + ", frame=" + i13).toString());
                }
                Companion companion = INSTANCE;
                Intrinsics.checkNotNull(jSONArray);
                Intrinsics.checkNotNull(string);
                int i14 = i10;
                float fCurveValue = (float) companion.curveValue(jSONArray, i12, string);
                Intrinsics.checkNotNull(jSONArray2);
                double dCoerceIn = RangesKt.coerceIn(companion.curveValue(jSONArray2, i12, string), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                Intrinsics.checkNotNull(jSONArray3);
                i5 = i9;
                str = string;
                float fCoerceAtLeast = (float) RangesKt.coerceAtLeast(companion.curveValue(jSONArray3, i12, string), AudioStats.AUDIO_AMPLITUDE_NONE);
                i3 = i6;
                i = i11;
                i4 = i8;
                i2 = i14;
                RectF rectFCenteredRect = centeredRect((width + i8) * (i11 % i6), (i11 / i6) * (height + i8), width, height, fCurveValue);
                this.paint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(dCoerceIn * 255.0d), 0, 255));
                this.paint.setColor(-1);
                this.paint.setColorFilter(lumaFilter(fCoerceAtLeast));
                this.canvas.drawBitmap(bitmap, (Rect) null, rectFCenteredRect, this.paint);
            } else {
                i = i11;
                i2 = i10;
                i3 = i6;
                i4 = i8;
                i5 = i9;
                str = string;
            }
            i11 = i + 1;
            i10 = i2;
            i8 = i4;
            i9 = i5;
            string = str;
            i6 = i3;
        }
        this.paint.setAlpha(255);
        this.paint.setColorFilter(null);
    }

    /* JADX WARN: Multi-variable type inference failed */
    private final void drawMultiPanel(TemporalSource source, int localFrame) throws JSONException {
        float fCoerceIn;
        float fCurveValue;
        JSONObject parameters = source.getParameters();
        if (parameters.getInt("panel_count") != 5) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        if (!Intrinsics.areEqual(parameters.getString(TtmlNode.TAG_LAYOUT), "one_center_plus_four_corner_tiles")) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        if (!Intrinsics.areEqual(parameters.getString("duplicate_audio"), "muted")) {
            throw new IllegalArgumentException("Failed requirement.".toString());
        }
        int i = parameters.getInt("gap_px");
        int i2 = parameters.getInt("border_px");
        int color = Color.parseColor(parameters.getString("border_color"));
        int i3 = parameters.getInt("panel_stagger_frames");
        String string = parameters.getString("easing");
        JSONArray jSONArray = parameters.getJSONArray("panel_opacity");
        JSONArray jSONArray2 = parameters.getJSONArray("panel_scale");
        JSONArray jSONArray3 = parameters.getJSONArray("merge_progress");
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(jSONArray3);
        Intrinsics.checkNotNull(string);
        float fCoerceIn2 = RangesKt.coerceIn((float) companion.curveValue(jSONArray3, localFrame, string), 0.0f, 1.0f);
        float width = (this.plan.getWidth() - i) / 2.0f;
        float height = (this.plan.getHeight() - i) / 2.0f;
        float f = i;
        float f2 = width + f;
        float f3 = f + height;
        List listListOf = CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.0f, 0.0f, width, height), new RectF(f2, 0.0f, this.plan.getWidth(), height), new RectF(0.0f, f3, width, this.plan.getHeight()), new RectF(f2, f3, this.plan.getWidth(), this.plan.getHeight())});
        RectF rectF = new RectF((this.plan.getWidth() - width) * 0.5f, (this.plan.getHeight() - height) * 0.5f, (this.plan.getWidth() + width) * 0.5f, (this.plan.getHeight() + height) * 0.5f);
        List listListOf2 = CollectionsKt.listOf((Object[]) new RectF[]{listListOf.get(0), listListOf.get(1), rectF, listListOf.get(2), listListOf.get(3)});
        int[] iArr = source.getFramesByOutputLocal()[localFrame];
        Iterator it = CollectionsKt.listOf((Object[]) new Integer[]{0, 1, 3, 4}).iterator();
        while (it.hasNext()) {
            int iIntValue = ((Number) it.next()).intValue();
            int i4 = localFrame - (iIntValue * i3);
            if (i4 >= 0) {
                Bitmap bitmap = source.getFrames().get(Integer.valueOf(iArr[iIntValue]));
                if (bitmap == null) {
                    throw new IllegalStateException(("Frame décalée absente: capture=" + source.getSceneId() + ", frame=" + iArr[iIntValue]).toString());
                }
                Companion companion2 = INSTANCE;
                Intrinsics.checkNotNull(jSONArray);
                float fCoerceIn3 = (float) RangesKt.coerceIn(companion2.curveValue(jSONArray, i4, string), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
                Intrinsics.checkNotNull(jSONArray2);
                float fCurveValue2 = (float) companion2.curveValue(jSONArray2, i4, string);
                RectF rectF2 = (RectF) listListOf2.get(iIntValue);
                float fCenterX = rectF2.centerX() + ((rectF.centerX() - rectF2.centerX()) * fCoerceIn2);
                float fCenterY = rectF2.centerY() + ((rectF.centerY() - rectF2.centerY()) * fCoerceIn2);
                float f4 = 1.0f - fCoerceIn2;
                float fWidth = rectF2.width() * fCurveValue2 * f4;
                float fHeight = rectF2.height() * fCurveValue2 * f4;
                float f5 = fWidth * 0.5f;
                List list = listListOf2;
                float f6 = fHeight * 0.5f;
                Iterator it2 = it;
                RectF rectF3 = new RectF(fCenterX - f5, fCenterY - f6, fCenterX + f5, fCenterY + f6);
                int iCoerceIn = RangesKt.coerceIn(MathKt.roundToInt(fCoerceIn3 * f4 * 255.0f), 0, 255);
                if (iCoerceIn != 0 && fWidth > 0.0f && fHeight > 0.0f) {
                    this.paint.setAlpha(iCoerceIn);
                    this.paint.setColor(-1);
                    this.paint.setColorFilter(null);
                    this.canvas.drawBitmap(bitmap, (Rect) null, rectF3, this.paint);
                    drawBorder(rectF3, i2, color, iCoerceIn);
                }
                listListOf2 = list;
                it = it2;
            }
        }
        Bitmap bitmap2 = source.getFrames().get(Integer.valueOf(iArr[2]));
        if (bitmap2 == null) {
            throw new IllegalStateException(("Frame centrale décalée absente: capture=" + source.getSceneId() + ", frame=" + iArr[2]).toString());
        }
        int i5 = localFrame - (i3 * 2);
        if (i5 < 0) {
            fCoerceIn = 0.0f;
        } else {
            Companion companion3 = INSTANCE;
            Intrinsics.checkNotNull(jSONArray);
            fCoerceIn = (float) RangesKt.coerceIn(companion3.curveValue(jSONArray, i5, string), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
        }
        if (i5 < 0) {
            fCurveValue = 0.0f;
        } else {
            Companion companion4 = INSTANCE;
            Intrinsics.checkNotNull(jSONArray2);
            fCurveValue = (float) companion4.curveValue(jSONArray2, i5, string);
        }
        RectF rectFCenteredRect = centeredRect(rectF.left, rectF.top, rectF.width(), rectF.height(), fCurveValue);
        RectF rectF4 = new RectF(rectFCenteredRect.left + ((0.0f - rectFCenteredRect.left) * fCoerceIn2), rectFCenteredRect.top + ((0.0f - rectFCenteredRect.top) * fCoerceIn2), rectFCenteredRect.right + ((this.plan.getWidth() - rectFCenteredRect.right) * fCoerceIn2), rectFCenteredRect.bottom + ((this.plan.getHeight() - rectFCenteredRect.bottom) * fCoerceIn2));
        int iCoerceIn2 = RangesKt.coerceIn(MathKt.roundToInt(((fCoerceIn * (1.0f - fCoerceIn2)) + fCoerceIn2) * 255.0f), 0, 255);
        this.paint.setAlpha(iCoerceIn2);
        this.paint.setColor(-1);
        this.paint.setColorFilter(null);
        this.canvas.drawBitmap(bitmap2, (Rect) null, rectF4, this.paint);
        if (fCoerceIn2 < 1.0f) {
            drawBorder(rectF4, i2, color, iCoerceIn2);
        }
        this.paint.setAlpha(255);
    }

    private final void drawBorder(RectF rect, int width, int color, int alpha) {
        if (width <= 0 || alpha <= 0) {
            return;
        }
        this.paint.setColorFilter(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(width);
        this.paint.setColor(color);
        this.paint.setAlpha(alpha);
        this.canvas.drawRect(rect, this.paint);
        this.paint.setStyle(Paint.Style.FILL);
    }

    private final RectF centeredRect(float left, float top, float width, float height, float scale) {
        float f = left + (width * 0.5f);
        float f2 = top + (height * 0.5f);
        float f3 = width * scale * 0.5f;
        float f4 = height * scale * 0.5f;
        return new RectF(f - f3, f2 - f4, f + f3, f2 + f4);
    }

    private final ColorFilter lumaFilter(float multiplier) {
        return new ColorMatrixColorFilter(new ColorMatrix(new float[]{multiplier, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, multiplier, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, multiplier, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f}));
    }

    @Override // androidx.media3.effect.BitmapOverlay, androidx.media3.effect.TextureOverlay
    public void release() throws VideoFrameProcessingException {
        super.release();
        Iterator<T> it = this.sources.iterator();
        while (it.hasNext()) {
            ((TemporalSource) it.next()).recycle();
        }
        if (!this.frameBitmap.isRecycled()) {
            this.frameBitmap.recycle();
        }
        if (this.emptyBitmap.isRecycled()) {
            return;
        }
        this.emptyBitmap.recycle();
    }

    /* compiled from: VitrineTemporalFrameOverlay.kt */
    @Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\"\n\u0002\b\u0006\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0018\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fJ \u0010\u0010\u001a\u00020\u00112\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0002JB\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\u0016\u0012\u0004\u0012\u00020\u00170\u00152\u0006\u0010\u0018\u001a\u00020\u00192\f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00160\u001b2\u0006\u0010\u001c\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\u00162\u0006\u0010\u001e\u001a\u00020\u0016H\u0002J \u0010\u001f\u001a\u00020\u00172\u0006\u0010 \u001a\u00020\u00172\u0006\u0010\u001d\u001a\u00020\u00162\u0006\u0010\u001e\u001a\u00020\u0016H\u0002J\u0012\u0010!\u001a\b\u0012\u0004\u0012\u00020\u00160\"*\u00020#H\u0002J \u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020#2\u0006\u0010'\u001a\u00020\u00162\u0006\u0010(\u001a\u00020\u0005H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineTemporalFrameOverlay$Companion;", "", "<init>", "()V", "TILE_GRID", "", "MULTI_PANEL", "BACKGROUND_FADE", "MAX_CACHE_BYTES", "", "createEffect", "Landroidx/media3/effect/OverlayEffect;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "preFlight", "Lcom/vitrinevideo/engine/timeline/PreFlightReport;", "prepareSource", "Lcom/vitrinevideo/engine/graphics/TemporalSource;", "transition", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "decodeFrames", "", "", "Landroid/graphics/Bitmap;", "file", "Ljava/io/File;", "frameIndices", "", "fps", "width", "height", "centerCrop", "source", "toIntList", "", "Lorg/json/JSONArray;", "curveValue", "", "curve", "frame", "easing", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final OverlayEffect createEffect(RenderPlan plan, PreFlightReport preFlight) {
            Intrinsics.checkNotNullParameter(plan, "plan");
            Intrinsics.checkNotNullParameter(preFlight, "preFlight");
            List<TransitionSpec> transitions = plan.getTransitions();
            ArrayList arrayList = new ArrayList();
            for (Object obj : transitions) {
                if (SetsKt.setOf((Object[]) new String[]{VitrineTemporalFrameOverlay.TILE_GRID, VitrineTemporalFrameOverlay.MULTI_PANEL}).contains(((TransitionSpec) obj).getSourceFamily())) {
                    arrayList.add(obj);
                }
            }
            ArrayList arrayList2 = arrayList;
            List<TransitionSpec> transitions2 = plan.getTransitions();
            ArrayList arrayList3 = new ArrayList();
            for (Object obj2 : transitions2) {
                if (Intrinsics.areEqual(((TransitionSpec) obj2).getSourceFamily(), VitrineTemporalFrameOverlay.BACKGROUND_FADE)) {
                    arrayList3.add(obj2);
                }
            }
            ArrayList arrayList4 = arrayList3;
            DefaultConstructorMarker defaultConstructorMarker = null;
            if (arrayList2.isEmpty() && arrayList4.isEmpty()) {
                return null;
            }
            ArrayList arrayList5 = new ArrayList();
            try {
                Iterator it = arrayList2.iterator();
                while (it.hasNext()) {
                    arrayList5.add(VitrineTemporalFrameOverlay.INSTANCE.prepareSource(plan, preFlight, (TransitionSpec) it.next()));
                }
                return new OverlayEffect(CollectionsKt.listOf(new VitrineTemporalFrameOverlay(plan, arrayList5, arrayList4, defaultConstructorMarker)));
            } catch (Throwable th) {
                Iterator it2 = arrayList5.iterator();
                while (it2.hasNext()) {
                    ((TemporalSource) it2.next()).recycle();
                }
                throw th;
            }
        }

        private final TemporalSource prepareSource(RenderPlan plan, PreFlightReport preFlight, TransitionSpec transition) throws JSONException, IOException {
            List<Integer> intList;
            int i;
            Object next;
            int width;
            int height;
            Object next2;
            JSONObject jSONObject = new JSONObject(transition.getSourceParametersJson());
            String sourceFamily = transition.getSourceFamily();
            if (Intrinsics.areEqual(sourceFamily, VitrineTemporalFrameOverlay.TILE_GRID)) {
                JSONObject jSONObject2 = jSONObject.getJSONObject("grid");
                if (!Intrinsics.areEqual(jSONObject2.getString("tile_crop"), "cover") || !Intrinsics.areEqual(jSONObject2.getString("duplicate_audio"), "muted")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                JSONArray jSONArray = jSONObject2.getJSONArray("tile_time_offsets_frames");
                Intrinsics.checkNotNullExpressionValue(jSONArray, "getJSONArray(...)");
                intList = toIntList(jSONArray);
            } else if (Intrinsics.areEqual(sourceFamily, VitrineTemporalFrameOverlay.MULTI_PANEL)) {
                if (jSONObject.getInt("panel_count") != 5 || !Intrinsics.areEqual(jSONObject.getString("duplicate_audio"), "muted")) {
                    throw new IllegalArgumentException("Failed requirement.".toString());
                }
                JSONArray jSONArray2 = jSONObject.getJSONArray("panel_time_offsets_frames");
                Intrinsics.checkNotNullExpressionValue(jSONArray2, "getJSONArray(...)");
                intList = toIntList(jSONArray2);
            } else {
                throw new IllegalStateException(("Transition temporelle inconnue: " + transition.getSourceFamily()).toString());
            }
            if (Intrinsics.areEqual(transition.getSourceFamily(), VitrineTemporalFrameOverlay.TILE_GRID)) {
                i = jSONObject.getJSONObject("grid").getInt("columns") * jSONObject.getJSONObject("grid").getInt("rows");
            } else {
                i = jSONObject.getInt("panel_count");
            }
            if (intList.size() != i || transition.getDurationFrames() <= 0) {
                throw new IllegalArgumentException("Failed requirement.".toString());
            }
            Iterator<T> it = plan.getScenes().iterator();
            while (true) {
                if (!it.hasNext()) {
                    next = null;
                    break;
                }
                next = it.next();
                if (Intrinsics.areEqual(((SceneSpec) next).getId(), transition.getSourceScene())) {
                    break;
                }
            }
            SceneSpec sceneSpec = (SceneSpec) next;
            if (sceneSpec == null) {
                throw new IllegalStateException(("Scène source absente pour " + transition.getSourceFamily() + ": " + transition.getSourceScene()).toString());
            }
            ValidatedCapture validatedCapture = preFlight.getValidatedCaptures().get(sceneSpec.getId());
            if (validatedCapture == null) {
                throw new IllegalStateException(("Capture source absente pour " + transition.getSourceFamily() + ": " + sceneSpec.getId()).toString());
            }
            int durationFrames = transition.getDurationFrames();
            int[][] iArr = new int[durationFrames][];
            for (int i2 = 0; i2 < durationFrames; i2++) {
                int startFrame = transition.getStartFrame() + i2;
                Iterator<T> it2 = sceneSpec.getShots().iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        next2 = null;
                        break;
                    }
                    next2 = it2.next();
                    CutSegmentSpec cutSegmentSpec = (CutSegmentSpec) next2;
                    int outStartFrame = cutSegmentSpec.getOutStartFrame();
                    if (startFrame < cutSegmentSpec.getOutEndFrameExcluded() && outStartFrame <= startFrame) {
                        break;
                    }
                }
                CutSegmentSpec cutSegmentSpec2 = (CutSegmentSpec) next2;
                if (cutSegmentSpec2 == null) {
                    throw new IllegalStateException(("Aucun segment source pour " + sceneSpec.getId() + " à la frame " + startFrame).toString());
                }
                int sourceInFrame = (cutSegmentSpec2.getSourceInFrame() + startFrame) - cutSegmentSpec2.getOutStartFrame();
                int size = intList.size();
                int[] iArr2 = new int[size];
                for (int i3 = 0; i3 < size; i3++) {
                    iArr2[i3] = sourceInFrame + intList.get(i3).intValue();
                }
                iArr[i2] = iArr2;
            }
            ArrayList arrayList = new ArrayList();
            for (int[] iArr3 : iArr) {
                CollectionsKt.addAll(arrayList, ArraysKt.toList(iArr3));
            }
            SortedSet<Integer> sortedSet = CollectionsKt.toSortedSet(arrayList);
            if (Intrinsics.areEqual(transition.getSourceFamily(), VitrineTemporalFrameOverlay.TILE_GRID)) {
                JSONObject jSONObject3 = jSONObject.getJSONObject("grid");
                int width2 = (plan.getWidth() - (jSONObject3.getInt("gap_px") * (jSONObject3.getInt("columns") - 1))) / jSONObject3.getInt("columns");
                height = (plan.getHeight() - (jSONObject3.getInt("gap_px") * (jSONObject3.getInt("rows") - 1))) / jSONObject3.getInt("rows");
                width = width2;
            } else {
                width = plan.getWidth() / 2;
                height = plan.getHeight() / 2;
            }
            long size2 = sortedSet.size() * width * height * 4;
            if (size2 > VitrineTemporalFrameOverlay.MAX_CACHE_BYTES) {
                throw new IllegalArgumentException(("Cache frames décalées trop volumineux: " + (size2 / 1048576) + " MiB").toString());
            }
            int durationUs = (int) ((validatedCapture.getDurationUs() * plan.getFps()) / 1000000);
            for (Integer num : sortedSet) {
                if (num.intValue() < 0 || num.intValue() >= durationUs) {
                    throw new IllegalArgumentException(("Frame décalée hors capture " + sceneSpec.getId() + ": " + num + " / " + durationUs).toString());
                }
            }
            return new TemporalSource(transition, transition.getStartFrame() + transition.getDurationFrames(), jSONObject, sceneSpec.getId(), iArr, decodeFrames(validatedCapture.getFile(), sortedSet, plan.getFps(), width, height));
        }

        private final Map<Integer, Bitmap> decodeFrames(File file, Set<Integer> frameIndices, int fps, int width, int height) throws IOException {
            MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            try {
                mediaMetadataRetriever.setDataSource(file.getAbsolutePath());
                Iterator<T> it = frameIndices.iterator();
                while (it.hasNext()) {
                    int iIntValue = ((Number) it.next()).intValue();
                    Bitmap frameAtTime = mediaMetadataRetriever.getFrameAtTime((iIntValue * 1000000) / fps, 3);
                    if (frameAtTime == null) {
                        throw new IllegalStateException(("MediaMetadataRetriever n'a pas décodé la frame " + iIntValue + " de " + file.getName()).toString());
                    }
                    linkedHashMap.put(Integer.valueOf(iIntValue), VitrineTemporalFrameOverlay.INSTANCE.centerCrop(frameAtTime, width, height));
                    if (!frameAtTime.isRecycled()) {
                        frameAtTime.recycle();
                    }
                }
                mediaMetadataRetriever.release();
                return linkedHashMap;
            } finally {
            }
        }

        private final Bitmap centerCrop(Bitmap source, int width, int height) {
            Rect rect;
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
            double dMax = width / Math.max(1, height);
            if (source.getWidth() / Math.max(1, source.getHeight()) > dMax) {
                int iCoerceIn = RangesKt.coerceIn(MathKt.roundToInt(source.getHeight() * dMax), 1, source.getWidth());
                int width2 = (source.getWidth() - iCoerceIn) / 2;
                rect = new Rect(width2, 0, iCoerceIn + width2, source.getHeight());
            } else {
                int iCoerceIn2 = RangesKt.coerceIn(MathKt.roundToInt(source.getWidth() / dMax), 1, source.getHeight());
                int height2 = (source.getHeight() - iCoerceIn2) / 2;
                rect = new Rect(0, height2, source.getWidth(), iCoerceIn2 + height2);
            }
            new Canvas(bitmapCreateBitmap).drawBitmap(source, rect, new Rect(0, 0, width, height), new Paint(3));
            return bitmapCreateBitmap;
        }

        private final List<Integer> toIntList(JSONArray jSONArray) {
            IntRange intRangeUntil = RangesKt.until(0, jSONArray.length());
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
            Iterator<Integer> it = intRangeUntil.iterator();
            while (it.hasNext()) {
                arrayList.add(Integer.valueOf(jSONArray.getInt(((IntIterator) it).nextInt())));
            }
            return arrayList;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        public final double curveValue(JSONArray curve, int frame, String easing) throws JSONException {
            double dPow;
            double d;
            if (curve.length() == 0) {
                return AudioStats.AUDIO_AMPLITUDE_NONE;
            }
            JSONObject jSONObject = curve.getJSONObject(0);
            if (frame <= jSONObject.getInt("frame")) {
                return jSONObject.getDouble("value");
            }
            int length = curve.length();
            for (int i = 1; i < length; i++) {
                JSONObject jSONObject2 = curve.getJSONObject(i - 1);
                JSONObject jSONObject3 = curve.getJSONObject(i);
                int i2 = jSONObject2.getInt("frame");
                if (frame <= jSONObject3.getInt("frame")) {
                    double dCoerceIn = RangesKt.coerceIn((frame - i2) / Math.max(1, r10 - i2), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d);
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
    }
}
