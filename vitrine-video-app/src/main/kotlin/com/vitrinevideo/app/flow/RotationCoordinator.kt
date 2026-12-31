package com.vitrinevideo.app.flow

import android.content.Context
import android.util.Log
import com.vitrinevideo.app.BuildConfig
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.audio.GlobalMusicCatalogue
import com.vitrinevideo.engine.audio.MusicCatalogue
import com.vitrinevideo.engine.audio.ProductionRow
import com.vitrinevideo.engine.audio.RotationLedger
import com.vitrinevideo.engine.audio.RotationStoreV2
import com.vitrinevideo.engine.audio.SelectedMusic
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import java.io.File

/** Épuisement du catalogue musical : arrêt propre, captures conservées, compteurs inchangés. */
class RotationMusicExhaustedException(message: String) : IllegalStateException(message)

/**
 * Coordinateur de rotation (§4.1 FICHIER 1) : orchestre les interfaces
 * existantes sans jamais toucher à la caméra ni réécrire le moteur vidéo.
 *
 * - cycle JSON des huit configurations dans l'ordre fondateur, compteurs
 *   indépendants par (groupe, départ, type) ;
 * - cycle Beauty sur les trois packages sources, neuf identités distinctes ;
 * - choix JSON gelé avant rendu, conservé pendant les essais musicaux ;
 * - musique globale verrouillée après sondes du catalogue, passage
 *   automatique borné au pool en cas d'échec, tentatives journalisées ;
 * - validation atomique des deux compteurs après MP4 vérifié uniquement.
 */
