package com.vitrinevideo.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.app.flow.TemplatePackageRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Device-side proof that the APK carries and loads its 11 templates. */
@RunWith(AndroidJUnit4::class)
class ShippedTemplatesInstrumentedTest {

    private val context: android.content.Context =
        ApplicationProvider.getApplicationContext()

    /** Same path as the application: music staged first, then each package once. */
    @Test
    fun everyShippedTemplateLoadsInTheUniversalEngine() {
        val expected = setOf(
            "BEAUTE-T1-ADAPTE", "BEAUTE-T2", "BEAUTE-T4-ADAPTE",
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
        )
        val packages = TemplatePackageRepository.ensureAllRotationPackages(context)
        assertEquals(11, packages.size)
        assertEquals(expected, packages.map { it.templateId }.toSet())
        assertEquals(11, context.assets.list("packages").orEmpty().count { it.endsWith(".zip") })
        for (pkg in packages) {
            assertEquals("${pkg.templateId} scenes", 4, pkg.captureGuides.size)
            assertEquals("${pkg.templateId} frames", 900, pkg.renderPlan.totalFrames)
            assertTrue("${pkg.templateId} music", pkg.audioProfile?.tracks.orEmpty().isNotEmpty())
        }
    }

    @Test
    fun beautyT4IsActuallyLoadedByTheAppRepositoryForEachSpecialtyWithItsOwnRotationAndSharedTracks() {
        val specialties = listOf(
            TemplateCatalogue.BEAUTY_COIFFEUR_T4,
            TemplateCatalogue.BEAUTY_COIFFEUSE_T4,
            TemplateCatalogue.BEAUTY_ESTHETICIENNE_T4
        )
        val beauty = specialties.map { specialty ->
            val loaded = TemplatePackageRepository.ensureLoaded(context, specialty)
            assertEquals("BEAUTE-T4-ADAPTE", loaded.templateId)
            assertTrue(loaded.acceptsSessionTemplateId(specialty))
            assertEquals(listOf(5, 12, 7, 6), loaded.captureGuides.map { it.durationSec })
            assertEquals(setOf("salon", "ville", "contact", "prix"), loaded.formSpec.keys())
            assertEquals(setOf("salon", "ville", "contact", "prix"), loaded.formSpec.requiredKeys())
            assertEquals("beaute_t4_t1_music_cycle_v1", loaded.audioProfile?.id)
            assertEquals(listOf(1, 2, 3, 4), loaded.audioProfile?.tracks?.map { it.number })
            val tracks = requireNotNull(loaded.audioProfile).tracks
            assertTrue(tracks.all { track ->
                val materialized = loaded.resolvePackageRelative(track.relativePath)
                materialized.isFile && materialized.length() > 0L
            })
            loaded
        }
        assertEquals(1, beauty.map { it.packageDir.canonicalPath }.toSet().size)

        val restauration = TemplatePackageRepository.ensureLoaded(context, TemplateCatalogue.RESTAURATION_T1)
        val beautyProfile = requireNotNull(beauty.first().audioProfile)
        val sourceProfile = requireNotNull(restauration.audioProfile)
        assertTrue("Beauté T4 must rotate independently of Restauration T1", beautyProfile.id != sourceProfile.id)
        assertEquals(sourceProfile.tracks.map { it.sha256 }, beautyProfile.tracks.map { it.sha256 })
        assertEquals(sourceProfile.tracks.map { it.relativePath }, beautyProfile.tracks.map { it.relativePath })
        val stagedVaults = File(context.filesDir, "music_libraries/RESTAURATION-T1/1.0.0")
            .listFiles().orEmpty().filter { it.name.endsWith(".vault") }
        assertEquals("one staged source copy of each approved track", 4, stagedVaults.size)
    }
}
