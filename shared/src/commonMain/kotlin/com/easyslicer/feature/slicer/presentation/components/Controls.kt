package com.easyslicer.feature.slicer.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.easyslicer.core.ui.theme.SlicerTheme
import com.easyslicer.feature.slicer.domain.GuideShape
import com.easyslicer.feature.slicer.domain.LineColor
import com.easyslicer.feature.slicer.domain.LineWidth
import com.easyslicer.feature.slicer.presentation.SlicerIntent
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_decrease_cd
import com.easyslicer.resources.slicer_increase_cd
import com.easyslicer.resources.slicer_line_color_cd
import com.easyslicer.resources.slicer_line_color_dark
import com.easyslicer.resources.slicer_line_color_white
import com.easyslicer.resources.slicer_line_color_yellow
import com.easyslicer.resources.slicer_line_width_cd
import com.easyslicer.resources.slicer_line_width_medium
import com.easyslicer.resources.slicer_line_width_thick
import com.easyslicer.resources.slicer_line_width_thin
import com.easyslicer.resources.slicer_quick_counts_cd
import com.easyslicer.resources.slicer_shape_group_cd
import com.easyslicer.resources.slicer_shape_oval
import com.easyslicer.resources.slicer_shape_triangle
import com.easyslicer.resources.slicer_shape_round
import com.easyslicer.resources.slicer_shape_square
import com.easyslicer.resources.slicer_slices_cd
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val BorderWidth = 2.dp
private val ControlShape = RoundedCornerShape(8.dp)

/** Botón cuadrado con ícono y borde de 2dp del diseño. */
@Composable
internal fun IconSquareButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    enabled: Boolean = true,
    mirrored: Boolean = false,
    tag: String? = null,
) {
    val border = SlicerTheme.extras.border
    Box(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(ControlShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(BorderWidth, border, ControlShape)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp).graphicsLayer { scaleX = if (mirrored) -1f else 1f },
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
        )
    }
}

/** Selector de forma: cuatro chips (Round, Triangle, Oval, Square) en una fila. */
@Composable
internal fun ShapeSelector(
    selected: GuideShape,
    onSelect: (GuideShape) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupDescription = stringResource(Res.string.slicer_shape_group_cd)
    Row(
        modifier = modifier.semantics { contentDescription = groupDescription },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GuideShape.entries.forEach { shape ->
            ShapeChip(
                shape = shape,
                selected = shape == selected,
                onClick = { onSelect(shape) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ShapeChip(
    shape: GuideShape,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val container = if (selected) colors.primary else colors.surfaceContainerLowest
    val content = if (selected) colors.onPrimary else colors.onSurface
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .border(BorderWidth, SlicerTheme.extras.border, CircleShape)
            .testTag(shapeTag(shape))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShapeGlyph(shape, content)
        Text(
            text = stringResource(shape.label()),
            style = MaterialTheme.typography.labelMedium,
            color = content,
            maxLines = 1,
        )
    }
}

/** Glifo de la forma, dibujado como contorno (equivale a los íconos `circle`, `crop_square` y `panorama_horizontal`). */
@Composable
private fun ShapeGlyph(shape: GuideShape, color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx())
        val inset = stroke.width / 2
        when (shape) {
            GuideShape.Round -> drawCircle(color, radius = size.minDimension / 2 - inset, style = stroke)
            GuideShape.Square -> drawRoundRect(
                color,
                topLeft = Offset(inset + 1.dp.toPx(), inset + 1.dp.toPx()),
                size = Size(size.width - 2 * (inset + 1.dp.toPx()), size.height - 2 * (inset + 1.dp.toPx())),
                cornerRadius = CornerRadius(1.5.dp.toPx()),
                style = stroke,
            )
            GuideShape.Oval -> drawOval(
                color,
                topLeft = Offset(inset, size.height * 0.2f),
                size = Size(size.width - 2 * inset, size.height * 0.6f),
                style = stroke,
            )
            GuideShape.Triangle -> drawPath(
                Path().apply {
                    moveTo(size.width / 2, inset + 1.dp.toPx())
                    lineTo(size.width - inset, size.height - inset - 1.dp.toPx())
                    lineTo(inset, size.height - inset - 1.dp.toPx())
                    close()
                },
                color,
                style = stroke,
            )
        }
    }
}

private fun GuideShape.label(): StringResource = when (this) {
    GuideShape.Round -> Res.string.slicer_shape_round
    GuideShape.Square -> Res.string.slicer_shape_square
    GuideShape.Oval -> Res.string.slicer_shape_oval
    GuideShape.Triangle -> Res.string.slicer_shape_triangle
}

/**
 * Stepper de porciones: − [campo numérico] +. El campo confirma al pulsar "Hecho" o al perder el
 * foco; el valor se ajusta al rango permitido por el dominio.
 */
@Composable
internal fun SliceStepper(
    slices: Int,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onIntent: (SlicerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stepperShape = ControlShape
    val colors = MaterialTheme.colorScheme
    val fieldDescription = stringResource(Res.string.slicer_slices_cd)
    // Texto en edición; null = mostrar el valor del estado.
    var draft by remember { mutableStateOf<String?>(null) }
    val commit = {
        draft?.let { onIntent(SlicerIntent.SetSlices(it.toIntOrNull())) }
        draft = null
    }

    Row(
        modifier = modifier
            .clip(stepperShape)
            .background(colors.surfaceContainerLow)
            .border(BorderWidth, SlicerTheme.extras.border, stepperShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconSquareButton(
            icon = SlicerIcons.Remove,
            contentDescription = stringResource(Res.string.slicer_decrease_cd),
            onClick = { draft = null; onIntent(SlicerIntent.Decrement) },
            enabled = canDecrease,
            tag = TAG_DECREASE,
        )
        BasicTextField(
            value = draft ?: slices.toString(),
            onValueChange = { draft = it.filter(Char::isDigit).take(MAX_DIGITS) },
            modifier = Modifier
                .width(40.dp)
                .testTag(TAG_SLICE_INPUT)
                .semantics { contentDescription = fieldDescription }
                .onFocusChanged { if (!it.isFocused) commit() },
            singleLine = true,
            textStyle = SlicerTheme.extras.monoLarge.copy(color = colors.onSurface, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { commit() }),
        )
        IconSquareButton(
            icon = SlicerIcons.Add,
            contentDescription = stringResource(Res.string.slicer_increase_cd),
            onClick = { draft = null; onIntent(SlicerIntent.Increment) },
            enabled = canIncrease,
            tag = TAG_INCREASE,
        )
    }
}

/** Atajos de cantidad (3, 5, 7, 13); el igual a [selected] aparece resaltado. */
@Composable
internal fun QuickCounts(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupDescription = stringResource(Res.string.slicer_quick_counts_cd)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.semantics { contentDescription = groupDescription },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        QUICK_COUNTS.forEach { count ->
            val isSelected = count == selected
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(ControlShape)
                    .background(if (isSelected) colors.primary else colors.surfaceContainerLowest)
                    .border(BorderWidth, SlicerTheme.extras.border, ControlShape)
                    .testTag(quickTag(count))
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(count) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    style = SlicerTheme.extras.monoSmall,
                    color = if (isSelected) colors.onPrimary else colors.onSurface,
                )
            }
        }
    }
}

/** Selector de grosor de línea: tres botones con una muestra del trazo. */
@Composable
internal fun LineWidthSelector(
    selected: LineWidth,
    onSelect: (LineWidth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupDescription = stringResource(Res.string.slicer_line_width_cd)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.semantics { contentDescription = groupDescription },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LineWidth.entries.forEach { width ->
            val isSelected = width == selected
            val label = stringResource(width.label())
            val ink = if (isSelected) colors.onPrimary else colors.onSurface
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(ControlShape)
                    .background(if (isSelected) colors.primary else colors.surfaceContainerLowest)
                    .border(BorderWidth, SlicerTheme.extras.border, ControlShape)
                    .testTag(lineWidthTag(width))
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(width) })
                    .semantics { this.contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(20.dp)) {
                    val thickness = when (width) {
                        LineWidth.Thin -> 1.5.dp
                        LineWidth.Medium -> 3.dp
                        LineWidth.Thick -> 5.dp
                    }.toPx()
                    drawLine(ink, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = thickness)
                }
            }
        }
    }
}

