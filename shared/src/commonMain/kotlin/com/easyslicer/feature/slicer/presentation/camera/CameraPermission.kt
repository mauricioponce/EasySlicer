package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/** Estado del permiso de cámara. */
enum class CameraPermissionStatus {
    /** Aún no se ha pedido ni comprobado el resultado. */
    NotDetermined,

    /** El usuario lo concedió. */
    Granted,

    /** El usuario lo denegó, pero el sistema todavía permite volver a pedirlo. */
    Denied,

    /** Denegado de forma permanente: solo se puede cambiar desde los ajustes. */
    PermanentlyDenied,
}

/** Permiso de cámara de la plataforma, observable desde Compose. */
@Stable
interface CameraPermissionState {
    val status: CameraPermissionStatus

    /** Lanza la solicitud del permiso al sistema. */
    fun request()

    /** Abre los ajustes del sistema de esta app. */
    fun openSettings()
}

/** Recuerda el [CameraPermissionState] de la plataforma. */
@Composable
expect fun rememberCameraPermissionState(): CameraPermissionState
