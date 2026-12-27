package com.vitrinevideo.engine.capture;

import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: GuidedCaptureContract.kt */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b@\b\u0086\b\u0018\u00002\u00020\u0001BÕ\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u0012\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u0012\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u0005\u0012\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u000f\u001a\u00020\u0010\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0012\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0013\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0014\u001a\u00020\u0005\u0012\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u0003\u0012\b\b\u0002\u0010\u0018\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0019\u001a\u00020\u0005¢\u0006\u0004\b\u001a\u0010\u001bJ\t\u00106\u001a\u00020\u0003HÆ\u0003J\t\u00107\u001a\u00020\u0005HÆ\u0003J\t\u00108\u001a\u00020\u0003HÆ\u0003J\t\u00109\u001a\u00020\u0005HÆ\u0003J\t\u0010:\u001a\u00020\u0005HÆ\u0003J\t\u0010;\u001a\u00020\u0005HÆ\u0003J\u000f\u0010<\u001a\b\u0012\u0004\u0012\u00020\u00050\u000bHÆ\u0003J\u000f\u0010=\u001a\b\u0012\u0004\u0012\u00020\u00050\u000bHÆ\u0003J\u000b\u0010>\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\u000b\u0010?\u001a\u0004\u0018\u00010\u0005HÆ\u0003J\t\u0010@\u001a\u00020\u0010HÆ\u0003J\t\u0010A\u001a\u00020\u0003HÆ\u0003J\t\u0010B\u001a\u00020\u0005HÆ\u0003J\t\u0010C\u001a\u00020\u0005HÆ\u0003J\t\u0010D\u001a\u00020\u0005HÆ\u0003J\u0010\u0010E\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u00100J\u0010\u0010F\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u00100J\u0010\u0010G\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u00100J\t\u0010H\u001a\u00020\u0005HÆ\u0003J\t\u0010I\u001a\u00020\u0005HÆ\u0003Jì\u0001\u0010J\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00052\b\b\u0002\u0010\b\u001a\u00020\u00052\b\b\u0002\u0010\t\u001a\u00020\u00052\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\u000e\b\u0002\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b2\n\b\u0002\u0010\r\u001a\u0004\u0018\u00010\u00052\n\b\u0002\u0010\u000e\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\u00032\b\b\u0002\u0010\u0012\u001a\u00020\u00052\b\b\u0002\u0010\u0013\u001a\u00020\u00052\b\b\u0002\u0010\u0014\u001a\u00020\u00052\n\b\u0002\u0010\u0015\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0016\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\u0017\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\u0018\u001a\u00020\u00052\b\b\u0002\u0010\u0019\u001a\u00020\u0005HÆ\u0001¢\u0006\u0002\u0010KJ\u0013\u0010L\u001a\u00020\u00102\b\u0010M\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010N\u001a\u00020\u0003HÖ\u0001J\t\u0010O\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001dR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001fR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b \u0010\u001dR\u0011\u0010\u0007\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u001fR\u0011\u0010\b\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u001fR\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\u001fR\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b¢\u0006\b\n\u0000\u001a\u0004\b$\u0010%R\u0017\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b¢\u0006\b\n\u0000\u001a\u0004\b&\u0010%R\u0013\u0010\r\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b'\u0010\u001fR\u0013\u0010\u000e\u001a\u0004\u0018\u00010\u0005¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u001fR\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b)\u0010*R\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b+\u0010\u001dR\u0011\u0010\u0012\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b,\u0010\u001fR\u0011\u0010\u0013\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b-\u0010\u001fR\u0011\u0010\u0014\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b.\u0010\u001fR\u0015\u0010\u0015\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u00101\u001a\u0004\b/\u00100R\u0015\u0010\u0016\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u00101\u001a\u0004\b2\u00100R\u0015\u0010\u0017\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u00101\u001a\u0004\b3\u00100R\u0011\u0010\u0018\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b4\u0010\u001fR\u0011\u0010\u0019\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b5\u0010\u001f¨\u0006P"}, d2 = {"Lcom/vitrinevideo/engine/capture/SceneCaptureGuideSpec;", "", "sceneNumber", "", "sceneId", "", "durationSec", "title", "onScreenPrompt", "whatToFilm", "thingsToFilm", "", "thingsToAvoid", "guideImageRelPath", "guideAudioRelPath", "microphoneActive", "", "keptDurationSec", "filmingInstruction", "spokenGuidance", "exampleSpeech", "guideScreenNumber", "recordScreenNumber", "reviewScreenNumber", "reviewInstruction", "reviewButtonLabel", "<init>", "(ILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)V", "getSceneNumber", "()I", "getSceneId", "()Ljava/lang/String;", "getDurationSec", "getTitle", "getOnScreenPrompt", "getWhatToFilm", "getThingsToFilm", "()Ljava/util/List;", "getThingsToAvoid", "getGuideImageRelPath", "getGuideAudioRelPath", "getMicrophoneActive", "()Z", "getKeptDurationSec", "getFilmingInstruction", "getSpokenGuidance", "getExampleSpeech", "getGuideScreenNumber", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getRecordScreenNumber", "getReviewScreenNumber", "getReviewInstruction", "getReviewButtonLabel", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "component12", "component13", "component14", "component15", "component16", "component17", "component18", "component19", "component20", "copy", "(ILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/String;Ljava/lang/String;)Lcom/vitrinevideo/engine/capture/SceneCaptureGuideSpec;", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class SceneCaptureGuideSpec {
    private final int durationSec;
    private final String exampleSpeech;
    private final String filmingInstruction;
    private final String guideAudioRelPath;
    private final String guideImageRelPath;
    private final Integer guideScreenNumber;
    private final int keptDurationSec;
    private final boolean microphoneActive;
    private final String onScreenPrompt;
    private final Integer recordScreenNumber;
    private final String reviewButtonLabel;
    private final String reviewInstruction;
    private final Integer reviewScreenNumber;
    private final String sceneId;
    private final int sceneNumber;
    private final String spokenGuidance;
    private final List<String> thingsToAvoid;
    private final List<String> thingsToFilm;
    private final String title;
    private final String whatToFilm;

    /* renamed from: component1, reason: from getter */
    public final int getSceneNumber() {
        return this.sceneNumber;
    }

    /* renamed from: component10, reason: from getter */
    public final String getGuideAudioRelPath() {
        return this.guideAudioRelPath;
    }

    /* renamed from: component11, reason: from getter */
    public final boolean getMicrophoneActive() {
        return this.microphoneActive;
    }

    /* renamed from: component12, reason: from getter */
    public final int getKeptDurationSec() {
        return this.keptDurationSec;
    }

    /* renamed from: component13, reason: from getter */
    public final String getFilmingInstruction() {
        return this.filmingInstruction;
    }

    /* renamed from: component14, reason: from getter */
    public final String getSpokenGuidance() {
        return this.spokenGuidance;
    }

    /* renamed from: component15, reason: from getter */
    public final String getExampleSpeech() {
        return this.exampleSpeech;
    }

    /* renamed from: component16, reason: from getter */
    public final Integer getGuideScreenNumber() {
        return this.guideScreenNumber;
    }

    /* renamed from: component17, reason: from getter */
    public final Integer getRecordScreenNumber() {
        return this.recordScreenNumber;
    }

    /* renamed from: component18, reason: from getter */
    public final Integer getReviewScreenNumber() {
        return this.reviewScreenNumber;
    }

    /* renamed from: component19, reason: from getter */
    public final String getReviewInstruction() {
        return this.reviewInstruction;
    }

    /* renamed from: component2, reason: from getter */
    public final String getSceneId() {
        return this.sceneId;
    }

    /* renamed from: component20, reason: from getter */
    public final String getReviewButtonLabel() {
        return this.reviewButtonLabel;
    }

    /* renamed from: component3, reason: from getter */
    public final int getDurationSec() {
        return this.durationSec;
    }

    /* renamed from: component4, reason: from getter */
    public final String getTitle() {
        return this.title;
    }

    /* renamed from: component5, reason: from getter */
    public final String getOnScreenPrompt() {
        return this.onScreenPrompt;
    }

    /* renamed from: component6, reason: from getter */
    public final String getWhatToFilm() {
        return this.whatToFilm;
    }

    public final List<String> component7() {
        return this.thingsToFilm;
    }

    public final List<String> component8() {
        return this.thingsToAvoid;
    }

    /* renamed from: component9, reason: from getter */
    public final String getGuideImageRelPath() {
        return this.guideImageRelPath;
    }

    public final SceneCaptureGuideSpec copy(int sceneNumber, String sceneId, int durationSec, String title, String onScreenPrompt, String whatToFilm, List<String> thingsToFilm, List<String> thingsToAvoid, String guideImageRelPath, String guideAudioRelPath, boolean microphoneActive, int keptDurationSec, String filmingInstruction, String spokenGuidance, String exampleSpeech, Integer guideScreenNumber, Integer recordScreenNumber, Integer reviewScreenNumber, String reviewInstruction, String reviewButtonLabel) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(onScreenPrompt, "onScreenPrompt");
        Intrinsics.checkNotNullParameter(whatToFilm, "whatToFilm");
        Intrinsics.checkNotNullParameter(thingsToFilm, "thingsToFilm");
        Intrinsics.checkNotNullParameter(thingsToAvoid, "thingsToAvoid");
        Intrinsics.checkNotNullParameter(filmingInstruction, "filmingInstruction");
        Intrinsics.checkNotNullParameter(spokenGuidance, "spokenGuidance");
        Intrinsics.checkNotNullParameter(exampleSpeech, "exampleSpeech");
        Intrinsics.checkNotNullParameter(reviewInstruction, "reviewInstruction");
        Intrinsics.checkNotNullParameter(reviewButtonLabel, "reviewButtonLabel");
        return new SceneCaptureGuideSpec(sceneNumber, sceneId, durationSec, title, onScreenPrompt, whatToFilm, thingsToFilm, thingsToAvoid, guideImageRelPath, guideAudioRelPath, microphoneActive, keptDurationSec, filmingInstruction, spokenGuidance, exampleSpeech, guideScreenNumber, recordScreenNumber, reviewScreenNumber, reviewInstruction, reviewButtonLabel);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SceneCaptureGuideSpec)) {
            return false;
        }
        SceneCaptureGuideSpec sceneCaptureGuideSpec = (SceneCaptureGuideSpec) other;
        return this.sceneNumber == sceneCaptureGuideSpec.sceneNumber && Intrinsics.areEqual(this.sceneId, sceneCaptureGuideSpec.sceneId) && this.durationSec == sceneCaptureGuideSpec.durationSec && Intrinsics.areEqual(this.title, sceneCaptureGuideSpec.title) && Intrinsics.areEqual(this.onScreenPrompt, sceneCaptureGuideSpec.onScreenPrompt) && Intrinsics.areEqual(this.whatToFilm, sceneCaptureGuideSpec.whatToFilm) && Intrinsics.areEqual(this.thingsToFilm, sceneCaptureGuideSpec.thingsToFilm) && Intrinsics.areEqual(this.thingsToAvoid, sceneCaptureGuideSpec.thingsToAvoid) && Intrinsics.areEqual(this.guideImageRelPath, sceneCaptureGuideSpec.guideImageRelPath) && Intrinsics.areEqual(this.guideAudioRelPath, sceneCaptureGuideSpec.guideAudioRelPath) && this.microphoneActive == sceneCaptureGuideSpec.microphoneActive && this.keptDurationSec == sceneCaptureGuideSpec.keptDurationSec && Intrinsics.areEqual(this.filmingInstruction, sceneCaptureGuideSpec.filmingInstruction) && Intrinsics.areEqual(this.spokenGuidance, sceneCaptureGuideSpec.spokenGuidance) && Intrinsics.areEqual(this.exampleSpeech, sceneCaptureGuideSpec.exampleSpeech) && Intrinsics.areEqual(this.guideScreenNumber, sceneCaptureGuideSpec.guideScreenNumber) && Intrinsics.areEqual(this.recordScreenNumber, sceneCaptureGuideSpec.recordScreenNumber) && Intrinsics.areEqual(this.reviewScreenNumber, sceneCaptureGuideSpec.reviewScreenNumber) && Intrinsics.areEqual(this.reviewInstruction, sceneCaptureGuideSpec.reviewInstruction) && Intrinsics.areEqual(this.reviewButtonLabel, sceneCaptureGuideSpec.reviewButtonLabel);
    }

    public int hashCode() {
        int iHashCode = ((((((((((((((this.sceneNumber * 31) + this.sceneId.hashCode()) * 31) + this.durationSec) * 31) + this.title.hashCode()) * 31) + this.onScreenPrompt.hashCode()) * 31) + this.whatToFilm.hashCode()) * 31) + this.thingsToFilm.hashCode()) * 31) + this.thingsToAvoid.hashCode()) * 31;
        String str = this.guideImageRelPath;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.guideAudioRelPath;
        int iHashCode3 = (((((((((((iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.microphoneActive)) * 31) + this.keptDurationSec) * 31) + this.filmingInstruction.hashCode()) * 31) + this.spokenGuidance.hashCode()) * 31) + this.exampleSpeech.hashCode()) * 31;
        Integer num = this.guideScreenNumber;
        int iHashCode4 = (iHashCode3 + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.recordScreenNumber;
        int iHashCode5 = (iHashCode4 + (num2 == null ? 0 : num2.hashCode())) * 31;
        Integer num3 = this.reviewScreenNumber;
        return ((((iHashCode5 + (num3 != null ? num3.hashCode() : 0)) * 31) + this.reviewInstruction.hashCode()) * 31) + this.reviewButtonLabel.hashCode();
    }

    public String toString() {
        return "SceneCaptureGuideSpec(sceneNumber=" + this.sceneNumber + ", sceneId=" + this.sceneId + ", durationSec=" + this.durationSec + ", title=" + this.title + ", onScreenPrompt=" + this.onScreenPrompt + ", whatToFilm=" + this.whatToFilm + ", thingsToFilm=" + this.thingsToFilm + ", thingsToAvoid=" + this.thingsToAvoid + ", guideImageRelPath=" + this.guideImageRelPath + ", guideAudioRelPath=" + this.guideAudioRelPath + ", microphoneActive=" + this.microphoneActive + ", keptDurationSec=" + this.keptDurationSec + ", filmingInstruction=" + this.filmingInstruction + ", spokenGuidance=" + this.spokenGuidance + ", exampleSpeech=" + this.exampleSpeech + ", guideScreenNumber=" + this.guideScreenNumber + ", recordScreenNumber=" + this.recordScreenNumber + ", reviewScreenNumber=" + this.reviewScreenNumber + ", reviewInstruction=" + this.reviewInstruction + ", reviewButtonLabel=" + this.reviewButtonLabel + ")";
    }

    public SceneCaptureGuideSpec(int i, String sceneId, int i2, String title, String onScreenPrompt, String whatToFilm, List<String> thingsToFilm, List<String> thingsToAvoid, String str, String str2, boolean z, int i3, String filmingInstruction, String spokenGuidance, String exampleSpeech, Integer num, Integer num2, Integer num3, String reviewInstruction, String reviewButtonLabel) {
        Intrinsics.checkNotNullParameter(sceneId, "sceneId");
        Intrinsics.checkNotNullParameter(title, "title");
        Intrinsics.checkNotNullParameter(onScreenPrompt, "onScreenPrompt");
        Intrinsics.checkNotNullParameter(whatToFilm, "whatToFilm");
        Intrinsics.checkNotNullParameter(thingsToFilm, "thingsToFilm");
        Intrinsics.checkNotNullParameter(thingsToAvoid, "thingsToAvoid");
        Intrinsics.checkNotNullParameter(filmingInstruction, "filmingInstruction");
        Intrinsics.checkNotNullParameter(spokenGuidance, "spokenGuidance");
        Intrinsics.checkNotNullParameter(exampleSpeech, "exampleSpeech");
        Intrinsics.checkNotNullParameter(reviewInstruction, "reviewInstruction");
        Intrinsics.checkNotNullParameter(reviewButtonLabel, "reviewButtonLabel");
        this.sceneNumber = i;
        this.sceneId = sceneId;
        this.durationSec = i2;
        this.title = title;
        this.onScreenPrompt = onScreenPrompt;
        this.whatToFilm = whatToFilm;
        this.thingsToFilm = thingsToFilm;
        this.thingsToAvoid = thingsToAvoid;
        this.guideImageRelPath = str;
        this.guideAudioRelPath = str2;
        this.microphoneActive = z;
        this.keptDurationSec = i3;
        this.filmingInstruction = filmingInstruction;
        this.spokenGuidance = spokenGuidance;
        this.exampleSpeech = exampleSpeech;
        this.guideScreenNumber = num;
        this.recordScreenNumber = num2;
        this.reviewScreenNumber = num3;
        this.reviewInstruction = reviewInstruction;
        this.reviewButtonLabel = reviewButtonLabel;
    }

    public /* synthetic */ SceneCaptureGuideSpec(int i, String str, int i2, String str2, String str3, String str4, List list, List list2, String str5, String str6, boolean z, int i3, String str7, String str8, String str9, Integer num, Integer num2, Integer num3, String str10, String str11, int i4, DefaultConstructorMarker defaultConstructorMarker) {
        this(i, str, i2, str2, str3, str4, list, list2, (i4 & 256) != 0 ? null : str5, (i4 & 512) != 0 ? null : str6, (i4 & 1024) != 0 ? true : z, (i4 & 2048) != 0 ? 0 : i3, (i4 & 4096) != 0 ? "" : str7, (i4 & 8192) != 0 ? "" : str8, (i4 & 16384) != 0 ? "" : str9, (32768 & i4) != 0 ? null : num, (65536 & i4) != 0 ? null : num2, (131072 & i4) != 0 ? null : num3, (262144 & i4) != 0 ? "" : str10, (i4 & 524288) != 0 ? "" : str11);
    }

    public final int getSceneNumber() {
        return this.sceneNumber;
    }

    public final String getSceneId() {
        return this.sceneId;
    }

    public final int getDurationSec() {
        return this.durationSec;
    }

    public final String getTitle() {
        return this.title;
    }

    public final String getOnScreenPrompt() {
        return this.onScreenPrompt;
    }

    public final String getWhatToFilm() {
        return this.whatToFilm;
    }

    public final List<String> getThingsToFilm() {
        return this.thingsToFilm;
    }

    public final List<String> getThingsToAvoid() {
        return this.thingsToAvoid;
    }

    public final String getGuideImageRelPath() {
        return this.guideImageRelPath;
    }

    public final String getGuideAudioRelPath() {
        return this.guideAudioRelPath;
    }

    public final boolean getMicrophoneActive() {
        return this.microphoneActive;
    }

    public final int getKeptDurationSec() {
        return this.keptDurationSec;
    }

    public final String getFilmingInstruction() {
        return this.filmingInstruction;
    }

    public final String getSpokenGuidance() {
        return this.spokenGuidance;
    }

    public final String getExampleSpeech() {
        return this.exampleSpeech;
    }

    public final Integer getGuideScreenNumber() {
        return this.guideScreenNumber;
    }

    public final Integer getRecordScreenNumber() {
        return this.recordScreenNumber;
    }

    public final Integer getReviewScreenNumber() {
        return this.reviewScreenNumber;
    }

    public final String getReviewInstruction() {
        return this.reviewInstruction;
    }

    public final String getReviewButtonLabel() {
        return this.reviewButtonLabel;
    }
}