/** Selector de color de línea: tres muestras circulares. */
@Composable
internal fun LineColorSelector(
    selected: LineColor,
    onSelect: (LineColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupDescription = stringResource(Res.string.slicer_line_color_cd)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.semantics { contentDescription = groupDescription },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LineColor.entries.forEach { lineColor ->
            val isSelected = lineColor == selected
            val label = stringResource(lineColor.label())
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primary else colors.surfaceContainerLowest)
                    .border(BorderWidth, SlicerTheme.extras.border, CircleShape)
                    .testTag(lineColorTag(lineColor))
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(lineColor) })
                    .semantics { this.contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(lineColor.toColor(SlicerTheme.extras.overlayDark))
                        .border(1.dp, SlicerTheme.extras.border, CircleShape),
                )
            }
        }
    }
}

private fun LineWidth.label(): StringResource = when (this) {
    LineWidth.Thin -> Res.string.slicer_line_width_thin
    LineWidth.Medium -> Res.string.slicer_line_width_medium
    LineWidth.Thick -> Res.string.slicer_line_width_thick
}

private fun LineColor.label(): StringResource = when (this) {
    LineColor.Dark -> Res.string.slicer_line_color_dark
    LineColor.White -> Res.string.slicer_line_color_white
    LineColor.Yellow -> Res.string.slicer_line_color_yellow
}

private val QUICK_COUNTS = listOf(3, 5, 7, 13)
private const val MAX_DIGITS = 2
private const val DISABLED_ALPHA = 0.4f

const val TAG_DECREASE = "slices_decrease"
const val TAG_INCREASE = "slices_increase"
const val TAG_SLICE_INPUT = "slices_input"
fun shapeTag(shape: GuideShape) = "shape_${shape.name.lowercase()}"
fun lineWidthTag(width: LineWidth) = "line_width_${width.name.lowercase()}"
fun lineColorTag(color: LineColor) = "line_color_${color.name.lowercase()}"
fun quickTag(count: Int) = "quick_$count"
