package com.repisa.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.model.playStatus
import com.repisa.app.model.exclusions
import androidx.compose.ui.draw.clip
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.label
import com.repisa.app.model.Source
import com.repisa.app.model.formatPlaytime
import java.text.DateFormat
import java.util.Date

/** Ficha del juego: la caja sale de la repisa y gira un poco para enseñarse. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(game: Game, vm: LibraryViewModel, onClose: () -> Unit,
                 focus: FocusRequester? = null, onFocusInside: (Boolean) -> Unit = {}) {
    var editing by remember { mutableStateOf(false) }
    var hiding by remember { mutableStateOf(false) }
    var editingNotes by remember { mutableStateOf(false) }
    var showAchievements by remember { mutableStateOf(false) }
    var showCollections by remember { mutableStateOf(false) }
    var sharing by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    var searchingCover by remember { mutableStateOf(false) }
    var rating by remember { mutableStateOf(false) }
    var showCopies by remember { mutableStateOf(false) }
    val scale by vm.ratingScale.collectAsState()
    LaunchedEffect(game.id) { vm.loadExternalInfo(game) }
    val spin = remember(game.id) { Animatable(-35f) }
    val rise = remember(game.id) { Animatable(0.6f) }
    LaunchedEffect(game.id) { rise.animateTo(1f, tween(350)) }
    LaunchedEffect(game.id) { spin.animateTo(-10f, tween(700)) }
    val firstButton = focus ?: remember { FocusRequester() }
    LaunchedEffect(game.id) { runCatching { firstButton.requestFocus() } }
    // Al volver de un juego, el foco vuelve a la ficha (antes el mando movía las repisas de detrás).
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) { runCatching { firstButton.requestFocus() } }
    // Preguntar a Android por las apps instaladas es lento: una vez al abrir la ficha (y al volver a ella), no en cada dibujo.
    var resumes by remember { mutableStateOf(0) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) { resumes++ }
    val canPlay = remember(game.id, game.copyIds, game.romUri, game.romPath, game.gone, resumes) { !game.gone && vm.launcher.canLaunch(game) }
    var forgetting by remember { mutableStateOf(false) }
    var excluding by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    Box(
        Modifier.fillMaxSize().background(Color(0xE6100A07))
            // Con la ficha abierta, el mando no puede salir de ella hacia las repisas de detrás.
            .focusProperties { onExit = { cancelFocusChange() } }.focusGroup()
            .onFocusChanged { onFocusInside(it.hasFocus) }
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClose),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(20.dp)) {
            // La caja ocupa como mucho ~40 % del ancho (las carátulas anchas ya no dejan sin sitio a la ficha).
            val boxH = minOf(maxHeight * 0.85f, maxWidth * 0.40f / frontAspect(game))
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GameBox(
                    game, boxH,
                    modifier = Modifier.graphicsLayer {
                        rotationY = spin.value
                        scaleX = rise.value; scaleY = rise.value
                        cameraDistance = 14f * density.density
                    },
                )
                Spacer(Modifier.width(28.dp))
                Column(
                    Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState())
                        .clickable(remember { MutableInteractionSource() }, indication = null) { },
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(game.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black,
                            fontFamily = DisplayFont, lineHeight = 30.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { rating = true }) {
                            Icon(Icons.Default.Star, stringResource(R.string.rate), tint = if (game.rating != null) Color(0xFFFFC94D) else Color.White)
                        }
                        IconButton(onClick = onClose) { Icon(Icons.Default.Close, stringResource(R.string.close), tint = Color.White) }
                    }
                    // Su nombre en el otro idioma (o el de las copias unidas): «Pokémon Super Mystery Dungeon».
                    game.otherTitles.takeIf { it.isNotEmpty() }?.let { others ->
                        Text(stringResource(R.string.also_known_as, others.take(3).joinToString(" · ")), color = Color(0xFFBFA98A),
                            fontSize = 13.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Tag(game.console.label, Color(0xFF5B3A1E))
                        Tag(game.source.label, when (game.source) {
                            Source.STEAM -> Color(0xFF1B2838); Source.EPIC -> Color(0xFF2A2A2A); Source.EMULATOR -> Color(0xFF3D2A5C)
                            Source.ANDROID -> Color(0xFF1F5A3A)
                        })
                        if (game.familyShared) Tag(stringResource(R.string.tag_family), Color(0xFF2B5A7A))
                        // Ya no está: una etiqueta más, discreta, junto a las otras (no tapa nada).
                        if (game.gone) Tag("📦 " + stringResource(if (game.source == Source.EMULATOR) R.string.gone_tag else R.string.gone_tag_account),
                            Color(0xFF4A4440))
                        game.genres.forEach { Tag(L10n.genre(it), Color(0xFF2F4A3A)) }
                    }
                    // Jugar, bien visible arriba (es lo primero que se busca en una biblioteca).
                    if (canPlay) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { vm.play(game) }, modifier = Modifier.focusRequester(firstButton).height(56.dp).widthIn(min = 220.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D), contentColor = Color.Black)) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(28.dp))
                            Text(" " + stringResource(R.string.play), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ScoresRow(game, scale, onRate = { rating = true }, onOpen = { vm.launcher.openUrl(it) })
                    Spacer(Modifier.height(10.dp))
                    StatusPicker(game) { vm.setStatus(game, it) }
                    // «Dejar fuera de…»: en cualquier estado (no es un estado, es un ajuste del juego).
                    run {
                        val out = game.exclusions
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            TextButton(onClick = { excluding = true }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)) {
                                Text("🚫 " + stringResource(R.string.exclude_button), color = Color(0xFFFFD27A), fontSize = 13.sp)
                            }
                            if (out.isNotEmpty()) Text("  " + stringResource(R.string.exclude_summary,
                                com.repisa.app.model.ExcludeFrom.entries.filter { it in out }.joinToString(" · ") { it.label }),
                                color = Color(0xFFBFA98A), fontSize = 13.sp, maxLines = 2)
                        }
                    }
                    remainingText(game)?.let { Text(it, color = Color(0xFFBFA98A), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)) }
                    Spacer(Modifier.height(8.dp))
                    Stat(stringResource(R.string.stat_playtime), formatPlaytime(game.totalMinutes) +
                        if (game.trackedMinutes > 0 && game.playtimeMinutes > 0)
                            "  " + stringResource(R.string.stat_tracked, formatPlaytime(game.trackedMinutes)) else "")
                    Stat(stringResource(R.string.stat_last_played),
                        game.lastPlayed?.let { DateFormat.getDateInstance(DateFormat.LONG).format(Date(it)) } ?: "—")
                    // Partidas de este juego (las del calendario).
                    var showSessions by remember { mutableStateOf(false) }
                    TextButton(onClick = { showSessions = true }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)) {
                        Text("📅 " + stringResource(R.string.cal_game_button), color = Color(0xFFFFD27A), fontSize = 13.sp)
                    }
                    if (showSessions) GameSessionsDialog(vm, game) { showSessions = false }
                    // Lo que pagaste y cuánto te sale cada hora jugada.
                    game.paid?.let { p ->
                        val cur = game.paidCurrency ?: "USD"
                        Stat(stringResource(R.string.stat_paid), com.repisa.app.sources.Prices.format(p, cur) +
                            if (game.totalMinutes >= 30) " · " + stringResource(R.string.stat_per_hour,
                                com.repisa.app.sources.Prices.format(p / (game.totalMinutes / 60.0), cur)) else "")
                    }
                    Stat(stringResource(R.string.stat_studio), game.developer ?: "—")
                    game.publisher?.takeIf { it != game.developer }?.let { Stat(stringResource(R.string.stat_publisher), it) }
                    Stat(stringResource(R.string.stat_year), game.releaseYear?.toString() ?: "—")
                    game.notes?.takeIf { it.isNotBlank() }?.let { Stat(stringResource(R.string.notes), it) }
                    game.romName?.let { Stat(stringResource(R.string.stat_file), it) }
                    if (game.source == com.repisa.app.model.Source.EMULATOR) Stat(stringResource(R.string.stat_origin), stringResource(when {
                        game.romUri != null -> R.string.origin_rom_folder
                        game.corePath != null || game.romPath != null -> R.string.origin_retroarch
                        else -> R.string.origin_frontend
                    }))
                    game.description?.let {
                        Spacer(Modifier.height(10.dp))
                        val clean = androidx.compose.runtime.remember(it) { it.replace(Regex("<[^>]+>"), "").take(600) }
                        Text(clean, color = Color(0xFFD9C8AE), fontSize = 13.sp, lineHeight = 18.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        game.storeUrl?.let { url ->
                            OutlinedButton(onClick = { vm.launcher.openUrl(url) },
                                modifier = if (canPlay) Modifier else Modifier.focusRequester(firstButton)) {
                                Text(stringResource(if (game.source == Source.STEAM) R.string.view_steam else R.string.view_store), color = Color.White)
                            }
                        }
                        OutlinedButton(onClick = { vm.toggleFavorite(game) },
                            modifier = if (!canPlay && game.storeUrl == null) Modifier.focusRequester(firstButton) else Modifier) {
                            Icon(Icons.Default.Star, null, tint = if (game.favorite) Color(0xFFFFD27A) else Color.Gray)
                            Text(" " + stringResource(if (game.favorite) R.string.favorite else R.string.mark_favorite), color = Color.White)
                        }
                        OutlinedButton(onClick = { searchingCover = true }) {
                            Icon(Icons.Default.Search, null, tint = Color.White); Text(" " + stringResource(R.string.search_cover), color = Color.White)
                        }
                        if (game.copyIds.isNotEmpty()) OutlinedButton(onClick = { showCopies = true }) {
                            Text("⧉ " + stringResource(R.string.copies_button, game.copyIds.size + 1), color = Color.White)
                        }
                        OutlinedButton(onClick = { showAchievements = true }) {
                            Text("🏆 " + stringResource(R.string.achievements) +
                                (game.achTotal?.takeIf { it > 0 }?.let { " ${game.achUnlocked ?: 0}/$it" } ?: ""), color = Color.White)
                        }
                        OutlinedButton(onClick = { showCollections = true }) {
                            Text("📂 " + stringResource(R.string.collections), color = Color.White)
                        }
                        OutlinedButton(onClick = { sharing = true }) {
                            Text("📤 " + stringResource(R.string.share_share), color = Color.White)
                        }
                        OutlinedButton(onClick = { editingNotes = true }) {
                            Text("✎ " + stringResource(R.string.notes), color = Color.White)
                        }
                        OutlinedButton(onClick = { editing = true }) {
                            Icon(Icons.Default.Edit, null, tint = Color.White); Text(" " + stringResource(R.string.edit_data), color = Color.White)
                        }
                        if (game.totalMinutes > 0) OutlinedButton(onClick = { resetting = true }) {
                            Text("⟲ " + stringResource(R.string.reset_time), color = Color.White)
                        }
                        if (game.gone) OutlinedButton(onClick = { forgetting = true }) {
                            Text("🗑 " + stringResource(R.string.forget_game), color = Color(0xFFFFB4A8))
                        } else OutlinedButton(onClick = { hiding = true }) {
                            Text("✕ " + stringResource(R.string.hide_game), color = Color(0xFFFFB4A8))
                        }
                    }
                }
            }
        }
    }
    if (rating) RatingDialog(game, vm, onDismiss = { rating = false })
    if (showCopies) CopiesDialog(game, vm, onDismiss = { showCopies = false })
    if (searchingCover) CoverSearchDialog(game, vm, onDismiss = { searchingCover = false })
    if (editing) EditDialog(game, vm.settings.manualTimeIsTotal,
        game.paidCurrency ?: vm.priceCurrency.value ?: com.repisa.app.sources.Prices.currencyOf(vm.priceCountry),
        onCreateGenre = vm::createGenre, onDismiss = { editing = false }) { vm.updateGame(it); editing = false }
    if (showAchievements) AchievementsDialog(game, vm, onDismiss = { showAchievements = false })
    if (showCollections) CollectionsDialog(game, vm, onDismiss = { showCollections = false })
    if (sharing) ShareCardDialog(game, vm, onClose = { sharing = false })
    if (editingNotes) com.repisa.app.NotesDialog(game.notes.orEmpty(), onDismiss = { editingNotes = false }) {
        vm.updateGame(game.copy(notes = it.ifBlank { null })); editingNotes = false
    }
    if (resetting) androidx.compose.material3.AlertDialog(
        onDismissRequest = { resetting = false },
        title = { Text(stringResource(R.string.reset_time)) },
        text = { Text(stringResource(R.string.reset_time_confirm, game.title)) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = {
            resetting = false
            // El total queda en 0: lo que registren las fuentes desde ahora se vuelve a sumar.
            vm.updateGame(game.copy(manualMinutes = game.manualMinutes - game.totalMinutes))
        }) { Text(stringResource(R.string.reset_time)) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { resetting = false }) { Text(stringResource(R.string.cancel)) } },
    )
    if (excluding) ExcludeDialog(game, onDismiss = { excluding = false }) { vm.setExcludeFrom(game, it) }
    if (forgetting) androidx.compose.material3.AlertDialog(
        onDismissRequest = { forgetting = false },
        title = { Text(stringResource(R.string.forget_game)) },
        text = { Text(stringResource(R.string.forget_game_confirm, game.title)) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { forgetting = false; vm.forgetGame(game) }) {
            Text(stringResource(R.string.forget_game), color = Color(0xFFFF8A80)) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { forgetting = false }) { Text(stringResource(R.string.cancel)) } },
    )
    if (hiding) androidx.compose.material3.AlertDialog(
        onDismissRequest = { hiding = false },
        title = { Text(stringResource(R.string.hide_game)) },
        text = { Text(stringResource(R.string.hide_game_confirm, game.title)) },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { hiding = false; vm.hideGame(game) }) { Text(stringResource(R.string.hide_game)) } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { hiding = false }) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun Tag(text: String, color: Color) {
    Text(text, color = Color.White, fontSize = 12.sp,
        modifier = Modifier.background(color, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp))
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text("$label: ", color = Color(0xFF9C8A70), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EditDialog(game: Game, totalMode: Boolean, defaultCurrency: String, onCreateGenre: (String) -> String,
                       onDismiss: () -> Unit, onSave: (Game) -> Unit) {
    // Lo que pagaste (opcional): en la moneda que elijas; se escribe con coma o punto.
    var paid by remember { mutableStateOf(game.paid?.let { com.repisa.app.i18n.L10n.decimal(it, if (it % 1.0 == 0.0) 0 else 2) }.orEmpty()) }
    var currency by remember { mutableStateOf(game.paidCurrency ?: defaultCurrency) }
    var title by remember { mutableStateOf(game.title) }
    var genres by remember { mutableStateOf(game.genres.joinToString(", ")) }
    var dev by remember { mutableStateOf(game.developer.orEmpty()) }
    var year by remember { mutableStateOf(game.releaseYear?.toString().orEmpty()) }
    var cover by remember { mutableStateOf(game.coverUrl.orEmpty()) }
    // Modo «sumar»: se edita solo el tiempo puesto a mano. Modo «total»: se edita el tiempo total del juego.
    val shown = if (totalMode) game.totalMinutes else maxOf(0, game.manualMinutes)
    var hours by remember { mutableStateOf(if (shown > 0) (shown / 60).toString() else "") }
    var minutes by remember { mutableStateOf(if (shown > 0) (shown % 60).toString() else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_title, game.title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                PadOutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.field_title)) }, singleLine = true)
                PadOutlinedTextField(genres, { genres = it }, label = { Text(stringResource(R.string.field_genres)) })
                GenrePicker(genres, onCreateGenre) { genres = it }
                PadOutlinedTextField(dev, { dev = it }, label = { Text(stringResource(R.string.stat_studio)) }, singleLine = true)
                PadOutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.stat_year)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                // Tiempo jugado fuera de Repisa en horas y minutos (17 h 52 min), no en decimales.
                Text(stringResource(if (totalMode) R.string.field_total_time else R.string.field_extra_time), fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PadOutlinedTextField(hours, { hours = it.filter(Char::isDigit).take(5) }, label = { Text(stringResource(R.string.field_hours)) },
                        singleLine = true, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PadOutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(2) }, label = { Text(stringResource(R.string.field_minutes)) },
                        singleLine = true, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                PadOutlinedTextField(cover, { cover = it }, label = { Text(stringResource(R.string.field_cover_url)) }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    PadOutlinedTextField(paid, { paid = it.filter { c -> c.isDigit() || c == ',' || c == '.' }.take(12) },
                        label = { Text("💰 " + stringResource(R.string.field_paid)) }, singleLine = true, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    PaidCurrency(currency) { currency = it }
                }
                Text(stringResource(R.string.field_paid_hint), fontSize = 11.sp, color = Color(0xFF9C8A70))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val typed = (hours.toIntOrNull() ?: 0) * 60 + (minutes.toIntOrNull() ?: 0).coerceAtMost(59)
                // En modo total, el tiempo a mano es lo que falta (o sobra) para llegar al total escrito.
                val manual = if (totalMode) game.manualMinutes + (typed - game.totalMinutes) else typed
                // Solo cambiar el tiempo no «congela» el resto de datos del juego.
                val onlyTime = title == game.title && genres == game.genres.joinToString(", ") &&
                    dev == game.developer.orEmpty() && year == game.releaseYear?.toString().orEmpty() && cover == game.coverUrl.orEmpty()
                val paidValue = parsePaid(paid)
                val paidCur = if (paidValue == null) null else currency
                if (onlyTime) { onSave(game.copy(manualMinutes = manual, paid = paidValue, paidCurrency = paidCur)); return@TextButton }
                onSave(game.copy(
                    title = title.ifBlank { game.title },
                    // Si el usuario cambió el nombre, se guarda el suyo y no el de la copia.
                    originalTitle = if (title.isNotBlank() && title != game.title) null else game.originalTitle,
                    // «fps», «rpg», «gacha»... escritos a mano se convierten en el género de Repisa; lo demás se queda tal cual.
                    genres = com.repisa.app.model.Genres.normalize(genres.split(',').map { it.trim() }.filter { it.isNotEmpty() }, keepUnknown = true),
                    developer = dev.ifBlank { null },
                    releaseYear = year.toIntOrNull(),
                    coverUrl = cover.ifBlank { null },
                    coverAspect = if (cover.ifBlank { null } == game.coverUrl) game.coverAspect else null,
                    manualMinutes = manual,
                    paid = paidValue, paidCurrency = paidCur,
                    userEdited = true,
                ))
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/**
 * Mi nota, Metacritic (prensa y usuarios) y HowLongToBeat en una sola fila compacta.
 * [small] es la versión reducida para la segunda pantalla.
 */
