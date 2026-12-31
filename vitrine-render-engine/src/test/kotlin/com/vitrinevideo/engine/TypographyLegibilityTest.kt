package com.vitrinevideo.engine

import com.vitrinevideo.engine.graphics.TextFieldResolver
import com.vitrinevideo.engine.graphics.TypographyLegibilityPolicy
import com.vitrinevideo.engine.interpreter.BandExportSpec
import com.vitrinevideo.engine.interpreter.TextEntryAnim
import com.vitrinevideo.engine.interpreter.TextOverlaySpec
import com.vitrinevideo.engine.interpreter.TextReliefSpec
import com.vitrinevideo.engine.interpreter.TextStyleSpec
import com.vitrinevideo.engine.interpreter.TextWindowSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Corrective typographie V1 : la politique de lisibilité (copie du spec au
 * moment de la construction de la superposition) agrandit les seuls textes
 * insuffisamment lisibles, ne touche jamais aux textes déjà satisfaisants ni
 * aux propriétés d'identité (positions, polices, couleurs, relief, fenêtres),
 * et la correction du moteur empêche tout effondrement de taille.
 */
class TypographyLegibilityTest {

    private val fakeMeasure: (String, Float) -> Float = { text, size -> text.length * size * 0.52f }

    private fun style(fontSize: Double, maxWidth: Double = 610.0, spacingRatio: Double = 1.08) = TextStyleSpec(
        fontSizePx = fontSize,
        maxWidthPx = maxWidth,
        lineSpacingPx = fontSize * spacingRatio,
        twoLineBaseY = 600.0,
        singleLineBaseY = 650.0,
        emRefPx = fontSize
    )

    private fun window(
        fieldKey: String,
        override: TextStyleSpec? = null,
        maxHeightPx: Double? = null,
        maxLines: Int = 2,
        beforePrice: Double? = null,
        afterPrice: Double? = null,
        condition: Double? = null,
        priceCurrencySize: Double? = null
    ) = TextWindowSpec(
        startFrame = 0,
        endFrameExcluded = 180,
        fieldKey = fieldKey,
        entryAnim = TextEntryAnim.FONDU,
        customY = 700.0,
        centerX = 360.0,
        maxLines = maxLines,
        maxHeightPx = maxHeightPx,
        fontRelativePath = "fonts/test.ttf",
        inkColorHex = "#FFFFFF",
        overrideStyle = override,
        beforePriceFontPx = beforePrice,
        afterPriceFontPx = afterPrice,
        conditionFontPx = condition,
        priceCurrencySizePx = priceCurrencySize,
        priceCurrencyGapPx = if (priceCurrencySize != null) 12.0 else 0.0
    )

    private fun spec(windows: List<TextWindowSpec>, default: TextStyleSpec = style(75.0, 664.0, 1.12)) = TextOverlaySpec(
        fontFamily = "serif",
        fontWeight = 400,
        fontRelativePath = "fonts/test.ttf",
        colorHex = "#FFF5E0",
        defaultStyle = default,
        endSectionStyle = null,
        endSectionStartFrame = null,
        exportBand = BandExportSpec(0, 820),
        relief = TextReliefSpec("rgba(45,28,21,0.72)", 2.0, 4.0, 2.5, "rgba(45,28,21,1.0)", 3.2),
        wave = null,
        fieldBindings = mapOf("nom" to listOf("nom"), "prix" to listOf("prix")),
        maxLinesByField = emptyMap(),
        windows = windows
    )

    @Test
    fun scaleForRaisesOnlyUndersizedDeclaredSizes() {
        // Sous le seuil de lisibilité : relevé à 28px exactement.
        assertEquals(28.0 / 12.0, TypographyLegibilityPolicy.scaleFor(12.0), 0.0001)
        assertEquals(28.0 / 21.0, TypographyLegibilityPolicy.scaleFor(21.0), 0.0001)
        assertEquals(28.0 / 23.0, TypographyLegibilityPolicy.scaleFor(23.0), 0.0001)
        assertEquals(28.0 / 26.0, TypographyLegibilityPolicy.scaleFor(26.0), 0.0001)
        // Petits textes lisibles : +15%.
        assertEquals(1.15, TypographyLegibilityPolicy.scaleFor(28.0), 0.0001)
        assertEquals(1.15, TypographyLegibilityPolicy.scaleFor(35.0), 0.0001)
        assertEquals(1.15, TypographyLegibilityPolicy.scaleFor(49.0), 0.0001)
        assertEquals(1.15, TypographyLegibilityPolicy.scaleFor(55.0), 0.0001)
        // Titres et prix déjà satisfaisants : strictement inchangés.
        assertEquals(1.0, TypographyLegibilityPolicy.scaleFor(56.0), 0.0001)
        assertEquals(1.0, TypographyLegibilityPolicy.scaleFor(75.0), 0.0001)
        assertEquals(1.0, TypographyLegibilityPolicy.scaleFor(100.0), 0.0001)
        assertEquals(1.0, TypographyLegibilityPolicy.scaleFor(0.0), 0.0001)
    }

