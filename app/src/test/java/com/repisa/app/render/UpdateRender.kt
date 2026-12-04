package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** El aviso de versión nueva y sus tres opciones, en la pantalla de arriba de la Thor (-Drender.update=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class UpdateRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    private val notes = """
**🛠 Arreglos de «Ya no están»** (revisión completa del código de la 0.15.6)
- Pulsar X (jugar) sobre una caja de «Ya no están» ya no intenta abrir el emulador con una ROM que no existe.
- Cambiar el estado de varios juegos a la vez ya no le quita el estado a los que ya no están: se lo pone.
- Añadir o quitar de una colección también se guarda en los que ya no están.
- Metacritic y HowLongToBeat de un juego que ya no está se guardan.
- Al volver con otro nombre de archivo, la lista de logros guardada va con él.

**⚡ Rendimiento** — las cajas apagadas comparten un solo filtro: la repisa va más ligera.
""".trim()

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.update") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        com.repisa.app.i18n.L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(20000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView?.let { d ->
                c.drawColor(0x99000000.toInt())
                c.save(); c.translate((v.width - d.width) / 2f, (v.height - d.height) / 2f); d.draw(c); c.restore()
            }
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(2) }
        }
        settle(3000)
        val r = Updater.Release("0.15.8", notes, "https://example.invalid/Repisa-0.15.8.apk", "Repisa-0.15.8.apk")

        // 1) El aviso, con sus tres opciones.
        scenario.onActivity { vm.update.value = r }; settle(1500)
        shot("1_aviso")
        // 2) Más tarde: se cierra (y vuelve al abrir Repisa otra vez).
        compose.onNode(hasText("Más tarde")).performClick(); settle(1200)
        assertNull(vm.update.value)
        assertEquals(false, Updater.shouldAsk(r, manual = false, skipped = vm.settings.skippedVersion, postponed = "0.15.8"))
        shot("2_mas_tarde")
        // 3) Ajustes → Copia de seguridad y versión, con una versión omitida: «Omitiste la versión 0.15.8 · Volver a avisarme».
        scenario.onActivity { vm.settings.skippedVersion = "0.15.8"; vm.debugPage = "DATA"; vm.inSettings.value = true }; settle(2000)
        compose.onNode(hasText("Volver a avisarme")).performScrollTo(); settle(800)
        shot("3_ajustes_omitida")
        scenario.onActivity { vm.settings.skippedVersion = null; vm.inSettings.value = false }; settle(800)
        // 4) Actualizar ahora: descargando.
        scenario.onActivity { vm.update.value = r; vm.updateProgress.value = 0.42f }; settle(1200)
        shot("4_descargando")
        scenario.onActivity { vm.update.value = null; vm.updateProgress.value = null }; settle(800)
        // 5) Una versión obligatoria (arregla algo importante): solo «Actualizar ahora».
        scenario.onActivity { vm.update.value = r.copy(mandatory = true) }; settle(1200)
        shot("5_obligatoria")
        scenario.onActivity { vm.update.value = null }; settle(800)
        // 6) Omitir esta versión: mensaje abajo y no vuelve a salir.
        scenario.onActivity { vm.update.value = r }; settle(1200)
        compose.onNode(hasText("Omitir esta versión")).performClick(); settle(1500)
        assertEquals("0.15.8", vm.settings.skippedVersion)
        assertEquals(false, Updater.shouldAsk(r, manual = false, skipped = vm.settings.skippedVersion, postponed = null))
        shot("6_omitida")
    }
}
