package com.repisa.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.repisa.app.model.Game
import com.repisa.app.sources.isAppIcon
import com.repisa.app.sources.isPlayBanner

/**
 * Juegos de Android: un teléfono apaisado apoyado sobre la mesa (sin soporte), con la pantalla de inicio encendida. La caja del
 * juego aparece a la izquierda y vuela hacia el teléfono encogiéndose hasta convertirse en el icono de la app; se posa
 * entre los demás iconos, se «toca» (el icono se hunde un poco y sale una onda) y la app se abre llenando la pantalla.
 * Luego la cámara se acerca hasta entrar en el juego, como en las demás animaciones.
 */
internal object Phone {
    /** El teléfono (unidades de la escena) y su pantalla (= [LaunchKind.PHONE].screen). */
    const val X = 760f; const val Y = 370f; const val W = 660f; const val H = 330f
    const val BEZEL = 14f
    /** Iconos de la pantalla de inicio: 6 columnas × 2 filas; el del juego va en el hueco de [SLOT_COL], fila 0. */
    const val COLS = 6; const val ROWS = 2; const val ICON = 62f; const val SLOT_COL = 2
    private val sx get() = X + BEZEL
    private val sy get() = Y + BEZEL
    private val sw get() = W - BEZEL * 2
    private val sh get() = H - BEZEL * 2
    /** Centro del icono (columna, fila) en la escena. */
    fun iconCenter(col: Int, row: Int): Pair<Float, Float> {
        val gx = sw / (COLS + 1); val top = sy + sh * 0.26f; val gy = sh * 0.34f
        return (sx + gx * (col + 1)) to (top + gy * row)
    }
    /** Colores de los iconos de mentira de la pantalla de inicio. */
    val ICON_COLORS = listOf(0xFF4FC3F7, 0xFFFF8A65, 0xFF81C784, 0xFFBA68C8, 0xFFFFD54F, 0xFF4DB6AC, 0xFFE57373,
        0xFF9575CD, 0xFF64B5F6, 0xFFAED581, 0xFFFFB74D, 0xFFF06292)
}

@Composable
internal fun PhoneScene(game: Game, p: Float, u: Dp) {
    val screen = LaunchKind.PHONE.screen
    // El teléfono, apoyado en la mesa.
    Canvas(Modifier.offset(u * (Phone.X - 40), u * (Phone.Y - 20)).size(u * (Phone.W + 80), u * (Phone.H + 80))) {
        val k = size.width / (Phone.W + 80)
        withTransform({ scale(k, k, Offset.Zero) }) { drawPhoneBody() }
    }
    // Pantalla: inicio con iconos; el del juego se posa, se toca y la app se abre.
    val (slotX, slotY) = Phone.iconCenter(Phone.SLOT_COL, 0)
    val tap = seg(p, 0.50f, 0.57f)                  // se toca
    val open = ease(seg(p, 0.57f, 0.68f))           // la app se abre
    Box(Modifier.offset(u * screen.x, u * screen.y).size(u * screen.w, u * screen.h).clip(RoundedCornerShape(u * 18))) {
        PhoneHome(u, slotX - screen.x, slotY - screen.y, showSlotIcon = p >= 0.46f, game = game, tap = tap)
        // La app abriéndose desde el icono hasta llenar la pantalla.
        if (open > 0f) {
            val iw = lerp(Phone.ICON, screen.w, open); val ih = lerp(Phone.ICON, screen.h, open)
            val cx = lerp(slotX - screen.x, screen.w / 2, open); val cy = lerp(slotY - screen.y, screen.h / 2, open)
            Box(Modifier.offset(u * (cx - iw / 2), u * (cy - ih / 2)).size(u * iw, u * ih)
                .clip(RoundedCornerShape(u * lerp(16f, 0f, open)))) {
                AppSplash(game, seg(p, 0.60f, 0.72f))
            }
        }
    }
    // La caja: aparece en la mesa, vuela hacia el teléfono y se convierte en el icono.
    val h = 360f
    val boxWu = boxSize(game, u * h).first / u
    val fly = ease(seg(p, 0.14f, 0.46f))
    val appear = ease(seg(p, 0f, 0.12f))
    if (p < 0.47f) {
        val startX = 200f; val startY = TABLE_Y - h - 10f
        val cx = lerp(startX + boxWu / 2, slotX, fly)
        val cy = lerp(startY + h / 2, slotY, fly) - 150f * kotlin.math.sin(Math.PI.toFloat() * fly)
        // De caja a icono: la caja se encoge y, al final del vuelo, se funde con un icono redondeado.
        val toIcon = seg(fly, 0.65f, 1f)
        val boxScale = lerp(1f, Phone.ICON / h, fly)
        Box(Modifier.offset(u * (cx - boxWu / 2), u * (cy - h / 2)).size(u * boxWu, u * h)
            .alpha(appear * (1f - toIcon)).graphicsLayer {
                scaleX = boxScale * lerp(0.9f, 1f, appear); scaleY = scaleX
                rotationZ = -10f * kotlin.math.sin(Math.PI.toFloat() * fly)
            }) { GameBox(game, u * h, showStatus = false) }
        if (toIcon > 0f) AppIcon(game, u, cx, cy, Phone.ICON * lerp(1.25f, 1f, toIcon), alpha = toIcon)
    }
}

