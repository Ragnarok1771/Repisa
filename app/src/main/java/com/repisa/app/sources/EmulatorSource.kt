package com.repisa.app.sources

import android.content.Context
import android.net.Uri
import com.repisa.app.R
import com.repisa.app.data.Http
import com.repisa.app.i18n.L10n
import com.repisa.app.data.SafTree
import com.repisa.app.data.Settings
import com.repisa.app.data.arr
import com.repisa.app.data.get
import com.repisa.app.data.str
import com.repisa.app.model.Console
import com.repisa.app.model.Consoles
import com.repisa.app.model.Game
import com.repisa.app.model.Genres
import com.repisa.app.model.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Juegos de emuladores. Combina tres orígenes:
 *  - Carpetas de ROMs organizadas por sistema (snes/, psx/, ps2/... como ES-DE o RetroArch).
 *  - Datos de ES-DE: gamelist.xml (género, estudio, año, descripción) y portadas descargadas.
 *  - RetroArch: playlists (.lpl) y registros de tiempo de juego (.lrtl).
 */
class EmulatorSource(private val context: Context, private val settings: Settings) {
    /**
     * false si alguna carpeta (ROMs, RetroArch, ES-DE, Cocoon) no se pudo leer entera: entonces la sincronización
     * no quita de la repisa los juegos que no han salido (no se han borrado: simplemente no se pudieron ver).
     */
    var complete = true
        private set

    private data class Runtime(val minutes: Int, val lastPlayed: Long?)

