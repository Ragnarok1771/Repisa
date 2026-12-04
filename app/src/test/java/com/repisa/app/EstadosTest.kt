package com.repisa.app

import com.repisa.app.model.ExcludeFrom
import com.repisa.app.model.Game
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.Source
import com.repisa.app.model.StatusRules
import com.repisa.app.model.exclusions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Estado «Pausado» y «Dejar fuera de…». */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EstadosTest {
    private fun g(status: String?, out: List<String>? = null) = Game("x", Source.STEAM, "X", "pc", status = status, excludeFrom = out)

    @Test fun oldSavedOrderGetsPausedAfterPlaying() {
        // Un orden guardado con la versión anterior (sin «Pausado»), con Jugando movido al final.
        val order = StatusRules.parseOrder("BACKLOG,FINISHED,COMPLETED,ABANDONED,NOT_APPLICABLE,PLAYING")
        assertEquals(PlayStatus.entries.size, order.size)
        assertEquals(order.indexOf(PlayStatus.PLAYING) + 1, order.indexOf(PlayStatus.PAUSED))
        assertEquals(StatusRules.DEFAULT_ORDER, StatusRules.parseOrder(null))
    }

    @Test fun choiceWorksInAnyStatus() {
        // Lo que eliges en la ficha vale en cualquier estado (también un pendiente que no quieres que salga en el dado).
        val out = listOf("STATS", "DICE")
        for (st in listOf("FINISHED", "COMPLETED", "ABANDONED", "NOT_APPLICABLE", "PLAYING", "PAUSED", "BACKLOG"))
            assertEquals(setOf(ExcludeFrom.STATS, ExcludeFrom.DICE), g(st, out).exclusions)
        // Sin elegir nada, jugando, pausado o pendiente cuentan en todo.
        for (st in listOf("PLAYING", "PAUSED", "BACKLOG")) assertTrue(g(st).exclusions.isEmpty())
    }

    @Test fun defaults() {
        // De serie, fuera del dado (como hasta ahora: el dado no propone lo ya terminado, abandonado ni «No aplica»).
        for (st in listOf("FINISHED", "COMPLETED", "ABANDONED", "NOT_APPLICABLE"))
            assertEquals(setOf(ExcludeFrom.DICE), g(st).exclusions)
        // Desmarcado a mano: vuelve a salir en el dado (un 100 % que quieres rejugar).
        assertTrue(g("COMPLETED", emptyList()).exclusions.isEmpty())
        assertTrue(g("NOT_APPLICABLE", emptyList()).exclusions.isEmpty())
        // Un nombre que no existe (de una versión futura) se ignora.
        assertEquals(setOf(ExcludeFrom.HOURS), g("ABANDONED", listOf("HOURS", "OTRA_COSA")).exclusions)
    }
}

class StatusColorsTest {
    @Test fun parseAndFormat() {
        val m = mapOf(PlayStatus.PLAYING to 0xFFFF5FA2L, PlayStatus.PAUSED to 0xFFFFC1DCL)
        assertEquals(m, StatusRules.parseColors(StatusRules.formatColors(m)))
        assertEquals(null, StatusRules.formatColors(emptyMap()))
        // Lo que no se entiende se ignora (sin romper los demás).
        assertEquals(mapOf(PlayStatus.FINISHED to 0xFF00FF00L), StatusRules.parseColors("FINISHED=FF00FF00,OTRO=12,PLAYING=zz"))
    }

    @Test fun iconContrast() {
        StatusRules.colors = mapOf(PlayStatus.PLAYING to 0xFFFFC1DCL) // rosa pálido → icono oscuro
        assertTrue(PlayStatus.PLAYING.darkIcon)
        StatusRules.colors = mapOf(PlayStatus.PLAYING to 0xFF7A1F4BL) // granate → icono blanco
        assertTrue(!PlayStatus.PLAYING.darkIcon)
        StatusRules.colors = emptyMap()
        assertTrue(PlayStatus.BACKLOG.darkIcon) // amarillo de serie
    }
}
