package com.repisa.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.repisa.app.R
import com.repisa.app.data.LibraryStore
import com.repisa.app.i18n.L10n
import com.repisa.app.data.Settings
import com.repisa.app.data.hasPersonalData
import com.repisa.app.data.mergeGame
import com.repisa.app.launch.Launcher
import com.repisa.app.model.Consoles
import com.repisa.app.model.Copies
import com.repisa.app.model.label
import com.repisa.app.model.Game
import com.repisa.app.model.playStatus
import com.repisa.app.model.excludedFrom
import com.repisa.app.model.Source
import com.repisa.app.model.formatPlaytime
import com.repisa.app.sources.EmulatorSource
import com.repisa.app.sources.EpicSource
import com.repisa.app.sources.Metadata
import com.repisa.app.sources.SteamLogin
import com.repisa.app.sources.SteamSource
import kotlinx.coroutines.Job
import kotlinx.serialization.builtins.serializer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class SortMode(private val labelRes: Int) {
    ALPHA(R.string.sort_alpha), PLAYTIME(R.string.sort_playtime), RECENT(R.string.sort_recent), YEAR(R.string.sort_year),
    CONSOLE(R.string.sort_console), RATING(R.string.sort_rating), METACRITIC(R.string.sort_metacritic),
    ACHIEVEMENTS(R.string.sort_achievements);

    val label: String get() = L10n.s(labelRes)
}

enum class GroupMode(private val labelRes: Int) {
    NONE(R.string.group_none), GENRE(R.string.group_genre), CONSOLE(R.string.group_console),
    DEVELOPER(R.string.group_developer), SOURCE(R.string.group_source), DECADE(R.string.group_decade),
    FAVORITES(R.string.group_favorites), STATUS(R.string.group_status);

    val label: String get() = L10n.s(labelRes)
}

/** Clave de la repisa «Ya no están». */
const val GONE_SHELF = "gone"

/** Una repisa. [key] identifica la repisa para poder plegarla (y que siga plegada al volver). */
data class ShelfGroup(val title: String, val subtitle: String, val games: List<Game>, val key: String = "grp:$title",
                      /** Al agrupar por consola: cuál es (para dibujarla junto a la placa). */
                      val consoleId: String? = null)

data class ViewOptions(
    val sort: SortMode = SortMode.ALPHA,
    val group: GroupMode = GroupMode.NONE,
    val source: Source? = null,
    val query: String = "",
    val continueShelf: Boolean = true,
    /** Se incrementa para forzar a reconstruir las repisas. */
    val rev: Int = 0,
    val collections: List<GameCollection> = emptyList(),
    /** Solo los juegos de esta consola (al elegirla en «Mis consolas»). */
    val console: String? = null,
    /** Juegos quitados de «Seguir jugando» → cuándo (vuelven si se juegan después). */
    val continueHidden: Map<String, Long> = emptyMap(),
)

/**
 * Colección propia del usuario (repisa con nombre). Sin [rule], los juegos se añaden a mano; con [rule] es
 * inteligente: entran y salen solos según sus reglas (y no se añaden a mano).
 */
@kotlinx.serialization.Serializable
data class GameCollection(val id: String, val name: String, val rule: com.repisa.app.model.SmartRule? = null) {
    val smart: Boolean get() = rule != null
}

