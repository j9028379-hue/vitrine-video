package com.vitrinevideo.engine

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.zip.ZipFile

/**
 * Corrective typographie V2 : planchers de lisibilité par rôle commercial
 * (copie uniquement, maître jamais muté), diagnostic précis quand la taille
 * lisible ne tient pas dans la fenêtre, réparation d'entassement à
 * déplacement minimal des fenêtres simultanées qui se chevauchent, et
 * préservation des paramètres déclarés des transitions R-T3 dont les modes
 * moteur 18/19 viennent d'être implémentés (mode 20 couvert par l'overlay
 * temporel, matte sujet non déclaré de façon fiable).
 */
class TypographyCorrectiveV2Test {

    private val fakeMeasure: (String, Float) -> Float = { text, size -> text.length * size * 0.52f }

    private fun style(fontSize: Double, maxWidth: Double = 610.0, spacingRatio: Double = 1.08) = com.vitrinevideo.engine.interpreter.TextStyleSpec(
        fontSizePx = fontSize,
        maxWidthPx = maxWidth,
        lineSpacingPx = fontSize * spacingRatio,
        twoLineBaseY = 600.0,
        singleLineBaseY = 650.0,
        emRefPx = fontSize
    )

    private fun window(
        fieldKey: String,
        override: com.vitrinevideo.engine.interpreter.TextStyleSpec? = null,
        startFrame: Int = 0,
        endFrameExcluded: Int = 180,
        customY: Double? = 700.0,
        centerX: Double? = 360.0,
        templateLines: List<String>? = null,
        textKind: String? = null,
        minFontSizePx: Double? = null
    ) = com.vitrinevideo.engine.interpreter.TextWindowSpec(
        startFrame = startFrame,
        endFrameExcluded = endFrameExcluded,
        fieldKey = fieldKey,
        entryAnim = com.vitrinevideo.engine.interpreter.TextEntryAnim.FONDU,
        customY = customY,
        centerX = centerX,
        maxLines = 2,
        maxHeightPx = null,
        fontRelativePath = "fonts/test.ttf",
        inkColorHex = "#FFFFFF",
        overrideStyle = override,
        templateLines = templateLines,
        textKind = textKind,
        minFontSizePx = minFontSizePx
    )

    private fun spec(windows: List<com.vitrinevideo.engine.interpreter.TextWindowSpec>, default: com.vitrinevideo.engine.interpreter.TextStyleSpec = style(75.0, 664.0, 1.12)) = com.vitrinevideo.engine.interpreter.TextOverlaySpec(
        fontFamily = "serif",
        fontWeight = 400,
        fontRelativePath = "fonts/test.ttf",
        colorHex = "#FFF5E0",
        defaultStyle = default,
        endSectionStyle = null,
        endSectionStartFrame = null,
        exportBand = com.vitrinevideo.engine.interpreter.BandExportSpec(0, 820),
        relief = com.vitrinevideo.engine.interpreter.TextReliefSpec("rgba(45,28,21,0.72)", 2.0, 4.0, 2.5, "rgba(45,28,21,1.0)", 3.2),
        wave = null,
        fieldBindings = mapOf(
            "nom" to listOf("nom"), "produit" to listOf("produit"), "prix" to listOf("prix"),
            "whatsapp" to listOf("whatsapp"), "quartier" to listOf("quartier"), "accroche" to listOf("accroche")
        ),
        maxLinesByField = emptyMap(),
        windows = windows
    )

