package com.easyslicer.feature.slicer.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class DescribeGuideTest {

    private val describeGuide = DescribeGuide()

    @Test
    @DisplayName("Round con 8 porciones son 45 grados por porción")
    fun roundEight() {
        assertEquals(GuideSummary.Radial(GuideShape.Round, 45.0), describeGuide(GuideShape.Round, 8))
    }

    @Test
    @DisplayName("Oval con 7 porciones conserva el valor exacto 360/7")
    fun ovalSeven() {
        assertEquals(GuideSummary.Radial(GuideShape.Oval, 360.0 / 7), describeGuide(GuideShape.Oval, 7))
    }

    @Test
    @DisplayName("Triangle describe N porciones iguales")
    fun triangleEqual() {
        assertEquals(GuideSummary.Equal(GuideShape.Triangle, 5), describeGuide(GuideShape.Triangle, 5))
    }

    @ParameterizedTest(name = "Square {0} -> {1}x{2}")
    @CsvSource("2,2,1", "3,2,2", "4,2,2", "5,3,2", "6,3,2", "7,3,3", "8,3,3", "9,3,3", "10,4,3", "12,4,3", "13,4,4", "16,4,4")
    @DisplayName("Square usa cols = ceil(raiz(N)) y rows = ceil(N/cols)")
    fun squareGrid(slices: Int, cols: Int, rows: Int) {
        assertEquals(GuideSummary.Grid(cols, rows), describeGuide(GuideShape.Square, slices))
    }
}
