package com.repisa.app.data

import android.content.Context
import androidx.core.content.edit

/** Preferencias y credenciales. Se guardan en el almacenamiento privado de la app. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("repisa", Context.MODE_PRIVATE)

    private fun str(key: String) = prefs.getString(key, null)?.takeIf { it.isNotBlank() }
    private fun put(key: String, value: String?) = prefs.edit { if (value == null) remove(key) else putString(key, value) }

    /** Datos sensibles: cifrados con el almacén seguro de Android (ver [SecureStore]). */
    private val secure = SecureStore(context)

    private val secretCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    private fun secret(key: String): String? {
        secretCache[key]?.let { return it.ifEmpty { null } }
        secure.get(key)?.takeIf { it.isNotBlank() }?.let { secretCache[key] = it; return it }
        // Versiones anteriores los guardaban sin cifrar: se pasan al almacén cifrado y se borran de aquí.
        val old = str(key) ?: return null
        runCatching { secure.put(key, old) }.onSuccess { prefs.edit { remove(key) } }
        return old
    }

    private fun putSecret(key: String, value: String?) {
        secretCache[key] = value.orEmpty()
        // Si el almacén cifrado fallara, el dato se queda solo en memoria (hasta cerrar la app): nunca se escribe sin cifrar.
        runCatching { secure.put(key, value) }
        prefs.edit { remove(key) }
    }

    /** Claves de las preferencias que nunca salen de la app (ni en la copia de seguridad de Repisa). */
    companion object {
        val SECRET_KEYS = setOf("steam_key", "steam_refresh", "epic_access", "epic_refresh", "sgdb_key", "ra_api_key")
        /** Carpetas: los permisos de Android no sobreviven a reinstalar, así que no se exportan. */
        val DEVICE_KEYS = setOf("rom_folders", "esde_folder", "ra_folder", "cocoon_folder", "session_game", "session_pkg",
            "session_start", "last_auto_sync", "android_plays_at", "frontend_report", "cover_pass", "facts_pass", "ach_pass", "last_update_check", "onboarding_step", "steam_installed",
            // Avisos de versión de este aparato (al restaurar en otra consola no tienen sentido).
            "update_skipped",
            // Copias automáticas: la carpeta (permiso de este aparato) y la lista de las que hay aquí.
            "auto_backup_folder", "auto_backup_log")
    }

    val prefsForBackup: android.content.SharedPreferences get() = prefs

    // --- Steam ---
    var steamApiKey: String? get() = secret("steam_key"); set(v) = putSecret("steam_key", v?.trim())
    /** Lo que escribió el usuario: SteamID64, nombre personalizado o URL del perfil. */
    var steamUser: String? get() = str("steam_user"); set(v) = put("steam_user", v?.trim())

    /** Cuenta vinculada iniciando sesión (sin clave de API). */
    var steamLinkedId: String? get() = str("steam_linked_id"); set(v) = put("steam_linked_id", v)
    var steamLinkedName: String? get() = str("steam_linked_name"); set(v) = put("steam_linked_name", v)
    /** Copia del pase largo de renovación de la sesión web de Steam (cifrada). */
    var steamRefreshCookie: String? get() = secret("steam_refresh"); set(v) = putSecret("steam_refresh", v)
    val steamConfigured: Boolean get() = steamLinkedId != null || (steamApiKey != null && steamUser != null)

    // --- Epic ---
    var epicAccessToken: String? get() = secret("epic_access"); set(v) = putSecret("epic_access", v)
    var epicRefreshToken: String? get() = secret("epic_refresh"); set(v) = putSecret("epic_refresh", v)
    var epicAccountId: String? get() = str("epic_account"); set(v) = put("epic_account", v)
    var epicDisplayName: String? get() = str("epic_name"); set(v) = put("epic_name", v)
    /** Cliente de Epic con el que se obtuvo la sesión: "launcher" (lanzador) o "device" (vinculación con código). */
    var epicClient: String get() = str("epic_client") ?: "launcher"; set(v) = put("epic_client", v)
    var epicExpiresAt: Long
        get() = prefs.getLong("epic_expires", 0)
        set(v) = prefs.edit { putLong("epic_expires", v) }

    fun clearEpic() {
        epicAccessToken = null; epicRefreshToken = null; epicAccountId = null; epicDisplayName = null; epicExpiresAt = 0
        put("epic_client", null)
    }

    // --- Emuladores (URIs de carpetas concedidas con el selector de Android) ---
    var romFolders: Set<String>
        get() = prefs.getStringSet("rom_folders", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("rom_folders", v) }
    var esdeFolder: String? get() = str("esde_folder"); set(v) = put("esde_folder", v)
    var retroarchFolder: String? get() = str("ra_folder"); set(v) = put("ra_folder", v)
    /** Carpeta de datos de Cocoon (o cualquier carpeta con gamelist.xml exportados). */
    var cocoonFolder: String? get() = str("cocoon_folder"); set(v) = put("cocoon_folder", v)
    /** Al escribir el tiempo a mano: true = es el tiempo total del juego; false = se suma al registrado. */
    var manualTimeIsTotal: Boolean
        get() = prefs.getBoolean("manual_time_total", false)
        set(v) = prefs.edit { putBoolean("manual_time_total", v) }
    /** RetroAchievements: usuario y clave de la Web API (la clave va cifrada). */
    var raUser: String? get() = str("ra_user"); set(v) = put("ra_user", v?.trim()?.ifBlank { null })
    var raApiKey: String? get() = secret("ra_api_key"); set(v) = putSecret("ra_api_key", v?.trim()?.ifBlank { null })

    /** Valores JSON propios (logros marcados a mano...); viajan en la copia de seguridad. */
    fun rawString(key: String): String? = str(key)
    fun putRawString(key: String, value: String?) = put(key, value)

    /** Guía de primera vez terminada, y en qué paso iba. */
    /** Cuándo se empezó a usar Repisa (para saber si ya toca el resumen del año). */
    var firstUse: Long
        get() = prefs.getLong("first_use", 0L)
        set(v) = prefs.edit { putLong("first_use", v) }
    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(v) = prefs.edit { putBoolean("onboarding_done", v) }
    var onboardingStep: Int
        get() = prefs.getInt("onboarding_step", 0)
        set(v) = prefs.edit { putInt("onboarding_step", v) }

    /** Estado automático: sin tiempo = Pendiente, con tiempo = Jugando (si no se puso a mano). */
    var autoStatus: Boolean
        get() = prefs.getBoolean("auto_status", true)
        set(v) = prefs.edit { putBoolean("auto_status", v) }

    /** Colecciones propias, en JSON: [{"id":"c1","name":"Probar"}, ...] (en orden). */
    var collectionsJson: String? get() = str("collections"); set(v) = put("collections", v)

    /** Borra lo que guardaban las sagas (se quitaron en la 0.15.8). */
    fun forgetSagas() = prefs.edit { remove("saga_prefs"); remove("saga_missing") }

    /** Lista compacta: la biblioteca en filas (carátula pequeña, nombre, consola, horas) en vez de cajas en repisas. */
    var compactList: Boolean
        get() = prefs.getBoolean("compact_list", false)
        set(v) = prefs.edit { putBoolean("compact_list", v) }

    /** Repisa «Seguir jugando» arriba del todo. */
    var continueShelf: Boolean
        get() = prefs.getBoolean("continue_shelf", true)
        set(v) = prefs.edit { putBoolean("continue_shelf", v) }
    /** Orden de las repisas por estado («PLAYING,BACKLOG,...»). */
    var statusOrder: String? get() = str("status_order"); set(v) = put("status_order", v)
    /** Objetivos personales (JSON) y el registro de cambios de estado con el que se cuentan. */
    var goalsJson: String? get() = str("goals"); set(v) = put("goals", v)
    /** La sección «Mis objetivos» desplegada (se recuerda). */
    var goalsOpen: Boolean get() = prefs.getBoolean("goals_open", true); set(v) = prefs.edit { putBoolean("goals_open", v) }
    var statusLogJson: String? get() = str("status_log"); set(v) = put("status_log", v)
    /** Géneros creados por el usuario (uno por línea). */
    var customGenres: List<String>
        get() = str("custom_genres")?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        set(v) = put("custom_genres", v.joinToString("\n").ifBlank { null })
    /** Copias de seguridad automáticas (ver [AutoBackup]). */
    var autoBackup: Boolean get() = prefs.getBoolean("auto_backup", true); set(v) = prefs.edit { putBoolean("auto_backup", v) }
    var autoBackupKeep: Int get() = prefs.getInt("auto_backup_keep", 5).coerceIn(1, 20); set(v) = prefs.edit { putInt("auto_backup_keep", v) }
    var autoBackupFolder: String? get() = str("auto_backup_folder"); set(v) = put("auto_backup_folder", v)
    var autoBackupLogJson: String? get() = str("auto_backup_log"); set(v) = put("auto_backup_log", v)
    /** Pendientes al final de cada mes («2026-11» → n), para el progreso de la biblioteca en Estadísticas. */
    var backlogSnapshotsJson: String? get() = str("backlog_snapshots"); set(v) = put("backlog_snapshots", v)
    /** Colores elegidos para los estados («PLAYING=FF4A9FE8,...»); sin guardar = los de serie. */
    var statusColors: String? get() = str("status_colors"); set(v) = put("status_colors", v)
    /** Repisas plegadas (solo se ve su placa): «continue», «col:<id>», «grp:<agrupación>:<título>». */
    var collapsedShelves: Set<String>
        get() = prefs.getStringSet("collapsed_shelves", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("collapsed_shelves", v) }
    /**
     * Juegos de Steam instalados en esta consola (su número de Steam), leídos de los accesos directos `.steamappid`
     * que crea Steam Shortcut Generator en la carpeta de ROMs. Se abren con GameNative.
     */
    /** ARMSX3: si comparte sus juegos instalados (OK, OFF, NONE; null sin ARMSX3) y la última lista que compartió. */
    var armsx3Share: String? get() = str("armsx3_share"); set(v) = put("armsx3_share", v)
    var armsx3Titles: String? get() = str("armsx3_titles"); set(v) = put("armsx3_titles", v)
    var steamInstalledIds: Set<String>
        get() = prefs.getStringSet("steam_installed", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("steam_installed", v) }
    /** Animación al pulsar «Jugar»: "always" (siempre), "daily" (la primera vez de cada día) o "never". */
    var launchAnimation: String get() = str("launch_animation") ?: "always"; set(v) = put("launch_animation", v)
    var lastLaunchAnimationDay: String? get() = str("launch_animation_day"); set(v) = put("launch_animation_day", v)
    /** Cinta de estado en la esquina de las cajas. */
    var showStatusOnBoxes: Boolean
        get() = prefs.getBoolean("status_on_boxes", true)
        set(v) = prefs.edit { putBoolean("status_on_boxes", v) }
    /** Lo que tardan las dos pantallas en desvanecerse al cerrar un juego (de «Cerrando…» a Repisa), en ms. */
    var closeFadeMs: Int
        get() = (prefs.getInt("close_fade_ms", 500) / 100 * 100).coerceIn(100, 1500)
        set(v) = prefs.edit { putInt("close_fade_ms", v.coerceIn(100, 1500)) }
    /** Versión que pediste no volver a avisar («Omitir esta versión»). La siguiente sí avisa. */
    var skippedVersion: String?
        get() = str("update_skipped")
        set(v) = put("update_skipped", v)
    /** Al volver de jugar, avisar de los logros conseguidos en esa partida (Steam y RetroAchievements). */
    var achievementAlerts: Boolean
        get() = prefs.getBoolean("achievement_alerts", true)
        set(v) = prefs.edit { putBoolean("achievement_alerts", v) }
    /** Al jugar, panel del juego en la pantalla de abajo (salvo DS/3DS). */
    var companionPanel: Boolean
        get() = prefs.getBoolean("companion_panel", true)
        set(v) = prefs.edit { putBoolean("companion_panel", v) }
    /** Juegos de Android: si se buscan, y los que marcaste tú como juego (o quitaste) en Ajustes → Juegos de Android. */
    var androidGames: Boolean
        get() = prefs.getBoolean("android_games", true)
        set(v) = prefs.edit { putBoolean("android_games", v) }
    var androidAdded: Set<String>
        get() = prefs.getStringSet("android_added", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("android_added", v) }
    var androidRemoved: Set<String>
        get() = prefs.getStringSet("android_removed", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("android_removed", v) }
    /** Hasta cuándo se leyeron las partidas de los juegos de Android (para no repetirlas). */
    var androidPlaysAt: Long
        get() = prefs.getLong("android_plays_at", 0L)
        set(v) = prefs.edit { putLong("android_plays_at", v) }
    /** «La última vez…»: recuerdos de la partida anterior en la pantalla de abajo al volver a jugar (ver [Recaps]). */
    var recaps: Boolean
        get() = prefs.getBoolean("recaps", true)
        set(v) = prefs.edit { putBoolean("recaps", v) }
    /** Filtro de los recuerdos: «bw» blanco y negro, «sepia», «vintage» o «color». */
    var recapFilter: String
        get() = prefs.getString("recap_filter", "bw") ?: "bw"
        set(v) = prefs.edit { putString("recap_filter", v) }
    /** Juegos que el usuario quitó de la repisa (no vuelven al sincronizar). */
    var hiddenGames: Set<String>
        get() = prefs.getStringSet("hidden_games", emptySet()) ?: emptySet()
        set(v) = prefs.edit { putStringSet("hidden_games", v) }
    /** Resumen de la última lectura de ES-DE/Cocoon (ver FrontendReport). */
    var frontendReport: String? get() = str("frontend_report"); set(v) = put("frontend_report", v)
    val hasEmulatorSources: Boolean
        get() = romFolders.isNotEmpty() || esdeFolder != null || retroarchFolder != null || cocoonFolder != null

    /** Emulador elegido por consola: "consoleId" -> nombre de paquete. */
    fun emulatorFor(consoleId: String): String? = str("emu_$consoleId")
    fun setEmulatorFor(consoleId: String, pkg: String?) = put("emu_$consoleId", pkg)

    // --- Metadatos ---
    /** Clave gratuita de https://www.steamgriddb.com/profile/preferences/api (buscador de carátulas). */
    var steamGridDbKey: String? get() = secret("sgdb_key"); set(v) = putSecret("sgdb_key", v?.trim())
    /** Última "pasada" automática de búsqueda de carátulas que faltan (ver LibraryViewModel.COVER_PASS). */
    var achPass: Int
        get() = prefs.getInt("ach_pass", 0)
        set(v) = prefs.edit { putInt("ach_pass", v) }
    /** Juegos quitados de «Seguir jugando» y cuándo («id=hora;id=hora»). */
    var continueHidden: Map<String, Long>
        get() = str("continue_hidden")?.split(';')?.mapNotNull { e -> e.substringBeforeLast('=').takeIf { it.isNotBlank() }
            ?.let { it to (e.substringAfterLast('=').toLongOrNull() ?: 0L) } }?.toMap() ?: emptyMap()
        set(v) = put("continue_hidden", v.entries.joinToString(";") { "${it.key}=${it.value}" })
    var genrePass: Int
        get() = prefs.getInt("genre_pass", 0)
        set(v) = prefs.edit { putInt("genre_pass", v) }
    var factsPass: Int
        get() = prefs.getInt("facts_pass", 0)
        set(v) = prefs.edit { putInt("facts_pass", v) }
    var coverPass: Int
        get() = prefs.getInt("cover_pass", 0)
        set(v) = prefs.edit { putInt("cover_pass", v) }
    var useLibretroCovers: Boolean
        get() = prefs.getBoolean("libretro_covers", true)
        set(v) = prefs.edit { putBoolean("libretro_covers", v) }

    // --- Pantalla ---
    var secondScreen: Boolean
        get() = prefs.getBoolean("second_screen", true)
        set(v) = prefs.edit { putBoolean("second_screen", v) }
    var shelfHeightDp: Int
        get() = prefs.getInt("shelf_height", 140)
        set(v) = prefs.edit { putInt("shelf_height", v) }

    /** Última sincronización automática (epoch ms). */
    var lastAutoSync: Long
        get() = prefs.getLong("last_auto_sync", 0)
        set(v) = prefs.edit { putLong("last_auto_sync", v) }

    // --- Calificaciones ---
    var ratingScale: String get() = str("rating_scale") ?: "TEN"; set(v) = put("rating_scale", v)
    /** Plantilla de criterios (JSON) con la que empieza cada calificación nueva. */
    var ratingTemplate: String? get() = str("rating_template"); set(v) = put("rating_template", v)
    /** Plantillas de calificación (lista; la primera es la general). */
    var ratingTemplates: String? get() = str("rating_templates"); set(v) = put("rating_templates", v)
    /** Ya se pasó la plantilla General de serie a los 8 aspectos nuevos (solo se hace una vez). */
    var criteriaV2: Boolean
        get() = prefs.getBoolean("criteria_v2", false)
        set(v) = prefs.edit { putBoolean("criteria_v2", v) }

    // --- Vista ---
    var sortMode: String get() = str("sort") ?: "ALPHA"; set(v) = put("sort", v)
    var groupMode: String get() = str("group") ?: "NONE"; set(v) = put("group", v)

    // --- Sesión de juego en curso (para medir tiempo) ---
    var pendingSessionGame: String? get() = str("session_game"); set(v) = put("session_game", v)
    var pendingSessionPackage: String? get() = str("session_pkg"); set(v) = put("session_pkg", v)
    var pendingSessionStart: Long
        get() = prefs.getLong("session_start", 0)
        set(v) = prefs.edit { putLong("session_start", v) }

    // --- Temas, salvapantallas y lista de deseos ---
    /** Tema de vitrina ([com.repisa.app.ui.ShelfTheme]). */
    var shelfTheme: String? get() = str("shelf_theme"); set(v) = put("shelf_theme", v)
    /** Tema personalizado: «textura|pared|baldas|luz» (colores ARGB). */
    var customTheme: String? get() = str("custom_theme"); set(v) = put("custom_theme", v)
    /** Minutos sin tocar nada hasta que salta el salvapantallas (0 = nunca). */
    var screensaverMinutes: Int
        get() = prefs.getInt("screensaver_min", 5)
        set(v) = prefs.edit { putInt("screensaver_min", v) }
    /** Repisa «Lista de deseos» de Steam y avisos de bajada de precio. */
    var wishlistShelf: Boolean
        get() = prefs.getBoolean("wishlist_shelf", true)
        set(v) = prefs.edit { putBoolean("wishlist_shelf", v) }
    var wishlistAlerts: Boolean
        get() = prefs.getBoolean("wishlist_alerts", true)
        set(v) = prefs.edit { putBoolean("wishlist_alerts", v) }
    /** Revisar los precios también con Repisa cerrada (cada 6 horas). */
    var wishlistBackground: Boolean
        get() = prefs.getBoolean("wishlist_background", true)
        set(v) = prefs.edit { putBoolean("wishlist_background", v) }
    /** Orden de la repisa de la lista de deseos: STEAM, NAME, PRICE_DESC, PRICE_ASC, DISCOUNT. */
    var wishlistSort: String get() = str("wishlist_sort") ?: "STEAM"; set(v) = put("wishlist_sort", v)
    /** Moneda en la que ver los precios de la lista de deseos (null = la de tu tienda de Steam). */
    var priceCurrency: String? get() = str("price_currency"); set(v) = put("price_currency", v)
    /** País de la tienda de Steam de la última revisión de la lista de deseos. */
    var wishCountry: String? get() = str("wish_country"); set(v) = put("wish_country", v)
}
