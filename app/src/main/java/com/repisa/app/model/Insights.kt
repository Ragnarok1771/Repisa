package com.repisa.app.model

import com.repisa.app.data.PlaySession
import java.util.Calendar
import kotlin.math.ln

/**
 * Lo que dicen tus números: no solo sumar horas, sino sacar conclusiones (cuánto terminas, cómo juegas, qué te gusta
 * de verdad según tus notas, en qué discrepas de la crítica, cuánto te cuesta cada hora...). Todo sin Compose y sin
 * internet, para poder probarlo.
 */
object Insights {
    private const val DAY = 86_400_000L
    private val DONE = setOf(PlayStatus.FINISHED.name, PlayStatus.COMPLETED.name)
    private val STARTED = setOf(PlayStatus.PLAYING, PlayStatus.PAUSED, PlayStatus.FINISHED, PlayStatus.COMPLETED, PlayStatus.ABANDONED)

    // ------------------------------------------------------------------ Terminar y abandonar

    /** De los juegos empezados (jugando, en pausa, terminados, 100 % o abandonados): cuántos terminas y cuántos dejas. */
    data class Rates(val started: Int, val finished: Int, val abandoned: Int) {
        val completion: Float? get() = if (started == 0) null else finished.toFloat() / started
        val abandon: Float? get() = if (started == 0) null else abandoned.toFloat() / started
    }

    fun rates(games: List<Game>): Rates {
        val st = games.mapNotNull { it.playStatus }.filter { it in STARTED }
        return Rates(st.size, st.count { it == PlayStatus.FINISHED || it == PlayStatus.COMPLETED }, st.count { it == PlayStatus.ABANDONED })
    }

    // ------------------------------------------------------------------ Hábitos

    /**
     * Cómo juegas: partidas medidas por Repisa (las de 2 minutos o menos son abrir y cerrar), su duración media,
     * la más larga, el día de la semana y la franja del día en que más juegas.
     */
    data class Habits(val count: Int, val avgMinutes: Int, val longest: PlaySession?, val weekday: Int?, val band: Band?)

    /** Franjas del día (por la hora de empezar). */
    enum class Band(val from: Int) { NIGHT_LATE(0), MORNING(6), AFTERNOON(12), EVENING(19) }

    private fun bandOf(hour: Int) = Band.entries.last { hour >= it.from }

    fun habits(sessions: List<PlaySession>): Habits {
        val real = sessions.filter { it.measured && !it.lastOnly && it.minutes > 2 }
        if (real.isEmpty()) return Habits(0, 0, null, null, null)
        val cal = Calendar.getInstance()
        val byDay = IntArray(8); val byBand = IntArray(Band.entries.size)
        real.forEach { s ->
            cal.timeInMillis = s.start
            byDay[cal.get(Calendar.DAY_OF_WEEK)] += s.minutes
            byBand[bandOf(cal.get(Calendar.HOUR_OF_DAY)).ordinal] += s.minutes
        }
        return Habits(real.size, Math.round(real.sumOf { it.minutes }.toDouble() / real.size).toInt(), real.maxByOrNull { it.minutes },
            (1..7).maxByOrNull { byDay[it] }, Band.entries[byBand.indices.maxBy { byBand[it] }])
    }

    // ------------------------------------------------------------------ Gustos según tus notas

    /** Nota media (0..1) de un grupo (género o estudio), cuántos juegos la forman y el cambio respecto al año anterior. */
    data class Scored(val key: String, val avg: Float, val count: Int, val delta: Float? = null)

