package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.input.key.Key
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.i18n.L10n
import com.repisa.app.ui.PadInput
import com.repisa.app.ui.PadKeyboard
import com.repisa.app.ui.PadRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Teclado del mando (búsqueda, símbolos, números) y copias automáticas en Ajustes (-Drender.pad=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class PadBackupRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.pad") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(20000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        // Con el mando: la lupa abre el teclado del mando; se escribe «fire» y la repisa se filtra al momento.
        PadInput.pad = true
        compose.onNode(hasContentDescription(L10n.s(R.string.search))).performClick(); settle(1500)
        shot("1_teclado_busqueda")
        // Con la cruceta y los botones: empieza en la «q»; derecha ×2 → «e»; A escribe; X espacio; B borra.
        @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
        fun keys(k: List<Key>) {
            compose.onNode(hasText("q")).performKeyInput { k.forEach { pressKey(it) } }; settle(400)
        }
        keys(listOf(Key.DirectionRight, Key.DirectionRight, Key.ButtonA))
        assertEquals("e", vm.options.value.query)
        keys(listOf(Key.ButtonX, Key.DirectionDown, Key.ButtonA)) // espacio y la tecla de debajo de la «e» (la «d»)
        assertEquals("e d", vm.options.value.query)
        keys(listOf(Key.ButtonB, Key.ButtonB, Key.ButtonB))
        assertEquals("", vm.options.value.query)
        keys(listOf(Key.DirectionUp, Key.ButtonY, Key.ButtonA)) // arriba = la «e» otra vez; Y = mayúscula
        assertEquals("E", vm.options.value.query)
        keys(listOf(Key.ButtonB))
        for (k in listOf("f", "i", "r", "e")) { compose.onNode(hasText(k)).performClick(); settle(300) }
        settle(1500)
        assertEquals("fire", vm.options.value.query)
        shot("2_escribiendo_fire")
        compose.onNode(hasText("áé#")).performClick(); settle(800)
        shot("3_simbolos")
        compose.onNode(hasText("✓ " + L10n.s(R.string.pad_done))).performClick(); settle(1500)
        shot("4_resultado")
        // Teclado de números (horas, minutos, precio, año...).
        scenario.onActivity { PadKeyboard.request = PadRequest("19990", numeric = true, secret = false, onChange = {}, onDone = null) }
        settle(1500)
        shot("5_teclado_numeros")
        scenario.onActivity { PadKeyboard.request = null; vm.setQuery("") }
        settle(800)

        // Copias automáticas: se hacen 3 (una «después de jugar», una diaria y una a mano) y se ven en Ajustes → Datos.
        runBlocking {
            assertTrue(vm.makeAutoBackup(com.repisa.app.data.AutoReason.DAILY, null))
            assertTrue(vm.makeAutoBackup(com.repisa.app.data.AutoReason.PLAY, "Hollow Knight"))
            assertTrue(vm.makeAutoBackup(com.repisa.app.data.AutoReason.MANUAL, null))
        }
        assertEquals(3, vm.autoBackups.value.size)
        assertTrue(File(app.filesDir, "autobackups/repisa-auto-1.json").length() > 100)
        assertEquals(listOf(3, 2, 1), vm.autoBackups.value.map { it.slot })
        scenario.onActivity { vm.debugPage = "DATA"; vm.inSettings.value = true }; settle(2500)
        compose.onNode(hasText("🔁 " + L10n.s(R.string.auto_backup_title))).performScrollTo(); settle(1500)
        shot("6_copias_automaticas")
        compose.onAllNodes(hasText("↺ " + L10n.s(R.string.auto_backup_restore)))[1].performScrollTo().performClick(); settle(1500)
        shot("7_restaurar")
        // Restaurar de verdad: antes se guarda una copia «antes de restaurar» (en un hueco libre, sin tocar la elegida).
        compose.onNode(hasText(L10n.s(R.string.auto_backup_restore))).performClick(); settle(4000)
        assertEquals(4, vm.autoBackups.value.size)
        assertEquals("BEFORE_RESTORE", vm.autoBackups.value.first().reason)
        assertEquals(12, vm.displayGames.value.size + vm.goneGames.value.size)
        // Protección: si la biblioteca se quedó en menos de la mitad que en las copias, la automática no las reescribe.
        scenario.onActivity { vm.autoBackups.value = vm.autoBackups.value.map { it.copy(games = 100) } }
        runBlocking { assertEquals(false, vm.makeAutoBackup(com.repisa.app.data.AutoReason.EDIT, null)) }
    }
}
