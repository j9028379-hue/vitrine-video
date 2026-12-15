package com.vitrinevideo.app.flow

import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * App-private installation identity and append-only local event queue. Events have no
 * hardware ID fields and are never sent anywhere; future sync must be implemented separately.
 */
class LocalInstallEventStore(
    private val filesDir: File,
    private val wallClockMs: () -> Long = System::currentTimeMillis
) {
    private val identityDir = File(filesDir, "local_identity")
    private val installIdFile = File(identityDir, "install_id")
    private val eventQueueFile = File(identityDir, "events.jsonl")

    @Synchronized
    fun installId(): String {
        identityDir.mkdirs()
        val existing = runCatching { installIdFile.readText().trim() }.getOrDefault("")
        if (existing.matches(UUID_PATTERN)) return existing
        val generated = UUID.randomUUID().toString()
        writePrivateAtomically(installIdFile, generated)
        return generated
    }

    /** Accepts only a short event type and opaque local operation ID; never merchant form values. */
    @Synchronized
    fun appendEvent(eventType: String, operationId: String? = null) {
        require(eventType.matches(EVENT_PATTERN)) { "Unsupported local event type" }
        if (operationId != null) require(operationId.matches(OPERATION_PATTERN)) { "Invalid local operation ID" }
        identityDir.mkdirs()
        val row = JSONObject()
            .put("install_id", installId())
            .put("event_id", UUID.randomUUID().toString())
            .put("event", eventType)
            .put("at_ms", wallClockMs())
        if (operationId != null) row.put("operation_id", operationId)
        eventQueueFile.appendText(row.toString() + "\n", Charsets.UTF_8)
        eventQueueFile.setReadable(false, false)
        eventQueueFile.setWritable(false, false)
        eventQueueFile.setReadable(true, true)
        eventQueueFile.setWritable(true, true)
    }

    @Synchronized
    fun readLocalEvents(): List<JSONObject> = if (!eventQueueFile.isFile) emptyList() else
        eventQueueFile.readLines(Charsets.UTF_8).filter(String::isNotBlank).mapNotNull { line ->
            runCatching { JSONObject(line) }.getOrNull()
        }

    private fun writePrivateAtomically(target: File, content: String) {
        identityDir.mkdirs()
        val temp = File(identityDir, "${target.name}.tmp")
        temp.writeText(content, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        target.setReadable(false, false)
        target.setWritable(false, false)
        target.setReadable(true, true)
        target.setWritable(true, true)
    }

    companion object {
        private val UUID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
        private val EVENT_PATTERN = Regex("[a-z][a-z0-9_.-]{1,48}")
        private val OPERATION_PATTERN = Regex("[A-Za-z0-9_-]{8,80}")
    }
}
