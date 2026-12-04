package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.SmartRule

private val Muted = Color(0xFFBFA98A)
private val Gold = Color(0xFFFFD27A)

/**
 * Crear o editar una colección inteligente: nombre y reglas (género, estado, marca, duración, Metacritic y tiempo sin
 * jugar). Abajo se ve al momento cuántos juegos entran y los primeros; los juegos entran y salen solos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartCollectionDialog(initial: GameCollection?, games: List<Game>, onDismiss: () -> Unit, onSave: (String, SmartRule) -> Unit) {
    val start = initial?.rule ?: SmartRule()
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var genres by remember { mutableStateOf(start.genres.toSet()) }
    var statuses by remember { mutableStateOf(start.statuses.toSet()) }
    var makers by remember { mutableStateOf(start.makers.toSet()) }
    // Deslizadores: posición en la lista de pasos; la última = «sin límite» / 0 = «sin mínimo».
    val hourSteps = SmartRule.HOURS_STEPS
    var hoursPos by remember { mutableFloatStateOf((start.maxHours?.let { hourSteps.indexOf(it) }?.takeIf { it >= 0 } ?: hourSteps.size).toFloat()) }
    var meta by remember { mutableFloatStateOf((start.minMetacritic ?: 0).toFloat()) }
    var idle by remember { mutableStateOf(start.idleMonths) }

    // Géneros: todos los que conoce Repisa más los que hayas creado tú (en «Editar datos»), primero los que tienes;
    // plataformas: todas las marcas, primero las de tus juegos. Siempre también las que ya tenía la regla.
    val genreOptions = remember(games) {
        val mine = games.flatMap { it.genres }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
        (mine + com.repisa.app.model.Genres.known.sortedBy { L10n.genre(it).lowercase() } + start.genres).distinct()
    }
    val makerOptions = remember(games) {
        val mine = games.groupingBy { it.console.maker }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
        (mine + com.repisa.app.model.Consoles.all.map { it.maker }.filter { it != "—" }.sorted() + start.makers).distinct()
    }
    val inLibraryGenres = remember(games) { games.flatMap { it.genres }.toSet() }
    val inLibraryMakers = remember(games) { games.map { it.console.maker }.toSet() }

    val rule = SmartRule(
        genres = genres.toList(), statuses = PlayStatus.entries.filter { it.name in statuses }.map { it.name }, makers = makers.toList(),
        maxHours = hourSteps.getOrNull(hoursPos.toInt()), minMetacritic = meta.toInt().takeIf { it > 0 }, idleMonths = idle,
    )
    val inside = remember(rule, games) { games.filter(rule.matcher()).sortedBy { it.sortKey } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Flotante y centrada, con aire arriba y abajo (en la Thor la pantalla mide 540 de alto).
        val maxH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp - 40).coerceAtLeast(320).dp
        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF2A211B),
            modifier = Modifier.widthIn(max = 900.dp).fillMaxWidth(0.95f).heightIn(max = maxH)) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("✨ " + stringResource(if (initial == null) R.string.smart_new else R.string.smart_edit), color = Gold,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                fun <T> toggle(set: Set<T>, v: T) = if (v in set) set - v else set + v
                @Composable fun Chips(title: String, any: Boolean, onAny: () -> Unit, content: @Composable () -> Unit) {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        FilterChip(any, onAny, { Text(stringResource(R.string.smart_any)) })
                        content()
                    }
                }
                // Dos columnas (la pantalla de la Thor es ancha y baja): a la izquierda qué juegos, a la derecha cuánto.
                Row(Modifier.weight(1f, fill = false).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Column(Modifier.weight(1.25f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PadOutlinedTextField(name, { name = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.smart_name)) },
                            placeholder = { Text(stringResource(R.string.smart_name_hint)) })
                        Chips(stringResource(R.string.smart_statuses), statuses.isEmpty(), { statuses = emptySet() }) {
                            PlayStatus.entries.forEach { st ->
                                FilterChip(st.name in statuses, { statuses = toggle(statuses, st.name) }, { Text("${st.icon} ${st.label}") })
                            }
                        }
                        // Género y plataforma: desplegables (son listas largas; así no ocupan media ventana).
                        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                MultiDropdown(stringResource(R.string.smart_genres), genreOptions, genres, { L10n.genre(it) },
                                    mark = { it in inLibraryGenres }) { genres = it }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                MultiDropdown(stringResource(R.string.smart_makers), makerOptions, makers, { it },
                                    mark = { it in inLibraryMakers }) { makers = it }
                            }
                        }
                        Text(stringResource(R.string.smart_rules_hint), color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val hoursLabel = hourSteps.getOrNull(hoursPos.toInt())?.let { stringResource(R.string.smart_hours_max, it) }
                            ?: stringResource(R.string.smart_no_limit)
                        Text(stringResource(R.string.smart_duration), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(hoursLabel, color = Gold)
                        Slider(hoursPos, { hoursPos = it }, valueRange = 0f..hourSteps.size.toFloat(), steps = hourSteps.size - 1,
                            modifier = Modifier.sliderDpad(
                                { hoursPos = (hoursPos - 1).coerceAtLeast(0f) }, { hoursPos = (hoursPos + 1).coerceAtMost(hourSteps.size.toFloat()) }))
                        val metaLabel = meta.toInt().takeIf { it > 0 }?.let { stringResource(R.string.smart_meta_min, it) }
                            ?: stringResource(R.string.smart_no_min)
                        Text(stringResource(R.string.smart_meta), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(metaLabel, color = Gold)
                        Slider(meta, { meta = (it / 5).toInt() * 5f }, valueRange = 0f..100f, steps = 19,
                            modifier = Modifier.sliderDpad(
                                { meta = (meta - 5).coerceAtLeast(0f) }, { meta = (meta + 5).coerceAtMost(100f) }))
                        // Sin jugarlo: deslizador como los otros dos (los botones se cortaban en la pantalla de la Thor).
                        val idleSteps = listOf<Int?>(null) + SmartRule.IDLE_STEPS
                        val idlePos = idleSteps.indexOf(idle).coerceAtLeast(0)
                        Text(stringResource(R.string.smart_idle), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(idle?.let { stringResource(R.string.smart_idle_months, it) } ?: stringResource(R.string.smart_any), color = Gold)
                        Slider(idlePos.toFloat(), { idle = idleSteps[it.toInt().coerceIn(0, idleSteps.lastIndex)] },
                            valueRange = 0f..idleSteps.lastIndex.toFloat(), steps = idleSteps.size - 2,
                            modifier = Modifier.sliderDpad(
                                { idle = idleSteps[(idlePos - 1).coerceAtLeast(0)] }, { idle = idleSteps[(idlePos + 1).coerceAtMost(idleSteps.lastIndex)] }))
                    }
                }
                // Vista previa en una sola línea: cuántos entran ahora y los primeros.
                Row(Modifier.fillMaxWidth().padding(top = 6.dp).background(Color(0x33000000), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.smart_preview, L10n.games(inside.size)), color = Gold, fontWeight = FontWeight.SemiBold)
                    if (inside.isNotEmpty()) Text("   " + inside.take(6).joinToString(" · ") { it.title } + if (inside.size > 6) " …" else "",
                        color = Muted, fontSize = 12.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    Button(onClick = { onSave(name, rule) }, enabled = name.isNotBlank() && !rule.isEmpty) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}

/** «Rol · Jugando, Pausado · ≤ 20 h · Metacritic ≥ 85» para enseñar las reglas de una colección. */
@Composable
fun smartSummary(rule: SmartRule): String {
    val parts = buildList {
        if (rule.genres.isNotEmpty()) add(rule.genres.joinToString(", ") { L10n.genre(it) })
        if (rule.statuses.isNotEmpty()) add(rule.statuses.mapNotNull { PlayStatus.of(it)?.label }.joinToString(", "))
        if (rule.makers.isNotEmpty()) add(rule.makers.joinToString(", "))
        rule.maxHours?.let { add(stringResource(R.string.smart_hours_max, it)) }
        rule.minMetacritic?.let { add("Metacritic " + stringResource(R.string.smart_meta_min, it)) }
        rule.idleMonths?.let { add(stringResource(R.string.smart_idle_short, it)) }
    }
    return parts.joinToString("  ·  ")
}

