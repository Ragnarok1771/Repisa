package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.repisa.app.RepisaApp
import com.repisa.app.ui.FocusPanel
import com.repisa.app.ui.RepisaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** La pantalla de abajo de la Thor sin juego elegido: juegos y horas totales (con las de los que ya no están). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w415dp-h477dp-xhdpi")
class GoneBottom {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.gonetour") == null) return
        val app = compose.activity.application as RepisaApp
        GoneTour.write(app)
        com.repisa.app.i18n.L10n.init(app)
        val vm = app.library()
        Thread.sleep(1500); compose.waitForIdle()
        fun shot(name: String) {
            compose.waitForIdle()
            val v = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { v.draw(Canvas(bmp)) }
            File(out).mkdirs()
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        compose.setContent { RepisaTheme { FocusPanel(vm) } }
        Thread.sleep(1500); compose.waitForIdle()
        shot("20_abajo_antes")
        GoneTour.deleteFive(vm)
        Thread.sleep(1500); compose.waitForIdle()
        shot("21_abajo_despues")
    }
}