@Composable
fun ScoresRow(game: Game, scale: com.repisa.app.model.RatingScale, small: Boolean = false,
              onRate: (() -> Unit)? = null, onOpen: ((String) -> Unit)? = null) {
    val label = if (small) 9.sp else 10.sp
    val value = if (small) 13.sp else 15.sp
    // Altura fija y texto en una línea: los recuadros no se estiran hacia abajo aunque falte espacio.
    val boxHeight = if (small) 44.dp else 68.dp
    fun box(onClick: (() -> Unit)?) = Modifier.height(boxHeight)
        .background(Color(0xE6261A12), RoundedCornerShape(8.dp))
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(horizontal = if (small) 8.dp else 10.dp, vertical = if (small) 3.dp else 5.dp)
    val loading = game.extFetchedAt == null
    // Interlineado ajustado: Nunito trae mucho espacio y recortaba la segunda línea.
    val tight = androidx.compose.material3.LocalTextStyle.current.copy(
        lineHeight = 1.15.em,
        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
            androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
            androidx.compose.ui.text.style.LineHeightStyle.Trim.Both,
        ),
    )
    // Si no caben en una fila (carátulas anchas como DS, 3DS, N64 o GBA), HowLongToBeat baja a la siguiente.
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalTextStyle provides tight) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Mi nota
        Column(box(onRate), verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.my_score), color = Color(0xFF9C8A70), fontSize = label, maxLines = 1, softWrap = false)
            val r = game.rating
            if (r == null) Text(stringResource(R.string.rate_action), color = Color.White, fontSize = value,
                fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            else Row(verticalAlignment = Alignment.CenterVertically) {
                Text(scale.format(r.overall), color = Color.White, fontSize = value, fontWeight = FontWeight.Bold,
                    fontFamily = DisplayFont, maxLines = 1, softWrap = false)
                Spacer(Modifier.width(4.dp))
                Stars(r.stars, if (small) 10.dp else 12.dp)
            }
        }
        // Metacritic (siempre visible: con sus notas o "No disponible")
        val hasMc = game.metascore != null || game.userScore != null
        Column(box(if (hasMc) game.metacriticUrl?.let { url -> onOpen?.let { { it(url) } } } else null),
            verticalArrangement = Arrangement.Center) {
            Text("Metacritic", color = Color(0xFF9C8A70), fontSize = label, maxLines = 1, softWrap = false)
            if (hasMc) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                ScoreBadge(game.metascore?.toString() ?: "–", game.metascore?.toFloat()?.div(100f), value)
                if (!small) Text(stringResource(R.string.press), color = Color(0xFFD9C8AE), fontSize = label, maxLines = 1, softWrap = false)
                ScoreBadge(game.userScore?.let { L10n.decimal(it) } ?: "–", game.userScore?.toFloat()?.div(10f), value, round = true)
                if (!small) Text(stringResource(R.string.users), color = Color(0xFFD9C8AE), fontSize = label, maxLines = 1, softWrap = false)
            } else Missing(loading, value)
        }
        // HowLongToBeat (siempre visible)
        val hasHltb = game.hltbMain != null || game.hltbExtra != null || game.hltbComplete != null
        Column(box(if (hasHltb) game.hltbUrl?.let { url -> onOpen?.let { { it(url) } } } else null),
            verticalArrangement = Arrangement.Center) {
            Text("HowLongToBeat", color = Color(0xFF9C8A70), fontSize = label, maxLines = 1, softWrap = false)
            if (hasHltb) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 2.dp)) {
                Hours(stringResource(R.string.hltb_main), game.hltbMain, value, label)
                Hours(stringResource(R.string.hltb_extra), game.hltbExtra, value, label)
                Hours(stringResource(R.string.hltb_complete), game.hltbComplete, value, label)
            } else Missing(loading, value)
        }
    }
    }
}