    suspend fun fetchGames(onProgress: (String) -> Unit): List<Game> = withContext(Dispatchers.IO) {
        val games = LinkedHashMap<String, Game>()
        fun add(g: Game) { games[g.id] = games[g.id]?.let { mergeEmu(it, g) } ?: g }

        steamShortcuts.clear()
        var scannedAll = true
        settings.romFolders.forEach { uri ->
            onProgress(L10n.s(R.string.status_scanning_roms, SafTree.displayName(context, uri)))
            val tree = SafTree(context, Uri.parse(uri))
            runCatching { scanRomFolder(tree) }.onFailure { scannedAll = false }.getOrDefault(emptyList()).forEach(::add)
            if (tree.failed) scannedAll = false
        }
        // PS3: los juegos instalados desde PKG en ARMSX3 (no tienen archivo en tus carpetas). Solo los que no salieron ya
        // en las carpetas con el mismo código, para no repetirlos.
        Ps3.ARMSX3.firstOrNull { runCatching { context.packageManager.getPackageInfo(it, 0) }.isSuccess }?.let { pkg ->
            val (share, titles) = Ps3.installedTitles(context, pkg)
            settings.armsx3Share = share.name
            // Con el ajuste apagado (o una versión sin él) se usa la última lista que compartió: no se quita nada.
            val list = if (share == Ps3.Share.OK) titles.filter(Ps3::isGame).also { settings.armsx3Titles = Ps3.encode(it) }
                else Ps3.decode(settings.armsx3Titles)
            val known = games.values.mapNotNullTo(HashSet()) { it.titleId }
            list.filter { it.titleId !in known }.forEach { t ->
                // Por su código: dos versiones con el mismo título (europea y americana) son dos juegos con sus datos.
                val name = t.title ?: t.titleId
                add(Game("emu:ps3:${t.titleId.lowercase()}", Source.EMULATOR, name, "ps3", romName = name, titleId = t.titleId))
            }
        } ?: run { settings.armsx3Share = null }

        // Juegos de Steam instalados (accesos directos de Steam Shortcut Generator): se abren con GameNative.
        if (settings.romFolders.isNotEmpty() && scannedAll) settings.steamInstalledIds = steamShortcuts.toSet()
        if (!scannedAll) complete = false

        val raTree = settings.retroarchFolder?.let { SafTree(context, Uri.parse(it)) }
        if (raTree != null) {
            onProgress(L10n.s(R.string.status_ra_playlists))
            runCatching { readPlaylists(raTree) }.onFailure { complete = false }.getOrDefault(emptyList()).forEach(::add)
            if (raTree.failed) complete = false
        }

        // ES-DE y Cocoon (o cualquier frontend): gamelist.xml y copias de seguridad.
        val entries = mutableListOf<FrontendEntry>()
        var report = FrontendReport()
        val diag = StringBuilder("Repisa ${com.repisa.app.BuildConfig.VERSION_NAME} · diagnóstico de ES-DE / Cocoon\n")
        listOfNotNull(settings.esdeFolder?.let { it to "ES-DE" }, settings.cocoonFolder?.let { it to "Cocoon" }).forEach { (uri, name) ->
            onProgress(L10n.s(R.string.status_reading, name))
            diag.append("\n== ").append(name).append(" ==\n")
            val frontTree = SafTree(context, Uri.parse(uri))
            val reader = FrontendReader(context, frontTree)
            runCatching { reader.read() }.also { r -> if (r.isFailure || frontTree.failed) complete = false }.also { r -> diag.append(reader.diag); r.exceptionOrNull()?.let { diag.append("ERROR: ").append(it).append('\n') } }
                .getOrNull()?.let { (found, r) ->
                entries += found
                report = report.copy(lists = report.lists + r.lists, systems = report.systems + r.systems,
                    entries = report.entries + r.entries, withGenre = report.withGenre + r.withGenre,
                    withTime = report.withTime + r.withTime, backupFiles = report.backupFiles + r.backupFiles,
                    backupWithTime = report.backupWithTime + r.backupWithTime)
            }
        }
        val index = FrontendIndex(entries)

        val runtimes = raTree?.let {
            onProgress(L10n.s(R.string.status_ra_time))
            runCatching { readRuntimeLogs(it) }.getOrNull()
        } ?: emptyMap()

        val result = games.values.map { g ->
            var out = g
            val key = romKey(g.romName ?: g.title)
            index.find(g.consoleId, key, g.title)?.let { m ->
                report.matched++
                if ((m.playMinutes ?: 0) > 0) report.matchedWithTime++
                out = applyMeta(out, m)
            }
            // Si varias fuentes registran el mismo juego (RetroArch y el frontend), se toma la mayor
            // para no contar dos veces las mismas partidas.
            runtimes[key]?.let { r ->
                out = out.copy(
                    playtimeMinutes = maxOf(out.playtimeMinutes, r.minutes),
                    lastPlayed = listOfNotNull(r.lastPlayed, out.lastPlayed).maxOrNull(),
                )
            }
            out
        }.toMutableList()

        // Juegos que el frontend conoce pero que no salieron en las carpetas escaneadas. Solo si Repisa no tiene
        // ninguna carpeta de ROMs ni RetroArch (el frontend es tu única lista): si tienes carpetas, mandan ellas, y lo
        // que Cocoon tenga de más (juegos de PC/Steam, DLC, packs, entradas viejas) no aparece como juego de emulador.
        // Los juegos de PC nunca se añaden desde aquí: vienen de Steam y Epic.
        val frontendIsTheList = settings.romFolders.isEmpty() && settings.retroarchFolder == null
        val skipped = mutableListOf<String>()
        val ids = result.mapTo(HashSet()) { it.id }
        index.unused().forEach { (consoleId, fileKey, m) ->
            val key = fileKey ?: romKey(m.name ?: return@forEach)
            val title = m.name ?: cleanTitle(key)
            if (!frontendIsTheList || consoleId in setOf("pc", "dos", "other") || isAddOn(title)) {
                skipped += "$consoleId:$title [$key]"; return@forEach
            }
            val id = "emu:$consoleId:$key"
            if (ids.add(id)) result += applyMeta(Game(id, Source.EMULATOR, title, consoleId, romName = key), m)
        }
        if (skipped.isNotEmpty()) diag.append("\nEn el frontend pero no en tus carpetas (no se añaden, ").append(skipped.size)
            .append("): ").append(skipped.take(40).joinToString()).append('\n')
        if (settings.esdeFolder != null || settings.cocoonFolder != null) {
            settings.frontendReport = report.encode()
            diag.append("\nEmparejados con la biblioteca: ").append(report.matched).append(" (con tiempo: ").append(report.matchedWithTime).append(")\n")
            diag.append("Juegos de la biblioteca (emuladores, primeros 15): ")
                .append(result.take(15).joinToString { "${it.consoleId}:${it.romName ?: it.title}" }).append('\n')
            runCatching { java.io.File(context.cacheDir, DIAG_FILE).writeText(diag.toString().take(60_000)) }
        }
        result
    }

