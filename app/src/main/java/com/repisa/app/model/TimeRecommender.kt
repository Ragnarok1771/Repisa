package com.repisa.app.model

import kotlin.math.abs
import kotlin.random.Random

/**
 * «Tengo tiempo para jugar»: propone juegos para una sesión de [Minutes] según lo que te apetezca. Todo local (sin
 * internet ni IA): tus géneros favoritos (por horas), tus notas, cuánto suelen durar tus partidas de cada juego, cuánto
 * hace que no lo tocas y su estado. Cada propuesta lleva los motivos para enseñarlos.
 */
object TimeRecommender {
    /** Tiempo disponible (null = sin límite). */
    val TIMES = listOf<Int?>(15, 30, 60, 120, null)

    enum class Mood { RELAX, CHALLENGE, STORY, QUICK, SURPRISE }

    /** Por qué se propone (para enseñarlo; [n] y [text] según el motivo). */
    sealed class Why {
        data class SessionFits(val minutes: Int, val measured: Boolean) : Why()
        data class GenreFits(val genre: String) : Why()
        data class Favorite(val genre: String) : Why()
        /** Un género al que le pones mejores notas que a la media. */
        data class LovedGenre(val genre: String) : Why()
        data class HalfDone(val status: PlayStatus) : Why()
        data class Rated(val score: Float) : Why()
        data class Idle(val days: Int) : Why()
        object Unstarted : Why()
    }

    data class Pick(val game: Game, val score: Double, val why: List<Why>)

    private val QUICK = setOf("Roguelike", "Arcade", "Lucha", "Carreras", "Deportes", "Party", "Puzle", "Mesa y cartas",
        "Beat 'em up", "Música / Ritmo", "Battle royale", "Disparos", "FPS")
    private val STORY = setOf("Rol (RPG)", "Aventura", "Novela visual", "Mundo abierto", "Metroidvania", "Sigilo", "Terror")
    private val RELAX = setOf("Simulación", "Casual", "Puzle", "Mesa y cartas", "Música / Ritmo", "Party", "Educativo")
    private val CHALLENGE = setOf("Soulslike", "Roguelike", "Lucha", "Plataformas", "Metroidvania", "Estrategia",
        "Hack and slash", "Disparos", "FPS", "Arcade")
    private val NOT_RELAX = setOf("Terror", "Soulslike", "Battle royale")

    fun genresOf(m: Mood) = when (m) {
        Mood.RELAX -> RELAX; Mood.CHALLENGE -> CHALLENGE; Mood.STORY -> STORY; Mood.QUICK -> QUICK; Mood.SURPRISE -> emptySet()
    }

    /**
     * Cuánto suele durar una partida de [g]: la mediana de las medidas por Repisa o, sin ellas, una estimación. La
     * historia manda sobre el género «rápido» (Red Dead Redemption tiene disparos, e Inazuma Eleven fútbol, pero se
     * juegan en sesiones largas), y un juego largo según HowLongToBeat también pide partidas largas.
     */
    fun typicalSession(g: Game, measured: Map<String, Int>): Pair<Int, Boolean> {
        (listOf(g.id) + g.copyIds).firstNotNullOfOrNull { measured[it] }?.let { return it to true }
        val story = g.genres.any { it in STORY }
        val quick = g.genres.any { it in QUICK }
        val long = (g.hltbMain ?: 0f) >= 25f
        val est = when {
            story && (long || !quick) -> 90
            story || long -> 60
            quick -> 20
            else -> 45
        }
        return est to false
    }

