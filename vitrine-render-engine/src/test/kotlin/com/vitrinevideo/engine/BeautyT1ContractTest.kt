package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.BeautyT1ContractParser
import com.vitrinevideo.engine.interpreter.BeautyT1PlanParser
import com.vitrinevideo.engine.interpreter.UniversalJsonInterpreter
import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.security.InternalMusicLibrary
import com.vitrinevideo.engine.timeline.Media3SourceClipWindowCalculator
import com.vitrinevideo.engine.timeline.TimelineEngine
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.MessageDigest

class BeautyT1ContractTest {
    @get:Rule val tmp = TemporaryFolder()
    private val sourceRoot = "test-fixtures/beauty-t1-source/T1/"
    private fun source(path: String) = TestAssetLocator.projectFile(sourceRoot + path).readText()
    private fun musicLibrary() = TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")

    @Test
    fun explicitHistoricalT2MappingPreservesBeautyPlanAndRejectsCommerceCollision() {
        val contractRaw = source("config/t1-beaute.json")
        val planRaw = source("ingenierie/plan.json")
        val validated = BeautyT1ContractParser.validate(JSONObject(contractRaw), JSONObject(planRaw))

        assertEquals("T1_BEAUTE", validated.templateId)
        assertEquals("BEAUTE-T1", validated.packageId)
        assertEquals("1.0.1", validated.version)
        assertEquals(listOf("salon", "service", "ville", "contact", "prix"), validated.fieldIds)
        assertEquals(setOf("salon", "service"), validated.requiredFieldIds)
        assertEquals(listOf("S1", "S2", "S3", "S4"), validated.scenes)
        assertEquals(12, validated.screenIds.size)
        assertEquals("BEAUTE-T1", BeautyT1ContractParser.packageIdForSessionId("BEAUTE-COIFFEUR-T1"))
        assertEquals("BEAUTE-T1", BeautyT1ContractParser.packageIdForSessionId("BEAUTE-COIFFEUSE-T1"))
        assertEquals("BEAUTE-T1", BeautyT1ContractParser.packageIdForSessionId("BEAUTE-ESTHETICIENNE-T1"))
        assertEquals(null, BeautyT1ContractParser.packageIdForSessionId("COMMERCE-T2"))
        assertTrue(validated.plan.sourcePlanJson.isNotBlank())
        assertEquals(JSONObject(planRaw).toString(), JSONObject(validated.plan.sourcePlanJson).toString())
        assertTrue(validated.plan.unknownCapabilities.isEmpty())
        assertTrue(validated.plan.textOverlay != null)
        assertTrue(validated.plan.includeCaptureAudio)
        assertEquals("beauty_t1_fma_rotation_v1", validated.plan.audioProfileId)
        assertEquals(false, JSONObject(planRaw).getJSONObject("audio").getBoolean("enabled"))
        assertEquals("no_stream", JSONObject(planRaw).getJSONObject("audio").getString("policy"))
        assertEquals(listOf("P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08", "P09", "P10", "P11", "P12"),
            validated.plan.scenes.flatMap { it.shots }.map { it.shotId })
        assertEquals(listOf(0.48, 0.46, 0.73), validated.plan.scenes.flatMap { it.shots }.takeLast(3).map { it.playbackSpeed })
        assertEquals(listOf("split_slide", "iris_vert", "cut_geste", "cut_geste", "match_outil", "cut_geste", "iris_vert", "match_profil", "ui_push", "cut_geste", "rail_vert"),
            validated.plan.transitions.map { it.motifId })
        assertTrue(validated.plan.transitions.all { it.sourceParametersJson.isNotBlank() })
        val split = validated.plan.transitions.first { it.motifId == "split_slide" }
        assertEquals(18, split.sourceDurationFrames)
        assertEquals(33, split.startFrame)
        assertEquals(18, split.durationFrames)
        assertEquals(com.vitrinevideo.engine.interpreter.TransitionType.SPLIT_SLIDE, split.type)
        val splitMiddle = com.vitrinevideo.engine.video.TransitionGeometry.evaluate(split, 42)!!
        assertTrue(com.vitrinevideo.engine.video.TransitionGeometry.sampleIncomingAlpha(splitMiddle, 0.25f, 0.25f) > 0f)
        assertTrue(com.vitrinevideo.engine.video.TransitionGeometry.sampleIncomingAlpha(splitMiddle, 0.75f, 0.75f) > 0f)
        assertEquals(listOf(6_000_000L, 7_000_000L, 7_000_000L, 7_000_000L),
            validated.plan.scenes.map { it.minCaptureDurationUs })
        val iris = validated.plan.transitions.first { it.motifId == "iris_vert" }
        assertEquals(144, iris.startFrame)
        assertEquals(12, iris.durationFrames)
        assertEquals(listOf(555.0 / 720.0, 211.0 / 1280.0, 720.0 / 1280.0), iris.geometryParameters)
        val push = validated.plan.transitions.first { it.motifId == "ui_push" }
        assertEquals(625, push.startFrame)
        assertEquals(12, push.durationFrames)
        val irisMiddle = com.vitrinevideo.engine.video.TransitionGeometry.evaluate(iris, 149)!!
        assertTrue(irisMiddle.progressQ in 0f..1f)
    }

