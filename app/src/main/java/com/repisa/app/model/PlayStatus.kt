package com.repisa.app.model

import com.repisa.app.R
import com.repisa.app.i18n.L10n
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * En qué punto está cada juego. Cada estado tiene su color (cinta en la esquina de la caja) y su icono, para que
 * nunca se distinga solo por el color.
 */
enum class PlayStatus(private val labelRes: Int, val defaultColor: Long, val icon: String) {
    BACKLOG(R.string.status_backlog, 0xFFF4C430, "⏳"),
    PLAYING(R.string.status_playing, 0xFF4A9FE8, "▶"),
    /** Empezado y dejado un tiempo (no está terminado ni abandonado): al volver a jugarlo pasa solo a «Jugando». */
    PAUSED(R.string.status_paused, 0xFFF28C28, "⏸"),
    FINISHED(R.string.status_finished, 0xFF2E8B57, "✓"),
    COMPLETED(R.string.status_completed, 0xFF9B59B6, "★"),
    ABANDONED(R.string.status_abandoned, 0xFFE74C3C, "✕"),
    /** Juegos sin final (Fortnite, Counter-Strike...): no cuentan como pendientes; lo que dejan fuera se elige en Ajustes. */
    NOT_APPLICABLE(R.string.status_na, 0xFF8C8C8C, "∅");

    val label: String get() = L10n.s(labelRes)

    /** Su color: el que elegiste en Ajustes → Temas (Colores de los estados) o el de serie. */
    val color: Long get() = StatusRules.colors[this] ?: defaultColor

    /** ¿El icono va oscuro? (sobre colores claros, como el amarillo o un rosa pálido; si no, blanco). */
    val darkIcon: Boolean get() {
        val c = color
        val r = (c shr 16 and 0xFF) / 255.0; val g = (c shr 8 and 0xFF) / 255.0; val b = (c and 0xFF) / 255.0
        return 0.299 * r + 0.587 * g + 0.114 * b > 0.62
    }

    companion object {
        fun of(name: String?): PlayStatus? = entries.firstOrNull { it.name == name }
    }
}

/** Reglas globales de estado (ajuste «Estado automático»). */
object StatusRules {
    /** Sin estado puesto a mano: sin tiempo jugado = Pendiente; con tiempo = Jugando. */
    // Estado de Compose: al cambiar el ajuste, las cajas que lo usan se vuelven a dibujar solas.
    var auto: Boolean by androidx.compose.runtime.mutableStateOf(true)

    /** Orden de las repisas por estado (se puede cambiar en Ajustes → Pantalla). */
    val DEFAULT_ORDER = listOf(PlayStatus.PLAYING, PlayStatus.PAUSED, PlayStatus.BACKLOG, PlayStatus.FINISHED, PlayStatus.COMPLETED,
        PlayStatus.ABANDONED, PlayStatus.NOT_APPLICABLE)
    var order: List<PlayStatus> by androidx.compose.runtime.mutableStateOf(DEFAULT_ORDER)

    /** Colores elegidos para los estados (los que no estén, el de serie). Estado de Compose: al cambiar, se redibuja todo. */
    var colors: Map<PlayStatus, Long> by androidx.compose.runtime.mutableStateOf(emptyMap())

    /** «PLAYING=FF4A9FE8,PAUSED=FFF28C28» ↔ mapa (lo que no se entienda se ignora). */
    fun parseColors(saved: String?): Map<PlayStatus, Long> = saved?.split(',')?.mapNotNull { part ->
        val (k, v) = part.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
        val st = PlayStatus.of(k.trim()) ?: return@mapNotNull null
        v.trim().toLongOrNull(16)?.let { st to (it or 0xFF000000L) }
    }?.toMap().orEmpty()

    fun formatColors(map: Map<PlayStatus, Long>): String? =
        map.entries.joinToString(",") { "${it.key.name}=%08X".format(it.value) }.ifEmpty { null }

    /**
     * Lee el orden guardado («PLAYING,BACKLOG,...»). Un estado que falte (uno nuevo, como «Pausado») se pone justo
     * después del que va antes que él en el orden normal; si ese tampoco está, al final.
     */
    fun parseOrder(saved: String?): List<PlayStatus> {
        val list = saved?.split(',')?.mapNotNull { PlayStatus.of(it.trim()) }?.distinct().orEmpty().toMutableList()
        DEFAULT_ORDER.forEachIndexed { i, st ->
            if (st in list) return@forEachIndexed
            val prev = DEFAULT_ORDER.getOrNull(i - 1)?.let { list.indexOf(it) } ?: -1
            if (prev >= 0) list.add(prev + 1, st) else list.add(st)
        }
        return list
    }

}

/**
 * «Dejar fuera de…»: un ajuste de cada juego (no un estado), en cualquier estado. De serie, los Terminados, al 100 %,
 * Abandonados y No aplica quedan fuera del dado (se puede desmarcar para volver a jugarlos, como Terraria); lo demás cuenta.
 */
enum class ExcludeFrom(private val labelRes: Int, private val hintRes: Int) {
    /** No sale en Estadísticas (ni en el resumen de la pantalla de abajo). */
    STATS(R.string.exclude_stats, R.string.exclude_stats_hint),
    /** Sus horas no suman en el tiempo jugado (arriba, abajo y en Estadísticas). */
    HOURS(R.string.exclude_hours, R.string.exclude_hours_hint),
    /** No cuenta en Tu año en Repisa. */
    WRAPPED(R.string.exclude_wrapped, R.string.exclude_wrapped_hint),
    /** El dado no lo elige. */
    DICE(R.string.exclude_dice, R.string.exclude_dice_hint);

    val label: String get() = L10n.s(labelRes)
    val hint: String get() = L10n.s(hintRes)

    companion object {
        /** Los estados que de serie quedan fuera del dado (ya no se están jugando). */
        val STATUSES = setOf(PlayStatus.FINISHED, PlayStatus.COMPLETED, PlayStatus.ABANDONED, PlayStatus.NOT_APPLICABLE)
        /**
         * Sin elegir nada todavía: fuera del dado (como hasta ahora, el dado no propone lo ya terminado, al 100 %,
         * abandonado ni «No aplica»); en lo demás cuentan. Desmarcar «El dado» en su ficha deja que vuelva a salir.
         */
        fun defaultsFor(status: PlayStatus?): Set<ExcludeFrom> = if (status in STATUSES) setOf(DICE) else emptySet()
    }
}

/** Dónde queda fuera ahora: lo elegido en su ficha o, si no elegiste nada, lo de serie para su estado. */
val Game.exclusions: Set<ExcludeFrom>
    get() {
        // Lo que elegiste en su ficha vale en cualquier estado; sin elegir nada, lo de serie según el estado.
        return excludeFrom?.mapNotNull { n -> ExcludeFrom.entries.firstOrNull { it.name == n } }?.toSet() ?: ExcludeFrom.defaultsFor(playStatus)
    }

fun Game.excludedFrom(place: ExcludeFrom): Boolean = place in exclusions

/** El estado puesto a mano o, si no hay y el estado automático está activo, el que corresponde por tiempo jugado. */
val Game.playStatus: PlayStatus?
    get() = PlayStatus.of(status) ?: if (StatusRules.auto) (if (totalMinutes > 0) PlayStatus.PLAYING else PlayStatus.BACKLOG) else null
