package com.vitrinevideo.app

import com.vitrinevideo.app.flow.AppExecutionMode
import com.vitrinevideo.app.flow.CaptureProgressionStateMachine
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Non-regression coverage for the read-only authority accessors consumed by the
 * Sandbox v17 adapter (getValidatedSceneVideoId / hasPendingScene /
 * getReviewableSceneVideoId). These back the native half of the camera.open
 * host request; breaking them silently disables scene validation again.
 */
class CaptureVideoIdAccessorsTest {

    private fun take(index: Int, sha: String) = CapturedSceneTake(
        sceneIndex = index,
        sceneId = "S${index + 1}",
        filePath = "/tmp/capture-accessors-${index + 1}.mp4",
        durationUs = 1_000_000L,
        width = 720,
        height = 1280,
        rotation = 0,
        audioPresent = true,
        sha256 = sha,
        source = CaptureSource.TECHNICAL_FIXTURE,
        validatedByMerchant = false,
        recordedAtEpochMs = index.toLong()
    )

    @Test
    fun accessorsReportNothingBeforeAnyRecording() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        for (index in 0..3) {
            assertFalse(progression.hasPendingScene(index))
            assertNull(progression.getValidatedSceneVideoId(index))
            assertNull(progression.getReviewableSceneVideoId(index))
        }
    }

    @Test
    fun pendingTakeIsReviewableButNeverValidated() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        progression.onRecordingCompleted(take(0, "sha-s1"))
        assertTrue(progression.hasPendingScene(0))
        assertEquals("sha-s1", progression.getReviewableSceneVideoId(0))
        assertNull(progression.getValidatedSceneVideoId(0))
        assertFalse(progression.hasPendingScene(1))
        assertNull(progression.getReviewableSceneVideoId(1))
    }

    @Test
    fun acceptScenePublishesValidatedVideoIdAndClearsPending() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        progression.onRecordingCompleted(take(0, "sha-s1"))
        progression.acceptScene(0)
        assertFalse(progression.hasPendingScene(0))
        assertEquals("sha-s1", progression.getValidatedSceneVideoId(0))
        assertEquals("sha-s1", progression.getReviewableSceneVideoId(0))
    }

    @Test
    fun retakeSceneDropsBothPendingAndValidatedVideoIds() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        progression.onRecordingCompleted(take(0, "sha-s1"))
        progression.acceptScene(0)
        progression.retakeScene(0)
        assertFalse(progression.hasPendingScene(0))
        assertNull(progression.getValidatedSceneVideoId(0))
        assertNull(progression.getReviewableSceneVideoId(0))
    }

    @Test
    fun outOfRangeIndexesAreSafe() {
        val progression = CaptureProgressionStateMachine(executionMode = AppExecutionMode.TECHNICAL_TEST)
        assertFalse(progression.hasPendingScene(-1))
        assertFalse(progression.hasPendingScene(4))
        assertNull(progression.getValidatedSceneVideoId(-1))
        assertNull(progression.getValidatedSceneVideoId(4))
        assertNull(progression.getReviewableSceneVideoId(-1))
        assertNull(progression.getReviewableSceneVideoId(4))
    }
}
