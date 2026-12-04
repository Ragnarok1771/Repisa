package com.repisa.app.model

import kotlinx.serialization.Serializable
import java.util.Calendar

/**
 * Objetivos personales («Terminar 25 juegos en 2026», «Probar 3 géneros este mes»...). Los de año, mes o semana vuelven
 * a empezar solos en cada periodo; los «sin límite» cuentan desde que los creas.
 */
@Serializable
data class Goal(
    val id: String,
    val type: GoalType,
    val target: Int,
    val period: GoalPeriod,
    val createdAt: Long = System.currentTimeMillis(),
    /** Periodo en que ya se avisó de que estaba cumplido (para avisar una sola vez). */
    val doneKey: String? = null,
    /** Lo escribes tú: «Pasarme Persona 5» (en los de tipo, opcional; si no, el nombre del tipo). */
    val title: String? = null,
    /** Por qué (opcional). */
    val note: String? = null,
    /** Objetivo propio con juegos: se cumple al marcarlos como Terminado o 100 % (la meta es cuántos son). */
    val gameIds: List<String> = emptyList(),
    /** Objetivo propio sin juegos: lo que llevas, lo vas sumando tú desde la tarjeta. */
    val manual: Int = 0,
) {
    /** Meta: en uno propio con juegos, cuántos juegos son. */
    val goalTarget: Int get() = if (type == GoalType.CUSTOM && gameIds.isNotEmpty()) gameIds.size else target
}

@Serializable
enum class GoalType(val icon: String) { CUSTOM("✍"), FINISH("🏁"), COMPLETE("★"), PLATINUM("💎"), BACKLOG("⏳"), GENRES("🧭"), RATE("⭐"), NEW("✨") }

@Serializable
enum class GoalPeriod { YEAR, MONTH, WEEK, NONE }

/** Un cambio de estado de un juego (para saber cuándo lo terminaste o lo empezaste). */
@Serializable
data class StatusChange(val gameId: String, val from: String?, val to: String?, val at: Long)

data class GoalProgress(val goal: Goal, val count: Int, val windowKey: String, val year: Int) {
    val done: Boolean get() = count >= goal.goalTarget
    val fraction: Float get() = (count.toFloat() / goal.goalTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
}

object Goals {
    /** Inicio y fin (sin incluir) del periodo actual, y una clave que lo identifica («2026», «2026-12», «2026-W49»). */
    fun window(goal: Goal, now: Long): Triple<Long, Long, String> {
        val c = Calendar.getInstance().apply { timeInMillis = now; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        return when (goal.period) {
            GoalPeriod.YEAR -> { c.set(Calendar.DAY_OF_YEAR, 1); val s = c.timeInMillis; c.add(Calendar.YEAR, 1); Triple(s, c.timeInMillis, "${c.get(Calendar.YEAR) - 1}") }
            GoalPeriod.MONTH -> { c.set(Calendar.DAY_OF_MONTH, 1); val k = "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}"; val s = c.timeInMillis; c.add(Calendar.MONTH, 1); Triple(s, c.timeInMillis, k) }
            GoalPeriod.WEEK -> {
                c.firstDayOfWeek = Calendar.MONDAY
                while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) c.add(Calendar.DAY_OF_YEAR, -1)
                val k = "${c.get(Calendar.YEAR)}-W${c.get(Calendar.DAY_OF_YEAR)}"; val s = c.timeInMillis; c.add(Calendar.DAY_OF_YEAR, 7); Triple(s, c.timeInMillis, k)
            }
            GoalPeriod.NONE -> Triple(goal.createdAt, Long.MAX_VALUE, "always")
        }
    }

    private val FINISHED = setOf(PlayStatus.FINISHED.name, PlayStatus.COMPLETED.name)

    /**
     * Lo que llevas de [goal]. [log]: cambios de estado; [sessions]: partidas (calendario); [platinums]: juego → fecha;
     * [games]: tu biblioteca (con los que ya no están).
     */
    fun progress(goal: Goal, log: List<StatusChange>, sessions: List<com.repisa.app.data.PlaySession>,
                 platinums: Map<String, Long>, games: List<Game>, now: Long = System.currentTimeMillis()): GoalProgress {
        val (start, end, key) = window(goal, now)
        fun inWin(t: Long) = t in start until end
        val count = when (goal.type) {
            GoalType.CUSTOM -> if (goal.gameIds.isEmpty()) goal.manual else {
                // Juegos elegidos (o una copia unida a ellos) que ya están Terminados o al 100 %.
                val ids = goal.gameIds.toSet()
                games.count { g -> (g.id in ids || g.copyIds.any { it in ids }) && g.playStatus?.name in FINISHED }
                    .coerceAtMost(goal.gameIds.size)
            }
            GoalType.FINISH -> log.filter { inWin(it.at) && it.to in FINISHED && it.from !in FINISHED }.map { it.gameId }.distinct().size
            GoalType.COMPLETE -> log.filter { inWin(it.at) && it.to == PlayStatus.COMPLETED.name }.map { it.gameId }.distinct().size
            GoalType.BACKLOG -> log.filter { inWin(it.at) && it.from == PlayStatus.BACKLOG.name && it.to != null }.map { it.gameId }.distinct().size
            GoalType.PLATINUM -> platinums.values.count(::inWin)
            GoalType.RATE -> games.count { g -> g.rating?.ratedAt?.let(::inWin) == true }
            GoalType.GENRES -> {
                val byId = games.associateBy { it.id }
                sessions.filter { inWin(it.start) }.mapNotNull { byId[it.gameId] }.flatMap { it.genres }.distinct().size
            }
            GoalType.NEW -> sessions.groupBy { it.gameId }.values.count { l -> inWin(l.minOf { it.start }) }
        }
        val year = Calendar.getInstance().apply { timeInMillis = start.coerceAtMost(now) }.get(Calendar.YEAR)
        return GoalProgress(goal, count, key, year)
    }
}
