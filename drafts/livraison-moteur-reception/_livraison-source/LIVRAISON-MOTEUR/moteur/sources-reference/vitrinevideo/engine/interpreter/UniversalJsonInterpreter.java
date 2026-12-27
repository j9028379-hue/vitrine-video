package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.core.app.FrameMetricsAggregator;
import androidx.core.view.MotionEventCompat;
import androidx.media3.exoplayer.RendererCapabilities;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.capabilities.EngineCapabilities;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: UniversalJsonInterpreter.kt */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J$\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0014\b\u0002\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\tJ$\u0010\u000b\u001a\u00020\u00052\u0006\u0010\f\u001a\u00020\n2\u0014\b\u0002\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\n0\tJ\u001a\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00072\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\nJ.\u0010\u0011\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0012\u001a\u0004\u0018\u00010\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u00072\b\u0010\u0010\u001a\u0004\u0018\u00010\n2\u0006\u0010\u0013\u001a\u00020\nJ$\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u000e2\b\u0010\u0010\u001a\u0004\u0018\u00010\n2\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\nJ\u001a\u0010\u0016\u001a\u00020\u000e2\u0006\u0010\f\u001a\u00020\n2\n\b\u0002\u0010\u0010\u001a\u0004\u0018\u00010\nJ\u0010\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0005H\u0002¨\u0006\u001a"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/UniversalJsonInterpreter;", "", "<init>", "()V", "parsePartition", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "partitionFile", "Ljava/io/File;", "supportingFiles", "", "", "parsePartitionJson", "rawJson", "parseAudioProfile", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "profileFile", "founderApprovalJson", "resolveAudioProfileForRender", "preparsedProfile", "templateId", "applyFounderAudioApproval", "profile", "parseAudioProfileJson", "validateStructuralIntegrity", "", "plan", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class UniversalJsonInterpreter {
    public static final UniversalJsonInterpreter INSTANCE = new UniversalJsonInterpreter();

    private UniversalJsonInterpreter() {
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ RenderPlan parsePartition$default(UniversalJsonInterpreter universalJsonInterpreter, File file, Map map, int i, Object obj) {
        if ((i & 2) != 0) {
            map = MapsKt.emptyMap();
        }
        return universalJsonInterpreter.parsePartition(file, map);
    }

    public final RenderPlan parsePartition(File partitionFile, Map<String, String> supportingFiles) {
        Intrinsics.checkNotNullParameter(partitionFile, "partitionFile");
        Intrinsics.checkNotNullParameter(supportingFiles, "supportingFiles");
        if (!partitionFile.exists()) {
            throw new IllegalArgumentException(("Fichier partition introuvable: " + partitionFile.getPath()).toString());
        }
        return parsePartitionJson(FilesKt.readText$default(partitionFile, null, 1, null), supportingFiles);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ RenderPlan parsePartitionJson$default(UniversalJsonInterpreter universalJsonInterpreter, String str, Map map, int i, Object obj) {
        if ((i & 2) != 0) {
            map = MapsKt.emptyMap();
        }
        return universalJsonInterpreter.parsePartitionJson(str, map);
    }

    public final RenderPlan parsePartitionJson(String rawJson, Map<String, String> supportingFiles) {
        RenderPlan renderPlan;
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        Intrinsics.checkNotNullParameter(supportingFiles, "supportingFiles");
        JSONObject jSONObject = new JSONObject(rawJson);
        if (BeautyT1PlanParser.INSTANCE.canParse(jSONObject)) {
            BeautyT1PlanParser beautyT1PlanParser = BeautyT1PlanParser.INSTANCE;
            String str = supportingFiles.get("config/t1-beaute.json");
            renderPlan = beautyT1PlanParser.parse(jSONObject, str != null ? new JSONObject(str) : null);
        } else if (ContratCandidatParser.INSTANCE.canParse(jSONObject)) {
            renderPlan = ContratCandidatParser.parse$default(ContratCandidatParser.INSTANCE, jSONObject, null, 2, null);
        } else if (PartitionV1Parser.INSTANCE.canParse(jSONObject)) {
            renderPlan = PartitionV1Parser.INSTANCE.parse(jSONObject);
        } else if (EngineeringSpecParser.INSTANCE.canParse(jSONObject)) {
            renderPlan = EngineeringSpecParser.INSTANCE.parse(jSONObject);
        } else if (EvidenceMontageContractParser.INSTANCE.canParse(jSONObject)) {
            renderPlan = EvidenceMontageContractParser.INSTANCE.parse(jSONObject, supportingFiles.get("render/film.py"));
        } else {
            throw new IllegalArgumentException("Format JSON de partition non reconnu");
        }
        EngineCapabilities.INSTANCE.assertSupported(renderPlan.getRequiredCapabilities(), renderPlan.getUnknownCapabilities());
        validateStructuralIntegrity(renderPlan);
        return renderPlan;
    }

    public static /* synthetic */ AudioProfileSpec parseAudioProfile$default(UniversalJsonInterpreter universalJsonInterpreter, File file, String str, int i, Object obj) {
        if ((i & 2) != 0) {
            str = null;
        }
        return universalJsonInterpreter.parseAudioProfile(file, str);
    }

    public final AudioProfileSpec parseAudioProfile(File profileFile, String founderApprovalJson) {
        Intrinsics.checkNotNullParameter(profileFile, "profileFile");
        if (!profileFile.exists()) {
            throw new IllegalArgumentException(("Fichier profil audio introuvable: " + profileFile.getPath()).toString());
        }
        return parseAudioProfileJson(FilesKt.readText$default(profileFile, null, 1, null), founderApprovalJson);
    }

    public final AudioProfileSpec resolveAudioProfileForRender(AudioProfileSpec preparsedProfile, File profileFile, String founderApprovalJson, String templateId) {
        Intrinsics.checkNotNullParameter(templateId, "templateId");
        if (preparsedProfile == null) {
            AudioProfileSpec audioProfile$default = profileFile != null ? parseAudioProfile$default(INSTANCE, profileFile, null, 2, null) : null;
            if (audioProfile$default == null) {
                return null;
            }
            preparsedProfile = audioProfile$default;
        }
        return applyFounderAudioApproval(preparsedProfile, founderApprovalJson, templateId);
    }

    public static /* synthetic */ AudioProfileSpec applyFounderAudioApproval$default(UniversalJsonInterpreter universalJsonInterpreter, AudioProfileSpec audioProfileSpec, String str, String str2, int i, Object obj) {
        if ((i & 4) != 0) {
            str2 = null;
        }
        return universalJsonInterpreter.applyFounderAudioApproval(audioProfileSpec, str, str2);
    }

    public final AudioProfileSpec applyFounderAudioApproval(AudioProfileSpec profile, String founderApprovalJson, String templateId) {
        Object objM792constructorimpl;
        String str;
        Intrinsics.checkNotNullParameter(profile, "profile");
        String str2 = founderApprovalJson;
        if (str2 != null && !StringsKt.isBlank(str2)) {
            try {
                Result.Companion companion = Result.INSTANCE;
                UniversalJsonInterpreter universalJsonInterpreter = this;
                objM792constructorimpl = Result.m792constructorimpl(FounderAudioApprovalParser.INSTANCE.parseAll(founderApprovalJson));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.INSTANCE;
                objM792constructorimpl = Result.m792constructorimpl(ResultKt.createFailure(th));
            }
            Object obj = null;
            if (Result.m798isFailureimpl(objM792constructorimpl)) {
                objM792constructorimpl = null;
            }
            List list = (List) objM792constructorimpl;
            if (list != null) {
                for (Object obj2 : list) {
                    FounderAudioApproval founderAudioApproval = (FounderAudioApproval) obj2;
                    if (Intrinsics.areEqual(founderAudioApproval.getProfileId(), profile.getId()) && ((str = templateId) == null || StringsKt.isBlank(str) || Intrinsics.areEqual(founderAudioApproval.getTemplateId(), templateId))) {
                        obj = obj2;
                        break;
                    }
                }
                FounderAudioApproval founderAudioApproval2 = (FounderAudioApproval) obj;
                if (founderAudioApproval2 != null) {
                    return profile.copy((FrameMetricsAggregator.EVERY_DURATION & 1) != 0 ? profile.id : null, (FrameMetricsAggregator.EVERY_DURATION & 2) != 0 ? profile.version : null, (FrameMetricsAggregator.EVERY_DURATION & 4) != 0 ? profile.status : null, (FrameMetricsAggregator.EVERY_DURATION & 8) != 0 ? profile.rotationMode : null, (FrameMetricsAggregator.EVERY_DURATION & 16) != 0 ? profile.approvedNumbers : null, (FrameMetricsAggregator.EVERY_DURATION & 32) != 0 ? profile.voiceApproved : false, (FrameMetricsAggregator.EVERY_DURATION & 64) != 0 ? profile.mixApproved : false, (FrameMetricsAggregator.EVERY_DURATION & 128) != 0 ? profile.tracks : null, (FrameMetricsAggregator.EVERY_DURATION & 256) != 0 ? profile.mix : null, (FrameMetricsAggregator.EVERY_DURATION & 512) != 0 ? profile.founderApprovalId : founderAudioApproval2.getApprovalId(), (FrameMetricsAggregator.EVERY_DURATION & 1024) != 0 ? profile.founderApprovedTrackNumbers : founderAudioApproval2.getApprovedTrackNumbers(), (FrameMetricsAggregator.EVERY_DURATION & 2048) != 0 ? profile.founderApprovedFiles : founderAudioApproval2.getApprovedFiles());
                }
            }
        }
        return profile;
    }

    public static /* synthetic */ AudioProfileSpec parseAudioProfileJson$default(UniversalJsonInterpreter universalJsonInterpreter, String str, String str2, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = null;
        }
        return universalJsonInterpreter.parseAudioProfileJson(str, str2);
    }

    public final AudioProfileSpec parseAudioProfileJson(String rawJson, String founderApprovalJson) throws JSONException {
        UniversalJsonInterpreter universalJsonInterpreter;
        String str;
        ApprovedTrack approvedTrack;
        Intrinsics.checkNotNullParameter(rawJson, "rawJson");
        JSONObject jSONObject = new JSONObject(rawJson);
        String strOptString = jSONObject.optString("statut", "validé");
        JSONArray jSONArray = jSONObject.getJSONArray("pistes_approuvees");
        IntRange intRangeUntil = RangesKt.until(0, jSONArray.length());
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
        Iterator<Integer> it = intRangeUntil.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(jSONArray.getInt(((IntIterator) it).nextInt())));
        }
        ArrayList arrayList2 = arrayList;
        JSONArray jSONArray2 = jSONObject.getJSONArray("pistes");
        IntRange intRangeUntil2 = RangesKt.until(0, jSONArray2.length());
        ArrayList arrayList3 = new ArrayList();
        Iterator<Integer> it2 = intRangeUntil2.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            JSONObject jSONObject2 = jSONArray2.getJSONObject(((IntIterator) it2).nextInt());
            String strOptString2 = jSONObject2.optString("fichier", "");
            Intrinsics.checkNotNull(strOptString2);
            String str2 = (StringsKt.isBlank(strOptString2) || Intrinsics.areEqual(strOptString2, "null")) ? null : strOptString2;
            if ((!jSONObject2.has("redistribution_mp3") || jSONObject2.optBoolean("redistribution_mp3")) && str2 != null) {
                int i = jSONObject2.getInt("numero");
                String string = jSONObject2.getString("titre");
                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                String strOptString3 = jSONObject2.optString("artiste", jSONObject2.optString("auteur", ""));
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                String strOptString4 = jSONObject2.optString("licence", "");
                Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                String strOptString5 = jSONObject2.optString("credit", "");
                Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                String strOptString6 = jSONObject2.optString("extrait_sha256", jSONObject2.optString("sha256", ""));
                Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
                approvedTrack = new ApprovedTrack(i, string, strOptString3, strOptString4, strOptString5, str2, strOptString6, jSONObject2.has("pre_measured_lufs") ? Double.valueOf(jSONObject2.getDouble("pre_measured_lufs")) : null, null, AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, 0, 0, null, MotionEventCompat.ACTION_POINTER_INDEX_MASK, null);
            } else {
                approvedTrack = null;
            }
            if (approvedTrack != null) {
                arrayList3.add(approvedTrack);
            }
        }
        ArrayList arrayList4 = arrayList3;
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("mix");
        if (jSONObjectOptJSONObject == null) {
            jSONObjectOptJSONObject = new JSONObject();
        }
        String string2 = jSONObject.getString(TtmlNode.ATTR_ID);
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        AudioMixConfig audioMixConfig = new AudioMixConfig(string2, true, jSONObjectOptJSONObject.optDouble("lufs", -16.0d), jSONObjectOptJSONObject.optDouble("fond_db", -3.0d), jSONObjectOptJSONObject.optDouble("sous_parole_db", -10.0d), jSONObjectOptJSONObject.optInt("attaque_ms", 120), jSONObjectOptJSONObject.optInt("relachement_ms", 450), AudioStats.AUDIO_AMPLITUDE_NONE, AudioStats.AUDIO_AMPLITUDE_NONE, jSONObjectOptJSONObject.has("ecart_min_db") ? Double.valueOf(jSONObjectOptJSONObject.optDouble("ecart_min_db")) : null, null, AudioStats.AUDIO_AMPLITUDE_NONE, null, null, null, null, null, null, null, 0, 0, 0, null, null, 16776576, null);
        String string3 = jSONObject.getString(TtmlNode.ATTR_ID);
        Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
        String strOptString7 = jSONObject.optString("version", "1.0.0");
        Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
        Intrinsics.checkNotNull(strOptString);
        String strOptString8 = jSONObject.optString("rotation", "cycle_1_2_3_4_apres_succes");
        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
        AudioProfileSpec audioProfileSpec = new AudioProfileSpec(string3, strOptString7, strOptString, strOptString8, arrayList2, jSONObject.optBoolean("voix_approuvee", jSONObject.optBoolean("voix_complete_validee", true)), jSONObject.optBoolean("mix_approuve", jSONObject.optBoolean("mix_valide", true)), arrayList4, audioMixConfig, null, null, null, RendererCapabilities.AUDIO_OFFLOAD_SUPPORT_MASK, null);
        String strOptString9 = jSONObject.optString("template_id");
        Intrinsics.checkNotNull(strOptString9);
        if (StringsKt.isBlank(strOptString9)) {
            universalJsonInterpreter = this;
            str = founderApprovalJson;
            strOptString9 = null;
        } else {
            universalJsonInterpreter = this;
            str = founderApprovalJson;
        }
        return universalJsonInterpreter.applyFounderAudioApproval(audioProfileSpec, str, strOptString9);
    }

    private final void validateStructuralIntegrity(RenderPlan plan) {
        if (plan.getFps() <= 0) {
            throw new IllegalArgumentException(("fps invalide: " + plan.getFps()).toString());
        }
        if (plan.getWidth() <= 0 || plan.getHeight() <= 0) {
            throw new IllegalArgumentException(("dimensions invalides: " + plan.getWidth() + "x" + plan.getHeight()).toString());
        }
        if (plan.getTotalFrames() <= 0) {
            throw new IllegalArgumentException(("nombre d'images invalide: " + plan.getTotalFrames()).toString());
        }
        if (plan.getScenes().isEmpty()) {
            throw new IllegalArgumentException("aucune scène définie".toString());
        }
        int endFrameExcluded = 0;
        for (SceneSpec sceneSpec : plan.getScenes()) {
            if (sceneSpec.getStartFrame() != endFrameExcluded) {
                throw new IllegalArgumentException(("Rupture de timeline à la scène " + sceneSpec.getId() + ": attendu=" + endFrameExcluded + ", trouvé=" + sceneSpec.getStartFrame()).toString());
            }
            if (sceneSpec.getEndFrameExcluded() <= sceneSpec.getStartFrame()) {
                throw new IllegalArgumentException(("Durée nulle ou négative pour la scène " + sceneSpec.getId()).toString());
            }
            for (CutSegmentSpec cutSegmentSpec : sceneSpec.getShots()) {
                double playbackSpeed = cutSegmentSpec.getPlaybackSpeed();
                if (Double.isInfinite(playbackSpeed) || Double.isNaN(playbackSpeed) || cutSegmentSpec.getPlaybackSpeed() <= AudioStats.AUDIO_AMPLITUDE_NONE) {
                    throw new IllegalArgumentException(("Vitesse source invalide pour " + cutSegmentSpec.getShotId() + ": " + cutSegmentSpec.getPlaybackSpeed()).toString());
                }
                if (cutSegmentSpec.getPlaybackSpeed() != 1.0d) {
                    if (cutSegmentSpec.getOutEndFrameExcluded() <= cutSegmentSpec.getOutStartFrame() || cutSegmentSpec.getSourceInFrame() < 0 || cutSegmentSpec.getSourceOutFrame() <= cutSegmentSpec.getSourceInFrame()) {
                        throw new IllegalArgumentException(("Fenêtres source/sortie invalides pour le remappage de vitesse " + cutSegmentSpec.getShotId()).toString());
                    }
                    if (cutSegmentSpec.requiredSourceOutFrameExclusive() > cutSegmentSpec.getSourceOutFrame()) {
                        throw new IllegalArgumentException(("Vitesse source de " + cutSegmentSpec.getShotId() + " dépasse sa fenêtre source déclarée").toString());
                    }
                }
            }
            endFrameExcluded = sceneSpec.getEndFrameExcluded();
        }
        if (endFrameExcluded != plan.getTotalFrames()) {
            throw new IllegalArgumentException(("Somme des scènes (" + endFrameExcluded + ") différente du total d'images (" + plan.getTotalFrames() + ")").toString());
        }
        for (TransitionSpec transitionSpec : plan.getTransitions()) {
            int totalFrames = plan.getTotalFrames();
            int startFrame = transitionSpec.getStartFrame();
            if (startFrame < 0 || startFrame >= totalFrames) {
                throw new IllegalArgumentException(("Transition hors timeline à l'image " + transitionSpec.getStartFrame()).toString());
            }
            if (transitionSpec.getStartFrame() + transitionSpec.getDurationFrames() > plan.getTotalFrames()) {
                throw new IllegalArgumentException(("Transition déborde la timeline à l'image " + transitionSpec.getStartFrame()).toString());
            }
        }
    }
}
