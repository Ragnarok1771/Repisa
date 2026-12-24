package com.repisa.app.model

import com.repisa.app.R
import com.repisa.app.i18n.L10n
import kotlinx.serialization.Serializable

@Serializable
enum class Source(val labelRes: Int) {
    STEAM(R.string.source_steam),
    EPIC(R.string.source_epic),
    EMULATOR(R.string.source_emulators),
    /** Juegos de Android instalados en la consola (los que se declaran juego y los que marcas tú; ports incluidos). */
    ANDROID(R.string.source_android);

    val label: String get() = L10n.s(labelRes)
}

@Serializable
data class Game(
    /** Identificador estable: "steam:440", "epic:<appName>", "emu:snes:<nombre de rom>". */
    val id: String,
    val source: Source,
    val title: String,
    /** Id de [Consoles]: "pc", "snes", "ps2"... */
    val consoleId: String,
    val genres: List<String> = emptyList(),
    val developer: String? = null,
    val publisher: String? = null,
    val releaseYear: Int? = null,
    val description: String? = null,
    /** Minutos de juego reportados por la fuente (Steam, Epic, RetroArch). */
    val playtimeMinutes: Int = 0,
    /** Minutos medidos por Repisa al lanzar el juego desde la app. */
    val trackedMinutes: Int = 0,
    /** Tiempo jugado fuera de Repisa que el usuario escribe a mano (se suma al resto). */
    val manualMinutes: Int = 0,
    /** Notas personales del juego (dónde lo dejaste, trucos, lo que quieras). */
    val notes: String? = null,
    /** Estado del juego ([PlayStatus]): pendiente, jugando, terminado, 100 % o abandonado. */
    val status: String? = null,
    /** Logros: conseguidos / total (Steam, RetroAchievements o marcados a mano), si se conocen. */
    /** Colecciones propias a las que pertenece (ids de [com.repisa.app.ui.GameCollection]). */
    val collections: List<String> = emptyList(),
    val achUnlocked: Int? = null,
    val achTotal: Int? = null,
    /** Fecha (epoch ms) de la última partida. */
    val lastPlayed: Long? = null,
    val coverUrl: String? = null,
    val altCoverUrl: String? = null,
    /** Proporción ancho/alto de la carátula descargada (para dar a la caja su forma exacta). */
    val coverAspect: Float? = null,
    /** content:// del ROM (carpeta elegida con el selector de Android). */
    val romUri: String? = null,
    /** Ruta absoluta del ROM (playlists de RetroArch). */
    val romPath: String? = null,
    /** Core de RetroArch con el que se añadió a la playlist. */
    val corePath: String? = null,
    /** Nombre del archivo sin extensión, usado para cruzar datos (ES-DE, RetroArch, thumbnails). */
    val romName: String? = null,
    /** Código del juego en su consola (PS3: BLES01234, NPEB00567...), para abrirlo directamente y no repetirlo. */
    val titleId: String? = null,
    val storeUrl: String? = null,
    val favorite: Boolean = false,
    /** Juego de Steam prestado por el grupo familiar (no es de la cuenta del usuario). */
    val familyShared: Boolean = false,
    /** Carátula elegida por el usuario con el buscador: no se sustituye al sincronizar. */
    val customCover: Boolean = false,
    /** Copia elegida para representar al grupo de copias del mismo juego. */
    val preferredCopy: Boolean = false,
    /** El usuario separó este juego: no se agrupa con otras copias. */
    val noMerge: Boolean = false,
    /** Solo en memoria: ids de las otras copias unidas a esta caja. */
    @kotlinx.serialization.Transient val copyIds: List<String> = emptyList(),
    /** Solo en memoria: tiempo total de todas las copias. */
    @kotlinx.serialization.Transient val groupMinutes: Int? = null,
    @kotlinx.serialization.Transient val groupLastPlayed: Long? = null,
    @kotlinx.serialization.Transient val groupSources: List<Source> = emptyList(),
    /** Solo en memoria: nombre real de la copia cuando la caja muestra el nombre común del grupo. */
    @kotlinx.serialization.Transient val originalTitle: String? = null,
    /** Solo en memoria: títulos de las copias unidas a esta caja (en cualquier idioma). */
    @kotlinx.serialization.Transient val copyTitles: List<String> = emptyList(),
    /** Solo en memoria: ya no está en la consola ni en la cuenta (se borró), pero se guardan tus datos. */
    @kotlinx.serialization.Transient val gone: Boolean = false,
    /** «Dejar fuera de…» (nombres de [ExcludeFrom]); null = sin elegir (lo de serie para su estado). */
    val excludeFrom: List<String>? = null,
    /** Lo que pagaste por el juego (puesto a mano en su ficha) y en qué moneda: para el coste por hora. */
    val paid: Double? = null,
    val paidCurrency: String? = null,
    /** Calificación personal del usuario. */
    val rating: Rating? = null,
    /** Metacritic: nota de la prensa (0-100) y de los usuarios (0-10). */
    val metascore: Int? = null,
    val userScore: Double? = null,
    val metacriticUrl: String? = null,
    /** HowLongToBeat, en horas: historia, historia + extras, completista. */
    val hltbMain: Float? = null,
    val hltbExtra: Float? = null,
    val hltbComplete: Float? = null,
    val hltbUrl: String? = null,
    /** Cuándo se consultaron Metacritic y HowLongToBeat por última vez. */
    val extFetchedAt: Long? = null,
    /** Ya se buscaron metadatos online para este juego. */
    val metaFetched: Boolean = false,
    /** Ya se buscaron género, estudio y año en GameTDB/Wikidata (juegos de emulador). */
    val factsFetched: Boolean = false,
    /** El usuario editó los datos a mano: no sobrescribir con metadatos automáticos. */
    val userEdited: Boolean = false,
    /**
     * Identidad del juego en Wikidata («Q...») y su nombre en inglés y en español: así «Pokémon Mundo
     * Megamisterioso» y «Pokémon Super Mystery Dungeon» se reconocen como el mismo juego.
     */
    val wikidataId: String? = null,
    val altTitles: List<String> = emptyList(),
    /** Ya se buscó su identidad en Wikidata (haya salido o no). */
    val idChecked: Boolean = false,
    /** El mismo juego en la tienda de Steam (para Epic y emuladores), guardado para no buscarlo cada vez. */
    val steamMatch: Long? = null,
    /** Ya se buscó en Steam (haya salido o no). */
    val steamChecked: Boolean = false,
) {
    /** [manualMinutes] puede ser negativo (tiempo corregido o reiniciado a mano), pero el total nunca. */
    val totalMinutes: Int get() = maxOf(0, groupMinutes ?: (playtimeMinutes + trackedMinutes + manualMinutes))
    /** Última partida (de cualquiera de las copias si están unidas). */
    val lastPlayedAny: Long? get() = groupLastPlayed ?: lastPlayed
    /** Quita lo que solo existe en memoria antes de guardar. */
    fun stored(): Game = copy(
        title = originalTitle ?: title, originalTitle = null,
        copyIds = emptyList(), groupMinutes = null, groupLastPlayed = null, groupSources = emptyList(), copyTitles = emptyList(), gone = false,
    )
    /** Todos los nombres conocidos del juego (el suyo, en otros idiomas y los de sus copias), sin repetir. */
    val otherTitles: List<String> get() = (altTitles + copyTitles).distinct().filter { !it.equals(title, ignoreCase = true) }
    val console: Console get() = Consoles.byId(consoleId)
    val sortKey: String
        get() = title.lowercase()
            .removePrefix("the ").removePrefix("el ").removePrefix("la ")
            .trimStart()
}

fun formatPlaytime(minutes: Int): String = when {
    minutes <= 0 -> L10n.s(R.string.time_none)
    minutes < 60 -> L10n.s(R.string.time_min, minutes)
    minutes % 60 == 0 -> L10n.s(R.string.time_h, minutes / 60)
    else -> L10n.s(R.string.time_h_min, minutes / 60, minutes % 60)
}
