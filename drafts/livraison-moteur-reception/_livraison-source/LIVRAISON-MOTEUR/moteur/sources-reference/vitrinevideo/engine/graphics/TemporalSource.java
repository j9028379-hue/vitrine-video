package com.vitrinevideo.engine.graphics;

import android.graphics.Bitmap;
import com.vitrinevideo.engine.interpreter.TransitionSpec;
import java.util.Arrays;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;

/* compiled from: VitrineTemporalFrameOverlay.kt */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0010\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0082\b\u0018\u00002\u00020\u0001BI\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b\u0012\u0012\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u000f0\u000e¢\u0006\u0004\b\u0010\u0010\u0011J\u0006\u0010\u001f\u001a\u00020 J\t\u0010!\u001a\u00020\u0003HÆ\u0003J\t\u0010\"\u001a\u00020\u0005HÆ\u0003J\t\u0010#\u001a\u00020\u0007HÆ\u0003J\t\u0010$\u001a\u00020\tHÆ\u0003J\u0014\u0010%\u001a\b\u0012\u0004\u0012\u00020\f0\u000bHÆ\u0003¢\u0006\u0002\u0010\u001bJ\u0015\u0010&\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u000f0\u000eHÆ\u0003J\\\u0010'\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\t2\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b2\u0014\b\u0002\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u000f0\u000eHÆ\u0001¢\u0006\u0002\u0010(J\u0013\u0010)\u001a\u00020*2\b\u0010+\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010,\u001a\u00020\u0005HÖ\u0001J\t\u0010-\u001a\u00020\tHÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0019\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b¢\u0006\n\n\u0002\u0010\u001c\u001a\u0004\b\u001a\u0010\u001bR\u001d\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u000f0\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001e¨\u0006."}, d2 = {"Lcom/vitrinevideo/engine/graphics/TemporalSource;", "", "transition", "Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "endFrameExcluded", "", "parameters", "Lorg/json/JSONObject;", "sceneId", "", "framesByOutputLocal", "", "", "frames", "", "Landroid/graphics/Bitmap;", "<init>", "(Lcom/vitrinevideo/engine/interpreter/TransitionSpec;ILorg/json/JSONObject;Ljava/lang/String;[[ILjava/util/Map;)V", "getTransition", "()Lcom/vitrinevideo/engine/interpreter/TransitionSpec;", "getEndFrameExcluded", "()I", "getParameters", "()Lorg/json/JSONObject;", "getSceneId", "()Ljava/lang/String;", "getFramesByOutputLocal", "()[[I", "[[I", "getFrames", "()Ljava/util/Map;", "recycle", "", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "(Lcom/vitrinevideo/engine/interpreter/TransitionSpec;ILorg/json/JSONObject;Ljava/lang/String;[[ILjava/util/Map;)Lcom/vitrinevideo/engine/graphics/TemporalSource;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
final /* data */ class TemporalSource {
    private final int endFrameExcluded;
    private final Map<Integer, Bitmap> frames;
    private final int[][] framesByOutputLocal;
    private final JSONObject parameters;
    private final String sceneId;
    private final TransitionSpec transition;

    public static /* synthetic */ TemporalSource copy$default(TemporalSource temporalSource, TransitionSpec transitionSpec, int i, JSONObject jSONObject, String str, int[][] iArr, Map map, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            transitionSpec = temporalSource.transition;
        }
        if ((i2 & 2) != 0) {
            i = temporalSource.endFrameExcluded;
        }
        int i3 = i;
        if ((i2 & 4) != 0) {
            jSONObject = temporalSource.parameters;
        }
        JSONObject jSONObject2 = jSONObject;
        if ((i2 & 8) != 0) {
            str = temporalSource.sceneId;
        }
        String str2 = str;
        if ((i2 & 16) != 0) {
            iArr = temporalSource.framesByOutputLocal;
        }
        int[][] iArr2 = iArr;
        if ((i2 & 32) != 0) {
            map = temporalSource.frames;
        }
        return temporalSource.copy(transitionSpec, i3, jSONObject2, str2, iArr2, map);
    }

    /* renamed from: component1, reason: from getter */
    public final TransitionSpec getTransition() {
        return this.transition;
    }

    /* renamed from: component2, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component3, reason: from getter */
    public final JSONObject getParameters() {
        return this.parameters;
    }

    /* renamed from: component4, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component5, reason: from getter */
    public final int[][] getFramesByOutputLocal() {
        return this.framesByOutputLocal;
    }

    public final Map<Integer, Bitmap> component6() {
        return this.frames;
    }

    public final TemporalSource copy(TransitionSpec transition, int endFrameExcluded, JSONObject parameters, String sceneId, int[][] framesByOutputLocal, Map<Integer, Bitmap> frames) {
        Intrinsics.checkNotNullParameter(transition, "transition");
        Intrinsics.checkNotNullParameter(parameters, "parameters");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(framesByOutputLocal, "framesByOutputLocal");
        Intrinsics.checkNotNullParameter(frames, "frames");
        return new TemporalSource(transition, endFrameExcluded, parameters, sceneId, framesByOutputLocal, frames);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TemporalSource)) {
            return false;
        }
        TemporalSource temporalSource = (TemporalSource) other;
        return Intrinsics.areEqual(this.transition, temporalSource.transition) && this.endFrameExcluded == temporalSource.endFrameExcluded && Intrinsics.areEqual(this.parameters, temporalSource.parameters) && Intrinsics.areEqual(this.sceneId, temporalSource.sceneId) && Intrinsics.areEqual(this.framesByOutputLocal, temporalSource.framesByOutputLocal) && Intrinsics.areEqual(this.frames, temporalSource.frames);
    }

    public int hashCode() {
        return (((((((((this.transition.hashCode() * 31) + this.endFrameExcluded) * 31) + this.parameters.hashCode()) * 31) + this.sceneId.hashCode()) * 31) + Arrays.hashCode(this.framesByOutputLocal)) * 31) + this.frames.hashCode();
    }

    public String toString() {
        return "TemporalSource(transition=" + this.transition + ", endFrameExcluded=" + this.endFrameExcluded + ", parameters=" + this.parameters + ", sceneId=" + this.sceneId + ", framesByOutputLocal=" + Arrays.toString(this.framesByOutputLocal) + ", frames=" + this.frames + ")";
    }

    public TemporalSource(TransitionSpec transition, int i, JSONObject parameters, String sceneId, int[][] framesByOutputLocal, Map<Integer, Bitmap> frames) {
        Intrinsics.checkNotNullParameter(transition, "transition");
        Intrinsics.checkNotNullParameter(parameters, "parameters");
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(framesByOutputLocal, "framesByOutputLocal");
        Intrinsics.checkNotNullParameter(frames, "frames");
        this.transition = transition;
        this.endFrameExcluded = i;
        this.parameters = parameters;
        this.sceneId = sceneId;
        this.framesByOutputLocal = framesByOutputLocal;
        this.frames = frames;
    }

    public final TransitionSpec getTransition() {
        return this.transition;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final JSONObject getParameters() {
        return this.parameters;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final int[][] getFramesByOutputLocal() {
        return this.framesByOutputLocal;
    }

    public final Map<Integer, Bitmap> getFrames() {
        return this.frames;
    }

    public final void recycle() {
        for (Bitmap bitmap : this.frames.values()) {
            if (!bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
    }
}
