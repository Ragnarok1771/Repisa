package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.label
import com.repisa.app.model.TimeRecommender
import com.repisa.app.model.TimeRecommender.Mood
import com.repisa.app.model.TimeRecommender.Why

private val Gold = Color(0xFFFFD27A)
private val Muted = Color(0xFFBFA98A)

/**
 * «Tengo tiempo para jugar» (desde el dado): cuánto tiempo tienes y qué te apetece; propone un juego (y dos más) y
 * dice por qué. Cambia al momento al tocar las opciones.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimeToPlayDialog(vm: LibraryViewModel, onDismiss: () -> Unit, onOpen: (Game) -> Unit) {
    val games by vm.displayGames.collectAsState()
    val sessionList by vm.sessions.collectAsState()
    val scale by vm.ratingScale.collectAsState()
    val sessions = remember(sessionList) { TimeRecommender.medianSessions(sessionList) }
    var minutes by remember { mutableStateOf<Int?>(30) }
    var mood by remember { mutableStateOf(Mood.SURPRISE) }
    // Ya propuestos con «Otra sugerencia» (se vacía al cambiar las opciones).
    var avoid by remember { mutableStateOf(emptySet<String>()) }
    var seed by remember { mutableStateOf(0) }
    val picks = remember(games, sessions, minutes, mood, avoid, seed) {
        TimeRecommender.recommend(games, minutes, mood, sessions, avoid, random = kotlin.random.Random(seed))
    }
    fun change(block: () -> Unit) { block(); avoid = emptySet(); seed++ }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val maxH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp - 40).coerceAtLeast(320).dp
        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF2A211B),
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(0.95f).heightIn(max = maxH)) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("⏱ " + stringResource(R.string.ttp_title), color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    fontFamily = DisplayFont)
                Row(Modifier.weight(1f, fill = false).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    // Izquierda: las preguntas.
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.ttp_time), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TimeRecommender.TIMES.forEach { t ->
                                FilterChip(minutes == t, { change { minutes = t } }, { Text(timeLabel(t)) })
                            }
                        }
                        Text(stringResource(R.string.ttp_mood), color = Color.White, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Mood.entries.forEach { m -> FilterChip(mood == m, { change { mood = m } }, { Text(moodLabel(m)) }) }
                        }
                        Text(stringResource(R.string.ttp_hint), color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
                    }
                    // Derecha: la propuesta, con sus motivos, y dos más.
                    Column(Modifier.weight(1.1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val top = picks.firstOrNull()
                        if (top == null) {
                            Text(stringResource(R.string.ttp_none), color = Muted)
                        } else {
                            Row(Modifier.fillMaxWidth().background(Color(0x33000000), RoundedCornerShape(12.dp)).padding(10.dp)) {
                                GameBox(top.game, 120.dp, showStatus = true)
                                Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(top.game.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2,
                                        overflow = TextOverflow.Ellipsis)
                                    Text(top.game.console.label, color = Muted, fontSize = 12.sp)
                                    top.why.forEach { Text("• " + whyText(it, scale), color = Color(0xFFE8D9C0), fontSize = 13.sp, lineHeight = 16.sp) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                val playable = remember(top.game.id) { vm.launcher.canLaunch(top.game) }
                                if (playable) Button(onClick = { onDismiss(); vm.play(top.game) }) { Text("▶ " + stringResource(R.string.play)) }
                                OutlinedButton(onClick = { onOpen(top.game) }) { Text(stringResource(R.string.random_open), color = Color.White) }
                                TextButton(onClick = { avoid = avoid + top.game.id }) { Text("↻ " + stringResource(R.string.ttp_other)) }
                            }
                            if (picks.size > 1) Text(stringResource(R.string.ttp_also), color = Muted, fontSize = 12.sp)
                            picks.drop(1).forEach { p ->
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onOpen(p.game) }
                                    .background(Color(0x22000000)).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    GameBox(p.game, 44.dp, showStatus = true)
                                    Column(Modifier.padding(start = 10.dp)) {
                                        Text(p.game.title, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        p.why.firstOrNull()?.let { Text(whyText(it, scale), color = Muted, fontSize = 12.sp, maxLines = 1) }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
                }
            }
        }
    }
}

@Composable
private fun timeLabel(t: Int?) = when {
    t == null -> stringResource(R.string.ttp_no_limit)
    t < 60 -> stringResource(R.string.ttp_minutes, t)
    else -> stringResource(R.string.ttp_hours, t / 60)
}

@Composable
private fun moodLabel(m: Mood) = when (m) {
    Mood.RELAX -> "🌿 " + stringResource(R.string.ttp_relax)
    Mood.CHALLENGE -> "🔥 " + stringResource(R.string.ttp_challenge)
    Mood.STORY -> "📖 " + stringResource(R.string.ttp_story)
    Mood.QUICK -> "⚡ " + stringResource(R.string.ttp_quick)
    Mood.SURPRISE -> "🎁 " + stringResource(R.string.ttp_surprise)
}

@Composable
private fun whyText(w: Why, scale: com.repisa.app.model.RatingScale): String = when (w) {
    is Why.SessionFits -> stringResource(if (w.measured) R.string.ttp_why_session else R.string.ttp_why_session_est, w.minutes)
    is Why.GenreFits -> stringResource(R.string.ttp_why_genre, L10n.genre(w.genre))
    is Why.Favorite -> stringResource(R.string.ttp_why_favorite, L10n.genre(w.genre))
    is Why.LovedGenre -> stringResource(R.string.ttp_why_loved, L10n.genre(w.genre))
    is Why.HalfDone -> stringResource(R.string.ttp_why_half, w.status.label.lowercase())
    is Why.Rated -> stringResource(R.string.ttp_why_rated, scale.format(w.score))
    is Why.Idle -> stringResource(R.string.ttp_why_idle, w.days)
    Why.Unstarted -> stringResource(R.string.ttp_why_unstarted)
}
