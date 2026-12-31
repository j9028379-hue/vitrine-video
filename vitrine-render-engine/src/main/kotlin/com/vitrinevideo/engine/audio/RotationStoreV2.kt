package com.vitrinevideo.engine.audio

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * Registre transactionnel de la rotation globale (schéma v2, additif).
 *
 * [AndroidSqliteRotationStore] reste l'unique propriétaire de l'ouverture et
 * de la migration de la base `vitrine_music_rotation.db` ; ce fichier ne fait
 * qu'exploiter le schéma migré, dans la même base, sans jamais toucher à la
 * table historique `livraisons` (lue/écrite uniquement pour journaliser la
 * livraison musicale globale, en plus des tables dédiées).
 *
 * Invariants garantis ici :
 * - un échec ne valide jamais une rotation (aucune écriture de succès) ;
 * - [validateAtomically] valide les deux compteurs (JSON + musique) et la
 *   livraison dans UNE transaction, après MP4 vérifié ;
 * - rejouer la même production ne progresse jamais deux fois (idempotence) ;
 * - les tentatives musicales échouées sont journalisées dans `tentatives`,
 *   une table distincte des livraisons : elles ne comptent jamais comme succès.
 */
data class ProductionRow(
    val productionId: String,
    val creationId: String,
    val groupe: String,
    val departId: String,
    val departProfil: String,
    val cibleId: String,
    val cibleVersion: String,
    val profilCode: String,
    val statutValidation: String,
    val rulesetVersion: String,
    val profileHash: String,
    val planHash: String,
    val captureSha256s: String,
    val musiqueKey: String,
    val musiqueSha256: String,
    val sessionId: String,
    val etat: String,
    val horodatage: Long
)

/** Machine d'états déterministe d'une production de rotation (§12.3 de la mission). */
object ProductionStateMachine {
    val ALLOWED: Map<String, Set<String>> = mapOf(
        "CREEE" to setOf("CHOIX_JSON_GELE", "FAILED_PRESERVED"),
        "CHOIX_JSON_GELE" to setOf("RECHERCHE_MUSIQUE", "FAILED_PRESERVED"),
        "RECHERCHE_MUSIQUE" to setOf("MUSIQUE_VERIFIEE", "FAILED_PRESERVED"),
        "MUSIQUE_VERIFIEE" to setOf("RENDU_EN_COURS", "MP4_VERIFIE", "FAILED_PRESERVED"),
        "RENDU_EN_COURS" to setOf("MP4_VERIFIE", "FAILED_PRESERVED"),
        "MP4_VERIFIE" to setOf("ROTATIONS_VALIDEES", "FAILED_PRESERVED"),
        "ROTATIONS_VALIDEES" to setOf("PUBLIEE"),
        "FAILED_PRESERVED" to setOf("CHOIX_JSON_GELE", "RECHERCHE_MUSIQUE"),
        "PUBLIEE" to emptySet()
    )

    fun canTransition(from: String, to: String): Boolean = ALLOWED[from]?.contains(to) == true

    val TERMINAL_SUCCESS: Set<String> = setOf("ROTATIONS_VALIDEES", "PUBLIEE")
}

/**
 * Interface du registre, pour permettre des fakes déterministes en tests JVM
 * (l'implémentation SQLite réelle est [RotationStoreV2]).
 */
interface RotationLedger {
    fun createProduction(row: ProductionRow)
    fun getProduction(productionId: String): ProductionRow?
    fun findOpenProductionByCreation(creationId: String): ProductionRow?
    fun updateProductionState(productionId: String, newState: String): Boolean
    fun attachCaptureHashes(productionId: String, hashesCsv: String)
    fun setProductionMusic(productionId: String, musiqueKey: String, musiqueSha256: String)
    fun insertRotationChoice(groupe: String, departId: String, type: String, productionId: String, position: Int)
    fun updateRotationPosition(groupe: String, departId: String, type: String, productionId: String, position: Int)
    fun lastValidatedPosition(groupe: String, departId: String, type: String): Int?
    fun lastValidatedMusicKey(groupe: String, departId: String): String?
    fun markRotationsFailed(productionId: String)
    /**
     * Valide atomiquement JSON + musique + livraison après MP4 vérifié.
     * @return true si la validation vient d'être appliquée, false si la
     * production était déjà validée (rejeu idempotent, aucune double progression).
     */
    fun validateAtomically(productionId: String, musicProfileId: String, musicIndex: Int): Boolean
    fun logTentative(productionId: String, pisteKey: String, etape: String, resultat: String, code: String)
    fun failedMusicKeys(productionId: String): Set<String>
    fun quarantinedKeys(): Set<String>
    fun quarantine(pisteKey: String, raison: String, etape: String)
    fun rehabilitate(pisteKey: String, horodatage: Long)
    fun touchQuarantineVerification(pisteKey: String, horodatage: Long)
}

