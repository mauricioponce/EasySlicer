package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_camera_placeholder

// Target JVM usado solo para ejecutar tests: sin cámara ni permisos reales.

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
actual fun rememberCameraPermissionState(): CameraPermissionState = remember { AlwaysGrantedPermission }

private object AlwaysGrantedPermission : CameraPermissionState {
    override val status = CameraPermissionStatus.Granted
    override fun request() = Unit
    override fun openSettings() = Unit
}
