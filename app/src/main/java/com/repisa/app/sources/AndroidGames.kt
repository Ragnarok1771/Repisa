package com.repisa.app.sources

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.repisa.app.model.Game
import com.repisa.app.model.Source

/**
 * Juegos de Android instalados en la consola: los que se declaran como juego (Genshin Impact, Honkai, Zenless...)
 * entran solos, y los demás (los ports de Recompa, por ejemplo, que no lo declaran) los marcas tú en Ajustes → Juegos
 * de Android. También vale para los que están solo en el cajón de aplicaciones y no en el escritorio.
 *
 * Sus horas salen de «Acceso a datos de uso» de Android (el mismo permiso del tiempo de juego): cuentan aunque los
 * abras desde el escritorio, Recompa o cualquier otro sitio, no solo desde Repisa.
 */
object AndroidGames {
    /** Una app que se puede abrir. [declaredGame]: ella misma dice que es un juego. */
    data class App(val pkg: String, val label: String, val declaredGame: Boolean, val system: Boolean)

    /** Apps que nunca son «juegos de Android» aunque se puedan abrir: emuladores, lanzadores, tiendas, Repisa... */
    private val NEVER = setOf("app.gamenative", "app.nativerunner", "com.valvesoftware.android.steam.community",
        "org.es_de.frontend", "com.retroarch", "com.retroarch.aarch64", "com.retroarch.ra32", "com.android.vending",
        "com.epicgames.portal", "com.android.settings", "com.google.android.apps.photos")

