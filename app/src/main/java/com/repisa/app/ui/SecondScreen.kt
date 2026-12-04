package com.repisa.app.ui

import com.repisa.app.model.excludedFrom

import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.formatPlaytime
import com.repisa.app.model.label
import com.repisa.app.model.playStatus
import java.text.DateFormat
import java.util.Date

/**
 * Muestra la ficha del juego seleccionado en la otra pantalla (la inferior de la AYN Thor).
 * Usa la API Presentation de Android, que funciona con cualquier pantalla secundaria.
 */
class SecondScreen(private val activity: ComponentActivity, private val vm: LibraryViewModel) {
    private val displayManager = activity.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private var presentation: Presentation? = null

    private val listener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = update()
        override fun onDisplayRemoved(displayId: Int) = update()
        override fun onDisplayChanged(displayId: Int) = Unit
    }

    fun start() {
        displayManager.registerDisplayListener(listener, Handler(Looper.getMainLooper()))
        update()
    }

    fun stop() {
        displayManager.unregisterDisplayListener(listener)
        presentation?.dismiss()
        presentation = null
    }

    fun update() {
        val target = if (vm.settings.secondScreen) findSecondDisplay() else null
        if (target == null) {
            presentation?.dismiss(); presentation = null; return
        }
        if (presentation?.display?.displayId == target.displayId) return
        presentation?.dismiss()
        // Al volver de un juego, el panel de la partida sigue debajo: la pantalla de Repisa aparece fundiéndose encima
        // (a la vez que arriba se desvanece «Cerrando…»), sin quedarse la pantalla vacía.
        val fadeIn = vm.playing.value != null
        presentation = runCatching {
            Presentation(activity, target).apply {
                if (fadeIn) window?.apply {
                    setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
                    setFormat(android.graphics.PixelFormat.TRANSLUCENT)
                    clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                }
                val view = ComposeView(context).apply {
                    setViewTreeLifecycleOwner(activity)
                    setViewTreeViewModelStoreOwner(activity)
                    setViewTreeSavedStateRegistryOwner(activity)
                    setContent { com.repisa.app.i18n.Localized { RepisaTheme { FadeIn(fadeIn, vm.settings.closeFadeMs) { FocusPanel(vm) } } } }
                }
                setContentView(view)
                show()
                // También cuenta lo que pinta la pantalla de abajo para saber cuándo terminó de cargar.
                if (fadeIn && com.repisa.app.launch.ForceStop.awaitingFade)
                    (activity as? com.repisa.app.RepisaActivity)?.watchDraws(view)
            }
        }.getOrNull()
    }

    private fun findSecondDisplay(): Display? {
        val current = runCatching { activity.display?.displayId }.getOrNull() ?: Display.DEFAULT_DISPLAY
        val candidates = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).toList() +
            displayManager.displays.toList()
        return candidates.firstOrNull { it.displayId != current && it.state != Display.STATE_OFF }
    }
}

@Composable
internal fun FocusPanel(vm: LibraryViewModel) {
    // Salvapantallas también abajo (sin hora: esa va arriba), encima del panel para que se oscurezca poco a poco
    // como el de arriba (antes sustituía al panel y se veía un destello blanco). Tocar aquí también lo quita.
    val saver by vm.screensaver.collectAsState()
    Box(Modifier.fillMaxSize().background(Color(0xFF16100C))) {
        FocusPanelContent(vm)
        if (saver) Screensaver(vm, onClose = { vm.screensaver.value = false; vm.poke() }, main = false)
        // «La última vez en…»: empieza aquí al pulsar Jugar, a la par de la animación de arriba, y sigue en el panel de
        // la partida cuando este aparece.
        RecapPlayer.current?.let { s -> RecapOverlay(s) { RecapPlayer.finish(s) } }
    }
}

/** Aparece de transparente a opaco (en [ms]) si [enabled]; si no, se ve al momento. */
@Composable
internal fun FadeIn(enabled: Boolean, ms: Int = 500, content: @Composable () -> Unit) {
    val alpha = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(if (enabled) 0f else 1f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (enabled) {
            // A la vez que la capa «Cerrando…» de arriba: mismo instante de inicio, misma duración y misma curva.
            val wait = fadeWaitMs(com.repisa.app.launch.ForceStop.awaitFadeStart())
            if (wait > 0) kotlinx.coroutines.delay(wait)
            val late = (-wait).coerceAtLeast(0L).toInt()
            if (late > 0) alpha.snapTo(accelerateDecelerate((late.toFloat() / ms).coerceAtMost(1f)))
            alpha.animateTo(1f, androidx.compose.animation.core.tween((ms - late).coerceAtLeast(0),
                easing = { x -> accelerateDecelerate(x) }))
        }
    }
    Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }) { content() }
}

