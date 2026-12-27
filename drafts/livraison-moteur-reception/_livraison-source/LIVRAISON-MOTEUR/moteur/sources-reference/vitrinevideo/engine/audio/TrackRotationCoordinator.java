package com.vitrinevideo.engine.audio;

import com.vitrinevideo.engine.interpreter.ApprovedTrack;
import com.vitrinevideo.engine.interpreter.AudioProfileSpec;
import com.vitrinevideo.engine.timeline.PreFlightValidator;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\"\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00050\t2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eJ.\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u00132\u000e\b\u0002\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00130\u0015J\u0010\u0010\u0016\u001a\u00020\u00052\u0006\u0010\u0017\u001a\u00020\nH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/vitrinevideo/engine/audio/TrackRotationCoordinator;", "", "store", "Lcom/vitrinevideo/engine/audio/RotationPersistence;", "resourcesDir", "Ljava/io/File;", "<init>", "(Lcom/vitrinevideo/engine/audio/RotationPersistence;Ljava/io/File;)V", "selectTrackForRender", "Lkotlin/Pair;", "Lcom/vitrinevideo/engine/interpreter/ApprovedTrack;", "profile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "runId", "", "commitAfterVerifiedRender", "", "profileId", "trackNumber", "", "approvedNumbers", "", "resolveTrackFile", "track", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class TrackRotationCoordinator {
    private final File resourcesDir;
    private final RotationPersistence store;

    public TrackRotationCoordinator(RotationPersistence store, File resourcesDir) {
        Intrinsics.checkNotNullParameter(store, "store");
        Intrinsics.checkNotNullParameter(resourcesDir, "resourcesDir");
        this.store = store;
        this.resourcesDir = resourcesDir;
    }

    public final Pair<ApprovedTrack, File> selectTrackForRender(AudioProfileSpec profile, String runId) {
        int iChoose$default;
        Object next;
        Intrinsics.checkNotNullParameter(profile, "profile");
        Intrinsics.checkNotNullParameter(runId, "runId");
        Integer numFindTrackForJob = this.store.findTrackForJob(profile.getId(), runId);
        List<Integer> approvedNumbers = profile.getApprovedNumbers();
        ArrayList arrayList = new ArrayList();
        for (Object obj : approvedNumbers) {
            int iIntValue = ((Number) obj).intValue();
            List<ApprovedTrack> tracks = profile.getTracks();
            if (!(tracks instanceof Collection) || !tracks.isEmpty()) {
                Iterator<T> it = tracks.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    if (((ApprovedTrack) it.next()).getNumber() == iIntValue) {
                        arrayList.add(obj);
                        break;
                    }
                }
            }
        }
        ArrayList arrayList2 = arrayList;
        if (arrayList2.isEmpty()) {
            throw new IllegalArgumentException(("Aucune piste approuvée avec fichier disponible pour " + profile.getId()).toString());
        }
        if (numFindTrackForJob != null) {
            iChoose$default = numFindTrackForJob.intValue();
        } else if (StringsKt.contains((CharSequence) profile.getRotationMode(), (CharSequence) "équilibré", true) || StringsKt.contains((CharSequence) profile.getRotationMode(), (CharSequence) "balanced", true)) {
            iChoose$default = BalancedAvailableTrackRotationAlgorithm.choose$default(BalancedAvailableTrackRotationAlgorithm.INSTANCE, arrayList2, this.store.getHistory(profile.getId()), null, 4, null);
        } else {
            iChoose$default = CyclicRotationAlgorithm.INSTANCE.nextTrackNumber(this.store.getLastTrack(profile.getId()), arrayList2);
        }
        Iterator<T> it2 = profile.getTracks().iterator();
        while (true) {
            if (!it2.hasNext()) {
                next = null;
                break;
            }
            next = it2.next();
            if (((ApprovedTrack) next).getNumber() == iChoose$default) {
                break;
            }
        }
        ApprovedTrack approvedTrack = (ApprovedTrack) next;
        if (approvedTrack == null) {
            throw new IllegalStateException("Piste #" + iChoose$default + " absente ou non redistribuable dans le profil " + profile.getId());
        }
        File fileResolveTrackFile = resolveTrackFile(approvedTrack);
        if (!fileResolveTrackFile.exists()) {
            throw new IllegalArgumentException(("Fichier audio introuvable: " + fileResolveTrackFile.getPath()).toString());
        }
        if (approvedTrack.getSha256().length() > 0 && !StringsKt.equals(PreFlightValidator.INSTANCE.sha256File(fileResolveTrackFile), approvedTrack.getSha256(), true)) {
            throw new IllegalArgumentException(("Empreinte SHA-256 audio invalide pour " + fileResolveTrackFile.getName()).toString());
        }
        return TuplesKt.to(approvedTrack, fileResolveTrackFile);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void commitAfterVerifiedRender$default(TrackRotationCoordinator trackRotationCoordinator, String str, String str2, int i, List list, int i2, Object obj) {
        if ((i2 & 8) != 0) {
            list = CollectionsKt.emptyList();
        }
        trackRotationCoordinator.commitAfterVerifiedRender(str, str2, i, list);
    }

    public final void commitAfterVerifiedRender(String profileId, String runId, int trackNumber, List<Integer> approvedNumbers) {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(runId, "runId");
        Intrinsics.checkNotNullParameter(approvedNumbers, "approvedNumbers");
        if (!approvedNumbers.isEmpty()) {
            if (this.store.findTrackForJob(profileId, runId) != null) {
                return;
            } else {
                StrictMusicRotation.INSTANCE.assertSuccess(this.store.getLastTrack(profileId), approvedNumbers, trackNumber);
            }
        }
        this.store.recordSuccess(profileId, runId, trackNumber);
    }

    private final File resolveTrackFile(ApprovedTrack track) {
        File file = new File(this.resourcesDir, track.getRelativePath());
        if (file.exists()) {
            return file;
        }
        return new File(this.resourcesDir, "audio/" + track.getRelativePath());
    }
}
