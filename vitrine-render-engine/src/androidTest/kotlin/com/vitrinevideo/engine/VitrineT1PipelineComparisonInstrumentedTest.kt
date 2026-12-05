package com.vitrinevideo.engine

import android.media.MediaMetadataRetriever
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.api.VitrineRenderEngine
import com.vitrinevideo.engine.capture.AndroidMediaExtractorProbe
import com.vitrinevideo.engine.timeline.PreFlightValidator
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Runs the same package -> preflight -> universal engine -> Media3 export path for
 * the validated Restauration T1 package and official-source Beauté T1 package.
 * The pushed clips are engineering-only CameraX-compatible MP4 fixtures, not
 * founder footage and not evidence of physical-device behaviour.
 */
@RunWith(AndroidJUnit4::class)
class VitrineT1PipelineComparisonInstrumentedTest {
    @Test
    fun rendersRestaurationBeautyT1AndT2ThroughTheSameMedia3Pipeline() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.filesDir, "t1_render_fixture")
        assertTrue("CI fixture root missing: ${root.path}", root.isDirectory)
        val musicRoot = File(root, "music")
        val outputRoot = File(root, "android_evidence").apply { deleteRecursively(); mkdirs() }
        val engine = VitrineRenderEngine(context)
        val summaries = JSONArray()

        // Run the target T2 export first so its complete success/failure diagnostics are
        // captured before unrelated legacy T1 encodes can consume emulator resources.
        val beautyT2 = attempt("BEAUTE-T2") {
            renderOne(
                engine = engine,
                root = root,
                musicRoot = musicRoot,
                outputRoot = outputRoot,
                packageRelativePath = "packages/BEAUTE-T2-2.0.4-rc.1.zip",
                captureDirectory = "captures/ci-beaute-t2",
                expectedTemplateId = "BEAUTE-T2",
                responses = mapOf(
                    "salon" to "Fixture Salon",
                    "ville" to "Kandi",
                    "contact" to "+229 01 00 00 00 00",
                    "canal" to "whatsapp",
                    "contactConfirme" to "true",
                    "prix" to ""
                ),
                outputDirectoryName = "beauty-t2"
            )
        }
        summaries.put(beautyT2)

        val restoration = attempt("RESTAURATION-T1") {
            renderOne(
                engine = engine,
                root = root,
                musicRoot = musicRoot,
                outputRoot = outputRoot,
                packageRelativePath = "packages/RESTAURATION-T1-1.0.0.zip",
                captureDirectory = "captures/ci-restauration-t1",
                expectedTemplateId = "RESTAURATION-T1",
                responses = mapOf(
                    "nom" to "Fixture Restaurant",
                    "produit" to "Plat du jour",
                    "prix" to "2500 FCFA",
                    "whatsapp" to "+229 0100000000",
                    "quartier" to "Kandi",
                    "accroche" to "Fixture de test"
                ),
                outputDirectoryName = "restauration-t1"
            )
        }
        summaries.put(restoration)

        val beauty = attempt("BEAUTE-T1") {
            renderOne(
                engine = engine,
                root = root,
                musicRoot = musicRoot,
                outputRoot = outputRoot,
                packageRelativePath = "packages/BEAUTE-T1-1.0.1.zip",
                captureDirectory = "captures/ci-beaute-t1",
                expectedTemplateId = "BEAUTE-T1",
                responses = mapOf(
                    "salon" to "Fixture Salon",
                    "service" to "Prestation de test",
                    "ville" to "Kandi",
                    "contact" to "+229 01 00 00 00",
                    "prix" to "À partir de 5 000 FCFA"
                ),
                outputDirectoryName = "beauty-t1"
            )
        }
        summaries.put(beauty)

        File(outputRoot, "comparison.json").writeText(JSONObject().apply {
            put("evidence_kind", "android_emulator_full_t1_t2_render_comparison")
            put("fixture_provenance", "CI-only CameraX-compatible test MP4s; no physical capture claim")
            put("engine", "VitrineRenderEngine / Media3 Transformer")
            put("renders", summaries)
        }.toString(2))
        assertTrue("Beauté T2 Android render failed: $beautyT2", beautyT2.optString("render_status") == "SUCCESS")
        assertTrue("Restauration T1 Android render failed: $restoration", restoration.optString("render_status") == "SUCCESS")
        assertTrue("Beauté T1 Android render failed: $beauty", beauty.optString("render_status") == "SUCCESS")
    }

    private fun attempt(templateId: String, block: () -> JSONObject): JSONObject = try {
        block()
    } catch (failure: Throwable) {
        JSONObject().apply {
            put("template_id", templateId)
            put("render_status", "TEST_EXCEPTION")
            put("error_class", failure.javaClass.name)
            put("error_message", failure.message ?: "")
            put("stack_trace", failure.stackTraceToString().take(12_000))
        }
    }

    private fun renderOne(
        engine: VitrineRenderEngine,
        root: File,
        musicRoot: File,
        outputRoot: File,
        packageRelativePath: String,
        captureDirectory: String,
        expectedTemplateId: String,
        responses: Map<String, String>,
        outputDirectoryName: String
    ): JSONObject {
        val zip = File(root, packageRelativePath)
        assertTrue("Missing $expectedTemplateId package: ${zip.path}", zip.isFile && zip.length() > 0L)
        val pkg = TemplatePackageLoader.importZip(
            zipFile = zip,
            storageRoot = File(root, "package-store"),
            musicLibraryRoot = musicRoot
        )
        assertEquals(expectedTemplateId, pkg.templateId)
        assertNotNull("Music profile was not resolved for $expectedTemplateId", pkg.audioProfile)
        val sceneIds = listOf("S1", "S2", "S3", "S4")
        assertEquals(sceneIds, pkg.renderPlan.scenes.map { it.id })
        if (expectedTemplateId == "BEAUTE-T1") {
            val shots = pkg.renderPlan.scenes.flatMap { it.shots }
            assertEquals((1..12).map { "P%02d".format(it) }, shots.map { it.shotId })
            assertEquals(11, pkg.renderPlan.transitions.size)
            assertEquals(listOf(0.48, 0.46, 0.73), shots.takeLast(3).map { it.playbackSpeed })
            assertEquals("beauty_t1_fma_rotation_v1", pkg.renderPlan.audioProfileId)
            assertEquals(
                listOf("fma-279236", "fma-279237", "fma-279239", "fma-265362"),
                pkg.audioProfile!!.tracks.map { it.externalId }
            )
        }
        val t2MinimumCaptureUs = mapOf("S1" to 6_000_000L, "S2" to 8_000_000L,
            "S3" to 7_000_000L, "S4" to 9_000_000L)
        if (expectedTemplateId == "BEAUTE-T2") {
            assertEquals("coiffure-en-etapes", pkg.audioProfile!!.id)
            assertEquals(18, pkg.layeredMontageSpec?.segments?.size)
        }
        assertEquals(900, pkg.renderPlan.totalFrames)
        assertEquals(30, pkg.renderPlan.fps)
        assertEquals(720, pkg.renderPlan.width)
        assertEquals(1280, pkg.renderPlan.height)

        val sessionId = "ci-${expectedTemplateId.lowercase()}"
        val captures = sceneIds.map { sceneId ->
            val video = File(root, "$captureDirectory/$sceneId.mp4")
            assertTrue("Missing $expectedTemplateId $sceneId fixture", video.isFile && video.length() > 0L)
            val probe = AndroidMediaExtractorProbe.probe(video)
                ?: throw AssertionError("Android MediaExtractor could not probe $expectedTemplateId/$sceneId")
            assertTrue("No video stream for $expectedTemplateId/$sceneId", probe.hasVideo)
            assertTrue("No audio test stream for $expectedTemplateId/$sceneId", probe.hasAudio)
            assertTrue("Fixture must be portrait for $expectedTemplateId/$sceneId", probe.height > probe.width)
            (if (expectedTemplateId == "BEAUTE-T2") t2MinimumCaptureUs[sceneId] else null)?.let { minimum ->
                assertTrue(
                    "$expectedTemplateId $sceneId fixture shorter than T2 capture contract: ${probe.durationUs}us < ${minimum}us",
                    probe.durationUs >= minimum
                )
            }
            SceneCaptureDescriptor(
                sessionId = sessionId,
                templateId = pkg.templateId,
                templateVersion = pkg.version,
                sceneId = sceneId,
                localVideoPath = video.absolutePath,
                durationUs = probe.durationUs,
                width = probe.width,
                height = probe.height,
                rotation = probe.rotation,
                audioPresent = probe.hasAudio,
                sha256 = PreFlightValidator.sha256File(video),
                validatedByMerchant = true
            )
        }

        // Exercise the same universal job assembler and package PreFlight used by the app.
        engine.validatePackageJob(
            pkg = pkg,
            sessionId = sessionId,
            responses = responses,
            captures = captures,
            outputDir = File(outputRoot, "$outputDirectoryName-preflight"),
            rotationDbFile = File(outputRoot, "$outputDirectoryName-preflight/rotation.db"),
            visitedScreens = (1..12).toList()
        )

        val output = File(outputRoot, outputDirectoryName).apply { deleteRecursively(); mkdirs() }
        val progressEvents = mutableListOf<JSONObject>()
        val outcome = engine.renderPackage(
            pkg = pkg,
            sessionId = sessionId,
            responses = responses,
            captures = captures,
            outputDir = output,
            rotationDbFile = File(output, "rotation.db"),
            visitedScreens = (1..12).toList(),
            listener = object : com.vitrinevideo.engine.api.RenderListener {
                override fun onProgress(progress: com.vitrinevideo.engine.api.RenderProgress) {
                    progressEvents += JSONObject().apply {
                        put("stage", progress.stage.name)
                        put("percent", progress.percent)
                        put("message", progress.message)
                    }
                }
            }
        )
        if (outcome is RenderOutcome.Failure) {
            val failed = JSONObject().apply {
                put("template_id", expectedTemplateId)
                put("render_status", "FAILED")
                put("stage", outcome.error.stage)
                put("code", outcome.error.code)
                put("message", outcome.error.message)
                put("error_code", outcome.error.errorCode ?: JSONObject.NULL)
                put("cause_class", outcome.error.causeClass ?: JSONObject.NULL)
                put("cause_chain", outcome.error.causeChain ?: JSONObject.NULL)
                put("render_progress", JSONArray(progressEvents))
            }
            File(output, "render-failure.json").writeText(failed.toString(2))
            return failed
        }
        val success = outcome as RenderOutcome.Success
        val mp4 = File(success.result.outputPath)
        assertTrue("$expectedTemplateId output MP4 missing", mp4.isFile && mp4.length() > 0L)
        assertEquals(expectedTemplateId, success.report.templateId)
        assertEquals(900, success.report.frames)
        assertEquals(30, success.report.fps)
        assertEquals(720, success.report.width)
        assertEquals(1280, success.report.height)
        assertEquals(30.0, success.report.durationSec, 0.25)
        assertTrue("Music selection missing for $expectedTemplateId", success.result.musicId?.let { it in 1..4 } == true)
        assertTrue("Music credit missing for $expectedTemplateId", !success.result.musicCredit.isNullOrBlank())

        val outputProbe = AndroidMediaExtractorProbe.probe(mp4)
            ?: throw AssertionError("Android could not probe $expectedTemplateId output")
        assertTrue("Mixed AAC output track missing for $expectedTemplateId", outputProbe.hasAudio)
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(mp4.absolutePath)
        val decodedFrames = JSONArray()
        try {
            val decodeTargets = pkg.layeredMontageSpec?.segments?.map { segment ->
                segment.id to (segment.outputStartFrame + (segment.outputEndFrameExclusive - segment.outputStartFrame) / 2)
            } ?: pkg.renderPlan.scenes.flatMap { it.shots }.map { shot ->
                shot.shotId to (shot.outStartFrame + (shot.outEndFrameExcluded - shot.outStartFrame) / 2)
            }
            decodeTargets.forEach { (shotId, frame) ->
                val timestampUs = frame * 1_000_000L / pkg.renderPlan.fps
                val bitmap = retriever.getFrameAtTime(timestampUs, MediaMetadataRetriever.OPTION_CLOSEST)
                    ?: throw AssertionError("$expectedTemplateId output frame decode failed at $shotId/$frame")
                assertTrue(bitmap.width > 0 && bitmap.height > 0)
                decodedFrames.put(JSONObject().apply {
                    put("shot", shotId)
                    put("frame", frame)
                    put("timestamp_us", timestampUs)
                    put("width", bitmap.width)
                    put("height", bitmap.height)
                })
                bitmap.recycle()
            }
        } finally {
            retriever.release()
        }

        val summary = JSONObject().apply {
            put("template_id", expectedTemplateId)
            put("template_version", pkg.version)
            put("render_status", "SUCCESS")
            put("frames", success.report.frames)
            put("fps", success.report.fps)
            put("width", success.report.width)
            put("height", success.report.height)
            put("duration_s", success.report.durationSec)
            put("audio_stream_present", outputProbe.hasAudio)
            put("selected_music_number", success.result.musicId)
            put("selected_music_credit", success.result.musicCredit)
            put("audio_profile", pkg.audioProfile?.id)
            put("audio_rotation_policy", pkg.audioProfile?.rotationMode)
            put("approved_audio_tracks", JSONArray().apply {
                pkg.audioProfile?.tracks?.forEach { track -> put(JSONObject().apply {
                    put("number", track.number)
                    put("external_id", track.externalId)
                    put("relative_path", track.relativePath)
                    put("sha256", track.sha256)
                }) }
            })
            put("output_bytes", mp4.length())
            put("output_sha256", PreFlightValidator.sha256File(mp4))
            put("capture_metadata", JSONArray().apply {
                captures.forEach { capture -> put(JSONObject().apply {
                    put("scene_id", capture.sceneId)
                    put("width", capture.width)
                    put("height", capture.height)
                    put("rotation", capture.rotation)
                    put("duration_us", capture.durationUs)
                    if (expectedTemplateId == "BEAUTE-T2") {
                        put("contract_minimum_duration_us", t2MinimumCaptureUs.getValue(capture.sceneId))
                    }
                    put("audio_present", capture.audioPresent)
                    put("sha256", capture.sha256)
                }) }
            })
            put("decoded_shot_midpoints", decodedFrames)
            put("physical_device_claim", false)
        }
        File(output, "comparison-result.json").writeText(summary.toString(2))
        return summary
    }
}
