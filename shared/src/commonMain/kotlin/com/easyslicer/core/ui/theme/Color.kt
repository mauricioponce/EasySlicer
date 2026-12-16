package com.easyslicer.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Tokens tomados de design/ar_camera.html (tailwind.config → theme.extend.colors).

/** Color de bordes y trazos oscuros del diseño (`ink`). */
internal val Ink = Color(0xFF1F2937)

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF903F00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB45309),
    onPrimaryContainer = Color(0xFFFFF1EB),
    secondary = Color(0xFF555F6F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E0F3),
    onSecondaryContainer = Color(0xFF1F2937),
    tertiary = Color(0xFF005998),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF0072C0),
    onTertiaryContainer = Color(0xFFEEF3FF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF9F6F0),
    onBackground = Color(0xFF1C1C18),
    surface = Color(0xFFFCF9F3),
    onSurface = Color(0xFF1C1C18),
    surfaceVariant = Color(0xFFFADDCE),
    onSurfaceVariant = Color(0xFF564338),
    surfaceDim = Color(0xFFDCDAD4),
    surfaceBright = Color(0xFFFCF9F3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F3ED),
    surfaceContainer = Color(0xFFF0EEE8),
    surfaceContainerHigh = Color(0xFFEBE8E2),
    surfaceContainerHighest = Color(0xFFE5E2DC),
    outline = Color(0xFF897267),
    outlineVariant = Color(0xFFDDC1B3),
    inverseSurface = Color(0xFF31312D),
    inverseOnSurface = Color(0xFFF3F0EA),
    inversePrimary = Color(0xFFFFB68E),
)

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB68E),
    onPrimary = Color(0xFF532200),
    primaryContainer = Color(0xFFB45309),
    onPrimaryContainer = Color(0xFFFFF1EB),
    secondary = Color(0xFFBDC7D9),
    onSecondary = Color(0xFF27313F),
    secondaryContainer = Color(0xFF404A59),
    onSecondaryContainer = Color(0xFFEAF1FF),
    tertiary = Color(0xFF9FCAFF),
    onTertiary = Color(0xFF003259),
    tertiaryContainer = Color(0xFF0072C0),
    onTertiaryContainer = Color(0xFFEEF3FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF131410),
    onBackground = Color(0xFFE5E2DC),
    surface = Color(0xFF131410),
    onSurface = Color(0xFFE5E2DC),
    surfaceVariant = Color(0xFF564338),
    onSurfaceVariant = Color(0xFFDDC1B3),
    surfaceDim = Color(0xFF131410),
    surfaceBright = Color(0xFF3A3935),
    surfaceContainerLowest = Color(0xFF0E0E0B),
    surfaceContainerLow = Color(0xFF1C1C18),
    surfaceContainer = Color(0xFF20201C),
    surfaceContainerHigh = Color(0xFF2A2A26),
    surfaceContainerHighest = Color(0xFF353531),
    outline = Color(0xFFA48C7F),
    outlineVariant = Color(0xFF564338),
    inverseSurface = Color(0xFFE5E2DC),
    inverseOnSurface = Color(0xFF31312D),
    inversePrimary = Color(0xFF9B4500),
)
