package com.vitrinevideo.app.foundation

import com.vitrinevideo.app.foundation.events.EventCatalogue
import com.vitrinevideo.app.foundation.events.LocalEventLog
import com.vitrinevideo.app.foundation.events.SyncState
import com.vitrinevideo.app.foundation.identity.IdentityOrigin
import com.vitrinevideo.app.foundation.identity.DeviceMark
import com.vitrinevideo.app.foundation.identity.LocalIdentityStore
import com.vitrinevideo.app.foundation.sync.EventReceipt
import com.vitrinevideo.app.foundation.sync.EventSyncer
import com.vitrinevideo.app.foundation.sync.EventTransport
import com.vitrinevideo.app.foundation.sync.ReceiptStatus
import com.vitrinevideo.app.foundation.sync.SyncBatch
import com.vitrinevideo.app.foundation.sync.SyncStatus
import com.vitrinevideo.app.foundation.sync.TransportResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Identity, journal and queue on the computer. The scripted transports below exist in this test only. */
class LocalFoundationsTest {
    private val op = "aaaaaaaa-0000-4000-8000-000000000001"
    private var now = 1_000_000L
    private fun folder(): File = Files.createTempDirectory("foundation-").toFile().apply { deleteOnExit() }
    private fun log(dir: File) = LocalEventLog(dir, LocalIdentityStore(dir)::identity, "1.0.0") { now }
    private fun fails(block: () -> Unit) = runCatching(block).isFailure
    private fun processed(batch: SyncBatch, status: ReceiptStatus = ReceiptStatus.PROCESSED) =
        TransportResult.Answer(batch.batchId, batch.events.map { EventReceipt(it.eventId, status, "receipt-${it.sequence}") })

    @Test
    fun identityIsCreatedOnceAndSurvivesRestarts() {
        val dir = folder()
        val store = LocalIdentityStore(dir)
        val first = store.identity()
        assertEquals(IdentityOrigin.CREATED, store.origin)
        assertNotEquals(first.installationId, first.localUserId)
        repeat(3) { assertEquals(first, LocalIdentityStore(dir).identity()) }
        assertNotEquals(first, LocalIdentityStore(folder()).identity())
    }

    @Test
    fun deviceMarkIsStoredOnceWithTheIdentity() {
        val dir = folder()
        val mark = DeviceMark.of("a1b2c3d4e5f60718")!!
        val first = LocalIdentityStore(dir, deviceMarkProvider = { mark }).identity()
        assertEquals(mark, first.deviceMark)
        // Same mark after restart even with no provider: the stored value wins.
        assertEquals(mark, LocalIdentityStore(dir).identity().deviceMark)
        assertEquals(first, LocalIdentityStore(dir).identity())
        // Only the hash is on disk, never the raw identifier.
        val stored = File(dir, "local_identity/identity.json").readText()
        assertTrue(stored.contains(mark))
        assertFalse(stored.contains("a1b2c3d4e5f60718"))
    }

    @Test
    fun damagedIdentityIsRestoredFromTheBackup() {
        val dir = folder()
        val first = LocalIdentityStore(dir).identity()
        File(dir, "local_identity/identity.json").writeText("{\"installation")
        val again = LocalIdentityStore(dir)
        assertEquals(first, again.identity())
        assertEquals(IdentityOrigin.RESTORED_FROM_BACKUP, again.origin)
    }

    @Test
    fun unreadableIdentityIsNotTakenForAFirstLaunch() {
        val dir = folder()
        File(dir, "local_identity/identity.json").mkdirs()
        assertTrue(fails { LocalIdentityStore(dir).identity() })
        assertFalse(File(dir, "local_identity/identity.backup.json").exists())
    }

    @Test
    fun earlierInstallIdAndEventsAreKept() {
        val dir = folder()
        val old = "12345678-1234-4234-8234-123456789012"
        File(dir, "local_identity").mkdirs()
        File(dir, "local_identity/install_id").writeText(old)
        val oldEvents = File(dir, "local_identity/events.jsonl")
        oldEvents.writeText(listOf("app.opened", "test.pass_activated").mapIndexed { index, type ->
            "{\"install_id\":\"$old\",\"event_id\":\"old-event-$index\",\"event\":\"$type\",\"at_ms\":5}"
        }.joinToString("\n", postfix = "\n"))
        assertEquals(old, LocalIdentityStore(dir).identity().installationId)
        log(dir).record("app.opened")
        val events = log(dir).all()
        assertEquals(listOf("old-event-0", "old-event-1"), events.map { it.event.eventId }.take(2))
        assertEquals(listOf(SyncState.PENDING, SyncState.LOCAL_ONLY, SyncState.PENDING), events.map { it.state })
        assertEquals(listOf(1L, 2L, 3L), events.map { it.event.sequence })
        assertTrue(oldEvents.exists())
    }

