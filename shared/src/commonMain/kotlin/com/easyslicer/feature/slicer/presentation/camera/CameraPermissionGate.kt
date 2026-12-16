package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.easyslicer.resources.Res
import com.easyslicer.resources.slicer_permission_blocked_body
import com.easyslicer.resources.slicer_permission_denied_body
import com.easyslicer.resources.slicer_permission_retry
import com.easyslicer.resources.slicer_permission_settings
import com.easyslicer.resources.slicer_permission_title
import com.easyslicer.resources.slicer_permission_waiting
import org.jetbrains.compose.resources.stringResource

/**
 * Muestra [content] solo cuando el permiso de cámara está concedido. Si aún no se ha decidido,
 * lo solicita al entrar; si se deniega, muestra una pantalla explicativa con la acción adecuada.
 */
@Composable
fun CameraPermissionGate(
    permission: CameraPermissionState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    LaunchedEffect(permission) {
        if (permission.status == CameraPermissionStatus.NotDetermined) permission.request()
    }

    when (permission.status) {
        CameraPermissionStatus.Granted -> content()
        CameraPermissionStatus.NotDetermined -> PermissionMessage(
            modifier = modifier,
            title = null,
            body = stringResource(Res.string.slicer_permission_waiting),
            actionLabel = null,
            actionTag = null,
            onAction = {},
        )
        CameraPermissionStatus.Denied -> PermissionMessage(
            modifier = modifier,
            title = stringResource(Res.string.slicer_permission_title),
            body = stringResource(Res.string.slicer_permission_denied_body),
            actionLabel = stringResource(Res.string.slicer_permission_retry),
            actionTag = TAG_RETRY,
            onAction = permission::request,
        )
        CameraPermissionStatus.PermanentlyDenied -> PermissionMessage(
            modifier = modifier,
            title = stringResource(Res.string.slicer_permission_title),
            body = stringResource(Res.string.slicer_permission_blocked_body),
            actionLabel = stringResource(Res.string.slicer_permission_settings),
            actionTag = TAG_SETTINGS,
            onAction = permission::openSettings,
        )
    }
}

@Composable
private fun PermissionMessage(
    title: String?,
    body: String,
    actionLabel: String?,
    actionTag: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 360.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            }
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && actionTag != null) {
                Button(onClick = onAction, modifier = Modifier.testTag(actionTag)) { Text(actionLabel) }
            }
        }
    }
}

const val TAG_RETRY = "permission_retry"
const val TAG_SETTINGS = "permission_settings"
