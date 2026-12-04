package com.repisa.app.ui

import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Campos de texto con el mando: al llegar a uno no se abre el teclado del sistema (se quedaba con los botones y no dejaba
 * salir), A abre el teclado de Repisa y las flechas sacan del campo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalTestApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
class PadFieldTest {
    @get:Rule val compose = createComposeRule()

    @Test fun padFieldNeverOpensSystemKeyboardAndLetsYouOut() {
        PadInput.pad = true
        PadKeyboard.request = null
        val focus = FocusRequester()
        var text by mutableStateOf("")
        var sessions = 0
        compose.setContent {
            // Cuenta las veces que el campo pide el teclado del sistema (empieza una sesión de escritura con Android).
            androidx.compose.ui.platform.InterceptPlatformTextInput({ request, next -> sessions++; next.startInputMethod(request) }) {
            Column {
                Button(onClick = {}, modifier = Modifier.testTag("arriba")) { Text("Arriba") }
                PadOutlinedTextField(text, { text = it }, singleLine = true, modifier = Modifier.testTag("campo").focusRequester(focus))
                Button(onClick = {}, modifier = Modifier.testTag("abajo")) { Text("Abajo") }
            }
            }
        }
        compose.runOnIdle { focus.requestFocus() }
        compose.waitForIdle()
        compose.onNodeWithTag("campo").assertIsFocused()
        // Con el foco del mando no hay teclado del sistema.
        val imm = ApplicationProvider.getApplicationContext<Context>().getSystemService(InputMethodManager::class.java)
        assertFalse("El teclado del sistema no debe abrirse con el mando", shadowOf(imm).isSoftInputVisible)
        assertEquals("Con el mando el campo no debe pedir el teclado del sistema", 0, sessions)
        // A abre el teclado de Repisa y lo escrito llega al campo.
        compose.onNodeWithTag("campo").performKeyInput { pressKey(Key.ButtonA) }
        compose.waitForIdle()
        val req = PadKeyboard.request
        assertNotNull(req)
        req!!.onChange("Relajantes")
        PadKeyboard.request = null
        compose.waitForIdle()
        assertEquals("Relajantes", text)
        assertFalse(shadowOf(imm).isSoftInputVisible)
        // Abajo saca del campo (aunque tenga texto) y arriba también.
        compose.runOnIdle { focus.requestFocus() }
        compose.onNodeWithTag("campo").performKeyInput { pressKey(Key.DirectionDown) }
        compose.waitForIdle()
        compose.onNodeWithTag("abajo").assertIsFocused()
        compose.runOnIdle { focus.requestFocus() }
        compose.onNodeWithTag("campo").performKeyInput { pressKey(Key.DirectionUp) }
        compose.waitForIdle()
        compose.onNodeWithTag("arriba").assertIsFocused()
        assertNull(PadKeyboard.request)
        assertEquals(0, sessions)
        // Con la pantalla táctil, el mismo campo sí usa el teclado del sistema.
        PadInput.pad = false
        compose.waitForIdle()
        compose.runOnIdle { focus.freeFocus(); focus.requestFocus() }
        compose.onNodeWithTag("arriba").performKeyInput { pressKey(Key.Tab) }
        compose.runOnIdle { focus.requestFocus() }
        compose.waitForIdle()
        assertEquals("Con la pantalla táctil sí se usa el teclado del sistema", true, sessions > 0)
    }
}