    @Test
    fun universalInterpreterMapsFiveFieldsToSourceDefinedPresentationLayers() {
        val plan = UniversalJsonInterpreter.parsePartitionJson(
            source("ingenierie/plan.json"),
            mapOf("config/t1-beaute.json" to source("config/t1-beaute.json"))
        )
        assertEquals(BeautyT1PlanParser.PACKAGE_ID, plan.templateId)
        assertEquals("1.0.1", plan.version)
        assertTrue(plan.unknownCapabilities.isEmpty())
        assertEquals(com.vitrinevideo.engine.interpreter.TransitionType.RADIAL_IRIS,
            plan.transitions.first { it.motifId == "iris_vert" }.type)
        assertEquals(com.vitrinevideo.engine.interpreter.TransitionType.DIAGONAL_PUSH,
            plan.transitions.first { it.motifId == "ui_push" }.type)
        val text = plan.textOverlay!!
        assertEquals(listOf("service"), text.fieldBindings["geste"])
        assertEquals(listOf("service"), text.fieldBindings["geste.prestation"])
        assertEquals(listOf("service"), text.fieldBindings["detail.prestation"])
        assertEquals(listOf("service"), text.fieldBindings["resultat.prestation"])
        assertEquals(listOf("service"), text.fieldBindings["detail"])
        assertEquals(listOf("service"), text.fieldBindings["resultat"])
        assertEquals(listOf("service"), text.fieldBindings["booking_cta"])
        assertEquals(listOf("salon"), text.fieldBindings["action_cta"])
        assertTrue(text.windows.all { it.fieldKey !in setOf("geste", "detail", "resultat", "booking_cta", "action_cta") || it.fieldKey in text.fieldBindings })
        assertEquals(5, JSONObject(source("config/t1-beaute.json")).getJSONObject("merchant_input").getJSONArray("fields").length())
        val lockup = text.windows.first { it.fieldKey == "salon" && it.startFrame == 792 }
        val group = text.motionGroups.first { it.id == lockup.motionGroupId }
        assertEquals("horizontal_mask_reveal", group.motionName)
        assertEquals(12, group.revealEndFrame - group.startFrame)
        assertEquals(6, text.motionGroups.first { it.id == text.windows.first { w -> w.fieldKey == "service" && w.startFrame == 792 }.motionGroupId }.startFrame - 792)
    }

