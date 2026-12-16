package com.easyslicer.feature.slicer.presentation

import com.easyslicer.feature.slicer.domain.GuideGeometry
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.GuideSummary
import com.easyslicer.feature.slicer.domain.LineColor
import com.easyslicer.feature.slicer.domain.LineWidth
import com.easyslicer.feature.slicer.domain.SlicerConfig

/**
 * Todo lo necesario para renderizar la pantalla del slicer.
 *
 * @property geometry geometría de la guía derivada de [config] (sin rotar).
 * @property summary resumen de la guía derivado de [config].
 * @property torchOn si la linterna está encendida.
 * @property torchAvailable si el dispositivo tiene linterna y la cámara está lista.
 */
data class SlicerState(
    val config: SlicerConfig,
    val geometry: GuideGeometry,
    val summary: GuideSummary,
    val torchOn: Boolean = false,
    val torchAvailable: Boolean = false,
) {
    val canDecrease: Boolean get() = config.slices > SlicerConfig.MIN_SLICES
    val canIncrease: Boolean get() = config.slices < SlicerConfig.MAX_SLICES
}

/** Acciones que el usuario o la plataforma pueden pedir a la pantalla. */
sealed interface SlicerIntent {
    data class SelectLineWidth(val width: LineWidth) : SlicerIntent
    data class SelectLineColor(val color: LineColor) : SlicerIntent

    data class SelectShape(val shape: GuideShape) : SlicerIntent

    /** Fija N; usado por stepper, atajos y campo numérico. `null` = entrada inválida. */
    data class SetSlices(val value: Int?) : SlicerIntent

    data object Increment : SlicerIntent
    data object Decrement : SlicerIntent

    /** Gira la guía [delta] grados (±[SlicerConfig.ROTATION_STEP]). */
    data class Rotate(val delta: Int) : SlicerIntent

    data object Reset : SlicerIntent
    data object ToggleTorch : SlicerIntent

    /** La cámara informa si el dispositivo tiene linterna. */
    data class TorchAvailabilityChanged(val available: Boolean) : SlicerIntent
}