    @Test
    fun targetedSmallTextsAreEnlargedSatisfactoryOnesAreNot() {
        val labelPrix = window("prix", override = style(21.0, 624.0, 1.15), maxLines = 1)
        val microNom = window("nom", override = style(12.0, 446.0, 0.98), maxLines = 1)
        val quartier = window("quartier", override = style(31.0, 624.0, 1.15))
        val titre = window("produit", override = style(75.0, 664.0, 1.12))
        val master = spec(listOf(labelPrix, microNom, quartier, titre))

        val copy = TypographyLegibilityPolicy.applyToSpec(master)
        assertNotSame(master, copy)
        val byKey = copy.windows.associateBy { it.fieldKey }

        // Petits textes ciblés : effectivement plus grands. V2 : le plancher
        // du rôle commercial prime sur le seuil générique V1 (prix -> 44px,
        // nom de commerce -> 40px, quartier -> seuil V1 déjà au-dessus).
        assertEquals(44.0, byKey.getValue("prix").overrideStyle!!.fontSizePx, 0.001)
        assertEquals(40.0, byKey.getValue("nom").overrideStyle!!.fontSizePx, 0.001)
        assertEquals(31.0 * 1.15, byKey.getValue("quartier").overrideStyle!!.fontSizePx, 0.001)
        // Interligne adapté proportionnellement (même facteur total).
        assertEquals(21.0 * 1.15 * (44.0 / 21.0), byKey.getValue("prix").overrideStyle!!.lineSpacingPx, 0.001)
        assertEquals(31.0 * 1.15 * 1.15, byKey.getValue("quartier").overrideStyle!!.lineSpacingPx, 0.001)

        // Texte satisfaisant : pas d'agrandissement inutile (même instance de style).
        assertSame(titre.overrideStyle, byKey.getValue("produit").overrideStyle)
        assertEquals(75.0, byKey.getValue("produit").overrideStyle!!.fontSizePx, 0.001)

        // Le maître n'est jamais muté.
        assertEquals(21.0, master.windows[0].overrideStyle!!.fontSizePx, 0.001)
        assertEquals(12.0, master.windows[1].overrideStyle!!.fontSizePx, 0.001)
    }

    @Test
    fun onlyTypographyPropertiesMayChangeEverythingElseIsVerbatim() {
        val w = window(
            "prix", override = style(40.0), maxHeightPx = 168.0,
            beforePrice = 55.0, afterPrice = 89.0, condition = 37.0, priceCurrencySize = 30.0
        )
        val master = spec(listOf(w))
        val copy = TypographyLegibilityPolicy.applyToSpec(master)
        val c = copy.windows.single()
        val m = master.windows.single()

        // Propriétés interdites de modification : toutes inchangées.
        assertEquals(m.startFrame, c.startFrame)
        assertEquals(m.endFrameExcluded, c.endFrameExcluded)
        assertEquals(m.fieldKey, c.fieldKey)
        assertEquals(m.entryAnim, c.entryAnim)
        assertEquals(m.customY!!, c.customY!!, 0.001)
        assertEquals(m.centerX!!, c.centerX!!, 0.001)
        assertEquals(m.maxLines, c.maxLines)
        assertEquals(m.maxHeightPx!!, c.maxHeightPx!!, 0.001)
        assertEquals(m.fontRelativePath, c.fontRelativePath)
        assertEquals(m.inkColorHex, c.inkColorHex)
        assertEquals(m.priceCurrencyGapPx, c.priceCurrencyGapPx, 0.001)
        assertEquals(m.overrideStyle!!.maxWidthPx, c.overrideStyle!!.maxWidthPx, 0.001)
        assertEquals(m.overrideStyle!!.emRefPx, c.overrideStyle!!.emRefPx, 0.001)
        assertEquals(m.overrideStyle!!.twoLineBaseY, c.overrideStyle!!.twoLineBaseY, 0.001)
        assertEquals(m.overrideStyle!!.singleLineBaseY, c.overrideStyle!!.singleLineBaseY, 0.001)
        assertEquals(master.relief, copy.relief)
        assertEquals(master.colorHex, copy.colorHex)
        assertEquals(master.fontRelativePath, copy.fontRelativePath)
        assertEquals(master.exportBand, copy.exportBand)
        assertEquals(master.fieldBindings, copy.fieldBindings)
    }