class RotationStoreV2(
    private val helper: AndroidSqliteRotationStore
) : RotationLedger {

    constructor(context: Context, dbFile: File) : this(AndroidSqliteRotationStore(context, dbFile))

    companion object {
        /** DDL additif du schéma v2 (même base que `livraisons`, jamais destructif). */
        val TABLE_DDL: List<String> = listOf(
            """
            CREATE TABLE IF NOT EXISTS productions (
                production_id TEXT PRIMARY KEY,
                creation_id TEXT NOT NULL,
                groupe TEXT NOT NULL,
                depart_id TEXT NOT NULL,
                depart_profil TEXT NOT NULL,
                cible_id TEXT NOT NULL,
                cible_version TEXT NOT NULL,
                profil_code TEXT NOT NULL,
                statut_validation TEXT NOT NULL,
                ruleset_version TEXT NOT NULL,
                profile_hash TEXT NOT NULL,
                plan_hash TEXT NOT NULL,
                capture_sha256s TEXT NOT NULL DEFAULT '',
                musique_key TEXT NOT NULL DEFAULT '',
                musique_sha256 TEXT NOT NULL DEFAULT '',
                session_id TEXT NOT NULL DEFAULT '',
                etat TEXT NOT NULL,
                horodatage INTEGER NOT NULL
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS rotations (
                seq INTEGER PRIMARY KEY AUTOINCREMENT,
                groupe TEXT NOT NULL,
                depart_id TEXT NOT NULL,
                type TEXT NOT NULL,
                production_id TEXT NOT NULL,
                position INTEGER NOT NULL,
                statut TEXT NOT NULL,
                horodatage INTEGER NOT NULL,
                UNIQUE(groupe, depart_id, type, production_id)
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS tentatives (
                seq INTEGER PRIMARY KEY AUTOINCREMENT,
                production_id TEXT NOT NULL,
                piste_key TEXT NOT NULL,
                etape TEXT NOT NULL,
                resultat TEXT NOT NULL,
                code TEXT NOT NULL,
                horodatage INTEGER NOT NULL
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS quarantaine (
                piste_key TEXT PRIMARY KEY,
                raison TEXT NOT NULL,
                etape TEXT NOT NULL,
                depuis INTEGER NOT NULL,
                derniere_verification INTEGER NOT NULL DEFAULT 0,
                statut TEXT NOT NULL,
                rehabilitee_le INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        fun createTables(db: SQLiteDatabase) {
            for (ddl in TABLE_DDL) db.execSQL(ddl)
        }

        /** Index du prochain candidat dans un cycle, à partir du dernier validé (null = premier). */
        fun nextPosition(lastValidated: Int?, cycleSize: Int): Int {
            require(cycleSize > 0) { "Cycle vide" }
            if (lastValidated == null) return 0
            return (lastValidated + 1).mod(cycleSize)
        }
    }

    private fun db(): SQLiteDatabase = helper.openWritableDatabase()

    override fun createProduction(row: ProductionRow) {
        db().execSQL(
            "INSERT INTO productions(production_id, creation_id, groupe, depart_id, depart_profil, " +
                "cible_id, cible_version, profil_code, statut_validation, ruleset_version, profile_hash, " +
                "plan_hash, capture_sha256s, musique_key, musique_sha256, session_id, etat, horodatage) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
            arrayOf<Any>(
                row.productionId, row.creationId, row.groupe, row.departId, row.departProfil,
                row.cibleId, row.cibleVersion, row.profilCode, row.statutValidation, row.rulesetVersion,
                row.profileHash, row.planHash, row.captureSha256s, row.musiqueKey, row.musiqueSha256,
                row.sessionId, row.etat, row.horodatage
            )
        )
    }

    override fun getProduction(productionId: String): ProductionRow? {
        db().rawQuery(
            "SELECT production_id, creation_id, groupe, depart_id, depart_profil, cible_id, cible_version, " +
                "profil_code, statut_validation, ruleset_version, profile_hash, plan_hash, capture_sha256s, " +
                "musique_key, musique_sha256, session_id, etat, horodatage FROM productions WHERE production_id = ? LIMIT 1",
            arrayOf(productionId)
        ).use { c -> return if (c.moveToFirst()) rowFromCursor(c) else null }
    }

    override fun findOpenProductionByCreation(creationId: String): ProductionRow? {
        db().rawQuery(
            "SELECT production_id, creation_id, groupe, depart_id, depart_profil, cible_id, cible_version, " +
                "profil_code, statut_validation, ruleset_version, profile_hash, plan_hash, capture_sha256s, " +
                "musique_key, musique_sha256, session_id, etat, horodatage FROM productions " +
                "WHERE creation_id = ? AND etat NOT IN ('ROTATIONS_VALIDEES', 'PUBLIEE') " +
                "ORDER BY horodatage DESC LIMIT 1",
            arrayOf(creationId)
        ).use { c -> return if (c.moveToFirst()) rowFromCursor(c) else null }
    }

    private fun rowFromCursor(c: android.database.Cursor): ProductionRow = ProductionRow(
        productionId = c.getString(0), creationId = c.getString(1), groupe = c.getString(2),
        departId = c.getString(3), departProfil = c.getString(4), cibleId = c.getString(5),
        cibleVersion = c.getString(6), profilCode = c.getString(7), statutValidation = c.getString(8),
        rulesetVersion = c.getString(9), profileHash = c.getString(10), planHash = c.getString(11),
        captureSha256s = c.getString(12).orEmpty(), musiqueKey = c.getString(13).orEmpty(),
        musiqueSha256 = c.getString(14).orEmpty(), sessionId = c.getString(15).orEmpty(),
        etat = c.getString(16), horodatage = c.getLong(17)
    )

    override fun updateProductionState(productionId: String, newState: String): Boolean {
        val current = getProduction(productionId)?.etat ?: return false
        if (current == newState) return true
        if (!ProductionStateMachine.canTransition(current, newState)) return false
        db().execSQL(
            "UPDATE productions SET etat = ? WHERE production_id = ?",
            arrayOf(newState, productionId)
        )
        return true
    }

    override fun attachCaptureHashes(productionId: String, hashesCsv: String) {
        db().execSQL(
            "UPDATE productions SET capture_sha256s = ? WHERE production_id = ?",
            arrayOf(hashesCsv, productionId)
        )
    }

    override fun setProductionMusic(productionId: String, musiqueKey: String, musiqueSha256: String) {
        db().execSQL(
            "UPDATE productions SET musique_key = ?, musique_sha256 = ? WHERE production_id = ?",
            arrayOf(musiqueKey, musiqueSha256, productionId)
        )
    }

    override fun insertRotationChoice(
        groupe: String, departId: String, type: String, productionId: String, position: Int
    ) {
        db().execSQL(
            "INSERT OR IGNORE INTO rotations(groupe, depart_id, type, production_id, position, statut, horodatage) " +
                "VALUES(?,?,?,?,?, 'CHOISI', ?)",
            arrayOf<Any>(groupe, departId, type, productionId, position, System.currentTimeMillis())
        )
    }

    override fun updateRotationPosition(
        groupe: String, departId: String, type: String, productionId: String, position: Int
    ) {
        db().execSQL(
            "UPDATE rotations SET position = ? WHERE groupe = ? AND depart_id = ? AND type = ? AND production_id = ?",
            arrayOf<Any>(position, groupe, departId, type, productionId)
        )
    }

    override fun lastValidatedPosition(groupe: String, departId: String, type: String): Int? {
        db().rawQuery(
            "SELECT position FROM rotations WHERE groupe = ? AND depart_id = ? AND type = ? AND statut = 'VALIDE' " +
                "ORDER BY seq DESC LIMIT 1",
            arrayOf(groupe, departId, type)
        ).use { c -> return if (c.moveToFirst()) c.getInt(0) else null }
    }

    override fun lastValidatedMusicKey(groupe: String, departId: String): String? {
        db().rawQuery(
            "SELECT p.musique_key FROM rotations r JOIN productions p ON p.production_id = r.production_id " +
                "WHERE r.groupe = ? AND r.depart_id = ? AND r.type = 'MUSIC' AND r.statut = 'VALIDE' " +
                "AND p.musique_key != '' ORDER BY r.seq DESC LIMIT 1",
            arrayOf(groupe, departId)
        ).use { c -> return if (c.moveToFirst()) c.getString(0) else null }
    }

    override fun markRotationsFailed(productionId: String) {
        val database = db()
        database.beginTransactionNonExclusive()
        try {
            database.execSQL(
                "UPDATE rotations SET statut = 'ECHEC' WHERE production_id = ? AND statut = 'CHOISI'",
                arrayOf(productionId)
            )
            database.setTransactionSuccessful()
        } finally {
            database.endTransaction()
        }
    }

    override fun validateAtomically(productionId: String, musicProfileId: String, musicIndex: Int): Boolean {
        val database = db()
        database.beginTransactionNonExclusive()
        try {
            val current = database.rawQuery(
                "SELECT etat FROM productions WHERE production_id = ? LIMIT 1",
                arrayOf(productionId)
            ).use { c -> if (c.moveToFirst()) c.getString(0) else null }
                ?: throw IllegalStateException("Production introuvable: $productionId")

            if (current in ProductionStateMachine.TERMINAL_SUCCESS) {
                // Rejeu idempotent : déjà validée, aucune double progression.
                database.setTransactionSuccessful()
                return false
            }
            check(current in setOf("MUSIQUE_VERIFIEE", "RENDU_EN_COURS", "MP4_VERIFIE", "CHOIX_JSON_GELE", "RECHERCHE_MUSIQUE")) {
                "Validation impossible depuis l'état $current (production $productionId)"
            }

            database.execSQL(
                "UPDATE productions SET etat = 'ROTATIONS_VALIDEES' WHERE production_id = ?",
                arrayOf(productionId)
            )
            val updated = database.rawQuery(
                "SELECT COUNT(*) FROM rotations WHERE production_id = ? AND statut = 'CHOISI'",
                arrayOf(productionId)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            check(updated == 2) {
                "Validation atomique refusée: $updated lignes de rotation CHOISI (attendu 2: JSON + MUSIC)"
            }
            database.execSQL(
                "UPDATE rotations SET statut = 'VALIDE' WHERE production_id = ? AND statut = 'CHOISI'",
                arrayOf(productionId)
            )
            // Journal de livraison musicale unifié (même base, historique natif préservé).
            // `job` est unique : INSERT OR IGNORE rend le rejeu sans effet.
            database.execSQL(
                "INSERT OR IGNORE INTO livraisons(profil, job, piste, horodatage) VALUES(?, ?, ?, ?)",
                arrayOf<Any>(musicProfileId, productionId, musicIndex + 1, System.currentTimeMillis())
            )
            database.setTransactionSuccessful()
            return true
        } finally {
            database.endTransaction()
        }
    }

    override fun logTentative(
        productionId: String, pisteKey: String, etape: String, resultat: String, code: String
    ) {
        db().execSQL(
            "INSERT INTO tentatives(production_id, piste_key, etape, resultat, code, horodatage) VALUES(?,?,?,?,?,?)",
            arrayOf<Any>(productionId, pisteKey, etape, resultat, code, System.currentTimeMillis())
        )
    }

    override fun failedMusicKeys(productionId: String): Set<String> {
        db().rawQuery(
            "SELECT DISTINCT piste_key FROM tentatives WHERE production_id = ? AND resultat = 'ECHEC'",
            arrayOf(productionId)
        ).use { c ->
            val out = mutableSetOf<String>()
            while (c.moveToNext()) c.getString(0)?.let { out += it }
            return out
        }
    }

    override fun quarantinedKeys(): Set<String> {
        db().rawQuery(
            "SELECT piste_key FROM quarantaine WHERE statut = 'QUARANTAINE'",
            emptyArray()
        ).use { c ->
            val out = mutableSetOf<String>()
            while (c.moveToNext()) c.getString(0)?.let { out += it }
            return out
        }
    }

    override fun quarantine(pisteKey: String, raison: String, etape: String) {
        val now = System.currentTimeMillis()
        db().execSQL(
            "INSERT OR REPLACE INTO quarantaine(piste_key, raison, etape, depuis, derniere_verification, statut, rehabilitee_le) " +
                "VALUES(?,?,?,?,?, 'QUARANTAINE', 0)",
            arrayOf<Any>(pisteKey, raison, etape, now, now)
        )
    }

    override fun rehabilitate(pisteKey: String, horodatage: Long) {
        db().execSQL(
            "UPDATE quarantaine SET statut = 'REHABILITEE', rehabilitee_le = ?, derniere_verification = ? " +
                "WHERE piste_key = ?",
            arrayOf<Any>(horodatage, horodatage, pisteKey)
        )
    }

    override fun touchQuarantineVerification(pisteKey: String, horodatage: Long) {
        db().execSQL(
            "UPDATE quarantaine SET derniere_verification = ? WHERE piste_key = ?",
            arrayOf<Any>(horodatage, pisteKey)
        )
    }
}
