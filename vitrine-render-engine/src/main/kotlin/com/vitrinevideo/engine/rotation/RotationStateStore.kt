package com.vitrinevideo.engine.rotation

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.vitrinevideo.engine.audio.LegacyMusicSchemaMigration
import org.json.JSONArray
import java.io.File
import java.util.UUID

/** Durable selection returned by one target-scoped reservation. */
data class StoredRotationReservation(
    val reservationId: String,
    val targetTemplateId: String,
    val creationId: String,
    val requestId: String,
    val selectedId: String,
    val rotationSlot: Int,
    val catalogueVersion: String,
    val alreadyCommitted: Boolean
)

interface RotationStateStore : AutoCloseable {
    fun reserveMontage(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogueVersion: String,
        compatibilityFingerprint: String,
        profileIds: List<String>
    ): StoredRotationReservation

    fun reserveMusic(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogueVersion: String,
        eligibleFingerprint: String,
        trackKeys: List<String>
    ): StoredRotationReservation

    fun commit(
        targetTemplateId: String,
        creationId: String,
        rotationReservationId: String,
        montage: StoredRotationReservation,
        music: StoredRotationReservation,
        resultSha256: String,
        profileIds: List<String>,
        trackKeys: List<String>,
        fourValidatedTakeIds: List<String>
    )

    fun release(reservation: StoredRotationReservation)
    override fun close() {}
}

/**
 * SQLite state for both independent cursors. The two reservations and the delivery ledger
 * share one database transaction at commit, so a verified result cannot advance only one
 * cursor. Pending rows are keyed by targetTemplateId + creationId, never by requestId.
 */
