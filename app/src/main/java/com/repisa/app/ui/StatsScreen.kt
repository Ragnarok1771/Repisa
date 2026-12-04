package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.Insights
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.ExcludeFrom
import com.repisa.app.model.excludedFrom
import com.repisa.app.model.formatPlaytime
import com.repisa.app.model.label
import com.repisa.app.model.playStatus

private val BarColor = Color(0xFFE0A84A)   // un solo tono: las barras indican cantidad, no identidad
private val Track = Color(0x22FFFFFF)
private val Ink = Color(0xFFF3E6D3)
private val Muted = Color(0xFFBFA98A)

/**
 * Calcula [calc] en segundo plano (con 10.000 juegos las estadísticas tardan lo suficiente para dar un tirón si se
 * hacen al dibujar). null mientras tanto.
 */
@Composable
private fun <T> rememberCalc(vararg keys: Any?, calc: () -> T): T? =
    androidx.compose.runtime.produceState<T?>(null, *keys) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { calc() }
    }.value

/** Pestañas de Estadísticas. */
private enum class StatsTab(val icon: String, val label: Int) {
    SUMMARY("📊", R.string.stats_tab_summary), HABITS("🕹", R.string.stats_tab_habits),
    TASTE("❤", R.string.stats_tab_taste), LIBRARY("📚", R.string.stats_tab_library), YEARS("📆", R.string.stats_tab_years),
}