    /**
     * Tus géneros por nota media (no por horas: un juego de 6 horas con un 10 dice más de tus gustos que uno de 200 con
     * un 7). [delta]: la media de lo calificado en los últimos 12 meses menos la de antes (si hay de los dos).
     */
    fun ratingByGenre(games: List<Game>, now: Long = System.currentTimeMillis()): List<Scored> {
        val rated = games.filter { it.rating != null }
        val cut = now - 365 * DAY
        val mean = rated.map { it.rating!!.overall }.average().toFloat()
        return rated.flatMap { g -> g.genres.map { it to g } }.groupBy({ it.first }, { it.second }).map { (genre, list) ->
            val recent = list.filter { it.rating!!.ratedAt >= cut }.map { it.rating!!.overall }
            val older = list.filter { it.rating!!.ratedAt < cut }.map { it.rating!!.overall }
            Scored(genre, list.map { it.rating!!.overall }.average().toFloat(), list.size,
                if (recent.isNotEmpty() && older.isNotEmpty()) (recent.average() - older.average()).toFloat() else null)
        }.sortedWith(compareByDescending<Scored> { shrunk(it, mean) }.thenByDescending { it.count })
    }

    /**
     * Para ordenar: la media «acercada» a tu media general según cuántos juegos la forman (un 9,8 de un solo juego no
     * pasa por delante de un 9,1 de tres). Se muestra la media real.
     */
    private fun shrunk(s: Scored, mean: Float) = (s.avg * s.count + mean) / (s.count + 1)

    /** Estudios por nota media: primero los que tienen 2 o más juegos calificados (los que «suelen» gustarte), luego el resto. */
    fun ratingByStudio(games: List<Game>): List<Scored> {
        val rated = games.filter { it.rating != null && !it.developer.isNullOrBlank() }
        val mean = rated.map { it.rating!!.overall }.average().toFloat()
        return rated.groupBy { it.developer!!.trim() }.map { (dev, list) -> Scored(dev, list.map { it.rating!!.overall }.average().toFloat(), list.size) }
            .sortedWith(compareByDescending<Scored> { it.count >= 2 }.thenByDescending { shrunk(it, mean) })
    }

    /**
     * Gusto por género para recomendar: cuánto se aparta la media de cada género de tu media general (−1..1).
     * Solo géneros con al menos un juego calificado.
     */
    fun genreTaste(games: List<Game>): Map<String, Double> {
        val rated = games.mapNotNull { it.rating?.overall }
        if (rated.size < 2) return emptyMap()
        val mean = rated.average()
        return ratingByGenre(games).associate { it.key to (it.avg - mean) * (1 - 1.0 / (it.count + 1)) }
    }

    // ------------------------------------------------------------------ Tú contra la crítica

    /** Tu nota (0..1) y la de la prensa (Metacritic 0..100); [gap] en puntos sobre 100 (positivo = te gustó más). */
    data class CriticGap(val game: Game, val mine: Float, val critic: Int) {
        val gap: Int get() = Math.round(mine * 100) - critic
    }

    /** Los juegos con tu nota y la de Metacritic, de más «te gustó más que a la prensa» a más «menos». */
    fun criticGaps(games: List<Game>): List<CriticGap> =
        games.mapNotNull { g -> val r = g.rating ?: return@mapNotNull null; CriticGap(g, r.overall, g.metascore ?: return@mapNotNull null) }
            .sortedByDescending { it.gap }

    // ------------------------------------------------------------------ Lo que pagas

    /** Coste por hora de un juego en la moneda elegida. */
    data class Value(val game: Game, val paid: Double, val hours: Double) {
        val perHour: Double get() = paid / hours.coerceAtLeast(0.1)
    }

    data class Spending(val total: Double, val hours: Double, val games: List<Value>, val skipped: Int) {
        val perHour: Double? get() = if (hours < 0.1) null else total / hours
    }

    /**
     * Lo que pagaste (puesto en la ficha) entre las horas jugadas. Los precios en otras monedas se pasan con [convert];
     * los que no se pueden pasar (sin cambio) se cuentan en [Spending.skipped].
     */
    fun spending(games: List<Game>, convert: (Double, String) -> Double?): Spending {
        var skipped = 0
        val values = games.mapNotNull { g ->
            val p = g.paid ?: return@mapNotNull null
            val v = convert(p, g.paidCurrency ?: "USD") ?: run { skipped++; return@mapNotNull null }
            Value(g, v, g.totalMinutes / 60.0)
        }
        return Spending(values.sumOf { it.paid }, values.sumOf { it.hours }, values.sortedBy { it.perHour }, skipped)
    }

