package com.repisa.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.serialization.Serializable
import java.io.File
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * «La última vez…»: recuerdos de la partida anterior, como al cargar una partida de Pokémon Rojo Fuego.
 *
 * Mientras juegas (con el panel de la pantalla de abajo), el servicio de accesibilidad de Repisa hace en silencio una
 * captura de la pantalla de arriba cada minuto y medio (la primera a los 40 s, para saltarse las pantallas de carga) y
 * una última al cerrar el juego con la ✕. Se guardan pequeñas (1280×720) con una «huella» diminuta de cada una.
 *
 * Al terminar la partida se eligen las mejores (sin pantallas negras, de carga ni casi iguales; repartidas por la
 * partida y siempre la última, «donde lo dejaste») y se guardan con el juego. La próxima vez que lo abras, la pantalla
 * de abajo las enseña y luego se borran: son temporales, nunca se acumulan y nunca salen de la consola.
 */
object Recaps {
    /** Cada cuánto se captura (y la primera, para no guardar la carga del juego). */
    const val FIRST_MS = 40_000L
    const val EVERY_MS = 90_000L
    /** Capturas como mucho durante una partida (si se llega, se queda una de cada dos y se espacian más). */
    const val MAX_RAW = 40
    /** Fotos del recuerdo: 3 en partidas cortas (menos de 20 min), 4 en las demás (el recuerdo dura unos 10-12 s). */
    const val MAX_SHOTS = 4
    const val SHORT_SESSION_MS = 20 * 60_000L
    /** Una partida más corta que esto sin capturas nuevas (el juego se cerró al empezar) no gasta el recuerdo visto. */
    const val KEEP_SEEN_MS = 2 * 60_000L
    const val W = 1280
    const val H = 720
    /** Huella para comparar y puntuar: luminancia en 32×18. */
    const val TW = 32
    const val TH = 18

    @Serializable
    data class Raw(val file: String, val at: Long, val lum: List<Float>, val sat: Float)

    @Serializable
    data class Shot(val file: String, val at: Long)

    @Serializable
    data class Meta(val gameId: String, val title: String, val start: Long, val end: Long, val shots: List<Shot>)

    /** Un recuerdo cargado para enseñarlo (las imágenes ya en memoria: los archivos se borran al cargarlo). */
    class Loaded(val title: String, val start: Long, val end: Long, val shots: List<Pair<Bitmap, Long>>)

    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    private fun root(ctx: Context) = File(ctx.filesDir, "recaps")
    private fun staging(ctx: Context) = File(root(ctx), "_partida")
    private fun keyOf(id: String) = id.replace(Regex("[^A-Za-z0-9._-]"), "_").take(120)
    private fun dirOf(ctx: Context, id: String) = File(root(ctx), keyOf(id))

    // ------------------------------------------------------------------ Durante la partida

    /** Partida en curso que se está capturando (null = ninguna). */
    @Volatile var active: Session? = null
        private set

    class Session(val gameId: String, val title: String, val start: Long) {
        @Volatile var every = EVERY_MS
        @Volatile var count = 0
    }

    /** Empieza a capturar la partida de [gameId] (lo de una partida anterior a medias se descarta). */
    fun begin(ctx: Context, gameId: String, title: String) {
        val s = Session(gameId, title, System.currentTimeMillis())
        synchronized(lock) {
            active = s
            runCatching { staging(ctx).deleteRecursively(); staging(ctx).mkdirs() }
        }
        com.repisa.app.launch.ForceStopService.instance?.startRecapCaptures(s)
    }

    /**
     * El juego no llegó a abrirse: se deja de capturar y lo capturado se tira, sin tocar el recuerdo que había (se
     * enseñará la próxima vez).
     */
    fun cancel(ctx: Context) {
        synchronized(lock) {
            if (active == null) return
            active = null
            shown = null
            runCatching { staging(ctx).deleteRecursively() }
        }
    }

    /** El recuerdo que se está enseñando (los ids del juego y su carpeta): se borra al terminar una partida de verdad. */
    @Volatile private var shown: Pair<List<String>, File>? = null

    /** Empezar y terminar partidas no se pisan (una nueva justo al volver de otra). */
    private val lock = Any()

    /** Guarda una captura de la pantalla del juego (la llama el servicio). La huella sale de la imagen ya reducida. */
    fun store(ctx: Context, s: Session, shot: Bitmap) = synchronized(lock) { storeLocked(ctx, s, shot) }

