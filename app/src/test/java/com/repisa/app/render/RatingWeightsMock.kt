package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.ui.DisplayFont
import com.repisa.app.ui.RepisaTheme
import com.repisa.app.ui.roomBackground
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.roundToInt

/** Maqueta: los pesos de la plantilla con barritas (la suma nunca pasa de 100 %). -Drender.out=... -Drender.weights=1 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class RatingWeightsMock {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val gold = Color(0xFFFFD27A); private val muted = Color(0xFFBFA98A)
    private val palette = listOf(0xFFE57373, 0xFFFFB74D, 0xFFFFD54F, 0xFF81C784, 0xFF4DB6AC, 0xFF64B5F6, 0xFF9575CD, 0xFFF06292).map { Color(it) }

    data class C(val name: String, val w: Int)

    @Composable private fun Mock(scroll: ScrollState, crit: SnapshotStateList<C>) {
        val total = crit.sumOf { it.w }
        Box(Modifier.fillMaxSize().roomBackground()) {
            Box(Modifier.fillMaxSize().background(Color(0x99000000)))
            Column(Modifier.fillMaxSize().padding(16.dp).background(Color(0xFF1E1612), RoundedCornerShape(14.dp)).padding(16.dp)) {
                Text("Ajustes de Mis calificaciones", color = gold, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFamily = DisplayFont)
                Column(Modifier.weight(1f).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Spacer(Modifier.height(6.dp))
                    Text("Escala de la nota", color = Color.White, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("0–5", "0–10", "0–100").forEachIndexed { i, s -> FilterChip(i == 1, {}, { Text(s) }) }
                    }
                    Text("Plantillas", color = Color.White, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(true, {}, { Text("General") }); FilterChip(false, {}, { Text("RPG") }); FilterChip(false, {}, { Text("Plataformas") })
                        AssistChip({}, { Text("＋ Nueva plantilla") })
                    }
                    OutlinedTextField("General", {}, label = { Text("Nombre de la plantilla") }, singleLine = true, modifier = Modifier.width(360.dp))

                    // ---- Lo nuevo: reparto del peso con barritas ----
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reparto del peso", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        val left = 100 - total
                        Text(if (left == 0) "✓ 100 % repartido" else "Quedan $left % por repartir",
                            color = if (left == 0) Color(0xFF81C784) else gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton({}) { Text("⚖ Repartir por igual", color = Color.White, fontSize = 13.sp) }
                    }
                    // Barra con el reparto entero: un color por aspecto y gris lo que queda libre.
                    Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)).background(Color(0x22FFFFFF))) {
                        crit.forEachIndexed { i, c -> if (c.w > 0) Box(Modifier.weight(c.w.toFloat()).fillMaxHeight().background(palette[i % palette.size])) }
                        if (total < 100) Spacer(Modifier.weight((100 - total).toFloat()))
                    }
                    Text("Mueve cada barrita para darle más o menos peso. La suma nunca pasa del 100 %: si ya está todo repartido, " +
                        "baja otra antes de subir esta.", color = muted, fontSize = 12.sp)
                    crit.forEachIndexed { i, c ->
                        val others = total - c.w
                        Row(Modifier.fillMaxWidth().background(Color(0x22FFFFFF), RoundedCornerShape(10.dp)).padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(12.dp).background(palette[i % palette.size], RoundedCornerShape(3.dp)))
                            Spacer(Modifier.width(10.dp))
                            Text(c.name, color = Color.White, fontSize = 15.sp, modifier = Modifier.width(220.dp)
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 7.dp))
                            Spacer(Modifier.width(12.dp))
                            Slider(c.w.toFloat(), { v -> crit[i] = c.copy(w = v.roundToInt().coerceAtMost(100 - others)) }, valueRange = 0f..100f,
                                modifier = Modifier.weight(1f).height(40.dp),
                                colors = SliderDefaults.colors(thumbColor = gold, activeTrackColor = gold, inactiveTrackColor = Color(0x33FFFFFF)))
                            Text("${c.w} %", color = gold, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp).padding(start = 10.dp))
                            IconButton({}) { Icon(Icons.Default.Delete, null, tint = Color(0xFFE57373)) }
                        }
                    }
                    OutlinedButton({}) { Icon(Icons.Default.Add, null, tint = Color.White); Text(" Añadir aspecto", color = Color.White) }
                    TextButton({}) { Text("Borrar plantilla", color = Color(0xFFE57373)) }
                }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton({}) { Text("Restaurar plantilla") }
                    Spacer(Modifier.weight(1f))
                    TextButton({}) { Text("Cerrar") }
                    Button({}) { Text("Guardar") }
                }
            }
        }
    }

    @Test fun mock() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.weights") == null) return
        val names = listOf("Jugabilidad", "Historia y narrativa", "Diseño del juego", "Contenido y progresión",
            "Dirección artística", "Música y sonido", "Apartado técnico", "Experiencia personal")
        val equal = listOf(13, 13, 13, 13, 12, 12, 12, 12)
        val crit = mutableStateListOf<C>().apply { addAll(names.zip(equal) { n, w -> C(n, w) }) }
        lateinit var scroll: ScrollState
        compose.setContent { scroll = rememberScrollState(); RepisaTheme { Mock(scroll, crit) } }
        File(out).mkdirs()
        fun shot(name: String) {
            compose.waitForIdle()
            val v = compose.activity.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { v.draw(Canvas(bmp)) }
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        compose.runOnUiThread { runBlocking { scroll.scrollTo(250) } }
        shot("pesos_1")
        compose.runOnUiThread { runBlocking { scroll.scrollTo(scroll.maxValue) } }
        shot("pesos_2")
        // Con un reparto distinto y 10 % libre, para ver el aviso.
        val custom = listOf(25, 15, 15, 10, 10, 5, 5, 5)
        compose.runOnUiThread { custom.forEachIndexed { i, w -> crit[i] = crit[i].copy(w = w) }; runBlocking { scroll.scrollTo(250) } }
        shot("pesos_3")
    }
}
