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
    fun contextAndTypedAnswersRestoreForActiveAndLatestResult() {
        val dir = Files.createTempDirectory("vitrine-v10-ui-context").toFile()
        val id = "11111111-1111-4111-8111-111111111111"
        val state = """{"screenId":"s-questions","lang":"en","sector":"beaute","specialty":"coiffeuse","format":"b2","templateId":"BEAUTE-COIFFEUSE-T2","inputs":{"q-nom":"Atelier Awa"}}"""
        val store = V10UiCheckpointStore(dir)
        store.recordState(id, state)

        val recreated = V10UiCheckpointStore(dir)
        assertEquals("s-questions", recreated.screenForSession(id))
        assertEquals(state, recreated.stateJsonForSession(id))
        assertEquals(state, recreated.latestStateJson())

        val result = """{"screenId":"s-result","lang":"en","sceneIndex":0,"templateId":"COMMERCE-T1"}"""
        recreated.recordState(id, result)
        assertEquals("s-result", recreated.screenForSession(id))
        assertEquals(result, recreated.latestStateJson())
    }

    @Test
    fun malformedStoredUiStateIsReportedInsteadOfSilentlyDiscarded() {
        val dir = Files.createTempDirectory("vitrine-v10-ui-corrupt").toFile()
        val id = "11111111-1111-4111-8111-111111111111"
        val file = dir.resolve("v10_ui_checkpoint.properties")
        val store = V10UiCheckpointStore(dir)
        store.recordState(id, """{"screenId":"s-questions","templateId":"COMMERCE-T2"}""")
        val properties = java.util.Properties().apply { file.inputStream().use { input -> load(input) } }
        properties.setProperty("state_json", "{malformed saved UI state")
        file.outputStream().use { properties.store(it, "deliberately corrupt checkpoint for test") }
        val original = file.readBytes()

        val error = runCatching { V10UiCheckpointStore(dir).stateJsonForSession(id) }.exceptionOrNull()

        org.junit.Assert.assertNotNull(error)
        org.junit.Assert.assertTrue(error is org.json.JSONException || error is IllegalArgumentException)
        org.junit.Assert.assertTrue(file.isFile)
        org.junit.Assert.assertArrayEquals(original, file.readBytes())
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
