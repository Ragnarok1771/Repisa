package com.repisa.app.ui

import android.view.KeyEvent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.formatPlaytime
import com.repisa.app.model.label
import com.repisa.app.model.playStatus

private sealed interface CompactItem {
    val key: String
    class Header(val group: ShelfGroup, override val key: String) : CompactItem
    class Line(val game: Game, val groupKey: String, val first: Boolean, val inContinue: Boolean, override val key: String) : CompactItem
}

/**
 * Lista compacta (Ajustes → Pantalla): la misma biblioteca, con las mismas repisas plegables, pero en filas — una caja
 * pequeña, el nombre, la consola, el estado, la nota, los logros y las horas — para repasar muchos juegos de un vistazo.
 * Con el mando funciona igual que las cajas: A abre, X juega, Y favorito, y mantener pulsado selecciona varios.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CompactList(
    shelves: List<ShelfGroup>,
    collapsed: Set<String>,
    onToggle: (String) -> Unit,
    onFocus: (Game) -> Unit,
    onOpen: (Game) -> Unit,
    onPlay: (Game) -> Unit,
    onFavorite: (Game) -> Unit,
    plaqueExtra: @Composable (ShelfGroup) -> Unit = {},
    onHideContinue: (Game) -> Unit = {},
    scale: com.repisa.app.model.RatingScale = com.repisa.app.model.RatingScale.entries.first(),
    refocus: String? = null,
    onRefocused: () -> Unit = {},
) {
    val items = remember(shelves, collapsed) {
        buildList<CompactItem> {
            shelves.forEachIndexed { gi, group ->
                val alone = shelves.size == 1 && group.title == L10n.s(R.string.shelf_my_collection)
                if (!alone) add(CompactItem.Header(group, "h$gi:${group.title}"))
                if (!alone && group.key in collapsed) return@forEachIndexed
                // «Seguir jugando» en la lista: como mucho 6 filas (en repisas ocupa una sola balda).
                val games = if (group.key == "continue") group.games.take(6) else group.games
                games.forEachIndexed { i, g ->
                    add(CompactItem.Line(g, group.key, i == 0, group.key == "continue", "g$gi:$i:${g.id}"))
                }
            }
        }
    }
    val listState = rememberLazyListState()
    // Primera fila de cada repisa: desde la placa, abajo lleva a ella.
    val firstRow = remember { mutableStateMapOf<String, FocusRequester>() }
    // Al cerrar una ficha, el foco vuelve a la fila de ese juego (la misma desde la que se abrió si sale dos veces).
    var openedInContinue by remember { mutableStateOf(false) }
    var refocusKey by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(refocus, items) {
        val id = refocus ?: run { refocusKey = null; return@LaunchedEffect }
        fun has(it: CompactItem) = it is CompactItem.Line && (it.game.id == id || id in it.game.copyIds)
        val idx = items.indexOfFirst { has(it) && (it as CompactItem.Line).inContinue == openedInContinue }.takeIf { it >= 0 }
            ?: items.indexOfFirst { has(it) }
        if (idx < 0) { refocusKey = null; onRefocused(); return@LaunchedEffect }
        refocusKey = items[idx].key
        if (listState.layoutInfo.visibleItemsInfo.none { it.index == idx }) listState.scrollToItem(idx)
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(end = 40.dp, bottom = 24.dp)) {
            items(items, key = { it.key }, contentType = { if (it is CompactItem.Header) 0 else 1 }) { item ->
                when (item) {
                    is CompactItem.Header -> GroupPlaque(item.group, item.group.key in collapsed, { plaqueExtra(item.group) },
                        downTo = if (item.group.key in collapsed) null else firstRow.getOrPut(item.group.key) { FocusRequester() }) { onToggle(item.group.key) }
                    is CompactItem.Line -> CompactRow(
                        item.game, scale, onFocus, { g -> openedInContinue = item.inContinue; onOpen(g) }, onPlay, onFavorite,
                        firstFocus = if (item.first) firstRow.getOrPut(item.groupKey) { FocusRequester() } else null,
                        onHideContinue = if (item.inContinue) onHideContinue else null,
                        refocus = item.key == refocusKey && refocus != null, onRefocused = onRefocused,
                    )
                }
            }
        }
        FastScrollbar(listState, Modifier.align(Alignment.CenterEnd)) { index ->
            items.subList(0, (index + 1).coerceIn(1, items.size)).lastOrNull { it is CompactItem.Header }
                ?.let { (it as CompactItem.Header).group.title }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactRow(
    g: Game,
    scale: com.repisa.app.model.RatingScale,
    onFocus: (Game) -> Unit,
    onOpen: (Game) -> Unit,
    onPlay: (Game) -> Unit,
    onFavorite: (Game) -> Unit,
    firstFocus: FocusRequester?,
    onHideContinue: ((Game) -> Unit)?,
    refocus: Boolean = false,
    onRefocused: () -> Unit = {},
) {
    val sel = LocalSelection.current
    val back = remember(refocus) { if (refocus) FocusRequester() else null }
    if (back != null) androidx.compose.runtime.LaunchedEffect(back) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { back.requestFocus() }
        onRefocused()
    }
    var focused by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val selected = sel.active && g.id in sel.ids
    val shape = RoundedCornerShape(8.dp)
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 28.dp, top = 4.dp)
                .then(if (firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier)
                .then(if (back != null) Modifier.focusRequester(back) else Modifier)
                .onFocusChanged { f ->
                    if (f.isFocused) onFocus(g) else if (focused) LocalBlur?.invoke(g)
                    focused = f.isFocused
                }
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyUp) return@onKeyEvent false
                    when (e.key.nativeKeyCode) {
                        KeyEvent.KEYCODE_BUTTON_A -> { if (sel.active) sel.toggle(g) else onOpen(g); true }
                        KeyEvent.KEYCODE_BUTTON_X -> { if (!sel.active) onPlay(g); true }
                        KeyEvent.KEYCODE_BUTTON_Y -> { if (sel.active) sel.toggle(g) else onFavorite(g); true }
                        else -> false
                    }
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null,
                    onLongClick = {
                        when {
                            g.isWish -> Unit
                            sel.active -> sel.toggle(g)
                            onHideContinue != null -> menu = true
                            else -> sel.start(g)
                        }
                    },
                ) { onFocus(g); if (sel.active) sel.toggle(g) else onOpen(g) }
                .background(
                    when {
                        selected -> Color(0x55FFD27A)
                        focused -> Color(0x40FFFFFF)
                        else -> Color(0x26000000)
                    }, shape,
                )
                .border(if (focused) 2.dp else 0.dp, if (focused) Color.White else Color.Transparent, shape)
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // La caja en pequeño (con su carátula, o la de título si no hay), de ancho fijo para que todo quede alineado.
            Box(Modifier.width(44.dp), contentAlignment = Alignment.Center) {
                GameBox(g, 36.dp, showStatus = false)
            }
            Spacer(Modifier.width(12.dp))
            // Nombre y datos en una sola línea (el nombre en blanco; consola, año, género y estudio más apagados).
            val meta = listOfNotNull(g.console.label, g.releaseYear?.toString(), g.genres.firstOrNull()?.let { L10n.genre(it) }, g.developer)
                .joinToString(" · ")
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    withStyle(androidx.compose.ui.text.SpanStyle(
                        color = if (g.gone) Color(0xFF9C8A70) else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                    )) { append((if (g.favorite) "★ " else "") + g.title) }
                    withStyle(androidx.compose.ui.text.SpanStyle(color = Color(0xFF9C8A70), fontSize = 12.sp)) { append("   $meta") }
                },
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            when {
                // Lista de deseos: su precio.
                g.isWish -> Cell(260.dp) {
                    LocalPriceTags.current[g.id]?.let { w ->
                        Text(
                            (if (w.discountPct > 0) "−${w.discountPct}%  " else "") + (w.price ?: stringResource(R.string.wish_no_price)),
                            color = if (w.discountPct > 0) Color(0xFFBEEE62) else Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                }
                else -> {
                    // Estado
                    Cell(150.dp) {
                        g.playStatus?.let { st ->
                            Text("${st.icon} ${st.label}", color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.background(Color(st.color).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 1.dp))
                        }
                    }
                    // Mi nota
                    Cell(70.dp) {
                        g.rating?.let { Text("★ " + scale.format(it.overall), color = Color(0xFFFFD27A), fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    }
                    // Logros
                    Cell(100.dp) {
                        val total = g.achTotal
                        if (total != null && total > 0) Text(
                            (if (g.id in LocalPlatinums.current) "💎 " else "🏆 ") + "${g.achUnlocked ?: 0}/$total",
                            color = Color(0xFFE8D5B5), fontSize = 12.sp, maxLines = 1,
                        )
                    }
                    // Horas
                    Cell(90.dp) {
                        if (g.totalMinutes > 0) Text(formatPlaytime(g.totalMinutes), color = Color(0xFFE8D5B5), fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
        }
        if (onHideContinue != null) DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text("✕ " + stringResource(R.string.continue_remove)) }, onClick = { menu = false; onHideContinue(g) })
            DropdownMenuItem(text = { Text("☑ " + stringResource(R.string.select_several)) }, onClick = { menu = false; sel.start(g) })
        }
    }
}

@Composable
private fun Cell(width: androidx.compose.ui.unit.Dp, content: @Composable () -> Unit) {
    Box(Modifier.width(width).height(26.dp).padding(start = 8.dp), contentAlignment = Alignment.CenterEnd) { content() }
}
