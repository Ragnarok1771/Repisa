package com.repisa.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.data.Recaps
import com.repisa.app.i18n.L10n
import kotlin.math.roundToInt

/** Filtro de los recuerdos (Ajustes → Pantalla). */
enum class RecapFilter(val key: String, val labelRes: Int) {
    BW("bw", R.string.recap_filter_bw), SEPIA("sepia", R.string.recap_filter_sepia),
    VINTAGE("vintage", R.string.recap_filter_vintage), COLOR("color", R.string.recap_filter_color);

    companion object { fun of(key: String?) = entries.firstOrNull { it.key == key } ?: BW }
}

/** Duraciones del recuerdo (ms): unos 10-12 s en total, a la par de la animación de insertar el juego y su carga. */
internal object RecapTiming {
    const val INTRO = 1100L      // «La última vez en…» y el nombre del juego
    const val SHOT = 2200L       // cada foto (sin contar el fundido)
    const val FADE = 800L        // fundido de una foto a la siguiente
    const val COLOR = 900L       // la última recupera el color
    const val HOLD = 300L
    const val OUT = 700L         // y se funde en el panel de la partida
    const val SKIP = 400L        // al tocar para saltar
    fun total(n: Int) = INTRO + n * SHOT + COLOR + HOLD + OUT
}

/**
 * El recuerdo que se está enseñando, compartido por las dos pantallas de abajo: empieza al pulsar Jugar (en el panel
 * de Repisa, a la vez que arriba el juego entra en la consola) y sigue sin cortes en el panel de la partida cuando este
 * aparece, porque los dos lo dibujan según el mismo reloj ([Show.start]).
 */
object RecapPlayer {
    class Show(val recap: Recaps.Loaded, val start: Long, val filter: RecapFilter) {
        /** Cuándo se tocó para saltarlo (ms desde [start]; −1 = no): las dos pantallas se funden a la vez. */
        var skippedAt by androidx.compose.runtime.mutableLongStateOf(-1L)
    }

    var current by androidx.compose.runtime.mutableStateOf<Show?>(null)
        private set

    fun show(recap: Recaps.Loaded, filter: RecapFilter) { current = Show(recap, android.os.SystemClock.uptimeMillis(), filter) }

    /** Terminado o saltado (lo llama cualquiera de las dos pantallas; la otra deja de dibujarlo). */
    fun finish(s: Show) {
        if (current !== s) return
        current = null
        // Las fotos se sueltan al momento (no se quedan esperando a que Android limpie la memoria en plena partida),
        // un instante después de que las dos pantallas dejen de dibujarlas.
        val bitmaps = s.recap.shots.map { it.first }
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ bitmaps.forEach { b -> if (!b.isRecycled) b.recycle() } }, 1500)
    }

    /** Saltado al tocar. */
    fun skip(s: Show) { if (s.skippedAt < 0) s.skippedAt = android.os.SystemClock.uptimeMillis() - s.start }
}

/**
 * «La última vez en…»: los recuerdos de la partida anterior en la pantalla de abajo, como al cargar una partida de
 * Pokémon Rojo Fuego. Las fotos se funden una en otra con un movimiento lento de cámara (se acercan o se alejan y se
 * desplazan), con el filtro elegido, viñeta, un poco de grano y la fecha y la hora estampadas en naranja como en una
 * cámara antigua; el nombre del juego arriba, a todo el ancho. La última recupera el color y todo se funde en el panel.
 * Tocar la pantalla lo salta.
 *
 * Todo se dibuja en un solo lienzo y solo se repinta (no se recompone) en cada fotograma: es ligero.
 */
