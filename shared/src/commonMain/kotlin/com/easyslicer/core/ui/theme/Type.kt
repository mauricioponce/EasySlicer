package com.easyslicer.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.easyslicer.resources.Res
import com.easyslicer.resources.hanken_grotesk_medium
import com.easyslicer.resources.hanken_grotesk_regular
import com.easyslicer.resources.hanken_grotesk_semibold
import com.easyslicer.resources.jetbrains_mono_medium
import com.easyslicer.resources.jetbrains_mono_semibold
import com.easyslicer.resources.outfit_bold
import com.easyslicer.resources.outfit_semibold
import org.jetbrains.compose.resources.Font

// Escala tipográfica tomada de design/ar_camera.html (tailwind.config → fontSize/fontFamily).

@Composable
internal fun outfitFamily(): FontFamily = FontFamily(
    Font(Res.font.outfit_semibold, FontWeight.SemiBold),
    Font(Res.font.outfit_bold, FontWeight.Bold),
)

@Composable
internal fun hankenGroteskFamily(): FontFamily = FontFamily(
    Font(Res.font.hanken_grotesk_regular, FontWeight.Normal),
    Font(Res.font.hanken_grotesk_medium, FontWeight.Medium),
    Font(Res.font.hanken_grotesk_semibold, FontWeight.SemiBold),
)

@Composable
internal fun jetBrainsMonoFamily(): FontFamily = FontFamily(
    Font(Res.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(Res.font.jetbrains_mono_semibold, FontWeight.SemiBold),
)

/** Typography M3 con los roles del diseño: Outfit (títulos) y Hanken Grotesk (cuerpo/labels). */
@Composable
internal fun easySlicerTypography(): Typography {
    val outfit = outfitFamily()
    val hanken = hankenGroteskFamily()
    return Typography(
        displayLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.5).sp),
        headlineLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.25).sp),
        headlineMedium = TextStyle(fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
        titleMedium = TextStyle(fontFamily = hanken, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = hanken, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = hanken, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        labelLarge = TextStyle(fontFamily = hanken, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = hanken, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp),
        labelSmall = TextStyle(fontFamily = hanken, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.3.sp),
    )
}

/** Estilos monoespaciados del diseño (`mono-lg`, `mono-sm`), con cifras tabulares. */
@Composable
internal fun easySlicerMonoStyles(): Pair<TextStyle, TextStyle> {
    val mono = jetBrainsMonoFamily()
    val large = TextStyle(fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 24.sp)
    val small = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
    return large to small
}
