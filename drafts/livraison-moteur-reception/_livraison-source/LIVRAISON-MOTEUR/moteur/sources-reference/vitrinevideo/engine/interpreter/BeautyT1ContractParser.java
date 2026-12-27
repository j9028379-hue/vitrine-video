package com.vitrinevideo.engine.interpreter;

import androidx.core.app.NotificationCompat;
import com.vitrinevideo.app.flow.TemplateCatalogue;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import org.json.JSONObject;

/* compiled from: BeautyT1ContractParser.kt */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001\u001fB\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014J\u0016\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00142\u0006\u0010\u0018\u001a\u00020\u0014J\u000e\u0010\u0019\u001a\u00020\u00052\u0006\u0010\u001a\u001a\u00020\u0005J\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u001c\u001a\u00020\u0005J\u0016\u0010\u001d\u001a\u00020\u00122\u0006\u0010\u001e\u001a\u00020\u00052\u0006\u0010\u001c\u001a\u00020\u0005R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00050\bX\u0082\u0004¢\u0006\u0002\n\u0000R6\u0010\t\u001a*\u0012\u0004\u0012\u00020\u0005\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\b0\nj\u0014\u0012\u0004\u0012\u00020\u0005\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\b`\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00050\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00050\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00050\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0010\u001a\u001e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\nj\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u0005`\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/vitrinevideo/engine/interpreter/BeautyT1ContractParser;", "", "<init>", "()V", "SOURCE_ID", "", "PACKAGE_ID", "fieldIds", "", "expectedRenderTargets", "Ljava/util/LinkedHashMap;", "Lkotlin/collections/LinkedHashMap;", "states", "specialitySessionIds", "", "specialities", "binding", "canParse", "", "json", "Lorg/json/JSONObject;", "validate", "Lcom/vitrinevideo/engine/interpreter/BeautyT1ContractParser$ValidatedContract;", "contract", "plan", "packageIdForSpeciality", "label", "packageIdForSessionId", "sessionTemplateId", "isCompatiblePackageIdentity", "packageId", "ValidatedContract", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class BeautyT1ContractParser {
    public static final String PACKAGE_ID = "BEAUTE-T1";
    public static final String SOURCE_ID = "T1_BEAUTE";
    public static final BeautyT1ContractParser INSTANCE = new BeautyT1ContractParser();
    private static final List<String> fieldIds = CollectionsKt.listOf((Object[]) new String[]{"salon", NotificationCompat.CATEGORY_SERVICE, "ville", "contact", "prix"});
    private static final LinkedHashMap<String, List<String>> expectedRenderTargets = MapsKt.linkedMapOf(TuplesKt.to("salon", CollectionsKt.listOf((Object[]) new String[]{"ouverture.nom", "fin.nom"})), TuplesKt.to(NotificationCompat.CATEGORY_SERVICE, CollectionsKt.listOf((Object[]) new String[]{"ouverture.prestation", "offre.prestation", "geste.prestation", "detail.prestation", "resultat.prestation", "fin.prestation"})), TuplesKt.to("ville", CollectionsKt.listOf((Object[]) new String[]{"ouverture.ville", "offre.ville", "fin.ville"})), TuplesKt.to("contact", CollectionsKt.listOf((Object[]) new String[]{"contact.numero", "fin.numero"})), TuplesKt.to("prix", CollectionsKt.listOf((Object[]) new String[]{"offre.prix", "fin.prix"})));
    private static final List<String> states = CollectionsKt.listOf((Object[]) new String[]{"A_GUIDE", "B_RECORDING", "C_REVIEW"});
    private static final Set<String> specialitySessionIds = SetsKt.setOf((Object[]) new String[]{TemplateCatalogue.BEAUTY_COIFFEUR_T1, TemplateCatalogue.BEAUTY_COIFFEUSE_T1, TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1});
    private static final Set<String> specialities = SetsKt.setOf((Object[]) new String[]{"Coiffeur", "Coiffeuse", "Esthéticienne"});
    private static final LinkedHashMap<String, String> binding = MapsKt.linkedMapOf(TuplesKt.to("salon", "salon"), TuplesKt.to(NotificationCompat.CATEGORY_SERVICE, NotificationCompat.CATEGORY_SERVICE), TuplesKt.to("ville", "ville"), TuplesKt.to("contact", "contact"), TuplesKt.to("prix", "prix"), TuplesKt.to("geste", "geste"), TuplesKt.to("detail", "detail"), TuplesKt.to("resultat", "resultat"), TuplesKt.to("cta", "cta"));

    private BeautyT1ContractParser() {
    }

    /* compiled from: BeautyT1ContractParser.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010 \n\u0000\n\u0002\u0010\"\n\u0002\b\u0003\n\u0002\u0010$\n\u0000\n\u0002\u0018\u0002\n\u0002\b \n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u0083\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\u0012\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u0010\u0012\u0006\u0010\u0011\u001a\u00020\u0003¢\u0006\u0004\b\u0012\u0010\u0013J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003J\t\u0010&\u001a\u00020\u0003HÆ\u0003J\t\u0010'\u001a\u00020\u0003HÆ\u0003J\u000f\u0010(\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\u000f\u0010)\u001a\b\u0012\u0004\u0012\u00020\u00030\nHÆ\u0003J\u000f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\u000f\u0010+\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\u0015\u0010,\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000eHÆ\u0003J\t\u0010-\u001a\u00020\u0010HÆ\u0003J\t\u0010.\u001a\u00020\u0003HÆ\u0003J\u009b\u0001\u0010/\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n2\u000e\b\u0002\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\u000e\b\u0002\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\u0014\b\u0002\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\u0003HÆ\u0001J\u0013\u00100\u001a\u0002012\b\u00102\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u00103\u001a\u000204HÖ\u0001J\t\u00105\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0015R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0015R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0017\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\n¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001cR\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001aR\u0017\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u001aR\u001d\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u000f\u001a\u00020\u0010¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b#\u0010\u0015¨\u00066"}, d2 = {"Lcom/vitrinevideo/engine/interpreter/BeautyT1ContractParser$ValidatedContract;", "", "templateId", "", "packageId", "version", "language", "fieldIds", "", "requiredFieldIds", "", "scenes", "screenIds", "bindingFields", "", "plan", "Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "sourceContractJson", "<init>", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/Set;Ljava/util/List;Ljava/util/List;Ljava/util/Map;Lcom/vitrinevideo/engine/interpreter/RenderPlan;Ljava/lang/String;)V", "getTemplateId", "()Ljava/lang/String;", "getPackageId", "getVersion", "getLanguage", "getFieldIds", "()Ljava/util/List;", "getRequiredFieldIds", "()Ljava/util/Set;", "getScenes", "getScreenIds", "getBindingFields", "()Ljava/util/Map;", "getPlan", "()Lcom/vitrinevideo/engine/interpreter/RenderPlan;", "getSourceContractJson", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "component10", "component11", "copy", "equals", "", "other", "hashCode", "", "toString", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
    public static final /* data */ class ValidatedContract {
        private final Map<String, String> bindingFields;
        private final List<String> fieldIds;
        private final String language;
        private final String packageId;
        private final RenderPlan plan;
        private final Set<String> requiredFieldIds;
        private final List<String> scenes;
        private final List<String> screenIds;
        private final String sourceContractJson;
        private final String templateId;
        private final String version;

        /* renamed from: component1, reason: from getter */
        public final String getTemplateId() {
            return this.templateId;
        }

        /* renamed from: component10, reason: from getter */
        public final RenderPlan getPlan() {
            return this.plan;
        }

        /* renamed from: component11, reason: from getter */
        public final String getSourceContractJson() {
            return this.sourceContractJson;
        }

        /* renamed from: component2, reason: from getter */
        public final String getPackageId() {
            return this.packageId;
        }

        /* renamed from: component3, reason: from getter */
        public final String getVersion() {
            return this.version;
        }

        /* renamed from: component4, reason: from getter */
        public final String getLanguage() {
            return this.language;
        }

        public final List<String> component5() {
            return this.fieldIds;
        }

        public final Set<String> component6() {
            return this.requiredFieldIds;
        }

        public final List<String> component7() {
            return this.scenes;
        }

        public final List<String> component8() {
            return this.screenIds;
        }

        public final Map<String, String> component9() {
            return this.bindingFields;
        }

        public final ValidatedContract copy(String templateId, String packageId, String version, String language, List<String> fieldIds, Set<String> requiredFieldIds, List<String> scenes, List<String> screenIds, Map<String, String> bindingFields, RenderPlan plan, String sourceContractJson) {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(packageId, "packageId");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(language, "language");
            Intrinsics.checkNotNullParameter(fieldIds, "fieldIds");
            Intrinsics.checkNotNullParameter(requiredFieldIds, "requiredFieldIds");
            Intrinsics.checkNotNullParameter(scenes, "scenes");
            Intrinsics.checkNotNullParameter(screenIds, "screenIds");
            Intrinsics.checkNotNullParameter(bindingFields, "bindingFields");
            Intrinsics.checkNotNullParameter(plan, "plan");
            Intrinsics.checkNotNullParameter(sourceContractJson, "sourceContractJson");
            return new ValidatedContract(templateId, packageId, version, language, fieldIds, requiredFieldIds, scenes, screenIds, bindingFields, plan, sourceContractJson);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ValidatedContract)) {
                return false;
            }
            ValidatedContract validatedContract = (ValidatedContract) other;
            return Intrinsics.areEqual(this.templateId, validatedContract.templateId) && Intrinsics.areEqual(this.packageId, validatedContract.packageId) && Intrinsics.areEqual(this.version, validatedContract.version) && Intrinsics.areEqual(this.language, validatedContract.language) && Intrinsics.areEqual(this.fieldIds, validatedContract.fieldIds) && Intrinsics.areEqual(this.requiredFieldIds, validatedContract.requiredFieldIds) && Intrinsics.areEqual(this.scenes, validatedContract.scenes) && Intrinsics.areEqual(this.screenIds, validatedContract.screenIds) && Intrinsics.areEqual(this.bindingFields, validatedContract.bindingFields) && Intrinsics.areEqual(this.plan, validatedContract.plan) && Intrinsics.areEqual(this.sourceContractJson, validatedContract.sourceContractJson);
        }

        public int hashCode() {
            return (((((((((((((((((((this.templateId.hashCode() * 31) + this.packageId.hashCode()) * 31) + this.version.hashCode()) * 31) + this.language.hashCode()) * 31) + this.fieldIds.hashCode()) * 31) + this.requiredFieldIds.hashCode()) * 31) + this.scenes.hashCode()) * 31) + this.screenIds.hashCode()) * 31) + this.bindingFields.hashCode()) * 31) + this.plan.hashCode()) * 31) + this.sourceContractJson.hashCode();
        }

        public String toString() {
            return "ValidatedContract(templateId=" + this.templateId + ", packageId=" + this.packageId + ", version=" + this.version + ", language=" + this.language + ", fieldIds=" + this.fieldIds + ", requiredFieldIds=" + this.requiredFieldIds + ", scenes=" + this.scenes + ", screenIds=" + this.screenIds + ", bindingFields=" + this.bindingFields + ", plan=" + this.plan + ", sourceContractJson=" + this.sourceContractJson + ")";
        }

        public ValidatedContract(String templateId, String packageId, String version, String language, List<String> fieldIds, Set<String> requiredFieldIds, List<String> scenes, List<String> screenIds, Map<String, String> bindingFields, RenderPlan plan, String sourceContractJson) {
            Intrinsics.checkNotNullParameter(templateId, "templateId");
            Intrinsics.checkNotNullParameter(packageId, "packageId");
            Intrinsics.checkNotNullParameter(version, "version");
            Intrinsics.checkNotNullParameter(language, "language");
            Intrinsics.checkNotNullParameter(fieldIds, "fieldIds");
            Intrinsics.checkNotNullParameter(requiredFieldIds, "requiredFieldIds");
            Intrinsics.checkNotNullParameter(scenes, "scenes");
            Intrinsics.checkNotNullParameter(screenIds, "screenIds");
            Intrinsics.checkNotNullParameter(bindingFields, "bindingFields");
            Intrinsics.checkNotNullParameter(plan, "plan");
            Intrinsics.checkNotNullParameter(sourceContractJson, "sourceContractJson");
            this.templateId = templateId;
            this.packageId = packageId;
            this.version = version;
            this.language = language;
            this.fieldIds = fieldIds;
            this.requiredFieldIds = requiredFieldIds;
            this.scenes = scenes;
            this.screenIds = screenIds;
            this.bindingFields = bindingFields;
            this.plan = plan;
            this.sourceContractJson = sourceContractJson;
        }

        public final String getTemplateId() {
            return this.templateId;
        }

        public final String getPackageId() {
            return this.packageId;
        }

        public final String getVersion() {
            return this.version;
        }

        public final String getLanguage() {
            return this.language;
        }

        public final List<String> getFieldIds() {
            return this.fieldIds;
        }

        public final Set<String> getRequiredFieldIds() {
            return this.requiredFieldIds;
        }

        public final List<String> getScenes() {
            return this.scenes;
        }

        public final List<String> getScreenIds() {
            return this.screenIds;
        }

        public final Map<String, String> getBindingFields() {
            return this.bindingFields;
        }

        public final RenderPlan getPlan() {
            return this.plan;
        }

        public final String getSourceContractJson() {
            return this.sourceContractJson;
        }
    }

    public final boolean canParse(JSONObject json) {
        Intrinsics.checkNotNullParameter(json, "json");
        return Intrinsics.areEqual(json.optString("schema"), "vv.beaute.t1.runtime/1");
    }

    /* JADX WARN: Code restructure failed: missing block: B:56:0x017d, code lost:
    
        throw new java.lang.IllegalArgumentException("Failed requirement.".toString());
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v1, types: [int] */
    /* JADX WARN: Type inference failed for: r9v47 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final com.vitrinevideo.engine.interpreter.BeautyT1ContractParser.ValidatedContract validate(org.json.JSONObject r30, org.json.JSONObject r31) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 1904
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vitrinevideo.engine.interpreter.BeautyT1ContractParser.validate(org.json.JSONObject, org.json.JSONObject):com.vitrinevideo.engine.interpreter.BeautyT1ContractParser$ValidatedContract");
    }

    public final String packageIdForSpeciality(String label) {
        Intrinsics.checkNotNullParameter(label, "label");
        if (!specialities.contains(label)) {
            throw new IllegalArgumentException(("Spécialité Beauté T1 inconnue: " + label).toString());
        }
        return "BEAUTE-T1";
    }

    public final String packageIdForSessionId(String sessionTemplateId) {
        Intrinsics.checkNotNullParameter(sessionTemplateId, "sessionTemplateId");
        if (Intrinsics.areEqual(sessionTemplateId, "BEAUTE-T1") || specialitySessionIds.contains(sessionTemplateId)) {
            return "BEAUTE-T1";
        }
        return null;
    }

    public final boolean isCompatiblePackageIdentity(String packageId, String sessionTemplateId) {
        Intrinsics.checkNotNullParameter(packageId, "packageId");
        Intrinsics.checkNotNullParameter(sessionTemplateId, "sessionTemplateId");
        return Intrinsics.areEqual(packageIdForSessionId(sessionTemplateId), packageId);
    }
}
