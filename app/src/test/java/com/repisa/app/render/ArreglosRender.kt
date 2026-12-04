package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.requestFocus
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.data.PlaySession
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar

/**
 * Arreglos tras probar en la Thor (-Drender.arreglos=1): partidas medidas solo desde diciembre (como en tu consola) y
 * el mapa de actividad y los años con los días del calendario; ventana de Partidas apaisada; Diagnóstico con el foco del
 * mando en una fila.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class ArreglosRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    private val LONG = "Umamusume: Pretty Derby – Party Dash (Edición Deluxe)"

    private fun at(y: Int, m: Int, d: Int, h: Int = 20) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.arreglos") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        // Steam solo da «el último día que jugaste» de cada juego: unos días de 2025 y de este año.
        val f = File(app.filesDir, "library.json")
        val ser = ListSerializer(Game.serializer())
        val days = listOf(at(2025, 3, 14), at(2025, 6, 2), at(2025, 8, 21), at(2025, 11, 30), at(2026, 2, 8), at(2026, 4, 19),
            at(2026, 5, 3), at(2026, 7, 12), at(2026, 9, 27), at(2026, 10, 5))
        val games = Http.json.decodeFromString(ser, f.readText()).mapIndexed { i, g -> if (i < days.size) g.copy(lastPlayed = days[i]) else g }
            .mapIndexed { i, g -> if (i == 0) g.copy(title = LONG) else g }
        f.writeText(Http.json.encodeToString(ser, games))
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(15000)
        val vm = app.library()
        // Partidas medidas por Repisa: solo desde el 1 de diciembre (cuando empezaste a usar esta versión).
        val hk = vm.displayGames.value.first { it.title == LONG }
        val measured = (1..3).flatMap { d ->
            listOf(PlaySession(hk.id, hk.title, hk.consoleId, at(2026, 12, d, 19), 45 + d * 10),
                PlaySession(hk.id, hk.title, hk.consoleId, at(2026, 12, d, 22), 25))
        }
        scenario.onActivity { vm.sessions.value = measured }
        settle(1500)
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        // Estadísticas → Hábitos (mapa de actividad) y Años.
        compose.onNode(hasText("📊", substring = true)).performClick(); settle(3000)
        compose.onAllNodes(hasText(L10n.s(R.string.stats_tab_habits), substring = true))[0].performClick(); settle(2500)
        shot("1_mapa_de_actividad")
        compose.onAllNodes(hasText(L10n.s(R.string.stats_tab_years), substring = true))[0].performClick(); settle(2500)
        assertTrue("Debe poder compararse con 2025", compose.onAllNodes(hasText("2025", substring = true)).fetchSemanticsNodes().isNotEmpty())
        shot("2_anos")
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }; settle(1500)
        // Ficha → 📅 Partidas, apaisada.
        scenario.onActivity { vm.selectedId.value = hk.id }; settle(3000)
        compose.onNode(hasText("📅 " + L10n.s(R.string.cal_game_button))).performScrollTo().performClick(); settle(2000)
        shot("3_partidas_apaisado")
        compose.onNode(hasText(L10n.s(R.string.close))).performClick(); settle(1200)
        // «Dejar fuera de…» apaisada, en un juego con nombre largo y en cualquier estado.
        compose.onNode(hasText("🚫 " + L10n.s(R.string.exclude_button))).performScrollTo().performClick(); settle(2000)
        shot("5_dejar_fuera_apaisado")
        compose.onNode(hasText(L10n.s(R.string.done))).performClick(); settle(1200)
        scenario.onActivity { vm.selectedId.value = null }; settle(1500)
        // Ajustes → Diagnóstico con el foco del mando en una fila (se puede bajar fila a fila).
        scenario.onActivity { vm.debugPage = "DIAGNOSTICS"; vm.inSettings.value = true }; settle(2500)
        compose.onAllNodes(hasText("RetroAchievements"))[0].performScrollTo(); settle(800)
        compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsActions.RequestFocus) and
            androidx.compose.ui.test.hasAnyDescendant(hasText("RetroAchievements")))[0].requestFocus(); settle(1200)
        shot("4_diagnostico_foco_en_fila")
    }
}
