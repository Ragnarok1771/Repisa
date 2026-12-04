package com.repisa.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import java.io.File

/** Por qué se hizo una copia automática (para enseñarlo en la lista). */
enum class AutoReason { PLAY, EDIT, DAILY, MANUAL, BEFORE_RESTORE }

/** Una copia automática hecha: en qué hueco está, cuándo, cuántos juegos tenía y por qué se hizo. */
@Serializable
data class AutoEntry(val slot: Int, val at: Long, val games: Int, val reason: String, val detail: String? = null, val bytes: Long = 0)

/**
 * Copias de seguridad automáticas: el mismo archivo que «Exportar copia», guardado solo en unos pocos huecos que se van
 * reescribiendo (cuando están todos ocupados, la nueva va encima de la más antigua). Así nunca hace falta acordarse
 * de guardar y no se acumulan archivos.
 *
 * Se guardan dentro de Repisa (se pierden si se desinstala la app) y, si se elige, también en una carpeta del usuario
 * (por ejemplo Documentos), donde sobreviven a desinstalar o a restablecer la consola.
 */
class AutoBackup(private val context: Context) {
    val dir = File(context.filesDir, "autobackups")

    fun file(slot: Int) = File(dir, name(slot))

    /** Escribe la copia en el hueco [slot] (dentro de Repisa y, si hay, en la carpeta elegida). Devuelve el tamaño. */
    suspend fun write(slot: Int, text: String, folder: String?): Long = withContext(Dispatchers.IO) {
        dir.mkdirs()
        val bytes = text.toByteArray(Charsets.UTF_8)
        // Primero en un archivo aparte y luego se cambia de golpe: nunca queda una copia a medias.
        val tmp = File(dir, name(slot) + ".tmp")
        java.io.FileOutputStream(tmp).use { it.write(bytes); it.fd.sync() }
        val target = file(slot)
        if (!tmp.renameTo(target)) { tmp.copyTo(target, overwrite = true); tmp.delete() }
        if (folder != null) runCatching {
            val tree = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, Uri.parse(folder)) ?: return@runCatching
            val doc = tree.findFile(name(slot)) ?: tree.createFile("application/json", name(slot)) ?: return@runCatching
            context.contentResolver.openOutputStream(doc.uri, "wt")?.use { it.write(bytes) }
        }
        bytes.size.toLong()
    }

    /** Borra los huecos que sobran al bajar cuántas copias guardar (dentro de Repisa; en la carpeta se dejan). */
    fun trim(keep: Int) {
        dir.listFiles()?.forEach { f ->
            val slot = f.name.removePrefix(PREFIX).removeSuffix(".json").toIntOrNull() ?: return@forEach
            if (slot > keep) f.delete()
        }
    }

    companion object {
        const val PREFIX = "repisa-auto-"
        /** Como mucho una copia cada tanto al ir cambiando cosas (después de jugar no espera). */
        const val MIN_GAP = 10 * 60_000L
        /** Silencio tras el último cambio antes de guardar (para no copiar a medias de una edición). */
        const val QUIET = 45_000L
        const val DAY = 24 * 3600_000L
        val KEEP_OPTIONS = listOf(3, 5, 10)

        fun name(slot: Int) = "$PREFIX$slot.json"

        val logSerializer = ListSerializer(AutoEntry.serializer())

        /**
         * El hueco para la siguiente copia: el primero libre entre 1 y [keep]; si están todos, el de la copia más
         * antigua (que se reescribe).
         */
        fun nextSlot(log: List<AutoEntry>, keep: Int): Int {
            val used = log.filter { it.slot in 1..keep }
            (1..keep).firstOrNull { s -> used.none { it.slot == s } }?.let { return it }
            return used.minBy { it.at }.slot
        }

        /** El registro con la copia nueva (sustituye a la que había en ese hueco), de la más nueva a la más antigua. */
        fun record(log: List<AutoEntry>, entry: AutoEntry, keep: Int): List<AutoEntry> =
            (log.filter { it.slot != entry.slot && it.slot in 1..keep } + entry).sortedByDescending { it.at }
    }
}
