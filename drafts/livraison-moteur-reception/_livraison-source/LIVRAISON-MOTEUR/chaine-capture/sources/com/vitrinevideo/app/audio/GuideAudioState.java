package com.vitrinevideo.app.audio;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.coroutines.scheduling.WorkQueueKt;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: GuideAudioPlayer.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0018\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BQ\u0012\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\b\u0012\b\b\u0002\u0010\t\u001a\u00020\b\u0012\b\b\u0002\u0010\n\u001a\u00020\b\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u0003¢\u0006\u0004\b\f\u0010\rJ\u0006\u0010\u0015\u001a\u00020\u0003J\u000b\u0010\u0016\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0018\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0019\u001a\u00020\bHÆ\u0003J\t\u0010\u001a\u001a\u00020\bHÆ\u0003J\t\u0010\u001b\u001a\u00020\bHÆ\u0003J\u000b\u0010\u001c\u001a\u0004\u0018\u00010\u0003HÆ\u0003JS\u0010\u001d\u001a\u00020\u00002\n\b\u0002\u0010\u0002\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\b2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u0003HÆ\u0001J\u0013\u0010\u001e\u001a\u00020\b2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010 \u001a\u00020!HÖ\u0001J\t\u0010\"\u001a\u00020\u0003HÖ\u0001R\u0013\u0010\u0002\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0011R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\u0013R\u0011\u0010\t\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\u0013R\u0011\u0010\n\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u0013R\u0013\u0010\u000b\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u000f¨\u0006#"}, d2 = {"Lcom/vitrinevideo/app/audio/GuideAudioState;", "", "assetPath", "", "durationMs", "", "positionMs", "isPlaying", "", "isEnded", "isPrepared", "errorMessage", "<init>", "(Ljava/lang/String;JJZZZLjava/lang/String;)V", "getAssetPath", "()Ljava/lang/String;", "getDurationMs", "()J", "getPositionMs", "()Z", "getErrorMessage", "toJson", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "other", "hashCode", "", "toString", "vitrine-video-app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class GuideAudioState {
    private final String assetPath;
    private final long durationMs;
    private final String errorMessage;
    private final boolean isEnded;
    private final boolean isPlaying;
    private final boolean isPrepared;
    private final long positionMs;

    public GuideAudioState() {
        this(null, 0L, 0L, false, false, false, null, WorkQueueKt.MASK, null);
    }

    /* renamed from: component1, reason: from getter */
    public final String getAssetPath() {
        return this.assetPath;
    }

    /* renamed from: component2, reason: from getter */
    public final long getDurationMs() {
        return this.durationMs;
    }

    /* renamed from: component3, reason: from getter */
    public final long getPositionMs() {
        return this.positionMs;
    }

    /* renamed from: component4, reason: from getter */
    public final boolean getIsPlaying() {
        return this.isPlaying;
    }

    /* renamed from: component5, reason: from getter */
    public final boolean getIsEnded() {
        return this.isEnded;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getIsPrepared() {
        return this.isPrepared;
    }

    /* renamed from: component7, reason: from getter */
    public final String getErrorMessage() {
        return this.errorMessage;
    }

    public final GuideAudioState copy(String assetPath, long durationMs, long positionMs, boolean isPlaying, boolean isEnded, boolean isPrepared, String errorMessage) {
        return new GuideAudioState(assetPath, durationMs, positionMs, isPlaying, isEnded, isPrepared, errorMessage);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GuideAudioState)) {
            return false;
        }
        GuideAudioState guideAudioState = (GuideAudioState) other;
        return Intrinsics.areEqual(this.assetPath, guideAudioState.assetPath) && this.durationMs == guideAudioState.durationMs && this.positionMs == guideAudioState.positionMs && this.isPlaying == guideAudioState.isPlaying && this.isEnded == guideAudioState.isEnded && this.isPrepared == guideAudioState.isPrepared && Intrinsics.areEqual(this.errorMessage, guideAudioState.errorMessage);
    }

    public int hashCode() {
        String str = this.assetPath;
        int iHashCode = (((((((((((str == null ? 0 : str.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.durationMs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.positionMs)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.isPlaying)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.isEnded)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.isPrepared)) * 31;
        String str2 = this.errorMessage;
        return iHashCode + (str2 != null ? str2.hashCode() : 0);
    }

    public String toString() {
        return "GuideAudioState(assetPath=" + this.assetPath + ", durationMs=" + this.durationMs + ", positionMs=" + this.positionMs + ", isPlaying=" + this.isPlaying + ", isEnded=" + this.isEnded + ", isPrepared=" + this.isPrepared + ", errorMessage=" + this.errorMessage + ")";
    }

    public GuideAudioState(String str, long j, long j2, boolean z, boolean z2, boolean z3, String str2) {
        this.assetPath = str;
        this.durationMs = j;
        this.positionMs = j2;
        this.isPlaying = z;
        this.isEnded = z2;
        this.isPrepared = z3;
        this.errorMessage = str2;
    }

    public /* synthetic */ GuideAudioState(String str, long j, long j2, boolean z, boolean z2, boolean z3, String str2, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? null : str, (i & 2) != 0 ? 0L : j, (i & 4) == 0 ? j2 : 0L, (i & 8) != 0 ? false : z, (i & 16) != 0 ? false : z2, (i & 32) == 0 ? z3 : false, (i & 64) == 0 ? str2 : null);
    }

    public final String getAssetPath() {
        return this.assetPath;
    }

    public final long getDurationMs() {
        return this.durationMs;
    }

    public final long getPositionMs() {
        return this.positionMs;
    }

    public final boolean isPlaying() {
        return this.isPlaying;
    }

    public final boolean isEnded() {
        return this.isEnded;
    }

    public final boolean isPrepared() {
        return this.isPrepared;
    }

    public final String getErrorMessage() {
        return this.errorMessage;
    }

    public final String toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        String str = this.assetPath;
        if (str == null) {
            str = "";
        }
        jSONObject.put("assetPath", str);
        jSONObject.put("durationMs", this.durationMs);
        jSONObject.put("positionMs", this.positionMs);
        jSONObject.put("durationSec", this.durationMs / 1000.0d);
        jSONObject.put("currentSec", this.positionMs / 1000.0d);
        jSONObject.put("playing", this.isPlaying);
        jSONObject.put("ended", this.isEnded);
        jSONObject.put("ready", this.isPrepared);
        String str2 = this.errorMessage;
        jSONObject.put("error", str2 != null ? str2 : "");
        String string = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        return string;
    }
}
