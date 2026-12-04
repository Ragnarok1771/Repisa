package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repisa.app.R

/**
 * Si lo último que se usó fue el mando (true) o la pantalla táctil (false). Lo pone RepisaActivity con cada botón o
 * toque; tocar un campo de texto también lo pone en táctil (los toques dentro de una ventana flotante no pasan por la
 * actividad).
 */
object PadInput {
    var pad by mutableStateOf(false)
}

/** Lo que se está escribiendo con el teclado del mando. */
class PadRequest(
    val initial: String,
    val numeric: Boolean,
    val secret: Boolean,
    val onChange: (String) -> Unit,
    val onDone: (() -> Unit)?,
)

/** El teclado del mando abierto (o null). Lo dibuja [PadKeyboardHost]. */
object PadKeyboard {
    var request by mutableStateOf<PadRequest?>(null)
}

/**
 * Teclado para escribir con el mando en un campo de texto, como el de las consolas. Con el mando, al llegar al campo
 * no sale el teclado del sistema; se abre este pulsando A (o solo, si [autoOpen], como la búsqueda). Con la pantalla
 * táctil todo sigue como siempre.
 */
fun Modifier.padKeyboard(
    value: String, onValueChange: (String) -> Unit, numeric: Boolean = false, secret: Boolean = false,
    autoOpen: Boolean = false, onDone: (() -> Unit)? = null,
): Modifier = composed {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val currentValue by rememberUpdatedState(value)
    val currentChange by rememberUpdatedState(onValueChange)
    val currentDone by rememberUpdatedState(onDone)
    var focused by remember { mutableStateOf(false) }
    // Si el foco llegó con el mando (el campo era de solo lectura y no pidió el teclado del sistema).
    var focusedInPad by remember { mutableStateOf(false) }
    fun open() {
        keyboard?.hide()
        PadKeyboard.request = PadRequest(currentValue, numeric, secret, { currentChange(it) }, currentDone)
    }
    // Por si acaso: con el mando, el teclado del sistema nunca se queda abierto en un campo con el foco.
    LaunchedEffect(focused, PadInput.pad) {
        if (focused && PadInput.pad) { keyboard?.hide(); kotlinx.coroutines.delay(150); keyboard?.hide() }
    }
    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    if (e.type == PointerEventType.Press) {
                        // Se tocó un campo al que se llegó con el mando (de solo lectura): se le quita el foco para que,
                        // al soltar el dedo, lo vuelva a tomar ya editable y salga el teclado del sistema.
                        if (focused && focusedInPad) { focusedInPad = false; focusManager.clearFocus() }
                        PadInput.pad = false
                    }
                }
            }
        }
        .onFocusChanged { f ->
            if (f.isFocused && !focused) {
                focusedInPad = PadInput.pad
                if (autoOpen && PadInput.pad) open()
            }
            focused = f.isFocused
        }
        .onPreviewKeyEvent { e ->
            if (!focused || !PadInput.pad) return@onPreviewKeyEvent false
            when (e.key) {
                // A: el teclado de Repisa.
                Key.ButtonA, Key.DirectionCenter, Key.Enter -> { if (e.type == KeyEventType.KeyUp) open(); true }
                // Las flechas siempre sacan del campo (nunca se queda uno atrapado dentro moviendo el cursor).
                Key.DirectionUp -> { if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Up); true }
                Key.DirectionDown -> { if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down); true }
                Key.DirectionLeft -> { if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Left); true }
                Key.DirectionRight -> { if (e.type == KeyEventType.KeyDown) focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right); true }
                else -> false
            }
        }
}

/**
 * Con el mando, los campos de texto son de solo lectura: así al llegar a ellos no se abre nunca el teclado del sistema
 * (que se queda con los botones y no deja salir); se escribe con el teclado de Repisa (A). Al tocar la pantalla vuelven a
 * ser normales.
 */
val padReadOnly: Boolean get() = PadInput.pad

/** Un campo de texto normal que además se puede escribir con el teclado del mando. */
@Composable
fun PadOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isError: Boolean = false,
    prefix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    keyboardActions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
) {
    val numeric = keyboardOptions.keyboardType == KeyboardType.Number || keyboardOptions.keyboardType == KeyboardType.Decimal
    androidx.compose.material3.OutlinedTextField(
        value, onValueChange,
        modifier.padKeyboard(value, onValueChange, numeric = numeric, secret = visualTransformation is PasswordVisualTransformation),
        enabled = enabled, readOnly = padReadOnly, label = label, placeholder = placeholder, singleLine = singleLine, maxLines = maxLines,
        isError = isError, prefix = prefix, supportingText = supportingText,
        visualTransformation = visualTransformation, keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
    )
}

