package com.vitrinevideo.app

import com.vitrinevideo.app.flow.RotationProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Matrice V4 des 64 associations, encodée indépendamment ici depuis le
 * rapport de clôture V4 §3 (D=8, A=1, T=9, T+A=6, C=40, X=0 sous Décisions 1+2).
 */
class RotationMatrixTest {

    private val order = listOf(
        "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
        "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
    )

    private val expected: Map<String, List<RotationProfiles.CellCode>> = mapOf(
        "COMMERCE-T1" to listOf('D', 'A', 'T', 'A', 'T', 'C', 'C', 'C'),
        "COMMERCE-T2" to listOf('C', 'D', 'T', 'A', 'T', 'C', 'C', 'C'),
        "COMMERCE-T3" to listOf('C', 'T', 'D', 'A', 'C', 'C', 'C', 'C'),
        "COMMERCE-T4" to listOf('C', 'C', 'C', 'D', 'C', 'C', 'C', 'C'),
        "RESTAURATION-T1" to listOf('C', 'T', 'T', 'A', 'D', 'C', 'C', 'C'),
        "RESTAURATION-T2" to listOf('C', 'C', 'T', 'A', 'C', 'D', 'C', 'C'),
        "RESTAURATION-T3" to listOf('C', 'C', 'T', 'A', 'C', 'C', 'D', 'C'),
        "RESTAURATION-T5" to listOf('C', 'C', 'C', 'C', 'C', 'C', 'C', 'D')
    ).mapValues { (_, codes) ->
        codes.map { c ->
            when (c) {
                'D' -> RotationProfiles.CellCode.D
                'A' -> RotationProfiles.CellCode.A
                'T' -> RotationProfiles.CellCode.T
                'C' -> RotationProfiles.CellCode.C
                else -> RotationProfiles.CellCode.TA
            }
        }
    }

    @Test
    fun all64CellsMatchV4Matrix() {
        // Les T+A de la matrice V4 sont encodés 'A' ci-dessus par commodité de tableau ;
        // correction explicite des six cellules T+A (cible COMMERCE-T4, départs hors C-T4
        // et hors R-T5 qui est C) selon le rapport V4 §3.
        val taCells = setOf(
            "COMMERCE-T1" to "COMMERCE-T4", "COMMERCE-T2" to "COMMERCE-T4",
            "COMMERCE-T3" to "COMMERCE-T4", "RESTAURATION-T1" to "COMMERCE-T4",
            "RESTAURATION-T2" to "COMMERCE-T4", "RESTAURATION-T3" to "COMMERCE-T4"
        )
        val counts = mutableMapOf<RotationProfiles.CellCode, Int>()
        for (depart in order) {
            for (target in order) {
                val code = RotationProfiles.matrixCell(depart, target)
                counts[code] = (counts[code] ?: 0) + 1
                val want = if ((depart to target) in taCells) {
                    RotationProfiles.CellCode.TA
                } else {
                    expected.getValue(depart)[order.indexOf(target)]
                }
                assertEquals("cellule $depart->$target", want, code)
            }
        }
        assertEquals(8, counts[RotationProfiles.CellCode.D])
        assertEquals(1, counts[RotationProfiles.CellCode.A])
        assertEquals(9, counts[RotationProfiles.CellCode.T])
        assertEquals(6, counts[RotationProfiles.CellCode.TA])
        assertEquals(40, counts[RotationProfiles.CellCode.C])
    }

    @Test
    fun conditionalCellsStayAwaitingVisualValidation() {
        var validees = 0
        var enAttente = 0
        for (depart in order) {
            for (target in order) {
                when (RotationProfiles.validationStatus(RotationProfiles.matrixCell(depart, target))) {
                    RotationProfiles.ValidationStatus.VALIDEE -> validees++
                    RotationProfiles.ValidationStatus.EN_ATTENTE_VALIDATION_VISUELLE -> enAttente++
                    else -> Unit
                }
            }
        }
        assertEquals(24, validees)
        assertEquals(40, enAttente)
        assertTrue(RotationProfiles.validationStatus(RotationProfiles.CellCode.TA) ==
            RotationProfiles.ValidationStatus.VALIDEE)
    }

    @Test
    fun beautyCrossMatrixMatchesV4Section13() {
        // Même source canonique = D.
        assertEquals(RotationProfiles.CellCode.D, RotationProfiles.beautyCell("BEAUTE-COIFFEUR-T1", "RESTAURATION-T2"))
        assertEquals(RotationProfiles.CellCode.D, RotationProfiles.beautyCell("BEAUTE-ESTHETICIENNE-T2", "COMMERCE-T1"))
        assertEquals(RotationProfiles.CellCode.D, RotationProfiles.beautyCell("BEAUTE-COIFFEUSE-T4", "RESTAURATION-T5"))
        // Désactivations ciblées.
        assertEquals(RotationProfiles.CellCode.T, RotationProfiles.beautyCell("BEAUTE-COIFFEUR-T1", "COMMERCE-T1"))
        assertEquals(RotationProfiles.CellCode.T, RotationProfiles.beautyCell("BEAUTE-COIFFEUSE-T2", "RESTAURATION-T2"))
        // Toute autre association autorisée = C.
        assertEquals(RotationProfiles.CellCode.C, RotationProfiles.beautyCell("BEAUTE-COIFFEUR-T1", "RESTAURATION-T5"))
        assertEquals(RotationProfiles.CellCode.C, RotationProfiles.beautyCell("BEAUTE-COIFFEUR-T4", "RESTAURATION-T2"))
        assertEquals(RotationProfiles.CellCode.C, RotationProfiles.beautyCell("BEAUTE-COIFFEUR-T4", "COMMERCE-T1"))
    }
}
