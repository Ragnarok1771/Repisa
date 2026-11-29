package com.repisa.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import kotlin.math.pow

/**
 * «¡Logro conseguido!»: una pastilla dorada abajo en el centro. Sale el círculo con el icono del logro, la pastilla se
 * abre hacia los lados con el nombre, se queda unos 3 segundos y se cierra. Si hay varios, van de uno en uno.
 * Solo se anima mientras está en pantalla (el resto del tiempo no existe).
 */
@Composable
fun BoxScope.AchievementToastHost(vm: LibraryViewModel) {
    val queue by vm.achievementToasts.collectAsState()
    val current = queue.firstOrNull() ?: return
    key(current.id) { AchievementToastPill(current) { vm.dismissAchievementToast(current.id) } }
}

private const val TOTAL = 4.4f

private fun tClamp(x: Float) = x.coerceIn(0f, 1f)
private fun tSeg(t: Float, a: Float, b: Float) = tClamp((t - a) / (b - a))
private fun tOutCubic(x: Float) = 1 - (1 - tClamp(x)).pow(3)
private fun tInCubic(x: Float) = tClamp(x).pow(3)
private fun tOutBack(x: Float): Float { val c = 1.70158f; val y = tClamp(x) - 1; return 1 + (c + 1) * y.pow(3) + c * y.pow(2) }

@Composable
private fun BoxScope.AchievementToastPill(toast: LibraryViewModel.AchievementToast, onDone: () -> Unit) {
    // Tiempo en segundos desde que aparece (0 → 4,4).
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        time.animateTo(TOTAL, tween((TOTAL * 1000).toInt(), easing = LinearEasing))
        onDone()
    }
    val gold = Color(0xFFFFD27A)
    // Las medidas y la opacidad se leen en las fases de medida y dibujo: cada fotograma no vuelve a componer nada.
    Box(
        Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)
            .graphicsLayer {
                val t = time.value
                val pop = tOutBack(tSeg(t, 0f, 0.35f)) * (1 - tInCubic(tSeg(t, 4.0f, TOTAL)))
                scaleX = pop; scaleY = pop
            }
            .clip(RoundedCornerShape(38.dp)).background(Color(0xF22A1C14)).border(2.dp, gold, RoundedCornerShape(38.dp))
            // El contenido se mide una vez a su tamaño final; la pastilla solo lo va destapando al abrirse.
            .layout { measurable, constraints ->
                val t = time.value
                val open = tOutCubic(tSeg(t, 0.35f, 0.8f)) * (1 - tOutCubic(tSeg(t, 3.6f, 4.0f)))
                val full = (76.dp.toPx() + 380.dp.toPx()).toInt().coerceAtMost(constraints.maxWidth)
                val w = (76.dp.toPx() + 380.dp.toPx() * open).toInt().coerceAtMost(full)
                val h = 76.dp.roundToPx()
                val p = measurable.measure(Constraints.fixed(full, h))
                layout(w, h) { p.place(0, 0) }
            },
    ) {
        Row(Modifier.fillMaxHeight().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp).clip(CircleShape).border(2.dp, gold, CircleShape).background(Color(0xFF3A281C)),
                contentAlignment = Alignment.Center) {
                val icon = toast.achievement.icon
                if (icon != null) coil3.compose.AsyncImage(icon, null, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp))
                else Text("🏆", fontSize = 28.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.width(366.dp).graphicsLayer {
                val t = time.value
                alpha = tSeg(tOutCubic(tSeg(t, 0.35f, 0.8f)) * (1 - tOutCubic(tSeg(t, 3.6f, 4.0f))), 0.6f, 1f)
            }) {
                Text("🏆  " + stringResource(R.string.ach_unlocked_toast), color = gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(toast.achievement.name, color = Color(0xFFF3E6D3), fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    fontFamily = DisplayFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(toast.game, color = Color(0xFFBFA98A), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
