package com.repisa.app

import com.repisa.app.data.PlaySession
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import com.repisa.app.model.TimeRecommender
import com.repisa.app.model.TimeRecommender.Mood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** «Tengo tiempo para jugar». */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TimeRecommenderTest {
    private fun g(id: String, genres: List<String>, status: String? = "PLAYING", src: Source = Source.STEAM) =
        Game(id, src, id, "pc", genres = genres, status = status, playtimeMinutes = 600)

    private val vampire = g("vampire", listOf("Roguelike", "Arcade"))
    private val persona = g("persona", listOf("Rol (RPG)"), "PAUSED")
    private val stardew = g("stardew", listOf("Simulación", "Casual"))
    private val fortnite = g("fortnite", listOf("Battle royale"), "NOT_APPLICABLE")
    private val done = g("done", listOf("Roguelike"), "COMPLETED")
    private val all = listOf(vampire, persona, stardew, fortnite, done)

    private fun first(minutes: Int?, mood: Mood, sessions: Map<String, Int> = emptyMap()) =
        TimeRecommender.recommend(all, minutes, mood, sessions, random = Random(1)).first().game.id

    @Test fun shortTimeQuickGames() = assertEquals("vampire", first(15, Mood.QUICK))
    @Test fun storyWithTime() = assertEquals("persona", first(120, Mood.STORY))
    @Test fun relax() = assertEquals("stardew", first(60, Mood.RELAX))

    @Test fun measuredSessionsWin() {
        // Football Manager largo pero tus partidas son de 20 min: cabe en 30.
        val fm = g("fm", listOf("Simulación", "Deportes"))
        val r = TimeRecommender.recommend(listOf(fm), 30, Mood.SURPRISE, mapOf("fm" to 20), random = Random(1))
        assertEquals("fm", r.single().game.id)
        assertTrue(r.single().why.any { it is TimeRecommender.Why.SessionFits && it.measured })
    }

    @Test fun neverTooLong() {
        // Un RPG (partidas de ~90 min) no cabe en 15 minutos.
        val r = TimeRecommender.recommend(listOf(persona), 15, Mood.STORY, emptyMap())
        assertTrue(r.isEmpty())
    }

    @Test fun notFinishedNorDoesNotApplyByDefault() {
        val ids = TimeRecommender.recommend(all, null, Mood.SURPRISE, emptyMap(), count = 10).map { it.game.id }
        assertFalse("done" in ids); assertFalse("fortnite" in ids)
    }

    @Test fun anotherSuggestion() {
        val firstId = first(null, Mood.SURPRISE)
        val next = TimeRecommender.recommend(all, null, Mood.SURPRISE, emptyMap(), avoid = setOf(firstId), random = Random(1))
        assertFalse(next.any { it.game.id == firstId })
    }

    @Test fun medians() {
        val s = listOf(10, 20, 30, 1).map { PlaySession("a", "A", "pc", 0, it) }
        assertEquals(mapOf("a" to 20), TimeRecommender.medianSessions(s))
    }

    /** Juegos largos con historia no se proponen para 30 minutos aunque tengan disparos o deportes (lo que viste en la Thor). */
    @Test fun longStoryGamesNotForHalfAnHour() {
        val rdr = g("rdr", listOf("Aventura", "Disparos", "Mundo abierto")).copy(hltbMain = 50f)
        val inazuma = g("inazuma", listOf("Rol (RPG)", "Deportes"), "BACKLOG").copy(playtimeMinutes = 0, hltbMain = 28f)
        val tsubasa = g("tsubasa", listOf("Deportes"))
        val forza = g("forza", listOf("Carreras"))
        val list = listOf(rdr, inazuma, tsubasa, forza)
        for (mood in Mood.entries) {
            val ids = TimeRecommender.recommend(list, 30, mood, emptyMap(), count = 4, random = Random(2)).map { it.game.id }
            assertFalse("$mood: $ids", "rdr" in ids || "inazuma" in ids)
        }
        assertEquals(90, TimeRecommender.typicalSession(rdr, emptyMap()).first)
        assertEquals(90, TimeRecommender.typicalSession(inazuma, emptyMap()).first)
        assertEquals(20, TimeRecommender.typicalSession(tsubasa, emptyMap()).first)
        // Con dos horas, sí.
        assertTrue("rdr" in TimeRecommender.recommend(list, 120, Mood.STORY, emptyMap(), count = 4, random = Random(2)).map { it.game.id })
    }
}