    /**
     * Los mejores [count] para [minutes] y [mood]. [sessions]: id → mediana de minutos por partida. [avoid]: ya propuestos (para «Otra sugerencia»).
     */
    fun recommend(games: List<Game>, minutes: Int?, mood: Mood, sessions: Map<String, Int>,
                  avoid: Set<String> = emptySet(), count: Int = 3, now: Long = System.currentTimeMillis(),
                  random: Random = Random): List<Pick> {
        val totalMin = games.sumOf { it.totalMinutes }.coerceAtLeast(1)
        val share = games.flatMap { g -> g.genres.map { it to g.totalMinutes } }.groupBy({ it.first }, { it.second })
            .mapValues { it.value.sum().toDouble() / totalMin }
        val favorite = share.maxByOrNull { it.value }?.key
        // Tus notas por género dicen más de tus gustos que las horas: pesan más.
        val loved = Insights.genreTaste(games)
        val hoursWeight = if (loved.isEmpty()) 2.0 else 0.8
        val wanted = genresOf(mood)
        val day = 86_400_000L
        return games.asSequence()
            .filter { it.id !in avoid && !it.excludedFrom(ExcludeFrom.DICE) }
            .mapNotNull { g ->
                val why = mutableListOf<Why>()
                var s = 0.0
                // 1) ¿Cabe una partida en el tiempo que tienes?
                val (session, measured) = typicalSession(g, sessions)
                if (minutes != null) {
                    // Que quepa: lo medido puede pasarse un poco; lo estimado, menos (no adivinar a favor de un juego largo).
                    if (session > minutes * (if (measured) 1.5 else 1.35)) return@mapNotNull null
                    s += 3.0 - 2.0 * abs(session - minutes * 0.8) / minutes.coerceAtLeast(1)
                    if (session <= minutes) why += Why.SessionFits(session, measured)
                }
                // 2) Lo que te apetece.
                val hit = g.genres.firstOrNull { it in wanted }
                when (mood) {
                    Mood.SURPRISE -> s += random.nextDouble() * 3.0
                    else -> {
                        if (hit == null) s -= 2.0 else { s += 2.5; why += Why.GenreFits(hit) }
                        if (mood == Mood.RELAX && g.genres.any { it in NOT_RELAX }) s -= 3.0
                    }
                }
                // 3) Tus gustos y tus notas.
                val taste = g.genres.sumOf { share[it] ?: 0.0 }
                s += hoursWeight * taste
                val best = g.genres.maxByOrNull { loved[it] ?: Double.NEGATIVE_INFINITY }?.takeIf { it in loved }
                if (best != null) {
                    val t = loved.getValue(best)
                    s += 10.0 * t
                    if (t >= 0.05) why += Why.LovedGenre(best)
                }
                if (favorite != null && favorite in g.genres && hit != favorite && best != favorite) why += Why.Favorite(favorite)
                g.rating?.overall?.let { s += (it - 0.5) * 3.0; if (it >= 0.75f) why += Why.Rated(it) }
                // 4) A medias, sin tocar hace tiempo o por estrenar.
                val st = g.playStatus
                if (st == PlayStatus.PLAYING || st == PlayStatus.PAUSED) {
                    s += if (mood == Mood.STORY) 2.5 else 1.0; why += Why.HalfDone(st)
                }
                g.lastPlayedAny?.let { ((now - it) / day).toInt() }?.let { d ->
                    if (d in 14..400) { s += 0.6; if (st == PlayStatus.PLAYING || st == PlayStatus.PAUSED) why += Why.Idle(d) }
                }
                if (st == PlayStatus.BACKLOG && g.totalMinutes == 0) {
                    s += if (mood == Mood.SURPRISE) 1.5 else 0.3; why += Why.Unstarted
                }
                // Un poco de azar: así «Otra sugerencia» no da siempre lo mismo entre los parecidos.
                s += random.nextDouble() * 0.6
                Pick(g, s, why.distinct().take(3))
            }
            .sortedByDescending { it.score }.take(count).toList()
    }

    /** Mediana de minutos de las partidas medidas de cada juego (las de 2 minutos o menos no cuentan: abrir y cerrar). */
    fun medianSessions(list: List<com.repisa.app.data.PlaySession>): Map<String, Int> =
        list.filter { it.measured && it.minutes > 2 }.groupBy { it.gameId }.mapValues { (_, l) ->
            l.map { it.minutes }.sorted().let { it[it.size / 2] }
        }
}
