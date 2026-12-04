package com.repisa.app.sources

import android.content.Context
import com.repisa.app.data.Http
import com.repisa.app.data.int
import com.repisa.app.data.Settings
import com.repisa.app.data.arr
import com.repisa.app.data.get
import com.repisa.app.data.long
import com.repisa.app.data.str
import com.repisa.app.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.net.URLEncoder

/** Una carátula encontrada en algún servidor. */
data class CoverResult(val url: String, val thumb: String, val source: String, val label: String)

/**
 * Buscador de carátulas, como el de Cocoon. Consulta varios servidores:
 *  - libretro-thumbnails: escaneos de cajas reales de consolas (sin cuenta). Se descarga la lista de
 *    nombres de cada sistema y se busca por parecido, así no hace falta que el ROM se llame exactamente igual.
 *  - Tienda de Steam: carátula vertical oficial de la versión de PC, si existe (sin cuenta).
 *  - SteamGridDB: miles de carátulas de cualquier plataforma (necesita una clave gratuita).
 */
class CoverSearch(private val context: Context, private val settings: Settings) {

    val gameTdb = GameTdb(context)

    // ------------------------------------------------------------------ Búsqueda manual

    /** Resultado de una búsqueda: carátulas y servidores que no respondieron. */
    data class Outcome(val results: List<CoverResult>, val failed: List<String>)

    suspend fun search(game: Game, query: String): Outcome = coroutineScope {
        val q = query.trim().ifEmpty { game.title }
        val failed = java.util.Collections.synchronizedList(mutableListOf<String>())
        suspend fun safe(name: String, block: suspend () -> List<CoverResult>) =
            try { block() } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { failed += name; emptyList() }
        val jobs = listOf(
            async { safe("GameTDB") { gameTdbResults(game, q, 8) } + safe("libretro") { libretro(game, q, 12) } },
            async { safe("SteamGridDB") { steamGridDb(q, 12) } },
            async { safe("Steam") { steamStore(q, 6) } },
            async { safe("Wikipedia") { wikipedia(game, q, 4) } },
        )
        // libretro primero si es un juego de consola; en PC, Steam/SteamGridDB primero. Wikipedia al final.
        // Juegos de Android: también el arte de su ficha de Google Play (el banner y el icono) y el icono de la consola.
        val play = if (game.consoleId == "android") safe("Google Play") {
            val pkg = AndroidGames.pkgOf(game.id)
            val art = playArt(pkg)
            listOfNotNull(art?.banner, art?.icon, appIconFile(pkg)).map { CoverResult(it, it, if ("/$APP_ICONS/" in it) "Android" else "Google Play", game.title) }
        } else emptyList()
        val (lr, sg, st, wp) = jobs.awaitAll()
        Outcome((if (game.consoleId == "pc" || game.consoleId == "android") sg + st + lr else lr + sg + st) + wp + play, failed.toList())
    }

    val hasSteamGridDb get() = settings.steamGridDbKey != null

    // ------------------------------------------------------------------ Búsqueda automática

    /** Mejor carátula para un juego sin intervención del usuario, o null. Solo acepta coincidencias claras. */
    suspend fun auto(game: Game): String? {
        if (game.consoleId == "android") return autoAndroid(game)
        // Nintendo (Switch, 3DS, DS, Wii, GameCube, Wii U): GameTDB, sin clave y por id exacto.
        if (gameTdb.supports(game.consoleId)) {
            for (name in listOfNotNull(game.title, game.romName).distinct()) {
                val best = runCatching { gameTdb.find(game.consoleId, name, 1, minScore = 0.72) }.getOrNull()?.firstOrNull()
                if (best != null) runCatching { gameTdb.coverUrl(game.consoleId, best.first) }.getOrNull()?.let { return it }
            }
        }
        if (game.consoleId != "pc") {
            runCatching { libretro(game, game.romName ?: game.title, 1, minScore = 0.72) }.getOrNull()
                ?.firstOrNull()?.let { return it.url }
        }
        val title = EmulatorSource.cleanTitle(game.title)
        runCatching { steamGridDb(title, 1, minSim = 0.8) }.getOrNull()?.firstOrNull()?.let { return it.url }
        runCatching { steamStore(title, 1, minSim = 0.85) }.getOrNull()?.firstOrNull()?.let { return it.url }
        // Último recurso (juegos muy nuevos, como los de Switch 2): la carátula del artículo de Wikipedia.
        runCatching { wikipedia(game, title, 1, minSim = 0.85) }.getOrNull()?.firstOrNull()?.let { return it.url }
        return null
    }