class RotationCoordinator(
    private val ledger: RotationLedger,
    private val catalogue: MusicCatalogue,
    private val mode: Mode
) {

    constructor(context: Context, rotationDbFile: File) : this(
        RotationStoreV2(context, rotationDbFile),
        GlobalMusicCatalogue(
            context,
            File(context.filesDir, "music_libraries"),
            File(context.cacheDir, "vitrine_global_music")
        ),
        Companion.mode(context)
    )

    enum class Mode { DISABLED, FOUNDER_QA, COMMERCIAL }

    companion object {
        const val TAG = "VitrineRotation"
        const val GROUP_CR = "COMMERCE_RESTAURATION"
        const val GROUP_BEAUTY = "BEAUTY"
        const val TYPE_JSON = "JSON"
        const val TYPE_MUSIC = "MUSIC"

        /** Ordre Beauty des trois packages sources (§5.3), associations COPY-CALL natives. */
        val BEAUTY_CYCLE: List<String> = listOf("RESTAURATION-T2", "COMMERCE-T1", "RESTAURATION-T5")

        private val MUSIC_FAILURE_MARKERS = listOf(
            "pcm", "mediacodec", "mediaextractor", "aucune piste audio",
            "music_48k", "decoder audio", "décodage audio"
        )

        /**
         * Résolution pure du mode d'activation (§16) : réglage explicite
         * prioritaire ; à défaut, la variante FounderQA autorise les tests
         * fondateur et la Release commerciale reste désactivée.
         */
        fun resolveMode(prefMode: String?, isCandidateTestBuild: Boolean): Mode = when (prefMode) {
            "commercial" -> Mode.COMMERCIAL
            "founder_qa" -> Mode.FOUNDER_QA
            "disabled" -> Mode.DISABLED
            else -> if (isCandidateTestBuild) Mode.FOUNDER_QA else Mode.DISABLED
        }

        fun mode(context: Context): Mode {
            val pref = context.getSharedPreferences("vitrine_rotation_switch", Context.MODE_PRIVATE)
                .getString("mode", null)
            return resolveMode(pref, BuildConfig.IS_CANDIDATE_TEST_BUILD)
        }
    }

    /** Production préparée et gelée, prête pour le moteur existant. */
    data class PreparedProduction(
        val productionId: String,
        val groupe: String,
        val departId: String,
        val departProfileId: String,
        val targetId: String,
        val targetVersion: String,
        val cell: RotationProfiles.CellCode,
        val validationStatus: RotationProfiles.ValidationStatus,
        val effectivePkg: LoadedTemplatePackage,
        val adaptedResponses: Map<String, String>,
        val profileHash: String,
        val planHash: String,
        val compositionVerdict: RotationProfiles.CompositionVerdict,
        /** Musique courante verrouillée ; remplacée par [excludeAndNextMusic] en cas d'échec d'intégration. */
        var music: SelectedMusic
    )

    private fun cellFor(beauty: Boolean, departId: String, departProfileId: String, targetId: String) =
        if (beauty) RotationProfiles.beautyCell(departId, targetId)
        else RotationProfiles.matrixCell(departProfileId, targetId)

    private fun effectivePkgOf(
        targetPkg: LoadedTemplatePackage,
        built: RotationProfiles.BuiltProfile,
        beauty: Boolean,
        departProfileId: String
    ): LoadedTemplatePackage {
        var eff = targetPkg.copy(
            renderPlan = built.effectivePlan,
            formSpec = built.effectiveFormSpec,
            jobSchemaConstraints = built.effectiveConstraints
        )
        if (beauty && targetPkg.templateId == departProfileId) {
            // Cible = source native de la session Beauty : vue de validation native inchangée.
            eff = BeautyTemplatePackageBinding.beautyValidationView(eff)
        }
        return eff
    }

    /**
     * Prépare une production : choisit (ou reprend) la cible, construit le
     * profil temporaire, verrouille la musique vérifiée et gèle les choix.
     *
     * @return null pour un repli natif explicite (aucune association autorisée
     *         ou toutes bloquées par donnée manquante) ; dans ce cas, aucun
     *         compteur de rotation n'est touché.
     * @throws RotationMusicExhaustedException si aucune piste musicale ne passe
     *         les sondes (captures conservées, compteurs inchangés).
     */
    fun prepare(
        departId: String,
        creationId: String,
        rawResponses: Map<String, String>,
        loadPackage: (String) -> LoadedTemplatePackage,
        applyResponses: (Map<String, String>) -> Unit
    ): PreparedProduction? {
        if (mode == Mode.DISABLED) return null
        val beauty = BeautyTemplatePackageBinding.isBeautySession(departId)
        val groupe = if (beauty) GROUP_BEAUTY else GROUP_CR
        val departProfileId = if (beauty) {
            BeautyTemplatePackageBinding.canonicalPackageId(departId)
        } else {
            departId
        }
        val cycle = if (beauty) BEAUTY_CYCLE else RotationProfiles.CR_CYCLE

        // Index musical global (une fois) ; les packages sont déjà vérifiés par le loader.
        val allPackages = linkedMapOf<String, LoadedTemplatePackage>()
        for (id in RotationProfiles.CR_CYCLE) {
            runCatching { loadPackage(id) }.getOrNull()?.let { allPackages[id] = it }
        }
        catalogue.ensureIndex(allPackages)

        // Reprise : une production ouverte pour cette création garde son choix gelé.
        val open = ledger.findOpenProductionByCreation(creationId)
        if (open != null && open.departId == departId && open.groupe == groupe) {
            val targetPkg = loadPackage(open.cibleId)
            val cell = cellFor(beauty, departId, departProfileId, open.cibleId)
            val built = RotationProfiles.build(targetPkg, departId, departProfileId, cell, rawResponses)
            if (built.blockedReason != null) {
                Log.w(TAG, "reprise bloquée (${built.blockedReason}) — repli natif")
                return null
            }
            ledger.updateProductionState(open.productionId, "CHOIX_JSON_GELE")
            val music = catalogue.selectNext(
                ledger, groupe, departId, open.productionId, ledger.failedMusicKeys(open.productionId)
            ) ?: throw exhausted(open.productionId)
            ledger.setProductionMusic(open.productionId, music.logicalKey, music.sha256)
            ledger.updateRotationPosition(groupe, departId, TYPE_MUSIC, open.productionId, music.logicalIndex)
            ledger.updateProductionState(open.productionId, "RECHERCHE_MUSIQUE")
            ledger.updateProductionState(open.productionId, "MUSIQUE_VERIFIEE")
            applyResponses(built.adaptedResponses)
            Log.i(TAG, "reprise production=${open.productionId} depart=$departId cible=${open.cibleId} musique=${music.logicalKey}")
            return PreparedProduction(
                productionId = open.productionId,
                groupe = groupe,
                departId = departId,
                departProfileId = departProfileId,
                targetId = open.cibleId,
                targetVersion = targetPkg.version,
                cell = cell,
                validationStatus = built.validationStatus,
                effectivePkg = effectivePkgOf(targetPkg, built, beauty, departProfileId),
                adaptedResponses = built.adaptedResponses,
                profileHash = built.profileHash,
                planHash = built.planHash,
                compositionVerdict = built.composition.verdict,
                music = music
            )
        }

        // Sélection de la prochaine cible autorisée dans le cycle du départ.
        val lastPos = ledger.lastValidatedPosition(groupe, departId, TYPE_JSON)
        var chosenIndex = -1
        var chosenPkg: LoadedTemplatePackage? = null
        var chosenBuilt: RotationProfiles.BuiltProfile? = null
        for (offset in 1..cycle.size) {
            val idx = if (lastPos == null) offset - 1 else (lastPos + offset).mod(cycle.size)
            val candidate = cycle[idx]
            val cell = cellFor(beauty, departId, departProfileId, candidate)
            val status = RotationProfiles.validationStatus(cell)
            val allowed = when (mode) {
                Mode.FOUNDER_QA -> status == RotationProfiles.ValidationStatus.VALIDEE ||
                    status == RotationProfiles.ValidationStatus.EN_ATTENTE_VALIDATION_VISUELLE
                Mode.COMMERCIAL -> status == RotationProfiles.ValidationStatus.VALIDEE
                Mode.DISABLED -> false
            }
            if (!allowed) continue
            val pkg = runCatching { loadPackage(candidate) }.getOrNull() ?: continue
            if (pkg.templateId != candidate) {
                Log.w(TAG, "cible rejetée (identité chargée ${pkg.templateId} != $candidate)")
                continue
            }
            val built = RotationProfiles.build(pkg, departId, departProfileId, cell, rawResponses)
            if (built.blockedReason != null) {
                Log.w(TAG, "association $departProfileId->$candidate bloquée: ${built.blockedReason} — candidat suivant")
                continue
            }
            if (built.composition.verdict == RotationProfiles.CompositionVerdict.TROP_VIDE &&
                mode == Mode.COMMERCIAL
            ) {
                Log.w(TAG, "association $departProfileId->$candidate trop vide en mode commercial — candidat suivant")
                continue
            }
            chosenIndex = idx
            chosenPkg = pkg
            chosenBuilt = built
            break
        }
        val pkg = chosenPkg ?: return null
        val built = chosenBuilt ?: return null
        val targetId = cycle[chosenIndex]

        // Gel des choix (production + rotation JSON) avant toute recherche musicale.
        val productionId = "ROT-" + RotationProfiles.sha256Hex(
            "$creationId|$groupe|$departId|$targetId"
        ).take(24)
        ledger.createProduction(
            ProductionRow(
                productionId = productionId,
                creationId = creationId,
                groupe = groupe,
                departId = departId,
                departProfil = departProfileId,
                cibleId = targetId,
                cibleVersion = pkg.version,
                profilCode = built.cell.name,
                statutValidation = built.validationStatus.name,
                rulesetVersion = RotationProfiles.RULESET_VERSION,
                profileHash = built.profileHash,
                planHash = built.planHash,
                captureSha256s = "",
                musiqueKey = "",
                musiqueSha256 = "",
                sessionId = creationId,
                etat = "CREEE",
                horodatage = System.currentTimeMillis()
            )
        )
        ledger.updateProductionState(productionId, "CHOIX_JSON_GELE")
        ledger.insertRotationChoice(groupe, departId, TYPE_JSON, productionId, chosenIndex)

        val music = catalogue.selectNext(ledger, groupe, departId, productionId, emptySet())
        if (music == null) {
            ledger.updateProductionState(productionId, "FAILED_PRESERVED")
            ledger.markRotationsFailed(productionId)
            throw exhausted(productionId)
        }
        ledger.setProductionMusic(productionId, music.logicalKey, music.sha256)
        ledger.insertRotationChoice(groupe, departId, TYPE_MUSIC, productionId, music.logicalIndex)
        ledger.updateProductionState(productionId, "RECHERCHE_MUSIQUE")
        ledger.updateProductionState(productionId, "MUSIQUE_VERIFIEE")

        applyResponses(built.adaptedResponses)
        Log.i(
            TAG,
            "production=$productionId depart=$departId cible=$targetId cellule=${built.cell} " +
                "musique=${music.logicalKey} fenetresNeutralisees=${built.neutralizedWindows.size} " +
                "composition=${built.composition.verdict}"
        )
        return PreparedProduction(
            productionId = productionId,
            groupe = groupe,
            departId = departId,
            departProfileId = departProfileId,
            targetId = targetId,
            targetVersion = pkg.version,
            cell = built.cell,
            validationStatus = built.validationStatus,
            effectivePkg = effectivePkgOf(pkg, built, beauty, departProfileId),
            adaptedResponses = built.adaptedResponses,
            profileHash = built.profileHash,
            planHash = built.planHash,
            compositionVerdict = built.composition.verdict,
            music = music
        )
    }

    private fun exhausted(productionId: String) = RotationMusicExhaustedException(
        "MUSIC_CATALOG_EXHAUSTED: aucune piste musicale vérifiée pour la production $productionId. " +
            "Tes scènes sont conservées ; réessaie le montage."
    )

    /** Empreintes SHA-256 des quatre prises réelles, rattachées à la production (§9). */
    fun attachCaptureHashes(prepared: PreparedProduction, hashes: List<String>) {
        ledger.attachCaptureHashes(prepared.productionId, hashes.joinToString(","))
    }

    /**
     * Échec d'intégration/rendu attribuable à la musique : journalise la
     * tentative (jamais une livraison), exclut la piste pour cette production
     * et sélectionne la suivante dans la borne du catalogue.
     */
    fun excludeAndNextMusic(prepared: PreparedProduction): SelectedMusic? {
        ledger.logTentative(prepared.productionId, prepared.music.logicalKey, "INTEGRATION", "ECHEC", "RENDER_FAILURE")
        val next = catalogue.selectNext(
            ledger, prepared.groupe, prepared.departId, prepared.productionId,
            ledger.failedMusicKeys(prepared.productionId)
        ) ?: return null
        ledger.setProductionMusic(prepared.productionId, next.logicalKey, next.sha256)
        ledger.updateRotationPosition(
            prepared.groupe, prepared.departId, TYPE_MUSIC, prepared.productionId, next.logicalIndex
        )
        prepared.music = next
        return next
    }

    /** Échec définitif de la production : captures conservées, aucun compteur avancé. */
    fun markProductionFailed(prepared: PreparedProduction, code: String) {
        ledger.logTentative(prepared.productionId, prepared.music.logicalKey, "PRODUCTION", "ECHEC", code)
        ledger.updateProductionState(prepared.productionId, "FAILED_PRESERVED")
        ledger.markRotationsFailed(prepared.productionId)
        Log.w(TAG, "production=${prepared.productionId} FAILED_PRESERVED ($code)")
    }

    /**
     * Validation atomique des deux compteurs après MP4 vérifié (§12.4).
     * Idempotent : un rejeu ne progresse jamais deux fois.
     */
    fun validateAfterVerifiedMp4(prepared: PreparedProduction): Boolean {
        ledger.updateProductionState(prepared.productionId, "MP4_VERIFIE")
        val validated = ledger.validateAtomically(
            prepared.productionId,
            musicProfileId(prepared),
            prepared.music.logicalIndex
        )
        if (validated) {
            Log.i(
                TAG,
                "rotations validées production=${prepared.productionId} JSON=${prepared.targetId} " +
                    "musique=${prepared.music.logicalKey}"
            )
        }
        return validated
    }

    fun markPublished(prepared: PreparedProduction) {
        ledger.updateProductionState(prepared.productionId, "PUBLIEE")
    }

    fun musicProfileId(prepared: PreparedProduction): String =
        "GLOBAL/${prepared.groupe}/${prepared.departId}"

    /**
     * Vrai uniquement si l'échec est attribuable à l'audio (§11.3) : on ne
     * passe jamais à la piste suivante pour une erreur vidéo générale.
     */
    fun isMusicAttributable(failure: RenderOutcome.Failure): Boolean {
        val error = failure.error
        if (error.stage == "AUDIO_DECODE") return true
        if (error.stage != "ENGINE") return false
        val haystack = (error.causeChain.orEmpty() + "\n" + error.message).lowercase()
        return MUSIC_FAILURE_MARKERS.any { haystack.contains(it) }
    }
}
