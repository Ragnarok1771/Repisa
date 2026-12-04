package com.repisa.app.sources

import com.repisa.app.sources.AndroidGames.App
import com.repisa.app.sources.AndroidGames.Event
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Juegos de Android: qué app cuenta como juego y cómo salen las partidas de lo que anota Android. */
class AndroidGamesTest {
    private val genshin = App("com.miHoYo.GenshinImpact", "Genshin Impact", declaredGame = true, system = false)
    private val port = App("com.recompa.dothackversus", ".hack//Versus", declaredGame = false, system = false)
    private val chat = App("com.whatsapp", "WhatsApp", declaredGame = false, system = false)
    private val sysGame = App("com.android.chess", "Chess", declaredGame = true, system = true)

    @Test fun whichAppsAreGames() {
        // Sin tocar nada: los que se declaran juego (y no son del sistema).
        assertTrue(AndroidGames.isGame(genshin, emptySet(), emptySet()))
        assertFalse(AndroidGames.isGame(port, emptySet(), emptySet()))
        assertFalse(AndroidGames.isGame(chat, emptySet(), emptySet()))
        assertFalse(AndroidGames.isGame(sysGame, emptySet(), emptySet()))
        // Lo que marcas tú manda: el port entra y Genshin se puede quitar.
        assertTrue(AndroidGames.isGame(port, setOf(port.pkg), emptySet()))
        assertFalse(AndroidGames.isGame(genshin, emptySet(), setOf(genshin.pkg)))
        assertTrue(AndroidGames.isGame(sysGame, setOf(sysGame.pkg), emptySet()))
    }

    @Test fun idsRoundTrip() {
        assertEquals("android:com.recompa.dothackversus", AndroidGames.idOf(port.pkg))
        assertEquals(port.pkg, AndroidGames.pkgOf(AndroidGames.idOf(port.pkg)))
    }

    private val min = 60_000L

    @Test fun playsFromAndroidEvents() {
        val g = genshin.pkg; val p = port.pkg
        val ev = listOf(
            Event(g, 0, 1), Event(g, 30 * min, 2),                 // Genshin 30 min
            Event(g, 31 * min, 1), Event(g, 45 * min, 2),          // vuelve al minuto: la misma partida (45 min)
            Event(p, 60 * min, 1), Event(null, 80 * min, 0),       // el port, hasta que se apaga la pantalla (20 min)
            Event(g, 100 * min, 1), Event(g, 100 * min + 20_000, 2), // abrir y cerrar (20 s): no cuenta
            Event("com.whatsapp", 110 * min, 1), Event("com.whatsapp", 130 * min, 2), // no es juego
            Event(p, 140 * min, 1),                                 // sigue en pantalla al leer
        )
        val plays = AndroidGames.plays(ev, setOf(g, p), end = 150 * min)
        assertEquals(3, plays.size)
        assertEquals(AndroidGames.Play(g, 0, 45 * min), plays[0])
        assertEquals(45, plays[0].minutes)
        assertEquals(AndroidGames.Play(p, 60 * min, 80 * min), plays[1])
        assertEquals(AndroidGames.Play(p, 140 * min, 150 * min), plays[2])
    }

