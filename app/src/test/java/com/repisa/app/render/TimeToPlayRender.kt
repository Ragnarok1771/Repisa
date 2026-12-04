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
import androidx.compose.ui.test.onNodeWithContentDescription
import com.repisa.app.R
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.SmartRule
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

/** «Tengo tiempo para jugar», en la pantalla de arriba de la Thor (-Drender.ttp=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class TimeToPlayRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.ttp") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        // Datos de ejemplo: géneros, HowLongToBeat, Metacritic, estados y última partida.
        data class D(val genres: List<String>, val hltb: Float, val meta: Int, val status: String?, val daysAgo: Int?)
        val data = mapOf(
            "Hollow Knight" to D(listOf("Metroidvania", "Plataformas", "Soulslike", "Indie"), 27f, 87, "PAUSED", 220),
            "Hades" to D(listOf("Roguelike", "Acción", "Indie"), 22f, 93, "FINISHED", 40),
            "Stardew Valley" to D(listOf("Simulación", "Indie"), 53f, 89, "PLAYING", 3),
            "Celeste" to D(listOf("Plataformas", "Indie"), 8f, 92, "COMPLETED", 300),
            "ELDEN RING" to D(listOf("Rol (RPG)", "Soulslike", "Mundo abierto"), 59f, 96, "PAUSED", 200),
            "Balatro" to D(listOf("Mesa y cartas", "Roguelike", "Indie"), 11f, 90, "PLAYING", 2),
            "Fire Emblem: Path of Radiance" to D(listOf("Estrategia", "Rol (RPG)"), 32f, 85, "PLAYING", 9),
            "Shin Megami Tensei: Persona 4" to D(listOf("Rol (RPG)"), 70f, 89, "ABANDONED", 240),
            "Fire Emblem" to D(listOf("Estrategia", "Rol (RPG)"), 25f, 88, "FINISHED", 230),
            "Xenoblade Chronicles" to D(listOf("Rol (RPG)", "Mundo abierto"), 68f, 92, "PAUSED", 260),
            "Paper Mario: The Thousand-Year Door" to D(listOf("Rol (RPG)", "Aventura"), 28f, 87, "COMPLETED", 120),
            "Super Mario Sunshine" to D(listOf("Plataformas"), 15f, 92, "BACKLOG", null),
        )
        val f = File(app.filesDir, "library.json")
        val ser = ListSerializer(Game.serializer())
        val games = Http.json.decodeFromString(ser, f.readText()).map { g ->
            val d = data[g.title] ?: return@map g
            g.copy(genres = d.genres, hltbMain = d.hltb, metascore = d.meta, status = d.status,
                lastPlayed = d.daysAgo?.let { now - it * day }, extFetchedAt = now, metaFetched = true, factsFetched = true)
        }
        f.writeText(Http.json.encodeToString(ser, games))
        // Partidas medidas: Balatro de ~20 min, Hades de ~35, Persona 4 de ~2 h.
        val day2 = 86_400_000L
        val sess = (1..6).flatMap { i -> listOf(
            com.repisa.app.data.PlaySession("steam:2379780", "Balatro", "pc", now - i * day2, 18 + i % 3 * 2),
            com.repisa.app.data.PlaySession("steam:1145360", "Hades", "pc", now - i * day2 - 3_600_000, 33 + i % 2 * 4),
            com.repisa.app.data.PlaySession("emu:ps2:shin megami tensei - persona 4", "Persona 4", "ps2", now - (i + 200) * day2, 120)) }
        File(app.filesDir, "sessions.json").writeText(Http.json.encodeToString(ListSerializer(com.repisa.app.data.PlaySession.serializer()), sess))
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

        // El dado con el botón nuevo.
        scenario.onActivity { vm.inSettings.value = false }
        compose.onNodeWithContentDescription(L10n.s(R.string.random_title), substring = true).performClick(); settle(2500)
        shot("1_dado_boton")
        compose.onNode(hasText("⏱ " + L10n.s(R.string.ttp_title))).performClick(); settle(3000)
        shot("2_ttp_30min_sorpresa")
        compose.onNode(hasText(L10n.s(R.string.ttp_minutes, 15))).performClick(); settle(400)
        compose.onNode(hasText(L10n.s(R.string.ttp_quick), substring = true)).performClick(); settle(3000)
        shot("3_ttp_15min_rapidas")
        compose.onNode(hasText(L10n.s(R.string.ttp_hours, 2))).performClick(); settle(400)
        compose.onNode(hasText(L10n.s(R.string.ttp_story), substring = true)).performClick(); settle(3000)
        shot("4_ttp_2h_historia")
        compose.onNode(hasText(L10n.s(R.string.ttp_hours, 1))).performClick(); settle(400)
        compose.onNode(hasText(L10n.s(R.string.ttp_relax), substring = true)).performClick(); settle(3000)
        shot("5_ttp_1h_relajante")
    }
}
