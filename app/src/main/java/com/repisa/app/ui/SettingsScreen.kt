package com.repisa.app.ui

import kotlin.math.roundToInt
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.composed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.repisa.app.R
import com.repisa.app.data.SafTree
import com.repisa.app.i18n.AppLanguage
import com.repisa.app.i18n.L10n
import com.repisa.app.launch.AppInfo
import com.repisa.app.model.Consoles
import com.repisa.app.model.label
import com.repisa.app.model.Source
import com.repisa.app.sources.EpicSource
import com.repisa.app.sources.SteamLogin
import org.json.JSONObject

private enum class Page(val titleRes: Int, val subRes: Int?, val emoji: String) {
    EMULATORS(R.string.menu_emulators, R.string.menu_emulators_sub, "🎮"),
    ANDROID(R.string.menu_android, R.string.menu_android_sub, "📱"),
    COVERS(R.string.menu_covers, R.string.menu_covers_sub, "🖼"),
    PLAYTIME(R.string.menu_playtime, R.string.menu_playtime_sub, "⏰"),
    DISPLAY(R.string.menu_display, R.string.menu_display_sub, "📺"),
    THEMES(R.string.menu_themes, R.string.menu_themes_sub, "🎨"),
    APP_ICON(R.string.menu_app_icon, R.string.menu_app_icon_sub, "✨"),
    COLLECTIONS(R.string.menu_collections, R.string.menu_collections_sub, "📂"),
    STORAGE(R.string.menu_storage, R.string.menu_storage_sub, "🗄"),
    LANGUAGE(R.string.menu_language, null, "🌐"),
    DATA(R.string.menu_data, R.string.menu_data_sub, "💾"),
    DIAGNOSTICS(R.string.menu_diagnostics, R.string.menu_diagnostics_sub, "🩺"),
}

/**
 * Ajustes: Steam y Epic en la página principal y el resto agrupado en submenús.
 * [onLanguageChanged] recrea la pantalla con el idioma nuevo.
 */
