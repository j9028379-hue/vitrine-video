package com.vitrinevideo.app

import com.vitrinevideo.app.flow.BeautyTemplatePackageBinding
import com.vitrinevideo.app.flow.RotationCoordinator
import com.vitrinevideo.engine.audio.MusicCatalogue
import com.vitrinevideo.engine.audio.ProductionRow
import com.vitrinevideo.engine.audio.ProductionStateMachine
import com.vitrinevideo.engine.audio.RotationLedger
import com.vitrinevideo.engine.audio.SelectedMusic
import com.vitrinevideo.engine.form.RenderJobSchemaConstraints
import com.vitrinevideo.engine.form.TemplateFormQuestion
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.interpreter.ApprovedTrack
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.interpreter.BandExportSpec
import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.interpreter.TextEntryAnim
import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextReliefSpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplateCatalogueEntry
import com.vitrinevideo.engine.pkg.TemplatePackageManifest
import java.io.File

/** Fabrique de packages/plans fictifs minimalistes pour les tests de rotation (JVM, sans Android). */
object RotationTestFixtures {

    fun window(
        start: Int,
        end: Int,
        fieldKey: String,
        templates: List<String>? = null,
        strikethrough: Boolean = false,
        firstNonEmptyBinding: Boolean = false
    ): TextWindowSpec = TextWindowSpec(
        startFrame = start,
        endFrameExcluded = end,
        fieldKey = fieldKey,
        templateLines = templates,
        entryAnim = TextEntryAnim.FONDU,
        strikethrough = strikethrough,
        firstNonEmptyBinding = firstNonEmptyBinding
    )

    fun overlay(windows: List<TextWindowSpec>): TextOverlaySpec = TextOverlaySpec(
        fontFamily = "serif",
        fontWeight = 700,
        fontRelativePath = "fonts/test.ttf",
        colorHex = "#FFFFFF",
        defaultStyle = TextStyleSpec(32.0, 600.0, 36.0, 300.0, 500.0, 32.0),
        endSectionStyle = null,
        endSectionStartFrame = null,
        exportBand = BandExportSpec(0, 1280),
        relief = TextReliefSpec("0,0,0,255", 0.0, 0.0, 0.0, "0,0,0,255", 0.0),
        wave = null,
        fieldBindings = emptyMap(),
        maxLinesByField = emptyMap(),
        windows = windows
    )

    fun scene(id: String, start: Int, end: Int, sourceIn: Int = 0): SceneSpec = SceneSpec(
        id = id,
        startFrame = start,
        endFrameExcluded = end,
        shots = listOf(CutSegmentSpec("sh-$id", id, sourceIn, sourceIn + (end - start), start, end))
    )

    fun defaultScenes(sourceIn: Int = 0): List<SceneSpec> = listOf(
        scene("S1", 0, 180, sourceIn),
        scene("S2", 180, 420, sourceIn),
        scene("S3", 420, 630, sourceIn),
        scene("S4", 630, 900, sourceIn)
    )

    /** Fenêtres génériques couvrant produit/nom/prix/contact (composition exploitable). */
    fun defaultWindows(): List<TextWindowSpec> = listOf(
        window(10, 60, "nom", listOf("{nom}")),
        window(190, 240, "produit", listOf("{produit}")),
        window(430, 480, "prix", listOf("{prix}")),
        window(700, 760, "whatsapp", listOf("{whatsapp}"))
    )

    fun track(number: Int): ApprovedTrack = ApprovedTrack(
        number = number, title = "Titre $number", artist = "Artiste",
        licence = "Pixabay Content License", credit = "Crédit $number",
        relativePath = "audio/$number.mp3", sha256 = "sha-$number"
    )

    fun pkg(
        dir: File,
        templateId: String,
        version: String = "1.0.0",
        requiredKeys: List<String> = listOf("nom", "produit", "prix", "whatsapp", "quartier"),
        optionalKeys: List<String> = listOf("accroche"),
        windows: List<TextWindowSpec> = defaultWindows(),
        scenes: List<SceneSpec> = defaultScenes(),
        requiredResponses: Set<String>? = null
    ): LoadedTemplatePackage {
        val questions = requiredKeys.map { TemplateFormQuestion(it, it, "", true, "texte") } +
            optionalKeys.map { TemplateFormQuestion(it, it, "", false, "texte") }
        val formSpec = TemplateFormSpec("Test $templateId", questions)
        val plan = RenderPlan(
            templateId = templateId,
            version = version,
            fps = 30,
            width = 720,
            height = 1280,
            totalFrames = 900,
            scenes = scenes,
            transitions = emptyList(),
            textOverlay = overlay(windows),
            colorMode = "source_native",
            audioProfileId = "profil-$templateId",
            requiredCapabilities = emptySet(),
            unknownCapabilities = emptyList()
        )
        val constraints = RenderJobSchemaConstraints(
            expectedTemplateId = templateId,
            expectedTemplateVersion = version,
            requiredResponses = requiredResponses ?: requiredKeys.toSet(),
            responseMinLengths = emptyMap(),
            allowedResponseKeys = (requiredKeys + optionalKeys).toSet(),
            additionalResponsesAllowed = false,
            requiredSceneIds = listOf("S1", "S2", "S3", "S4"),
            sha256Regex = Regex("^[0-9a-f]{64}$"),
            expectedScreenNumbers = listOf(1, 2, 3, 4)
        )
        return LoadedTemplatePackage(
            packageDir = dir,
            manifestFile = File(dir, "MANIFEST.json"),
            partitionFile = File(dir, "partition.json"),
            audioProfileFile = null,
            formFile = File(dir, "form.json"),
            captureGuideFile = File(dir, "guides.json"),
            jobSchemaFile = null,
            manifest = TemplatePackageManifest("1", templateId, version, "2026-01-01", emptyList()),
            catalogueEntry = TemplateCatalogueEntry(
                templateId, version, templateId, "test", "actif", 30.0, "720x1280",
                "partition.json", "audio/profil.json", "form.json", "guides.json", "", ""
            ),
            renderPlan = plan,
            audioProfile = AudioProfileSpec(
                "profil-$templateId", version, "validé", "cycle",
                listOf(1), true, true, listOf(track(1)),
                AudioMixConfig("profil-$templateId", includeCaptureVoice = true)
            ),
            formSpec = formSpec,
            captureGuides = emptyList(),
            jobSchemaConstraints = constraints,
            templateSchemaJson = null,
            approvalSummary = null
        )
    }

