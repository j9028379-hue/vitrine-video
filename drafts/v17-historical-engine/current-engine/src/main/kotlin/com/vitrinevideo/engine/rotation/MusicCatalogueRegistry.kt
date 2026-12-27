package com.vitrinevideo.engine.rotation

import com.vitrinevideo.engine.audio.GlobalMusicCatalog
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import com.vitrinevideo.engine.pkg.LoadedTemplatePackage
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/** One exact global-catalog version selected by the founder-approved universal pool. */
data class MusicTrackSelection(
    /** One stable song identity; audio versions are alternatives below, never extra slots. */
    val musicTrackId: String,
    val catalogueNumber: Int,
    val title: String,
    val credit: String,
    val licenceId: String,
    val assetSha256: String,
    val sourceTemplateId: String,
    val track: GlobalMusicCatalog.Track,
    /** Deterministically selected approved version for this stable song identity. */
    val version: GlobalMusicCatalog.Version,
    val approvedTrackNumber: Int,
    /** Every approved, playable version retained as an alternative of the same song. */
    val eligibleVersions: List<GlobalMusicCatalog.Version>,
    /** State-store key is stableTrackId, not stableTrackId:versionSha256. */
    val key: String
) {
    val stableTrackId: String get() = musicTrackId
}

data class MusicEligibilityReport(
    val targetTemplateId: String,
    val catalogueVersion: String,
    val eligible: List<MusicTrackSelection>,
    val excludedReasons: Map<String, String>,
    val eligibleStableTrackIds: Set<String> = eligible.map { it.stableTrackId }.toSet(),
    val eligibleVersionCount: Int = eligible.sumOf { it.eligibleVersions.size },
    val expectedSongCount: Int = GlobalMusicCatalog.EXPECTED_TRACK_COUNT,
    val expectedVersionCount: Int = GlobalMusicCatalog.EXPECTED_AUDIO_VERSION_COUNT
) {
    val isComplete: Boolean
        get() = eligible.size == expectedSongCount &&
            eligibleStableTrackIds.size == expectedSongCount &&
            eligibleVersionCount == expectedVersionCount

    fun toJson(): JSONObject = JSONObject().apply {
        put("targetTemplateId", targetTemplateId)
        put("catalogueVersion", catalogueVersion)
        put("expectedSongCount", expectedSongCount)
        put("expectedVersionCount", expectedVersionCount)
        put("eligibleSongCount", eligible.size)
        put("eligibleVersionCount", eligibleVersionCount)
        put("complete", isComplete)
        put("eligibleStableTrackIds", JSONArray(eligibleStableTrackIds.sorted()))
        put("excludedReasons", JSONObject(excludedReasons))
    }
}

class MusicPoolBlockedException(val report: MusicEligibilityReport) : IllegalStateException(
    "MUSIC_ROTATION_POOL_BLOCKED: ${report.targetTemplateId} possède ${report.eligible.size}/${report.expectedSongCount} chansons et ${report.eligibleVersionCount}/${report.expectedVersionCount} versions globales éligibles"
) {
    val code: String = "MUSIC_ROTATION_POOL_BLOCKED"
}

/**
 * Builds the same founder-approved global pool for every target. Package-local four-track
 * profiles remain useful for their package's native audio defaults, but they are not allowed to
 * shrink the universal rotation pool: every declared global source is materialized and checked
 * by GlobalMusicCatalog before the Media3 decode stage.
 */
