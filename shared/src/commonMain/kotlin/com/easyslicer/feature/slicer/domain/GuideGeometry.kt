package com.easyslicer.feature.slicer.domain

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/** Punto en coordenadas normalizadas del cuadrado unidad (0..1 en ambos ejes). */
data class GuidePoint(val x: Float, val y: Float)

/** Línea de corte entre dos puntos normalizados. */
data class GuideSegment(val start: GuidePoint, val end: GuidePoint)

/** Contorno de la guía, en coordenadas normalizadas. */
sealed interface Outline {
    data class Circle(val center: GuidePoint, val radius: Float) : Outline
    data class Ellipse(val center: GuidePoint, val radiusX: Float, val radiusY: Float) : Outline
    data class Triangle(val top: GuidePoint, val bottomRight: GuidePoint, val bottomLeft: GuidePoint) : Outline
    data class RoundedSquare(val topLeft: GuidePoint, val side: Float, val cornerRadius: Float) : Outline
}

/**
 * Geometría completa de la guía, en el cuadrado unidad y **sin rotar** (la rotación se aplica
 * al dibujar).
 *
 * @property showCenterMark si debe dibujarse la marca del centro (solo guías radiales).
 */
data class GuideGeometry(
    val outline: Outline,
    val cuts: List<GuideSegment>,
    val showCenterMark: Boolean,
)

/**
 * Construye la [GuideGeometry] de una forma. Las proporciones salen del diseño
 * (`design/ar_camera.html`, viewBox 260×260), divididas por 260.
 */
class BuildGuideGeometry {
    operator fun invoke(shape: GuideShape, slices: Int): GuideGeometry = when (shape) {
        GuideShape.Round -> radial(radiusX = ROUND_RADIUS, radiusY = ROUND_RADIUS, slices = slices) {
            Outline.Circle(CENTER, ROUND_RADIUS)
        }
        GuideShape.Oval -> radial(radiusX = OVAL_RADIUS_X, radiusY = OVAL_RADIUS_Y, slices = slices) {
            Outline.Ellipse(CENTER, OVAL_RADIUS_X, OVAL_RADIUS_Y)
        }
        GuideShape.Square -> square(slices)
        GuideShape.Triangle -> triangle(slices)
    }

    private fun radial(
        radiusX: Float,
        radiusY: Float,
        slices: Int,
        outline: () -> Outline,
    ): GuideGeometry {
        val cuts = List(slices) { index ->
            // El primer corte apunta hacia arriba (-90°) y avanza en sentido horario.
            val angle = index * 2 * PI / slices - PI / 2
            GuideSegment(
                start = CENTER,
                end = GuidePoint(
                    x = CENTER.x + (radiusX * cos(angle)).toFloat(),
                    y = CENTER.y + (radiusY * sin(angle)).toFloat(),
                ),
            )
        }
        return GuideGeometry(outline = outline(), cuts = cuts, showCenterMark = true)
    }

    private fun square(slices: Int): GuideGeometry {
        val (columns, rows) = gridFor(slices)
        val origin = CENTER.x - SQUARE_SIDE / 2
        val vertical = (1 until columns).map { column ->
            val x = origin + SQUARE_SIDE * column / columns
            GuideSegment(GuidePoint(x, origin), GuidePoint(x, origin + SQUARE_SIDE))
        }
        val horizontal = (1 until rows).map { row ->
            val y = origin + SQUARE_SIDE * row / rows
            GuideSegment(GuidePoint(origin, y), GuidePoint(origin + SQUARE_SIDE, y))
        }
        return GuideGeometry(
            outline = Outline.RoundedSquare(GuidePoint(origin, origin), SQUARE_SIDE, SQUARE_CORNER),
            cuts = vertical + horizontal,
            showCenterMark = false,
        )
    }

    /**
     * Triángulo equilátero con el centroide en el centro. Como el centroide equidista de los tres
     * lados, los cortes del centroide a puntos equiespaciados sobre el perímetro dan porciones de
     * igual área. El primer corte va al vértice superior y avanza en sentido horario.
     */
    private fun triangle(slices: Int): GuideGeometry {
        val top = GuidePoint(CENTER.x, CENTER.y - TRIANGLE_RADIUS)
        val bottomRight = GuidePoint(
            CENTER.x + TRIANGLE_RADIUS * (sqrt(3.0) / 2).toFloat(),
            CENTER.y + TRIANGLE_RADIUS / 2,
        )
        val bottomLeft = GuidePoint(2 * CENTER.x - bottomRight.x, bottomRight.y)
        val vertices = listOf(top, bottomRight, bottomLeft)
        val edges = vertices.indices.map { vertices[it] to vertices[(it + 1) % vertices.size] }
        val lengths = edges.map { (a, b) -> hypot(b.x - a.x, b.y - a.y) }
        val perimeter = lengths.sum()
        val cuts = List(slices) { index ->
            var remaining = perimeter * index / slices
            var edge = 0
            while (edge < edges.lastIndex && remaining >= lengths[edge]) {
                remaining -= lengths[edge]
                edge++
            }
            val (a, b) = edges[edge]
            val t = remaining / lengths[edge]
            GuideSegment(CENTER, GuidePoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
        }
        return GuideGeometry(Outline.Triangle(top, bottomRight, bottomLeft), cuts, showCenterMark = true)
    }

    private companion object {
        const val VIEW_BOX = 260f
        val CENTER = GuidePoint(0.5f, 0.5f)
        const val ROUND_RADIUS = 104f / VIEW_BOX
        const val OVAL_RADIUS_X = 112f / VIEW_BOX
        const val OVAL_RADIUS_Y = 78f / VIEW_BOX
        const val SQUARE_SIDE = 192f / VIEW_BOX
        /** Radio circunscrito del triángulo equilátero (lado ≈ 208). */
        const val TRIANGLE_RADIUS = 120f / VIEW_BOX
        const val SQUARE_CORNER = 8f / VIEW_BOX
    }
}