/**
 * Estadísticas en 4 pestañas: Resumen (cifras y tasas), Hábitos (mapa de actividad, partidas, mes a mes, tiempo hasta
 * terminar), Gustos (notas por género y estudio, tú contra la crítica, variedad) y Biblioteca (pendientes con el tiempo,
 * sin estrenar, coste por hora, sistemas y décadas).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(vm: LibraryViewModel, onBack: () -> Unit) {
    // Con los que ya no están: lo jugado sigue contando.
    val history by vm.historyGames.collectAsState()
    // Sin los que dejaste fuera de las estadísticas («Dejar fuera de…» en su ficha).
    val all = remember(history) { history.filter { !it.excludedFrom(ExcludeFrom.STATS) } }
    val scale by vm.ratingScale.collectAsState()
    val allSessions by vm.sessions.collectAsState()
    val log by vm.statusLog.collectAsState()
    // Partidas de los juegos que cuentan (sin los dejados fuera).
    // Con «el último día que jugaste» de Steam, Epic y los emuladores (lo mismo que enseña el calendario): así el mapa de
    // actividad y la comparación por años también tienen los días de antes de que Repisa empezara a medir partidas.
    val sessions = remember(allSessions, history, all) {
        val out = history.filter { it.excludedFrom(ExcludeFrom.STATS) }.flatMap { listOf(it.id) + it.copyIds }.toHashSet()
        vm.withLastPlayed(if (out.isEmpty()) allSessions else allSessions.filter { it.gameId !in out }, all)
    }
    val s = rememberCalc(all) { Stats.of(all) }
    var tab by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }

    Box(Modifier.fillMaxSize().roomBackground()) {
        Column(Modifier.fillMaxSize()) {
            // Título y pestañas fijos arriba; debajo, el contenido de la pestaña con su propio desplazamiento.
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = Color.White) }
                Text(stringResource(R.string.stats_title), color = Color(0xFFFFD27A), fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp))
                // Pestañas
                StatsTab.entries.forEach { t ->
                    androidx.compose.material3.FilterChip(tab == t.ordinal, { tab = t.ordinal }, { Text(t.icon + " " + stringResource(t.label)) },
                        modifier = Modifier.padding(end = 6.dp))
                }
            }
            if (s == null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator(color = Color(0xFFFFD27A))
            } else androidx.compose.runtime.key(tab) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (StatsTab.entries[tab]) {
                        StatsTab.SUMMARY -> SummaryTab(vm, all, s, scale, sessions, log)
                        StatsTab.HABITS -> HabitsTab(all, sessions, log, scale)
                        StatsTab.TASTE -> TasteTab(all, sessions, s, scale)
                        StatsTab.LIBRARY -> LibraryTab(vm, all, s, log)
                        StatsTab.YEARS -> YearsTab(all, sessions, log, scale)
                    }
                }
            }
        }
    }
}

private fun pct(f: Float) = "${Math.round(f * 100)} %"

private fun days(n: Int) = if (n == 1) L10n.s(R.string.ins_one_day) else L10n.s(R.string.ins_days, n)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryTab(vm: LibraryViewModel, all: List<Game>, s: Stats, scale: com.repisa.app.model.RatingScale,
                       sessions: List<com.repisa.app.data.PlaySession>, log: List<com.repisa.app.model.StatusChange>) {
    val rates = remember(all) { Insights.rates(all) }
    val habits = remember(sessions) { Insights.habits(sessions) }
    val unplayed = remember(all) { Insights.unplayed(all).size }
    val finish = rememberCalc(all, sessions, log) { Insights.timeToFinish(all, sessions, log) } ?: emptyList()
    val spending = rememberSpending(vm, all)
    // Calendario de partidas y resumen del año.
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        androidx.compose.material3.Button(onClick = { vm.calendar.value = false }) { Text("📅 " + stringResource(R.string.cal_title)) }
        // Tu año en Repisa: sale cada 8 de octubre; mientras no toca, el botón dice cuándo saldrá.
        val period = remember { WrappedPeriod.current(vm.firstUse) }
        if (period != null) androidx.compose.material3.Button(onClick = { vm.wrapped.value = false }) {
            Text("✨ " + stringResource(R.string.wrapped_name) + " " + period.year)
        } else androidx.compose.material3.OutlinedButton(onClick = {}, enabled = false) {
            Text("✨ " + stringResource(R.string.wrapped_soon,
                java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG).format(java.util.Date(WrappedPeriod.nextDate(vm.firstUse)))),
                color = Color(0xFFBFA98A))
        }
        androidx.compose.material3.Button(onClick = { vm.consolesRoom.value = true }) { Text("🎮 " + stringResource(R.string.consoles_title)) }
    }
    // Cifras principales
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val goneCount = remember(all) { all.count { it.gone } }
        Tile(L10n.games(all.size), stringResource(R.string.stats_in_library) +
            if (goneCount > 0) " · 📦 " + stringResource(R.string.stats_gone, goneCount) else "")
        Tile(formatPlaytime(s.totalMinutes), stringResource(R.string.stats_played))
        Tile(s.done.toString(), stringResource(R.string.stats_done))
        Tile(s.backlog.toString(), stringResource(R.string.stats_backlog_left,
            if (s.backlogHours > 0) L10n.decimal(s.backlogHours.toDouble(), 0) else "—"))
        s.avgRating?.let { Tile(scale.format(it), stringResource(R.string.stats_avg_rating, s.rated)) }
        rates.completion?.let { Tile(pct(it), stringResource(R.string.ins_completion) + "\n" + stringResource(R.string.ins_completion_sub, rates.finished, rates.started)) }
        rates.abandon?.let { Tile(pct(it), stringResource(R.string.ins_abandon) + "\n" + stringResource(R.string.ins_abandon_sub, rates.abandoned, rates.started)) }
        if (habits.count > 0) Tile(formatPlaytime(habits.avgMinutes), stringResource(R.string.ins_session) + "\n" + stringResource(R.string.ins_session_sub, habits.count))
        if (all.isNotEmpty()) Tile(unplayed.toString(), stringResource(R.string.ins_unplayed) + "\n" +
            stringResource(R.string.ins_unplayed_sub, pct(unplayed.toFloat() / all.size)))
        if (finish.isNotEmpty()) Tile(days(finish[finish.size / 2].days), stringResource(R.string.ins_ttf) + "\n" + stringResource(R.string.ins_ttf_sub, finish.size))
        spending.second.perHour?.let { Tile(com.repisa.app.sources.Prices.format(it, spending.first), stringResource(R.string.ins_cost) + "\n" +
            stringResource(R.string.ins_cost_sub, com.repisa.app.sources.Prices.format(spending.second.total, spending.first), spending.second.games.size)) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(stringResource(R.string.stats_by_status), Modifier.weight(1f)) {
            com.repisa.app.model.StatusRules.order.forEach { st ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Box(Modifier.size(12.dp).background(Color(st.color), CircleShape))
                    Text("  ${st.icon} ${st.label}", color = Ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text((s.byStatus[st] ?: 0).toString(), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(stringResource(R.string.stats_no_status, s.byStatus[null] ?: 0), color = Muted, fontSize = 12.sp)
        }
        Card(stringResource(R.string.stats_most_played), Modifier.weight(1f)) {
            Text(stringResource(R.string.stats_most_played_hint), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
            s.top.forEachIndexed { i, g ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("${i + 1}. ${g.title}", color = Ink, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(formatPlaytime(g.totalMinutes), color = Muted, fontSize = 14.sp)
                }
            }
        }
    }
}

/** Moneda en la que se ven los precios y lo gastado ya pasado a ella (pide el cambio si hace falta). */
@Composable
private fun rememberSpending(vm: LibraryViewModel, all: List<Game>): Pair<String, Insights.Spending> {
    val chosen by vm.priceCurrency.collectAsState()
    val rates by vm.priceRates.collectAsState()
    val cur = chosen ?: com.repisa.app.sources.Prices.currencyOf(vm.priceCountry)
    val needsRates = remember(all, cur) { all.any { it.paid != null && (it.paidCurrency ?: "USD") != cur } }
    androidx.compose.runtime.LaunchedEffect(needsRates) { if (needsRates) vm.ensureRates() }
    val sp = remember(all, cur, rates) { Insights.spending(all) { v, from -> com.repisa.app.sources.Prices.convert(v, from, cur, rates) } }
    return cur to sp
}