    // ------------------------------------------------------------------ Sin estrenar

    /** Juegos que nunca has abierto (0 minutos) y que se juegan para terminarlos: la «pila de la vergüenza». */
    fun unplayed(games: List<Game>): List<Game> = games.filter { g ->
        g.totalMinutes == 0 && !g.gone && g.playStatus.let { it == null || it == PlayStatus.BACKLOG }
    }.sortedBy { it.sortKey }

    // ------------------------------------------------------------------ Tiempo hasta terminar

    data class Finish(val game: Game, val days: Int)

    /**
     * Días entre empezar un juego (su primera partida o cuando pasó a «Jugando») y terminarlo (cuando pasó a Terminado
     * o 100 %; si eso no está anotado, su última partida). Solo los terminados con las dos fechas.
     */
    fun timeToFinish(games: List<Game>, sessions: List<PlaySession>, log: List<StatusChange>): List<Finish> {
        val byGame = sessions.groupBy { it.gameId }
        val logBy = log.groupBy { it.gameId }
        return games.filter { it.playStatus?.name in DONE }.mapNotNull { g ->
            val ids = listOf(g.id) + g.copyIds
            val ses = ids.flatMap { byGame[it].orEmpty() }
            val changes = ids.flatMap { logBy[it].orEmpty() }
            // Empezado antes de que Repisa midiera sus partidas (muchas más horas que las medidas): no se sabe cuándo
            // empezó, así que no cuenta (Terraria «terminado en 1 día» cuando ya llevaba cientos de horas en Steam).
            val measured = ses.filter { !it.lastOnly }.sumOf { it.minutes }
            if (g.totalMinutes - measured > 120) return@mapNotNull null
            val start = listOfNotNull(ses.filter { !it.lastOnly }.minOfOrNull { it.start },
                changes.filter { it.to == PlayStatus.PLAYING.name }.minOfOrNull { it.at }).minOrNull() ?: return@mapNotNull null
            val end = changes.filter { it.to in DONE }.maxOfOrNull { it.at } ?: ses.maxOfOrNull { it.end } ?: return@mapNotNull null
            if (end <= start) null else Finish(g, ((end - start) / DAY).toInt().coerceAtLeast(1))
        }.sortedBy { it.days }
    }

    // ------------------------------------------------------------------ Mes a mes

    /** Un mes: horas jugadas (partidas), juegos terminados (registro de estados) y la nota media de lo que calificaste. */
    data class Month(val key: String, val start: Long, val minutes: Int, val finished: Int, val avgRating: Float?, val rated: Int)

    fun monthKey(t: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = t }
        return "%04d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }

