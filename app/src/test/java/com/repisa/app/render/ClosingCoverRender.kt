package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import com.repisa.app.launch.ClosingCover
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** La pantalla «Cerrando…» de verdad (la del servicio de cierre), tal como sale en la pantalla de arriba. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class ClosingCoverRender {
    @Test fun real() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.closing") == null) return
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        activity.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").commit()
        com.repisa.app.i18n.L10n.init(activity.applicationContext)
        val games = listOf(
            "Persona 4 Golden" to "https://cdn.cloudflare.steamstatic.com/steam/apps/1113000/library_600x900.jpg",
            "Batman: Arkham City – Game of the Year Edition" to "https://cdn.cloudflare.steamstatic.com/steam/apps/200260/library_600x900.jpg",
            "Pokémon Esmeralda" to null,
        )
        File(out).mkdirs()
        games.forEachIndexed { i, (t, u) ->
            val v = ClosingCover(com.repisa.app.i18n.L10n.localize(activity), t, u)
            activity.setContentView(v)
            repeat(80) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(40) }
            val root = activity.window.decorView
            val bmp = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
            root.draw(Canvas(bmp))
            File(out, "real_${i + 1}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            v.release()
        }
    }
}
