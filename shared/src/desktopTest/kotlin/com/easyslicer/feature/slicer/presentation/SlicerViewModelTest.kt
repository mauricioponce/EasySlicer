package com.easyslicer.feature.slicer.presentation

import app.cash.turbine.test
import com.easyslicer.feature.slicer.domain.BuildGuideGeometry
import com.easyslicer.feature.slicer.domain.ClampSlices
import com.easyslicer.feature.slicer.domain.DescribeGuide
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.GuideSummary
import com.easyslicer.feature.slicer.domain.Outline
import com.easyslicer.feature.slicer.domain.RotateGuide
import com.easyslicer.feature.slicer.domain.SlicerConfig
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class SlicerViewModelTest {

    private fun viewModel() = SlicerViewModel(
        clampSlices = ClampSlices(),
        rotateGuide = RotateGuide(),
        buildGuideGeometry = BuildGuideGeometry(),
        describeGuide = DescribeGuide(),
    )

    @Test
    @DisplayName("AC-2: el estado inicial es Round, 8 porciones y 0 grados")
    fun initialState() {
        val state = viewModel().state.value
        assertEquals(SlicerConfig(GuideShape.Round, 8, 0), state.config)
        assertEquals(GuideSummary.Radial(GuideShape.Round, 45.0), state.summary)
        assertEquals(8, state.geometry.cuts.size)
        assertFalse(state.torchOn)
        assertFalse(state.torchAvailable)
    }

    @Test
    @DisplayName("AC-4: incrementar y decrementar cambia N en 1")
    fun incrementAndDecrement() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.Increment)
        assertEquals(9, vm.state.value.config.slices)
        vm.onIntent(SlicerIntent.Decrement)
        vm.onIntent(SlicerIntent.Decrement)
        assertEquals(7, vm.state.value.config.slices)
    }

    @Test
    @DisplayName("AC-4: N no baja de 2 y los botones se deshabilitan en el mínimo")
    fun minimumBound() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SetSlices(2))
        vm.onIntent(SlicerIntent.Decrement)
        assertEquals(2, vm.state.value.config.slices)
        assertFalse(vm.state.value.canDecrease)
        assertTrue(vm.state.value.canIncrease)
    }

    @Test
    @DisplayName("AC-4: N no sube de 16 y los botones se deshabilitan en el máximo")
    fun maximumBound() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SetSlices(16))
        vm.onIntent(SlicerIntent.Increment)
        assertEquals(16, vm.state.value.config.slices)
        assertFalse(vm.state.value.canIncrease)
        assertTrue(vm.state.value.canDecrease)
    }

    @Test
    @DisplayName("AC-5: los atajos fijan N")
    fun quickCounts() {
        val vm = viewModel()
        listOf(3, 5, 7, 13).forEach {
            vm.onIntent(SlicerIntent.SetSlices(it))
            assertEquals(it, vm.state.value.config.slices)
        }
    }

    @Test
    @DisplayName("AC-6: valores fuera de rango o inválidos se ajustan al límite más cercano")
    fun invalidValuesAreClamped() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SetSlices(99))
        assertEquals(16, vm.state.value.config.slices)
        vm.onIntent(SlicerIntent.SetSlices(0))
        assertEquals(2, vm.state.value.config.slices)
        vm.onIntent(SlicerIntent.SetSlices(5))
        vm.onIntent(SlicerIntent.SetSlices(null))
        assertEquals(2, vm.state.value.config.slices)
    }

    @Test
    @DisplayName("AC-7..9: cambiar de forma recalcula la geometría")
    fun shapeChangesGeometry() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SelectShape(GuideShape.Square))
        assertTrue(vm.state.value.geometry.outline is Outline.RoundedSquare)
        assertEquals(GuideSummary.Grid(3, 3), vm.state.value.summary)
        vm.onIntent(SlicerIntent.SelectShape(GuideShape.Oval))
        assertTrue(vm.state.value.geometry.outline is Outline.Ellipse)
        vm.onIntent(SlicerIntent.SelectShape(GuideShape.Triangle))
        assertTrue(vm.state.value.geometry.outline is Outline.Triangle)
        assertEquals(GuideSummary.Equal(GuideShape.Triangle, 8), vm.state.value.summary)
    }

    @Test
    @DisplayName("AC-11: cambiar la forma conserva N y la rotación")
    fun shapeKeepsSlicesAndRotation() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SetSlices(12))
        vm.onIntent(SlicerIntent.Rotate(SlicerConfig.ROTATION_STEP))
        vm.onIntent(SlicerIntent.SelectShape(GuideShape.Oval))
        assertEquals(SlicerConfig(GuideShape.Oval, 12, 15), vm.state.value.config)
    }

    @Test
    @DisplayName("AC-12: rotar suma o resta 15 grados y normaliza")
    fun rotation() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.Rotate(-SlicerConfig.ROTATION_STEP))
        assertEquals(345, vm.state.value.config.rotationDegrees)
        vm.onIntent(SlicerIntent.Rotate(SlicerConfig.ROTATION_STEP))
        vm.onIntent(SlicerIntent.Rotate(SlicerConfig.ROTATION_STEP))
        assertEquals(15, vm.state.value.config.rotationDegrees)
    }

    @Test
    @DisplayName("AC-13: reiniciar restaura Round, 8 y 0 grados")
    fun reset() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.SelectShape(GuideShape.Square))
        vm.onIntent(SlicerIntent.SetSlices(5))
        vm.onIntent(SlicerIntent.Rotate(45))
        vm.onIntent(SlicerIntent.Reset)
        assertEquals(SlicerConfig(), vm.state.value.config)
    }

    @Test
    @DisplayName("AC-13: reiniciar no apaga la linterna")
    fun resetKeepsTorch() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.TorchAvailabilityChanged(true))
        vm.onIntent(SlicerIntent.ToggleTorch)
        vm.onIntent(SlicerIntent.Reset)
        assertTrue(vm.state.value.torchOn)
    }

    @Test
    @DisplayName("AC-14: la linterna alterna solo si el dispositivo la tiene")
    fun torchToggle() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.ToggleTorch)
        assertFalse(vm.state.value.torchOn)

        vm.onIntent(SlicerIntent.TorchAvailabilityChanged(true))
        vm.onIntent(SlicerIntent.ToggleTorch)
        assertTrue(vm.state.value.torchOn)
        vm.onIntent(SlicerIntent.ToggleTorch)
        assertFalse(vm.state.value.torchOn)
    }

    @Test
    @DisplayName("AC-14: si la linterna deja de estar disponible se apaga")
    fun torchUnavailableTurnsOff() {
        val vm = viewModel()
        vm.onIntent(SlicerIntent.TorchAvailabilityChanged(true))
        vm.onIntent(SlicerIntent.ToggleTorch)
        vm.onIntent(SlicerIntent.TorchAvailabilityChanged(false))
        assertFalse(vm.state.value.torchOn)
        assertFalse(vm.state.value.torchAvailable)
    }

    @Test
    @DisplayName("el state emite cada cambio en orden")
    fun stateEmissions() = runTest {
        val vm = viewModel()
        vm.state.test {
            assertEquals(8, awaitItem().config.slices)
            vm.onIntent(SlicerIntent.Increment)
            assertEquals(9, awaitItem().config.slices)
            vm.onIntent(SlicerIntent.Increment)
            assertEquals(10, awaitItem().config.slices)
        }
    }
}
