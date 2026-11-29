package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import coil3.request.crossfade
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.model.Game
import com.repisa.app.model.Source
import com.repisa.app.ui.DisplayFont
import com.repisa.app.ui.GameBox
import com.repisa.app.ui.roomBackground
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Propuestas de la pantalla «cerrando el juego» (solo con -Drender.out=... -Drender.closing=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class ClosingRender {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun variants() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.closing") == null) return
        com.repisa.app.i18n.L10n.init(compose.activity.applicationContext)
        val g = Game("steam:1113000", Source.STEAM, "Persona 4 Golden", "pc",
            coverUrl = "https://cdn.cloudflare.steamstatic.com/steam/apps/1113000/library_600x900.jpg")
        val gold = Color(0xFFFFD27A); val ink = Color(0xFFF3E6D3); val muted = Color(0xFFBFA98A)
        var v by mutableIntStateOf(1)
        compose.setContent {
            androidx.compose.runtime.key(v) {
                Box(Modifier.fillMaxSize().background(Color(0xFF16100C))) {
                    when (v) {
                        // 1. Sobrio: texto centrado y una ruedita.
                        1 -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(progress = { 0.7f }, color = gold, trackColor = Color(0x22FFFFFF), strokeWidth = 3.dp, modifier = Modifier.size(42.dp))
                            Spacer(Modifier.height(18.dp))
                            Text("Cerrando el juego…", color = ink, fontSize = 28.sp, fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold)
                        }
                        // 2. La caja del juego y su nombre.
                        2 -> Box(Modifier.fillMaxSize().roomBackground()) { Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            coil3.compose.AsyncImage(coil3.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current).data(g.coverUrl).crossfade(false).build(), null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.height(210.dp).width(140.dp).shadow(14.dp, RoundedCornerShape(6.dp)).clip(RoundedCornerShape(6.dp)))
                            Spacer(Modifier.height(18.dp))
                            Text("Cerrando Persona 4 Golden…", color = gold, fontSize = 26.sp, fontFamily = DisplayFont, fontWeight = FontWeight.Bold)
                            Text("Volviendo a tu repisa", color = ink, fontSize = 15.sp)
                        } }
                        // 3. La vitrina de madera con una placa dorada.
                        3 -> Box(Modifier.fillMaxSize().roomBackground()) {
                            Box(Modifier.align(Alignment.Center).background(Brush.verticalGradient(listOf(Color(0xFFFFE3A0), Color(0xFFC99A4A))), RoundedCornerShape(8.dp))
                                .border(2.dp, Color(0xFF6E4422), RoundedCornerShape(8.dp)).padding(horizontal = 34.dp, vertical = 14.dp)) {
                                Text("Cerrando el juego…", color = Color(0xFF2A1C14), fontSize = 28.sp, fontFamily = DisplayFont, fontWeight = FontWeight.Bold)
                            }
                        }
                        // 4. Mínimo: abajo a la derecha, como una pantalla de carga.
                        4 -> Row(Modifier.align(Alignment.BottomEnd).padding(32.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(progress = { 0.7f }, color = gold, trackColor = Color(0x22FFFFFF), strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Cerrando…", color = ink, fontSize = 20.sp, fontFamily = DisplayFont)
                        }
                        // 5. La carátula de fondo, oscurecida, con el texto encima.
                        5 -> Box(Modifier.fillMaxSize()) {
                            Box(Modifier.fillMaxSize().alpha(0.6f)) {
                                coil3.compose.AsyncImage(coil3.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current).data(g.coverUrl).crossfade(false).build(), null, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().blur(18.dp))
                            }
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color(0xBB16100C)))))
                            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Cerrando el juego…", color = ink, fontSize = 30.sp, fontFamily = DisplayFont, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(14.dp))
                                LinearProgressIndicator(progress = { 0.6f }, color = gold, trackColor = Color(0x33FFFFFF), modifier = Modifier.width(220.dp))
                            }
                        }
                        // 6. El logo de Repisa: «Volviendo a Repisa».
                        6 -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Repisa", color = gold, fontSize = 54.sp, fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold)
                            Text("Cerrando el juego y volviendo a tu repisa…", color = muted, fontSize = 17.sp)
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                repeat(3) { i -> Box(Modifier.size(10.dp).background(if (i == 1) gold else gold.copy(alpha = 0.4f), CircleShape)) }
                            }
                        }
                    }
                }
            }
        }
        File(out).mkdirs()
        for (i in 1..6) {
            compose.runOnUiThread { v = i }
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(2000); repeat(40) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(50) }
            val view = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { view.draw(Canvas(bmp)) }
            File(out, "cerrando_$i.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
