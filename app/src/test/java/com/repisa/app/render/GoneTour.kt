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
import com.repisa.app.model.Source
import com.repisa.app.ui.LibraryViewModel
import kotlinx.coroutines.runBlocking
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
import java.util.Calendar

/**
 * Recorrido completo, con la app de verdad y la lógica real de sincronizar (pantalla de arriba de la Thor):
 * 1) antes de borrar; 2) se borran 5 ROMs y se vuelve a leer la carpeta; 3) Fire Emblem vuelve con otro nombre de archivo.
 * (-Drender.out=carpeta -Drender.gonetour=1). Las comprobaciones se hacen siempre que se dibuja.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class GoneTour {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    companion object {
        private const val DAY = 86_400_000L
        private fun lt(repo: String, name: String) =
            "https://raw.githubusercontent.com/libretro-thumbnails/$repo/master/Named_Boxarts/" + name.replace(" ", "%20") + ".png"
        private fun rating(vararg s: Float) = Rating(com.repisa.app.model.DefaultCriteria.mapIndexed { i, c -> Criterion(c.name, c.weight, s[i % s.size]) })
        private fun at(y: Int, m: Int, d: Int, h: Int = 21) = Calendar.getInstance().apply { clear(); set(y, m, d, h, 0) }.timeInMillis

        val FE_OLD = "emu:gc:fire emblem - path of radiance"
        val FE_NEW = "emu:gc:fire emblem path of radiance"

        /** Biblioteca de ejemplo: 6 de Steam y 6 de emulador (5 con tus datos y uno sin tocar). */
        fun write(app: RepisaApp) {
            app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").putBoolean("onboarding_done", true)
                .putLong("first_use", System.currentTimeMillis() - 500L * DAY).commit()
            val old = System.currentTimeMillis() - 200 * DAY
            val steam = listOf(367520 to "Hollow Knight", 1145360 to "Hades", 413150 to "Stardew Valley", 504230 to "Celeste",
                1245620 to "ELDEN RING", 2379780 to "Balatro").mapIndexed { i, (id, name) ->
                Game("steam:$id", Source.STEAM, name, "pc", playtimeMinutes = (30 - i) * 97, metaFetched = true, factsFetched = true,
                    coverUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/library_600x900.jpg", lastPlayed = old - i * DAY)
            }
            fun emu(id: String, title: String, console: String, cover: String, rom: String) =
                Game(id, Source.EMULATOR, title, console, coverUrl = cover, romName = rom, romUri = "content://roms/$rom",
                    metaFetched = true, factsFetched = true)
            val emus = listOf(
                emu(FE_OLD, "Fire Emblem: Path of Radiance", "gc", lt("Nintendo_-_GameCube", "Fire Emblem - Path of Radiance (USA)"),
                    "Fire Emblem - Path of Radiance (USA).rvz").copy(
                    genres = listOf("Strategy", "RPG", "Tactical", "Fantasy", "Turn-based", "Adventure"), developer = "Intelligent Systems",
                    publisher = "Nintendo", releaseYear = 2005, status = "COMPLETED", trackedMinutes = 41 * 60 + 25, lastPlayed = at(2026, 10, 22),
                    achUnlocked = 38, achTotal = 51, metascore = 85, hltbMain = 32f, hltbExtra = 41f, hltbComplete = 58f,
                    rating = rating(0.95f, 0.9f, 0.92f, 0.85f, 0.8f, 0.9f, 0.75f, 0.95f),
                    notes = "Terminado en difícil sin perder a nadie. Ike y Soren al rango A."),
                emu("emu:ps2:shin megami tensei - persona 4", "Shin Megami Tensei: Persona 4", "ps2",
                    lt("Sony_-_PlayStation_2", "Shin Megami Tensei - Persona 4 (USA)"), "Shin Megami Tensei - Persona 4 (USA).iso").copy(
                    genres = listOf("RPG"), status = "FINISHED", trackedMinutes = 78 * 60, lastPlayed = at(2026, 6, 30),
                    achUnlocked = 20, achTotal = 44, rating = rating(0.9f, 0.95f, 0.85f)),
                emu("emu:gba:fire emblem", "Fire Emblem", "gba", lt("Nintendo_-_Game_Boy_Advance", "Fire Emblem (USA, Australia)"),
                    "Fire Emblem (USA, Australia).gba").copy(genres = listOf("Strategy"), status = "FINISHED", trackedMinutes = 25 * 60,
                    lastPlayed = at(2026, 3, 10), rating = rating(0.85f, 0.8f, 0.9f)),
                emu("emu:wii:xenoblade chronicles", "Xenoblade Chronicles", "wii", lt("Nintendo_-_Wii", "Xenoblade Chronicles (USA)"),
                    "Xenoblade Chronicles (USA).rvz").copy(genres = listOf("RPG"), status = "ABANDONED", trackedMinutes = 12 * 60,
                    lastPlayed = at(2026, 1, 20)),
                emu("emu:gc:paper mario - the thousand-year door", "Paper Mario: The Thousand-Year Door", "gc",
                    lt("Nintendo_-_GameCube", "Paper Mario - The Thousand-Year Door (USA)"), "Paper Mario - The Thousand-Year Door (USA).rvz").copy(
                    genres = listOf("RPG"), status = "COMPLETED", trackedMinutes = 31 * 60, lastPlayed = at(2026, 4, 2),
                    rating = rating(0.9f, 0.85f, 0.95f)),
                // Este no se borra.
                emu("emu:gc:super mario sunshine", "Super Mario Sunshine", "gc", lt("Nintendo_-_GameCube", "Super Mario Sunshine (USA)"),
                    "Super Mario Sunshine (USA).rvz").copy(genres = listOf("Platform")),
            )
            val ser = ListSerializer(Game.serializer())
            File(app.filesDir, "library.json").writeText(Http.json.encodeToString(ser, steam + emus))
            File(app.filesDir, "archive.json").delete()
            // Partidas: dos semanas de Fire Emblem en noviembre y varias en el año de Repisa (oct 2025 – oct 2026).
            val fe = emus[0]; val p4 = emus[1]; val fe7 = emus[2]; val pm = emus[4]
            val s = (9..22).map { d -> PlaySession(fe.id, fe.title, "gc", at(2026, 10, d), 90 + (d % 4) * 30) } +
                (1..20).map { d -> PlaySession(p4.id, p4.title, "ps2", at(2026, 5, d), 150 + (d % 3) * 40) } +
                (1..12).map { d -> PlaySession(fe7.id, fe7.title, "gba", at(2026, 2, d * 2), 120) } +
                (1..10).map { d -> PlaySession(pm.id, pm.title, "gc", at(2026, 3, d * 3), 180) } +
                (1..8).map { d -> PlaySession(fe.id, fe.title, "gc", at(2026, 8, d * 3), 200) }
            File(app.filesDir, "sessions.json").writeText(Http.json.encodeToString(ListSerializer(PlaySession.serializer()), s))
        }

        /** La carpeta de ROMs leída entera después de borrar 5 juegos: solo queda Super Mario Sunshine. */
        fun deleteFive(vm: LibraryViewModel) = runBlocking {
            vm.applySync(Source.EMULATOR, listOf(Game("emu:gc:super mario sunshine", Source.EMULATOR, "Super Mario Sunshine", "gc",
                romName = "Super Mario Sunshine (USA).rvz", romUri = "content://roms/sms.rvz")), completeIn = true)
        }
    }

    @Test fun tour() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.gonetour") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        write(app)
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(30000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            // Un aviso abierto (va en su propia ventana): encima, centrado y con el fondo oscurecido, como en la consola.
            org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView?.let { d ->
                c.drawColor(0x99000000.toInt())
                c.save(); c.translate((v.width - d.width) / 2f, (v.height - d.height) / 2f); d.draw(c); c.restore()
            }
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        fun scrollShelves(index: Int) = compose.onAllNodes(hasScrollToIndexAction()).fetchSemanticsNodes().indices.forEach { i ->
            runCatching { compose.onAllNodes(hasScrollToIndexAction())[i].performScrollToIndex(index) }
        }
        fun back() { scenario.onActivity { a -> a.onBackPressedDispatcher.onBackPressed() }; settle(800) }
        val hoursBefore = vm.historyGames.value.sumOf { it.totalMinutes }

        // 1) Antes de borrar nada («Mi colección» con los 12, en color).
        scrollShelves(2); settle(8000)
        shot("01_antes_repisa")
        scrollShelves(0); settle(1000)
        compose.onNode(hasText("📊", substring = true)).performClick(); settle(2500)
        shot("02_antes_estadisticas")
        back()

        // 2) Se borran 5 ROMs y Repisa vuelve a leer la carpeta (lógica real de sincronizar).
        deleteFive(vm); settle(8000)
        assertEquals(5, vm.goneGames.value.size)
        assertEquals(hoursBefore, vm.historyGames.value.sumOf { it.totalMinutes })
        scrollShelves(0); settle(1500)
        shot("03_despues_arriba_mismas_horas")
        scrollShelves(1); settle(6000)
        shot("04_repisa_ya_no_estan")
        scenario.onActivity { vm.selectedId.value = FE_OLD }; settle(7000)
        shot("05_ficha_muchos_generos")
        compose.onNode(hasText("Borrar para siempre", substring = true)).performScrollTo(); settle(800)
        shot("06_ficha_abajo")
        compose.onNode(hasText("🗑 Borrar para siempre")).performClick(); settle(1200)
        shot("07_confirmar_borrar")
        compose.onNode(hasText(L10n.s(R.string.cancel))).performClick(); settle(600)
        scenario.onActivity { vm.selectedId.value = null }; settle(800)
        compose.onNodeWithContentDescription("Mis calificaciones").performClick(); settle(4000)
        shot("08_mis_calificaciones")
        back()
        compose.onNode(hasText("📊", substring = true)).performClick(); settle(2500)
        shot("09_estadisticas")
        compose.onNode(hasText(L10n.s(R.string.stats_hours_genre))).performScrollTo(); settle(800)
        shot("10_estadisticas_horas_por_sistema")
        compose.onNode(hasText("Celeste", substring = true)).performScrollTo(); settle(1500)
        shot("11_estadisticas_mas_jugados")
        back()
        compose.onNode(hasText("🏆")).performClick(); settle(4000)
        shot("12_logros")
        back()
        scenario.onActivity { vm.calendar.value = false }; settle(1500)
        compose.onNode(hasText("◀")).performClick(); settle(1000)
        compose.onNode(hasText("15")).performClick(); settle(3000)
        shot("13_calendario")
        scenario.onActivity { vm.calendar.value = null }; settle(800)
        for ((slide, name) in listOf(1 to "14_tu_ano_horas", 2 to "15_tu_ano_mas_jugados", 3 to "16_tu_ano_meses", 5 to "17_tu_ano_final")) {
            com.repisa.app.ui.WrappedDebug.slide = slide
            scenario.onActivity { vm.wrapped.value = false }; settle(6000)
            shot(name)
            scenario.onActivity { vm.wrapped.value = null }; settle(800)
        }

        // 3) Fire Emblem vuelve, descargado de otro sitio con otro nombre de archivo.
        runBlocking {
            vm.applySync(Source.EMULATOR, listOf(
                Game("emu:gc:super mario sunshine", Source.EMULATOR, "Super Mario Sunshine", "gc", romName = "Super Mario Sunshine (USA).rvz"),
                Game(FE_NEW, Source.EMULATOR, "Fire Emblem Path of Radiance", "gc",
                    romName = "Fire Emblem Path of Radiance [GFEE01].iso", romUri = "content://roms/fe.iso"),
            ), completeIn = true)
        }
        settle(6000)
        val back = vm.displayGames.value.first { it.id == FE_NEW }
        assertTrue(back.rating != null && back.trackedMinutes == 41 * 60 + 25 && back.status == "COMPLETED")
        assertEquals("Fire Emblem: Path of Radiance", back.title)
        assertEquals(4, vm.goneGames.value.size)
        assertTrue(vm.sessions.value.none { it.gameId == FE_OLD })
        scrollShelves(0); settle(5000)
        shot("18_vuelve_con_otro_nombre")
        scenario.onActivity { vm.selectedId.value = FE_NEW }; settle(6000)
        shot("19_ficha_recuperada")
    }
}
