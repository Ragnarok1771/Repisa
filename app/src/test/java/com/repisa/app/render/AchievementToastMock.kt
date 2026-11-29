package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.ui.DisplayFont
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.*

/** Propuestas de animación «¡Logro conseguido!» (vídeos). -Drender.out=... -Drender.toast=1 -Drender.bg=png -Drender.icon=png */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-hdpi")
class AchievementToastMock {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val gold = Color(0xFFFFD27A); private val ink = Color(0xFFF3E6D3); private val muted = Color(0xFFBFA98A)
    private val wood = Color(0xF22A1C14)

    // Curvas
    private fun clamp(x: Float) = x.coerceIn(0f, 1f)
    private fun outCubic(x: Float) = 1 - (1 - clamp(x)).pow(3)
    private fun inCubic(x: Float) = clamp(x).pow(3)
    private fun outBack(x: Float): Float { val c = 1.70158f; val y = clamp(x) - 1; return 1 + (c + 1) * y.pow(3) + c * y.pow(2) }
    private fun spring(x: Float): Float = if (x <= 0f) 0f else 1 - exp(-5.5f * x) * cos(11f * x)
    private fun seg(t: Float, a: Float, b: Float) = clamp((t - a) / (b - a))

    @Composable private fun Icon(icon: ImageBitmap, size: Dp, ring: Color = gold) =
        Box(Modifier.size(size).clip(CircleShape).border(2.dp, ring, CircleShape)) {
            Image(icon, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }

    @Composable private fun Texts(name: String, game: String, big: Boolean = false) = Column {
        Text("🏆  ¡Logro conseguido!", color = gold, fontSize = if (big) 15.sp else 13.sp, fontWeight = FontWeight.Bold)
        Text(name, color = ink, fontSize = if (big) 22.sp else 19.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(game, color = muted, fontSize = 12.sp, maxLines = 1)
    }

    /** [t] en segundos desde que aparece. Entra ~0,5 s, se queda, sale a partir de 3,8 s. */
    @Composable private fun Variant(v: Int, t: Float, icon: ImageBitmap, name: String, game: String) {
        val out = seg(t, 3.8f, 4.4f)
        Box(Modifier.fillMaxSize()) {
            when (v) {
                // 1. Pastilla dorada abajo: sale el círculo con el icono y la pastilla se abre hacia los lados.
                1 -> {
                    val pop = outBack(seg(t, 0f, 0.35f)) * (1 - inCubic(seg(t, 4.0f, 4.4f)))
                    val open = outCubic(seg(t, 0.35f, 0.8f)) * (1 - outCubic(seg(t, 3.6f, 4.0f)))
                    val w = 76.dp + 380.dp * open
                    Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp).graphicsLayer { scaleX = pop; scaleY = pop }
                        .width(w).height(76.dp).clip(RoundedCornerShape(38.dp)).background(wood).border(2.dp, gold, RoundedCornerShape(38.dp))) {
                        Row(Modifier.fillMaxHeight().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, 64.dp)
                            Spacer(Modifier.width(14.dp))
                            Box(Modifier.graphicsLayer { alpha = seg(open, 0.6f, 1f) }) { Texts(name, game) }
                        }
                    }
                }
                // 2. Tarjeta que entra por la derecha (abajo) y una línea dorada que se va gastando.
                2 -> {
                    val x = (1 - outCubic(seg(t, 0f, 0.5f))) + inCubic(out)
                    Column(Modifier.align(Alignment.BottomEnd).padding(24.dp).graphicsLayer { translationX = x * 460.dp.toPx() }
                        .width(420.dp).clip(RoundedCornerShape(12.dp)).background(wood).border(1.dp, Color(0x55FFD27A), RoundedCornerShape(12.dp))) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))) { Image(icon, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                            Spacer(Modifier.width(14.dp))
                            Texts(name, game)
                        }
                        Box(Modifier.fillMaxWidth(1f - seg(t, 0.5f, 3.8f)).height(3.dp).background(gold))
                    }
                }
                // 3. Banner arriba que cae con rebote y un brillo que lo cruza.
                3 -> {
                    val y = -140f * (1 - spring(t * 1.1f)) - 160f * inCubic(out)
                    val shine = seg(t, 0.6f, 1.3f)
                    Box(Modifier.align(Alignment.TopCenter).padding(top = 22.dp).graphicsLayer { translationY = y.dp.toPx() }
                        .width(560.dp).clip(RoundedCornerShape(14.dp)).background(wood).border(2.dp, gold, RoundedCornerShape(14.dp))
                        .drawBehind {
                            if (shine in 0.01f..0.99f) {
                                val cx = size.width * (shine * 1.6f - 0.3f)
                                drawRect(Brush.linearGradient(listOf(Color.Transparent, Color(0x55FFF3C4), Color.Transparent),
                                    start = Offset(cx - 80f, 0f), end = Offset(cx + 80f, size.height)))
                            }
                        }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, 66.dp); Spacer(Modifier.width(16.dp)); Texts(name, game, big = true)
                        }
                    }
                }
                // 4. Placa de madera de la vitrina que baja balanceándose, con medalla.
                4 -> {
                    val drop = spring(t * 0.9f)
                    val swing = if (t < 3.8f) 7f * exp(-2.2f * t) * sin(9f * t) else 0f
                    val y = -220f * (1 - drop) - 260f * inCubic(out)
                    Column(Modifier.align(Alignment.TopCenter).graphicsLayer {
                        translationY = y.dp.toPx(); rotationZ = swing; transformOrigin = TransformOrigin(0.5f, 0f)
                    }, horizontalAlignment = Alignment.CenterHorizontally) {
                        // Cadenitas
                        Row(Modifier.width(380.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(Modifier.padding(start = 40.dp).width(3.dp).height(26.dp).background(Color(0xFF8C6A3A)))
                            Box(Modifier.padding(end = 40.dp).width(3.dp).height(26.dp).background(Color(0xFF8C6A3A)))
                        }
                        Box(Modifier.width(460.dp).clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF7A5230), Color(0xFF4E321C))))
                            .border(3.dp, Brush.verticalGradient(listOf(Color(0xFFFFE3A0), Color(0xFFC99A4A))), RoundedCornerShape(10.dp))) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(Modifier.size(78.dp).background(Brush.radialGradient(listOf(Color(0xFFFFE9A8), Color(0xFFC99A4A))), CircleShape))
                                    Icon(icon, 62.dp, Color(0xFF6E4422))
                                }
                                Spacer(Modifier.width(16.dp))
                                Texts(name, game, big = true)
                            }
                        }
                    }
                }
                // 5. Celebración: medalla en el centro con rayos y chispas; luego se encoge a la esquina.
                5 -> {
                    val pop = outBack(seg(t, 0f, 0.45f))
                    val toCorner = outCubic(seg(t, 2.3f, 2.9f))
                    val fade = 1 - seg(t, 3.9f, 4.4f)
                    val dim = (seg(t, 0f, 0.3f) * (1 - toCorner)) * 0.78f
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val cx = maxWidth / 2; val cy = maxHeight / 2 - 30.dp
                        val tx = maxWidth - 60.dp; val ty = 60.dp
                        val x = cx + (tx - cx) * toCorner; val y = cy + (ty - cy) * toCorner
                        val sc = pop * (1f - 0.55f * toCorner)
                        // Rayos y chispas (solo mientras está en el centro)
                        if (toCorner < 1f) Box(Modifier.size(420.dp).offset(x - 210.dp, y - 210.dp).graphicsLayer { alpha = (1 - toCorner) * seg(t, 0.1f, 0.4f) }
                            .drawBehind {
                                val c = center; val r = size.minDimension / 2
                                for (i in 0 until 16) {
                                    val a = Math.toRadians((i * 22.5 + t * 25).toDouble())
                                    drawLine(gold.copy(alpha = 0.35f), c + Offset((cos(a) * r * 0.35).toFloat(), (sin(a) * r * 0.35).toFloat()),
                                        c + Offset((cos(a) * r * 0.95).toFloat(), (sin(a) * r * 0.95).toFloat()), strokeWidth = 10f, cap = StrokeCap.Round)
                                }
                                for (i in 0 until 26) {
                                    val ang = i * 2.39996f; val sp = 0.4f + (i % 5) * 0.13f
                                    val d = r * clamp(t * sp * 1.3f) ; val al = 1 - clamp(t / 1.8f)
                                    drawCircle(Color(0xFFFFF0B8).copy(alpha = al), radius = 4f + (i % 3) * 2f,
                                        center = c + Offset(cos(ang) * d, sin(ang) * d))
                                }
                            })
                        Column(Modifier.offset(x - 160.dp, y - 75.dp).width(320.dp).graphicsLayer { scaleX = sc; scaleY = sc; alpha = fade },
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(Modifier.size(150.dp).background(Brush.radialGradient(listOf(Color(0xFFFFE9A8), Color(0xFFC99A4A), Color(0xFF8C6A3A))), CircleShape))
                                Icon(icon, 118.dp, Color(0xFF6E4422))
                            }
                            Box(Modifier.graphicsLayer { alpha = 1 - toCorner }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(Modifier.height(10.dp))
                                    Text("¡Logro conseguido!", color = gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(name, color = ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont, maxLines = 1)
                                    Text(game, color = muted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                // 6. Discreto: chip arriba a la derecha que aparece y se va.
                else -> {
                    val a = seg(t, 0f, 0.35f) * (1 - out)
                    Column(Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 16.dp).width(IntrinsicSize.Max)
                        .graphicsLayer { alpha = a; translationY = (-14f * (1 - outCubic(seg(t, 0f, 0.35f)))).dp.toPx() }
                        .clip(RoundedCornerShape(20.dp)).background(wood)) {
                        Row(Modifier.padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, 36.dp); Spacer(Modifier.width(10.dp))
                            Text("🏆 $name", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Box(Modifier.fillMaxWidth(1f - seg(t, 0.35f, 3.8f)).height(2.dp).background(gold))
                    }
                }
            }
        }
    }

    @Test fun videos() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.toast") == null) return
        val bg = BitmapFactory.decodeFile(System.getProperty("render.bg")).asImageBitmap()
        val icon = BitmapFactory.decodeFile(System.getProperty("render.icon")).asImageBitmap()
        var v by mutableIntStateOf(1)
        var t by mutableFloatStateOf(0f)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.fillMaxSize()) {
                Image(bg, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                if (t >= 0f) Variant(v, t, icon, "Lazos de amistad", "Persona 4 Golden")
            }
        }
        val fps = 30
        val only = System.getProperty("render.only")?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: (1..6).toList()
        for (variant in only) {
            val dir = File(out, "v$variant").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
            var n = 0
            var time = -0.4f
            while (time <= 4.7f) {
                compose.runOnUiThread { v = variant; t = time }
                compose.mainClock.advanceTimeByFrame()
                compose.waitForIdle()
                val view = compose.activity.window.decorView
                val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                compose.runOnUiThread { view.draw(Canvas(bmp)) }
                File(dir, "f%04d.jpg".format(n++)).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                bmp.recycle()
                time += 1f / fps
            }
        }
    }
}
