package com.vitrinevideo.app

import com.vitrinevideo.app.flow.LocalInstallEventStore
import com.vitrinevideo.app.flow.LocalTestEntitlementStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class LocalTestEntitlementStoreTest {
    @Test
    fun giftCreditsAreSharedAndOnlySuccessfulUniqueOperationsDebit() {
        val dir = Files.createTempDirectory("vitrine-entitlements").toFile()
        var now = 10_000L
        val store = LocalTestEntitlementStore(dir.resolve("state.properties"), { now })
        assertEquals(3, store.snapshot().creditsRemaining)
        assertEquals("reserved", store.beginOperation("operation-0001").status)
        assertEquals(3, store.snapshot().creditsRemaining)
        assertTrue(store.finishOperation("operation-0001", success = false).not())
        assertEquals(3, store.snapshot().creditsRemaining)
        assertEquals("reserved", store.beginOperation("operation-0001").status)
        assertTrue(store.finishOperation("operation-0001", success = true))
        assertTrue(store.finishOperation("operation-0001", success = true)) // idempotent replay
        assertEquals(2, store.snapshot().creditsRemaining)

        store.activatePass("express")
        repeat(6) { n ->
            val id = "express-op-${n.toString().padStart(2, '0')}"
            assertEquals("reserved", store.beginOperation(id).status)
            store.finishOperation(id, success = true)
        }
        assertEquals(0, store.snapshot().expressOperationsRemaining)
        assertEquals(2, store.snapshot().creditsRemaining)

        now += 24L * 60L * 1000L // accelerated clock: 24 real minutes = 24 simulated hours
        assertEquals(null, store.snapshot().pass)
        assertEquals("express", store.snapshot().expiredPass)
    }

    @Test
    fun proPassExpiresAfterThirtyAcceleratedDaysAndPendingNeverDebits() {
        val dir = Files.createTempDirectory("vitrine-pro").toFile()
        var now = 2_000L
        val file = dir.resolve("state.properties")
        val store = LocalTestEntitlementStore(file, { now })
        store.activatePass("pro")
        val reservation = store.beginOperation("pending-op-0001")
        assertEquals("pro", reservation.source)
        store.releaseAllPending()
        assertEquals(3, store.snapshot().creditsRemaining)
        assertEquals("reserved", store.beginOperation("pro-op-000001").status)
        store.finishOperation("pro-op-000001", success = true)
        assertEquals(3, store.snapshot().creditsRemaining)

        now += 30L * 24L * 60L * 1000L // accelerated clock: one real minute = one simulated hour
        assertEquals(null, store.snapshot().pass)
        assertEquals("pro", store.snapshot().expiredPass)
    }

    @Test
    fun candidateCreditResetRestoresOnlyFictitiousCreditsAndPreservesPassAndHistory() {
        val dir = Files.createTempDirectory("vitrine-credit-reset").toFile()
        val store = LocalTestEntitlementStore(dir.resolve("state.properties"))
        val op = "completed-test-operation-01"
        assertEquals("reserved", store.beginOperation(op).status)
        assertTrue(store.finishOperation(op, success = true))
        store.activatePass("express")
        repeat(2) { index ->
            val id = "express-reset-test-$index"
            assertEquals("reserved", store.beginOperation(id).status)
            assertTrue(store.finishOperation(id, success = true))
        }
        assertEquals(2, store.snapshot().creditsRemaining)
        val reset = store.resetGiftCredits()
        assertEquals(3, reset.creditsRemaining)
        assertEquals("express", reset.pass)
        assertEquals(4, reset.expressOperationsRemaining)
        assertEquals("already_completed", store.beginOperation(op).status)
        assertEquals(3, store.snapshot().creditsRemaining)
    }

    @Test
    fun installIdIsPersistentRandomAndEventsRemainLocalWithoutHardwareIds() {
        val dir = Files.createTempDirectory("vitrine-install").toFile()
        var now = 50L
        val first = LocalInstallEventStore(dir) { now }
        val id = first.installId()
        assertTrue(id.matches(Regex("[0-9a-fA-F-]{36}")))
        assertEquals(id, LocalInstallEventStore(dir).installId())
        first.appendEvent("video.rendered", "render-op-0001")
        now++
        first.appendEvent("video.saved", "save-op-000001")
        val rows = first.readLocalEvents()
        assertEquals(2, rows.size)
        assertNotEquals(rows[0].getString("event_id"), rows[1].getString("event_id"))
        assertEquals(id, rows[0].getString("install_id"))
        assertFalse(rows.any { it.has("android_id") || it.has("imei") || it.has("advertising_id") })
        assertTrue(dir.resolve("local_identity/events.jsonl").isFile)
    }
}
