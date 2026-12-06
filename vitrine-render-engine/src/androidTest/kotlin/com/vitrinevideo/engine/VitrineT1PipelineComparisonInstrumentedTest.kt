package com.vitrinevideo.engine

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vitrinevideo.engine.api.RenderOutcome
import com.vitrinevideo.engine.api.VitrineRenderEngine
import com.vitrinevideo.engine.capture.AndroidMediaExtractorProbe
import com.vitrinevideo.engine.timeline.PreFlightValidator
import com.vitrinevideo.engine.capture.SceneCaptureDescriptor
import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteOrder

/**
 * Runs the package -> preflight -> universal engine -> Media3 export path for
 * T2 in its isolated test, and separately for the validated Restauration T1 and
 * official-source Beauté T1 comparison cases.
 * The pushed clips are engineering-only CameraX-compatible MP4 fixtures, not
 * founder footage and not evidence of physical-device behaviour.
 */
@RunWith(AndroidJUnit4::class)
class VitrineT1PipelineComparisonInstrumentedTest {
    @Test
    fun rendersBeautyT2WithDedicatedMedia3AudioSequence() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.filesDir, "t1_render_fixture")
        assertTrue("CI fixture root missing: ${root.path}", root.isDirectory)
        val outputRoot = File(root, "android_evidence").apply { mkdirs() }
        val beautyT2 = renderOne(
            engine = VitrineRenderEngine(context),
            root = root,
            musicRoot = File(root, "music"),
            outputRoot = outputRoot,
            packageRelativePath = "packages/BEAUTE-T2-2.0.4-rc.1.zip",
            captureDirectory = "captures/ci-beaute-t2",
            expectedTemplateId = "BEAUTE-T2",
            responses = mapOf(
                "salon" to "Fixture Salon",
                "ville" to "Kandi",
                "contact" to "+229 01 00 00 00 00",
                "prix" to "5000"
            ),
            outputDirectoryName = "beauty-t2"
        )
        assertEquals("SUCCESS", beautyT2.optString("render_status"))
        assertEquals(18, beautyT2.getInt("segment_count"))
        assertEquals(23, beautyT2.getInt("layer_count"))
        assertEquals(7, beautyT2.getInt("impact_count"))
        assertEquals(18, beautyT2.getJSONArray("decoded_shot_midpoints").length())
        assertTrue(beautyT2.getBoolean("audio_stream_present"))
        assertEquals("audio/mp4a-latm", beautyT2.getString("audio_mime"))
        assertEquals(48_000, beautyT2.getInt("audio_sample_rate_hz"))
        assertEquals(2, beautyT2.getInt("audio_channel_count"))
        assertEquals(2, beautyT2.getInt("aac_profile")) // MediaCodecInfo.CodecProfileLevel.AACObjectLC
        assertTrue("Media3 audio format trace missing", beautyT2.getBoolean("composition_pcm_contract"))
    }

    @Test
    fun rendersRestaurationAndBeautyT1ThroughTheExistingMedia3Pipeline() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.filesDir, "t1_render_fixture")
        assertTrue("CI fixture root missing: ${root.path}", root.isDirectory)
        val musicRoot = File(root, "music")
        val outputRoot = File(root, "android_evidence").apply { mkdirs() }
        val engine = VitrineRenderEngine(context)
        val summaries = JSONArray()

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
            put("evidence_kind", "android_emulator_restoration_beauty_t1_render_comparison")
            put("fixture_provenance", "CI-only CameraX-compatible test MP4s; no physical capture claim")
            put("engine", "VitrineRenderEngine / Media3 Transformer")
            put("renders", summaries)
        }.toString(2))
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

    private fun decodeAudioPeak(mp4: File, audioFormat: MediaFormat): Int {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        try {
            extractor.setDataSource(mp4.absolutePath)
            val audioTrack = (0 until extractor.trackCount).first { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            }
            extractor.selectTrack(audioTrack)
            val mime = audioFormat.getString(MediaFormat.KEY_MIME)
                ?: throw AssertionError("AAC output MIME missing")
            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(audioFormat, null, null, 0)
            decoder.start()
            var inputDone = false
            var outputDone = false
            var peak = 0
            val info = MediaCodec.BufferInfo()
            val deadline = System.currentTimeMillis() + 60_000L
            while (!outputDone && System.currentTimeMillis() < deadline) {
                if (!inputDone) {
                    val inputIndex = decoder.dequeueInputBuffer(10_000)
                    if (inputIndex >= 0) {
                        val input = decoder.getInputBuffer(inputIndex)
                            ?: throw AssertionError("AAC decoder input buffer unavailable")
                        input.clear()
                        val size = extractor.readSampleData(input, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, extractor.sampleFlags)
                            extractor.advance()
                        }
                    }
                }
                val outputIndex = decoder.dequeueOutputBuffer(info, 10_000)
                if (outputIndex >= 0) {
                    if (info.size > 0) {
                        val output = decoder.getOutputBuffer(outputIndex)
                            ?: throw AssertionError("AAC decoder output buffer unavailable")
                        output.position(info.offset)
                        output.limit(info.offset + info.size)
                        val outputFormat = decoder.outputFormat
                        val pcmEncoding = if (outputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                            outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        } else 2
                        if (pcmEncoding == 4) {
                            val samples = output.slice().order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
                            while (samples.hasRemaining()) {
                                peak = maxOf(peak, (kotlin.math.abs(samples.get()) * 32767f).toInt())
                            }
                        } else {
                            val samples = output.slice().order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            while (samples.hasRemaining()) peak = maxOf(peak, kotlin.math.abs(samples.get().toInt()))
                        }
                    }
                    outputDone = (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                    decoder.releaseOutputBuffer(outputIndex, false)
                }
            }
            assertTrue("AAC audio decode did not reach end-of-stream", outputDone)
            return peak
        } finally {
            runCatching { decoder?.stop() }
            decoder?.release()
            extractor.release()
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
            assertFalse("T2 capture audio must not be mixed", pkg.renderPlan.includeCaptureAudio)
            assertEquals(18, pkg.layeredMontageSpec?.segments?.size)
            assertEquals(23, pkg.layeredMontageSpec?.layerCount)
            assertEquals(7, pkg.layeredMontageSpec?.impacts?.size)
            val overlay = pkg.renderPlan.textOverlay!!
            assertTrue("T2 text overlay has no progressive windows", overlay.windows.isNotEmpty())
            assertEquals(setOf("salon", "ville", "contact", "prix"), responses.keys)
            assertTrue(TextFieldResolver.resolveFieldText(overlay.windows.first { it.fieldKey == "signature" }, overlay, responses).contains("Fixture Salon"))
            assertTrue(TextFieldResolver.resolveFieldText(overlay.windows.first { it.fieldKey == "signature" }, overlay, responses).contains("Kandi"))
            assertTrue(TextFieldResolver.resolveFieldText(overlay.windows.first { it.fieldKey == "contact" }, overlay, responses).contains("+229"))
            val priceWindow = overlay.windows.first { it.fieldKey == "prix" }
            val renderedPrice = TextFieldResolver.resolveFieldText(priceWindow, overlay, responses)
            assertTrue(renderedPrice.startsWith("À partir de"))
            assertTrue(renderedPrice.contains("5") && renderedPrice.contains("FCFA"))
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
        val t2EditorialVariant = if (expectedTemplateId == "BEAUTE-T2") {
            val track = success.result.musicId ?: throw AssertionError("T2 selected music missing")
            assertTrue("T2 selected unapproved music number $track", track in 1..4)
            val variant = "ABCD"[track - 1].toString()
            val overlay = pkg.renderPlan.textOverlay!!
            val work = overlay.windows.first { it.fieldKey == "editorial_work" }
            val resolved = TextFieldResolver.resolveFieldText(work, overlay, mapOf("__editorial_variant" to variant))
            assertEquals(work.editorialVariants[variant], resolved)
            variant
        } else null

        val outputProbe = AndroidMediaExtractorProbe.probe(mp4)
            ?: throw AssertionError("Android could not probe $expectedTemplateId output")
        assertTrue("Mixed AAC output track missing for $expectedTemplateId", outputProbe.hasAudio)
        val audioFormats = mutableListOf<MediaFormat>()
        val outputExtractor = MediaExtractor()
        try {
            outputExtractor.setDataSource(mp4.absolutePath)
            for (trackIndex in 0 until outputExtractor.trackCount) {
                val format = outputExtractor.getTrackFormat(trackIndex)
                if (format.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                    audioFormats += format
                }
            }
        } finally {
            outputExtractor.release()
        }
        var audioPcmPeak = 0
        if (expectedTemplateId == "BEAUTE-T2") {
            assertEquals("T2 must mux exactly one audio track", 1, audioFormats.size)
            val audioFormat = audioFormats.single()
            assertEquals("audio/mp4a-latm", audioFormat.getString(MediaFormat.KEY_MIME))
            assertEquals(48_000, audioFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE))
            assertEquals(2, audioFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT))
            assertEquals(
                MediaCodecInfo.CodecProfileLevel.AACObjectLC,
                audioFormat.getInteger(MediaFormat.KEY_AAC_PROFILE)
            )
            audioPcmPeak = decodeAudioPeak(mp4, audioFormat)
            assertTrue("T2 AAC decodes to silence; approved music mix is missing (peak=$audioPcmPeak)", audioPcmPeak > 100)
        }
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
            if (expectedTemplateId == "BEAUTE-T2") {
                val audioFormat = audioFormats.single()
                put("audio_mime", audioFormat.getString(MediaFormat.KEY_MIME))
                put("audio_sample_rate_hz", audioFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE))
                put("audio_channel_count", audioFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT))
                put("aac_profile", audioFormat.getInteger(MediaFormat.KEY_AAC_PROFILE))
                put("composition_pcm_contract", audioFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE) == 48_000 &&
                    audioFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT) == 2 &&
                    audioFormat.getInteger(MediaFormat.KEY_AAC_PROFILE) == MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                put("decoded_audio_pcm_peak", audioPcmPeak)
                put("segment_count", pkg.layeredMontageSpec?.segments?.size ?: 0)
                put("layer_count", pkg.layeredMontageSpec?.layerCount ?: 0)
                put("impact_count", pkg.layeredMontageSpec?.impacts?.size ?: 0)
                put("editorial_text_window_count", pkg.renderPlan.textOverlay?.windows?.size ?: 0)
                put("commercial_response_keys", JSONArray(responses.keys.sorted()))
            }
            put("selected_music_number", success.result.musicId)
            if (t2EditorialVariant != null) put("editorial_variant", t2EditorialVariant)
                put("selected_music_credit", success.result.musicCredit)
                put("capture_audio_included", pkg.renderPlan.includeCaptureAudio)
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