    // ------------------------------------------------------------------ Juegos de Android

    /**
     * Carátula de un juego de Android. Primero se lee su ficha de Google Play (por el paquete, así que es exacta): da el
     * nombre oficial («DRAGON BALL Z DOKKAN BATTLE» aunque en la consola se llame «DB Dokkan»), su banner y su icono.
     * Con ese nombre (y el de la consola) se busca la carátula de caja en SteamGridDB y Steam (Genshin, Zenless...);
     * si no hay, el banner oficial de Google Play (arte del juego con su logo, centrado para poder recortarse); si
     * tampoco, Wikipedia, el icono de Google Play y, sin internet, el icono de la app instalada.
     */
    private suspend fun autoAndroid(game: Game): String? {
        val pkg = AndroidGames.pkgOf(game.id)
        val art = runCatching { playArt(pkg) }.getOrNull()
        val names = listOfNotNull(art?.title, game.title).map { EmulatorSource.cleanTitle(it) }
            .filter { it.isNotBlank() }.distinctBy { norm(it) }
        for (n in names) {
            runCatching { steamGridDb(n, 1, minSim = 0.8) }.getOrNull()?.firstOrNull()?.let { return it.url }
            runCatching { steamStore(n, 1, minSim = 0.85) }.getOrNull()?.firstOrNull()?.let { return it.url }
        }
        art?.banner?.let { return it }
        for (n in names) runCatching { wikipedia(game, n, 1, minSim = 0.85) }.getOrNull()?.firstOrNull()?.let { return it.url }
        art?.icon?.let { return it }
        return appIconFile(pkg)
    }

    /** Lo que se saca de la ficha de Google Play: nombre oficial, banner (1024×500) e icono (512 px). */
    data class PlayArt(val title: String?, val banner: String?, val icon: String?)

    /** La ficha de Google Play del paquete [pkg], o null si no está en Google Play. */
    suspend fun playArt(pkg: String): PlayArt? = withContext(kotlinx.coroutines.Dispatchers.IO) {
        val url = "https://play.google.com/store/apps/details".toHttpUrl().newBuilder()
            .addQueryParameter("id", pkg).addQueryParameter("hl", "en").build()
        val html = Http.client.newCall(okhttp3.Request.Builder().url(url).header("User-Agent", "Mozilla/5.0 (Linux; Android 13)").build())
            .execute().use { r -> if (!r.isSuccessful) return@withContext null; r.body?.string() } ?: return@withContext null
        playArtFrom(html).takeIf { it.icon != null || it.banner != null }
    }

