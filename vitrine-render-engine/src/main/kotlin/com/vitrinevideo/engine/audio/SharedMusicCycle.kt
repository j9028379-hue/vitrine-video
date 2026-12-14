package com.vitrinevideo.engine.audio

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import java.io.File
import java.util.UUID

/** Shuffle-bag policy: every distinct song once per cycle, with no cycle-boundary repeat. */
object SharedMusicCycleAlgorithm {
    fun nextOrder(songNumbers: List<Int>, previous: Int?, shuffle: (List<Int>) -> List<Int> = { it.shuffled() }): List<Int> {
        val distinct = songNumbers.distinct()
        require(distinct.isNotEmpty() && distinct.size == songNumbers.size) { "Catalogue musical vide ou avec identifiants dupliqués" }
        val order = shuffle(distinct).toMutableList()
        require(order.size == distinct.size && order.toSet() == distinct.toSet()) { "Le mélange doit contenir chaque morceau exactement une fois" }
        if (order.size > 1 && previous != null && order.first() == previous) {
            val swapAt = order.indexOfFirst { it != previous }
            val first = order[0]
            order[0] = order[swapAt]
            order[swapAt] = first
        }
        return order
    }
}

data class SharedMusicReservation(val trackNumber: Int, val alreadyCommitted: Boolean)