/** La app abriéndose: como la pantalla de inicio de un juego en el móvil, negro con la carátula apareciendo (sin destello). */
@Composable
private fun AppSplash(game: Game, on: Float) {
    Box(Modifier.fillMaxSize().background(Color(0xFF07090D))) {
        Box(Modifier.fillMaxSize().alpha(ease(on)).background(Brush.radialGradient(listOf(Color(0xFF26324A), Color(0xFF0B0F18)))))
        Box(Modifier.align(Alignment.Center).fillMaxSize(0.86f).alpha(ease(seg(on, 0.15f, 1f))).graphicsLayer {
            val s = lerp(0.92f, 1f, ease(on)); scaleX = s; scaleY = s
        }) {
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (isPlayBanner(game.coverUrl)) {
                    // El banner de Google Play es apaisado como la pantalla del teléfono: entero, como la portada del juego.
                    val h = minOf(maxHeight, maxWidth / (1024f / 500f))
                    Box(Modifier.size(h * (1024f / 500f), h).clip(RoundedCornerShape(4))) { IconImage(game) }
                } else if (isAppIcon(game.coverUrl)) {
                    // Con el icono de la app como carátula: el icono grande en el centro, como el arranque de un juego de móvil.
                    val side = minOf(maxWidth, maxHeight) * 0.6f
                    Box(Modifier.size(side).clip(RoundedCornerShape(22))) { IconImage(game) }
                } else {
                    val a = frontAspect(game)
                    val h = minOf(maxHeight, maxWidth / a)
                    Box(Modifier.size(h * a, h).clip(RoundedCornerShape(4))) { CoverArt(game) }
                }
            }
        }
    }
}

/** El icono de la app del juego: su carátula recortada en cuadrado redondeado, con un borde suave. */
@Composable
private fun AppIcon(game: Game, u: Dp, cx: Float, cy: Float, size: Float, alpha: Float = 1f, scale: Float = 1f) {
    Box(Modifier.offset(u * (cx - size / 2), u * (cy - size / 2)).size(u * size).alpha(alpha)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clip(RoundedCornerShape(26)).background(Color(0xFF20242C))
        .border(u * 1.5f, Color.White.copy(alpha = 0.25f), RoundedCornerShape(26))) {
        // El icono de verdad de la app instalada; si no está (vista previa en Ajustes), el de Google Play o la carátula.
        val installed = if (game.source == com.repisa.app.model.Source.ANDROID) rememberAppIcon(com.repisa.app.sources.AndroidGames.pkgOf(game.id), 192) else null
        when {
            installed != null -> androidx.compose.foundation.Image(installed, game.title, Modifier.fillMaxSize())
            isAppIcon(game.coverUrl) -> IconImage(game)
            else -> CoverArt(game)
        }
    }
}

