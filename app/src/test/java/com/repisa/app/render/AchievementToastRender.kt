package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaApp
import com.repisa.app.sources.Achievement
import com.repisa.app.ui.AchievementToastHost
import com.repisa.app.ui.LibraryViewModel
import com.repisa.app.ui.RepisaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** La pastilla «¡Logro conseguido!» de verdad: dos en cola, de uno en uno, y la cola se vacía sola. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-mdpi")
class AchievementToastRender {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun queue() {
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").commit()
        com.repisa.app.i18n.L10n.init(app)
        val vm = app.library()
        compose.mainClock.autoAdvance = false
        compose.setContent { RepisaTheme { Box(Modifier.fillMaxSize().background(Color(0xFF16100C))) { AchievementToastHost(vm) } } }
        vm.achievementToasts.value = listOf(
            LibraryViewModel.AchievementToast(1, Achievement("a", "Lazos de amistad"), "Persona 4 Golden"),
            LibraryViewModel.AchievementToast(2, Achievement("b", "Un nombre de logro larguísimo que no cabe en la pastilla dorada"), "Persona 4 Golden"),
        )
        val out = System.getProperty("render.out")
        fun shot(name: String) {
            if (out == null) return
            compose.waitForIdle()
            val v = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { v.draw(Canvas(bmp)) }
            File(out).mkdirs(); File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        var ms = 0L
        fun at(target: Long) { compose.mainClock.advanceTimeBy(target - ms); ms = target }
        at(200); shot("t1_0200")
        at(600); shot("t1_0600")
        at(1500); shot("t1_1500")
        at(4300); shot("t1_4300")
        at(4700); compose.waitForIdle()
        assertEquals("el primer logro se quita solo", listOf(2L), vm.achievementToasts.value.map { it.id })
        at(6200); shot("t2_1500")
        at(9400); compose.waitForIdle()
        assertEquals("la cola queda vacía", 0, vm.achievementToasts.value.size)
    }
}
