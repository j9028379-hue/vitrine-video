package com.vitrinevideo.engine

import com.vitrinevideo.engine.audio.CyclicRotationAlgorithm
import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.security.InternalMusicLibrary
import com.vitrinevideo.engine.timeline.Media3SourceClipWindowCalculator
import com.vitrinevideo.engine.timeline.TimelineEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.MessageDigest

/** End-to-end JVM verification of the founder-supplied normalized package via production loaders. */
class BeautyT1ContractTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun normalizedPackageLoadsUniversalRenderPlanAndItsOwnSealedMusic() {
        val zip = TestAssetLocator.packageZip("BEAUTE-T1-1.0.1.zip")
        val pkg = TemplatePackageLoader.importZip(zip, tmp.newFolder("beauty-package"))

        assertEquals("BEAUTE-T1", pkg.templateId)
        assertEquals("1.0.1", pkg.version)
        assertEquals(
            setOf("BEAUTE-T1", "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1"),
            pkg.compatibleCaptureTemplateIds
        )
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-COIFFEUR-T1"))
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-COIFFEUSE-T1"))
        assertTrue(pkg.acceptsSessionTemplateId("BEAUTE-ESTHETICIENNE-T1"))
        assertEquals(listOf("salon", "service", "ville", "contact", "prix"), pkg.formSpec.questions.map { it.key })
        assertEquals(setOf("salon", "service"), pkg.formSpec.requiredKeys())
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals((1..12).map { "P%02d".format(it) }, pkg.renderPlan.scenes.flatMap { it.shots }.map { it.shotId })
        assertEquals(11, pkg.renderPlan.transitions.size)
        assertEquals(720, pkg.renderPlan.width)
        assertEquals(1280, pkg.renderPlan.height)
        assertEquals(30, pkg.renderPlan.fps)
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals("beauty_t1_fma_rotation_v1", pkg.renderPlan.audioProfileId)
        assertTrue(pkg.renderPlan.includeCaptureAudio)
        assertTrue(pkg.renderPlan.unknownCapabilities.isEmpty())
        assertEquals(12, pkg.captureGuides.size * 3)

        val overlay = assertNotNullValue(pkg.renderPlan.textOverlay)
        assertEquals(listOf("service"), overlay.fieldBindings["geste"])
        assertEquals(listOf("service"), overlay.fieldBindings["detail"])
        assertEquals(listOf("service"), overlay.fieldBindings["resultat"])
        assertEquals(24, overlay.windows.size)
        assertEquals(24, overlay.motionGroups.size)
        assertEquals(3, overlay.decorations.size)
        assertEquals("assets/fonts/DMSerifDisplay-Regular.ttf", overlay.fontRelativePath)
        assertEquals("assets/fonts/PlusJakartaSans-Variable.ttf", overlay.extraFontPaths["sans"])
        val salonAndService = mapOf("salon" to "Studio", "service" to "Tresses", "ville" to "Kandi", "contact" to "", "prix" to "")
        val gestureWindow = overlay.windows.first { it.fieldKey == "geste" }
        assertEquals("Tresses", TextFieldResolver.resolveFieldText(gestureWindow, overlay, salonAndService))
        val salonWindow = overlay.windows.first { it.fieldKey == "salon" }
        assertEquals("Studio", TextFieldResolver.resolveFieldText(salonWindow, overlay, salonAndService))

        val plan = pkg.renderPlan
        assertEquals(listOf(0.48, 0.46, 0.73), plan.scenes.flatMap { it.shots }.takeLast(3).map { it.playbackSpeed })
        assertEquals(listOf(6_000_000L, 7_000_000L, 7_000_000L, 7_000_000L), plan.scenes.map { it.minCaptureDurationUs })
        val timeline = TimelineEngine(plan)
        val sourceDurations = mapOf("S1" to 6_000_000L, "S2" to 7_000_000L, "S3" to 7_000_000L, "S4" to 7_000_000L)
        val p10 = plan.scenes.flatMap { it.shots }.first { it.shotId == "P10" }
        val p10Window = Media3SourceClipWindowCalculator.forShot(p10, timeline, sourceDurations.getValue("S4") + 250_000L)
        assertEquals(5_200L, p10Window.clipStartMs)
        assertEquals(6_721L, p10Window.clipEndMs)
        assertEquals(3_166_667L, p10Window.plannedOutputDurationUs)