    private fun storeLocked(ctx: Context, s: Session, shot: Bitmap) {
        if (active !== s) return
        val dir = staging(ctx).apply { mkdirs() }
        val at = System.currentTimeMillis()
        val name = "c$at.jpg"
        runCatching {
            File(dir, name).outputStream().use { shot.compress(Bitmap.CompressFormat.JPEG, 78, it) }
            val (lum, sat) = fingerprint(shot)
            File(dir, "$name.json").writeText(json.encodeToString(Raw.serializer(), Raw(name, at, lum.toList(), sat)))
            s.count++
        }
        // Partida muy larga: se queda una de cada dos y se captura con menos frecuencia (nunca más de MAX_RAW).
        if (s.count >= MAX_RAW) runCatching {
            val raws = readRaws(dir).sortedBy { it.at }
            raws.filterIndexed { i, _ -> i % 2 == 1 && i != raws.lastIndex }.forEach { r ->
                File(dir, r.file).delete(); File(dir, r.file + ".json").delete()
            }
            s.count = readRaws(dir).size
            s.every *= 2
        }
    }

    /**
     * Fin de la partida: deja de capturar, elige las mejores y las guarda con el juego para la próxima vez. Si no salió
     * ninguna buena (una partida de un minuto, un juego que no deja capturar), no se guarda nada.
     */
    fun end(ctx: Context) {
        // Las capturas de esta partida se apartan al momento (otra partida puede empezar mientras se eligen).
        val (s, dir) = synchronized(lock) {
            val s = active ?: return
            active = null
            val d = File(root(ctx), "_fin${System.nanoTime()}")
            if (!staging(ctx).renameTo(d)) return
            s to d
        }
        runCatching {
            val raws = readRaws(dir).sortedBy { it.at }
            val long = raws.isNotEmpty() && raws.last().at - s.start >= SHORT_SESSION_MS
            val chosen = pick(raws.map { Frame(it.at, it.lum.toFloatArray(), it.sat) }, if (long) MAX_SHOTS else MAX_SHOTS - 1).map { raws[it] }
            // El recuerdo que se enseñó al empezar: ya visto, se borra si esta partida deja uno nuevo o si fue una partida
            // de verdad (aunque el juego no dejara capturar). Si el juego se cerró al empezar (se colgó, o lo cerraste
            // enseguida), se queda para la próxima vez.
            val seen = shown?.takeIf { s.gameId in it.first }?.second
            shown = null
            if (seen != null && (chosen.isNotEmpty() || System.currentTimeMillis() - s.start >= KEEP_SEEN_MS)) seen.deleteRecursively()
            if (chosen.isNotEmpty()) {
                val out = dirOf(ctx, s.gameId)
                out.deleteRecursively(); out.mkdirs()
                val shots = chosen.mapIndexed { i, r ->
                    val name = "f$i.jpg"
                    File(dir, r.file).renameTo(File(out, name))
                    Shot(name, r.at)
                }
                File(out, "meta.json").writeText(json.encodeToString(Meta.serializer(),
                    Meta(s.gameId, s.title, s.start, raws.maxOf { it.at }, shots)))
            }
        }
        runCatching { dir.deleteRecursively() }
    }

    private fun readRaws(dir: File): List<Raw> = dir.listFiles { f -> f.name.endsWith(".jpg.json") }.orEmpty()
        .mapNotNull { f -> runCatching { json.decodeFromString(Raw.serializer(), f.readText()) }.getOrNull() }
        .filter { File(dir, it.file).isFile }

    // ------------------------------------------------------------------ Al volver a jugar

    /** ¿Hay recuerdo de este juego (o de una de sus copias)? */
    fun has(ctx: Context, ids: List<String>) = ids.any { File(dirOf(ctx, it), "meta.json").isFile }

