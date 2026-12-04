package com.repisa.app.data

import android.content.Context
import com.repisa.app.sources.WishItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import java.io.File

/** Un precio visto por Repisa en tu tienda de Steam (solo se anota cuando cambia). */
@Serializable
data class PricePoint(val at: Long, val cents: Long, val text: String, val discount: Int = 0, val country: String = "")

/**
 * Historial de precios de la lista de deseos que va guardando Repisa en cada revisión (al abrir la app y cada 6 horas
 * en segundo plano). Así hay historial de descuentos y un «mínimo que he visto» en tu moneda aunque las fuentes
 * abiertas no lo den.
 */
class PriceHistory(context: Context) {
    private val file = File(context.filesDir, "price_history.json")
    private val serializer = MapSerializer(Long.serializer(), ListSerializer(PricePoint.serializer()))

    suspend fun load(): Map<Long, List<PricePoint>> = SafeFile.read(file) { Http.json.decodeFromString(serializer, it) } ?: emptyMap()

    /** Anota los precios de [items] que cambiaron y lo guarda. Devuelve el historial nuevo. */
    suspend fun record(items: List<WishItem>, country: String, now: Long = System.currentTimeMillis()): Map<Long, List<PricePoint>> {
        val old = load()
        val fresh = append(old, items, country, now)
        if (fresh !== old) SafeFile.write(file, Http.json.encodeToString(serializer, fresh))
        return fresh
    }

    companion object {
        /** Máximo de puntos por juego (unos años de rebajas). */
        const val MAX = 80

        /**
         * Añade un punto a cada juego cuyo precio o descuento cambió (o que no tenía ninguno). Al cambiar de país
         * también se anota (los precios no se pueden comparar). Si no cambia nada devuelve el mismo mapa.
         */
        fun append(old: Map<Long, List<PricePoint>>, items: List<WishItem>, country: String, now: Long): Map<Long, List<PricePoint>> {
            var out: MutableMap<Long, List<PricePoint>>? = null
            for (w in items) {
                val cents = w.priceCents ?: continue
                val list = old[w.appId].orEmpty()
                val last = list.lastOrNull()
                if (last != null && last.cents == cents && last.discount == w.discountPct && last.country == country) continue
                if (out == null) out = old.toMutableMap()
                out[w.appId] = (list + PricePoint(now, cents, w.price.orEmpty(), w.discountPct, country)).takeLast(MAX)
            }
            return out ?: old
        }

        /** El precio más bajo visto en [country]. */
        fun lowest(points: List<PricePoint>, country: String): PricePoint? =
            points.filter { it.country == country }.minByOrNull { it.cents }
    }
}
