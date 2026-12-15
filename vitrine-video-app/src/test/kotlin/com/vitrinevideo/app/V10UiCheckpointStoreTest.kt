package com.vitrinevideo.app

import com.vitrinevideo.app.flow.V10UiCheckpointStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.file.Files

class V10UiCheckpointStoreTest {
    @Test
    fun visualScreenIsRestoredOnlyForMatchingCreationId() {
        val dir = Files.createTempDirectory("vitrine-v10-ui").toFile()
        val firstId = "11111111-1111-4111-8111-111111111111"
        val secondId = "22222222-2222-4222-8222-222222222222"
        V10UiCheckpointStore(dir).record(firstId, "s-formats-resto")

        val recreated = V10UiCheckpointStore(dir)
        assertEquals("s-formats-resto", recreated.screenForSession(firstId))
        assertNull(recreated.screenForSession(secondId))
    }

    @Test
    fun clearRemovesVisualCheckpoint() {
        val dir = Files.createTempDirectory("vitrine-v10-ui-clear").toFile()
        val id = "11111111-1111-4111-8111-111111111111"
        val store = V10UiCheckpointStore(dir)
        store.record(id, "s-result")

        store.clear()

        assertNull(store.screenForSession(id))
    }

    @Test
    fun arbitraryScreenIdsAreRejected() {
        val dir = Files.createTempDirectory("vitrine-v10-ui-invalid").toFile()
        val error = runCatching {
            V10UiCheckpointStore(dir).record("11111111-1111-4111-8111-111111111111", "../../external")
        }.exceptionOrNull()
        org.junit.Assert.assertNotNull(error)
    }
}