/** "No disponible" (o "…" mientras se consulta). */
@Composable
private fun Missing(loading: Boolean, size: androidx.compose.ui.unit.TextUnit) {
    Text(if (loading) "…" else stringResource(R.string.not_available), color = Color(0xFF9C8A70),
        fontSize = size * 0.85f, maxLines = 1, softWrap = false)
}

@Composable
private fun ScoreBadge(text: String, normalized: Float?, size: androidx.compose.ui.unit.TextUnit, round: Boolean = false) {
    val color = when {
        normalized == null -> Color(0xFF555555)
        normalized >= 0.75f -> Color(0xFF2E9E4F)
        normalized >= 0.5f -> Color(0xFFE0A526)
        else -> Color(0xFFD9443A)
    }
    Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = size,
        modifier = Modifier.background(color, RoundedCornerShape(if (round) 50 else 5)).padding(horizontal = 6.dp, vertical = 1.dp))
}

/** "2,5 h", "45 h", "120 h": sin decimales a partir de 10 h para que quepa todo en una fila. */
private fun hoursText(h: Float): String = when {
    h < 1f -> L10n.s(R.string.time_min, (h * 60).toInt())
    h >= 10f || h % 1f == 0f -> L10n.s(R.string.time_h, Math.round(h))
    else -> L10n.decimal(h) + " h"
}

