package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.RotationPersistence
import com.vitrinevideo.engine.audio.TrackRotationCoordinator
import com.vitrinevideo.engine.interpreter.ApprovedTrack
import com.vitrinevideo.engine.interpreter.AudioMixConfig
import com.vitrinevideo.engine.interpreter.AudioProfileSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Isolated policy tests: synthetic profiles only; no shipped template packages are loaded. */
class RotationPolicyEngineTest {
    @get:Rule val tmp = TemporaryFolder()

    private class MemoryStore : RotationPersistence {
        val history = mutableMapOf<String, MutableList<Int>>()
        val jobs = mutableMapOf<Pair<String, String>, Int>()

        override fun findTrackForJob(profileId: String, runId: String): Int? = jobs[profileId to runId]
        override fun getLastTrack(profileId: String): Int? = history[profileId]?.lastOrNull()
        override fun getHistory(profileId: String): List<Int> = history[profileId].orEmpty().toList()
        override fun recordSuccess(profileId: String, runId: String, trackNumber: Int) {
            jobs[profileId to runId] = trackNumber
            history.getOrPut(profileId) { mutableListOf() }.add(trackNumber)
        }
    }

    @Test
    fun balancedChoiceCanCommitWithoutBeingRejectedAsStrictSuccessor() {
        val store = MemoryStore().apply { history["synthetic-balanced"] = mutableListOf(2, 2, 1) }
        val coordinator = TrackRotationCoordinator(store, materializeTracks())
        val profile = profile("synthetic-balanced", "balanced least-used, avoid last", listOf(1, 2, 3, 4))

        val (selected, _) = coordinator.selectTrackForRender(profile, "balanced-job")
        // With this synthetic history, balanced policy can choose only 3 or 4;
        // strict cycling would demand 2. Both least-used choices are valid.
        assertTrue(selected.number == 3 || selected.number == 4)
        coordinator.commitAfterVerifiedRender(
            profile.id, "balanced-job", selected.number, profile.approvedNumbers, profile.rotationMode
        )

        assertEquals(selected.number, store.jobs[profile.id to "balanced-job"])
        assertEquals(selected.number, coordinator.selectTrackForRender(profile, "balanced-job").first.number)
        assertEquals(4, store.history.getValue(profile.id).size)
    }

    @Test
    fun strictProfileStillRequiresExactSuccessorAndFailureConsumesNothing() {
        val store = MemoryStore().apply { history["synthetic-strict"] = mutableListOf(1) }
        val coordinator = TrackRotationCoordinator(store, materializeTracks())
        val profile = profile("synthetic-strict", "strict 1-2-3-4 cycle", listOf(1, 2, 3, 4))
        val (selected, _) = coordinator.selectTrackForRender(profile, "strict-job")

        assertEquals(2, selected.number)
        val failure = runCatching {
            coordinator.commitAfterVerifiedRender(profile.id, "failed-job", 3, profile.approvedNumbers, profile.rotationMode)
        }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
        assertEquals(listOf(1), store.history.getValue(profile.id))
        coordinator.commitAfterVerifiedRender(profile.id, "strict-job", selected.number, profile.approvedNumbers, profile.rotationMode)
        assertEquals(listOf(1, 2), store.history.getValue(profile.id))
    }

    private fun materializeTracks(): File = tmp.newFolder("synthetic-music").apply {
        (1..4).forEach { number -> File(this, "$number.m4a").writeBytes(byteArrayOf(number.toByte(), 1, 2, 3)) }
    }

    private fun profile(id: String, mode: String, numbers: List<Int>) = AudioProfileSpec(
        id = id,
        version = "1",
        status = "test",
        rotationMode = mode,
        approvedNumbers = numbers,
        voiceApproved = true,
        mixApproved = true,
        tracks = numbers.map { number ->
            ApprovedTrack(
                number = number,
                title = "synthetic-$number",
                artist = "test",
                licence = "test",
                credit = "synthetic",
                relativePath = "$number.m4a",
                sha256 = ""
            )
        },
        mix = AudioMixConfig(profileId = id, includeCaptureVoice = true)
    )
}
