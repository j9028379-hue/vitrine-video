package com.vitrinevideo.engine.graphics;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import androidx.camera.video.AudioStats;
import androidx.core.view.ViewCompat;
import androidx.media3.common.VideoFrameProcessingException;
import androidx.media3.effect.BitmapOverlay;
import androidx.media3.effect.OverlayEffect;
import com.vitrinevideo.engine.interpreter.EffectCurveEvaluator;
import com.vitrinevideo.engine.interpreter.EffectKind;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import com.vitrinevideo.engine.interpreter.VisualEffectSpec;
import com.vitrinevideo.engine.timeline.TimelineEngine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* compiled from: VitrineDeclarativeFinalOverlay.kt */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0007\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0010\u0010\u0010\u001a\u00020\f2\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\b\u0010\u0013\u001a\u00020\u0014H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineDeclarativeFinalOverlay;", "Landroidx/media3/effect/BitmapOverlay;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;)V", "timeline", "Lcom/vitrinevideo/engine/timeline/TimelineEngine;", "effects", "", "Lcom/vitrinevideo/engine/interpreter/VisualEffectSpec;", "emptyBitmap", "Landroid/graphics/Bitmap;", "frameBitmap", "canvas", "Landroid/graphics/Canvas;", "getBitmap", "presentationTimeUs", "", "release", "", "Companion", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineDeclarativeFinalOverlay extends BitmapOverlay {

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final Canvas canvas;
    private final List<VisualEffectSpec> effects;
    private final Bitmap emptyBitmap;
    private final Bitmap frameBitmap;
    private final RenderPlan plan;
    private final TimelineEngine timeline;

    public VitrineDeclarativeFinalOverlay(RenderPlan plan) {
        Intrinsics.checkNotNullParameter(plan, "plan");
        this.plan = plan;
        this.timeline = new TimelineEngine(plan);
        List<VisualEffectSpec> visualEffects = plan.getVisualEffects();
        ArrayList arrayList = new ArrayList();
        for (Object obj : visualEffects) {
            if (((VisualEffectSpec) obj).getKind() == EffectKind.FINAL_FADE) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        this.effects = arrayList2;
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
        this.emptyBitmap = bitmapCreateBitmap;
        Bitmap bitmapCreateBitmap2 = arrayList2.isEmpty() ? null : Bitmap.createBitmap(this.plan.getWidth(), this.plan.getHeight(), Bitmap.Config.ARGB_8888);
        this.frameBitmap = bitmapCreateBitmap2;
        this.canvas = bitmapCreateBitmap2 != null ? new Canvas(bitmapCreateBitmap2) : null;
    }

    @Override // androidx.media3.effect.BitmapOverlay
    public Bitmap getBitmap(long presentationTimeUs) {
        Object objM792constructorimpl;
        if (this.frameBitmap == null || this.canvas == null) {
            return this.emptyBitmap;
        }
        int iUsToFrame = this.timeline.usToFrame(presentationTimeUs);
        List<VisualEffectSpec> list = this.effects;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            VisualEffectSpec visualEffectSpec = (VisualEffectSpec) obj;
            int startFrame = visualEffectSpec.getStartFrame();
            if (iUsToFrame < visualEffectSpec.getEndFrameExcluded() && startFrame <= iUsToFrame) {
                arrayList.add(obj);
            }
        }
        ArrayList<VisualEffectSpec> arrayList2 = arrayList;
        if (arrayList2.isEmpty()) {
            return this.emptyBitmap;
        }
        this.canvas.drawColor(0, PorterDuff.Mode.CLEAR);
        for (VisualEffectSpec visualEffectSpec2 : arrayList2) {
            int iCoerceIn = (int) (RangesKt.coerceIn(EffectCurveEvaluator.INSTANCE.valueAt(visualEffectSpec2.getOpacityKeyframes(), iUsToFrame) * EffectCurveEvaluator.INSTANCE.visibilityAt(iUsToFrame, visualEffectSpec2.getStartFrame(), visualEffectSpec2.getEndFrameExcluded(), visualEffectSpec2.getVisibilityRampFrames()), AudioStats.AUDIO_AMPLITUDE_NONE, 1.0d) * 255);
            if (iCoerceIn > 0) {
                try {
                    Result.Companion companion = Result.INSTANCE;
                    VitrineDeclarativeFinalOverlay vitrineDeclarativeFinalOverlay = this;
                    String colorHex = visualEffectSpec2.getColorHex();
                    if (colorHex == null) {
                        colorHex = "#000000";
                    }
                    objM792constructorimpl = Result.m792constructorimpl(Integer.valueOf(Color.parseColor(colorHex)));
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.INSTANCE;
                    objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
                }
                Integer numValueOf = Integer.valueOf(ViewCompat.MEASURED_STATE_MASK);
                if (Result.m798isFailureimpl(objM792constructorimpl)) {
                    objM792constructorimpl = numValueOf;
                }
                int iIntValue = ((Number) objM792constructorimpl).intValue();
                this.canvas.drawARGB(iCoerceIn, Color.red(iIntValue), Color.green(iIntValue), Color.blue(iIntValue));
            }
        }
        return this.frameBitmap;
    }

    @Override // androidx.media3.effect.BitmapOverlay, androidx.media3.effect.TextureOverlay
    public void release() throws VideoFrameProcessingException {
        super.release();
        if (!this.emptyBitmap.isRecycled()) {
            this.emptyBitmap.recycle();
        }
        Bitmap bitmap = this.frameBitmap;
        if (bitmap != null) {
            if (bitmap.isRecycled()) {
                bitmap = null;
            }
            if (bitmap != null) {
                bitmap.recycle();
            }
        }
    }

    /* compiled from: VitrineDeclarativeFinalOverlay.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0006\u001a\u00020\u0007¨\u0006\b"}, d2 = {"Lcom/vitrinevideo/engine/graphics/VitrineDeclarativeFinalOverlay$Companion;", "", "<init>", "()V", "createEffect", "Landroidx/media3/effect/OverlayEffect;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final OverlayEffect createEffect(RenderPlan plan) {
            Intrinsics.checkNotNullParameter(plan, "plan");
            List<VisualEffectSpec> visualEffects = plan.getVisualEffects();
            if ((visualEffects instanceof Collection) && visualEffects.isEmpty()) {
                return null;
            }
            Iterator<T> it = visualEffects.iterator();
            while (it.hasNext()) {
                if (((VisualEffectSpec) it.next()).getKind() == EffectKind.FINAL_FADE) {
                    return new OverlayEffect(CollectionsKt.listOf(new VitrineDeclarativeFinalOverlay(plan)));
                }
            }
            return null;
        }
    }
}