/** La imagen de la carátula (icono o banner de Google Play) tal cual, recortada a su caja, sin el fondo ni el título de la caja. */
@Composable
private fun IconImage(game: Game) {
    coil3.compose.AsyncImage(model = game.coverUrl, contentDescription = game.title,
        contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
}

/** Pantalla de inicio: fondo, barra de estado, iconos y el hueco del juego (con su icono cuando se ha posado). */
@Composable
private fun PhoneHome(u: Dp, slotX: Float, slotY: Float, showSlotIcon: Boolean, game: Game, tap: Float) {
    val screen = LaunchKind.PHONE.screen
    Canvas(Modifier.size(u * screen.w, u * screen.h)) {
        val k = size.width / screen.w
        withTransform({ scale(k, k, Offset.Zero) }) {
            // Fondo: degradado de atardecer con dos «colinas» suaves.
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2B1B5A), Color(0xFF6A3FA0), Color(0xFFE07A8A))), size = Size(screen.w, screen.h))
            drawCircle(Color(0x33FFFFFF), screen.h * 0.9f, Offset(screen.w * 0.85f, screen.h * 1.25f))
            drawCircle(Color(0x22FFFFFF), screen.h * 0.8f, Offset(screen.w * 0.1f, screen.h * 1.3f))
            // Barra de estado: hora, cobertura y batería.
            drawRoundRect(Color(0xCCFFFFFF), Offset(18f, 10f), Size(46f, 10f), CornerRadius(5f))
            drawRoundRect(Color(0xCCFFFFFF), Offset(screen.w - 58f, 10f), Size(30f, 10f), CornerRadius(3f), style = Stroke(2f))
            drawRoundRect(Color(0xCCFFFFFF), Offset(screen.w - 56f, 12f), Size(20f, 6f), CornerRadius(2f))
            for (i in 0..2) drawRect(Color(0xCCFFFFFF), Offset(screen.w - 82f + i * 6f, 20f - 4f * (i + 1)), Size(4f, 4f * (i + 1)))
            // Iconos de mentira (el hueco del juego queda libre).
            var c = 0
            for (row in 0 until Phone.ROWS) for (col in 0 until Phone.COLS) {
                if (row == 0 && col == Phone.SLOT_COL) continue
                val (x, y) = Phone.iconCenter(col, row)
                val ix = x - screen.x - Phone.ICON / 2; val iy = y - screen.y - Phone.ICON / 2
                drawRoundRect(Color(Phone.ICON_COLORS[c++ % Phone.ICON_COLORS.size]), Offset(ix, iy), Size(Phone.ICON, Phone.ICON), CornerRadius(16f))
                drawRoundRect(Color(0x55FFFFFF), Offset(ix + 16f, iy + 16f), Size(Phone.ICON - 32f, Phone.ICON - 32f), CornerRadius(8f))
                drawRoundRect(Color(0x99FFFFFF), Offset(ix + 6f, iy + Phone.ICON + 7f), Size(Phone.ICON - 12f, 5f), CornerRadius(3f))
            }
            // Barra de navegación.
            drawRoundRect(Color(0x99FFFFFF), Offset(screen.w / 2 - 50f, screen.h - 14f), Size(100f, 5f), CornerRadius(3f))
            // Onda del toque.
            if (tap > 0f) drawCircle(Color.White.copy(alpha = 0.45f * (1f - tap)), Phone.ICON * (0.4f + 1.1f * ease(tap)), Offset(slotX, slotY))
        }
    }
    // El icono del juego en su hueco: al tocarlo se hunde un poco y vuelve.
    if (showSlotIcon) {
        val press = if (tap > 0f) 1f - 0.12f * kotlin.math.sin(Math.PI.toFloat() * tap) else 1f
        AppIcon(game, u, slotX, slotY, Phone.ICON, scale = press)
    }
}

/** El teléfono apoyado en la mesa (dibujado en una zona de (W+80) × (H+80), con el teléfono desplazado 40, 20). */
private fun DrawScope.drawPhoneBody() {
    val ox = 40f; val oy = 20f
    // Sombra en la mesa, justo debajo del canto.
    drawOval(Color(0x66000000), Offset(ox + 20f, oy + Phone.H - 10f), Size(Phone.W - 40f, 24f))
    // Cuerpo del teléfono con su marco metálico, la cámara y los botones de volumen.
    drawRoundRect(Color(0xFF0E1014), Offset(ox, oy), Size(Phone.W, Phone.H), CornerRadius(42f))
    drawRoundRect(Color(0xFF5A606B), Offset(ox, oy), Size(Phone.W, Phone.H), CornerRadius(42f), style = Stroke(4f))
    drawCircle(Color(0xFF1E2530), 7f, Offset(ox + Phone.BEZEL / 2 + 1f, oy + Phone.H / 2))
    drawRoundRect(Color(0xFF5A606B), Offset(ox + Phone.W * 0.18f, oy - 5f), Size(70f, 6f), CornerRadius(3f))
    drawRoundRect(Color(0xFF5A606B), Offset(ox + Phone.W * 0.32f, oy - 5f), Size(36f, 6f), CornerRadius(3f))
}
