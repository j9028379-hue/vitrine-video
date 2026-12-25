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
    val alreadyCommitted: Boolean,
    val verifiedResultSha256: String? = null,
    /** Unreadable songs passed over before [selectedId]. */
    val skippedIds: List<String> = emptyList()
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

    /** Durable result record written after PostRenderVerifier PASS and before cursor commit. */
    fun recordVerifiedResult(
        targetTemplateId: String,
        creationId: String,
        montageReservationId: String,
        musicReservationId: String,
        resultSha256: String
    )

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

    /** Moves a pending music reservation to the song really used, so the cursor resumes after it. */
    fun reassignMusic(
        reservation: StoredRotationReservation,
        trackKey: String,
        rotationSlot: Int,
        skippedKeys: List<String>
    ): StoredRotationReservation = reservation.copy(
        selectedId = trackKey, rotationSlot = rotationSlot, skippedIds = (reservation.skippedIds + skippedKeys).distinct()
    )

    /** Songs and montages already used by this template, and what comes next. */
    fun usage(targetTemplateId: String, profileIds: List<String>, trackKeys: List<String>): RotationUsage? = null

    override fun close()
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
                verified_result_sha256 TEXT,
                verified_at INTEGER,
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
                verified_result_sha256 TEXT,
                verified_at INTEGER,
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
        ensureReservationColumns(db, "vv_montage_rotation_reservation")
        ensureReservationColumns(db, "vv_music_rotation_reservation")
        ensureCycleColumns(db, "vv_montage_rotation_state")
        ensureCycleColumns(db, "vv_music_rotation_state")
    }

    private fun ensureReservationColumns(db: SQLiteDatabase, table: String) {
        val columns = db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            buildSet {
                while (cursor.moveToNext()) add(cursor.getString(1))
            }
        }
        if ("verified_result_sha256" !in columns) {
            db.execSQL("ALTER TABLE $table ADD COLUMN verified_result_sha256 TEXT")
        }
        if ("verified_at" !in columns) {
            db.execSQL("ALTER TABLE $table ADD COLUMN verified_at INTEGER")
        }
        if ("skipped_keys" !in columns) {
            db.execSQL("ALTER TABLE $table ADD COLUMN skipped_keys TEXT NOT NULL DEFAULT '[]'")
        }
    }

    /** Explicit memory of the current lap: its number, what was used and what was passed over. */
    private fun ensureCycleColumns(db: SQLiteDatabase, table: String) {
        val columns = db.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
            buildSet { while (cursor.moveToNext()) add(cursor.getString(1)) }
        }
        if ("cycle_number" !in columns) db.execSQL("ALTER TABLE $table ADD COLUMN cycle_number INTEGER NOT NULL DEFAULT 1")
        if ("used_ids" !in columns) db.execSQL("ALTER TABLE $table ADD COLUMN used_ids TEXT NOT NULL DEFAULT '[]'")
        if ("skipped_ids" !in columns) db.execSQL("ALTER TABLE $table ADD COLUMN skipped_ids TEXT NOT NULL DEFAULT '[]'")
    }

    private fun readCycle(db: SQLiteDatabase, table: String, target: String, items: List<String>): RotationCycle? =
        db.rawQuery(
            "SELECT cycle_number,used_ids,skipped_ids,committed_index FROM $table WHERE target_template_id=?",
            arrayOf(target)
        ).use { c ->
            if (!c.moveToFirst()) return@use null
            val stored = RotationCycle(c.getInt(0), ids(c.getString(1)), ids(c.getString(2)))
            // Rows written before the explicit memory only knew the next position.
            if (stored.used.isEmpty() && stored.skipped.isEmpty() && c.getInt(3) > 0) {
                stored.copy(used = items.take(c.getInt(3).mod(items.size)))
            } else stored
        }

    private fun writeCycle(db: SQLiteDatabase, table: String, target: String, cycle: RotationCycle, items: List<String>) =
        db.execSQL(
            "UPDATE $table SET cycle_number=?,used_ids=?,skipped_ids=?,committed_index=? WHERE target_template_id=?",
            arrayOf<Any>(
                cycle.number, JSONArray(cycle.used).toString(), JSONArray(cycle.skipped).toString(),
                items.indexOf(cycle.next(items)), target
            )
        )

    private fun ids(json: String?): List<String> =
        JSONArray(json ?: "[]").let { array -> (0 until array.length()).map { array.getString(it) } }

    @Synchronized
    override fun usage(targetTemplateId: String, profileIds: List<String>, trackKeys: List<String>): RotationUsage? {
        val db = readableDatabase
        val montage = readCycle(db, "vv_montage_rotation_state", targetTemplateId, profileIds) ?: return null
        val music = readCycle(db, "vv_music_rotation_state", targetTemplateId, trackKeys) ?: return null
        return RotationUsage(montage, montage.next(profileIds), music, music.next(trackKeys))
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

    @Synchronized
    override fun recordVerifiedResult(
        targetTemplateId: String,
        creationId: String,
        montageReservationId: String,
        musicReservationId: String,
        resultSha256: String
    ) {
        require(resultSha256.matches(Regex("[0-9a-fA-F]{64}"))) {
            "SHA-256 final invalide pour la preuve PostRenderVerifier"
        }
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            val now = System.currentTimeMillis()
            listOf(
                "vv_montage_rotation_reservation" to montageReservationId,
                "vv_music_rotation_reservation" to musicReservationId
            ).forEach { (table, reservationId) ->
                val existingVerifiedSha = db.rawQuery(
                    "SELECT owner,verified_result_sha256 FROM $table WHERE reservation_id=? AND target_template_id=? AND creation_id=? LIMIT 1",
                    arrayOf(reservationId, targetTemplateId, creationId)
                ).use { cursor ->
                    require(cursor.moveToFirst()) { "Réservation de rotation absente: $reservationId" }
                    require(cursor.getString(0) == ownerToken) {
                        "La réservation $reservationId n'appartient pas au processus courant"
                    }
                    cursor.getString(1)
                }
                require(existingVerifiedSha == null || existingVerifiedSha.equals(resultSha256, ignoreCase = true)) {
                    "Le résultat vérifié ne correspond pas à la preuve déjà enregistrée pour $reservationId"
                }
                db.execSQL(
                    "UPDATE $table SET verified_result_sha256=?,verified_at=? WHERE reservation_id=? AND target_template_id=? AND creation_id=?",
                    arrayOf(resultSha256.lowercase(), now, reservationId, targetTemplateId, creationId)
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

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
                    alreadyCommitted = true,
                    verifiedResultSha256 = delivery.resultSha256
                )
                db.setTransactionSuccessful()
                return result
            }

            // A retry for the same creation reclaims the durable row (if its previous owner
            // died) and keeps the selected slot/reservationId. Only an unrelated stale creation
            // may be garbage-collected to unblock the target cursor.
            findPending(db, table, targetTemplateId, creationId, requestId, reservationKind)?.let { pending ->
                db.setTransactionSuccessful()
                return pending
            }
            clearDeadPending(db, table, targetTemplateId, reservationKind)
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
                require(existing.resultSha256.equals(resultSha256, ignoreCase = true)) {
                    "Le retry fournit un résultat différent de la livraison déjà committée"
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
            require(montageRow.verifiedResultSha256.equals(resultSha256, ignoreCase = true) &&
                musicRow.verifiedResultSha256.equals(resultSha256, ignoreCase = true)) {
                "PostRenderVerifier PASS non enregistré durablement avant le commit de rotation"
            }
            val montageCycle = (readCycle(db, "vv_montage_rotation_state", targetTemplateId, profileIds) ?: RotationCycle())
                .afterVerifiedVideo(profileIds, montageRow.selectedId)
            val musicCycle = (readCycle(db, "vv_music_rotation_state", targetTemplateId, trackKeys) ?: RotationCycle())
                .afterVerifiedVideo(trackKeys, musicRow.selectedId, musicRow.skippedIds)
            writeCycle(db, "vv_montage_rotation_state", targetTemplateId, montageCycle, profileIds)
            writeCycle(db, "vv_music_rotation_state", targetTemplateId, musicCycle, trackKeys)
            db.execSQL(
                "UPDATE vv_montage_rotation_state SET last_committed_creation_id=?,last_committed_profile_id=? WHERE target_template_id=?",
                arrayOf(creationId, montageRow.selectedId, targetTemplateId)
            )
            db.execSQL(
                "UPDATE vv_music_rotation_state SET last_committed_creation_id=?,last_committed_track_key=? WHERE target_template_id=?",
                arrayOf(creationId, musicRow.selectedId, targetTemplateId)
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

    @Synchronized
    override fun reassignMusic(
        reservation: StoredRotationReservation,
        trackKey: String,
        rotationSlot: Int,
        skippedKeys: List<String>
    ): StoredRotationReservation {
        // A committed delivery is history: its stored song is never rewritten.
        if (reservation.alreadyCommitted) return reservation
        // Kept with the reservation: a retry after a crash still knows which songs are unreadable.
        val skipped = (reservation.skippedIds + skippedKeys).distinct()
        val values = android.content.ContentValues().apply {
            put("track_key", trackKey)
            put("skipped_keys", JSONArray(skipped).toString())
            put("rotation_slot", rotationSlot)
        }
        val updated = writableDatabase.update(
            "vv_music_rotation_reservation",
            values,
            "reservation_id=? AND target_template_id=? AND creation_id=? AND owner=?",
            arrayOf(reservation.reservationId, reservation.targetTemplateId, reservation.creationId, ownerToken)
        )
        check(updated == 1) { "Réservation musicale absente: ${reservation.reservationId}" }
        return reservation.copy(selectedId = trackKey, rotationSlot = rotationSlot, skippedIds = skipped)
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
        // The list changed: what was already used stays used, and the last item is not replayed.
        val cycle = (readCycle(db, table, target, candidates) ?: RotationCycle()).onNewList(candidates)
        val migratedIndex = candidates.indexOf(cycle.next(candidates))
        writeCycle(db, table, target, cycle, candidates)
        if (kind == "montage") db.execSQL(
            "UPDATE $table SET catalogue_version=?,compatibility_fingerprint=?,committed_index=? WHERE target_template_id=?",
            arrayOf(version, fingerprint, migratedIndex, target)
        ) else db.execSQL(
            "UPDATE $table SET catalogue_version=?,eligible_fingerprint=?,committed_index=? WHERE target_template_id=?",
            arrayOf(version, fingerprint, migratedIndex, target)
        )
        return migratedIndex
    }

    private fun findPending(
        db: SQLiteDatabase,
        table: String,
        target: String,
        creation: String,
        requestId: String,
        kind: String
    ): StoredRotationReservation? {
        val selectedColumn = if (kind == "montage") "profile_id" else "track_key"
        val query = "SELECT reservation_id,$selectedColumn,rotation_slot,catalogue_version,owner,verified_result_sha256,skipped_keys FROM $table WHERE target_template_id=? AND creation_id=? LIMIT 1"
        var owner: String? = null
        val pending = db.rawQuery(query, arrayOf(target, creation)).use { c ->
            if (!c.moveToFirst()) null else {
                owner = c.getString(4)
                StoredRotationReservation(
                    reservationId = c.getString(0), targetTemplateId = target, creationId = creation,
                    requestId = requestId, selectedId = c.getString(1), rotationSlot = c.getInt(2),
                    catalogueVersion = c.getString(3), alreadyCommitted = false,
                    verifiedResultSha256 = c.getString(5), skippedIds = ids(c.getString(6))
                )
            }
        } ?: return null
        if (owner != ownerToken) {
            val pid = owner?.substringBefore(':')?.toIntOrNull()
            require(pid == null || !File("/proc/$pid").exists()) {
                "La création $creation est déjà réservée par un autre processus"
            }
        }
        // A retry gets a fresh request id without changing its durable assignment.
        db.execSQL(
            "UPDATE $table SET request_id=?,owner=? WHERE reservation_id=? AND target_template_id=? AND creation_id=?",
            arrayOf(requestId, ownerToken, pending.reservationId, target, creation)
        )
        return pending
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
        val musicTrackKey: String,
        val resultSha256: String
    )

    private fun findDelivery(db: SQLiteDatabase, target: String, creation: String): Delivery? =
        db.rawQuery(
            "SELECT rotation_reservation_id,montage_profile_id,music_track_key,result_sha256 FROM vv_rotation_delivery WHERE target_template_id=? AND creation_id=? LIMIT 1",
            arrayOf(target, creation)
        ).use { c -> if (c.moveToFirst()) Delivery(c.getString(0), c.getString(1), c.getString(2), c.getString(3)) else null }

    private fun loadPendingForCommit(
        db: SQLiteDatabase,
        table: String,
        reservationId: String,
        target: String,
        creation: String
    ): StoredRotationReservation {
        val col = if (table.contains("montage")) "profile_id" else "track_key"
        return db.rawQuery(
            "SELECT reservation_id,request_id,$col,rotation_slot,catalogue_version,owner,verified_result_sha256,skipped_keys FROM $table WHERE reservation_id=? AND target_template_id=? AND creation_id=? LIMIT 1",
            arrayOf(reservationId, target, creation)
        ).use { c ->
            require(c.moveToFirst()) { "Réservation de rotation absente: $reservationId" }
            require(c.getString(5) == ownerToken) { "La réservation $reservationId appartient à un autre processus" }
            StoredRotationReservation(
                c.getString(0), target, creation, c.getString(1), c.getString(2), c.getInt(3), c.getString(4), false,
                c.getString(6), ids(c.getString(7))
            )
        }
    }

    companion object {
        private const val DATABASE_VERSION = 4
        private val PROCESS_OWNER_TOKEN = "${android.os.Process.myPid()}:${UUID.randomUUID()}"
    }
}

private fun Int.mod(size: Int): Int {
    require(size > 0)
    val value = this % size
    return if (value < 0) value + size else value
}
