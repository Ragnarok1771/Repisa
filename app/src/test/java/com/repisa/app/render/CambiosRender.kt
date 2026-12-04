package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.hasSetTextAction
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Criterion
import com.repisa.app.model.Game
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.Rating
import com.repisa.app.model.SmartRule
import com.repisa.app.ui.GroupMode
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Mis calificaciones al cambiar de orden, desplegables, colores de los estados y rueda de color (-Drender.cambios=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class CambiosRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.cambios") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        // Todos calificados (para que Mis calificaciones tenga más de una pantalla) y con estados variados.
        val statuses = listOf("PLAYING", "PAUSED", "BACKLOG", "FINISHED", "COMPLETED", "ABANDONED", "NOT_APPLICABLE")
        val f = File(app.filesDir, "library.json")
        val ser = ListSerializer(Game.serializer())
        val games = Http.json.decodeFromString(ser, f.readText()).mapIndexed { i, g ->
            val score = 0.55f + (i * 37 % 45) / 100f
            g.copy(status = statuses[i % statuses.size],
                rating = Rating(com.repisa.app.model.DefaultCriteria.map { Criterion(it.name, it.weight, score) }))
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
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }

        // 1-2) Mis calificaciones: bajar, cambiar a «Más baja primero» → vuelve arriba.
        compose.onNodeWithContentDescription("Mis calificaciones").performClick(); settle(4000)
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(6) }
        }
        settle(1500)
        shot("1_calificaciones_abajo")
        compose.onNode(hasText(L10n.s(R.string.rated_sort_low), substring = true)).performClick(); settle(2500)
        shot("2_calificaciones_mas_baja_arriba")
        compose.onNode(hasText(L10n.s(R.string.rated_sort_high), substring = true)).performClick(); settle(2500)
        shot("3_calificaciones_mas_alta_arriba")
        scenario.onActivity { a -> a.onBackPressedDispatcher.onBackPressed() }; settle(1000)

        // 4-5) Colección inteligente con desplegables (cerrado y con géneros abiertos).
        scenario.onActivity { vm.debugPage = "COLLECTIONS"; vm.inSettings.value = true }; settle(2500)
        compose.onAllNodes(hasText("Colección inteligente", substring = true))[0].performClick(); settle(1500)
        shot("4_inteligente_desplegables")
        compose.onAllNodes(hasText("▾", substring = true))[0].performClick(); settle(1500)
        shot("5_desplegable_generos")
        scenario.onActivity { a -> a.window.decorView.rootView.let { } }
        scenario.onActivity { vm.inSettings.value = false }; settle(800)

        // 6) Temas → Colores de los estados.
        scenario.onActivity { vm.debugPage = "THEMES"; vm.inSettings.value = true }; settle(2500)
        compose.onNode(hasText("${PlayStatus.NOT_APPLICABLE.icon} ${PlayStatus.NOT_APPLICABLE.label}")).performScrollTo(); settle(1200)
        shot("6_colores_estados")
        // 7) La rueda de un estado, con su código escrito a mano (rosa).
        compose.onNode(hasText("${PlayStatus.PLAYING.icon} ${PlayStatus.PLAYING.label}")).performScrollTo().performClick(); settle(1500)
        shot("7a_rueda")
        compose.onNode(hasSetTextAction()).performTextReplacement("FF5FA2"); settle(1200)
        shot("7_rueda_con_codigo")
        compose.onNode(hasText(L10n.s(R.string.save))).performClick(); settle(1200)
        assertEquals(0xFFFF5FA2, PlayStatus.PLAYING.color)
        // 8) Todos en tonos rosa y morado.
        scenario.onActivity {
            mapOf(PlayStatus.BACKLOG to 0xFFFFC1DCL, PlayStatus.PAUSED to 0xFFFF8FB8L, PlayStatus.FINISHED to 0xFFD94C8AL,
                PlayStatus.COMPLETED to 0xFF9B4DCAL, PlayStatus.ABANDONED to 0xFF7A1F4BL, PlayStatus.NOT_APPLICABLE to 0xFFB8A2B5L)
                .forEach { (st, c) -> vm.setStatusColor(st, c) }
        }
        settle(1500)
        compose.onNode(hasText("${PlayStatus.NOT_APPLICABLE.icon} ${PlayStatus.NOT_APPLICABLE.label}")).performScrollTo(); settle(1200)
        shot("8_colores_rosas")
        scenario.onActivity { vm.inSettings.value = false; vm.setGroup(GroupMode.NONE) }; settle(3000)
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(2) }
        }
        settle(5000)
        shot("9_repisa_rosa")
        scenario.onActivity { vm.setStatusColor(null, null) }
    }
}
