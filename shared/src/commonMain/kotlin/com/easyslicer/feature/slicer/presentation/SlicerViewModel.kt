package com.easyslicer.feature.slicer.presentation

import androidx.lifecycle.ViewModel
import com.easyslicer.feature.slicer.domain.BuildGuideGeometry
import com.easyslicer.feature.slicer.domain.ClampSlices
import com.easyslicer.feature.slicer.domain.DescribeGuide
import com.easyslicer.feature.slicer.domain.RotateGuide
import com.easyslicer.feature.slicer.domain.SlicerConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel MVI del slicer: un reducer determinista sobre [SlicerState]. No hay Effects
 * one-shot: todo cambio es estado y el permiso de cámara es estado de plataforma que
 * gestiona la UI.
 */
class SlicerViewModel(
    private val clampSlices: ClampSlices,
    private val rotateGuide: RotateGuide,
    private val buildGuideGeometry: BuildGuideGeometry,
    private val describeGuide: DescribeGuide,
) : ViewModel() {

    private val _state = MutableStateFlow(stateFor(SlicerConfig()))
    val state: StateFlow<SlicerState> = _state.asStateFlow()

    fun onIntent(intent: SlicerIntent) {
        _state.update { current -> reduce(current, intent) }
    }

    private fun reduce(current: SlicerState, intent: SlicerIntent): SlicerState {
        val config = current.config
        return when (intent) {
            is SlicerIntent.SelectShape -> current.withConfig(config.copy(shape = intent.shape))
            is SlicerIntent.SetSlices -> current.withConfig(config.copy(slices = clampSlices(intent.value)))
            SlicerIntent.Increment -> current.withConfig(config.copy(slices = clampSlices(config.slices + 1)))
            SlicerIntent.Decrement -> current.withConfig(config.copy(slices = clampSlices(config.slices - 1)))
            is SlicerIntent.Rotate -> current.withConfig(
                config.copy(rotationDegrees = rotateGuide(config.rotationDegrees, intent.delta)),
            )
            is SlicerIntent.SelectLineWidth -> current.withConfig(config.copy(lineWidth = intent.width))
            is SlicerIntent.SelectLineColor -> current.withConfig(config.copy(lineColor = intent.color))
            SlicerIntent.Reset -> current.withConfig(SlicerConfig())
            SlicerIntent.ToggleTorch ->
                if (current.torchAvailable) current.copy(torchOn = !current.torchOn) else current
            is SlicerIntent.TorchAvailabilityChanged -> current.copy(
                torchAvailable = intent.available,
                torchOn = current.torchOn && intent.available,
            )
        }
    }

    /** Recalcula las derivadas de [config] conservando el estado de la linterna. */
    private fun SlicerState.withConfig(config: SlicerConfig): SlicerState =
        stateFor(config).copy(torchOn = torchOn, torchAvailable = torchAvailable)

    private fun stateFor(config: SlicerConfig) = SlicerState(
        config = config,
        geometry = buildGuideGeometry(config.shape, config.slices),
        summary = describeGuide(config.shape, config.slices),
    )
}
