package com.repisa.app.render

import android.content.ComponentName
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Source
import com.repisa.app.sources.Armsx3Test
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** PS3 con ARMSX3: el juego instalado en la repisa y el aviso para compartir (-Drender.out=DIR -Drender.ps3=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class Ps3Render {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.ps3") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        val pm = shadowOf(app.packageManager)
        val ai = ApplicationInfo().apply { packageName = "com.armsx3"; name = "ARMSX3"; nonLocalizedLabel = "ARMSX3" }
        pm.installPackage(PackageInfo().apply { packageName = "com.armsx3"; applicationInfo = ai })
        pm.addOrUpdateActivity(ActivityInfo().apply { packageName = "com.armsx3"; name = "com.armsx2.Main"; applicationInfo = ai; exported = true })
        pm.addActivityIfNotPresent(ComponentName("com.armsx3", "com.armsx2.Main"))
        Robolectric.setupContentProvider(Armsx3Test.Sharing::class.java, "com.armsx3.installed")
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(12000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(bmp))
            drawOtherWindows(v, Canvas(bmp))
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        scenario.onActivity { vm.syncOne(Source.EMULATOR) }; settle(6000)
        val ps3 = vm.games.value.filter { it.consoleId == "ps3" }
        println("PS3 games=" + ps3.map { "${it.title} ${it.titleId}" })
        assertEquals(listOf("NPEB01234"), ps3.mapNotNull { it.titleId })
        assertEquals("com.armsx3", vm.launcher.emulatorFor("ps3"))
        scenario.onActivity { vm.setSource(Source.EMULATOR) }; settle(4000)
        shot("1_repisa_con_ps3")
        scenario.onActivity { vm.selectedId.value = ps3.single().id }; settle(3000)
        shot("2_ficha_ps3")
        scenario.onActivity { vm.selectedId.value = null }; settle(1500)
        // Si en ARMSX3 está apagado «Share installed games with other apps»: el aviso en Ajustes → Emuladores.
        scenario.onActivity { vm.settings.armsx3Share = "OFF"; vm.debugPage = "EMULATORS"; vm.inSettings.value = true }; settle(3000)
        shot("3_aviso_compartir")
        // Y en la lista de sistemas, ARMSX3 elegido solo para PS3.
        compose.onNode(androidx.compose.ui.test.hasText("PlayStation 3")).performScrollToSafe(); settle(1500)
        shot("4_emulador_ps3_automatico")
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performScrollToSafe() = runCatching { performScrollTo() }
}
