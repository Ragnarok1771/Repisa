package com.repisa.app

import com.repisa.app.model.Game
import com.repisa.app.model.SmartRule
import com.repisa.app.model.Source
import com.repisa.app.ui.GameCollection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Reglas de las colecciones inteligentes. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SmartRuleTest {
    private val day = 86_400_000L
    private val now = 1_800_000_000_000L
    private fun g(console: String = "gc", genres: List<String> = emptyList(), status: String? = null, hltb: Float? = null,
                  meta: Int? = null, daysAgo: Int? = null) =
        Game("x", Source.EMULATOR, "X", console, genres = genres, status = status, hltbMain = hltb, metascore = meta,
            lastPlayed = daysAgo?.let { now - it * day })

    @Test fun allRulesAtOnce() {
        val r = SmartRule(genres = listOf("Rol (RPG)"), statuses = listOf("PLAYING", "PAUSED"), makers = listOf("Nintendo"),
            maxHours = 40, minMetacritic = 85).matcher(now)
        assertTrue(r(g(genres = listOf("Rol (RPG)", "Estrategia"), status = "PAUSED", hltb = 32f, meta = 85)))
        assertFalse(r(g(genres = listOf("Rol (RPG)"), status = "FINISHED", hltb = 32f, meta = 85)))     // estado
        assertFalse(r(g("pc", genres = listOf("Rol (RPG)"), status = "PLAYING", hltb = 32f, meta = 90))) // marca
        assertFalse(r(g(genres = listOf("Rol (RPG)"), status = "PLAYING", hltb = 41f, meta = 90)))      // muy largo
        assertFalse(r(g(genres = listOf("Rol (RPG)"), status = "PLAYING", hltb = 20f, meta = 84)))      // Metacritic
    }

    @Test fun missingDataDoesNotEnter() {
        assertFalse(SmartRule(maxHours = 10).matcher(now)(g()))          // sin HowLongToBeat
        assertFalse(SmartRule(minMetacritic = 50).matcher(now)(g()))     // sin Metacritic
        assertTrue(SmartRule(maxHours = 10).matcher(now)(g(hltb = 10f))) // justo el límite entra
    }

    @Test fun idle() {
        val m = SmartRule(idleMonths = 6).matcher(now)
        assertTrue(m(g(daysAgo = 200)))
        assertFalse(m(g(daysAgo = 30)))
        assertFalse(m(g()))           // nunca jugado: no cuenta como «sin abrirse»
    }

    @Test fun emptyRuleAndSaving() {
        assertTrue(SmartRule().isEmpty)
        // Colección a mano: se guarda igual que antes (sin «rule»), así una versión anterior la sigue leyendo.
        val json = kotlinx.serialization.json.Json.encodeToString(GameCollection.serializer(), GameCollection("c1", "Probar"))
        assertEquals("""{"id":"c1","name":"Probar"}""", json)
    }
}
