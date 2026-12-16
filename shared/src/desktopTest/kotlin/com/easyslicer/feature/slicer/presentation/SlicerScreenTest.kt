package com.easyslicer.feature.slicer.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import com.easyslicer.core.ui.theme.EasySlicerTheme
import com.easyslicer.feature.slicer.domain.BuildGuideGeometry
import com.easyslicer.feature.slicer.domain.ClampSlices
import com.easyslicer.feature.slicer.domain.DescribeGuide
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.RotateGuide
import com.easyslicer.feature.slicer.presentation.camera.TAG_CAMERA_PLACEHOLDER
import com.easyslicer.feature.slicer.presentation.components.TAG_DECREASE
import com.easyslicer.feature.slicer.presentation.components.TAG_INCREASE
import com.easyslicer.feature.slicer.presentation.components.TAG_OVERLAY
import com.easyslicer.feature.slicer.presentation.components.TAG_RESET
import com.easyslicer.feature.slicer.presentation.components.TAG_RETICLE
import com.easyslicer.feature.slicer.presentation.components.TAG_ROTATE_LEFT
import com.easyslicer.feature.slicer.presentation.components.TAG_ROTATE_RIGHT
import com.easyslicer.feature.slicer.presentation.components.TAG_SLICE_INPUT
import com.easyslicer.feature.slicer.presentation.components.TAG_STATUS
import com.easyslicer.feature.slicer.presentation.components.quickTag
import com.easyslicer.feature.slicer.presentation.components.shapeTag
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_shape_round
import com.easyslicer.resources.slicer_shape_square
import com.easyslicer.resources.slicer_status_slices
import com.easyslicer.resources.slicer_status_squares
import com.easyslicer.resources.slicer_subtitle_grid
import com.easyslicer.resources.slicer_subtitle_radial
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas de la pantalla con el ViewModel real (casos de uso puros, sin mocks) para ejercitar el
 * flujo completo intent → estado → UI, más pruebas con `onIntent` espía para los eventos.
 */
@OptIn(ExperimentalTestApi::class)
class SlicerScreenTest {

    private fun newViewModel() = SlicerViewModel(ClampSlices(), RotateGuide(), BuildGuideGeometry(), DescribeGuide())

    private fun statusSlices(n: Int) = runBlocking { getString(Res.string.slicer_status_slices, n) }
    private fun statusSquares(n: Int) = runBlocking { getString(Res.string.slicer_status_squares, n) }

    private fun androidx.compose.ui.test.ComposeUiTest.setSlicer(viewModel: SlicerViewModel) {
        setContent {
            EasySlicerTheme {
                val state by viewModel.state.collectAsState()
                SlicerScreen(state = state, onIntent = viewModel::onIntent)
            }
        }
    }