    private fun applyMeta(g: Game, m: FrontendMeta) = g.copy(
        title = m.name?.takeIf { it.isNotBlank() } ?: g.title,
        genres = Genres.normalize(m.genre?.split(Regex("""\s*[,/;]\s*""")).orEmpty()).ifEmpty { g.genres },
        developer = m.developer ?: g.developer,
        publisher = m.publisher ?: g.publisher,
        releaseYear = Years.valid(m.year) ?: Years.valid(g.releaseYear),
        description = m.desc ?: g.description,
        lastPlayed = listOfNotNull(m.lastPlayed, g.lastPlayed).maxOrNull(),
        coverUrl = m.cover ?: g.coverUrl,
        playtimeMinutes = maxOf(g.playtimeMinutes, m.playMinutes ?: 0),
    )

    private fun mergeEmu(a: Game, b: Game) = a.copy(
        titleId = a.titleId ?: b.titleId,
        romUri = a.romUri ?: b.romUri,
        romPath = a.romPath ?: b.romPath,
        corePath = a.corePath ?: b.corePath,
    )

    // ---------------------------------------------------------------- Carpetas de ROMs

    private val skipDirs = setOf("media", "images", "videos", "manuals", "downloaded_media", "screenshots",
        "snaps", "boxart", "covers", "saves", "states", "bios", "system", "cheats", "textures", "imgs")

    /**
     * Basta con elegir la carpeta principal: se buscan carpetas con nombre de sistema (switch/, snes/, ps2/...)
     * hasta 4 niveles por debajo ("Emulación/ROMs/switch").
     */
    private fun scanRomFolder(tree: SafTree): List<Game> {
        val root = tree.root
        Consoles.byFolder(root.name)?.let { return scanConsole(tree, root, it) }
        val out = mutableListOf<Game>()
        var visited = 0
        fun walk(dir: SafTree.Doc, depth: Int) {
            for (c in tree.children(dir)) {
                if (!c.isDir || c.name.startsWith(".")) continue
                val console = Consoles.byFolder(c.name)
                when {
                    console != null -> out += scanConsole(tree, c, console)
                    depth < 3 && c.name.lowercase() !in skipDirs && c.name != "Android" && ++visited < 1500 -> walk(c, depth + 1)
                }
            }
        }
        walk(root, 0)
        return out
    }

    /** Números de Steam leídos de los accesos directos `.steamappid` / `.steam` de la carpeta de PC/Steam. */
    private val steamShortcuts = mutableSetOf<String>()

    private fun readSteamShortcut(tree: SafTree, doc: SafTree.Doc) {
        val text = tree.readText(doc)?.trim() ?: return
        // .steamappid: «[steamappid] 1234567»; .steam: solo el número.
        (Regex("""\[steamappid]\s*(\d+)""").find(text)?.groupValues?.get(1) ?: text.takeIf { it.all(Char::isDigit) && it.isNotEmpty() })
            ?.let { steamShortcuts += it }
    }

    // ---------------------------------------------------------------- Switch 2 (Banana Native)

    /**
     * Juegos de Switch 2: cada carpeta con `exefs/main.npdm` (o `base/exefs/main.npdm`) es un juego, da igual cómo se
     * llame la carpeta («SR ROM»); también los archivos `.nup`. El nombre sale del número del juego que lleva main.npdm.
     */
    private fun scanSwitch2(tree: SafTree, dir: SafTree.Doc): List<Game> {
        val out = mutableListOf<Game>()
        fun npdmOf(d: SafTree.Doc): SafTree.Doc? =
            tree.child(d, "exefs")?.let { tree.child(it, "main.npdm") }
                ?: tree.child(d, "base")?.let { b -> tree.child(b, "exefs")?.let { tree.child(it, "main.npdm") } }
        fun walk(d: SafTree.Doc, depth: Int) {
            for (c in tree.children(d)) {
                if (c.name.startsWith(".")) continue
                if (!c.isDir) {
                    if (c.name.substringAfterLast('.', "").lowercase() == "nup") {
                        val name = c.name.substringBeforeLast('.')
                        val title = Switch2Titles.byName(name) ?: cleanTitle(name)
                        out += Game("emu:switch2:${romKey(title)}", Source.EMULATOR, title, "switch2", romUri = c.uri.toString(), romName = name)
                    }
                    continue
                }
                if (c.name.endsWith("-work") || c.name.lowercase() in setOf("work", "mods", "shaders", "profiles", "save-backups")) continue
                val npdm = npdmOf(c)
                if (npdm != null) {
                    val titleId = tree.readBytes(npdm, 8192)?.let(Switch2Titles::programId)
                    val title = titleId?.let(Switch2Titles::name) ?: Switch2Titles.byName(c.name) ?: cleanTitle(c.name)
                    out += Game("emu:switch2:${romKey(title)}", Source.EMULATOR, title, "switch2", romUri = c.uri.toString(), romName = c.name)
                } else if (depth < 2) walk(c, depth + 1)
            }
        }
        walk(dir, 0)
        return out.distinctBy { it.id }
    }

