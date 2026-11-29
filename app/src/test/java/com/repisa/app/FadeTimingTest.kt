package com.repisa.app

import com.repisa.app.launch.ForceStop
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cuándo empieza a desvanecerse «Cerrando…»: nunca antes de que Repisa haya terminado de cargarse. */
class FadeTimingTest {
    private val fin = 10_000L   // momento en que se pulsó «Aceptar» y Repisa empezó a abrirse
    private val fill = 400L

    @Test fun waitsForTheBarAndForRepisa() {
        // La barra aún no está llena.
        assertFalse(ForceStop.fadeReady(fin + 300, fin, fin + 100, fin + 120, 5, fill))
        // Barra llena pero Repisa todavía no pintó nada.
        assertFalse(ForceStop.fadeReady(fin + 500, fin, 0, 0, 0, fill))
    }

    @Test fun waitsWhileRepisaKeepsChanging() {
        // Repisa pinta sin parar (carga carátulas, abre la ficha...): la última imagen hace 40 ms.
        assertFalse(ForceStop.fadeReady(fin + 600, fin, fin + 200, fin + 560, 12, fill))
        // Solo 2 imágenes: aún puede faltar.
        assertFalse(ForceStop.fadeReady(fin + 600, fin, fin + 200, fin + 300, 2, fill))
    }

    @Test fun startsWhenRepisaIsStill() {
        // 3 imágenes o más y 150 ms sin cambiar nada: ya está cargada.
        assertTrue(ForceStop.fadeReady(fin + 700, fin, fin + 200, fin + 540, 8, fill))
    }

    @Test fun constantAnimationDoesNotBlockForever() {
        // Batería cargando (pinta cada fotograma): a los 700 ms de la primera imagen se da por cargada.
        assertFalse(ForceStop.fadeReady(fin + 800, fin, fin + 200, fin + 790, 40, fill))
        assertTrue(ForceStop.fadeReady(fin + 900, fin, fin + 200, fin + 890, 45, fill))
    }

    @Test fun safetyLimit() {
        // Si Repisa no avisa de nada, a los 2,5 s se quita igual.
        assertFalse(ForceStop.fadeReady(fin + 2400, fin, 0, 0, 0, fill))
        assertTrue(ForceStop.fadeReady(fin + 2500, fin, 0, 0, 0, fill))
    }
}
