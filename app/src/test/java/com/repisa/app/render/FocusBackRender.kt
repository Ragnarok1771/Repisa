package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.i18n.L10n
import com.repisa.app.ui.PadInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Al cerrar la ficha de un juego, el foco del mando vuelve a su caja (en las repisas y en la lista compacta), aunque la
 * caja esté más abajo y haya que desplazarse; y desde ahí el mando sigue moviéndose con normalidad.
 * Se ejecuta con -Drender.focusback=1 (y -Drender.out=DIR para guardar las capturas).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class FocusBackRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    /** Pone en modo mando las vistas de Compose de [v] (lo que hace Android al pulsar un botón del mando en la consola). */
    private fun keyboardMode(v: android.view.View) {
        if (v.javaClass.name.endsWith("AndroidComposeView")) {
            val imm = v.javaClass.methods.first { it.name == "getInputModeManager" }.invoke(v) as androidx.compose.ui.input.InputModeManager
            imm.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard)
        }
        if (v is android.view.ViewGroup) for (i in 0 until v.childCount) keyboardMode(v.getChildAt(i))
    }

    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @Test fun render() {
        // Como las demás pruebas de la app entera, va aparte (-Drender.focusback=1): con toda la batería a la vez la
        // biblioteca de ejemplo no llega a cargarse.
        if (System.getProperty("render.focusback") == null) return
        val out = System.getProperty("render.out")
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(15000)
        val vm = app.library()
        // Con toda la batería a la vez la biblioteca de ejemplo tarda más en cargar: se espera a que esté.
        scenario.onActivity { vm.setSource(null); vm.setQuery(""); vm.inSettings.value = false }
        repeat(120) { if (vm.displayGames.value.none { !it.id.startsWith("wish:") && !it.gone }) settle(500) }
        out?.let { File(it).mkdirs() }
        fun shot(name: String) = out?.let { dir -> scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            drawOtherWindows(v, c)
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } }
        PadInput.pad = true
        for ((mode, compact) in listOf("repisas" to false, "lista" to true)) {
            scenario.onActivity { vm.setCompactList(compact) }; settle(2000)
            // Usando el mando: Compose pasa a «modo teclado» (en modo táctil las cajas no reciben el foco, a propósito).
            scenario.onActivity { a -> keyboardMode(a.window.decorView) }; settle(600)
            println("FOCO inicial ($mode): ${vm.focused.value?.title}")
            // Un juego de más abajo (no el primero): su ficha se abre y se cierra con B.
            val games = vm.displayGames.value.filter { !it.id.startsWith("wish:") && !it.gone }
            val target = games[games.size * 2 / 3]
            scenario.onActivity { vm.selectedId.value = target.id }; settle(2500)
            shot("${mode}_1_ficha_abierta")
            // B cierra la ficha (lo mismo que hace RepisaActivity al pulsarlo).
            scenario.onActivity { vm.selectedId.value = null }; settle(2500)
            assertEquals(null, vm.selectedId.value)
            // El foco está en su caja (no arriba a la izquierda) y la caja se ve.
            assertEquals("$mode: foco tras cerrar", target.id, vm.focused.value?.id)
            shot("${mode}_2_ficha_cerrada")
            // Y el mando sigue desde ahí: abajo pasa a otro juego.
            compose.onNode(isFocused()).performKeyInput { pressKey(if (compact) Key.DirectionDown else Key.DirectionRight) }; settle(800)
            assertNotEquals("$mode: el mando sigue", target.id, vm.focused.value?.id)
            shot("${mode}_3_sigue_con_el_mando")
        }
        scenario.onActivity { vm.setCompactList(false) }
        PadInput.pad = false
    }
}
