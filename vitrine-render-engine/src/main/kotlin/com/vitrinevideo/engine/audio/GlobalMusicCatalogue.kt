package com.vitrinevideo.engine.audio

import android.content.Context
import com.vitrinevideo.engine.interpreter.ApprovedTrack
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import com.vitrinevideo.engine.security.InternalMusicLibrary
import com.vitrinevideo.engine.timeline.PreFlightValidator
import org.json.JSONObject
import java.io.File

/** Résultat d'une sonde de santé sur une variante physique. */
sealed interface ProbeOutcome {
    data class Ok(val file: File) : ProbeOutcome

    /** @param deterministic vrai pour un défaut matériel du fichier (quarantaine persistante). */
    data class Fail(val etape: String, val code: String, val deterministic: Boolean) : ProbeOutcome
}

/** Sonde de santé injectable (réelle sur appareil, simulée en tests JVM). */
fun interface VariantProbe {
    fun probe(variant: PhysicalVariant): ProbeOutcome
}

/** Une incarnation physique d'une source musicale logique (fichier jouable distinct). */
data class PhysicalVariant(
    val logicalKey: String,
    val templateId: String,
    val numero: Int,
    val file: File,
    val sha256: String,
    val sourceStartSec: Double,
    val title: String,
    val artist: String,
    val credit: String,
    val licence: String
)

/** Entrée logique du cycle musical global (une source, une ou plusieurs variantes). */
data class LogicalEntry(val key: String, val variants: List<PhysicalVariant>)

/** Musique retenue et verrouillée pour une production. */
data class SelectedMusic(
    val logicalKey: String,
    val logicalIndex: Int,
    val file: File,
    val sha256: String,
    val sourceStartSec: Double,
    val credit: String?,
    val title: String,
    val artist: String,
    val licence: String
)

interface MusicCatalogue {
    fun ensureIndex(packagesById: Map<String, LoadedTemplatePackage>)
    fun logicalSize(): Int
    fun logicalIndexOf(key: String): Int
    fun selectNext(
        ledger: RotationLedger,
        groupe: String,
        departId: String,
        productionId: String,
        excludedKeys: Set<String>
    ): SelectedMusic?
}

/**
 * Sonde réelle : présence, matérialisation du coffre à la demande, SHA-256,
 * puis décodage borné (2 s) par le même [PcmTrackDecoder] que le moteur.
 * Aucun réseau, aucune déchiffrement global au démarrage.
 */
class RealVariantProbe(
    private val libraryRoot: File,
    private val cacheDir: File,
    private val vaultVersions: Map<String, String>
) : VariantProbe {

    override fun probe(variant: PhysicalVariant): ProbeOutcome {
        var file = variant.file
        if (!file.isFile) {
            val materialized = materializeVaultCopy(variant)
            when (materialized) {
                is ProbeOutcome.Ok -> file = materialized.file
                is ProbeOutcome.Fail -> if (materializedOnVault(variant)) return materialized
            }
            if (!file.isFile) return ProbeOutcome.Fail("ACCES", "FILE_MISSING", deterministic = true)
        }
        if (variant.sha256.isNotBlank()) {
            val actual = runCatching { PreFlightValidator.sha256File(file) }.getOrNull()
                ?: return ProbeOutcome.Fail("ACCES", "SHA_UNREADABLE", deterministic = true)
            if (!actual.equals(variant.sha256, ignoreCase = true)) {
                return ProbeOutcome.Fail("SHA256", "SHA_MISMATCH", deterministic = true)
            }
        }
        val probePcm = File(cacheDir, "probe_${variant.templateId}_${variant.numero}.pcm")
        return try {
            probePcm.parentFile?.mkdirs()
            PcmTrackDecoder.decodeTo48kStereoPcm(
                sourceFile = file,
                destPcmFile = probePcm,
                sourceStartSec = variant.sourceStartSec,
                targetSampleRate = 48_000,
                targetChannels = 2,
                maxDurationSec = 2.0
            )
            val ok = probePcm.isFile && probePcm.length() > 0L
            probePcm.delete()
            if (ok) ProbeOutcome.Ok(file) else ProbeOutcome.Fail("DECODAGE", "EMPTY_PCM", deterministic = true)
        } catch (t: Throwable) {
            probePcm.delete()
            ProbeOutcome.Fail("DECODAGE", t.javaClass.simpleName ?: "DECODE_FAILED", deterministic = true)
        }
    }

    private fun materializedOnVault(variant: PhysicalVariant): Boolean =
        vaultVersions[variant.templateId] != null

    private fun materializeVaultCopy(variant: PhysicalVariant): ProbeOutcome {
        val version = vaultVersions[variant.templateId]
            ?: return ProbeOutcome.Fail("ACCES", "FILE_MISSING", deterministic = true)
        val manifest = runCatching {
            InternalMusicLibrary.read(libraryRoot, variant.templateId, version)
        }.getOrNull() ?: return ProbeOutcome.Fail("ACCES", "VAULT_MANIFEST_MISSING", deterministic = true)
        val targetRoot = File(File(cacheDir, "vault"), "${variant.templateId}/$version")
        val resources = runCatching {
            InternalMusicLibrary.materialize(manifest, libraryRoot, targetRoot)
        }.getOrNull() ?: return ProbeOutcome.Fail("DECHIFFREMENT", "VAULT_MATERIALIZE_FAILED", deterministic = true)
        val declared = resources[variant.numero]
            ?: return ProbeOutcome.Fail("ACCES", "VAULT_ENTRY_MISSING", deterministic = true)
        val f = File(targetRoot, declared.relativePath)
        return if (f.isFile) ProbeOutcome.Ok(f)
        else ProbeOutcome.Fail("ACCES", "VAULT_TARGET_MISSING", deterministic = true)
    }
}

