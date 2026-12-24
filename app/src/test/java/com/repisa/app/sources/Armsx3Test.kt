package com.repisa.app.sources

import android.content.ComponentName
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.DocumentsContract
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.Settings
import com.repisa.app.launch.Launcher
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * ARMSX3 en Repisa sin la consola: se detecta solo, sus juegos instalados (proveedor content://com.armsx3.installed)
 * entran sin repetirse ni colarse actualizaciones, y «Jugar» le manda exactamente lo que ARMSX3 espera.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Armsx3Test {
    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private lateinit var settings: Settings

    /** Lo que devolvería ARMSX3 con «Share installed games with other apps»: un juego de PSN y una actualización. */
    class Sharing : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor =
            MatrixCursor(arrayOf("title_id", "folder", "title", "category", "version")).apply {
                addRow(arrayOf("NPEB01234", "NPEB01234", "J-STARS Victory VS+", "HG", "01.02"))
                addRow(arrayOf("BLES01234", "BLES01234", "Un juego de disco (actualización)", "GD", "01.05"))
            }
        override fun getType(uri: Uri) = null
        override fun insert(uri: Uri, v: ContentValues?) = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    /** Dos versiones del mismo juego instaladas (europea y americana). */
    class TwoVersions : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor =
            MatrixCursor(arrayOf("title_id", "folder", "title", "category", "version")).apply {
                addRow(arrayOf("NPEB01234", "NPEB01234", "J-STARS Victory VS+", "HG", "01.02"))
                addRow(arrayOf("NPUB31234", "NPUB31234", "J-STARS Victory VS+", "HG", "01.00"))
            }
        override fun getType(uri: Uri) = null
        override fun insert(uri: Uri, v: ContentValues?) = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    /** ARMSX3 con el ajuste apagado: su proveedor responde con SecurityException. */
    class NotSharing : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor =
            throw SecurityException("ARMSX3 is not sharing its installed games.")
        override fun getType(uri: Uri) = null
        override fun insert(uri: Uri, v: ContentValues?) = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    /** Documentos de las carpetas de ROMs: dice qué URI es una carpeta. */
    class Docs : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor? = null
        override fun getType(uri: Uri) = if (uri.toString().endsWith("Carpeta")) DocumentsContract.Document.MIME_TYPE_DIR else "application/octet-stream"
        override fun insert(uri: Uri, v: ContentValues?) = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    private fun install(pkg: String, activity: String? = null) {
        val pm = shadowOf(app.packageManager)
        val ai = ApplicationInfo().apply { packageName = pkg; name = pkg }
        pm.installPackage(PackageInfo().apply { packageName = pkg; applicationInfo = ai })
        if (activity != null) pm.addOrUpdateActivity(ActivityInfo().apply { packageName = pkg; name = activity; applicationInfo = ai; exported = true })
        pm.addActivityIfNotPresent(ComponentName(pkg, activity ?: "$pkg.Main"))
    }

    @Before fun setUp() {
        settings = Settings(app)
        com.repisa.app.i18n.L10n.init(app)
    }

    private fun doc(path: String) = "content://com.android.externalstorage.documents/tree/primary%3AROMs/document/" + Uri.encode("primary:ROMs/ps3/$path")

    private fun launched(g: Game): Pair<String?, Intent?> {
        val error = Launcher(app, settings).launch(g)
        return error to shadowOf(app).nextStartedActivity
    }

    @Test fun detectsArmsx3AutomaticallyAndKeepsManualChoice() {
        val launcher = Launcher(app, settings)
        assertNull(launcher.emulatorFor("ps3"))
        install("aenu.aps3e")
        install("com.armsx3", "com.armsx2.Main")
        // ARMSX3 instalado: se elige solo para PS3 (va antes que aPS3e y RPCS3, que no abren el juego directamente).
        assertEquals("com.armsx3", launcher.autoEmulator("ps3"))
        assertEquals("com.armsx3", launcher.emulatorFor("ps3"))
        assertEquals("com.armsx3", launcher.armsx3())
        // Lo que eligieras tú a mano se respeta.
        settings.setEmulatorFor("ps3", "aenu.aps3e")
        assertEquals("aenu.aps3e", launcher.emulatorFor("ps3"))
        settings.setEmulatorFor("ps3", null)
        // Otros sistemas no cambian.
        assertNull(launcher.emulatorFor("ps2"))
    }

    @Test fun playStoreBuildIsDetectedToo() {
        install("com.armsx3.play", "com.armsx2.Main")
        assertEquals("com.armsx3.play", Launcher(app, settings).emulatorFor("ps3"))
    }

    @Test fun installedGameLaunchesByItsTitleId() {
        install("com.armsx3", "com.armsx2.Main")
        val g = Game("emu:ps3:j-stars victory vs+", Source.EMULATOR, "J-STARS Victory VS+", "ps3", titleId = "NPEB01234")
        val (error, intent) = launched(g)
        assertNull(error)
        assertNotNull(intent)
        assertEquals(ComponentName("com.armsx3", "com.armsx2.Main"), intent!!.component)
        assertEquals("NPEB01234", intent.getStringExtra("title_id"))
        assertNull(intent.data)
        // La partida queda anotada con el paquete de ARMSX3 (tiempo de juego, cerrar el juego, panel de abajo).
        assertEquals(g.id, settings.pendingSessionGame)
        assertEquals("com.armsx3", settings.pendingSessionPackage)
    }

    @Test fun isoLaunchesByItsUriAndFolderByItsPath() {
        install("com.armsx3", "com.armsx2.Main")
        Robolectric.setupContentProvider(Docs::class.java, "com.android.externalstorage.documents")
        // ISO: el archivo por su URI (ARMSX3 lo abre directamente), con permiso de lectura.
        val iso = Game("emu:ps3:juego", Source.EMULATOR, "Juego", "ps3", romUri = doc("Juego.iso"), titleId = "BLES01234")
        val (e1, i1) = launched(iso)
        assertNull(e1)
        assertEquals(Uri.parse(iso.romUri), i1!!.data)
        assertTrue(i1.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals("/storage/emulated/0/ROMs/ps3/Juego.iso", i1.getStringExtra("path"))
        // Carpeta: sin dato (no se puede abrir por content://), su ruta en «path», que ARMSX3 arranca directamente.
        val folder = Game("emu:ps3:carpeta", Source.EMULATOR, "Carpeta", "ps3", romUri = doc("Carpeta"), titleId = "BLUS30464")
        val (e2, i2) = launched(folder)
        assertNull(e2)
        assertNull(i2!!.data)
        assertEquals("/storage/emulated/0/ROMs/ps3/Carpeta", i2.getStringExtra("path"))
        assertEquals("BLUS30464", i2.getStringExtra("title_id"))
    }

    @Test fun noFileAndNoTitleIdIsAClearErrorNotAnEmptyLaunch() {
        install("com.armsx3", "com.armsx2.Main")
        val (error, intent) = launched(Game("emu:ps3:x", Source.EMULATOR, "X", "ps3"))
        assertNotNull(error)
        assertNull(intent)
    }

    @Test fun otherEmulatorsUnchanged() {
        // aPS3e sigue abriéndose como antes (sin juego), y los perfiles de otros sistemas no cambian.
        install("aenu.aps3e")
        shadowOf(app.packageManager).addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage("aenu.aps3e"),
            android.content.pm.ResolveInfo().apply { activityInfo = ActivityInfo().apply { packageName = "aenu.aps3e"; name = "aenu.aps3e.Main" } })
        settings.setEmulatorFor("ps3", "aenu.aps3e")
        val (_, intent) = launched(Game("emu:ps3:juego", Source.EMULATOR, "Juego", "ps3", romUri = doc("Juego.iso")))
        assertEquals("aenu.aps3e", intent?.component?.packageName ?: intent?.`package`)
        assertNull(intent?.data)
        assertNull(com.repisa.app.launch.Emulators.profileFor("com.github.stenzek.duckstation")?.titleIdExtra)
    }

    @Test fun installedGamesFromArmsx3WithoutDuplicatesOrUpdates() = runBlocking {
        install("com.armsx3", "com.armsx2.Main")
        Robolectric.setupContentProvider(Sharing::class.java, "com.armsx3.installed")
        val games = EmulatorSource(app, settings).fetchGames { }
        val ps3 = games.filter { it.consoleId == "ps3" }
        assertEquals(listOf("J-STARS Victory VS+"), ps3.map { it.title })
        assertEquals("NPEB01234", ps3.single().titleId)
        assertEquals(Ps3.Share.OK.name, settings.armsx3Share)
        // Escanear otra vez no lo repite.
        assertEquals(1, EmulatorSource(app, settings).fetchGames { }.count { it.consoleId == "ps3" })
    }

    @Test fun sharingOffKeepsTheGamesAndShowsHowToEnableIt() = runBlocking {
        install("com.armsx3", "com.armsx2.Main")
        // Primero compartía (se guarda la lista)...
        settings.armsx3Titles = Ps3.encode(listOf(Ps3.Title("NPEB01234", "J-STARS Victory VS+", "HG", "01.02")))
        // ...y ahora el ajuste está apagado: sin errores, los juegos siguen y Ajustes explica cómo activarlo.
        Robolectric.setupContentProvider(NotSharing::class.java, "com.armsx3.installed")
        val games = EmulatorSource(app, settings).fetchGames { }
        assertEquals(listOf("NPEB01234"), games.mapNotNull { it.titleId })
        assertEquals(Ps3.Share.OFF.name, settings.armsx3Share)
    }

    @Test fun olderArmsx3WithoutProviderIsFine() = runBlocking {
        install("com.armsx3", "com.armsx2.Main")
        val games = EmulatorSource(app, settings).fetchGames { }
        assertTrue(games.none { it.consoleId == "ps3" })
        assertEquals(Ps3.Share.NONE.name, settings.armsx3Share)
    }

    @Test fun withoutArmsx3NothingChanges() = runBlocking {
        val games = EmulatorSource(app, settings).fetchGames { }
        assertTrue(games.isEmpty())
        assertNull(settings.armsx3Share)
        assertFalse(Launcher(app, settings).armsx3() != null)
    }

    @Test fun playStoreBuildUsesItsOwnAuthority() = runBlocking {
        // Solo la versión de Google Play: su proveedor es com.armsx3.play.installed (no com.armsx3.installed).
        install("com.armsx3.play", "com.armsx2.Main")
        Robolectric.setupContentProvider(Sharing::class.java, "com.armsx3.play.installed")
        val ps3 = EmulatorSource(app, settings).fetchGames { }.filter { it.consoleId == "ps3" }
        assertEquals(listOf("NPEB01234"), ps3.mapNotNull { it.titleId })
        assertEquals(Ps3.Share.OK.name, settings.armsx3Share)
    }

    @Test fun twoVersionsOfTheSameGameStaySeparate() = runBlocking {
        install("com.armsx3", "com.armsx2.Main")
        Robolectric.setupContentProvider(TwoVersions::class.java, "com.armsx3.installed")
        val ps3 = EmulatorSource(app, settings).fetchGames { }.filter { it.consoleId == "ps3" }
        // Mismo título, dos juegos (cada uno con sus horas y su estado); en la repisa se agrupan como copias.
        assertEquals(setOf("emu:ps3:npeb01234", "emu:ps3:npub31234"), ps3.map { it.id }.toSet())
    }

    @Test fun gameFoundBeforeByItsPkgKeepsItsData() {
        // Antes: el .pkg de la carpeta de ROMs era «el juego» (nombre técnico con el código dentro).
        val old = Game("emu:ps3:up0700-npeb01234_00-jstarsvictoryvs0", Source.EMULATOR, "UP0700 NPEB01234 00 JSTARSVICTORYVS0", "ps3",
            romName = "UP0700-NPEB01234_00-JSTARSVICTORYVS0", status = "PLAYING", notes = "Me quedé en el capítulo 3", trackedMinutes = 300)
        val other = Game("emu:ps3:up0001-npub31234_00-jstars0000000000", Source.EMULATOR, "UP0001 NPUB31234", "ps3",
            romName = "UP0001-NPUB31234_00-JSTARS0000000000", trackedMinutes = 60)
        // Ahora: el mismo juego llega de ARMSX3 por su código, con otro id. Y la versión americana por su cuenta.
        val fresh = listOf(
            Game("emu:ps3:npeb01234", Source.EMULATOR, "J-STARS Victory VS+", "ps3", romName = "J-STARS Victory VS+", titleId = "NPEB01234"),
            Game("emu:ps3:npub31234", Source.EMULATOR, "J-STARS Victory VS+", "ps3", romName = "J-STARS Victory VS+", titleId = "NPUB31234"),
        )
        val renamed = com.repisa.app.data.GoneMatch.renamed(fresh, mapOf(old.id to old, other.id to other), emptyMap(), leaving = true)
        assertEquals(old.id, renamed["emu:ps3:npeb01234"]?.id)
        assertEquals(other.id, renamed["emu:ps3:npub31234"]?.id)
        // Y al juntarlos se quedan su estado, sus notas y sus horas.
        val merged = com.repisa.app.data.mergeGame(renamed["emu:ps3:npeb01234"], fresh[0])
        assertEquals("PLAYING", merged.status)
        assertEquals("Me quedé en el capítulo 3", merged.notes)
        assertEquals(300, merged.trackedMinutes)
        assertEquals("NPEB01234", merged.titleId)
    }

    @Test fun titleIdIsCompatibleWithOldLibrariesAndBackups() {
        val json = com.repisa.app.data.Http.json
        val ser = kotlinx.serialization.builtins.ListSerializer(Game.serializer())
        // Biblioteca o copia de una versión anterior (sin titleId): se lee igual.
        val old = json.decodeFromString(ser, """[{"id":"emu:ps3:x","source":"EMULATOR","title":"X","consoleId":"ps3","notes":"n"}]""")
        assertNull(old.single().titleId)
        assertEquals("n", old.single().notes)
        // Sin código no se escribe nada nuevo (una versión anterior lee lo mismo que antes)...
        assertFalse(json.encodeToString(ser, old).contains("titleId"))
        // ...y con código se guarda y se recupera.
        val withId = json.encodeToString(ser, listOf(old.single().copy(titleId = "NPEB01234")))
        assertEquals("NPEB01234", json.decodeFromString(ser, withId).single().titleId)
    }

    @Test fun unknownTitleIdIsCaughtBeforeOpeningArmsx3() {
        install("com.armsx3", "com.armsx2.Main")
        // ARMSX3 comparte su lista y NPEB09999 no está en ella: con ese código ARMSX3 abriría su biblioteca.
        settings.armsx3Share = Ps3.Share.OK.name
        settings.armsx3Titles = Ps3.encode(listOf(Ps3.Title("NPEB01234", "J-STARS Victory VS+", "HG", null)))
        val shortcut = Game("emu:ps3:otro", Source.EMULATOR, "Otro", "ps3", romUri = doc("Otro.ps3"), titleId = "NPEB09999")
        val (error, intent) = launched(shortcut)
        assertNotNull(error)
        assertNull(intent)
        assertNull(settings.pendingSessionGame) // ninguna partida anotada
        // El que sí está instalado se abre.
        val (ok, intent2) = launched(Game("emu:ps3:npeb01234", Source.EMULATOR, "J-STARS Victory VS+", "ps3", titleId = "NPEB01234"))
        assertNull(ok)
        assertEquals("NPEB01234", intent2?.getStringExtra("title_id"))
        // Una ISO no depende de esa lista (se abre por su archivo).
        val (iso, _) = launched(Game("emu:ps3:disco", Source.EMULATOR, "Disco", "ps3", romUri = doc("Disco.iso"), titleId = "BLES05555"))
        assertNull(iso)
    }
}
