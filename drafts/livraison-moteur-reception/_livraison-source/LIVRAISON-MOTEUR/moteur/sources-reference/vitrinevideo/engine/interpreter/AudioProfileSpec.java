package com.vitrinevideo.engine.interpreter;

import androidx.core.app.NotificationCompat;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: RenderPlan.kt */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b(\b\u0086\b\u0018\u00002\u00020\u0001B\u0085\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\u000b\u0012\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\b\u0012\u0006\u0010\u000f\u001a\u00020\u0010\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0003\u0012\u000e\b\u0002\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\t0\u0013\u0012\u000e\b\u0002\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013¢\u0006\u0004\b\u0015\u0010\u0016J\t\u0010*\u001a\u00020\u0003HÆ\u0003J\t\u0010+\u001a\u00020\u0003HÆ\u0003J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0003HÆ\u0003J\u000f\u0010.\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0003J\t\u0010/\u001a\u00020\u000bHÆ\u0003J\t\u00100\u001a\u00020\u000bHÆ\u0003J\u000f\u00101\u001a\b\u0012\u0004\u0012\u00020\u000e0\bHÆ\u0003J\t\u00102\u001a\u00020\u0010HÆ\u0003J\t\u00103\u001a\u00020\u0003HÆ\u0003J\u000f\u00104\u001a\b\u0012\u0004\u0012\u00020\t0\u0013HÆ\u0003J\u000f\u00105\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013HÆ\u0003J\u0099\u0001\u00106\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u000b2\u000e\b\u0002\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\b2\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\u00032\u000e\b\u0002\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\t0\u00132\u000e\b\u0002\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013HÆ\u0001J\u0013\u00107\u001a\u00020\u000b2\b\u00108\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00109\u001a\u00020\tHÖ\u0001J\t\u0010:\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0018R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0018R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\f\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001fR\u0017\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\b¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001dR\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010#R\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b$\u0010\u0018R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\t0\u0013¢\u0006\b\n\u0000\u001a\u0004\b%\u0010&R\u0017\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00030\u0013¢\u0006\b\n\u0000\u001a\u0004\b'\u0010&R\u0011\u0010(\u001a\u00020\u000b8F¢\u0006\u0006\u001a\u0004\b)\u0010\u001f¨\u0006;"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "", TtmlNode.ATTR_ID, "", "version", NotificationCompat.CATEGORY_STATUS, "rotationMode", "approvedNumbers", "", "", "voiceApproved", "", "mixApproved", "tracks", "Lcom/vitrinevideo/engine/interpreter/ApprovedTrack;", "mix", "Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "founderApprovalId", "founderApprovedTrackNumbers", "", "founderApprovedFiles", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;ZZLjava/util/List;Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;)V", "getId", "()Ljava/lang/String;", "getVersion", "getStatus", "getRotationMode", "getApprovedNumbers", "()Ljava/util/List;", "getVoiceApproved", "()Z", "getMixApproved", "getTracks", "getMix", "()Lcom/vitrinevideo/engine/interpreter/AudioMixConfig;", "getFounderApprovalId", "getFounderApprovedTrackNumbers", "()Ljava/util/Set;", "getFounderApprovedFiles", "hasFounderApprovedSelection", "getHasFounderApprovedSelection", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class AudioProfileSpec {
    private final List<Integer> approvedNumbers;
    private final String founderApprovalId;
    private final Set<String> founderApprovedFiles;
    private final Set<Integer> founderApprovedTrackNumbers;
    private final String id;
    private final AudioMixConfig mix;
    private final boolean mixApproved;
    private final String rotationMode;
    private final String status;
    private final List<ApprovedTrack> tracks;
    private final String version;
    private final boolean voiceApproved;

    /* renamed from: component1, reason: from getter */
    public final String getId() {
        return this.id;
    }

    /* renamed from: component10, reason: from getter */
    public final String getFounderApprovalId() {
        return this.founderApprovalId;
    }

    public final Set<Integer> component11() {
        return this.founderApprovedTrackNumbers;
    }

    public final Set<String> component12() {
        return this.founderApprovedFiles;
    }

    /* renamed from: component2, reason: from getter */
    public final String getVersion() {
        return this.version;
    }

    /* renamed from: component3, reason: from getter */
    public final String getStatus() {
        return this.status;
    }

    /* renamed from: component4, reason: from getter */
    public final String getRotationMode() {
        return this.rotationMode;
    }

    public final List<Integer> component5() {
        return this.approvedNumbers;
    }

    /* renamed from: component6, reason: from getter */
    public final boolean getVoiceApproved() {
        return this.voiceApproved;
    }

    /* renamed from: component7, reason: from getter */
    public final boolean getMixApproved() {
        return this.mixApproved;
    }

    public final List<ApprovedTrack> component8() {
        return this.tracks;
    }

    /* renamed from: component9, reason: from getter */
    public final AudioMixConfig getMix() {
        return this.mix;
    }

    public final AudioProfileSpec copy(String id, String version, String status, String rotationMode, List<Integer> approvedNumbers, boolean voiceApproved, boolean mixApproved, List<ApprovedTrack> tracks, AudioMixConfig mix, String founderApprovalId, Set<Integer> founderApprovedTrackNumbers, Set<String> founderApprovedFiles) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(rotationMode, "rotationMode");
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        Intrinsics.checkNotNullParameter(tracks, "tracks");
        Intrinsics.checkNotNullParameter(mix, "mix");
        Intrinsics.checkNotNullParameter(founderApprovalId, "founderApprovalId");
        Intrinsics.checkNotNullParameter(founderApprovedTrackNumbers, "founderApprovedTrackNumbers");
        Intrinsics.checkNotNullParameter(founderApprovedFiles, "founderApprovedFiles");
        return new AudioProfileSpec(id, version, status, rotationMode, approvedNumbers, voiceApproved, mixApproved, tracks, mix, founderApprovalId, founderApprovedTrackNumbers, founderApprovedFiles);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AudioProfileSpec)) {
            return false;
        }
        AudioProfileSpec audioProfileSpec = (AudioProfileSpec) other;
        return Intrinsics.areEqual(this.id, audioProfileSpec.id) && Intrinsics.areEqual(this.version, audioProfileSpec.version) && Intrinsics.areEqual(this.status, audioProfileSpec.status) && Intrinsics.areEqual(this.rotationMode, audioProfileSpec.rotationMode) && Intrinsics.areEqual(this.approvedNumbers, audioProfileSpec.approvedNumbers) && this.voiceApproved == audioProfileSpec.voiceApproved && this.mixApproved == audioProfileSpec.mixApproved && Intrinsics.areEqual(this.tracks, audioProfileSpec.tracks) && Intrinsics.areEqual(this.mix, audioProfileSpec.mix) && Intrinsics.areEqual(this.founderApprovalId, audioProfileSpec.founderApprovalId) && Intrinsics.areEqual(this.founderApprovedTrackNumbers, audioProfileSpec.founderApprovedTrackNumbers) && Intrinsics.areEqual(this.founderApprovedFiles, audioProfileSpec.founderApprovedFiles);
    }

    public int hashCode() {
        return (((((((((((((((((((((this.id.hashCode() * 31) + this.version.hashCode()) * 31) + this.status.hashCode()) * 31) + this.rotationMode.hashCode()) * 31) + this.approvedNumbers.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.voiceApproved)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.mixApproved)) * 31) + this.tracks.hashCode()) * 31) + this.mix.hashCode()) * 31) + this.founderApprovalId.hashCode()) * 31) + this.founderApprovedTrackNumbers.hashCode()) * 31) + this.founderApprovedFiles.hashCode();
    }

    public String toString() {
        return "AudioProfileSpec(id=" + this.id + ", version=" + this.version + ", status=" + this.status + ", rotationMode=" + this.rotationMode + ", approvedNumbers=" + this.approvedNumbers + ", voiceApproved=" + this.voiceApproved + ", mixApproved=" + this.mixApproved + ", tracks=" + this.tracks + ", mix=" + this.mix + ", founderApprovalId=" + this.founderApprovalId + ", founderApprovedTrackNumbers=" + this.founderApprovedTrackNumbers + ", founderApprovedFiles=" + this.founderApprovedFiles + ")";
    }

    public AudioProfileSpec(String id, String version, String status, String rotationMode, List<Integer> approvedNumbers, boolean z, boolean z2, List<ApprovedTrack> tracks, AudioMixConfig mix, String founderApprovalId, Set<Integer> founderApprovedTrackNumbers, Set<String> founderApprovedFiles) {
        Intrinsics.checkNotNullParameter(id, "id");
        Intrinsics.checkNotNullParameter(version, "version");
        Intrinsics.checkNotNullParameter(status, "status");
        Intrinsics.checkNotNullParameter(rotationMode, "rotationMode");
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        Intrinsics.checkNotNullParameter(tracks, "tracks");
        Intrinsics.checkNotNullParameter(mix, "mix");
        Intrinsics.checkNotNullParameter(founderApprovalId, "founderApprovalId");
        Intrinsics.checkNotNullParameter(founderApprovedTrackNumbers, "founderApprovedTrackNumbers");
        Intrinsics.checkNotNullParameter(founderApprovedFiles, "founderApprovedFiles");
        this.id = id;
        this.version = version;
        this.status = status;
        this.rotationMode = rotationMode;
        this.approvedNumbers = approvedNumbers;
        this.voiceApproved = z;
        this.mixApproved = z2;
        this.tracks = tracks;
        this.mix = mix;
        this.founderApprovalId = founderApprovalId;
        this.founderApprovedTrackNumbers = founderApprovedTrackNumbers;
        this.founderApprovedFiles = founderApprovedFiles;
    }

    public final String getId() {
        return this.id;
    }

    public final String getVersion() {
        return this.version;
    }

    public final String getStatus() {
        return this.status;
    }

    public final String getRotationMode() {
        return this.rotationMode;
    }

    public final List<Integer> getApprovedNumbers() {
        return this.approvedNumbers;
    }

    public final boolean getVoiceApproved() {
        return this.voiceApproved;
    }

    public final boolean getMixApproved() {
        return this.mixApproved;
    }

    public final List<ApprovedTrack> getTracks() {
        return this.tracks;
    }

    public final AudioMixConfig getMix() {
        return this.mix;
    }

    public /* synthetic */ AudioProfileSpec(String str, String str2, String str3, String str4, List list, boolean z, boolean z2, List list2, AudioMixConfig audioMixConfig, String str5, Set set, Set set2, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, str3, str4, list, z, z2, list2, audioMixConfig, (i & 512) != 0 ? "" : str5, (i & 1024) != 0 ? SetsKt.emptySet() : set, (i & 2048) != 0 ? SetsKt.emptySet() : set2);
    }

    public final String getFounderApprovalId() {
        return this.founderApprovalId;
    }

    public final Set<Integer> getFounderApprovedTrackNumbers() {
        return this.founderApprovedTrackNumbers;
    }

    public final Set<String> getFounderApprovedFiles() {
        return this.founderApprovedFiles;
    }

    public final boolean getHasFounderApprovedSelection() {
        if (!StringsKt.isBlank(this.founderApprovalId) && !this.founderApprovedTrackNumbers.isEmpty() && !this.tracks.isEmpty()) {
            List<ApprovedTrack> list = this.tracks;
            if (!(list instanceof Collection) || !list.isEmpty()) {
                for (ApprovedTrack approvedTrack : list) {
                    if (!this.founderApprovedTrackNumbers.contains(Integer.valueOf(approvedTrack.getNumber())) || !this.founderApprovedFiles.contains(approvedTrack.getRelativePath())) {
                    }
                }
            }
            return true;
        }
        return false;
    }
}