    /** Les huit packages génériques du cycle (versions réelles : C-T1 en 2.0.0). */
    fun cyclePackages(root: File): Map<String, LoadedTemplatePackage> {
        val ids = listOf(
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
        )
        return ids.associateWith { id ->
            val dir = File(root, id).apply { mkdirs() }
            when (id) {
                "COMMERCE-T1" -> pkg(dir, id, version = "2.0.0")
                "COMMERCE-T3" -> pkg(
                    dir, id,
                    requiredKeys = listOf("nom", "produit", "demonstration"),
                    optionalKeys = listOf("prix", "whatsapp", "quartier"),
                    windows = defaultWindows() + window(200, 260, "demonstration", listOf("{demonstration}"))
                )
                "COMMERCE-T4" -> pkg(
                    dir, id,
                    requiredKeys = listOf("commerce", "produit", "localisation", "whatsapp"),
                    optionalKeys = listOf("habituel", "promo"),
                    windows = defaultWindows()
                )
                "RESTAURATION-T5" -> pkg(
                    dir, id,
                    requiredKeys = listOf("nom", "offre", "contenu", "prix", "whatsapp", "quartier"),
                    optionalKeys = emptyList(),
                    windows = defaultWindows() +
                        window(200, 260, "offre", listOf("{offre}")) +
                        window(300, 360, "contenu", listOf("{contenu}"))
                )
                else -> pkg(dir, id)
            }
        }
    }

    fun filledResponses(vararg extras: Pair<String, String>): Map<String, String> = linkedMapOf(
        "nom" to "Boutique Aya",
        "produit" to "Robe pagne",
        "prix" to "8 000",
        "accroche" to "Nouveautés chaque semaine",
        "quartier" to "Tokpa",
        "whatsapp" to "+229 01 97 00 00 00",
        "commerce" to "Boutique Aya",
        "localisation" to "Tokpa",
        "demonstration" to "Elle tourne sur elle-même",
        "habituel" to "10 000",
        "promo" to "8 000",
        "offre" to "Menu DG",
        "contenu" to "Plat + boisson + dessert"
    ).apply { extras.forEach { (k, v) -> put(k, v) } }

    /** Registre mémoire fidèle au contrat (machine d'états réelle partagée). */
    class FakeLedger : RotationLedger {
        val productions = linkedMapOf<String, ProductionRow>()
        data class RotationEntry(
            val groupe: String, val departId: String, val type: String,
            val productionId: String, var position: Int, var statut: String
        )
        val rotations = mutableListOf<RotationEntry>()
        data class Tentative(val productionId: String, val pisteKey: String, val etape: String, val resultat: String, val code: String)
        val tentatives = mutableListOf<Tentative>()
        val quarantine = linkedMapOf<String, String>()
        var livraisons = 0

        override fun createProduction(row: ProductionRow) { productions[row.productionId] = row }
        override fun getProduction(productionId: String): ProductionRow? = productions[productionId]
        override fun findOpenProductionByCreation(creationId: String): ProductionRow? =
            productions.values
                .filter { it.creationId == creationId && it.etat !in ProductionStateMachine.TERMINAL_SUCCESS }
                .maxByOrNull { it.horodatage }

        override fun updateProductionState(productionId: String, newState: String): Boolean {
            val row = productions[productionId] ?: return false
            if (row.etat == newState) return true
            if (!ProductionStateMachine.canTransition(row.etat, newState)) return false
            productions[productionId] = row.copy(etat = newState)
            return true
        }

        override fun attachCaptureHashes(productionId: String, hashesCsv: String) {
            productions[productionId]?.let { productions[productionId] = it.copy(captureSha256s = hashesCsv) }
        }

