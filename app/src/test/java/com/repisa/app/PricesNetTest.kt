package com.repisa.app

import com.repisa.app.sources.Prices
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

/** Consulta real de precios (solo con -Drender.net=1: necesita internet). */
class PricesNetTest {
    @Test fun live() {
        if (System.getProperty("render.net") == null) return
        runBlocking {
            val t0 = System.currentTimeMillis()
            val regions = Prices.regions(990080, listOf("CL") + Prices.COUNTRIES)
            val deals = Prices.deals(990080)
            val rates = Prices.rates()
            println("NET ${System.currentTimeMillis() - t0} ms · ${regions.size} países · ${deals?.first?.size} tiendas · mínimo ${deals?.second} · ${rates.size} monedas")
            Prices.table(regions, "CLP", rates).take(5).forEach { println("NET ${it.region.country} ${it.region.text} -> ${it.converted?.let { c -> Prices.format(c, "CLP") }} ${if (it.cheapest) "🏆" else ""}") }
            assertTrue(regions.size >= 15); assertTrue(rates.containsKey("CLP"))
            // Juego gratis: Steam responde, pero sin precio (lista vacía, no error).
            println("NET gratis: " + Prices.regions(570, listOf("CL", "US")).size)
        }
    }
}