/** Al leer las colecciones guardadas, lo que no se conozca (de una versión futura) se ignora en vez de perderlas todas. */
private val collectionsJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    val settings = Settings(app)
    private val store = LibraryStore(app)
    val launcher = Launcher(app, settings)
    val epic = EpicSource(settings)
    val coverSearch = com.repisa.app.sources.CoverSearch(app, settings)
    private val metadata = Metadata(settings, coverSearch, coverSearch.gameTdb)
    private val mutex = Mutex()

    private val _games = MutableStateFlow<List<Game>>(emptyList())
    val games: StateFlow<List<Game>> = _games.asStateFlow()

    private val _options = MutableStateFlow(
        ViewOptions(
            sort = runCatching { SortMode.valueOf(settings.sortMode) }.getOrDefault(SortMode.ALPHA),
            group = runCatching { GroupMode.valueOf(settings.groupMode) }.getOrDefault(GroupMode.NONE),
            continueShelf = settings.continueShelf,
            continueHidden = settings.continueHidden,
            collections = runCatching {
                kotlinx.serialization.json.Json.decodeFromString(kotlinx.serialization.builtins.ListSerializer(GameCollection.serializer()),
                    settings.collectionsJson ?: "[]")
            }.getOrDefault(emptyList()),
        )
    )

    /** Lista compacta en vez de repisas (Ajustes → Pantalla). Por defecto, las repisas de siempre. */
    val compactList = MutableStateFlow(settings.compactList)
    fun setCompactList(on: Boolean) { settings.compactList = on; compactList.value = on }

    fun setContinueShelf(on: Boolean) { settings.continueShelf = on; _options.update { it.copy(continueShelf = on) } }

    /** Quita un juego de «Seguir jugando» (vuelve solo si se juega otra vez después). */
    fun hideFromContinue(game: Game) {
        val now = System.currentTimeMillis()
        val next = _options.value.continueHidden + (listOf(game.id) + game.copyIds).associateWith { now }
        settings.continueHidden = next
        _options.update { it.copy(continueHidden = next) }
    }
    val options: StateFlow<ViewOptions> = _options.asStateFlow()

    /** Texto de progreso de la sincronización (null = sin tareas). */
    val status = MutableStateFlow<String?>(null)
    /** Mensajes puntuales para mostrar en un snackbar. */
    val message = MutableStateFlow<String?>(null)
    /** Juego resaltado (con el mando o el dedo): se muestra en la segunda pantalla. */
    val focused = MutableStateFlow<Game?>(null)
    val selectedId = MutableStateFlow<String?>(null)

    /**
     * Juego al que vuelve el foco del mando al cerrar su ficha (la repisa lo busca, se desplaza hasta él si hace falta y
     * lo enfoca). Antes el foco se perdía y el siguiente botón empezaba arriba a la izquierda.
     */
    val refocus = MutableStateFlow<String?>(null)
    val inSettings = MutableStateFlow(false)

    /** Guía de primera vez visible. */
    val onboarding = MutableStateFlow(!settings.onboardingDone)

    /** Al terminar la guía de inicio empieza el tutorial (salvo si se saltó la guía entera). */
    fun finishOnboarding(withTour: Boolean = true) {
        settings.onboardingDone = true; onboarding.value = false
        if (withTour) startTour()
    }

    /** Paso del tutorial dentro de la app que se está mostrando (null: ninguno). */
    val tour = MutableStateFlow<Int?>(null)
    fun startTour() { tour.value = 0 }
    fun endTour() { tour.value = null; inSettings.value = false; com.repisa.app.ui.Tour.current = null }

    fun restartOnboarding() { settings.onboardingDone = false; settings.onboardingStep = 0; onboarding.value = true; inSettings.value = false }

    // ------------------------------------------------------------------ Selección múltiple y colecciones

    /** Selección de varias carátulas (para poner estado o añadir a una colección de golpe). */
    val selecting = MutableStateFlow(false)
    val selection = MutableStateFlow<Set<String>>(emptySet())

    fun startSelection(game: Game? = null) { selecting.value = true; selection.value = setOfNotNull(game?.id) }
    fun toggleSelected(game: Game) = selection.update { if (game.id in it) it - game.id else it + game.id }
    fun selectAll(games: List<Game>) = selection.update { it + games.map { g -> g.id } }
    fun endSelection() { selecting.value = false; selection.value = emptySet() }

    /** Aplica un cambio a varios juegos (y a sus copias unidas) y guarda una sola vez. */
    private fun updateMany(ids: Set<String>, change: (Game) -> Game) = viewModelScope.launch {
        val all = ids + displayGames.value.filter { it.id in ids }.flatMap { it.copyIds }
        mutex.withLock {
            _games.update { list -> list.map { if (it.id in all) change(it) else it } }
            store.save(_games.value)
            // Los que ya no están (elegidos en su repisa, o una colección borrada que los tenía) se cambian igual.
            if (archive.keys.any { it in all }) {
                archive = archive.mapValues { (id, g) -> if (id in all) change(g) else g }
                store.saveArchive(archive)
            }
        }
    }

    fun setStatusFor(ids: Set<String>, status: com.repisa.app.model.PlayStatus?) {
        // El estado va en la copia principal (la que se ve); a las demás copias se les quita para no contradecirla.
        // (Los que ya no están no tienen copias unidas: son su propia caja.)
        val copies = displayGames.value.filter { it.id in ids }.flatMap { it.copyIds }.toSet()
        updateMany(ids) { g -> g.copy(status = if (g.id in copies) null else status?.name) }
        message.value = L10n.s(R.string.msg_status_set, ids.size, status?.label ?: L10n.s(R.string.shelf_no_status))
    }

    val collections = MutableStateFlow(loadCollections())

    private fun loadCollections(): List<GameCollection> = runCatching {
        collectionsJson.decodeFromString(kotlinx.serialization.builtins.ListSerializer(GameCollection.serializer()),
            settings.collectionsJson ?: "[]")
    }.getOrDefault(emptyList())

    private fun saveCollections(list: List<GameCollection>) {
        settings.collectionsJson = kotlinx.serialization.json.Json.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(GameCollection.serializer()), list)
        collections.value = list
        _options.update { it.copy(rev = it.rev + 1, collections = list) }
    }

    fun createCollection(name: String): GameCollection {
        val c = GameCollection("c${System.currentTimeMillis()}", name.trim().ifBlank { L10n.s(R.string.collection_default) })
        saveCollections(collections.value + c)
        return c
    }

    /** Colección inteligente nueva (o editar una: mismo [id]). */
    fun saveSmartCollection(id: String?, name: String, rule: com.repisa.app.model.SmartRule) {
        val clean = name.trim().ifBlank { L10n.s(R.string.collection_default) }
        val list = collections.value
        saveCollections(if (id != null && list.any { it.id == id }) list.map { if (it.id == id) it.copy(name = clean, rule = rule) else it }
            else list + GameCollection("s${System.currentTimeMillis()}", clean, rule))
    }

    fun renameCollection(id: String, name: String) =
        saveCollections(collections.value.map { if (it.id == id) it.copy(name = name.trim().ifBlank { it.name }) else it })

    fun deleteCollection(id: String) {
        saveCollections(collections.value.filter { it.id != id })
        updateMany((_games.value + archive.values).filter { id in it.collections }.map { it.id }.toSet()) { it.copy(collections = it.collections - id) }
    }

    fun addToCollection(ids: Set<String>, collectionId: String) {
        // Las cajas elegidas (de la repisa o de «Ya no están»); updateMany ya incluye sus copias unidas.
        updateMany(ids) { g -> if (collectionId in g.collections) g else g.copy(collections = g.collections + collectionId) }
        message.value = L10n.s(R.string.msg_added_collection, ids.size, collections.value.firstOrNull { it.id == collectionId }?.name ?: "")
    }

    fun removeFromCollection(ids: Set<String>, collectionId: String) {
        updateMany(ids) { g -> g.copy(collections = g.collections - collectionId) }
        message.value = L10n.s(R.string.msg_removed_collection, ids.size, collections.value.firstOrNull { it.id == collectionId }?.name ?: "")
    }

    // ------------------------------------------------------------------ Logros

    val achievementStore = com.repisa.app.data.AchievementStore(app, settings)
    /** Logros cargados por juego (null = el juego no tiene logros conocidos). */
    val achievements = MutableStateFlow<Map<String, com.repisa.app.sources.AchievementSet?>>(emptyMap())
    val achievementsLoading = MutableStateFlow<Set<String>>(emptySet())
    val achievementErrors = MutableStateFlow<Set<String>>(emptySet())

    private suspend fun fetchAchievements(game: Game): com.repisa.app.sources.AchievementSet? = when (game.source) {
        Source.STEAM, Source.EPIC -> com.repisa.app.sources.Achievements.steam(game, settings, achievementStore.manual(game.id))
        Source.EMULATOR -> com.repisa.app.sources.Achievements.retro(game, settings)
        Source.ANDROID -> null // Android no tiene un sistema de logros común
    }

    private fun publishAchievements(game: Game, set: com.repisa.app.sources.AchievementSet?) {
        achievements.update { it + (game.id to set) }
        val unlocked = set?.unlocked
        val total = set?.items?.size
        if (set != null && (game.achUnlocked != unlocked || game.achTotal != total)) {
            _games.value.firstOrNull { it.id == game.id }?.let { updateGame(it.copy(achUnlocked = unlocked, achTotal = total)) }
        }
    }

    /** Carga los logros de un juego (caché de 1 día; [force] para pedirlos ya). */
    fun loadAchievements(game: Game, force: Boolean = false) = viewModelScope.launch {
        // Leer del disco fuera del hilo de la pantalla (se llama al abrir la ficha).
        val cached = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { achievementStore.cached(game.id) }
        if (cached != null) achievements.update { it + (game.id to cached) }
        if (!force && cached != null && System.currentTimeMillis() - cached.fetchedAt < 86_400_000L) return@launch
        if (game.id in achievementsLoading.value) return@launch
        achievementsLoading.update { it + game.id }
        val result = runCatching { fetchAchievements(game) }
        val fresh = result.getOrNull()
        // Si el servicio no respondió, se avisa con «Reintentar» en vez de decir que el juego no tiene logros.
        achievementErrors.update { if (result.isFailure) it + game.id else it - game.id }
        if (fresh != null) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { achievementStore.save(game.id, fresh) }
        publishAchievements(game, fresh ?: cached)
        achievementsLoading.update { it - game.id }
    }

    /** Un aviso de «¡Logro conseguido!» (se enseñan arriba de uno en uno). */
    data class AchievementToast(val id: Long, val achievement: com.repisa.app.sources.Achievement, val game: String)

    /** Logros conseguidos en la última partida, en cola. */
    val achievementToasts = MutableStateFlow<List<AchievementToast>>(emptyList())
    fun dismissAchievementToast(id: Long) = achievementToasts.update { list -> list.filter { it.id != id } }

    /** Logros ya avisados (juego|logro): cada uno se avisa una sola vez, aunque se jueguen dos partidas seguidas. */
    private val toasted = java.util.Collections.synchronizedSet(HashSet<String>())
    private var toastSeq = 0L

    /**
     * Tras una partida: mira los logros del juego y enseña los conseguidos durante ella (por su fecha). Espera unos
     * segundos (lo que tarda la transición de vuelta y que el juego los envíe a Steam); mientras se juega, nada.
     */
    private fun checkNewAchievements(game: Game, since: Long) {
        if (!settings.achievementAlerts) return
        val ra = settings.raUser != null && settings.raApiKey != null
        val supported = game.source == Source.STEAM ||
            (game.source == Source.EMULATOR && ra && game.consoleId in com.repisa.app.sources.Achievements.raConsoles)
        if (!supported) return
        viewModelScope.launch {
            kotlinx.coroutines.delay(6000)
            // Si ya se estaban cargando sus logros por detrás, se espera a esa carga y luego se piden de nuevo.
            var waited = 0
            while (game.id in achievementsLoading.value && waited < 30_000) { kotlinx.coroutines.delay(500); waited += 500 }
            loadAchievements(game, force = true).join()
            val set = achievements.value[game.id] ?: return@launch
            val new = set.items.filter { !it.manual && (it.unlockedAt ?: 0L) >= since && toasted.add(game.id + "|" + it.id) }
                .sortedBy { it.unlockedAt }
            if (new.isNotEmpty()) achievementToasts.update { list -> list + new.map { AchievementToast(++toastSeq, it, game.title) } }
        }
    }

    /** Marca o desmarca a mano un logro (juegos de Epic con la lista de Steam, o perfil de Steam privado). */
    fun toggleManualAchievement(game: Game, achId: String) {
        val marks = achievementStore.toggleManual(game.id, achId)
        val set = achievements.value[game.id] ?: return
        val updated = set.copy(items = set.items.map { a ->
            if (set.kind == com.repisa.app.sources.Achievements.STEAM) a else a.copy(unlockedAt = marks[a.id], manual = a.id in marks)
        })
        achievementStore.save(game.id, updated)
        publishAchievements(game, updated)
    }

    /** Logros de Repisa del juego con la fecha en que se cumplieron (las guarda la primera vez que se ven). */
    fun repisaAchievements(game: Game): List<Pair<com.repisa.app.model.RepisaAchievement, Long?>> {
        val ctx = com.repisa.app.model.GameAchContext(game, sessions.value)
        val list = com.repisa.app.model.RepisaAchievement.entries
        val met = list.filter { it.met(ctx) }.map { it.name }.toSet()
        val seen = achievementStore.repisaSeen(game.id, met)
        return list.map { it to (if (it.name in met) seen[it.name] else null) }
    }

    /** Contexto de logros de un juego (para saber si es platino y qué le falta). */
    fun achContext(game: Game) = com.repisa.app.model.GameAchContext(game, sessions.value)

    // ------------------------------------------------------------------ «Hoy juego…»

    /**
     * Recordatorio para la pantalla de abajo: el juego que tienes empezado y llevas 4 días o más sin tocar (el último
     * que jugaste de esos); si no hay, un pendiente corto que lleva tiempo esperando (cambia cada día).
     */
    data class Reminder(val game: Game, val staleDays: Int?, val hltbHours: Float?)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val reminder: StateFlow<Reminder?> by lazy { displayGames.mapLatest { games ->
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val stale = games.filter { it.playStatus == com.repisa.app.model.PlayStatus.PLAYING }
            .mapNotNull { g -> g.lastPlayedAny?.let { g to ((now - it) / day).toInt() } }
            .filter { it.second >= 4 }
            .maxByOrNull { it.first.lastPlayedAny ?: 0 }
        if (stale != null) return@mapLatest Reminder(stale.first, stale.second, null)
        val backlog = games.filter { it.playStatus == com.repisa.app.model.PlayStatus.BACKLOG }
        val short = backlog.filter { (it.hltbMain ?: 0f) in 0.5f..20f }.ifEmpty { backlog }.sortedBy { it.id }
        if (short.isEmpty()) null else short[((now / day) % short.size).toInt()].let { Reminder(it, null, it.hltbMain) }
    }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, null) }

    // ------------------------------------------------------------------ Platinos y logros de la app

    /** Juegos con platino → fecha en que se consiguió. */
    val platinums = MutableStateFlow<Map<String, Long>>(emptyMap())
    /** Logros de la app con su fecha (null = aún no) y su progreso actual. */
    val appAchievements = MutableStateFlow<List<Triple<com.repisa.app.model.AppAchievement, Long?, Int>>>(emptyList())

    /** Recalcula platinos y logros de la app; avisa de los nuevos (salvo la primera vez, que solo los apunta). */
    private suspend fun recomputeAchievements() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        val games = displayGames.value
        if (games.isEmpty()) return@withContext
        val ses = sessions.value
        val plat = games.filter { com.repisa.app.model.Platinum.isPlatinum(com.repisa.app.model.GameAchContext(it, ses)) }
        val knownPlat = achievementStore.repisaKnown(PLAT_KEY)
        val seenPlat = achievementStore.repisaSeen(PLAT_KEY, plat.map { it.id }.toSet())
        val ctx = com.repisa.app.model.AppAchContext(games, ses, plat.size, collections.value.size, wishlist.value.size,
            ShelfTheme.current.name)
        val metApp = com.repisa.app.model.AppAchievement.entries.filter { it.met(ctx) }
        val knownApp = achievementStore.repisaKnown(APP_KEY)
        val seenApp = achievementStore.repisaSeen(APP_KEY, metApp.map { it.name }.toSet())
        // Fecha del platino: la del último logro conseguido (Steam, RetroAchievements...), que es cuando de verdad
        // se completó; si no se conoce (juego sin logros propios o aún sin cargar), cuándo lo vio Repisa.
        platinums.value = plat.associate { g ->
            val last = (listOf(g.id) + g.copyIds).mapNotNull { id -> achievementStore.cached(id) }
                .flatMap { it.items }.mapNotNull { it.unlockedAt?.takeIf { t -> t > 1 } }.maxOrNull()
            g.id to (last ?: seenPlat[g.id] ?: System.currentTimeMillis())
        }
        appAchievements.value = com.repisa.app.model.AppAchievement.entries.map { a ->
            Triple(a, if (a in metApp) seenApp[a.name] else null, a.value(ctx))
        }
        // Avisos: un mensaje con lo nuevo (la primera vez solo se apunta lo que ya tenías).
        if (settings.rawString("ach_init") == null) { settings.putRawString("ach_init", "1"); return@withContext }
        val news = plat.filter { it.id !in knownPlat }.map { "💎 " + L10n.s(R.string.plat_new, it.title) } +
            metApp.filter { it.name !in knownApp }.map { "🏆 " + L10n.s(R.string.aach_new, it.title) }
        if (news.isNotEmpty()) message.value = news.take(3).joinToString("\n") + if (news.size > 3) "\n…" else ""
    }



    fun checkRetroAchievements() = viewModelScope.launch {
        val ok = runCatching { com.repisa.app.sources.Achievements.raCheck(settings) }.getOrDefault(false)
        message.value = L10n.s(if (ok) R.string.ra_ok else R.string.ra_failed)
        if (ok) achievementsPass()
    }

    private var achievementsJob: Job? = null

    /** En segundo plano: logros de los juegos de Steam jugados y de los de emulador con RetroAchievements. */
    fun achievementsPass() {
        if (achievementsJob?.isActive == true) return
        achievementsJob = viewModelScope.launch {
            // Tras cambiar cómo se leen los logros de Steam, volver a pedirlos una vez.
            if (settings.achPass < ACH_PASS) {
                achievementStore.clearAll()
                achievements.value = emptyMap()
                mutex.withLock { _games.update { list -> list.map { if (it.achTotal != null) it.copy(achTotal = null, achUnlocked = null) else it } } }
                settings.achPass = ACH_PASS
            }
            val ra = settings.raUser != null && settings.raApiKey != null
            val pending = displayGames.value.filter { g ->
                g.achTotal == null && when (g.source) {
                    Source.STEAM -> g.playtimeMinutes > 0
                    Source.EMULATOR -> ra && g.consoleId in com.repisa.app.sources.Achievements.raConsoles
                    Source.EPIC, Source.ANDROID -> false
                }
            }.take(80)
            for (g in pending) {
                waitWhilePlaying()
                loadAchievements(g).join()
                kotlinx.coroutines.delay(1200)
            }
        }
    }

    // ------------------------------------------------------------------ Actualizaciones

    /** Aviso de versión nueva abierto (con sus notas). */
    val update = MutableStateFlow<com.repisa.app.data.Updater.Release?>(null)
    /** Progreso de la descarga de la actualización (0..1), o null si no se está descargando. */
    val updateProgress = MutableStateFlow<Float?>(null)

    /**
     * Busca versión nueva al abrir Repisa y cada vez que se vuelve a ella (como mucho una vez cada 10 min).
     * [quiet]: la búsqueda automática (sin mensajes si no hay nada, y respeta «Más tarde» y «Omitir»); buscar a mano
     * desde Ajustes enseña siempre el aviso, aunque esa versión estuviera omitida o pospuesta.
     */
    fun checkForUpdate(quiet: Boolean) = viewModelScope.launch {
        // Repisa Beta no se actualiza sola: las versiones publicadas son de Repisa (otra app).
        if (com.repisa.app.BuildConfig.BUILD_TYPE == "beta") return@launch
        // La omitida ya no es más nueva que esta (se instaló esa u otra posterior): se olvida.
        settings.skippedVersion?.let { if (!com.repisa.app.data.Updater.isNewer(it, com.repisa.app.BuildConfig.VERSION_NAME)) settings.skippedVersion = null }
        if (update.value != null) return@launch
        if (quiet && System.currentTimeMillis() - lastUpdateCheck < 10 * 60_000L) return@launch
        lastUpdateCheck = System.currentTimeMillis()
        val result = runCatching { com.repisa.app.data.Updater.latest() }
        val r = result.getOrNull()
        when {
            result.exceptionOrNull() is com.repisa.app.data.Updater.NotVisible -> {
                lastUpdateCheck = 0; if (!quiet) message.value = L10n.s(R.string.update_private)
            }
            r == null -> { lastUpdateCheck = 0; if (!quiet) message.value = L10n.s(R.string.update_check_failed) }
            !com.repisa.app.data.Updater.isNewer(r.version, com.repisa.app.BuildConfig.VERSION_NAME) ->
                if (!quiet) message.value = L10n.s(R.string.update_none, com.repisa.app.BuildConfig.VERSION_NAME)
            com.repisa.app.data.Updater.shouldAsk(r, manual = !quiet, settings.skippedVersion, postponedVersion) -> update.value = r
        }
    }

    /**
     * «Más tarde»: el aviso se cierra y vuelve a salir la próxima vez que se abra Repisa (no al volver de un juego).
     * Se recuerda solo mientras Repisa está abierta: al cerrarla del todo, se olvida.
     */
    fun updateLater() {
        val r = update.value ?: return
        if (r.mandatory) return
        postponedVersion = r.version
        update.value = null
    }

    /** «Omitir esta versión»: no se vuelve a avisar de ella (la siguiente sí). Desde Ajustes se puede instalar igual. */
    fun skipUpdate() {
        val r = update.value ?: return
        if (r.mandatory) return
        settings.skippedVersion = r.version
        update.value = null
        message.value = L10n.s(R.string.update_skipped_msg, r.version)
    }

    /** Ajustes → «Volver a avisarme»: deshace «Omitir esta versión». */
    fun unskipUpdate() { settings.skippedVersion = null; postponedVersion = null; lastUpdateCheck = 0; checkForUpdate(quiet = true) }

    private var lastUpdateCheck = 0L
    /** Versión pospuesta con «Más tarde» en esta apertura de Repisa. */
    private var postponedVersion: String? = null
    /** Se pidió el permiso de instalar: al volver a Repisa con él concedido, la actualización sigue sola. */
    private var installAfterPermission = false
    /** APK ya descargado (si se cancela el instalador, «Actualizar» lo vuelve a abrir sin descargar otra vez). */
    private var downloadedApk: Pair<String, java.io.File>? = null

    fun installUpdate() = viewModelScope.launch {
        val r = update.value ?: return@launch
        if (updateProgress.value != null) return@launch
        val app = getApplication<android.app.Application>()
        if (!com.repisa.app.data.Updater.canInstall(app)) {
            installAfterPermission = true
            message.value = L10n.s(R.string.update_allow_install)
            runCatching { app.startActivity(com.repisa.app.data.Updater.permissionIntent(app)) }
            return@launch
        }
        installAfterPermission = false
        downloadedApk?.takeIf { it.first == r.version && it.second.exists() }?.let {
            runCatching { com.repisa.app.data.Updater.install(app, it.second) }; return@launch
        }
        updateProgress.value = 0f
        runCatching { com.repisa.app.data.Updater.download(app, r) { updateProgress.value = it } }
            .onSuccess { downloadedApk = r.version to it; runCatching { com.repisa.app.data.Updater.install(app, it) } }
            .onFailure { message.value = if (it is SecurityException) L10n.s(R.string.update_bad_signature)
                else L10n.s(R.string.update_failed, it.message ?: "") }
        updateProgress.value = null
    }

    // ------------------------------------------------------------------ Objetivos personales

    private val goalsSer = kotlinx.serialization.builtins.ListSerializer(com.repisa.app.model.Goal.serializer())
    private val logSer = kotlinx.serialization.builtins.ListSerializer(com.repisa.app.model.StatusChange.serializer())
    private val lenient = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
    val goals = MutableStateFlow(runCatching { lenient.decodeFromString(goalsSer, settings.goalsJson ?: "[]") }.getOrDefault(emptyList()))
    /** Cuándo cambió de estado cada juego (lo último 3000): con esto se cuentan «terminar», «empezar pendientes»... */
    val statusLog = MutableStateFlow(runCatching { lenient.decodeFromString(logSer, settings.statusLogJson ?: "[]") }.getOrDefault(emptyList()))
    /** Estados de la última vez (para ver qué cambió); null = volver a tomarlos sin anotar nada. */
    private var lastStatuses: Map<String, String?>? = null

    /** Al cambiar el estado automático o restaurar una copia cambian muchos estados a la vez sin que juegues: no se anotan. */
    internal fun resetStatusBaseline() { lastStatuses = null }

    private fun watchStatuses() = viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
        _games.collect { list ->
            val now = list.associate { it.id to it.playStatus?.name }
            val prev = lastStatuses
            lastStatuses = now
            if (prev == null || !loaded) return@collect
            val t = System.currentTimeMillis()
            // Solo juegos que ya estaban (los nuevos de una sincronización no cuentan como «cambio»).
            val changes = now.mapNotNull { (id, st) -> if (id in prev && prev[id] != st && st != null)
                com.repisa.app.model.StatusChange(id, prev[id], st, t) else null }
            if (changes.isEmpty()) return@collect
            val all = (statusLog.value + changes).takeLast(3000)
            statusLog.value = all
            settings.statusLogJson = kotlinx.serialization.json.Json.encodeToString(logSer, all)
        }
    }

    /** Lo que llevas de cada objetivo (se recalcula al cambiar algo). */
    val goalProgress: StateFlow<List<com.repisa.app.model.GoalProgress>> by lazy {
        combine(goals, statusLog, sessions, platinums, historyGames) { g, log, ses, plat, games ->
            g.map { com.repisa.app.model.Goals.progress(it, log, ses, plat, games) }
        }.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    }

    private fun saveGoals(list: List<com.repisa.app.model.Goal>) {
        goals.value = list
        settings.goalsJson = kotlinx.serialization.json.Json.encodeToString(goalsSer, list)
    }

    fun addGoal(type: com.repisa.app.model.GoalType, target: Int, period: com.repisa.app.model.GoalPeriod,
                title: String? = null, note: String? = null, gameIds: List<String> = emptyList()) =
        saveGoals(goals.value + com.repisa.app.model.Goal("g${System.currentTimeMillis()}", type, target.coerceIn(1, 999), period,
            title = title?.trim()?.ifBlank { null }, note = note?.trim()?.ifBlank { null }, gameIds = gameIds.distinct()))

    /** Objetivo propio sin juegos: sumar o restar lo que llevas (desde su tarjeta). */
    fun stepGoal(id: String, delta: Int) =
        saveGoals(goals.value.map { if (it.id == id) it.copy(manual = (it.manual + delta).coerceIn(0, it.target)) else it })

    fun deleteGoal(id: String) = saveGoals(goals.value.filter { it.id != id })

    /** Aviso «🎯 ¡Objetivo cumplido!» una sola vez por periodo. */
    private fun watchGoals() = viewModelScope.launch {
        goalProgress.collect { list ->
            val newly = list.filter { it.done && it.goal.doneKey != it.windowKey }
            if (newly.isEmpty()) return@collect
            saveGoals(goals.value.map { g -> newly.firstOrNull { it.goal.id == g.id }?.let { g.copy(doneKey = it.windowKey) } ?: g })
            // Al crear uno ya cumplido no se avisa (no es una novedad); sí cuando se cumple jugando.
            newly.filter { System.currentTimeMillis() - it.goal.createdAt > 5_000 }.forEach {
                message.value = "🎯 " + L10n.s(R.string.goal_done, it.goal.title ?: L10n.s(com.repisa.app.ui.goalTitleRes(it.goal.type)), it.goal.goalTarget)
            }
        }
    }

    // ------------------------------------------------------------------ Almacenamiento

    /** Ajustes → Almacenamiento (null mientras no se ha medido). */
    val storage = MutableStateFlow<com.repisa.app.data.StorageReport?>(null)
    /** «Midiendo… 12/80» mientras se mide; null al terminar. */
    val storageProgress = MutableStateFlow<String?>(null)
    /** Archivos de cada juego medido (para borrarlos sin volver a buscarlos). */
    private val romFiles = java.util.concurrent.ConcurrentHashMap<String, com.repisa.app.data.StorageScan.RomFiles>()
    private var storageJob: Job? = null

    /** Lo medido, guardado entre aperturas de Repisa (juego → sus archivos y lo que ocupan). */
    private val storageFile = java.io.File(app.filesDir, "storage_sizes.json")
    private val storageSer = kotlinx.serialization.builtins.MapSerializer(String.serializer(),
        com.repisa.app.data.StorageScan.Saved.serializer())

    /**
     * Mide lo que ocupa cada juego. Lo ya medido (también en otras veces: se guarda) se enseña al momento y solo se
     * miden los juegos nuevos o que cambiaron de archivo, varios a la vez. [force] lo vuelve a medir todo.
     */
    fun scanStorage(force: Boolean = false) {
        if (storageJob?.isActive == true) return
        storageJob = viewModelScope.launch {
            val app = getApplication<android.app.Application>()
            val emu = _games.value.filter { it.source == Source.EMULATOR }
            if (force) { romFiles.clear(); storageFile.delete() }
            else if (romFiles.isEmpty()) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val saved = com.repisa.app.data.SafeFile.read(storageFile) { lenient.decodeFromString(storageSer, it) }.orEmpty()
                emu.forEach { g -> saved[g.id]?.takeIf { it.matches(g) }?.let { romFiles[g.id] = it.toRomFiles() } }
            }
            val todo = emu.filter { !romFiles.containsKey(it.id) }
            // Lo que ya se sabe, en pantalla ya (mientras se miden los nuevos).
            if (romFiles.isNotEmpty()) storage.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { buildStorage(app) }
            if (todo.isNotEmpty()) {
                val done = java.util.concurrent.atomic.AtomicInteger(0)
                storageProgress.value = L10n.s(R.string.storage_measuring, 0, todo.size)
                val cache = com.repisa.app.data.StorageScan.Cache()
                kotlinx.coroutines.coroutineScope {
                    todo.map { g ->
                        async(kotlinx.coroutines.Dispatchers.IO) {
                            runCatching { com.repisa.app.data.StorageScan.romFiles(app, g, cache) }.getOrNull()?.let { romFiles[g.id] = it }
                            storageProgress.value = L10n.s(R.string.storage_measuring, done.incrementAndGet(), todo.size)
                        }
                    }.awaitAll()
                }
                saveStorageSizes()
            }
            storageProgress.value = null
            storage.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { buildStorage(app) }
        }
    }

    private suspend fun saveStorageSizes() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val byId = _games.value.associateBy { it.id }
        val out = romFiles.mapNotNull { (id, f) -> byId[id]?.let { id to com.repisa.app.data.StorageScan.save(it, f) } }.toMap()
        runCatching { com.repisa.app.data.SafeFile.write(storageFile, lenient.encodeToString(storageSer, out)) }
    }

    private fun buildStorage(app: android.app.Application): com.repisa.app.data.StorageReport {
        val access = com.repisa.app.launch.UsageTracker(app).hasPermission()
        val pc = launcher.gameNative()?.let { com.repisa.app.data.StorageScan.appBytes(app, it) }
        val emulators = com.repisa.app.launch.Emulators.all.flatMap { it.packages }.distinct()
            .filter { launcher.isInstalled(it) }.mapNotNull { com.repisa.app.data.StorageScan.appBytes(app, it) }
            .takeIf { it.isNotEmpty() }?.sum()
        return com.repisa.app.data.StorageReport.build(com.repisa.app.data.StorageScan.volumes(app), _games.value,
            romFiles.mapValues { it.value.bytes }, pc, emulators, access, label = { it.console.label })
    }

    /** Para las pruebas: archivos de un juego sin medirlos de verdad. */
    internal fun putRomFilesForTest(id: String, files: com.repisa.app.data.StorageScan.RomFiles) { romFiles[id] = files }

    /** Los archivos que se borrarían de un juego (para enseñarlos antes de confirmar). */
    fun romFilesOf(game: Game) = romFiles[game.id]

    /**
     * Borra la ROM de un juego (sus archivos, nunca sus partidas guardadas) y lo pasa a «Ya no están» con tus datos.
     */
    fun deleteRom(game: Game) = viewModelScope.launch {
        val app = getApplication<android.app.Application>()
        val files = romFiles[game.id] ?: return@launch
        val n = com.repisa.app.data.StorageScan.delete(app, files)
        if (n == 0) { message.value = L10n.s(R.string.storage_delete_failed, game.title); return@launch }
        romFiles.remove(game.id)
        saveStorageSizes()
        mutex.withLock { removeGamesLocked { it.id == game.id } }
        message.value = L10n.s(R.string.storage_deleted, game.title, com.repisa.app.data.formatBytes(files.bytes))
        storage.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { buildStorage(app) }
    }

    // ------------------------------------------------------------------ Copia de seguridad

    /** Guarda la copia de seguridad en el archivo que eligió el usuario. */
    fun exportBackup(uri: android.net.Uri) = viewModelScope.launch {
        val app = getApplication<android.app.Application>()
        runCatching {
            val text = backupText()
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                app.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
            }
        }.onSuccess { message.value = L10n.s(R.string.backup_saved, _games.value.size) }
            .onFailure { message.value = L10n.s(R.string.backup_failed, it.message ?: "") }
    }

    /** Lee una copia de seguridad: une la biblioteca y restaura los ajustes. */
    fun importBackup(uri: android.net.Uri) = viewModelScope.launch {
        val app = getApplication<android.app.Application>()
        runCatching {
            val text = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                app.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
            }
            val parsed = com.repisa.app.data.Backup.parse(text).let {
                com.repisa.app.data.Backup.Parsed(
                    com.repisa.app.data.Backup.restoreCovers(text, it.games, java.io.File(app.filesDir, "covers")), it.settings, it.version, it.archive,
                    it.sessions)
            }
            // Antes de tocar nada, una copia de cómo está todo ahora (por si se quiere volver atrás). Se hace después
            // de leer la copia elegida: así, aunque sea una automática, no se reescribe antes de usarla.
            if (settings.autoBackup) runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.BEFORE_RESTORE, null, force = true) }
            com.repisa.app.data.Backup.restoreSettings(parsed.settings, settings.prefsForBackup)
            mutex.withLock {
                _games.value = com.repisa.app.data.Backup.mergeLibrary(_games.value, parsed.games)
                store.save(_games.value)
                val inLibrary = _games.value.map { it.id }.toSet()
                val extra = parsed.archive.filter { it.id !in inLibrary && it.id !in archive }
                if (extra.isNotEmpty()) { archive = archive + extra.associateBy { it.id }; store.saveArchive(archive) }
            }
            if (parsed.sessions.isNotEmpty()) {
                sessions.value = com.repisa.app.data.Backup.mergeSessions(sessions.value, parsed.sessions)
                sessionLog.save(sessions.value)
            }
            // Refrescar lo que depende de los ajustes recién restaurados.
            hidden.value = settings.hiddenGames
            ShelfTheme.custom = CustomTheme.decode(settings.customTheme).build()
            ShelfTheme.current = ShelfTheme.of(settings.shelfTheme)
            wishlistOn.value = settings.wishlistShelf
            wishSort.value = settings.wishlistSort
            autoBackupOn.value = settings.autoBackup
            // Estados (orden, colores, automático) y colecciones (también las inteligentes) de la copia.
            com.repisa.app.model.StatusRules.order = com.repisa.app.model.StatusRules.parseOrder(settings.statusOrder)
            com.repisa.app.model.StatusRules.colors = com.repisa.app.model.StatusRules.parseColors(settings.statusColors)
            com.repisa.app.model.StatusRules.auto = settings.autoStatus
            resetStatusBaseline()
            goals.value = runCatching { lenient.decodeFromString(goalsSer, settings.goalsJson ?: "[]") }.getOrDefault(emptyList())
            statusLog.value = runCatching { lenient.decodeFromString(logSer, settings.statusLogJson ?: "[]") }.getOrDefault(emptyList())
            backlogSnapshots.value = runCatching { kotlinx.serialization.json.Json.decodeFromString(snapSer, settings.backlogSnapshotsJson ?: "{}") }.getOrDefault(emptyMap())
            loadCollections().let { list -> collections.value = list; _options.update { it.copy(collections = list) } }
            com.repisa.app.data.WishlistJob.schedule(app)
            onboarding.value = !settings.onboardingDone
            ratingScale.value = runCatching { com.repisa.app.model.RatingScale.valueOf(settings.ratingScale) }.getOrDefault(ratingScale.value)
            compactList.value = settings.compactList
            _options.update { it.copy(
                sort = runCatching { SortMode.valueOf(settings.sortMode) }.getOrDefault(it.sort),
                group = runCatching { GroupMode.valueOf(settings.groupMode) }.getOrDefault(it.group),
            ) }
            customGenres.value = settings.customGenres.also { com.repisa.app.model.Genres.custom = it }
            parsed.settings["language"]?.let { el ->
                val tag = runCatching { (el as kotlinx.serialization.json.JsonObject)["v"]?.let { (it as kotlinx.serialization.json.JsonPrimitive).content } }.getOrNull()
                com.repisa.app.i18n.AppLanguage.fromTag(tag)?.takeIf { it != L10n.current }?.let { L10n.setLanguage(app, it) }
            }
            parsed.games.size
        }.onSuccess { message.value = L10n.s(R.string.backup_restored, it) }
            .onFailure { message.value = L10n.s(R.string.backup_failed, it.message ?: "") }
    }

    init {
        com.repisa.app.model.StatusRules.auto = settings.autoStatus
        com.repisa.app.ui.ThemeImage.load(app)
        ShelfTheme.custom = CustomTheme.decode(settings.customTheme).build()
        ShelfTheme.current = ShelfTheme.of(settings.shelfTheme)
        com.repisa.app.model.StatusRules.order = com.repisa.app.model.StatusRules.parseOrder(settings.statusOrder)
        com.repisa.app.model.StatusRules.colors = com.repisa.app.model.StatusRules.parseColors(settings.statusColors)
    }

    /** Color de un estado (null = volver al de serie; [st] null = todos al de serie). */
    fun setStatusColor(st: com.repisa.app.model.PlayStatus?, color: Long?) {
        val rules = com.repisa.app.model.StatusRules
        val now = when {
            st == null -> emptyMap()
            color == null || color == st.defaultColor -> rules.colors - st
            else -> rules.colors + (st to color)
        }
        rules.colors = now
        settings.statusColors = rules.formatColors(now)
    }

    /** «Dejar fuera de…» de un juego (su ficha; solo en Terminado, 100 %, Abandonado y No aplica). */
    fun setExcludeFrom(game: Game, set: Set<com.repisa.app.model.ExcludeFrom>) =
        updateGame(game.copy(excludeFrom = com.repisa.app.model.ExcludeFrom.entries.filter { it in set }.map { it.name }))

    /** Cambia el orden de las repisas por estado. */
    fun setStatusOrder(order: List<com.repisa.app.model.PlayStatus>) {
        com.repisa.app.model.StatusRules.order = order
        settings.statusOrder = order.joinToString(",") { it.name }
        _options.update { it.copy(rev = it.rev + 1) }
    }

    /** Repisas plegadas: solo se ve la placa con el nombre; se despliegan tocándola. */
    val collapsed = MutableStateFlow(settings.collapsedShelves)
    fun toggleCollapsed(key: String) {
        val now = collapsed.value.let { if (key in it) it - key else it + key }
        settings.collapsedShelves = now
        collapsed.value = now
    }

    /** Activa o desactiva el estado automático y vuelve a dibujar las repisas. */
    fun setAutoStatus(on: Boolean) {
        settings.autoStatus = on
        resetStatusBaseline()
        com.repisa.app.model.StatusRules.auto = on
        _options.update { it.copy(rev = it.rev + 1) } // reconstruir «Repisas por estado»
    }

    /** Juegos quitados de la repisa por el usuario. */
    val hidden = MutableStateFlow(settings.hiddenGames)

    /** Quita el juego (y sus copias) de la repisa; no vuelve al sincronizar. */
    fun hideGame(game: Game) {
        settings.hiddenGames = settings.hiddenGames + game.id + game.copyIds
        hidden.value = settings.hiddenGames
        selectedId.value = null
        message.value = L10n.s(R.string.msg_hidden, game.title)
    }

    /** Borrar para siempre un juego que ya no está: se olvida también todo lo tuyo de él. */
    fun forgetGame(game: Game) = viewModelScope.launch {
        mutex.withLock {
            archive = archive - game.id - game.copyIds.toSet()
            store.saveArchive(archive)
        }
        selectedId.value = null
        message.value = L10n.s(R.string.msg_forgotten, game.title)
    }

    fun unhideAll() {
        settings.hiddenGames = emptySet()
        hidden.value = emptySet()
    }

    /** Lista de deseos de Steam (ver [refreshWishlist]). */
    val wishlist = MutableStateFlow<List<com.repisa.app.sources.WishItem>>(emptyList())
    val wishlistOn = MutableStateFlow(settings.wishlistShelf)
    /** Orden de la repisa de la lista de deseos (ver [Settings.wishlistSort]). */
    val wishSort = MutableStateFlow(settings.wishlistSort)
    fun setWishSort(s: String) { settings.wishlistSort = s; wishSort.value = s }
    /** true mientras se vuelve a consultar la lista de deseos desde su repisa. */
    val wishRefreshing = MutableStateFlow(false)
    fun refreshWishlistNow() = viewModelScope.launch {
        if (wishRefreshing.value) return@launch
        wishRefreshing.value = true
        try { refreshWishlist(quiet = false) } finally { wishRefreshing.value = false }
    }
    /** Precio de cada caja de la lista de deseos, por id de juego («wish:<appid>»). */
    val wishPrices: StateFlow<Map<String, com.repisa.app.sources.WishItem>> = wishlist
        .map { l -> l.associateBy { "wish:${it.appId}" } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
    /** Registro de partidas (calendario y resumen del año). */
    val sessions = MutableStateFlow<List<com.repisa.app.data.PlaySession>>(emptyList())
    private val sessionLog = com.repisa.app.data.SessionLog(app)
    private val wishStore = com.repisa.app.data.WishlistStore(app)

    private val archiveFlow = MutableStateFlow<Map<String, Game>>(emptyMap())

    /**
     * Los que ya no están (borrados de la consola o que la cuenta ya no devuelve) y tienen algo tuyo: se ven apagados en
     * su repisa «Ya no están» y siguen contando en calificaciones, estadísticas, logros y calendario.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val goneGames: StateFlow<List<Game>> = combine(archiveFlow, hidden, _games) { a, h, g -> Triple(a, h, g) }
        .mapLatest { (a, h, g) ->
            if (a.isEmpty()) return@mapLatest emptyList()
            // Nunca uno que también esté en la biblioteca (no cuenta dos veces en horas ni estadísticas).
            val present = g.mapTo(HashSet(g.size)) { it.id }
            a.values.filter { it.id !in h && it.id !in present }.map { it.copy(gone = true) }.sortedBy { it.sortKey }
        }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Biblioteca tal como se muestra: copias del mismo juego unidas en una sola caja. */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val displayGames: StateFlow<List<Game>> = combine(_games, hidden) { g, h -> g to h }
        .mapLatest { (g, h) -> Copies.merge(if (h.isEmpty()) g else g.filter { it.id !in h }) }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Todo tu historial: lo que hay en las repisas y lo que ya no está. Para estadísticas, logros, tu año y horas
     * totales: borrar un juego para hacer sitio no borra lo que jugaste.
     */
    val historyGames: StateFlow<List<Game>> = combine(displayGames, goneGames) { a, b -> if (b.isEmpty()) a else a + b }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // También se reconstruye al cambiar de idioma (los títulos de las repisas están traducidos).
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val baseShelves: StateFlow<List<ShelfGroup>> = combine(displayGames, _options, L10n.version, goneGames) { g, o, _, gone -> Triple(g, o, gone) }
        .mapLatest { (g, o, gone) -> buildShelves(g, o) + listOfNotNull(goneShelf(gone, o)) }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Repisas con la «Lista de deseos» de Steam al final (si está activada). */
    val shelves: StateFlow<List<ShelfGroup>> = combine(baseShelves, wishlist, _options, wishlistOn, wishSort) { base, wish, o, on, sort ->
        if (!on || wish.isEmpty() || (o.source != null && o.source != Source.STEAM)) return@combine base
        val q = o.query.trim().lowercase()
        val items = wish.filter { q.isEmpty() || it.name.lowercase().contains(q) }.let { l ->
            // Los que no tienen precio (gratis, sin salir...) siempre al final al ordenar por precio o descuento.
            when (sort) {
                "NAME" -> l.sortedBy { it.name.lowercase() }
                "PRICE_DESC" -> l.sortedWith(compareBy<com.repisa.app.sources.WishItem> { it.priceCents == null }.thenByDescending { it.priceCents ?: 0 })
                "PRICE_ASC" -> l.sortedWith(compareBy<com.repisa.app.sources.WishItem> { it.priceCents == null }.thenBy { it.priceCents ?: 0 })
                "DISCOUNT" -> l.sortedWith(compareByDescending<com.repisa.app.sources.WishItem> { it.discountPct }.thenBy { it.name.lowercase() })
                else -> l
            }
        }
        if (items.isEmpty()) return@combine base
        val onSale = items.count { it.discountPct > 0 }
        // «Ya no están» siempre al final, después de la lista de deseos.
        val (gone, rest) = base.partition { it.key == GONE_SHELF }
        rest + ShelfGroup(
            "⭐ " + L10n.s(R.string.wish_shelf),
            L10n.games(items.size) + if (onSale > 0) " · " + L10n.s(R.string.wish_on_sale, onSale) else "",
            items.map { it.toGame() }, key = "wishlist",
        ) + gone
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var enrichJob: Job? = null
    private var loaded = false
    private val libraryLoaded = kotlinx.coroutines.CompletableDeferred<Unit>()
    private var syncJob: Job? = null

    /** Juegos que salieron de la biblioteca, guardados con tus datos (ver [LibraryStore.loadArchive]). */
    private var archive: Map<String, Game>
        get() = archiveFlow.value
        set(v) { archiveFlow.value = v }

    /** Quita juegos de la biblioteca guardando antes lo tuyo de cada uno. Llamar con [mutex] tomado. */
    private suspend fun removeGamesLocked(remove: (Game) -> Boolean) {
        val (gone, kept) = _games.value.partition(remove)
        val worth = gone.filter { it.hasPersonalData }
        if (worth.isNotEmpty()) {
            archive = archive + worth.associateBy { it.id }
            store.saveArchive(archive)
        }
        _games.value = kept
        store.save(kept)
    }

    init {
        viewModelScope.launch {
            _games.value = store.load()
            archive = store.loadArchive()
            sessions.value = sessionLog.load()
            wishlist.value = wishStore.load()
            loaded = true
            libraryLoaded.complete(Unit)
            watchStatuses(); watchGoals(); watchBacklog(); watchAutoBackup()
            // Las sagas se quitaron: fuera lo que guardaban.
            runCatching { settings.forgetSagas(); java.io.File(app.filesDir, "series.json").delete() }
            // Recuerdos: fuera los viejos y los restos (en segundo plano).
            launch(kotlinx.coroutines.Dispatchers.IO) { runCatching { com.repisa.app.data.Recaps.cleanup(app) } }
            if (!autoSync()) startEnrichment()
        }
    }

    fun hasAnySource() = settings.steamConfigured || epic.isLoggedIn ||
        hasEmulatorSources() || (settings.androidGames && _games.value.any { it.source == Source.ANDROID })

    /** Carpetas o frontends elegidos, o ARMSX3 instalado (sus juegos de PS3 instalados no tienen carpeta). */
    private fun hasEmulatorSources() = settings.hasEmulatorSources || launcher.armsx3() != null

    // ------------------------------------------------------------------ Vista

    fun setSort(s: SortMode) { settings.sortMode = s.name; _options.update { it.copy(sort = s) } }
    fun setGroup(g: GroupMode) { settings.groupMode = g.name; _options.update { it.copy(group = g) } }
    fun setSource(s: Source?) = _options.update { it.copy(source = s) }
    fun setQuery(q: String) = _options.update { it.copy(query = q) }
    /** Mostrar solo los juegos de una consola (null = todas). */
    fun setConsoleFilter(id: String?) = _options.update { it.copy(console = id) }
    /** Sala «Mis consolas» abierta. */
    val consolesRoom = MutableStateFlow(false)
    /** Pide volver a Estadísticas (al salir del filtro por consola, se vuelve a «Mis consolas»). */
    val reopenStats = MutableStateFlow(false)
    /** Quitar el filtro por consola y volver a «Mis consolas», de donde se eligió. */
    fun closeConsoleFilter() { setConsoleFilter(null); consolesRoom.value = true; reopenStats.value = true }

    private fun matches(g: Game, o: ViewOptions, q: String) =
        (o.source == null || g.source == o.source || o.source in g.groupSources) &&
            (o.console == null || g.consoleId == o.console) &&
            (q.isEmpty() || g.title.lowercase().contains(q) || g.developer?.lowercase()?.contains(q) == true ||
                g.otherTitles.any { it.lowercase().contains(q) } ||
                g.genres.any { it.lowercase().contains(q) } || g.console.name.lowercase().contains(q))

    /** La repisa «Ya no están», al final (con los mismos filtros y la misma búsqueda que las demás). */
    private fun goneShelf(gone: List<Game>, o: ViewOptions): ShelfGroup? {
        val q = o.query.trim().lowercase()
        val list = gone.filter { matches(it, o, q) }.takeIf { it.isNotEmpty() } ?: return null
        return ShelfGroup("📦 " + L10n.s(R.string.shelf_gone), L10n.s(R.string.shelf_gone_sub, L10n.games(list.size)), list, GONE_SHELF)
    }

    private fun buildShelves(all: List<Game>, o: ViewOptions): List<ShelfGroup> {
        val q = o.query.trim().lowercase()
        val filtered = all.filter { g -> matches(g, o, q) }
        // El nombre para ordenar se calcula una vez por juego (antes, en cada comparación: miles de veces).
        class K(val g: Game) { val key = g.sortKey }
        val byKey = compareBy<K> { it.key }
        val sorted = filtered.map(::K).sortedWith(when (o.sort) {
            SortMode.ALPHA -> byKey
            SortMode.PLAYTIME -> compareByDescending<K> { it.g.totalMinutes }.then(byKey)
            SortMode.RECENT -> compareByDescending<K> { it.g.lastPlayedAny ?: 0 }.then(byKey)
            SortMode.YEAR -> compareBy<K> { it.g.releaseYear ?: 9999 }.then(byKey)
            SortMode.CONSOLE -> compareBy<K> { it.g.console.year }.thenBy { it.g.console.name }.then(byKey)
            SortMode.RATING -> compareByDescending<K> { it.g.rating?.overall ?: -1f }.then(byKey)
            SortMode.METACRITIC -> compareByDescending<K> { it.g.metascore ?: -1 }.then(byKey)
            SortMode.ACHIEVEMENTS -> compareByDescending<K> { k ->
                k.g.achTotal?.takeIf { it > 0 }?.let { (k.g.achUnlocked ?: 0).toFloat() / it } ?: -1f
            }.then(byKey)
        }).map { it.g }
        fun group(title: String, games: List<Game>, key: String = "grp:${o.group.name}:$title", consoleId: String? = null) =
            ShelfGroup(title, "${L10n.games(games.size)} · ${hours(games)}", games, key, consoleId)

        // «Seguir jugando»: los últimos jugados (90 días), arriba del todo, sin buscar.
        val cont = if (o.continueShelf && q.isEmpty()) {
            val since = System.currentTimeMillis() - 90L * 86_400_000
            // Sin los que quitaste (salvo que los hayas vuelto a jugar después); la balda solo muestra los que caben en una.
            sorted.filter { g ->
                val last = g.lastPlayedAny ?: 0
                last > since && (listOf(g.id) + g.copyIds).none { id -> (o.continueHidden[id] ?: -1L) >= last }
            }.sortedByDescending { it.lastPlayedAny }.take(20)
        } else emptyList()
        val head = if (cont.isEmpty()) emptyList() else listOf(ShelfGroup(L10n.s(R.string.shelf_continue), L10n.s(R.string.shelf_continue_sub), cont, "continue"))

        // Colecciones propias («Probar», «Prioridad»...), como en la biblioteca de Steam: arriba, tras «Seguir jugando».
        // Las inteligentes (✨) se rellenan solas con sus reglas.
        val now = System.currentTimeMillis()
        val own = if (q.isEmpty()) o.collections.mapNotNull { c ->
            val inside = c.rule?.matcher(now)?.let { m -> sorted.filter(m) } ?: sorted.filter { c.id in it.collections }
            inside.takeIf { it.isNotEmpty() }?.let { group((if (c.smart) "✨ " else "📂 ") + c.name, it, "col:${c.id}") }
        } else emptyList()

        return head + own + when (o.group) {
            GroupMode.NONE -> if (sorted.isEmpty()) emptyList() else listOf(group(MY_COLLECTION, sorted))
            GroupMode.GENRE -> {
                val map = linkedMapOf<String, MutableList<Game>>()
                val none = L10n.s(R.string.shelf_no_genre)
                sorted.forEach { g -> g.genres.map(L10n::genre).ifEmpty { listOf(none) }.forEach { map.getOrPut(it) { mutableListOf() } += g } }
                map.entries.sortedWith(compareBy<Map.Entry<String, MutableList<Game>>> { it.key == none }.thenByDescending { it.value.size })
                    .map { group(it.key, it.value) }
            }
            GroupMode.CONSOLE -> sorted.groupBy { it.consoleId }.entries
                .sortedWith(compareBy({ Consoles.byId(it.key).year }, { Consoles.byId(it.key).name }))
                .map { group(Consoles.byId(it.key).let { c -> if (c.id == "pc") "PC" else if (c.id == "other") c.label else "${c.maker} · ${c.name}" }, it.value,
                    consoleId = it.key) }
            GroupMode.DEVELOPER -> {
                // Estudios unificados (ATLUS = Atlus = Atlus Co., Ltd.); un juego de dos estudios va en los dos.
                val unknownKey = "\u0000"
                val byKey = linkedMapOf<String, MutableList<Game>>()
                val names = hashMapOf<String, MutableList<String>>()
                sorted.forEach { g ->
                    val studios = com.repisa.app.model.Studios.split(g.developer)
                    if (studios.isEmpty()) byKey.getOrPut(unknownKey) { mutableListOf() } += g
                    studios.forEach { st ->
                        val k = com.repisa.app.model.Studios.key(st)
                        byKey.getOrPut(k) { mutableListOf() } += g
                        names.getOrPut(k) { mutableListOf() } += st
                    }
                }
                byKey.entries.sortedWith(compareBy<Map.Entry<String, MutableList<Game>>> { it.key == unknownKey }
                    .thenByDescending { it.value.size }.thenBy { it.key })
                    .map { (k, games) ->
                        group(if (k == unknownKey) L10n.s(R.string.shelf_unknown_studio) else com.repisa.app.model.Studios.display(names.getValue(k)), games)
                    }
            }
            GroupMode.SOURCE -> sorted.groupBy { it.source }.entries.sortedBy { it.key.ordinal }
                .map { group(it.key.label, it.value) }
            GroupMode.DECADE -> sorted.groupBy { it.releaseYear?.let { y -> y / 10 * 10 } ?: 9999 }.entries
                .sortedBy { it.key }
                .map { group(if (it.key == 9999) L10n.s(R.string.shelf_unknown_year) else L10n.s(R.string.shelf_decade, it.key), it.value) }
            GroupMode.STATUS -> sorted.groupBy { it.playStatus }.entries
                .sortedBy { e -> e.key?.let { com.repisa.app.model.StatusRules.order.indexOf(it) } ?: 99 }
                .map { group(it.key?.let { st -> "${st.icon} ${st.label}" } ?: L10n.s(R.string.shelf_no_status), it.value) }
            GroupMode.FAVORITES -> sorted.partition { it.favorite }.let { (fav, rest) ->
                listOfNotNull(fav.takeIf { it.isNotEmpty() }?.let { group(L10n.s(R.string.shelf_favorites), it) },
                    rest.takeIf { it.isNotEmpty() }?.let { group(L10n.s(R.string.shelf_rest), it) })
            }
        }
    }

    private fun hours(games: List<Game>): String {
        val m = games.sumOf { it.totalMinutes }
        return if (m < 60) "$m min" else "${m / 60} h"
    }

    // ------------------------------------------------------------------ Sincronización

    fun syncAll(quiet: Boolean = false) {
        if (syncJob?.isActive == true) return
        syncJob = viewModelScope.launch {
            enrichJob?.cancel()
            settings.lastAutoSync = System.currentTimeMillis()
            val before = _games.value.associate { it.id to it.totalMinutes }
            val errors = mutableListOf<String>()
            if (settings.steamConfigured) syncSource(Source.STEAM, quiet)?.let(errors::add)
            if (epic.isLoggedIn) syncSource(Source.EPIC, quiet)?.let(errors::add)
            if (hasEmulatorSources()) syncSource(Source.EMULATOR, quiet)?.let(errors::add)
            if (settings.androidGames) syncSource(Source.ANDROID, quiet)?.let(errors::add)
            if (settings.steamConfigured && settings.wishlistShelf) refreshWishlist(quiet = true)
            if (errors.isNotEmpty()) message.value = errors.joinToString("\n")
            else if (!hasAnySource()) message.value = L10n.s(R.string.msg_connect_sources)
            else if (quiet) {
                // Resumen de lo que cambió desde la última vez (p. ej. horas jugadas en Steam desde el PC).
                val changed = _games.value.filter { g -> before[g.id]?.let { g.totalMinutes > it } == true }
                if (changed.isNotEmpty()) {
                    val mins = changed.sumOf { it.totalMinutes - (before[it.id] ?: 0) }
                    val names = changed.take(3).joinToString(", ") { it.title }
                    message.value = L10n.s(R.string.msg_time_updated,
                        if (changed.size > 3) L10n.s(R.string.msg_and_more, names, changed.size - 3) else names, formatPlaytime(mins))
                }
            }
            status.value = null
            startEnrichment()
        }
    }

    /**
     * Sincroniza solo si hace un rato que no se hace (al abrir la app o volver a ella),
     * para que las horas de Steam, Epic y emuladores estén siempre al día.
     * Devuelve true si lanzó una sincronización.
     */
    fun autoSync(): Boolean {
        if (!loaded || !hasAnySource()) return false
        if (System.currentTimeMillis() - settings.lastAutoSync < 10 * 60_000L && _games.value.isNotEmpty()) return false
        syncAll(quiet = true)
        return true
    }

    /** "Switch → Eden · DS → melonDS": emuladores con los que se abrirá cada sistema. */
    private fun detectedEmulators(consoles: Set<String>): String? {
        val found = launcher.detected(consoles)
        if (found.isEmpty()) return null
        return L10n.s(R.string.msg_emus_detected, found.entries.joinToString(" · ") { (id, pkg) ->
            "${com.repisa.app.model.Consoles.byId(id).name} → ${launcher.appLabel(pkg)}"
        })
    }

    /** Resumen de la última lectura de ES-DE/Cocoon (se muestra en Ajustes → Emuladores). */
    val frontendReport = MutableStateFlow(settings.frontendReport)

    fun syncOne(source: Source) = viewModelScope.launch {
        enrichJob?.cancel()
        syncSource(source)?.let { message.value = it }
        status.value = null
        startEnrichment()
    }

    /** Devuelve un mensaje de error o null. */
    private suspend fun syncSource(source: Source, quiet: Boolean = false): String? {
        status.value = L10n.s(R.string.status_syncing, source.label)
        return try {
            val known = _games.value.associateBy { it.id }
            var complete = true
            val fresh: List<Game> = when (source) {
                Source.STEAM -> steamSource().let { src ->
                    src.fetchGames().also {
                        src.familyError?.let { e -> if (!quiet) message.value = L10n.s(R.string.msg_family_error, e) }
                        src.familyError?.let { e -> com.repisa.app.data.Health.fail(com.repisa.app.data.Health.STEAM_FAMILY, e) }
                            ?: com.repisa.app.data.Health.ok(com.repisa.app.data.Health.STEAM_FAMILY)
                    }
                }
                Source.EPIC -> epic.fetchGames(known)
                Source.EMULATOR -> EmulatorSource(getApplication(), settings).let { src ->
                    src.fetchGames { status.value = it }.also { complete = src.complete }
                }.also { frontendReport.value = settings.frontendReport }
                Source.ANDROID -> kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    com.repisa.app.sources.AndroidGames.games(getApplication(), settings.androidAdded, settings.androidRemoved)
                }
            }
            applySync(source, fresh, complete)
            // Juegos de Android: sus partidas exactas (Android anota cuándo entra y sale cada app) para el calendario.
            if (source == Source.ANDROID) addAndroidPlays(fresh)
            // Diagnóstico: la fuente respondió (con cuántos juegos) y, en emuladores, si se pudieron leer todas las carpetas.
            com.repisa.app.data.Health.ok(healthOf(source), L10n.games(fresh.size))
            if (source == Source.EMULATOR) {
                if (complete) com.repisa.app.data.Health.ok(com.repisa.app.data.Health.FOLDERS)
                else com.repisa.app.data.Health.fail(com.repisa.app.data.Health.FOLDERS, "folders_unreadable")
            }
            if (!quiet) message.value = L10n.s(R.string.msg_sync_count, source.label, fresh.size) +
                if (source == Source.EMULATOR) detectedEmulators(fresh.map { it.consoleId }.toSet())?.let { "\n$it" }.orEmpty() else ""
            null
        } catch (e: Exception) {
            com.repisa.app.data.Health.fail(healthOf(source), e)
            "${source.label}: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun healthOf(source: Source) = when (source) {
        Source.STEAM -> com.repisa.app.data.Health.STEAM
        Source.EPIC -> com.repisa.app.data.Health.EPIC
        Source.EMULATOR -> com.repisa.app.data.Health.EMULATORS
        Source.ANDROID -> com.repisa.app.data.Health.ANDROID
    }

    /**
     * Partidas de los juegos de Android desde la última vez (Android guarda el detalle de unos días): cada vez que el
     * juego estuvo en pantalla, aunque se abriera fuera de Repisa. Sin repetir las ya anotadas.
     */
    private suspend fun addAndroidPlays(games: List<Game>) {
        val app = getApplication<android.app.Application>()
        val byPkg = games.associateBy { com.repisa.app.sources.AndroidGames.pkgOf(it.id) }
        if (byPkg.isEmpty()) return
        val now = System.currentTimeMillis()
        val from = maxOf(settings.androidPlaysAt, now - 10L * 86_400_000L)
        val plays = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.repisa.app.sources.AndroidGames.recentPlays(app, byPkg.keys, from, now)
        }
        // La que sigue en curso (el juego aún en pantalla) se anota la próxima vez, ya terminada.
        val done = plays.filter { it.end < now - 60_000L }
        val known = sessions.value.filter { it.gameId.startsWith("android:") }
        val fresh = done.mapNotNull { p ->
            val g = byPkg[p.pkg] ?: return@mapNotNull null
            if (known.any { it.gameId == g.id && kotlin.math.abs(it.start - p.start) < 120_000L }) null
            else com.repisa.app.data.PlaySession(g.id, g.title, g.consoleId, p.start, p.minutes, measured = true)
        }
        if (fresh.isNotEmpty()) addSessions(fresh)
        settings.androidPlaysAt = (done.maxOfOrNull { it.end } ?: from).coerceAtLeast(settings.androidPlaysAt)
    }

    /**
     * Junta lo que acaba de devolver una fuente con la biblioteca: actualiza, añade, recupera lo guardado de los que
     * vuelven (también con otro nombre de archivo) y, si la lectura fue completa, pasa a «Ya no están» los que faltan.
     */
    internal suspend fun applySync(source: Source, fresh: List<Game>, completeIn: Boolean) {
        // Una fuente que tenía juegos y ahora no devuelve ninguno: casi seguro un fallo (sin permiso, sin conexión,
        // tarjeta sacada), no que se hayan borrado todos. No se quita nada de la repisa.
        val complete = completeIn && !(fresh.isEmpty() && _games.value.any { it.source == source })
        mutex.withLock {
            val current = _games.value.associateBy { it.id }
            // Un juego que vuelve (cuenta vinculada otra vez) recupera su estado, nota, notas, colecciones...
            // Y si vuelve con otro nombre de archivo (otra descarga), se reconoce por el título en la misma consola.
            val renamed = if (source == Source.EMULATOR) com.repisa.app.data.GoneMatch.renamed(fresh, current, archive, leaving = complete) else emptyMap()
            val restored = fresh.filter { current[it.id] == null && (archive[it.id] != null || it.id in renamed) }.map { it.id }.toSet()
            val merged = fresh.map { f ->
                val m = mergeGame(current[f.id] ?: archive[f.id] ?: renamed[f.id], f)
                // Con otro nombre de archivo: se queda el título que ya tenía (el bonito, no el del archivo nuevo).
                renamed[f.id]?.let { old -> m.copy(title = old.title) } ?: m
            }.map { g ->
                // Pendiente o pausado y con horas nuevas (jugado en el PC, en Steam o en Epic): pasa a «Jugando».
                val before = current[g.id]?.totalMinutes
                if ((g.status == com.repisa.app.model.PlayStatus.BACKLOG.name || g.status == com.repisa.app.model.PlayStatus.PAUSED.name) &&
                    before != null && g.totalMinutes > before)
                    g.copy(status = com.repisa.app.model.PlayStatus.PLAYING.name) else g
            }
            // Horas nuevas que trae la fuente (jugado en el PC, en Steam...): se anotan como partida para el calendario,
            // salvo que Repisa ya midiera esa partida hace poco.
            val now = System.currentTimeMillis()
            val recent = sessions.value.filter { it.measured && now - it.end < 6 * 3_600_000L }.map { it.gameId }.toSet()
            val newSessions = merged.mapNotNull { g ->
                val old = current[g.id] ?: return@mapNotNull null
                val delta = g.playtimeMinutes - old.playtimeMinutes
                if (delta <= 0 || g.id in recent || g.source == Source.ANDROID) null
                else com.repisa.app.data.PlaySession(g.id, g.title, g.consoleId, now - delta * 60_000L, delta, measured = false)
            }
            if (newSessions.isNotEmpty()) addSessions(newSessions)
            val freshIds = merged.map { it.id }.toSet()
            // Lo que la fuente ya no devuelve sale de la repisa (juego desinstalado, ROM borrada...), pero lo tuyo
            // se guarda por si vuelve.
            if (complete) removeGamesLocked { it.source == source && it.id !in freshIds }
            _games.value = _games.value.filter { it.id !in freshIds } + merged
            store.save(_games.value)
            if (restored.isNotEmpty()) {
                archive = archive - restored - renamed.values.map { it.id }.toSet()
                store.saveArchive(archive)
            }
            // Las partidas del calendario del archivo de antes pasan al de ahora.
            if (renamed.isNotEmpty()) {
                val moved = renamed.entries.associate { (newId, old) -> old.id to newId }
                sessions.value = sessions.value.map { se -> moved[se.gameId]?.let { se.copy(gameId = it) } ?: se }
                sessionLog.save(sessions.value)
                // Y la lista de logros guardada (con sus fechas), los marcados a mano y los de Repisa.
                moved.forEach { (oldId, newId) -> achievementStore.moveTo(oldId, newId) }
            }
        }
    }

    private suspend fun steamSource(): SteamSource {
        val key = settings.steamApiKey
        val user = settings.steamUser
        if (key != null && user != null) return SteamSource.withApiKey(key, user)
        val id = settings.steamLinkedId ?: error("No hay ninguna cuenta de Steam vinculada")
        val token = SteamLogin.token(settings)
            ?: error(L10n.s(R.string.err_steam_session) + (SteamLogin.lastProblem?.let { " ($it)" } ?: ""))
        return SteamSource.withToken(token, id)
    }

    /** Se llama cuando el usuario termina de iniciar sesión en la web de Steam. */
    fun steamLinked() = viewModelScope.launch {
        status.value = L10n.s(R.string.status_linking_steam)
        try {
            val token = SteamLogin.token(settings)
                ?: error("Steam no confirmó la sesión" + (SteamLogin.lastProblem?.let { " ($it)" } ?: ""))
            val id = SteamLogin.steamIdFromToken(token) ?: error("no se pudo leer el SteamID")
            settings.steamLinkedId = id
            settings.steamLinkedName = SteamLogin.profileName(id)
            message.value = L10n.s(R.string.msg_steam_linked) + (settings.steamLinkedName?.let { ": $it" } ?: "")
            syncSource(Source.STEAM)?.let { message.value = it }
            startEnrichment()
        } catch (e: Exception) {
            message.value = L10n.s(R.string.msg_steam_link_failed, e.message ?: "")
        } finally {
            status.value = null
        }
    }

    fun steamUnlink() = viewModelScope.launch {
        settings.steamLinkedId = null
        settings.steamLinkedName = null
        settings.steamApiKey = null
        settings.steamUser = null
        SteamLogin.clearSession(settings)
        mutex.withLock { removeGamesLocked { it.source == Source.STEAM } }
    }

    /** Busca portadas y datos que faltan, de uno en uno y en segundo plano. */
    fun startEnrichment(force: Boolean = false) {
        if (enrichJob?.isActive == true) return
        enrichJob = viewModelScope.launch {
            if (force) mutex.withLock { _games.update { list -> list.map { if (it.userEdited) it else it.copy(metaFetched = false) } } }
            // Tras mejorar la búsqueda de género, estudio y año, repasar una vez los juegos a los que les falta algo.
            if (settings.factsPass < FACTS_PASS) {
                mutex.withLock {
                    _games.update { list -> list.map { g ->
                        if (g.genres.isEmpty() || g.developer == null || g.releaseYear == null) g.copy(factsFetched = false) else g
                    } }
                }
                settings.factsPass = FACTS_PASS
            }
            androidCoversFromLibrary()
            // Revisión de géneros (una vez, tras actualizar a la versión que los mejora): la parte rápida, ya.
            val genreReview = settings.genrePass < GENRE_PASS
            val fastOk = !genreReview || genrePassFast()
            // Primero los juegos sin género (lo que más se nota), luego el resto.
            val pending = _games.value.filter { metadata.needsWork(it) }.sortedBy { it.genres.isNotEmpty() }
            pending.forEachIndexed { i, g ->
                waitWhilePlaying()
                status.value = L10n.s(R.string.status_metadata, i + 1, pending.size)
                val enriched = runCatching { metadata.enrich(g) }.getOrElse { g.copy(metaFetched = true) }
                replace(enriched, save = i % 10 == 9 || i == pending.lastIndex)
            }
            status.value = null
            // La parte lenta del repaso de géneros (Epic), cuando ya está todo lo demás.
            if (genreReview && genrePassEpic() && fastOk) settings.genrePass = GENRE_PASS
            achievementsPass()
            // Tras actualizar la app con buscadores de carátulas nuevos, repasar una vez los juegos que no tienen.
            if (settings.coverPass < COVER_PASS) {
                missingCoversPass(quiet = true, upgradeAndroid = true)
                settings.coverPass = COVER_PASS
            }
        }
    }

    /**
     * Repaso de géneros, primera parte (rápida): normaliza los guardados («Gacha game» → Gacha), pone a los de Steam
     * los géneros de las etiquetas de la comunidad (de 50 en 50) y deja marcados para buscar los que no tienen
     * género y los de emulador sin identidad (para reconocer sus títulos en español e inglés). Lo puesto a mano no se toca.
     */
    private suspend fun genrePassFast(): Boolean {
        mutex.withLock {
            _games.update { list -> list.map { g ->
                val genres = com.repisa.app.model.Genres.normalize(g.genres, keepUnknown = g.userEdited)
                val redo = genres.isEmpty() || (!g.userEdited && g.source == Source.EMULATOR && g.wikidataId == null)
                g.copy(genres = genres, factsFetched = g.factsFetched && !redo, idChecked = g.idChecked && !redo,
                    // Lo que no se encontró en Steam antes se vuelve a intentar con la búsqueda mejorada.
                    steamChecked = g.steamChecked && g.steamMatch != null)
            } }
        }
        status.value = L10n.s(R.string.status_genres_steam)
        val steamIds = _games.value.filter { !it.userEdited && it.source == Source.STEAM }
            .mapNotNull { g -> g.id.removePrefix("steam:").toLongOrNull()?.let { g.id to it } }.toMap()
        val r = com.repisa.app.sources.SteamSource.tagGenres(steamIds.values.toList())
        mutex.withLock {
            _games.update { list -> list.map { g -> steamIds[g.id]?.let(r.genres::get)?.let { g.copy(genres = it) } ?: g } }
            store.save(_games.value)
        }
        status.value = null
        return !r.failed
    }

    /**
     * Repaso de géneros, segunda parte (lenta, al final): los juegos de Epic que tenían los géneros de la ficha de
     * Steam (o de versiones anteriores) pasan a los de las etiquetas. El emparejado con Steam se guarda en el juego.
     */
    private suspend fun genrePassEpic(): Boolean {
        val epic = _games.value.filter { !it.userEdited && it.source == Source.EPIC && it.genres.isNotEmpty() && !it.steamChecked }
        var ok = true
        epic.forEachIndexed { i, g ->
            waitWhilePlaying()
            status.value = L10n.s(R.string.status_genres, i + 1, epic.size)
            val r = runCatching { com.repisa.app.sources.SteamSource.searchByName(g.title) }
            if (r.isFailure) { ok = false; return@forEachIndexed }
            val m = r.getOrNull()
            mutex.withLock {
                _games.update { list -> list.map {
                    if (it.id != g.id) it
                    else it.copy(steamMatch = m?.appId, steamChecked = true, genres = m?.genres?.ifEmpty { null } ?: it.genres)
                } }
                if (i % 20 == 19) store.save(_games.value)
            }
            kotlinx.coroutines.delay(250)
        }
        mutex.withLock { store.save(_games.value) }
        status.value = null
        return ok
    }

    /** Ajustes → «Buscar géneros que faltan»: vuelve a buscar ya los juegos sin género. */
    fun findMissingGenres() {
        if (enrichJob?.isActive == true) return
        viewModelScope.launch {
            mutex.withLock { _games.update { list -> list.map { if (it.genres.isEmpty()) it.copy(factsFetched = false, steamChecked = false, idChecked = false) else it } } }
            val before = _games.value.count { it.genres.isEmpty() }
            startEnrichment()
            enrichJob?.join()
            val after = _games.value.count { it.genres.isEmpty() }
            // Los que no se pudieron consultar (Steam o Wikidata pidieron esperar) se reintentan solos más tarde.
            val retry = _games.value.count { it.genres.isEmpty() && !it.factsFetched }
            message.value = L10n.s(R.string.msg_genres_found, before - after, before) +
                if (retry > 0) " " + L10n.s(R.string.msg_genres_retry, retry) else ""
        }
    }

    private companion object {
        val MY_COLLECTION get() = L10n.s(R.string.shelf_my_collection)
        /** Súbelo cuando se añada una fuente de carátulas nueva para que se repasen los juegos sin carátula. */
        const val COVER_PASS = 3
        /** Súbelo cuando mejore la búsqueda de género/estudio/año para que se repasen los juegos sin esos datos. */
        const val FACTS_PASS = 2
        /** Súbelo cuando cambie cómo se leen los logros, para volver a pedirlos. */
        const val ACH_PASS = 2
        /** Súbelo cuando cambie cómo se deciden los géneros, para repasar los de toda la biblioteca. */
        const val GENRE_PASS = 2
    }

    private suspend fun replace(game: Game, save: Boolean = true) = mutex.withLock {
        _games.update { list -> list.map { if (it.id == game.id) mergeEnriched(it, game) else it } }
        if (focused.value?.id == game.id) focused.value = _games.value.firstOrNull { it.id == game.id }
        if (save) store.save(_games.value)
    }

    /** Aplica el resultado de metadatos sin pisar cambios del usuario hechos mientras tanto. */
    private fun mergeEnriched(current: Game, enriched: Game) =
        if (current.userEdited) current.copy(
            metaFetched = true, factsFetched = enriched.factsFetched,
            genres = current.genres.ifEmpty { enriched.genres },
            wikidataId = current.wikidataId ?: enriched.wikidataId,
            altTitles = current.altTitles.ifEmpty { enriched.altTitles }, idChecked = current.idChecked || enriched.idChecked,
            steamMatch = current.steamMatch ?: enriched.steamMatch, steamChecked = current.steamChecked || enriched.steamChecked,
        )
        else enriched.copy(
            genres = com.repisa.app.model.Genres.keepCustom(enriched.genres, current.genres),
            favorite = current.favorite,
            // Lo que pudo cambiar mientras se buscaban los datos (copia preferente, jugar, sincronizar): se conserva.
            preferredCopy = current.preferredCopy, noMerge = current.noMerge,
            playtimeMinutes = current.playtimeMinutes,
            lastPlayed = listOfNotNull(current.lastPlayed, enriched.lastPlayed).maxOrNull(),
            trackedMinutes = current.trackedMinutes,
            manualMinutes = current.manualMinutes,
            notes = current.notes,
            status = current.status,
            collections = current.collections,
            achUnlocked = current.achUnlocked, achTotal = current.achTotal,
            coverUrl = if (current.customCover) current.coverUrl else enriched.coverUrl,
            customCover = current.customCover,
            rating = current.rating,
            paid = current.paid, paidCurrency = current.paidCurrency,
            metascore = current.metascore, userScore = current.userScore, metacriticUrl = current.metacriticUrl,
            hltbMain = current.hltbMain, hltbExtra = current.hltbExtra, hltbComplete = current.hltbComplete,
            hltbUrl = current.hltbUrl, extFetchedAt = current.extFetchedAt,
            coverAspect = if (current.customCover || enriched.coverUrl == current.coverUrl) current.coverAspect else null,
        )

    // ------------------------------------------------------------------ Acciones

    fun updateGame(game: Game) = viewModelScope.launch {
        mutex.withLock {
            val clean = game.stored()
            if (game.gone || (archive.containsKey(game.id) && _games.value.none { it.id == game.id })) {
                archive = archive + (game.id to clean)
                store.saveArchive(archive)
                if (focused.value?.id == game.id) focused.value = game
                return@withLock
            }
            _games.update { list -> list.map { if (it.id == game.id) clean else it } }
            store.save(_games.value)
        }
        if (focused.value?.id == game.id) focused.value = game
    }

    private var aspectSaveJob: Job? = null

    /** La carátula ya cargó: guarda su proporción para que la caja tenga su forma exacta. */
    private val pendingAspects = java.util.concurrent.ConcurrentHashMap<String, Float>()

    /**
     * Las carátulas cargan de una en una; aplicar cada proporción por separado reconstruiría la biblioteca
     * cientos de veces seguidas (tirones). Se acumulan y se aplican juntas cada ~1 s.
     */
    fun setCoverAspect(id: String, aspect: Float) {
        pendingAspects[id] = aspect
        if (aspectSaveJob?.isActive == true) return
        aspectSaveJob = viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1000)
                val batch = HashMap(pendingAspects)
                if (batch.isEmpty()) break
                batch.keys.forEach { pendingAspects.remove(it) }
                mutex.withLock {
                    _games.update { list -> list.map { g -> batch[g.id]?.let { g.copy(coverAspect = it) } ?: g } }
                }
            }
            kotlinx.coroutines.delay(2000)
            mutex.withLock { store.save(_games.value) }
        }
    }

    fun toggleFavorite(game: Game) = updateGame(game.copy(favorite = !game.favorite))

    fun setStatus(game: Game, status: com.repisa.app.model.PlayStatus?) = updateGame(game.copy(status = status?.name))

    // ------------------------------------------------------------------ Copias del mismo juego

    /** Todas las copias de la caja [game] (ella primero). */
    fun copiesOf(game: Game): List<Game> {
        val all = _games.value.associateBy { it.id }
        return listOfNotNull(all[game.id]) + game.copyIds.mapNotNull { all[it] }
    }

    /** Elige qué copia representa al grupo (su carátula, datos y botón de jugar/tienda). */
    fun setPreferredCopy(group: List<Game>, chosen: Game) = viewModelScope.launch {
        val ids = group.map { it.id }.toSet()
        // La nota y el favorito son del juego, no de la copia: pasan a la nueva preferente.
        val rating = group.firstNotNullOfOrNull { it.rating }
        val favorite = group.any { it.favorite }
        mutex.withLock {
            _games.update { list -> list.map {
                when {
                    it.id == chosen.id -> it.copy(preferredCopy = true, rating = it.rating ?: rating, favorite = favorite)
                    it.id in ids -> it.copy(preferredCopy = false)
                    else -> it
                }
            } }
            store.save(_games.value)
        }
        selectedId.value = chosen.id
    }

    /** Separa una copia del grupo para que vuelva a tener su propia caja. */
    fun splitCopy(copy: Game) = viewModelScope.launch {
        mutex.withLock {
            _games.update { list -> list.map { if (it.id == copy.id) it.copy(noMerge = true, preferredCopy = false) else it } }
            store.save(_games.value)
        }
    }

    /** Juego que se está jugando con el panel de la pantalla de abajo abierto (null = ninguno). */
    val playing = MutableStateFlow<String?>(null)

    private var blurJob: Job? = null

    /** Carátula enfocada: la pantalla de abajo muestra su ficha. */
    fun focusGame(g: Game) { blurJob?.cancel(); focused.value = g }

    /**
     * Sin carátula enfocada (el mando fue a la barra de arriba, a los filtros...): la pantalla de abajo vuelve al
     * resumen de la biblioteca. Se espera un momento por si el foco solo está pasando a otra carátula.
     */
    fun blurGame(g: Game) {
        blurJob?.cancel()
        blurJob = viewModelScope.launch { kotlinx.coroutines.delay(150); if (focused.value?.id == g.id) focused.value = null }
    }

    /** Animación al jugar en curso (o vista previa desde Ajustes, que no abre ningún juego). */
    data class LaunchRequest(val game: Game, val kind: LaunchKind, val preview: Boolean = false, val launched: Boolean = false)
    val launching = MutableStateFlow<LaunchRequest?>(null)

    /** «Jugar»: primero la animación (si el juego tiene y toca según el ajuste) y luego se abre. */
    fun play(game: Game) {
        // Ya no está en la consola (X sobre su caja en «Ya no están»): no hay nada que abrir.
        if (game.gone) return
        startRecap(game)
        val kind = LaunchKind.of(game)
        val today = java.time.LocalDate.now().toString()
        val due = when (settings.launchAnimation) {
            "never" -> false
            "daily" -> settings.lastLaunchAnimationDay != today
            else -> true
        }
        if (kind != null && due && launcher.canLaunch(game)) {
            launching.value = LaunchRequest(game, kind)
            return
        }
        if (!playNow(game)) stopRecap()
    }

    /**
     * «La última vez en…»: si este juego tiene recuerdo de su partida anterior, empieza ya en la pantalla de abajo, a la
     * par de la animación de insertar el juego (y sigue en el panel de la partida). Solo con panel de la partida (DS y
     * 3DS usan las dos pantallas).
     */
    private fun startRecap(game: Game) {
        val app = getApplication<android.app.Application>()
        if (!settings.recaps || !settings.companionPanel || game.consoleId in setOf("nds", "3ds")) return
        // Uno anterior que se quedó a medias (ninguna pantalla llegó a terminarlo) no bloquea este.
        com.repisa.app.ui.RecapPlayer.current?.let { s ->
            if (android.os.SystemClock.uptimeMillis() - s.start > 30_000) com.repisa.app.ui.RecapPlayer.finish(s) else return
        }
        if (secondDisplayId(app) == null) return
        val ids = (listOf(game.id) + game.copyIds).distinct()
        if (!com.repisa.app.data.Recaps.has(app, ids)) return
        val filter = com.repisa.app.ui.RecapFilter.of(settings.recapFilter)
        viewModelScope.launch {
            val loaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.repisa.app.data.Recaps.take(app, ids) }
            if (loaded != null) com.repisa.app.ui.RecapPlayer.show(loaded, filter)
        }
    }

    // ------------------------------------------------------------------ Juegos de Android

    private var androidJob: Job? = null

    /** Ver o no los juegos de Android (apagado: salen de la repisa; lo tuyo se guarda por si vuelven). */
    fun setAndroidGames(on: Boolean) {
        settings.androidGames = on
        androidJob?.cancel()
        androidJob = viewModelScope.launch {
            if (on) { syncSource(Source.ANDROID, quiet = true); status.value = null; startEnrichment() }
            else mutex.withLock { removeGamesLocked { it.source == Source.ANDROID } }
        }
    }

    /** Lo que marcaste como juego (o quitaste) en la lista: se guarda y la repisa se pone al día (sin esperar a cada toque). */
    fun setAndroidMarks(added: Set<String>, removed: Set<String>) {
        settings.androidAdded = added
        settings.androidRemoved = removed
        androidJob?.cancel()
        androidJob = viewModelScope.launch {
            kotlinx.coroutines.delay(700)
            syncSource(Source.ANDROID, quiet = true); status.value = null
            startEnrichment()
        }
    }

    /** El juego no se pudo abrir: el recuerdo que estaba empezando se quita. */
    private fun stopRecap() { com.repisa.app.ui.RecapPlayer.current?.let { com.repisa.app.ui.RecapPlayer.finish(it) } }

    /** Termina (o se salta) la animación: abre el juego, salvo en la vista previa. */
    fun finishLaunchAnimation() {
        val r = launching.value ?: return
        if (r.preview) { launching.value = null; return }
        if (r.launched) return
        settings.lastLaunchAnimationDay = java.time.LocalDate.now().toString()
        // El negro del final se queda puesto hasta que el juego tapa Repisa (así no se ve Repisa un instante).
        if (!playNow(r.game)) { launching.value = null; stopRecap(); return }
        val done = r.copy(launched = true)
        launching.value = done
        viewModelScope.launch { kotlinx.coroutines.delay(10_000); if (launching.value === done) launching.value = null }
    }

    /** Vista previa de una animación desde Ajustes, con un juego de la biblioteca de ese tipo. */
    /** Vista previa de la animación de una consola (Ajustes → «Verla»). */
    fun previewConsole(consoleId: String) {
        val kind = LaunchKind.of(Game(id = "preview", source = if (consoleId == "pc") Source.STEAM else Source.EMULATOR, title = "", consoleId = consoleId))
            ?: return
        previewLaunch(kind, consoleId.takeIf { it != "pc" })
    }

    fun previewLaunch(kind: LaunchKind, consoleId: String? = null) {
        // Con un juego tuyo de esa consola (con carátula si puede ser); si no tienes ninguno, uno de prueba.
        val game = consoleId?.let { id ->
            displayGames.value.filter { it.consoleId == id }.maxByOrNull { if (it.coverUrl != null) 1 else 0 }
                ?: Game(id = "preview", source = Source.EMULATOR, title = "Repisa", consoleId = id)
        }
            ?: displayGames.value.filter { LaunchKind.of(it) == kind }.maxByOrNull { if (it.coverUrl != null) 1 else 0 }
            ?: Game(id = "preview", source = if (kind == LaunchKind.PC) Source.STEAM else Source.EMULATOR, title = "Repisa",
                consoleId = when (kind) {
                    LaunchKind.PC -> "pc"; LaunchKind.SWITCH -> "switch"; LaunchKind.PS2 -> "ps2"
                    LaunchKind.HANDHELD -> "3ds"; LaunchKind.GAMECUBE -> "gc"; LaunchKind.WII -> "wii"
                    LaunchKind.PS1 -> "psx"; LaunchKind.PS3 -> "ps3"; LaunchKind.XBOX -> "xbox"; LaunchKind.CART -> "snes"
                    LaunchKind.ARCADE -> "arcade"; LaunchKind.COMPUTER -> "dos"; LaunchKind.PHONE -> "android"
                })
        launching.value = LaunchRequest(game, kind, preview = true)
    }

    /**
     * Mientras hay una partida en curso, el trabajo de fondo (carátulas, géneros, logros...) espera: así no le quita
     * procesador, batería ni temperatura al juego. Sigue solo al volver a Repisa.
     */
    private suspend fun waitWhilePlaying() {
        while (settings.pendingSessionGame != null) kotlinx.coroutines.delay(3000)
    }

    /**
     * Cierra el juego en curso: Repisa vuelve a la pantalla de arriba (con la ficha del juego) y el emulador o el juego
     * se cierra del todo, sin quedarse en «tareas». La sesión se anota al volver, como siempre.
     */
    /** true desde que se pulsa la ✕ hasta un poco después (para no cerrar dos veces ni pasar a burbuja a mitad). */
    @Volatile var closing = false
        private set

    fun closeGame(from: android.content.Context) {
        // Ya se está cerrando (dos pulsaciones seguidas de la ✕): no se empieza otra vez.
        if (closing || com.repisa.app.launch.ForceStop.pending != null) return
        closing = true
        viewModelScope.launch { kotlinx.coroutines.delay(4000); closing = false }
        // Recuerdos: una última foto, «donde lo dejaste», antes de cerrar (como mucho medio segundo de espera).
        val s = com.repisa.app.data.Recaps.active
        val service = com.repisa.app.launch.ForceStopService.instance
        if (s == null || service == null) { closeGameNow(from); return }
        val once = java.util.concurrent.atomic.AtomicBoolean(false)
        val go = { if (once.compareAndSet(false, true)) closeGameNow(from) }
        service.capture(s) { go() }
        viewModelScope.launch { kotlinx.coroutines.delay(500); go() }
    }

    private fun closeGameNow(from: android.content.Context) {
        val app = getApplication<android.app.Application>()
        val pkg = settings.pendingSessionPackage
        selectedId.value = settings.pendingSessionGame?.let { id -> displayGames.value.firstOrNull { it.id == id || id in it.copyIds }?.id }
        com.repisa.app.ui.CompanionBubble.stop(app)
        val top = android.app.ActivityOptions.makeBasic().setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY).toBundle()
        // Con el servicio de Repisa activado: «Forzar detención» de verdad, sea el emulador que sea (o GameNative con
        // los juegos de PC). El servicio vuelve a Repisa al terminar; si algo falla, Repisa vuelve igual a los 6 s.
        if (pkg != null && pkg != app.packageName && com.repisa.app.launch.ForceStop.isEnabled(app)) {
            val g = settings.pendingSessionGame?.let { id -> _games.value.firstOrNull { it.id == id } }
            runCatching { com.repisa.app.launch.ForceStop.start(from, pkg, top, g?.title, g?.coverUrl) }.onSuccess {
                viewModelScope.launch {
                    kotlinx.coroutines.delay(6500)
                    if (com.repisa.app.launch.ForceStop.pending != null) {
                        com.repisa.app.launch.ForceStop.pending = null
                        com.repisa.app.launch.ForceStop.hideCover()
                        message.value = L10n.s(R.string.forcestop_failed)
                        runCatching { app.startActivity(android.content.Intent(app, com.repisa.app.RepisaActivity::class.java)
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT), top) }
                    }
                }
                return
            }
        }
        runCatching {
            from.startActivity(
                android.content.Intent(app, com.repisa.app.RepisaActivity::class.java)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
                top,
            )
        }
        // Sin el servicio: ya en segundo plano, Android deja cerrar el proceso si no tiene un aviso de «ejecutándose».
        if (pkg != null && pkg != app.packageName) {
            val am = app.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            viewModelScope.launch { repeat(3) { kotlinx.coroutines.delay(700); runCatching { am.killBackgroundProcesses(pkg) } } }
        }
    }

    /** Libera la pantalla de abajo (la pone RepisaActivity): los juegos de DS y 3DS la usan como segunda pantalla. */
    var releaseSecondScreen: (() -> Unit)? = null

    /** Abre el juego. Devuelve false si no se pudo (el motivo va en [message]). */
    private fun playNow(game: Game): Boolean {
        closing = false
        val at = android.os.SystemClock.elapsedRealtime()
        if (game.consoleId in setOf("nds", "3ds")) releaseSecondScreen?.invoke()
        val app = getApplication<android.app.Application>()
        // Si estaba pendiente o pausado, al jugarlo pasa a «Jugando».
        if (game.playStatus == com.repisa.app.model.PlayStatus.BACKLOG || game.playStatus == com.repisa.app.model.PlayStatus.PAUSED)
            setStatus(game, com.repisa.app.model.PlayStatus.PLAYING)
        // DS y 3DS usan las dos pantallas: para ellos no hay panel.
        val companion = settings.companionPanel && game.consoleId !in setOf("nds", "3ds")
        val bottom = if (companion) secondDisplayId(app) else null
        if (bottom == null) {
            launcher.launch(game)?.let { message.value = it; return false }
            watchLaunch(game, at)
            return true
        }
        // Panel en la pantalla de abajo y el juego en la de arriba: las dos siguen activas a la vez.
        playing.value = game.id
        // Recuerdos: se captura esta partida para enseñarla la próxima vez (el panel enseña antes los de la anterior).
        if (settings.recaps) com.repisa.app.data.Recaps.begin(app, game.id, game.title)
        runCatching {
            app.startActivity(
                android.content.Intent(app, com.repisa.app.CompanionActivity::class.java)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                        android.content.Intent.FLAG_ACTIVITY_NO_ANIMATION),
                // Sin transición: el panel aparece quieto en la pantalla de abajo (antes entraba deslizándose).
                android.app.ActivityOptions.makeCustomAnimation(app, 0, 0).setLaunchDisplayId(bottom).toBundle(),
            )
        }
        launcher.launch(game, android.view.Display.DEFAULT_DISPLAY)?.let {
            message.value = it; playing.value = null
            com.repisa.app.data.Recaps.cancel(app)
            return false
        }
        watchLaunch(game, at)
        return true
    }

    /** Cuándo dejó Repisa de estar delante por última vez (la llama RepisaActivity al pausarse). */
    @Volatile private var leftAt = 0L
    fun onActivityPause() { leftAt = android.os.SystemClock.elapsedRealtime() }

    private var launchWatch: Job? = null

    /**
     * El juego se abrió (Android aceptó abrirlo) en [at]: si a los 10 s Repisa sigue delante, es que el emulador no llegó a
     * salir (o se cerró antes de tapar Repisa). Entonces se deshace todo lo de la partida: el panel y el recuerdo de abajo,
     * las capturas y la partida pendiente (si no, se anotaría tiempo de juego que no fue), y se avisa.
     */
    private fun watchLaunch(game: Game, at: Long) {
        launchWatch?.cancel()
        launchWatch = viewModelScope.launch {
            kotlinx.coroutines.delay(10_000)
            if (leftAt >= at) return@launch
            playing.value = null
            stopRecap()
            com.repisa.app.data.Recaps.cancel(getApplication())
            launcher.cancelSession()
            launching.value?.takeIf { it.launched }?.let { launching.value = null }
            message.value = L10n.s(R.string.launch_not_opened, game.title)
        }
    }

    /** La pantalla secundaria (la de abajo en la AYN Thor), si hay. */
    private fun secondDisplayId(context: android.content.Context): Int? {
        val dm = context.getSystemService(android.content.Context.DISPLAY_SERVICE) as android.hardware.display.DisplayManager
        val candidates = dm.getDisplays(android.hardware.display.DisplayManager.DISPLAY_CATEGORY_PRESENTATION).toList() + dm.displays.toList()
        return candidates.firstOrNull { it.displayId != android.view.Display.DEFAULT_DISPLAY && it.state != android.view.Display.STATE_OFF }?.displayId
    }

    fun onResume() = viewModelScope.launch {
        playing.value = null // de vuelta en Repisa: se cierra el panel de la partida
        launchWatch?.cancel()
        // Un recuerdo que siguiera puesto (se cerró el juego enseguida) ya no pinta nada. Solo sigue si la animación de
        // insertar el juego aún no ha terminado (antes también seguía si ya había terminado y el juego se cerró al empezar).
        if (launching.value.let { it == null || it.launched }) stopRecap()
        // Fin de la partida: se eligen las mejores capturas (en segundo plano) y se guardan para la próxima vez.
        if (com.repisa.app.data.Recaps.active != null) launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { com.repisa.app.data.Recaps.end(getApplication()) }
        }
        // La pantalla «Cerrando…» se quita sola al terminar; esto solo la quita si se quedó puesta por error.
        launch { kotlinx.coroutines.delay(1200); com.repisa.app.launch.ForceStop.hideCoverIfIdle() }
        com.repisa.app.ui.CompanionBubble.stop(getApplication())
        if (launching.value?.launched == true) launching.value = null
        // Versión nueva: se busca también al volver a Repisa; y si se acaba de dar el permiso de instalar, sigue sola.
        if (installAfterPermission && update.value != null &&
            com.repisa.app.data.Updater.canInstall(getApplication<android.app.Application>())) installUpdate()
        else checkForUpdate(quiet = true)
        // Si Android cerró Repisa mientras jugabas, hay que esperar a cargar la biblioteca
        // antes de anotar la sesión; si no, se perdería.
        libraryLoaded.await()
        // Leer los registros de uso de Android (miles en una partida larga) en segundo plano: en el hilo de la pantalla
        // daba tirones justo mientras se desvanece «Cerrando…».
        val session = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { launcher.consumeSession() }
        session?.let { s ->
            val g = _games.value.firstOrNull { it.id == s.gameId } ?: return@let
            if (g.source == Source.ANDROID) {
                // Juego de Android: sus horas y su partida las da Android (no se suman dos veces); se leen ya.
                viewModelScope.launch { kotlinx.coroutines.delay(1500); syncSource(Source.ANDROID, quiet = true); status.value = null }
            } else {
                updateGame(g.copy(trackedMinutes = g.trackedMinutes + s.minutes, lastPlayed = System.currentTimeMillis()))
                if (s.minutes > 0) addSessions(listOf(com.repisa.app.data.PlaySession(g.id, g.title, g.consoleId,
                    System.currentTimeMillis() - s.minutes * 60_000L, s.minutes, s.measured)))
            }
            // Al terminar de jugar, copia automática (sin esperar los 10 minutos entre copias).
            if (settings.autoBackup) viewModelScope.launch {
                kotlinx.coroutines.delay(8000)
                runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.PLAY, g.title) }
            }
            message.value = L10n.s(R.string.msg_session_added, g.title, formatPlaytime(s.minutes)) +
                if (s.measured) "" else L10n.s(R.string.msg_session_approx)
            // Logros conseguidos en esta partida (con 2 min de margen por si el reloj de Steam va algo distinto).
            val shown = displayGames.value.firstOrNull { it.id == g.id || g.id in it.copyIds } ?: g
            checkNewAchievements(shown, System.currentTimeMillis() - s.minutes * 60_000L - 120_000L)
        }
        // Al volver de una partida, la sincronización espera a que termine la transición de vuelta (no le quita fluidez).
        if (session != null || com.repisa.app.launch.ForceStop.awaitingFade) kotlinx.coroutines.delay(3000)
        autoSync()
    }

    fun epicLogin(code: String) = viewModelScope.launch {
        status.value = L10n.s(R.string.status_epic_connecting)
        try {
            epic.login(code)
            message.value = L10n.s(R.string.msg_epic_linked)
            syncSource(Source.EPIC)?.let { message.value = it }
            startEnrichment()
        } catch (e: Exception) {
            message.value = L10n.s(R.string.msg_epic_login_failed, e.message ?: "")
        } finally {
            status.value = null
        }
    }

    // ------------------------------------------------------------------ Epic: vincular con código

    sealed interface EpicLink {
        data object Starting : EpicLink
        data class Waiting(val code: EpicSource.DeviceCode) : EpicLink
        data class Failed(val message: String) : EpicLink
        data object Done : EpicLink
    }

    val epicLink = MutableStateFlow<EpicLink?>(null)
    private var epicLinkJob: Job? = null

    /** Pide un código a Epic y espera (sin bloquear) a que el usuario lo acepte en la web. */
    fun epicStartLink() {
        epicLinkJob?.cancel()
        epicLinkJob = viewModelScope.launch {
            epicLink.value = EpicLink.Starting
            try {
                val code = epic.startDeviceLogin()
                epicLink.value = EpicLink.Waiting(code)
                while (System.currentTimeMillis() < code.expiresAt) {
                    kotlinx.coroutines.delay(code.intervalSec * 1000L)
                    if (epic.pollDeviceLogin(code)) {
                        epicLink.value = EpicLink.Done
                        message.value = L10n.s(R.string.msg_epic_linked)
                        syncSource(Source.EPIC)?.let { message.value = it }
                        status.value = null
                        startEnrichment()
                        return@launch
                    }
                }
                epicLink.value = EpicLink.Failed(L10n.s(R.string.msg_epic_code_expired))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = if (e is java.io.IOException && e !is com.repisa.app.data.HttpException)
                    L10n.s(R.string.msg_epic_no_conn)
                else e.message ?: e.javaClass.simpleName
                epicLink.value = EpicLink.Failed(msg)
            }
        }
    }

    fun epicCancelLink() { epicLinkJob?.cancel(); epicLink.value = null }

    // ------------------------------------------------------------------ Metacritic / HowLongToBeat

    private val extLoading = mutableSetOf<String>()

    /** Al abrir la ficha: consulta Metacritic y HowLongToBeat si no se hizo en las últimas 2 semanas. */
    fun loadExternalInfo(game: Game, force: Boolean = false) {
        // Con datos: se refresca cada 2 semanas. Si faltaba algo, se reintenta a los 2 días.
        val complete = (game.metascore != null || game.userScore != null) && game.hltbMain != null
        val maxAge = if (complete) 14L * 86_400_000 else 2L * 86_400_000
        val fresh = game.extFetchedAt?.let { System.currentTimeMillis() - it < maxAge } == true
        if ((fresh && !force) || !extLoading.add(game.id)) return
        viewModelScope.launch {
            try {
                val (mc, hl) = kotlinx.coroutines.coroutineScope {
                    val a = async { runCatching { com.repisa.app.sources.GameInfo.metacritic(game) }.getOrNull() }
                    val b = async { runCatching { com.repisa.app.sources.GameInfo.hltb(game) }.getOrNull() }
                    a.await() to b.await()
                }
                fun Game.withExt() = copy(
                    metascore = mc?.metascore ?: metascore, userScore = mc?.userScore ?: userScore,
                    metacriticUrl = mc?.url ?: metacriticUrl,
                    hltbMain = hl?.main ?: hltbMain, hltbExtra = hl?.extra ?: hltbExtra,
                    hltbComplete = hl?.complete ?: hltbComplete, hltbUrl = hl?.url ?: hltbUrl,
                    extFetchedAt = System.currentTimeMillis(),
                )
                mutex.withLock {
                    if (_games.value.any { it.id == game.id }) {
                        _games.update { list -> list.map { g -> if (g.id != game.id) g else g.withExt() } }
                        store.save(_games.value)
                    } else archive[game.id]?.let { g ->
                        // Uno que ya no está: se guarda con lo suyo (si no, se volvería a pedir cada vez que se abre).
                        archive = archive + (g.id to g.withExt())
                        store.saveArchive(archive)
                    }
                }
            } finally {
                extLoading.remove(game.id)
            }
        }
    }

    // ------------------------------------------------------------------ Calificaciones

    val ratingScale = MutableStateFlow(
        runCatching { com.repisa.app.model.RatingScale.valueOf(settings.ratingScale) }.getOrDefault(com.repisa.app.model.RatingScale.TEN)
    )

    fun setRatingScale(s: com.repisa.app.model.RatingScale) { settings.ratingScale = s.name; ratingScale.value = s }

    fun setRating(game: Game, rating: com.repisa.app.model.Rating?) = updateGame(game.copy(rating = rating))

    // ------------------------------------------------------------------ Carátulas

    /** El usuario eligió una carátula en el buscador. */
    fun setCustomCover(game: Game, url: String, aspect: Float? = null) =
        updateGame(game.copy(coverUrl = url, coverAspect = aspect, customCover = true))

    /** Busca carátula para todos los juegos que no tienen (o cuya carátula ya no carga). */
    fun findMissingCovers() {
        if (enrichJob?.isActive == true) return
        enrichJob = viewModelScope.launch { missingCoversPass(quiet = false) }
    }

    /**
     * Juegos de Android con solo el banner o el icono de Google Play que también tienes en Epic o Steam: se quedan con la
     * carátula de caja de esa tienda. Sin internet y rápido; se hace en cada repaso (por si acabas de vincular Epic).
     */
    private suspend fun androidCoversFromLibrary() {
        val library = _games.value
        if (library.none { it.source == Source.ANDROID && (com.repisa.app.sources.isAppIcon(it.coverUrl) || com.repisa.app.sources.isPlayBanner(it.coverUrl)) }) return
        val better = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val covers = com.repisa.app.sources.AndroidGames.libraryCovers(library)
            library.filter { it.source == Source.ANDROID && !it.customCover && !it.userEdited &&
                (com.repisa.app.sources.isAppIcon(it.coverUrl) || com.repisa.app.sources.isPlayBanner(it.coverUrl)) }
                .mapNotNull { g -> com.repisa.app.sources.AndroidGames.coverFromLibrary(g, covers)?.let { g.id to it } }.toMap()
        }
        if (better.isEmpty()) return
        mutex.withLock {
            _games.update { list -> list.map { g ->
                val url = better[g.id]
                if (url != null && !g.customCover && !g.userEdited) g.copy(coverUrl = url, coverAspect = null) else g
            } }
            store.save(_games.value)
        }
    }

    private suspend fun missingCoversPass(quiet: Boolean, upgradeAndroid: Boolean = false) {
        run {
            status.value = L10n.s(R.string.status_checking_covers)
            val library = _games.value
            val libCovers = if (library.none { it.source == Source.ANDROID }) null
                else kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { com.repisa.app.sources.AndroidGames.libraryCovers(library) }
            val candidates = library.filter { !it.customCover && !it.userEdited }
            val missing = candidates.filter { g ->
                val url = g.coverUrl
                url == null || (url.startsWith("http") && com.repisa.app.data.Http.definitelyMissing(url)) ||
                    (url.startsWith("file://") && !java.io.File(url.removePrefix("file://")).exists()) ||
                    // Juegos de Android con solo el icono o el banner de Google Play: si el mismo juego está en Epic o
                    // Steam, su carátula de caja (sin internet); y tras actualizar Repisa, una vez, otra búsqueda.
                    (g.source == Source.ANDROID && (com.repisa.app.sources.isAppIcon(url) || com.repisa.app.sources.isPlayBanner(url)) &&
                        (upgradeAndroid || (libCovers != null && com.repisa.app.sources.AndroidGames.coverFromLibrary(g, libCovers) != null)))
            }
            var found = 0
            missing.forEachIndexed { i, g ->
                waitWhilePlaying()
                status.value = L10n.s(R.string.status_finding_covers, i + 1, missing.size)
                val url = (if (g.source == Source.ANDROID && libCovers != null) com.repisa.app.sources.AndroidGames.coverFromLibrary(g, libCovers) else null)
                    ?: runCatching { coverSearch.auto(g) }.getOrNull()
                    // Sin nada mejor, un juego de Android se queda con lo que tenía (su icono) en vez de quedarse sin nada.
                    ?: g.coverUrl?.takeIf { g.source == Source.ANDROID && !it.startsWith("file://") }
                if (url != null) found++
                mutex.withLock {
                    // Si mientras tanto pusiste una carátula a mano, esa manda.
                    _games.update { list -> list.map {
                        if (it.id == g.id && !it.customCover && !it.userEdited) it.copy(coverUrl = url, coverAspect = null) else it
                    } }
                    if (i % 10 == 9 || i == missing.lastIndex) store.save(_games.value)
                }
            }
            status.value = null
            if (quiet && found == 0) return
            message.value = when {
                missing.isEmpty() -> L10n.s(R.string.msg_all_covers)
                else -> L10n.s(R.string.msg_covers_found, found, missing.size) +
                    if (found < missing.size) L10n.s(R.string.msg_covers_rest) else ""
            }
        }
    }

    fun epicLogout() = viewModelScope.launch {
        settings.clearEpic()
        mutex.withLock { removeGamesLocked { it.source == Source.EPIC } }
    }

    fun removeSource(source: Source) = viewModelScope.launch {
        mutex.withLock { removeGamesLocked { it.source == source } }
    }

    fun consolesInLibrary(): List<String> = _games.value.filter { it.source == Source.EMULATOR }
        .map { it.consoleId }.distinct().sortedBy { Consoles.byId(it).year }

    // ------------------------------------------------------------------ Temas, partidas, resumen del año, salvapantallas

    fun setTheme(t: ShelfTheme) { ShelfTheme.current = t; settings.shelfTheme = t.name }

    /** Foto de fondo para el tema personalizado (o null para quitarla). */
    fun setThemeImage(uri: android.net.Uri?, c: CustomTheme): CustomTheme? {
        val app = getApplication<Application>()
        val next = if (uri == null) { com.repisa.app.ui.ThemeImage.remove(app); c.copy(image = false) }
            else if (com.repisa.app.ui.ThemeImage.save(app, uri)) c.copy(image = true)
            else { message.value = L10n.s(R.string.theme_image_failed); return null }
        setCustomTheme(next)
        return next
    }

    fun setCustomTheme(c: CustomTheme) {
        settings.customTheme = c.encode()
        ShelfTheme.custom = c.build()
        setTheme(ShelfTheme.custom)
    }

    private fun addSessions(new: List<com.repisa.app.data.PlaySession>) {
        sessions.update { (it + new).sortedBy { s -> s.start } }
        val snapshot = sessions.value
        viewModelScope.launch { sessionLog.save(snapshot) }
    }

    /**
     * Partidas anotadas más, de cada juego, el último día que se jugó según Steam, Epic o el emulador (si ese día
     * no hay ya una partida anotada): así el calendario muestra también lo jugado antes de anotar partidas.
     */
    fun withLastPlayed(real: List<com.repisa.app.data.PlaySession>, games: List<Game>): List<com.repisa.app.data.PlaySession> {
        val known = real.map { it.gameId to com.repisa.app.data.dayKey(it.start) }.toSet()
        val extra = games.mapNotNull { g ->
            val t = g.lastPlayed?.takeIf { it > 0 } ?: return@mapNotNull null
            if (g.id to com.repisa.app.data.dayKey(t) in known) null
            else com.repisa.app.data.PlaySession(g.id, g.title, g.consoleId, t, 0, measured = false, lastOnly = true)
        }
        return (real + extra).sortedBy { it.start }
    }

    /** Partidas de ejemplo con tus juegos (para ver el calendario y el resumen del año sin haber jugado aún). */
    fun sampleSessions() = com.repisa.app.data.SampleSessions.make(displayGames.value)

    /**
     * Desde cuándo se usa Repisa: lo más antiguo entre la instalación, la primera partida registrada y lo guardado
     * (se guarda para que no cambie al reinstalar con una copia de seguridad).
     */
    val firstUse: Long by lazy {
        val app = getApplication<Application>()
        val installed = runCatching { app.packageManager.getPackageInfo(app.packageName, 0).firstInstallTime }.getOrDefault(System.currentTimeMillis())
        val firstSession = sessions.value.filter { !it.lastOnly }.minOfOrNull { it.start } ?: Long.MAX_VALUE
        val saved = settings.firstUse.takeIf { it > 0 } ?: Long.MAX_VALUE
        minOf(installed, firstSession, saved).also { settings.firstUse = it }
    }

    /** Resumen del año abierto: null = cerrado; true = con datos de ejemplo. */
    val wrapped = MutableStateFlow<Boolean?>(null)
    /** Calendario de partidas abierto: null = cerrado; true = con datos de ejemplo. */
    val calendar = MutableStateFlow<Boolean?>(null)
    /** Botones del mando para el calendario (L1/R1 y recuperar el foco), enviados desde la actividad. */
    val calendarKeys = kotlinx.coroutines.flow.MutableSharedFlow<Int>(extraBufferCapacity = 8)
    /** true si algo del calendario tiene el foco del mando (si no, la cruceta se lo devuelve). */
    @Volatile var calendarFocused = false
    /** Joystick derecho (-1..1, 0 en reposo): desplaza la lista de partidas del día. */
    val rightStick = MutableStateFlow(0f)
    val screensaver = MutableStateFlow(false)
    /** Solo pruebas: submenú de Ajustes que se abre directamente. */
    var debugPage: String? = null
    @Volatile var lastInteraction = System.currentTimeMillis()
    fun poke() { lastInteraction = System.currentTimeMillis() }

    // ------------------------------------------------------------------ Lista de deseos de Steam

    /** Resultado de la última consulta de la lista de deseos (se muestra en Ajustes). */
    val wishStatus = MutableStateFlow<String?>(null)

    fun setWishlistShelf(on: Boolean) {
        settings.wishlistShelf = on; wishlistOn.value = on
        com.repisa.app.data.WishlistJob.schedule(getApplication())
        if (on && wishlist.value.isEmpty()) viewModelScope.launch { refreshWishlist(quiet = false) }
    }

    /** Descarga la lista de deseos, avisa de lo que ha bajado de precio y la guarda. */
    suspend fun refreshWishlist(quiet: Boolean) {
        try {
            val (fresh, country) = com.repisa.app.data.WishlistCheck.run(getApplication(), settings)
            wishlist.value = fresh
            val now = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date())
            wishStatus.value = (if (fresh.isEmpty()) L10n.s(R.string.wish_empty) else L10n.s(R.string.wish_loaded, fresh.size)) +
                " · " + L10n.s(R.string.wish_checked, now, country)
            if (!quiet) message.value = if (fresh.isEmpty()) L10n.s(R.string.wish_empty) else L10n.s(R.string.wish_loaded, fresh.size)
        } catch (e: Exception) {
            wishStatus.value = L10n.s(R.string.wish_error, e.message ?: e.javaClass.simpleName)
            if (!quiet) message.value = wishStatus.value
        }
    }


    // ---- Géneros propios ----

    /** Géneros creados por el usuario: salen al elegir géneros y no se pierden al sincronizar. */
    val customGenres = MutableStateFlow(settings.customGenres.also { com.repisa.app.model.Genres.custom = it })

    private fun saveCustomGenres(list: List<String>) {
        settings.customGenres = list; com.repisa.app.model.Genres.custom = list; customGenres.value = list
    }

    /** Crea un género propio (si no existe ya, sin distinguir mayúsculas). Devuelve su nombre. */
    fun createGenre(name: String): String {
        val n = name.trim().replaceFirstChar { it.uppercase() }.take(40)
        if (n.isEmpty()) return n
        val known = (com.repisa.app.model.Genres.known + customGenres.value).firstOrNull { it.equals(n, ignoreCase = true) }
        if (known != null) return known
        saveCustomGenres(customGenres.value + n)
        return n
    }

    /** Borra un género propio y se lo quita a los juegos que lo tenían. */
    fun deleteGenre(name: String) {
        saveCustomGenres(customGenres.value - name)
        updateMany((_games.value + archive.values).filter { name in it.genres }.map { it.id }.toSet()) { it.copy(genres = it.genres - name) }
    }

    /** Pone ([add]) o quita un género a varios juegos a la vez. */
    fun setGenreFor(ids: Set<String>, genre: String, add: Boolean) {
        updateMany(ids) { g -> if (add) (if (genre in g.genres) g else g.copy(genres = g.genres + genre)) else g.copy(genres = g.genres - genre) }
        message.value = L10n.s(if (add) R.string.genre_added_to else R.string.genre_removed_from, L10n.genre(genre), L10n.games(ids.size))
    }

    // ---- Diagnóstico ----

    /** true mientras «Comprobar ahora» está probando los servicios. */
    val diagnosing = MutableStateFlow(false)

    /** Una carpeta elegida y si Repisa todavía puede leerla (Android puede quitar el permiso). */
    data class FolderCheck(val label: String, val uri: String, val readable: Boolean)

    /** Las carpetas de juegos configuradas y si se pueden leer ahora. */
    fun folderChecks(): List<FolderCheck> {
        val app = getApplication<android.app.Application>()
        val granted = app.contentResolver.persistedUriPermissions.filter { it.isReadPermission }.map { it.uri.toString() }.toSet()
        fun check(label: String, uri: String?) = uri?.let { u ->
            val readable = u in granted && runCatching {
                androidx.documentfile.provider.DocumentFile.fromTreeUri(app, android.net.Uri.parse(u))?.let { it.exists() && it.canRead() } == true
            }.getOrDefault(false)
            FolderCheck(label, u, readable)
        }
        return settings.romFolders.mapNotNull { check("ROMs", it) } + listOfNotNull(
            check("ES-DE", settings.esdeFolder), check("RetroArch", settings.retroarchFolder), check("Cocoon", settings.cocoonFolder),
            check("💾", settings.autoBackupFolder))
    }

    /**
     * «Comprobar ahora»: prueba cada servicio al momento (las respuestas quedan anotadas solas por el cliente de red;
     * aquí se añade lo que no es de red: sesiones, carpetas, clave de RetroAchievements y versión nueva).
     */
    fun runDiagnostics() = viewModelScope.launch {
        if (diagnosing.value) return@launch
        diagnosing.value = true
        val H = com.repisa.app.data.Health
        suspend fun ping(url: String, ua: String? = null, auth: String? = null) = runCatching {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val b = okhttp3.Request.Builder().url(url)
                ua?.let { b.header("User-Agent", it) }; auth?.let { b.header("Authorization", it) }
                com.repisa.app.data.Http.client.newCall(b.build()).execute().close()
            }
        }
        try {
            kotlinx.coroutines.coroutineScope {
                val browser = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"
                launch {
                    if (settings.steamConfigured) {
                        ping("https://api.steampowered.com/ISteamWebAPIUtil/GetServerInfo/v1/")
                        if (settings.steamLinkedId != null) runCatching { com.repisa.app.sources.SteamLogin.token(settings) }
                            .onSuccess { t -> if (t == null) H.fail(H.STEAM, "session_expired") }
                            .onFailure { H.fail(H.STEAM, it) }
                    }
                }
                launch { if (epic.isLoggedIn) runCatching { epic.checkSession() }.onFailure { e ->
                    H.fail(H.EPIC, if (e is com.repisa.app.data.HttpException && e.code in 400..401) "session_expired" else H.describe(e)) } }
                launch { if (settings.raApiKey != null) runCatching { com.repisa.app.sources.Achievements.raCheck(settings) }
                    .onSuccess { ok -> if (ok) H.ok(H.RA) else H.fail(H.RA, "bad_key") }.onFailure { H.fail(H.RA, it) } }
                launch { settings.steamGridDbKey?.let { ping("https://www.steamgriddb.com/api/v2/search/autocomplete/celeste", auth = "Bearer $it") } }
                launch { ping("https://www.metacritic.com/", ua = browser) }
                launch { ping("https://howlongtobeat.com/", ua = browser) }
                launch { ping("https://query.wikidata.org/sparql?format=json&query=ASK%7B%7D", ua = "Repisa/0.15 (+https://github.com/Ragnarok1771/Repisa)") }
                launch { ping("https://en.wikipedia.org/w/api.php?action=query&meta=siteinfo&format=json", ua = "Repisa/0.15 (+https://github.com/Ragnarok1771/Repisa)") }
                launch { ping("https://thumbnails.libretro.com/") }
                launch { ping("https://art.gametdb.com/") }
                launch { ping("https://www.cheapshark.com/api/1.0/stores", ua = "Repisa/0.15 (+https://github.com/Ragnarok1771/Repisa)") }
                launch { ping("https://open.er-api.com/v6/latest/USD") }
                launch {
                    runCatching { com.repisa.app.data.Updater.latest() }
                        .onSuccess { rel -> H.ok(H.GITHUB, rel?.takeIf { com.repisa.app.data.Updater.isNewer(it.version, com.repisa.app.BuildConfig.VERSION_NAME) }
                            ?.let { "v" + it.version } ?: "none") }
                        .onFailure { H.fail(H.GITHUB, if (it is com.repisa.app.data.Updater.NotVisible) "private_repo" else H.describe(it)) }
                }
                launch {
                    val f = folderChecks().filter { it.label != "💾" }
                    if (f.isNotEmpty()) { if (f.all { it.readable }) H.ok(H.FOLDERS) else H.fail(H.FOLDERS, "folders_unreadable") }
                }
            }
        } finally { diagnosing.value = false }
    }

    /** Juegos que no se pudieron identificar del todo (ya buscados): sin carátula o sin género, año ni estudio. */
    fun unidentified(): Pair<List<Game>, List<Game>> {
        val done = displayGames.value.filter { it.metaFetched }
        return done.filter { it.coverUrl.isNullOrBlank() } to
            done.filter { it.genres.isEmpty() && it.releaseYear == null && it.developer.isNullOrBlank() }
    }

    /** Lo pone Ajustes mientras hay un submenú abierto: vuelve al menú de Ajustes (true) en vez de cerrarlo. */
    var settingsBack: (() -> Boolean)? = null

    // ---- Copias de seguridad automáticas ----

    private val autoStore = com.repisa.app.data.AutoBackup(app)
    /** Las copias automáticas que hay, de la más nueva a la más antigua. */
    val autoBackups = MutableStateFlow(runCatching {
        kotlinx.serialization.json.Json.decodeFromString(com.repisa.app.data.AutoBackup.logSerializer, settings.autoBackupLogJson ?: "[]")
    }.getOrDefault(emptyList()))
    val autoBackupOn = MutableStateFlow(settings.autoBackup)
    val autoBackupFolder = MutableStateFlow(settings.autoBackupFolder)
    /** Sube con cada cambio (el contador hace que el mismo cambio dos veces también cuente). */
    private val autoTick = MutableStateFlow(0L)
    @Volatile private var autoDirty = false
    private val autoMutex = Mutex()
    // Se guarda aquí: SharedPreferences solo guarda una referencia débil al oyente.
    private val prefsListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key != null && key !in com.repisa.app.data.Settings.DEVICE_KEYS && key !in com.repisa.app.data.Settings.SECRET_KEYS) markDirty()
    }

    private suspend fun backupText(): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        com.repisa.app.data.Backup.export(_games.value, settings.prefsForBackup, com.repisa.app.BuildConfig.VERSION_NAME,
            java.io.File(getApplication<android.app.Application>().filesDir, "covers"), archive.values.toList(), sessions.value)
    }

    private fun markDirty() { if (!autoBackupOn.value) return; autoDirty = true; autoTick.update { it + 1 } }

    /**
     * Hace una copia automática en el hueco que toca. No la hace (salvo a mano) si la biblioteca está vacía o se ha
     * quedado en menos de la mitad que en las copias anteriores: algo raro pasó y no hay que reescribir las buenas.
     */
    suspend fun makeAutoBackup(reason: com.repisa.app.data.AutoReason, detail: String?, force: Boolean = false): Boolean = autoMutex.withLock {
        val count = _games.value.size + archive.size
        val log = autoBackups.value
        val most = log.maxOfOrNull { it.games } ?: 0
        if (count == 0 || (!force && reason != com.repisa.app.data.AutoReason.MANUAL && most >= 10 && count < most / 2)) {
            if (reason == com.repisa.app.data.AutoReason.MANUAL || count > 0) message.value = L10n.s(R.string.auto_backup_skipped_small)
            return@withLock false
        }
        val keep = settings.autoBackupKeep
        val slot = com.repisa.app.data.AutoBackup.nextSlot(log, keep)
        autoDirty = false
        val bytes = autoStore.write(slot, backupText(), settings.autoBackupFolder)
        val next = com.repisa.app.data.AutoBackup.record(log,
            com.repisa.app.data.AutoEntry(slot, System.currentTimeMillis(), _games.value.size, reason.name, detail, bytes), keep)
        autoBackups.value = next
        settings.autoBackupLogJson = kotlinx.serialization.json.Json.encodeToString(com.repisa.app.data.AutoBackup.logSerializer, next)
        true
    }

    /**
     * Vigila los cambios: tras 45 s sin cambios (y como mucho una cada 10 min) hace una copia; además una al día
     * aunque no cambie nada. Las de después de jugar y antes de restaurar se hacen aparte, sin esperar.
     */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun watchAutoBackup() {
        settings.prefsForBackup.registerOnSharedPreferenceChangeListener(prefsListener)
        viewModelScope.launch {
            combine(_games, sessions, goals, collections, statusLog) { _, _, _, _, _ -> Unit }.drop(1).collect { markDirty() }
        }
        viewModelScope.launch {
            autoTick.collectLatest {
                if (!autoDirty) return@collectLatest
                kotlinx.coroutines.delay(com.repisa.app.data.AutoBackup.QUIET)
                val last = autoBackups.value.maxOfOrNull { it.at } ?: 0L
                val wait = last + com.repisa.app.data.AutoBackup.MIN_GAP - System.currentTimeMillis()
                if (wait > 0) kotlinx.coroutines.delay(wait)
                if (autoDirty && autoBackupOn.value) runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.EDIT, null) }
            }
        }
        viewModelScope.launch {
            kotlinx.coroutines.delay(20_000)
            val last = autoBackups.value.maxOfOrNull { it.at } ?: 0L
            if (autoBackupOn.value && System.currentTimeMillis() - last > com.repisa.app.data.AutoBackup.DAY)
                runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.DAILY, null) }
        }
    }

    /** Al salir de Repisa (o abrir un juego): si quedó algo sin copiar, se copia ya. */
    fun flushAutoBackup() {
        if (autoDirty && autoBackupOn.value) viewModelScope.launch { runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.EDIT, null) } }
    }

    fun backupNow() = viewModelScope.launch {
        if (runCatching { makeAutoBackup(com.repisa.app.data.AutoReason.MANUAL, null, force = true) }.getOrDefault(false))
            message.value = L10n.s(R.string.auto_backup_saved)
    }

    fun setAutoBackup(on: Boolean) { settings.autoBackup = on; autoBackupOn.value = on; if (on) markDirty() }

    fun setAutoBackupKeep(n: Int) {
        settings.autoBackupKeep = n
        autoStore.trim(n)
        val next = autoBackups.value.filter { it.slot <= n }
        autoBackups.value = next
        settings.autoBackupLogJson = kotlinx.serialization.json.Json.encodeToString(com.repisa.app.data.AutoBackup.logSerializer, next)
    }

    /** Carpeta del usuario donde guardar también las copias (null = solo dentro de Repisa). */
    fun setAutoBackupFolder(uri: android.net.Uri?) {
        val app = getApplication<android.app.Application>()
        settings.autoBackupFolder?.let { old -> runCatching {
            app.contentResolver.releasePersistableUriPermission(android.net.Uri.parse(old),
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } }
        if (uri != null) runCatching {
            app.contentResolver.takePersistableUriPermission(uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        settings.autoBackupFolder = uri?.toString()
        autoBackupFolder.value = uri?.toString()
        if (uri != null) backupNow()
    }

    /** Restaura una copia automática (se une con lo que hay, como «Importar copia»). */
    fun restoreAutoBackup(e: com.repisa.app.data.AutoEntry) {
        val f = autoStore.file(e.slot)
        if (f.exists()) importBackup(android.net.Uri.fromFile(f)) else message.value = L10n.s(R.string.backup_failed, f.name)
    }

    override fun onCleared() {
        settings.prefsForBackup.unregisterOnSharedPreferenceChangeListener(prefsListener)
        super.onCleared()
    }

    // ---- Estadísticas: pendientes de cada mes ----

    private val snapSer = kotlinx.serialization.builtins.MapSerializer(String.serializer(), Int.serializer())
    /** Pendientes anotados al final de cada mes (el último valor visto ese mes). */
    val backlogSnapshots = MutableStateFlow(runCatching { kotlinx.serialization.json.Json.decodeFromString(snapSer, settings.backlogSnapshotsJson ?: "{}") }.getOrDefault(emptyMap()))

    /** Anota cuántos pendientes hay este mes cada vez que cambia la biblioteca (guarda los últimos 3 años). */
    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun watchBacklog() = viewModelScope.launch {
        historyGames.debounce(3000).collect { list ->
            val n = list.count { it.playStatus == com.repisa.app.model.PlayStatus.BACKLOG && !it.excludedFrom(com.repisa.app.model.ExcludeFrom.STATS) }
            val k = com.repisa.app.model.Insights.monthKey(System.currentTimeMillis())
            val cur = backlogSnapshots.value
            if (cur[k] == n) return@collect
            val next: Map<String, Int> = (cur + (k to n)).entries.sortedBy { it.key }.takeLast(36).associate { it.key to it.value }
            backlogSnapshots.value = next
            settings.backlogSnapshotsJson = kotlinx.serialization.json.Json.encodeToString(snapSer, next)
        }
    }

    /** Pide el cambio de moneda si aún no se tiene (para el coste por hora con precios en otras monedas). */
    fun ensureRates() { viewModelScope.launch { loadRates() } }

    // ---- Ficha de precios de la lista de deseos ----

    /** Lo que muestra la ficha de precios: el juego, lo que se ha podido consultar y el historial guardado. */
    data class PriceView(
        val item: com.repisa.app.sources.WishItem,
        val country: String,
        val report: com.repisa.app.sources.PriceReport? = null,
        val history: List<com.repisa.app.data.PricePoint> = emptyList(),
        val loading: Boolean = true,
        val error: String? = null,
    )

    val priceView = MutableStateFlow<PriceView?>(null)
    /** Cambio de 1 USD a cada moneda (vacío hasta que se consulta). */
    val priceRates = MutableStateFlow<Map<String, Double>>(emptyMap())
    /** Moneda elegida para ver los precios (null = la de tu tienda). */
    val priceCurrency = MutableStateFlow(settings.priceCurrency)
    fun setPriceCurrency(code: String?) { settings.priceCurrency = code; priceCurrency.value = code }

    private val priceCache = HashMap<Long, com.repisa.app.sources.PriceReport>()
    private var ratesAt = 0L
    private var priceJob: Job? = null

    /** País de tu tienda de Steam (el de la última revisión; si no, el del teléfono; si no, EE. UU.). */
    val priceCountry: String get() = settings.wishCountry
        ?: java.util.Locale.getDefault().country.takeIf { it.length == 2 && it.all(Char::isLetter) } ?: "US"

    /** Abre la ficha de un juego de la lista de deseos y consulta sus precios (guardados 6 horas). */
    fun openWish(appId: Long) {
        val item = wishlist.value.firstOrNull { it.appId == appId } ?: return
        val country = priceCountry
        val cached = priceCache[appId]?.takeIf { System.currentTimeMillis() - it.checkedAt < 6 * 3600_000L }
        priceView.value = PriceView(item, country, cached, loading = cached == null)
        priceJob?.cancel()
        priceJob = viewModelScope.launch {
            val history = runCatching { com.repisa.app.data.PriceHistory(getApplication()).load()[appId].orEmpty() }.getOrDefault(emptyList())
            priceView.update { v -> if (v?.item?.appId == appId) v.copy(history = history) else v }
            // El cambio de moneda a la vez que los precios (no uno detrás del otro).
            launch { loadRates() }
            if (cached == null) loadPrices(item, country)
        }
    }

    /** Vuelve a consultar los precios de la ficha abierta. */
    fun refreshPrices() {
        val v = priceView.value ?: return
        priceCache.remove(v.item.appId)
        priceView.value = v.copy(loading = true, error = null)
        priceJob?.cancel()
        priceJob = viewModelScope.launch { launch { loadRates(force = true) }; loadPrices(v.item, v.country) }
    }

    fun closeWish() { priceJob?.cancel(); priceView.value = null }

    private suspend fun loadPrices(item: com.repisa.app.sources.WishItem, country: String) {
        val report = kotlinx.coroutines.coroutineScope {
            val regions = async { runCatching { com.repisa.app.sources.Prices.regions(item.appId, listOf(country) + com.repisa.app.sources.Prices.COUNTRIES) }.getOrNull() }
            val deals = async { com.repisa.app.sources.Prices.deals(item.appId) }
            val d = deals.await()
            val r = regions.await()
            if (r == null && d == null) null // ni Steam ni CheapShark respondieron: sin conexión
            else com.repisa.app.sources.PriceReport(item.appId, r.orEmpty(), d?.first.orEmpty(), d?.second, d?.third, System.currentTimeMillis())
        }
        if (report != null) priceCache[item.appId] = report
        priceView.update { v ->
            if (v == null || v.item.appId != item.appId) v
            else v.copy(report = report ?: v.report, loading = false, error = if (report == null) L10n.s(R.string.price_error) else null)
        }
    }

    private suspend fun loadRates(force: Boolean = false) {
        if (!force && priceRates.value.isNotEmpty() && System.currentTimeMillis() - ratesAt < 12 * 3600_000L) return
        runCatching { com.repisa.app.sources.Prices.rates() }.getOrNull()?.takeIf { it.isNotEmpty() }?.let {
            priceRates.value = it; ratesAt = System.currentTimeMillis()
        }
    }

    /** Solo para las capturas de prueba: una ficha con datos ya puestos. */
    fun showPricesForTest(view: PriceView, rates: Map<String, Double>) {
        priceRates.value = rates; ratesAt = System.currentTimeMillis(); priceView.value = view
    }

    // Al final de la clase: aquí ya existen la biblioteca, las partidas y la lista de deseos.
    init {
        viewModelScope.launch {
            libraryLoaded.await()
            @OptIn(kotlinx.coroutines.FlowPreview::class)
            combine(displayGames, sessions, wishlist, collections) { _, _, _, _ -> Unit }
                .debounce(1500)
                .collect { runCatching { recomputeAchievements() } }
        }
    }
}

/** Claves con las que se guardan las fechas de platinos y logros de la app. */
private const val PLAT_KEY = "__platinum__"
private const val APP_KEY = "__app__"

/** Caja de la lista de deseos: un juego de Steam que no está en la biblioteca (id «wish:<appid>»). */
fun com.repisa.app.sources.WishItem.toGame() = Game(
    id = "wish:$appId", source = Source.STEAM, title = name, consoleId = "pc", coverUrl = cover,
    storeUrl = "https://store.steampowered.com/app/$appId", status = com.repisa.app.model.PlayStatus.NOT_APPLICABLE.name,
)

val Game.isWish: Boolean get() = id.startsWith("wish:")