@Composable
fun SettingsScreen(vm: LibraryViewModel, onBack: () -> Unit, onLanguageChanged: () -> Unit) {
    var page by rememberSaveable { mutableStateOf<Page?>(null) }
    // Al volver de un submenú, la página principal sigue donde estaba y el foco vuelve a ese submenú.
    var lastPage by rememberSaveable { mutableStateOf<Page?>(null) }
    val mainScroll = rememberSaveable(saver = androidx.compose.foundation.ScrollState.Saver) { androidx.compose.foundation.ScrollState(0) }
    // Se incrementa al cambiar un ajuste: las páginas lo leen para releer preferencias SIN reiniciar
    // el desplazamiento ni los campos que el usuario está escribiendo.
    var tick by remember { mutableIntStateOf(0) }
    val changed: () -> Unit = { tick++ }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    BackHandler(enabled = page != null) { page = null }
    // Para el botón B del mando (lo atiende la actividad antes que esta pantalla): primero vuelve del submenú.
    androidx.compose.runtime.DisposableEffect(page) {
        vm.settingsBack = if (page != null) ({ page = null; true }) else null
        onDispose { vm.settingsBack = null }
    }
    LaunchedEffect(Unit) { vm.debugPage?.let { p -> page = Page.entries.firstOrNull { it.name == p }; vm.debugPage = null } }

    Column(Modifier.fillMaxSize().roomBackground()) {
        Row(Modifier.fillMaxWidth().background(Color(0xCC120C09)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (page != null) page = null else onBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Color.White)
            }
            Text(
                page?.let { stringResource(it.titleRes) } ?: stringResource(R.string.settings),
                color = Color(0xFFFFD27A), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = DisplayFont,
            )
            Spacer(Modifier.weight(1f))
            if (page == null) {
                // «?»: vuelve a reproducir el tutorial que explica cada botón de Repisa.
                OutlinedButton(onClick = { vm.startTour() }, modifier = Modifier.tourTarget("set_help").padding(end = 8.dp)) {
                    Text("?", color = Color(0xFFFFD27A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Button(onClick = { vm.syncAll(); onBack() }) { Text(stringResource(R.string.sync_all)) }
            }
        }
        val scroll = if (page == null) mainScroll else pageScrollState(page)
        Column(
            Modifier.fillMaxSize().padScrollFallback(scroll).verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (page) {
                null -> MainPage(vm, tick, changed, lastPage) { lastPage = it; page = it }
                Page.EMULATORS -> EmulatorsPage(vm, tick, changed)
                Page.COVERS -> CoversPage(vm, tick, changed, onBack)
                Page.PLAYTIME -> PlaytimePage(vm, tick)
                Page.DISPLAY -> DisplayPage(vm, tick, changed)
                Page.THEMES -> ThemesPage(vm)
                Page.APP_ICON -> AppIconPage()
                Page.DATA -> DataPage(vm)
                Page.DIAGNOSTICS -> DiagnosticsPage(vm)
                Page.COLLECTIONS -> CollectionsPage(vm)
                Page.STORAGE -> StoragePage(vm)
                Page.ANDROID -> AndroidGamesPage(vm)
                Page.LANGUAGE -> LanguageList(L10n.current) { lang ->
                    L10n.setLanguage(vm.getApplication<android.app.Application>(), lang); onLanguageChanged()
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

/**
 * Ajustes → Juegos de Android: verlos o no, el permiso del tiempo de juego y la lista de apps instaladas para marcar
 * cuáles son juegos (las que se declaran juego vienen marcadas; los ports, como los de Recompa, se marcan a mano).
 */
@Composable
private fun AndroidGamesPage(vm: LibraryViewModel) {
    val s = vm.settings
    val context = androidx.compose.ui.platform.LocalContext.current
    Section("📱 " + stringResource(R.string.menu_android)) {
        var on by remember { mutableStateOf(s.androidGames) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.android_switch), color = Color.White)
                Hint(stringResource(R.string.android_hint))
            }
            Switch(checked = on, onCheckedChange = { on = it; vm.setAndroidGames(it) })
        }
        if (!on) return@Section
        // Sin «Acceso a datos de uso» salen en la repisa, pero sin horas.
        val tick = remember { mutableStateOf(0) }
        val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
        androidx.compose.runtime.DisposableEffect(lifecycle) {
            val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick.value++ }
            lifecycle.lifecycle.addObserver(obs)
            onDispose { lifecycle.lifecycle.removeObserver(obs) }
        }
        val usage = remember(tick.value) { vm.launcher.usage.hasPermission() }
        if (!usage) Row(verticalAlignment = Alignment.CenterVertically) {
            Hint(stringResource(R.string.android_needs_usage), Modifier.weight(1f))
            OutlinedButton(onClick = { runCatching { context.startActivity(vm.launcher.usage.permissionIntent()) } }) {
                Text(stringResource(R.string.grant), color = Color.White)
            }
        }
        // Las apps (en segundo plano: leer las apps instaladas tarda un poco).
        val apps by androidx.compose.runtime.produceState<List<com.repisa.app.sources.AndroidGames.App>?>(null, tick.value) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { com.repisa.app.sources.AndroidGames.launchable(context) }.getOrDefault(emptyList())
            }
        }
        var added by remember { mutableStateOf(s.androidAdded) }
        var removed by remember { mutableStateOf(s.androidRemoved) }
        var query by remember { mutableStateOf("") }
        val list = apps
        if (list == null) { Hint(stringResource(R.string.android_loading)); return@Section }
        val games = list.count { com.repisa.app.sources.AndroidGames.isGame(it, added, removed) }
        Text(stringResource(R.string.android_count, com.repisa.app.i18n.L10n.games(games)), color = Color(0xFFFFD27A), fontWeight = FontWeight.SemiBold)
        PadOutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.android_search)) })
        // Primero los que son juego; luego el resto, por nombre.
        val shown = list.filter { query.isBlank() || it.label.contains(query.trim(), ignoreCase = true) }
            .sortedWith(compareByDescending<com.repisa.app.sources.AndroidGames.App> { com.repisa.app.sources.AndroidGames.isGame(it, added, removed) }
                .thenBy { it.label.lowercase() })
        shown.forEach { app ->
            val game = com.repisa.app.sources.AndroidGames.isGame(app, added, removed)
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                if (game) {
                    added = added - app.pkg
                    if (app.declaredGame) removed = removed + app.pkg
                } else {
                    added = added + app.pkg
                    removed = removed - app.pkg
                }
                vm.setAndroidMarks(added, removed)
            }.padding(vertical = 4.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Checkbox(checked = game, onCheckedChange = null)
                AppIconImage(app.pkg, Modifier.padding(horizontal = 8.dp).size(36.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.label, color = Color.White, fontSize = 15.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(app.pkg + if (app.declaredGame) " · " + stringResource(R.string.android_declared) else "",
                        color = Color(0xFF9C8A70), fontSize = 11.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** El icono de una app instalada (se lee en segundo plano; mientras, un hueco). */
@Composable
private fun AppIconImage(pkg: String, modifier: Modifier) {
    val icon = rememberAppIcon(pkg, 96)
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(Color(0x22FFFFFF))) {
        icon?.let { androidx.compose.foundation.Image(it, null, Modifier.fillMaxSize()) }
    }
}

/**
 * «La última vez en…»: recuerdos de la partida anterior en la pantalla de abajo al volver a jugar. Activarlo o no, el
 * filtro de las fotos y, si hace falta, el servicio de accesibilidad de Repisa (el que hace las capturas).
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun RecapSettings(vm: LibraryViewModel) {
    val s = vm.settings
    val context = androidx.compose.ui.platform.LocalContext.current
    var on by remember { mutableStateOf(s.recaps) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.recap_setting), color = Color.White)
            Hint(stringResource(R.string.recap_setting_hint))
        }
        Switch(checked = on, onCheckedChange = {
            on = it; s.recaps = it
            // Apagado: fuera los recuerdos guardados (y deja de capturar).
            if (!it) com.repisa.app.data.Recaps.clearAll(context)
        })
    }
    if (!on) return
    var filter by remember { mutableStateOf(com.repisa.app.ui.RecapFilter.of(s.recapFilter)) }
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.recap_filter), color = Color(0xFFBFA98A), fontSize = 13.sp, modifier = Modifier.align(Alignment.CenterVertically))
        com.repisa.app.ui.RecapFilter.entries.forEach { f ->
            androidx.compose.material3.FilterChip(selected = filter == f, onClick = { filter = f; s.recapFilter = f.key },
                label = { Text(stringResource(f.labelRes)) })
        }
    }
    // Las capturas las hace el servicio de accesibilidad de Repisa: si está apagado, se explica y se puede activar.
    val tick = remember { mutableStateOf(0) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick.value++ }
        lifecycle.lifecycle.addObserver(obs)
        onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }
    val service = remember(tick.value) { com.repisa.app.launch.ForceStop.isEnabled(context) }
    if (!service) Row(verticalAlignment = Alignment.CenterVertically) {
        Hint(stringResource(R.string.recap_needs_service), Modifier.weight(1f))
        OutlinedButton(onClick = { runCatching { context.startActivity(com.repisa.app.launch.ForceStop.settingsIntent()) } }) {
            Text(stringResource(R.string.forcestop_enable), color = Color.White)
        }
    }
}

/**
 * Fila que se puede recorrer con el mando aunque no tenga botones (solo texto, como las del Diagnóstico): así al bajar
 * con la cruceta la página se desplaza fila a fila en vez de saltar de un botón al siguiente. Con el foco, un borde.
 */
internal fun Modifier.padFocusRow(): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    this.onFocusChanged { focused = it.isFocused }.focusable()
        .border(if (focused) 2.dp else 0.dp, if (focused) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
}

/**
 * Con el mando, si abajo (o arriba) ya no queda nada que enfocar, la página se desplaza igualmente: así se puede leer
 * hasta el final aunque lo último sea solo texto.
 */
internal fun Modifier.padScrollFallback(scroll: androidx.compose.foundation.ScrollState): Modifier = composed {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val step = with(androidx.compose.ui.platform.LocalDensity.current) { 220.dp.toPx() }
    this.onKeyEvent { e ->
        if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onKeyEvent false
        val dir = when (e.key) {
            androidx.compose.ui.input.key.Key.DirectionDown -> 1
            androidx.compose.ui.input.key.Key.DirectionUp -> -1
            else -> return@onKeyEvent false
        }
        if (focusManager.moveFocus(if (dir > 0) androidx.compose.ui.focus.FocusDirection.Down else androidx.compose.ui.focus.FocusDirection.Up)) true
        else { scope.launch { scroll.animateScrollBy(dir * step) }; true }
    }
}

/** Un desplazamiento distinto por submenú (al entrar en uno se empieza arriba). */
@Composable
private fun pageScrollState(page: Any?): androidx.compose.foundation.ScrollState =
    androidx.compose.runtime.key(page) { rememberScrollState() }

// ---------------------------------------------------------------------------- Página principal

@Composable
private fun MainPage(vm: LibraryViewModel, tick: Int, changed: () -> Unit, returnTo: Page?, open: (Page) -> Unit) {
    val s = vm.settings
    @Suppress("UNUSED_VARIABLE") val t = tick
    var epicWeb by remember { mutableStateOf(false) }
    var steamWeb by remember { mutableStateOf(false) }

    Section(stringResource(R.string.source_steam), Modifier.tourTarget("set_accounts")) {
        if (s.steamLinkedId != null || s.steamApiKey != null) {
            Hint(s.steamLinkedName?.let { stringResource(R.string.steam_linked, it) }
                ?: s.steamLinkedId?.let { stringResource(R.string.steam_linked, "SteamID $it") }
                ?: stringResource(R.string.steam_linked_key))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.syncOne(Source.STEAM) }) { Text(stringResource(R.string.sync)) }
                OutlinedButton(onClick = { vm.steamUnlink(); changed() }) { Text(stringResource(R.string.unlink), color = Color.White) }
            }
        } else {
            Hint(stringResource(R.string.steam_link_hint))
            Button(onClick = { steamWeb = true }) { Text(stringResource(R.string.steam_link)) }
            var advanced by remember { mutableStateOf(false) }
            TextButton(onClick = { advanced = !advanced }) {
                Text(stringResource(if (advanced) R.string.steam_advanced_hide else R.string.steam_advanced_show))
            }
            if (advanced) {
                Hint(stringResource(R.string.steam_key_hint))
                TextButton(onClick = { vm.launcher.openUrl("https://steamcommunity.com/dev/apikey") }) {
                    Text(stringResource(R.string.steam_get_key))
                }
                var key by remember { mutableStateOf(s.steamApiKey.orEmpty()) }
                var user by remember { mutableStateOf(s.steamUser.orEmpty()) }
                Field(stringResource(R.string.steam_key), key, secret = true) { key = it }
                Field(stringResource(R.string.steam_user), user) { user = it }
                Button(onClick = { s.steamApiKey = key; s.steamUser = user; vm.syncOne(Source.STEAM); changed() },
                    enabled = key.isNotBlank() && user.isNotBlank()) { Text(stringResource(R.string.save_and_sync)) }
            }
        }
    }

    Section(stringResource(R.string.source_epic)) {
        if (vm.epic.isLoggedIn) {
            Hint(s.epicDisplayName?.let { stringResource(R.string.epic_connected, it) } ?: stringResource(R.string.epic_connected_plain))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.syncOne(Source.EPIC) }) { Text(stringResource(R.string.sync)) }
                OutlinedButton(onClick = { vm.epicLogout(); changed() }) { Text(stringResource(R.string.sign_out), color = Color.White) }
            }
        } else {
            Hint(stringResource(R.string.epic_link_hint))
            Button(onClick = { epicWeb = true }) { Text(stringResource(R.string.epic_link)) }
            var other by remember { mutableStateOf(false) }
            TextButton(onClick = { other = !other }) {
                Text(stringResource(if (other) R.string.other_methods_hide else R.string.other_methods_show))
            }
            if (other) {
                Hint(stringResource(R.string.epic_code_hint))
                OutlinedButton(onClick = { vm.epicStartLink() }) { Text(stringResource(R.string.epic_link_code), color = Color.White) }
                Hint(stringResource(R.string.epic_browser_hint))
                TextButton(onClick = { vm.launcher.openUrl(EpicSource.LOGIN_URL) }) { Text(stringResource(R.string.epic_open_browser)) }
                var code by remember { mutableStateOf("") }
                Field(stringResource(R.string.epic_auth_code), code) { code = it }
                Button(onClick = { vm.epicLogin(code); code = "" }, enabled = code.isNotBlank()) { Text(stringResource(R.string.use_code)) }
            }
        }
    }

    // RetroAchievements: logros de juegos de emulador (GB, GBA, DS, N64, SNES, PS1, PS2, PSP, GameCube...)
    // Igual que Steam y Epic: los campos solo salen en una ventana al vincular (con el mando, pasar por aquí
    // ya no abre el teclado).
    Section("RetroAchievements") {
        var linking by remember { mutableStateOf(false) }
        if (s.raUser != null && s.raApiKey != null) {
            Hint(stringResource(R.string.ra_linked, s.raUser.orEmpty()))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { vm.checkRetroAchievements() }) { Text(stringResource(R.string.sync)) }
                OutlinedButton(onClick = { s.raUser = null; s.raApiKey = null; changed() }) {
                    Text(stringResource(R.string.unlink), color = Color.White)
                }
            }
        } else {
            Hint(stringResource(R.string.ra_hint))
            Button(onClick = { linking = true }) { Text(stringResource(R.string.ra_link)) }
        }
        if (linking) {
            var user by remember { mutableStateOf(s.raUser.orEmpty()) }
            var key by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { linking = false },
                title = { Text("RetroAchievements") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.ra_hint), fontSize = 13.sp)
                        PadOutlinedTextField(user, { user = it }, label = { Text(stringResource(R.string.ra_user)) }, singleLine = true)
                        PadOutlinedTextField(key, { key = it }, label = { Text(stringResource(R.string.ra_key)) }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        s.raUser = user; s.raApiKey = key; linking = false; changed(); vm.checkRetroAchievements()
                    }, enabled = user.isNotBlank() && key.isNotBlank()) { Text(stringResource(R.string.save)) }
                },
                dismissButton = { TextButton(onClick = { linking = false }) { Text(stringResource(R.string.cancel)) } },
            )
        }
    }

    // Submenús
    Column(Modifier.fillMaxWidth().background(Color(0xB3120C09), RoundedCornerShape(12.dp))) {
        Page.entries.forEachIndexed { i, p ->
            if (i > 0) HorizontalDivider(color = Color(0x22FFFFFF))
            val back = remember { androidx.compose.ui.focus.FocusRequester() }
            if (p == returnTo) LaunchedEffect(Unit) { runCatching { back.requestFocus() } }
            Row(
                Modifier.fillMaxWidth().tourTarget("set_${p.name}").focusRequester(back).clickable { open(p) }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(p.emoji, fontSize = 22.sp, modifier = Modifier.width(40.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(p.titleRes), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    val sub = p.subRes?.let { stringResource(it) }
                        ?: L10n.current?.let { "${it.flag} ${it.nativeName}" }
                    sub?.let { Text(it, color = Color(0xFFBFA98A), fontSize = 12.sp) }
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color(0xFFBFA98A))
            }
        }
    }

    // Abajo del todo: buscar actualización a mano (por si el aviso no salió solo).
    Row(Modifier.fillMaxWidth().tourTarget("set_updates").background(Color(0xB3120C09), RoundedCornerShape(12.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("⬆ " + stringResource(R.string.updates_title), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("Repisa v${com.repisa.app.BuildConfig.VERSION_NAME}", color = Color(0xFFBFA98A), fontSize = 12.sp)
        }
        Button(onClick = { vm.checkForUpdate(quiet = false) }) { Text(stringResource(R.string.updates_check_now)) }
    }

    if (epicWeb) {
        LoginWebDialog(stringResource(R.string.epic_link), EpicSource.LOGIN_URL, onDismiss = { epicWeb = false }) { view, url, done ->
            // Al terminar, Epic muestra un JSON con "authorizationCode".
            if (!url.contains("/id/api/redirect")) return@LoginWebDialog
            view.evaluateJavascript("document.body.innerText") { raw ->
                val text = runCatching { JSONObject("{\"v\":$raw}").getString("v") }.getOrDefault(raw)
                val code = runCatching { JSONObject(text).optString("authorizationCode") }.getOrNull()
                if (!code.isNullOrBlank()) { done(); epicWeb = false; vm.epicLogin(code) }
            }
        }
    }
    val epicLink by vm.epicLink.collectAsState()
    epicLink?.let { state ->
        EpicLinkDialog(state, onOpen = { vm.launcher.openUrl(it) }, onRetry = { vm.epicStartLink() },
            onDismiss = { vm.epicCancelLink(); changed() })
    }
    if (steamWeb) {
        LoginWebDialog(stringResource(R.string.steam_link), SteamLogin.LOGIN_URL, onDismiss = { steamWeb = false }) { _, url, done ->
            // Solo cuando la sesión es buena de verdad: una cookie vieja y caducada no cuenta (si no, el diálogo se
            // cerraba solo antes de poder iniciar sesión y salía «Steam no confirmó la sesión»).
            if (!url.contains("/login") && SteamLogin.hasFreshWebSession()) { done(); steamWeb = false; vm.steamLinked(); changed() }
        }
    }
}

// ---------------------------------------------------------------------------- Colecciones

/**
 * Colecciones propias: cada una con sus juegos, para añadir o quitar juegos, renombrarla o borrarla.
 * Borrar una colección no borra sus juegos.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CollectionsPage(vm: LibraryViewModel) {
    val collections by vm.collections.collectAsState()
    val games by vm.displayGames.collectAsState()
    var creating by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<GameCollection?>(null) }
    var deleting by remember { mutableStateOf<GameCollection?>(null) }
    var picking by remember { mutableStateOf<GameCollection?>(null) }
    // Colección inteligente: null = cerrada; GameCollection(id = "") = una nueva.
    var smart by remember { mutableStateOf<GameCollection?>(null) }
    CustomGenresSection(vm)
    Section(stringResource(R.string.menu_collections)) {
        Hint(stringResource(R.string.collections_hint))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { creating = true }) { Text("＋ " + stringResource(R.string.collection_new)) }
            Button(onClick = { smart = GameCollection("", "") }) { Text("✨ " + stringResource(R.string.smart_new)) }
        }
        Hint(stringResource(R.string.smart_hint))
        if (collections.isEmpty()) Hint(stringResource(R.string.collections_empty))
    }
    val now = remember { System.currentTimeMillis() }
    collections.forEach { c ->
        val rule = c.rule
        val inside = remember(c, games) {
            (rule?.matcher(now)?.let { m -> games.filter(m) } ?: games.filter { c.id in it.collections }).sortedBy { it.sortKey }
        }
        if (rule != null) {
            // Inteligente: sus reglas, editar y borrar; los juegos entran y salen solos (no se quitan a mano).
            Section("✨ " + c.name + "  ·  " + L10n.games(inside.size)) {
                Text(smartSummary(rule), color = Color(0xFFFFD27A), fontSize = 13.sp)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { smart = c }) { Text("✎ " + stringResource(R.string.smart_edit_rules)) }
                    OutlinedButton(onClick = { deleting = c }) { Text("🗑 " + stringResource(R.string.delete), color = Color(0xFFFF8A80)) }
                }
                if (inside.isEmpty()) Hint(stringResource(R.string.smart_no_games))
                inside.take(30).forEach { g ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(g.title, color = Color(0xFFE8D9C0), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f))
                        Text(g.console.label, color = Color(0xFF9C8A70), fontSize = 12.sp)
                    }
                }
                if (inside.size > 30) Hint(stringResource(R.string.smart_more, inside.size - 30))
            }
            return@forEach
        }
        Section("📂 " + c.name + "  ·  " + L10n.games(inside.size)) {
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { picking = c }) { Text("＋ " + stringResource(R.string.collection_add_games)) }
                OutlinedButton(onClick = { renaming = c }) { Text("✎ " + stringResource(R.string.collection_rename), color = Color.White) }
                OutlinedButton(onClick = { deleting = c }) { Text("🗑 " + stringResource(R.string.delete), color = Color(0xFFFF8A80)) }
            }
            if (inside.isEmpty()) Hint(stringResource(R.string.collection_no_games))
            inside.forEach { g ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(g.title, color = Color(0xFFE8D9C0), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f))
                    Text(g.console.label, color = Color(0xFF9C8A70), fontSize = 12.sp)
                    TextButton(onClick = { vm.removeFromCollection(setOf(g.id), c.id) }) { Text("✕ " + stringResource(R.string.remove)) }
                }
            }
        }
    }
    if (creating) CollectionNameDialog(onDismiss = { creating = false }) { vm.createCollection(it); creating = false }
    renaming?.let { c -> CollectionNameDialog(c.name, onDismiss = { renaming = null }) { vm.renameCollection(c.id, it); renaming = null } }
    deleting?.let { c ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            text = { Text(stringResource(R.string.collection_delete_confirm, c.name)) },
            confirmButton = { TextButton(onClick = { vm.deleteCollection(c.id); deleting = null }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    picking?.let { c -> CollectionGamesDialog(c, games, vm, onDismiss = { picking = null }) }
    smart?.let { c ->
        SmartCollectionDialog(c.takeIf { it.id.isNotEmpty() }, games, onDismiss = { smart = null }) { name, rule ->
            vm.saveSmartCollection(c.id.ifEmpty { null }, name, rule); smart = null
        }
    }
}

/** Elegir con casillas qué juegos van en la colección (con buscador). */
@Composable
private fun CollectionGamesDialog(c: GameCollection, games: List<com.repisa.app.model.Game>, vm: LibraryViewModel, onDismiss: () -> Unit) {
    val before = remember(c.id) { games.filter { c.id in it.collections }.map { it.id }.toSet() }
    var chosen by remember(c.id) { mutableStateOf(before) }
    var query by remember { mutableStateOf("") }
    val list = remember(games, query) {
        val q = query.trim().lowercase()
        games.filter { q.isEmpty() || it.title.lowercase().contains(q) }
            .sortedWith(compareByDescending<com.repisa.app.model.Game> { it.id in before }.thenBy { it.sortKey })
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.collection_pick_title, c.name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PadOutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search)) })
                androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    items(list.size, key = { list[it].id }) { i ->
                        val g = list[i]
                        val on = g.id in chosen
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
                            .clickable { chosen = if (on) chosen - g.id else chosen + g.id }) {
                            androidx.compose.material3.Checkbox(on, { chosen = if (on) chosen - g.id else chosen + g.id })
                            Text(g.title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(g.console.label, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                (chosen - before).takeIf { it.isNotEmpty() }?.let { vm.addToCollection(it, c.id) }
                (before - chosen).takeIf { it.isNotEmpty() }?.let { vm.removeFromCollection(it, c.id) }
                onDismiss()
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

// ---------------------------------------------------------------------------- Emuladores

@Composable
private fun EmulatorsPage(vm: LibraryViewModel, tick: Int, changed: () -> Unit) {
    val s = vm.settings
    @Suppress("UNUSED_VARIABLE") val t = tick
    val context = LocalContext.current
    // Cerrar los juegos del todo («Forzar detención») con el servicio de accesibilidad de Repisa (opcional).
    Section("✕ " + stringResource(R.string.forcestop_title)) {
        Hint(stringResource(R.string.forcestop_hint))
        val on = remember(t) { com.repisa.app.launch.ForceStop.isEnabled(context) }
        Text(stringResource(if (on) R.string.forcestop_on else R.string.forcestop_off),
            color = if (on) Color(0xFF8BE28B) else Color(0xFFFFD54F), fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { runCatching { context.startActivity(com.repisa.app.launch.ForceStop.settingsIntent()) } }) {
                Text(stringResource(if (on) R.string.forcestop_manage else R.string.forcestop_enable))
            }
            if (!on) OutlinedButton(onClick = { runCatching { context.startActivity(com.repisa.app.launch.ForceStop.appInfoIntent(context)) } }) {
                Text(stringResource(R.string.forcestop_restricted), color = Color.White)
            }
        }
    }
    fun persist(uri: Uri) = context.contentResolver.takePersistableUriPermission(
        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
    )
    val pickRoms = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { persist(uri); s.romFolders = s.romFolders + uri.toString(); changed(); vm.syncOne(Source.EMULATOR) }
    }
    val pickEsde = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { persist(uri); s.esdeFolder = uri.toString(); changed(); vm.syncOne(Source.EMULATOR) }
    }
    val pickCocoon = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { persist(uri); s.cocoonFolder = uri.toString(); changed(); vm.syncOne(Source.EMULATOR) }
    }
    val pickRetroArch = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) { persist(uri); s.retroarchFolder = uri.toString(); changed(); vm.syncOne(Source.EMULATOR) }
    }
    var pickEmuFor by remember { mutableStateOf<String?>(null) }

    Section(stringResource(R.string.menu_emulators)) {
        // ARMSX3 no comparte sus juegos instalados (los de PKG no salen): cómo activarlo.
        if (s.armsx3Share == com.repisa.app.sources.Ps3.Share.OFF.name) Hint("🎮 " + stringResource(R.string.armsx3_share_off))
        Hint(stringResource(R.string.folder_deep_hint))
        Hint(stringResource(R.string.rom_hint))
        s.romFolders.forEach { uri -> FolderRow(SafTree.displayName(context, uri)) { s.romFolders = s.romFolders - uri; changed() } }
        OutlinedButton(onClick = { pickRoms.launch(null) }) { Text(stringResource(R.string.add_rom_folder), color = Color.White) }
        HorizontalDivider(color = Color(0x33FFFFFF))
        Hint(stringResource(R.string.esde_hint))
        s.esdeFolder?.let { FolderRow(SafTree.displayName(context, it)) { s.esdeFolder = null; changed() } }
            ?: OutlinedButton(onClick = { pickEsde.launch(null) }) { Text(stringResource(R.string.choose_esde), color = Color.White) }
        Hint(stringResource(R.string.ra_hint))
        s.retroarchFolder?.let { FolderRow(SafTree.displayName(context, it)) { s.retroarchFolder = null; changed() } }
            ?: OutlinedButton(onClick = { pickRetroArch.launch(null) }) { Text(stringResource(R.string.choose_ra), color = Color.White) }
        Hint(stringResource(R.string.cocoon_hint))
        s.cocoonFolder?.let { FolderRow(SafTree.displayName(context, it)) { s.cocoonFolder = null; changed() } }
            ?: OutlinedButton(onClick = { pickCocoon.launch(null) }) { Text(stringResource(R.string.choose_cocoon), color = Color.White) }
        if (s.cocoonFolder != null || s.esdeFolder != null) FrontendReportText(vm.frontendReport.collectAsState().value)
        Button(onClick = { vm.syncOne(Source.EMULATOR) }) { Text(stringResource(R.string.scan_emulators)) }
    }

    val consoles = vm.consolesInLibrary()
    if (consoles.isNotEmpty()) Section(stringResource(R.string.emu_section)) {
        Hint(stringResource(R.string.emu_per_system_hint))
        consoles.forEach { id ->
            val pkg = s.emulatorFor(id)
            Row(Modifier.fillMaxWidth().clickable { pickEmuFor = id }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(Consoles.byId(id).name, color = Color.White, modifier = Modifier.weight(1f))
                val auto = if (pkg == null) remember(id) { vm.launcher.autoEmulator(id) } else null
                Text(
                    when {
                        pkg != null -> vm.launcher.appLabel(pkg)
                        auto != null -> stringResource(R.string.emu_auto, vm.launcher.appLabel(auto))
                        else -> stringResource(R.string.emu_not_found)
                    },
                    color = if (pkg == null && auto == null) Color(0xFF9C8A70) else Color(0xFFFFD27A),
                )
            }
        }
    }
    pickEmuFor?.let { consoleId ->
        EmulatorPicker(
            title = stringResource(R.string.emulator_for, Consoles.byId(consoleId).name),
            apps = remember { vm.launcher.installedApps() },
            onDismiss = { pickEmuFor = null },
        ) { pkg -> s.setEmulatorFor(consoleId, pkg); pickEmuFor = null; changed() }
    }
}

