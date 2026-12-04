package com.repisa.app.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.repisa.app.model.Game
import com.repisa.app.sources.EmulatorSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import java.io.File

/**
 * Almacenamiento de la consola: espacio de cada memoria (interna, tarjeta SD), lo que ocupa cada ROM y lo que ocupan
 * las apps de juego (GameNative —donde están los juegos de PC— y los emuladores).
 *
 * Archivos de un juego: el principal y los que van con él en su carpeta (el .bin de un .cue, los otros discos, el .m3u),
 * nunca las partidas guardadas que estén al lado (.srm, .sav, estados...), que no se cuentan ni se borran.
 */
object StorageScan {
    data class Volume(val name: String, val total: Long, val free: Long)

    /** Lo que se borraría de un juego y cuánto ocupa. [blocked]: hay partidas guardadas dentro de su carpeta. */
    data class RomFiles(val uris: List<Uri>, val bytes: Long, val names: List<String>, val blocked: Boolean = false)

    /** Extensiones de partidas guardadas y tarjetas de memoria: nunca se tocan. */
    val SAVE_EXT = setOf("srm", "sav", "sa1", "state", "st0", "st1", "st2", "st3", "st4", "st5", "st6", "st7", "st8", "st9",
        "auto", "mcr", "mcd", "ps2", "gci", "raw", "eep", "fla", "mpk", "dsv", "rtc", "bak", "sgm", "ss0", "ss1", "ss2", "ss3")
    private val saveDirs = setOf("saves", "save", "savefiles", "states", "savestates", "memcards", "memcard")

    fun isSave(name: String) = name.substringAfterLast('.', "").lowercase() in SAVE_EXT

    /** Memorias de la consola (interna y tarjetas), con su espacio total y libre. */
    fun volumes(context: Context): List<Volume> {
        val sm = context.getSystemService(android.os.storage.StorageManager::class.java) ?: return emptyList()
        return sm.storageVolumes.mapNotNull { v ->
            val dir = (if (android.os.Build.VERSION.SDK_INT >= 30) v.directory else null) ?: return@mapNotNull null
            runCatching {
                val st = android.os.StatFs(dir.path)
                Volume(v.getDescription(context), st.totalBytes, st.availableBytes)
            }.getOrNull()?.takeIf { it.total > 0 }
        }
    }

    data class Doc(val uri: Uri, val id: String, val name: String, val dir: Boolean, val size: Long)

    /** Carpetas ya leídas en una misma medición (una carpeta con 300 ROMs se lee una vez, no 300). Vale para varios hilos. */
    class Cache { internal val folders = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<List<Doc>>>() }

    /**
     * Cuántas carpetas se leen a la vez. Cada lectura es una consulta a Android (lenta, sobre todo en la tarjeta SD):
     * varias a la vez van mucho más rápido que de una en una, sin saturar la consola.
     */
    private val gate = kotlinx.coroutines.sync.Semaphore(8)

    private suspend fun children(context: Context, tree: Uri, parentId: String): List<Doc> = gate.withPermit { childrenNow(context, tree, parentId) }

    private suspend fun <T> kotlinx.coroutines.sync.Semaphore.withPermit(block: () -> T): T { acquire(); try { return block() } finally { release() } }

