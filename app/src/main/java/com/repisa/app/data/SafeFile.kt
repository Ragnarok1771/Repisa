package com.repisa.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Guardado seguro de los archivos de Repisa (biblioteca, partidas, lista de deseos...):
 *  - Se escribe en un archivo aparte y se cambia de golpe: nunca queda un archivo a medias.
 *  - Se guarda la versión anterior (.bak): si el archivo se estropea (la consola se apaga justo al guardar), se lee
 *    la anterior en vez de quedarse con la biblioteca vacía (y perder estados, notas y calificaciones).
 *  - Los guardados del mismo archivo van de uno en uno (dos a la vez podían mezclarse).
 */
object SafeFile {
    private val locks = ConcurrentHashMap<String, Mutex>()
    private fun lock(f: File) = locks.getOrPut(f.absolutePath) { Mutex() }
    private fun backup(f: File) = File(f.parentFile, f.name + ".bak")

    suspend fun write(file: File, text: String) = withContext(Dispatchers.IO) {
        lock(file).withLock {
            val tmp = File(file.parentFile, file.name + ".tmp")
            java.io.FileOutputStream(tmp).use { out -> out.write(text.toByteArray(Charsets.UTF_8)); out.fd.sync() }
            if (file.exists()) { val bak = backup(file); bak.delete(); file.renameTo(bak) }
            if (!tmp.renameTo(file)) { tmp.copyTo(file, overwrite = true); tmp.delete() }
        }
    }

    /** El contenido leído con [parse]; si el archivo falta o está dañado, el de la versión anterior; si no, null. */
    suspend fun <T> read(file: File, parse: (String) -> T): T? = withContext(Dispatchers.IO) {
        lock(file).withLock {
            listOf(file, backup(file)).firstNotNullOfOrNull { f ->
                if (f.exists()) runCatching { parse(f.readText()) }.getOrNull() else null
            }
        }
    }
}