@Composable
private fun HabitsTab(all: List<Game>, sessions: List<com.repisa.app.data.PlaySession>, log: List<com.repisa.app.model.StatusChange>,
                      scale: com.repisa.app.model.RatingScale) {
    val now = remember { System.currentTimeMillis() }
    val thisYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    val firstYear = remember(sessions) {
        sessions.minOfOrNull { it.start }?.let { java.util.Calendar.getInstance().apply { timeInMillis = it }.get(java.util.Calendar.YEAR) } ?: thisYear
    }
    var year by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(thisYear) }
    val act = rememberCalc(sessions, year) { Insights.activity(sessions, year) } ?: Insights.Activity(year, IntArray(365), 0, 0, null)
    Card(stringResource(R.string.ins_heatmap, year), action = {
        androidx.compose.material3.TextButton(onClick = { year-- }, enabled = year > firstYear) { Text("◀", color = Color.White) }
        androidx.compose.material3.TextButton(onClick = { year++ }, enabled = year < thisYear) { Text("▶", color = Color.White) }
    }) {
        Heatmap(act)
        val busiest = act.busiest?.let { d ->
            val c = java.util.Calendar.getInstance().apply { clear(); set(year, java.util.Calendar.JANUARY, 1); add(java.util.Calendar.DAY_OF_YEAR, d) }
            stringResource(R.string.ins_heatmap_best, java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG).format(c.time),
                formatPlaytime(act.minutes[d]))
        }
        Text(stringResource(R.string.ins_heatmap_sub, act.playedDays, days(act.longestStreak)) + (busiest?.let { " · $it" } ?: ""),
            color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
    }
    val habits = remember(sessions) { Insights.habits(sessions) }
    val finish = rememberCalc(all, sessions, log) { Insights.timeToFinish(all, sessions, log) } ?: emptyList()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("⏱ " + stringResource(R.string.ins_sessions_title), Modifier.weight(1f)) {
            if (habits.count == 0) Text(stringResource(R.string.ins_no_sessions), color = Muted, fontSize = 13.sp)
            else {
                KV(stringResource(R.string.ins_avg_session), formatPlaytime(habits.avgMinutes))
                habits.longest?.let { l ->
                    KV(stringResource(R.string.ins_longest), formatPlaytime(l.minutes) + " · " + l.title + " · " +
                        java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(l.start)))
                }
                habits.weekday?.let { d -> KV(stringResource(R.string.ins_fav_day),
                    java.text.DateFormatSymbols.getInstance().weekdays[d].replaceFirstChar { it.uppercase() }) }
                habits.band?.let { b -> KV(stringResource(R.string.ins_fav_band), stringResource(when (b) {
                    Insights.Band.NIGHT_LATE -> R.string.ins_band_night_late; Insights.Band.MORNING -> R.string.ins_band_morning
                    Insights.Band.AFTERNOON -> R.string.ins_band_afternoon; Insights.Band.EVENING -> R.string.ins_band_evening
                })) }
                KV(stringResource(R.string.stats_played).replaceFirstChar { it.uppercase() }, formatPlaytime(sessions.filter { !it.lastOnly }.sumOf { it.minutes }) +
                    " · " + stringResource(R.string.ins_session_sub, habits.count))
            }
        }
        Card("🏁 " + stringResource(R.string.ins_ttf), Modifier.weight(1f)) {
            if (finish.isEmpty()) Text(stringResource(R.string.ins_ttf_none), color = Muted, fontSize = 13.sp)
            else {
                Text(stringResource(R.string.ins_ttf_hint), color = Muted, fontSize = 12.sp)
                KV(stringResource(R.string.ins_ttf_sub, finish.size), days(finish[finish.size / 2].days))
                Text(stringResource(R.string.ins_fastest), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                finish.take(3).forEach { KV(it.game.title, days(it.days), small = true) }
                if (finish.size > 3) {
                    Text(stringResource(R.string.ins_slowest), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    finish.takeLast(minOf(3, finish.size - 3)).asReversed().forEach { KV(it.game.title, days(it.days), small = true) }
                }
            }
        }
    }
    val months = rememberCalc(all, sessions, log) { Insights.monthly(all, sessions, log, now) } ?: emptyList()
    if (months.isNotEmpty()) Card("📈 " + stringResource(R.string.ins_monthly)) {
        val maxMin = months.maxOf { it.minutes }.coerceAtLeast(1)
        val fmt = remember { java.text.SimpleDateFormat("LLL yy", java.util.Locale.getDefault()) }
        Row(Modifier.padding(bottom = 4.dp)) {
            Text("", modifier = Modifier.width(70.dp))
            Text(stringResource(R.string.ins_col_hours), color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("🏁 " + stringResource(R.string.ins_col_finished), color = Muted, fontSize = 11.sp, modifier = Modifier.width(110.dp))
            Text("⭐ " + stringResource(R.string.ins_col_rating), color = Muted, fontSize = 11.sp, modifier = Modifier.width(110.dp))
        }
        months.forEach { m ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                Text(fmt.format(java.util.Date(m.start)).replaceFirstChar { it.uppercase() }, color = Ink, fontSize = 12.sp, modifier = Modifier.width(70.dp))
                Box(Modifier.weight(1f).height(10.dp).background(Track, RoundedCornerShape(4.dp))) {
                    if (m.minutes > 0) Box(Modifier.fillMaxWidth(m.minutes.toFloat() / maxMin).height(10.dp).background(BarColor, RoundedCornerShape(4.dp)))
                }
                Text(if (m.minutes > 0) formatPlaytime(m.minutes) else "—", color = Muted, fontSize = 12.sp,
                    modifier = Modifier.width(90.dp).padding(start = 8.dp))
                Text(if (m.finished > 0) m.finished.toString() else "—", color = Ink, fontSize = 12.sp, modifier = Modifier.width(110.dp))
                Text(m.avgRating?.let { scale.format(it) + " (${m.rated})" } ?: "—", color = Ink, fontSize = 12.sp, modifier = Modifier.width(110.dp))
            }
        }
    }
}

