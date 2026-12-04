package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import com.repisa.app.model.label
import com.repisa.app.model.playStatus
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.model.GoalPeriod
import com.repisa.app.model.GoalProgress
import com.repisa.app.model.GoalType

private val Gold = Color(0xFFFFD27A)
private val Muted = Color(0xFFBFA98A)

fun goalTitleRes(t: GoalType) = when (t) {
    GoalType.CUSTOM -> R.string.goal_custom
    GoalType.FINISH -> R.string.goal_finish
    GoalType.COMPLETE -> R.string.goal_complete
    GoalType.PLATINUM -> R.string.goal_platinum
    GoalType.BACKLOG -> R.string.goal_backlog
    GoalType.GENRES -> R.string.goal_genres
    GoalType.RATE -> R.string.goal_rate
    GoalType.NEW -> R.string.goal_new
}

private fun goalHintRes(t: GoalType) = when (t) {
    GoalType.CUSTOM -> R.string.goal_custom_hint
    GoalType.FINISH -> R.string.goal_finish_hint
    GoalType.COMPLETE -> R.string.goal_complete_hint
    GoalType.PLATINUM -> R.string.goal_platinum_hint
    GoalType.BACKLOG -> R.string.goal_backlog_hint
    GoalType.GENRES -> R.string.goal_genres_hint
    GoalType.RATE -> R.string.goal_rate_hint
    GoalType.NEW -> R.string.goal_new_hint
}

@Composable
private fun periodLabel(p: GoalPeriod, year: Int) = when (p) {
    GoalPeriod.YEAR -> stringResource(R.string.goal_year, year)
    GoalPeriod.MONTH -> stringResource(R.string.goal_month)
    GoalPeriod.WEEK -> stringResource(R.string.goal_week)
    GoalPeriod.NONE -> stringResource(R.string.goal_always)
}