// ---------------------------------------------------------------------------- Carátulas y datos

@Composable
private fun CoversPage(vm: LibraryViewModel, tick: Int, changed: () -> Unit, onBack: () -> Unit) {
    val s = vm.settings
    @Suppress("UNUSED_VARIABLE") val t = tick
    Section(stringResource(R.string.menu_covers)) {
        Hint(stringResource(R.string.covers_hint))
        Button(onClick = { vm.findMissingCovers(); onBack() }) { Text(stringResource(R.string.find_missing)) }
        Hint(stringResource(R.string.genres_hint))
        Button(onClick = { vm.findMissingGenres(); onBack() }) { Text(stringResource(R.string.find_missing_genres)) }
        HorizontalDivider(color = Color(0x33FFFFFF))
        Hint(stringResource(R.string.sgdb_hint))
        TextButton(onClick = { vm.launcher.openUrl("https://www.steamgriddb.com/profile/preferences/api") }) {
            Text(stringResource(R.string.sgdb_get))
        }
        var sgdb by remember { mutableStateOf(s.steamGridDbKey.orEmpty()) }
        Field(stringResource(R.string.sgdb_key), sgdb, secret = true) { sgdb = it }
        OutlinedButton(onClick = { s.steamGridDbKey = sgdb.ifBlank { null }; changed() }) {
            Text(stringResource(R.string.save_key), color = Color.White)
        }
        HorizontalDivider(color = Color(0x33FFFFFF))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.libretro_toggle), color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = s.useLibretroCovers, onCheckedChange = { s.useLibretroCovers = it; changed() })
        }
    }
}