    @Test
    @DisplayName("AC-1/2/3: el estado inicial muestra visor, retícula, overlay, subtítulo y píldora")
    fun initialScreen() = runComposeUiTest {
        setSlicer(newViewModel())
        val round = runBlocking { getString(Res.string.slicer_shape_round) }
        val subtitle = runBlocking { getString(Res.string.slicer_subtitle_radial, round, "45") }

        onNodeWithTag(TAG_SUBTITLE).assertTextEquals(subtitle)
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(8))
        onNodeWithTag(TAG_OVERLAY).assertIsDisplayed()
        onNodeWithTag(TAG_RETICLE).assertIsDisplayed()
        onNodeWithTag(TAG_CAMERA_PLACEHOLDER).assertIsDisplayed()
        onNodeWithTag(shapeTag(GuideShape.Round)).assertIsSelected()
    }

    @Test
    @DisplayName("AC-4: el stepper suma y resta y deshabilita '−' en el mínimo")
    fun stepper() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(TAG_INCREASE).performClick()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(9))

        repeat(7) { onNodeWithTag(TAG_DECREASE).performClick() }
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(2))
        onNodeWithTag(TAG_DECREASE).assertIsNotEnabled()
        onNodeWithTag(TAG_INCREASE).assertIsEnabled()
    }

    @Test
    @DisplayName("AC-4: '+' se deshabilita en el máximo")
    fun stepperMaximum() = runComposeUiTest {
        setSlicer(newViewModel())
        repeat(8) { onNodeWithTag(TAG_INCREASE).performClick() }
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(16))
        onNodeWithTag(TAG_INCREASE).assertIsNotEnabled()
    }

    @Test
    @DisplayName("AC-5: los atajos fijan N y resaltan el activo")
    fun quickCounts() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(quickTag(13)).performClick()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(13))
        onNodeWithTag(quickTag(13)).assertIsSelected()
        onNodeWithTag(quickTag(3)).performClick()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(3))
        onNodeWithTag(quickTag(3)).assertIsSelected()
    }

    @Test
    @DisplayName("AC-6: el campo numérico ajusta valores fuera de rango")
    fun numericField() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(TAG_SLICE_INPUT).performTextReplacement("20")
        onNodeWithTag(TAG_SLICE_INPUT).performImeAction()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(16))

        onNodeWithTag(TAG_SLICE_INPUT).performTextReplacement("5")
        onNodeWithTag(TAG_SLICE_INPUT).performImeAction()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(5))

        onNodeWithTag(TAG_SLICE_INPUT).performTextReplacement("")
        onNodeWithTag(TAG_SLICE_INPUT).performImeAction()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(2))
    }

    @Test
    @DisplayName("AC-3/9/10: Square muestra la cuadrícula en el subtítulo y 'squares' en la píldora")
    fun squareShape() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(shapeTag(GuideShape.Square)).performClick()
        val square = runBlocking { getString(Res.string.slicer_shape_square) }
        onNodeWithTag(TAG_SUBTITLE).assertTextEquals(runBlocking { getString(Res.string.slicer_subtitle_grid, square, 3, 3) })
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSquares(8))
        onNodeWithTag(shapeTag(GuideShape.Square)).assertIsSelected()
    }

    @Test
    @DisplayName("AC-10: el subtítulo radial usa un decimal si 360 no es divisible por N")
    fun subtitleDecimal() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(quickTag(7)).performClick()
        val round = runBlocking { getString(Res.string.slicer_shape_round) }
        onNodeWithTag(TAG_SUBTITLE).assertTextEquals(runBlocking { getString(Res.string.slicer_subtitle_radial, round, "51.4") })
    }

    @Test
    @DisplayName("AC-13: reiniciar restaura la guía por defecto")
    fun reset() = runComposeUiTest {
        setSlicer(newViewModel())
        onNodeWithTag(shapeTag(GuideShape.Oval)).performClick()
        onNodeWithTag(quickTag(13)).performClick()
        onNodeWithTag(TAG_RESET).performClick()
        onNodeWithTag(TAG_STATUS).assertTextEquals(statusSlices(8))
        onNodeWithTag(shapeTag(GuideShape.Round)).assertIsSelected()
    }

    @Test
    @DisplayName("AC-12: los botones de rotación emiten ±15 grados")
    fun rotationIntents() = runComposeUiTest {
        val intents = mutableListOf<SlicerIntent>()
        val viewModel = newViewModel()
        setContent { EasySlicerTheme { SlicerScreen(viewModel.state.value, onIntent = { intents += it }) } }
        onNodeWithTag(TAG_ROTATE_LEFT).performClick()
        onNodeWithTag(TAG_ROTATE_RIGHT).performClick()
        assertEquals(listOf(SlicerIntent.Rotate(-15), SlicerIntent.Rotate(15)), intents.userIntents())
    }

    @Test
    @DisplayName("AC-14: la linterna está deshabilitada sin flash y emite ToggleTorch con flash")
    fun torchButton() = runComposeUiTest {
        val intents = mutableListOf<SlicerIntent>()
        val base = newViewModel().state.value
        var state by mutableStateOf(base)
        setContent { EasySlicerTheme { SlicerScreen(state, onIntent = { intents += it }) } }

        onNodeWithTag(TAG_TORCH).assertIsNotEnabled()
        state = base.copy(torchAvailable = true)
        onNodeWithTag(TAG_TORCH).assertIsEnabled().performClick()
        assertEquals(listOf<SlicerIntent>(SlicerIntent.ToggleTorch), intents.userIntents())
    }

    @Test
    @DisplayName("AC-14/20: la cámara sin soporte informa que no hay linterna")
    fun stubCameraReportsNoTorch() = runComposeUiTest {
        val intents = mutableListOf<SlicerIntent>()
        val state = newViewModel().state.value
        setContent { EasySlicerTheme { SlicerScreen(state, onIntent = { intents += it }) } }
        waitForIdle()
        assertEquals(listOf<SlicerIntent>(SlicerIntent.TorchAvailabilityChanged(false)), intents)
    }

    /** Intents originados por el usuario (descarta los que informa la cámara). */
    private fun List<SlicerIntent>.userIntents() = filterNot { it is SlicerIntent.TorchAvailabilityChanged }
}
