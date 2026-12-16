package com.easyslicer.feature.slicer.presentation.camera

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
actual fun rememberCameraPermissionState(): CameraPermissionState {
    val context = LocalContext.current
    val state = remember(context) { AndroidCameraPermissionState(context) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        state.onRequestResult(granted)
    }
    state.requestLauncher = { launcher.launch(Manifest.permission.CAMERA) }
    // Al volver de los ajustes del sistema, se vuelve a comprobar el permiso.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { state.refresh() }
    return state
}

private class AndroidCameraPermissionState(private val context: Context) : CameraPermissionState {

    override var status: CameraPermissionStatus by mutableStateOf(currentStatus() ?: CameraPermissionStatus.NotDetermined)
        private set

    var requestLauncher: (() -> Unit)? = null

    override fun request() {
        requestLauncher?.invoke()
    }

    override fun openSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun onRequestResult(granted: Boolean) {
        status = when {
            granted -> CameraPermissionStatus.Granted
            // Tras una denegación, si el sistema ya no ofrece el diálogo (sin "rationale"), es permanente.
            context.findActivity()?.let { !ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } == true ->
                CameraPermissionStatus.PermanentlyDenied
            else -> CameraPermissionStatus.Denied
        }
    }

    fun refresh() {
        val current = currentStatus()
        when {
            current == CameraPermissionStatus.Granted -> status = CameraPermissionStatus.Granted
            // El usuario revocó el permiso desde los ajustes con la app abierta: se vuelve a pedir.
            status == CameraPermissionStatus.Granted -> status = CameraPermissionStatus.NotDetermined
        }
    }

    private fun currentStatus(): CameraPermissionStatus? =
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            CameraPermissionStatus.Granted
        } else {
            null
        }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