// ---------------------------------------------------------------------------- Tiempo de juego

@Composable
private fun PlaytimePage(vm: LibraryViewModel, tick: Int) {
    @Suppress("UNUSED_VARIABLE") val t = tick
    val context = LocalContext.current
    Section(stringResource(R.string.menu_playtime)) {
        Hint(stringResource(R.string.autosync_hint))
        HorizontalDivider(color = Color(0x33FFFFFF))
        val granted = vm.launcher.usage.hasPermission()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(if (granted) R.string.usage_granted else R.string.usage_denied), color = Color.White)
                Hint(stringResource(R.string.usage_hint))
            }
            if (!granted) OutlinedButton(onClick = { context.startActivity(vm.launcher.usage.permissionIntent()) }) {
                Text(stringResource(R.string.grant), color = Color.White)
            }
        }
        HorizontalDivider(color = Color(0x33FFFFFF))
        // Cómo se interpreta el tiempo escrito a mano en «Editar datos».
        var total by remember { mutableStateOf(vm.settings.manualTimeIsTotal) }
        Text(stringResource(R.string.manual_time_mode), color = Color.White)
        listOf(false to R.string.manual_time_add, true to R.string.manual_time_total).forEach { (value, label) ->
            Row(Modifier.fillMaxWidth().clickable { total = value; vm.settings.manualTimeIsTotal = value }.padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.RadioButton(selected = total == value, onClick = { total = value; vm.settings.manualTimeIsTotal = value })
                Text(stringResource(label), color = Color(0xFFE8D9C0), fontSize = 14.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------- Pantalla

@Composable
private fun DisplayPage(vm: LibraryViewModel, tick: Int, changed: () -> Unit) {
    val s = vm.settings
    @Suppress("UNUSED_VARIABLE") val t = tick
    Section(stringResource(R.string.menu_display)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.second_screen), color = Color.White)
                Hint(stringResource(R.string.second_screen_hint))
            }
            Switch(checked = s.secondScreen, onCheckedChange = { s.secondScreen = it; changed() })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.companion_setting), color = Color.White)
                Hint(stringResource(R.string.companion_setting_hint))
            }
            var comp by remember { mutableStateOf(s.companionPanel) }
            Switch(checked = comp, onCheckedChange = { comp = it; s.companionPanel = it })
        }
        RecapSettings(vm)
        // Diseño de la biblioteca: repisas con cajas (el de siempre) o lista compacta en filas.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.setting_compact_list), color = Color.White)
                Hint(stringResource(R.string.setting_compact_list_hint))
            }
            val compact by vm.compactList.collectAsState()
            Switch(checked = compact, onCheckedChange = { vm.setCompactList(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.setting_continue_shelf), color = Color.White)
                Hint(stringResource(R.string.shelf_fold_hint))
            }
            var c by remember { mutableStateOf(s.continueShelf) }
            Switch(checked = c, onCheckedChange = { c = it; vm.setContinueShelf(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.setting_auto_status), color = Color.White)
                Hint(stringResource(R.string.setting_auto_status_hint))
            }
            var c by remember { mutableStateOf(s.autoStatus) }
            Switch(checked = c, onCheckedChange = { c = it; vm.setAutoStatus(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.setting_status_boxes), color = Color.White, modifier = Modifier.weight(1f))
            var c by remember { mutableStateOf(s.showStatusOnBoxes) }
            Switch(checked = c, onCheckedChange = { c = it; s.showStatusOnBoxes = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.setting_ach_alerts), color = Color.White)
                Hint(stringResource(R.string.setting_ach_alerts_hint))
            }
            var c by remember { mutableStateOf(s.achievementAlerts) }
            Switch(checked = c, onCheckedChange = { c = it; s.achievementAlerts = it })
        }
        HorizontalDivider(color = Color(0x33FFFFFF))
        // El valor se ve mientras se arrastra; se guarda al soltar.
        var h by remember { mutableFloatStateOf(s.shelfHeightDp.toFloat()) }
        Text(stringResource(R.string.box_size, h.toInt()), color = Color.White)
        Hint(stringResource(R.string.box_size_hint))
        Slider(value = h, onValueChange = { h = it }, onValueChangeFinished = { s.shelfHeightDp = h.toInt() },
            valueRange = 90f..240f, modifier = Modifier.widthIn(max = 560.dp).sliderDpad(
                { h = (h - 5f).coerceIn(90f, 240f); s.shelfHeightDp = h.toInt() }, { h = (h + 5f).coerceIn(90f, 240f); s.shelfHeightDp = h.toInt() }))
        // Lo que tarda el desvanecimiento de las dos pantallas al cerrar un juego con la ✕.
        HorizontalDivider(color = Color(0x33FFFFFF))
        // De 0,1 s en 0,1 s (cada parada de la barra es una décima): de 0,1 s a 1,5 s.
        var fade by remember { mutableFloatStateOf(s.closeFadeMs / 1000f) }
        Text(stringResource(R.string.close_fade, com.repisa.app.i18n.L10n.decimal(fade, 1)), color = Color.White)
        Hint(stringResource(R.string.close_fade_hint))
        Slider(value = fade, onValueChange = { fade = (it * 10f).roundToInt() / 10f },
            onValueChangeFinished = { s.closeFadeMs = (fade * 1000f).roundToInt() },
            valueRange = 0.1f..1.5f, steps = 13, modifier = Modifier.widthIn(max = 560.dp).sliderDpad(
                { fade = ((fade * 10f).roundToInt() - 1).coerceIn(1, 15) / 10f; s.closeFadeMs = (fade * 1000f).roundToInt() },
                { fade = ((fade * 10f).roundToInt() + 1).coerceIn(1, 15) / 10f; s.closeFadeMs = (fade * 1000f).roundToInt() }))
        // Animación al pulsar «Jugar» (con vista previa de cada tipo).
        HorizontalDivider(color = Color(0x33FFFFFF))
        Text(stringResource(R.string.launch_anim), color = Color.White)
        Hint(stringResource(R.string.launch_anim_hint))
        var animMode by remember { mutableStateOf(s.launchAnimation) }
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("always" to R.string.launch_anim_always, "daily" to R.string.launch_anim_daily, "never" to R.string.launch_anim_never)
                .forEach { (mode, label) ->
                    androidx.compose.material3.FilterChip(animMode == mode, { animMode = mode; s.launchAnimation = mode },
                        { Text(stringResource(label)) })
                }
        }
        // Vista previa de cada animación: sección que se abre y se cierra, con las consolas por marca.
        var showPreviews by rememberSaveable { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { showPreviews = !showPreviews }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text((if (showPreviews) "▾  " else "▸  ") + stringResource(R.string.launch_anim_preview_all), color = Color(0xFFFFD27A),
                fontWeight = FontWeight.SemiBold)
        }
        if (showPreviews) {
            listOf(
                "PC" to listOf("pc" to "PC (Steam / Epic)"),
                "Android" to listOf("android" to "Android"),
                "Nintendo" to listOf("nes" to "NES", "snes" to "Super Nintendo", "n64" to "Nintendo 64", "gb" to "Game Boy", "gbc" to "Game Boy Color",
                    "gba" to "Game Boy Advance", "nds" to "DS", "3ds" to "3DS", "gc" to "GameCube", "wii" to "Wii", "wiiu" to "Wii U",
                    "switch" to "Switch", "switch2" to "Switch 2"),
                "Sony" to listOf("psx" to "PlayStation", "ps2" to "PS2", "psp" to "PSP", "ps3" to "PS3", "psvita" to "PS Vita", "ps4" to "PS4", "ps5" to "PS5"),
                "Microsoft" to listOf("xbox" to "Xbox", "xbox360" to "Xbox 360"),
                "Sega" to listOf("mastersystem" to "Master System", "megadrive" to "Mega Drive", "gamegear" to "Game Gear", "saturn" to "Saturn",
                    "dreamcast" to "Dreamcast"),
                "Atari" to listOf("atari2600" to "2600", "atari5200" to "5200", "atari7800" to "7800", "atarijaguar" to "Jaguar", "atarilynx" to "Lynx"),
                stringResource(R.string.launch_anim_others) to listOf("neogeo" to "Neo Geo", "pcengine" to "PC Engine",
                    "3do" to "3DO", "colecovision" to "ColecoVision", "intellivision" to "Intellivision", "vectrex" to "Vectrex",
                    "cdi" to "CD-i", "pcfx" to "PC-FX", "odyssey2" to "Odyssey 2", "channelf" to "Channel F", "sg1000" to "SG-1000",
                    "ngp" to "Neo Geo Pocket", "wonderswan" to "WonderSwan", "pokemini" to "Pokémon Mini", "virtualboy" to "Virtual Boy",
                    "gameandwatch" to "Game & Watch", "supervision" to "Supervision", "ngage" to "N-Gage",
                    "arcade" to "Arcade", "dos" to "DOS / ordenadores", "scummvm" to "ScummVM / motores"),
            ).forEach { (brand, items) ->
                Text(brand, color = Color(0xFFBFA98A), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items.forEach { (id, label) -> OutlinedButton(onClick = { vm.previewConsole(id) }) { Text(label, color = Color.White) } }
                }
            }
        }
        // Orden de las repisas cuando se agrupa por estado.
        HorizontalDivider(color = Color(0x33FFFFFF))
        Text(stringResource(R.string.status_order), color = Color.White)
        Hint(stringResource(R.string.status_order_hint))
        val order = com.repisa.app.model.StatusRules.order
        order.forEachIndexed { i, st ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}.  ${st.icon} ${st.label}", color = Color(st.color), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(enabled = i > 0, onClick = {
                    vm.setStatusOrder(order.toMutableList().apply { add(i - 1, removeAt(i)) })
                }) { Text("▲") }
                TextButton(enabled = i < order.lastIndex, onClick = {
                    vm.setStatusOrder(order.toMutableList().apply { add(i + 1, removeAt(i)) })
                }) { Text("▼") }
            }
        }
        if (order != com.repisa.app.model.StatusRules.DEFAULT_ORDER)
            TextButton(onClick = { vm.setStatusOrder(com.repisa.app.model.StatusRules.DEFAULT_ORDER) }) { Text(stringResource(R.string.status_order_reset)) }
        val hidden by vm.hidden.collectAsState()
        if (hidden.isNotEmpty()) {
            HorizontalDivider(color = Color(0x33FFFFFF))
            Text(stringResource(R.string.hidden_count, hidden.size), color = Color.White)
            OutlinedButton(onClick = { vm.unhideAll() }) { Text(stringResource(R.string.unhide_all), color = Color.White) }
        }
    }

    // Salvapantallas: tiempo sin tocar nada hasta que salta (botones rápidos y barra para cualquier valor).
    Section("🌙 " + stringResource(R.string.screensaver_title)) {
        Hint(stringResource(R.string.screensaver_desc))
        var minutes by remember { mutableIntStateOf(s.screensaverMinutes) }
        fun set(m: Int) { minutes = m; s.screensaverMinutes = m }
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(0, 3, 5, 10, 15, 20).forEach { m ->
                androidx.compose.material3.FilterChip(minutes == m, { set(m) },
                    { Text(if (m == 0) stringResource(R.string.screensaver_never) else stringResource(R.string.screensaver_min, m)) })
            }
        }
        Text(if (minutes == 0) stringResource(R.string.screensaver_off) else stringResource(R.string.screensaver_after, minutes), color = Color.White)
        var slider by remember(minutes) { mutableFloatStateOf(minutes.toFloat()) }
        Slider(value = slider, onValueChange = { slider = it; minutes = it.toInt() }, onValueChangeFinished = { set(slider.toInt()) },
            valueRange = 0f..60f, steps = 59, modifier = Modifier.widthIn(max = 560.dp).sliderDpad(
                { slider = (slider - 1f).coerceIn(0f, 60f); minutes = slider.toInt(); set(minutes) },
                { slider = (slider + 1f).coerceIn(0f, 60f); minutes = slider.toInt(); set(minutes) }))
        OutlinedButton(onClick = { vm.screensaver.value = true }) { Text("▶ " + stringResource(R.string.screensaver_try), color = Color.White) }
    }

    // Lista de deseos de Steam: repisa propia con precios y aviso cuando algo baja.
    Section("⭐ " + stringResource(R.string.wish_shelf)) {
        Hint(stringResource(R.string.wish_desc))
        val notifyPermission = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { }
        val context = androidx.compose.ui.platform.LocalContext.current
        fun askNotifications() {
            if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context,
                    android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                notifyPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        var on by remember { mutableStateOf(s.wishlistShelf) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.wish_show), color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = on, onCheckedChange = { on = it; vm.setWishlistShelf(it) })
        }
        var alerts by remember { mutableStateOf(s.wishlistAlerts) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.wish_alerts), color = Color.White)
                Hint(stringResource(R.string.wish_alerts_hint))
            }
            Switch(checked = alerts, onCheckedChange = {
                alerts = it; s.wishlistAlerts = it; if (it) askNotifications(); com.repisa.app.data.WishlistJob.schedule(context)
            })
        }
        var background by remember { mutableStateOf(s.wishlistBackground) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.wish_background), color = if (alerts) Color.White else Color(0xFF9C8A70))
                Hint(stringResource(R.string.wish_background_hint))
            }
            Switch(checked = background, enabled = alerts, onCheckedChange = {
                background = it; s.wishlistBackground = it; com.repisa.app.data.WishlistJob.schedule(context)
            })
        }
        // Moneda para ver los precios de las fichas (los de otros países y tiendas se pasan a ella).
        val chosenCurrency by vm.priceCurrency.collectAsState()
        com.repisa.app.ui.CurrencyPicker(chosenCurrency, com.repisa.app.sources.Prices.currencyOf(vm.priceCountry), light = false) { vm.setPriceCurrency(it) }
        Hint(stringResource(R.string.price_currency_hint))
        val wish by vm.wishlist.collectAsState()
        val wishStatus by vm.wishStatus.collectAsState()
        // Lo que pasó la última vez que se consultó (cuántos juegos, cuándo, país de la tienda... o el error).
        Hint(wishStatus ?: if (wish.isEmpty()) stringResource(R.string.wish_none_yet) else stringResource(R.string.wish_loaded, wish.size))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { scope.launch { vm.refreshWishlist(quiet = false) } }, enabled = s.steamConfigured) {
                Text("🔄 " + stringResource(R.string.wish_refresh))
            }
        }
    }
}

