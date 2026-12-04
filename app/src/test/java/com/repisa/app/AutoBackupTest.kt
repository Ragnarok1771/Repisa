package com.repisa.app

import com.repisa.app.data.AutoBackup
import com.repisa.app.data.AutoEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class AutoBackupTest {
    private fun e(slot: Int, at: Long) = AutoEntry(slot, at, 10, "EDIT")

    @Test fun fillsFreeSlotsFirstThenOverwritesTheOldest() {
        assertEquals(1, AutoBackup.nextSlot(emptyList(), 3))
        assertEquals(2, AutoBackup.nextSlot(listOf(e(1, 100)), 3))
        assertEquals(3, AutoBackup.nextSlot(listOf(e(1, 100), e(2, 200)), 3))
        // Todos ocupados: el más antiguo (el 2) se reescribe.
        assertEquals(2, AutoBackup.nextSlot(listOf(e(1, 300), e(2, 100), e(3, 200)), 3))
        // Huecos de más (se bajó de 10 a 3): no cuentan.
        assertEquals(3, AutoBackup.nextSlot(listOf(e(1, 300), e(2, 100), e(7, 50)), 3))
    }

    @Test fun recordReplacesTheSlotAndSortsNewestFirst() {
        val log = listOf(e(1, 300), e(2, 100), e(3, 200))
        val next = AutoBackup.record(log, e(2, 400), 3)
        assertEquals(listOf(2, 1, 3), next.map { it.slot })
        assertEquals(400L, next.first().at)
        assertEquals(listOf(1), AutoBackup.record(listOf(e(5, 1)), e(1, 2), 3).map { it.slot })
    }

    @Test fun rotationKeepsOnlyKeepBackups() {
        var log = emptyList<AutoEntry>()
        for (t in 1..20L) log = AutoBackup.record(log, e(AutoBackup.nextSlot(log, 5), t), 5)
        assertEquals(5, log.size)
        assertEquals((16L..20L).toList().reversed(), log.map { it.at }) // las 5 más nuevas
    }
}
