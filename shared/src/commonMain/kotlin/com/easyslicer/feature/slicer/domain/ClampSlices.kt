package com.easyslicer.feature.slicer.domain

/** Ajusta un número de porciones al rango válido de [SlicerConfig]. */
class ClampSlices {
    /** Devuelve [value] acotado a [SlicerConfig.MIN_SLICES]..[SlicerConfig.MAX_SLICES]; `null` → mínimo. */
    operator fun invoke(value: Int?): Int =
        (value ?: SlicerConfig.MIN_SLICES).coerceIn(SlicerConfig.MIN_SLICES, SlicerConfig.MAX_SLICES)
}
