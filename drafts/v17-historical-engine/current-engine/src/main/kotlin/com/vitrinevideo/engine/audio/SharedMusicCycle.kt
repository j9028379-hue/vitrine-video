package com.vitrinevideo.engine.audio

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import java.io.File
import java.util.UUID

/** Stable 1 -> 2 -> ... -> N order, persisted and advanced only on verified delivery. */
object SharedMusicCycleAlgorithm {
    fun nextOrder(songNumbers: List<Int>, previous: Int?): List<Int> {
        require(songNumbers.isNotEmpty() && songNumbers.distinct().size == songNumbers.size) {
            "Catalogue musical vide ou avec identifiants dupliqués"
        }
        require(songNumbers == (1..songNumbers.size).toList()) {
            "Le cycle partagé exige les numéros stables contigus 1..N"
        }
        val order = songNumbers.toList()
        return if (order.size > 1 && previous == order.first()) order.drop(1) + order.first() else order
    }
}

/**
 * One additive migration shared by the legacy store and the universal rotation store. The old
 * singleton rows remain untouched; they are copied under the explicit legacy target namespace
 * so a process that opens the database through either helper cannot silently lose its cursor.
 */
object LegacyMusicSchemaMigration {
    fun migrate(db: SQLiteDatabase) {
        if (!hasTable(db, "global_music_state")) return
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_state (target_template_id TEXT PRIMARY KEY, catalog_hash TEXT NOT NULL, cycle_order TEXT NOT NULL, cursor INTEGER NOT NULL, last_track INTEGER)")
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_reservation (reservation_id TEXT PRIMARY KEY, target_template_id TEXT NOT NULL, creation_id TEXT NOT NULL, request_id TEXT NOT NULL, track INTEGER NOT NULL, owner TEXT NOT NULL, UNIQUE(target_template_id, creation_id))")
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_delivery (target_template_id TEXT NOT NULL, creation_id TEXT NOT NULL, reservation_id TEXT NOT NULL UNIQUE, track INTEGER NOT NULL, delivered_at INTEGER NOT NULL, PRIMARY KEY(target_template_id, creation_id))")
        db.execSQL(
            """
            INSERT OR IGNORE INTO vv_legacy_music_state(target_template_id,catalog_hash,cycle_order,cursor,last_track)
            SELECT '__legacy__',catalog_hash,cycle_order,cursor,last_track
            FROM global_music_state WHERE singleton=1
            """.trimIndent()
        )
        if (hasTable(db, "global_music_reservation")) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO vv_legacy_music_reservation(reservation_id,target_template_id,creation_id,request_id,track,owner)
                SELECT 'legacy-reservation:' || run_id,'__legacy__',run_id,run_id,track,owner
                FROM global_music_reservation WHERE singleton=1
                """.trimIndent()
            )
        }
        if (hasTable(db, "global_music_deliveries")) {
            db.execSQL(
                """
                INSERT OR IGNORE INTO vv_legacy_music_delivery(target_template_id,creation_id,reservation_id,track,delivered_at)
                SELECT '__legacy__',run_id,'legacy-delivery:' || run_id,track,delivered_at
                FROM global_music_deliveries
                """.trimIndent()
            )
            db.execSQL(
                """
                DELETE FROM vv_legacy_music_reservation
                WHERE target_template_id='__legacy__'
                  AND creation_id IN (
                      SELECT creation_id FROM vv_legacy_music_delivery WHERE target_template_id='__legacy__'
                  )
                """.trimIndent()
            )
        }
    }

    private fun hasTable(db: SQLiteDatabase, name: String): Boolean =
        db.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
            arrayOf(name)
        ).use { it.moveToFirst() }
}

data class SharedMusicReservation(
    val trackNumber: Int,
    val alreadyCommitted: Boolean,
    val reservationId: String = ""
)

/**
 * Legacy fallback store retained for raw RenderRequest callers. Unlike the former singleton
 * tables, every state row is keyed by targetTemplateId and every delivery is keyed by
 * targetTemplateId + creationId. Package renders use the stricter combined coordinator.
 */
class SharedMusicRotationStore(context: Context, dbFile: File) :
    SQLiteOpenHelper(context, dbFile.absolutePath, null, DATABASE_VERSION) {
    // Retries can recreate SQLiteOpenHelper inside the same process. Ownership therefore
    // remains process-scoped; a dead PID is reclaimed explicitly by clearDeadReservation.
    private val ownerToken = PROCESS_OWNER_TOKEN

    override fun onCreate(db: SQLiteDatabase) = createTables(db)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        createTables(db)
        LegacyMusicSchemaMigration.migrate(db)
    }
    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        createTables(db)
        LegacyMusicSchemaMigration.migrate(db)
    }

    private fun createTables(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_state (target_template_id TEXT PRIMARY KEY, catalog_hash TEXT NOT NULL, cycle_order TEXT NOT NULL, cursor INTEGER NOT NULL, last_track INTEGER)")
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_reservation (reservation_id TEXT PRIMARY KEY, target_template_id TEXT NOT NULL, creation_id TEXT NOT NULL, request_id TEXT NOT NULL, track INTEGER NOT NULL, owner TEXT NOT NULL, UNIQUE(target_template_id, creation_id))")
        db.execSQL("CREATE TABLE IF NOT EXISTS vv_legacy_music_delivery (target_template_id TEXT NOT NULL, creation_id TEXT NOT NULL, reservation_id TEXT NOT NULL UNIQUE, track INTEGER NOT NULL, delivered_at INTEGER NOT NULL, PRIMARY KEY(target_template_id, creation_id))")
    }

    /** Backward-compatible entry point for old engine callers. */
    @Synchronized
    fun reserve(runId: String, catalogHash: String, songNumbers: List<Int>): SharedMusicReservation =
        reserve("__legacy__", runId, runId, catalogHash, songNumbers)

    @Synchronized
    fun reserve(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogHash: String,
        songNumbers: List<Int>
    ): SharedMusicReservation {
        require(targetTemplateId.isNotBlank() && creationId.isNotBlank() && requestId.isNotBlank())
        require(songNumbers.isNotEmpty() && songNumbers.distinct().size == songNumbers.size)
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            db.rawQuery("SELECT reservation_id,track FROM vv_legacy_music_delivery WHERE target_template_id=? AND creation_id=?", arrayOf(targetTemplateId, creationId)).use {
                if (it.moveToFirst()) {
                    val result = SharedMusicReservation(it.getInt(1), true, it.getString(0))
                    db.setTransactionSuccessful(); return result
                }
            }
            clearDeadReservation(db, targetTemplateId)
            db.rawQuery("SELECT reservation_id,track,owner FROM vv_legacy_music_reservation WHERE target_template_id=? AND creation_id=?", arrayOf(targetTemplateId, creationId)).use {
                if (it.moveToFirst()) {
                    require(it.getString(2) == ownerToken) {
                        "La création $creationId est déjà réservée par un autre processus"
                    }
                    val result = SharedMusicReservation(it.getInt(1), false, it.getString(0))
                    db.setTransactionSuccessful(); return result
                }
            }
            db.rawQuery("SELECT creation_id,owner FROM vv_legacy_music_reservation WHERE target_template_id=? LIMIT 1", arrayOf(targetTemplateId)).use {
                if (it.moveToFirst()) {
                    throw IllegalStateException("Un autre montage utilise déjà le cycle musical de $targetTemplateId")
                }
            }

            val state = db.rawQuery(
                "SELECT catalog_hash,cycle_order,cursor,last_track FROM vv_legacy_music_state WHERE target_template_id=?",
                arrayOf(targetTemplateId)
            ).use { c ->
                if (!c.moveToFirst()) null else State(
                    c.getString(0),
                    JSONArray(c.getString(1)).let { arr -> (0 until arr.length()).map(arr::getInt) },
                    c.getInt(2),
                    if (c.isNull(3)) null else c.getInt(3)
                )
            }
            val validState = state != null && state.catalogHash == catalogHash && state.order == songNumbers
            val order = if (validState) state!!.order else SharedMusicCycleAlgorithm.nextOrder(songNumbers, state?.lastTrack)
            val cursor = if (validState) state!!.cursor.mod(order.size) else 0
            if (!validState) {
                db.execSQL(
                    "INSERT OR REPLACE INTO vv_legacy_music_state(target_template_id,catalog_hash,cycle_order,cursor,last_track) VALUES(?,?,?,?,?)",
                    arrayOf(targetTemplateId, catalogHash, JSONArray(order).toString(), cursor, state?.lastTrack)
                )
            }
            val reservationId = UUID.randomUUID().toString()
            db.execSQL(
                "INSERT INTO vv_legacy_music_reservation(reservation_id,target_template_id,creation_id,request_id,track,owner) VALUES(?,?,?,?,?,?)",
                arrayOf(reservationId, targetTemplateId, creationId, requestId, order[cursor], ownerToken)
            )
            db.setTransactionSuccessful()
            return SharedMusicReservation(order[cursor], false, reservationId)
        } finally { db.endTransaction() }
    }

    @Synchronized
    fun commit(runId: String, catalogHash: String, songNumbers: List<Int>, trackNumber: Int) =
        commit("__legacy__", runId, runId, catalogHash, songNumbers, trackNumber)

    @Synchronized
    fun commit(
        targetTemplateId: String,
        creationId: String,
        requestId: String,
        catalogHash: String,
        songNumbers: List<Int>,
        trackNumber: Int
    ) {
        val db = writableDatabase
        db.beginTransactionNonExclusive()
        try {
            db.rawQuery("SELECT track FROM vv_legacy_music_delivery WHERE target_template_id=? AND creation_id=?", arrayOf(targetTemplateId, creationId)).use {
                if (it.moveToFirst()) {
                    require(it.getInt(0) == trackNumber) { "Ce travail a déjà été validé avec une autre piste musicale" }
                    db.setTransactionSuccessful(); return
                }
            }
            val row = db.rawQuery(
                "SELECT reservation_id,track,owner FROM vv_legacy_music_reservation WHERE target_template_id=? AND creation_id=?",
                arrayOf(targetTemplateId, creationId)
            ).use { c ->
                require(c.moveToFirst()) { "Réservation musicale absente pour ce rendu" }
                Triple(c.getString(0), c.getInt(1), c.getString(2))
            }
            require(row.second == trackNumber && row.third == ownerToken) { "Réservation musicale incohérente" }
            val state = db.rawQuery(
                "SELECT cycle_order,cursor,catalog_hash FROM vv_legacy_music_state WHERE target_template_id=?",
                arrayOf(targetTemplateId)
            ).use { c ->
                require(c.moveToFirst() && c.getString(2) == catalogHash) { "État du cycle musical absent ou périmé" }
                State(c.getString(2), JSONArray(c.getString(0)).let { a -> (0 until a.length()).map(a::getInt) }, c.getInt(1), null)
            }
            require(trackNumber in songNumbers && state.cursor in state.order.indices && state.order[state.cursor] == trackNumber) {
                "L'ordre du cycle musical a changé pendant le rendu"
            }
            db.execSQL(
                "INSERT INTO vv_legacy_music_delivery(target_template_id,creation_id,reservation_id,track,delivered_at) VALUES(?,?,?,?,?)",
                arrayOf(targetTemplateId, creationId, row.first, trackNumber, System.currentTimeMillis())
            )
            db.execSQL(
                "UPDATE vv_legacy_music_state SET cursor=?,last_track=? WHERE target_template_id=?",
                arrayOf((state.cursor + 1).mod(state.order.size), trackNumber, targetTemplateId)
            )
            db.delete("vv_legacy_music_reservation", "reservation_id=?", arrayOf(row.first))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    @Synchronized
    fun release(runId: String) {
        writableDatabase.delete("vv_legacy_music_reservation", "creation_id=? AND owner=?", arrayOf(runId, ownerToken))
    }

    @Synchronized
    fun release(targetTemplateId: String, creationId: String) {
        writableDatabase.delete(
            "vv_legacy_music_reservation",
            "target_template_id=? AND creation_id=? AND owner=?",
            arrayOf(targetTemplateId, creationId, ownerToken)
        )
    }

    fun history(targetTemplateId: String = "__legacy__"): List<Int> = writableDatabase.rawQuery(
        "SELECT track FROM vv_legacy_music_delivery WHERE target_template_id=? ORDER BY delivered_at, rowid",
        arrayOf(targetTemplateId)
    ).use { buildList { while (it.moveToNext()) add(it.getInt(0)) } }

    private fun clearDeadReservation(db: SQLiteDatabase, target: String) {
        val dead = mutableListOf<String>()
        db.rawQuery("SELECT reservation_id,owner FROM vv_legacy_music_reservation WHERE target_template_id=?", arrayOf(target)).use {
            while (it.moveToNext()) {
                val pid = it.getString(1).substringBefore(':').toIntOrNull()
                if (pid == null || !File("/proc/$pid").exists()) dead += it.getString(0)
            }
        }
        dead.forEach { db.delete("vv_legacy_music_reservation", "reservation_id=?", arrayOf(it)) }
    }

    private data class State(val catalogHash: String, val order: List<Int>, val cursor: Int, val lastTrack: Int?)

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
