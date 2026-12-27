package com.vitrinevideo.engine.interpreter;

import androidx.camera.video.AudioStats;
import androidx.media3.exoplayer.RendererCapabilities;
import androidx.media3.extractor.text.ttml.TtmlNode;
import com.vitrinevideo.engine.api.EngineConfig$$ExternalSyntheticBackport0;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: MusicCatalogueParser.kt */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u000fB\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\u0007J,\u0010\t\u001a\u00020\n2\u0006\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\u00072\u0012\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\r\u0012\u0004\u0012\u00020\u000e0\f¨\u0006\u0010"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/MusicCatalogueParser;", "", "<init>", "()V", "canParse", "", "catalogue", "Lorg/json/JSONObject;", "voices", "parse", "Lcom/vitrinevideo/engine/interpreter/AudioProfileSpec;", "resources", "", "", "Lcom/vitrinevideo/engine/interpreter/MusicCatalogueParser$DeclaredResource;", "DeclaredResource", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class MusicCatalogueParser {
    public static final MusicCatalogueParser INSTANCE = new MusicCatalogueParser();

    private MusicCatalogueParser() {
    }

    /* compiled from: MusicCatalogueParser.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u001e\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BW\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\b\u0012\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\b\u0012\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u0003\u0012\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\b¢\u0006\u0004\b\r\u0010\u000eJ\t\u0010\u001c\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001f\u001a\u00020\bHÆ\u0003J\u0010\u0010 \u001a\u0004\u0018\u00010\bHÆ\u0003¢\u0006\u0002\u0010\u0017J\u0010\u0010!\u001a\u0004\u0018\u00010\bHÆ\u0003¢\u0006\u0002\u0010\u0017J\u000b\u0010\"\u001a\u0004\u0018\u00010\u0003HÆ\u0003J\u0010\u0010#\u001a\u0004\u0018\u00010\bHÆ\u0003¢\u0006\u0002\u0010\u0017Jf\u0010$\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\n\b\u0002\u0010\t\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\b2\n\b\u0002\u0010\u000b\u001a\u0004\u0018\u00010\u00032\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\bHÆ\u0001¢\u0006\u0002\u0010%J\u0013\u0010&\u001a\u00020'2\b\u0010(\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010)\u001a\u00020*HÖ\u0001J\t\u0010+\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0015\u0010\t\u001a\u0004\u0018\u00010\b¢\u0006\n\n\u0002\u0010\u0018\u001a\u0004\b\u0016\u0010\u0017R\u0015\u0010\n\u001a\u0004\u0018\u00010\b¢\u0006\n\n\u0002\u0010\u0018\u001a\u0004\b\u0019\u0010\u0017R\u0013\u0010\u000b\u001a\u0004\u0018\u00010\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0010R\u0015\u0010\f\u001a\u0004\u0018\u00010\b¢\u0006\n\n\u0002\u0010\u0018\u001a\u0004\b\u001b\u0010\u0017¨\u0006,"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/MusicCatalogueParser$DeclaredResource;", "", "relativePath", "", "sha256", "bytes", "", "startSec", "", "sourceLufs", "sourceTruePeakDbtp", "sourceSha256", "originalStartSec", "<init>", "(Ljava/lang/String;Ljava/lang/String;JDLjava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;)V", "getRelativePath", "()Ljava/lang/String;", "getSha256", "getBytes", "()J", "getStartSec", "()D", "getSourceLufs", "()Ljava/lang/Double;", "Ljava/lang/Double;", "getSourceTruePeakDbtp", "getSourceSha256", "getOriginalStartSec", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "copy", "(Ljava/lang/String;Ljava/lang/String;JDLjava/lang/Double;Ljava/lang/Double;Ljava/lang/String;Ljava/lang/Double;)Lcom/vitrinevideo/engine/interpreter/MusicCatalogueParser$DeclaredResource;", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class DeclaredResource {
        private final long bytes;
        private final Double originalStartSec;
        private final String relativePath;
        private final String sha256;
        private final Double sourceLufs;
        private final String sourceSha256;
        private final Double sourceTruePeakDbtp;
        private final double startSec;

        /* renamed from: component1, reason: from getter */
        public final String getRelativePath() {
            return this.relativePath;
        }

        /* renamed from: component2, reason: from getter */
        public final String getSha256() {
            return this.sha256;
        }

        /* renamed from: component3, reason: from getter */
        public final long getBytes() {
            return this.bytes;
        }

        /* renamed from: component4, reason: from getter */
        public final double getStartSec() {
            return this.startSec;
        }

        /* renamed from: component5, reason: from getter */
        public final Double getSourceLufs() {
            return this.sourceLufs;
        }

        /* renamed from: component6, reason: from getter */
        public final Double getSourceTruePeakDbtp() {
            return this.sourceTruePeakDbtp;
        }

        /* renamed from: component7, reason: from getter */
        public final String getSourceSha256() {
            return this.sourceSha256;
        }

        /* renamed from: component8, reason: from getter */
        public final Double getOriginalStartSec() {
            return this.originalStartSec;
        }

        public final DeclaredResource copy(String relativePath, String sha256, long bytes, double startSec, Double sourceLufs, Double sourceTruePeakDbtp, String sourceSha256, Double originalStartSec) {
            Intrinsics.checkNotNullParameter(relativePath, "relativePath");
            Intrinsics.checkNotNullParameter(sha256, "sha256");
            return new DeclaredResource(relativePath, sha256, bytes, startSec, sourceLufs, sourceTruePeakDbtp, sourceSha256, originalStartSec);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DeclaredResource)) {
                return false;
            }
            DeclaredResource declaredResource = (DeclaredResource) other;
            return Intrinsics.areEqual(this.relativePath, declaredResource.relativePath) && Intrinsics.areEqual(this.sha256, declaredResource.sha256) && this.bytes == declaredResource.bytes && Double.compare(this.startSec, declaredResource.startSec) == 0 && Intrinsics.areEqual((Object) this.sourceLufs, (Object) declaredResource.sourceLufs) && Intrinsics.areEqual((Object) this.sourceTruePeakDbtp, (Object) declaredResource.sourceTruePeakDbtp) && Intrinsics.areEqual(this.sourceSha256, declaredResource.sourceSha256) && Intrinsics.areEqual((Object) this.originalStartSec, (Object) declaredResource.originalStartSec);
        }

        public int hashCode() {
            int iHashCode = ((((((this.relativePath.hashCode() * 31) + this.sha256.hashCode()) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.bytes)) * 31) + EngineConfig$$ExternalSyntheticBackport0.m(this.startSec)) * 31;
            Double d = this.sourceLufs;
            int iHashCode2 = (iHashCode + (d == null ? 0 : d.hashCode())) * 31;
            Double d2 = this.sourceTruePeakDbtp;
            int iHashCode3 = (iHashCode2 + (d2 == null ? 0 : d2.hashCode())) * 31;
            String str = this.sourceSha256;
            int iHashCode4 = (iHashCode3 + (str == null ? 0 : str.hashCode())) * 31;
            Double d3 = this.originalStartSec;
            return iHashCode4 + (d3 != null ? d3.hashCode() : 0);
        }

        public String toString() {
            return "DeclaredResource(relativePath=" + this.relativePath + ", sha256=" + this.sha256 + ", bytes=" + this.bytes + ", startSec=" + this.startSec + ", sourceLufs=" + this.sourceLufs + ", sourceTruePeakDbtp=" + this.sourceTruePeakDbtp + ", sourceSha256=" + this.sourceSha256 + ", originalStartSec=" + this.originalStartSec + ")";
        }

        public DeclaredResource(String relativePath, String sha256, long j, double d, Double d2, Double d3, String str, Double d4) {
            Intrinsics.checkNotNullParameter(relativePath, "relativePath");
            Intrinsics.checkNotNullParameter(sha256, "sha256");
            this.relativePath = relativePath;
            this.sha256 = sha256;
            this.bytes = j;
            this.startSec = d;
            this.sourceLufs = d2;
            this.sourceTruePeakDbtp = d3;
            this.sourceSha256 = str;
            this.originalStartSec = d4;
        }

        public /* synthetic */ DeclaredResource(String str, String str2, long j, double d, Double d2, Double d3, String str3, Double d4, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, str2, j, d, (i & 16) != 0 ? null : d2, (i & 32) != 0 ? null : d3, (i & 64) != 0 ? null : str3, (i & 128) != 0 ? null : d4);
        }

        public final String getRelativePath() {
            return this.relativePath;
        }

        public final String getSha256() {
            return this.sha256;
        }

        public final long getBytes() {
            return this.bytes;
        }

        public final double getStartSec() {
            return this.startSec;
        }

        public final Double getSourceLufs() {
            return this.sourceLufs;
        }

        public final Double getSourceTruePeakDbtp() {
            return this.sourceTruePeakDbtp;
        }

        public final String getSourceSha256() {
            return this.sourceSha256;
        }

        public final Double getOriginalStartSec() {
            return this.originalStartSec;
        }
    }

    public final boolean canParse(JSONObject catalogue, JSONObject voices) {
        Intrinsics.checkNotNullParameter(catalogue, "catalogue");
        return catalogue.has("pistes") && catalogue.has("audio_profile") && catalogue.has("pack_version");
    }

    public final AudioProfileSpec parse(JSONObject catalogue, JSONObject voices, Map<Integer, DeclaredResource> resources) throws JSONException {
        JSONObject jSONObject;
        JSONObject jSONObject2;
        Double dValueOf;
        String lowerCase;
        String str;
        String strOptString;
        Double d;
        JSONObject jSONObject3 = voices;
        Map<Integer, DeclaredResource> resources2 = resources;
        Intrinsics.checkNotNullParameter(catalogue, "catalogue");
        Intrinsics.checkNotNullParameter(resources2, "resources");
        String string = catalogue.getString("audio_profile");
        String string2 = catalogue.getString("pack_version");
        JSONArray jSONArray = catalogue.getJSONArray("pistes");
        if (jSONArray.length() <= 0) {
            throw new IllegalArgumentException("Catalogue musical sans piste".toString());
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        int length = jSONArray.length();
        int i = 0;
        while (i < length) {
            JSONObject jSONObject4 = jSONArray.getJSONObject(i);
            int i2 = jSONObject4.getInt("numero");
            arrayList.add(Integer.valueOf(i2));
            String string3 = jSONObject4.getString("sha256");
            Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
            String lowerCase2 = string3.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
            DeclaredResource declaredResource = resources2.get(Integer.valueOf(i2));
            if (declaredResource == null) {
                throw new IllegalArgumentException("Ressource musicale #" + i2 + " absente du catalogue interne");
            }
            JSONArray jSONArray2 = jSONArray;
            int i3 = length;
            long jOptLong = jSONObject4.optLong("octets", declaredResource.getBytes());
            String sourceSha256 = declaredResource.getSourceSha256();
            if (sourceSha256 != null) {
                lowerCase = sourceSha256.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            } else {
                lowerCase = null;
            }
            if (lowerCase != null) {
                if (!Intrinsics.areEqual(lowerCase, lowerCase2)) {
                    throw new IllegalArgumentException(("SHA-256 source déclaré #" + i2 + " (" + lowerCase2 + ") != source d’ingénierie (" + declaredResource.getSourceSha256() + ")").toString());
                }
                str = string;
            } else {
                str = string;
                if (!StringsKt.equals(declaredResource.getSha256(), lowerCase2, true)) {
                    throw new IllegalArgumentException(("SHA-256 déclaré #" + i2 + " (" + lowerCase2 + ") != ressource interne (" + declaredResource.getSha256() + ")").toString());
                }
            }
            if (declaredResource.getBytes() != jOptLong) {
                throw new IllegalArgumentException(("Taille déclarée #" + i2 + " (" + jOptLong + ") != ressource interne (" + declaredResource.getBytes() + ")").toString());
            }
            Double originalStartSec = declaredResource.getOriginalStartSec();
            double dOptDouble = jSONObject4.optDouble("source_debut_s", originalStartSec != null ? originalStartSec.doubleValue() : declaredResource.getStartSec());
            if (dOptDouble < AudioStats.AUDIO_AMPLITUDE_NONE || Double.isInfinite(dOptDouble) || Double.isNaN(dOptDouble)) {
                throw new IllegalArgumentException(("Départ source invalide pour la piste #" + i2).toString());
            }
            Double originalStartSec2 = declaredResource.getOriginalStartSec();
            if (originalStartSec2 != null) {
                double dDoubleValue = originalStartSec2.doubleValue();
                if (Math.abs(dOptDouble - dDoubleValue) >= 1.0E-6d) {
                    throw new IllegalArgumentException(("Départ source original #" + i2 + " (" + dOptDouble + ") != recette (" + dDoubleValue + ")").toString());
                }
                Unit unit = Unit.INSTANCE;
                Unit unit2 = Unit.INSTANCE;
            }
            double dOptDouble2 = jSONObject4.optDouble("resource_debut_s", declaredResource.getStartSec());
            if (dOptDouble2 < AudioStats.AUDIO_AMPLITUDE_NONE || Double.isInfinite(dOptDouble2) || Double.isNaN(dOptDouble2)) {
                throw new IllegalArgumentException(("Départ ressource invalide pour la piste #" + i2).toString());
            }
            if (Math.abs(dOptDouble2 - declaredResource.getStartSec()) >= 1.0E-6d) {
                throw new IllegalArgumentException(("Départ ressource du catalogue différent de la bibliothèque pour la piste #" + i2).toString());
            }
            String strOptString2 = jSONObject4.optString("page", "");
            if (jSONObject4.has("pixabay_id")) {
                strOptString = "Pixabay #" + jSONObject4.optString("pixabay_id", "");
            } else {
                strOptString = jSONObject4.optString(TtmlNode.ATTR_ID, "");
            }
            int i4 = i;
            List listListOf = CollectionsKt.listOf((Object[]) new String[]{jSONObject4.optString("titre", ""), jSONObject4.optString("artiste", ""), strOptString, strOptString2, jSONObject4.optString("licence_url", "")});
            ArrayList arrayList3 = new ArrayList();
            for (Object obj : listListOf) {
                String str2 = (String) obj;
                Intrinsics.checkNotNull(str2);
                if (!StringsKt.isBlank(str2)) {
                    arrayList3.add(obj);
                }
            }
            String strJoinToString$default = CollectionsKt.joinToString$default(arrayList3, " — ", null, null, 0, null, null, 62, null);
            ArrayList arrayList4 = arrayList2;
            String string4 = jSONObject4.getString("titre");
            Intrinsics.checkNotNullExpressionValue(string4, "getString(...)");
            String strOptString3 = jSONObject4.optString("artiste", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            List listListOf2 = CollectionsKt.listOf((Object[]) new String[]{jSONObject4.optString("licence_affichee", ""), jSONObject4.optString("licence_url", "")});
            ArrayList arrayList5 = new ArrayList();
            for (Object obj2 : listListOf2) {
                String str3 = (String) obj2;
                Intrinsics.checkNotNull(str3);
                if (!StringsKt.isBlank(str3)) {
                    arrayList5.add(obj2);
                }
            }
            String strJoinToString$default2 = CollectionsKt.joinToString$default(arrayList5, " | ", null, null, 0, null, null, 62, null);
            String strOptString4 = jSONObject4.optString("credit", strJoinToString$default);
            Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
            String relativePath = declaredResource.getRelativePath();
            String sha256 = declaredResource.getSha256();
            Double sourceLufs = declaredResource.getSourceLufs();
            if (sourceLufs != null) {
                d = sourceLufs;
            } else if (jSONObject4.has("lufs")) {
                sourceLufs = Double.valueOf(jSONObject4.getDouble("lufs"));
                d = sourceLufs;
            } else {
                d = null;
            }
            Double sourceTruePeakDbtp = declaredResource.getSourceTruePeakDbtp();
            Double dValueOf2 = jSONObject4.has("target_lufs_i") ? Double.valueOf(jSONObject4.getDouble("target_lufs_i")) : null;
            Double dValueOf3 = jSONObject4.has("true_peak_dbtp") ? Double.valueOf(jSONObject4.getDouble("true_peak_dbtp")) : null;
            int iOptInt = jSONObject4.optInt("fade_in_ms", 0);
            int iOptInt2 = jSONObject4.optInt("fade_out_ms", 0);
            String strOptString5 = jSONObject4.optString(TtmlNode.ATTR_ID, "");
            Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
            arrayList4.add(new ApprovedTrack(i2, string4, strOptString3, strJoinToString$default2, strOptString4, relativePath, sha256, d, sourceTruePeakDbtp, dOptDouble2, dOptDouble, dValueOf2, dValueOf3, iOptInt, iOptInt2, strOptString5));
            i = i4 + 1;
            jSONObject3 = voices;
            resources2 = resources;
            jSONArray = jSONArray2;
            length = i3;
            string = str;
        }
        JSONObject jSONObject5 = jSONObject3;
        String str4 = string;
        if (jSONObject5 == null || (jSONObject = jSONObject5.optJSONObject("mix")) == null) {
            jSONObject = new JSONObject();
        }
        if (jSONObject5 == null || (jSONObject2 = jSONObject5.optJSONObject("gates")) == null) {
            jSONObject2 = new JSONObject();
        }
        Intrinsics.checkNotNull(str4);
        double dOptDouble3 = jSONObject.optDouble("master_target_lufs", -16.0d);
        double dOptDouble4 = jSONObject.optDouble("music_open_gain_db", -3.0d);
        double dOptDouble5 = jSONObject.optDouble("music_under_voice_gain_db", -10.0d);
        int iOptInt3 = jSONObject.optInt("duck_attack_ms", 120);
        int iOptInt4 = jSONObject.optInt("duck_release_ms", 450);
        Double dValueOf4 = jSONObject.has("duck_depth_db") ? Double.valueOf(jSONObject.optDouble("duck_depth_db")) : null;
        double dOptDouble6 = jSONObject.optDouble("voice_gain_db", AudioStats.AUDIO_AMPLITUDE_NONE);
        String strOptString6 = jSONObject.optString("duck_attack_curve", "");
        Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
        String strOptString7 = jSONObject.optString("duck_release_curve", "");
        Intrinsics.checkNotNullExpressionValue(strOptString7, "optString(...)");
        double dOptDouble7 = jSONObject.optDouble("master_true_peak_dbtp_max", -2.0d);
        Double dValueOf5 = jSONObject.has("master_true_peak_dbtp_max") ? Double.valueOf(jSONObject.optDouble("master_true_peak_dbtp_max")) : null;
        String strOptString8 = jSONObject.optString("delivery_audio", "");
        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
        if (jSONObject.has("minimum_active_speech_to_music_db")) {
            dValueOf = Double.valueOf(jSONObject.getDouble("minimum_active_speech_to_music_db"));
        } else {
            dValueOf = jSONObject2.has("minimum_active_speech_to_music_db") ? Double.valueOf(jSONObject2.getDouble("minimum_active_speech_to_music_db")) : null;
        }
        AudioMixConfig audioMixConfig = new AudioMixConfig(str4, true, dOptDouble3, dOptDouble4, dOptDouble5, iOptInt3, iOptInt4, AudioStats.AUDIO_AMPLITUDE_NONE, dOptDouble7, null, dValueOf4, dOptDouble6, strOptString6, strOptString7, dValueOf5, strOptString8, dValueOf, jSONObject.has("voice_vad_threshold_dbfs") ? Double.valueOf(jSONObject.getDouble("voice_vad_threshold_dbfs")) : null, jSONObject.has("voice_hold_ms") ? Integer.valueOf(jSONObject.getInt("voice_hold_ms")) : null, 0, jSONObject.optInt("music_fade_out_ms", 0), 0, null, null, 15204480, null);
        String strOptString9 = catalogue.optString("approbation", "");
        Intrinsics.checkNotNull(string2);
        Intrinsics.checkNotNull(strOptString9);
        return new AudioProfileSpec(str4, string2, strOptString9, "cycle_" + arrayList2.size() + "_apres_succes", arrayList, jSONObject5 != null && jSONObject5.has("clips"), (StringsKt.isBlank(strOptString9) || arrayList2.isEmpty()) ? false : true, arrayList2, audioMixConfig, null, null, null, RendererCapabilities.AUDIO_OFFLOAD_SUPPORT_MASK, null);
    }
}
