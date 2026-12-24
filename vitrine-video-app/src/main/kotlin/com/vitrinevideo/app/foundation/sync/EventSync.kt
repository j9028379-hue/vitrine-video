package com.vitrinevideo.app.foundation.sync

import com.vitrinevideo.app.foundation.connectivity.ConnectivityProbe
import com.vitrinevideo.app.foundation.events.LocalEvent
import com.vitrinevideo.app.foundation.events.LocalEventLog
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

data class SyncBatch(val batchId: String, val events: List<LocalEvent>)

enum class ReceiptStatus(val wire: String) {
    /** Processed now. */
    PROCESSED("processed"),
    /** Already processed by an earlier send: nothing was done twice. */
    DUPLICATE("duplicate"),
    /** Received but not processed yet: the event stays in the queue. */
    RECEIVED("received"),
    /** Refused for good. */
    REJECTED("rejected")
}

data class EventReceipt(val eventId: String, val status: ReceiptStatus, val receiptId: String?, val reason: String? = null)

sealed interface TransportResult {
    data class Answer(val batchId: String, val receipts: List<EventReceipt>) : TransportResult
    data class Failure(val code: String, val retryAfterMs: Long? = null) : TransportResult
}

/** Future network side. No implementation exists: the app has no server address and no INTERNET permission. */
fun interface EventTransport {
    /** Blocking; called off the main thread. */
    fun send(batch: SyncBatch): TransportResult
}

enum class SyncStatus { NOT_CONFIGURED, OFFLINE, ALREADY_RUNNING, NOTHING_TO_SEND, ANSWERED, FAILED }
data class SyncReport(val status: SyncStatus, val sent: Int = 0, val synced: Int = 0, val rejected: Int = 0)

/** Sends one batch of waiting events. Only a receipt from the server marks an event as synced. */
class EventSyncer(
    private val log: LocalEventLog,
    private val connectivity: ConnectivityProbe,
    private val transport: EventTransport?,
    private val batchSize: Int = 50
) {
    private val running = AtomicBoolean(false)

    fun syncOnce(): SyncReport {
        val remote = transport ?: return SyncReport(SyncStatus.NOT_CONFIGURED)
        if (!running.compareAndSet(false, true)) return SyncReport(SyncStatus.ALREADY_RUNNING)
        try {
            if (!connectivity.isOnline()) return SyncReport(SyncStatus.OFFLINE)
            val events = log.due(batchSize).map { it.event }
            if (events.isEmpty()) return SyncReport(SyncStatus.NOTHING_TO_SEND)
            val batch = SyncBatch(UUID.randomUUID().toString(), events)
            val ids = events.map { it.eventId }
            log.markAttempt(ids)
            val result = try {
                remote.send(batch)
            } catch (failure: Exception) {
                TransportResult.Failure("transport_exception")
            }
            return when (result) {
                is TransportResult.Failure -> {
                    log.markFailure(ids, result.code, result.retryAfterMs)
                    SyncReport(SyncStatus.FAILED, sent = ids.size)
                }
                is TransportResult.Answer -> applyReceipts(batch, ids, result)
            }
        } finally {
            running.set(false)
        }
    }

    private fun applyReceipts(batch: SyncBatch, ids: List<String>, answer: TransportResult.Answer): SyncReport {
        if (answer.batchId != batch.batchId) {
            log.markFailure(ids, "wrong_batch")
            return SyncReport(SyncStatus.FAILED, sent = ids.size)
        }
        val receipts = answer.receipts.groupBy { it.eventId }
        val unanswered = mutableListOf<String>()
        var synced = 0
        var rejected = 0
        ids.forEach { id ->
            // Two different answers for one event prove nothing: it is sent again.
            val receipt = receipts[id]?.distinct()?.singleOrNull()
            when (receipt?.status) {
                ReceiptStatus.PROCESSED, ReceiptStatus.DUPLICATE ->
                    if (receipt.receiptId.isNullOrBlank()) unanswered += id
                    else { log.markSynced(id, receipt.receiptId); synced++ }
                ReceiptStatus.REJECTED -> { log.markRejected(id, receipt.reason ?: "unspecified"); rejected++ }
                ReceiptStatus.RECEIVED, null -> unanswered += id
            }
        }
        log.markFailure(unanswered, "not_processed_yet")
        return SyncReport(SyncStatus.ANSWERED, ids.size, synced, rejected)
    }
}