    // ---------------------------------------------------------------- PlayStation 3

    /**
     * Juegos de PS3: ISO, carpetas (copia del disco con PS3_GAME/PARAM.SFO o juego de disco duro con PARAM.SFO junto a
     * USRDIR, con su EBOOT.BIN dentro) y accesos directos `.ps3` (los que exporta ARMSX3). Nombre y código salen del
     * PARAM.SFO. Se dejan fuera los .pkg (instaladores) y las carpetas de actualizaciones o datos (categoría GD).
     */
    private fun scanPs3(tree: SafTree, dir: SafTree.Doc): List<Game> {
        val out = mutableListOf<Game>()
        fun add(name: String, uri: android.net.Uri, sfo: Map<String, String>, titleId: String? = null) {
            out += Game("emu:ps3:${romKey(name)}", Source.EMULATOR, sfo["TITLE"]?.ifBlank { null } ?: cleanTitle(name), "ps3",
                romUri = uri.toString(), romName = name, titleId = (sfo["TITLE_ID"]?.let(Ps3::titleIdIn) ?: titleId))
        }
        fun walk(d: SafTree.Doc, depth: Int) {
            for (c in tree.children(d)) {
                if (c.name.startsWith(".")) continue
                if (c.isDir) {
                    val kids = tree.children(c)
                    fun kid(name: String) = kids.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    val sfoDoc = kid("PS3_GAME")?.takeIf { it.isDir }?.let { tree.child(it, "PARAM.SFO") }
                        ?: kid("PARAM.SFO")?.takeIf { kid("USRDIR")?.isDir == true }
                    when {
                        sfoDoc != null -> {
                            val sfo = tree.readBytes(sfoDoc, 64 * 1024)?.let(Ps3::sfo).orEmpty()
                            if (sfo["CATEGORY"] != "GD") add(c.name, c.uri, sfo)
                        }
                        depth < 2 && c.name.lowercase() !in skipDirs -> walk(c, depth + 1)
                    }
                    continue
                }
                val name = c.name.substringBeforeLast('.')
                when (c.name.substringAfterLast('.', "").lowercase()) {
                    "iso" -> add(name, c.uri, Ps3.isoSfo { off, len -> tree.readAt(c, off, len) }?.let(Ps3::sfo).orEmpty())
                    "ps3" -> add(name, c.uri, emptyMap(), tree.readBytes(c, 4096)?.let { Ps3.titleIdIn(String(it)) })
                }
            }
        }
        walk(dir, 0)
        // El mismo juego en dos formatos (ISO y acceso directo...): una sola caja, la que tiene el archivo del juego.
        return out.sortedBy { it.romUri.orEmpty().endsWith(".ps3", true) }.distinctBy { it.titleId ?: it.id }
    }

    private fun scanConsole(tree: SafTree, dir: SafTree.Doc, console: Console): List<Game> {
        if (console.id == "switch2") return scanSwitch2(tree, dir)
        if (console.id == "ps3") return scanPs3(tree, dir)
        val files = mutableListOf<SafTree.Doc>()
        if (console.id == "pc") {
            fun walkSteam(d: SafTree.Doc, depth: Int) {
                for (c in tree.children(d)) {
                    if (c.isDir) { if (depth < 2 && !c.name.startsWith(".")) walkSteam(c, depth + 1) }
                    else if (c.name.substringAfterLast('.', "").lowercase() in setOf("steamappid", "steam")) runCatching { readSteamShortcut(tree, c) }
                }
            }
            runCatching { walkSteam(dir, 0) }
        }
        fun walk(d: SafTree.Doc, depth: Int) {
            for (c in tree.children(d)) {
                if (c.name.startsWith(".")) continue
                if (c.isDir) {
                    if (depth < 2 && c.name.lowercase() !in skipDirs) walk(c, depth + 1)
                } else if (c.name.substringAfterLast('.', "").lowercase() in console.extensions) {
                    files += c
                }
            }
        }
        walk(dir, 0)

        // Agrupa discos de un mismo juego; prioriza .m3u, que ya los reúne.
        val priority = listOf("m3u", "chd", "cue", "gdi", "cdi", "iso", "rvz", "pbp")
        return files.groupBy { romKey(it.name.substringBeforeLast('.')) }.map { (key, docs) ->
            val best = docs.minBy { d ->
                val ext = d.name.substringAfterLast('.').lowercase()
                priority.indexOf(ext).let { if (it < 0) priority.size else it } * 10 + discNumber(d.name)
            }
            val romName = best.name.substringBeforeLast('.')
            Game(
                id = "emu:${console.id}:$key",
                source = Source.EMULATOR,
                title = cleanTitle(romName),
                consoleId = console.id,
                romUri = best.uri.toString(),
                romName = romName,
            )
        }
    }