        val audio = assertNotNullValue(pkg.audioProfile)
        assertEquals("beauty_t1_fma_rotation_v1", audio.id)
        assertEquals("1.0.1", audio.version)
        assertEquals(listOf(1, 2, 3, 4), audio.approvedNumbers)
        assertEquals(listOf("fma-279236", "fma-279237", "fma-279239", "fma-265362"), audio.tracks.map { it.externalId })
        assertEquals(listOf(-20.06, -19.14, -19.77, -20.05), audio.tracks.map { it.targetLufs })
        assertEquals(listOf(-7.21, -4.11, -6.58, -4.55), audio.tracks.map { it.truePeakLimitDbtp })
        val sealedLibrary = assertNotNullValue(InternalMusicLibrary.read(
            java.io.File(pkg.packageDir, "music"), "BEAUTE-T1", "1.0.1"
        ))
        assertEquals(listOf(0.0, 0.0, 0.0, 0.0), sealedLibrary.entries.map { it.startSec })
        assertEquals(listOf(0.0, 0.0, 0.0, 9.837249376906318), sealedLibrary.entries.map { it.originalStartSec })
        for ((index, track) in audio.tracks.withIndex()) {
            val materialized = pkg.resolvePackageRelative(track.relativePath)
            assertTrue("decrypted audio track ${track.number} is missing", materialized.isFile)
            assertEquals(sealedLibrary.entries[index].sha256, sha256(materialized.readBytes()))
            assertEquals(sealedLibrary.entries[index].bytes, materialized.length())
        }
        var previous: Int? = null
        val five = (0..4).map {
            CyclicRotationAlgorithm.nextTrackNumber(previous, audio.approvedNumbers).also { previous = it }
        }
        assertEquals(listOf(1, 2, 3, 4, 1), five)
        assertTrue(audio.mixApproved)
        assertTrue(audio.voiceApproved)

        val manifestRows = pkg.manifest.files
        assertEquals(32, manifestRows.size)
        assertTrue(pkg.resolvePackageRelative("config/t1-beaute.json").isFile)
        assertTrue(pkg.resolvePackageRelative("ingenierie/plan.json").isFile)
        assertTrue(pkg.resolvePackageRelative("montage/partition.json").isFile)
        assertFalse(pkg.resolvePackageRelative("templates/beauty/beauty-t1/montage/contrat-candidat.json").exists())
    }

    @Test
    fun importedPackageCarriesThePinnedOfficialSourceFilesUnchanged() {
        val sourceRoot = "test-fixtures/beauty-t1-source/T1/"
        val zip = TestAssetLocator.packageZip("BEAUTE-T1-1.0.1.zip")
        val pkg = TemplatePackageLoader.importZip(zip, tmp.newFolder("beauty-source"))
        val expected = linkedMapOf(
            "config/t1-beaute.json" to "1e0b83c02189ef8df7f0bbcb2d66b6cf7e3702b476f69e73be19343543e88d7d",
            "ingenierie/plan.json" to "3fe0735002bdcb2025305322a3a577821e46557d2fd5291fc81075196fc37dc7",
            "ingenierie/manifest-rushs.json" to "2c026f43472354ab7b07fee73f4b86d77192c4ea36200fcdc0658efbc99e03a0",
            "ingenierie/afrobeat.json" to "f0c03b1ae2979420242b97ba3d3b6068ecaa1baac2043b66e6b87b26ff650302",
            "ingenierie/recette-sonore.json" to "89c334f383a057121652d7b0d6b728aafc638381a827cd0cb0e34fa5f4cb0aa1",
            "ingenierie/recette-video.json" to "1ca65eca9ad9d2cfcc805bbfadda7572c4c080932b3156bdec195250f06206a1",
            "ingenierie/media-hashes.json" to "a6edd81adcaed4ba7d3585807c863c47df9d555f1724754f5abfab16735bdea9"
        )
        for ((relative, expectedSha) in expected) {
            val source = TestAssetLocator.projectFile(sourceRoot + relative)
            val packaged = pkg.resolvePackageRelative(relative)
            assertTrue("source missing from package: $relative", packaged.isFile)
            assertEquals("source SHA mismatch: $relative", expectedSha, sha256(packaged.readBytes()))
            assertTrue("package source differs from checked-in source: $relative", source.readBytes().contentEquals(packaged.readBytes()))
        }
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private fun <T : Any> assertNotNullValue(value: T?): T {
        assertNotNull(value)
        return requireNotNull(value)
    }
}