    @Test
    fun sameOperationIsRecordedOnceEvenAfterRestart() {
        val dir = folder()
        val first = log(dir).record("video.saved", op)
        now += 50
        assertEquals(first, log(dir).record("video.saved", op))
        assertEquals(1, log(dir).all().size)
        val other = log(dir)
        other.record("video.share_target_selected", op)
        other.record("app.opened")
        other.record("app.opened")
        assertEquals(4, log(dir).all().map { it.event.eventId }.distinct().size)
    }

    @Test
    fun simultaneousWritesNeitherLoseNorRepeatEvents() {
        val dir = folder()
        val log = log(dir)
        val pool = Executors.newFixedThreadPool(8)
        repeat(200) { index -> pool.execute { log.record("video.saved", "operation-${index % 100}") } }
        pool.shutdown()
        assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS))
        val events = log(dir).all()
        assertEquals(100, events.size)
        assertEquals((1L..100L).toList(), events.map { it.event.sequence })
    }

    @Test
    fun halfWrittenLineDoesNotDamageTheOthers() {
        val dir = folder()
        log(dir).record("app.opened")
        File(dir, "local_identity/event_journal.jsonl").appendText("{\"kind\":\"event\",\"event_")
        log(dir).record("app.opened")
        val again = log(dir)
        assertEquals(2, again.all().size)
        assertEquals(1, again.unreadableLines)
    }

    @Test
    fun merchantAnswersAndUnknownDetailsAreRefused() {
        val log = log(folder())
        assertTrue(fails { log.record("app.opened", attributes = mapOf("phone" to "0197000000")) })
        assertTrue(fails { log.record("template.selected", attributes = mapOf("template_id" to "Boutique Grâce")) })
        assertTrue(fails { log.record("something.else") })
        assertTrue(log.all().isEmpty())
    }

    @Test
    fun withoutServerNothingChanges() {
        val dir = folder()
        val log = log(dir)
        log.record("app.opened")
        val file = File(dir, "local_identity/event_journal.jsonl")
        val before = file.readText()
        assertEquals(SyncStatus.NOT_CONFIGURED, EventSyncer(log, { true }, null).syncOnce().status)
        assertEquals(SyncStatus.OFFLINE, EventSyncer(log, { false }, { error("must not be called") }).syncOnce().status)
        assertEquals(before, file.readText())
    }

    @Test
    fun networkFailureKeepsTheEventThenResendsTheSameOne() {
        val dir = folder()
        val event = log(dir).record("video.saved", op)
        val sent = mutableListOf<String>()
        var answer: (SyncBatch) -> TransportResult = { error("connection cut") }
        fun sync() = EventSyncer(log(dir), { true }, EventTransport { batch ->
            sent += batch.events.map { it.eventId }
            answer(batch)
        }).syncOnce()

        assertEquals(SyncStatus.FAILED, sync().status)
        assertEquals(SyncState.PENDING, log(dir).all().single().state)
        assertEquals("transport_exception", log(dir).all().single().lastError)
        assertEquals(SyncStatus.NOTHING_TO_SEND, sync().status)
        now += LocalEventLog.retryDelayMs(1)
        answer = { processed(it, ReceiptStatus.DUPLICATE) }
        assertEquals(1, sync().synced)
        assertEquals(listOf(event.eventId, event.eventId), sent)
        val saved = log(dir).all().single()
        assertEquals(SyncState.SYNCED, saved.state)
        assertEquals("receipt-1", saved.receiptId)
        now += LocalEventLog.MAX_RETRY_DELAY_MS
        assertEquals(SyncStatus.NOTHING_TO_SEND, sync().status)
    }

    @Test
    fun lostReplyNeverAppliesTheEventTwiceOnAReceiverKeyedByEventId() {
        val dir = folder()
        log(dir).record("video.saved", op)
        val applied = HashMap<String, Int>()
        var replyLost = true
        val receiver = EventTransport { batch ->
            val receipts = batch.events.map {
                val known = it.eventId in applied
                if (!known) applied[it.eventId] = 1
                EventReceipt(it.eventId, if (known) ReceiptStatus.DUPLICATE else ReceiptStatus.PROCESSED, "receipt-1")
            }
            if (replyLost) TransportResult.Failure("timeout") else TransportResult.Answer(batch.batchId, receipts)
        }
        EventSyncer(log(dir), { true }, receiver).syncOnce()
        replyLost = false
        now += LocalEventLog.MAX_RETRY_DELAY_MS
        assertEquals(1, EventSyncer(log(dir), { true }, receiver).syncOnce().synced)
        assertEquals(listOf(1), applied.values.toList())
    }

    @Test
    fun onlyAClearReceiptMarksAnEventAsSynced() {
        val dir = folder()
        val log = log(dir)
        val ids = (1..6).map { log.record("video.saved", "operation-$it").eventId }
        val report = EventSyncer(log, { true }, { batch ->
            TransportResult.Answer(batch.batchId, listOf(
                EventReceipt(ids[0], ReceiptStatus.PROCESSED, "receipt-ok"),
                EventReceipt(ids[1], ReceiptStatus.RECEIVED, "receipt-wait"),
                EventReceipt(ids[2], ReceiptStatus.PROCESSED, null),
                EventReceipt(ids[3], ReceiptStatus.REJECTED, null, "event_conflict"),
                EventReceipt(ids[4], ReceiptStatus.PROCESSED, "receipt-a"),
                EventReceipt(ids[4], ReceiptStatus.REJECTED, null, "event_conflict"),
                EventReceipt("unknown-event", ReceiptStatus.PROCESSED, "receipt-x")
            ))
        }).syncOnce()
        assertEquals(1, report.synced)
        assertEquals(1, report.rejected)
        val expected = listOf(SyncState.SYNCED, SyncState.PENDING, SyncState.PENDING, SyncState.REJECTED, SyncState.PENDING, SyncState.PENDING)
        assertEquals(expected, log(dir).all().map { it.state })
        now += LocalEventLog.MAX_RETRY_DELAY_MS
        EventSyncer(log, { true }, { TransportResult.Answer("another-batch", processed(it).receipts) }).syncOnce()
        assertEquals(expected, log.all().map { it.state })
    }

    @Test
    fun attemptCutByACrashIsCountedAndSentAgain() {
        val dir = folder()
        val id = log(dir).record("app.opened").eventId
        log(dir).markAttempt(listOf(id))
        val again = log(dir)
        assertEquals(1, again.all().single().attempts)
        assertTrue(again.due(10).isEmpty())
        now += LocalEventLog.retryDelayMs(1)
        assertEquals(id, again.due(10).single().event.eventId)
    }

    @Test
    fun retriesNeverStopAndSurviveAWrongClock() {
        assertEquals(30_000L, LocalEventLog.retryDelayMs(1))
        assertEquals(LocalEventLog.MAX_RETRY_DELAY_MS, LocalEventLog.retryDelayMs(5_000))
        val log = log(folder())
        now = 10L * LocalEventLog.MAX_RETRY_DELAY_MS
        log.markAttempt(listOf(log.record("app.opened").eventId))
        now = 1L
        assertEquals(1, log.due(10).size)
    }

    @Test
    fun simulatedRightsNeverLeaveThePhone() {
        val log = log(folder())
        log.record("test.pass_activated", op, mapOf("pass" to "pro"))
        assertTrue(log.due(10).isEmpty())
        assertTrue(EventCatalogue.all.filter { it.type.startsWith("test.") }.none { it.syncable })
        assertNull(log.all().single().receiptId)
    }

    @Test
    fun everyEventWrittenByTheScreensIsInTheCatalogue() {
        val source = listOf("src/main/kotlin", "vitrine-video-app/src/main/kotlin").map { File(it, "com/vitrinevideo/app/MainActivity.kt") }
            .first { it.isFile }.readText()
        val written = Regex("recordLocalEvent\\(\\s*\"([a-z_.]+)\"").findAll(source).map { it.groupValues[1] }.toSet()
        assertTrue(written.size >= 15)
        assertEquals(emptyList<String>(), written.filter { EventCatalogue.definition(it) == null })
        // The prototype keeps its own rule until the server exists.
        assertFalse(source.contains("OutputGate"))
    }
}
