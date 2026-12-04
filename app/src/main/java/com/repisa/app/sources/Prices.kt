package com.repisa.app.sources

import com.repisa.app.data.Http
import com.repisa.app.data.arr
import com.repisa.app.data.get
import com.repisa.app.data.int
import com.repisa.app.data.long
import com.repisa.app.data.obj
import com.repisa.app.data.str
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.Serializable
import okhttp3.Request
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Precio de un juego en la tienda de Steam de un país (en céntimos de su moneda). */
@Serializable
data class RegionPrice(
    val country: String,
    val currency: String,
    val cents: Long,
    val initialCents: Long,
    val discount: Int,
    val text: String,
    val initialText: String? = null,
)

/** Oferta de una tienda según CheapShark (precios de EE. UU., en dólares). */
@Serializable
data class StoreDeal(val storeId: Int, val usd: Double, val retailUsd: Double, val dealId: String) {
    val discount: Int get() = if (retailUsd > 0 && usd < retailUsd) Math.round((1 - usd / retailUsd) * 100).toInt() else 0
    val url: String get() = "https://www.cheapshark.com/redirect?dealID=$dealId"
    val store: String get() = Prices.storeName(storeId)
}

/** Todo lo que se sabe del precio de un juego al abrir su ficha. */
@Serializable
data class PriceReport(
    val appId: Long,
    val regions: List<RegionPrice> = emptyList(),
    val deals: List<StoreDeal> = emptyList(),
    /** Precio más bajo de la historia en cualquier tienda (CheapShark, dólares) y cuándo fue (epoch ms). */
    val lowestUsd: Double? = null,
    val lowestAt: Long? = null,
    val checkedAt: Long = 0,
)

/**
 * Precios para la ficha de la lista de deseos. SteamDB no deja que otras apps lean sus datos, así que se usan
 * fuentes abiertas: la propia tienda de Steam (un país cada vez), CheapShark (otras tiendas y mínimo histórico)
 * y open.er-api.com (cambio de moneda).
 */
object Prices {
    /** Países de la tabla: los de Latinoamérica primero y luego regiones con precios muy distintos. */
    val COUNTRIES = listOf("CL", "AR", "BR", "MX", "CO", "PE", "US", "CA", "GB", "DE", "PL", "TR", "UA", "KZ", "IN", "ID", "CN", "JP", "KR", "AU")

    /** Monedas del selector (las de Steam y algunas más comunes). */
    val CURRENCIES = listOf("CLP", "USD", "EUR", "ARS", "BRL", "MXN", "COP", "PEN", "UYU", "GBP", "CAD", "AUD", "NZD", "JPY",
        "KRW", "CNY", "INR", "IDR", "PLN", "TRY", "UAH", "KZT", "CHF", "NOK", "SEK", "ZAR", "PHP", "THB", "SGD", "HKD")

    /** Identificación que CheapShark pide para dejar consultar. */
    private const val UA = "Repisa/0.15 (+https://github.com/Ragnarok1771/Repisa)"

    const val EPIC = 25
    const val STEAM = 1
    const val GOG = 7
    private val STORES = mapOf(1 to "Steam", 2 to "GamersGate", 3 to "Green Man Gaming", 7 to "GOG", 11 to "Humble Store",
        13 to "Ubisoft Store", 15 to "Fanatical", 21 to "WinGameStore", 23 to "GameBillet", 25 to "Epic Games Store",
        27 to "Gamesplanet", 30 to "IndieGala", 31 to "Blizzard", 32 to "AllYouPlay", 35 to "DreamGame")
    fun storeName(id: Int) = STORES[id] ?: "Tienda $id"

    /**
     * Precio en Steam de cada país (4 a la vez y con un reintento: la tienda frena las ráfagas). Lista vacía = Steam
     * respondió pero no lo vende (gratis o sin precio); si no respondió ningún país, lanza la excepción.
     */
    suspend fun regions(appId: Long, countries: List<String>): List<RegionPrice> = coroutineScope {
        val gate = Semaphore(4)
        val answered = java.util.concurrent.atomic.AtomicBoolean(false)
        countries.distinct().map { cc ->
            async {
                gate.withPermit {
                    repeat(2) { attempt ->
                        if (attempt > 0) delay(1500)
                        val r = runCatching {
                            val po = Http.getJson("https://store.steampowered.com/api/appdetails?appids=$appId&filters=price_overview&cc=${cc.lowercase()}")["$appId"]["data"]["price_overview"]
                                ?: return@runCatching null // gratis o sin venta en ese país
                            RegionPrice(cc, po["currency"].str ?: return@runCatching null, po["final"].long ?: return@runCatching null,
                                po["initial"].long ?: 0, po["discount_percent"].int ?: 0, po["final_formatted"].str.orEmpty(),
                                po["initial_formatted"].str?.ifBlank { null })
                        }
                        r.exceptionOrNull()?.let { if (it is kotlinx.coroutines.CancellationException) throw it }
                        if (r.isSuccess) { answered.set(true); return@withPermit r.getOrNull() }
                    }
                    null
                }
            }
        }.awaitAll().filterNotNull().also { if (!answered.get()) throw java.io.IOException("Steam no responde") }
    }

