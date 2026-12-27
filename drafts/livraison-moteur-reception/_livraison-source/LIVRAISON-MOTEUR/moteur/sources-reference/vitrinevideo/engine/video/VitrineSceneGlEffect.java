package com.vitrinevideo.engine.video;

import android.content.Context;
import androidx.media3.common.Effect;
import androidx.media3.effect.GlEffect;
import androidx.media3.effect.GlShaderProgram;
import com.vitrinevideo.engine.interpreter.RenderPlan;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: VitrineSceneGlEffect.kt */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0018\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0018\u0010\f\u001a\u00020\u000b2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/vitrinevideo/engine/video/VitrineSceneGlEffect;", "Landroidx/media3/effect/GlEffect;", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "<init>", "(Lcom/vitrinevideo/engine/interpreter/RenderPlan;)V", "toGlShaderProgram", "Landroidx/media3/effect/GlShaderProgram;", "context", "Landroid/content/Context;", "useHdr", "", "isNoOp", "inputWidth", "", "inputHeight", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class VitrineSceneGlEffect implements GlEffect {
    private final RenderPlan plan;

    @Override // androidx.media3.common.Effect
    public /* synthetic */ long getDurationAfterEffectApplied(long j) {
        return Effect.CC.$default$getDurationAfterEffectApplied(this, j);
    }

    @Override // androidx.media3.effect.GlEffect
    public boolean isNoOp(int inputWidth, int inputHeight) {
        return false;
    }

    public VitrineSceneGlEffect(RenderPlan plan) {
        Intrinsics.checkNotNullParameter(plan, "plan");
        this.plan = plan;
    }

    @Override // androidx.media3.effect.GlEffect
    public GlShaderProgram toGlShaderProgram(Context context, boolean useHdr) {
        Intrinsics.checkNotNullParameter(context, "context");
        return new VitrineSceneShaderProgram(this.plan, useHdr);
    }
}
