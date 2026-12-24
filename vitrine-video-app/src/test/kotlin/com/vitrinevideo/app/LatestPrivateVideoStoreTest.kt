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
    fun startOverRemovesTheVideoAndItNeverComesBack() {
        val files = Files.createTempDirectory("vitrine-discard").toFile()
        fun film(id: String) = files.resolve("vitrine_exports/$id/Film.mp4").apply { parentFile!!.mkdirs(); writeBytes(byteArrayOf(1, 2)) }
        val older = film("session-00000001")
        val current = film("session-00000002")
        val store = LatestPrivateVideoStore(files)
        store.record(current, "session-00000002", "COMMERCE-T1")

        store.discardLatest(current, deleteNow = true)
        assertFalse(current.exists())
        assertNull("An older video must not reappear", LatestPrivateVideoStore(files).latest())
        LatestPrivateVideoStore(files).purgeDiscarded()
        assertFalse(older.exists())

        val next = film("session-00000003").apply { setLastModified(System.currentTimeMillis() + 5_000L) }
        assertEquals(next.canonicalFile, LatestPrivateVideoStore(files).latest()!!.file)
    }

    @Test
    fun aSharedVideoStaysReadableUntilTheNextStart() {
        val files = Files.createTempDirectory("vitrine-shared").toFile()
        val shared = files.resolve("vitrine_exports/session-00000001/Film.mp4").apply { parentFile!!.mkdirs(); writeBytes(byteArrayOf(1, 2)) }
        val work = shared.resolveSibling("work.tmp").apply { writeText("x") }
        val store = LatestPrivateVideoStore(files)
        store.record(shared, "session-00000001", "COMMERCE-T1")
        store.clearWorkFiles(shared)
        assertFalse(work.exists())
        assertTrue(shared.isFile)

        store.discardLatest(shared, deleteNow = false)
        assertTrue(shared.isFile)
        assertNull(store.latest())
        LatestPrivateVideoStore(files).purgeDiscarded()
        assertFalse(shared.exists())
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
