package com.easyslicer.feature.slicer.domain

/** Forma de la guía que se superpone a la cámara. */
enum class GuideShape { Round, Triangle, Oval, Square }

/** Grosor de las líneas segmentadas de la guía. [Thin] es el original. */
enum class LineWidth { Thin, Medium, Thick }

/** Color de las líneas de la guía, para distinguirlas del fondo. [Dark] es el original. */
enum class LineColor { Dark, White, Yellow }

/**
 * Configuración de la guía de corte.
 *
 * @property shape forma de la guía.
 * @property slices número de partes en las que se divide, siempre en
 * [MIN_SLICES]..[MAX_SLICES].
 * @property rotationDegrees giro de la guía en grados, siempre en [0, 360).
 * @property lineWidth grosor de las líneas de la guía.
 * @property lineColor color de las líneas de la guía.
 */
data class SlicerConfig(
    val shape: GuideShape = GuideShape.Round,
    val slices: Int = DEFAULT_SLICES,
    val rotationDegrees: Int = 0,
    val lineWidth: LineWidth = LineWidth.Thin,
    val lineColor: LineColor = LineColor.Dark,
) {
    companion object {
        const val MIN_SLICES = 2
        const val MAX_SLICES = 16
        const val DEFAULT_SLICES = 8
        const val ROTATION_STEP = 15
    }
}