    /** Todas las apps que se pueden abrir (escritorio o cajón de aplicaciones), sin Repisa ni emuladores conocidos. */
    fun launchable(context: Context): List<App> {
        val pm = context.packageManager
        val emulators = com.repisa.app.launch.Emulators.all.flatMap { it.packages }.toSet()
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { r -> r.activityInfo?.applicationInfo?.let { ai -> ai to r.loadLabel(pm).toString() } }
            .distinctBy { it.first.packageName }
            .filter { (ai, _) -> ai.packageName != context.packageName && ai.packageName !in NEVER && ai.packageName !in emulators }
            .map { (ai, label) ->
                @Suppress("DEPRECATION")
                val game = ai.category == ApplicationInfo.CATEGORY_GAME || (ai.flags and ApplicationInfo.FLAG_IS_GAME) != 0
                val system = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 && (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                App(ai.packageName, label.ifBlank { ai.packageName }, game, system)
            }
            .sortedBy { it.label.lowercase() }
    }

    /**
     * ¿Es un juego para Repisa? Lo que marcaste tú manda; si no, el que se declara como juego (y no es de sistema).
     */
    fun isGame(app: App, added: Set<String>, removed: Set<String>): Boolean = when {
        app.pkg in removed -> false
        app.pkg in added -> true
        else -> app.declaredGame && !app.system
    }

    /** Minutos totales y último uso de cada paquete según Android (de lo que guarda: hasta unos dos años). */
    fun usage(context: Context, packages: Set<String>, now: Long = System.currentTimeMillis()): Map<String, Pair<Int, Long?>> {
        if (packages.isEmpty() || !com.repisa.app.launch.UsageTracker(context).hasPermission()) return emptyMap()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val stats = runCatching { usm.queryAndAggregateUsageStats(0L, now) }.getOrNull().orEmpty()
        return packages.associateWith { p ->
            val s = stats[p]
            ((s?.totalTimeInForeground ?: 0L) / 60_000L).toInt() to s?.lastTimeUsed?.takeIf { it > 0 }
        }
    }

    /** Juegos de la biblioteca a partir de las apps marcadas como juego. */
    fun games(context: Context, added: Set<String>, removed: Set<String>): List<Game> {
        val apps = launchable(context).filter { isGame(it, added, removed) }
        val use = usage(context, apps.map { it.pkg }.toSet())
        return apps.map { a ->
            val (min, last) = use[a.pkg] ?: (0 to null)
            Game(id = idOf(a.pkg), source = Source.ANDROID, title = a.label, consoleId = "android",
                playtimeMinutes = min, lastPlayed = last)
        }
    }

    /** Carátulas de caja de tu biblioteca (Epic, Steam, emuladores...) con las palabras de su título, para [coverFromLibrary]. */
    class LibraryCovers(val entries: List<Pair<Set<String>, String>>)

    fun libraryCovers(library: List<Game>) = LibraryCovers(library.mapNotNull { g ->
        val url = g.coverUrl
        if (g.source == Source.ANDROID || url == null || isAppIcon(url) || isPlayBanner(url)) null
        else CoverSearch.tokens(g.title).takeIf { it.isNotEmpty() }?.let { it to url }
    })

    /**
     * Carátula del mismo juego en otra tienda de tu biblioteca (Genshin Impact de Epic, por ejemplo): la carátula de caja
     * vertical de Epic o Steam queda mejor que el banner o el icono de Google Play. null si no está.
     */
    fun coverFromLibrary(game: Game, covers: LibraryCovers): String? {
        val want = CoverSearch.tokens(game.title)
        if (want.isEmpty()) return null
        return covers.entries.asSequence()
            .map { (tokens, url) -> url to CoverSearch.similarity(want, tokens) }
            .filter { it.second >= 0.9 }
            .maxByOrNull { it.second }?.first
    }

    fun idOf(pkg: String) = "android:$pkg"
    fun pkgOf(id: String) = id.removePrefix("android:")

    // ------------------------------------------------------------------ Partidas exactas (para el calendario)

    /**
     * Un cambio de pantalla de una app (lo que Android anota). [type]: 1 entra, 2 sale, 0 se apaga la pantalla.
     * [cls]: la pantalla (actividad) de la app que entra o sale.
     */
    data class Event(val pkg: String?, val time: Long, val type: Int, val cls: String? = null)

    /** Una partida: un tramo continuo con el juego en pantalla. */
    data class Play(val pkg: String, val start: Long, val end: Long) { val minutes get() = ((end - start + 30_000) / 60_000).toInt() }

    /**
     * Partidas a partir de los eventos de Android: cada vez que el juego entra en pantalla hasta que sale (o se apaga la
     * pantalla). Dos tramos separados por menos de 2 minutos (salir un momento al menú) son la misma partida; las de
     * menos de un minuto no cuentan (abrir y cerrar).
     */
    fun plays(events: List<Event>, packages: Set<String>, end: Long): List<Play> {
        val open = HashMap<String, Long>()
        // Pantallas del juego abiertas ahora: muchos juegos pasan de la de carga a la principal, y Android anota que la
        // de carga «sale» cuando la principal ya entró; la partida sigue hasta que sale la última.
        val screens = HashMap<String, MutableSet<String>>()
        val raw = mutableListOf<Play>()
        for (e in events.sortedBy { it.time }) {
            val cls = e.cls ?: ""
            when (e.type) {
                1 -> if (e.pkg in packages) {
                    open.putIfAbsent(e.pkg!!, e.time)
                    screens.getOrPut(e.pkg) { HashSet() } += cls
                }
                2 -> e.pkg?.let { p ->
                    val set = screens[p] ?: return@let
                    if (!set.remove(cls) || set.isNotEmpty()) return@let
                    screens.remove(p)
                    open.remove(p)?.let { raw += Play(p, it, e.time) }
                }
                0 -> { open.forEach { (p, t) -> raw += Play(p, t, e.time) }; open.clear(); screens.clear() }
            }
        }
        open.forEach { (p, t) -> raw += Play(p, t, end) }
        return raw.groupBy { it.pkg }.flatMap { (_, list) ->
            val merged = mutableListOf<Play>()
            for (pl in list.sortedBy { it.start }) {
                val last = merged.lastOrNull()
                if (last != null && pl.start - last.end < 120_000L) merged[merged.lastIndex] = last.copy(end = maxOf(last.end, pl.end))
                else merged += pl
            }
            merged
        }.filter { it.end - it.start >= 60_000L }.sortedBy { it.start }
    }

    /** Las partidas de [packages] entre [start] y [end] según Android (guarda el detalle de unos pocos días). */
    fun recentPlays(context: Context, packages: Set<String>, start: Long, end: Long = System.currentTimeMillis()): List<Play> {
        if (packages.isEmpty() || !com.repisa.app.launch.UsageTracker(context).hasPermission()) return emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val ev = runCatching { usm.queryEvents(start, end) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<Event>()
        val e = UsageEvents.Event()
        while (ev.hasNextEvent()) {
            ev.getNextEvent(e)
            val type = when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> 1
                UsageEvents.Event.ACTIVITY_PAUSED, UsageEvents.Event.ACTIVITY_STOPPED -> 2
                UsageEvents.Event.SCREEN_NON_INTERACTIVE, UsageEvents.Event.KEYGUARD_SHOWN -> 0
                else -> continue
            }
            if (type != 0 && e.packageName !in packages) continue
            list += Event(e.packageName, e.timeStamp, type, e.className)
        }
        return plays(list, packages, end)
    }
}
