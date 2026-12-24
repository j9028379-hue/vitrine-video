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
        val pending: LinkedHashMap<String, String> = linkedMapOf(), // operation ID -> video ID
        val videoReservations: LinkedHashMap<String, String> = linkedMapOf(), // video ID -> gift/express/pro
        val unlockedVideos: LinkedHashSet<String> = linkedSetOf(),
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
        val pendingExpress = data.videoReservations.values.count { it == "express" }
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
        if (data.pending.isNotEmpty() || data.videoReservations.isNotEmpty()) {
            data.pending.clear()
            data.videoReservations.clear()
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

    /** TEST_ONLY: ends the simulated Pass now so the paid-Pass-ended screen can be checked without waiting. */
    @Synchronized
    fun expirePass(): Snapshot {
        val data = read()
        if (data.pass.isNotEmpty()) {
            data.expirySimMs = simulatedNow()
            write(data)
        }
        return snapshot()
    }

    /** Backward-compatible operation API; each operation is treated as its own video. */
    @Synchronized
    fun beginOperation(operationId: String): Reservation = beginOutput(operationId, operationId)

    /**
     * Reserves one output for a stable rendered-video ID. Save and share actions for the same
     * video share a single pending reservation; whichever is first confirmed successful unlocks
     * it and consumes at most one gift/Express operation. Further outputs are free forever.
     */
    @Synchronized
    fun beginOutput(operationId: String, videoId: String): Reservation {
        require(operationId.matches(ID_PATTERN))
        require(videoId.matches(ID_PATTERN))
        val data = read()
        if (operationId in data.completed) return Reservation("already_completed")
        val existing = data.pending[operationId]
        if (existing != null) return Reservation("already_pending", data.videoReservations[existing] ?: "free")

        if (videoId in data.unlockedVideos) {
            data.pending[operationId] = videoId
            write(data)
            return Reservation("reserved", "free")
        }
        data.videoReservations[videoId]?.let { source ->
            data.pending[operationId] = videoId
            write(data)
            return Reservation("reserved", source)
        }

        val now = simulatedNow()
        val active = data.pass.takeIf { it.isNotEmpty() && now < data.expirySimMs }
        val source = when (active) {
            "pro" -> "pro"
            "express" -> if (data.expressUsed + data.videoReservations.values.count { it == "express" } < 6) "express" else null
            else -> null
        } ?: if (data.credits - data.videoReservations.values.count { it == "gift" } > 0) "gift" else null

        if (source == null) return Reservation("no_credit")
        data.videoReservations[videoId] = source
        data.pending[operationId] = videoId
        write(data)
        return Reservation("reserved", source)
    }

    /**
     * Atomically accepts the first Share/Save action before opening a chooser or delivering
     * bytes. The videoId becomes unlocked immediately, so later actions are free and a
     * process death cannot debit twice. TEST_ONLY passes are tracked in the same ledger.
     */
    @Synchronized
    fun acceptOutput(operationId: String, videoId: String): Reservation {
        require(operationId.matches(ID_PATTERN))
        require(videoId.matches(ID_PATTERN))
        val data = read()
        if (operationId in data.completed) return Reservation("already_completed")
        if (videoId in data.unlockedVideos) {
            data.completed += operationId
            while (data.completed.size > MAX_COMPLETED_IDS) data.completed.remove(data.completed.first())
            write(data)
            return Reservation("accepted", "free")
        }
        val existing = data.pending[operationId]
        if (existing != null && existing != videoId) return Reservation("error")
        val source = data.videoReservations[videoId] ?: run {
            val now = simulatedNow()
            val active = data.pass.takeIf { it.isNotEmpty() && now < data.expirySimMs }
            when (active) {
                "pro" -> "pro"
                "express" -> if (data.expressUsed + data.videoReservations.values.count { it == "express" } < 6) "express" else null
                else -> null
            } ?: if (data.credits - data.videoReservations.values.count { it == "gift" } > 0) "gift" else null
                ?: return Reservation("no_credit")
        }
        when (source) {
            "gift" -> data.credits = (data.credits - 1).coerceAtLeast(0)
            "express" -> data.expressUsed += 1
            "pro", "free" -> Unit
            else -> return Reservation("error")
        }
        data.videoReservations.remove(videoId)
        data.pending.entries.removeIf { it.value == videoId }
        data.unlockedVideos += videoId
        data.completed += operationId
        while (data.completed.size > MAX_COMPLETED_IDS) data.completed.remove(data.completed.first())
        write(data)
        return Reservation("accepted", source)
    }

    /** Idempotent completion retained for delivery/result callbacks; it never debits again. */
    @Synchronized
    fun finishOperation(operationId: String, success: Boolean): Boolean {
        val data = read()
        if (operationId in data.completed) return true
        val videoId = data.pending.remove(operationId) ?: return false
        if (success) {
            if (videoId !in data.unlockedVideos) {
                when (data.videoReservations.remove(videoId)) {
                    "gift" -> data.credits = (data.credits - 1).coerceAtLeast(0)
                    "express" -> data.expressUsed += 1
                    "pro", "free", null -> Unit
                    else -> return false
                }
                data.unlockedVideos += videoId
            }
            data.completed += operationId
            while (data.completed.size > MAX_COMPLETED_IDS) data.completed.remove(data.completed.first())
        } else if (data.pending.values.none { it == videoId }) {
            data.videoReservations.remove(videoId)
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
            if (parts.size == 2 && parts[0].matches(ID_PATTERN) && parts[1].matches(ID_PATTERN)) {
                data.pending[parts[0]] = parts[1]
            }
        }
        props.getProperty("video_reservations", "").split(';').filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split(',', limit = 2)
            if (parts.size == 2 && parts[0].matches(ID_PATTERN) && parts[1] in setOf("gift", "express", "pro")) {
                data.videoReservations[parts[0]] = parts[1]
            }
        }
        props.getProperty("unlocked_videos", "").split(',').filter { it.matches(ID_PATTERN) }.forEach { data.unlockedVideos.add(it) }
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
            setProperty("video_reservations", data.videoReservations.entries.joinToString(";") { "${it.key},${it.value}" })
            setProperty("unlocked_videos", data.unlockedVideos.joinToString(","))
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
