package com.vitrinevideo.app.flow

import com.vitrinevideo.engine.form.RenderJobSchemaConstraints
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.security.MessageDigest

/**
 * Profils temporaires de compatibilité (§6-§8 de la mission).
 *
 * Matrice V4 des 64 associations (8 D, 1 A, 9 T, 6 T+A, 40 C, 0 X sous les
 * Décisions fondateur 1+2) et liste blanche de règles de normalisation
 * versionnées. Un profil est construit sur des COPIES : le [RenderPlan]
 * maître, les JSON et les packages ne sont jamais mutés. Les branches non
 * modifiées peuvent partager des références uniquement parce qu'aucun code
 * de production ne mute les collections d'un plan (vérifié par les audits
 * V3/V4 et par [DeepCopyImmutabilityTest]) ; toute branche modifiée est une
 * liste/map neuve construite par `filter`/`map`/`toList`, jamais une mutation
 * en place ni un cast en `MutableList`.
 */
object RotationProfiles {

    const val RULESET_VERSION = "rotation-rules-v1"

    val CR_CYCLE: List<String> = listOf(
        "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
        "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
    )

    enum class CellCode { D, A, T, TA, C }

    enum class ValidationStatus {
        VALIDEE,
        EN_ATTENTE_VALIDATION_VISUELLE,
        REFUSEE,
        BLOQUEE_PAR_DONNEE_MANQUANTE
    }

    enum class CompositionVerdict { EXPLOITABLE, TROP_VIDE, BLOQUE }

    data class CompositionReport(
        val activeWindowCount: Int,
        val perSceneWindowCounts: Map<String, Int>,
        val hasProductOrName: Boolean,
        val verdict: CompositionVerdict
    )

    data class BuiltProfile(
        val cell: CellCode,
        val validationStatus: ValidationStatus,
        val effectivePlan: RenderPlan,
        val effectiveFormSpec: TemplateFormSpec,
        val effectiveConstraints: RenderJobSchemaConstraints?,
        val adaptedResponses: Map<String, String>,
        val neutralizedWindows: List<String>,
        val recadrageC1: Boolean,
        val composition: CompositionReport,
        val blockedReason: String?,
        val profileHash: String,
        val planHash: String
    )

    /** Matrice V4 (départ → cibles dans l'ordre [CR_CYCLE]). */
    private val MATRIX: Map<String, List<CellCode>> = mapOf(
        "COMMERCE-T1" to listOf(CellCode.D, CellCode.A, CellCode.T, CellCode.TA, CellCode.T, CellCode.C, CellCode.C, CellCode.C),
        "COMMERCE-T2" to listOf(CellCode.C, CellCode.D, CellCode.T, CellCode.TA, CellCode.T, CellCode.C, CellCode.C, CellCode.C),
        "COMMERCE-T3" to listOf(CellCode.C, CellCode.T, CellCode.D, CellCode.TA, CellCode.C, CellCode.C, CellCode.C, CellCode.C),
        "COMMERCE-T4" to listOf(CellCode.C, CellCode.C, CellCode.C, CellCode.D, CellCode.C, CellCode.C, CellCode.C, CellCode.C),
        "RESTAURATION-T1" to listOf(CellCode.C, CellCode.T, CellCode.T, CellCode.TA, CellCode.D, CellCode.C, CellCode.C, CellCode.C),
        "RESTAURATION-T2" to listOf(CellCode.C, CellCode.C, CellCode.T, CellCode.TA, CellCode.C, CellCode.D, CellCode.C, CellCode.C),
        "RESTAURATION-T3" to listOf(CellCode.C, CellCode.C, CellCode.T, CellCode.TA, CellCode.C, CellCode.C, CellCode.D, CellCode.C),
        "RESTAURATION-T5" to listOf(CellCode.C, CellCode.C, CellCode.C, CellCode.C, CellCode.C, CellCode.C, CellCode.C, CellCode.D)
    )

