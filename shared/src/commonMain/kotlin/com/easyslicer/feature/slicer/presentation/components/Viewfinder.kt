package com.easyslicer.feature.slicer.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.easyslicer.core.ui.theme.SlicerTheme
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.SlicerConfig
import com.easyslicer.feature.slicer.presentation.SlicerIntent
import com.easyslicer.feature.slicer.presentation.SlicerState
import com.easyslicer.feature.slicer.presentation.camera.CameraPreview
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_reset_cd
import com.easyslicer.resources.slicer_rotate_left_cd
import com.easyslicer.resources.slicer_rotate_right_cd
import com.easyslicer.resources.slicer_status_slices
import com.easyslicer.resources.slicer_status_squares
import com.easyslicer.resources.slicer_viewfinder_cd
import org.jetbrains.compose.resources.stringResource

/** Visor: cámara en vivo + retícula + estado + guía de corte + controles de rotación. */
@Composable
internal fun Viewfinder(
    state: SlicerState,
    onIntent: (SlicerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    val description = stringResource(Res.string.slicer_viewfinder_cd)
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(2.dp, SlicerTheme.extras.border, shape)
            .semantics { contentDescription = description },
    ) {
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            torchEnabled = state.torchOn,
            onTorchAvailable = { onIntent(SlicerIntent.TorchAvailabilityChanged(it)) },
        )
        ReticleCorners(Modifier.fillMaxSize().padding(12.dp))
        StatusPill(state, Modifier.align(Alignment.TopStart).padding(12.dp))

        BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            GuideOverlay(
                geometry = state.geometry,
                rotationDegrees = state.config.rotationDegrees,
                lineWidth = state.config.lineWidth,
                lineColor = state.config.lineColor,
                modifier = Modifier.size(minOf(maxWidth, maxHeight, MAX_OVERLAY_SIZE)),
            )
        }

        Row(
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconSquareButton(
                icon = SlicerIcons.RotateLeft,
                contentDescription = stringResource(Res.string.slicer_rotate_left_cd),
                onClick = { onIntent(SlicerIntent.Rotate(-SlicerConfig.ROTATION_STEP)) },
                tag = TAG_ROTATE_LEFT,
            )
            IconSquareButton(
                icon = SlicerIcons.RotateLeft,
                contentDescription = stringResource(Res.string.slicer_rotate_right_cd),
                onClick = { onIntent(SlicerIntent.Rotate(SlicerConfig.ROTATION_STEP)) },
                mirrored = true,
                tag = TAG_ROTATE_RIGHT,
            )
            IconSquareButton(
                icon = SlicerIcons.RestartAlt,
                contentDescription = stringResource(Res.string.slicer_reset_cd),
                onClick = { onIntent(SlicerIntent.Reset) },
                tag = TAG_RESET,
            )
        }
    }
}

@Composable
private fun StatusPill(state: SlicerState, modifier: Modifier = Modifier) {
    val slices = state.config.slices
    val label = if (state.config.shape == GuideShape.Square) {
        stringResource(Res.string.slicer_status_squares, slices)
    } else {
        stringResource(Res.string.slicer_status_slices, slices)
    }
    val border = SlicerTheme.extras.border
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(2.dp, border, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .border(1.dp, border, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(TAG_STATUS),
        )
    }
}

/** Cuatro esquinas de retícula (20dp, trazo de 2dp) como en el diseño. */
@Composable
private fun ReticleCorners(modifier: Modifier = Modifier) {
    Canvas(modifier.testTag(TAG_RETICLE)) {
        val arm = 20.dp.toPx()
        val width = 2.dp.toPx()
        val color = Color.White
        val half = width / 2
        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
            drawLine(color, Offset(x, y + half * dy), Offset(x + arm * dx, y + half * dy), strokeWidth = width)
            drawLine(color, Offset(x + half * dx, y), Offset(x + half * dx, y + arm * dy), strokeWidth = width)
        }
        corner(0f, 0f, 1f, 1f)
        corner(size.width, 0f, -1f, 1f)
        corner(0f, size.height, 1f, -1f)
        corner(size.width, size.height, -1f, -1f)
    }
}

private val MAX_OVERLAY_SIZE = 260.dp

const val TAG_ROTATE_LEFT = "rotate_left"
const val TAG_ROTATE_RIGHT = "rotate_right"
const val TAG_RESET = "reset_guide"
const val TAG_STATUS = "status_label"
const val TAG_RETICLE = "reticle"
