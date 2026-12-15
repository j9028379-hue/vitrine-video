package com.vitrinevideo.app.flow

import java.io.File
import java.util.Properties

/** Local-only test entitlement ledger. It has no server or network synchronization. */
class LocalTestEntitlementStore(
    private val stateFile: File,
    private val wallClockMs: () -> Long = System::currentTimeMillis,
    private val acceleration: Long = 60L
) {
    data class Snapshot(
        val creditsRemaining: Int,
        val pass: String?,
        val passExpiresAtSimulatedMs: Long,
        val simulatedNowMs: Long,
        val expressOperationsRemaining: Int,
        val expiredPass: String? = null,
        val testOnly: Boolean = true
    )

    data class Reservation(val status: String, val source: String? = null)

    private data class Stored(
        var credits: Int = 3,
        var pass: String = "",
        var expirySimMs: Long = 0L,
        var expressUsed: Int = 0,
        val pending: LinkedHashMap<String, String> = linkedMapOf(),
        val completed: LinkedHashSet<String> = linkedSetOf()
    )

    init {
        require(acceleration >= 1L)
        stateFile.parentFile?.mkdirs()
        stateFile.setReadable(false, false)
        stateFile.setWritable(false, false)
        stateFile.setReadable(true, true)
        stateFile.setWritable(true, true)
    }

    @Synchronized
    fun snapshot(): Snapshot {
        val data = read()
        val now = simulatedNow()
        val active = data.pass.takeIf { it.isNotEmpty() && now < data.expirySimMs }
        val pendingExpress = data.pending.values.count { it == "express" }
        val expressRemaining = if (active == "express") (6 - data.expressUsed - pendingExpress).coerceAtLeast(0) else 0
        return Snapshot(
            creditsRemaining = data.credits,
            pass = active,
            passExpiresAtSimulatedMs = if (active == null) 0L else data.expirySimMs,
            simulatedNowMs = now,
            expressOperationsRemaining = expressRemaining,
            expiredPass = data.pass.takeIf { it.isNotEmpty() && now >= data.expirySimMs }
        )
    }

    /** Incomplete chooser/save reservations never consume a credit and are cleared on cold start. */
    @Synchronized
    fun releaseAllPending() {
        val data = read()
        if (data.pending.isNotEmpty()) {
            data.pending.clear()
            write(data)
        }
    }

    /** Restores only the fictitious gift-credit counter; keeps passes and operation history intact. */
    @Synchronized
    fun resetGiftCredits(): Snapshot {
        val data = read()
        data.credits = 3
        write(data)
        return snapshot()
    }

    /** Test-only local activation; Pass Express is 6 operations/24 simulated hours, Pro 30 days. */
    @Synchronized
    fun activatePass(pass: String): Snapshot {
        require(pass == "express" || pass == "pro")
        val data = read()
        val now = simulatedNow()
        data.pass = pass
        data.expirySimMs = now + if (pass == "express") 24L * HOUR_MS else 30L * DAY_MS
        data.expressUsed = 0
        write(data)
        return snapshot()
    }

    /** Reserves capacity but never debits. A success callback is required to consume an operation. */
    @Synchronized
    fun beginOperation(operationId: String): Reservation {
        require(operationId.matches(ID_PATTERN))
        val data = read()
        if (operationId in data.completed) return Reservation("already_completed")
        val existing = data.pending[operationId]
        if (existing != null) return Reservation("already_pending", existing)

        val now = simulatedNow()
        val active = data.pass.takeIf { it.isNotEmpty() && now < data.expirySimMs }
        val source = when (active) {
            "pro" -> "pro"
            "express" -> if (data.expressUsed + data.pending.values.count { it == "express" } < 6) "express" else null
            else -> null
        } ?: if (data.credits - data.pending.values.count { it == "gift" } > 0) "gift" else null

        if (source == null) return Reservation("no_credit")
        data.pending[operationId] = source
        write(data)
        return Reservation("reserved", source)
    }

    /** Idempotent completion. A canceled, failed, or unconfirmed operation is released at no cost. */
    @Synchronized
    fun finishOperation(operationId: String, success: Boolean): Boolean {
        val data = read()
        if (operationId in data.completed) return true
        val source = data.pending.remove(operationId) ?: return false
        if (success) {
            when (source) {
                "gift" -> data.credits = (data.credits - 1).coerceAtLeast(0)
                "express" -> data.expressUsed += 1
                "pro" -> Unit
                else -> return false
            }
            data.completed += operationId
            while (data.completed.size > MAX_COMPLETED_IDS) data.completed.remove(data.completed.first())
        }
        write(data)
        return success
    }

    private fun simulatedNow(): Long = wallClockMs() * acceleration

    private fun read(): Stored {
        if (!stateFile.isFile) return Stored()
        val props = Properties()
        runCatching { stateFile.inputStream().use { input -> props.load(input) } }
        val data = Stored(
            credits = props.getProperty("credits")?.toIntOrNull()?.coerceIn(0, 3) ?: 3,
            pass = props.getProperty("pass", "").takeIf { it == "express" || it == "pro" }.orEmpty(),
            expirySimMs = props.getProperty("expiry_sim_ms")?.toLongOrNull() ?: 0L,
            expressUsed = props.getProperty("express_used")?.toIntOrNull()?.coerceIn(0, 6) ?: 0
        )
        props.getProperty("pending", "").split(';').filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split(',', limit = 2)
            if (parts.size == 2 && parts[0].matches(ID_PATTERN) && parts[1] in setOf("gift", "express", "pro")) {
                data.pending[parts[0]] = parts[1]
            }
        }
        props.getProperty("completed", "").split(',').filter { it.matches(ID_PATTERN) }.takeLast(MAX_COMPLETED_IDS).forEach { data.completed.add(it) }
        return data
    }

    private fun write(data: Stored) {
        stateFile.parentFile?.mkdirs()
        val props = Properties().apply {
            setProperty("credits", data.credits.toString())
            setProperty("pass", data.pass)
            setProperty("expiry_sim_ms", data.expirySimMs.toString())
            setProperty("express_used", data.expressUsed.toString())
            setProperty("pending", data.pending.entries.joinToString(";") { "${it.key},${it.value}" })
            setProperty("completed", data.completed.joinToString(","))
        }
        val temp = File(stateFile.parentFile, "${stateFile.name}.tmp")
        temp.outputStream().use { props.store(it, "Local test simulation only; never sync to server") }
        if (!temp.renameTo(stateFile)) {
            temp.copyTo(stateFile, overwrite = true)
            temp.delete()
        }
        stateFile.setReadable(false, false)
        stateFile.setWritable(false, false)
        stateFile.setReadable(true, true)
        stateFile.setWritable(true, true)
    }

    companion object {
        private const val HOUR_MS = 60L * 60L * 1000L
        private const val DAY_MS = 24L * HOUR_MS
        private const val MAX_COMPLETED_IDS = 128
        private val ID_PATTERN = Regex("[A-Za-z0-9_-]{8,80}")
    }
}