@Composable
private fun Hours(label: String, h: Float?, value: androidx.compose.ui.unit.TextUnit, small: androidx.compose.ui.unit.TextUnit) {
    Column {
        Text(h?.let(::hoursText) ?: "–", color = Color.White, fontSize = value, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        Text(label, color = Color(0xFFD9C8AE), fontSize = small, maxLines = 1, softWrap = false)
    }
}

/** Copias del mismo juego unidas en esta caja: elegir la preferente o separar alguna. */
@Composable
private fun CopiesDialog(game: Game, vm: LibraryViewModel, onDismiss: () -> Unit) {
    val copies = remember(game.id, game.copyIds) { vm.copiesOf(game) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.copies_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.copies_hint), fontSize = 13.sp)
                copies.forEach { c ->
                    val preferred = c.id == game.id
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (preferred) Color(0xFF5B3A1E) else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                            .clickable { vm.setPreferredCopy(copies, c); onDismiss() }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = preferred, onClick = { vm.setPreferredCopy(copies, c); onDismiss() })
                        Column(Modifier.weight(1f)) {
                            Text(c.title, fontWeight = FontWeight.Bold, maxLines = 2)
                            Text("${c.source.label} · ${formatPlaytime(c.playtimeMinutes + c.trackedMinutes)}" +
                                if (preferred) " · " + stringResource(R.string.copy_preferred) else "", fontSize = 12.sp)
                        }
                        TextButton(onClick = { vm.splitCopy(c); onDismiss() }) { Text(stringResource(R.string.copy_split)) }
                    }
                }
                Text(stringResource(R.string.copy_split_hint), fontSize = 11.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Colecciones del juego: marcar/desmarcar y crear una nueva. */
@Composable
private fun CollectionsDialog(game: Game, vm: LibraryViewModel, onDismiss: () -> Unit) {
    // Solo las de a mano: en las inteligentes los juegos entran solos.
    val collections = vm.collections.collectAsState().value.filter { !it.smart }
    val current = vm.displayGames.collectAsState().value.firstOrNull { it.id == game.id } ?: game
    var newColl by remember { mutableStateOf(false) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("📂 " + stringResource(R.string.collections)) },
        text = {
            Column {
                if (collections.isEmpty()) Text(stringResource(R.string.collections_empty), fontSize = 14.sp)
                collections.forEach { c ->
                    val inIt = c.id in current.collections
                    Row(Modifier.fillMaxWidth().clickable {
                        if (inIt) vm.removeFromCollection(setOf(game.id) + game.copyIds, c.id) else vm.addToCollection(setOf(game.id), c.id)
                    }, verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(checked = inIt, onCheckedChange = null)
                        Text(c.name)
                    }
                }
                TextButton(onClick = { newColl = true }) { Text("＋ " + stringResource(R.string.collection_new)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
    if (newColl) CollectionNameDialog(onDismiss = { newColl = false }) { name ->
        val c = vm.createCollection(name); vm.addToCollection(setOf(game.id), c.id); newColl = false
    }
}

/** Los géneros que Repisa conoce, como etiquetas que se tocan para añadirlos o quitarlos del campo de texto. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GenrePicker(text: String, onCreate: (String) -> String, onChange: (String) -> Unit) {
    val current = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    val chosen = com.repisa.app.model.Genres.normalize(current, keepUnknown = true).toSet()
    val custom = com.repisa.app.model.Genres.custom
    val all = remember(custom) { (com.repisa.app.model.Genres.known + custom).sortedBy { L10n.genre(it).lowercase() } }
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    Text(stringResource(R.string.genres_pick), fontSize = 12.sp, color = Color(0xFF9C8A70), modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Primero «crear» y los propios (🏷), luego los de Repisa.
        androidx.compose.material3.AssistChip(onClick = { creating = !creating }, label = { Text("＋ " + stringResource(R.string.genre_create), fontSize = 12.sp) })
        (all.filter { it in custom } + all.filter { it !in custom }).forEach { g ->
            val on = g in chosen
            androidx.compose.material3.FilterChip(
                selected = on,
                onClick = {
                    val next = if (on) current.filter { com.repisa.app.model.Genres.normalize(listOf(it), keepUnknown = true).firstOrNull() != g } else current + g
                    onChange(next.joinToString(", "))
                },
                label = { Text((if (g in custom) "🏷 " else "") + L10n.genre(g), fontSize = 12.sp) },
            )
        }
    }
    if (creating) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        PadOutlinedTextField(name, { name = it.take(40) }, singleLine = true, modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.genre_new_name)) })
        TextButton(onClick = {
            val g = onCreate(name)
            if (g.isNotEmpty() && g !in chosen) onChange((current + g).joinToString(", "))
            name = ""; creating = false
        }, enabled = name.isNotBlank()) { Text(stringResource(R.string.genre_add)) }
    }
}

/**
 * «Dejar fuera de…» de un juego: cuatro casillas que se aplican al momento (el juego sigue en su repisa con su estado,
 * sus horas y su nota; solo deja de contar donde lo quites).
 */
@Composable
private fun ExcludeDialog(game: Game, onDismiss: () -> Unit, onChange: (Set<com.repisa.app.model.ExcludeFrom>) -> Unit) {
    var chosen by remember(game.id) { mutableStateOf<Set<com.repisa.app.model.ExcludeFrom>>(game.exclusions) }
    // Apaisada: el texto (con el nombre del juego, a veces largo) a lo ancho y las cuatro opciones una al lado de otra,
    // así se ven todas a la vez (antes «El dado», la última, podía quedar fuera de la ventana).
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.9f).widthIn(max = 1100.dp),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        title = { Text("🚫 " + stringResource(R.string.exclude_button)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.exclude_hint, game.title), fontSize = 14.sp, color = Color(0xFFBFA98A))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Max)) {
                    com.repisa.app.model.ExcludeFrom.entries.forEach { place ->
                        val on = place in chosen
                        var focused by remember { mutableStateOf(false) }
                        Column(
                            Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp))
                                .background(if (on) Color(0x33FFD27A) else Color(0x14FFFFFF))
                                .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else if (on) Color(0x88FFD27A) else Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                                .onFocusChanged { focused = it.isFocused }
                                .clickable { chosen = if (on) chosen - place else chosen + place; onChange(chosen) }
                                .padding(12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Checkbox(checked = on, onCheckedChange = null)
                                Text(place.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp))
                            }
                            Text(place.hint, fontSize = 12.sp, color = Color(0xFFBFA98A), modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
    )
}

/** «19.990», «19,99» o «1.234,50» → número (el último separador con 1 o 2 cifras detrás es el decimal). */
internal fun parsePaid(text: String): Double? {
    val t = text.trim().ifEmpty { return null }
    val last = maxOf(t.lastIndexOf(','), t.lastIndexOf('.'))
    val decimals = if (last >= 0 && t.length - last - 1 in 1..2) t.length - last - 1 else 0
    val digits = t.filter(Char::isDigit).ifEmpty { return null }
    val v = digits.toDouble() / Math.pow(10.0, decimals.toDouble())
    return v.takeIf { it > 0 }
}

/** Moneda de lo pagado (desplegable corto con las del selector de precios). */
@Composable
private fun PaidCurrency(value: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text("$value ▾") }
        androidx.compose.material3.DropdownMenu(expanded = open, onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 300.dp)) {
            com.repisa.app.sources.Prices.CURRENCIES.forEach { c ->
                androidx.compose.material3.DropdownMenuItem(text = { Text(c) }, onClick = { open = false; onPick(c) })
            }
        }
    }
}
