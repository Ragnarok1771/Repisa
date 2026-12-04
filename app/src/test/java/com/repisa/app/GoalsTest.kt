package com.repisa.app

import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.Http
import com.repisa.app.data.PlaySession
import com.repisa.app.model.Criterion
import com.repisa.app.model.Game
import com.repisa.app.model.Goal
import com.repisa.app.model.GoalPeriod
import com.repisa.app.model.GoalType
import com.repisa.app.model.Goals
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.Rating
import com.repisa.app.model.Source
import com.repisa.app.model.StatusChange
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GoalsTest {
    private fun at(y: Int, m: Int, d: Int) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, 12, 0) }.timeInMillis
    private val now = at(2026, 12, 2)
    private fun goal(t: GoalType, p: GoalPeriod, created: Long = at(2026, 1, 1)) = Goal("g", t, 10, p, created)

    @Test fun counts() {
        val log = listOf(
            StatusChange("a", "PLAYING", "FINISHED", at(2026, 3, 1)),
            StatusChange("b", "FINISHED", "COMPLETED", at(2026, 11, 20)),   // ya contaba como terminado: no suma otra vez
            StatusChange("c", "BACKLOG", "PLAYING", at(2026, 12, 1)),
            StatusChange("d", "PLAYING", "FINISHED", at(2025, 6, 1)),        // otro año
        )
        fun p(t: GoalType, per: GoalPeriod) = Goals.progress(goal(t, per), log, emptyList(), emptyMap(), emptyList(), now).count
        assertEquals(1, p(GoalType.FINISH, GoalPeriod.YEAR))
        assertEquals(1, p(GoalType.COMPLETE, GoalPeriod.YEAR))
        assertEquals(1, p(GoalType.BACKLOG, GoalPeriod.MONTH))
        assertEquals(1, p(GoalType.BACKLOG, GoalPeriod.WEEK))
        assertEquals(0, p(GoalType.FINISH, GoalPeriod.MONTH))
    }

    @Test fun genresNewRatePlatinum() {
        val games = listOf(
            Game("x", Source.STEAM, "X", "pc", genres = listOf("RPG", "Estrategia"),
                rating = Rating(listOf(Criterion("a", 1f, 0.8f)), ratedAt = at(2026, 12, 1))),
            Game("y", Source.STEAM, "Y", "pc", genres = listOf("RPG", "Puzle")))
        val ses = listOf(PlaySession("x", "X", "pc", at(2026, 12, 1), 30), PlaySession("y", "Y", "pc", at(2026, 12, 2), 30),
            PlaySession("y", "Y", "pc", at(2026, 5, 1), 30))
        val plat = mapOf("x" to at(2026, 12, 1), "y" to at(2025, 1, 1))
        fun p(t: GoalType, per: GoalPeriod) = Goals.progress(goal(t, per), emptyList(), ses, plat, games, now).count
        assertEquals(3, p(GoalType.GENRES, GoalPeriod.MONTH))
        assertEquals(1, p(GoalType.NEW, GoalPeriod.MONTH))      // «y» ya se jugó en mayo
        assertEquals(2, p(GoalType.NEW, GoalPeriod.YEAR))
        assertEquals(1, p(GoalType.RATE, GoalPeriod.YEAR))
        assertEquals(1, p(GoalType.PLATINUM, GoalPeriod.YEAR))
        // «Sin límite» cuenta desde que se crea.
        assertEquals(0, Goals.progress(goal(GoalType.RATE, GoalPeriod.NONE, created = at(2026, 12, 2)), emptyList(), ses, plat, games, now).count)
    }

    @Test fun customGoals() {
        val games = listOf(Game("p5", Source.STEAM, "Persona 5", "pc", status = "FINISHED"),
            Game("mf", Source.STEAM, "Metaphor", "pc", status = "PLAYING"))
        val withGames = Goal("c", GoalType.CUSTOM, 1, GoalPeriod.NONE, at(2026, 1, 1), title = "Pasarme P5 y Metaphor", gameIds = listOf("p5", "mf"))
        val p = Goals.progress(withGames, emptyList(), emptyList(), emptyMap(), games, now)
        assertEquals(1, p.count); assertEquals(2, withGames.goalTarget); assertTrue(!p.done)
        val manual = Goal("m", GoalType.CUSTOM, 12, GoalPeriod.YEAR, title = "Un clásico al mes", manual = 12)
        assertTrue(Goals.progress(manual, emptyList(), emptyList(), emptyMap(), games, now).done)
    }

    @Test fun finishingAGameIsLogged() {
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        File(app.filesDir, "library.json").writeText(Http.json.encodeToString(ListSerializer(Game.serializer()),
            listOf(Game("steam:1", Source.STEAM, "Hades", "pc", status = "PLAYING", metaFetched = true, factsFetched = true))))
        val vm = com.repisa.app.ui.LibraryViewModel(app)
        fun idle() = repeat(40) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(25) }
        idle()
        vm.setStatus(vm.displayGames.value.single(), PlayStatus.FINISHED); idle()
        val last = vm.statusLog.value.last()
        assertEquals("steam:1", last.gameId); assertEquals("PLAYING", last.from); assertEquals("FINISHED", last.to)
        vm.addGoal(GoalType.FINISH, 1, GoalPeriod.YEAR); idle()
        assertTrue(vm.goalProgress.value.single().done)
    }
}
