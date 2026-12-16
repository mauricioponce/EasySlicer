package com.easyslicer.feature.slicer.presentation.camera

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.easyslicer.core.ui.theme.EasySlicerTheme
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class CameraPermissionGateTest {

    private class FakePermission(initial: CameraPermissionStatus) : CameraPermissionState {
        override var status by mutableStateOf(initial)
        var requests = 0
        var settingsOpened = 0
        var grantOnRequest = false

        override fun request() {
            requests++
            if (grantOnRequest) status = CameraPermissionStatus.Granted
        }

        override fun openSettings() {
            settingsOpened++
        }
    }

    private fun androidx.compose.ui.test.ComposeUiTest.setGate(permission: CameraPermissionState) {
        setContent {
            EasySlicerTheme {
                CameraPermissionGate(permission) { Text("content", Modifier.testTag(CONTENT_TAG)) }
            }
        }
    }

    @Test
    @DisplayName("AC-1: con el permiso concedido se muestra el contenido y no se solicita nada")
    fun granted() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.Granted)
        setGate(permission)
        onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
        assertEquals(0, permission.requests)
    }

    @Test
    @DisplayName("AC-15: sin decidir se solicita al entrar y no se muestra el contenido")
    fun notDetermined() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.NotDetermined)
        setGate(permission)
        waitForIdle()
        assertEquals(1, permission.requests)
        onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
    }

    @Test
    @DisplayName("AC-15: al conceder tras la solicitud aparece el contenido")
    fun grantedAfterRequest() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.NotDetermined).apply { grantOnRequest = true }
        setGate(permission)
        waitForIdle()
        onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
    }

    @Test
    @DisplayName("AC-16: denegado muestra 'Reintentar', que vuelve a solicitar el permiso")
    fun denied() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.Denied)
        setGate(permission)
        onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
        onNodeWithTag(TAG_SETTINGS).assertDoesNotExist()
        onNodeWithTag(TAG_RETRY).assertIsDisplayed().performClick()
        assertEquals(1, permission.requests)
    }

    @Test
    @DisplayName("AC-16: denegado permanente muestra 'Abrir ajustes', que abre los ajustes")
    fun permanentlyDenied() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.PermanentlyDenied)
        setGate(permission)
        onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
        onNodeWithTag(TAG_RETRY).assertDoesNotExist()
        onNodeWithTag(TAG_SETTINGS).assertIsDisplayed().performClick()
        assertEquals(1, permission.settingsOpened)
        assertEquals(0, permission.requests)
    }

    @Test
    @DisplayName("AC-17: al conceder desde los ajustes aparece el contenido")
    fun grantedFromSettings() = runComposeUiTest {
        val permission = FakePermission(CameraPermissionStatus.PermanentlyDenied)
        setGate(permission)
        permission.status = CameraPermissionStatus.Granted
        onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
    }

    private companion object {
        const val CONTENT_TAG = "gate_content"
    }
}
