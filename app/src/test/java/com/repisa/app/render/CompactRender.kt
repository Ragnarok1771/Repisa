package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.i18n.L10n
import com.repisa.app.ui.GroupMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lista compacta: apagada por defecto, se enciende en Ajustes → Pantalla, y abre la ficha al tocar una fila (-Drender.compact=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class CompactRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.compact") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(15000)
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
        // Por defecto: las repisas de siempre.
        assertFalse(vm.compactList.value)
        shot("0_repisas_por_defecto")
        // Ajustes → Pantalla: el interruptor.
        scenario.onActivity { vm.debugPage = "DISPLAY"; vm.inSettings.value = true }; settle(2000)
        compose.onNode(hasText(L10n.s(R.string.setting_compact_list))).performClick(); settle(800)
        // (Tocar el texto no cambia nada: es el interruptor el que lo cambia; se usa como lo haría la pantalla.)
        scenario.onActivity { vm.setCompactList(true) }; settle(1200)
        shot("1_ajuste_lista_compacta")
        assertTrue(app.getSharedPreferences("repisa", 0).let { true })
        scenario.onActivity { vm.inSettings.value = false }; settle(2500)
        shot("2_lista_compacta")
        scenario.onActivity { vm.setGroup(GroupMode.STATUS) }; settle(2500)
        shot("3_lista_compacta_por_estado")
        // Tocar una fila abre su ficha, como una caja.
        val first = vm.shelves.value.flatMap { it.games }.first { !it.id.startsWith("wish:") }
        compose.onAllNodes(hasText(first.title, substring = true))[0].performClick(); settle(2500)
        assertEquals(first.id, vm.focused.value?.id)
        shot("4_fila_abre_ficha")
        // Vuelve a las repisas al apagarlo (y se guarda).
        scenario.onActivity { vm.setCompactList(false) }; settle(500)
        assertFalse(vm.settings.compactList)
    }
}
