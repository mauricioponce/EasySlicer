package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Vista previa de la cámara trasera, específica de cada plataforma.
 *
 * @param torchEnabled si la linterna debe estar encendida.
 * @param onTorchAvailable informa si el dispositivo tiene linterna (`false` si la cámara falla).
 */
@Composable
expect fun CameraPreview(
    modifier: Modifier,
    torchEnabled: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
)