class AndroidRotationStateStore(
    context: Context,
    dbFile: File
) : SQLiteOpenHelper(context, dbFile.absolutePath, null, DATABASE_VERSION), RotationStateStore {
    // Stable for the process, not for one helper instance: a retry may recreate the helper
    // while the same process still owns a pending reservation.
    private val ownerToken = PROCESS_OWNER_TOKEN

    override fun onCreate(db: SQLiteDatabase) = createTables(db)

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Existing singleton rotation tables are intentionally preserved. The target-scoped
        // tables are additive and the legacy music cursor is copied to the explicit legacy
        // namespace so opening this helper first cannot lose continuity.
        createTables(db)
        LegacyMusicSchemaMigration.migrate(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        createTables(db)
        LegacyMusicSchemaMigration.migrate(db)
    }

    private fun createTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vv_montage_rotation_state (
                target_template_id TEXT PRIMARY KEY,
                catalogue_version TEXT NOT NULL,
                compatibility_fingerprint TEXT NOT NULL,
                committed_index INTEGER NOT NULL,
                last_committed_creation_id TEXT,
                last_committed_profile_id TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vv_music_rotation_state (
                target_template_id TEXT PRIMARY KEY,
                catalogue_version TEXT NOT NULL,
                eligible_fingerprint TEXT NOT NULL,
                committed_index INTEGER NOT NULL,
                last_committed_creation_id TEXT,
                last_committed_track_key TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vv_montage_rotation_reservation (
                reservation_id TEXT PRIMARY KEY,
                target_template_id TEXT NOT NULL,
                creation_id TEXT NOT NULL,
                request_id TEXT NOT NULL,
                profile_id TEXT NOT NULL,
                rotation_slot INTEGER NOT NULL,
                catalogue_version TEXT NOT NULL,
                compatibility_fingerprint TEXT NOT NULL,
                owner TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                UNIQUE(target_template_id, creation_id)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vv_music_rotation_reservation (
                reservation_id TEXT PRIMARY KEY,
                target_template_id TEXT NOT NULL,
                creation_id TEXT NOT NULL,
                request_id TEXT NOT NULL,
                track_key TEXT NOT NULL,
                rotation_slot INTEGER NOT NULL,
                catalogue_version TEXT NOT NULL,
                eligible_fingerprint TEXT NOT NULL,
                owner TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                UNIQUE(target_template_id, creation_id)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS vv_rotation_delivery (
                target_template_id TEXT NOT NULL,
                creation_id TEXT NOT NULL,
                rotation_reservation_id TEXT NOT NULL UNIQUE,
                montage_reservation_id TEXT NOT NULL,
                music_reservation_id TEXT NOT NULL,
                montage_profile_id TEXT NOT NULL,
                music_track_key TEXT NOT NULL,
                four_validated_take_ids TEXT NOT NULL DEFAULT '[]',
                result_sha256 TEXT NOT NULL,
                committed_at INTEGER NOT NULL,
                PRIMARY KEY(target_template_id, creation_id)
            )
            """.trimIndent()
        )
        ensureDeliveryColumn(db)
    }

    private fun ensureDeliveryColumn(db: SQLiteDatabase) {
        val hasTakeIds = db.rawQuery("PRAGMA table_info(vv_rotation_delivery)", null).use { cursor ->
            var found = false
            while (cursor.moveToNext()) {
                if (cursor.getString(1) == "four_validated_take_ids") found = true
            }
            found
        }
        if (!hasTakeIds) {
            db.execSQL("ALTER TABLE vv_rotation_delivery ADD COLUMN four_validated_take_ids TEXT NOT NULL DEFAULT '[]'")
        }
    }

    @Synchronized
    override fun reserveMontage(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogueVersion: String,
        compatibilityFingerprint: String,
        profileIds: List<String>
    ): StoredRotationReservation = reserve(
        table = "vv_montage_rotation_reservation",
        stateTable = "vv_montage_rotation_state",
        targetTemplateId = targetTemplateId,
        creationId = creationId,
        requestId = requestId,
        catalogueVersion = catalogueVersion,
        fingerprint = compatibilityFingerprint,
        candidates = profileIds,
        selectedColumn = "profile_id",
        reservationKind = "montage"
    )

    @Synchronized
    override fun reserveMusic(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogueVersion: String,
        eligibleFingerprint: String,
        trackKeys: List<String>
    ): StoredRotationReservation = reserve(
        table = "vv_music_rotation_reservation",
        stateTable = "vv_music_rotation_state",
        targetTemplateId = targetTemplateId,
        creationId = creationId,
        requestId = requestId,
        catalogueVersion = catalogueVersion,
        fingerprint = eligibleFingerprint,
        candidates = trackKeys,
        selectedColumn = "track_key",
        reservationKind = "music"
    )

    private fun reserve(
        table: String,
        stateTable: String,
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogueVersion: String,
        fingerprint: String,
        candidates: List<String>,
        selectedColumn: String,
        reservationKind: String
    ): StoredRotationReservation {
        require(targetTemplateId.isNotBlank() && creationId.isNotBlank() && requestId.isNotBlank())
        require(candidates.isNotEmpty()) { "Aucun candidat de rotation $reservationKind pour $targetTemplateId" }
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            findDelivery(db, targetTemplateId, creationId)?.let { delivery ->
                val selected = if (reservationKind == "montage") delivery.montageProfileId else delivery.musicTrackKey
                val slot = candidates.indexOf(selected).takeIf { it >= 0 }?.plus(1) ?: 0
                val result = StoredRotationReservation(
                    reservationId = delivery.rotationReservationId,
                    targetTemplateId = targetTemplateId,
                    creationId = creationId,
                    requestId = requestId,
                    selectedId = selected,
                    rotationSlot = slot,
                    catalogueVersion = catalogueVersion,
                    alreadyCommitted = true
                )
                db.setTransactionSuccessful()
                return result
            }

            clearDeadPending(db, table, targetTemplateId, reservationKind)
            findPending(db, table, targetTemplateId, creationId, reservationKind)?.let { pending ->
                db.setTransactionSuccessful()
                return pending.copy(requestId = requestId)
            }
            // A live pending reservation for another creation owns this target cursor. Waiting
            // is safer than assigning two creations the same target-scoped slot.
            val busy = db.rawQuery(
                "SELECT creation_id, owner FROM $table WHERE target_template_id=? LIMIT 1",
                arrayOf(targetTemplateId)
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) to cursor.getString(1) else null }
            if (busy != null) {
                throw IllegalStateException(
                    "ROTATION_RESERVATION_BUSY: $targetTemplateId est réservé par ${busy.first} ($reservationKind)"
                )
            }

            val committedIndex = loadOrMigrateState(
                db, stateTable, targetTemplateId, catalogueVersion, fingerprint, candidates,
                reservationKind
            )
            val index = committedIndex.mod(candidates.size)
            val selected = candidates[index]
            val reservationId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            if (reservationKind == "montage") {
                db.execSQL(
                    "INSERT INTO $table(reservation_id,target_template_id,creation_id,request_id,profile_id,rotation_slot,catalogue_version,compatibility_fingerprint,owner,created_at) VALUES(?,?,?,?,?,?,?,?,?,?)",
                    arrayOf(reservationId, targetTemplateId, creationId, requestId, selected, index + 1, catalogueVersion, fingerprint, ownerToken, now)
                )
            } else {
                db.execSQL(
                    "INSERT INTO $table(reservation_id,target_template_id,creation_id,request_id,track_key,rotation_slot,catalogue_version,eligible_fingerprint,owner,created_at) VALUES(?,?,?,?,?,?,?,?,?,?)",
                    arrayOf(reservationId, targetTemplateId, creationId, requestId, selected, index + 1, catalogueVersion, fingerprint, ownerToken, now)
                )
            }
            db.setTransactionSuccessful()
            return StoredRotationReservation(
                reservationId, targetTemplateId, creationId, requestId, selected, index + 1,
                catalogueVersion, alreadyCommitted = false
            )
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    override fun commit(
        targetTemplateId: String,
        creationId: String,
        rotationReservationId: String,
        montage: StoredRotationReservation,
        music: StoredRotationReservation,
        resultSha256: String,
        profileIds: List<String>,
        trackKeys: List<String>,
        fourValidatedTakeIds: List<String>
    ) {
        require(montage.targetTemplateId == targetTemplateId && music.targetTemplateId == targetTemplateId)
        require(montage.creationId == creationId && music.creationId == creationId)
        require(profileIds.isNotEmpty() && trackKeys.isNotEmpty())
        require(fourValidatedTakeIds.size == 4 && fourValidatedTakeIds.distinct().size == 4)
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            findDelivery(db, targetTemplateId, creationId)?.let { existing ->
                require(existing.rotationReservationId == rotationReservationId) {
                    "Une autre réservation a déjà committé cette création"
                }
                db.setTransactionSuccessful()
                return
            }
            require(!montage.alreadyCommitted && !music.alreadyCommitted) { "Réservation déjà committée sans journal de livraison" }
            require(montage.reservationId != music.reservationId)
            require(montage.reservationId.isNotBlank() && music.reservationId.isNotBlank())
            require(montage.selectedId in profileIds && music.selectedId in trackKeys)
            require(rotationReservationId.isNotBlank())
            val montageRow = loadPendingForCommit(db, "vv_montage_rotation_reservation", montage.reservationId, targetTemplateId, creationId)
            val musicRow = loadPendingForCommit(db, "vv_music_rotation_reservation", music.reservationId, targetTemplateId, creationId)
            val montageNext = (profileIds.indexOf(montageRow.selectedId) + 1).mod(profileIds.size)
            val musicNext = (trackKeys.indexOf(musicRow.selectedId) + 1).mod(trackKeys.size)
            db.execSQL(
                "UPDATE vv_montage_rotation_state SET committed_index=?,last_committed_creation_id=?,last_committed_profile_id=? WHERE target_template_id=?",
                arrayOf(montageNext, creationId, montageRow.selectedId, targetTemplateId)
            )
            db.execSQL(
                "UPDATE vv_music_rotation_state SET committed_index=?,last_committed_creation_id=?,last_committed_track_key=? WHERE target_template_id=?",
                arrayOf(musicNext, creationId, musicRow.selectedId, targetTemplateId)
            )
            db.execSQL(
                "INSERT INTO vv_rotation_delivery(target_template_id,creation_id,rotation_reservation_id,montage_reservation_id,music_reservation_id,montage_profile_id,music_track_key,four_validated_take_ids,result_sha256,committed_at) VALUES(?,?,?,?,?,?,?,?,?,?)",
                arrayOf(
                    targetTemplateId,
                    creationId,
                    rotationReservationId,
                    montage.reservationId,
                    music.reservationId,
                    montageRow.selectedId,
                    musicRow.selectedId,
                    JSONArray(fourValidatedTakeIds).toString(),
                    resultSha256,
                    System.currentTimeMillis()
                )
            )
            db.delete("vv_montage_rotation_reservation", "reservation_id=?", arrayOf(montage.reservationId))
            db.delete("vv_music_rotation_reservation", "reservation_id=?", arrayOf(music.reservationId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    override fun release(reservation: StoredRotationReservation) {
        if (reservation.alreadyCommitted) return
        val db = writableDatabase
        val tables = listOf("vv_montage_rotation_reservation", "vv_music_rotation_reservation")
        tables.forEach { table ->
            db.delete(
                table,
                "reservation_id=? AND target_template_id=? AND creation_id=? AND owner=?",
                arrayOf(reservation.reservationId, reservation.targetTemplateId, reservation.creationId, ownerToken)
            )
        }
    }

    fun releaseMontage(reservation: StoredRotationReservation) {
        if (!reservation.alreadyCommitted) writableDatabase.delete(
            "vv_montage_rotation_reservation",
            "reservation_id=? AND target_template_id=? AND creation_id=? AND owner=?",
            arrayOf(reservation.reservationId, reservation.targetTemplateId, reservation.creationId, ownerToken)
        )
    }

    fun releaseMusic(reservation: StoredRotationReservation) {
        if (!reservation.alreadyCommitted) writableDatabase.delete(
            "vv_music_rotation_reservation",
            "reservation_id=? AND target_template_id=? AND creation_id=? AND owner=?",
            arrayOf(reservation.reservationId, reservation.targetTemplateId, reservation.creationId, ownerToken)
        )
    }

    private fun loadOrMigrateState(
        db: SQLiteDatabase,
        table: String,
        target: String,
        version: String,
        fingerprint: String,
        candidates: List<String>,
        kind: String
    ): Int {
        val row = db.rawQuery(
            "SELECT catalogue_version,${if (kind == "montage") "compatibility_fingerprint" else "eligible_fingerprint"},committed_index,${if (kind == "montage") "last_committed_profile_id" else "last_committed_track_key"} FROM $table WHERE target_template_id=?",
            arrayOf(target)
        ).use { c ->
            if (!c.moveToFirst()) null else arrayOf(c.getString(0), c.getString(1), c.getInt(2).toString(), c.getString(3))
        }
        if (row == null) {
            if (kind == "montage") db.execSQL(
                "INSERT INTO $table(target_template_id,catalogue_version,compatibility_fingerprint,committed_index,last_committed_creation_id,last_committed_profile_id) VALUES(?,?,?,?,?,?)",
                arrayOf(target, version, fingerprint, 0, null, null)
            ) else db.execSQL(
                "INSERT INTO $table(target_template_id,catalogue_version,eligible_fingerprint,committed_index,last_committed_creation_id,last_committed_track_key) VALUES(?,?,?,?,?,?)",
                arrayOf(target, version, fingerprint, 0, null, null)
            )
            return 0
        }
        val oldFingerprint = row[1]
        val oldIndex = row[2].toInt()
        if (oldFingerprint == fingerprint) return oldIndex
        val oldLast = row[3]
        val migratedIndex = candidates.indexOf(oldLast).takeIf { it >= 0 } ?: oldIndex.mod(candidates.size)
        if (kind == "montage") db.execSQL(
            "UPDATE $table SET catalogue_version=?,compatibility_fingerprint=?,committed_index=? WHERE target_template_id=?",
            arrayOf(version, fingerprint, migratedIndex, target)
        ) else db.execSQL(
            "UPDATE $table SET catalogue_version=?,eligible_fingerprint=?,committed_index=? WHERE target_template_id=?",
            arrayOf(version, fingerprint, migratedIndex, target)
        )
        return migratedIndex
    }

    private fun findPending(db: SQLiteDatabase, table: String, target: String, creation: String, kind: String): StoredRotationReservation? {
        val selectedColumn = if (kind == "montage") "profile_id" else "track_key"
        val query = "SELECT reservation_id,request_id,$selectedColumn,rotation_slot,catalogue_version,owner FROM $table WHERE target_template_id=? AND creation_id=? LIMIT 1"
        return db.rawQuery(query, arrayOf(target, creation)).use { c ->
            if (!c.moveToFirst()) null else {
                require(c.getString(5) == ownerToken) {
                    "La création $creation est déjà réservée par un autre processus"
                }
                StoredRotationReservation(
                    reservationId = c.getString(0), targetTemplateId = target, creationId = creation,
                    requestId = c.getString(1), selectedId = c.getString(2), rotationSlot = c.getInt(3),
                    catalogueVersion = c.getString(4), alreadyCommitted = false
                )
            }
        }
    }

    private fun clearDeadPending(db: SQLiteDatabase, table: String, target: String, kind: String) {
        val rows = db.rawQuery("SELECT reservation_id,owner FROM $table WHERE target_template_id=?", arrayOf(target))
        val dead = mutableListOf<String>()
        rows.use {
            while (it.moveToNext()) {
                val owner = it.getString(1)
                val pid = owner.substringBefore(':').toIntOrNull()
                if (pid == null || !File("/proc/$pid").exists()) dead += it.getString(0)
            }
        }
        dead.forEach { db.delete(table, "reservation_id=?", arrayOf(it)) }
    }

    private data class Delivery(
        val rotationReservationId: String,
        val montageProfileId: String,
        val musicTrackKey: String
    )

    private fun findDelivery(db: SQLiteDatabase, target: String, creation: String): Delivery? =
        db.rawQuery(
            "SELECT rotation_reservation_id,montage_profile_id,music_track_key FROM vv_rotation_delivery WHERE target_template_id=? AND creation_id=? LIMIT 1",
            arrayOf(target, creation)
        ).use { c -> if (c.moveToFirst()) Delivery(c.getString(0), c.getString(1), c.getString(2)) else null }

    private fun loadPendingForCommit(
        db: SQLiteDatabase,
        table: String,
        reservationId: String,
        target: String,
        creation: String
    ): StoredRotationReservation {
        val col = if (table.contains("montage")) "profile_id" else "track_key"
        return db.rawQuery(
            "SELECT reservation_id,request_id,$col,rotation_slot,catalogue_version FROM $table WHERE reservation_id=? AND target_template_id=? AND creation_id=? LIMIT 1",
            arrayOf(reservationId, target, creation)
        ).use { c ->
            require(c.moveToFirst()) { "Réservation de rotation absente: $reservationId" }
            StoredRotationReservation(c.getString(0), target, creation, c.getString(1), c.getString(2), c.getInt(3), c.getString(4), false)
        }
    }

    companion object {
        private const val DATABASE_VERSION = 3
        private val PROCESS_OWNER_TOKEN = "${android.os.Process.myPid()}:${UUID.randomUUID()}"
    }
}

private fun Int.mod(size: Int): Int {
    require(size > 0)
    val value = this % size
    return if (value < 0) value + size else value
}
