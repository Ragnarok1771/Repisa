package com.repisa.app.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.repisa.app.R
import com.repisa.app.RepisaActivity
import com.repisa.app.RepisaApp
import com.repisa.app.data.PricePoint
import com.repisa.app.i18n.L10n
import com.repisa.app.sources.PriceReport
import com.repisa.app.sources.RegionPrice
import com.repisa.app.sources.StoreDeal
import com.repisa.app.sources.WishItem
import com.repisa.app.ui.LibraryViewModel
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Ficha de precios de la lista de deseos en la pantalla de arriba de la Thor, con precios reales guardados en
 * -Drender.pricesData=DIR (990080.json, cyberpunk.json) y -Drender.prices=1.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "es-w960dp-h540dp-xhdpi")
class PricesRender {
    @get:Rule val compose = createEmptyComposeRule()

    private fun settle(ms: Long = 400) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(50) }
        compose.waitForIdle()
    }

    private fun load(f: File, appId: Long): Pair<PriceReport, Map<String, Double>> {
        val o = Json.parseToJsonElement(f.readText()).jsonObject
        val regions = o["regions"]!!.jsonArray.map { r ->
            val a = r as JsonArray
            fun s(i: Int) = a[i].jsonPrimitive.content
            RegionPrice(s(0), s(1), s(2).toLong(), s(3).toLong(), s(4).toInt(), s(5), s(6).ifBlank { null })
        }
        val deals = o["deals"]!!.jsonArray.map { d ->
            val m = d as JsonObject
            fun s(k: String) = m[k]!!.jsonPrimitive.content
            StoreDeal(s("storeID").toInt(), s("price").toDouble(), s("retailPrice").toDouble(), s("dealID"))
        }.sortedBy { it.usd }
        val low = o["low"]!!.jsonObject
        val rates = o["rates"]!!.jsonObject.mapValues { it.value.jsonPrimitive.content.toDouble() }
        return PriceReport(appId, regions, deals, low["price"]!!.jsonPrimitive.content.toDouble(),
            low["date"]!!.jsonPrimitive.content.toLong() * 1000, System.currentTimeMillis()) to rates
    }

    @Test fun render() {
        val out = System.getProperty("render.out") ?: return
        if (System.getProperty("render.prices") == null) return
        val dir = File(System.getProperty("render.pricesData")!!)
        val app = ApplicationProvider.getApplicationContext<RepisaApp>()
        GoneTour.write(app)
        L10n.init(app)
        val scenario = ActivityScenario.launch(RepisaActivity::class.java)
        settle(20000)
        val vm = app.library()
        File(out).mkdirs()
        fun shot(name: String) = scenario.onActivity { a ->
            val v = a.window.decorView
            val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            v.draw(c)
            drawOtherWindows(v, c)
            File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        val hog = WishItem(990080, "Hogwarts Legacy", null, priceCents = 399900, price = "CLP$ 3.999", originalPrice = "CLP$ 39.999", discountPct = 90)
        val cp = WishItem(1091500, "Cyberpunk 2077", null, priceCents = 3099000, price = "CLP$ 30.990") // de hace horas: la ficha muestra el recién consultado
        val (hr, rates) = load(File(dir, "990080.json"), 990080)
        val history = listOf(
            PricePoint(now - 120 * day, 3999900, "CLP$ 39.999", 0, "CL"),
            PricePoint(now - 98 * day, 1199900, "CLP$ 11.999", 70, "CL"),
            PricePoint(now - 84 * day, 3999900, "CLP$ 39.999", 0, "CL"),
            PricePoint(now - 40 * day, 799900, "CLP$ 7.999", 80, "CL"),
            PricePoint(now - 26 * day, 3999900, "CLP$ 39.999", 0, "CL"),
            PricePoint(now - 2 * day, 399900, "CLP$ 3.999", 90, "CL"),
        )
        scenario.onActivity {
            vm.wishlist.value = listOf(hog, cp)
            vm.setPriceCurrency(null)
            vm.showPricesForTest(LibraryViewModel.PriceView(hog, "CL", hr, history, loading = false), rates)
        }
        settle(2500)
        shot("1_ficha_clp")
        compose.onNode(hasText("🏪 " + L10n.s(R.string.price_stores))).performTouchInput { swipeUp(startY = bottom - 5f, endY = top - 900f, durationMillis = 400) }; settle(1500)
        shot("1b_historial_rebajas")
        compose.onNode(hasText("💱 " + L10n.s(R.string.price_currency) + ": ", substring = true)).performClick(); settle(1200)
        shot("2_elegir_moneda")
        compose.onNode(hasText("USD · ", substring = true)).performClick(); settle(1500)
        shot("3_ficha_usd")
        val (cr, _) = load(File(dir, "cyberpunk.json"), 1091500)
        scenario.onActivity {
            vm.setPriceCurrency("EUR")
            vm.showPricesForTest(LibraryViewModel.PriceView(cp, "CL", cr, emptyList(), loading = false), rates)
        }
        settle(2000)
        shot("4_cyberpunk_eur_sin_epic")
        scenario.onActivity {
            vm.setPriceCurrency(null)
            vm.showPricesForTest(LibraryViewModel.PriceView(cp, "CL", null, emptyList(), loading = true), rates)
        }
        settle(1200)
        shot("5_cargando")
    }
}
