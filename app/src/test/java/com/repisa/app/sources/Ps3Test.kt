package com.repisa.app.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

/** PS3: PARAM.SFO, el PARAM.SFO dentro de una ISO, accesos .ps3 y qué cuenta como juego instalado. */
class Ps3Test {
    companion object {
        /** Un PARAM.SFO como los de PS3 (solo textos). */
        fun sfoBytes(vararg kv: Pair<String, String>): ByteArray {
            val keys = ByteArrayOutputStream(); val data = ByteArrayOutputStream(); val index = ByteArrayOutputStream()
            fun le16(o: ByteArrayOutputStream, v: Int) { o.write(v and 0xFF); o.write(v shr 8 and 0xFF) }
            fun le32(o: ByteArrayOutputStream, v: Int) { le16(o, v and 0xFFFF); le16(o, v ushr 16) }
            kv.forEach { (k, v) ->
                val value = v.toByteArray() + 0
                le16(index, keys.size()); le16(index, 0x0204); le32(index, value.size); le32(index, value.size); le32(index, data.size())
                keys.write(k.toByteArray() + 0); data.write(value)
            }
            val keyStart = 20 + index.size(); val dataStart = keyStart + keys.size()
            val out = ByteArrayOutputStream()
            out.write(byteArrayOf(0, 'P'.code.toByte(), 'S'.code.toByte(), 'F'.code.toByte(), 1, 1, 0, 0))
            le32(out, keyStart); le32(out, dataStart); le32(out, kv.size)
            out.write(index.toByteArray()); out.write(keys.toByteArray()); out.write(data.toByteArray())
            return out.toByteArray()
        }

        /** Una ISO 9660 mínima con PS3_GAME/PARAM.SFO (sector 16 descriptor, 18 raíz, 19 PS3_GAME, 20 el SFO). */
        fun isoWith(sfo: ByteArray): ByteArray {
            val iso = ByteArray(21 * 2048 + sfo.size)
            fun le32(at: Int, v: Int) { for (i in 0..3) iso[at + i] = (v ushr (8 * i)).toByte() }
            fun record(at: Int, name: String, lba: Int, size: Int, dir: Boolean): Int {
                val n = name.toByteArray(); val len = 33 + n.size + (if (n.size % 2 == 0) 1 else 0)
                iso[at] = len.toByte(); le32(at + 2, lba); le32(at + 10, size); iso[at + 25] = if (dir) 2 else 0
                iso[at + 32] = n.size.toByte(); n.copyInto(iso, at + 33)
                return at + len
            }
            val pvd = 16 * 2048
            iso[pvd] = 1; "CD001".toByteArray().copyInto(iso, pvd + 1)
            iso[pvd + 156] = 34; le32(pvd + 156 + 2, 18); le32(pvd + 156 + 10, 2048)
            var o = record(18 * 2048, "\u0000", 18, 2048, true)
            o = record(o, "\u0001", 18, 2048, true)
            record(o, "PS3_GAME", 19, 2048, true)
            o = record(19 * 2048, "\u0000", 19, 2048, true)
            o = record(o, "ICON0.PNG;1", 30, 10, false)
            record(o, "PARAM.SFO;1", 20, sfo.size, false)
            sfo.copyInto(iso, 20 * 2048)
            return iso
        }
    }

    @Test fun paramSfo() {
        val sfo = Ps3.sfo(sfoBytes("CATEGORY" to "HG", "TITLE" to "J-STARS\nVictory VS+", "TITLE_ID" to "NPEB01234", "APP_VER" to "01.02"))
        assertEquals("J-STARS Victory VS+", sfo["TITLE"]) // los títulos de dos líneas quedan en una
        assertEquals("NPEB01234", sfo["TITLE_ID"])
        assertEquals("HG", sfo["CATEGORY"])
        assertTrue(Ps3.sfo("no es un sfo".toByteArray()).isEmpty())
        assertTrue(Ps3.sfo(ByteArray(0)).isEmpty())
    }

    @Test fun sfoInsideIso() {
        val iso = isoWith(sfoBytes("TITLE_ID" to "BLES01234", "TITLE" to "Juego de disco", "CATEGORY" to "DG"))
        var bytesRead = 0L
        val sfo = Ps3.isoSfo { off, len -> bytesRead += len; iso.copyOfRange(off.toInt().coerceAtMost(iso.size), (off + len).toInt().coerceAtMost(iso.size)) }
            ?.let(Ps3::sfo).orEmpty()
        assertEquals("BLES01234", sfo["TITLE_ID"])
        assertEquals("Juego de disco", sfo["TITLE"])
        assertTrue("lee solo lo necesario, no la ISO entera", bytesRead < 16 * 1024)
        // Una ISO que no es de PS3 (sin PS3_GAME) o un archivo cualquiera: nada, sin errores.
        assertNull(Ps3.isoSfo { _, len -> ByteArray(len) })
        assertNull(Ps3.isoSfo { _, _ -> null })
    }

    @Test fun shortcutsAndIds() {
        assertEquals("BLUS30464", Ps3.titleIdIn("BLUS30464"))
        assertEquals("BLUS30464", Ps3.titleIdIn("[title_id] BLUS-30464\n"))
        assertEquals("NPEB01234", Ps3.titleIdIn("\n  npeb01234  "))
        // Lo que no tiene forma de código no se usa: nunca se inventa ni se pasa a ARMSX3 un código dudoso.
        assertNull(Ps3.titleIdIn("BLUS3046"))
        assertNull(Ps3.titleIdIn("/storage/emulated/0/ROMs/ps3/Juego"))
        assertNull(Ps3.titleIdIn(""))
    }

    @Test fun installedTitlesFilterAndCache() {
        val game = Ps3.Title("NPEB01234", "J-STARS Victory VS+", "HG", "01.02")
        val update = Ps3.Title("BLES01234", "Actualización", "GD", "01.05")
        assertTrue(Ps3.isGame(game))
        assertFalse(Ps3.isGame(update)) // actualizaciones y datos de un disco no son juegos
        assertFalse(Ps3.isGame(game.copy(category = null)))
        val list = listOf(game, Ps3.Title("NPUB00001", null, "HG", null))
        assertEquals(list, Ps3.decode(Ps3.encode(list)))
        assertTrue(Ps3.decode(null).isEmpty())
    }
}
