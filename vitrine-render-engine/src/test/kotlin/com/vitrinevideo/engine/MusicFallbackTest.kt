package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.GlobalMusicCatalogue
import com.vitrinevideo.engine.audio.PhysicalVariant
import com.vitrinevideo.engine.audio.ProbeOutcome
import com.vitrinevideo.engine.audio.VariantProbe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Passage automatique à la piste suivante (§11) : sondes injectées,
 * registre mémoire. Aucun échec ne compte comme livraison ; les défauts
 * déterministes entrent en quarantaine ; la boucle est bornée au catalogue.
 */
class MusicFallbackTest {

    @get:Rule val tmp = TemporaryFolder()

    /** Sonde pilotée par (templateId, numero) -> résultat scripté. */
    private class ScriptedProbe(
        val script: MutableMap<Pair<String, Int>, ProbeOutcome>
    ) : VariantProbe {
        override fun probe(variant: PhysicalVariant): ProbeOutcome =
            script[variant.templateId to variant.numero]
                ?: ProbeOutcome.Ok(variant.file)
    }

    private fun catalogueWithTracks(
        probe: VariantProbe,
        c1Sizes: List<Int> = listOf(10, 10, 10, 10)
    ): Pair<GlobalMusicCatalogue, RotationEngineTestFixtures.FakeLedger> {
        val root = tmp.newFolder()
        val pkgDir = File(root, "pkg-COMMERCE-T1").apply { mkdirs() }
        val tracks = (1..4).map { n ->
            RotationEngineTestFixtures.musicFile(pkgDir, "audio/$n.mp3", ByteArray(c1Sizes[n - 1]) { 1 })
            RotationEngineTestFixtures.track(n, "audio/$n.mp3", sha256 = "sha-$n")
        }
        val pkg = RotationEngineTestFixtures.pkg(pkgDir, "COMMERCE-T1", tracks = tracks)
        val catalogue = GlobalMusicCatalogue(null, File(root, "music"), File(root, "cache"), probe)
        catalogue.ensureIndex(mapOf("COMMERCE-T1" to pkg))
        return catalogue to RotationEngineTestFixtures.FakeLedger()
    }

    private fun key(n: Int) = "pkg:COMMERCE-T1#$n"

    @Test
    fun skipsAccessHmacAndDecodeFailuresThenLocksFourthTrack() {
        val probe = ScriptedProbe(mutableMapOf(
            ("COMMERCE-T1" to 1) to ProbeOutcome.Fail("ACCES", "FILE_MISSING", deterministic = true),
            ("COMMERCE-T1" to 2) to ProbeOutcome.Fail("DECHIFFREMENT", "HMAC_MISMATCH", deterministic = true),
            ("COMMERCE-T1" to 3) to ProbeOutcome.Fail("DECODAGE", "BAD_FRAME", deterministic = true),
            ("COMMERCE-T1" to 4) to ProbeOutcome.Ok(File(tmp.root, "pkg-COMMERCE-T1/audio/4.mp3"))
        ))
        val (catalogue, ledger) = catalogueWithTracks(probe)

        val selected = catalogue.selectNext(ledger, "COMMERCE_RESTAURATION", "COMMERCE-T1", "ROT-X", emptySet())

        assertNotNull(selected)
        assertEquals(key(4), selected!!.logicalKey)
        assertEquals(3, selected.logicalIndex)
        // Trois tentatives journalisées, aucune livraison.
        assertEquals(3, ledger.tentatives.size)
        assertEquals(listOf("ACCES", "DECHIFFREMENT", "DECODAGE"), ledger.tentatives.map { it.etape })
        assertTrue(ledger.tentatives.all { it.resultat == "ECHEC" })
        // Défauts déterministes : quarantaine persistante des trois pistes.
        assertEquals(setOf(key(1), key(2), key(3)), ledger.quarantinedKeys())

        // Le curseur de succès n'a pas bougé : après validation de la piste 4,
        // la prochaine sélection repart après elle (et les quarantinées sont sautées).
        ledger.validatedMusicKey = key(4)
        probe.script["COMMERCE-T1" to 1] = ProbeOutcome.Ok(File(tmp.root, "pkg-COMMERCE-T1/audio/1.mp3"))
        // La piste 1 est toujours en quarantaine : réhabilitation par sonde au processus
        // suivant (nouvelle instance) puis sélection.
        val catalogue2 = GlobalMusicCatalogue(null, File(tmp.root, "music"), File(tmp.root, "cache"), probe)
        val pkgDir = File(tmp.root, "pkg-COMMERCE-T1")
        val tracks = (1..4).map { n -> RotationEngineTestFixtures.track(n, "audio/$n.mp3", sha256 = "sha-$n") }
        catalogue2.ensureIndex(mapOf("COMMERCE-T1" to RotationEngineTestFixtures.pkg(pkgDir, "COMMERCE-T1", tracks = tracks)))
        val afterRehab = catalogue2.selectNext(ledger, "COMMERCE_RESTAURATION", "COMMERCE-T1", "ROT-Y", emptySet())
        assertNotNull(afterRehab)
        assertEquals(key(1), afterRehab!!.logicalKey)
        assertFalse(ledger.quarantinedKeys().contains(key(1)))
    }