// ---------------------------------------------------------------------------- Idioma

/** Lista de idiomas con bandera; táctil y grande. También la usa la pantalla de bienvenida. */
@Composable
fun LanguageList(selected: AppLanguage?, onPick: (AppLanguage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { lang ->
            val active = lang == selected
            Row(
                Modifier.fillMaxWidth()
                    .background(if (active) Color(0xFF5B3A1E) else Color(0xB3120C09), RoundedCornerShape(12.dp))
                    .clickable { onPick(lang) }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LanguageFlag(lang)
                Spacer(Modifier.width(8.dp))
                Text(lang.nativeName, color = Color.White, fontSize = 18.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f))
                if (active) Text("✓", color = Color(0xFFFFD27A), fontSize = 20.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------- Piezas comunes

@Composable
internal fun Section(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().background(Color(0xB3120C09), RoundedCornerShape(12.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, color = Color(0xFFFFD27A), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = DisplayFont)
        content()
    }
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) = Text(text, color = Color(0xFFBFA98A), fontSize = 12.sp, lineHeight = 16.sp, modifier = modifier)

@Composable
private fun Field(label: String, value: String, secret: Boolean = false, onChange: (String) -> Unit) {
    // Se muestra como un botón: el teclado solo sale al pulsarlo (con el mando, pasar por encima no lo abre).
    var editing by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { editing = true }, modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(label, color = Color(0xFFBFA98A), fontSize = 12.sp)
            Text(
                when { value.isEmpty() -> "✎ " + stringResource(R.string.field_tap_to_write); secret -> "••••••••"; else -> value },
                color = if (value.isEmpty()) Color(0xFF9C8A70) else Color.White, maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
    }
    if (editing) {
        var text by remember { mutableStateOf(value) }
        val focus = remember { androidx.compose.ui.focus.FocusRequester() }
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(label) },
            text = {
                PadOutlinedTextField(
                    value = text, onValueChange = { text = it }, singleLine = true,
                    visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = if (secret) KeyboardType.Password else KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
                LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
            },
            confirmButton = { TextButton(onClick = { onChange(text.trim()); editing = false }) { Text(stringResource(R.string.done)) } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun FolderRow(name: String, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("📁 $name", color = Color.White, modifier = Modifier.weight(1f))
        IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, stringResource(R.string.remove), tint = Color(0xFFE57373)) }
    }
}

@Composable
private fun EmulatorPicker(title: String, apps: List<AppInfo>, onDismiss: () -> Unit, onPick: (String?) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                item {
                    Text(stringResource(R.string.emu_auto_option),
                        modifier = Modifier.fillMaxWidth().clickable { onPick(null) }.padding(12.dp))
                }
                items(apps, key = { it.packageName }) { app ->
                    Row(Modifier.fillMaxWidth().clickable { onPick(app.packageName) }.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        app.icon?.let { Image(it.toBitmap(64, 64).asImageBitmap(), null, Modifier.size(32.dp)) }
                        Column(Modifier.padding(start = 10.dp)) {
                            Text(app.label)
                            Text(app.packageName, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/**
 * Página oficial de inicio de sesión (Steam o Epic) dentro de la app.
 * [onPage] se llama al terminar de cargar cada página; debe llamar a `done()` cuando detecte el login.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun LoginWebDialog(
    title: String,
    url: String,
    onDismiss: () -> Unit,
    onPage: (view: WebView, url: String, done: () -> Unit) -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().padding(12.dp).background(Color.White, RoundedCornerShape(12.dp))) {
            AndroidView(
                modifier = Modifier.fillMaxSize().padding(top = 44.dp),
                factory = { ctx ->
                    CookieManager.getInstance().setAcceptCookie(true)
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        // Muchas webs de login rechazan los WebView: nos presentamos como Chrome para Android normal
                        // (se quitan las marcas "; wv" y "Version/4.0" que delatan al WebView).
                        settings.userAgentString = settings.userAgentString
                            .replace("; wv", "").replace(Regex("""Version/\d+\.\d+\s*"""), "")
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webViewClient = object : WebViewClient() {
                            var finished = false
                            override fun onPageFinished(view: WebView, url: String) {
                                if (!finished) onPage(view, url) { finished = true; CookieManager.getInstance().flush() }
                            }
                        }
                        loadUrl(url)
                    }
                },
            )
            Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 12.dp))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        }
    }
}

/** Diálogo de "vincular con código": muestra el código, un QR y espera a que el usuario acepte. */
@Composable
private fun EpicLinkDialog(
    state: LibraryViewModel.EpicLink,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.epic_link)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (state) {
                    LibraryViewModel.EpicLink.Starting -> { CircularProgressIndicator(); Text(stringResource(R.string.epic_requesting)) }
                    is LibraryViewModel.EpicLink.Waiting -> {
                        Text(stringResource(R.string.epic_step1))
                        Text(stringResource(R.string.epic_step2))
                        Text(state.code.userCode, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp,
                            fontFamily = FontFamily.Monospace)
                        QrCode(state.code.verificationUrl, Modifier.size(170.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text("  " + stringResource(R.string.epic_waiting), fontSize = 12.sp)
                        }
                    }
                    is LibraryViewModel.EpicLink.Failed -> {
                        Text(stringResource(R.string.epic_failed, state.message))
                        Text(stringResource(R.string.epic_failed_hint), fontSize = 12.sp)
                    }
                    LibraryViewModel.EpicLink.Done -> Text(stringResource(R.string.epic_done))
                }
            }
        },
        confirmButton = {
            when (state) {
                is LibraryViewModel.EpicLink.Waiting -> TextButton(onClick = { onOpen(state.code.verificationUrl) }) {
                    Text(stringResource(R.string.open_here))
                }
                is LibraryViewModel.EpicLink.Failed -> TextButton(onClick = onRetry) { Text(stringResource(R.string.new_code)) }
                LibraryViewModel.EpicLink.Done -> TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) }
                else -> Unit
            }
        },
        dismissButton = {
            if (state !is LibraryViewModel.EpicLink.Done) TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** Código QR dibujado con ZXing. */
@Composable
private fun QrCode(text: String, modifier: Modifier = Modifier) {
    val bitmap = remember(text) {
        val m = com.google.zxing.qrcode.QRCodeWriter().encode(text, com.google.zxing.BarcodeFormat.QR_CODE, 0, 0)
        val bmp = android.graphics.Bitmap.createBitmap(m.width, m.height, android.graphics.Bitmap.Config.ARGB_8888)
        for (x in 0 until m.width) for (y in 0 until m.height) {
            bmp.setPixel(x, y, if (m.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
        bmp.asImageBitmap()
    }
    Image(bitmap, "QR", modifier.background(Color.White).padding(8.dp),
        filterQuality = androidx.compose.ui.graphics.FilterQuality.None)
}

/** Qué encontró Repisa en las carpetas de ES-DE/Cocoon, para saber si la lectura funcionó. */
@Composable
private fun FrontendReportText(raw: String?) {
    val r = com.repisa.app.sources.FrontendReport.decode(raw)
    val lines = buildList {
        if (r == null) { add(stringResource(R.string.frontend_reading)); return@buildList }
        if (r.lists == 0 && r.backupFiles == 0) { add(stringResource(R.string.frontend_report_empty)); return@buildList }
        if (r.lists > 0) add(stringResource(R.string.frontend_report, r.lists,
            r.systems.joinToString(", ") { com.repisa.app.model.Consoles.byId(it).name }.ifEmpty { "?" },
            r.entries, r.withGenre, r.withTime, r.matched, r.matchedWithTime))
        if (r.backupFiles > 0) add(stringResource(R.string.frontend_report_backup, r.backupFiles, r.backupWithTime))
        if (r.entries > 0 && r.matched == 0) add(stringResource(R.string.frontend_report_no_match))
        else if (r.withTime == 0) add(stringResource(R.string.frontend_report_no_time))
    }
    Column(Modifier.fillMaxWidth().background(Color(0x22FFD27A), RoundedCornerShape(8.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { Text(it, color = Color(0xFFE8D9C0), fontSize = 13.sp) }
        if (r != null) DiagnosticsButtons()
    }
}

/** Copiar o compartir el diagnóstico de la última lectura, para enviárselo a quien te ayude. */
@Composable
private fun DiagnosticsButtons() {
    val context = LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    fun text() = runCatching {
        java.io.File(context.cacheDir, com.repisa.app.sources.EmulatorSource.DIAG_FILE).readText()
    }.getOrNull()
    var copied by remember { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { text()?.let { clipboard.setText(androidx.compose.ui.text.AnnotatedString(it)); copied = true } }) {
            Text(stringResource(if (copied) R.string.diag_copied else R.string.diag_copy), color = Color.White)
        }
        OutlinedButton(onClick = {
            text()?.let {
                context.startActivity(Intent.createChooser(
                    Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, it), null,
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }) { Text(stringResource(R.string.diag_share), color = Color.White) }
    }
}

// ---------------------------------------------------------------------------- Copia de seguridad y versión

@Composable
private fun DataPage(vm: LibraryViewModel) {
    val s = vm.settings
    val exportFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
    }
    Section(stringResource(R.string.backup_title)) {
        Hint(stringResource(R.string.backup_hint))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date())
                exportFile.launch("repisa-copia-$date.json")
            }) { Text(stringResource(R.string.backup_export)) }
            OutlinedButton(onClick = { importFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }) {
                Text(stringResource(R.string.backup_import), color = Color.White)
            }
        }
    }
    AutoBackupSection(vm)
    Section(stringResource(R.string.updates_title)) {
        Text("Repisa v${com.repisa.app.BuildConfig.VERSION_NAME}", color = Color.White)
        Hint(stringResource(R.string.updates_hint))
        OutlinedButton(onClick = { vm.checkForUpdate(quiet = false) }) { Text(stringResource(R.string.updates_check_now), color = Color.White) }
        // Versión omitida: se puede volver a recibir su aviso.
        var skipped by remember { mutableStateOf(vm.settings.skippedVersion?.takeIf {
            com.repisa.app.data.Updater.isNewer(it, com.repisa.app.BuildConfig.VERSION_NAME) }) }
        skipped?.let { v ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.update_skipped_setting, v), color = Color(0xFFBFA98A), fontSize = 13.sp)
                OutlinedButton(onClick = { vm.unskipUpdate(); skipped = null }) {
                    Text(stringResource(R.string.update_unskip), color = Color.White)
                }
            }
        }
        HorizontalDivider(color = Color(0x33FFFFFF))
        OutlinedButton(onClick = { vm.restartOnboarding() }) { Text(stringResource(R.string.onb_again), color = Color.White) }
        Hint(stringResource(R.string.license_hint))
    }
}

// ---------------------------------------------------------------------------- Temas

/** Elegir el tema de vitrina: cada tarjeta es una vista previa en pequeño (pared, cajas y balda). */
@Composable
private fun ThemesPage(vm: LibraryViewModel) {
    val games by vm.displayGames.collectAsState()
    val sample = remember(games) { games.filter { it.coverUrl != null }.take(4) }
    Section("🎨 " + stringResource(R.string.menu_themes)) {
        Hint(stringResource(R.string.themes_hint))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            (ShelfTheme.entries + ShelfTheme.custom).forEach { t ->
                ThemeCard(t, ShelfTheme.current.name == t.name, sample) { vm.setTheme(t) }
            }
        }
    }
    StatusColorsSection(vm)
    // Personalizado: textura de uno de los temas y colores a elegir.
    Section("🖌 " + stringResource(R.string.theme_custom)) {
        Hint(stringResource(R.string.theme_custom_hint))
        var c by remember { mutableStateOf(CustomTheme.decode(vm.settings.customTheme)) }
        fun apply(n: CustomTheme) { c = n; vm.setCustomTheme(n) }
        Text(stringResource(R.string.theme_texture), color = Color.White)
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(PanelStyle.PLANKS to R.string.texture_wood, PanelStyle.BRUSHED to R.string.texture_metal,
                PanelStyle.GLASS to R.string.texture_glass, PanelStyle.PEGBOARD to R.string.texture_pegboard).forEach { (p, label) ->
                androidx.compose.material3.FilterChip(c.panel == p, { apply(c.copy(panel = p)) }, { Text(stringResource(label)) })
            }
        }
        ColorRow(stringResource(R.string.theme_color_wall), c.wall, WALL_COLORS) { apply(c.copy(wall = it)) }
        ColorRow(stringResource(R.string.theme_color_shelf), c.shelf, SHELF_COLORS) { apply(c.copy(shelf = it)) }
        ColorRow(stringResource(R.string.theme_color_light), c.light, LIGHT_COLORS) { apply(c.copy(light = it)) }
        ColorRow(stringResource(R.string.theme_color_plaque), if (c.plaque == 0L) c.light else c.plaque, PLAQUE_COLORS) { apply(c.copy(plaque = it)) }
        // Foto de fondo: cualquier imagen de la galería cubre la pared de la vitrina (y se oscurece lo que quieras).
        HorizontalDivider(color = Color(0x22FFFFFF), modifier = Modifier.padding(vertical = 4.dp))
        Text("🖼 " + stringResource(R.string.theme_image), color = Color.White)
        Hint(stringResource(R.string.theme_image_hint))
        val pick = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) vm.setThemeImage(uri, c)?.let { c = it }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { pick.launch(arrayOf("image/*")) }) {
                Text(stringResource(if (c.image) R.string.theme_image_change else R.string.theme_image_pick))
            }
            if (c.image) OutlinedButton(onClick = { vm.setThemeImage(null, c)?.let { c = it } }) {
                Text(stringResource(R.string.theme_image_remove), color = Color.White)
            }
        }
        if (c.image) {
            Text(stringResource(R.string.theme_image_dim, c.dim), color = Color(0xFFBFA98A), fontSize = 13.sp)
            androidx.compose.material3.Slider(value = c.dim.toFloat(), onValueChange = { apply(c.copy(dim = it.toInt())) },
                valueRange = 0f..85f, modifier = Modifier.widthIn(max = 420.dp).sliderDpad(
                    { apply(c.copy(dim = (c.dim - 5).coerceIn(0, 85))) }, { apply(c.copy(dim = (c.dim + 5).coerceIn(0, 85))) }))
            // Filtro: el color de la luz elegido arriba, por encima de la foto.
            Text(stringResource(R.string.theme_image_tint, c.tint), color = Color(0xFFBFA98A), fontSize = 13.sp)
            androidx.compose.material3.Slider(value = c.tint.toFloat(), onValueChange = { apply(c.copy(tint = it.toInt())) },
                valueRange = 0f..90f, modifier = Modifier.widthIn(max = 420.dp).sliderDpad(
                    { apply(c.copy(tint = (c.tint - 5).coerceIn(0, 90))) }, { apply(c.copy(tint = (c.tint + 5).coerceIn(0, 90))) }))
        }
    }
}