@Composable
fun RecapOverlay(show: RecapPlayer.Show, onDone: () -> Unit) {
    val recap = show.recap
    val filter = show.filter
    val images = remember(recap) { recap.shots.map { it.first.asImageBitmap() } }
    val times = remember(recap) { recap.shots.map { it.second } }
    val measurer = rememberTextMeasurer()
    val clock = remember { mutableLongStateOf(android.os.SystemClock.uptimeMillis() - show.start) }
    val done by rememberUpdatedState(onDone)
    val total = RecapTiming.total(images.size)
    val grain = remember { grainTile() }
    val intro = remember { L10n.s(R.string.recap_intro) }
    val stampFmt = remember { java.text.SimpleDateFormat("''yy MM dd   HH:mm", java.util.Locale.ROOT) }
    val stamps = remember(times) { times.map { stampFmt.format(java.util.Date(it)) } }

    LaunchedEffect(show) {
        while (true) {
            withFrameMillis { }
            val now = android.os.SystemClock.uptimeMillis() - show.start
            clock.longValue = now
            val skip = show.skippedAt
            val end = if (skip >= 0) skip + RecapTiming.SKIP else total
            if (now >= end) { done(); break }
        }
    }

    Canvas(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
        RecapPlayer.skip(show)
    }) {
        // Ya terminado en la otra pantalla y sus fotos soltadas: no se dibuja nada (dibujar una soltada cerraría Repisa).
        if (recap.shots.any { it.first.isRecycled }) return@Canvas
        val t = clock.longValue
        val skipAt = show.skippedAt
        // Opacidad de todo: se funde al final (o al saltar).
        val outStart = if (skipAt >= 0) skipAt else total - RecapTiming.OUT
        val outLen = if (skipAt >= 0) RecapTiming.SKIP else RecapTiming.OUT
        val master = 1f - recapEase(((t - outStart).toFloat() / outLen).coerceIn(0f, 1f))
        drawRect(Color.Black, alpha = master)

        // Las fotos: cada una entra fundiéndose sobre la anterior.
        val n = images.size
        val lastStart = RecapTiming.INTRO + (n - 1) * RecapTiming.SHOT
        for (i in 0 until n) {
            val s = RecapTiming.INTRO + i * RecapTiming.SHOT - (if (i == 0) RecapTiming.FADE / 2 else 0L)
            if (t < s) break
            // Ya tapada del todo por la siguiente (la última no tiene siguiente: se ve hasta el final).
            if (i + 1 < n && t > RecapTiming.INTRO + (i + 1) * RecapTiming.SHOT + RecapTiming.FADE) continue
            val a = recapEase(((t - s).toFloat() / RecapTiming.FADE).coerceIn(0f, 1f)) * master
            // La última recupera el color al terminar su tiempo.
            val color = if (i == n - 1) recapEase(((t - (lastStart + RecapTiming.SHOT)).toFloat() / RecapTiming.COLOR).coerceIn(0f, 1f)) else 0f
            val life = RecapTiming.SHOT + RecapTiming.FADE + (if (i == n - 1) RecapTiming.COLOR + RecapTiming.HOLD + RecapTiming.OUT else 0L)
            val p = ((t - s).toFloat() / life).coerceIn(0f, 1f)
            drawShot(images[i], i, p, a, filterMatrix(filter, color))
            // Fecha y hora estampadas (como una cámara de carrete).
            drawStamp(measurer, stamps[i], a * (1f - color))
        }
        // Viñeta, grano y el nombre del juego arriba (sobre todas las fotos).
        if (t >= RecapTiming.INTRO - RecapTiming.FADE) {
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                center = center, radius = size.maxDimension * 0.72f), alpha = master)
            drawGrain(grain, t, 0.045f * master)
            val ta = recapEase(((t - (RecapTiming.INTRO - RecapTiming.FADE / 2)).toFloat() / RecapTiming.FADE).coerceIn(0f, 1f)) * master
            drawTitle(measurer, recap.title, ta)
        }
        // «La última vez en…» y el nombre del juego, al principio.
        val ia = when {
            t < 350 -> recapEase(t / 350f)
            t < RecapTiming.INTRO - 250 -> 1f
            else -> 1f - recapEase(((t - (RecapTiming.INTRO - 250)).toFloat() / 500f).coerceIn(0f, 1f))
        } * master
        if (ia > 0f) drawIntro(measurer, intro, recap.title, ia)
    }
}