    @Test
    fun transientFailureIsJournalisedButNotQuarantined() {
        val probe = ScriptedProbe(mutableMapOf(
            ("COMMERCE-T1" to 1) to ProbeOutcome.Fail("INTEGRATION", "ENCODER_BUSY", deterministic = false)
        ))
        val (catalogue, ledger) = catalogueWithTracks(probe)
        val selected = catalogue.selectNext(ledger, "G", "COMMERCE-T1", "ROT-T", emptySet())
        assertEquals(key(2), selected!!.logicalKey)
        assertEquals(1, ledger.tentatives.size)
        assertTrue(ledger.quarantinedKeys().isEmpty())
    }

    @Test
    fun catalogueExhaustionReturnsNullAndQuarantinesEverythingDeterministic() {
        val probe = ScriptedProbe((1..4).associate { n ->
            ("COMMERCE-T1" to n) to ProbeOutcome.Fail("SHA256", "SHA_MISMATCH", deterministic = true)
        }.toMutableMap())
        val (catalogue, ledger) = catalogueWithTracks(probe)
        val first = catalogue.selectNext(ledger, "G", "COMMERCE-T1", "ROT-Z", emptySet())
        assertNull(first)
        assertEquals(4, ledger.tentatives.size)
        assertEquals((1..4).map { key(it) }.toSet(), ledger.quarantinedKeys())
        // Borné : un second appel n'essaie plus rien (toutes en quarantaine).
        val second = catalogue.selectNext(ledger, "G", "COMMERCE-T1", "ROT-Z2", emptySet())
        assertNull(second)
        assertEquals(4, ledger.tentatives.size)
    }

    @Test
    fun excludedKeysAreNeverRetriedWithinSameProduction() {
        val (catalogue, ledger) = catalogueWithTracks(ScriptedProbe(mutableMapOf()))
        val selected = catalogue.selectNext(
            ledger, "G", "COMMERCE-T1", "ROT-E", excludedKeys = setOf(key(1), key(2), key(3))
        )
        assertEquals(key(4), selected!!.logicalKey)
        assertTrue(ledger.tentatives.isEmpty())
    }

    @Test
    fun secondPhysicalVariantSavesLogicalEntryWithoutQuarantine() {
        // Afrofire : deux variantes physiques, la plus grande préfère être essayée d'abord
        // et échoue au SHA ; la seconde passe — pas de quarantaine de l'entrée logique.
        val root = tmp.newFolder()
        val c2Dir = File(root, "pkg-COMMERCE-T2").apply { mkdirs() }
        val r5Dir = File(root, "pkg-RESTAURATION-T5").apply { mkdirs() }
        RotationEngineTestFixtures.musicFile(c2Dir, "audio/pistes/04.mp3", ByteArray(100) { 2 })
        RotationEngineTestFixtures.musicFile(r5Dir, "audio/pistes/01.mp3", ByteArray(50) { 3 })
        RotationEngineTestFixtures.writeVaultLibrary(
            File(root, "music"), "COMMERCE-T2", "1.0.0",
            """{"numero":4,"pixabay_id":300338,"resource":"audio/pistes/04.mp3","vault":"04.mp3.vault","iv_b64":"","sha256":"b","bytes":100}"""
        )
        RotationEngineTestFixtures.writeVaultLibrary(
            File(root, "music"), "RESTAURATION-T5", "1.0.0",
            """{"numero":1,"candidate_id":"t5_music_300338","resource":"audio/pistes/01.mp3","vault":"01.mp3.vault","iv_b64":"","sha256":"a","bytes":50}"""
        )
        val c2 = RotationEngineTestFixtures.pkg(
            c2Dir, "COMMERCE-T2",
            tracks = listOf(RotationEngineTestFixtures.track(4, "audio/pistes/04.mp3", sha256 = "b"))
        )
        val r5 = RotationEngineTestFixtures.pkg(
            r5Dir, "RESTAURATION-T5",
            tracks = listOf(RotationEngineTestFixtures.track(1, "audio/pistes/01.mp3", sha256 = "a"))
        )
        val probe = ScriptedProbe(mutableMapOf(
            ("COMMERCE-T2" to 4) to ProbeOutcome.Fail("SHA256", "SHA_MISMATCH", deterministic = true)
        ))
        val catalogue = GlobalMusicCatalogue(null, File(root, "music"), File(root, "cache"), probe)
        catalogue.ensureIndex(mapOf("COMMERCE-T2" to c2, "RESTAURATION-T5" to r5))
        assertEquals(1, catalogue.logicalSize())
        val ledger = RotationEngineTestFixtures.FakeLedger()
        val selected = catalogue.selectNext(ledger, "G", "COMMERCE-T1", "ROT-AF", emptySet())
        assertNotNull(selected)
        assertEquals("pixabay:300338", selected!!.logicalKey)
        assertTrue(selected.file.path.contains("RESTAURATION-T5"))
        assertEquals(1, ledger.tentatives.size)
        assertTrue(ledger.quarantinedKeys().isEmpty())
    }
}
