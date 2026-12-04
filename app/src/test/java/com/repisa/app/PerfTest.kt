package com.repisa.app

import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.Http
import com.repisa.app.data.PlaySession
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Copies
import com.repisa.app.model.Criterion
import com.repisa.app.model.Game
import com.repisa.app.model.Insights
import com.repisa.app.model.Rating
import com.repisa.app.model.Source
import com.repisa.app.ui.GroupMode
import com.repisa.app.ui.SortMode
import com.repisa.app.ui.Stats
import com.repisa.app.ui.ViewOptions
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * Rendimiento con bibliotecas grandes (500 a 10.000 juegos), solo con -Drender.perf=1. Mide lo que hace la app al
 * abrir y al cambiar de repisas: leer y guardar la biblioteca, unir copias, armar las repisas en cada modo, buscar,
 * y estadísticas. Imprime una tabla (ms) en la salida de la prueba.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PerfTest {
    private val words = ("dark light shadow fire ice dragon legend tales chronicles quest saga souls blade heart storm night star sky " +
        "ocean forest city kingdom empire world war hunter knight witch ghost machine robot space racing football puzzle").split(' ')
    private val consoles = listOf("pc", "snes", "gba", "nds", "3ds", "switch", "ps1", "ps2", "psp", "gc", "wii", "n64", "genesis")
    private val genres = listOf("Rol (RPG)", "Acción", "Aventura", "Plataformas", "Estrategia", "Puzle", "Disparos", "Carreras", "Deportes", "Simulación")
    private val sagaTitles = listOf("Persona 3 FES", "Persona 4 Golden", "Persona 5 Royal", "Final Fantasy VII", "Final Fantasy X", "Kingdom Hearts II",
        "Metal Gear Solid 3: Snake Eater", "The Legend of Zelda: Ocarina of Time", "Fire Emblem: Three Houses", "Hades II", "Dark Souls III", "Yakuza 0")

    private fun library(n: Int, r: Random): List<Game> = (0 until n).map { i ->
        val title = if (i % 15 == 0) sagaTitles[i / 15 % sagaTitles.size] + " $i"
            else (1..(2 + r.nextInt(3))).joinToString(" ") { words[r.nextInt(words.size)].replaceFirstChar { c -> c.uppercase() } } +
                if (r.nextInt(4) == 0) " ${2 + r.nextInt(3)}" else ""
        val src = if (i % 3 == 0) Source.STEAM else Source.EMULATOR
        Game(if (src == Source.STEAM) "steam:$i" else "emu:${consoles[i % consoles.size]}:g$i", src, title,
            if (src == Source.STEAM) "pc" else consoles[i % consoles.size],
            genres = listOf(genres[r.nextInt(genres.size)], genres[r.nextInt(genres.size)]).distinct(),
            developer = "Studio ${r.nextInt(400)}", releaseYear = 1985 + r.nextInt(40), playtimeMinutes = r.nextInt(6000),
            status = listOf(null, "BACKLOG", "PLAYING", "FINISHED", "COMPLETED", "ABANDONED")[r.nextInt(6)],
            rating = if (r.nextInt(5) == 0) Rating(listOf(Criterion("x", 1f, r.nextFloat()))) else null,
            metascore = if (r.nextBoolean()) 50 + r.nextInt(50) else null,
            coverUrl = "https://example.com/c$i.jpg", lastPlayed = System.currentTimeMillis() - r.nextLong(400L * 86_400_000),
            metaFetched = true)
    }

    private inline fun ms(block: () -> Unit): Long { val t = System.nanoTime(); block(); return (System.nanoTime() - t) / 1_000_000 }

    @Test fun bigLibraries() {
        if (System.getProperty("render.perf") == null) return
        L10n.init(ApplicationProvider.getApplicationContext())
        val vm = ApplicationProvider.getApplicationContext<RepisaApp>().library()
        val build = vm.javaClass.getDeclaredMethod("buildShelves", List::class.java, ViewOptions::class.java).apply { isAccessible = true }
        val ser = ListSerializer(Game.serializer())
        val rt = Runtime.getRuntime()
        println("PERF juegos | leer | guardar | copias | repisas: sin agrupar/género/consola/estado | buscar | estadísticas | RAM MB")
        for (n in listOf(500, 1000, 2500, 5000, 10000)) {
            val r = Random(n)
            val games = library(n, r)
            val text = Http.json.encodeToString(ser, games)
            // Una pasada de calentamiento (la primera vez la JVM compila) y luego la medida.
            repeat(2) { pass ->
                System.gc()
                val before = rt.totalMemory() - rt.freeMemory()
                var loaded: List<Game> = emptyList()
                val tRead = ms { loaded = Http.json.decodeFromString(ser, text) }
                val tWrite = ms { Http.json.encodeToString(ser, loaded) }
                var merged: List<Game> = emptyList()
                val tCopies = ms { merged = Copies.merge(loaded) }
                val modes = listOf(GroupMode.NONE, GroupMode.GENRE, GroupMode.CONSOLE, GroupMode.STATUS)
                val tModes = modes.map { m -> ms { build.invoke(vm, merged, ViewOptions(group = m, sort = SortMode.ALPHA)) } }
                val tSearch = ms { build.invoke(vm, merged, ViewOptions(query = "dragon")) }
                val sessions = merged.take(n / 4).flatMap { g -> (0 until 6).map { k -> PlaySession(g.id, g.title, g.consoleId, System.currentTimeMillis() - k * 86_400_000L * 7, 30 + k) } }
                val tStats = ms {
                    Stats.of(merged); Insights.ratingByGenre(merged); Insights.monthly(merged, sessions, emptyList())
                    Insights.activity(sessions, 2026); Insights.diversity(merged, sessions); Insights.timeToFinish(merged, sessions, emptyList())
                }
                val ram = (rt.totalMemory() - rt.freeMemory() - before) / (1024 * 1024)
                if (pass == 1) println("PERF $n | $tRead | $tWrite | $tCopies | ${tModes.joinToString("/")} | $tSearch | $tStats | $ram")
            }
        }
    }
}