    /** Comienzo (epoch ms) de los últimos [count] meses, del más antiguo al actual. */
    fun monthStarts(now: Long, count: Int): List<Long> {
        val c = Calendar.getInstance().apply {
            timeInMillis = now; set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, -(count - 1))
        }
        return (0 until count).map { if (it > 0) c.add(Calendar.MONTH, 1); c.timeInMillis }
    }

    fun monthly(games: List<Game>, sessions: List<PlaySession>, log: List<StatusChange>, now: Long = System.currentTimeMillis(), count: Int = 12): List<Month> {
        val starts = monthStarts(now, count)
        val minutes = sessions.filter { !it.lastOnly }.groupBy { monthKey(it.start) }.mapValues { e -> e.value.sumOf { it.minutes } }
        val finished = log.filter { it.to in DONE && it.from !in DONE }.groupBy { monthKey(it.at) }.mapValues { e -> e.value.map { it.gameId }.distinct().size }
        val ratings = games.mapNotNull { it.rating }.groupBy { monthKey(it.ratedAt) }
        return starts.map { s ->
            val k = monthKey(s)
            val r = ratings[k].orEmpty()
            Month(k, s, minutes[k] ?: 0, finished[k] ?: 0, r.takeIf { it.isNotEmpty() }?.map { it.overall }?.average()?.toFloat(), r.size)
        }
    }

    // ------------------------------------------------------------------ Variedad

    /**
     * Cuánto varías: horas por género del último año (por las partidas; si no hay, por el total de cada juego).
     * [index] 0..1 (entropía normalizada): 0 = siempre lo mismo, 1 = repartido por igual entre todos.
     */
    data class Diversity(val genres: Int, val top: String?, val topShare: Float, val index: Float, val libraryGenres: Int)

    fun diversity(games: List<Game>, sessions: List<PlaySession>, now: Long = System.currentTimeMillis()): Diversity {
        val byId = HashMap<String, Game>()
        games.forEach { g -> byId[g.id] = g; g.copyIds.forEach { byId[it] = g } }
        val cut = now - 365 * DAY
        val recent = sessions.filter { !it.lastOnly && it.start >= cut && it.minutes > 0 }
        val weights = HashMap<String, Double>()
        if (recent.isNotEmpty()) recent.forEach { s ->
            val g = byId[s.gameId] ?: return@forEach
            g.genres.forEach { weights[it] = (weights[it] ?: 0.0) + s.minutes.toDouble() / g.genres.size }
        } else games.forEach { g -> g.genres.forEach { weights[it] = (weights[it] ?: 0.0) + g.totalMinutes.toDouble() / g.genres.size } }
        val libraryGenres = games.flatMap { it.genres }.distinct().size
        val total = weights.values.sum()
        if (total <= 0) return Diversity(0, null, 0f, 0f, libraryGenres)
        val top = weights.maxBy { it.value }
        val n = weights.size
        val h = -weights.values.sumOf { val p = it / total; if (p > 0) p * ln(p) else 0.0 }
        return Diversity(n, top.key, (top.value / total).toFloat(), if (n <= 1) 0f else (h / ln(n.toDouble())).toFloat(), libraryGenres)
    }

    // ------------------------------------------------------------------ Pendientes con el tiempo

    /**
     * Pendientes al final de cada uno de los últimos [count] meses. Lo anotado por Repisa cada mes ([snapshots],
     * «2026-11» → n) manda; los meses sin anotar se reconstruyen hacia atrás desde [current] con el registro de estados
     * (null si el registro no llega tan atrás).
     */
    fun backlogTrend(current: Int, log: List<StatusChange>, snapshots: Map<String, Int>, now: Long = System.currentTimeMillis(), count: Int = 12): List<Pair<String, Int?>> {
        val starts = monthStarts(now, count)
        val firstLog = log.minOfOrNull { it.at }
        val bl = PlayStatus.BACKLOG.name
        return starts.mapIndexed { i, s ->
            val k = monthKey(s)
            if (i == starts.lastIndex) return@mapIndexed k to current
            snapshots[k]?.let { return@mapIndexed k to it }
            val end = starts[i + 1]
            if (firstLog == null || firstLog > end) return@mapIndexed k to null
            // Deshacer lo que pasó después de ese mes: lo que entró a pendientes no estaba; lo que salió, sí.
            val after = log.filter { it.at >= end }
            k to (current - after.count { it.to == bl && it.from != bl } + after.count { it.from == bl && it.to != bl }).coerceAtLeast(0)
        }
    }

    // ------------------------------------------------------------------ Mapa de actividad

    /**
     * Minutos jugados cada día de [year] (índice 0 = 1 de enero). Un día con solo «último día jugado» (Steam sin
     * partidas medidas) cuenta como 1 minuto: se jugó, aunque no se sepa cuánto.
     */
    data class Activity(val year: Int, val minutes: IntArray, val playedDays: Int, val longestStreak: Int, val busiest: Int?)

    fun activity(sessions: List<PlaySession>, year: Int): Activity {
        val cal = Calendar.getInstance().apply { clear(); set(year, Calendar.JANUARY, 1) }
        val days = cal.getActualMaximum(Calendar.DAY_OF_YEAR)
        val m = IntArray(days)
        val c = Calendar.getInstance()
        sessions.forEach { s ->
            c.timeInMillis = s.start
            if (c.get(Calendar.YEAR) != year) return@forEach
            val d = c.get(Calendar.DAY_OF_YEAR) - 1
            m[d] += if (s.lastOnly || s.minutes <= 0) 1 else s.minutes
        }
        var best = 0; var run = 0
        m.forEach { if (it > 0) { run++; best = maxOf(best, run) } else run = 0 }
        return Activity(year, m, m.count { it > 0 }, best, m.indices.maxByOrNull { m[it] }?.takeIf { m[it] > 0 })
    }

    // ------------------------------------------------------------------ Un año contra otro

    /**
     * Resumen de un año: lo medido por Repisa (partidas), el registro de estados y las notas puestas ese año.
     * Steam y Epic solo dan el total de horas y el último día jugado, así que de años antes de usar Repisa solo se
     * saben los días jugados (y los juegos de los que fue el último día).
     */
    data class Year(
        val year: Int, val minutes: Int, val sessions: Int, val playedDays: Int, val longestStreak: Int, val gamesPlayed: Int,
        val started: Int, val finished: Int, val abandoned: Int, val rated: Int, val avgRating: Float?,
        val topGenre: String?, val topGame: String?, val topGameMinutes: Int, val busiestMonth: Int?,
    ) {
        val avgSession: Int get() = if (sessions == 0) 0 else minutes / sessions
    }

    fun years(games: List<Game>, sessions: List<PlaySession>, log: List<StatusChange>, now: Long = System.currentTimeMillis()): List<Int> {
        val c = Calendar.getInstance()
        fun y(t: Long) = c.apply { timeInMillis = t }.get(Calendar.YEAR)
        return (sessions.map { y(it.start) } + log.map { y(it.at) } + games.mapNotNull { it.rating?.ratedAt?.let(::y) } + y(now))
            .filter { it > 1990 }.distinct().sortedDescending()
    }

    fun year(year: Int, games: List<Game>, sessions: List<PlaySession>, log: List<StatusChange>): Year {
        val c = Calendar.getInstance()
        fun y(t: Long) = c.apply { timeInMillis = t }.get(Calendar.YEAR)
        val byId = HashMap<String, Game>()
        games.forEach { g -> byId[g.id] = g; g.copyIds.forEach { byId[it] = g } }
        val inYear = sessions.filter { y(it.start) == year }
        val real = inYear.filter { !it.lastOnly && it.minutes > 0 }
        val act = activity(sessions, year)
        // El primer día de cada juego (en todas las partidas): «empezados» son los que se estrenaron este año.
        val first = sessions.groupBy { byId[it.gameId]?.id ?: it.gameId }.mapValues { e -> e.value.minOf { it.start } }
        val perGame = real.groupBy { byId[it.gameId]?.id ?: it.gameId }.mapValues { e -> e.value.sumOf { it.minutes } }
        val top = perGame.maxByOrNull { it.value }
        val genres = HashMap<String, Int>()
        real.forEach { s -> byId[s.gameId]?.genres?.forEach { genres[it] = (genres[it] ?: 0) + s.minutes } }
        val logY = log.filter { y(it.at) == year }
        val ratings = games.mapNotNull { it.rating }.filter { y(it.ratedAt) == year }
        val months = IntArray(12)
        real.forEach { s -> c.timeInMillis = s.start; months[c.get(Calendar.MONTH)] += s.minutes }
        return Year(
            year, real.sumOf { it.minutes }, real.size, act.playedDays, act.longestStreak,
            inYear.map { byId[it.gameId]?.id ?: it.gameId }.distinct().size,
            first.count { y(it.value) == year },
            logY.filter { it.to in DONE && it.from !in DONE }.map { it.gameId }.distinct().size,
            logY.filter { it.to == PlayStatus.ABANDONED.name }.map { it.gameId }.distinct().size,
            ratings.size, ratings.takeIf { it.isNotEmpty() }?.map { it.overall }?.average()?.toFloat(),
            genres.maxByOrNull { it.value }?.key,
            top?.let { (byId[it.key]?.title) ?: real.firstOrNull { s -> s.gameId == it.key }?.title }, top?.value ?: 0,
            months.indices.maxByOrNull { months[it] }?.takeIf { months[it] > 0 },
        )
    }
}
