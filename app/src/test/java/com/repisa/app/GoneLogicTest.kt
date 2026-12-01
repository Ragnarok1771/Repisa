package com.repisa.app

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.Http
import com.repisa.app.model.Game
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.Source
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** Juegos que ya no están: lo que se puede hacer con ellos (y lo que no). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GoneLogicTest {
    private fun idle() = repeat(40) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(25) }

    @Test fun goneGames() {
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        app.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").putBoolean("onboarding_done", true).commit()
        val here = Game("steam:1", Source.STEAM, "Hades", "pc", playtimeMinutes = 600, metaFetched = true, factsFetched = true)
        val gone = Game("emu:gc:fe", Source.EMULATOR, "Fire Emblem", "gc", romUri = "content://x/fe.iso", trackedMinutes = 300,
            status = "FINISHED", metaFetched = true, factsFetched = true)
        // Un id que está en los dos sitios (no debería pasar): no cuenta dos veces.
        val both = here.copy(trackedMinutes = 5)
        val ser = ListSerializer(Game.serializer())
        File(app.filesDir, "library.json").writeText(Http.json.encodeToString(ser, listOf(here)))
        File(app.filesDir, "archive.json").writeText(Http.json.encodeToString(ser, listOf(gone, both)))
        com.repisa.app.i18n.L10n.init(app)
        // Biblioteca propia de esta prueba (la de la app se comparte entre pruebas y vendría con otros datos).
        val vm = com.repisa.app.ui.LibraryViewModel(app)
        idle()
        assertEquals(listOf("emu:gc:fe"), vm.goneGames.value.map { it.id })
        assertEquals(900, vm.historyGames.value.sumOf { it.totalMinutes })

        // Jugar uno que ya no está: no se abre nada.
        vm.play(vm.goneGames.value.single()); idle()
        assertNull(vm.launching.value)

        // Estado en bloque (selección en su repisa): se guarda.
        vm.setStatusFor(setOf("emu:gc:fe"), PlayStatus.COMPLETED); idle()
        assertEquals("COMPLETED", vm.goneGames.value.single().status)

        // Colección: se añade, y al borrar la colección se quita también de él.
        vm.addToCollection(setOf("emu:gc:fe"), "c1"); idle()
        assertTrue("c1" in vm.goneGames.value.single().collections)
        vm.deleteCollection("c1"); idle()
        assertTrue(vm.goneGames.value.single().collections.isEmpty())

        // Borrar para siempre.
        vm.forgetGame(vm.goneGames.value.single()); idle()
        assertTrue(vm.goneGames.value.isEmpty())
    }

    @Test fun achievementsFollowTheNewId() {
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        val store = com.repisa.app.data.AchievementStore(app, com.repisa.app.data.Settings(app))
        store.save("emu:gc:old", com.repisa.app.sources.AchievementSet("ra", emptyList()))
        store.toggleManual("emu:gc:old", "a1")
        store.moveTo("emu:gc:old", "emu:gc:new")
        assertTrue(store.cached("emu:gc:new") != null && store.cached("emu:gc:old") == null)
        assertTrue("a1" in store.manual("emu:gc:new"))
    }
}
