package com.vitrinevideo.engine.interpreter;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: FounderAudioApprovalParser.kt */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\"\n\u0002\u0010\b\n\u0002\b\u0010\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000e\b\u0086\b\u0018\u00002\u00020\u0001BS\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b\u0012\f\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\u0006\u0010\f\u001a\u00020\u0003¢\u0006\u0004\b\r\u0010\u000eJ\u000e\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001cJ\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0003HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\u000f\u0010!\u001a\b\u0012\u0004\u0012\u00020\t0\bHÆ\u0003J\u000f\u0010\"\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\t\u0010$\u001a\u00020\u0003HÆ\u0003Je\u0010%\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u000e\b\u0002\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\u0003HÆ\u0001J\u0013\u0010&\u001a\u00020\u001a2\b\u0010'\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010(\u001a\u00020\tHÖ\u0001J\t\u0010)\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0010R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0010R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0010¨\u0006*"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/FounderAudioApproval;", "", "approvalId", "", "declarationDate", "profileId", "templateId", "approvedTrackNumbers", "", "", "approvedFiles", "technicalMixStateInSource", "declaration", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;Ljava/util/Set;Ljava/lang/String;Ljava/lang/String;)V", "getApprovalId", "()Ljava/lang/String;", "getDeclarationDate", "getProfileId", "getTemplateId", "getApprovedTrackNumbers", "()Ljava/util/Set;", "getApprovedFiles", "getTechnicalMixStateInSource", "getDeclaration", "covers", "", "profile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "equals", "other", "hashCode", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final /* data */ class FounderAudioApproval {
    private final String approvalId;
    private final Set<String> approvedFiles;
    private final Set<Integer> approvedTrackNumbers;
    private final String declaration;
    private final String declarationDate;
    private final String profileId;
    private final String technicalMixStateInSource;
    private final String templateId;

    /* renamed from: component1, reason: from getter */
    public final String getApprovalId() {
        return this.approvalId;
    }

    /* renamed from: component2, reason: from getter */
    public final String getDeclarationDate() {
        return this.declarationDate;
    }

    /* renamed from: component3, reason: from getter */
    public final String getProfileId() {
        return this.profileId;
    }

    /* renamed from: component4, reason: from getter */
    public final String getTemplateId() {
        return this.templateId;
    }

    public final Set<Integer> component5() {
        return this.approvedTrackNumbers;
    }

    public final Set<String> component6() {
        return this.approvedFiles;
    }

    /* renamed from: component7, reason: from getter */
    public final String getTechnicalMixStateInSource() {
        return this.technicalMixStateInSource;
    }

    /* renamed from: component8, reason: from getter */
    public final String getDeclaration() {
        return this.declaration;
    }

    public final FounderAudioApproval copy(String approvalId, String declarationDate, String profileId, String templateId, Set<Integer> approvedTrackNumbers, Set<String> approvedFiles, String technicalMixStateInSource, String declaration) {
        Intrinsics.checkNotNullParameter(approvalId, "approvalId");
        Intrinsics.checkNotNullParameter(declarationDate, "declarationDate");
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(approvedTrackNumbers, "approvedTrackNumbers");
        Intrinsics.checkNotNullParameter(approvedFiles, "approvedFiles");
        Intrinsics.checkNotNullParameter(technicalMixStateInSource, "technicalMixStateInSource");
        Intrinsics.checkNotNullParameter(declaration, "declaration");
        return new FounderAudioApproval(approvalId, declarationDate, profileId, templateId, approvedTrackNumbers, approvedFiles, technicalMixStateInSource, declaration);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FounderAudioApproval)) {
            return false;
        }
        FounderAudioApproval founderAudioApproval = (FounderAudioApproval) other;
        return Intrinsics.areEqual(this.approvalId, founderAudioApproval.approvalId) && Intrinsics.areEqual(this.declarationDate, founderAudioApproval.declarationDate) && Intrinsics.areEqual(this.profileId, founderAudioApproval.profileId) && Intrinsics.areEqual(this.templateId, founderAudioApproval.templateId) && Intrinsics.areEqual(this.approvedTrackNumbers, founderAudioApproval.approvedTrackNumbers) && Intrinsics.areEqual(this.approvedFiles, founderAudioApproval.approvedFiles) && Intrinsics.areEqual(this.technicalMixStateInSource, founderAudioApproval.technicalMixStateInSource) && Intrinsics.areEqual(this.declaration, founderAudioApproval.declaration);
    }

    public int hashCode() {
        return (((((((((((((this.approvalId.hashCode() * 31) + this.declarationDate.hashCode()) * 31) + this.profileId.hashCode()) * 31) + this.templateId.hashCode()) * 31) + this.approvedTrackNumbers.hashCode()) * 31) + this.approvedFiles.hashCode()) * 31) + this.technicalMixStateInSource.hashCode()) * 31) + this.declaration.hashCode();
    }

    public String toString() {
        return "FounderAudioApproval(approvalId=" + this.approvalId + ", declarationDate=" + this.declarationDate + ", profileId=" + this.profileId + ", templateId=" + this.templateId + ", approvedTrackNumbers=" + this.approvedTrackNumbers + ", approvedFiles=" + this.approvedFiles + ", technicalMixStateInSource=" + this.technicalMixStateInSource + ", declaration=" + this.declaration + ")";
    }

    public FounderAudioApproval(String approvalId, String declarationDate, String profileId, String templateId, Set<Integer> approvedTrackNumbers, Set<String> approvedFiles, String technicalMixStateInSource, String declaration) {
        Intrinsics.checkNotNullParameter(approvalId, "approvalId");
        Intrinsics.checkNotNullParameter(declarationDate, "declarationDate");
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        Intrinsics.checkNotNullParameter(approvedTrackNumbers, "approvedTrackNumbers");
        Intrinsics.checkNotNullParameter(approvedFiles, "approvedFiles");
        Intrinsics.checkNotNullParameter(technicalMixStateInSource, "technicalMixStateInSource");
        Intrinsics.checkNotNullParameter(declaration, "declaration");
        this.approvalId = approvalId;
        this.declarationDate = declarationDate;
        this.profileId = profileId;
        this.templateId = templateId;
        this.approvedTrackNumbers = approvedTrackNumbers;
        this.approvedFiles = approvedFiles;
        this.technicalMixStateInSource = technicalMixStateInSource;
        this.declaration = declaration;
    }

    public final String getApprovalId() {
        return this.approvalId;
    }

    public final String getDeclarationDate() {
        return this.declarationDate;
    }

    public final String getProfileId() {
        return this.profileId;
    }

    public final String getTemplateId() {
        return this.templateId;
    }

    public final Set<Integer> getApprovedTrackNumbers() {
        return this.approvedTrackNumbers;
    }

    public final Set<String> getApprovedFiles() {
        return this.approvedFiles;
    }

    public final String getTechnicalMixStateInSource() {
        return this.technicalMixStateInSource;
    }

    public final String getDeclaration() {
        return this.declaration;
    }

    public final boolean covers(AudioProfileSpec profile) {
        Intrinsics.checkNotNullParameter(profile, "profile");
        if (Intrinsics.areEqual(profile.getId(), this.profileId) && !this.approvedTrackNumbers.isEmpty() && !profile.getTracks().isEmpty()) {
            List<ApprovedTrack> tracks = profile.getTracks();
            if (!(tracks instanceof Collection) || !tracks.isEmpty()) {
                for (ApprovedTrack approvedTrack : tracks) {
                    if (!this.approvedTrackNumbers.contains(Integer.valueOf(approvedTrack.getNumber())) || !this.approvedFiles.contains(approvedTrack.getRelativePath())) {
                    }
                }
            }
            return true;
        }
        return false;
    }
}