/**
 * Catalogue musical global : 30 sources logiques construites depuis les
 * 31 fichiers jouables des huit packages actifs (la source Afrofire —
 * Pixabay 300338 — existe en deux extraits physiques : une seule entrée
 * logique, deux variantes). Ordre stable et déterministe : ordre du cycle
 * des packages, puis numéro de piste. Aucun tirage aléatoire.
 */
class GlobalMusicCatalogue(
    private val context: Context?,
    private val musicLibraryRoot: File,
    cacheDir: File,
    probe: VariantProbe? = null
) : MusicCatalogue {

    companion object {
        val CYCLE_ORDER: List<String> = listOf(
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
        )

        /** Bibliothèques coffre actives (BEAUTE-T1 historique exclu du pool actif). */
        val VAULT_VERSIONS: Map<String, String> = mapOf(
            "COMMERCE-T2" to "1.0.0",
            "RESTAURATION-T1" to "1.0.0",
            "RESTAURATION-T2" to "1.0.0",
            "RESTAURATION-T3" to "1.0.0",
            "RESTAURATION-T5" to "1.0.0"
        )

        /**
         * Clé logique d'une piste coffre : identifiant Pixabay explicite, ou
         * suffixe numérique d'un `candidate_id` (`t5_music_300338` → Pixabay
         * 300338, ce qui fusionne les deux extraits Afrofire), sinon identité
         * propre au package. Déterministe, jamais devinée au-delà de ces règles.
         */
        fun vaultLogicalKey(
            templateId: String,
            pixabayId: String?,
            candidateId: String?,
            sourceSha256: String?,
            fallbackSha256: String
        ): String {
            if (!pixabayId.isNullOrBlank()) return "pixabay:$pixabayId"
            if (!candidateId.isNullOrBlank()) {
                val match = Regex("""_(\d{5,6})$""").find(candidateId.trim())
                if (match != null) return "pixabay:${match.groupValues[1]}"
                return "cand:$templateId:$candidateId"
            }
            if (!sourceSha256.isNullOrBlank()) return "srcsha:$sourceSha256"
            return "sha:$fallbackSha256"
        }
    }

    private val probe: VariantProbe = probe ?: RealVariantProbe(musicLibraryRoot, cacheDir, VAULT_VERSIONS)
    private val lock = Any()
    private var entries: List<LogicalEntry> = emptyList()
    @Volatile private var indexBuilt = false
    @Volatile private var quarantineRefreshed = false

    override fun ensureIndex(packagesById: Map<String, LoadedTemplatePackage>) {
        synchronized(lock) {
            if (indexBuilt) return
            val byKey = linkedMapOf<String, MutableList<PhysicalVariant>>()
            for (templateId in CYCLE_ORDER) {
                val pkg = packagesById[templateId] ?: continue
                val profile = pkg.audioProfile ?: continue
                val vaultRaw = vaultRawTracks(templateId)
                for (track in profile.tracks.sortedBy { it.number }) {
                    val key = logicalKeyFor(templateId, track, vaultRaw)
                    val variant = PhysicalVariant(
                        logicalKey = key,
                        templateId = templateId,
                        numero = track.number,
                        file = File(pkg.packageDir, track.relativePath),
                        sha256 = track.sha256,
                        sourceStartSec = track.sourceStartSec,
                        title = track.title,
                        artist = track.artist,
                        credit = track.credit,
                        licence = track.licence
                    )
                    byKey.getOrPut(key) { mutableListOf() } += variant
                }
            }
            entries = byKey.map { (key, variants) ->
                LogicalEntry(
                    key = key,
                    // Variantes préférées : la plus complète d'abord (taille), puis SHA (déterminisme).
                    variants = variants.sortedWith(
                        compareByDescending<PhysicalVariant> { runCatching { it.file.length() }.getOrDefault(0L) }
                            .thenBy { it.sha256 }
                    )
                )
            }
            indexBuilt = true
        }
    }

    private data class VaultRaw(val pixabayId: String?, val candidateId: String?, val sourceSha256: String?)

    private fun vaultRawTracks(templateId: String): Map<Int, VaultRaw> {
        val version = VAULT_VERSIONS[templateId] ?: return emptyMap()
        val text = runCatching {
            val f = File(musicLibraryRoot, "$templateId/$version/library.json")
            if (f.isFile) f.readText()
            else context?.assets?.open("music/$templateId/$version/library.json")?.use { it.readBytes().toString(Charsets.UTF_8) }
        }.getOrNull() ?: return emptyMap()
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return emptyMap()
        val arr = root.optJSONArray("tracks") ?: return emptyMap()
        val out = mutableMapOf<Int, VaultRaw>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val numero = o.optInt("numero", -1)
            if (numero < 0) continue
            out[numero] = VaultRaw(
                pixabayId = o.optString("pixabay_id", "").takeIf { it.isNotBlank() },
                candidateId = o.optString("candidate_id", "").takeIf { it.isNotBlank() },
                sourceSha256 = o.optString("source_sha256", "").takeIf { it.isNotBlank() }
            )
        }
        return out
    }

    private fun logicalKeyFor(
        templateId: String,
        track: ApprovedTrack,
        vaultRaw: Map<Int, VaultRaw>
    ): String {
        val raw = vaultRaw[track.number]
        if (raw != null) {
            return vaultLogicalKey(templateId, raw.pixabayId, raw.candidateId, raw.sourceSha256, track.sha256)
        }
        if (track.externalId.isNotBlank()) return "ext:${track.externalId}"
        return "pkg:$templateId#${track.number}"
    }

    override fun logicalSize(): Int = entries.size

    override fun logicalIndexOf(key: String): Int = entries.indexOfFirst { it.key == key }

    /**
     * Sélection bornée : part du successeur strict de la dernière musique
     * LIVRÉE (les échecs ne déplacent pas ce curseur), essaie chaque entrée
     * au plus une fois, journalise chaque échec, met en quarantaine les
     * défauts déterministes après échec de toutes les variantes physiques.
     * @return la piste verrouillée, ou null si le catalogue est épuisé.
     */
    @Synchronized
    override fun selectNext(
        ledger: RotationLedger,
        groupe: String,
        departId: String,
        productionId: String,
        excludedKeys: Set<String>
    ): SelectedMusic? {
        check(entries.isNotEmpty()) { "Catalogue musical global non construit" }
        refreshQuarantineOnce(ledger)
        val quarantined = ledger.quarantinedKeys()
        val lastDeliveredKey = ledger.lastValidatedMusicKey(groupe, departId)
        val startIndex = if (lastDeliveredKey == null) 0 else {
            val idx = logicalIndexOf(lastDeliveredKey)
            if (idx < 0) 0 else (idx + 1) % entries.size
        }
        val tried = mutableSetOf<String>()
        for (offset in entries.indices) {
            val entry = entries[(startIndex + offset) % entries.size]
            if (entry.key in excludedKeys || entry.key in quarantined || entry.key in tried) continue
            tried += entry.key
            var firstFailure: ProbeOutcome.Fail? = null
            var allDeterministic = true
            for (variant in entry.variants) {
                when (val outcome = probe.probe(variant)) {
                    is ProbeOutcome.Ok -> {
                        val sha = variant.sha256.ifBlank {
                            runCatching { PreFlightValidator.sha256File(outcome.file) }.getOrDefault("")
                        }
                        return SelectedMusic(
                            logicalKey = entry.key,
                            logicalIndex = logicalIndexOf(entry.key),
                            file = outcome.file,
                            sha256 = sha,
                            sourceStartSec = variant.sourceStartSec,
                            credit = variant.credit.takeIf { it.isNotBlank() },
                            title = variant.title,
                            artist = variant.artist,
                            licence = variant.licence
                        )
                    }
                    is ProbeOutcome.Fail -> {
                        ledger.logTentative(productionId, entry.key, outcome.etape, "ECHEC", outcome.code)
                        if (firstFailure == null) firstFailure = outcome
                        if (!outcome.deterministic) allDeterministic = false
                    }
                }
            }
            val failure = firstFailure
            if (failure != null && allDeterministic) {
                ledger.quarantine(entry.key, failure.code, failure.etape)
            }
        }
        return null
    }

    /** Sonde de santé bornée des pistes en quarantaine, une fois par processus. */
    private fun refreshQuarantineOnce(ledger: RotationLedger) {
        if (quarantineRefreshed) return
        quarantineRefreshed = true
        val now = System.currentTimeMillis()
        for (key in ledger.quarantinedKeys()) {
            val entry = entries.firstOrNull { it.key == key } ?: continue
            val healthy = entry.variants.any { probe.probe(it) is ProbeOutcome.Ok }
            if (healthy) ledger.rehabilitate(key, now) else ledger.touchQuarantineVerification(key, now)
        }
    }
}
