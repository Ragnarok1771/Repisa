package com.repisa.app.render

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import com.repisa.app.ui.LaunchDebug
import com.repisa.app.ui.LaunchKind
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

/**
 * Juegos de Android (-Drender.android=1): apps «instaladas» de prueba (dos que se declaran juego, un port de Recompa y
 * una app normal), la página de Ajustes, la repisa con el filtro Android, y la animación del teléfono fotograma a
 * fotograma (-Drender.video=1 para el vídeo completo).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class AndroidRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        compose.waitForIdle()
    }

    private fun install(app: RepisaApp, pkg: String, label: String, game: Boolean) {
        val pm = shadowOf(app.packageManager)
        val ai = ApplicationInfo().apply {
            packageName = pkg; name = label; nonLocalizedLabel = label
            category = if (game) ApplicationInfo.CATEGORY_GAME else ApplicationInfo.CATEGORY_UNDEFINED
        }
        pm.installPackage(PackageInfo().apply { packageName = pkg; applicationInfo = ai })
        val act = ActivityInfo().apply { packageName = pkg; name = "$pkg.Main"; applicationInfo = ai; nonLocalizedLabel = label }
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.addResolveInfoForIntent(launcher, ResolveInfo().apply { activityInfo = act; nonLocalizedLabel = label })
        pm.addResolveInfoForIntent(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg),
            ResolveInfo().apply { activityInfo = act; nonLocalizedLabel = label })
        pm.addActivityIfNotPresent(ComponentName(pkg, "$pkg.Main"))
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.android") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        install(app, "com.miHoYo.GenshinImpact", "Genshin Impact", game = true)
        install(app, "com.HoYoverse.Nap", "Zenless Zone Zero", game = true)
        install(app, "com.recompa.dothackversus", ".hack//Versus", game = false)
        install(app, "com.whatsapp", "WhatsApp", game = false)
        install(app, "com.bandainamcogames.dbzdokkanww", "DB Z Dokkan", game = true)
        // Los iconos de verdad de esas apps (los de su ficha de Google Play), como los tendría la consola.
        for (pkg in listOf("com.miHoYo.GenshinImpact", "com.bandainamcogames.dbzdokkanww", "com.HoYoverse.Nap")) {
            val search = com.repisa.app.sources.CoverSearch(app, com.repisa.app.data.Settings(app))
            val icon = kotlinx.coroutines.runBlocking { runCatching { search.playArt(pkg)?.icon }.getOrNull() } ?: continue
            val bytes = com.repisa.app.data.Http.client.newCall(okhttp3.Request.Builder().url(icon).build()).execute().use { it.body?.bytes() } ?: continue
            val bmp = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: continue
            shadowOf(app.packageManager).setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(app.resources, bmp))
        }
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(12000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            drawOtherWindows(v, bmp.let { Canvas(it) })
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        // Lo que ve Repisa: los dos que se declaran juego entran solos.
        val apps = com.repisa.app.sources.AndroidGames.launchable(app)
        println("ANDROID apps: " + apps.joinToString { "${it.label}(${it.declaredGame})" })
        // Ajustes → Juegos de Android, y se marca el port a mano.
        scenario.onActivity { vm.debugPage = "ANDROID"; vm.inSettings.value = true }; settle(3000)
        shot("1_ajustes_juegos_de_android")
        scenario.onActivity { vm.setAndroidMarks(setOf("com.recompa.dothackversus"), emptySet()) }; settle(4000)
        shot("2_port_marcado")
        println("ANDROID games=" + vm.games.value.filter { it.source == Source.ANDROID }.map { it.title } + " msg=" + vm.message.value +
            " health=" + com.repisa.app.data.Health.states.value[com.repisa.app.data.Health.ANDROID])
        val android = vm.displayGames.value.filter { it.source == Source.ANDROID }.map { it.title }.sorted()
        assertEquals(listOf(".hack//Versus", "DB Z Dokkan", "Genshin Impact", "Zenless Zone Zero"), android)
        // Carátulas automáticas de verdad (con internet), como en la consola.
        val search = com.repisa.app.sources.CoverSearch(app, vm.settings)
        vm.games.value.filter { it.source == Source.ANDROID }.forEach { g ->
            val url = kotlinx.coroutines.runBlocking { runCatching { search.auto(g) }.getOrNull() }
            println("ANDROID cover ${g.title}: $url")
            if (url != null) scenario.onActivity { vm.updateGame(g.copy(coverUrl = url, coverAspect = null)) }
        }
        settle(3000)
        // La repisa con el filtro Android.
        scenario.onActivity { vm.inSettings.value = false; vm.setSource(Source.ANDROID) }; settle(3000)
        // Las carátulas se descargan de internet: se espera a que estén.
        repeat(30) { settle(1000) }
        // Que termine el repaso de carátulas y datos de la biblioteca de ejemplo (si no, se captura a mitad del fundido).
        repeat(60) { if (vm.status.value != null) settle(1000) }
        settle(3000)
        shot("3_repisa_android")
        // La animación del teléfono: algunos fotogramas clave (y todo el vídeo si se pide).
        // Genshin con la carátula que encontró la búsqueda (el banner de Google Play) y su icono de verdad en el teléfono.
        val game = vm.displayGames.value.first { it.title == "Genshin Impact" }
        assertTrue(com.repisa.app.sources.isPlayBanner(game.coverUrl))
        assertEquals(LaunchKind.PHONE, LaunchKind.of(game))
        scenario.onActivity { LaunchDebug.freezeAt = 0.05f; vm.launching.value = com.repisa.app.ui.LibraryViewModel.LaunchRequest(game, LaunchKind.PHONE, preview = true) }
        settle(4000)
        val keys = listOf(0.06f to "a_aparece", 0.30f to "b_vuela", 0.44f to "c_se_hace_icono", 0.53f to "d_toque", 0.63f to "e_se_abre", 0.80f to "f_zoom")
        for ((at, name) in keys) { scenario.onActivity { LaunchDebug.freezeAt = at }; settle(500); shot("4_telefono_$name") }
        if (System.getProperty("render.video") != null) {
            val dir = File(out, "video").apply { mkdirs() }
            val frames = 3800 / 33  // 30 fotogramas por segundo, como en la Thor a velocidad normal
            for (i in 0..frames) {
                scenario.onActivity { LaunchDebug.freezeAt = i / frames.toFloat() }
                settle(100)
                scenario.onActivity { a ->
                    val v = a.window.decorView
                    val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
                    v.draw(Canvas(bmp))
                    File(dir, "f%04d.png".format(i)).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
                }
            }
        }
        LaunchDebug.freezeAt = null
        assertTrue(true)
    }
}
