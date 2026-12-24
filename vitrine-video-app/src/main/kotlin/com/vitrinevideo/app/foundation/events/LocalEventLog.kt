package com.vitrinevideo.app.foundation.events

import com.vitrinevideo.app.foundation.identity.LocalIdentity
import com.vitrinevideo.app.foundation.storage.AppendOnlyJournal
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Who decided the rights behind an event. LOCAL_TEST events must never move real credits. */
enum class RightsSource(val wire: String) { LOCAL_TEST("local_test"), SERVER("server") }

/** Immutable fact. A resend carries the same [eventId] and the same content. */
data class LocalEvent(
    val eventId: String,
    val type: String,
    val sequence: Long,
    val occurredAtMs: Long,
    val installationId: String,
    val localUserId: String?,
    val appVersion: String,
    val rightsSource: RightsSource,
    val operationId: String?,
    val attributes: Map<String, String>,
    val syncable: Boolean
)

enum class SyncState { LOCAL_ONLY, PENDING, SYNCED, REJECTED }

data class TrackedEvent(
    val event: LocalEvent,
    val state: SyncState,
    val attempts: Int = 0,
    val nextAttemptAtMs: Long = 0L,
    val lastError: String? = null,
    val receiptId: String? = null
)

/**
 * Persistent event journal and sync queue. Facts and state changes are only added, never erased:
 * a failed attempt, a refusal or a restart cannot lose an event.
 */