@Composable
private fun TasteTab(all: List<Game>, sessions: List<com.repisa.app.data.PlaySession>, s: Stats, scale: com.repisa.app.model.RatingScale) {
    val genres = rememberCalc(all) { Insights.ratingByGenre(all) } ?: emptyList()
    val studios = rememberCalc(all) { Insights.ratingByStudio(all) } ?: emptyList()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("⭐ " + stringResource(R.string.ins_genre_rating), Modifier.weight(1.2f)) {
            Text(stringResource(R.string.ins_genre_rating_hint), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
            if (genres.isEmpty()) Text(stringResource(R.string.ins_need_ratings), color = Muted, fontSize = 13.sp)
            ScoreBars(genres.take(10), scale) { L10n.genre(it) }
        }
        Card("🏢 " + stringResource(R.string.ins_studio_rating), Modifier.weight(1f)) {
            if (studios.isEmpty()) Text(stringResource(R.string.ins_need_ratings), color = Muted, fontSize = 13.sp)
            ScoreBars(studios.take(8), scale) { it }
        }
    }
    val gaps = rememberCalc(all) { Insights.criticGaps(all) } ?: emptyList()
    val div = rememberCalc(all, sessions) { Insights.diversity(all, sessions) } ?: Insights.Diversity(0, null, 0f, 0f, 0)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("📰 " + stringResource(R.string.ins_critic), Modifier.weight(1.2f)) {
            if (gaps.isEmpty()) Text(stringResource(R.string.ins_critic_none), color = Muted, fontSize = 13.sp)
            else {
                val avg = Math.round(gaps.map { it.gap }.average()).toInt()
                Text(stringResource(if (avg >= 0) R.string.ins_critic_avg_up else R.string.ins_critic_avg_down, kotlin.math.abs(avg), gaps.size),
                    color = Ink, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
                val more = gaps.filter { it.gap > 0 }.take(3)
                val less = gaps.filter { it.gap < 0 }.takeLast(3).asReversed()
                if (more.isNotEmpty()) Text("👍 " + stringResource(R.string.ins_critic_more), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                more.forEach { GapRow(it, scale) }
                if (less.isNotEmpty()) Text("👎 " + stringResource(R.string.ins_critic_less), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp))
                less.forEach { GapRow(it, scale) }
            }
        }
        Card("🧭 " + stringResource(R.string.ins_diversity), Modifier.weight(1f)) {
            if (div.genres == 0) Text("—", color = Muted)
            else {
                Text(stringResource(when { div.index >= 0.75f -> R.string.ins_div_high; div.index >= 0.5f -> R.string.ins_div_mid; else -> R.string.ins_div_low }),
                    color = Color(0xFFFFD27A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(12.dp).background(Track, RoundedCornerShape(4.dp))) {
                    Box(Modifier.fillMaxWidth(div.index.coerceIn(0.03f, 1f)).height(12.dp).background(BarColor, RoundedCornerShape(4.dp)))
                }
                Text(stringResource(R.string.ins_div_detail, div.genres, div.libraryGenres, div.top?.let { L10n.genre(it) } ?: "—", pct(div.topShare)),
                    color = Muted, fontSize = 12.sp)
            }
        }
    }
    Card(stringResource(R.string.stats_hours_genre)) { Bars(s.hoursByGenre) { formatPlaytime(it) } }
}

@Composable
private fun LibraryTab(vm: LibraryViewModel, all: List<Game>, s: Stats, log: List<com.repisa.app.model.StatusChange>) {
    val snaps by vm.backlogSnapshots.collectAsState()
    val trend = remember(s.backlog, log, snaps) { Insights.backlogTrend(s.backlog, log, snaps) }
    val unplayed = rememberCalc(all) { Insights.unplayed(all) } ?: emptyList()
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card("📉 " + stringResource(R.string.ins_backlog_trend), Modifier.weight(1f)) {
            Text(stringResource(R.string.ins_backlog_hint), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
            val fmt = remember { java.text.SimpleDateFormat("LLL yy", java.util.Locale.getDefault()) }
            val parse = remember { java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US) }
            val max = trend.mapNotNull { it.second }.maxOrNull()?.coerceAtLeast(1) ?: 1
            var prev: Int? = null
            trend.forEach { (k, v) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(runCatching { fmt.format(parse.parse(k)!!) }.getOrDefault(k).replaceFirstChar { it.uppercase() }, color = Ink, fontSize = 12.sp,
                        modifier = Modifier.width(70.dp))
                    Box(Modifier.weight(1f).height(10.dp).background(Track, RoundedCornerShape(4.dp))) {
                        if (v != null && v > 0) Box(Modifier.fillMaxWidth(v.toFloat() / max).height(10.dp).background(BarColor, RoundedCornerShape(4.dp)))
                    }
                    val change = if (v != null && prev != null) v - prev!! else 0
                    Text((v?.toString() ?: "—") + when { change < 0 -> "  ↓${-change}"; change > 0 -> "  ↑$change"; else -> "" },
                        color = when { change < 0 -> Color(0xFFA4E86A); change > 0 -> Color(0xFFFFB4A8); else -> Muted }, fontSize = 12.sp,
                        modifier = Modifier.width(80.dp).padding(start = 8.dp))
                }
                if (v != null) prev = v
            }
        }
        Card("📦 " + stringResource(R.string.ins_unplayed_title), Modifier.weight(1f)) {
            Text(stringResource(R.string.ins_unplayed_text, L10n.games(unplayed.size), if (all.isEmpty()) "—" else pct(unplayed.size.toFloat() / all.size)),
                color = Ink, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
            unplayed.take(12).forEach { g ->
                Text("• " + g.title + (g.paid?.let { "  ·  " + com.repisa.app.sources.Prices.format(it, g.paidCurrency ?: "USD") } ?: ""),
                    color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (unplayed.size > 12) Text(stringResource(R.string.ins_and_more, unplayed.size - 12), color = Muted, fontSize = 12.sp)
        }
    }
    val (cur, sp) = rememberSpending(vm, all)
    Card("💰 " + stringResource(R.string.ins_cost_title)) {
        Text(stringResource(R.string.ins_cost_hint, cur), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
        val fmt = { v: Double -> com.repisa.app.sources.Prices.format(v, cur) }
        if (sp.games.isNotEmpty()) {
            Text(stringResource(R.string.ins_cost_total, fmt(sp.total), formatPlaytime(Math.round(sp.hours * 60).toInt()), sp.perHour?.let(fmt) ?: "—"),
                color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 4.dp)) {
                val played = sp.games.filter { it.hours >= 1 }
                Column(Modifier.weight(1f)) {
                    Text("👍 " + stringResource(R.string.ins_best_value), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    played.take(4).forEach { KV(it.game.title, stringResource(R.string.stat_per_hour, fmt(it.perHour)), small = true) }
                }
                Column(Modifier.weight(1f)) {
                    Text("💸 " + stringResource(R.string.ins_worst_value), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    sp.games.asReversed().take(4).forEach { KV(it.game.title, if (it.hours < 0.1) fmt(it.paid) + " · 0 h"
                        else stringResource(R.string.stat_per_hour, fmt(it.perHour)), small = true) }
                }
            }
        }
        if (sp.skipped > 0) Text(stringResource(R.string.ins_cost_skipped, sp.skipped), color = Muted, fontSize = 11.sp)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(stringResource(R.string.stats_hours_system), Modifier.weight(1f)) { Bars(s.hoursBySystem, labelWidth = 120.dp) { formatPlaytime(it) } }
        Card(stringResource(R.string.stats_by_decade), Modifier.weight(1f)) { Bars(s.gamesByDecade, labelWidth = 120.dp) { L10n.games(it) } }
    }
}

/** Clave y valor en una línea. */
@Composable
private fun KV(key: String, value: String, small: Boolean = false) {
    Row(Modifier.padding(vertical = if (small) 1.dp else 2.dp)) {
        Text(key, color = if (small) Ink else Muted, fontSize = if (small) 12.sp else 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f))
        Text(value, color = if (small) Muted else Ink, fontSize = if (small) 12.sp else 13.sp, fontWeight = if (small) null else FontWeight.Bold,
            maxLines = 1, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun GapRow(g: Insights.CriticGap, scale: com.repisa.app.model.RatingScale) {
    KV(g.game.title, stringResource(R.string.ins_critic_row, scale.format(g.mine), g.critic) + "  " + (if (g.gap > 0) "+" else "") + g.gap, small = true)
}

/** Barras de nota media (0..1) con la nota en la escala elegida, cuántos juegos y si subió o bajó este año. */
@Composable
private fun ScoreBars(rows: List<Insights.Scored>, scale: com.repisa.app.model.RatingScale, label: @Composable (String) -> String) {
    rows.forEach { r ->
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
            Text(label(r.key), color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(130.dp))
            Box(Modifier.weight(1f).height(10.dp).background(Track, RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(r.avg.coerceIn(0.02f, 1f)).height(10.dp).background(BarColor, RoundedCornerShape(4.dp)))
            }
            Text(scale.format(r.avg), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp).padding(start = 8.dp))
            val d = r.delta
            Text("(${r.count})" + when { d == null || kotlin.math.abs(d) < 0.03f -> ""; d > 0 -> " ↑"; else -> " ↓" },
                color = when { d == null || kotlin.math.abs(d) < 0.03f -> Muted; d > 0 -> Color(0xFFA4E86A); else -> Color(0xFFFFB4A8) },
                fontSize = 11.sp, modifier = Modifier.width(44.dp))
        }
    }
}

/**
 * Mapa de actividad del año como el de GitHub: una columna por semana (de lunes a domingo) y un cuadradito por día,
 * más oscuro cuanto más se jugó.
 */
@Composable
private fun Heatmap(a: Insights.Activity) {
    val cal = remember(a.year) { java.util.Calendar.getInstance().apply { clear(); set(a.year, java.util.Calendar.JANUARY, 1) } }
    // Hueco antes del 1 de enero para que las filas sean lunes..domingo.
    val lead = remember(a.year) { (cal.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7 }
    val weeks = (lead + a.minutes.size + 6) / 7
    val levels = listOf(Track, Color(0xFF5C4320), Color(0xFF8A6326), Color(0xFFC38A35), Color(0xFFFFD27A))
    fun level(m: Int) = when { m <= 0 -> 0; m <= 30 -> 1; m <= 90 -> 2; m <= 180 -> 3; else -> 4 }
    val symbols = remember { java.text.DateFormatSymbols.getInstance() }
    val monthStarts = remember(a.year) {
        (0..11).map { m ->
            val c = java.util.Calendar.getInstance().apply { clear(); set(a.year, m, 1) }
            m to (lead + c.get(java.util.Calendar.DAY_OF_YEAR) - 1) / 7
        }
    }
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val labelW = 26.dp
        val cell = ((maxWidth - labelW) / weeks).coerceAtMost(18.dp)
        Column {
            // Meses: con altura de sobra (antes se cortaban por abajo: «May» parecía «MAV», «Ago» «AO») y separados del mapa.
            Box(Modifier.padding(start = labelW, bottom = 4.dp).height(20.dp).fillMaxWidth()) {
                monthStarts.forEach { (m, w) ->
                    Text(symbols.shortMonths[m].replace(".", "").take(3).replaceFirstChar { it.uppercase() }, color = Muted, fontSize = 11.sp,
                        lineHeight = 14.sp, maxLines = 1, softWrap = false,
                        style = androidx.compose.ui.text.TextStyle(platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = true)),
                        modifier = Modifier.padding(start = cell * w))
                }
            }
            Row {
                // Lunes, miércoles y viernes
                Column(Modifier.width(labelW)) {
                    val wd = symbols.shortWeekdays
                    listOf(java.util.Calendar.MONDAY, null, java.util.Calendar.WEDNESDAY, null, java.util.Calendar.FRIDAY, null, null).forEach { d ->
                        Box(Modifier.height(cell), contentAlignment = Alignment.CenterStart) {
                            Text(d?.let { wd[it].replace(".", "").take(3).replaceFirstChar { c -> c.uppercase() } } ?: "", color = Muted, fontSize = 9.sp,
                                lineHeight = 10.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
                androidx.compose.foundation.Canvas(Modifier.width(cell * weeks).height(cell * 7)) {
                    val c = cell.toPx(); val gap = c * 0.18f
                    val r = androidx.compose.ui.geometry.CornerRadius(c * 0.2f)
                    for (i in a.minutes.indices) {
                        val slot = lead + i
                        drawRoundRect(levels[level(a.minutes[i])], topLeft = androidx.compose.ui.geometry.Offset((slot / 7) * c, (slot % 7) * c),
                            size = androidx.compose.ui.geometry.Size(c - gap, c - gap), cornerRadius = r)
                    }
                }
            }
            // Leyenda
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = labelW, top = 4.dp)) {
                Text(stringResource(R.string.ins_less) + " ", color = Muted, fontSize = 10.sp)
                levels.forEach { Box(Modifier.padding(horizontal = 1.dp).size(10.dp).background(it, RoundedCornerShape(2.dp))) }
                Text(" " + stringResource(R.string.ins_more), color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun Tile(value: String, label: String) {
    Column(Modifier.widthIn(min = 150.dp).background(Color(0xE6261A12), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(value, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(label, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun Card(title: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().background(Color(0xE6261A12), RoundedCornerShape(10.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            Text(title, color = Color(0xFFFFD27A), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            action?.invoke()
        }
        content()
    }
}

/** Barras horizontales finas, ordenadas de mayor a menor, con el valor escrito al lado. */
@Composable
private fun Bars(rows: List<Pair<String, Int>>, labelWidth: androidx.compose.ui.unit.Dp = 170.dp, format: (Int) -> String) {
    if (rows.isEmpty()) { Text("—", color = Muted); return }
    val max = rows.maxOf { it.second }.coerceAtLeast(1)
    rows.forEach { (label, v) ->
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
            Text(label, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(labelWidth))
            Box(Modifier.weight(1f).height(12.dp).background(Track, RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(v.toFloat() / max).height(12.dp).background(BarColor, RoundedCornerShape(4.dp)))
            }
            Text(format(v), color = Muted, fontSize = 13.sp, maxLines = 1, modifier = Modifier.width(110.dp).padding(start = 8.dp))
        }
    }
}

/** Cálculos de las estadísticas (sin Compose, para poder probarlos). */
data class Stats(
    val totalMinutes: Int,
    val done: Int,
    val backlog: Int,
    val backlogHours: Float,
    val avgRating: Float?,
    val rated: Int,
    val byStatus: Map<PlayStatus?, Int>,
    val hoursBySystem: List<Pair<String, Int>>,
    val hoursByGenre: List<Pair<String, Int>>,
    val gamesByDecade: List<Pair<String, Int>>,
    val top: List<Game>,
) {
    companion object {
        /** Las 9 categorías mayores y el resto sumado en «Otros». */
        private fun topWithOther(map: Map<String, Int>, other: String): List<Pair<String, Int>> {
            val sorted = map.entries.filter { it.value > 0 }.sortedByDescending { it.value }.map { it.key to it.value }
            if (sorted.size <= 10) return sorted
            return sorted.take(9) + (other to sorted.drop(9).sumOf { it.second })
        }

        fun of(all: List<Game>): Stats {
            val other = L10n.s(R.string.stats_other)
            val rated = all.mapNotNull { it.rating?.overall }
            val backlog = all.filter { it.playStatus == PlayStatus.BACKLOG }
            // Las horas, sin los que dejaste fuera del tiempo jugado (el juego sí cuenta en lo demás).
            val timed = all.filter { !it.excludedFrom(ExcludeFrom.HOURS) }
            return Stats(
                totalMinutes = timed.sumOf { it.totalMinutes },
                done = all.count { it.playStatus == PlayStatus.FINISHED || it.playStatus == PlayStatus.COMPLETED },
                backlog = backlog.size,
                backlogHours = backlog.sumOf { (it.hltbMain ?: 0f).toDouble() }.toFloat(),
                avgRating = rated.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
                rated = rated.size,
                byStatus = all.groupingBy { it.playStatus }.eachCount(),
                hoursBySystem = topWithOther(timed.groupBy { it.console.label }.mapValues { e -> e.value.sumOf { it.totalMinutes } }, other),
                hoursByGenre = topWithOther(timed.flatMap { g -> g.genres.map { L10n.genre(it) to g.totalMinutes } }
                    .groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }, other),
                gamesByDecade = all.mapNotNull { it.releaseYear }.groupingBy { it / 10 * 10 }.eachCount().entries
                    .sortedBy { it.key }.map { L10n.s(R.string.shelf_decade, it.key) to it.value },
                // Sin los de «No aplica» (Counter-Strike, Fortnite...: no se juegan para terminarlos) ni los que dejaste
                // fuera del tiempo jugado.
                top = timed.filter { it.totalMinutes > 0 && it.playStatus != PlayStatus.NOT_APPLICABLE }.sortedByDescending { it.totalMinutes }.take(10),
            )
        }
    }
}

/**
 * Un año contra otro: horas, días jugados, rachas, juegos, terminados, notas, género y juego del año. Se eligen los dos
 * años (por defecto este y el anterior).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun YearsTab(all: List<Game>, sessions: List<com.repisa.app.data.PlaySession>, log: List<com.repisa.app.model.StatusChange>,
                     scale: com.repisa.app.model.RatingScale) {
    val years = remember(all, sessions, log) { Insights.years(all, sessions, log) }
    // Con un solo año no hay con qué comparar (2026 contra 2026).
    if (years.size < 2) {
        Card("📆 " + stringResource(R.string.years_title)) {
            Text(stringResource(R.string.years_need_two, years.firstOrNull() ?: java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)),
                color = Muted, fontSize = 13.sp)
        }
        return
    }
    var a by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(years.first()) }
    var b by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(years.getOrElse(1) { years.first() - 1 }) }
    val ya = rememberCalc(a, all, sessions, log) { Insights.year(a, all, sessions, log) } ?: return
    val yb = rememberCalc(b, all, sessions, log) { Insights.year(b, all, sessions, log) } ?: return
    Card("📆 " + stringResource(R.string.years_title)) {
        Text(stringResource(R.string.years_hint), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            YearPicker(years, a) { a = it }
            Text("vs", color = Muted, modifier = Modifier.align(Alignment.CenterVertically))
            YearPicker(years, b) { b = it }
        }
    }
    val months = remember { java.text.DateFormatSymbols.getInstance().months }
    Card(stringResource(R.string.years_compare, a, b)) {
        Row(Modifier.padding(bottom = 4.dp)) {
            Text("", modifier = Modifier.weight(1f))
            Text(a.toString(), color = Color(0xFFFFD27A), fontWeight = FontWeight.Bold, modifier = Modifier.width(170.dp))
            Text(b.toString(), color = Color(0xFFFFD27A), fontWeight = FontWeight.Bold, modifier = Modifier.width(170.dp))
            Text("±", color = Muted, modifier = Modifier.width(130.dp))
        }
        @Composable fun row(label: String, va: Int, vb: Int, fmt: (Int) -> String = { it.toString() }, lowerIsBetter: Boolean = false) =
            YearRow(label, fmt(va), fmt(vb), (va - vb).let { d -> if (d == 0) null else (if (d > 0) "+" else "−") + fmt(kotlin.math.abs(d)) to ((d > 0) != lowerIsBetter) })
        row(stringResource(R.string.ins_col_hours), ya.minutes, yb.minutes, { formatPlaytime(it) })
        row(stringResource(R.string.years_days), ya.playedDays, yb.playedDays)
        row(stringResource(R.string.years_streak), ya.longestStreak, yb.longestStreak, { days(it) })
        row(stringResource(R.string.years_sessions), ya.sessions, yb.sessions)
        row(stringResource(R.string.ins_avg_session), ya.avgSession, yb.avgSession, { formatPlaytime(it) })
        row(stringResource(R.string.years_games), ya.gamesPlayed, yb.gamesPlayed)
        row(stringResource(R.string.years_started), ya.started, yb.started)
        row(stringResource(R.string.ins_col_finished), ya.finished, yb.finished)
        row(stringResource(R.string.years_abandoned), ya.abandoned, yb.abandoned, lowerIsBetter = true)
        row(stringResource(R.string.years_rated), ya.rated, yb.rated)
        YearRow(stringResource(R.string.ins_col_rating), ya.avgRating?.let { scale.format(it) } ?: "—", yb.avgRating?.let { scale.format(it) } ?: "—", null)
        YearRow(stringResource(R.string.years_top_genre), ya.topGenre?.let { L10n.genre(it) } ?: "—", yb.topGenre?.let { L10n.genre(it) } ?: "—", null)
        YearRow(stringResource(R.string.years_top_game), ya.topGame?.let { "$it (${formatPlaytime(ya.topGameMinutes)})" } ?: "—",
            yb.topGame?.let { "$it (${formatPlaytime(yb.topGameMinutes)})" } ?: "—", null)
        YearRow(stringResource(R.string.years_busiest_month), ya.busiestMonth?.let { months[it].replaceFirstChar { c -> c.uppercase() } } ?: "—",
            yb.busiestMonth?.let { months[it].replaceFirstChar { c -> c.uppercase() } } ?: "—", null)
    }
}

@Composable
private fun YearPicker(years: List<Int>, value: Int, onPick: (Int) -> Unit) {
    var open by remember { androidx.compose.runtime.mutableStateOf(false) }
    Box {
        androidx.compose.material3.OutlinedButton(onClick = { open = true }) { Text("$value ▾", color = Color.White, fontSize = 16.sp) }
        androidx.compose.material3.DropdownMenu(open, { open = false }) {
            years.forEach { y -> androidx.compose.material3.DropdownMenuItem(text = { Text(y.toString()) }, onClick = { open = false; onPick(y) }) }
        }
    }
}

/** Una fila de la comparación: el dato de cada año y la diferencia (verde si es a mejor). */
@Composable
private fun YearRow(label: String, a: String, b: String, diff: Pair<String, Boolean>?) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Text(label, color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(a, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(170.dp))
        Text(b, color = Ink, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(170.dp))
        Text(diff?.first ?: "", color = if (diff?.second == true) Color(0xFFA4E86A) else Color(0xFFFFB4A8), fontSize = 13.sp, maxLines = 1,
            modifier = Modifier.width(130.dp))
    }
}
