package com.easyslicer.feature.slicer.presentation.camera

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_camera_error
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation

@Composable
actual fun CameraPreview(
    modifier: Modifier,
    torchEnabled: Boolean,
    onTorchAvailable: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnTorchAvailable by rememberUpdatedState(onTorchAvailable)

    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var failed by remember { mutableStateOf(false) }

    // Enlaza la vista previa al ciclo de vida y libera la cámara al salir de composición.
    LaunchedEffect(lifecycleOwner) {
        var provider: ProcessCameraProvider? = null
        try {
            provider = ProcessCameraProvider.awaitInstance(context)
            val preview = Preview.Builder().build().apply {
                setSurfaceProvider { request -> surfaceRequest = request }
            }
            provider.unbindAll()
            val bound = provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
            camera = bound
            failed = false
            currentOnTorchAvailable(bound.cameraInfo.hasFlashUnit())
            awaitCancellation()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (@Suppress("TooGenericExceptionCaught") error: Exception) {
            failed = true
            camera = null
            currentOnTorchAvailable(false)
        } finally {
            provider?.unbindAll()
            camera = null
        }
    }

    // Aplica el estado de la linterna a la cámara activa.
    LaunchedEffect(camera, torchEnabled) {
        camera?.cameraControl?.enableTorch(torchEnabled)
    }

    val request = surfaceRequest
    when {
        failed -> CameraPlaceholder(Res.string.slicer_camera_error, modifier)
        request != null -> CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }
}