    fun matrixCell(departId: String, targetId: String): CellCode {
        val row = MATRIX[departId] ?: throw IllegalArgumentException("Départ hors matrice: $departId")
        val idx = CR_CYCLE.indexOf(targetId)
        require(idx >= 0) { "Cible hors matrice: $targetId" }
        return row[idx]
    }

    fun validationStatus(cell: CellCode): ValidationStatus = when (cell) {
        CellCode.D, CellCode.A, CellCode.T, CellCode.TA -> ValidationStatus.VALIDEE
        CellCode.C -> ValidationStatus.EN_ATTENTE_VALIDATION_VISUELLE
    }

    /**
     * Matrice Beauty croisée (V4 §13) : même source = D ; T1→COMMERCE-T1 = T ;
     * T2→RESTAURATION-T2 = T ; toute autre association autorisée = C.
     */
    fun beautyCell(beautyId: String, targetId: String): CellCode {
        val canonical = BeautyTemplatePackageBinding.canonicalPackageId(beautyId)
        if (targetId == canonical) return CellCode.D
        return when {
            beautyId.endsWith("-T1") && targetId == "COMMERCE-T1" -> CellCode.T
            beautyId.endsWith("-T2") && targetId == "RESTAURATION-T2" -> CellCode.T
            else -> CellCode.C
        }
    }

    // --- Règles de normalisation (liste blanche, versionnées) ---

    /** Textes fixes incompatibles neutralisés dans les profils croisés (§7.1). */
    private val BANNED_FIXED_TEXTS = listOf("PLAT DU JOUR", "EN PROMOTION", "PROMOTION")

    /**
     * Champs requis de la cible pouvant devenir facultatifs dans la VUE
     * effective lorsqu'ils sont absents des réponses adaptées et que leurs
     * fenêtres ont été neutralisées (§7.2-§7.4). Tout autre champ requis
     * absent bloque l'association (BLOQUEE_PAR_DONNEE_MANQUANTE).
     */
    private val OPTIONALIZABLE_FIELDS = setOf(
        "demonstration", "accroche", "prix", "habituel", "promo", "offre", "contenu", "fin"
    )

    private val PRODUCT_FIELDS = setOf("produit", "nom", "commerce", "offre")
    private val PLACEHOLDER = Regex("""\{([a-zA-Z0-9_]+)\}""")

