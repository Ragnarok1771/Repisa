package com.repisa.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Orden de versiones: las APK de prueba («-prueba.N») y la siguiente versión publicada. */
class UpdaterTest {
    @Test fun testBuildsAndReleasesInstallInOrder() {
        // Con una APK de prueba instalada, la misma versión publicada no se ofrece (sería volver atrás)...
        assertFalse(Updater.isNewer("0.15.11", "0.15.11-prueba.42"))
        // ...y la siguiente sí, sea cual sea el número de la prueba.
        assertTrue(Updater.isNewer("0.15.12", "0.15.11-prueba.42"))
        assertTrue(Updater.isNewer("0.15.12", "0.15.11-prueba.999"))
        assertTrue(Updater.isNewer("0.15.10", "0.15.9-prueba.1"))
        assertFalse(Updater.isNewer("0.15.11", "0.15.11"))
    }
}