    @Test
    fun beautyAbsoluteSourceWindowsUseFullMedia3SourceDurationAndStayWithinFourCaptures() {
        val validated = BeautyT1ContractParser.validate(
            JSONObject(source("config/t1-beaute.json")),
            JSONObject(source("ingenierie/plan.json"))
        )
        val timeline = TimelineEngine(validated.plan)
        val windows = validated.plan.scenes.flatMap { scene ->
            val sourceDurationUs = requireNotNull(scene.minCaptureDurationUs) + 250_000L
            scene.shots.map { shot ->
                shot to Media3SourceClipWindowCalculator.forShot(shot, timeline, sourceDurationUs)
            }
        }

        assertEquals(12, windows.size)
        for ((shot, window) in windows) {
            assertEquals("Media3 item duration must describe the full camera source",
                validated.plan.scenes.first { it.id == shot.sceneId }.minCaptureDurationUs!! + 250_000L,
                window.sourceDurationUs)
            assertTrue(window.clipStartMs >= 0L)
            assertTrue(window.clipEndMs > window.clipStartMs)
            assertTrue(window.clipEndMs * 1_000L <= window.sourceDurationUs)
            val outputAfterRateUs = (window.clippedSourceDurationUs / shot.playbackSpeed).toLong()
            assertTrue(
                "${shot.shotId} source clip does not map to its planned output duration",
                kotlin.math.abs(outputAfterRateUs - window.plannedOutputDurationUs) <= 50_000L
            )
        }

        val p10 = windows.first { it.first.shotId == "P10" }.second
        assertEquals(7_250_000L, p10.sourceDurationUs)
        assertEquals(5_200L, p10.clipStartMs)
        assertEquals(6_721L, p10.clipEndMs)
        assertEquals(3_166_667L, p10.plannedOutputDurationUs)
        // Regression proof: the former output-duration value was shorter than this absolute
        // source end; Media3 1.5.1 rejects that clipping window for the item.
        assertTrue(p10.clipEndMs * 1_000L > p10.plannedOutputDurationUs)
        assertTrue(p10.clipEndMs * 1_000L <= p10.sourceDurationUs)
    }

