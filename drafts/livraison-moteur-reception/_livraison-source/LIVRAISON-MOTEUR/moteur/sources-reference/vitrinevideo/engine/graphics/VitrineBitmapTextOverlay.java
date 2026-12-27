package com.vitrinevideo.engine.graphics;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import androidx.camera.video.AudioStats;
import androidx.core.view.ViewCompat;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.common.util.Size;
import androidx.media3.effect.BitmapOverlay;
import androidx.media3.effect.OverlayEffect;
import androidx.media3.effect.OverlaySettings;
import com.vitrinevideo.engine.graphics.TextTypefaceRequest;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.TextDecorationSpec;
import com.vitrinevideo.engine.interpreter.TextEntryAnim;
import com.vitrinevideo.engine.interpreter.TextMotionGroupSpec;
import com.vitrinevideo.engine.interpreter.TextOverlaySpec;
import com.vitrinevideo.engine.interpreter.TextStyleSpec;
import com.vitrinevideo.engine.interpreter.TextWindowSpec;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;

/* compiled from: VitrineOverlayEffect.kt */
@Metadata(d1 = {"\u0000Â\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010%\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\f\n\u0002\b\u0006\b\u0007\u0018\u0000 Y2\u00020\u0001:\u0003WXYBK\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\b\u0010\t\u001a\u0004\u0018\u00010\n\u0012\u0014\b\u0002\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\n0\u0007¢\u0006\u0004\b\f\u0010\rJ\u0018\u0010\u0014\u001a\u00020\b2\u0006\u0010\u0015\u001a\u00020\b2\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0010\u0010 \u001a\u00020\u00132\u0006\u0010!\u001a\u00020\"H\u0002J\"\u0010,\u001a\b\u0012\u0004\u0012\u00020+0*2\u0012\u0010-\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007H\u0002J\u001a\u0010.\u001a\u00020/2\u0012\u00100\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007J\b\u00101\u001a\u00020/H\u0002J\u0010\u0010F\u001a\u00020/2\u0006\u0010G\u001a\u00020HH\u0016J\u0010\u0010I\u001a\u00020@2\u0006\u0010J\u001a\u00020(H\u0016J\u0010\u0010K\u001a\u0002052\u0006\u0010J\u001a\u00020(H\u0016J\u0018\u0010L\u001a\u00020/2\u0006\u0010M\u001a\u00020+2\u0006\u0010N\u001a\u00020\u0017H\u0002J\u0018\u0010O\u001a\u00020/2\u0006\u0010!\u001a\u00020\"2\u0006\u0010P\u001a\u00020QH\u0002J\u0018\u0010R\u001a\u00020<2\u0006\u0010S\u001a\u00020T2\u0006\u0010U\u001a\u00020QH\u0002J\b\u0010V\u001a\u00020/H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\n0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00130\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u001e\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00130\u001fX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010#\u001a\u0016\u0012\u0012\u0012\u0010\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\b\u0018\u00010\u00070$X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020(X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010)\u001a\b\u0012\u0004\u0012\u00020+0*X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00103\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u000205X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00106\u001a\u000207X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00108\u001a\u000205X\u0082\u0004¢\u0006\u0002\n\u0000R*\u00109\u001a\u001e\u0012\u0004\u0012\u00020;\u0012\u0004\u0012\u00020<0:j\u000e\u0012\u0004\u0012\u00020;\u0012\u0004\u0012\u00020<`=X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010>\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010?\u001a\u00020@8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\bC\u0010D\u001a\u0004\bA\u0010BR\u000e\u0010E\u001a\u00020@X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006Z"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay;", "Landroidx/media3/effect/BitmapOverlay;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "spec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "responses", "", "", "fontFile", "Ljava/io/File;", "fontFiles", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;Ljava/util/Map;Ljava/io/File;Ljava/util/Map;)V", "timeline", "Lcom/vitrinevideo/engine/timeline/TimelineEngine;", "typefaceRequest", "Lcom/vitrinevideo/engine/graphics/TextTypefaceRequest;", "typeface", "Landroid/graphics/Typeface;", "weightKey", "path", "weight", "", "typefacesByPath", "fillPaint", "Landroid/graphics/Paint;", "strokePaint", "blitPaint", "decorationPaint", "systemTypefaces", "", "typefaceFor", "window", "Lcom/vitrinevideo/engine/interpreter/TextWindowSpec;", "pendingResponses", "Ljava/util/concurrent/atomic/AtomicReference;", "overlayVersion", "Ljava/util/concurrent/atomic/AtomicLong;", "appliedVersion", "", "resolvedWindows", "", "Lcom/vitrinevideo/engine/graphics/ResolvedTextWindow;", "layoutAllWindows", "resp", "updateResponses", "", "newResponses", "syncPendingResponsesOnGlThread", "bandTopPx", "bandHeightPx", "bandBitmap", "Landroid/graphics/Bitmap;", "bandCanvas", "Landroid/graphics/Canvas;", "emptyBitmap", "glyphCache", "Ljava/util/HashMap;", "Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay$GlyphCacheKey;", "Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay$CachedGlyph;", "Lkotlin/collections/HashMap;", "lastRenderedKey", "activeOverlaySettings", "Landroidx/media3/effect/OverlaySettings;", "getActiveOverlaySettings", "()Landroidx/media3/effect/OverlaySettings;", "activeOverlaySettings$delegate", "Lkotlin/Lazy;", "hiddenOverlaySettings", "configure", "videoSize", "Landroidx/media3/common/util/Size;", "getOverlaySettings", "presentationTimeUs", "getBitmap", "drawResolvedWindow", "rw", "frame", "drawT4Window", "alpha", "", "getOrCreateGlyph", "ch", "", "fontSizePx", "release", "GlyphCacheKey", "CachedGlyph", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineBitmapTextOverlay extends BitmapOverlay {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* renamed from: activeOverlaySettings$delegate, reason: from kotlin metadata */
    private final Lazy activeOverlaySettings;
    private long appliedVersion;
    private Bitmap bandBitmap;
    private Canvas bandCanvas;
    private final int bandHeightPx;
    private final int bandTopPx;
    private final Paint blitPaint;
    private final Paint decorationPaint;
    private final Bitmap emptyBitmap;
    private final Paint fillPaint;
    private final File fontFile;
    private final Map<String, File> fontFiles;
    private final HashMap<GlyphCacheKey, CachedGlyph> glyphCache;
    private final OverlaySettings hiddenOverlaySettings;
    private String lastRenderedKey;
    private final AtomicLong overlayVersion;
    private final AtomicReference<Map<String, String>> pendingResponses;
    private final RenderPlan plan;
    private volatile List<ResolvedTextWindow> resolvedWindows;
    private final Map<String, String> responses;
    private final TextOverlaySpec spec;
    private final Paint strokePaint;
    private final Map<String, Typeface> systemTypefaces;
    private final TimelineEngine timeline;
    private final Typeface typeface;
    private final TextTypefaceRequest typefaceRequest;
    private final Map<String, Typeface> typefacesByPath;

    /* JADX INFO: Access modifiers changed from: private */
    public static final String drawT4Window$lambda$43(String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return it;
    }

    public /* synthetic */ VitrineBitmapTextOverlay(RenderPlan renderPlan, TextOverlaySpec textOverlaySpec, Map map, File file, Map map2, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(renderPlan, textOverlaySpec, map, file, (i & 16) != 0 ? MapsKt.emptyMap() : map2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public VitrineBitmapTextOverlay(RenderPlan plan, TextOverlaySpec spec, Map<String, String> responses, File file, Map<String, ? extends File> fontFiles) {
        float lineSpacingPx;
        Object objM792constructorimpl;
        Object objM792constructorimpl2;
        Intrinsics.checkNotNullParameter(plan, "plan");
        Intrinsics.checkNotNullParameter(spec, "spec");
        Intrinsics.checkNotNullParameter(responses, "responses");
        Intrinsics.checkNotNullParameter(fontFiles, "fontFiles");
        this.plan = plan;
        this.spec = spec;
        this.responses = responses;
        this.fontFile = file;
        this.fontFiles = fontFiles;
        this.timeline = new TimelineEngine(plan);
        TextTypefaceRequest textTypefaceRequestFrom$default = TextTypefaceRequest.Companion.from$default(TextTypefaceRequest.INSTANCE, spec, file != null && file.exists() && file.length() > 0, 0, 4, null);
        this.typefaceRequest = textTypefaceRequestFrom$default;
        this.typeface = EngineTypefaceFactory.INSTANCE.create(textTypefaceRequestFrom$default, file);
        List<TextWindowSpec> windows = this.spec.getWindows();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(windows, 10));
        Iterator<T> it = windows.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(((TextWindowSpec) it.next()).getDeclaredWeight()));
        }
        List listPlus = CollectionsKt.plus((Collection<? extends Integer>) arrayList, Integer.valueOf(this.spec.getFontWeight()));
        ArrayList arrayList2 = new ArrayList();
        for (Object obj : listPlus) {
            int iIntValue = ((Number) obj).intValue();
            if (100 <= iIntValue && iIntValue < 901) {
                arrayList2.add(obj);
            }
        }
        List listDistinct = CollectionsKt.distinct(arrayList2);
        Map<String, File> map = this.fontFiles;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (Map.Entry<String, File> entry : map.entrySet()) {
            File value = entry.getValue();
            if (value.exists() && value.length() > 0) {
                linkedHashMap.put(entry.getKey(), entry.getValue());
            }
        }
        LinkedHashMap linkedHashMap2 = linkedHashMap;
        ArrayList arrayList3 = new ArrayList();
        for (Map.Entry entry2 : linkedHashMap2.entrySet()) {
            String str = (String) entry2.getKey();
            File file2 = (File) entry2.getValue();
            try {
                Result.Companion companion = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(TuplesKt.to(str, EngineTypefaceFactory.INSTANCE.create(TextTypefaceRequest.copy$default(this.typefaceRequest, str, null, 0, false, null, false, 62, null), file2)));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl2 = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            Pair pair = (Pair) (Result.m798isFailureimpl(objM792constructorimpl2) ? null : objM792constructorimpl2);
            if (pair != null) {
                arrayList3.add(pair);
            }
        }
        Map map2 = MapsKt.toMap(arrayList3);
        ArrayList arrayList4 = new ArrayList();
        for (Map.Entry entry3 : linkedHashMap2.entrySet()) {
            String str2 = (String) entry3.getKey();
            File file3 = (File) entry3.getValue();
            ArrayList arrayList5 = new ArrayList();
            for (Object obj2 : listDistinct) {
                if (((Number) obj2).intValue() != this.spec.getFontWeight()) {
                    arrayList5.add(obj2);
                }
            }
            ArrayList arrayList6 = new ArrayList();
            Iterator it2 = arrayList5.iterator();
            while (it2.hasNext()) {
                int iIntValue2 = ((Number) it2.next()).intValue();
                try {
                    Result.Companion companion3 = Result.INSTANCE;
                    objM792constructorimpl = Result.m792constructorimpl(TuplesKt.to(weightKey(str2, iIntValue2), EngineTypefaceFactory.INSTANCE.create(TextTypefaceRequest.copy$default(this.typefaceRequest, str2, null, iIntValue2, false, null, false, 58, null), file3)));
                } catch (Throwable th2) {
                    Result.Companion companion4 = Result.INSTANCE;
                    objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th2));
                }
                Pair pair2 = (Pair) (Result.m798isFailureimpl(objM792constructorimpl) ? null : objM792constructorimpl);
                if (pair2 != null) {
                    arrayList6.add(pair2);
                }
            }
            CollectionsKt.addAll(arrayList4, arrayList6);
        }
        this.typefacesByPath = MapsKt.plus(map2, MapsKt.toMap(arrayList4));
        Paint paint = new Paint(1);
        paint.setTypeface(this.typeface);
        Companion companion5 = INSTANCE;
        paint.setColor(companion5.parseColor(this.spec.getColorHex(), -1));
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setShadowLayer((float) this.spec.getRelief().getShadowBlurPx(), (float) this.spec.getRelief().getShadowDxPx(), (float) this.spec.getRelief().getShadowDyPx(), companion5.parseColor(this.spec.getRelief().getShadowColorRgba(), Color.argb(153, 0, 0, 0)));
        this.fillPaint = paint;
        Paint paint2 = new Paint(1);
        paint2.setTypeface(this.typeface);
        paint2.setColor(companion5.parseColor(this.spec.getRelief().getStrokeColorRgba(), Color.argb(204, 0, 0, 0)));
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth((float) this.spec.getRelief().getStrokeWidthPx());
        paint2.setStrokeJoin(Paint.Join.ROUND);
        paint2.setTextAlign(Paint.Align.LEFT);
        this.strokePaint = paint2;
        this.blitPaint = new Paint(3);
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.FILL);
        this.decorationPaint = paint3;
        this.systemTypefaces = new LinkedHashMap();
        this.pendingResponses = new AtomicReference<>(null);
        this.overlayVersion = new AtomicLong(0L);
        this.resolvedWindows = layoutAllWindows(this.responses);
        int iCoerceIn = RangesKt.coerceIn(this.spec.getExportBand().getTopPx(), 0, Math.max(0, this.plan.getHeight() - 1));
        int iCoerceIn2 = RangesKt.coerceIn(this.spec.getExportBand().getTopPx() + this.spec.getExportBand().getHeightPx(), iCoerceIn + 1, this.plan.getHeight());
        for (ResolvedTextWindow resolvedTextWindow : this.resolvedWindows) {
            float fontSizePx = resolvedTextWindow.getFontSizePx();
            if (resolvedTextWindow.getSpec().getOverrideStyle() != null) {
                lineSpacingPx = (float) resolvedTextWindow.getSpec().getOverrideStyle().getLineSpacingPx();
            } else {
                lineSpacingPx = ((float) this.spec.getDefaultStyle().getLineSpacingPx()) * (fontSizePx / ((float) this.spec.getDefaultStyle().getFontSizePx()));
            }
            int baseY = (int) (resolvedTextWindow.getBaseY() - (1.4f * fontSizePx));
            int baseY2 = (int) (resolvedTextWindow.getBaseY() + (Math.max(0, resolvedTextWindow.getLines().size() - 1) * lineSpacingPx) + (fontSizePx * 0.6f));
            iCoerceIn = Math.min(iCoerceIn, baseY);
            iCoerceIn2 = Math.max(iCoerceIn2, baseY2);
        }
        int iCoerceIn3 = RangesKt.coerceIn(iCoerceIn, 0, Math.max(0, this.plan.getHeight() - 1));
        this.bandTopPx = iCoerceIn3;
        int iCoerceIn4 = RangesKt.coerceIn(iCoerceIn2 - iCoerceIn3, 1, this.plan.getHeight() - iCoerceIn3);
        this.bandHeightPx = iCoerceIn4;
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(this.plan.getWidth(), iCoerceIn4, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
        this.bandBitmap = bitmapCreateBitmap;
        this.bandCanvas = new Canvas(this.bandBitmap);
        Bitmap bitmapCreateBitmap2 = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap2, "createBitmap(...)");
        this.emptyBitmap = bitmapCreateBitmap2;
        this.glyphCache = new HashMap<>(64);
        this.activeOverlaySettings = LazyKt.lazy(new Function0() { // from class: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay$$ExternalSyntheticLambda4
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return VitrineBitmapTextOverlay.activeOverlaySettings_delegate$lambda$18(this.f$0);
            }
        });
        OverlaySettings overlaySettingsBuild = new OverlaySettings.Builder().setAlphaScale(0.0f).build();
        Intrinsics.checkNotNullExpressionValue(overlaySettingsBuild, "build(...)");
        this.hiddenOverlaySettings = overlaySettingsBuild;
    }

    /* compiled from: VitrineOverlayEffect.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\f\n\u0000\n\u0002\u0010\b\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005¢\u0006\u0004\b\u0007\u0010\bJ\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0005HÆ\u0003J'\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0005HÖ\u0001J\t\u0010\u0016\u001a\u00020\u0017HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\f¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay$GlyphCacheKey;", "", "ch", "", "fontSizeTenths", "", "trackingHundredthsPx", "<init>", "(CII)V", "getCh", "()C", "getFontSizeTenths", "()I", "getTrackingHundredthsPx", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final /* data */ class GlyphCacheKey {
        private final char ch;
        private final int fontSizeTenths;
        private final int trackingHundredthsPx;

        public static /* synthetic */ GlyphCacheKey copy$default(GlyphCacheKey glyphCacheKey, char c, int i, int i2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                c = glyphCacheKey.ch;
            }
            if ((i3 & 2) != 0) {
                i = glyphCacheKey.fontSizeTenths;
            }
            if ((i3 & 4) != 0) {
                i2 = glyphCacheKey.trackingHundredthsPx;
            }
            return glyphCacheKey.copy(c, i, i2);
        }

        /* renamed from: component1, reason: from getter */
        public final char getCh() {
            return this.ch;
        }

        /* renamed from: component2, reason: from getter */
        public final int getFontSizeTenths() {
            return this.fontSizeTenths;
        }

        /* renamed from: component3, reason: from getter */
        public final int getTrackingHundredthsPx() {
            return this.trackingHundredthsPx;
        }

        public final GlyphCacheKey copy(char ch, int fontSizeTenths, int trackingHundredthsPx) {
            return new GlyphCacheKey(ch, fontSizeTenths, trackingHundredthsPx);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof GlyphCacheKey)) {
                return false;
            }
            GlyphCacheKey glyphCacheKey = (GlyphCacheKey) other;
            return this.ch == glyphCacheKey.ch && this.fontSizeTenths == glyphCacheKey.fontSizeTenths && this.trackingHundredthsPx == glyphCacheKey.trackingHundredthsPx;
        }

        public int hashCode() {
            return (((this.ch * 31) + this.fontSizeTenths) * 31) + this.trackingHundredthsPx;
        }

        public String toString() {
            return "GlyphCacheKey(ch=" + this.ch + ", fontSizeTenths=" + this.fontSizeTenths + ", trackingHundredthsPx=" + this.trackingHundredthsPx + ")";
        }

        public GlyphCacheKey(char c, int i, int i2) {
            this.ch = c;
            this.fontSizeTenths = i;
            this.trackingHundredthsPx = i2;
        }

        public final char getCh() {
            return this.ch;
        }

        public final int getFontSizeTenths() {
            return this.fontSizeTenths;
        }

        public final int getTrackingHundredthsPx() {
            return this.trackingHundredthsPx;
        }
    }

    /* compiled from: VitrineOverlayEffect.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B'\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005¢\u0006\u0004\b\b\u0010\tJ\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0005HÆ\u0003J1\u0010\u0014\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0018\u001a\u00020\u0019HÖ\u0001J\t\u0010\u001a\u001a\u00020\u001bHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\rR\u0011\u0010\u0007\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\r¨\u0006\u001c"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay$CachedGlyph;", "", "bitmap", "Landroid/graphics/Bitmap;", "advancePx", "", "padLeftPx", "baselineInBmpY", "<init>", "(Landroid/graphics/Bitmap;FFF)V", "getBitmap", "()Landroid/graphics/Bitmap;", "getAdvancePx", "()F", "getPadLeftPx", "getBaselineInBmpY", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    private static final /* data */ class CachedGlyph {
        private final float advancePx;
        private final float baselineInBmpY;
        private final Bitmap bitmap;
        private final float padLeftPx;

        public static /* synthetic */ CachedGlyph copy$default(CachedGlyph cachedGlyph, Bitmap bitmap, float f, float f2, float f3, int i, Object obj) {
            if ((i & 1) != 0) {
                bitmap = cachedGlyph.bitmap;
            }
            if ((i & 2) != 0) {
                f = cachedGlyph.advancePx;
            }
            if ((i & 4) != 0) {
                f2 = cachedGlyph.padLeftPx;
            }
            if ((i & 8) != 0) {
                f3 = cachedGlyph.baselineInBmpY;
            }
            return cachedGlyph.copy(bitmap, f, f2, f3);
        }

        /* renamed from: component1, reason: from getter */
        public final Bitmap getBitmap() {
            return this.bitmap;
        }

        /* renamed from: component2, reason: from getter */
        public final float getAdvancePx() {
            return this.advancePx;
        }

        /* renamed from: component3, reason: from getter */
        public final float getPadLeftPx() {
            return this.padLeftPx;
        }

        /* renamed from: component4, reason: from getter */
        public final float getBaselineInBmpY() {
            return this.baselineInBmpY;
        }

        public final CachedGlyph copy(Bitmap bitmap, float advancePx, float padLeftPx, float baselineInBmpY) {
            Intrinsics.checkNotNullParameter(bitmap, "bitmap");
            return new CachedGlyph(bitmap, advancePx, padLeftPx, baselineInBmpY);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CachedGlyph)) {
                return false;
            }
            CachedGlyph cachedGlyph = (CachedGlyph) other;
            return Intrinsics.areEqual(this.bitmap, cachedGlyph.bitmap) && Float.compare(this.advancePx, cachedGlyph.advancePx) == 0 && Float.compare(this.padLeftPx, cachedGlyph.padLeftPx) == 0 && Float.compare(this.baselineInBmpY, cachedGlyph.baselineInBmpY) == 0;
        }

        public int hashCode() {
            return (((((this.bitmap.hashCode() * 31) + Float.floatToIntBits(this.advancePx)) * 31) + Float.floatToIntBits(this.padLeftPx)) * 31) + Float.floatToIntBits(this.baselineInBmpY);
        }

        public String toString() {
            return "CachedGlyph(bitmap=" + this.bitmap + ", advancePx=" + this.advancePx + ", padLeftPx=" + this.padLeftPx + ", baselineInBmpY=" + this.baselineInBmpY + ")";
        }

        public CachedGlyph(Bitmap bitmap, float f, float f2, float f3) {
            Intrinsics.checkNotNullParameter(bitmap, "bitmap");
            this.bitmap = bitmap;
            this.advancePx = f;
            this.padLeftPx = f2;
            this.baselineInBmpY = f3;
        }

        public final Bitmap getBitmap() {
            return this.bitmap;
        }

        public final float getAdvancePx() {
            return this.advancePx;
        }

        public final float getPadLeftPx() {
            return this.padLeftPx;
        }

        public final float getBaselineInBmpY() {
            return this.baselineInBmpY;
        }
    }

    private final String weightKey(String path, int weight) {
        if (100 > weight || weight >= 901) {
            return path;
        }
        return path + "@" + weight;
    }

    private final Typeface typefaceFor(TextWindowSpec window) {
        String fontFamilyOverride = window.getFontFamilyOverride();
        String str = fontFamilyOverride;
        if (str != null && !StringsKt.isBlank(str)) {
            Map<String, Typeface> map = this.systemTypefaces;
            Locale ROOT = Locale.ROOT;
            Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
            String lowerCase = fontFamilyOverride.toLowerCase(ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            Typeface typefaceCreate = map.get(lowerCase);
            if (typefaceCreate == null) {
                typefaceCreate = Typeface.create(fontFamilyOverride, 0);
                Intrinsics.checkNotNullExpressionValue(typefaceCreate, "create(...)");
                map.put(lowerCase, typefaceCreate);
            }
            return typefaceCreate;
        }
        int declaredWeight = window.getDeclaredWeight();
        String fontRelativePath = window.getFontRelativePath();
        if (fontRelativePath != null) {
            Typeface typeface = this.typefacesByPath.get(weightKey(fontRelativePath, declaredWeight));
            if (typeface == null) {
                typeface = this.typefacesByPath.get(fontRelativePath);
            }
            if (typeface != null) {
                return typeface;
            }
        }
        return this.typeface;
    }

    private final List<ResolvedTextWindow> layoutAllWindows(Map<String, String> resp) {
        List<TextWindowSpec> windows = this.spec.getWindows();
        ArrayList arrayList = new ArrayList();
        for (final TextWindowSpec textWindowSpecCopy$default : windows) {
            Typeface typefaceTypefaceFor = typefaceFor(textWindowSpecCopy$default);
            String strResolveFieldText = TextFieldResolver.INSTANCE.resolveFieldText(textWindowSpecCopy$default, this.spec, resp);
            String fallbackFontRelativePath = textWindowSpecCopy$default.getFallbackFontRelativePath();
            Typeface typeface = fallbackFontRelativePath != null ? this.typefacesByPath.get(fallbackFontRelativePath) : null;
            Paint paint = this.fillPaint;
            if (typeface != null && strResolveFieldText.length() > 0 && !this.fillPaint.hasGlyph(strResolveFieldText)) {
                typefaceTypefaceFor = typeface;
            }
            paint.setTypeface(typefaceTypefaceFor);
            if (typeface != null && Intrinsics.areEqual(this.fillPaint.getTypeface(), typeface)) {
                textWindowSpecCopy$default = TextWindowSpec.copy$default(textWindowSpecCopy$default, 0, 0, null, null, null, 0, null, false, null, null, null, null, textWindowSpecCopy$default.getFallbackFontRelativePath(), null, null, null, null, null, null, false, false, 0, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, null, null, null, null, null, null, null, null, null, null, null, false, null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, -4097, 2047, null);
            }
            ResolvedTextWindow resolvedTextWindowLayoutWindow = TextFieldResolver.INSTANCE.layoutWindow(textWindowSpecCopy$default, this.spec, resp, new Function2() { // from class: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay$$ExternalSyntheticLambda6
                @Override // kotlin.jvm.functions.Function2
                public final Object invoke(Object obj, Object obj2) {
                    return Float.valueOf(VitrineBitmapTextOverlay.layoutAllWindows$lambda$17$lambda$16(this.f$0, textWindowSpecCopy$default, (String) obj, ((Float) obj2).floatValue()));
                }
            });
            if (resolvedTextWindowLayoutWindow != null) {
                arrayList.add(resolvedTextWindowLayoutWindow);
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final float layoutAllWindows$lambda$17$lambda$16(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, TextWindowSpec textWindowSpec, String txt, float f) {
        Intrinsics.checkNotNullParameter(txt, "txt");
        vitrineBitmapTextOverlay.fillPaint.setTextSize(f);
        vitrineBitmapTextOverlay.fillPaint.setLetterSpacing(f > 0.0f ? (float) (textWindowSpec.getTrackingPx() / f) : 0.0f);
        return vitrineBitmapTextOverlay.fillPaint.measureText(txt);
    }

    public final void updateResponses(Map<String, String> newResponses) {
        Intrinsics.checkNotNullParameter(newResponses, "newResponses");
        this.pendingResponses.set(new HashMap(newResponses));
        this.overlayVersion.incrementAndGet();
    }

    private final void syncPendingResponsesOnGlThread() {
        long j = this.overlayVersion.get();
        if (j != this.appliedVersion) {
            Map<String, String> andSet = this.pendingResponses.getAndSet(null);
            if (andSet != null) {
                this.resolvedWindows = layoutAllWindows(andSet);
                this.lastRenderedKey = null;
            }
            this.appliedVersion = j;
        }
    }

    private final OverlaySettings getActiveOverlaySettings() {
        return (OverlaySettings) this.activeOverlaySettings.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final OverlaySettings activeOverlaySettings_delegate$lambda$18(VitrineBitmapTextOverlay vitrineBitmapTextOverlay) {
        OverlaySettings overlaySettingsBuild = new OverlaySettings.Builder().setAlphaScale(1.0f).setOverlayFrameAnchor(0.0f, 1.0f).setBackgroundFrameAnchor(0.0f, 1.0f - ((vitrineBitmapTextOverlay.bandTopPx * 2.0f) / vitrineBitmapTextOverlay.plan.getHeight())).build();
        Intrinsics.checkNotNullExpressionValue(overlaySettingsBuild, "build(...)");
        return overlaySettingsBuild;
    }

    @Override // androidx.media3.effect.TextureOverlay
    public void configure(Size videoSize) {
        Intrinsics.checkNotNullParameter(videoSize, "videoSize");
        super.configure(videoSize);
        if (this.bandBitmap.getWidth() == videoSize.getWidth() && this.bandBitmap.getHeight() == this.bandHeightPx) {
            return;
        }
        this.bandBitmap.recycle();
        this.bandBitmap = Bitmap.createBitmap(videoSize.getWidth(), this.bandHeightPx, Bitmap.Config.ARGB_8888);
        this.bandCanvas = new Canvas(this.bandBitmap);
        this.lastRenderedKey = null;
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x0060  */
    @Override // androidx.media3.effect.TextureOverlay
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public androidx.media3.effect.OverlaySettings getOverlaySettings(long r3) {
        /*
            r2 = this;
            r2.syncPendingResponsesOnGlThread()
            com.vitrinevideo.engine.timeline.TimelineEngine r0 = r2.timeline
            int r3 = r0.usToFrame(r3)
            java.util.List<com.vitrinevideo.engine.graphics.ResolvedTextWindow> r4 = r2.resolvedWindows
            java.lang.Iterable r4 = (java.lang.Iterable) r4
            boolean r0 = r4 instanceof java.util.Collection
            if (r0 == 0) goto L1b
            r0 = r4
            java.util.Collection r0 = (java.util.Collection) r0
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L1b
            goto L40
        L1b:
            java.util.Iterator r4 = r4.iterator()
        L1f:
            boolean r0 = r4.hasNext()
            if (r0 == 0) goto L40
            java.lang.Object r0 = r4.next()
            com.vitrinevideo.engine.graphics.ResolvedTextWindow r0 = (com.vitrinevideo.engine.graphics.ResolvedTextWindow) r0
            com.vitrinevideo.engine.interpreter.TextWindowSpec r1 = r0.getSpec()
            int r1 = r1.getStartFrame()
            com.vitrinevideo.engine.interpreter.TextWindowSpec r0 = r0.getSpec()
            int r0 = r0.getEndFrameExcluded()
            if (r3 >= r0) goto L1f
            if (r1 > r3) goto L1f
            goto L72
        L40:
            com.vitrinevideo.engine.interpreter.TextOverlaySpec r4 = r2.spec
            java.util.List r4 = r4.getDecorations()
            java.lang.Iterable r4 = (java.lang.Iterable) r4
            boolean r0 = r4 instanceof java.util.Collection
            if (r0 == 0) goto L56
            r0 = r4
            java.util.Collection r0 = (java.util.Collection) r0
            boolean r0 = r0.isEmpty()
            if (r0 == 0) goto L56
            goto L77
        L56:
            java.util.Iterator r4 = r4.iterator()
        L5a:
            boolean r0 = r4.hasNext()
            if (r0 == 0) goto L77
            java.lang.Object r0 = r4.next()
            com.vitrinevideo.engine.interpreter.TextDecorationSpec r0 = (com.vitrinevideo.engine.interpreter.TextDecorationSpec) r0
            int r1 = r0.getStartFrame()
            int r0 = r0.getEndFrameExcluded()
            if (r3 >= r0) goto L5a
            if (r1 > r3) goto L5a
        L72:
            androidx.media3.effect.OverlaySettings r3 = r2.getActiveOverlaySettings()
            goto L79
        L77:
            androidx.media3.effect.OverlaySettings r3 = r2.hiddenOverlaySettings
        L79:
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay.getOverlaySettings(long):androidx.media3.effect.OverlaySettings");
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00c1  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x00cb  */
    @Override // androidx.media3.effect.BitmapOverlay
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public android.graphics.Bitmap getBitmap(long r28) {
        /*
            Method dump skipped, instructions count: 657
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay.getBitmap(long):android.graphics.Bitmap");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence getBitmap$lambda$29(ResolvedTextWindow it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return it.getSpec().getFieldKey();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence getBitmap$lambda$30(TextDecorationSpec it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return it.getId();
    }

    private final void drawResolvedWindow(ResolvedTextWindow rw, int frame) {
        TextMotionGroupSpec textMotionGroupSpec;
        float lineSpacingPx;
        String str;
        int i;
        Typeface typeface;
        int i2;
        int i3;
        float fontSizePx;
        float fMeasureText;
        int i4;
        float f;
        float trackingPx;
        float fMeasureText2;
        float f2;
        float width;
        int i5;
        float f3;
        float f4;
        TextWindowSpec textWindowSpec;
        float f5;
        int i6;
        char c;
        char c2;
        float f6;
        int i7;
        int i8;
        Typeface typeface2;
        String str2;
        float f7;
        float f8;
        float f9;
        float trackingPx2;
        Object next;
        TextWindowSpec spec = rw.getSpec();
        String motionGroupId = spec.getMotionGroupId();
        if (StringsKt.isBlank(motionGroupId)) {
            motionGroupId = null;
        }
        if (motionGroupId != null) {
            Iterator<T> it = this.spec.getMotionGroups().iterator();
            while (true) {
                if (it.hasNext()) {
                    next = it.next();
                    if (Intrinsics.areEqual(((TextMotionGroupSpec) next).getId(), motionGroupId)) {
                        break;
                    }
                } else {
                    next = null;
                    break;
                }
            }
            textMotionGroupSpec = (TextMotionGroupSpec) next;
        } else {
            textMotionGroupSpec = null;
        }
        TextMotionFrame textMotionFrameEvaluate = textMotionGroupSpec != null ? TextMotionEvaluator.INSTANCE.evaluate(textMotionGroupSpec, frame, this.bandBitmap.getWidth(), this.plan.getTotalFrames()) : null;
        if (textMotionGroupSpec == null || textMotionFrameEvaluate != null) {
            float opacity = textMotionFrameEvaluate != null ? textMotionFrameEvaluate.getOpacity() : WaveCurveEvaluator.INSTANCE.evaluateLineAlpha(spec, this.spec, frame);
            if (opacity <= 0.001f) {
                return;
            }
            float fontSizePx2 = rw.getFontSizePx();
            Typeface typefaceTypefaceFor = typefaceFor(spec);
            this.fillPaint.setTypeface(typefaceTypefaceFor);
            this.strokePaint.setTypeface(typefaceTypefaceFor);
            this.fillPaint.setTextSize(fontSizePx2);
            this.strokePaint.setTextSize(fontSizePx2);
            float trackingPx3 = fontSizePx2 > 0.0f ? (float) (spec.getTrackingPx() / fontSizePx2) : 0.0f;
            this.fillPaint.setLetterSpacing(trackingPx3);
            this.strokePaint.setLetterSpacing(trackingPx3);
            Companion companion = INSTANCE;
            String inkColorHex = spec.getInkColorHex();
            if (inkColorHex == null) {
                inkColorHex = this.spec.getColorHex();
            }
            int color = companion.parseColor(inkColorHex, -1);
            String reliefColorHex = spec.getReliefColorHex();
            if (reliefColorHex == null) {
                reliefColorHex = this.spec.getRelief().getStrokeColorRgba();
            }
            int color2 = companion.parseColor(reliefColorHex, ViewCompat.MEASURED_STATE_MASK);
            this.fillPaint.setColor(color);
            this.strokePaint.setColor(color2);
            Paint paint = this.fillPaint;
            TextMotionFrame textMotionFrame = textMotionFrameEvaluate;
            float shadowBlurPx = (float) this.spec.getRelief().getShadowBlurPx();
            float shadowDxPx = (float) this.spec.getRelief().getShadowDxPx();
            float f10 = fontSizePx2;
            float shadowDyPx = (float) this.spec.getRelief().getShadowDyPx();
            String reliefColorHex2 = spec.getReliefColorHex();
            if (reliefColorHex2 == null) {
                reliefColorHex2 = this.spec.getRelief().getShadowColorRgba();
            }
            paint.setShadowLayer(shadowBlurPx, shadowDxPx, shadowDyPx, companion.parseColor(reliefColorHex2, ViewCompat.MEASURED_STATE_MASK));
            int iAlpha = Color.alpha(color);
            int iAlpha2 = Color.alpha(color2);
            boolean z = false;
            float fCoerceIn = 1.0f - RangesKt.coerceIn(RangesKt.coerceAtLeast(frame - spec.getStartFrame(), 0) / Math.max(1, spec.getEnterFrames() != null ? r2.intValue() : 1), 0.0f, 1.0f);
            float f11 = 1.0f - ((fCoerceIn * fCoerceIn) * fCoerceIn);
            float f12 = spec.getEntryAnim() == TextEntryAnim.VAGUE_REVEAL ? (-14.0f) * (1.0f - f11) : 0.0f;
            float f13 = spec.getEntryAnim() == TextEntryAnim.LEVER ? 28.0f * (1.0f - f11) : 0.0f;
            if (spec.getTextKind() != null && (spec.getWhiteTextTemplate() != null || spec.getAccentTextTemplate() != null)) {
                drawT4Window(spec, opacity);
                return;
            }
            if (rw.getSpec().getOverrideStyle() != null) {
                lineSpacingPx = (float) rw.getSpec().getOverrideStyle().getLineSpacingPx();
            } else {
                lineSpacingPx = ((float) this.spec.getDefaultStyle().getLineSpacingPx()) * (f10 / ((float) this.spec.getDefaultStyle().getFontSizePx()));
            }
            float f14 = lineSpacingPx;
            int iSave = this.bandCanvas.save();
            if (textMotionFrame != null) {
                this.bandCanvas.clipRect(0.0f, 0.0f, textMotionFrame.getRevealWidthPx(), this.bandBitmap.getHeight());
                this.bandCanvas.translate(0.0f, textMotionFrame.getRiseOffsetPx());
            }
            float fMax = Math.max(0, rw.getLines().size() - 2) / 2.0f;
            int i9 = 0;
            int i10 = 0;
            for (Object obj : rw.getLines()) {
                int i11 = i10 + 1;
                if (i10 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String str3 = (String) obj;
                float baseY = (rw.getBaseY() - this.bandTopPx) + ((i10 - fMax) * f14) + f13 + ((!Intrinsics.areEqual(spec.getFieldKey(), "prix") || textMotionFrame == null) ? 0.0f : textMotionFrame.getPriceSettleOffsetPx());
                String appendCurrencyWhenAbsent = spec.getAppendCurrencyWhenAbsent();
                if (appendCurrencyWhenAbsent == null) {
                    str = null;
                    appendCurrencyWhenAbsent = str;
                } else if (!Intrinsics.areEqual(spec.getFieldKey(), "prix") || spec.getPriceCurrencyFontRelativePath() == null) {
                    str = null;
                    appendCurrencyWhenAbsent = str;
                } else {
                    str = null;
                    if (!StringsKt.endsWith$default(str3, appendCurrencyWhenAbsent, z, 2, (Object) null)) {
                        appendCurrencyWhenAbsent = str;
                    }
                }
                String string = appendCurrencyWhenAbsent != null ? StringsKt.trimEnd((CharSequence) StringsKt.removeSuffix(str3, (CharSequence) appendCurrencyWhenAbsent)).toString() : str;
                Float fValueOf = string != null ? Float.valueOf(this.fillPaint.measureText(string)) : null;
                String priceCurrencyFontRelativePath = spec.getPriceCurrencyFontRelativePath();
                int i12 = i9;
                if (priceCurrencyFontRelativePath != null) {
                    i = i10;
                    typeface = this.typefacesByPath.get(weightKey(priceCurrencyFontRelativePath, 700));
                    if (typeface == null) {
                        typeface = this.typefacesByPath.get(priceCurrencyFontRelativePath);
                    }
                } else {
                    i = i10;
                    typeface = null;
                }
                Double priceCurrencySizePx = spec.getPriceCurrencySizePx();
                if (priceCurrencySizePx != null) {
                    i2 = iAlpha;
                    i3 = iAlpha2;
                    float fDoubleValue = (float) priceCurrencySizePx.doubleValue();
                    TextStyleSpec overrideStyle = spec.getOverrideStyle();
                    fontSizePx = fDoubleValue * (f10 / (overrideStyle != null ? (float) overrideStyle.getFontSizePx() : f10));
                } else {
                    i2 = iAlpha;
                    i3 = iAlpha2;
                    fontSizePx = f10;
                }
                float priceCurrencyGapPx = (float) spec.getPriceCurrencyGapPx();
                TextStyleSpec overrideStyle2 = spec.getOverrideStyle();
                float fontSizePx3 = priceCurrencyGapPx * (f10 / (overrideStyle2 != null ? (float) overrideStyle2.getFontSizePx() : f10));
                if (appendCurrencyWhenAbsent == null || typeface == null) {
                    fMeasureText = 0.0f;
                } else {
                    this.fillPaint.setTypeface(typeface);
                    this.fillPaint.setTextSize(fontSizePx);
                    this.fillPaint.setLetterSpacing(0.0f);
                    fMeasureText = this.fillPaint.measureText(appendCurrencyWhenAbsent);
                }
                this.fillPaint.setTypeface(typefaceTypefaceFor);
                Typeface typeface3 = typefaceTypefaceFor;
                float f15 = f10;
                this.fillPaint.setTextSize(f15);
                Paint paint2 = this.fillPaint;
                if (fontSizePx2 > 0.0f) {
                    i4 = iSave;
                    f = baseY;
                    trackingPx = (float) (spec.getTrackingPx() / f15);
                } else {
                    i4 = iSave;
                    f = baseY;
                    trackingPx = 0.0f;
                }
                paint2.setLetterSpacing(trackingPx);
                if (string != null && fValueOf != null && typeface != null) {
                    fMeasureText2 = fValueOf.floatValue() + fontSizePx3 + fMeasureText;
                } else {
                    fMeasureText2 = this.fillPaint.measureText(str3);
                }
                Double centerX = rw.getSpec().getCenterX();
                if (centerX != null) {
                    width = (float) centerX.doubleValue();
                    f2 = 0.5f;
                } else {
                    f2 = 0.5f;
                    width = this.bandBitmap.getWidth() * 0.5f;
                }
                Double leftXPx = spec.getLeftXPx();
                float fDoubleValue2 = leftXPx != null ? (float) leftXPx.doubleValue() : (width - (fMeasureText2 * f2)) + f12;
                int iSave2 = this.bandCanvas.save();
                if ((spec.getEntryAnim() == TextEntryAnim.PLUME || spec.getEntryAnim() == TextEntryAnim.VAGUE_REVEAL) && f11 < 1.0f) {
                    float f16 = (fDoubleValue2 - f12) + (fMeasureText2 * f11);
                    i5 = iSave2;
                    float f17 = spec.getEntryAnim() == TextEntryAnim.PLUME ? 23.0f : -42.0f;
                    Path path = new Path();
                    f3 = fMeasureText2;
                    float f18 = fDoubleValue2 - 40.0f;
                    f4 = fontSizePx;
                    float f19 = f - (1.5f * f15);
                    path.moveTo(f18, f19);
                    textWindowSpec = spec;
                    path.lineTo(f16 + f17, f19);
                    float f20 = f + (0.6f * f15);
                    path.lineTo(f16 - f17, f20);
                    path.lineTo(f18, f20);
                    path.close();
                    this.bandCanvas.clipPath(path);
                } else {
                    f4 = fontSizePx;
                    f3 = fMeasureText2;
                    textWindowSpec = spec;
                    i5 = iSave2;
                }
                if (rw.getSpec().getEntryAnim() == TextEntryAnim.VAGUE && this.spec.getWave() != null) {
                    this.blitPaint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(255.0f * opacity), 0, 255));
                    int length = str3.length();
                    float advancePx = fDoubleValue2;
                    int i13 = 0;
                    while (i13 < length) {
                        char cCharAt = str3.charAt(i13);
                        CachedGlyph orCreateGlyph = getOrCreateGlyph(cCharAt, f15);
                        String str4 = str3;
                        int i14 = i;
                        int i15 = i4;
                        int i16 = length;
                        float f21 = f;
                        float f22 = opacity;
                        Typeface typeface4 = typeface3;
                        float f23 = f15;
                        CharTransform charTransformEvaluateCharTransform = WaveCurveEvaluator.INSTANCE.evaluateCharTransform(this.spec.getWave(), rw.getSpec().getStartFrame(), frame, i14, i12, f15, this.spec.getDefaultStyle().getEmRefPx());
                        i12++;
                        if (cCharAt != ' ' && charTransformEvaluateCharTransform.getScale() > 0.001f) {
                            float advancePx2 = (orCreateGlyph.getAdvancePx() * 0.5f) + advancePx;
                            float f24 = f23 * 0.34f;
                            this.bandCanvas.save();
                            this.bandCanvas.translate(advancePx2 + charTransformEvaluateCharTransform.getDxPx(), (f21 - f24) + charTransformEvaluateCharTransform.getDyPx());
                            this.bandCanvas.rotate(charTransformEvaluateCharTransform.getRotationDeg());
                            this.bandCanvas.scale(charTransformEvaluateCharTransform.getScale(), charTransformEvaluateCharTransform.getScale());
                            this.bandCanvas.drawBitmap(orCreateGlyph.getBitmap(), ((-orCreateGlyph.getAdvancePx()) * 0.5f) - orCreateGlyph.getPadLeftPx(), f24 - orCreateGlyph.getBaselineInBmpY(), this.blitPaint);
                            this.bandCanvas.restore();
                        }
                        advancePx += orCreateGlyph.getAdvancePx();
                        i13++;
                        f = f21;
                        f15 = f23;
                        length = i16;
                        opacity = f22;
                        i = i14;
                        i4 = i15;
                        str3 = str4;
                        typeface3 = typeface4;
                    }
                    f5 = opacity;
                    i6 = i4;
                    c = 0;
                    c2 = 2;
                    f6 = f15;
                    i9 = i12;
                    i7 = i2;
                    i8 = i3;
                    typeface2 = typeface3;
                } else {
                    f5 = opacity;
                    i6 = i4;
                    float f25 = f;
                    c = 0;
                    c2 = 2;
                    f6 = f15;
                    i7 = i2;
                    this.fillPaint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(i7 * f5), 0, 255));
                    i8 = i3;
                    this.strokePaint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(i8 * f5), 0, 255));
                    if (string != null && appendCurrencyWhenAbsent != null && typeface != null && fValueOf != null) {
                        float fFloatValue = fValueOf.floatValue() + fDoubleValue2 + fontSizePx3;
                        if (this.spec.getRelief().getStrokeWidthPx() > AudioStats.AUDIO_AMPLITUDE_NONE) {
                            typeface2 = typeface3;
                            this.strokePaint.setTypeface(typeface2);
                            this.strokePaint.setTextSize(f6);
                            this.strokePaint.setLetterSpacing(fontSizePx2 > 0.0f ? (float) (textWindowSpec.getTrackingPx() / f6) : 0.0f);
                            this.bandCanvas.drawText(string, fDoubleValue2, f25, this.strokePaint);
                            this.strokePaint.setTypeface(typeface);
                            f7 = f4;
                            this.strokePaint.setTextSize(f7);
                            f8 = 0.0f;
                            this.strokePaint.setLetterSpacing(0.0f);
                            this.bandCanvas.drawText(appendCurrencyWhenAbsent, fFloatValue, f25, this.strokePaint);
                        } else {
                            f7 = f4;
                            typeface2 = typeface3;
                            f8 = 0.0f;
                        }
                        this.fillPaint.setTypeface(typeface2);
                        this.fillPaint.setTextSize(f6);
                        Paint paint3 = this.fillPaint;
                        if (fontSizePx2 > 0.0f) {
                            f9 = fFloatValue;
                            trackingPx2 = (float) (textWindowSpec.getTrackingPx() / f6);
                        } else {
                            f9 = fFloatValue;
                            trackingPx2 = f8;
                        }
                        paint3.setLetterSpacing(trackingPx2);
                        this.bandCanvas.drawText(string, fDoubleValue2, f25, this.fillPaint);
                        this.fillPaint.setTypeface(typeface);
                        this.fillPaint.setTextSize(f7);
                        this.fillPaint.setLetterSpacing(f8);
                        this.bandCanvas.drawText(appendCurrencyWhenAbsent, f9, f25, this.fillPaint);
                        this.fillPaint.setTypeface(typeface2);
                        this.fillPaint.setTextSize(f6);
                        this.fillPaint.setLetterSpacing(fontSizePx2 > 0.0f ? (float) (textWindowSpec.getTrackingPx() / f6) : f8);
                        this.strokePaint.setTypeface(typeface2);
                        this.strokePaint.setTextSize(f6);
                        this.strokePaint.setLetterSpacing(fontSizePx2 > 0.0f ? (float) (textWindowSpec.getTrackingPx() / f6) : f8);
                    } else {
                        typeface2 = typeface3;
                        if (this.spec.getRelief().getStrokeWidthPx() > AudioStats.AUDIO_AMPLITUDE_NONE) {
                            str2 = str3;
                            this.bandCanvas.drawText(str2, fDoubleValue2, f25, this.strokePaint);
                        } else {
                            str2 = str3;
                        }
                        this.bandCanvas.drawText(str2, fDoubleValue2, f25, this.fillPaint);
                    }
                    if (rw.getSpec().getStrikethrough()) {
                        float f26 = f25 - (0.3f * f6);
                        this.bandCanvas.drawLine(fDoubleValue2 - 4.0f, f26, fDoubleValue2 + f3 + 4.0f, f26, this.fillPaint);
                    }
                    i9 = i12;
                }
                this.bandCanvas.restoreToCount(i5);
                iAlpha = i7;
                iAlpha2 = i8;
                f10 = f6;
                i10 = i11;
                opacity = f5;
                spec = textWindowSpec;
                iSave = i6;
                typefaceTypefaceFor = typeface2;
                z = false;
            }
            this.bandCanvas.restoreToCount(iSave);
        }
    }

    private final void drawT4Window(TextWindowSpec window, float alpha) {
        Function1 function1 = StringsKt.equals(this.spec.getCaseMode(), "majuscules", true) ? new Function1() { // from class: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return VitrineBitmapTextOverlay.drawT4Window$lambda$42((String) obj);
            }
        } : new Function1() { // from class: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return VitrineBitmapTextOverlay.drawT4Window$lambda$43((String) obj);
            }
        };
        String strDrawT4Window$resolve = drawT4Window$resolve(function1, this, window.getWhiteTextTemplate());
        String strDrawT4Window$resolve2 = drawT4Window$resolve(function1, this, window.getAccentTextTemplate());
        Companion companion = INSTANCE;
        String accentColorHex = window.getAccentColorHex();
        if (accentColorHex == null && (accentColorHex = this.spec.getAccentColorHex()) == null) {
            accentColorHex = "#6C87FF";
        }
        int color = companion.parseColor(accentColorHex, -16776961);
        String whiteColorHex = window.getWhiteColorHex();
        if (whiteColorHex == null) {
            whiteColorHex = "#FFFFFF";
        }
        int color2 = companion.parseColor(whiteColorHex, -1);
        String outlineColorHex = this.spec.getOutlineColorHex();
        if (outlineColorHex == null) {
            outlineColorHex = this.spec.getRelief().getStrokeColorRgba();
        }
        int color3 = companion.parseColor(outlineColorHex, ViewCompat.MEASURED_STATE_MASK);
        TextStyleSpec overrideStyle = window.getOverrideStyle();
        if (overrideStyle == null) {
            overrideStyle = this.spec.getDefaultStyle();
        }
        float maxWidthPx = (float) overrideStyle.getMaxWidthPx();
        Double defaultTextY = this.spec.getDefaultTextY();
        double dDoubleValue = defaultTextY != null ? defaultTextY.doubleValue() : this.spec.getDefaultStyle().getSingleLineBaseY() - this.spec.getDefaultStyle().getFontSizePx();
        Ref.FloatRef floatRef = new Ref.FloatRef();
        floatRef.element = ((float) dDoubleValue) - this.bandTopPx;
        if (Intrinsics.areEqual(window.getTextKind(), "prix")) {
            Double beforePriceFontPx = window.getBeforePriceFontPx();
            drawT4Window$block(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve, color2, (float) (beforePriceFontPx != null ? beforePriceFontPx.doubleValue() : 55.0d), true);
            Double afterPriceFontPx = window.getAfterPriceFontPx();
            drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve2, color, (float) (afterPriceFontPx != null ? afterPriceFontPx.doubleValue() : 89.0d), false, 512, null);
            String strDrawT4Window$resolve3 = drawT4Window$resolve(function1, this, window.getConditionTextTemplate());
            if (StringsKt.isBlank(strDrawT4Window$resolve3) && this.spec.getConditionOnlyIfNonEmpty()) {
                return;
            }
            Double conditionFontPx = window.getConditionFontPx();
            drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve3, color2, (float) (conditionFontPx != null ? conditionFontPx.doubleValue() : 37.0d), false, 512, null);
            return;
        }
        if (StringsKt.isBlank(strDrawT4Window$resolve)) {
            drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve2, color, (float) this.spec.getDefaultStyle().getFontSizePx(), false, 512, null);
            return;
        }
        if (StringsKt.isBlank(strDrawT4Window$resolve2)) {
            drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve, color2, (float) this.spec.getDefaultStyle().getFontSizePx(), false, 512, null);
            return;
        }
        float fontSizePx = (float) this.spec.getDefaultStyle().getFontSizePx();
        this.fillPaint.setTextSize(fontSizePx);
        float fMeasureText = this.fillPaint.measureText(" ");
        float fMeasureText2 = this.fillPaint.measureText(strDrawT4Window$resolve) + fMeasureText + this.fillPaint.measureText(strDrawT4Window$resolve2);
        if (fMeasureText2 <= maxWidthPx) {
            float width = (this.bandBitmap.getWidth() - fMeasureText2) * 0.5f;
            float f = floatRef.element + fontSizePx;
            drawT4Window$drawText$default(this, alpha, color3, color, strDrawT4Window$resolve, width, f, color2, fontSizePx, false, 512, null);
            drawT4Window$drawText$default(this, alpha, color3, color, strDrawT4Window$resolve2, width + this.fillPaint.measureText(strDrawT4Window$resolve) + fMeasureText, f, color, fontSizePx, false, 512, null);
            return;
        }
        drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve, color2, fontSizePx, false, 512, null);
        drawT4Window$block$default(this, maxWidthPx, floatRef, alpha, color3, color, strDrawT4Window$resolve2, color, fontSizePx, false, 512, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String drawT4Window$lambda$42(String it) {
        Intrinsics.checkNotNullParameter(it, "it");
        Locale ROOT = Locale.ROOT;
        Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
        String upperCase = it.toUpperCase(ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        return upperCase;
    }

    private static final String drawT4Window$resolve(Function1<? super String, String> function1, final VitrineBitmapTextOverlay vitrineBitmapTextOverlay, String str) {
        if (str == null) {
            str = "";
        }
        return function1.invoke(StringsKt.trim((CharSequence) new Regex("\\{([a-zA-Z0-9_]+)\\}").replace(str, new Function1() { // from class: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay$$ExternalSyntheticLambda5
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                return VitrineBitmapTextOverlay.drawT4Window$resolve$lambda$44(this.f$0, (MatchResult) obj);
            }
        })).toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence drawT4Window$resolve$lambda$44(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, MatchResult m) {
        Intrinsics.checkNotNullParameter(m, "m");
        String str = vitrineBitmapTextOverlay.responses.get(m.getGroupValues().get(1));
        String string = str != null ? StringsKt.trim((CharSequence) str).toString() : null;
        if (string == null) {
            string = "";
        }
        return string;
    }

    static /* synthetic */ void drawT4Window$drawText$default(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, float f, int i, int i2, String str, float f2, float f3, int i3, float f4, boolean z, int i4, Object obj) {
        drawT4Window$drawText(vitrineBitmapTextOverlay, f, i, i2, str, f2, f3, i3, f4, (i4 & 512) != 0 ? false : z);
    }

    private static final void drawT4Window$drawText(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, float f, int i, int i2, String str, float f2, float f3, int i3, float f4, boolean z) {
        if (StringsKt.isBlank(str)) {
            return;
        }
        vitrineBitmapTextOverlay.fillPaint.setTextSize(f4);
        vitrineBitmapTextOverlay.strokePaint.setTextSize(f4);
        vitrineBitmapTextOverlay.fillPaint.setStyle(Paint.Style.FILL);
        vitrineBitmapTextOverlay.fillPaint.setColor(i3);
        vitrineBitmapTextOverlay.fillPaint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(Color.alpha(i3) * f), 0, 255));
        Paint paint = vitrineBitmapTextOverlay.fillPaint;
        float shadowBlurPx = (float) vitrineBitmapTextOverlay.spec.getRelief().getShadowBlurPx();
        float shadowDxPx = (float) vitrineBitmapTextOverlay.spec.getRelief().getShadowDxPx();
        Double shadowOffsetYPx = vitrineBitmapTextOverlay.spec.getShadowOffsetYPx();
        paint.setShadowLayer(shadowBlurPx, shadowDxPx, (float) (shadowOffsetYPx != null ? shadowOffsetYPx.doubleValue() : vitrineBitmapTextOverlay.spec.getRelief().getShadowDyPx()), INSTANCE.parseColor(vitrineBitmapTextOverlay.spec.getRelief().getShadowColorRgba(), ViewCompat.MEASURED_STATE_MASK));
        vitrineBitmapTextOverlay.strokePaint.setStyle(Paint.Style.STROKE);
        Paint paint2 = vitrineBitmapTextOverlay.strokePaint;
        Double outlineWidthPx = vitrineBitmapTextOverlay.spec.getOutlineWidthPx();
        paint2.setStrokeWidth((float) (outlineWidthPx != null ? outlineWidthPx.doubleValue() : vitrineBitmapTextOverlay.spec.getRelief().getStrokeWidthPx()));
        vitrineBitmapTextOverlay.strokePaint.setStrokeJoin(Paint.Join.ROUND);
        vitrineBitmapTextOverlay.strokePaint.setColor(i);
        vitrineBitmapTextOverlay.strokePaint.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(Color.alpha(i) * f), 0, 255));
        if (vitrineBitmapTextOverlay.strokePaint.getStrokeWidth() > 0.0f) {
            vitrineBitmapTextOverlay.bandCanvas.drawText(str, f2, f3, vitrineBitmapTextOverlay.strokePaint);
        }
        vitrineBitmapTextOverlay.bandCanvas.drawText(str, f2, f3, vitrineBitmapTextOverlay.fillPaint);
        if (z) {
            float f5 = f3 - (0.34f * f4);
            float fMeasureText = vitrineBitmapTextOverlay.fillPaint.measureText(str);
            Paint paint3 = new Paint(1);
            paint3.setColor(i2);
            paint3.setStrokeWidth(TextDecorationGeometry.INSTANCE.strikethroughWidthPx(f4, vitrineBitmapTextOverlay.spec.getStrikethroughWidthPx()));
            paint3.setAlpha(RangesKt.coerceIn(MathKt.roundToInt(255.0f * f), 0, 255));
            vitrineBitmapTextOverlay.bandCanvas.drawLine(f2 - 7.0f, f5, fMeasureText + f2 + 7.0f, f5, paint3);
        }
    }

    private static final List<String> drawT4Window$wrap(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, float f, String str, float f2) {
        String str2 = str;
        if (StringsKt.isBlank(str2)) {
            return CollectionsKt.emptyList();
        }
        vitrineBitmapTextOverlay.fillPaint.setTextSize(f2);
        ArrayList arrayList = new ArrayList();
        String str3 = "";
        for (String str4 : new Regex("\\s+").split(str2, 0)) {
            String str5 = str3;
            String str6 = str5.length() == 0 ? str4 : str3 + " " + str4;
            if (str5.length() <= 0 || vitrineBitmapTextOverlay.fillPaint.measureText(str6) <= f) {
                str3 = str6;
            } else {
                arrayList.add(str3);
                str3 = str4;
            }
        }
        if (str3.length() > 0) {
            arrayList.add(str3);
        }
        return arrayList;
    }

    static /* synthetic */ void drawT4Window$block$default(VitrineBitmapTextOverlay vitrineBitmapTextOverlay, float f, Ref.FloatRef floatRef, float f2, int i, int i2, String str, int i3, float f3, boolean z, int i4, Object obj) {
        drawT4Window$block(vitrineBitmapTextOverlay, f, floatRef, f2, i, i2, str, i3, f3, (i4 & 512) != 0 ? false : z);
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x003e, code lost:
    
        r12 = r12 - 1.0f;
        r3 = drawT4Window$wrap(r14, r15, r20, r12);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static final void drawT4Window$block(com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay r14, float r15, kotlin.jvm.internal.Ref.FloatRef r16, float r17, int r18, int r19, java.lang.String r20, int r21, float r22, boolean r23) {
        /*
            r10 = r14
            r0 = r15
            r11 = r16
            r1 = r20
            r2 = r22
            java.util.List r3 = drawT4Window$wrap(r14, r15, r1, r2)
            r12 = r2
        Ld:
            r2 = 1103101952(0x41c00000, float:24.0)
            int r2 = (r12 > r2 ? 1 : (r12 == r2 ? 0 : -1))
            if (r2 <= 0) goto L46
            r2 = r3
            java.lang.Iterable r2 = (java.lang.Iterable) r2
            boolean r4 = r2 instanceof java.util.Collection
            if (r4 == 0) goto L24
            r4 = r2
            java.util.Collection r4 = (java.util.Collection) r4
            boolean r4 = r4.isEmpty()
            if (r4 == 0) goto L24
            goto L46
        L24:
            java.util.Iterator r2 = r2.iterator()
        L28:
            boolean r4 = r2.hasNext()
            if (r4 == 0) goto L46
            java.lang.Object r4 = r2.next()
            java.lang.String r4 = (java.lang.String) r4
            android.graphics.Paint r5 = r10.fillPaint
            float r4 = r5.measureText(r4)
            int r4 = (r4 > r0 ? 1 : (r4 == r0 ? 0 : -1))
            if (r4 <= 0) goto L28
            r2 = 1065353216(0x3f800000, float:1.0)
            float r12 = r12 - r2
            java.util.List r3 = drawT4Window$wrap(r14, r15, r1, r12)
            goto Ld
        L46:
            java.lang.Iterable r3 = (java.lang.Iterable) r3
            java.util.Iterator r13 = r3.iterator()
        L4c:
            boolean r0 = r13.hasNext()
            if (r0 == 0) goto L8d
            java.lang.Object r0 = r13.next()
            r4 = r0
            java.lang.String r4 = (java.lang.String) r4
            android.graphics.Paint r0 = r10.fillPaint
            r0.setTextSize(r12)
            android.graphics.Bitmap r0 = r10.bandBitmap
            int r0 = r0.getWidth()
            float r0 = (float) r0
            android.graphics.Paint r1 = r10.fillPaint
            float r1 = r1.measureText(r4)
            float r0 = r0 - r1
            r1 = 1056964608(0x3f000000, float:0.5)
            float r5 = r0 * r1
            float r0 = r11.element
            float r6 = r0 + r12
            r0 = r14
            r1 = r17
            r2 = r18
            r3 = r19
            r7 = r21
            r8 = r12
            r9 = r23
            drawT4Window$drawText(r0, r1, r2, r3, r4, r5, r6, r7, r8, r9)
            float r0 = r11.element
            r1 = 1066863165(0x3f970a3d, float:1.18)
            float r1 = r1 * r12
            float r0 = r0 + r1
            r11.element = r0
            goto L4c
        L8d:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay.drawT4Window$block(com.vitrinevideo.engine.graphics.VitrineBitmapTextOverlay, float, kotlin.jvm.internal.Ref$FloatRef, float, int, int, java.lang.String, int, float, boolean):void");
    }

    private final CachedGlyph getOrCreateGlyph(char ch, float fontSizePx) {
        GlyphCacheKey glyphCacheKey = new GlyphCacheKey(ch, MathKt.roundToInt(10.0f * fontSizePx), MathKt.roundToInt(this.fillPaint.getLetterSpacing() * 10000.0f));
        CachedGlyph cachedGlyph = this.glyphCache.get(glyphCacheKey);
        if (cachedGlyph != null) {
            return cachedGlyph;
        }
        String strValueOf = String.valueOf(ch);
        this.fillPaint.setTextSize(fontSizePx);
        this.strokePaint.setTextSize(fontSizePx);
        Paint paint = this.fillPaint;
        Companion companion = INSTANCE;
        paint.setAlpha(Color.alpha(companion.parseColor(this.spec.getColorHex(), -1)));
        this.strokePaint.setAlpha(Color.alpha(companion.parseColor(this.spec.getRelief().getStrokeColorRgba(), ViewCompat.MEASURED_STATE_MASK)));
        float fMeasureText = this.fillPaint.measureText(strValueOf);
        Paint.FontMetrics fontMetrics = this.fillPaint.getFontMetrics();
        int iCeil = (int) Math.ceil(this.spec.getRelief().getStrokeWidthPx() + (this.spec.getRelief().getShadowBlurPx() * 2.0d) + Math.max(Math.abs(this.spec.getRelief().getShadowDxPx()), Math.abs(this.spec.getRelief().getShadowDyPx())) + 4.0d);
        int i = iCeil * 2;
        int iMax = Math.max(1, ((int) Math.ceil(fMeasureText)) + i);
        int iCeil2 = (int) Math.ceil(-fontMetrics.ascent);
        int iMax2 = Math.max(1, ((int) Math.ceil(fontMetrics.descent)) + iCeil2 + i);
        float f = iCeil2 + iCeil;
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iMax, iMax2, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        if (ch != ' ') {
            if (this.spec.getRelief().getStrokeWidthPx() > AudioStats.AUDIO_AMPLITUDE_NONE) {
                canvas.drawText(strValueOf, iCeil, f, this.strokePaint);
            }
            canvas.drawText(strValueOf, iCeil, f, this.fillPaint);
        }
        CachedGlyph cachedGlyph2 = new CachedGlyph(bitmapCreateBitmap, fMeasureText, iCeil, f);
        this.glyphCache.put(glyphCacheKey, cachedGlyph2);
        return cachedGlyph2;
    }

    @Override // androidx.media3.effect.BitmapOverlay, androidx.media3.effect.TextureOverlay
    public void release() throws VideoFrameProcessingException {
        super.release();
        if (!this.bandBitmap.isRecycled()) {
            this.bandBitmap.recycle();
        }
        if (!this.emptyBitmap.isRecycled()) {
            this.emptyBitmap.recycle();
        }
        Collection<CachedGlyph> collectionValues = this.glyphCache.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        for (CachedGlyph cachedGlyph : collectionValues) {
            if (!cachedGlyph.getBitmap().isRecycled()) {
                cachedGlyph.getBitmap().recycle();
            }
        }
        this.glyphCache.clear();
    }

    /* compiled from: VitrineOverlayEffect.kt */
    @Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J2\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f0\u000b2\u0006\u0010\r\u001a\u00020\u000eJ>\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00050\u00102\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0012\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\f0\u000b2\u0006\u0010\r\u001a\u00020\u000eJ\u0016\u0010\u0012\u001a\u00020\u00132\u0006\u0010\b\u001a\u00020\f2\u0006\u0010\u0014\u001a\u00020\u0013¨\u0006\u0015"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay$Companion;", "", "<init>", "()V", "createEffect", "Landroidx/media3/effect/OverlayEffect;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "spec", "Lcom/vitrinevideo/engine/interpreter/TextOverlaySpec;", "responses", "", "", "resourcesDir", "Ljava/io/File;", "createDynamicOverlay", "Lkotlin/Pair;", "Lcom/vitrinevideo/engine/graphics/VitrineBitmapTextOverlay;", "parseColor", "", "fallback", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final OverlayEffect createEffect(RenderPlan plan, TextOverlaySpec spec, Map<String, String> responses, File resourcesDir) {
            Intrinsics.checkNotNullParameter(plan, "plan");
            Intrinsics.checkNotNullParameter(spec, "spec");
            Intrinsics.checkNotNullParameter(responses, "responses");
            Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
            File file = spec.getFontRelativePath().length() > 0 ? new File(resourcesDir, spec.getFontRelativePath()) : null;
            List listDistinct = CollectionsKt.distinct(spec.getExtraFontPaths().values());
            LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(listDistinct, 10)), 16));
            for (Object obj : listDistinct) {
                linkedHashMap.put(obj, new File(resourcesDir, (String) obj));
            }
            return new OverlayEffect(CollectionsKt.listOf(new VitrineBitmapTextOverlay(plan, spec, responses, file, linkedHashMap)));
        }

        public final Pair<VitrineBitmapTextOverlay, OverlayEffect> createDynamicOverlay(RenderPlan plan, TextOverlaySpec spec, Map<String, String> responses, File resourcesDir) {
            Intrinsics.checkNotNullParameter(plan, "plan");
            Intrinsics.checkNotNullParameter(spec, "spec");
            Intrinsics.checkNotNullParameter(responses, "responses");
            Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
            File file = spec.getFontRelativePath().length() > 0 ? new File(resourcesDir, spec.getFontRelativePath()) : null;
            List listDistinct = CollectionsKt.distinct(spec.getExtraFontPaths().values());
            LinkedHashMap linkedHashMap = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(listDistinct, 10)), 16));
            for (Object obj : listDistinct) {
                linkedHashMap.put(obj, new File(resourcesDir, (String) obj));
            }
            VitrineBitmapTextOverlay vitrineBitmapTextOverlay = new VitrineBitmapTextOverlay(plan, spec, responses, file, linkedHashMap);
            return TuplesKt.to(vitrineBitmapTextOverlay, new OverlayEffect(CollectionsKt.listOf(vitrineBitmapTextOverlay)));
        }

        public final int parseColor(String spec, int fallback) {
            Intrinsics.checkNotNullParameter(spec, "spec");
            String string = StringsKt.trim((CharSequence) spec).toString();
            if (StringsKt.startsWith$default(string, "#", false, 2, (Object) null)) {
                try {
                    return Color.parseColor(string);
                } catch (Throwable unused) {
                    return fallback;
                }
            }
            MatchResult matchResultFind$default = Regex.find$default(new Regex("rgba?\\(([^)]+)\\)", RegexOption.IGNORE_CASE), string, 0, 2, null);
            if (matchResultFind$default != null) {
                List listSplit$default = StringsKt.split$default((CharSequence) matchResultFind$default.getGroupValues().get(1), new char[]{','}, false, 0, 6, (Object) null);
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
                Iterator it = listSplit$default.iterator();
                while (it.hasNext()) {
                    Double doubleOrNull = StringsKt.toDoubleOrNull(StringsKt.trim((CharSequence) it.next()).toString());
                    arrayList.add(Double.valueOf(doubleOrNull != null ? doubleOrNull.doubleValue() : AudioStats.AUDIO_AMPLITUDE_NONE));
                }
                ArrayList arrayList2 = arrayList;
                if (arrayList2.size() >= 3) {
                    return Color.argb(arrayList2.size() >= 4 ? RangesKt.coerceIn(MathKt.roundToInt(((Number) arrayList2.get(3)).doubleValue() * 255.0d), 0, 255) : 255, RangesKt.coerceIn(MathKt.roundToInt(((Number) arrayList2.get(0)).doubleValue()), 0, 255), RangesKt.coerceIn(MathKt.roundToInt(((Number) arrayList2.get(1)).doubleValue()), 0, 255), RangesKt.coerceIn(MathKt.roundToInt(((Number) arrayList2.get(2)).doubleValue()), 0, 255));
                }
            }
            return fallback;
        }
    }
}