    @Test
    fun roleFloorsRaiseStartSizesAndBecomeFittingMinimumsOnTheCopyOnly() {
        val master = spec(
            listOf(
                window("nom", override = style(30.0)),
                window("produit", override = style(30.0)),
                window("prix", override = style(26.0)),
                window("whatsapp", override = style(30.0)),
                window("quartier", override = style(26.0)),
                window("accroche", override = style(30.0)),
                window("cta", override = style(29.0), templateLines = listOf("COMMANDER MAINTENANT")),
                window("prix", override = style(60.0))
            )
        )
        val copy = com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.applyToSpec(master)
        val byIndex = copy.windows

        assertEquals(40.0, byIndex[0].overrideStyle!!.fontSizePx, 0.001)   // SHOP_NAME
        assertEquals(40.0, byIndex[1].overrideStyle!!.fontSizePx, 0.001)   // PRODUCT
        assertEquals(44.0, byIndex[2].overrideStyle!!.fontSizePx, 0.001)   // PRICE
        assertEquals(40.0, byIndex[3].overrideStyle!!.fontSizePx, 0.001)   // PHONE
        assertEquals(32.0, byIndex[4].overrideStyle!!.fontSizePx, 0.001)   // DISTRICT
        assertEquals(36.0, byIndex[5].overrideStyle!!.fontSizePx, 0.001)   // CATCHPHRASE
        assertEquals(36.0, byIndex[6].overrideStyle!!.fontSizePx, 0.001)   // CALL_TO_ACTION fixe
        // Déjà au-dessus du plancher du rôle : taille déclarée exacte conservée.
        assertEquals(60.0, byIndex[7].overrideStyle!!.fontSizePx, 0.001)
        // Le plancher du rôle devient le minimum de fitting sur la copie...
        assertEquals(40.0, byIndex[0].minFontSizePx!!, 0.001)
        assertEquals(44.0, byIndex[2].minFontSizePx!!, 0.001)
        // ...sans jamais abaisser un minimum déclaré supérieur (contrat JSON).
        val withHigherDeclaredMin = spec(listOf(window("produit", override = style(84.0), minFontSizePx = 52.0)))
        val adjusted = com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.applyToSpec(withHigherDeclaredMin).windows.single()
        assertEquals(52.0, adjusted.minFontSizePx!!, 0.001)
        // Le maître n'est jamais muté.
        assertEquals(30.0, master.windows[0].overrideStyle!!.fontSizePx, 0.001)
        assertNull(master.windows[0].minFontSizePx)
        assertEquals(26.0, master.windows[2].overrideStyle!!.fontSizePx, 0.001)
    }