    private fun childrenNow(context: Context, tree: Uri, parentId: String): List<Doc> {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parentId)
        val cols = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_SIZE)
        return runCatching {
            context.contentResolver.query(uri, cols, null, null, null)?.use { c ->
                buildList {
                    while (c.moveToNext()) {
                        val id = c.getString(0) ?: continue
                        add(Doc(DocumentsContract.buildDocumentUriUsingTree(tree, id), id, c.getString(1).orEmpty(),
                            c.getString(2) == DocumentsContract.Document.MIME_TYPE_DIR, if (c.isNull(3)) 0L else c.getLong(3)))
                    }
                }
            }
        }.getOrNull().orEmpty()
    }

    /** Tamaño de una carpeta entera (hasta 4 niveles); [hasSaves]: dentro hay partidas guardadas. Las subcarpetas, a la vez. */
    private suspend fun folder(context: Context, tree: Uri, id: String, depth: Int = 0): Pair<Long, Boolean> = kotlinx.coroutines.coroutineScope {
        var total = 0L; var saves = false
        val subs = ArrayList<kotlinx.coroutines.Deferred<Pair<Long, Boolean>>>()
        for (d in children(context, tree, id)) {
            if (d.dir) {
                if (d.name.lowercase() in saveDirs) saves = true
                if (depth < 4) subs += async { folder(context, tree, d.id, depth + 1) }
            } else {
                if (isSave(d.name)) saves = true else total += d.size
            }
        }
        subs.forEach { it.await().let { (b, s) -> total += b; saves = saves || s } }
        total to saves
    }

    /** Los archivos de [game] (ver la explicación arriba), o null si no se pueden leer (sin permiso, sin carpeta...). */
    suspend fun romFiles(context: Context, game: Game, cache: Cache = Cache()): RomFiles? = withContext(Dispatchers.IO) {
        game.romUri?.let { s ->
            val uri = Uri.parse(s)
            if (!DocumentsContract.isDocumentUri(context, uri)) return@withContext null
            val id = DocumentsContract.getDocumentId(uri)
            val tree = runCatching { DocumentsContract.buildTreeDocumentUri(uri.authority, DocumentsContract.getTreeDocumentId(uri)) }
                .getOrNull() ?: return@withContext null
            val parentId = id.substringBeforeLast('/', "").takeIf { it.isNotEmpty() && it != id } ?: return@withContext null
            // La misma carpeta pedida por varios juegos a la vez se lee una sola vez (los demás esperan esa lectura).
            val siblings = kotlinx.coroutines.coroutineScope {
                cache.folders.computeIfAbsent(tree.toString() + "|" + parentId) {
                    async(start = kotlinx.coroutines.CoroutineStart.LAZY) { children(context, tree, parentId) }
                }.await()
            }
            val me = siblings.firstOrNull { it.id == id } ?: return@withContext null
            if (me.dir) {
                // Juego que es una carpeta (Switch 2...): la carpeta entera, salvo que dentro haya partidas guardadas.
                val (bytes, saves) = folder(context, tree, me.id)
                return@withContext RomFiles(listOf(me.uri), bytes, listOf(me.name + "/"), blocked = saves)
            }
            val key = EmulatorSource.romKey(me.name.substringBeforeLast('.'))
            val mine = siblings.filter { !it.dir && !isSave(it.name) && EmulatorSource.romKey(it.name.substringBeforeLast('.')) == key }
                .ifEmpty { listOf(me) }
            RomFiles(mine.map { it.uri }, mine.sumOf { it.size }, mine.map { it.name })
        } ?: game.romPath?.let { p ->
            // De RetroArch (ruta normal): solo se mide, no se borra desde aquí.
            File(p).takeIf { it.isFile && it.canRead() }?.let { RomFiles(emptyList(), it.length(), listOf(it.name)) }
        }
    }

    /** Lo medido de un juego, guardado para no volver a medirlo cada vez que se abre Almacenamiento. */
    @kotlinx.serialization.Serializable
    data class Saved(val romUri: String? = null, val romPath: String? = null, val uris: List<String> = emptyList(), val bytes: Long = 0,
                     val names: List<String> = emptyList(), val blocked: Boolean = false) {
        fun toRomFiles() = RomFiles(uris.map(Uri::parse), bytes, names, blocked)
        /** Sigue valiendo si el juego no ha cambiado de archivo. */
        fun matches(game: Game) = romUri == game.romUri && romPath == game.romPath
    }

    fun save(game: Game, files: RomFiles) = Saved(game.romUri, game.romPath, files.uris.map { it.toString() }, files.bytes, files.names, files.blocked)

    /** Borra los archivos del juego (nunca sus partidas guardadas). Devuelve cuántos se borraron. */
    suspend fun delete(context: Context, files: RomFiles): Int = withContext(Dispatchers.IO) {
        if (files.blocked) return@withContext 0
        files.uris.count { runCatching { DocumentsContract.deleteDocument(context.contentResolver, it) }.getOrDefault(false) }
    }

    /**
     * Lo que ocupa una app con sus datos (los juegos de PC están dentro de GameNative). Necesita el permiso «Acceso a
     * datos de uso» (el mismo que el tiempo de juego); sin él, null.
     */
    fun appBytes(context: Context, pkg: String): Long? = runCatching {
        val ssm = context.getSystemService(android.app.usage.StorageStatsManager::class.java) ?: return null
        val s = ssm.queryStatsForPackage(android.os.storage.StorageManager.UUID_DEFAULT, pkg, android.os.Process.myUserHandle())
        s.appBytes + s.dataBytes + s.cacheBytes
    }.getOrNull()
}
