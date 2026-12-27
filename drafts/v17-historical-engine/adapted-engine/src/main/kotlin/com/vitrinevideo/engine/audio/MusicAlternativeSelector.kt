package com.vitrinevideo.engine.audio

/** One attempted version in the same stable-song slot. */
data class MusicAlternativeAttempt(
    val versionSha256: String,
    val materializedAndShaVerified: Boolean,
    val pcmDecoded: Boolean,
    val failure: String? = null
)

/** Materialized source + verified PCM selected for one stableTrackId. */
data class MaterializedDecodedMusic(
    val version: GlobalMusicCatalog.Version,
    val approvedTrack: com.vitrinevideo.engine.interpreter.ApprovedTrack,
    val sourceFile: java.io.File,
    val pcmFile: java.io.File,
    val attempts: List<MusicAlternativeAttempt> = emptyList()
)

/** Successful result of the same stableTrackId alternative loop. */
data class MusicAlternativeSelection<T>(
    val version: GlobalMusicCatalog.Version,
    val value: T,
    val attempts: List<MusicAlternativeAttempt>
)

/**
 * Raised only after every version of one stableTrackId has failed. The caller must release the
 * pending rotation reservation; this exception never represents a new music slot.
 */
class MusicAlternativeExhaustedException(
    val stableTrackId: String,
    val attempts: List<MusicAlternativeAttempt>,
    cause: Throwable? = null
) : IllegalStateException(
    "Aucune version PCM exploitable pour $stableTrackId après ${attempts.size} tentative(s): " +
        attempts.joinToString("; ") { attempt ->
            "${attempt.versionSha256}=" + (attempt.failure ?: "PASS")
        },
    cause
)

/** Internal failure envelope used to preserve materialization/PCM stage evidence. */
internal class MusicAlternativeAttemptFailure(
    val materializedAndShaVerified: Boolean,
    val pcmDecoded: Boolean,
    cause: Throwable
) : IllegalStateException(cause.message ?: cause.javaClass.simpleName, cause)

/**
 * Deterministic, testable selector for alternatives of one stableTrackId. A successful callback
 * is the only path that returns a value; failed callbacks are recorded and the next version is
 * attempted. The caller owns per-version cleanup inside its callback.
 */
internal object MusicAlternativeSelector {
    fun <T> select(
        stableTrackId: String,
        versions: List<GlobalMusicCatalog.Version>,
        attempt: (GlobalMusicCatalog.Version) -> T
    ): MusicAlternativeSelection<T> {
        require(stableTrackId.isNotBlank()) { "stableTrackId musical absent" }
        require(versions.isNotEmpty()) { "Aucune version alternative pour $stableTrackId" }
        val attempts = mutableListOf<MusicAlternativeAttempt>()
        var lastFailure: Throwable? = null
        for (version in versions.distinctBy { it.sha256 }.sortedBy { it.sha256 }) {
            try {
                val value = attempt(version)
                attempts += MusicAlternativeAttempt(
                    versionSha256 = version.sha256,
                    materializedAndShaVerified = true,
                    pcmDecoded = true
                )
                return MusicAlternativeSelection(version, value, attempts.toList())
            } catch (failure: MusicAlternativeAttemptFailure) {
                lastFailure = failure.cause ?: failure
                attempts += MusicAlternativeAttempt(
                    versionSha256 = version.sha256,
                    materializedAndShaVerified = failure.materializedAndShaVerified,
                    pcmDecoded = failure.pcmDecoded,
                    failure = failure.cause?.message ?: failure.message
                )
            } catch (failure: Throwable) {
                lastFailure = failure
                attempts += MusicAlternativeAttempt(
                    versionSha256 = version.sha256,
                    materializedAndShaVerified = false,
                    pcmDecoded = false,
                    failure = failure.message ?: failure.javaClass.simpleName
                )
            }
        }
        throw MusicAlternativeExhaustedException(stableTrackId, attempts.toList(), lastFailure)
    }
}
