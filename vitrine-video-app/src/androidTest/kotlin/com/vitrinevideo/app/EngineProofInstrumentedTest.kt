package com.vitrinevideo.app

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.app.flow.CaptureSource
import com.vitrinevideo.app.flow.CapturedSceneTake
import com.vitrinevideo.app.flow.SessionLifecycleManager
import com.vitrinevideo.app.flow.TemplateCatalogue
import com.vitrinevideo.app.flow.TemplatePackageRepository
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.api.VitrineRenderEngine
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.MessageDigest
import java.util.UUID

/**
 * Founder-ordered engine proof (25/12): the four real guide videos of the validated mockup
 * (Beauté Coiffeur T1, copied to assets/engine-proof/beaute-t1/) are installed as the four
 * validated takes of a real session, then the REAL engine renders the same takes 12 times.
 * Each verified render commits the next montage slot and the next music slot.
 *
 * This proves the engine + rotation + music chain on the emulator. It does NOT prove the
 * camera (fixtures are the mockup guide videos standing in as filmed takes, exactly like the
 * kept test lot). Outputs land in the app external files dir (engine-proof/variance-NN/Film.mp4
 * + manifest.json) and are pulled into the device-report artifact by
 * tools/run_assembly_device_tests.sh so the founder can watch all 12 variances.
 */
@RunWith(AndroidJUnit4::class)
class EngineProofInstrumentedTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun twelveVariancesFromTheSameFourTakes() {
        val session = SessionLifecycleManager(context.filesDir)
        session.initialize()
        assertTrue(session.selectTemplate(TemplateCatalogue.BEAUTY_COIFFEUR_T1))
        val pkg = TemplatePackageRepository.ensureLoaded(context, TemplateCatalogue.BEAUTY_COIFFEUR_T1)
        assertEquals("BEAUTE-T1-ADAPTE", pkg.templateId)
        session.configureForPackage(pkg)
        val answers = mapOf(
            "salon" to "Studio Vitrine (preuve moteur)",
            "prestation" to "Coupe homme",
            "ville" to "Cotonou",
            "contact" to "+22997123456",
            "prix" to "5000 FCFA"
        )
        session.updateResponses(answers)

        val srcDir = File(context.cacheDir, "engine-proof-src").apply { mkdirs() }
        val lot = (1..4).map { scene ->
            val file = File(srcDir, "S$scene.mp4")
            // These MP4s belong to the instrumentation APK, not to the app APK.
            // Read them from the test context while keeping the app context for
            // packages, sessions and render outputs.
            InstrumentationRegistry.getInstrumentation().context.assets
                .open("engine-proof/beaute-t1/S$scene.mp4").use { input ->
                file.outputStream().use { input.copyTo(it) }
            }
            probeAsTake(scene, file)
        }
        assertTrue("the four fixture takes must install as validated scenes", session.installTestLot(lot))
        val verified = session.buildVerifiedRenderInputs(pkg)
        assertEquals(4, verified.descriptors.size)

        val engine = VitrineRenderEngine(context)
        val rotationPackages = TemplatePackageRepository.ensureAllRotationPackages(context)
        val rotationDb = File(context.filesDir, "engine-proof-rotation.db").apply { delete() }
        val proofRoot = File(context.getExternalFilesDir(null), "engine-proof")
            .apply { deleteRecursively(); mkdirs() }

        val rows = JSONArray()
        val shas = mutableSetOf<String>()
        val montageIds = mutableSetOf<String>()
        var previousMusicId: String? = null
        for (variance in 1..12) {
            val outDir = File(proofRoot, "variance-%02d".format(variance)).apply { mkdirs() }
            val outcome = engine.renderPackage(
                pkg = pkg,
                sessionId = verified.creationId,
                responses = verified.responses,
                captures = verified.descriptors,
                outputDir = outDir,
                rotationDbFile = rotationDb,
                targetTemplateId = TemplateCatalogue.BEAUTY_COIFFEUR_T1,
                requestId = UUID.randomUUID().toString(),
                rotationPackages = rotationPackages
            )
            assertTrue("variance $variance must succeed, got: $outcome", outcome is RenderOutcome.Success)
            val result = (outcome as RenderOutcome.Success).result
            val meta = result.rotationMetadata
            assertNotNull("variance $variance must carry rotation metadata", meta)
            shas += result.sha256
            montageIds += meta!!.montageProfileId
            assertTrue(
                "music must rotate (variance $variance repeats ${meta.musicTrackId})",
                meta.musicTrackId != previousMusicId
            )
            previousMusicId = meta.musicTrackId
            rows.put(JSONObject().apply {
                put("variance", variance)
                put("sha256", result.sha256)
                put("montage_profile_id", meta.montageProfileId)
                put("montage_slot", meta.rotationSlot)
                put("music_track_id", meta.musicTrackId)
                put("music_slot", meta.musicRotationSlot)
                put("music_id", result.musicId ?: JSONObject.NULL)
                put("output", "variance-%02d/Film.mp4".format(variance))
            })
        }
        assertEquals("12 renders of the same takes must give 12 distinct videos", 12, shas.size)
        assertEquals("12 renders must consume 12 distinct montage profiles", 12, montageIds.size)
        File(proofRoot, "manifest.json").writeText(
            JSONObject().put("template", pkg.templateId).put("variances", rows).toString(2)
        )
    }

    /** Same probing as a filmed take: extractor geometry/duration plus the file SHA-256. */
    private fun probeAsTake(scene: Int, file: File): CapturedSceneTake {
        val extractor = MediaExtractor()
        extractor.setDataSource(file.absolutePath)
        var width = 0
        var height = 0
        var durationUs = 0L
        var audio = false
        for (track in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("video/")) {
                width = runCatching { format.getInteger(MediaFormat.KEY_WIDTH) }.getOrDefault(0)
                height = runCatching { format.getInteger(MediaFormat.KEY_HEIGHT) }.getOrDefault(0)
                durationUs = runCatching { format.getLong(MediaFormat.KEY_DURATION) }.getOrDefault(0L)
            } else if (mime.startsWith("audio/")) {
                audio = true
            }
        }
        extractor.release()
        val sha = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }
        return CapturedSceneTake(
            sceneIndex = scene - 1,
            sceneId = "S$scene",
            filePath = file.absolutePath,
            durationUs = durationUs,
            width = width,
            height = height,
            rotation = 0,
            audioPresent = audio,
            sha256 = sha,
            source = CaptureSource.CAMERAX_REAL,
            validatedByMerchant = true,
            recordedAtEpochMs = System.currentTimeMillis()
        )
    }
}