// ---------------------------------------------------------------------------- Teclas

private sealed class PadKey(val weight: Float) {
    class Ch(val c: String, w: Float = 1f) : PadKey(w)
    object Back : PadKey(1.5f)
    object Shift : PadKey(1.5f)
    object Layer : PadKey(1.5f)
    object Left : PadKey(1f)
    object Right : PadKey(1f)
    object Space : PadKey(4f)
    object Cancel : PadKey(1.5f)
    object Done : PadKey(2f)
}

private fun row(chars: String) = chars.split(' ').map { PadKey.Ch(it) }

private val LETTERS = listOf(
    row("1 2 3 4 5 6 7 8 9 0") + PadKey.Back,
    row("q w e r t y u i o p"),
    row("a s d f g h j k l ñ"),
    listOf(PadKey.Shift) + row("z x c v b n m , . -"),
    listOf(PadKey.Layer, PadKey.Left, PadKey.Right, PadKey.Space, PadKey.Cancel, PadKey.Done),
)

private val SYMBOLS = listOf(
    row("1 2 3 4 5 6 7 8 9 0") + PadKey.Back,
    row("á é í ó ú ü ç à è ò"),
    row("¿ ? ¡ ! ' \" ( ) : ;"),
    listOf(PadKey.Shift) + row("@ # & + * _ / % $ €"),
    listOf(PadKey.Layer, PadKey.Left, PadKey.Right, PadKey.Space, PadKey.Cancel, PadKey.Done),
)

private val NUMBERS = listOf(
    row("1 2 3") + PadKey.Back,
    row("4 5 6 ,"),
    row("7 8 9 ."),
    listOf(PadKey.Cancel, PadKey.Ch("0"), PadKey.Done),
)

/** Centro de la tecla [i] de una fila, de 0 a 1 (para subir y bajar a la tecla que queda encima o debajo). */
private fun center(r: List<PadKey>, i: Int): Float {
    val total = r.sumOf { it.weight.toDouble() }.toFloat()
    return (r.take(i).sumOf { it.weight.toDouble() }.toFloat() + r[i].weight / 2) / total
}

private fun nearest(r: List<PadKey>, x: Float) = r.indices.minBy { kotlin.math.abs(center(r, it) - x) }

/** Dibuja el teclado del mando cuando algún campo lo pide (encima de todo, también de las ventanas flotantes). */
@Composable
fun PadKeyboardHost() {
    val r = PadKeyboard.request ?: return
    androidx.compose.runtime.key(r) { PadKeyboardDialog(r) { PadKeyboard.request = null } }
}