    @Test
    fun productionPackageVerifiesItsPlanFontsCatalogAndSingleSharedIdentity() {
        val zip = TestAssetLocator.packageZip("BEAUTE-T1-1.0.1.zip")
        val pkg = TemplatePackageLoader.importZip(zip, tmp.newFolder("beauty-package"), musicLibrary())
        assertEquals("BEAUTE-T1", pkg.templateId)
        assertEquals("1.0.1", pkg.version)
        assertEquals(listOf("salon", "service", "ville", "contact", "prix"), pkg.formSpec.questions.map { it.key })
        assertEquals(listOf("S1", "S2", "S3", "S4"), pkg.renderPlan.scenes.map { it.id })
        assertEquals(listOf("P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08", "P09", "P10", "P11", "P12"),
            pkg.renderPlan.scenes.flatMap { it.shots }.map { it.shotId })
        assertEquals(12, pkg.captureGuides.size * 3)
        val overlay = pkg.renderPlan.textOverlay!!
        assertEquals(setOf("salon", "service", "ville", "contact", "prix"),
            overlay.fieldBindings.keys.intersect(setOf("salon", "service", "ville", "contact", "prix")))
        val merchant = mapOf("salon" to "Studio", "service" to "Tresses", "ville" to "Kandi", "contact" to "", "prix" to "")
        for (key in listOf("geste", "detail", "resultat", "booking_cta")) {
            val window = overlay.windows.first { it.fieldKey == key }
            assertEquals("Tresses", TextFieldResolver.resolveFieldText(window, overlay, merchant))
        }
        val derivedAction = overlay.windows.first { it.fieldKey == "action_cta" }
        assertEquals("Studio", TextFieldResolver.resolveFieldText(derivedAction, overlay, merchant))
        val absentContact = overlay.windows.first { it.fieldKey == "contact" && it.startFrame == 792 }
        assertEquals("", TextFieldResolver.resolveFieldText(absentContact, overlay, merchant))
        val merchantPrice = merchant + ("prix" to "À partir de 2 500 FCFA")
        val priceWindow = overlay.windows.first { it.fieldKey == "prix" }
        assertEquals("À partir de 2 500 FCFA", TextFieldResolver.resolveFieldText(priceWindow, overlay, merchantPrice))
        val bookingChoice = overlay.windows.first { it.fieldKey == "contact_or_service" }
        assertEquals("Tresses", TextFieldResolver.resolveFieldText(bookingChoice, overlay, merchant))
        val withContact = merchant + ("contact" to "+229 01 00 00 00")
        assertEquals("+229 01 00 00 00", TextFieldResolver.resolveFieldText(bookingChoice, overlay, withContact))
        assertEquals("+229 01 00 00 00", TextFieldResolver.resolveFieldText(absentContact, overlay, withContact))
        val actionChoice = overlay.windows.first { it.fieldKey == "contact_or_city" }
        assertEquals("Kandi", TextFieldResolver.resolveFieldText(actionChoice, overlay, merchant))
        assertEquals("+229 01 00 00 00", TextFieldResolver.resolveFieldText(actionChoice, overlay, withContact))
        assertTrue(pkg.renderPlan.includeCaptureAudio)
        assertEquals("beauty_t1_fma_rotation_v1", pkg.renderPlan.audioProfileId)
        assertEquals("beauty_t1_fma_rotation_v1", pkg.audioProfile!!.id)
        assertEquals("1.0.1", pkg.audioProfile!!.version)
        assertEquals(listOf(1, 2, 3, 4), pkg.audioProfile!!.approvedNumbers)
        assertEquals(listOf("fma-279236", "fma-279237", "fma-279239", "fma-265362"),
            pkg.audioProfile!!.tracks.map { it.externalId })
        assertEquals(listOf(0.0, 0.0, 0.0, 0.0),
            pkg.audioProfile!!.tracks.map { it.sourceStartSec })
        assertEquals(listOf(0.0, 0.0, 0.0, 9.837249376906318),
            pkg.audioProfile!!.tracks.map { it.originalSourceStartSec })
        assertEquals(listOf(5, 5, 5, 35), pkg.audioProfile!!.tracks.map { it.fadeInMs })
        val sealedLibrary = InternalMusicLibrary.read(musicLibrary(), "BEAUTE-T1", "1.0.1")!!
        assertEquals(listOf(0.0, 0.0, 0.0, 0.0), sealedLibrary.entries.map { it.startSec })
        assertEquals(listOf(0.0, 0.0, 0.0, 9.837249376906318), sealedLibrary.entries.map { it.originalStartSec })
        assertTrue(sealedLibrary.entries.all { it.sourceSha256?.matches(Regex("^[0-9a-f]{64}$")) == true })
        assertTrue(sealedLibrary.entries.all { it.sha256 != it.sourceSha256 })
        assertEquals(listOf(-20.06, -19.14, -19.77, -20.05), pkg.audioProfile!!.tracks.map { it.targetLufs })
        assertEquals(listOf(-7.21, -4.11, -6.58, -4.55), pkg.audioProfile!!.tracks.map { it.truePeakLimitDbtp })
        assertTrue(pkg.audioProfile!!.tracks.all { it.preMeasuredLufs != null })
        var last: Int? = null
        val cycle = (0..4).map {
            com.vitrinevideo.engine.audio.CyclicRotationAlgorithm.nextTrackNumber(last, pkg.audioProfile!!.approvedNumbers)
                .also { selected -> last = selected }
        }
        assertEquals(listOf(1, 2, 3, 4, 1), cycle)
        assertTrue(pkg.audioProfile!!.mixApproved)
        assertTrue(pkg.audioProfile!!.voiceApproved)
        assertTrue(pkg.resolvePackageRelative("ingenierie/plan.json").isFile)
        assertTrue(pkg.resolvePackageRelative("assets/fonts/PinyonScript-Regular.ttf").isFile)
        val referenceCatalog = JSONObject(pkg.resolvePackageRelative("audio/catalogue-reference.json").readText())
        assertEquals("reference_only_not_a_music_source", referenceCatalog.getString("render_policy"))
        assertFalse(referenceCatalog.getBoolean("media_embedded"))
        val referenceTracks = referenceCatalog.getJSONArray("tracks")
        assertEquals(listOf("fma-279236", "fma-279237", "fma-279239", "fma-265362"),
            (0 until referenceTracks.length()).map { referenceTracks.getJSONObject(it).getString("id") })
        for (i in 0 until referenceTracks.length()) {
            val row = referenceTracks.getJSONObject(i)
            assertEquals("reference_only_no_stream", row.getString("usage"))
            assertEquals("test-fixtures/beauty-t1-source/T1/media/afrobeat/${row.getString("id")}.mp4", row.getString("source_file"))
            assertFalse(pkg.resolvePackageRelative("audio/reference/${row.getString("id")}.mp4").exists())
        }
        listOf("BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T1", "BEAUTE-ESTHETICIENNE-T1").forEach { sessionId ->
            assertTrue(BeautyT1ContractParser.isCompatiblePackageIdentity(pkg.templateId, sessionId))
        }
        assertFalse(BeautyT1ContractParser.isCompatiblePackageIdentity(pkg.templateId, "COMMERCE-T2"))
    }