    // ---------------------------------------------------------------- RetroArch

    private fun readPlaylists(tree: SafTree): List<Game> {
        val dir = tree.findDir("playlists", skip = skipDirs) ?: return emptyList()
        return tree.children(dir).filter { it.name.endsWith(".lpl") }.flatMap { file ->
            val json = tree.readText(file)?.let { runCatching { Http.json.parseToJsonElement(it) }.getOrNull() }
                ?: return@flatMap emptyList()
            val playlistConsole = Consoles.byLibretroName(file.name) ?: Consoles.guess(file.name)
            json["items"].arr.mapNotNull { item ->
                val path = item["path"].str ?: return@mapNotNull null
                val core = item["core_path"].str?.takeIf { it != "DETECT" }
                val console = item["db_name"].str?.let(Consoles::byLibretroName)
                    ?: playlistConsole
                    ?: item["core_name"].str?.let(Consoles::guess)
                    ?: core?.let(Consoles::guess)
                    ?: return@mapNotNull null
                val romName = path.substringBefore('#').substringAfterLast('/').substringBeforeLast('.')
                Game(
                    id = "emu:${console.id}:${romKey(romName)}",
                    source = Source.EMULATOR,
                    title = cleanTitle(item["label"].str ?: romName),
                    consoleId = console.id,
                    romPath = path.substringBefore('#'),
                    corePath = core,
                    romName = romName,
                )
            }
        }
    }

