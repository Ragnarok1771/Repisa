package com.repisa.app.data

import android.content.Context
import com.repisa.app.model.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.builtins.ListSerializer
import java.io.File

/** Biblioteca guardada como JSON en el almacenamiento interno. */
class LibraryStore(context: Context) {
    private val file = File(context.filesDir, "library.json")
    private val serializer = ListSerializer(Game.serializer())

    suspend fun load(): List<Game> = withContext(Dispatchers.IO) {
        (SafeFile.read(file) { Http.json.decodeFromString(serializer, it) } ?: emptyList())
            // Años imposibles guardados por versiones anteriores (la «fecha cero» de Cocoon: 1969/1970) → desconocido.
            .map { g -> if (g.releaseYear != null && com.repisa.app.sources.Years.valid(g.releaseYear) == null) g.copy(releaseYear = null, factsFetched = false) else g }
    }

    private val saveLock = kotlinx.coroutines.sync.Mutex()
    @Volatile private var latest: List<Game>? = null

    /**
     * Guarda la biblioteca. Si llegan varios cambios seguidos mientras se está guardando (logros de muchos juegos,
     * estados...), se juntan: se escribe solo la versión más nueva, una vez, en lugar de la biblioteca entera cada vez.
     */
    suspend fun save(games: List<Game>) {
        latest = games
        saveLock.withLock {
            val g = latest ?: return
            latest = null
            withContext(Dispatchers.Default) { SafeFile.write(file, Http.json.encodeToString(serializer, g)) }
        }
    }

    /**
     * Juegos que salieron de la biblioteca (cuenta desvinculada, fuente quitada, juego que la tienda ya no devuelve)
     * con todo lo tuyo: estado, nota, notas, colecciones, favorito, tiempo a mano, carátula propia...
     * Si el juego vuelve (al vincular otra vez), se le devuelve todo.
     */
    private val archiveFile = File(context.filesDir, "archive.json")

    suspend fun loadArchive(): Map<String, Game> =
        (SafeFile.read(archiveFile) { Http.json.decodeFromString(serializer, it) } ?: emptyList()).associateBy { it.id }

    suspend fun saveArchive(games: Map<String, Game>) = withContext(Dispatchers.Default) {
        SafeFile.write(archiveFile, Http.json.encodeToString(serializer, games.values.toList()))
    }
}

/** ¿Tiene algo puesto por el usuario que valga la pena guardar si el juego sale de la biblioteca? */
val Game.hasPersonalData: Boolean
    get() = status != null || rating != null || !notes.isNullOrBlank() || collections.isNotEmpty() || favorite ||
        manualMinutes != 0 || trackedMinutes > 0 || customCover || userEdited || preferredCopy || noMerge ||
        achUnlocked != null || excludeFrom != null || paid != null

/**
 * Combina lo que acaba de devolver una fuente con lo que ya teníamos guardado.
 * La fuente manda en título, tiempo y rutas; lo que el usuario o los metadatos añadieron se conserva.
 */
fun mergeGame(old: Game?, new: Game): Game {
    if (old == null) return new
    val merged = new.copy(
        title = if (old.userEdited) old.title else new.title,
        // Los géneros propios del usuario se quedan aunque la fuente traiga otros.
        genres = if (old.userEdited || new.genres.isEmpty()) old.genres else com.repisa.app.model.Genres.keepCustom(new.genres, old.genres),
        developer = if (old.userEdited) old.developer else new.developer ?: old.developer,
        publisher = new.publisher ?: old.publisher,
        releaseYear = if (old.userEdited) old.releaseYear else com.repisa.app.sources.Years.valid(new.releaseYear) ?: com.repisa.app.sources.Years.valid(old.releaseYear),
        description = new.description ?: old.description,
        // Misma fuente: manda la fuente, salvo que devuelva 0 para un juego que ya tenía horas (una consulta que falló a
        // medias: el tiempo jugado nunca vuelve a 0). Fuente distinta: el mayor.
        playtimeMinutes = if (new.source == old.source) (if (new.playtimeMinutes == 0) old.playtimeMinutes else new.playtimeMinutes)
            else maxOf(new.playtimeMinutes, old.playtimeMinutes),
        trackedMinutes = old.trackedMinutes,
        manualMinutes = old.manualMinutes,
        notes = old.notes,
        status = old.status,
        excludeFrom = old.excludeFrom,
        collections = old.collections,
        achUnlocked = old.achUnlocked, achTotal = old.achTotal,
        lastPlayed = listOfNotNull(old.lastPlayed, new.lastPlayed).maxOrNull(),
        coverUrl = if ((old.userEdited || old.customCover) && old.coverUrl != null) old.coverUrl else new.coverUrl ?: old.coverUrl,
        customCover = old.customCover,
        rating = old.rating,
        paid = old.paid, paidCurrency = old.paidCurrency,
        preferredCopy = old.preferredCopy, noMerge = old.noMerge,
        metascore = old.metascore, userScore = old.userScore, metacriticUrl = old.metacriticUrl,
        hltbMain = old.hltbMain, hltbExtra = old.hltbExtra, hltbComplete = old.hltbComplete, hltbUrl = old.hltbUrl,
        extFetchedAt = old.extFetchedAt,
        altCoverUrl = new.altCoverUrl ?: old.altCoverUrl,
        romUri = new.romUri ?: old.romUri,
        romPath = new.romPath ?: old.romPath,
        corePath = new.corePath ?: old.corePath,
        romName = new.romName ?: old.romName,
        storeUrl = new.storeUrl ?: old.storeUrl,
        favorite = old.favorite,
        metaFetched = old.metaFetched,
        factsFetched = old.factsFetched,
        userEdited = old.userEdited,
        wikidataId = old.wikidataId, altTitles = old.altTitles, idChecked = old.idChecked,
        steamMatch = old.steamMatch, steamChecked = old.steamChecked,
    )
    return merged.copy(coverAspect = if (merged.coverUrl == old.coverUrl) old.coverAspect else null)
}
