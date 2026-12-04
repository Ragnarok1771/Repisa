package com.repisa.app

import com.repisa.app.data.StorageReport
import com.repisa.app.data.StorageScan
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Informe de almacenamiento: reparto de la barra y juegos que se proponen archivar. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StorageReportTest {
    private val gb = 1L shl 30
    private val day = 86_400_000L
    private val now = 1_800_000_000_000L
    private fun emu(id: String, title: String, console: String, status: String? = null, minutes: Int = 0, daysAgo: Int? = null) =
        Game(id, Source.EMULATOR, title, console, status = status, trackedMinutes = minutes, lastPlayed = daysAgo?.let { now - it * day })

    @Test fun example() {
        val games = listOf(
            emu("a", "Xenoblade Chronicles 3", "switch", "PLAYING", 3000, daysAgo = 130),   // sin jugar 130 días
            emu("b", "Fire Emblem Engage", "switch", "COMPLETED", 4000, daysAgo = 20),     // al 100 %
            emu("c", "Bravely Default", "3ds"),                                           // sin empezar
            emu("d", "Pokémon Y", "3ds", "PLAYING", 600, daysAgo = 2),                    // se está jugando: no
            emu("e", "Pokemon Y", "3ds", null, 0),                                         // copia repetida de «Pokémon Y»
            emu("f", "Sin medir", "gba"),                                                  // tamaño desconocido
        )
        val sizes = mapOf("a" to 15 * gb, "b" to 14 * gb, "c" to 2 * gb, "d" to 2 * gb, "e" to 2 * gb)
        val r = StorageReport.build(listOf(StorageScan.Volume("Tarjeta SD", 512 * gb, 117 * gb)), games, sizes,
            pcBytes = 180 * gb, appBytes = 8 * gb, usageAccess = true, label = { it.consoleId }, now = now)
        assertEquals(395 * gb, r.used)
        assertEquals(listOf("switch" to 29 * gb, "3ds" to 6 * gb), r.segments.filter { it.kind == StorageReport.Kind.SYSTEM }.map { it.label to it.bytes })
        assertEquals(180 * gb, r.segments.first { it.kind == StorageReport.Kind.PC }.bytes)
        // Sistema y otros = usado − lo conocido.
        assertEquals(395 * gb - 29 * gb - 6 * gb - 180 * gb - 8 * gb, r.segments.first { it.kind == StorageReport.Kind.OTHER }.bytes)
        // Propuestos, de más a menos: a (130 días), b (100 %), c (sin empezar), e (copia de «Pokémon Y»).
        assertEquals(setOf("a", "b", "c", "e"), r.suggestions.map { it.game.id }.toSet())
        assertEquals(r.suggestions.sortedByDescending { it.bytes }, r.suggestions)
        assertEquals(StorageReport.Reason.IDLE, r.suggestions[0].reason)
        assertEquals(StorageReport.Reason.DUPLICATE, r.suggestions.first { it.game.id == "e" }.reason)
        assertEquals(33 * gb, r.recoverable)
        assertEquals(1, r.unknown)
    }

    @Test fun savesAreNeverGameFiles() {
        assertTrue(StorageScan.isSave("Pokemon Emerald.srm"))
        assertTrue(StorageScan.isSave("FFX.state1".substringBeforeLast('1')))
        assertTrue(!StorageScan.isSave("Final Fantasy VII (Disc 1).bin"))
    }
}