/** Own SQLite tables, separate from and non-destructive to all legacy template rotation rows. */
class SharedMusicRotationStore(context: Context, dbFile: File) :
    SQLiteOpenHelper(context, dbFile.absolutePath, null, 1) {

    companion object {
        private val ownerToken: String = "${android.os.Process.myPid()}:${UUID.randomUUID()}"
    }

    override fun onCreate(db: SQLiteDatabase) = createTables(db)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    override fun onOpen(db: SQLiteDatabase) { super.onOpen(db); createTables(db) }

    private fun createTables(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS global_music_state (singleton INTEGER PRIMARY KEY CHECK(singleton=1), catalog_hash TEXT NOT NULL, cycle_order TEXT NOT NULL, cursor INTEGER NOT NULL, last_track INTEGER)")
        db.execSQL("CREATE TABLE IF NOT EXISTS global_music_reservation (singleton INTEGER PRIMARY KEY CHECK(singleton=1), run_id TEXT NOT NULL, track INTEGER NOT NULL, owner TEXT NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS global_music_deliveries (run_id TEXT PRIMARY KEY, track INTEGER NOT NULL, delivered_at INTEGER NOT NULL)")
    }

    /** Serializes competing renders; a process restart invalidates only its abandoned in-flight reservation. */
    @Synchronized
    fun reserve(runId: String, catalogHash: String, songNumbers: List<Int>): SharedMusicReservation {
        require(runId.isNotBlank())
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.rawQuery("SELECT track FROM global_music_deliveries WHERE run_id=?", arrayOf(runId)).use {
                if (it.moveToFirst()) {
                    val result = SharedMusicReservation(it.getInt(0), alreadyCommitted = true)
                    db.setTransactionSuccessful(); return result
                }
            }
            db.rawQuery("SELECT run_id, track, owner FROM global_music_reservation WHERE singleton=1", null).use {
                if (it.moveToFirst()) {
                    if (it.getString(0) == runId && it.getString(2) == ownerToken) {
                        val result = SharedMusicReservation(it.getInt(1), alreadyCommitted = false)
                        db.setTransactionSuccessful(); return result
                    }
                    val owner = it.getString(2)
                    val ownerPid = owner.substringBefore(':').toIntOrNull()
                    val ownerAlive = ownerPid != null && File("/proc/$ownerPid").exists()
                    if (ownerAlive) {
                        throw IllegalStateException("Un autre montage utilise déjà le cycle musical partagé; réessaie quand il est terminé.")
                    }
                    // The reservation survives crashes; reclaim it only after its owning process exits.
                    db.delete("global_music_reservation", "singleton=1", null)
                }
            }
            var order: List<Int> = emptyList()
            var cursor = 0
            var last: Int? = null
            var storedHash = ""
            db.rawQuery("SELECT catalog_hash, cycle_order, cursor, last_track FROM global_music_state WHERE singleton=1", null).use {
                if (it.moveToFirst()) {
                    storedHash = it.getString(0)
                    val parsed = JSONArray(it.getString(1))
                    order = (0 until parsed.length()).map(parsed::getInt)
                    cursor = it.getInt(2)
                    last = if (it.isNull(3)) null else it.getInt(3)
                }
            }
            val currentOrder = if (storedHash != catalogHash || order.toSet() != songNumbers.toSet()) {
                SharedMusicCycleAlgorithm.nextOrder(songNumbers, last)
            } else if (cursor >= order.size) {
                SharedMusicCycleAlgorithm.nextOrder(songNumbers, last)
            } else order
            val currentCursor = if (currentOrder !== order) 0 else cursor
            if (storedHash != catalogHash || currentOrder !== order) {
                db.execSQL("INSERT OR REPLACE INTO global_music_state(singleton,catalog_hash,cycle_order,cursor,last_track) VALUES(1,?,?,?,?)",
                    arrayOf(catalogHash, JSONArray(currentOrder).toString(), 0, last))
            }
            val chosen = currentOrder[currentCursor]
            db.execSQL("INSERT INTO global_music_reservation(singleton,run_id,track,owner) VALUES(1,?,?,?)", arrayOf(runId, chosen, ownerToken))
            db.setTransactionSuccessful()
            return SharedMusicReservation(chosen, alreadyCommitted = false)
        } finally { db.endTransaction() }
    }

    @Synchronized
    fun commit(runId: String, catalogHash: String, songNumbers: List<Int>, trackNumber: Int) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.rawQuery("SELECT track FROM global_music_deliveries WHERE run_id=?", arrayOf(runId)).use {
                if (it.moveToFirst()) {
                    require(it.getInt(0) == trackNumber) { "Ce travail a déjà été validé avec une autre piste musicale" }
                    db.setTransactionSuccessful(); return
                }
            }
            db.rawQuery("SELECT track,owner FROM global_music_reservation WHERE singleton=1 AND run_id=?", arrayOf(runId)).use {
                require(it.moveToFirst()) { "Réservation musicale absente pour ce rendu" }
                require(it.getInt(0) == trackNumber && it.getString(1) == ownerToken) { "Réservation musicale incohérente" }
            }
            var order: List<Int> = emptyList()
            var cursor = 0
            db.rawQuery("SELECT cycle_order,cursor,last_track,catalog_hash FROM global_music_state WHERE singleton=1", null).use {
                require(it.moveToFirst() && it.getString(3) == catalogHash) { "État du cycle musical absent ou périmé" }
                val array = JSONArray(it.getString(0)); order = (0 until array.length()).map(array::getInt)
                cursor = it.getInt(1)
            }
            require(cursor in order.indices && order[cursor] == trackNumber && trackNumber in songNumbers) { "L'ordre du cycle musical a changé pendant le rendu" }
            db.execSQL("INSERT INTO global_music_deliveries(run_id,track,delivered_at) VALUES(?,?,?)", arrayOf(runId,trackNumber,System.currentTimeMillis()))
            db.execSQL("UPDATE global_music_state SET cursor=?,last_track=? WHERE singleton=1", arrayOf(cursor + 1,trackNumber))
            db.delete("global_music_reservation", "singleton=1 AND run_id=?", arrayOf(runId))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    @Synchronized
    fun release(runId: String) {
        writableDatabase.delete("global_music_reservation", "singleton=1 AND run_id=? AND owner=?", arrayOf(runId, ownerToken))
    }

    fun history(): List<Int> = writableDatabase.rawQuery("SELECT track FROM global_music_deliveries ORDER BY delivered_at, rowid", null).use {
        buildList { while (it.moveToNext()) add(it.getInt(0)) }
    }
}