@Composable
private fun PadKeyboardDialog(req: PadRequest, onClose: () -> Unit) {
    var text by remember { mutableStateOf(req.initial) }
    var cursor by remember { mutableIntStateOf(req.initial.length) }
    var symbols by remember { mutableStateOf(false) }
    var shift by remember { mutableStateOf(false) }
    val rows = if (req.numeric) NUMBERS else if (symbols) SYMBOLS else LETTERS
    var rowI by remember { mutableIntStateOf(1) }
    var colI by remember { mutableIntStateOf(0) }
    val focus = remember { FocusRequester() }
    fun set(t: String, c: Int) { text = t; cursor = c.coerceIn(0, t.length); req.onChange(t) }
    fun type(s: String) {
        val v = if (shift) s.uppercase() else s
        set(text.substring(0, cursor) + v + text.substring(cursor), cursor + v.length)
        shift = false
    }
    fun back() { if (cursor > 0) set(text.removeRange(cursor - 1, cursor), cursor - 1) }
    fun done() { onClose(); req.onDone?.invoke() }
    fun cancel() { req.onChange(req.initial); onClose() }
    fun press(k: PadKey) = when (k) {
        is PadKey.Ch -> type(k.c)
        PadKey.Back -> back()
        PadKey.Shift -> shift = !shift
        PadKey.Layer -> { symbols = !symbols; rowI = rowI.coerceAtMost(rows.lastIndex) }
        PadKey.Left -> cursor = (cursor - 1).coerceAtLeast(0)
        PadKey.Right -> cursor = (cursor + 1).coerceAtMost(text.length)
        PadKey.Space -> type(" ")
        PadKey.Cancel -> cancel()
        PadKey.Done -> done()
    }
    fun move(dr: Int, dc: Int) {
        val rows = if (req.numeric) NUMBERS else if (symbols) SYMBOLS else LETTERS
        val r0 = rowI.coerceIn(0, rows.lastIndex)
        val c0 = colI.coerceIn(0, rows[r0].lastIndex)
        if (dr != 0) {
            val r1 = (r0 + dr + rows.size) % rows.size
            rowI = r1; colI = nearest(rows[r1], center(rows[r0], c0))
        } else colI = (c0 + dc + rows[r0].size) % rows[r0].size
    }
    Dialog(onDismissRequest = { cancel() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // Abajo de la pantalla y sin oscurecer mucho: así se ve lo que se va buscando.
        val view = androidx.compose.ui.platform.LocalView.current
        LaunchedEffect(Unit) {
            (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
                w.setGravity(android.view.Gravity.BOTTOM); w.setDimAmount(0.35f)
            }
            focus.requestFocus()
        }
        val r = rowI.coerceIn(0, rows.lastIndex)
        val c = colI.coerceIn(0, rows[r].lastIndex)
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp).widthIn(max = if (req.numeric) 380.dp else 820.dp).fillMaxWidth()
                .background(Color(0xF22A211B), RoundedCornerShape(18.dp)).border(1.dp, Color(0x55FFD27A), RoundedCornerShape(18.dp))
                .padding(10.dp)
                .focusRequester(focus).focusable()
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onKeyEvent e.key in setOf(Key.ButtonA, Key.ButtonB, Key.ButtonX, Key.ButtonY,
                        Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight, Key.DirectionCenter, Key.Enter,
                        Key.ButtonL1, Key.ButtonR1, Key.ButtonStart, Key.ButtonSelect, Key.Back, Key.Escape)
                    when (e.key) {
                        Key.DirectionUp -> move(-1, 0)
                        Key.DirectionDown -> move(1, 0)
                        Key.DirectionLeft -> move(0, -1)
                        Key.DirectionRight -> move(0, 1)
                        // La tecla elegida ahora mismo (no la de la última vez que se dibujó: con pulsaciones rápidas
                        // A escribía la tecla de antes de moverse).
                        Key.ButtonA, Key.DirectionCenter, Key.Enter -> {
                            val cur = if (req.numeric) NUMBERS else if (symbols) SYMBOLS else LETTERS
                            val rr = rowI.coerceIn(0, cur.lastIndex)
                            press(cur[rr][colI.coerceIn(0, cur[rr].lastIndex)])
                        }
                        // B borra; con el texto vacío, cierra sin cambiar nada.
                        Key.ButtonB, Key.Back, Key.Escape -> if (text.isEmpty() || cursor == 0) cancel() else back()
                        Key.ButtonX -> type(" ")
                        Key.ButtonY -> shift = !shift
                        Key.ButtonL1 -> press(PadKey.Left)
                        Key.ButtonR1 -> press(PadKey.Right)
                        Key.ButtonStart -> done()
                        Key.ButtonSelect -> if (!req.numeric) press(PadKey.Layer)
                        else -> return@onKeyEvent false
                    }
                    true
                },
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Lo escrito, con el cursor.
            val shown = if (req.secret) "•".repeat(text.length) else text
            Text(shown.substring(0, cursor.coerceAtMost(shown.length)) + "▏" + shown.substring(cursor.coerceAtMost(shown.length)),
                color = Color.White, fontSize = 17.sp, maxLines = 1,
                modifier = Modifier.fillMaxWidth().background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 5.dp))
            rows.forEachIndexed { ri, keys ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    keys.forEachIndexed { ki, k ->
                        val sel = ri == r && ki == c
                        val label = when (k) {
                            is PadKey.Ch -> if (shift) k.c.uppercase() else k.c
                            PadKey.Back -> "⌫"
                            PadKey.Shift -> if (shift) "⇧ ABC" else "⇧ abc"
                            PadKey.Layer -> if (symbols) "abc" else "áé#"
                            PadKey.Left -> "◀"
                            PadKey.Right -> "▶"
                            PadKey.Space -> stringResource(R.string.pad_space)
                            PadKey.Cancel -> "✕"
                            PadKey.Done -> "✓ " + stringResource(R.string.pad_done)
                        }
                        val accent = k == PadKey.Done || (k == PadKey.Shift && shift)
                        Box(
                            Modifier.weight(k.weight).height(36.dp)
                                .background(when { sel -> Color(0xFFFFD27A); accent -> Color(0xFF5C4320); else -> Color(0x22FFFFFF) }, RoundedCornerShape(8.dp))
                                .border(if (sel) 2.dp else 0.dp, if (sel) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable { rowI = ri; colI = ki; press(k) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, color = if (sel) Color(0xFF2A1A0A) else Color.White, fontSize = if (k is PadKey.Ch) 18.sp else 14.sp,
                                fontWeight = if (sel) FontWeight.Bold else null, maxLines = 1)
                        }
                    }
                }
            }
            Text(stringResource(if (req.numeric) R.string.pad_legend_numeric else R.string.pad_legend), color = Color(0xFFBFA98A), fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