class LocalEventLog(
    filesDir: File,
    private val identity: () -> LocalIdentity,
    private val appVersion: String,
    private val wallClockMs: () -> Long = System::currentTimeMillis
) {
    private val dir = File(filesDir, "local_identity")
    private val journal = AppendOnlyJournal(File(dir, "event_journal.jsonl"))
    private val oldJournal = AppendOnlyJournal(File(dir, "events.jsonl"))
    private val entries = LinkedHashMap<String, TrackedEvent>()
    private var loaded = false
    private var lastSequence = 0L

    /** Lines that could not be read. They stay in the file. */
    var unreadableLines: Int = 0
        private set

    /**
     * Saves a fact. With a [dedupeKey] (the operation by default) the same fact always has the same
     * event_id, so recording it twice returns the first one.
     */
    @Synchronized
    fun record(
        type: String,
        operationId: String? = null,
        attributes: Map<String, String> = emptyMap(),
        rightsSource: RightsSource = RightsSource.LOCAL_TEST,
        dedupeKey: String? = operationId,
        occurredAtMs: Long = wallClockMs()
    ): LocalEvent {
        val definition = EventCatalogue.check(type, attributes)
        if (operationId != null) require(ID_PATTERN.matches(operationId)) { "Invalid operation ID" }
        load()
        val owner = identity()
        val eventId = if (dedupeKey == null) UUID.randomUUID().toString() else
            UUID.nameUUIDFromBytes("${owner.installationId}|$type|$dedupeKey".toByteArray(Charsets.UTF_8)).toString()
        entries[eventId]?.let { return it.event }
        val event = LocalEvent(
            eventId, type, lastSequence + 1, occurredAtMs, owner.installationId, owner.localUserId, appVersion,
            rightsSource, operationId, attributes.toMap(), definition.syncable
        )
        journal.append(listOf(EventJson.encode(event).put(KIND, "event").toString()))
        accept(event)
        return event
    }

    @Synchronized
    fun all(): List<TrackedEvent> { load(); return entries.values.toList() }

    /** Events waiting for the server whose next attempt is due, oldest first. */
    @Synchronized
    fun due(limit: Int): List<TrackedEvent> {
        load()
        val now = wallClockMs()
        return entries.values.asSequence()
            .filter { it.state == SyncState.PENDING }
            // A phone clock moved back must not hold an event for longer than the longest wait.
            .filter { it.nextAttemptAtMs <= now || it.nextAttemptAtMs > now + MAX_RETRY_DELAY_MS }
            .sortedBy { it.event.sequence }.take(limit).toList()
    }

    /** Written before sending, so an attempt cut by a crash is still counted. */
    @Synchronized
    fun markAttempt(eventIds: Collection<String>) = change(eventIds) { entry ->
        val attempts = entry.attempts + 1
        entry.copy(attempts = attempts, nextAttemptAtMs = wallClockMs() + retryDelayMs(attempts))
    }

    @Synchronized
    fun markFailure(eventIds: Collection<String>, errorCode: String, retryAfterMs: Long? = null) = change(eventIds) { entry ->
        val delay = retryAfterMs?.coerceIn(0L, MAX_RETRY_DELAY_MS) ?: retryDelayMs(entry.attempts)
        entry.copy(lastError = safeCode(errorCode), nextAttemptAtMs = wallClockMs() + delay)
    }

    /** Only after the server says the event is processed. */
    @Synchronized
    fun markSynced(eventId: String, receiptId: String) = change(listOf(eventId)) {
        it.copy(state = SyncState.SYNCED, receiptId = receiptId, lastError = null)
    }

    /** Final refusal by the server: kept on the phone, no longer sent. */
    @Synchronized
    fun markRejected(eventId: String, reasonCode: String) = change(listOf(eventId)) {
        it.copy(state = SyncState.REJECTED, lastError = safeCode(reasonCode))
    }

    private fun change(eventIds: Collection<String>, update: (TrackedEvent) -> TrackedEvent) {
        load()
        val changed = eventIds.distinct().mapNotNull { entries[it] }.filter { it.state == SyncState.PENDING }.map(update)
        journal.append(changed.map { entry ->
            JSONObject().put(KIND, "state").put("event_id", entry.event.eventId).put("state", entry.state.name)
                .put("attempts", entry.attempts).put("next_attempt_at_ms", entry.nextAttemptAtMs)
                .put("last_error", entry.lastError ?: JSONObject.NULL)
                .put("receipt_id", entry.receiptId ?: JSONObject.NULL)
                .put("changed_at_ms", wallClockMs()).toString()
        })
        changed.forEach { entries[it.event.eventId] = it }
    }

    private fun accept(event: LocalEvent) {
        entries[event.eventId] = TrackedEvent(event, if (event.syncable) SyncState.PENDING else SyncState.LOCAL_ONLY)
        lastSequence = maxOf(lastSequence, event.sequence)
    }

    private fun load() {
        if (loaded) return
        // Read both files before touching the state: a read error leaves nothing half-loaded.
        val lines = journal.readLines()
        val old = oldJournal.readLines()
        entries.clear(); lastSequence = 0L; unreadableLines = 0
        var oldImported = false
        lines.forEach { line ->
            val understood = runCatching {
                val json = JSONObject(line)
                when (json.getString(KIND)) {
                    "event" -> EventJson.decode(json).let { if (it.eventId !in entries) accept(it) }
                    "state" -> restoreState(json)
                    "old_journal_imported" -> oldImported = true
                    else -> error("Unknown journal line")
                }
            }.isSuccess
            if (!understood) unreadableLines++
        }
        if (!oldImported && old.isNotEmpty()) importOldJournal(old)
        loaded = true
    }

    private fun restoreState(json: JSONObject) {
        val entry = entries[json.getString("event_id")] ?: return
        if (entry.state != SyncState.PENDING) return
        entries[entry.event.eventId] = entry.copy(
            state = SyncState.valueOf(json.getString("state")),
            attempts = json.getInt("attempts"),
            nextAttemptAtMs = json.getLong("next_attempt_at_ms"),
            lastError = json.opt("last_error") as? String,
            receiptId = json.opt("receipt_id") as? String
        )
    }

    /** Events of the first journal keep their event_id. The old file is left in place. */
    private fun importOldJournal(old: List<String>) {
        val imported = old.mapNotNull { line ->
            val event = runCatching {
                val json = JSONObject(line)
                val type = json.getString("event")
                LocalEvent(
                    json.getString("event_id"), type, 0L, json.getLong("at_ms"), json.getString("install_id"), null,
                    "before_journal", RightsSource.LOCAL_TEST, json.opt("operation_id") as? String, emptyMap(),
                    EventCatalogue.definition(type)?.syncable ?: false
                )
            }.getOrNull()
            if (event == null) unreadableLines++
            event
        }.distinctBy { it.eventId }.filter { it.eventId !in entries }
            .mapIndexed { index, event -> event.copy(sequence = lastSequence + index + 1) }
        journal.append(imported.map { EventJson.encode(it).put(KIND, "event").toString() } +
            JSONObject().put(KIND, "old_journal_imported").toString())
        imported.forEach(::accept)
    }

    companion object {
        const val MAX_RETRY_DELAY_MS = 6L * 60L * 60L * 1000L
        private const val FIRST_RETRY_DELAY_MS = 30_000L
        private const val KIND = "kind"
        private val ID_PATTERN = Regex("[A-Za-z0-9_-]{8,80}")
        private val CODE_PATTERN = Regex("[a-z0-9_]{1,60}")

        /** 30 s, 1 min, 2 min… up to 6 hours. There is no last attempt. */
        fun retryDelayMs(attempts: Int): Long =
            (FIRST_RETRY_DELAY_MS shl (attempts - 1).coerceIn(0, 20)).coerceAtMost(MAX_RETRY_DELAY_MS)

        private fun safeCode(code: String): String = code.takeIf(CODE_PATTERN::matches) ?: "unspecified"
    }
}

/** One JSON shape for the journal and for the server. */
object EventJson {
    fun encode(event: LocalEvent): JSONObject = JSONObject()
        .put("event_id", event.eventId)
        .put("event_type", event.type)
        .put("category", EventCatalogue.definition(event.type)?.category?.wire ?: "unknown")
        .put("sequence", event.sequence)
        .put("occurred_at_ms", event.occurredAtMs)
        .put("installation_id", event.installationId)
        .put("local_user_id", event.localUserId ?: JSONObject.NULL)
        .put("app_version", event.appVersion)
        .put("rights_source", event.rightsSource.wire)
        .put("operation_id", event.operationId ?: JSONObject.NULL)
        .put("attributes", JSONObject().apply { event.attributes.forEach { (name, value) -> put(name, value) } })
        .put("syncable", event.syncable)

    fun decode(json: JSONObject): LocalEvent {
        val details = json.getJSONObject("attributes")
        return LocalEvent(
            json.getString("event_id"), json.getString("event_type"), json.getLong("sequence"), json.getLong("occurred_at_ms"),
            json.getString("installation_id"), json.opt("local_user_id") as? String, json.getString("app_version"),
            RightsSource.values().first { it.wire == json.getString("rights_source") },
            json.opt("operation_id") as? String,
            details.keys().asSequence().associateWith { details.getString(it) },
            json.getBoolean("syncable")
        )
    }
}