        override fun setProductionMusic(productionId: String, musiqueKey: String, musiqueSha256: String) {
            productions[productionId]?.let {
                productions[productionId] = it.copy(musiqueKey = musiqueKey, musiqueSha256 = musiqueSha256)
            }
        }

        override fun insertRotationChoice(groupe: String, departId: String, type: String, productionId: String, position: Int) {
            if (rotations.none { it.groupe == groupe && it.departId == departId && it.type == type && it.productionId == productionId }) {
                rotations += RotationEntry(groupe, departId, type, productionId, position, "CHOISI")
            }
        }

        override fun updateRotationPosition(groupe: String, departId: String, type: String, productionId: String, position: Int) {
            rotations.firstOrNull {
                it.groupe == groupe && it.departId == departId && it.type == type && it.productionId == productionId
            }?.position = position
        }

        override fun lastValidatedPosition(groupe: String, departId: String, type: String): Int? =
            rotations.lastOrNull { it.groupe == groupe && it.departId == departId && it.type == type && it.statut == "VALIDE" }?.position

        override fun lastValidatedMusicKey(groupe: String, departId: String): String? {
            val row = rotations.lastOrNull {
                it.groupe == groupe && it.departId == departId && it.type == "MUSIC" && it.statut == "VALIDE"
            } ?: return null
            return productions[row.productionId]?.musiqueKey
        }

        override fun markRotationsFailed(productionId: String) {
            rotations.filter { it.productionId == productionId && it.statut == "CHOISI" }.forEach { it.statut = "ECHEC" }
        }

        override fun validateAtomically(productionId: String, musicProfileId: String, musicIndex: Int): Boolean {
            val row = productions[productionId] ?: throw IllegalStateException("Production introuvable: $productionId")
            if (row.etat in ProductionStateMachine.TERMINAL_SUCCESS) return false
            val chosen = rotations.count { it.productionId == productionId && it.statut == "CHOISI" }
            check(chosen == 2) { "Validation atomique refusée: $chosen lignes CHOISI (attendu 2)" }
            rotations.filter { it.productionId == productionId && it.statut == "CHOISI" }.forEach { it.statut = "VALIDE" }
            productions[productionId] = row.copy(etat = "ROTATIONS_VALIDEES")
            livraisons++
            return true
        }

        override fun logTentative(productionId: String, pisteKey: String, etape: String, resultat: String, code: String) {
            tentatives += Tentative(productionId, pisteKey, etape, resultat, code)
        }

        override fun failedMusicKeys(productionId: String): Set<String> =
            tentatives.filter { it.productionId == productionId && it.resultat == "ECHEC" }.map { it.pisteKey }.toSet()

        override fun quarantinedKeys(): Set<String> = quarantine.keys.toSet()
        override fun quarantine(pisteKey: String, raison: String, etape: String) { quarantine[pisteKey] = "$etape:$raison" }
        override fun rehabilitate(pisteKey: String, horodatage: Long) { quarantine.remove(pisteKey) }
        override fun touchQuarantineVerification(pisteKey: String, horodatage: Long) = Unit
    }

    /** Catalogue fictif : file de résultats de sélection pilotée par le test. */
    class FakeCatalogue : MusicCatalogue {
        var ensuredWith: List<String>? = null
        val selectQueue = mutableListOf<SelectedMusic?>()
        private var fallbackIndex = 0

        fun music(key: String, index: Int): SelectedMusic = SelectedMusic(
            logicalKey = key, logicalIndex = index, file = File("fake-$key.mp3"),
            sha256 = "sha-$key", sourceStartSec = 0.0, credit = "Crédit",
            title = "Titre", artist = "Artiste", licence = "Pixabay Content License"
        )

        override fun ensureIndex(packagesById: Map<String, LoadedTemplatePackage>) {
            ensuredWith = packagesById.keys.toList()
        }

        override fun logicalSize(): Int = 30
        override fun logicalIndexOf(key: String): Int = key.removePrefix("pixabay:").toIntOrNull() ?: 0

        override fun selectNext(
            ledger: RotationLedger, groupe: String, departId: String,
            productionId: String, excludedKeys: Set<String>
        ): SelectedMusic? {
            if (selectQueue.isNotEmpty()) return selectQueue.removeAt(0)
            val idx = fallbackIndex++
            return music("pixabay:${idx + 1}", idx)
        }
    }

    fun coordinator(
        ledger: FakeLedger,
        catalogue: FakeCatalogue,
        mode: RotationCoordinator.Mode
    ): RotationCoordinator = RotationCoordinator(ledger, catalogue, mode)

    /** Chargeur fictif adossé aux packages génériques du cycle. */
    class FixtureLoader(private val packages: Map<String, LoadedTemplatePackage>) :
        (String) -> LoadedTemplatePackage {
        override fun invoke(templateId: String): LoadedTemplatePackage {
            val canonical = if (BeautyTemplatePackageBinding.isBeautySession(templateId)) {
                BeautyTemplatePackageBinding.canonicalPackageId(templateId)
            } else templateId
            return packages[canonical] ?: throw IllegalArgumentException("Gabarit inconnu: $templateId")
        }
    }
}