/** Los iconos de la app: se ven como en el escritorio (el recuadro visible) y el elegido lleva borde dorado y ✓. */
@Composable
private fun AppIconPage() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var chosen by remember { mutableIntStateOf(AppIcons.current(ctx)) }
    var changed by remember { mutableStateOf(false) }
    Section("✨ " + stringResource(R.string.menu_app_icon)) {
        Hint(stringResource(R.string.app_icon_hint))
        if (changed) Text(stringResource(R.string.app_icon_changed), color = Color(0xFFFFD27A), fontSize = 13.sp)
        val first = remember { androidx.compose.ui.focus.FocusRequester() }
        LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AppIcons.all.forEachIndexed { i, c ->
                AppIconTile(c, i == chosen, if (i == chosen) Modifier.focusRequester(first) else Modifier) {
                    if (i != chosen && AppIcons.set(ctx, i)) { chosen = i; changed = true }
                }
            }
        }
    }
}

@Composable
private fun AppIconTile(c: AppIcons.Choice, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.width(132.dp).clip(shape)
            .background(if (focused) Color(0x33FFFFFF) else Color(0x22000000))
            .border(if (chosen || focused) 3.dp else 1.dp, if (focused) Color.White else if (chosen) Color(0xFFFFD27A) else Color(0x33FFFFFF), shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(108.dp).clip(RoundedCornerShape(26.dp))) {
            // La imagen es la capa entera (108 dp); el lanzador enseña los 72 del centro: se amplía 1,5 veces.
            // Con Coil: se decodifica fuera del hilo principal y al tamaño justo (no 23 imágenes grandes de golpe).
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val px = with(androidx.compose.ui.platform.LocalDensity.current) { (108.dp * 1.5f).roundToPx() }
            val req = remember(c.image, px) { coil3.request.ImageRequest.Builder(ctx).data(c.image).size(px, px).build() }
            coil3.compose.AsyncImage(
                req, null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize().background(Color(0x33000000)).graphicsLayer { scaleX = 1.5f; scaleY = 1.5f },
            )
        }
        Text((if (chosen) "✓ " else "") + stringResource(c.name), color = if (chosen) Color(0xFFFFD27A) else Color.White, fontSize = 12.sp, lineHeight = 14.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2,
            modifier = Modifier.padding(top = 8.dp).heightIn(min = 28.dp))
    }
}

/**
 * Colores de los estados (cinta de las cajas, selector de la ficha, estadísticas...): cada uno con la rueda de colores
 * (y su código), y volver al de serie. Así un tema rosa puede tener estados en rosas y morados.
 */