class MusicCatalogueRegistry(
    private val globalCatalog: GlobalMusicCatalog,
    val catalogueVersion: String = "global-${globalCatalog.catalogHash.take(20)}"
) {
    init {
        require(globalCatalog.tracks.size == GlobalMusicCatalog.EXPECTED_TRACK_COUNT) {
            "Le catalogue global doit contenir exactement ${GlobalMusicCatalog.EXPECTED_TRACK_COUNT} chansons"
        }
        require(globalCatalog.tracks.sumOf { it.versions.size } == GlobalMusicCatalog.EXPECTED_AUDIO_VERSION_COUNT) {
            "Le catalogue global doit contenir exactement ${GlobalMusicCatalog.EXPECTED_AUDIO_VERSION_COUNT} versions audio"
        }
    }

    fun eligiblePool(
        targetTemplateId: String,
        targetPackage: LoadedTemplatePackage,
        requiredDurationSec: Double
    ): MusicEligibilityReport = eligiblePool(
        targetTemplateId = targetTemplateId,
        sourcePackageTemplateId = targetPackage.templateId,
        profile = targetPackage.audioProfile,
        requiredDurationSec = requiredDurationSec
    )

    /**
     * `profile` is retained in the overload for callers that already have a parsed package,
     * but it is intentionally not an intersection filter. The approved global catalogue is the
     * policy boundary; package-local four-track declarations cannot make the other licensed,
     * integrated songs disappear from a target's pool.
     */
    fun eligiblePool(
        targetTemplateId: String,
        sourcePackageTemplateId: String,
        profile: AudioProfileSpec?,
        requiredDurationSec: Double
    ): MusicEligibilityReport {
        require(requiredDurationSec.isFinite() && requiredDurationSec > 0.0) {
            "Durée vidéo requise invalide pour le pool musical: $requiredDurationSec"
        }
        val excluded = linkedMapOf<String, String>()
        val candidates = mutableListOf<MusicTrackSelection>()
        for (track in globalCatalog.tracks.sortedBy { it.number }) {
            if (track.license.isBlank() ||
                (!track.license.startsWith("http") && !track.license.contains("Pixabay", ignoreCase = true))) {
                excluded[track.stableId] = "licence globale absente ou non exploitable"
                continue
            }
            if (track.credit.isBlank()) {
                excluded[track.stableId] = "crédit/attribution global absent"
                continue
            }
            val declaredVersions = track.versions
                .filter { version ->
                    version.sha256.matches(Regex("[0-9a-f]{64}")) &&
                        version.sourceTemplate.isNotBlank() &&
                        version.source.getString("kind") in setOf("package_asset", "vault") &&
                        version.playableDurationSec + 0.001 >= requiredDurationSec
                }
                .sortedBy { it.sha256 }
            if (declaredVersions.isEmpty()) {
                excluded[track.stableId] = "aucune version globale déclarée, jouable et assez longue"
                continue
            }
            // One rotation row per stableTrackId. The selected version is deterministic; all
            // other eligible hashes remain alternatives for the same song and are tried by the
            // materializer if the primary source fails integrity or decode.
            val selected = declaredVersions.first()
            candidates += MusicTrackSelection(
                musicTrackId = track.stableId,
                catalogueNumber = track.number,
                title = track.title,
                credit = track.credit,
                licenceId = track.license,
                assetSha256 = selected.sha256,
                sourceTemplateId = selected.sourceTemplate,
                track = track,
                version = selected,
                approvedTrackNumber = track.number,
                eligibleVersions = declaredVersions,
                key = track.stableId
            )
        }
        val stableIds = candidates.map { it.stableTrackId }
        require(stableIds.size == stableIds.distinct().size) {
            "Le pool musical contient plusieurs slots pour le même stableTrackId"
        }
        val ordered = candidates.sortedWith(compareBy<MusicTrackSelection> { it.catalogueNumber }.thenBy { it.stableTrackId })
        if (ordered.isEmpty() && excluded.isEmpty()) {
            excluded["global_catalogue"] = "catalogue global vide après contrôles d'intégrité déclaratifs"
        }
        val report = MusicEligibilityReport(targetTemplateId, catalogueVersion, ordered, excluded)
        if (!report.isComplete) {
            throw MusicPoolBlockedException(report)
        }
        return report
    }

    fun fingerprint(pool: List<MusicTrackSelection>): String = sha256(
        pool.sortedBy { it.catalogueNumber }.joinToString("\u001f") {
            "${it.stableTrackId}|${it.licenceId}|" +
                it.eligibleVersions.map { version ->
                    "${version.sha256}:${version.sourceTemplate}:${version.playableDurationSec}"
                }.sorted().joinToString(",")
        }.toByteArray()
    )

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
