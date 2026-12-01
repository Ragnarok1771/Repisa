package com.repisa.app

import com.repisa.app.data.GoneMatch
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoneMatchTest {
    private fun emu(id: String, title: String, console: String, rom: String? = null, rating: Boolean = false) =
        Game(id, Source.EMULATOR, title, console, romName = rom, favorite = rating)

    @Test fun sameGameOtherFileName() {
        val old = emu("emu:gc:fire emblem - path of radiance", "Fire Emblem: Path of Radiance", "gc", "Fire Emblem - Path of Radiance (USA).rvz", true)
        val new = emu("emu:gc:fire emblem path of radiance", "Fire Emblem Path of Radiance", "gc", "Fire Emblem Path of Radiance [GFEE01].iso")
        val r = GoneMatch.renamed(listOf(new), emptyMap(), mapOf(old.id to old), leaving = true)
        assertEquals(old.id, r[new.id]?.id)
    }

    @Test fun accentsAndTheDontMatter() {
        assertEquals(GoneMatch.key("The Legend of Zelda: Ocarina of Time"), GoneMatch.key("Legend of Zelda - Ocarina of Time"))
        assertEquals(GoneMatch.key("Pokémon Esmeralda"), GoneMatch.key("Pokemon Esmeralda"))
    }

    @Test fun otherConsoleOrOtherGameNever() {
        val old = emu("emu:gba:pokemon emerald", "Pokémon Emerald", "gba", "Pokemon - Emerald Version (USA).gba", true)
        val otherConsole = emu("emu:nds:pokemon emerald", "Pokemon Emerald", "nds")
        val otherGame = emu("emu:gba:pokemon ruby", "Pokemon Ruby", "gba")
        val abbreviated = emu("emu:gba:pkmn", "PKMN", "gba")
        val r = GoneMatch.renamed(listOf(otherConsole, otherGame, abbreviated), emptyMap(), mapOf(old.id to old), leaving = true)
        assertTrue(r.isEmpty())
    }

    @Test fun replacedAtTheSameTimeOnlyIfTheFolderWasReadEntirely() {
        val old = emu("emu:ps2:persona 4", "Shin Megami Tensei: Persona 4", "ps2", "Shin Megami Tensei - Persona 4 (USA).iso", true)
        val new = emu("emu:ps2:shin megami tensei persona 4", "Shin Megami Tensei Persona 4", "ps2", "SMT Persona 4.chd")
        assertEquals(old.id, GoneMatch.renamed(listOf(new), mapOf(old.id to old), emptyMap(), leaving = true)[new.id]?.id)
        assertTrue(GoneMatch.renamed(listOf(new), mapOf(old.id to old), emptyMap(), leaving = false).isEmpty())
    }
}