/** «🎯 Mis objetivos»: cada uno con su barra («12 / 25»), y el botón para crear otro. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalsSection(vm: LibraryViewModel) {
    val progress by vm.goalProgress.collectAsState()
    val games by vm.historyGames.collectAsState()
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<GoalProgress?>(null) }
    var open by remember { mutableStateOf(vm.settings.goalsOpen) }
    val done = progress.count { it.done }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Cabecera plegable (se recuerda): «▾ 🎯 Mis objetivos · 2 de 6 cumplidos».
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { open = !open; vm.settings.goalsOpen = open }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text((if (open) "▾ " else "▸ ") + "🎯 " + stringResource(R.string.goals_title), color = Gold, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold)
                if (progress.isNotEmpty()) Text("  ·  " + stringResource(R.string.goals_summary, done, progress.size), color = Muted, fontSize = 13.sp)
            }
            if (open) OutlinedButton(onClick = { creating = true }) { Text("＋ " + stringResource(R.string.goal_new_button), color = Color.White) }
        }
        if (open) {
            if (progress.isEmpty()) Text(stringResource(R.string.goals_empty), color = Muted, fontSize = 13.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                progress.forEach { p -> GoalCard(p, games, onStep = { vm.stepGoal(p.goal.id, it) }) { deleting = p } }
            }
        }
    }
    if (creating) GoalDialog(games, onDismiss = { creating = false }) { t, n, per, title, note, ids ->
        vm.addGoal(t, n, per, title, note, ids); creating = false
    }
    deleting?.let { p ->
        AlertDialog(onDismissRequest = { deleting = null },
            text = { Text(stringResource(R.string.goal_delete_confirm, p.goal.title ?: stringResource(goalTitleRes(p.goal.type)))) },
            confirmButton = { TextButton(onClick = { vm.deleteGoal(p.goal.id); deleting = null }) {
                Text(stringResource(R.string.delete), color = Color(0xFFFF8A80)) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun GoalCard(p: GoalProgress, games: List<com.repisa.app.model.Game>, onStep: (Int) -> Unit, onDelete: () -> Unit) {
    val done = p.done
    val g = p.goal
    Column(
        Modifier.width(300.dp).background(if (done) Color(0x33FFD27A) else Color(0xE6261A12), RoundedCornerShape(12.dp))
            .border(if (done) 2.dp else 0.dp, if (done) Gold else Color.Transparent, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(g.type.icon + "  " + (g.title ?: stringResource(goalTitleRes(g.type))), color = Color.White, fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            TextButton(onClick = onDelete, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("🗑", fontSize = 14.sp) }
        }
        g.note?.let { Text("«$it»", color = Muted, fontSize = 12.sp, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        Text(periodLabel(g.period, p.year), color = Muted, fontSize = 12.sp)
        // Objetivo propio con juegos: cada uno con ✓ si ya está terminado.
        if (g.type == GoalType.CUSTOM && g.gameIds.isNotEmpty()) {
            val byId = remember(games) { buildMap { games.forEach { x -> put(x.id, x); x.copyIds.forEach { put(it, x) } } } }
            g.gameIds.take(4).forEach { id ->
                val game = byId[id]
                val ok = game?.playStatus == com.repisa.app.model.PlayStatus.FINISHED || game?.playStatus == com.repisa.app.model.PlayStatus.COMPLETED
                Text((if (ok) "✓ " else "○ ") + (game?.title ?: "—"), color = if (ok) Gold else Color(0xFFE8D9C0), fontSize = 13.sp, maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            if (g.gameIds.size > 4) Text("+${g.gameIds.size - 4}", color = Muted, fontSize = 12.sp)
        }
        LinearProgressIndicator(progress = { p.fraction }, modifier = Modifier.fillMaxWidth().height(8.dp),
            color = if (done) Gold else Color(0xFF7BD389), trackColor = Color(0x33FFFFFF))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${p.count} / ${g.goalTarget}", color = if (done) Gold else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (g.type == GoalType.CUSTOM && g.gameIds.isEmpty()) {
                // Sin juegos: lo vas sumando tú.
                if (g.target == 1) TextButton(onClick = { onStep(if (done) -1 else 1) }) {
                    Text(if (done) "↺ " + stringResource(R.string.goal_undo) else "✓ " + stringResource(R.string.goal_mark_done), color = Gold)
                } else {
                    OutlinedButton(onClick = { onStep(-1) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)) { Text("−1") }
                    Spacer(Modifier.width(6.dp))
                    OutlinedButton(onClick = { onStep(1) }, enabled = !done, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)) { Text("+1") }
                }
            } else if (done) Text("✓ " + stringResource(R.string.goal_completed), color = Gold, fontWeight = FontWeight.Bold)
            else Text(stringResource(R.string.goal_left, g.goalTarget - p.count), color = Muted, fontSize = 12.sp)
        }
    }
}

/**
 * Crear un objetivo: uno propio (lo escribes tú, con sus juegos o contando tú) o de un tipo que Repisa cuenta sola;
 * cuánto (− / +) y en qué periodo; abajo la frase de cómo queda.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalDialog(games: List<com.repisa.app.model.Game>, onDismiss: () -> Unit,
                       onSave: (GoalType, Int, GoalPeriod, String?, String?, List<String>) -> Unit) {
    var type by remember { mutableStateOf(GoalType.CUSTOM) }
    var target by remember { mutableIntStateOf(1) }
    var period by remember { mutableStateOf(GoalPeriod.NONE) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(listOf<String>()) }
    var picking by remember { mutableStateOf(false) }
    val year = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    val custom = type == GoalType.CUSTOM
    val byId = remember(games) { games.associateBy { it.id } }
    val count = if (custom && picked.isNotEmpty()) picked.size else target
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        val maxH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp - 40).coerceAtLeast(320).dp
        androidx.compose.material3.Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF2A211B),
            modifier = Modifier.widthIn(max = 1000.dp).fillMaxWidth(0.95f).heightIn(max = maxH)) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("🎯 " + stringResource(R.string.goal_new_button), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                Row(Modifier.weight(1f, fill = false).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(Modifier.weight(1.3f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.goal_what), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            GoalType.entries.forEach { t -> FilterChip(type == t, { type = t; if (t != GoalType.CUSTOM && target == 1) target = 10 },
                                { Text(t.icon + " " + stringResource(goalTitleRes(t))) }) }
                        }
                        Text(stringResource(goalHintRes(type)), color = Muted, fontSize = 12.sp)
                        PadOutlinedTextField(title, { title = it.take(80) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(if (custom) R.string.goal_title_label else R.string.goal_title_optional)) },
                            placeholder = { Text(stringResource(R.string.goal_title_hint)) })
                        PadOutlinedTextField(note, { note = it.take(160) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.goal_note_label)) })
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (custom) {
                            Text(stringResource(R.string.goal_games), color = Color.White, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(onClick = { picking = true }) {
                                Text("🎮 " + if (picked.isEmpty()) stringResource(R.string.goal_pick_games) else stringResource(R.string.goal_picked, picked.size),
                                    color = Color.White)
                            }
                            if (picked.isNotEmpty()) Text(picked.take(3).mapNotNull { byId[it]?.title }.joinToString(" · ") + if (picked.size > 3) " …" else "",
                                color = Muted, fontSize = 12.sp, maxLines = 2)
                        }
                        if (!custom || picked.isEmpty()) {
                            Text(stringResource(R.string.goal_how_many), color = Color.White, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                @Composable fun Step(label: String, delta: Int) = OutlinedButton(onClick = { target = (target + delta).coerceIn(1, 999) },
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text(label) }
                                Step("−5", -5); Step("−1", -1)
                                Text("$target", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Gold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.widthIn(min = 56.dp))
                                Step("+1", 1); Step("+5", 5)
                            }
                        }
                        Text(stringResource(R.string.goal_when), color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            GoalPeriod.entries.forEach { per -> FilterChip(period == per, { period = per }, { Text(periodLabel(per, year)) }) }
                        }
                    }
                }
                val name = title.trim().ifBlank { stringResource(goalTitleRes(type)) }
                Box(Modifier.fillMaxWidth().padding(top = 6.dp).background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("${type.icon} $name: $count · ${periodLabel(period, year)}", color = Gold, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    TextButton(onClick = { onSave(type, target, period, title, note, if (custom) picked else emptyList()) },
                        enabled = !custom || title.isNotBlank()) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
    if (picking) GamePickDialog(games, picked, onDismiss = { picking = false }) { picked = it; picking = false }
}

/** Elegir juegos (con buscador y casillas). */
@Composable
private fun GamePickDialog(games: List<com.repisa.app.model.Game>, initial: List<String>, onDismiss: () -> Unit, onDone: (List<String>) -> Unit) {
    var query by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf(initial) }
    val sorted = remember(games) { games.sortedBy { it.sortKey } }
    val shown = remember(sorted, query) { query.trim().lowercase().let { q -> if (q.isEmpty()) sorted else sorted.filter { it.title.lowercase().contains(q) } } }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(0.9f).padding(vertical = 16.dp),
        title = { Text("🎮 " + stringResource(R.string.goal_pick_games)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PadOutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search)) })
                androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    items(shown.size, key = { shown[it].id }) { i ->
                        val g = shown[i]; val on = g.id in chosen
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).clickable { chosen = if (on) chosen - g.id else chosen + g.id }
                            .padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Checkbox(on, onCheckedChange = null)
                            Text(g.title, modifier = Modifier.weight(1f).padding(start = 8.dp), maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            Text(g.console.label, color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onDone(chosen) }) { Text(stringResource(R.string.done) + " (${chosen.size})") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
