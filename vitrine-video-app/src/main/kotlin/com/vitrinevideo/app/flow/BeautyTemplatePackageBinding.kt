package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.form.RenderJobSchemaConstraints
import com.vitrinevideo.engine.form.TemplateFormQuestion
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage

/**
 * §6-V18.9 — registre explicite et testable des neuf identités de session
 * Beauté vers les trois packages sources validés (principe COPY-CALL).
 *
 * Une session Beauté garde son identité de session (BEAUTE-…) pour le
 * commerçant ; le package chargé, le RenderPlan, le catalogue, les ressources
 * et le registre musical identifient toujours la véritable source.
 */
object BeautyTemplatePackageBinding {

    /** Matrice officielle §2 — ne pas inverser, ne pas modifier. */
    private val canonicalByBeautyId: Map<String, String> = mapOf(
        TemplateCatalogue.BEAUTY_COIFFEUR_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T1 to "RESTAURATION-T2",
        TemplateCatalogue.BEAUTY_COIFFEUR_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T2 to "COMMERCE-T1",
        TemplateCatalogue.BEAUTY_COIFFEUR_T4 to "RESTAURATION-T5",
        TemplateCatalogue.BEAUTY_COIFFEUSE_T4 to "RESTAURATION-T5",
        TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4 to "RESTAURATION-T5"
    )

    /** Versions sources exactes (§2). */
    private val sourceVersion: Map<String, String> = mapOf(
        "RESTAURATION-T2" to "1.0.0",
        "COMMERCE-T1" to "2.0.0",
        "RESTAURATION-T5" to "1.0.0"
    )

    /** Noms des fichiers ZIP originaux déjà présents dans les assets. */
    fun sourceZipAssetPath(canonicalPackageId: String): String = when (canonicalPackageId) {
        "RESTAURATION-T2" -> "packages/RESTAURATION-T2-1.0.0.zip"
        "COMMERCE-T1" -> "packages/COMMERCE-T1-2.0.0.zip"
        "RESTAURATION-T5" -> "packages/RESTAURATION-T5-1.0.0.zip"
        else -> throw IllegalArgumentException("Package source Beauté inconnu: $canonicalPackageId")
    }

    fun sourceVersion(canonicalPackageId: String): String =
        sourceVersion[canonicalPackageId]
            ?: throw IllegalArgumentException("Version du package source inconnu: $canonicalPackageId")

    fun isBeautySession(templateId: String): Boolean = templateId in canonicalByBeautyId

    /** Package canonique attendu pour une identité de session Beauté. */
    fun canonicalPackageId(beautySessionId: String): String =
        canonicalByBeautyId[beautySessionId]
            ?: throw IllegalArgumentException("Identifiant de session Beauté non autorisé: $beautySessionId")

    /** Vérifie qu'un package chargé est compatible avec la session Beauty. */
    fun isAllowedBinding(beautySessionId: String, loadedPackageId: String): Boolean =
        canonicalByBeautyId[beautySessionId] == loadedPackageId

    /**
     * V21 — validation stricte du package canonique actif : identité ET version
     * exactes. Un package chargé pour une autre session (cache stale, chargement
     * asynchrone obsolète) ne peut jamais passer : la matrice COPY-CALL active
     * impose RESTAURATION-T2 pour T1, COMMERCE-T1 pour T2, RESTAURATION-T5 pour T4.
     */
    fun isExactBinding(beautySessionId: String, pkg: LoadedTemplatePackage): Boolean =
        isAllowedBinding(beautySessionId, pkg.templateId) &&
            pkg.version == sourceVersion(canonicalPackageId(beautySessionId))

    /**
     * §Complément-V18.9 — vue de validation en mémoire, strictement limitée à la
     * session Beauty : le sixième champ source obligatoire (accroche pour
     * COMMERCE-T1, contenu pour RESTAURATION-T5) devient facultatif dans cette
     * vue. L'objet source partagé reste intact ; aucune session Commerce ou
     * Restauration n'est affectée.
     */
    fun beautyValidationView(pkg: LoadedTemplatePackage): LoadedTemplatePackage {
        val optionalSourceKey = when (pkg.templateId) {
            "COMMERCE-T1" -> "accroche"
            "RESTAURATION-T5" -> "contenu"
            else -> null
        }
        val formSpec = if (optionalSourceKey != null) {
            pkg.formSpec.copy(
                questions = pkg.formSpec.questions.map { question ->
                    if (question.key == optionalSourceKey) question.copy(required = false) else question
                }
            )
        } else {
            pkg.formSpec
        }
        val schema = pkg.jobSchemaConstraints
        val constraints = if (optionalSourceKey != null && schema != null) {
            schema.copy(
                requiredResponses = schema.requiredResponses - optionalSourceKey
            )
        } else {
            schema
        }
        return pkg.copy(formSpec = formSpec, jobSchemaConstraints = constraints)
    }

    /** Vue de validation pour une session Beauty à partir d'un package chargé. */
    fun beautyValidationViewForSession(beautySessionId: String, pkg: LoadedTemplatePackage): LoadedTemplatePackage {
        if (!isAllowedBinding(beautySessionId, pkg.templateId)) {
            throw IllegalArgumentException(
                "Package incompatible avec la session Beauty $beautySessionId: ${pkg.templateId}"
            )
        }
        return beautyValidationView(pkg)
    }

    /** Indice du sixième champ rendable facultatif, pour les tests et diagnostics. */
    fun optionalSourceKey(canonicalPackageId: String): String? = when (canonicalPackageId) {
        "COMMERCE-T1" -> "accroche"
        "RESTAURATION-T5" -> "contenu"
        else -> null
    }
}
