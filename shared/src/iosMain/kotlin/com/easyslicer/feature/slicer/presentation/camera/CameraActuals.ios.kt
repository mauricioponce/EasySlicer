package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_camera_placeholder

// STUB de iOS: la cámara real (AVFoundation) y el permiso de cámara quedan pendientes.
// Falta además el contenedor Xcode/`MainViewController`. No es verificable desde Linux.

@Composable
actual fun CameraPreview(
    modifier: Modifier,
    torchEnabled: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
) {
    LaunchedEffect(Unit) { onTorchAvailable(false) }
    CameraPlaceholder(Res.string.slicer_camera_placeholder, modifier)
}

@Composable
actual fun rememberCameraPermissionState(): CameraPermissionState = remember { StubGrantedPermission }

private object StubGrantedPermission : CameraPermissionState {
    override val status = CameraPermissionStatus.Granted
    override fun request() = Unit
    override fun openSettings() = Unit
}