@Composable
private fun StatusColorsSection(vm: LibraryViewModel) {
    var editing by remember { mutableStateOf<com.repisa.app.model.PlayStatus?>(null) }
    val custom = com.repisa.app.model.StatusRules.colors
    Section("🎨 " + stringResource(R.string.status_colors)) {
        Hint(stringResource(R.string.status_colors_hint))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.repisa.app.model.PlayStatus.entries.forEach { st ->
                var focused by remember { mutableStateOf(false) }
                Row(
                    Modifier.width(250.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x33000000))
                        .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                        .onFocusChanged { focused = it.isFocused }.clickable { editing = st }.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Muestra: la cinta tal como sale en las cajas.
                    Box(Modifier.size(46.dp).background(Color(0xFF3A2C22), RoundedCornerShape(4.dp))) { StatusCorner(st, 34.dp) }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text("${st.icon} ${st.label}", color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("#%06X".format(st.color and 0xFFFFFF) + if (st in custom) "" else "  · " + stringResource(R.string.status_color_default),
                            color = Color(0xFFBFA98A), fontSize = 12.sp)
                    }
                    Box(Modifier.size(28.dp).background(Color(st.color), androidx.compose.foundation.shape.CircleShape)
                        .border(1.dp, Color(0x88FFFFFF), androidx.compose.foundation.shape.CircleShape))
                }
            }
        }
        if (custom.isNotEmpty()) TextButton(onClick = { vm.setStatusColor(null, null) }) { Text("↺ " + stringResource(R.string.status_colors_reset)) }
    }
    editing?.let { st ->
        ColorWheelDialog("${st.icon} ${st.label}", st.color, onDismiss = { editing = null }) { vm.setStatusColor(st, it); editing = null }
    }
}

private val WALL_COLORS = listOf(0xFF2A1A0F, 0xFF5E4024, 0xFF1C1C1E, 0xFF3A3F45, 0xFF0E1720, 0xFF16324A, 0xFF2E3A2A, 0xFF1F4030,
    0xFF26103D, 0xFF4A1530, 0xFF5A1E1E, 0xFF6B5A3A, 0xFFB0A58E, 0xFF2B2B5E)
private val SHELF_COLORS = listOf(0xFF8C5A30, 0xFFD9B07A, 0xFF3E2C22, 0xFFB9C0C7, 0xFF8EC4E0, 0xFFD8363F, 0xFF2F7D4F, 0xFF3F55E0,
    0xFF8E44AD, 0xFFE67E22, 0xFFF1C40F, 0xFFEDEDED, 0xFF222222, 0xFFE91E63)
private val PLAQUE_COLORS = listOf(0xFFFFD27A, 0xFFE0A84A, 0xFFC0C6CC, 0xFFFFFFFF, 0xFF8EC4E0, 0xFFFF66E0, 0xFFA4E86A, 0xFFFF6B6B,
    0xFFFFE45A, 0xFFB388FF, 0xFF5A3720, 0xFF222222)
private val LIGHT_COLORS = listOf(0xFFFFD9A0, 0xFFFFF1D0, 0xFFE4F2FF, 0xFF9EEBFF, 0xFFFF66E0, 0xFFA4E86A, 0xFFFF6B6B, 0xFFFFE45A,
    0xFFB388FF, 0xFFFFFFFF)

/**
 * Fila de muestras de color; la elegida lleva borde blanco. Al final, 🎨 abre la rueda para elegir cualquier color
 * (y, si el elegido no es de la lista, aparece también como muestra).
 */
@Composable
private fun ColorRow(title: String, selected: Long, colors: List<Long>, onPick: (Long) -> Unit) {
    var wheel by remember { mutableStateOf(false) }
    Text(title, color = Color.White, modifier = Modifier.padding(top = 4.dp))
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (colors + listOf(selected).filter { it !in colors }).forEach { col ->
            var focused by remember { mutableStateOf(false) }
            Box(
                Modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(col))
                    .border(if (col == selected || focused) 3.dp else 1.dp,
                        if (focused) Color(0xFFFFD27A) else if (col == selected) Color.White else Color(0x55FFFFFF),
                        androidx.compose.foundation.shape.CircleShape)
                    .onFocusChanged { focused = it.isFocused }
                    .clickable { onPick(col) },
            ) { if (col == selected) Text("✓", color = if (Color(col).red + Color(col).green > 1.3f) Color.Black else Color.White,
                fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Center)) }
        }
        // Rueda de colores: cualquier color.
        var focused by remember { mutableStateOf(false) }
        Box(
            Modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(androidx.compose.ui.graphics.Brush.sweepGradient(
                    (0..6).map { Color.hsv((it * 60f) % 360f, 0.85f, 1f) }))
                .border(if (focused) 3.dp else 1.dp, if (focused) Color(0xFFFFD27A) else Color(0x55FFFFFF), androidx.compose.foundation.shape.CircleShape)
                .onFocusChanged { focused = it.isFocused }
                .clickable { wheel = true },
            contentAlignment = Alignment.Center,
        ) { Text("🎨", fontSize = 16.sp) }
    }
    if (wheel) ColorWheelDialog(title, selected, onDismiss = { wheel = false }) { onPick(it); wheel = false }
}

