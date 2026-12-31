package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.ProductionRow
import com.vitrinevideo.engine.audio.ProductionStateMachine
import com.vitrinevideo.engine.audio.RotationLedger
import com.vitrinevideo.engine.form.TemplateFormQuestion
import com.vitrinevideo.engine.form.TemplateFormSpec
import com.vitrinevideo.engine.interpreter.ApprovedTrack
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.pkg.TemplateCatalogueEntry
import com.vitrinevideo.engine.pkg.TemplatePackageManifest
import java.io.File

/** Fabrique minimale de packages/plans pour les tests JVM de rotation (aucun Android requis). */
object RotationEngineTestFixtures {

    fun track(number: Int, relativePath: String, sha256: String = "", externalId: String = ""): ApprovedTrack =
        ApprovedTrack(
            number = number,
            title = "Titre $number",
            artist = "Artiste",
            licence = "Pixabay Content License",
            credit = "Crédit $number",
            relativePath = relativePath,
            sha256 = sha256,
            externalId = externalId
        )

    fun pkg(
        dir: File,
        templateId: String,
        version: String = "1.0.0",
        tracks: List<ApprovedTrack> = emptyList()
    ): LoadedTemplatePackage {
        val plan = RenderPlan(
            templateId = templateId,
            version = version,
            fps = 30,
            width = 720,
            height = 1280,
            totalFrames = 900,
            scenes = listOf(
                SceneSpec(
                    "S1", 0, 180,
                    shots = listOf(CutSegmentSpec("sh1", "S1", 0, 180, 0, 180))
                )
            ),
            transitions = emptyList(),
            textOverlay = null,
            colorMode = "source_native",
            audioProfileId = "profil-$templateId",
            requiredCapabilities = emptySet(),
            unknownCapabilities = emptyList()
        )
        val profile = AudioProfileSpec(
            id = "profil-$templateId",
            version = version,
            status = "validé",
            rotationMode = "cycle",
            approvedNumbers = tracks.map { it.number },
            voiceApproved = true,
            mixApproved = true,
            tracks = tracks,
            mix = AudioMixConfig("profil-$templateId", includeCaptureVoice = true)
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
            audioProfile = profile,
            formSpec = TemplateFormSpec(
                "T",
                listOf(TemplateFormQuestion("nom", "Nom", "", true, "texte"))
            ),
            captureGuides = emptyList(),
            jobSchemaConstraints = null,
            templateSchemaJson = null,
            approvalSummary = null
        )
    }

    fun writeVaultLibrary(root: File, templateId: String, version: String, tracksJson: String) {
        val dir = File(root, "$templateId/$version").apply { mkdirs() }
        File(dir, "library.json").writeText("""{"template_id":"$templateId","version":"$version","tracks":[$tracksJson]}""")
    }

    fun musicFile(dir: File, relativePath: String, bytes: ByteArray): File {
        val f = File(dir, relativePath)
        f.parentFile?.mkdirs()
        f.writeBytes(bytes)
        return f
    }

    /**
     * Registre mémoire fidèle au contrat [RotationLedger] (machine d'états
     * réelle partagée). L'atomicité SQL réelle est couverte par le test
     * instrumenté [RotationAtomicityTest].
     */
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
        var validatedMusicKey: String? = null
        var livraisons = 0

        override fun createProduction(row: ProductionRow) {
            productions[row.productionId] = row
        }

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
            validatedMusicKey?.let { return it }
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
            validatedMusicKey = row.musiqueKey.takeIf { it.isNotBlank() }
            return true
        }

        override fun logTentative(productionId: String, pisteKey: String, etape: String, resultat: String, code: String) {
            tentatives += Tentative(productionId, pisteKey, etape, resultat, code)
        }

        override fun failedMusicKeys(productionId: String): Set<String> =
            tentatives.filter { it.productionId == productionId && it.resultat == "ECHEC" }.map { it.pisteKey }.toSet()

        override fun quarantinedKeys(): Set<String> = quarantine.keys.toSet()

        override fun quarantine(pisteKey: String, raison: String, etape: String) {
            quarantine[pisteKey] = "$etape:$raison"
        }

        override fun rehabilitate(pisteKey: String, horodatage: Long) {
            quarantine.remove(pisteKey)
        }

        override fun touchQuarantineVerification(pisteKey: String, horodatage: Long) = Unit
    }
}
