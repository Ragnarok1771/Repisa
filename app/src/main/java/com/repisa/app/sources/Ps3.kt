package com.repisa.app.sources

import android.content.Context
import android.net.Uri

/**
 * PlayStation 3 con ARMSX3: el código de cada juego (BLES01234, NPEB00567...) sacado de su PARAM.SFO (carpetas e
 * ISO) o de un acceso directo `.ps3`, y los juegos instalados desde PKG que ARMSX3 comparte con otras apps.
 */
object Ps3 {
    /** ARMSX3: la versión de GitHub/Obtainium y la de Google Play (se instalan a la vez; manda la primera). */
    val ARMSX3 = listOf("com.armsx3", "com.armsx3.play")

    private val titleIdShape = Regex("^[A-Z]{4}[0-9]{5}$")

    /** El código de juego de un texto («BLUS-30464», «[title_id] BLUS30464»...), o null si no lo es. */
    fun titleIdIn(text: String): String? = text.lineSequence().firstNotNullOfOrNull { line ->
        line.trim().replace(Regex("^\\[title_id]", RegexOption.IGNORE_CASE), "").trim().replace("-", "").uppercase()
            .takeIf { titleIdShape.matches(it) }
    }

    /** Los textos de un PARAM.SFO (TITLE, TITLE_ID, CATEGORY, APP_VER...); vacío si no es uno. */
    fun sfo(b: ByteArray): Map<String, String> {
        if (b.size < 20 || b[0] != 0.toByte() || b[1] != 'P'.code.toByte() || b[2] != 'S'.code.toByte() || b[3] != 'F'.code.toByte()) return emptyMap()
        fun u16(o: Int) = (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8)
        fun u32(o: Int) = u16(o) or (u16(o + 2) shl 16)
        fun cstr(o: Int, max: Int): String {
            var e = o
            while (e < b.size && e < o + max && b[e] != 0.toByte()) e++
            return String(b, o, e - o, Charsets.UTF_8)
        }
        val keys = u32(8); val data = u32(12); val n = u32(16)
        val out = HashMap<String, String>()
        for (i in 0 until minOf(n, 256)) {
            val e = 20 + i * 16
            if (e + 16 > b.size) break
            if (u16(e + 2) != 0x0204) continue // solo textos (los números no hacen falta)
            val k = keys + u16(e); val v = data + u32(e + 12)
            if (k >= b.size || v >= b.size) continue
            out[cstr(k, 64)] = cstr(v, u32(e + 4)).replace(Regex("\\s*[\\r\\n]+\\s*"), " ").trim()
        }
        return out
    }

    /**
     * El PARAM.SFO de una ISO de PS3 (PS3_GAME/PARAM.SFO del sistema de archivos ISO 9660), leyendo solo lo que hace
     * falta: [read] devuelve [len] bytes desde la posición indicada (o null).
     */
    fun isoSfo(read: (offset: Long, len: Int) -> ByteArray?): ByteArray? {
        val pvd = read(16L * 2048, 2048) ?: return null
        if (pvd.size < 190 || pvd[0] != 1.toByte() || String(pvd, 1, 5, Charsets.US_ASCII) != "CD001") return null
        fun u32(b: ByteArray, o: Int) = (b[o].toLong() and 0xFF) or ((b[o + 1].toLong() and 0xFF) shl 8) or
            ((b[o + 2].toLong() and 0xFF) shl 16) or ((b[o + 3].toLong() and 0xFF) shl 24)
        /** (sector, tamaño) de [name] dentro del directorio que empieza en [lba]. */
        fun find(lba: Long, size: Long, name: String): Pair<Long, Long>? {
            val dir = read(lba * 2048, minOf(size, 256L * 1024).toInt()) ?: return null
            var o = 0
            while (o < dir.size) {
                val len = dir[o].toInt() and 0xFF
                if (len == 0) { o = (o / 2048 + 1) * 2048; continue } // los registros no cruzan de sector
                if (o + 33 > dir.size) break
                val nameLen = dir[o + 32].toInt() and 0xFF
                if (o + 33 + nameLen > dir.size) break
                val entry = String(dir, o + 33, nameLen, Charsets.US_ASCII).substringBefore(';')
                if (entry.equals(name, ignoreCase = true)) return u32(dir, o + 2) to u32(dir, o + 10)
                o += len
            }
            return null
        }
        val (gameLba, gameSize) = find(u32(pvd, 156 + 2), u32(pvd, 156 + 10), "PS3_GAME") ?: return null
        val (sfoLba, sfoSize) = find(gameLba, gameSize, "PARAM.SFO") ?: return null
        return read(sfoLba * 2048, minOf(sfoSize, 64L * 1024).toInt())
    }

    // ---------------------------------------------------------------- Juegos instalados (proveedor de ARMSX3)

    data class Title(val titleId: String, val title: String?, val category: String?, val version: String?)

    /** OK: lista leída; OFF: ARMSX3 no comparte sus juegos (ajuste apagado); NONE: esta versión de ARMSX3 no lo ofrece. */
    enum class Share { OK, OFF, NONE }

    /**
     * Juegos instalados en ARMSX3 ([pkg]) según su proveedor content://<paquete>.installed/titles. Solo responde si en
     * ARMSX3 está activado Settings > App > Share installed games with other apps (si no, avisa con SecurityException).
     */
    fun installedTitles(context: Context, pkg: String): Pair<Share, List<Title>> = try {
        context.contentResolver.query(Uri.parse("content://$pkg.installed/titles"), null, null, null, null)?.use { c ->
            fun col(name: String) = c.getColumnIndex(name).takeIf { it >= 0 }?.let { c.getString(it) }?.trim()?.ifBlank { null }
            val out = mutableListOf<Title>()
            while (c.moveToNext()) {
                val id = col("title_id") ?: continue
                out += Title(id.uppercase(), col("title"), col("category")?.uppercase(), col("version"))
            }
            Share.OK to out
        } ?: (Share.NONE to emptyList())
    } catch (_: SecurityException) {
        Share.OFF to emptyList()
    } catch (_: Exception) {
        Share.NONE to emptyList()
    }

    /**
     * Solo los juegos de verdad: HG es un juego instalado desde PKG (PSN). GD son actualizaciones o datos de un
     * juego de disco (BLUS30464_INSTALL...), que no arrancan solos.
     */
    fun isGame(t: Title) = t.category == "HG"

    /** La lista guardada de la última vez que ARMSX3 la compartió (una línea por juego, campos separados por tabulador). */
    fun encode(list: List<Title>): String = list.joinToString("\n") { t ->
        listOf(t.titleId, t.title, t.category, t.version).joinToString("\t") { it.orEmpty().replace(Regex("[\\t\\n]"), " ") }
    }

    fun decode(s: String?): List<Title> = s.orEmpty().lineSequence().mapNotNull { line ->
        val f = line.split('\t')
        f.getOrNull(0)?.takeIf { it.isNotBlank() }?.let { Title(it, f.getOrNull(1)?.ifBlank { null }, f.getOrNull(2)?.ifBlank { null }, f.getOrNull(3)?.ifBlank { null }) }
    }.toList()
}
