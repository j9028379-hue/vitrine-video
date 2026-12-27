package com.vitrinevideo.engine.interpreter;

import androidx.media3.extractor.text.ttml.TtmlNode;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0018\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0007\u001a\u00020\u0003\u0012\b\b\u0002\u0010\b\u001a\u00020\u0003\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\u0004\b\u000e\u0010\u000fJ\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0005HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\u000f\u0010!\u001a\b\u0012\u0004\u0012\u00020\u000b0\nHÆ\u0003J\u0010\u0010\"\u001a\u0004\u0018\u00010\rHÆ\u0003¢\u0006\u0002\u0010\u001aJ\\\u0010#\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00052\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u00032\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n2\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\rHÆ\u0001¢\u0006\u0002\u0010$J\u0013\u0010%\u001a\u00020&2\b\u0010'\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010(\u001a\u00020\u0005HÖ\u0001J\t\u0010)\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0006\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0013R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0011R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0011R\u0017\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0015\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\n\n\u0002\u0010\u001b\u001a\u0004\b\u0019\u0010\u001a¨\u0006*"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "", TtmlNode.ATTR_ID, "", "startFrame", "", "endFrameExcluded", "role", "raccordMode", "shots", "", "Lcom/vitrinevideo/engine/interpreter/CutSegmentSpec;", "minCaptureDurationUs", "", "<init>", "(Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/lang/Long;)V", "getId", "()Ljava/lang/String;", "getStartFrame", "()I", "getEndFrameExcluded", "getRole", "getRaccordMode", "getShots", "()Ljava/util/List;", "getMinCaptureDurationUs", "()Ljava/lang/Long;", "Ljava/lang/Long;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "(Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/lang/Long;)Lcom/vitrinevideo/engine/interpreter/SceneSpec;", "equals", "", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneSpec {
    private final int endFrameExcluded;
    private final String id;
    private final Long minCaptureDurationUs;
    private final String raccordMode;
    private final String role;
    private final List<CutSegmentSpec> shots;
    private final int startFrame;

    public static /* synthetic */ SceneSpec copy$default(SceneSpec sceneSpec, String str, int i, int i2, String str2, String str3, List list, Long l, int i3, Object obj) {
        if ((i3 & 1) != 0) {
            str = sceneSpec.id;
        }
        if ((i3 & 2) != 0) {
            i = sceneSpec.startFrame;
        }
        int i4 = i;
        if ((i3 & 4) != 0) {
            i2 = sceneSpec.endFrameExcluded;
        }
        int i5 = i2;
        if ((i3 & 8) != 0) {
            str2 = sceneSpec.role;
        }
        String str4 = str2;
        if ((i3 & 16) != 0) {
            str3 = sceneSpec.raccordMode;
        }
        String str5 = str3;
        if ((i3 & 32) != 0) {
            list = sceneSpec.shots;
        }
        List list2 = list;
        if ((i3 & 64) != 0) {
            l = sceneSpec.minCaptureDurationUs;
        }
        return sceneSpec.copy(str, i4, i5, str4, str5, list2, l);
    }

    /* renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* renamed from: component2, reason: from getter */
    public final int getStartFrame() {
        return this.startFrame;
    }

    /* renamed from: component3, reason: from getter */
    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    /* renamed from: component4, reason: from getter */
    public final String getRole() {
        return this.role;
    }

    /* renamed from: component5, reason: from getter */
    public final String getRaccordMode() {
        return this.raccordMode;
    }

    public final List<CutSegmentSpec> component6() {
        return this.shots;
    }

    /* renamed from: component7, reason: from getter */
    public final Long getMinCaptureDurationUs() {
        return this.minCaptureDurationUs;
    }

    public final SceneSpec copy(String id, int startFrame, int endFrameExcluded, String role, String raccordMode, List<CutSegmentSpec> shots, Long minCaptureDurationUs) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(role, "role");
        Intrinsics.checkNotNullParameter(raccordMode, "raccordMode");
        Intrinsics.checkNotNullParameter(shots, "shots");
        return new SceneSpec(id, startFrame, endFrameExcluded, role, raccordMode, shots, minCaptureDurationUs);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneSpec)) {
            return false;
        }
        SceneSpec sceneSpec = (SceneSpec) other;
        return Intrinsics.areEqual(this.id, sceneSpec.id) && this.startFrame == sceneSpec.startFrame && this.endFrameExcluded == sceneSpec.endFrameExcluded && Intrinsics.areEqual(this.role, sceneSpec.role) && Intrinsics.areEqual(this.raccordMode, sceneSpec.raccordMode) && Intrinsics.areEqual(this.shots, sceneSpec.shots) && Intrinsics.areEqual(this.minCaptureDurationUs, sceneSpec.minCaptureDurationUs);
    }

    public int hashCode() {
        int iHashCode = ((((((((((this.id.hashCode() * 31) + this.startFrame) * 31) + this.endFrameExcluded) * 31) + this.role.hashCode()) * 31) + this.raccordMode.hashCode()) * 31) + this.shots.hashCode()) * 31;
        Long l = this.minCaptureDurationUs;
        return iHashCode + (l == null ? 0 : l.hashCode());
    }

    public String toString() {
        return "SceneSpec(id=" + this.id + ", startFrame=" + this.startFrame + ", endFrameExcluded=" + this.endFrameExcluded + ", role=" + this.role + ", raccordMode=" + this.raccordMode + ", shots=" + this.shots + ", minCaptureDurationUs=" + this.minCaptureDurationUs + ")";
    }

    public SceneSpec(String id, int i, int i2, String role, String raccordMode, List<CutSegmentSpec> shots, Long l) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(role, "role");
        Intrinsics.checkNotNullParameter(raccordMode, "raccordMode");
        Intrinsics.checkNotNullParameter(shots, "shots");
        this.id = id;
        this.startFrame = i;
        this.endFrameExcluded = i2;
        this.role = role;
        this.raccordMode = raccordMode;
        this.shots = shots;
        this.minCaptureDurationUs = l;
    }

    public /* synthetic */ SceneSpec(String str, int i, int i2, String str2, String str3, List list, Long l, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, i, i2, (i3 & 8) != 0 ? "" : str2, (i3 & 16) != 0 ? "" : str3, list, (i3 & 64) != 0 ? null : l);
    }

    public final String getId() {
        return this.id;
    }

    public final int getStartFrame() {
        return this.startFrame;
    }

    public final int getEndFrameExcluded() {
        return this.endFrameExcluded;
    }

    public final String getRole() {
        return this.role;
    }

    public final String getRaccordMode() {
        return this.raccordMode;
    }

    public final List<CutSegmentSpec> getShots() {
        return this.shots;
    }

    public final Long getMinCaptureDurationUs() {
        return this.minCaptureDurationUs;
    }
}
