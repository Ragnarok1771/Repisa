package com.repisa.app.data

import com.repisa.app.model.Game
import com.repisa.app.model.Source
import com.repisa.app.sources.EmulatorSource
import java.text.Normalizer

/**
 * Reconocer un juego de emulador que vuelve con otro nombre de archivo («Fire Emblem - Path of Radiance (USA).rvz» →
 * «Fire Emblem Path of Radiance [GFEE01].iso»): mismo título una vez quitados acentos, signos, regiones y etiquetas,
 * y en la misma consola. Solo si hay un único candidato (dos Pokémon distintos nunca se confunden: sus títulos difieren).
 * Un nombre abreviado («PKMN.gba») no se puede reconocer: no dice qué juego es.
 */
object GoneMatch {
    private val reAccents = Regex("\\p{Mn}+")
    private val reNotAlnum = Regex("[^a-z0-9]")
    private val reExt = Regex("""\.[A-Za-z0-9]{2,4}$""")

    /** «The Legend of Zelda: Ocarina of Time» → «legendofzeldaocarinaoftime». */
    fun key(title: String?): String? {
        val t = title?.takeIf { it.isNotBlank() } ?: return null
        val plain = Normalizer.normalize(t, Normalizer.Form.NFD).replace(reAccents, "").lowercase()
        return plain.replace(reNotAlnum, "").removePrefix("the").takeIf { it.length >= 3 }
    }

    /** Todas las formas en que se puede llamar este juego: título, título original, otros títulos y el de su archivo. */
    fun keys(g: Game): Set<String> = buildSet {
        key(g.title)?.let(::add)
        key(g.originalTitle)?.let(::add)
        g.altTitles.forEach { a -> key(a)?.let(::add) }
        g.romName?.let { key(EmulatorSource.cleanTitle(it.replace(reExt, ""))) }?.let(::add)
        // PS3: el código del juego, también el que lleva el nombre de un .pkg («UP0700-NPEB01234_00-...»), así un juego
        // reconocido antes por su archivo conserva sus datos al reconocerse ahora por su código.
        if (g.consoleId == "ps3") (g.titleId ?: g.romName?.uppercase()?.let { reTitleId.find(it)?.value })?.let { add("id:$it") }
    }

    private val reTitleId = Regex("[A-Z]{4}[0-9]{5}")

    /**
     * Juegos nuevos de esta sincronización que son uno guardado con otro nombre: id nuevo → el guardado (del archivo, o
     * de la repisa si su archivo viejo se borró a la vez que llegaba el nuevo; [leaving]: la lectura fue completa).
     */
    fun renamed(fresh: List<Game>, current: Map<String, Game>, archive: Map<String, Game>, leaving: Boolean): Map<String, Game> {
        val freshIds = fresh.map { it.id }.toSet()
        // Los de la repisa que no volvieron solo cuentan si la carpeta se leyó entera (si no, siguen ahí: no se tocan).
        val pool = (archive.values + if (leaving) current.values.filter { it.source == Source.EMULATOR && it.id !in freshIds } else emptyList())
            .filter { it.source == Source.EMULATOR && it.id !in freshIds }
        if (pool.isEmpty()) return emptyMap()
        val byKey = HashMap<String, MutableSet<Game>>()
        pool.forEach { a -> keys(a).forEach { k -> byKey.getOrPut("${a.consoleId}|$k") { mutableSetOf() } += a } }
        val used = HashSet<String>()
        val out = HashMap<String, Game>()
        for (f in fresh) {
            if (current[f.id] != null || archive[f.id] != null) continue
            val hits = keys(f).flatMap { k -> byKey["${f.consoleId}|$k"].orEmpty() }.distinctBy { it.id }.filter { it.id !in used }
            if (hits.size == 1) { out[f.id] = hits[0]; used += hits[0].id }
        }
        return out
    }
}