    /**
     * Carga el recuerdo de [ids] (el juego y sus copias) para enseñarlo. Se borra al terminar la partida (ver [end]): si
     * el juego no llega a abrirse o se cierra al empezar, se vuelve a enseñar la próxima vez.
     * Las imágenes se reducen al tamaño de [maxH] de alto para no gastar memoria de más.
     */
    fun take(ctx: Context, ids: List<String>, maxH: Int = H): Loaded? {
        val dir = ids.map { dirOf(ctx, it) }.firstOrNull { File(it, "meta.json").isFile } ?: return null
        return try {
            val meta = json.decodeFromString(Meta.serializer(), File(dir, "meta.json").readText())
            val shots = meta.shots.mapNotNull { s ->
                val f = File(dir, s.file)
                val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(f.path, o)
                var sample = 1
                while (o.outHeight / (sample * 2) >= maxH) sample *= 2
                BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })?.let { it to s.at }
            }
            val loaded = shots.takeIf { it.isNotEmpty() }?.let { Loaded(meta.title, meta.start, meta.end, it) }
            if (loaded == null) runCatching { dir.deleteRecursively() } else shown = ids to dir
            loaded
        } catch (e: Exception) {
            runCatching { dir.deleteRecursively() }
            null
        }
    }

    /** Juegos con recuerdo guardado como mucho, y cuántos días se guarda uno que no se vuelve a abrir. */
    const val MAX_GAMES = 30
    const val MAX_DAYS = 90L

    /**
     * Limpieza (al abrir Repisa, sin partida en curso): restos de una elección a medias (si Android cerró Repisa justo
     * entonces), recuerdos de hace más de [MAX_DAYS] días y, si hay más de [MAX_GAMES] juegos, los más antiguos. Así
     * nunca se acumulan aunque no vuelvas a abrir un juego.
     */
    fun cleanup(ctx: Context, now: Long = System.currentTimeMillis()) {
        if (active != null) return
        val dirs = root(ctx).listFiles().orEmpty().filter { it.isDirectory }
        dirs.filter { it.name.startsWith("_") }.forEach { runCatching { it.deleteRecursively() } }
        val kept = dirs.filter { !it.name.startsWith("_") }.map { d -> d to (File(d, "meta.json").takeIf { it.isFile }?.lastModified() ?: 0L) }
        val expired = kept.filter { (_, at) -> at == 0L || now - at > MAX_DAYS * 86_400_000L }
        expired.forEach { runCatching { it.first.deleteRecursively() } }
        kept.filter { it !in expired }.sortedByDescending { it.second }.drop(MAX_GAMES).forEach { runCatching { it.first.deleteRecursively() } }
    }

    /** Borra todos los recuerdos (al apagar la función en Ajustes). */
    fun clearAll(ctx: Context) { active = null; runCatching { root(ctx).deleteRecursively() } }

    // ------------------------------------------------------------------ Elegir las mejores

    /** Una captura para elegir: cuándo, su luminancia en [TW]×[TH] (0..1) y su saturación media. */
    class Frame(val at: Long, val lum: FloatArray, val sat: Float)

    /** Huella de una imagen: luminancia en 32×18 y saturación media. */
    fun fingerprint(b: Bitmap): Pair<FloatArray, Float> {
        val small = Bitmap.createScaledBitmap(b, TW, TH, true)
        val px = IntArray(TW * TH)
        small.getPixels(px, 0, TW, 0, 0, TW, TH)
        if (small !== b) small.recycle()
        var satSum = 0f
        val lum = FloatArray(px.size) { i ->
            val c = px[i]
            val r = (c shr 16 and 0xFF) / 255f; val g = (c shr 8 and 0xFF) / 255f; val bl = (c and 0xFF) / 255f
            val mx = maxOf(r, g, bl); val mn = minOf(r, g, bl)
            satSum += if (mx > 0f) (mx - mn) / mx else 0f
            0.299f * r + 0.587f * g + 0.114f * bl
        }
        return lum to satSum / px.size
    }

    /** Media, contraste (desviación) y detalle (cambio entre vecinos) de una huella. */
    internal fun stats(l: FloatArray): Triple<Float, Float, Float> {
        val mean = l.average().toFloat()
        val std = sqrt(l.map { (it - mean) * (it - mean) }.average()).toFloat()
        var edge = 0f; var n = 0
        for (y in 0 until TH) for (x in 0 until TW) {
            val i = y * TW + x
            if (x + 1 < TW) { edge += abs(l[i] - l[i + 1]); n++ }
            if (y + 1 < TH) { edge += abs(l[i] - l[i + TW]); n++ }
        }
        return Triple(mean, std, if (n > 0) edge / n else 0f)
    }

    /**
     * ¿Vale para el recuerdo? Ni negra, ni blanca, ni plana, ni casi toda negra (o blanca) con algo pequeño encima: así
     * se quedan fuera las pantallas de carga y los fundidos (un logo brillando sobre negro, un «Cargando…»).
     */
    internal fun usable(f: Frame): Boolean {
        val (mean, std, edge) = stats(f.lum)
        val dark = f.lum.count { it < 0.12f }.toFloat() / f.lum.size
        val bright = f.lum.count { it > 0.9f }.toFloat() / f.lum.size
        return mean in 0.07f..0.93f && std > 0.07f && edge > 0.02f && dark < 0.6f && bright < 0.6f
    }

    /** Lo bonita que es: contraste, detalle y color. */
    internal fun score(f: Frame): Float {
        val (_, std, edge) = stats(f.lum)
        return std + 3f * edge + 0.8f * f.sat
    }

    /** Diferencia entre dos huellas (0 = iguales). */
    internal fun diff(a: FloatArray, b: FloatArray): Float {
        var d = 0f
        for (i in a.indices) d += abs(a[i] - b[i])
        return d / a.size
    }

    /**
     * Parecido de forma entre dos huellas (−1..1), sin importar el brillo ni el contraste: la misma escena con un
     * destello de luz o un poco más oscura da casi 1.
     */
    internal fun likeness(a: FloatArray, b: FloatArray): Float {
        val ma = a.average().toFloat(); val mb = b.average().toFloat()
        var sab = 0f; var saa = 0f; var sbb = 0f
        for (i in a.indices) { val x = a[i] - ma; val y = b[i] - mb; sab += x * y; saa += x * x; sbb += y * y }
        if (saa <= 1e-6f || sbb <= 1e-6f) return if (diff(a, b) < 0.035f) 1f else 0f
        return sab / sqrt(saa * sbb)
    }

    /** ¿La misma escena? (o casi igual, o igual con otra luz). */
    internal fun same(a: FloatArray, b: FloatArray) = diff(a, b) < 0.035f || likeness(a, b) > 0.88f

    /**
     * Las mejores [max] capturas (índices de [frames], en orden de tiempo):
     * - fuera las que no valen (ver [usable]);
     * - las de la misma escena se juntan (aunque cambie la luz, y aunque no sean seguidas) y queda la más bonita;
     * - una escena que vuelve a salir en momentos distintos de la partida (la misma pantalla de carga entre zonas, el
     *   menú) se deja para el final: solo entra si no hay otras;
     * - repartidas por toda la partida y siempre la última («donde lo dejaste»).
     */
    fun pick(frames: List<Frame>, max: Int): List<Int> {
        if (max <= 0) return emptyList()
        val ok = frames.indices.filter { usable(frames[it]) }.sortedBy { frames[it].at }
        if (ok.isEmpty()) return emptyList()
        // Escenas: cada captura va con la primera escena a la que se parece (comparando con la más bonita de cada una).
        class Scene(val members: MutableList<Int>) { var best = members.first() }
        val scenes = mutableListOf<Scene>()
        val sceneOf = HashMap<Int, Scene>()
        for (i in ok) {
            val sc = scenes.firstOrNull { same(frames[it.best].lum, frames[i].lum) }
            if (sc == null) scenes += Scene(mutableListOf(i)).also { sceneOf[i] = it }
            else { sc.members += i; sceneOf[i] = sc; if (score(frames[i]) > score(frames[sc.best])) sc.best = i }
        }
        // ¿Vuelve a salir en otro momento? (entre sus capturas hay de otras escenas).
        fun recurrent(sc: Scene): Boolean {
            val pos = sc.members.map { ok.indexOf(it) }.sorted()
            return pos.zipWithNext().any { (a, b) -> b - a > 1 }
        }
        val last = ok.last()
        val lastScene = sceneOf.getValue(last)
        // Una por escena (la última escena, con su última captura: donde lo dejaste).
        val reps = scenes.map { sc -> if (sc === lastScene) last else sc.best }.sortedBy { frames[it].at }
        if (reps.size <= max) return reps
        // Sobran: primero fuera las escenas que se repiten (menos la última).
        val fresh = reps.filter { it == last || !recurrent(sceneOf.getValue(it)) }
        val pool = if (fresh.size >= max) fresh else fresh + reps.filter { it !in fresh }.sortedByDescending { score(frames[it]) }.take(max - fresh.size)
        val sorted = pool.sortedBy { frames[it].at }
        if (sorted.size <= max) return sorted
        // Repartidas: la última siempre; el resto, la mejor de cada tramo de la partida.
        val rest = sorted.filter { it != last }
        val buckets = max - 1
        val chosen = (0 until buckets).mapNotNull { b ->
            val from = b * rest.size / buckets
            val to = ((b + 1) * rest.size / buckets).coerceAtLeast(from + 1).coerceAtMost(rest.size)
            if (from >= rest.size) null else rest.subList(from, to).maxByOrNull { score(frames[it]) }
        }
        return (chosen + last).distinct().sortedBy { frames[it].at }
    }
}
