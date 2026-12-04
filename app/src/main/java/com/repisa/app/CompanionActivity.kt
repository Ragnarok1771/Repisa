package com.repisa.app

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.material3.Button
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableIntStateOf
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.i18n.L10n
import com.repisa.app.i18n.Localized
import com.repisa.app.model.Game
import com.repisa.app.model.formatPlaytime
import com.repisa.app.model.label
import com.repisa.app.ui.DisplayFont
import com.repisa.app.ui.GameBox
import com.repisa.app.ui.LibraryViewModel
import com.repisa.app.ui.RatingDialog
import com.repisa.app.ui.RepisaTheme
import com.repisa.app.ui.ScoresRow
import com.repisa.app.ui.boxSize
import com.repisa.app.ui.frontAspect
import com.repisa.app.ui.roomBackground
import kotlinx.coroutines.delay
import java.text.DateFormat
import java.util.Date

/**
 * Panel de la partida en la pantalla de abajo: mientras el juego corre arriba, aquí se ve y se puede tocar la ficha
 * del juego (tiempo de la sesión en vivo, hora, calificar, favorito, notas). Se cierra solo al volver a Repisa.
 */
class CompanionActivity : ComponentActivity() {
    private val vm: LibraryViewModel by lazy { (application as RepisaApp).library() }