    /** El icono que guarda la consola para la app (para cuando no hay internet ni ficha en Google Play). */
    suspend fun appIconFile(pkg: String): String? = withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching {
        val d = context.packageManager.getApplicationIcon(pkg)
        val dir = java.io.File(context.filesDir, APP_ICONS).apply { mkdirs() }
        val f = java.io.File(dir, pkg.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".png")
        // Ya guardado (y la app no se ha actualizado desde entonces): no se vuelve a dibujar.
        val updated = runCatching { context.packageManager.getPackageInfo(pkg, 0).lastUpdateTime }.getOrDefault(Long.MAX_VALUE)
        if (f.length() > 0 && f.lastModified() >= updated) return@runCatching "file://" + f.absolutePath
        val b = android.graphics.Bitmap.createBitmap(512, 512, android.graphics.Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, 512, 512); d.draw(android.graphics.Canvas(b))
        f.outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        b.recycle()
        "file://" + f.absolutePath
    }.getOrNull() }

    // ------------------------------------------------------------------ Wikipedia
    /**
     * Carátula del artículo del juego en Wikipedia (en inglés), que casi siempre es la portada de la caja.
     * Si hay varios artículos con el mismo nombre («Ocarina of Time» de 1998 y el de 2026), se prefiere el del año
     * más cercano al de la consola del juego.
     */
    private suspend fun wikipedia(game: Game, query: String, limit: Int, minSim: Double = 0.6): List<CoverResult> {
        val url = "https://en.wikipedia.org/w/api.php".toHttpUrl().newBuilder()
            .addQueryParameter("action", "query").addQueryParameter("generator", "search")
            .addQueryParameter("gsrsearch", "$query video game").addQueryParameter("gsrlimit", "8")
            .addQueryParameter("prop", "pageimages").addQueryParameter("piprop", "original")
            .addQueryParameter("pilicense", "any").addQueryParameter("format", "json").build()
        val pages = Http.getJson(okhttp3.Request.Builder().url(url).header("User-Agent", "Repisa (Android; app de biblioteca de juegos)").build())["query"]["pages"]
            as? kotlinx.serialization.json.JsonObject ?: return emptyList()
        val wanted = tokens(query)
        val consoleYear = game.console.year
        return pages.values.mapNotNull { p ->
            val title = p["title"].str ?: return@mapNotNull null
            val img = p["original"]["source"].str?.substringBefore('?') ?: return@mapNotNull null
            if (!img.lowercase().let { it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") || it.endsWith(".webp") }) return@mapNotNull null
            val sim = similarity(wanted, tokens(title))
            if (sim < minSim) return@mapNotNull null
            val year = Regex("""\((\d{4})[^)]*\)""").find(title)?.groupValues?.get(1)?.toIntOrNull()
            val bonus = when { year == null -> 0.0; year >= consoleYear -> 0.05; else -> -0.05 }
            Triple(CoverResult(img, img, "Wikipedia", title), sim + bonus, p["index"].int ?: 99)
        }.sortedWith(compareByDescending<Triple<CoverResult, Double, Int>> { it.second }.thenBy { it.third })
            .take(limit).map { it.first }
    }

    // ------------------------------------------------------------------ GameTDB

    private suspend fun gameTdbResults(game: Game, query: String, limit: Int): List<CoverResult> {
        if (!gameTdb.supports(game.consoleId)) return emptyList()
        return coroutineScope {
            gameTdb.find(game.consoleId, query, limit, minScore = 0.35).map { (e, _) ->
                async {
                    gameTdb.coverUrl(game.consoleId, e)?.let { CoverResult(it, it, "GameTDB", "${e.title} (${e.region})") }
                }
            }.awaitAll().filterNotNull()
        }
    }

    // ------------------------------------------------------------------ libretro-thumbnails

    /** Si la API de GitHub falla (p. ej. límite de 60 peticiones/hora), no reintentar durante un rato. */
    @Volatile private var githubBlockedUntil = 0L

    private val listMutex = Mutex()

    /** Nombres de todas las carátulas de un sistema (lista cacheada 14 días). */
    private suspend fun libretroNames(repo: String): List<String> = listMutex.withLock {
        withContext(Dispatchers.IO) {
            val cache = File(context.cacheDir, "libretro/$repo.txt")
            if (cache.exists() && System.currentTimeMillis() - cache.lastModified() < 14L * 86_400_000) {
                return@withContext cache.readLines()
            }
            if (System.currentTimeMillis() < githubBlockedUntil) {
                return@withContext if (cache.exists()) cache.readLines() else emptyList()
            }
            try {
                runCatching { fetchLibretroNames(repo, cache) }.getOrNull()?.takeIf { it.isNotEmpty() }
                    ?: fetchLibretroListing(repo.replace('_', ' '), cache)
            } catch (e: Exception) {
                githubBlockedUntil = System.currentTimeMillis() + 20 * 60_000L
                if (cache.exists()) cache.readLines() else throw e
            }
        }
    }

    /** Respaldo: listado HTML del servidor de libretro (no tiene límite de peticiones). */
    private suspend fun fetchLibretroListing(system: String, cache: File): List<String> = withContext(Dispatchers.IO) {
        val url = "https://thumbnails.libretro.com/${enc(system)}/Named_Boxarts/"
        val html = Http.client.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) error("libretro ${r.code}"); r.body?.string().orEmpty()
        }
        val names = Regex("""href="([^"?/][^"]*?)\.png"""").findAll(html)
            .map { java.net.URLDecoder.decode(it.groupValues[1], "UTF-8") }.toList()
        if (names.isEmpty()) error("listado vacío")
        cache.parentFile?.mkdirs()
        cache.writeText(names.joinToString("\n"))
        names
    }

    /** 1) árbol raíz del repositorio para encontrar Named_Boxarts; 2) su contenido (sin recursión, cabe entero). */
    private suspend fun fetchLibretroNames(repo: String, cache: File): List<String> {
        val api = "https://api.github.com/repos/libretro-thumbnails/$repo/git/trees"
        fun req(url: String) = Request.Builder().url(url).header("Accept", "application/vnd.github+json").build()
        val sha = Http.getJson(req("$api/master"))["tree"].arr
            .firstOrNull { it["path"].str == "Named_Boxarts" }?.get("sha").str ?: return emptyList()
        val names = Http.getJson(req("$api/$sha"))["tree"].arr
            .mapNotNull { it["path"].str?.takeIf { p -> p.endsWith(".png") }?.removeSuffix(".png") }
        cache.parentFile?.mkdirs()
        cache.writeText(names.joinToString("\n"))
        return names
    }

    private suspend fun libretro(game: Game, query: String, limit: Int, minScore: Double = 0.35): List<CoverResult> {
        val system = game.console.libretro ?: return emptyList()
        val repo = system.replace(' ', '_')
        val names = libretroNames(repo)
        val wanted = tokens(query)
        if (wanted.isEmpty()) return emptyList()
        return names.asSequence()
            .map { it to similarity(wanted, tokens(it)) + regionBonus(it) }
            .filter { it.second >= minScore }
            .sortedByDescending { it.second }
            .take(limit)
            .map { (name, _) ->
                val url = "https://raw.githubusercontent.com/libretro-thumbnails/$repo/master/Named_Boxarts/${enc(name)}.png"
                CoverResult(url, url, "libretro", name)
            }.toList()
    }

    // ------------------------------------------------------------------ SteamGridDB

    /** Parecido entre lo buscado y un nombre devuelto por un servidor (para filtrar en la búsqueda automática). */
    private fun close(query: String, name: String, minSim: Double) =
        minSim <= 0.0 || similarity(tokens(query), tokens(name)) >= minSim

    private suspend fun steamGridDb(query: String, limit: Int, minSim: Double = 0.0): List<CoverResult> {
        val key = settings.steamGridDbKey ?: return emptyList()
        fun req(url: String) = Request.Builder().url(url).header("Authorization", "Bearer $key").build()
        val base = "https://www.steamgriddb.com/api/v2"
        val games = Http.getJson(req("$base/search/autocomplete/${enc(query)}"))["data"].arr
            .filter { close(query, it["name"].str.orEmpty(), minSim) }
            .sortedByDescending { if (minSim > 0) similarity(tokens(query), tokens(it["name"].str.orEmpty())) else 0.0 }
            .take(3)
        return games.flatMap { g ->
            val id = g["id"].long ?: return@flatMap emptyList()
            Http.getJson(req("$base/grids/game/$id?dimensions=600x900,342x482,660x930&types=static&nsfw=false&humor=false"))["data"]
                .arr.mapNotNull { grid ->
                    val url = grid["url"].str ?: return@mapNotNull null
                    CoverResult(url, grid["thumb"].str ?: url, "SteamGridDB", g["name"].str.orEmpty())
                }
        }.take(limit)
    }

    // ------------------------------------------------------------------ Tienda de Steam

    private suspend fun steamStore(query: String, limit: Int, minSim: Double = 0.0): List<CoverResult> {
        val url = "https://store.steampowered.com/api/storesearch/".toHttpUrl().newBuilder()
            .addQueryParameter("term", query).addQueryParameter("l", "spanish").addQueryParameter("cc", "ES").build()
        val items = Http.getJson(url.toString())["items"].arr
            .filter { close(query, it["name"].str.orEmpty(), minSim) }
            .take(limit)
        if (items.isEmpty()) return emptyList()
        val ids = items.mapNotNull { it["id"].long }
        val covers = SteamSource.libraryCovers(ids)
        return items.mapNotNull { item ->
            val id = item["id"].long ?: return@mapNotNull null
            val cover = covers[id] ?: return@mapNotNull null
            CoverResult(cover, cover, "Steam", item["name"].str.orEmpty())
        }
    }

    // ------------------------------------------------------------------ Parecido de nombres

    companion object {
        private val tagRegex = Regex("""[(\[][^)\]]*[)\]]""")
        private val stop = setOf("the", "a", "an", "of", "el", "la", "los", "las", "de", "del")

        private val reAccents = Regex("""\p{Mn}+""")
        private val reNonWord = Regex("""[^\p{L}\p{N}]+""")

        fun norm(s: String): String = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replace(reAccents, "") // sin acentos: Pokémon = Pokemon
            .lowercase()
            .replace(tagRegex, " ")
            .replace("&", " and ")
            .replace(reNonWord, " ")
            .trim()

        /** Palabras clave del título (sin números de lista, versiones, regiones ni relleno). */
        fun tokens(s: String): Set<String> = norm(EmulatorSource.cleanTitle(s)).split(' ')
            .filter { it.isNotEmpty() && it !in stop }
            .map { romanToArabic(it) }.toSet()

        private fun romanToArabic(t: String): String = when (t) {
            "ii" -> "2"; "iii" -> "3"; "iv" -> "4"; "v" -> "5"; "vi" -> "6"; "vii" -> "7"; "viii" -> "8"
            "ix" -> "9"; "x" -> "10"; "xi" -> "11"; "xii" -> "12"; else -> t
        }

        /**
         * Parecido entre el nombre buscado [a] y un candidato [b], de 0 a 1. Mezcla:
         *  - cuántas palabras comparten (Dice), y
         *  - si todas las palabras del candidato aparecen en el nombre buscado (así "Bravely Default 2 eShop Update"
         *    encuentra "Bravely Default II").
         * Penaliza números distintos (Final Fantasy VII ≠ VIII, Kingdom Hearts 358-2 ≠ Kingdom Hearts 2).
         */
        fun similarity(a: Set<String>, b: Set<String>): Double {
            if (a.isEmpty() || b.isEmpty()) return 0.0
            val inter = a.intersect(b).size
            val dice = 2.0 * inter / (a.size + b.size)
            val coverage = inter.toDouble() / b.size
            val queryCoverage = inter.toDouble() / a.size
            // También vale que todo lo buscado esté en el candidato aunque este tenga palabras de más
            // ("Dragon Ball Z Kakarot" → "Dragon Ball Z: Kakarot + A New Power Awakens Set").
            var score = maxOf(0.5 * dice + 0.5 * coverage, 0.5 * dice + 0.5 * queryCoverage - 0.1)
            val numsA = a.filter { it.all(Char::isDigit) }.toSet()
            val numsB = b.filter { it.all(Char::isDigit) }.toSet()
            if (numsA != numsB) score -= 0.3
            return score
        }

        /** Preferir la versión occidental de la caja. */
        fun regionBonus(name: String): Double = when {
            "(USA" in name || "(Europe" in name || "(World" in name -> 0.02
            "(Spain" in name -> 0.03
            else -> 0.0
        }

        private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
    }
}

