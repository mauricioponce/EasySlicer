package com.easyslicer.feature.slicer.domain

import kotlin.math.abs
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class BuildGuideGeometryTest {

    private val build = BuildGuideGeometry()
    private val eps = 1e-9

    private fun assertClose(expected: Double, actual: Float, message: String = "") {
        assertTrue(abs(expected - actual) < 1e-5, "$message esperado=$expected real=$actual")
    }

    @Test
    @DisplayName("Round: círculo de radio 0.4 centrado y marca central")
    fun roundOutline() {
        val geometry = build(GuideShape.Round, 8)
        val outline = geometry.outline as Outline.Circle
        assertEquals(GuidePoint(0.5f, 0.5f), outline.center)
        assertClose(104.0 / 260.0, outline.radius)
        assertTrue(geometry.showCenterMark)
    }

    @ParameterizedTest(name = "{0} porciones -> {0} radios")
    @ValueSource(ints = [2, 3, 7, 8, 12, 16])
    @DisplayName("Round: genera N radios que parten del centro")
    fun roundCutCount(slices: Int) {
        val geometry = build(GuideShape.Round, slices)
        assertEquals(slices, geometry.cuts.size)
        geometry.cuts.forEach { assertEquals(GuidePoint(0.5f, 0.5f), it.start) }
    }

    @Test
    @DisplayName("Round: el primer radio apunta hacia arriba y el segundo (N=8) a 45 grados")
    fun roundAngles() {
        val cuts = build(GuideShape.Round, 8).cuts
        val radius = 104.0 / 260.0
        assertClose(0.5, cuts[0].end.x)
        assertClose(0.5 - radius, cuts[0].end.y)
        val diagonal = radius * kotlin.math.cos(Math.PI / 4)
        assertClose(0.5 + diagonal, cuts[1].end.x)
        assertClose(0.5 - diagonal, cuts[1].end.y)
    }

    @Test
    @DisplayName("Round: los radios terminan sobre el círculo")
    fun roundEndsOnCircle() {
        build(GuideShape.Round, 7).cuts.forEach {
            val dx = it.end.x - 0.5
            val dy = it.end.y - 0.5
            assertClose(104.0 / 260.0, kotlin.math.sqrt(dx * dx + dy * dy).toFloat())
        }
    }

    @Test
    @DisplayName("Triangle: equilátero con el vértice arriba y marca central")
    fun triangleOutline() {
        val geometry = build(GuideShape.Triangle, 6)
        val outline = geometry.outline as Outline.Triangle
        assertClose(0.5, outline.top.x)
        assertClose(0.5 - 120.0 / 260.0, outline.top.y)
        assertClose(outline.bottomRight.y.toDouble(), outline.bottomLeft.y)
        fun dist(a: GuidePoint, b: GuidePoint) = kotlin.math.hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
        val side = dist(outline.top, outline.bottomRight)
        assertClose(side, dist(outline.bottomRight, outline.bottomLeft).toFloat())
        assertClose(side, dist(outline.bottomLeft, outline.top).toFloat())
        assertTrue(geometry.showCenterMark)
    }

    @ParameterizedTest(name = "{0} porciones -> {0} cortes")
    @ValueSource(ints = [2, 3, 7, 8, 12, 16])
    @DisplayName("Triangle: N cortes desde el centro, el primero al vértice superior")
    fun triangleCuts(slices: Int) {
        val geometry = build(GuideShape.Triangle, slices)
        val outline = geometry.outline as Outline.Triangle
        assertEquals(slices, geometry.cuts.size)
        geometry.cuts.forEach { assertEquals(GuidePoint(0.5f, 0.5f), it.start) }
        assertClose(outline.top.x.toDouble(), geometry.cuts[0].end.x)
        assertClose(outline.top.y.toDouble(), geometry.cuts[0].end.y)
    }

    @Test
    @DisplayName("Triangle: las porciones tienen igual área")
    fun triangleEqualAreas() {
        val geometry = build(GuideShape.Triangle, 7)
        val outline = geometry.outline as Outline.Triangle
        val vertices = listOf(outline.top, outline.bottomRight, outline.bottomLeft)
        val ends = geometry.cuts.map { it.end }
        fun perimeterPosition(p: GuidePoint): Double {
            var offset = 0.0
            for (i in vertices.indices) {
                val a = vertices[i]
                val b = vertices[(i + 1) % 3]
                val len = kotlin.math.hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble())
                val cross = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
                val dot = (p.x - a.x) * (b.x - a.x) + (p.y - a.y) * (b.y - a.y)
                if (kotlin.math.abs(cross / len) < 1e-4 && dot >= -1e-6 && dot / len <= len + 1e-6) {
                    return offset + dot / len
                }
                offset += len
            }
            error("el corte no termina sobre el perímetro: $p")
        }
        val positions = ends.map(::perimeterPosition)
        val step = positions[1] - positions[0]
        positions.zipWithNext().forEach { (a, b) -> assertTrue(abs((b - a) - step) < 1e-4) }
    }

    @Test
    @DisplayName("Oval: elipse más ancha que alta y radios terminando sobre ella")
    fun ovalOutline() {
        val geometry = build(GuideShape.Oval, 6)
        val outline = geometry.outline as Outline.Ellipse
        assertClose(112.0 / 260.0, outline.radiusX)
        assertClose(78.0 / 260.0, outline.radiusY)
        assertTrue(outline.radiusX > outline.radiusY)
        assertTrue(geometry.showCenterMark)
        assertEquals(6, geometry.cuts.size)
        geometry.cuts.forEach {
            val nx = (it.end.x - 0.5) / outline.radiusX
            val ny = (it.end.y - 0.5) / outline.radiusY
            assertTrue(abs(nx * nx + ny * ny - 1.0) < 1e-4, "el extremo debe estar sobre la elipse")
        }
    }

    @Test
    @DisplayName("Square: contorno cuadrado de lado 192/260 con esquinas redondeadas")
    fun squareOutline() {
        val geometry = build(GuideShape.Square, 8)
        val outline = geometry.outline as Outline.RoundedSquare
        assertClose(192.0 / 260.0, outline.side)
        assertClose(8.0 / 260.0, outline.cornerRadius)
        assertClose(0.5 - 96.0 / 260.0, outline.topLeft.x)
        assertClose(0.5 - 96.0 / 260.0, outline.topLeft.y)
        assertFalse(geometry.showCenterMark)
    }

    @Test
    @DisplayName("Square N=8: cuadrícula 3x3 con 2 líneas verticales y 2 horizontales")
    fun squareGridLines() {
        val cuts = build(GuideShape.Square, 8).cuts
        assertEquals(4, cuts.size)
        val vertical = cuts.filter { it.start.x == it.end.x }
        val horizontal = cuts.filter { it.start.y == it.end.y }
        assertEquals(2, vertical.size)
        assertEquals(2, horizontal.size)
        val x0 = 0.5 - 96.0 / 260.0
        val side = 192.0 / 260.0
        assertClose(x0 + side / 3, vertical[0].start.x)
        assertClose(x0 + 2 * side / 3, vertical[1].start.x)
        assertClose(x0, vertical[0].start.y)
        assertClose(x0 + side, vertical[0].end.y)
    }

    @Test
    @DisplayName("Square N=2: una sola línea vertical (2x1)")
    fun squareTwo() {
        val cuts = build(GuideShape.Square, 2).cuts
        assertEquals(1, cuts.size)
        assertEquals(cuts[0].start.x, cuts[0].end.x)
    }

    @Test
    @DisplayName("Square N=5: cuadrícula 3x2 con 2 líneas verticales y 1 horizontal")
    fun squareFive() {
        val cuts = build(GuideShape.Square, 5).cuts
        assertEquals(2, cuts.count { it.start.x == it.end.x })
        assertEquals(1, cuts.count { it.start.y == it.end.y })
    }
}
