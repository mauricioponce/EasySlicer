package com.easyslicer.feature.slicer.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class RotateGuideTest {

    private val rotateGuide = RotateGuide()

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource("0,15,15", "15,15,30", "345,15,0", "350,15,5", "0,-15,345", "15,-15,0", "10,-15,355", "0,360,0", "30,-390,0")
    @DisplayName("suma el delta y normaliza a [0, 360)")
    fun rotatesAndNormalizes(current: Int, delta: Int, expected: Int) {
        assertEquals(expected, rotateGuide(current, delta))
    }

    @Test
    @DisplayName("el paso de rotación es de 15 grados")
    fun stepIsFifteen() {
        assertEquals(15, SlicerConfig.ROTATION_STEP)
    }
}
