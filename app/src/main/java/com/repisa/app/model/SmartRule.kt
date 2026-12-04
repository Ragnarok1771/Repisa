package com.repisa.app.model

import kotlinx.serialization.Serializable

/**
 * Reglas de una colección inteligente: los juegos que las cumplen entran solos y los que dejan de cumplirlas salen.
 * Cada regla vacía (null o lista vacía) no filtra nada; las que haya se cumplen todas a la vez.
 */
@Serializable
data class SmartRule(
    /** Géneros (claves internas): basta con tener uno de ellos. */
    val genres: List<String> = emptyList(),
    /** Estados (nombres de [PlayStatus]): basta con estar en uno de ellos. */
    val statuses: List<String> = emptyList(),
    /** Marcas («Nintendo», «Sony», «PC»...): basta con ser de una de ellas. */
    val makers: List<String> = emptyList(),
    /** Duración máxima en horas según HowLongToBeat (historia); los que no tienen el dato no entran. */
    val maxHours: Int? = null,
    /** Metacritic mínimo (prensa); los que no tienen nota no entran. */
    val minMetacritic: Int? = null,
    /** Meses sin jugarlo (lo jugaste alguna vez y no lo abres desde hace al menos tanto). */
    val idleMonths: Int? = null,
) {
    val isEmpty: Boolean get() = genres.isEmpty() && statuses.isEmpty() && makers.isEmpty() &&
        maxHours == null && minMetacritic == null && idleMonths == null

    /** Para filtrar muchos juegos seguidos: los conjuntos y la fecha límite se calculan una vez. */
    fun matcher(now: Long = System.currentTimeMillis()): (Game) -> Boolean {
        val g = genres.toSet(); val st = statuses.toSet(); val mk = makers.toSet()
        val idleBefore = idleMonths?.let { now - it * 30L * 86_400_000 }
        return { game ->
            (g.isEmpty() || game.genres.any { it in g }) &&
                (st.isEmpty() || game.playStatus?.name in st) &&
                (mk.isEmpty() || game.console.maker in mk) &&
                (maxHours == null || (game.hltbMain ?: Float.MAX_VALUE) <= maxHours) &&
                (minMetacritic == null || (game.metascore ?: -1) >= minMetacritic) &&
                (idleBefore == null || (game.lastPlayedAny ?: Long.MAX_VALUE) < idleBefore)
        }
    }

    companion object {
        /** Las duraciones que se pueden elegir (la última posición del deslizador es «sin límite»). */
        val HOURS_STEPS = listOf(5, 10, 15, 20, 30, 40, 50, 60)
        val IDLE_STEPS = listOf(1, 3, 6, 12)
    }
}