    @Test
    fun canonicalSourceFilesAndFourCatalogueMediaHashesStayIntact() {
        listOf("config/t1-beaute.json", "ingenierie/plan.json").forEach { relative ->
            assertTrue(TestAssetLocator.projectFile(sourceRoot + relative).isFile)
        }
        val catalogue = JSONObject(source("ingenierie/afrobeat.json"))
        val recipe = JSONObject(source("ingenierie/recette-sonore.json"))
        val rushManifest = JSONObject(source("ingenierie/manifest-rushs.json"))
        val rushes = rushManifest.getJSONArray("prises")
        assertEquals(listOf("S1", "S2", "S3", "S4"), (0 until rushes.length()).map { rushes.getJSONObject(it).getString("id") })
        assertEquals(listOf(6, 7, 7, 7), (0 until rushes.length()).map { rushes.getJSONObject(it).getInt("duree") })
        val rushValidation = JSONObject(source("ingenierie/recette-video.json"))
        for (i in 0 until rushes.length()) {
            val rush = rushes.getJSONObject(i)
            val id = rush.getString("id")
            assertTrue(rush.getString("sha256").matches(Regex("^[0-9a-f]{64}$")))
            assertTrue(rush.getJSONObject("source").getString("licence").contains("pexels.com/license"))
            val media = TestAssetLocator.projectFile(sourceRoot + "media/$id.mp4")
            assertTrue("Official source rush missing: $id", media.isFile)
            val mediaSha = MessageDigest.getInstance("SHA-256").digest(media.readBytes())
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            assertEquals("Source rush hash mismatch for $id", rush.getString("sha256"), mediaSha)
            assertEquals(rushValidation.getJSONObject("prises").getJSONObject(id).getLong("bytes"), media.length())
            assertEquals(0, rushValidation.getJSONObject("prises").getJSONObject(id).getInt("audio_streams"))
        }
        val entries = catalogue.getJSONArray("pistes")
        val recipeTracks = recipe.getJSONArray("pistes")
        val mediaHashes = JSONObject(source("ingenierie/media-hashes.json")).getJSONArray("files")
        assertEquals(4, entries.length())
        assertEquals(4, recipeTracks.length())
        assertEquals(4, mediaHashes.length())
        assertEquals(listOf("fma-279236", "fma-279237", "fma-279239", "fma-265362"),
            (0 until entries.length()).map { entries.getJSONObject(it).getString("id") })
        for (i in 0 until entries.length()) {
            val track = entries.getJSONObject(i)
            val result = recipeTracks.getJSONObject(i)
            val verified = mediaHashes.getJSONObject(i)
            assertEquals(track.getString("id"), result.getString("id"))
            assertEquals(track.getString("id"), verified.getString("id"))
            assertEquals(result.getString("video_sha256"), verified.getString("sha256"))
            assertEquals("https://creativecommons.org/licenses/by/4.0/", track.getString("licence"))
            assertEquals("non-verifie", track.getString("content_id"))
            assertEquals(verified.getString("license"), track.getString("licence"))
        }
        assertEquals("PASS", recipe.getString("resultat"))
        assertFalse("The source T1 master is intentionally silent", recipe.getString("master_sha256").isBlank())
    }
}
