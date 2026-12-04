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
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.i18n.L10n
import com.repisa.app.model.ExcludeFrom
import com.repisa.app.model.Game
import com.repisa.app.model.exclusions
import com.repisa.app.ui.GroupMode
import kotlinx.serialization.builtins.ListSerializer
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

/** Estado «Pausado», Jugando en azul y «Dejar fuera de…», en la pantalla de arriba de la Thor (-Drender.estados=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class EstadosRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.estados") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        // Estados de ejemplo: Hades jugando, Hollow Knight pausado, Celeste terminado, Balatro en «No aplica».
        val f = File(app.filesDir, "library.json")
        val ser = ListSerializer(Game.serializer())
        val games = Http.json.decodeFromString(ser, f.readText()).map { g ->
            when (g.title) {
                "Hades" -> g.copy(status = "PLAYING")
                "Hollow Knight" -> g.copy(status = "PAUSED")
                "Celeste" -> g.copy(status = "FINISHED")
                "Balatro" -> g.copy(status = "NOT_APPLICABLE")
                "ELDEN RING" -> g.copy(status = "PLAYING")
                else -> g
            }
        }
        f.writeText(Http.json.encodeToString(ser, games))
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(25000)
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
        fun id(t: String) = vm.displayGames.value.first { it.title == t }.id

        // 1) Repisas por estado: «Jugando» en azul y «Pausado» en naranja.
        scenario.onActivity { vm.setGroup(GroupMode.STATUS) }; settle(3000)
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(2) }
        }
        settle(4000)
        shot("1_repisas_por_estado")
        // 2) Ficha de uno pausado.
        scenario.onActivity { vm.selectedId.value = id("Hollow Knight") }; settle(9000)
        shot("2_ficha_pausado")
        // 3) Ficha de uno jugando: no tiene «Dejar fuera de…» (solo Terminado, 100 %, Abandonado y No aplica).
        scenario.onActivity { vm.selectedId.value = id("Hades") }; settle(9000)
        shot("3_ficha_jugando")
        // 4) Ficha de uno terminado: «Dejar fuera de…» bajo los estados.
        scenario.onActivity { vm.selectedId.value = id("Celeste") }; settle(9000)
        shot("4_ficha_terminado")
        // 5) La ventana recién abierta: «El dado» ya viene marcado de serie.
        compose.onNode(hasText("Dejar fuera de…", substring = true)).performClick(); settle(1200)
        shot("5_dejar_fuera_de_serie")
        // 5b) Se marca también Estadísticas.
        compose.onNode(hasText(L10n.s(R.string.exclude_stats))).performClick(); settle(800)
        shot("5b_dejar_fuera_estadisticas")
        compose.onNode(hasText(L10n.s(R.string.done))).performClick(); settle(1500)
        val celeste = vm.displayGames.value.first { it.title == "Celeste" }
        assertEquals(setOf(ExcludeFrom.STATS, ExcludeFrom.DICE), celeste.exclusions)
        shot("6_ficha_terminado_fuera")
        // 7) «No aplica» de serie: fuera del dado (se puede cambiar en su ficha).
        scenario.onActivity { vm.selectedId.value = id("Balatro") }; settle(9000)
        assertEquals(setOf(ExcludeFrom.DICE), vm.displayGames.value.first { it.title == "Balatro" }.exclusions)
        shot("7_ficha_no_aplica")
        scenario.onActivity { vm.selectedId.value = null }; settle(800)
        // 8) Estadísticas: «Pausado» en la lista y Celeste fuera (11 juegos en vez de 12).
        compose.onNode(hasText("📊", substring = true)).performClick(); settle(2500)
        compose.onNode(hasText(L10n.s(R.string.stats_by_status))).performScrollTo(); settle(800)
        shot("8_estadisticas")
        scenario.onActivity { a -> a.onBackPressedDispatcher.onBackPressed() }; settle(800)
        // 9) Ajustes → Pantalla: el orden de las repisas por estado, con «Pausado» detrás de «Jugando».
        scenario.onActivity { vm.debugPage = "DISPLAY"; vm.inSettings.value = true }; settle(2000)
        compose.onNode(hasText("∅ No aplica", substring = true)).performScrollTo(); settle(800)
        shot("9_ajustes_orden")
        assertTrue(com.repisa.app.model.StatusRules.order.indexOf(com.repisa.app.model.PlayStatus.PAUSED) == 1)
    }
}