/** Carpeta (dentro de Repisa) con los iconos de las apps usados como carátula. */
const val APP_ICONS = "app_icons"

/** ¿La carátula es el banner de Google Play de un juego de Android (apaisado: se recorta por el centro en la caja)? */
fun isPlayBanner(url: String?): Boolean = url != null && url.contains("play-lh.googleusercontent.com") && url.endsWith(PLAY_BANNER)

/** ¿La carátula es el icono de una app (de Google Play o de la consola) y no una carátula de verdad? */
fun isAppIcon(url: String?): Boolean = url != null &&
    ((url.contains("play-lh.googleusercontent.com") && !url.endsWith(PLAY_BANNER)) || url.contains("/$APP_ICONS/"))

private const val PLAY_BANNER = "=w1024-h500"
private val reOgImage = Regex("""<meta property="og:image" content="https://play-lh\.googleusercontent\.com/([A-Za-z0-9_-]+)""")
private val reOgTitle = Regex("""<meta property="og:title" content="([^"]+)"""")
private val reBanner = Regex("""\[(?:500,1024|1024,500)\],\[null,null,"(https://play-lh\.googleusercontent\.com/[A-Za-z0-9_-]+)"""")

/**
 * Nombre, banner e icono de una ficha de Google Play. El banner va en los datos de la página justo detrás del icono del
 * propio juego (con su tamaño, 1024×500); se busca solo ahí, sin otra imagen por medio, para no coger nunca el de un
 * juego de «similares».
 */
internal fun playArtFrom(html: String): CoverSearch.PlayArt {
    val iconId = reOgImage.find(html)?.groupValues?.get(1)
    val title = reOgTitle.find(html)?.groupValues?.get(1)
        ?.replace("&amp;", "&")?.replace("&#39;", "'")?.replace("&quot;", "\"")
        ?.substringBeforeLast(" - Apps on Google Play")?.trim()?.ifBlank { null }
    var banner: String? = null
    if (iconId != null) {
        var from = 0
        while (banner == null) {
            val i = html.indexOf("$iconId\"", from).takeIf { it >= 0 } ?: break
            val window = html.substring(i + iconId.length, minOf(html.length, i + iconId.length + 400))
            reBanner.find(window)?.let { m -> if ("play-lh" !in window.substring(0, m.range.first)) banner = m.groupValues[1] + PLAY_BANNER }
            from = i + 1
        }
    }
    return CoverSearch.PlayArt(title, banner, iconId?.let { "https://play-lh.googleusercontent.com/$it=s512" })
}
