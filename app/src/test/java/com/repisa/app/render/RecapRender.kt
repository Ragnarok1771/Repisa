package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.data.Recaps
import com.repisa.app.i18n.L10n
import com.repisa.app.ui.RecapFilter
import com.repisa.app.ui.RecapOverlay
import com.repisa.app.ui.RecapTiming
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.random.Random

/** «La última vez en…» en la pantalla de abajo de la Thor, fotograma a fotograma y con cada filtro (-Drender.recap=1). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w415dp-h477dp-xhdpi")
class RecapRender {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    /** Una «captura de juego» inventada: cielo, sol, colinas, un personaje y la barra de vida. */
    private fun scene(seed: Int): Bitmap {
        val w = 1280; val h = 720
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val r = Random(seed)
        val skies = listOf(0xFF6EC6FF.toInt() to 0xFFFFF3C4.toInt(), 0xFF2B1055.toInt() to 0xFFD76D77.toInt(),
            0xFF0F2027.toInt() to 0xFF2C5364.toInt(), 0xFFFF9966.toInt() to 0xFFFF5E62.toInt(), 0xFF56AB2F.toInt() to 0xFFA8E063.toInt())
        val (top, bottom) = skies[seed % skies.size]
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), Paint().apply { shader = LinearGradient(0f, 0f, 0f, h.toFloat(), top, bottom, Shader.TileMode.CLAMP) })
        c.drawCircle(200f + r.nextInt(900), 160f, 70f, Paint().apply { color = 0xFFFFF59D.toInt() })
        repeat(3) { k ->
            val p = Paint().apply { color = listOf(0xFF2E7D32.toInt(), 0xFF388E3C.toInt(), 0xFF1B5E20.toInt())[k]; isAntiAlias = true }
            val path = android.graphics.Path().apply {
                moveTo(0f, h * (0.62f + 0.08f * k))
                var x = 0f
                while (x <= w) { lineTo(x, h * (0.58f + 0.08f * k) + 40f * kotlin.math.sin((x + seed * 90 + k * 40) / 140f)); x += 20f }
                lineTo(w.toFloat(), h.toFloat()); lineTo(0f, h.toFloat()); close()
            }
            c.drawPath(path, p)
        }
        val px = 300f + r.nextInt(600)
        c.drawRect(px, 430f, px + 50f, 520f, Paint().apply { color = 0xFFD32F2F.toInt() })
        c.drawCircle(px + 25f, 410f, 26f, Paint().apply { color = 0xFFFFCC80.toInt() })
        c.drawRoundRect(30f, 30f, 430f, 80f, 12f, 12f, Paint().apply { color = 0xAA000000.toInt() })
        c.drawRect(44f, 46f, 44f + 360f * (0.4f + 0.6f * r.nextFloat()), 64f, Paint().apply { color = 0xFF66BB6A.toInt() })
        return b
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.recap") == null) return
        L10n.init(ApplicationProvider.getApplicationContext())
        File(out).mkdirs()
        val base = System.currentTimeMillis()
        val shots = (0 until 5).map { scene(it) to base - 3 * 86_400_000L + it * 18 * 60_000L }
        fun loaded() = Recaps.Loaded("Pokémon Rojo Fuego", shots.first().second, shots.last().second, shots)
        // Cada fotograma: un recuerdo «empezado hace t ms» (el reloj es el de la consola, como en las dos pantallas).
        var show by androidx.compose.runtime.mutableStateOf<com.repisa.app.ui.RecapPlayer.Show?>(null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFF2A1C14))) {
                Text("(panel de la partida)", color = androidx.compose.ui.graphics.Color.White)
                show?.let { s -> androidx.compose.runtime.key(s) { RecapOverlay(s) {} } }
            }
        }
        fun shot(name: String) {
            compose.runOnIdle {}
            compose.runOnUiThread {
                val v = compose.activity.window.decorView
                val img = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
                v.draw(Canvas(img))
                File(out, "$name.png").outputStream().use { img.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        fun at(t: Long, name: String, filter: RecapFilter = RecapFilter.BW, title: String = "Fire Emblem: Three Houses", n: Int = 4) {
            val l = Recaps.Loaded(title, shots.first().second, shots.last().second, shots.take(n))
            show = com.repisa.app.ui.RecapPlayer.Show(l, android.os.SystemClock.uptimeMillis() - t, filter)
            compose.mainClock.advanceTimeBy(32)
            shot(name)
        }
        val i = RecapTiming.INTRO; val s = RecapTiming.SHOT
        at(700, "1_la_ultima_vez_en")
        at(i + 700, "2_primera_foto")
        at(i + s + RecapTiming.FADE / 2, "3_fundido_entre_dos")
        at(i + 2 * s + 1200, "4_tercera_foto_moviendose")
        at(i + 4 * s + RecapTiming.COLOR / 2, "5_vuelve_el_color")
        at(RecapTiming.total(4) - RecapTiming.OUT / 2, "6_se_funde_en_el_panel")
        for (f in listOf(RecapFilter.SEPIA, RecapFilter.VINTAGE, RecapFilter.COLOR)) at(i + 700, "7_filtro_" + f.key, f)
        // Nombres largos: la letra se achica hasta caber en dos líneas arriba.
        at(i + 700, "8_nombre_largo", title = "Umamusume: Pretty Derby – Party Dash (Edición Deluxe)")
        at(i + 700, "9_nombre_muy_largo", title = "The Legend of Heroes: Trails of Cold Steel IV – The End of Saga (Edición Coleccionista)")
        println("RECAP total con 4 fotos: ${RecapTiming.total(4)} ms, con 3: ${RecapTiming.total(3)} ms")
    }
}