private fun recapEase(x: Float) = FastOutSlowInEasing.transform(x.coerceIn(0f, 1f))

/** Una foto cubriendo la pantalla, con su movimiento: unas se acercan y otras se alejan, y se desplazan de lado. */
private fun DrawScope.drawShot(img: ImageBitmap, i: Int, p: Float, alpha: Float, matrix: ColorMatrix?) {
    if (alpha <= 0.001f) return
    val iw = img.width.toFloat(); val ih = img.height.toFloat()
    val cover = maxOf(size.width / iw, size.height / ih)
    val zoomIn = i % 2 == 0
    val zoom = if (zoomIn) 1.0f + 0.10f * p else 1.10f - 0.10f * p
    val k = cover * zoom
    val dw = iw * k; val dh = ih * k
    // Desplazamiento por lo que sobra a los lados (la foto es apaisada y la pantalla de abajo casi cuadrada).
    val spareX = dw - size.width; val spareY = dh - size.height
    val fx = if (i % 2 == 0) p else 1f - p
    val x = -spareX * (0.15f + 0.7f * fx)
    val y = -spareY * 0.5f
    drawImage(img, srcOffset = IntOffset.Zero, srcSize = IntSize(img.width, img.height),
        dstOffset = IntOffset(x.roundToInt(), y.roundToInt()), dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
        alpha = alpha, colorFilter = matrix?.let { ColorFilter.colorMatrix(it) })
}

/** El filtro elegido, mezclado con el color original según [color] (0 = filtro entero, 1 = color normal). */
internal fun filterMatrix(f: RecapFilter, color: Float): ColorMatrix? {
    if (f == RecapFilter.COLOR || color >= 0.999f) return null
    val m = when (f) {
        RecapFilter.BW -> ColorMatrix().apply { setToSaturation(0f) }
        RecapFilter.SEPIA -> ColorMatrix(floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f))
        // Antiguo: poco color, cálido y con los negros algo lavados (como una foto de revelado de hace años).
        RecapFilter.VINTAGE -> ColorMatrix().apply { setToSaturation(0.45f) }.also { s ->
            s.timesAssign(ColorMatrix(floatArrayOf(
                0.95f, 0f, 0f, 0f, 22f,
                0f, 0.90f, 0f, 0f, 16f,
                0f, 0f, 0.78f, 0f, 14f,
                0f, 0f, 0f, 1f, 0f)))
        }
        RecapFilter.COLOR -> return null
    }
    if (color <= 0.001f) return m
    // Mezcla con la identidad (vuelta al color poco a poco).
    val id = ColorMatrix()
    return ColorMatrix(FloatArray(20) { k -> m.values[k] * (1f - color) + id.values[k] * color })
}

/** Fecha y hora en naranja abajo a la derecha, como las cámaras de carrete. */
private fun DrawScope.drawStamp(measurer: androidx.compose.ui.text.TextMeasurer, stamp: String, alpha: Float) {
    if (alpha <= 0.01f) return
    val pad = size.minDimension * 0.045f
    val style = TextStyle(color = Color(0xFFFF9A3C).copy(alpha = alpha), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
        fontSize = (size.minDimension / 24f).toSp(), letterSpacing = 1.5.sp,
        shadow = Shadow(Color(0xFFFF5A00).copy(alpha = 0.8f * alpha), blurRadius = 10f))
    val st = measurer.measure(stamp, style)
    drawText(st, topLeft = Offset(size.width - pad - st.size.width, size.height - pad - st.size.height))
}

/**
 * El nombre del juego arriba, a todo el ancho (con una sombra suave para leerse sobre cualquier foto). Si es largo, la
 * letra se achica hasta caber en dos líneas (y, si ni así, termina en «…»).
 */
