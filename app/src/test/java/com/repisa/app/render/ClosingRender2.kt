package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import coil3.size.Size
import coil3.transform.Transformation
import com.repisa.app.ui.DisplayFont
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Segunda ronda: la 5 mejorada (fondo desenfocado sin píxeles + carátula nítida + barra). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class ClosingRender2 {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val gold = Color(0xFFFFD27A); private val ink = Color(0xFFF3E6D3); private val muted = Color(0xFFD9C7AE)

    private var blurRadius = 4

    @Composable private fun Img(url: String, blur: Boolean, modifier: Modifier) {
        val ctx = LocalContext.current
        AsyncImage(ImageRequest.Builder(ctx).data(url).crossfade(false).apply { if (blur) transformations(com.repisa.app.ui.SoftBlur(blurRadius)) }.build(),
            null, contentScale = ContentScale.Crop, modifier = modifier)
    }

    @Composable private fun Backdrop(url: String) {
        Img(url, true, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x8C000000), Color(0xB3000000), Color(0xE616100C)))))
    }

    @Composable private fun Cover(url: String, h: androidx.compose.ui.unit.Dp) =
        Img(url, false, Modifier.height(h).aspectRatio(2f / 3f).shadow(18.dp, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp)))

    @Composable private fun Bar(w: androidx.compose.ui.unit.Dp) =
        LinearProgressIndicator(progress = { 0.6f }, color = gold, trackColor = Color(0x33FFFFFF), strokeCap = StrokeCap.Round,
            gapSize = 0.dp, drawStopIndicator = {}, modifier = Modifier.width(w).height(6.dp))

    private fun titleSize(name: String) = when { name.length > 40 -> 26.sp; name.length > 24 -> 30.sp; else -> 34.sp }

    @Test fun blurLevels() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.blur") == null) return
        val name = "Persona 4 Golden"; val url = "https://cdn.cloudflare.steamstatic.com/steam/apps/1113000/library_600x900.jpg"
        val name2 = "Batman: Arkham City – Game of the Year Edition"; val url2 = "https://cdn.cloudflare.steamstatic.com/steam/apps/200260/library_600x900.jpg"
        val cases = listOf(Triple(2, name, url), Triple(4, name, url), Triple(7, name, url), Triple(2, name2, url2), Triple(4, name2, url2), Triple(7, name2, url2))
        var v by mutableIntStateOf(0)
        compose.setContent {
            androidx.compose.runtime.key(v) {
                val (r, n, u) = cases[v]; blurRadius = r
                Box(Modifier.fillMaxSize().background(Color(0xFF16100C))) { Backdrop(u); CLayout(n, u) }
            }
        }
        File(out).mkdirs()
        for (i in cases.indices) {
            compose.runOnUiThread { v = i }
            compose.waitForIdle()
            repeat(3) { compose.mainClock.advanceTimeBy(1000); repeat(30) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(50) } }
            val view = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { view.draw(Canvas(bmp)) }
            File(out, "blur_${i + 1}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Composable private fun BoxScope.CLayout(name: String, url: String) =
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(40.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Cover(url, 170.dp)
                Spacer(Modifier.width(24.dp))
                Column(Modifier.widthIn(max = 600.dp)) {
                    Text("CERRANDO", color = gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(name, color = ink, fontSize = titleSize(name), lineHeight = titleSize(name) * 1.15f, fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("Volviendo a tu repisa…", color = muted, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(progress = { 0.6f }, color = gold, trackColor = Color(0x33FFFFFF), strokeCap = StrokeCap.Round,
                gapSize = 0.dp, drawStopIndicator = {}, modifier = Modifier.fillMaxWidth().height(5.dp))
        }

    @Test fun variants() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.closing") == null) return
        val games = listOf(
            "Persona 4 Golden" to "https://cdn.cloudflare.steamstatic.com/steam/apps/1113000/library_600x900.jpg",
            "Batman: Arkham City – Game of the Year Edition" to "https://cdn.cloudflare.steamstatic.com/steam/apps/200260/library_600x900.jpg",
        )
        var v by mutableIntStateOf(0)
        compose.setContent {
            androidx.compose.runtime.key(v) {
                val (name, url) = games[v % 2]
                Box(Modifier.fillMaxSize().background(Color(0xFF16100C))) {
                    Backdrop(url)
                    when (v / 2) {
                        // A: carátula a la izquierda, texto a la derecha.
                        0 -> Row(Modifier.align(Alignment.Center).padding(horizontal = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                            Cover(url, 280.dp)
                            Spacer(Modifier.width(40.dp))
                            Column(Modifier.widthIn(max = 480.dp)) {
                                Text("CERRANDO", color = gold, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(name, color = ink, fontSize = titleSize(name), lineHeight = titleSize(name) * 1.15f, fontFamily = DisplayFont,
                                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(6.dp))
                                Text("Volviendo a tu repisa…", color = muted, fontSize = 16.sp)
                                Spacer(Modifier.height(22.dp))
                                Bar(320.dp)
                            }
                        }
                        // B: todo centrado (la 2 con el fondo de la 5).
                        1 -> Column(Modifier.align(Alignment.Center).padding(horizontal = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Cover(url, 250.dp)
                            Spacer(Modifier.height(22.dp))
                            Text("Cerrando $name…", color = gold, fontSize = titleSize(name) * 0.85f, lineHeight = titleSize(name) * 1.0f,
                                fontFamily = DisplayFont, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 640.dp))
                            Text("Volviendo a tu repisa", color = muted, fontSize = 15.sp)
                            Spacer(Modifier.height(16.dp))
                            Bar(260.dp)
                        }
                        // C: como una pantalla de carga: abajo a la izquierda y barra de lado a lado.
                        else -> Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(40.dp)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Cover(url, 170.dp)
                                Spacer(Modifier.width(24.dp))
                                Column(Modifier.widthIn(max = 600.dp)) {
                                    Text("CERRANDO", color = gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                                    Text(name, color = ink, fontSize = titleSize(name), lineHeight = titleSize(name) * 1.15f, fontFamily = DisplayFont,
                                        fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("Volviendo a tu repisa…", color = muted, fontSize = 15.sp)
                                }
                            }
                            Spacer(Modifier.height(22.dp))
                            LinearProgressIndicator(progress = { 0.6f }, color = gold, trackColor = Color(0x33FFFFFF), strokeCap = StrokeCap.Round,
                                gapSize = 0.dp, drawStopIndicator = {}, modifier = Modifier.fillMaxWidth().height(5.dp))
                        }
                    }
                }
            }
        }
        File(out).mkdirs()
        for (i in 0 until 6) {
            compose.runOnUiThread { v = i }
            compose.waitForIdle()
            repeat(3) {
                compose.mainClock.advanceTimeBy(1000)
                repeat(30) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(50) }
            }
            val view = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { view.draw(Canvas(bmp)) }
            File(out, "r2_${"ABC"[i / 2]}${i % 2 + 1}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
