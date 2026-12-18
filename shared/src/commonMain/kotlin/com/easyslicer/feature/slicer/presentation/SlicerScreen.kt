package com.easyslicer.feature.slicer.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyslicer.core.ui.theme.SlicerTheme
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.GuideSummary
import com.easyslicer.feature.slicer.presentation.camera.CameraPermissionGate
import com.easyslicer.feature.slicer.presentation.camera.rememberCameraPermissionState
import com.easyslicer.feature.slicer.presentation.components.IconSquareButton
import com.easyslicer.feature.slicer.presentation.components.LineColorSelector
import com.easyslicer.feature.slicer.presentation.components.LineWidthSelector
import com.easyslicer.feature.slicer.presentation.components.QuickCounts
import com.easyslicer.feature.slicer.presentation.components.ShapeSelector
import com.easyslicer.feature.slicer.presentation.components.SliceStepper
import com.easyslicer.feature.slicer.presentation.components.SlicerIcons
import com.easyslicer.feature.slicer.presentation.components.Viewfinder
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_flash_toggle_cd
import com.easyslicer.resources.slicer_shape_oval
import com.easyslicer.resources.slicer_shape_triangle
import com.easyslicer.resources.slicer_shape_round
import com.easyslicer.resources.slicer_shape_square
import com.easyslicer.resources.slicer_subtitle_equal
import com.easyslicer.resources.slicer_subtitle_grid
import com.easyslicer.resources.slicer_subtitle_radial
import com.easyslicer.resources.slicer_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Punto de entrada de la feature: conecta el ViewModel y protege la pantalla con el permiso de cámara. */
@Composable
fun SlicerRoute(viewModel: SlicerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CameraPermissionGate(permission = rememberCameraPermissionState()) {
        SlicerScreen(state = state, onIntent = viewModel::onIntent)
    }
}

/** Pantalla sin estado propio: pinta [state] y emite [SlicerIntent]. */
@Composable
fun SlicerScreen(
    state: SlicerState,
    onIntent: (SlicerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize()) {
            Header(state, onIntent)
            Viewfinder(
                state = state,
                onIntent = onIntent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .heightIn(min = 240.dp)
                    .padding(horizontal = PAGE_MARGIN)
                    .padding(bottom = 12.dp),
            )
            Dock(state, onIntent)
        }
    }
}

@Composable
private fun Header(state: SlicerState, onIntent: (SlicerIntent) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = PAGE_MARGIN, end = PAGE_MARGIN, top = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.slicer_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle(state.summary),
                style = SlicerTheme.extras.monoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(TAG_SUBTITLE),
            )
        }
        IconSquareButton(
            icon = if (state.torchOn) SlicerIcons.FlashOn else SlicerIcons.FlashOff,
            contentDescription = stringResource(Res.string.slicer_flash_toggle_cd),
            onClick = { onIntent(SlicerIntent.ToggleTorch) },
            size = 40.dp,
            enabled = state.torchAvailable,
            tag = TAG_TORCH,
        )
    }
}

@Composable
private fun Dock(state: SlicerState, onIntent: (SlicerIntent) -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = 2.dp, color = SlicerTheme.extras.border)
        Column(
            modifier = Modifier.padding(horizontal = PAGE_MARGIN, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShapeSelector(
                selected = state.config.shape,
                onSelect = { onIntent(SlicerIntent.SelectShape(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SliceStepper(
                    slices = state.config.slices,
                    canDecrease = state.canDecrease,
                    canIncrease = state.canIncrease,
                    onIntent = onIntent,
                )
                QuickCounts(
                    selected = state.config.slices,
                    onSelect = { onIntent(SlicerIntent.SetSlices(it)) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LineWidthSelector(
                    selected = state.config.lineWidth,
                    onSelect = { onIntent(SlicerIntent.SelectLineWidth(it)) },
                )
                LineColorSelector(
                    selected = state.config.lineColor,
                    onSelect = { onIntent(SlicerIntent.SelectLineColor(it)) },
                )
            }
        }
    }
}

/** Convierte el [GuideSummary] del dominio en el subtítulo localizado. */
@Composable
private fun subtitle(summary: GuideSummary): String = when (summary) {
    is GuideSummary.Radial -> stringResource(
        Res.string.slicer_subtitle_radial,
        stringResource(
            when (summary.shape) {
                GuideShape.Oval -> Res.string.slicer_shape_oval
                else -> Res.string.slicer_shape_round
            },
        ),
        formatDegrees(summary.degreesPerSlice),
    )
    is GuideSummary.Equal -> stringResource(
        Res.string.slicer_subtitle_equal,
        stringResource(Res.string.slicer_shape_triangle),
        summary.slices,
    )
    is GuideSummary.Grid -> stringResource(
        Res.string.slicer_subtitle_grid,
        stringResource(Res.string.slicer_shape_square),
        summary.columns,
        summary.rows,
    )
}

private val PAGE_MARGIN = 16.dp
private val MAX_CONTENT_WIDTH = 448.dp

const val TAG_SUBTITLE = "subtitle"
const val TAG_TORCH = "torch"
