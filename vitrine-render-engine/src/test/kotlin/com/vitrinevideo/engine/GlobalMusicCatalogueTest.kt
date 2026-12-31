package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.GlobalMusicCatalogue
import com.vitrinevideo.engine.audio.ProbeOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Index global : 31 fichiers jouables → 30 sources logiques (Afrofire
 * fusionné), ordre stable du cycle, variantes préférées déterministes.
 */
class GlobalMusicCatalogueTest {

    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun vaultLogicalKeyRules() {
        // Pixabay explicite.
        assertEquals("pixabay:300338", GlobalMusicCatalogue.vaultLogicalKey("COMMERCE-T2", "300338", null, null, "abc"))
        // candidate_id suffixé du même identifiant Pixabay : fusion des deux extraits Afrofire.
        assertEquals("pixabay:300338", GlobalMusicCatalogue.vaultLogicalKey("RESTAURATION-T5", null, "t5_music_300338", null, "def"))
        assertEquals("pixabay:239426", GlobalMusicCatalogue.vaultLogicalKey("RESTAURATION-T1", null, "t1_music_239426", null, "x"))
        // candidate_id sans suffixe numérique : identité propre au package.
        assertEquals("cand:RESTAURATION-T2:A", GlobalMusicCatalogue.vaultLogicalKey("RESTAURATION-T2", null, "A", null, "x"))
        // Repli SHA source puis SHA du dérivé.
        assertEquals("srcsha:0123", GlobalMusicCatalogue.vaultLogicalKey("X", null, null, "0123", "zzz"))
        assertEquals("sha:zzz", GlobalMusicCatalogue.vaultLogicalKey("X", null, null, null, "zzz"))
    }

    @Test
    fun indexDedupesAfrofireKeepsOrderAndPrefersLargestVariant() {
        val root = tmp.newFolder()
        fun pkgWithTracks(id: String, numbers: List<Int>, trackSha: (Int) -> String): com.vitrinevideo.engine.pkg.LoadedTemplatePackage {
            val dir = File(root, "pkg-$id").apply { mkdirs() }
            val tracks = numbers.map { n ->
                val rel = "audio/pistes/0$n.mp3"
                RotationEngineTestFixtures.musicFile(dir, rel, ByteArray(10) { 1 })
                RotationEngineTestFixtures.track(n, rel, sha256 = trackSha(n))
            }
            return RotationEngineTestFixtures.pkg(dir, id, tracks = tracks)
        }
        val c1 = pkgWithTracks("COMMERCE-T1", listOf(1, 2, 3, 4)) { "c1-$it" }
        val c2 = pkgWithTracks("COMMERCE-T2", listOf(1, 2, 3, 4)) { "c2-$it" }
        val r5 = pkgWithTracks("RESTAURATION-T5", listOf(1, 2, 3, 4)) { "r5-$it" }
        // Plus gros extrait Afrofire côté R-T5 pour la préférence de variante.
        File(r5.packageDir, "audio/pistes/01.mp3").writeBytes(ByteArray(500) { 7 })

        RotationEngineTestFixtures.writeVaultLibrary(
            File(root, "music"), "COMMERCE-T2", "1.0.0",
            listOf(162190, 303023, 260353, 300338).mapIndexed { i, pix ->
                """{"numero":${i + 1},"pixabay_id":$pix,"resource":"audio/pistes/0${i + 1}.mp3","vault":"0${i + 1}.mp3.vault","iv_b64":"","sha256":"c2-${i + 1}","bytes":10}"""
            }.joinToString(",")
        )
        RotationEngineTestFixtures.writeVaultLibrary(
            File(root, "music"), "RESTAURATION-T5", "1.0.0",
            listOf("t5_music_300338", "t5_music_324016", "t5_music_292156", "t5_music_345669").mapIndexed { i, cand ->
                """{"numero":${i + 1},"candidate_id":"$cand","resource":"audio/pistes/0${i + 1}.mp3","vault":"0${i + 1}.mp3.vault","iv_b64":"","sha256":"r5-${i + 1}","bytes":10}"""
            }.joinToString(",")
        )

        val catalogue = GlobalMusicCatalogue(null, File(root, "music"), File(root, "cache")) { variant ->
            ProbeOutcome.Ok(variant.file)
        }
        catalogue.ensureIndex(mapOf("COMMERCE-T1" to c1, "COMMERCE-T2" to c2, "RESTAURATION-T5" to r5))

        // 12 fichiers physiques → 11 sources logiques (Afrofire fusionné).
        assertEquals(11, catalogue.logicalSize())
        // Ordre stable du cycle : C-T1 (0..3), C-T2 (4..7), R-T5 (8..10).
        assertEquals(7, catalogue.logicalIndexOf("pixabay:300338"))
        assertEquals(8, catalogue.logicalIndexOf("pixabay:324016"))
        assertEquals(0, catalogue.logicalIndexOf("pkg:COMMERCE-T1#1"))
        assertEquals(-1, catalogue.logicalIndexOf("inconnue"))

        // Sélection déterministe : première source du cycle pour un départ sans historique.
        val ledger = RotationEngineTestFixtures.FakeLedger()
        val first = catalogue.selectNext(ledger, "COMMERCE_RESTAURATION", "COMMERCE-T3", "ROT-1", emptySet())
        assertEquals("pkg:COMMERCE-T1#1", first!!.logicalKey)

        // Arrivé à Afrofire, la variante la plus complète (R-T5, 500 o) est retenue.
        ledger.validatedMusicKey = "pixabay:260353"
        val afrofire = catalogue.selectNext(ledger, "COMMERCE_RESTAURATION", "COMMERCE-T3", "ROT-2", emptySet())
        assertEquals("pixabay:300338", afrofire!!.logicalKey)
        assertTrue(afrofire.file.path.contains("RESTAURATION-T5"))
    }
}
