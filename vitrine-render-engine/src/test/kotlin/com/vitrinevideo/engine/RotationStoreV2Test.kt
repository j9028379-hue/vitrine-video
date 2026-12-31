package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.ProductionStateMachine
import com.vitrinevideo.engine.audio.RotationStoreV2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.sql.DriverManager
import java.sql.SQLException

/**
 * Schéma v2 et logique pure du registre. Le DDL est exécuté sur SQLite JDBC
 * réel (moteur SQLite embarqué) ; la validation atomique sur Android SQLite
 * est couverte par [RotationAtomicityTest] (instrumenté).
 */
class RotationStoreV2Test {

    private fun jdbc(): java.sql.Connection {
        Class.forName("org.sqlite.JDBC")
        return DriverManager.getConnection("jdbc:sqlite::memory:")
    }

    @Test
    fun ddlV2CreatesAdditiveTablesAndPreservesLivraisonsShape() {
        val c = jdbc()
        // Table historique (DDL inchangé de AndroidSqliteRotationStore.onCreate).
        c.createStatement().execute(
            """
            CREATE TABLE livraisons (
                seq INTEGER PRIMARY KEY AUTOINCREMENT,
                profil TEXT NOT NULL,
                job TEXT NOT NULL UNIQUE,
                piste INTEGER NOT NULL,
                horodatage INTEGER NOT NULL
            )
            """.trimIndent()
        )
        for (ddl in RotationStoreV2.TABLE_DDL) c.createStatement().execute(ddl)

        val tables = mutableSetOf<String>()
        c.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table'").use { rs ->
            while (rs.next()) tables += rs.getString(1)
        }
        assertTrue(tables.containsAll(listOf("livraisons", "productions", "rotations", "tentatives", "quarantaine")))

        // Historique natif préservé et toujours inscriptible après migration.
        c.prepareStatement("INSERT INTO livraisons(profil, job, piste, horodatage) VALUES(?,?,?,?)").apply {
            setString(1, "profil-natif"); setString(2, "job-ancien"); setInt(3, 2); setLong(4, 42L); executeUpdate()
        }
        c.createStatement().executeQuery("SELECT COUNT(*) FROM livraisons").use { rs ->
            assertTrue(rs.next()); assertEquals(1, rs.getInt(1))
        }
        c.close()
    }

    @Test
    fun rotationsUniqueConstraintRejectsDoubleChoiceForSameProduction() {
        val c = jdbc()
        for (ddl in RotationStoreV2.TABLE_DDL) c.createStatement().execute(ddl)
        fun insert(production: String, type: String) {
            c.prepareStatement(
                "INSERT INTO rotations(groupe, depart_id, type, production_id, position, statut, horodatage) VALUES(?,?,?,?,?,'CHOISI',?)"
            ).apply {
                setString(1, "COMMERCE_RESTAURATION"); setString(2, "COMMERCE-T1")
                setString(3, type); setString(4, production); setInt(5, 0); setLong(6, 1L); executeUpdate()
            }
        }
        insert("ROT-1", "JSON")
        insert("ROT-1", "MUSIC")
        // Même production + même compteur : interdit par la clé unique (anti double progression).
        assertThrows(SQLException::class.java) { insert("ROT-1", "JSON") }
        c.close()
    }

    @Test
    fun stateMachineAllowsFreezeMusicRenderValidateAndResume() {
        assertTrue(ProductionStateMachine.canTransition("CREEE", "CHOIX_JSON_GELE"))
        assertTrue(ProductionStateMachine.canTransition("CHOIX_JSON_GELE", "RECHERCHE_MUSIQUE"))
        assertTrue(ProductionStateMachine.canTransition("RECHERCHE_MUSIQUE", "MUSIQUE_VERIFIEE"))
        assertTrue(ProductionStateMachine.canTransition("MUSIQUE_VERIFIEE", "MP4_VERIFIE"))
        assertTrue(ProductionStateMachine.canTransition("MP4_VERIFIE", "ROTATIONS_VALIDEES"))
        assertTrue(ProductionStateMachine.canTransition("ROTATIONS_VALIDEES", "PUBLIEE"))
        // Reprise après échec préservé.
        assertTrue(ProductionStateMachine.canTransition("FAILED_PRESERVED", "CHOIX_JSON_GELE"))
        // Aucun retour arrière depuis une production publiée ou validée.
        assertFalse(ProductionStateMachine.canTransition("PUBLIEE", "CHOIX_JSON_GELE"))
        assertFalse(ProductionStateMachine.canTransition("ROTATIONS_VALIDEES", "RECHERCHE_MUSIQUE"))
        assertFalse(ProductionStateMachine.canTransition("CREEE", "ROTATIONS_VALIDEES"))
    }

    @Test
    fun nextPositionStartsAtHeadThenAdvancesAndWraps() {
        assertEquals(0, RotationStoreV2.nextPosition(null, 8))
        assertEquals(1, RotationStoreV2.nextPosition(0, 8))
        assertEquals(7, RotationStoreV2.nextPosition(6, 8))
        assertEquals(0, RotationStoreV2.nextPosition(7, 8))
        assertEquals(1, RotationStoreV2.nextPosition(0, 3))
        assertEquals(2, RotationStoreV2.nextPosition(1, 3))
        assertThrows(IllegalArgumentException::class.java) { RotationStoreV2.nextPosition(null, 0) }
    }
}