internal fun fitTitle(measurer: androidx.compose.ui.text.TextMeasurer, title: String, width: Int, maxSize: Float, minSize: Float,
                      style: (Float) -> TextStyle): androidx.compose.ui.text.TextLayoutResult {
    var size = maxSize
    while (true) {
        val r = measurer.measure(title, style(size), maxLines = 2, overflow = TextOverflow.Ellipsis, constraints = Constraints(maxWidth = width))
        if (!r.hasVisualOverflow || size <= minSize) return r
        size = maxOf(minSize, size * 0.88f)
    }
}

private fun DrawScope.drawTitle(measurer: androidx.compose.ui.text.TextMeasurer, title: String, alpha: Float) {
    if (alpha <= 0.01f) return
    val pad = size.minDimension * 0.045f
    val w = (size.width - pad * 2).roundToInt().coerceAtLeast(1)
    val base = size.minDimension / 16f
    val tt = fitTitle(measurer, title, w, base, base * 0.55f) { px ->
        TextStyle(color = Color.White.copy(alpha = 0.95f * alpha), fontFamily = DisplayFont, fontWeight = FontWeight.Bold,
            fontSize = px.toSp(), lineHeight = (px * 1.15f).toSp(), shadow = Shadow(Color.Black.copy(alpha = alpha), Offset(0f, 2f), 10f))
    }
    drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f * alpha), Color.Transparent), endY = pad * 2 + tt.size.height * 1.6f))
    drawText(tt, topLeft = Offset(pad, pad))
}

/** «La última vez en…» y el nombre del juego, centrados. */
private fun DrawScope.drawIntro(measurer: androidx.compose.ui.text.TextMeasurer, intro: String, title: String, alpha: Float) {
    val small = TextStyle(color = Color(0xFFE8D5B5).copy(alpha = alpha), fontSize = (size.minDimension / 26f).toSp(), letterSpacing = 4.sp)
    val big = TextStyle(color = Color(0xFFFFD27A).copy(alpha = alpha), fontFamily = DisplayFont, fontWeight = FontWeight.Black,
        fontSize = (size.minDimension / 13f).toSp(), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        shadow = Shadow(Color.Black.copy(alpha = alpha), Offset(0f, 3f), 12f))
    val a = measurer.measure(intro.uppercase(), small)
    val w = (size.width * 0.86f).roundToInt()
    val b = measurer.measure(title, big, maxLines = 3, overflow = TextOverflow.Ellipsis, constraints = Constraints(maxWidth = w))
    val gap = size.minDimension * 0.03f
    val top = (size.height - a.size.height - gap - b.size.height) / 2f
    drawText(a, topLeft = Offset((size.width - a.size.width) / 2f, top))
    drawText(b, topLeft = Offset((size.width - b.size.width) / 2f, top + a.size.height + gap))
}

/** Grano de película: una tesela de ruido que se mueve un poco cada 80 ms. */
private fun grainTile(): ImageBitmap {
    val n = 128
    val r = java.util.Random(7)
    val px = IntArray(n * n) { val v = r.nextInt(256); (0xFF shl 24) or (v shl 16) or (v shl 8) or v }
    return android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

private fun DrawScope.drawGrain(tile: ImageBitmap, t: Long, alpha: Float) {
    if (alpha <= 0.005f) return
    // La tesela, ampliada al triple (grano de película y muchas menos llamadas por fotograma: unas 9 en la pantalla de
    // abajo), desplazada un poco cada 80 ms para que «viva». Mezcla normal (no «superponer», que obliga a la gráfica a
    // releer la pantalla en cada dibujo y le quitaba fluidez al juego, que usa la misma gráfica).
    val step = (t / 80L).toInt()
    val tw = tile.width * 3; val th = tile.height * 3
    val ox = (step * 37) % tw; val oy = (step * 53) % th
    var y = -oy
    while (y < size.height) {
        var x = -ox
        while (x < size.width) {
            drawImage(tile, srcOffset = IntOffset.Zero, srcSize = IntSize(tile.width, tile.height),
                dstOffset = IntOffset(x, y), dstSize = IntSize(tw, th), alpha = alpha)
            x += tw
        }
        y += th
    }
}