    @Test
    fun rolesAreDerivedFromContractDataOnly() {
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.PHONE, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("whatsapp")))
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.PHONE, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("numero")))
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.PRICE, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("texte", textKind = "prix")))
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.PROMOTION, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("texte", textKind = "annonce")))
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.TITLE, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("texte", textKind = "detail")))
        assertEquals(
            com.vitrinevideo.engine.graphics.TypographyRole.CALL_TO_ACTION,
            com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("cta", templateLines = listOf("COMMANDER MAINTENANT")))
        )
        // Un modèle avec placeholder n'est pas du texte fixe : aucun rôle inventé.
        assertEquals(
            com.vitrinevideo.engine.graphics.TypographyRole.UNKNOWN,
            com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("produit_libre", templateLines = listOf("{produit}")))
        )
        assertEquals(com.vitrinevideo.engine.graphics.TypographyRole.UNKNOWN, com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.roleOf(window("champ_inconnu")))
    }

    @Test
    fun sharedStyleWindowGetsPerWindowOverrideOnlyWhenRoleFloorRequiresIt() {
        val master = spec(
            listOf(window("nom"), window("divers")),
            default = style(32.0, 624.0, 1.15)
        )
        val copy = com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy.applyToSpec(master)
        // nom : style partagé 32 -> 36.8 (V1) encore sous le plancher SHOP_NAME (40)
        // => overrideStyle matérialisé sur la copie de la fenêtre uniquement.
        assertEquals(40.0, copy.windows[0].overrideStyle!!.fontSizePx, 0.001)
        assertEquals(40.0, copy.windows[0].minFontSizePx!!, 0.001)
        // divers : UNKNOWN (plancher 28) déjà couvert par le style partagé relevé.
        assertNull(copy.windows[1].overrideStyle)
        assertEquals(32.0 * 1.15, copy.defaultStyle.fontSizePx, 0.001)
        assertNull(master.windows[0].overrideStyle)
    }

    @Test
    fun fittingDiagnosticIsAttachedPerWindowWhenLegibleSizeCannotFit() {
        val cramped = window("prix", override = style(44.0, 200.0, 1.08), minFontSizePx = 44.0)
        val master = spec(listOf(cramped))
        // Texte court qui tient : aucun diagnostic sur SA fenêtre résolue.
        val fittingLayout = com.vitrinevideo.engine.graphics.TextFieldResolver.layoutWindow(
            cramped, master, mapOf("prix" to "500"), fakeMeasure
        )!!
        assertNull(fittingLayout.fittingDiagnostic)
        // Texte long à la taille plancher du rôle : diagnostic porté par la
        // fenêtre elle-même (pas d'état global pouvant fuiter d'un rendu à
        // l'autre), sans le contenu commercial (longueur seule).
        val longText = "Deux mille cinq cents francs CFA seulement"
        val layout = com.vitrinevideo.engine.graphics.TextFieldResolver.layoutWindow(
            cramped, master,
            mapOf("prix" to longText),
            fakeMeasure
        )!!
        assertEquals(44f, layout.fontSizePx, 0.001f)
        val diagnostic = layout.fittingDiagnostic
        assertNotNull(diagnostic)
        assertEquals("prix", diagnostic!!.fieldKey)
        assertEquals(longText.length, diagnostic.textLength)
        assertEquals(44f, diagnostic.minimumSizePx, 0.001f)
        assertTrue(diagnostic.widestLinePx > diagnostic.maxWidthPx)
        assertEquals("0..180", diagnostic.frames)
        // La fenêtre ajustée précédemment ne porte toujours aucun diagnostic.
        assertNull(fittingLayout.fittingDiagnostic)
    }

    private fun resolved(w: com.vitrinevideo.engine.interpreter.TextWindowSpec, lines: List<String>, size: Float, baseY: Float) =
        com.vitrinevideo.engine.graphics.ResolvedTextWindow(spec = w, lines = lines, fontSizePx = size, baseY = baseY)

    private fun restTop(rw: com.vitrinevideo.engine.graphics.ResolvedTextWindow, master: com.vitrinevideo.engine.interpreter.TextOverlaySpec): Float {
        val step = com.vitrinevideo.engine.graphics.TextFieldResolver.lineSpacingPxAt(rw.spec, master, rw.fontSizePx)
        val centerOffset = maxOf(0, rw.lines.size - 2) / 2f
        return rw.baseY + rw.shiftYPx - centerOffset * step - rw.fontSizePx * 1.15f
    }

    private fun restBottom(rw: com.vitrinevideo.engine.graphics.ResolvedTextWindow, master: com.vitrinevideo.engine.interpreter.TextOverlaySpec): Float {
        val step = com.vitrinevideo.engine.graphics.TextFieldResolver.lineSpacingPxAt(rw.spec, master, rw.fontSizePx)
        val centerOffset = maxOf(0, rw.lines.size - 2) / 2f
        return rw.baseY + rw.shiftYPx + (maxOf(0, rw.lines.size - 1) - centerOffset) * step + rw.fontSizePx * 0.45f
    }

    @Test
    fun overlapRepairSeparatesSimultaneousStackWithMinimalDisplacement() {
        // Pile de fin type R-T1 G05 : produit 2 lignes, CTA fixe, prix, téléphone.
        val produitW = window("produit", override = style(84.0), startFrame = 810, endFrameExcluded = 900, customY = 700.0)
        val ctaW = window("cta", override = style(35.0), startFrame = 810, endFrameExcluded = 900, customY = 781.0)
        val prixW = window("prix", override = style(26.0), startFrame = 810, endFrameExcluded = 900, customY = 844.0)
        val phoneW = window("whatsapp", override = style(34.0), startFrame = 810, endFrameExcluded = 900, customY = 883.0)
        val master = spec(listOf(produitW, ctaW, prixW, phoneW))
        val laidOut = listOf(
            resolved(produitW, listOf("Riz gras au poulet", "fermier du village"), 52f, 700f),
            resolved(ctaW, listOf("COMMANDER MAINTENANT"), 40f, 781f),
            resolved(prixW, listOf("2 500 F CFA"), 28f, 844f),
            resolved(phoneW, listOf("01 95 44 22 81"), 39f, 883f)
        )
        val repaired = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(laidOut, master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        // Plus aucun chevauchement vertical au repos entre fenêtres simultanées.
        val byBaseY = repaired.sortedBy { it.baseY }
        for (i in 0 until byBaseY.size - 1) {
            val gap = restTop(byBaseY[i + 1], master) - restBottom(byBaseY[i], master)
            assertTrue("écart résiduel $gap entre ${byBaseY[i].spec.fieldKey} et ${byBaseY[i + 1].spec.fieldKey}", gap >= -0.001f)
        }
        // Déplacement minimal : la première fenêtre du cluster ne bouge pas,
        // « COMMANDER MAINTENANT » est conservé tel quel (texte + police + taille).
        assertSame(laidOut[0], repaired[0])
        assertTrue(repaired[1].shiftYPx > 0f)
        assertEquals(listOf("COMMANDER MAINTENANT"), repaired[1].lines)
        assertEquals(40f, repaired[1].fontSizePx, 0.001f)
        // Le rendu reste dans le canvas.
        assertTrue(repaired.all { restBottom(it, master) <= 1280f && restTop(it, master) >= 0f })
    }

    @Test
    fun overlapRepairLeavesConformingSequentialAndSideBySideWindowsUntouched() {
        val aW = window("produit", override = style(60.0), startFrame = 0, endFrameExcluded = 180, customY = 500.0)
        val bW = window("prix", override = style(60.0), startFrame = 0, endFrameExcluded = 180, customY = 560.0)
        val master = spec(listOf(aW, bW))
        val a = resolved(aW, listOf("Plat du jour"), 60f, 500f)
        val b = resolved(bW, listOf("2 500"), 60f, 560f)
        // Même bande verticale mais colonnes horizontales disjointes : intacts.
        val left = resolved(aW.copy(centerX = 150.0), listOf("Plat"), 60f, 500f)
        val right = resolved(bW.copy(centerX = 570.0), listOf("2 500"), 60f, 530f)
        val sideBySide = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(listOf(left, right), master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        assertSame(left, sideBySide[0])
        assertSame(right, sideBySide[1])
        // Séquentiels (pas de recouvrement temporel) : intacts malgré le chevauchement vertical.
        val sequentialOverlapping = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(listOf(a, b), master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        // a et b se recouvrent temporairement ET verticalement (même centre) :
        // la réparation doit les séparer.
        assertTrue(restTop(sequentialOverlapping[1], master) >= restBottom(sequentialOverlapping[0], master) - 0.001f)
        val bLaterW = window("prix", override = style(60.0), startFrame = 180, endFrameExcluded = 360, customY = 560.0)
        val bLater = resolved(bLaterW, listOf("2 500"), 60f, 560f)
        val sequential = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(listOf(a, bLater), master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        assertSame(a, sequential[0])
        assertSame(bLater, sequential[1])
    }

    @Test
    fun overlapRepairClampsClusterInsideCanvas() {
        val topW = window("prix", override = style(44.0), startFrame = 810, endFrameExcluded = 900, customY = 1220.0)
        val bottomW = window("whatsapp", override = style(40.0), startFrame = 810, endFrameExcluded = 900, customY = 1265.0)
        val master = spec(listOf(topW, bottomW))
        val laidOut = listOf(
            resolved(topW, listOf("2 500 F CFA"), 44f, 1220f),
            resolved(bottomW, listOf("01 95 44 22 81"), 40f, 1265f)
        )
        val repaired = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(laidOut, master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        assertTrue(restTop(repaired[1], master) >= restBottom(repaired[0], master) - 0.001f)
        assertTrue(repaired.all { restBottom(it, master) <= 1280f + 0.001f && restTop(it, master) >= -0.001f })
        assertTrue(repaired[0].shiftYPx < 0f || repaired[1].shiftYPx > 0f)
        // Composition séparable : aucun diagnostic d'entassement irrésolu.
        assertNull(repaired[0].unresolvedOverlapDiagnostic)
        assertNull(repaired[1].unresolvedOverlapDiagnostic)
    }

    @Test
    fun impossibleStackIsDiagnosedInsteadOfSilentlyAccepted() {
        // Deux fenêtres géantes simultanées : leur hauteur totale dépasse le
        // canvas — mathématiquement impossible à séparer sans toucher au
        // contrat. Le résultat doit porter un diagnostic explicite sur la
        // fenêtre responsable, jamais un faux « réparé ».
        val bigA = window("produit", override = style(700.0), startFrame = 810, endFrameExcluded = 900, customY = 300.0)
        val bigB = window("prix", override = style(700.0), startFrame = 810, endFrameExcluded = 900, customY = 500.0)
        val master = spec(listOf(bigA, bigB))
        val laidOut = listOf(
            resolved(bigA, listOf("Produit immense"), 700f, 300f),
            resolved(bigB, listOf("Prix immense"), 700f, 500f)
        )
        val repaired = com.vitrinevideo.engine.graphics.TextOverlapRepair.repair(laidOut, master, 720f, 1280) { rw, txt ->
            fakeMeasure(txt, rw.fontSizePx)
        }
        assertEquals(2, repaired.size)
        val diagnostic = repaired[1].unresolvedOverlapDiagnostic
        assertNotNull("un diagnostic UNRESOLVED/CANVAS doit être attaché", diagnostic)
        assertEquals(
            com.vitrinevideo.engine.graphics.TextOverlapRepair.REASON_CANVAS_OVERFLOW,
            diagnostic!!.reason
        )
        assertEquals("prix", diagnostic.fieldKey)
        assertEquals("810..900", diagnostic.frames)
        assertTrue(diagnostic.overlapPx > 0f)
        // La première fenêtre tient dans le canvas après ancrage : pas de diagnostic.
        assertNull(repaired[0].unresolvedOverlapDiagnostic)
    }

    @Test
    fun declaredR3OrphanTransitionParametersSurviveParsingUnchanged() = ZipFile(
        TestAssetLocator.packageZip("RESTAURATION-T3-1.0.0.zip")
    ).use { zip ->
        val contract = JSONObject(
            zip.getInputStream(
                zip.getEntry("templates/restauration/restauration-t3/montage/contrat-candidat.json")
            ).bufferedReader().use { it.readText() }
        )
        val plan = com.vitrinevideo.engine.interpreter.ContratCandidatParser.parse(contract)
        fun byFamily(family: String) = plan.transitions.first { it.sourceFamily == family }
        // Mode moteur 18 : grille de tuiles d'entrée S1 déclarée telle quelle.
        val tiled = byFamily("R4_TILED_GRID_INTRO")
        assertEquals(0, tiled.startFrame)
        assertEquals(18, tiled.durationFrames)
        val tiledParams = JSONObject(tiled.sourceParametersJson)
        assertEquals(3, tiledParams.getJSONObject("grid").getInt("columns"))
        assertEquals(4, tiledParams.getJSONObject("grid").getInt("rows"))
        assertEquals(1, tiledParams.getJSONObject("entry").getInt("tile_stagger_frames"))
        // Mode moteur 19 : panneaux S3 déclarés tels quels.
        val split = byFamily("R2_MULTI_PANEL_SPLIT")
        assertEquals(453, split.startFrame)
        assertEquals(14, split.durationFrames)
        val splitParams = JSONObject(split.sourceParametersJson)
        assertEquals(5, splitParams.getInt("panel_count"))
        assertEquals(6.0, splitParams.getDouble("gap_px"), 0.001)
        assertEquals("#F7E9CF", splitParams.getString("border_color"))
        // Mode 20 : fondu fond S4 déclaré tel quel (overlay temporel).
        val fade = byFamily("R4_BACKGROUND_FADE_TO_BLACK")
        assertEquals(885, fade.startFrame)
        assertEquals(15, fade.durationFrames)
        assertTrue(JSONObject(fade.sourceParametersJson).has("background_luma_multiplier"))
    }
}
