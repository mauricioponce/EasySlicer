package com.easyslicer.feature.slicer.presentation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SlicerFormatTest {

    @ParameterizedTest(name = "360/{0} -> {1}")
    @CsvSource(
        "2,180", "3,120", "4,90", "5,72", "6,60", "7,51.4", "8,45", "9,40", "10,36",
        "11,32.7", "12,30", "13,27.7", "14,25.7", "15,24", "16,22.5",
    )
    @DisplayName("AC-10: grados enteros sin decimales y el resto con un decimal")
    fun formatsDegrees(slices: Int, expected: String) {
        assertEquals(expected, formatDegrees(360.0 / slices))
    }
}
