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
import com.repisa.app.ui.AppIcons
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

/** Icono de la app: los alias del manifiesto, el cambio de uno a otro y la página de Ajustes (-Drender.appicon=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class AppIconRender {
    @get:Rule val compose = createEmptyComposeRule()

    /** De serie está el de siempre; al elegir otro queda solo ese activo en el lanzador, y se puede volver. */
    @Test fun switching() {
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        val pm = app.packageManager
        fun launchers() = pm.queryIntentActivities(
            android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                .setPackage(app.packageName), 0).map { it.activityInfo.name }
        assertEquals(23, AppIcons.all.size)
        assertEquals(0, AppIcons.current(app))
        assertEquals(listOf("com.repisa.app.MainActivity"), launchers())
        assertTrue(AppIcons.set(app, 22))
        assertEquals(22, AppIcons.current(app))
        assertEquals(listOf("com.repisa.app.Icono22"), launchers())
        assertTrue(AppIcons.set(app, 7))
        assertEquals(listOf("com.repisa.app.Icono07"), launchers())
        assertTrue(AppIcons.set(app, 0))
        assertEquals(0, AppIcons.current(app))
        assertEquals(listOf("com.repisa.app.MainActivity"), launchers())
    }

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.appicon") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").putBoolean("onboarding_done", true).commit()
        com.repisa.app.i18n.L10n.init(app)
        AppIcons.set(app, 17)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(3000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        scenario.onActivity { vm.inSettings.value = true }
        settle(1000)
        shot("ajustes_menu")
        scenario.onActivity { vm.inSettings.value = false }
        settle(300)
        scenario.onActivity { vm.debugPage = "APP_ICON"; vm.inSettings.value = true }
        settle(1500)
        shot("ajustes_icono")
        compose.onNode(androidx.compose.ui.test.hasText("Gato en la repisa")).performScrollTo()
        settle(600)
        shot("ajustes_icono_abajo")
    }
}
