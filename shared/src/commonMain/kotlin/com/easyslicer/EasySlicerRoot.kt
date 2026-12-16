package com.easyslicer

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.easyslicer.core.ui.theme.EasySlicerTheme
import com.easyslicer.feature.slicer.presentation.SlicerRoute

/**
 * Raíz de la UI compartida. Cada plataforma la hospeda en su contenedor (`MainActivity` en
 * Android) tras iniciar Koin con `appModules`.
 */
@Composable
fun EasySlicerRoot() {
    EasySlicerTheme {
        Surface { SlicerRoute() }
    }
}
