package com.vitrinevideo.engine.audio

import android.content.Context
import com.vitrinevideo.engine.interpreter.ApprovedTrack
import com.vitrinevideo.engine.security.InternalMusicLibrary
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/** Reference-only index of music already shipped in template ZIPs or sealed music vaults. */
class GlobalMusicCatalog private constructor(
    val catalogHash: String,
    val tracks: List<Track>
) {
    data class Version(
        val sourceTemplate: String,
        val sha256: String,
        val startSec: Double,
        val originalStartSec: Double,
        val durationSec: Double,
        val playableDurationSec: Double,
        val lufs: Double?,
        val truePeakDbtp: Double?,
        val targetLufs: Double?,
        val trackPeakLimitDbtp: Double?,
        val fadeInMs: Int,
        val fadeOutMs: Int,
        val source: JSONObject
    )
    data class Track(
        val number: Int,
        val stableId: String,
        val title: String,
        val artist: String,
        val credit: String,
        val license: String,
        val versions: List<Version>
    ) {
        val stableTrackId: String get() = stableId
        fun approvedTrack(relativePath: String, version: Version) = ApprovedTrack(
            number = number,
            title = title,
            artist = artist,
            licence = license,
            credit = credit,
            relativePath = relativePath,
            sha256 = version.sha256,
            preMeasuredLufs = version.lufs,
            preMeasuredTruePeakDbtp = version.truePeakDbtp,
            sourceStartSec = version.startSec,
            originalSourceStartSec = version.originalStartSec,
            targetLufs = version.targetLufs,
            truePeakLimitDbtp = version.trackPeakLimitDbtp,
            fadeInMs = version.fadeInMs,
            fadeOutMs = version.fadeOutMs,
            externalId = stableId
        )
    }

    companion object {
        /** Founder-locked global rotation cardinality; a partial catalogue must fail closed. */
        const val EXPECTED_TRACK_COUNT = 30
        const val EXPECTED_AUDIO_VERSION_COUNT = 31

        private fun openAsset(context: Context, assetPath: String, fallbackAssetRoot: File?): java.io.InputStream {
            try {
                return context.assets.open(assetPath)
            } catch (missing: IOException) {
                val relative = File(assetPath)
                require(!relative.isAbsolute && assetPath.split('/').none { it == ".." }) {
                    "Chemin de ressource musicale invalide"
                }
                val file = fallbackAssetRoot?.let { File(it, relative.path) }
                if (file?.isFile == true) return file.inputStream()
                throw missing
            }
        }

        fun findFallbackAssetRoot(startDir: File): File? {
            var current: File? = startDir
            repeat(8) {
                val candidate = current ?: return null
                if (File(candidate, "music/global-catalog.json").isFile) return candidate
                current = candidate.parentFile
            }
            return null
        }

        fun load(context: Context, fallbackAssetRoot: File? = null): GlobalMusicCatalog {
            val raw = openAsset(context, "music/global-catalog.json", fallbackAssetRoot).use { it.readBytes() }
            val root = JSONObject(raw.toString(Charsets.UTF_8))
            val rows = root.getJSONArray("tracks")
            val tracks = (0 until rows.length()).map { i ->
                val row = rows.getJSONObject(i)
                val versionsJson = row.getJSONArray("versions")
                val versions = (0 until versionsJson.length()).map { v ->
                    val item = versionsJson.getJSONObject(v)
                    Version(
                        sourceTemplate = item.getString("source_template"),
                        sha256 = item.getString("sha256").lowercase(),
                        startSec = item.optDouble("start_sec", 0.0),
                        originalStartSec = item.optDouble("original_start_sec", item.optDouble("start_sec", 0.0)),
                        durationSec = item.optDouble("duration_sec", 30.0),
                        playableDurationSec = item.optDouble("playable_duration_sec", item.optDouble("duration_sec", 30.0) - item.optDouble("start_sec", 0.0)),
                        lufs = item.optDouble("lufs").takeIf { !it.isNaN() },
                        truePeakDbtp = item.optDouble("true_peak_dbtp").takeIf { !it.isNaN() },
                        targetLufs = item.optDouble("target_lufs_i").takeIf { !it.isNaN() },
                        trackPeakLimitDbtp = item.optDouble("track_peak_limit_dbtp").takeIf { !it.isNaN() },
                        fadeInMs = item.optInt("fade_in_ms", 0),
                        fadeOutMs = item.optInt("fade_out_ms", 0),
                        source = item.getJSONObject("source")
                    )
                }
                require(versions.isNotEmpty()) { "Morceau sans version audio exploitable: ${row.optString("track_id")}" }
                require(row.optString("track_id").isNotBlank()) { "stableTrackId musical absent" }
                require(row.optString("stable_track_id", row.optString("track_id")) == row.optString("track_id")) {
                    "stableTrackId divergent du track_id pour ${row.optString("track_id")}"
                }
                require(row.optString("license").isNotBlank() &&
                    (row.optString("license").startsWith("http") || row.optString("license").contains("Pixabay", ignoreCase = true)) &&
                    row.optString("credit").isNotBlank()) {
                    "Licence ou attribution absente pour ${row.optString("track_id")}"
                }
                require(versions.all { version ->
                    version.sourceTemplate.isNotBlank() &&
                        version.source.getString("kind") in setOf("package_asset", "vault") &&
                        version.sha256.matches(Regex("[0-9a-f]{64}"))
                }) {
                    "Source musicale non intégrée ou SHA-256 invalide pour ${row.optString("track_id")}"
                }
                require(versions.map { it.sha256 }.distinct().size == versions.size) {
                    "Versions audio dupliquées pour le stableTrackId ${row.optString("track_id")}"
                }
                Track(row.getInt("rotation_number"), row.getString("track_id"), row.optString("title"),
                    row.optString("artist"), row.optString("credit"), row.optString("license"), versions)
            }
            val allVersionHashes = tracks.flatMap { it.versions }.map { it.sha256 }
            require(root.getInt("song_count") == EXPECTED_TRACK_COUNT &&
                root.getInt("song_count") == tracks.size &&
                tracks.map { it.stableId }.distinct().size == tracks.size &&
                tracks.map { it.number }.distinct().size == tracks.size &&
                tracks.map { it.number }.toSet() == (1..EXPECTED_TRACK_COUNT).toSet() &&
                allVersionHashes.distinct().size == allVersionHashes.size &&
                tracks.all { it.number > 0 }) {
                "Catalogue musical global incomplet, dupliqué, mal numéroté ou avec SHA de version dupliqué: attendu $EXPECTED_TRACK_COUNT chansons, reçu ${tracks.size}"
            }
            require(root.getInt("audio_version_count") == EXPECTED_AUDIO_VERSION_COUNT &&
                root.getInt("audio_version_count") == tracks.sumOf { it.versions.size }) {
                "Nombre de versions audio du catalogue incorrect: attendu $EXPECTED_AUDIO_VERSION_COUNT, reçu ${tracks.sumOf { it.versions.size }}"
            }
            require(tracks.all { song -> song.versions.all { it.durationSec.isFinite() && it.startSec.isFinite() && it.playableDurationSec.isFinite() && it.startSec >= 0.0 && it.playableDurationSec > 0.0 } }) {
                "Le catalogue contient une durée ou un point de lecture audio invalide"
            }
            val hash = MessageDigest.getInstance("SHA-256").digest(raw).joinToString("") { "%02x".format(it) }
            return GlobalMusicCatalog(hash, tracks.sortedBy { it.number })
        }
    }

    /** Materializes one existing source version. Version choice is deterministic for retries of the same job. */
    fun materialize(context: Context, track: Track, workDir: File, runId: String, requiredDurationSec: Double, fallbackAssetRoot: File? = null): Pair<ApprovedTrack, File> {
        val remainder = runId.hashCode() % track.versions.size
        val versionIndex = (remainder + track.versions.size) % track.versions.size
        return materialize(context, track, track.versions[versionIndex], workDir, requiredDurationSec, fallbackAssetRoot)
    }

    /**
     * Tries the deterministic primary version and then the catalog-ordered alternatives of the
     * same stableTrackId. This method verifies source materialization and SHA only. Render paths
     * that need Media3 audio must call [materializeAndDecodeWithAlternatives] so PCM failure also
     * advances to the next version of this same song.
     */
    fun materializeWithAlternatives(
        context: Context,
        track: Track,
        versions: List<Version>,
        workDir: File,
        requiredDurationSec: Double,
        fallbackAssetRoot: File? = null
    ): Triple<Version, ApprovedTrack, File> {
        require(versions.isNotEmpty()) { "Aucune version alternative pour ${track.stableId}" }
        var lastFailure: Throwable? = null
        for (version in versions.distinctBy { it.sha256 }.sortedBy { it.sha256 }) {
            try {
                val (approved, file) = materialize(
                    context = context,
                    track = track,
                    version = version,
                    workDir = File(workDir, version.sha256.take(12)),
                    requiredDurationSec = requiredDurationSec,
                    fallbackAssetRoot = fallbackAssetRoot
                )
                return Triple(version, approved, file)
            } catch (failure: Throwable) {
                lastFailure = failure
            }
        }
        throw IllegalStateException(
            "Aucune version intégrée de ${track.stableId} n'a passé l'intégrité SHA",
            lastFailure
        )
    }

    /**
     * Materializes, verifies, decodes and validates PCM in one alternative loop. Every candidate
     * gets an isolated source directory and PCM filename derived from its version SHA. A failed
     * source, SHA or decoder attempt is deleted before the next version is tried; no partial PCM
     * can reach Media3. The returned stable song identity remains [track.stableId].
     */
    fun materializeAndDecodeWithAlternatives(
        context: Context,
        track: Track,
        versions: List<Version>,
        workDir: File,
        pcmWorkDir: File,
        requiredDurationSec: Double,
        fallbackAssetRoot: File? = null,
        decode: (sourceFile: File, destPcmFile: File, version: Version) -> Unit
    ): MaterializedDecodedMusic {
        val sourceRoot = File(workDir, "versions")
        val pcmRoot = File(pcmWorkDir, "versions")
        sourceRoot.mkdirs()
        pcmRoot.mkdirs()
        val selection = MusicAlternativeSelector.select(track.stableId, versions) { version ->
            val attemptRoot = File(sourceRoot, version.sha256)
            val pcmFile = File(pcmRoot, "${version.sha256}.pcm")
            attemptRoot.deleteRecursively()
            pcmFile.delete()
            var sourceVerified = false
            var pcmDecoded = false
            try {
                val (approved, sourceFile) = materialize(
                    context = context,
                    track = track,
                    version = version,
                    workDir = attemptRoot,
                    requiredDurationSec = requiredDurationSec,
                    fallbackAssetRoot = fallbackAssetRoot
                )
                sourceVerified = true
                decode(sourceFile, pcmFile, version)
                require(pcmFile.isFile && pcmFile.length() > 0L) {
                    "Décodage PCM musical vide pour ${version.sha256}"
                }
                require(pcmFile.length() % (2L * 2L) == 0L) {
                    "Flux PCM stéréo 16 bits tronqué pour ${version.sha256}"
                }
                pcmDecoded = true
                MaterializedDecodedMusic(version, approved, sourceFile, pcmFile)
            } catch (failure: Throwable) {
                // A failed source or PCM is never retained as a future Media3 input.
                attemptRoot.deleteRecursively()
                pcmFile.delete()
                throw MusicAlternativeAttemptFailure(sourceVerified, pcmDecoded, failure)
            }
        }
        return selection.value.copy(attempts = selection.attempts)
    }

    /** Materializes the exact catalog version selected by MusicCatalogueRegistry. */
    fun materialize(
        context: Context,
        track: Track,
        version: Version,
        workDir: File,
        requiredDurationSec: Double,
        fallbackAssetRoot: File? = null
    ): Pair<ApprovedTrack, File> {
        require(track.versions.any { it.sha256.equals(version.sha256, ignoreCase = true) }) {
            "Version musicale absente du morceau ${track.stableId}"
        }
        require(requiredDurationSec.isFinite() && requiredDurationSec > 0.0 && version.playableDurationSec + 0.001 >= requiredDurationSec) {
            "Durée audio disponible insuffisante pour ${track.title}: ${version.playableDurationSec}s < ${requiredDurationSec}s"
        }
        val source = version.source
        val file = when (source.getString("kind")) {
            "package_asset" -> extractPackageEntry(context, source.getString("asset"), source.getString("member"), workDir, fallbackAssetRoot)
            "vault" -> decryptOneVault(context, source, workDir, fallbackAssetRoot)
            else -> throw IllegalArgumentException("Type de source musicale inconnu pour ${track.stableId}")
        }
        val actual = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
        require(actual.equals(version.sha256, ignoreCase = true)) {
            "La piste ${track.title} est illisible ou son empreinte a changé (attendu ${version.sha256}, reçu $actual)"
        }
        val approved = track.approvedTrack(file.absolutePath, version)
        return approved to file
    }

    private fun extractPackageEntry(context: Context, zipAsset: String, member: String, workDir: File, fallbackAssetRoot: File?): File {
        val out = File(workDir, "selected_music.mp3")
        out.parentFile?.mkdirs()
        openAsset(context, zipAsset, fallbackAssetRoot).use { raw ->
            ZipInputStream(raw).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.name == member && !entry.isDirectory) {
                        out.outputStream().use { output -> zip.copyTo(output, 32 * 1024) }
                        return out
                    }
                    zip.closeEntry()
                }
            }
        }
        throw IllegalStateException("Fichier musical introuvable dans le package: $zipAsset!/$member")
    }

    private fun decryptOneVault(context: Context, source: JSONObject, workDir: File, fallbackAssetRoot: File?): File {
        val templateId = source.getString("template_id")
        val version = source.getString("version")
        val number = source.getInt("number")
        val root = File(workDir, "selected_vault").apply { mkdirs() }
        val libraryAsset = source.getString("library_asset")
        val libraryDir = File(File(root, templateId), version).apply { mkdirs() }
        val libraryFile = File(libraryDir, "library.json")
        openAsset(context, libraryAsset, fallbackAssetRoot).use { input -> libraryFile.outputStream().use { input.copyTo(it) } }
        val libraryJson = JSONObject(libraryFile.readText())
        val tracks = libraryJson.getJSONArray("tracks")
        val row = (0 until tracks.length()).map { tracks.getJSONObject(it) }.first { it.getInt("numero") == number }
        val vaultName = row.getString("vault")
        require(!vaultName.contains("..") && !vaultName.startsWith("/")) { "Chemin coffre musical invalide" }
        openAsset(context, "music/$templateId/$version/$vaultName", fallbackAssetRoot).use { input ->
            File(libraryDir, vaultName).outputStream().use { input.copyTo(it) }
        }
        val manifest = InternalMusicLibrary.read(root, templateId, version)
            ?: throw IllegalStateException("Manifeste musical absent: $templateId/$version")
        val resourcesRoot = File(workDir, "selected_vault_plain")
        InternalMusicLibrary.materialize(manifest, root, resourcesRoot, selectedNumbers = setOf(number))
        val entry = manifest.entries.first { it.number == number }
        return File(resourcesRoot, entry.resourceRelativePath)
    }
}
