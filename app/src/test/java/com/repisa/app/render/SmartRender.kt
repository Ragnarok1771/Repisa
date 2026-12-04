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

/** Colecciones inteligentes, en la pantalla de arriba de la Thor (-Drender.smart=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class SmartRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.smart") == null) return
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

        // Las de los ejemplos: cortos, Nintendo de 85+, RPG empezados sin terminar y abandonados de hace 6 meses.
        scenario.onActivity {
            vm.saveSmartCollection(null, "Menos de 20 horas", SmartRule(maxHours = 20))
            vm.saveSmartCollection(null, "Nintendo de 85 o más", SmartRule(makers = listOf("Nintendo"), minMetacritic = 85))
            vm.saveSmartCollection(null, "RPG empezados sin terminar", SmartRule(genres = listOf("Rol (RPG)"),
                statuses = listOf("PLAYING", "PAUSED", "ABANDONED")))
            vm.saveSmartCollection(null, "Más de 6 meses sin abrirse", SmartRule(idleMonths = 6))
        }
        settle(2500)
        fun count(name: String) = vm.shelves.value.first { it.title.endsWith(name) }.games.size
        assertEquals(3, count("Menos de 20 horas"))            // Celeste 8 h, Balatro 11 h, Super Mario Sunshine 15 h
        assertEquals(5, count("Nintendo de 85 o más"))         // los 5 de GameCube, GBA y Wii (todos 85+)
        assertEquals(5, count("RPG empezados sin terminar"))   // FE PoR, ELDEN RING, Persona 4, Xenoblade y Stardew (RPG en Steam)
        assertEquals(6, count("Más de 6 meses sin abrirse"))
        // 1) La página de Colecciones (Ajustes).
        scenario.onActivity { vm.debugPage = "COLLECTIONS"; vm.inSettings.value = true }; settle(2500)
        shot("1_colecciones")
        compose.onNode(hasText("RPG empezados sin terminar", substring = true)).performScrollTo(); settle(800)
        shot("2_colecciones_abajo")
        // 3) Crear una nueva: la ventana vacía.
        compose.onAllNodes(hasText("Colección inteligente", substring = true))[0].performScrollTo().performClick(); settle(1500)
        shot("3_nueva_vacia")
        compose.onNode(hasText("Cancelar")).performClick(); settle(800)
        // 4) Editar «RPG empezados sin terminar»: reglas puestas y vista previa.
        compose.onAllNodes(hasText("Editar reglas", substring = true))[2].performScrollTo().performClick(); settle(1500)
        shot("4_editar_rpg")
        compose.onNode(hasText("Cancelar")).performClick(); settle(800)
        scenario.onActivity { vm.inSettings.value = false }; settle(1500)
        // 5) Las repisas: arriba, tras «Seguir jugando».
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(2) }
        }
        settle(6000)
        shot("5_repisas")
        compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(6) }
        }
        settle(6000)
        shot("6_repisas_abajo")
    }
}
