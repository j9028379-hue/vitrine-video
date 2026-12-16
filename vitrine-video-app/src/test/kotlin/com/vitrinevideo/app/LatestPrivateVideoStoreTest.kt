package com.vitrinevideo.app

import com.vitrinevideo.app.flow.LatestPrivateVideoStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class LatestPrivateVideoStoreTest {
    @Test
    fun latestPointerSurvivesStoreRecreationAndRetainsOlderResults() {
        val files = Files.createTempDirectory("vitrine-private-videos").toFile()
        val root = files.resolve("vitrine_exports")
        val first = root.resolve("session-00000001/Film.mp4").apply { parentFile!!.mkdirs(); writeBytes(byteArrayOf(1, 2, 3, 4)) }
        val second = root.resolve("session-00000002/Film.mp4").apply { parentFile!!.mkdirs(); writeBytes(byteArrayOf(5, 6, 7)) }
        val store = LatestPrivateVideoStore(files)
        store.record(first, "session-00000001", "COMMERCE-T1", 100L)
        assertTrue(first.exists())
        store.record(second, "session-00000002", "RESTAURATION-T1", 200L)
        assertTrue(first.exists())

        val restored = LatestPrivateVideoStore(files).latest()
        assertNotNull(restored)
        assertEquals(second.canonicalFile, restored!!.file.canonicalFile)
        assertEquals("session-00000002", restored.sessionId)
        assertEquals("RESTAURATION-T1", restored.templateId)
        assertEquals(200L, restored.createdAtMs)
    }

    @Test
    fun upgradeKeepsLegacyExternalPrivateVideoInPlaceAndMakesItRecoverable() {
        val files = Files.createTempDirectory("vitrine-upgrade").toFile()
        val legacy = files.resolve("external/vitrine_exports").apply { mkdirs() }
        val oldVideo = legacy.resolve("legacy-session-0001/Film.mp4").apply {
            parentFile!!.mkdirs()
            writeBytes(byteArrayOf(4, 3, 2, 1))
        }
        val store = LatestPrivateVideoStore(files, legacy)
        val latest = store.latest()
        assertNotNull(latest)
        assertEquals(oldVideo.canonicalFile, latest!!.file.canonicalFile)
        assertEquals("LEGACY-UNKNOWN", latest.templateId)
        assertTrue(oldVideo.exists())
        assertEquals(4L, oldVideo.length())
        assertEquals(oldVideo.canonicalFile, LatestPrivateVideoStore(files, legacy).latest()!!.file.canonicalFile)
    }

    @Test
    fun orphanedOrCorruptIndexRecoversExistingInternalFilmWithoutDeletingIt() {
        val files = Files.createTempDirectory("vitrine-video-index-recovery").toFile()
        val videoId = "33333333-3333-4333-8333-333333333333"
        val existing = files.resolve("vitrine_exports/$videoId/Film.mp4").apply {
            parentFile!!.mkdirs()
            writeBytes(byteArrayOf(9, 8, 7, 6))
        }

        val recovered = LatestPrivateVideoStore(files).latest()
        assertEquals(existing.canonicalFile, recovered!!.file.canonicalFile)
        assertTrue(existing.isFile)
        assertEquals(4L, existing.length())

        files.resolve("vitrine_exports/latest_result.properties").writeText("not valid index data")
        val recoveredAfterCorruption = LatestPrivateVideoStore(files).latest()
        assertEquals(existing.canonicalFile, recoveredAfterCorruption!!.file.canonicalFile)
        assertTrue(existing.isFile)
        assertEquals(4L, existing.length())
    }

    @Test
    fun latestPointerRejectsPathsOutsidePrivateExportRoot() {
        val files = Files.createTempDirectory("vitrine-private-video-path").toFile()
        val outside = files.resolve("outside.mp4").apply { writeBytes(byteArrayOf(1)) }
        val store = LatestPrivateVideoStore(files)
        val error = runCatching { store.record(outside, "session-00000001", "COMMERCE-T1") }.exceptionOrNull()
        assertNotNull(error)
        assertNull(store.latest())
        assertFalse(files.resolve("vitrine_exports/latest_result.properties").exists())
    }
}
