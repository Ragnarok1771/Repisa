package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.StorageReport
import com.repisa.app.data.StorageScan
import com.repisa.app.i18n.L10n
import com.repisa.app.model.label
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Ajustes → Almacenamiento con una tarjeta de 512 GB de ejemplo (la consola de pruebas no tiene ROMs de verdad: los
 * tamaños son los reales de esos juegos). -Drender.storage=1
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class StorageRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.storage") == null) return
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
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
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val gb = 1L shl 30; val mb = 1L shl 20
        val sizes = mapOf(
            "emu:gc:fire emblem - path of radiance" to 1400 * mb, "emu:ps2:shin megami tensei - persona 4" to 4300 * mb,
            "emu:gba:fire emblem" to 16 * mb, "emu:wii:xenoblade chronicles" to 7900 * mb,
            "emu:gc:paper mario - the thousand-year door" to 1400 * mb, "emu:gc:super mario sunshine" to 1460 * mb,
        )
        val p4 = "emu:ps2:shin megami tensei - persona 4"
        // Ajustes: el menú con «Almacenamiento».
        scenario.onActivity { vm.inSettings.value = true }; settle(2000)
        compose.onNode(hasText(L10n.s(R.string.menu_storage))).performScrollTo(); settle(800)
        shot("1_menu_ajustes")
        scenario.onActivity { vm.inSettings.value = false }; settle(800)
        scenario.onActivity { vm.debugPage = "STORAGE"; vm.inSettings.value = true }; settle(2000)
        // Espera a que termine la medida de verdad (la consola de pruebas no tiene ROMs ni tarjeta).
        repeat(100) { if (vm.storage.value == null || vm.storageProgress.value != null) settle(200) }
        // La medida de verdad ya terminó (sin ROMs); se pone la de ejemplo.
        scenario.onActivity {
            vm.storage.value = StorageReport.build(listOf(StorageScan.Volume("Tarjeta SD", 512 * gb, 117 * gb)), vm.displayGames.value,
                sizes, pcBytes = 180 * gb, appBytes = 9 * gb, usageAccess = true, label = { it.console.label })
            vm.putRomFilesForTest(p4, StorageScan.RomFiles(listOf(android.net.Uri.parse("content://x/p4")), 4300 * mb,
                listOf("Shin Megami Tensei - Persona 4 (USA).iso")))
        }
        settle(5000)
        shot("2_almacenamiento")
        compose.onNode(hasText(L10n.s(R.string.storage_recoverable, "16,9 GB"), substring = true).or(
            hasText("Espacio que podrías recuperar", substring = true))).performScrollTo(); settle(3000)
        shot("3_juegos_para_archivar")
        compose.onAllNodes(hasText("🗑 " + L10n.s(R.string.storage_delete_rom)))[0].performClick(); settle(1500)
        shot("4_confirmar_borrado")
    }
}
