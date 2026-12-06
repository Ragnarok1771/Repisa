package com.repisa.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.random.Random

/** Recuerdos: elegir las mejores capturas y el ciclo guardar → elegir → enseñar → borrar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class RecapsTest {
    private val n = Recaps.TW * Recaps.TH

    /** Una escena «de juego»: un dibujo distinto para cada [seed] (formas que no se parecen entre sí). */
    private fun scene(seed: Int, at: Long): Recaps.Frame {
        val r = Random(seed * 7919 + 17)
        val fx = 0.25f + r.nextFloat() * 0.9f; val fy = 0.25f + r.nextFloat() * 0.9f
        val px = r.nextFloat() * 6f; val py = r.nextFloat() * 6f
        return Recaps.Frame(at, FloatArray(n) { i ->
            val x = i % Recaps.TW; val y = i / Recaps.TW
            (0.5f + 0.3f * kotlin.math.sin(x * fx + px) * kotlin.math.cos(y * fy + py) + 0.12f * kotlin.math.sin((x + y) * fx * 0.5f + py)).coerceIn(0f, 1f)
        }, 0.4f)
    }

    private fun flat(v: Float, at: Long) = Recaps.Frame(at, FloatArray(n) { v }, 0f)

    @Test fun discardsBlackWhiteAndLoadingScreens() {
        assertFalse(Recaps.usable(flat(0.02f, 0)))   // negra
        assertFalse(Recaps.usable(flat(0.98f, 0)))   // blanca (destello)
        assertFalse(Recaps.usable(flat(0.4f, 0)))    // plana (pantalla de carga de un color)
        assertTrue(Recaps.usable(scene(1, 0)))
        assertEquals(emptyList<Int>(), Recaps.pick(listOf(flat(0.02f, 0), flat(0.5f, 1)), 6))
    }

    @Test fun oneShotPerSceneAndAlwaysTheLast() {
        // Tres capturas casi iguales de la misma escena, una negra en medio y otra escena al final.
        val frames = listOf(scene(1, 0), scene(1, 90), flat(0.01f, 180), scene(1, 270), scene(5, 360))
        val p = Recaps.pick(frames, 6)
        assertEquals(2, p.size)                 // una de la escena 1 y la última
        assertEquals(4, p.last())               // la última, «donde lo dejaste»
        assertTrue(p.first() in listOf(0, 1, 3))
    }

    @Test fun spreadOverTheSessionInOrder() {
        val frames = (0 until 30).map { scene(it, it * 90_000L) }.filterIndexed { i, f -> i == 0 || (0 until i).none { Recaps.same(scene(it, 0).lum, f.lum) } }
        val p = Recaps.pick(frames, 4)
        assertEquals(4, p.size)
        assertEquals(frames.lastIndex, p.last())
        assertEquals(p.sorted(), p)              // en orden de tiempo
        assertTrue("repartidas: la primera elegida es del principio", p.first() < frames.size / 3)
    }

    /** Lo que viste en Fire Emblem: la misma imagen con un destello de luz no son dos fotos distintas. */
    @Test fun sameSceneWithAGlowIsOneShot() {
        val a = scene(3, 0)
        val glow = Recaps.Frame(90, FloatArray(n) { i -> (a.lum[i] * 0.8f + 0.18f).coerceIn(0f, 1f) }, 0.4f) // más luz, menos contraste
        assertTrue(Recaps.same(a.lum, glow.lum))
        assertEquals(1, Recaps.pick(listOf(a, glow), 4).size)
    }

    /** Una pantalla de carga: casi toda negra con un logo brillando en medio. */
    @Test fun loadingScreenWithAGlowingLogoIsDiscarded() {
        val logo = Recaps.Frame(0, FloatArray(n) { i ->
            val x = i % Recaps.TW; val y = i / Recaps.TW
            if (x in 13..18 && y in 6..11) 0.95f else 0.03f
        }, 0.1f)
        assertFalse(Recaps.usable(logo))
    }

    /** Una escena que vuelve en momentos distintos (la misma carga entre zonas) se deja fuera si hay otras. */
    @Test fun recurringScreenIsDroppedFirst() {
        val menu = 9
        val frames = listOf(scene(1, 0), scene(menu, 90), scene(2, 180), scene(menu, 270), scene(3, 360), scene(4, 450), scene(5, 540))
        val p = Recaps.pick(frames, 4)
        assertEquals(4, p.size)
        assertFalse("La escena repetida no debería salir: $p", p.any { it == 1 || it == 3 })
        assertEquals(6, p.last())
    }

    private fun shot(seed: Int): Bitmap {
        val b = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val r = Random(seed)
        c.drawColor(Color.rgb(40 + r.nextInt(150), 60 + r.nextInt(150), 80 + r.nextInt(150)))
        val p = Paint()
        repeat(14) { p.color = Color.rgb(r.nextInt(256), r.nextInt(256), r.nextInt(256)); c.drawRect(r.nextFloat() * 600, r.nextFloat() * 330, r.nextFloat() * 640, r.nextFloat() * 360, p) }
        return b
    }

    @Test fun storePickTakeAndDelete() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        Recaps.clearAll(ctx)
        Recaps.begin(ctx, "steam:1145350", "Hades II")
        val s = Recaps.active!!
        val black = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLACK) }
        Recaps.store(ctx, s, black)
        repeat(9) { Recaps.store(ctx, s, shot(it)); Thread.sleep(2) }
        Recaps.end(ctx)
        assertNull(Recaps.active)
        assertTrue(Recaps.has(ctx, listOf("otro", "steam:1145350")))
        // Una partida nueva de otro juego no toca el recuerdo de este.
        Recaps.begin(ctx, "emu:gba:pokemon fire red", "Pokémon Rojo Fuego"); Recaps.end(ctx)
        val r = Recaps.take(ctx, listOf("steam:1145350"))
        assertNotNull(r)
        assertEquals("Hades II", r!!.title)
        assertTrue(r.shots.size in 1..Recaps.MAX_SHOTS)
        assertEquals(r.shots.map { it.second }.sorted(), r.shots.map { it.second })
        // El juego no llegó a abrirse: lo capturado se tira y el recuerdo sigue para la próxima vez.
        Recaps.begin(ctx, "steam:1145350", "Hades II")
        Recaps.store(ctx, Recaps.active!!, shot(50))
        Recaps.cancel(ctx)
        assertNull(Recaps.active)
        assertTrue(Recaps.has(ctx, listOf("steam:1145350")))
        // El juego se cerró nada más empezar (sin capturas nuevas): el recuerdo tampoco se gasta.
        assertNotNull(Recaps.take(ctx, listOf("steam:1145350")))
        Recaps.begin(ctx, "steam:1145350", "Hades II"); Recaps.end(ctx)
        assertTrue(Recaps.has(ctx, listOf("steam:1145350")))
        // Una partida de verdad deja su recuerdo nuevo en lugar del visto (no se acumulan).
        val before = Recaps.take(ctx, listOf("steam:1145350"))!!.start
        Recaps.begin(ctx, "steam:1145350", "Hades II")
        val s2 = Recaps.active!!
        repeat(5) { Recaps.store(ctx, s2, shot(100 + it)); Thread.sleep(2) }
        Recaps.end(ctx)
        val again = Recaps.take(ctx, listOf("steam:1145350"))!!
        assertTrue(again.start > before)
        val dirs = File(ctx.filesDir, "recaps").listFiles { f -> f.isDirectory && !f.name.startsWith("_") }.orEmpty()
        assertEquals("Un solo recuerdo por juego: ${dirs.map { it.name }}", 1, dirs.size)
        Recaps.clearAll(ctx)
    }

    @Test fun veryLongSessionsKeepAtMostMaxRaw() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        Recaps.clearAll(ctx)
        Recaps.begin(ctx, "x", "X")
        val s = Recaps.active!!
        repeat(Recaps.MAX_RAW + 5) { Recaps.store(ctx, s, shot(it)) }
        val files = File(ctx.filesDir, "recaps/_partida").listFiles { f -> f.name.endsWith(".jpg") }.orEmpty()
        assertTrue("${files.size}", files.size <= Recaps.MAX_RAW)
        assertTrue(s.every > Recaps.EVERY_MS) // se espacia
        Recaps.clearAll(ctx)
    }

    @Test fun cleanupKeepsFewAndRecent() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        Recaps.clearAll(ctx)
        val root = File(ctx.filesDir, "recaps")
        val now = System.currentTimeMillis()
        // 35 juegos con recuerdo (uno de hace 100 días) y un resto de una elección a medias.
        repeat(35) { i ->
            val d = File(root, "g$i").apply { mkdirs() }
            File(d, "meta.json").apply { writeText("{}"); setLastModified(now - (if (i == 0) 100L * 86_400_000L else i * 60_000L)) }
        }
        File(root, "_fin123").mkdirs()
        Recaps.cleanup(ctx, now)
        val left = root.listFiles().orEmpty().map { it.name }.toSet()
        assertEquals(Recaps.MAX_GAMES, left.size)
        assertFalse("g0" in left)        // más de 90 días
        assertFalse("_fin123" in left)   // resto
        assertTrue("g1" in left)         // los más recientes se quedan
        Recaps.clearAll(ctx)
    }
}