/**
 * Botón desplegable con casillas: «Género: Cualquiera ▾» o «Género: Rol (RPG), Estrategia ▾». Se marcan varias sin que se
 * cierre; «Cualquiera» las quita todas. [mark]: las que hay en tu biblioteca llevan un punto dorado.
 */
@Composable
private fun <T> MultiDropdown(title: String, options: List<T>, chosen: Set<T>, label: @Composable (T) -> String,
                              mark: (T) -> Boolean, onChange: (Set<T>) -> Unit) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        val shown = if (chosen.isEmpty()) stringResource(R.string.smart_any) else options.filter { it in chosen }.map { label(it) }.joinToString(", ")
        // El nombre dentro del propio botón («Género: Cualquiera ▾»): ocupa una línea menos.
        androidx.compose.material3.OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
            Text("$title: ", color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(shown, color = if (chosen.isEmpty()) Muted else Gold, maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(" ▾", color = Gold)
        }
        androidx.compose.material3.DropdownMenu(open, { open = false }, modifier = Modifier.heightIn(max = 360.dp).widthIn(min = 280.dp)) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(stringResource(R.string.smart_any), fontWeight = FontWeight.SemiBold) },
                leadingIcon = { androidx.compose.material3.RadioButton(chosen.isEmpty(), onClick = null) },
                onClick = { onChange(emptySet()) })
            options.forEach { o ->
                val on = o in chosen
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(label(o) + if (mark(o)) "  •" else "", color = if (mark(o)) Color.White else Muted) },
                    leadingIcon = { androidx.compose.material3.Checkbox(on, onCheckedChange = null) },
                    onClick = { onChange(if (on) chosen - o else chosen + o) })
            }
        }
    }
}