    private fun cheapShark(url: String) = Request.Builder().url(url).header("User-Agent", UA).build()

    /** Ofertas de otras tiendas y mínimo histórico (null si CheapShark no conoce el juego o no responde). */
    suspend fun deals(appId: Long): Triple<List<StoreDeal>, Double?, Long?>? = runCatching {
        val id = Http.getJson(cheapShark("https://www.cheapshark.com/api/1.0/games?steamAppID=$appId")).arr
            .firstOrNull()?.get("gameID")?.str ?: return@runCatching null
        val g = Http.getJson(cheapShark("https://www.cheapshark.com/api/1.0/games?id=$id"))
        val deals = g["deals"].arr.mapNotNull { d ->
            StoreDeal(d["storeID"].str?.toIntOrNull() ?: return@mapNotNull null, d["price"].str?.toDoubleOrNull() ?: return@mapNotNull null,
                d["retailPrice"].str?.toDoubleOrNull() ?: 0.0, d["dealID"].str ?: return@mapNotNull null)
        }.sortedBy { it.usd }
        val low = g["cheapestPriceEver"]
        Triple(deals, low["price"].str?.toDoubleOrNull(), low["date"].long?.times(1000))
    }.getOrNull()

    /** Cambio de 1 USD a cada moneda (open.er-api.com, se actualiza una vez al día). */
    suspend fun rates(): Map<String, Double> {
        val r = Http.getJson("https://open.er-api.com/v6/latest/USD")
        return r["rates"].obj.mapNotNull { (k, v) -> v.str?.toDoubleOrNull()?.let { k to it } }.toMap()
    }

    /** [amount] en [from] pasado a [to] (null si falta alguno de los cambios). */
    fun convert(amount: Double, from: String, to: String, rates: Map<String, Double>): Double? {
        if (from == to) return amount
        val a = rates[from]?.takeIf { it > 0 } ?: return null
        val b = rates[to] ?: return null
        return amount / a * b
    }

    /** La moneda de un país (la de su tienda de Steam si la tabla ya la trajo; si no, la oficial). */
    fun currencyOf(country: String, regions: List<RegionPrice> = emptyList()): String =
        regions.firstOrNull { it.country == country }?.currency
            ?: runCatching { Currency.getInstance(Locale("", country)).currencyCode }.getOrNull() ?: "USD"

    /** Importe con el símbolo y los decimales propios de la moneda (CLP sin decimales, USD con dos...). */
    fun format(amount: Double, currency: String, locale: Locale = Locale.getDefault()): String = runCatching {
        val c = Currency.getInstance(currency)
        NumberFormat.getCurrencyInstance(locale).apply {
            this.currency = c
            minimumFractionDigits = c.defaultFractionDigits.coerceAtLeast(0)
            maximumFractionDigits = c.defaultFractionDigits.coerceAtLeast(0)
        }.format(amount)
    }.getOrElse { String.format(locale, "%.2f %s", amount, currency) }

    /** Fila de la tabla: el precio del país y lo que es en tu moneda. */
    data class Row(val region: RegionPrice, val converted: Double?, val cheapest: Boolean)

    /** Ordena la tabla de más barato a más caro en tu moneda (sin cambio conocido, al final) y marca el más barato. */
    fun table(regions: List<RegionPrice>, to: String, rates: Map<String, Double>): List<Row> {
        val rows = regions.map { Row(it, convert(it.cents / 100.0, it.currency, to, rates), false) }
            .sortedWith(compareBy<Row> { it.converted == null }.thenBy { it.converted ?: 0.0 })
        val min = rows.firstOrNull()?.converted ?: return rows
        return rows.map { if (it.converted == min) it.copy(cheapest = true) else it }
    }
}