    fun build(
        targetPkg: LoadedTemplatePackage,
        departId: String,
        departProfileId: String,
        cell: CellCode,
        rawResponses: Map<String, String>
    ): BuiltProfile {
        val master = targetPkg.renderPlan
        val status = validationStatus(cell)
        if (departProfileId == targetIdOf(targetPkg)) {
            // Profil natif : plan, formulaire et réponses strictement inchangés.
            return BuiltProfile(
                cell = cell,
                validationStatus = status,
                effectivePlan = master,
                effectiveFormSpec = targetPkg.formSpec,
                effectiveConstraints = targetPkg.jobSchemaConstraints,
                adaptedResponses = rawResponses.toMap(),
                neutralizedWindows = emptyList(),
                recadrageC1 = false,
                composition = compositionOf(master, master.textOverlay?.windows.orEmpty(), master.textOverlay),
                blockedReason = null,
                profileHash = profileHash(departProfileId, master.templateId, master, emptyList(), false, emptyMap()),
                planHash = planStructuralHash(master)
            )
        }

        val adapted = adaptResponses(targetPkg, departProfileId, rawResponses)

        // Requis absents : facultatifs explicitement autorisés sinon blocage.
        val requiredKeys = targetPkg.formSpec.requiredKeys() +
            (targetPkg.jobSchemaConstraints?.requiredResponses ?: emptySet())
        val missingRequired = requiredKeys.filter { adapted[it].isNullOrBlank() }
        val optionalized = missingRequired.filter { it in OPTIONALIZABLE_FIELDS }.toSet()
        val stillMissing = missingRequired - optionalized
        var blockedReason: String? = if (stillMissing.isNotEmpty()) {
            "DONNEE_MANQUANTE:${stillMissing.sorted().joinToString(",")}"
        } else null

        val effectiveFormSpec = if (optionalized.isEmpty()) targetPkg.formSpec else targetPkg.formSpec.copy(
            questions = targetPkg.formSpec.questions.map { q ->
                if (q.key in optionalized) q.copy(required = false) else q
            }
        )
        val effectiveConstraints = targetPkg.jobSchemaConstraints?.let { schema ->
            if (optionalized.isEmpty() || schema.requiredResponses.intersect(optionalized).isEmpty()) schema
            else schema.copy(requiredResponses = schema.requiredResponses - optionalized)
        }

        // Neutralisation ciblée des fenêtres incompatibles (copie défensive).
        val neutralized = mutableListOf<String>()
        var effectiveOverlay: TextOverlaySpec? = master.textOverlay
        var effectiveKeptWindows: List<TextWindowSpec> = master.textOverlay?.windows.orEmpty()
        master.textOverlay?.let { overlay ->
            val kept = mutableListOf<TextWindowSpec>()
            for (window in overlay.windows) {
                val fields = windowFields(window, overlay)
                val banned = bannedFixedText(window)
                val missingFields = fields.filter { adapted[it].isNullOrBlank() }
                val firstNonEmptyOk = window.firstNonEmptyBinding &&
                    fields.any { !adapted[it].isNullOrBlank() }
                when {
                    banned != null -> neutralized += "${window.startFrame}-${window.endFrameExcluded}:${window.fieldKey}:TEXTE_FIXE"
                    missingFields.isNotEmpty() && !firstNonEmptyOk ->
                        neutralized += "${window.startFrame}-${window.endFrameExcluded}:${window.fieldKey}:CHAMP_ABSENT(${missingFields.first()})"
                    else -> kept += window
                }
            }
            if (kept.size != overlay.windows.size) {
                val keptGroupIds = kept.map { it.motionGroupId }.filter { it.isNotBlank() }.toSet()
                val keptGroups = overlay.motionGroups.filter { it.id in keptGroupIds }
                effectiveOverlay = overlay.copy(windows = kept.toList(), motionGroups = keptGroups.toList())
            }
            effectiveKeptWindows = kept
        }

        // Recadrage source Commerce T1 (§7.8) : uniquement la copie effective.
        var effectiveScenes = master.scenes
        var recadrage = false
        if (targetIdOf(targetPkg) == "COMMERCE-T1") {
            recadrage = true
            effectiveScenes = master.scenes.map { scene ->
                scene.copy(shots = scene.shots.map { shot -> shot.copy(sourceInFrame = 0) })
            }
        }

        val effectivePlan = master.copy(scenes = effectiveScenes, textOverlay = effectiveOverlay)
        val composition = compositionOf(effectivePlan, effectiveKeptWindows, master.textOverlay)
        if (composition.verdict == CompositionVerdict.BLOQUE && blockedReason == null) {
            blockedReason = "COMPOSITION_SANS_PRODUIT_OU_NOM"
        }

        return BuiltProfile(
            cell = cell,
            validationStatus = status,
            effectivePlan = effectivePlan,
            effectiveFormSpec = effectiveFormSpec,
            effectiveConstraints = effectiveConstraints,
            adaptedResponses = adapted,
            neutralizedWindows = neutralized,
            recadrageC1 = recadrage,
            composition = composition,
            blockedReason = blockedReason,
            profileHash = profileHash(departProfileId, targetIdOf(targetPkg), effectivePlan, neutralized, recadrage, adapted),
            planHash = planStructuralHash(effectivePlan)
        )
    }

    private fun targetIdOf(pkg: LoadedTemplatePackage): String = pkg.templateId

