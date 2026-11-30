package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.Http
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Las piezas del vídeo de «cerrar el juego» en las dos pantallas (-Drender.out=... -Drender.video=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class CloseVideoRender {
    @get:Rule val compose = createEmptyComposeRule()

    private val sample = listOf(
        1113000 to "Persona 4 Golden", 367520 to "Hollow Knight", 2161700 to "Persona 3 Reload", 1245620 to "ELDEN RING",
        2379780 to "Balatro", 1145360 to "Hades", 413150 to "Stardew Valley", 504230 to "Celeste", 379720 to "DOOM",
        638970 to "Yakuza 0", 632470 to "Disco Elysium", 588650 to "Dead Cells", 620 to "Portal 2", 205100 to "Dishonored",
        8870 to "BioShock Infinite", 200260 to "Batman: Arkham City GOTY", 1057090 to "Ori and the Will of the Wisps", 268910 to "Cuphead",
    )

    private fun settle(ms: Long) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    private fun library(app: RepisaApp) {
        app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").putBoolean("onboarding_done", true).commit()
        val now = System.currentTimeMillis()
        val games = sample.mapIndexed { i, (id, name) ->
            Game("steam:$id", Source.STEAM, name, "pc", playtimeMinutes = (40 - i) * 97, metaFetched = true, factsFetched = true,
                coverUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/library_600x900.jpg",
                status = if (i == 0) "PLAYING" else null, achTotal = if (i == 0) 51 else 0, achUnlocked = if (i == 0) 23 else 0,
                lastPlayed = if (i < 5) now - i * 86400000L else now - (60L + i) * 86400000L)
        }
        File(app.filesDir, "library.json").writeText(Http.json.encodeToString(ListSerializer(Game.serializer()), games))
        com.repisa.app.i18n.L10n.init(app)
    }

    private fun save(v: android.view.View, f: File) {
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Arriba: Repisa con la ficha del juego abierta (como queda al cerrar) y la capa «Cerrando…» con la barra en cada punto. */
    @Test fun top() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.video") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        library(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(6000)
        val vm = app.library()
        scenario.onActivity { vm.selectedId.value = "steam:1113000" }
        settle(4000)
        File(out).mkdirs()
        scenario.onActivity { save(it.window.decorView, File(out, "top_repisa.png")) }
        scenario.onActivity { a ->
            val v = com.repisa.app.launch.ClosingCover(com.repisa.app.i18n.L10n.localize(a), "Persona 4 Golden",
                "https://cdn.cloudflare.steamstatic.com/steam/apps/1113000/library_600x900.jpg")
            a.setContentView(v)
        }
        settle(5000)
        for (i in 0..50) scenario.onActivity { a ->
            val v = a.findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0) as com.repisa.app.launch.ClosingCover
            v.previewProgress(i / 50f)
            save(a.window.decorView, File(out, "cover_%02d.png".format(i)))
        }
    }

    /** Abajo: el panel de la partida y la pantalla de abajo de Repisa (la que aparece al volver). */
    @Config(qualifiers = "es-w415dp-h477dp-xhdpi")
    @Test fun bottom() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.video") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        library(app)
        val vm = app.library()
        settle(2000)
        vm.settings.pendingSessionStart = System.currentTimeMillis() - (41 * 60 + 9) * 1000L
        vm.playing.value = "steam:1113000"
        val panel = ActivityScenario.launch(com.repisa.app.CompanionActivity::class.java)
        settle(5000)
        File(out).mkdirs()
        panel.onActivity { save(it.window.decorView, File(out, "bottom_panel.png")) }
        // Repisa vuelve: ya no hay «juego en curso», pero el panel debe seguir dibujado hasta que se cierre.
        vm.playing.value = null
        settle(400)
        panel.onActivity { save(it.window.decorView, File(out, "bottom_panel_returning.png")) }
        panel.close()
        vm.focused.value = vm.displayGames.value.firstOrNull { it.id == "steam:1113000" }
        val host = ActivityScenario.launch(androidx.activity.ComponentActivity::class.java)
        host.onActivity { a ->
            a.setContentView(androidx.compose.ui.platform.ComposeView(a).apply {
                setContent { com.repisa.app.i18n.Localized { com.repisa.app.ui.RepisaTheme { com.repisa.app.ui.FocusPanel(vm) } } }
            })
        }
        settle(5000)
        host.onActivity { save(it.window.decorView, File(out, "bottom_repisa.png")) }
    }
}

/** La página Ajustes → Pantalla con el control del desvanecimiento (-Drender.out=... -Drender.video=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class FadeSettingRender {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun display() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.video") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").putBoolean("onboarding_done", true).commit()
        File(app.filesDir, "library.json").writeText("[]")
        com.repisa.app.i18n.L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        repeat(60) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        val vm = app.library()
        scenario.onActivity { vm.debugPage = "DISPLAY"; vm.inSettings.value = true }
        repeat(30) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.onNode(androidx.compose.ui.test.hasText("Animación al jugar", substring = true)).performScrollTo()
        repeat(20) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            File(out).mkdirs()
            File(out, "ajuste_desvanecimiento.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
