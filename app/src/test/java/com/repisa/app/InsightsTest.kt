package com.repisa.app

import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.PlaySession
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Criterion
import com.repisa.app.model.Game
import com.repisa.app.model.Insights
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.Rating
import com.repisa.app.model.Source
import com.repisa.app.model.StatusChange
import com.repisa.app.model.TimeRecommender
import com.repisa.app.ui.parsePaid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InsightsTest {
    @Before fun init() { L10n.init(ApplicationProvider.getApplicationContext()) }

    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis
    private val now = at(2026, 12, 2)
    private fun r(score: Float, at: Long = now) = Rating(listOf(Criterion("x", 1f, score)), ratedAt = at)
    private fun g(id: String, st: PlayStatus? = null, genres: List<String> = emptyList(), min: Int = 0, rating: Rating? = null,
                  dev: String? = null, meta: Int? = null, paid: Double? = null, cur: String? = null) =
        Game(id, Source.STEAM, id, "pc", genres = genres, developer = dev, playtimeMinutes = min, status = st?.name,
            rating = rating, metascore = meta, paid = paid, paidCurrency = cur)

    @Test fun rates() {
        val l = listOf(g("a", PlayStatus.FINISHED), g("b", PlayStatus.COMPLETED), g("c", PlayStatus.ABANDONED), g("d", PlayStatus.PLAYING),
            g("e", PlayStatus.BACKLOG), g("f", PlayStatus.NOT_APPLICABLE), g("h"))
        val x = Insights.rates(l)
        assertEquals(4, x.started); assertEquals(0.5f, x.completion!!, 0.001f); assertEquals(0.25f, x.abandon!!, 0.001f)
        assertNull(Insights.rates(listOf(g("z", PlayStatus.BACKLOG))).completion)
    }

    @Test fun habits() {
        val s = listOf(
            PlaySession("a", "A", "pc", at(2026, 11, 28, 22), 120), // sábado noche
            PlaySession("a", "A", "pc", at(2026, 11, 21, 21), 60),  // sábado noche
            PlaySession("b", "B", "pc", at(2026, 11, 24, 9), 30),   // martes mañana
            PlaySession("b", "B", "pc", at(2026, 11, 25, 9), 1),    // abrir y cerrar: no cuenta
            PlaySession("c", "C", "pc", at(2026, 11, 26, 9), 0, lastOnly = true),
        )
        val h = Insights.habits(s)
        assertEquals(3, h.count); assertEquals(70, h.avgMinutes); assertEquals(120, h.longest!!.minutes)
        assertEquals(Calendar.SATURDAY, h.weekday); assertEquals(Insights.Band.EVENING, h.band)
        assertEquals(0, Insights.habits(emptyList()).count)
    }

    @Test fun tasteByRatingsNotHours() {
        val l = listOf(
            g("short", genres = listOf("Rol (RPG)"), min = 360, rating = r(1f)),
            g("long", genres = listOf("Supervivencia"), min = 12000, rating = r(0.7f)),
            g("rpg2", genres = listOf("Rol (RPG)", "Estrategia"), rating = r(0.9f, at(2024, 1, 1))),
        )
        val byGenre = Insights.ratingByGenre(l, now)
        // Un 9,6 de un solo juego no pasa por delante de un 9,5 de dos.
        assertEquals("Rol (RPG)", Insights.ratingByGenre(l + g("one", genres = listOf("Puzle"), rating = r(0.96f)), now).first().key)
        assertEquals("Rol (RPG)", byGenre.first().key); assertEquals(0.95f, byGenre.first().avg, 0.001f); assertEquals(2, byGenre.first().count)
        assertEquals(0.1f, byGenre.first().delta!!, 0.001f) // este año 1,0 contra 0,9 antes
        val taste = Insights.genreTaste(l)
        assertTrue(taste.getValue("Rol (RPG)") > 0 && taste.getValue("Supervivencia") < 0)
        // El recomendador lo usa: con el mismo tiempo, el de rol va antes que el de 200 h.
        val picks = TimeRecommender.recommend(listOf(g("new-rpg", PlayStatus.BACKLOG, listOf("Rol (RPG)")), g("new-surv", PlayStatus.BACKLOG, listOf("Supervivencia"))) + l,
            null, TimeRecommender.Mood.CHALLENGE, emptyMap(), avoid = setOf("short", "long", "rpg2"), count = 2, random = kotlin.random.Random(1))
        assertEquals("new-rpg", picks.first().game.id)
        assertTrue(picks.first().why.any { it is TimeRecommender.Why.LovedGenre })
    }

    @Test fun studiosNeedTwoGamesIfPossible() {
        val l = listOf(g("a", dev = "Atlus", rating = r(0.9f)), g("b", dev = "Atlus", rating = r(0.8f)), g("c", dev = "Solo", rating = r(1f)))
        assertEquals(listOf("Atlus", "Solo"), Insights.ratingByStudio(l).map { it.key }) // los de 2 o más, primero
        assertEquals(listOf("Solo"), Insights.ratingByStudio(listOf(l[2])).map { it.key })
    }

    @Test fun criticGaps() {
        val gaps = Insights.criticGaps(listOf(g("a", rating = r(0.92f), meta = 74), g("b", rating = r(0.6f), meta = 90), g("c", meta = 80)))
        assertEquals(listOf(18, -30), gaps.map { it.gap })
    }

    @Test fun spendingConvertsAndSkips() {
        val rates = mapOf("USD" to 1.0, "CLP" to 1000.0)
        val l = listOf(g("a", min = 600, paid = 20000.0, cur = "CLP"), g("b", min = 60, paid = 10.0, cur = "USD"), g("c", min = 60, paid = 5.0, cur = "XXX"), g("d"))
        val s = Insights.spending(l) { v, from -> com.repisa.app.sources.Prices.convert(v, from, "CLP", rates) }
        assertEquals(30000.0, s.total, 0.01); assertEquals(11.0, s.hours, 0.01); assertEquals(1, s.skipped)
        assertEquals("a", s.games.first().game.id) // 2.000 por hora frente a 10.000
    }

    @Test fun unplayed() {
        val l = listOf(g("a"), g("b", PlayStatus.BACKLOG), g("c", min = 5), g("d", PlayStatus.NOT_APPLICABLE), g("e", PlayStatus.FINISHED))
        assertEquals(listOf("a", "b"), Insights.unplayed(l).map { it.id })
    }

    @Test fun timeToFinish() {
        val game = g("a", PlayStatus.FINISHED)
        val ses = listOf(PlaySession("a", "A", "pc", at(2026, 11, 1), 60), PlaySession("a", "A", "pc", at(2026, 11, 9), 60))
        val log = listOf(StatusChange("a", "PLAYING", "FINISHED", at(2026, 11, 11)))
        assertEquals(10, Insights.timeToFinish(listOf(game), ses, log).single().days)
        assertEquals(8, Insights.timeToFinish(listOf(game), ses, emptyList()).single().days) // sin registro: la última partida
        assertTrue(Insights.timeToFinish(listOf(g("b", PlayStatus.PLAYING)), ses, log).isEmpty())
        // Empezado antes de Repisa (cientos de horas en Steam y solo una partida medida): no se sabe, no cuenta.
        val terraria = g("t", PlayStatus.FINISHED).copy(playtimeMinutes = 30_000)
        val one = listOf(PlaySession("t", "T", "pc", at(2026, 11, 1), 60))
        assertTrue(Insights.timeToFinish(listOf(terraria), one, listOf(StatusChange("t", "PLAYING", "FINISHED", at(2026, 11, 2)))).isEmpty())
    }

    @Test fun monthlyAndBacklogTrend() {
        val ses = listOf(PlaySession("a", "A", "pc", at(2026, 11, 3), 90), PlaySession("a", "A", "pc", at(2026, 12, 1), 30))
        val log = listOf(StatusChange("a", "PLAYING", "FINISHED", at(2026, 11, 20)),
            StatusChange("b", "BACKLOG", "PLAYING", at(2026, 11, 5)), StatusChange("c", null, "BACKLOG", at(2026, 12, 1)))
        val m = Insights.monthly(listOf(g("x", rating = r(0.8f, at(2026, 11, 2)))), ses, log, now)
        assertEquals(12, m.size)
        assertEquals("2026-11", m[10].key); assertEquals(90, m[10].minutes); assertEquals(1, m[10].finished); assertEquals(0.8f, m[10].avgRating!!, 0.001f)
        assertEquals(30, m[11].minutes)
        // Ahora 10 pendientes. Fin de noviembre: sin «c» (entró en diciembre) → 9. Fin de octubre: el registro empieza
        // el 5 de noviembre, así que no se sabe (null).
        val t = Insights.backlogTrend(10, log, mapOf("2026-03" to 42), now)
        assertEquals(10, t[11].second); assertEquals(9, t[10].second); assertNull(t[9].second)
        val t2 = Insights.backlogTrend(10, log + StatusChange("z", "PLAYING", "FINISHED", at(2026, 10, 1)), emptyMap(), now)
        assertEquals(10, t2[9].second) // con registro desde octubre: «b» seguía pendiente → 10
        assertEquals(42, t.first { it.first == "2026-03" }.second) // lo anotado manda
        assertNull(Insights.backlogTrend(10, emptyList(), emptyMap(), now)[5].second) // sin registro tan atrás
    }

    @Test fun diversity() {
        val l = listOf(g("a", genres = listOf("Rol (RPG)"), min = 600), g("b", genres = listOf("Puzle"), min = 600))
        val even = Insights.diversity(l, emptyList(), now)
        assertEquals(2, even.genres); assertEquals(1f, even.index, 0.01f); assertEquals(0.5f, even.topShare, 0.01f)
        val one = Insights.diversity(l, listOf(PlaySession("a", "A", "pc", at(2026, 11, 1), 300)), now)
        assertEquals(1, one.genres); assertEquals(0f, one.index, 0.01f); assertEquals("Rol (RPG)", one.top)
    }

    @Test fun activity() {
        val s = listOf(PlaySession("a", "A", "pc", at(2026, 1, 1), 30), PlaySession("a", "A", "pc", at(2026, 1, 2), 200),
            PlaySession("a", "A", "pc", at(2026, 1, 3), 0, lastOnly = true), PlaySession("a", "A", "pc", at(2026, 1, 10), 10),
            PlaySession("a", "A", "pc", at(2025, 5, 1), 10))
        val a = Insights.activity(s, 2026)
        assertEquals(365, a.minutes.size); assertEquals(4, a.playedDays); assertEquals(3, a.longestStreak); assertEquals(1, a.busiest)
        assertEquals(1, a.minutes[2])
    }

    @Test fun paidParsing() {
        assertEquals(19990.0, parsePaid("19.990")!!, 0.0)
        assertEquals(19.99, parsePaid("19,99")!!, 0.0001)
        assertEquals(1234.5, parsePaid("1.234,50")!!, 0.0001)
        assertEquals(60.0, parsePaid("60")!!, 0.0)
        assertNull(parsePaid("")); assertNull(parsePaid("0"))
    }

    @Test fun yearAgainstYear() {
        val games = listOf(g("a", PlayStatus.FINISHED, listOf("Rol (RPG)"), rating = r(0.9f, at(2026, 3, 1))), g("b", genres = listOf("Puzle")))
        val ses = listOf(PlaySession("a", "A", "pc", at(2025, 12, 30), 60), PlaySession("a", "A", "pc", at(2026, 1, 2), 120),
            PlaySession("b", "B", "pc", at(2026, 1, 3), 30), PlaySession("b", "B", "pc", at(2026, 2, 1), 0, lastOnly = true))
        val log = listOf(StatusChange("a", "PLAYING", "FINISHED", at(2026, 1, 5)))
        val y = Insights.year(2026, games, ses, log)
        assertEquals(150, y.minutes); assertEquals(2, y.sessions); assertEquals(3, y.playedDays); assertEquals(2, y.longestStreak)
        assertEquals(2, y.gamesPlayed); assertEquals(1, y.started) // «a» se estrenó en 2025
        assertEquals(1, y.finished); assertEquals(1, y.rated); assertEquals("Rol (RPG)", y.topGenre); assertEquals("a", y.topGame)
        assertEquals(0, y.busiestMonth)
        val prev = Insights.year(2025, games, ses, log)
        assertEquals(60, prev.minutes); assertEquals(1, prev.started); assertNull(prev.avgRating)
        assertEquals(listOf(2026, 2025), Insights.years(games, ses, log, now))
    }
}