    /**
     * Champs réellement lus par le moteur pour cette fenêtre, en miroir de
     * `TextFieldResolver.resolveFieldText` (templates blancs/accent, sinon
     * lignes de template, sinon liaisons `fieldBindings`, sinon `fieldKey`).
     */
    fun windowFields(window: TextWindowSpec, overlay: TextOverlaySpec): Set<String> {
        val out = linkedSetOf<String>()
        fun placeholders(text: String?) {
            text?.let { t -> PLACEHOLDER.findAll(t).forEach { out += it.groupValues[1] } }
        }
        if (window.whiteTextTemplate != null || window.accentTextTemplate != null) {
            placeholders(window.whiteTextTemplate)
            placeholders(window.accentTextTemplate)
            return out
        }
        val tplLines = window.templateLines
        if (tplLines != null) {
            tplLines.forEach { placeholders(it) }
            return out
        }
        val bound = overlay.fieldBindings[window.fieldKey]
        if (bound != null) out.addAll(bound)
        else if (window.fieldKey.isNotBlank()) out += window.fieldKey
        return out
    }

    private fun bannedFixedText(window: TextWindowSpec): String? {
        val texts = mutableListOf<String>()
        window.templateLines?.let { texts.addAll(it) }
        window.whiteTextTemplate?.let { texts += it }
        window.accentTextTemplate?.let { texts += it }
        window.conditionTextTemplate?.let { texts += it }
        val joined = texts.joinToString("\n").uppercase()
        return BANNED_FIXED_TEXTS.firstOrNull { joined.contains(it) }
    }

    private fun compositionOf(
        plan: RenderPlan,
        keptWindows: List<TextWindowSpec>,
        overlay: TextOverlaySpec?
    ): CompositionReport {
        val perScene = linkedMapOf<String, Int>()
        for (scene in plan.scenes) perScene[scene.id] = 0
        var hasProductOrName = false
        for (window in keptWindows) {
            val scene = plan.scenes.firstOrNull { window.startFrame in it.startFrame until it.endFrameExcluded }
            val key = scene?.id ?: "HORS_SCENE"
            perScene[key] = (perScene[key] ?: 0) + 1
            if (overlay != null && windowFields(window, overlay).intersect(PRODUCT_FIELDS).isNotEmpty()) {
                hasProductOrName = true
            }
        }
        val verdict = when {
            !hasProductOrName -> CompositionVerdict.BLOQUE
            keptWindows.size < 3 -> CompositionVerdict.TROP_VIDE
            else -> CompositionVerdict.EXPLOITABLE
        }
        return CompositionReport(
            activeWindowCount = keptWindows.size,
            perSceneWindowCounts = perScene,
            hasProductOrName = hasProductOrName,
            verdict = verdict
        )
    }

    /**
     * Réponses adaptées : valeurs réelles uniquement, clés de la cible
     * uniquement. Renommages exacts autorisés : `nom`→`commerce`,
     * `quartier`→`localisation`. Règles conditionnelles du fondateur :
     * `offre`→`produit` (départ RESTAURATION-T5, §7.5) et `promo`→`prix`
     * (départ COMMERCE-T4, §7.6). Jamais d'invention, jamais
     * `accroche`→`demonstration`, jamais de fabrication d'ancien prix.
     */
    fun adaptResponses(
        targetPkg: LoadedTemplatePackage,
        departProfileId: String,
        rawResponses: Map<String, String>
    ): Map<String, String> {
        val targetKeys = targetPkg.formSpec.keys()
        val out = linkedMapOf<String, String>()
        for ((key, value) in rawResponses) {
            if (key in targetKeys && value.isNotBlank()) out[key] = value
        }
        fun rename(from: String, to: String, transform: (String) -> String = { it }) {
            if (to in targetKeys && out[to].isNullOrBlank()) {
                val value = rawResponses[from]?.takeIf { it.isNotBlank() }
                if (value != null) out[to] = transform(value)
            }
        }
        rename("nom", "commerce")
        rename("quartier", "localisation")
        if (departProfileId == "RESTAURATION-T5") {
            rename("offre", "produit") { value ->
                if (looksLikePromotionText(value)) "" else value
            }
            if (out["produit"].isNullOrBlank()) out.remove("produit")
        }
        if (departProfileId == "COMMERCE-T4") {
            rename("promo", "prix") { stripTrailingCurrency(it) }
            if (out["prix"].isNullOrBlank()) out.remove("prix")
        }
        // Évite « 8 000 FCFA FCFA » quand la cible affiche déjà la devise en dur (§7.7).
        val prix = out["prix"]
        if (!prix.isNullOrBlank() && targetPlanHasLiteralCurrency(targetPkg.renderPlan)) {
            out["prix"] = stripTrailingCurrency(prix)
        }
        return out
    }

