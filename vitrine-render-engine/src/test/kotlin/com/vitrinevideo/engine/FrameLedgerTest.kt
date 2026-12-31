package com.vitrinevideo.engine

import com.vitrinevideo.engine.interpreter.CutSegmentSpec
import com.vitrinevideo.engine.interpreter.RenderPlan
import com.vitrinevideo.engine.interpreter.SceneSpec
import com.vitrinevideo.engine.pkg.TemplatePackageLoader
import com.vitrinevideo.engine.timeline.FrameLedger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Phase 0 Motion Design : le ledger de frames est dérivé du plan seul
 * (jamais inventé). Ces tests figent l'arithmétique sur des plans
 * synthétiques, puis vérifient les invariants sur les ledgers des neuf
 * packages réels livrés dans l'application.
 */
class FrameLedgerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun planOf(short: CutSegmentSpec, totalFrames: Int): RenderPlan = RenderPlan(
        templateId = "TEST-LEDGER",
        version = "1.0.0",
        fps = 30,
        width = 720,
        height = 1280,
        totalFrames = totalFrames,
        scenes = listOf(SceneSpec(short.sceneId, short.outStartFrame, short.outEndFrameExcluded, shots = listOf(short))),
        transitions = emptyList(),
        textOverlay = null,
        colorMode = "source_native",
        audioProfileId = "test-ledger",
        requiredCapabilities = emptySet(),
        unknownCapabilities = emptyList()
    )

    @Test
    fun frozenTailIsAccountedSeparatelyFromLiveFrames() {
        val shot = CutSegmentSpec(
            shotId = "P1", sceneId = "S1",
            sourceInFrame = 0, sourceOutFrame = 900,
            outStartFrame = 0, outEndFrameExcluded = 900,
            freezeTailFrames = 115
        )
        val ledger = FrameLedger.from(planOf(shot, totalFrames = 900))
        assertEquals(900, ledger.planTotalFrames)
        assertEquals(900, ledger.shotsOutputFrames)
        assertEquals(115, ledger.frozenFrames)
        assertEquals(785, ledger.liveOutputFrames)
        assertEquals(785, ledger.sourceFramesSampledDistinct)
        assertEquals(785, ledger.freezeStartFrame)
        assertEquals(899, ledger.lastFrame)
        assertNull(ledger.ctaStartFrame)
    }

    @Test
    fun slowMotionSharesSourceFrames() {
        val shot = CutSegmentSpec(
            shotId = "P1", sceneId = "S1",
            sourceInFrame = 0, sourceOutFrame = 900,
            outStartFrame = 0, outEndFrameExcluded = 100,
            playbackSpeed = 0.5
        )
        val ledger = FrameLedger.from(planOf(shot, totalFrames = 100))
        // floor(i * 0.5) pour i dans 0..99 donne les indices source 0..49 : 50 images distinctes.
        assertEquals(50, ledger.sourceFramesSampledDistinct)
        assertEquals(50, ledger.sourceRangeRequired)
        assertEquals(900, ledger.sourceRangeDeclared)
        assertEquals(850, ledger.declaredBeyondRequired)
    }

    @Test
    fun fastPlaybackSkipsSourceFrames() {
        val shot = CutSegmentSpec(
            shotId = "P1", sceneId = "S1",
            sourceInFrame = 0, sourceOutFrame = 900,
            outStartFrame = 0, outEndFrameExcluded = 10,
            playbackSpeed = 2.0
        )
        val ledger = FrameLedger.from(planOf(shot, totalFrames = 10))
        assertEquals(10, ledger.sourceFramesSampledDistinct)
        // Dernière frame live : floor(9 * 2) = 18 -> plage requise 19.
        assertEquals(19, ledger.sourceRangeRequired)
    }

    @Test
    fun multiScenePlanSumsShots() {
        val plan = RenderPlan(
            templateId = "TEST-LEDGER",
            version = "1.0.0",
            fps = 30,
            width = 720,
            height = 1280,
            totalFrames = 420,
            scenes = listOf(
                SceneSpec("S1", 0, 180, shots = listOf(CutSegmentSpec("P1", "S1", 0, 180, 0, 180))),
                SceneSpec("S2", 180, 420, shots = listOf(CutSegmentSpec("P2", "S2", 0, 240, 180, 420)))
            ),
            transitions = emptyList(),
            textOverlay = null,
            colorMode = "source_native",
            audioProfileId = "test-ledger",
            requiredCapabilities = emptySet(),
            unknownCapabilities = emptyList()
        )
        val ledger = FrameLedger.from(plan)
        assertEquals(420, ledger.shotsOutputFrames)
        assertEquals(420, ledger.liveOutputFrames)
        assertEquals(420, ledger.sourceFramesSampledDistinct)
        assertEquals(419, ledger.lastFrame)
    }

    @Test
    fun allNineDeliveredPackagesProduceConsistentLedgers() {
        val zipNames = listOf(
            "BEAUTE-T1-1.0.1.zip",
            "COMMERCE-T1-2.0.0.zip",
            "COMMERCE-T2-1.0.0.zip",
            "COMMERCE-T3-1.0.0.zip",
            "COMMERCE-T4-1.0.0.zip",
            "RESTAURATION-T1-1.0.0.zip",
            "RESTAURATION-T2-1.0.0.zip",
            "RESTAURATION-T3-1.0.0.zip",
            "RESTAURATION-T5-1.0.0.zip"
        )
        zipNames.forEachIndexed { index, zipName ->
            val zip = TestAssetLocator.packageZip(zipName)
            val destDir = tmp.newFolder("ledger-$index")
            // BEAUTE-T1 exige la bibliothèque musicale interne scellée (même motif que BeautyT1ContractTest).
            val pkg = if (zipName.startsWith("BEAUTE")) {
                TemplatePackageLoader.importZip(
                    zip, destDir,
                    TestAssetLocator.projectFile("vitrine-video-app/src/main/assets/music")
                )
            } else {
                TemplatePackageLoader.importZip(zip, destDir)
            }
            val ledger = FrameLedger.from(pkg.renderPlan)
            assertEquals("$zipName : totalFrames contractuel", 900, ledger.planTotalFrames)
            assertEquals("$zipName : les plans couvrent le film entier", 900, ledger.shotsOutputFrames)
            assertEquals(
                "$zipName : live + gelées = sorties",
                ledger.shotsOutputFrames,
                ledger.liveOutputFrames + ledger.frozenFrames
            )
            assertTrue(
                "$zipName : images source distinctes <= frames live",
                ledger.sourceFramesSampledDistinct <= ledger.liveOutputFrames
            )
            assertTrue("$zipName : plage requise >= 0", ledger.sourceRangeRequired >= 0)
            assertTrue("$zipName : plage déclarée >= 0", ledger.sourceRangeDeclared >= 0)
            assertEquals("$zipName : dernière frame", 899, ledger.lastFrame)
            ledger.freezeStartFrame?.let { start ->
                assertTrue("$zipName : début de gel dans le film", start in 0 until 900)
            }
            ledger.ctaStartFrame?.let { start ->
                assertTrue("$zipName : début CTA dans le film", start in 0 until 900)
            }
        }
    }
}
