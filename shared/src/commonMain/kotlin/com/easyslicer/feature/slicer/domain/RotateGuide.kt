package com.easyslicer.feature.slicer.domain

/** Gira la guía y mantiene el ángulo normalizado en [0, 360). */
class RotateGuide {
    /** Devuelve [currentDegrees] + [delta] normalizado a [0, 360). */
    operator fun invoke(currentDegrees: Int, delta: Int): Int =
        (((currentDegrees + delta) % FULL_TURN) + FULL_TURN) % FULL_TURN

    private companion object {
        const val FULL_TURN = 360
    }
}