    @Test
    fun pairedPriceHierarchyAndCurrencyStayConsistent() {
        val w = window(
            "prix", override = style(56.0, 636.0, 1.0),
            beforePrice = 55.0, afterPrice = 89.0, condition = 37.0
        )
        val master = spec(listOf(w), default = style(56.0, 636.0, 1.0))
        val c = TypographyLegibilityPolicy.applyToSpec(master).windows.single()

        // Le bloc prix apparié partage le facteur du prix après (>= 56 -> 1.0) :
        // la hiérarchie barré/promo est conservée à l'identique.
        assertEquals(55.0, c.beforePriceFontPx!!, 0.001)
        assertEquals(89.0, c.afterPriceFontPx!!, 0.001)
        assertTrue(c.beforePriceFontPx!! < c.afterPriceFontPx!!)
        assertEquals(55.0 / 89.0, c.beforePriceFontPx!! / c.afterPriceFontPx!!, 0.0001)
        // La condition (37px, illisible) est relevée de 15%.
        assertEquals(37.0 * 1.15, c.conditionFontPx!!, 0.001)

        // Devise séparée : même facteur que le style de sa fenêtre (40px -> x1.15).
        val lockup = window("prix", override = style(40.0, 590.0, 1.0), priceCurrencySize = 30.0)
        val cl = TypographyLegibilityPolicy.applyToSpec(spec(listOf(lockup))).windows.single()
        assertEquals(40.0 * 1.15, cl.overrideStyle!!.fontSizePx, 0.001)
        assertEquals(30.0 * 1.15, cl.priceCurrencySizePx!!, 0.001)
        assertEquals(12.0, cl.priceCurrencyGapPx, 0.001)
    }

    @Test
    fun heightFittingConvergesInsteadOfCollapsingToTinyText() {
        // Cas réel R-T3 S1 : produit 78px, interligne x0.94, plafond hauteur par
        // défaut du parseur (132px). L'ancien moteur tombait à 14px dès 2 lignes.
        val w = window("produit", override = style(78.0, 610.0, 0.94), maxHeightPx = 132.0)
        val master = spec(listOf(w), default = style(78.0, 610.0, 0.94))
        val layout = TextFieldResolver.layoutWindow(w, master, mapOf("produit" to "Alloco et poulet fumé maison"), fakeMeasure)!!
        assertEquals(2, layout.lines.size)
        assertTrue("la taille ne doit plus s'effondrer au plancher", layout.fontSizePx > TextFieldResolver.ABSOLUTE_MIN_FONT_PX)
        // Convergence proportionnelle : largeur (78->73) puis hauteur (->70) ici.
        assertEquals(70f, layout.fontSizePx, 0.001f)
        assertEquals(700f, layout.baseY, 0.001f)
    }

    @Test
    fun fittingNeverGoesBelowLegibilityFloorAndLongReasonableTextStaysInWindow() {
        val w = window("accroche", override = style(74.0, 606.0, 1.08), maxHeightPx = 168.0)
        val master = spec(listOf(w))
        // Texte absurde : le plancher de lisibilité prime sur la tenue en fenêtre.
        val absurd = "Disponible dès maintenant — venez découvrir notre sélection de produits et profiter de nos conseils personnalisés à Kandi dès aujourd'hui."
        val layoutAbsurd = TextFieldResolver.layoutWindow(w, master, mapOf("accroche" to absurd), fakeMeasure)!!
        assertEquals(TextFieldResolver.ABSOLUTE_MIN_FONT_PX, layoutAbsurd.fontSizePx, 0.001f)

        // Texte long mais raisonnable : deux lignes équilibrées dans la fenêtre.
        val reasonable = "Le goût du fait maison, préparé chaque matin avec amour et des ingrédients frais du marché"
        val layout = TextFieldResolver.layoutWindow(w, master, mapOf("accroche" to reasonable), fakeMeasure)!!
        assertEquals(2, layout.lines.size)
        assertTrue(layout.fontSizePx >= TextFieldResolver.ABSOLUTE_MIN_FONT_PX)
        assertTrue(layout.lines.all { fakeMeasure(it, layout.fontSizePx) <= 606f })
    }

    @Test
    fun enlargedSmallTextLayoutIsStrictlyAtLeastAsLargeAsBefore() {
        // Propriété clé : après politique, aucun texte ciblé ne rend plus petit
        // qu'avant (boucles de fitting identiques, départ relevé uniquement).
        val label = window("prix", override = style(21.0, 624.0, 1.15), maxLines = 1)
        val master = spec(listOf(label))
        val copy = TypographyLegibilityPolicy.applyToSpec(master)
        val before = TextFieldResolver.layoutWindow(master.windows.single(), master, mapOf("prix" to "PRIX"), fakeMeasure)!!
        val after = TextFieldResolver.layoutWindow(copy.windows.single(), copy, mapOf("prix" to "PRIX"), fakeMeasure)!!
        assertEquals(21f, before.fontSizePx, 0.001f)
        // V2 : le plancher du rôle PRICE (44px) prime sur le seuil V1 (28px).
        assertEquals(44f, after.fontSizePx, 0.001f)
        assertTrue(after.fontSizePx > before.fontSizePx)
    }

    @Test
    fun lineSpacingAtDeclaredSizeMatchesHistoricalRendering() {
        // À la taille déclarée, l'interligne effectif = interligne déclaré :
        // les compositions existantes sont inchangées quand aucune réduction n'a lieu.
        val w = window("produit", override = style(68.0, 606.0, 1.08))
        val master = spec(listOf(w))
        assertEquals(68.0 * 1.08, TextFieldResolver.lineSpacingPxAt(w, master, 68f).toDouble(), 0.001)
        assertEquals(68.0 * 1.08 * 34.0 / 68.0, TextFieldResolver.lineSpacingPxAt(w, master, 34f).toDouble(), 0.001)
    }
}
