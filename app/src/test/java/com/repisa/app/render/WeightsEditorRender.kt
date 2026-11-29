package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.repisa.app.data.Settings
import com.repisa.app.model.Criterion
import com.repisa.app.ui.RepisaTheme
import com.repisa.app.ui.WeightsEditor
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class WeightsEditorRender {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /** La General de serie de antes (sin tocar) pasa sola a los 8 aspectos; una editada se respeta. */
    @Test fun migration() {
        val ctx = compose.activity
        ctx.getSharedPreferences("repisa", 0).edit().putString("language", "es-ES").commit()
        com.repisa.app.i18n.L10n.init(ctx.applicationContext)
        val s = Settings(ctx)
        val t = com.repisa.app.ui.loadTemplates(s)
        assertEquals(8, t.first().criteria.size)
        assertEquals(100, t.first().criteria.sumOf { it.weight.toInt() })
        // Una General editada no se toca.
        val s2 = ctx.getSharedPreferences("repisa", 0).edit().clear().putString("language", "es-ES").commit()
        val edited = listOf(com.repisa.app.model.RatingTemplate("General", listOf(Criterion("El cielo", 100f, 0f))))
        com.repisa.app.ui.saveTemplates(Settings(ctx), edited)
        assertEquals("El cielo", com.repisa.app.ui.loadTemplates(Settings(ctx)).first().criteria.single().name)
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.weights") == null) return
        com.repisa.app.i18n.L10n.init(compose.activity.applicationContext)
        val list = mutableStateListOf<Criterion>().apply { addAll(com.repisa.app.model.DefaultCriteria) }
        compose.setContent {
            RepisaTheme {
                Column(Modifier.fillMaxSize().background(Color(0xFF1E1612)).padding(24.dp).verticalScroll(rememberScrollState())) {
                    WeightsEditor(list)
                }
            }
        }
        compose.waitForIdle()
        val v = compose.activity.window.decorView
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { v.draw(Canvas(bmp)) }
        File(out).mkdirs()
        File(out, "pesos_real.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