@Composable
private fun ThemeCard(t: ShelfTheme, chosen: Boolean, sample: List<com.repisa.app.model.Game>, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier.width(250.dp).clip(RoundedCornerShape(12.dp))
            .border(if (chosen || focused) 3.dp else 1.dp, if (focused) Color.White else if (chosen) Color(0xFFFFD27A) else Color(0x33FFFFFF), RoundedCornerShape(12.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(130.dp).roomBackground(t)) {
            Column(Modifier.align(Alignment.BottomCenter)) {
                Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    sample.forEach { g -> GameBox(g, 62.dp, showStatus = false) }
                    if (sample.isEmpty()) repeat(4) { Box(Modifier.size(42.dp, 60.dp).background(Color(0x55FFFFFF))) }
                }
                WoodPlank(t, Modifier.fillMaxWidth().height(22.dp))
            }
            CabinetSides(theme = t)
            Box(Modifier.padding(10.dp).background(androidx.compose.ui.graphics.Brush.verticalGradient(t.plaque), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text(t.label, color = t.plaqueText, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
            }
        }
        Row(Modifier.fillMaxWidth().background(Color(0xCC120C09)).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("${t.emoji}  ${t.label}", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (chosen) Text("✓", color = Color(0xFFFFD27A), fontWeight = FontWeight.Black)
        }
    }
}

/** Bandera del idioma, con el mismo ancho para todas. */
@Composable
fun LanguageFlag(lang: AppLanguage) {
    // Mismo ancho para todas: los nombres de los idiomas quedan alineados.
    Box(Modifier.width(60.dp), contentAlignment = Alignment.CenterStart) {
        Text(lang.flag, fontSize = 30.sp)
    }
}

/** Copias automáticas: activar, cuántas guardar, carpeta extra, hacer una ya y la lista para restaurar. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AutoBackupSection(vm: LibraryViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val on by vm.autoBackupOn.collectAsState()
    val list by vm.autoBackups.collectAsState()
    val folder by vm.autoBackupFolder.collectAsState()
    var keep by remember { mutableStateOf(vm.settings.autoBackupKeep) }
    var restoring by remember { mutableStateOf<com.repisa.app.data.AutoEntry?>(null) }
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if (uri != null) vm.setAutoBackupFolder(uri) }
    val fmt = remember { java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT) }
    Section("🔁 " + stringResource(R.string.auto_backup_title)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.auto_backup_switch), color = Color.White, modifier = Modifier.weight(1f))
            Switch(checked = on, onCheckedChange = { vm.setAutoBackup(it) })
        }
        Hint(stringResource(R.string.auto_backup_hint, keep))
        if (on) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.auto_backup_keep), color = Color.White)
                com.repisa.app.data.AutoBackup.KEEP_OPTIONS.forEach { n ->
                    androidx.compose.material3.FilterChip(keep == n, { keep = n; vm.setAutoBackupKeep(n) }, { Text(n.toString()) })
                }
            }
            Hint(stringResource(R.string.auto_backup_inside))
            if (folder != null) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📁 " + stringResource(R.string.auto_backup_folder, com.repisa.app.data.SafTree.displayName(context, folder!!)),
                    color = Color(0xFFA4E86A), modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.setAutoBackupFolder(null) }) { Text(stringResource(R.string.auto_backup_remove_folder)) }
            }
            Hint(stringResource(R.string.auto_backup_folder_hint))
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (folder == null) OutlinedButton(onClick = { pickFolder.launch(null) }) {
                    Text("📁 " + stringResource(R.string.auto_backup_pick_folder), color = Color.White)
                }
                Button(onClick = { vm.backupNow() }) { Text("💾 " + stringResource(R.string.auto_backup_now)) }
            }
            if (list.isEmpty()) Hint(stringResource(R.string.auto_backup_none))
            list.forEach { e ->
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().background(Color(0x1FFFFFFF), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 2.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("🕒 " + fmt.format(java.util.Date(e.at)), color = Color.White, fontSize = 14.sp)
                        val why = when (runCatching { com.repisa.app.data.AutoReason.valueOf(e.reason) }.getOrNull()) {
                            com.repisa.app.data.AutoReason.PLAY -> stringResource(R.string.auto_reason_play, e.detail.orEmpty())
                            com.repisa.app.data.AutoReason.DAILY -> stringResource(R.string.auto_reason_daily)
                            com.repisa.app.data.AutoReason.MANUAL -> stringResource(R.string.auto_reason_manual)
                            com.repisa.app.data.AutoReason.BEFORE_RESTORE -> stringResource(R.string.auto_reason_before_restore)
                            else -> stringResource(R.string.auto_reason_edit)
                        }
                        Text(com.repisa.app.i18n.L10n.games(e.games) + " · " + why + " · " + com.repisa.app.data.formatBytes(e.bytes),
                            color = Color(0xFFBFA98A), fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    TextButton(onClick = { restoring = e }) { Text("↺ " + stringResource(R.string.auto_backup_restore)) }
                }
            }
        }
    }
    restoring?.let { e ->
        AlertDialog(onDismissRequest = { restoring = null },
            title = { Text(stringResource(R.string.auto_backup_restore_q, fmt.format(java.util.Date(e.at)))) },
            text = { Text(stringResource(R.string.auto_backup_restore_text)) },
            confirmButton = { Button(onClick = { vm.restoreAutoBackup(e); restoring = null }) { Text(stringResource(R.string.auto_backup_restore)) } },
            dismissButton = { TextButton(onClick = { restoring = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

/** Géneros propios: los creados por ti (para clasificar como quieras), con cuántos juegos tiene cada uno. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CustomGenresSection(vm: LibraryViewModel) {
    val custom by vm.customGenres.collectAsState()
    val games by vm.displayGames.collectAsState()
    var name by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<String?>(null) }
    Section("🏷 " + stringResource(R.string.genre_custom_title)) {
        Hint(stringResource(R.string.genre_custom_hint))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PadOutlinedTextField(name, { name = it.take(40) }, singleLine = true, modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.genre_new_name)) })
            TextButton(enabled = name.isNotBlank(), onClick = { vm.createGenre(name); name = "" }) { Text("＋ " + stringResource(R.string.genre_add)) }
        }
        if (custom.isEmpty()) Hint(stringResource(R.string.genre_custom_none))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            custom.forEach { g ->
                val n = games.count { g in it.genres }
                androidx.compose.material3.InputChip(selected = false, onClick = { deleting = g },
                    label = { Text("🏷 $g · ${com.repisa.app.i18n.L10n.games(n)}") }, trailingIcon = { Text("✕", color = Color(0xFFE57373)) })
            }
        }
    }
    deleting?.let { g ->
        AlertDialog(onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.genre_delete_q, g)) },
            text = { Text(stringResource(R.string.genre_delete_text)) },
            confirmButton = { TextButton(onClick = { vm.deleteGenre(g); deleting = null }) { Text(stringResource(R.string.delete), color = Color(0xFFE57373)) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

// ---------------------------------------------------------------------------- Diagnóstico

/** Un servicio del diagnóstico: su clave en [com.repisa.app.data.Health], su nombre, para qué sirve y si está configurado. */
private class Service(val key: String, val name: String, val use: Int, val configured: Boolean)

/** El error anotado, en palabras (con su código cuando lo hay). */
@Composable
private fun healthText(error: String?): String {
    val e = error ?: return ""
    return when {
        e == "no_internet" -> stringResource(R.string.diag_no_internet)
        e == "timeout" -> stringResource(R.string.diag_timeout)
        e == "ssl" -> stringResource(R.string.diag_ssl)
        e == "http401" -> stringResource(R.string.diag_401)
        e == "http403" -> stringResource(R.string.diag_403)
        e == "http429" -> stringResource(R.string.diag_429)
        e.startsWith("http5xx:") -> stringResource(R.string.diag_5xx, e.substringAfter(':'))
        e.startsWith("http:") -> stringResource(R.string.diag_http, e.substringAfter(':'))
        e == "session_expired" -> stringResource(R.string.diag_session_expired)
        e == "bad_key" -> stringResource(R.string.diag_bad_key)
        e == "folders_unreadable" -> stringResource(R.string.diag_folders_unreadable)
        e == "private_repo" -> stringResource(R.string.diag_private_repo)
        e.startsWith("io:") || e.startsWith("other:") -> stringResource(R.string.diag_error, e.substringAfter(':'))
        else -> e
    }
}

/**
 * Ajustes → Diagnóstico: cómo está cada servicio del que depende Repisa (con el error concreto y cuándo), las carpetas,
 * la última sincronización y los juegos que no se pudieron identificar. «Comprobar ahora» los prueba todos al momento.
 */
@Composable
private fun DiagnosticsPage(vm: LibraryViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val states by com.repisa.app.data.Health.states.collectAsState()
    val busy by vm.diagnosing.collectAsState()
    val s = vm.settings
    val folders = remember(busy) { vm.folderChecks() }
    val unidentified = remember(busy) { vm.unidentified() }
    val services = listOf(
        Service(com.repisa.app.data.Health.STEAM, "Steam", R.string.diag_use_steam, s.steamConfigured),
        Service(com.repisa.app.data.Health.STEAM_FAMILY, stringResource(R.string.diag_steam_family), R.string.diag_use_family, s.steamConfigured),
        Service(com.repisa.app.data.Health.EPIC, "Epic Games", R.string.diag_use_epic, vm.epic.isLoggedIn),
        Service(com.repisa.app.data.Health.EMULATORS, stringResource(R.string.source_emulators), R.string.diag_use_emulators, s.hasEmulatorSources),
        Service(com.repisa.app.data.Health.ANDROID, stringResource(R.string.menu_android), R.string.diag_use_android, s.androidGames),
        Service(com.repisa.app.data.Health.RA, "RetroAchievements", R.string.diag_use_ra, s.raApiKey != null),
        Service(com.repisa.app.data.Health.SGDB, "SteamGridDB", R.string.diag_use_sgdb, s.steamGridDbKey != null),
        Service(com.repisa.app.data.Health.LIBRETRO, "libretro-thumbnails", R.string.diag_use_covers, true),
        Service(com.repisa.app.data.Health.GAMETDB, "GameTDB", R.string.diag_use_covers, true),
        Service(com.repisa.app.data.Health.METACRITIC, "Metacritic", R.string.diag_use_metacritic, true),
        Service(com.repisa.app.data.Health.HLTB, "HowLongToBeat", R.string.diag_use_hltb, true),
        Service(com.repisa.app.data.Health.WIKIDATA, "Wikidata", R.string.diag_use_wikidata, true),
        Service(com.repisa.app.data.Health.WIKIPEDIA, "Wikipedia", R.string.diag_use_wikipedia, true),
        Service(com.repisa.app.data.Health.WISHLIST, stringResource(R.string.wish_shelf), R.string.diag_use_wishlist, s.steamConfigured && s.wishlistShelf),
        Service(com.repisa.app.data.Health.CHEAPSHARK, "CheapShark", R.string.diag_use_cheapshark, true),
        Service(com.repisa.app.data.Health.RATES, "open.er-api.com", R.string.diag_use_rates, true),
        Service(com.repisa.app.data.Health.GITHUB, "GitHub", R.string.diag_use_github, true),
    )
    // La primera vez que se abre, se comprueba todo solo.
    LaunchedEffect(Unit) { if (states.isEmpty()) vm.runDiagnostics() }
    val fmt = remember { java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT) }
    val justNow = stringResource(R.string.diag_just_now)
    // Menos de un minuto: «ahora mismo» (no «hace 0 minutos»).
    fun ago(t: Long) = if (kotlin.math.abs(System.currentTimeMillis() - t) < 60_000) justNow
        else android.text.format.DateUtils.getRelativeTimeSpanString(t, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS).toString()
    val okLabel = stringResource(R.string.diag_ok); val offLabel = stringResource(R.string.diag_not_configured)
    val neverLabel = stringResource(R.string.diag_never)
    val texts = services.associate { sv -> sv.key to healthText(states[sv.key]?.error) }
    val upToDate = stringResource(R.string.diag_up_to_date)
    val newVersion = states[com.repisa.app.data.Health.GITHUB]?.detail?.takeIf { it.startsWith("v") }?.let { stringResource(R.string.diag_new_version, it) }

    Section("🩺 " + stringResource(R.string.menu_diagnostics)) {
        Hint(stringResource(R.string.diag_hint))
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Button(onClick = { vm.runDiagnostics() }, enabled = !busy) {
                Text(if (busy) "⏳ " + stringResource(R.string.diag_checking) else "🔄 " + stringResource(R.string.diag_check_now))
            }
            OutlinedButton(onClick = {
                // Informe para copiar y pegar (por ejemplo, para mandármelo si algo falla).
                val report = buildString {
                    appendLine("Repisa ${com.repisa.app.BuildConfig.VERSION_NAME} · Android ${android.os.Build.VERSION.RELEASE} · ${android.os.Build.MODEL}")
                    services.forEach { sv ->
                        val st = states[sv.key]
                        appendLine("${sv.name}: " + when {
                            !sv.configured -> offLabel
                            st == null -> neverLabel
                            st.ok -> okLabel + (st.detail?.let { " ($it)" } ?: "")
                            else -> "✗ " + texts[sv.key]
                        } + (st?.let { " · " + fmt.format(java.util.Date(it.at)) } ?: ""))
                    }
                    folders.forEach { appendLine("${it.label}: ${if (it.readable) "OK" else "✗"} ${it.uri}") }
                    appendLine("Sin carátula: ${unidentified.first.size} · Sin datos: ${unidentified.second.size}")
                }
                (context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager)
                    .setPrimaryClip(android.content.ClipData.newPlainText("Repisa", report))
                vm.message.value = context.getString(R.string.diag_copied)
            }) { Text("📋 " + stringResource(R.string.diag_copy), color = Color.White) }
        }
        Text(stringResource(R.string.diag_last_sync, if (s.lastAutoSync > 0) fmt.format(java.util.Date(s.lastAutoSync)) + " (" + ago(s.lastAutoSync) + ")" else "—"),
            color = Color.White, fontSize = 14.sp)
        services.forEach { sv ->
            val st = states[sv.key]
            val (icon, line, color) = when {
                !sv.configured -> Triple("⚪", offLabel, Color(0xFF9C8A70))
                st == null -> Triple("⚪", neverLabel, Color(0xFF9C8A70))
                st.ok -> Triple("✅", okLabel + when {
                    sv.key == com.repisa.app.data.Health.GITHUB -> " · " + (newVersion ?: upToDate)
                    st.detail != null -> " · " + st.detail
                    else -> ""
                }, Color(0xFFA4E86A))
                else -> Triple("❌", texts[sv.key].orEmpty(), Color(0xFFFFB4A8))
            }
            Row(Modifier.fillMaxWidth().padFocusRow().background(Color(0x14FFFFFF), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 18.sp, modifier = Modifier.width(30.dp))
                Column(Modifier.weight(1f)) {
                    Text(sv.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(stringResource(sv.use), color = Color(0xFF9C8A70), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(max = 460.dp)) {
                    Text(line, color = color, fontSize = 13.sp, maxLines = 2)
                    if (sv.configured && st != null) Text(
                        (if (!st.ok && st.lastOkAt != null) stringResource(R.string.diag_last_ok, ago(st.lastOkAt)) + " · " else "") + ago(st.at) +
                            if (st.okCount + st.failCount > 0) " · " + stringResource(R.string.diag_counts,
                                androidx.compose.ui.res.pluralStringResource(R.plurals.diag_req, st.okCount + st.failCount, st.okCount + st.failCount),
                                androidx.compose.ui.res.pluralStringResource(R.plurals.diag_fail, st.failCount, st.failCount)) else "",
                        color = Color(0xFF9C8A70), fontSize = 11.sp)
                }
            }
        }
        Hint(stringResource(R.string.diag_wishlist_note))
    }
    Section("📁 " + stringResource(R.string.diag_folders)) {
        if (folders.isEmpty()) Hint(stringResource(R.string.diag_no_folders))
        folders.forEach { f ->
            Row(Modifier.fillMaxWidth().padFocusRow().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (f.readable) "✅" else "❌", modifier = Modifier.width(30.dp))
                Text(f.label + " · " + com.repisa.app.data.SafTree.displayName(context, f.uri), color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(stringResource(if (f.readable) R.string.diag_folder_ok else R.string.diag_folder_lost), color = if (f.readable) Color(0xFFA4E86A) else Color(0xFFFFB4A8), fontSize = 12.sp)
            }
        }
    }
    Section("❓ " + stringResource(R.string.diag_unidentified)) {
        val (noCover, noData) = unidentified
        Hint(stringResource(R.string.diag_unidentified_hint))
        Column(Modifier.fillMaxWidth().padFocusRow().padding(4.dp)) {
            Text(stringResource(R.string.diag_no_cover, noCover.size), color = Color.White, fontWeight = FontWeight.SemiBold)
            if (noCover.isNotEmpty()) Hint(noCover.take(25).joinToString(" · ") { "${it.title} (${it.console.label})" } + if (noCover.size > 25) " …" else "")
        }
        Column(Modifier.fillMaxWidth().padFocusRow().padding(4.dp)) {
            Text(stringResource(R.string.diag_no_data, noData.size), color = Color.White, fontWeight = FontWeight.SemiBold)
            if (noData.isNotEmpty()) Hint(noData.take(25).joinToString(" · ") { "${it.title} (${it.console.label})" } + if (noData.size > 25) " …" else "")
        }
    }
}
