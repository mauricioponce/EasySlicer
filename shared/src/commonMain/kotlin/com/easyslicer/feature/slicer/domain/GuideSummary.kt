package com.easyslicer.feature.slicer.domain

/**
 * Resumen de la guía como datos (no texto): la presentación lo convierte a recursos de
 * texto para no acoplar el dominio a la UI ni al idioma.
 */
sealed interface GuideSummary {
    /** Guía radial (Round u Oval): cada porción abarca [degreesPerSlice] grados. */
    data class Radial(val shape: GuideShape, val degreesPerSlice: Double) : GuideSummary

    /** Guía en [slices] porciones de igual área (Triangle). */
    data class Equal(val shape: GuideShape, val slices: Int) : GuideSummary

    /** Guía en cuadrícula (Square) de [columns] × [rows]. */
    data class Grid(val columns: Int, val rows: Int) : GuideSummary
}

/** Calcula el [GuideSummary] de una forma y un número de porciones. */
class DescribeGuide {
    operator fun invoke(shape: GuideShape, slices: Int): GuideSummary = when (shape) {
        GuideShape.Round, GuideShape.Oval -> GuideSummary.Radial(shape, FULL_TURN_DEGREES / slices)
        GuideShape.Triangle -> GuideSummary.Equal(shape, slices)
        GuideShape.Square -> {
            val (columns, rows) = gridFor(slices)
            GuideSummary.Grid(columns, rows)
        }
    }

    private companion object {
        const val FULL_TURN_DEGREES = 360.0
    }
}

/** Dimensiones de la cuadrícula para [slices]: `cols = ceil(√n)`, `rows = ceil(n / cols)`. */
internal fun gridFor(slices: Int): Pair<Int, Int> {
    var columns = 1
    while (columns * columns < slices) columns++
    val rows = (slices + columns - 1) / columns
    return columns to rows
}