    private fun targetPlanHasLiteralCurrency(plan: RenderPlan): Boolean {
        val overlay = plan.textOverlay ?: return false
        val texts = overlay.windows.flatMap { w ->
            listOfNotNull(
                w.templateLines?.joinToString("\n"),
                w.whiteTextTemplate, w.accentTextTemplate, w.conditionTextTemplate
            )
        }
        return texts.any { it.contains("FCFA", ignoreCase = true) }
    }

    /** Retire une devise finale déjà exprimée par la valeur (la cible peut la ré-ajouter). */
    fun stripTrailingCurrency(value: String): String =
        Regex("""(?i)\s*FCFA\.?\s*$""").replace(value.trim(), "").trim()

    /**
     * Garde-fou sémantique §7.5 : une valeur qui ressemble à une promotion
     * (pourcentage, remise, gratuité) ne doit jamais devenir un nom de produit.
     */
    fun looksLikePromotionText(value: String): Boolean {
        val v = value.lowercase()
        return v.contains("%") || v.contains("promo") || v.contains("remise") ||
            v.contains("gratuit") || Regex("""-\s?\d""").containsMatchIn(v)
    }

    /** Empreinte structurelle déterministe d'un plan (pas une sérialisation d'octets). */
    fun planStructuralHash(plan: RenderPlan): String {
        val sb = StringBuilder()
        sb.append(plan.templateId).append('|').append(plan.version).append('|')
            .append(plan.fps).append('|').append(plan.width).append('x').append(plan.height)
            .append('|').append(plan.totalFrames)
        for (scene in plan.scenes) {
            sb.append("|S:").append(scene.id).append(':').append(scene.startFrame)
                .append('-').append(scene.endFrameExcluded)
            for (shot in scene.shots) {
                sb.append("|H:").append(shot.shotId).append(':')
                    .append(shot.sourceInFrame).append('-').append(shot.sourceOutFrame)
                    .append(':').append(shot.outStartFrame).append('-').append(shot.outEndFrameExcluded)
            }
        }
        sb.append("|T:").append(plan.transitions.size)
        plan.textOverlay?.let { overlay ->
            for (w in overlay.windows) {
                sb.append("|W:").append(w.startFrame).append('-').append(w.endFrameExcluded)
                    .append(':').append(w.fieldKey)
                    .append(':').append(windowFields(w, overlay).sorted().joinToString(","))
            }
        }
        sb.append("|E:").append(plan.visualEffects.size)
        return sha256Hex(sb.toString())
    }

    private fun profileHash(
        departProfileId: String,
        targetId: String,
        effectivePlan: RenderPlan,
        neutralized: List<String>,
        recadrage: Boolean,
        adapted: Map<String, String>
    ): String {
        val canonical = listOf(
            RULESET_VERSION, departProfileId, targetId, effectivePlan.version,
            neutralized.sorted().joinToString(";"),
            "recadrageC1=$recadrage",
            "responses=${adapted.keys.sorted().joinToString(",")}",
            "plan=${planStructuralHash(effectivePlan)}"
        ).joinToString("|")
        return sha256Hex(canonical)
    }

    fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
