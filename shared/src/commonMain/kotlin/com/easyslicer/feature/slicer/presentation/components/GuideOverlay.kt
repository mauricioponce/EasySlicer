package com.easyslicer.feature.slicer.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.easyslicer.core.ui.theme.SlicerTheme
import com.easyslicer.feature.slicer.domain.GuideGeometry
import com.easyslicer.feature.slicer.domain.GuidePoint
import com.easyslicer.feature.slicer.domain.LineColor
import com.easyslicer.feature.slicer.domain.LineWidth
import com.easyslicer.feature.slicer.domain.Outline
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_overlay_cd
import org.jetbrains.compose.resources.stringResource

/**
 * Guía de corte dibujada sobre la cámara. Reproduce el SVG del diseño (viewBox 260): cada
 * trazo lleva un halo blanco debajo para mantener el contraste sobre cualquier imagen.
 * Los grosores escalan con el tamaño del cuadrado.
 *
 * @param geometry geometría normalizada y sin rotar.
 * @param rotationDegrees giro horario de toda la guía alrededor del centro.
 * @param lineWidth grosor de las líneas segmentadas.
 * @param lineColor color de las líneas segmentadas.
 */
@Composable
fun GuideOverlay(
    geometry: GuideGeometry,
    rotationDegrees: Int,
    lineWidth: LineWidth = LineWidth.Thin,
    lineColor: LineColor = LineColor.Dark,
    modifier: Modifier = Modifier,
) {
    val extras = SlicerTheme.extras
    val ink = lineColor.toColor(extras.overlayDark)
    val halo = if (lineColor == LineColor.White) extras.overlayDark else extras.overlayHalo
    val description = stringResource(Res.string.slicer_overlay_cd)
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .testTag(TAG_OVERLAY)
            .semantics { contentDescription = description },
    ) {
        val unit = size.minDimension / VIEW_BOX
        val style = Stroke(
            width = lineWidth.factor * unit,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8 * unit, 6 * unit)),
        )
        rotate(degrees = rotationDegrees.toFloat(), pivot = center) {
            drawOutline(geometry.outline, style, ink)
            drawCuts(geometry, style, ink)
            if (geometry.showCenterMark) {
                drawCircle(halo, radius = 6 * unit, center = center)
                drawCircle(ink, radius = 6 * unit, center = center, style = Stroke(2.5f * unit))
            }
        }
    }
}

private fun DrawScope.drawOutline(outline: Outline, style: Stroke, ink: Color) {
    val side = size.minDimension
    when (outline) {
        is Outline.Circle -> drawCircle(ink, outline.radius * side, outline.center.px(side), style = style)
        is Outline.Ellipse -> {
            val c = outline.center.px(side)
            val topLeft = Offset(c.x - outline.radiusX * side, c.y - outline.radiusY * side)
            drawOval(ink, topLeft, Size(outline.radiusX * 2 * side, outline.radiusY * 2 * side), style = style)
        }
        is Outline.Triangle -> {
            val path = Path().apply {
                val top = outline.top.px(side)
                moveTo(top.x, top.y)
                outline.bottomRight.px(side).let { lineTo(it.x, it.y) }
                outline.bottomLeft.px(side).let { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, ink, style = style)
        }
        is Outline.RoundedSquare -> {
            val squareSize = Size(outline.side * side, outline.side * side)
            drawRoundRect(ink, outline.topLeft.px(side), squareSize, CornerRadius(outline.cornerRadius * side), style = style)
        }
    }
}

/** Los cortes usan exactamente el mismo trazo (color, grosor y segmentado) que el contorno. */
private fun DrawScope.drawCuts(geometry: GuideGeometry, style: Stroke, ink: Color) {
    val side = size.minDimension
    geometry.cuts.forEach { cut ->
        drawLine(
            ink, cut.start.px(side), cut.end.px(side),
            strokeWidth = style.width, cap = StrokeCap.Butt, pathEffect = style.pathEffect,
        )
    }
}

/** Grosor en unidades del viewBox; [LineWidth.Thin] es el trazo original. */
private val LineWidth.factor: Float
    get() = when (this) {
        LineWidth.Thin -> 1.5f
        LineWidth.Medium -> 3f
        LineWidth.Thick -> 5f
    }

internal fun LineColor.toColor(dark: Color): Color = when (this) {
    LineColor.Dark -> dark
    LineColor.White -> Color.White
    LineColor.Yellow -> Color(0xFFFFD60A)
}

private fun GuidePoint.px(side: Float) = Offset(x * side, y * side)

private const val VIEW_BOX = 260f
const val TAG_OVERLAY = "overlay"
