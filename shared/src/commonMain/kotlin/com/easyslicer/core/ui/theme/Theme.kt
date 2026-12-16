package com.easyslicer.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/**
 * Tokens del diseño que Material3 no cubre.
 *
 * @property border color de bordes de 2dp (`ink` en claro; en oscuro se usa el outline para
 * mantener contraste, ya que el diseño solo define `ink` para el tema claro).
 * @property overlayDark trazo oscuro del overlay sobre la cámara (siempre `ink`: va sobre la imagen).
 * @property overlayAccent color de las líneas de corte (`light-primary`, fijo: va sobre la cámara).
 * @property overlayHalo halo blanco que da contraste al trazo del overlay.
 * @property monoLarge `mono-lg` del diseño (valor del stepper).
 * @property monoSmall `mono-sm` del diseño (subtítulo y atajos).
 */
@Immutable
data class SlicerExtras(
    val border: Color,
    val overlayDark: Color,
    val overlayAccent: Color,
    val overlayHalo: Color,
    val monoLarge: TextStyle,
    val monoSmall: TextStyle,
)

private val LocalSlicerExtras = staticCompositionLocalOf<SlicerExtras> {
    error("SlicerExtras no provisto: envuelve la UI en EasySlicerTheme")
}

/** Acceso a los tokens extra del tema. */
object SlicerTheme {
    val extras: SlicerExtras
        @Composable
        @ReadOnlyComposable
        get() = LocalSlicerExtras.current
}

/** Theme Material3 de Easy Slicer, claro u oscuro según el sistema. */
@Composable
fun EasySlicerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val (monoLarge, monoSmall) = easySlicerMonoStyles()
    val extras = SlicerExtras(
        border = if (darkTheme) DarkColorScheme.outline else Ink,
        overlayDark = Ink,
        overlayAccent = LightColorScheme.primary,
        overlayHalo = Color.White,
        monoLarge = monoLarge,
        monoSmall = monoSmall,
    )
    CompositionLocalProvider(LocalSlicerExtras provides extras) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = easySlicerTypography(),
            content = content,
        )
    }
}