/** Lo que espera la pantalla de abajo si no hubo capa «Cerrando…» (sin el servicio de cierre). */
internal const val FADE_DELAY_MS = 350L

/** Cuánto falta para que empiece el desvanecimiento de arriba (negativo = ya empezó hace tanto). */
internal fun fadeWaitMs(start: Long?): Long {
    start ?: return FADE_DELAY_MS
    return start - android.os.SystemClock.uptimeMillis()
}

/** La misma curva que la capa de arriba (AccelerateDecelerateInterpolator de Android). */
private fun accelerateDecelerate(x: Float) = (kotlin.math.cos((x + 1) * Math.PI) / 2 + 0.5).toFloat()

@Composable
private fun FocusPanelContent(vm: LibraryViewModel) {
    val game by vm.focused.collectAsState()
    val all by vm.displayGames.collectAsState()
    Column(Modifier.fillMaxSize().roomBackground().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)) {
    // Reloj, red y batería arriba del todo.
    DeviceStatusBar()
    Box(Modifier.fillMaxWidth().weight(1f).padding(top = 6.dp)) {
        val g = game
        if (g == null) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Repisa", color = Color(0xFFFFD27A), fontSize = 40.sp, fontWeight = FontWeight.Black, fontFamily = DisplayFont)
                // Horas, estados y «los más jugados» cuentan también los que ya no están (lo jugado, jugado está).
                val historyAll by vm.historyGames.collectAsState()
                // Sin los que dejaste fuera de las estadísticas; las horas, sin los que dejaste fuera del tiempo jugado.
                val history = androidx.compose.runtime.remember(historyAll) {
                    historyAll.filter { !it.excludedFrom(com.repisa.app.model.ExcludeFrom.STATS) } }
                val hoursTotal = androidx.compose.runtime.remember(historyAll) {
                    historyAll.filter { !it.excludedFrom(com.repisa.app.model.ExcludeFrom.HOURS) }.sumOf { it.totalMinutes } / 60 }
                Text(L10n.games(all.size) + " · " + stringResource(R.string.hours_played, hoursTotal),
                    color = Color(0xFFBFA98A))
                // Resumen por estado: ⏳ 12 · ▶ 3 · ✓ 40 ...
                val byStatus = androidx.compose.runtime.remember(history) { history.mapNotNull { it.playStatus }.groupingBy { it }.eachCount() }
                // En dos líneas de tres (la pantalla de abajo de la AYN Thor es casi cuadrada):
                // Pendiente · Jugando · Terminado / 100 % · Abandonado · No aplica.
                if (byStatus.isNotEmpty()) Column(Modifier.padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)) {
                    com.repisa.app.model.PlayStatus.entries.chunked(3).forEach { line ->
                        androidx.compose.foundation.layout.Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            line.forEach { st ->
                                androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(9.dp).background(Color(st.color), androidx.compose.foundation.shape.CircleShape))
                                    Text(" ${st.label}: ${byStatus[st] ?: 0}", color = Color(0xFFE8D9C0), fontSize = 13.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                // «Hoy juego…»: el empezado que llevas días sin tocar, o un pendiente corto. Tocarlo abre su ficha arriba.
                val reminder by vm.reminder.collectAsState()
                reminder?.let { r -> ReminderCard(r) { vm.selectedId.value = r.game.id }; Spacer(Modifier.height(10.dp)) }
                val top = androidx.compose.runtime.remember(history, reminder) {
                    history.filter { it.playStatus != com.repisa.app.model.PlayStatus.NOT_APPLICABLE &&
                        !it.excludedFrom(com.repisa.app.model.ExcludeFrom.HOURS) }.sortedByDescending { it.totalMinutes }
                        .take(if (reminder != null) 2 else 3)
                }
                if (top.isNotEmpty()) {
                    Text(stringResource(R.string.most_played), color = Color.White, fontWeight = FontWeight.Bold)
                    top.forEach { Text("${it.title} — ${formatPlaytime(it.totalMinutes)}", color = Color(0xFFD9C8AE), fontSize = 13.sp) }
                }
            }
        } else {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val scale by vm.ratingScale.collectAsState()
                val shown = all.firstOrNull { it.id == g.id } ?: g // con las copias unidas
                // Globo con Mi nota y tiempo jugado justo encima de la carátula: la caja se reduce lo
                // necesario para que el globo quepa sin taparla ni salirse de su ancho.
                val bubble = 30.dp
                val gap = 8.dp
                val h = minOf((maxHeight - bubble - gap) * 0.98f, maxWidth * 0.42f / frontAspect(shown))
                val boxW = boxSize(shown, h).first
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                    Column(Modifier.width(boxW), horizontalAlignment = Alignment.Start) {
                        StatsBubble(shown, scale, Modifier.height(bubble))
                        Spacer(Modifier.height(gap))
                        GameBox(shown, h, lifted = false)
                    }
                    Spacer(Modifier.width(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(g.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black,
                            fontFamily = DisplayFont, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("${g.console.label} · ${g.source.label}", color = Color(0xFFFFD27A), fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Line(stringResource(R.string.stat_playtime), formatPlaytime(shown.totalMinutes))
                        Line(stringResource(R.string.stat_last_played), shown.lastPlayedAny?.let { DateFormat.getDateInstance().format(Date(it)) } ?: "—")
                        // Los géneros pueden ser varios y largos: hasta 3 líneas para que se vean todos.
                        Line(stringResource(R.string.stat_genre), g.genres.joinToString(", ") { L10n.genre(it) }.ifEmpty { "—" }, lines = 3)
                        Line(stringResource(R.string.stat_studio), g.developer ?: "—")
                        Line(stringResource(R.string.stat_year), g.releaseYear?.toString() ?: "—")
                        // Su consola, dibujada, con cuántos juegos y horas llevas en ella.
                        if (hasConsoleArt(g.consoleId)) {
                            val same = all.filter { it.consoleId == g.consoleId }
                            Row(Modifier.padding(top = 6.dp).background(Color(0x33000000), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                ConsoleIconBox(g.consoleId, 72.dp, 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(g.console.name, color = Color(0xFFFFD27A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.console_card, L10n.games(same.size), formatPlaytime(same.sumOf { it.totalMinutes })),
                                        color = Color(0xFFBFA98A), fontSize = 11.sp)
                                }
                            }
                        }
                        // La descripción solo en la ficha (arriba): aquí quitaba sitio a lo demás.
                    }
                }
            }
        }
    }
}
}

@Composable
private fun Line(label: String, value: String, lines: Int = 1) {
    Row {
        Text("$label: ", color = Color(0xFF9C8A70), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = lines, overflow = TextOverflow.Ellipsis)
    }
}

/** Globo pequeño: mi nota (con estrellas) y tiempo jugado. */
@Composable
private fun StatsBubble(g: com.repisa.app.model.Game, scale: com.repisa.app.model.RatingScale, modifier: Modifier = Modifier) {
    Row(
        modifier
            .background(Color(0xF02A1C14), androidx.compose.foundation.shape.RoundedCornerShape(50))
            .border(1.dp, Color(0x66FFD27A), androidx.compose.foundation.shape.RoundedCornerShape(50))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        g.rating?.let { r ->
            Text(scale.format(r.overall), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Stars(r.stars, 10.dp)
            Text("·", color = Color(0xFF9C8A70), fontSize = 13.sp)
        }
        Text("⏱ " + formatPlaytime(g.totalMinutes), color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Tarjeta «Hoy juego…» del resumen de la pantalla de abajo. */
@Composable
private fun ReminderCard(r: LibraryViewModel.Reminder, onOpen: () -> Unit) {
    Row(
        Modifier.background(Color(0x55000000), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .border(1.dp, Color(0x55FFD27A), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .clickable(onClick = onOpen).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GameBox(r.game, 64.dp, showStatus = false)
        Spacer(Modifier.width(10.dp))
        Column {
            Text("🕹 " + stringResource(R.string.reminder_title), color = Color(0xFFFFD27A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(r.game.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                when {
                    r.staleDays != null -> stringResource(R.string.reminder_stale, r.staleDays)
                    r.hltbHours != null -> stringResource(R.string.reminder_backlog_hltb, L10n.decimal(r.hltbHours.toDouble(), 0))
                    else -> stringResource(R.string.reminder_backlog)
                },
                color = Color(0xFFD9C8AE), fontSize = 12.sp,
            )
        }
    }
}