    /**
     * La ficha de Google Play (trozos reales de la página de Dokkan Battle): nombre oficial, icono y banner, que va justo
     * detrás del icono del juego; el de un juego de «similares» no se coge nunca.
     */
    @Test fun playArt() {
        val head = """<html><head><meta property="og:title" content="DRAGON BALL Z DOKKAN BATTLE - Apps on Google Play">""" +
            """<meta property="og:image" content="https://play-lh.googleusercontent.com/Ocriolf6VBkbevJE5x=s0-br30"><title>x</title>"""
        val data = """[[null,2,[512,512],[null,null,"https://play-lh.googleusercontent.com/Ocriolf6VBkbevJE5x"],null,""" +
            """[208,139,92,255],null,null,null,2],2],[[null,2,[500,1024],[null,null,"https://play-lh.googleusercontent.com/6Pq4b7C_Dj"],""" +
            """null,[241,242,243,255]]],null,null"""
        val similar = """"w.fight",7],[null,2,[512,512],[null,null,"https://play-lh.googleusercontent.com/OTRO"],null,null,null,2],2],""" +
            """[[null,2,[500,1024],[null,null,"https://play-lh.googleusercontent.com/BANNER_DE_OTRO"]]"""
        val art = playArtFrom(head + data + similar)
        assertEquals("DRAGON BALL Z DOKKAN BATTLE", art.title)
        assertEquals("https://play-lh.googleusercontent.com/Ocriolf6VBkbevJE5x=s512", art.icon)
        assertEquals("https://play-lh.googleusercontent.com/6Pq4b7C_Dj=w1024-h500", art.banner)
        // Sin banner propio: no se coge el del juego de al lado.
        val noBanner = playArtFrom(head + """[null,2,[512,512],[null,null,"https://play-lh.googleusercontent.com/Ocriolf6VBkbevJE5x"],null]""" + similar)
        assertEquals(null, noBanner.banner)
        assertEquals(CoverSearch.PlayArt(null, null, null), playArtFrom("<html>no está en Google Play</html>"))
        assertTrue(isPlayBanner(art.banner)); assertFalse(isAppIcon(art.banner)); assertFalse(isPlayBanner(art.icon))
        assertTrue(isAppIcon("https://play-lh.googleusercontent.com/abc=s512"))
        assertTrue(isAppIcon("file:///data/user/0/com.repisa.app/files/app_icons/com.x.png"))
        assertFalse(isAppIcon("https://cdn.cloudflare.steamstatic.com/steam/apps/1/library_600x900.jpg"))
        assertFalse(isAppIcon(null))
    }

    /** Genshin Impact de Android usa la carátula de caja de Epic si lo tienes también allí; con otro juego, no. */
    @Test fun coverFromLibrary() {
        val android = com.repisa.app.model.Game(id = AndroidGames.idOf("com.miHoYo.GenshinImpact"), source = com.repisa.app.model.Source.ANDROID,
            title = "Genshin Impact", consoleId = "android", coverUrl = "https://play-lh.googleusercontent.com/x=w1024-h500")
        val epic = com.repisa.app.model.Game(id = "epic:genshin", source = com.repisa.app.model.Source.EPIC, title = "Genshin Impact",
            consoleId = "pc", coverUrl = "https://cdn1.epicgames.com/genshin_tall.jpg")
        val other = com.repisa.app.model.Game(id = "steam:1", source = com.repisa.app.model.Source.STEAM, title = "Honkai: Star Rail",
            consoleId = "pc", coverUrl = "https://cdn.steam/hsr.jpg")
        val icon = android.copy(id = "android:x", title = "Genshin Impact", coverUrl = "https://play-lh.googleusercontent.com/y=s512")
        val covers = AndroidGames.libraryCovers(listOf(android, epic, other, icon))
        // Solo cuentan carátulas de caja de otras tiendas (no los iconos ni banners de los propios juegos de Android).
        assertEquals(2, covers.entries.size)
        assertEquals("https://cdn1.epicgames.com/genshin_tall.jpg", AndroidGames.coverFromLibrary(android, covers))
        assertEquals(null, AndroidGames.coverFromLibrary(android.copy(title = "Zenless Zone Zero"), covers))
        assertEquals(null, AndroidGames.coverFromLibrary(android.copy(title = "Genshin Impact 2"), covers))
    }

    /**
     * Juego con pantalla de carga: Android anota «entra la principal» y después «sale la de carga». La partida sigue
     * hasta que sale la principal (antes se cortaba ahí y no llegaba al minuto).
     */
    @Test fun playsWithSplashScreen() {
        val g = genshin.pkg
        val ev = listOf(
            Event(g, 0, 1, "Splash"),
            Event(g, 5_000, 2, "Splash"), Event(g, 5_100, 1, "Main"), Event(g, 5_300, 2, "Splash"), // PAUSED, RESUMED, STOPPED
            Event(g, 50 * min, 2, "Main"), Event(g, 50 * min + 200, 2, "Main"),
        )
        assertEquals(listOf(AndroidGames.Play(g, 0, 50 * min)), AndroidGames.plays(ev, setOf(g), end = 60 * min))
    }
}
