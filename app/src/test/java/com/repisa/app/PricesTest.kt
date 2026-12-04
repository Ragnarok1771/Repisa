package com.repisa.app

import com.repisa.app.data.PriceHistory
import com.repisa.app.data.PricePoint
import com.repisa.app.sources.Prices
import com.repisa.app.sources.RegionPrice
import com.repisa.app.sources.StoreDeal
import com.repisa.app.sources.WishItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class PricesTest {
    private val rates = mapOf("USD" to 1.0, "CLP" to 950.0, "EUR" to 0.9, "BRL" to 5.0, "JPY" to 150.0)

    @Test fun convertsThroughTheDollar() {
        assertEquals(950.0, Prices.convert(1.0, "USD", "CLP", rates)!!, 0.001)
        assertEquals(950.0, Prices.convert(0.9, "EUR", "CLP", rates)!!, 0.001)
        assertEquals(12.34, Prices.convert(12.34, "CLP", "CLP", emptyMap())!!, 0.0) // misma moneda: sin cambio
        assertNull(Prices.convert(1.0, "XXX", "CLP", rates))
    }

    @Test fun tableIsCheapestFirstAndMarksTheCheapest() {
        val regions = listOf(
            RegionPrice("CL", "CLP", 2030000, 2030000, 0, "$20.300"),   // 21,37 USD
            RegionPrice("BR", "BRL", 12450, 12450, 0, "R$ 124,50"),     // 24,90 USD
            RegionPrice("JP", "JPY", 430000, 430000, 0, "¥ 4,300"),      // 28,67 USD
            RegionPrice("XX", "ZZZ", 100, 100, 0, "?"),                  // sin cambio: al final
            RegionPrice("US", "USD", 1049, 2999, 65, "$10.49"),
        )
        val t = Prices.table(regions, "CLP", rates)
        assertEquals(listOf("US", "CL", "BR", "JP", "XX"), t.map { it.region.country })
        assertTrue(t[0].cheapest); assertTrue(t.drop(1).none { it.cheapest })
        assertNull(t.last().converted)
        assertEquals(20300.0, t[1].converted!!, 0.01) // los céntimos de CLP también son /100
    }

    @Test fun formatsWithEachCurrencyDecimals() {
        val es = Locale.forLanguageTag("es-CL")
        assertTrue(Prices.format(20300.0, "CLP", es).let { it.contains("20.300") && !it.contains(",") })
        assertTrue(Prices.format(10.5, "USD", Locale.US).contains("10.50"))
        assertTrue(Prices.format(4300.0, "JPY", Locale.US).let { it.contains("4,300") && !it.contains(".") })
    }

    @Test fun currencyOfPrefersTheSteamOne() {
        assertEquals("USD", Prices.currencyOf("AR", listOf(RegionPrice("AR", "USD", 1, 1, 0, "")))) // Steam vende en dólares allí
        assertEquals("CLP", Prices.currencyOf("CL"))
        assertEquals("EUR", Prices.currencyOf("DE"))
    }

    @Test fun dealDiscountAndUrl() {
        val d = StoreDeal(25, 7.49, 29.99, "abc%3D")
        assertEquals(75, d.discount)
        assertEquals("Epic Games Store", d.store)
        assertEquals("https://www.cheapshark.com/redirect?dealID=abc%3D", d.url)
        assertEquals(0, StoreDeal(1, 29.99, 29.99, "x").discount)
    }

    private fun w(id: Long, cents: Long?, pct: Int = 0) = WishItem(id, "J$id", priceCents = cents, price = cents?.let { "$" + it / 100 }, discountPct = pct)

    @Test fun historyOnlyRecordsChanges() {
        val a = PriceHistory.append(emptyMap(), listOf(w(1, 2000), w(2, null)), "CL", 1)
        assertEquals(1, a[1L]!!.size); assertNull(a[2L]) // sin precio no se anota
        assertSame(a, PriceHistory.append(a, listOf(w(1, 2000)), "CL", 2)) // igual: nada que guardar
        val b = PriceHistory.append(a, listOf(w(1, 1000, 50)), "CL", 3)
        val c = PriceHistory.append(b, listOf(w(1, 1000, 50)), "US", 4) // otro país: otro punto
        assertEquals(listOf(1L, 3L, 4L), c[1L]!!.map { it.at })
        assertEquals(1000L, PriceHistory.lowest(c[1L]!!, "CL")!!.cents)
        assertNull(PriceHistory.lowest(c[1L]!!, "BR"))
    }

    @Test fun historyIsCapped() {
        var h: Map<Long, List<PricePoint>> = emptyMap()
        repeat(PriceHistory.MAX + 10) { i -> h = PriceHistory.append(h, listOf(w(1, 1000L + i)), "CL", i.toLong()) }
        assertEquals(PriceHistory.MAX, h[1L]!!.size)
        assertEquals((PriceHistory.MAX + 9).toLong(), h[1L]!!.last().at)
    }
}
