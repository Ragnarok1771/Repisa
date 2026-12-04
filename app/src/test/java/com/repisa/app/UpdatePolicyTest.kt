package com.repisa.app

import com.repisa.app.data.Updater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cuándo sale el aviso de versión nueva: Actualizar ahora / Más tarde / Omitir esta versión. */
class UpdatePolicyTest {
    private val r = Updater.Release("0.15.8", "Notas", "https://x/a.apk", "Repisa-0.15.8.apk")

    @Test fun normal() = assertTrue(Updater.shouldAsk(r, manual = false, skipped = null, postponed = null))

    @Test fun laterHidesItUntilRepisaOpensAgain() {
        assertFalse(Updater.shouldAsk(r, manual = false, skipped = null, postponed = "0.15.8"))
        // Al volver a abrir Repisa no hay nada pospuesto: sale otra vez.
        assertTrue(Updater.shouldAsk(r, manual = false, skipped = null, postponed = null))
    }

    @Test fun skipHidesOnlyThatVersion() {
        assertFalse(Updater.shouldAsk(r, manual = false, skipped = "0.15.8", postponed = null))
        assertTrue(Updater.shouldAsk(r.copy(version = "0.15.9"), manual = false, skipped = "0.15.8", postponed = null))
    }

    @Test fun checkNowAlwaysShowsIt() = assertTrue(Updater.shouldAsk(r, manual = true, skipped = "0.15.8", postponed = "0.15.8"))

    @Test fun mandatoryCannotBeSkipped() =
        assertTrue(Updater.shouldAsk(r.copy(mandatory = true), manual = false, skipped = "0.15.8", postponed = "0.15.8"))

    @Test fun notesWithoutMarks() {
        val n = Updater.Release("1", "## Novedades\n**Negrita** y `código`\n<!-- obligatoria -->", "u", "a").cleanNotes
        assertEquals("Novedades\nNegrita y código", n)
    }
}
