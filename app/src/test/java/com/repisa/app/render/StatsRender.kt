package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.data.PlaySession
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Criterion
import com.repisa.app.model.Game
import com.repisa.app.model.Rating
import com.repisa.app.model.StatusChange
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar
import kotlin.random.Random

/** Las 4 pestañas de Estadísticas con datos de ejemplo, en la pantalla de arriba de la Thor (-Drender.stats=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class StatsRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.stats") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        val now = System.currentTimeMillis()
        // Juego → géneros, estudio, estado, nota (0..1, cuándo), Metacritic, pagado (CLP), horas a mano.
        data class D(val genres: List<String>, val dev: String, val status: String, val rating: Float?, val ratedMonth: Int,
                     val meta: Int?, val paid: Double?, val extraMin: Int = 0)
        val data = mapOf(
            "Hollow Knight" to D(listOf("Metroidvania", "Plataformas"), "Team Cherry", "FINISHED", 0.93f, 3, 87, 7500.0),
            "Hades" to D(listOf("Roguelike", "Acción"), "Supergiant Games", "COMPLETED", 0.96f, 5, 93, 12000.0),
            "Stardew Valley" to D(listOf("Simulación"), "ConcernedApe", "PLAYING", 0.85f, 6, 89, 6500.0),
            "Celeste" to D(listOf("Plataformas"), "Maddy Makes Games", "FINISHED", 0.9f, 2, 92, 9000.0),
            "ELDEN RING" to D(listOf("Rol (RPG)", "Soulslike"), "FromSoftware", "PAUSED", 0.82f, 4, 96, 39990.0),
            "Balatro" to D(listOf("Mesa y cartas", "Roguelike"), "LocalThunk", "PLAYING", 0.88f, 9, 90, 7000.0),
            "Fire Emblem: Path of Radiance" to D(listOf("Estrategia", "Rol (RPG)"), "Intelligent Systems", "FINISHED", 0.94f, 10, 85, null),
            "Shin Megami Tensei: Persona 4" to D(listOf("Rol (RPG)"), "Atlus", "ABANDONED", 0.7f, 8, 90, null),
            "Fire Emblem" to D(listOf("Estrategia", "Rol (RPG)"), "Intelligent Systems", "FINISHED", 0.9f, 7, 88, null),
            "Xenoblade Chronicles" to D(listOf("Rol (RPG)", "Mundo abierto"), "Monolith Soft", "BACKLOG", null, 0, 92, 29990.0),
            "Paper Mario: The Thousand-Year Door" to D(listOf("Rol (RPG)", "Aventura"), "Intelligent Systems", "COMPLETED", 0.98f, 11, 87, null),
            "Super Mario Sunshine" to D(listOf("Plataformas"), "Nintendo EAD", "BACKLOG", null, 0, 92, 19990.0),
        )
        val f = File(app.filesDir, "library.json")
        val ser = ListSerializer(Game.serializer())
        val games = Http.json.decodeFromString(ser, f.readText()).map { g ->
            val d = data[g.title] ?: return@map g
            g.copy(genres = d.genres, developer = d.dev, status = d.status, metascore = d.meta, paid = d.paid,
                paidCurrency = d.paid?.let { "CLP" },
                playtimeMinutes = if (d.status == "BACKLOG") 0 else g.playtimeMinutes,
                rating = d.rating?.let { Rating(listOf(Criterion("General", 1f, it)), ratedAt = at(2026, d.ratedMonth, 15)) },
                extFetchedAt = now, metaFetched = true, factsFetched = true)
        }
        f.writeText(Http.json.encodeToString(ser, games))
        // Un año de partidas: más los fines de semana y por la noche, con rachas.
        val rnd = Random(7)
        val played = games.filter { it.status != "BACKLOG" }
        val sessions = buildList {
            val c = Calendar.getInstance().apply { clear(); set(2026, 0, 1) }
            while (c.timeInMillis < now) {
                val dow = c.get(Calendar.DAY_OF_WEEK)
                val weekend = dow == Calendar.SATURDAY || dow == Calendar.SUNDAY
                val month = c.get(Calendar.MONTH)
                val busy = if (month in 6..7 || month == 11) 0.75 else 0.45
                if (rnd.nextDouble() < (if (weekend) busy + 0.2 else busy)) {
                    val g = played[rnd.nextInt(played.size)]
                    val start = c.timeInMillis + (if (weekend) 15 else 20) * 3_600_000L + rnd.nextInt(120) * 60_000L
                    add(PlaySession(g.id, g.title, g.consoleId, start, if (weekend) 60 + rnd.nextInt(180) else 20 + rnd.nextInt(80)))
                }
                c.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        fun id(t: String) = games.first { it.title == t }.id
        val log = listOf(
            StatusChange(id("Celeste"), "PLAYING", "FINISHED", at(2026, 2, 20)),
            StatusChange(id("Hollow Knight"), "PLAYING", "FINISHED", at(2026, 3, 28)),
            StatusChange(id("Hades"), "FINISHED", "COMPLETED", at(2026, 5, 30)),
            StatusChange(id("Hades"), "PLAYING", "FINISHED", at(2026, 5, 2)),
            StatusChange(id("Fire Emblem"), "PLAYING", "FINISHED", at(2026, 7, 21)),
            StatusChange(id("Shin Megami Tensei: Persona 4"), "PLAYING", "ABANDONED", at(2026, 8, 10)),
            StatusChange(id("Fire Emblem: Path of Radiance"), "PLAYING", "FINISHED", at(2026, 10, 12)),
            StatusChange(id("Paper Mario: The Thousand-Year Door"), "PLAYING", "COMPLETED", at(2026, 11, 18)),
            StatusChange(id("Balatro"), "BACKLOG", "PLAYING", at(2026, 9, 2)),
            StatusChange(id("Stardew Valley"), "BACKLOG", "PLAYING", at(2026, 6, 1)),
            StatusChange("steam:9", null, "BACKLOG", at(2026, 1, 10)),
        )
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(20000)
        val vm = app.library()
        scenario.onActivity {
            vm.sessions.value = sessions
            vm.statusLog.value = log
            vm.backlogSnapshots.value = mapOf("2026-01" to 5, "2026-02" to 5, "2026-03" to 4, "2026-04" to 4, "2026-05" to 4)
            vm.setPriceCurrency("CLP")
        }
        settle(3000)
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        fun swipe() { compose.onNode(hasText(L10n.s(R.string.stats_title))).performTouchInput { swipeUp(startY = bottom + 800f, endY = bottom + 100f, durationMillis = 400) }; settle(1500) }
        compose.onNode(hasText("📊", substring = true)).performClick(); settle(3000)
        shot("1_resumen")
        swipe(); shot("1b_resumen_abajo")
        for ((i, tab) in listOf(R.string.stats_tab_habits, R.string.stats_tab_taste, R.string.stats_tab_library, R.string.stats_tab_years).withIndex()) {
            compose.onAllNodes(hasText(L10n.s(tab), substring = true))[0].performClick(); settle(2500)
            shot("${i + 2}_" + L10n.s(tab).lowercase())
            swipe(); shot("${i + 2}b_" + L10n.s(tab).lowercase() + "_abajo")
            swipe(); shot("${i + 2}c_" + L10n.s(tab).lowercase() + "_final")
        }
        // Ficha de un juego con lo pagado y el editor con el campo nuevo.
        scenario.onActivity { vm.selectedId.value = games.first { it.title == "Hollow Knight" }.id }
        settle(3000)
        shot("5_ficha_pagaste")
        compose.onNode(hasText(" " + L10n.s(R.string.edit_data))).performScrollTo().performClick()
        // Con el editor abierto Compose no llega a quedarse quieto en las pruebas (ya pasaba antes): se espera sin waitForIdle.
        repeat(40) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        shot("6_ficha_editar_datos")
    }
}
