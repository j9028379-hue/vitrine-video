package com.vitrinevideo.app

import com.vitrinevideo.app.flow.SessionCheckpointRestoreException
import com.vitrinevideo.app.flow.SessionLifecycleManager
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class SessionCheckpointRestoreSafetyTest {
    @Test
    fun malformedActiveCheckpointIsRetainedAndReportedInsteadOfStartingBlank() {
        val files = Files.createTempDirectory("vitrine-session-corrupt").toFile()
        val manager = SessionLifecycleManager(files)
        manager.activeCheckpointFile.parentFile?.mkdirs()
        manager.activeCheckpointFile.writeText("{broken prior creation checkpoint")
        val original = manager.activeCheckpointFile.readBytes()

        val error = runCatching { manager.initialize() }.exceptionOrNull()

        assertNotNull(error)
        assertTrue(error is SessionCheckpointRestoreException)
        assertTrue("The user's checkpoint must be byte-for-byte retained", manager.activeCheckpointFile.isFile)
        assertTrue(original.contentEquals(manager.activeCheckpointFile.readBytes()))
        assertTrue("Unrestored sessions must not sweep capture directories", manager.sessionsRootDir.listFiles().orEmpty().isEmpty())
    }
}