    private fun readRuntimeLogs(tree: SafTree): Map<String, Runtime> {
        val logs = tree.findDir("playlists", skip = skipDirs)?.let { tree.child(it, "logs") } ?: return emptyMap()
        val totals = mutableMapOf<String, Runtime>()
        fun visit(d: SafTree.Doc, depth: Int) {
            for (c in tree.children(d)) {
                if (c.isDir && depth < 2) visit(c, depth + 1)
                else if (c.name.endsWith(".lrtl")) {
                    val json = tree.readText(c)?.let { runCatching { Http.json.parseToJsonElement(it) }.getOrNull() } ?: continue
                    val minutes = json["runtime"].str?.let(::hmsToMinutes) ?: 0
                    val last = json["last_played"].str?.let {
                        runCatching {
                            LocalDateTime.parse(it, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        }.getOrNull()
                    }
                    val key = romKey(c.name.removeSuffix(".lrtl"))
                    val prev = totals[key]
                    totals[key] = Runtime(
                        (prev?.minutes ?: 0) + minutes,
                        listOfNotNull(prev?.lastPlayed, last).maxOrNull(),
                    )
                }
            }
        }
        visit(logs, 0)
        return totals
    }

    private fun hmsToMinutes(s: String): Int {
        val p = s.split(':').mapNotNull { it.trim().toIntOrNull() }
        return when (p.size) {
            3 -> p[0] * 60 + p[1] + if (p[2] >= 30) 1 else 0
            2 -> p[0] + if (p[1] >= 30) 1 else 0
            else -> 0
        }
    }

    companion object {
        /** DLC, actualizaciones, packs de contenido: no son juegos por sí solos. */
        private val addOn = Regex(
            """(?i)\bdlc\b|\bupdate\b|season pass|expansion pass|\+\s.*\b(set|pack|pass|bundle)\b|\b(costume|character|outfit|music) pack\b""")

        fun isAddOn(title: String) = addOn.containsMatchIn(title) || com.repisa.app.model.Tools.looksLikeTool(title)

        /** Diagnóstico de la última lectura de ES-DE/Cocoon, en la caché de la app. */
        const val DIAG_FILE = "frontend-diag.txt"

        /**
         * Tiempo en segundos ("37842"), "h:mm:ss" o con unidades ("10h 30m"). Devuelve minutos.
         */
        fun parsePlaytime(raw: String): Int? {
            val t = raw.trim()
            t.toLongOrNull()?.let { return (it / 60).toInt() }
            if (':' in t) {
                val p = t.split(':').mapNotNull { it.trim().toIntOrNull() }
                return when (p.size) { 3 -> p[0] * 60 + p[1]; 2 -> p[0] * 60 + p[1]; else -> null }
            }
            val h = Regex("""(\d+)\s*h""").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val m = Regex("""(\d+)\s*m""").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            return if (h + m > 0) h * 60 + m else null
        }

        private val discRegex = Regex("""\s*[(\[](disc|disk|cd)\s*\d+[^)\]]*[)\]]""", RegexOption.IGNORE_CASE)

        /** Clave para cruzar el mismo juego entre carpetas, ES-DE y RetroArch. */
        fun romKey(romName: String): String = romName.replace(discRegex, "").trim().lowercase()

        private fun discNumber(name: String): Int =
            Regex("""(disc|disk|cd)\s*(\d+)""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(2)?.toIntOrNull() ?: 0

        /** Palabras de relleno que suelen ir al final del nombre de archivo y no forman parte del título. */
        private val junk = setOf(
            "nsp", "xci", "nsz", "xcz", "cia", "3ds", "nds", "iso", "rvz", "wbfs", "eshop", "update", "upd", "dlc",
            "base", "decrypted", "dec", "trimmed", "switch", "nsw", "usa", "eur", "jpn", "pal", "ntsc", "esp",
            "spanish", "english", "multi", "en", "es", "fr", "de", "it", "jp", "us", "eu", "rom", "final", "fixed",
        )
        private val junkPattern = Regex("""(?i)^(v\d+(\.\d+)*|rev\s?\d*|multi\d+|0100[0-9a-f]{12}|[0-9a-f]{16})$""")

        /**
         * Convierte un nombre de archivo en un título legible:
         *  "Legend of Zelda, The - A Link to the Past (USA) [!]" → "The Legend of Zelda - A Link to the Past"
         *  "4262 - Kingdom Hearts 358-2 Days (Europe)"            → "Kingdom Hearts 358-2 Days"
         *  "Bravely_Default_II_[0100B6801137E000][v0].nsp"        → "Bravely Default II"
         */
        // Expresiones creadas una sola vez (cleanTitle se llama miles de veces al sincronizar).
        private val reMarks = Regex("[™®©℠]")
        private val reTags = Regex("""\s*[(\[{][^)\]}]*[)\]}]""")
        private val reBrackets = Regex("""[(\[{)\]}]""")
        private val reListNumber = Regex("""^\s*#?\d{4}\s*[-–_.]\s+(?=\S)""")
        private val reSpaces = Regex("""\s+""")
        private val reArticle = Regex("""^(.*?), (The|A|An|El|La|Los|Las|Le|Les|Die|Der|Das)( - .*)?$""")

        fun cleanTitle(romName: String): String {
            // Sin marcas registradas («Rocket League®», «Batman™»): estorban al buscar.
            var t = romName.replace(reMarks, "").replace(reTags, " ")
            // Todo el nombre entre corchetes («[REDACTED]»): es el título, no una etiqueta de ROM.
            if (t.isBlank()) t = romName.replace(reMarks, "").replace(reBrackets, " ")
            // Nombres con "_" o "." en lugar de espacios.
            if (!t.contains(' ') || t.count { it == '_' } >= 2) t = t.replace('_', ' ')
            if (!t.contains(' ') && t.count { it == '.' } >= 2) t = t.replace('.', ' ')
            // Número de lista de lanzamientos al principio ("4262 - ", "0123 ").
            t = t.replace(reListNumber, "")
            // Relleno al final: extensiones, versiones, idiomas, "eShop", "Update"...
            val words = t.trim().split(reSpaces).toMutableList()
            while (words.size > 1) {
                val w = words.last().trim('-', '–', '+', ',').lowercase()
                if (w.isEmpty() || w in junk || junkPattern.matches(w)) words.removeAt(words.lastIndex) else break
            }
            t = words.joinToString(" ").trim().trimEnd('-', '–', ',').trim()
            reArticle.find(t)?.let { m ->
                t = "${m.groupValues[2]} ${m.groupValues[1]}${m.groupValues[3]}"
            }
            return t.ifBlank { romName }
        }
    }
}
