package com.easyslicer.feature.slicer.presentation

import kotlin.math.roundToInt

/**
 * Formatea grados como en el diseño: sin decimales si el valor es entero y con un decimal
 * si no (`45`, `22.5`, `51.4`).
 */
internal fun formatDegrees(value: Double): String {
    val tenths = (value * 10).roundToInt()
    return if (tenths % 10 == 0) (tenths / 10).toString() else "${tenths / 10}.${tenths % 10}"
}
