package com.easyslicer.feature.slicer.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ClampSlicesTest {

    private val clampSlices = ClampSlices()

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource("2,2", "3,3", "8,8", "16,16", "1,2", "0,2", "-5,2", "17,16", "100,16")
    @DisplayName("ajusta el valor al rango [2, 16]")
    fun clampsToRange(input: Int, expected: Int) {
        assertEquals(expected, clampSlices(input))
    }

    @Test
    @DisplayName("un valor nulo (campo vacío o inválido) devuelve el mínimo")
    fun nullReturnsMinimum() {
        assertEquals(SlicerConfig.MIN_SLICES, clampSlices(null))
    }
}
