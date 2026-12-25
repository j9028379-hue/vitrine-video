package com.vitrinevideo.app.foundation

import com.vitrinevideo.app.foundation.events.LocalEventLog
import com.vitrinevideo.app.foundation.identity.LocalIdentityStore
import java.io.File
import java.util.concurrent.Executors

/**
 * One instance per private folder and per process, so two screens can never write the journal at once.
 * Writes are ordered on one background thread: the merchant never waits for them.
 */
class LocalFoundations private constructor(
    filesDir: File, appVersion: String, deviceMarkProvider: () -> String? = { null }
) {
    val identityStore = LocalIdentityStore(filesDir, deviceMarkProvider = deviceMarkProvider)
    val events = LocalEventLog(filesDir, identityStore::identity, appVersion)
    private val writer = Executors.newSingleThreadExecutor { task -> Thread(task, "vitrine-local-events").apply { isDaemon = true } }

    /** Creates both identifiers on the first launch. */
    fun prepare(onFailure: (Throwable) -> Unit) = inBackground(onFailure) { identityStore.identity() }

    fun record(
        type: String,
        operationId: String? = null,
        attributes: Map<String, String> = emptyMap(),
        dedupeKey: String? = operationId,
        onFailure: (Throwable) -> Unit
    ) {
        val occurredAtMs = System.currentTimeMillis()
        inBackground(onFailure) {
            events.record(type, operationId, attributes, dedupeKey = dedupeKey, occurredAtMs = occurredAtMs)
        }
    }

    private fun inBackground(onFailure: (Throwable) -> Unit, work: () -> Unit) {
        writer.execute { runCatching(work).onFailure(onFailure) }
    }

    companion object {
        private val instances = HashMap<String, LocalFoundations>()

        fun get(
            filesDir: File, appVersion: String, deviceMarkProvider: () -> String? = { null }
        ): LocalFoundations = synchronized(instances) {
            instances.getOrPut(filesDir.canonicalPath) { LocalFoundations(filesDir, appVersion, deviceMarkProvider) }
        }
    }
}