    private fun noTransition(open: Boolean) {
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(if (open) OVERRIDE_TRANSITION_OPEN else OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
        @Suppress("DEPRECATION") overridePendingTransition(0, 0)
    }

    override fun finish() {
        super.finish()
        noTransition(open = false)
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(L10n.wrap(base))
    }

    private var askOverlay by mutableStateOf(false)

    /** El panel se convierte en burbuja flotante y deja la pantalla de abajo libre (la sesión sigue contando). */
    private fun floatPanel() {
        if (vm.closing) return // ya se está cerrando el juego
        if (!com.repisa.app.ui.CompanionBubble.canShow(this)) { askOverlay = true; return }
        com.repisa.app.ui.CompanionBubble.start(this, display?.displayId ?: return)
        finish()
    }

    /** Mientras se juega, la pantalla de abajo va a la frecuencia más baja que tenga: le quita trabajo a la consola. */
    private fun lowRefreshRate() = runCatching {
        val d = display ?: return@runCatching
        val cur = d.mode
        val low = d.supportedModes.filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
            .minByOrNull { it.refreshRate } ?: return@runCatching
        window.attributes = window.attributes.apply { preferredDisplayModeId = low.modeId }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // El panel aparece y se va sin deslizarse.
        noTransition(open = true)
        // Frecuencia baja desde el principio, mientras el juego aún carga: cambiarla en plena partida (al terminar el
        // recuerdo) hacía que Android recompusiera las dos pantallas y se notaba un tirón también en el juego.
        lowRefreshRate()
        setContent {
            Localized {
                RepisaTheme {
                    val playingId by vm.playing.collectAsState()
                    val games by vm.displayGames.collectAsState()
                    // De vuelta en Repisa: su pantalla de abajo aparece fundiéndose encima de este panel; el panel se
                    // cierra después, ya tapado (si se cerrara antes, la pantalla de abajo se quedaría vacía un momento).
                    LaunchedEffect(playingId) {
                        if (playingId == null) { kotlinx.coroutines.delay(com.repisa.app.ui.fadeWaitMs(com.repisa.app.launch.ForceStop.awaitFadeStart()).coerceAtLeast(0L) +
                            vm.settings.closeFadeMs + 500L); finish() }
                    }
                    // El panel recuerda el último juego: al volver a Repisa ya no hay «juego en curso», pero el panel se
                    // queda visible (debajo de la pantalla de Repisa que aparece fundiéndose) hasta que se cierra; sin
                    // esto se veía un momento solo el fondo liso.
                    val last = remember { arrayOfNulls<Game>(1) }
                    val current = playingId?.let { id -> games.firstOrNull { it.id == id || id in it.copyIds } }
                    if (current != null) last[0] = current
                    val game = current ?: last[0]
                    var closingPressed by remember { mutableStateOf(false) }
                    if (game != null) CompanionPanel(game, vm, running = playingId != null && !closingPressed, onFloat = { floatPanel() },
                        onCloseGame = { closingPressed = true; vm.closeGame(this) })
                    // «La última vez en…» (empezó al pulsar Jugar): sigue aquí sin cortes, encima del panel; al terminar (o
                    // al tocarlo) se funde dejando ver el panel.
                    com.repisa.app.ui.RecapPlayer.current?.let { s -> com.repisa.app.ui.RecapOverlay(s) { com.repisa.app.ui.RecapPlayer.finish(s) } }
                    // Permiso «Mostrar sobre otras apps» para la burbuja: se explica y se abre la pantalla de Android.
                    if (askOverlay) androidx.compose.material3.AlertDialog(
                        onDismissRequest = { askOverlay = false },
                        title = { Text(stringResource(R.string.companion_float)) },
                        text = { Text(stringResource(R.string.companion_float_permission)) },
                        confirmButton = { TextButton(onClick = {
                            askOverlay = false
                            runCatching { startActivity(com.repisa.app.ui.CompanionBubble.permissionIntent(this@CompanionActivity)) }
                        }) { Text(stringResource(R.string.grant)) } },
                        dismissButton = { TextButton(onClick = { askOverlay = false }) { Text(stringResource(R.string.cancel)) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanionPanel(game: Game, vm: LibraryViewModel, running: Boolean, onFloat: () -> Unit, onCloseGame: () -> Unit) {
    var editingNotes by remember { mutableStateOf(false) }
    var showAch by remember { mutableStateOf(false) }
    val start = remember { vm.settings.pendingSessionStart.takeIf { it > 0 } ?: System.currentTimeMillis() }

    // Fondo de la vitrina en su propia capa: se dibuja una vez y no se repite al cambiar el cronómetro.
    Box(Modifier.fillMaxSize().graphicsLayer().roomBackground())
    BoxWithConstraints(Modifier.fillMaxSize()) {
    // La carátula, en proporción a la pantalla (la de abajo de la Thor es casi cuadrada).
    val coverH = (maxHeight * 0.36f).coerceIn(120.dp, 340.dp)
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Arriba (la pantalla de abajo de la Thor es pequeña y casi cuadrada): hora, batería y temperatura en una fila,
        // y los dos botones repartidos en la siguiente.
        // Botones solo con icono (se entienden en cualquier idioma y no ocupan sitio): ⧉ flotante, ✕ rojo cerrar el juego.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WallClock()
            Spacer(Modifier.weight(1f))
            DeviceStatus()
            IconCircle("⧉", Color(0x33FFFFFF), Color.White, stringResource(R.string.companion_float), onFloat)
            IconCircle("✕", Color(0xFFB3261E), Color(0xFFB3261E), stringResource(R.string.companion_close_game), onCloseGame)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            GameBox(game, coverH, lifted = false)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(game.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = DisplayFont,
                    maxLines = 4, overflow = TextOverflow.Ellipsis, lineHeight = 24.sp)
                Text("${game.console.label} · " + formatPlaytime(game.totalMinutes), color = Color(0xFFFFD27A), fontSize = 15.sp)
                SessionTimer(start, running)
                Text(stringResource(R.string.companion_session), color = Color(0xFFBFA98A), fontSize = 13.sp)
            }
        }
        com.repisa.app.ui.StatusPicker(game, small = true, perRow = 3) { vm.setStatus(game, it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.toggleFavorite(game) }) {
                Text((if (game.favorite) "♥ " else "♡ ") + stringResource(R.string.favorite), color = Color.White)
            }
            OutlinedButton(onClick = { showAch = true }) {
                Text("🏆" + (game.achTotal?.takeIf { it > 0 }?.let { " ${game.achUnlocked ?: 0}/$it" } ?: ""), color = Color.White)
            }
        }
    }
    }
    if (showAch) com.repisa.app.ui.AchievementsDialog(game, vm, onDismiss = { showAch = false })
    if (editingNotes) NotesDialog(game.notes.orEmpty(), onDismiss = { editingNotes = false }) {
        vm.updateGame(game.copy(notes = it.ifBlank { null })); editingNotes = false
    }
}

/** Botón redondo con solo un icono (con su nombre para lectores de pantalla). */
@Composable
private fun IconCircle(icon: String, fill: Color, border: Color, label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).background(fill)
            .border(if (focused) 3.dp else 2.dp, if (focused) Color(0xFFFFD27A) else border, androidx.compose.foundation.shape.CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Text(icon, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
}

/** Cronómetro de la sesión: lo único que cambia cada segundo (así no se redibuja el resto). */
@Composable
private fun SessionTimer(start: Long, running: Boolean = true) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Al cerrar el juego se congela (no sigue sumando mientras sale «Cerrando…»).
    LaunchedEffect(running) { while (running) { delay(1000 - System.currentTimeMillis() % 1000); now = System.currentTimeMillis() } }
    val s = ((now - start) / 1000).coerceAtLeast(0)
    Text("⏱ %d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60), color = Color(0xFFFFD27A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
}

/** La hora, en grande (cambia una vez por minuto). */
@Composable
private fun WallClock() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(60_000 - System.currentTimeMillis() % 60_000 + 50); now = System.currentTimeMillis() } }
    Text("🕐 " + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(now)), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}

/**
 * Batería (con el rayo si está cargando) y temperatura: la del procesador si Android deja leerla y, si no, la de la
 * batería. Se lee cuando Android avisa de un cambio en la batería y cada 15 s la temperatura: casi no gasta nada.
 */
@Composable
private fun DeviceStatus() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var level by remember { mutableIntStateOf(-1) }
    var charging by remember { mutableStateOf(false) }
    var batteryTemp by remember { mutableStateOf<Float?>(null) }
    var cpuTemp by remember { mutableStateOf<Float?>(null) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context, i: android.content.Intent) {
                val l = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                val sc = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                if (l >= 0) level = l * 100 / sc.coerceAtLeast(1)
                val st = i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                charging = st == android.os.BatteryManager.BATTERY_STATUS_CHARGING || st == android.os.BatteryManager.BATTERY_STATUS_FULL
                i.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE).takeIf { it != Int.MIN_VALUE }?.let { batteryTemp = it / 10f }
            }
        }
        context.registerReceiver(receiver, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    LaunchedEffect(Unit) {
        while (true) {
            cpuTemp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { readCpuTemp() }
            delay(15_000)
        }
    }
    if (level >= 0) {
        val col = when { level <= 20 -> Color(0xFFFF6B6B); level <= 50 -> Color(0xFFFFD54F); else -> Color(0xFF8BE28B) }
        Text((if (charging) "⚡" else "🔋") + " $level %", color = col, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
    (cpuTemp ?: batteryTemp)?.let { t ->
        val col = when { t >= 75 -> Color(0xFFFF6B6B); t >= 60 -> Color(0xFFFFD54F); else -> Color(0xFFE8D9C0) }
        Text("🌡 %.0f °C".format(t), color = col, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

/** Temperatura del procesador desde /sys/class/thermal: la media de sus sensores (si Android deja leerla; si no, null). */
/** Los sensores de la CPU de la consola (se buscan una vez: son decenas de zonas térmicas y casi todas no lo son). */
private val cpuTempFiles: List<java.io.File> by lazy {
    runCatching {
        java.io.File("/sys/class/thermal").listFiles { f -> f.name.startsWith("thermal_zone") }.orEmpty().filter { z ->
            val type = runCatching { java.io.File(z, "type").readText().trim().lowercase() }.getOrNull() ?: return@filter false
            type.contains("cpu") || type.contains("soc") || type.contains("tsens") || type.contains("apc")
        }.map { java.io.File(it, "temp") }
    }.getOrDefault(emptyList())
}

private fun readCpuTemp(): Float? = runCatching {
    cpuTempFiles.mapNotNull { f ->
        runCatching { f.readText().trim().toFloat() }.getOrNull()?.let { if (it > 1000) it / 1000f else it }
    }.filter { it in 15f..120f }.takeIf { it.isNotEmpty() }?.average()?.toFloat()
}.getOrNull()

@Composable
fun NotesDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notes)) },
        text = {
            OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                placeholder = { Text(stringResource(R.string.notes_hint)) })
        },
        confirmButton = { TextButton(onClick = { onSave(text.trim()) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
