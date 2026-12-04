package com.repisa.app.data

import com.repisa.app.model.Game
import com.repisa.app.model.PlayStatus
import com.repisa.app.model.playStatus

/** Lo que enseña Ajustes → Almacenamiento (se calcula con [build]; sin nada de Android, se puede probar). */
data class StorageReport(
    val volumes: List<StorageScan.Volume>,
    /** Trozos de la barra (de más a menos): sistemas, PC, emuladores y «sistema y otros archivos». */
    val segments: List<Segment>,
    val suggestions: List<Suggestion>,
    /** Juegos de emulador cuyo tamaño no se pudo leer (carpeta sin permiso, ruta de RetroArch...). */
    val unknown: Int,
    /** Permiso «Acceso a datos de uso» (sin él no se sabe lo que ocupan GameNative ni los emuladores). */
    val usageAccess: Boolean,
) {
    enum class Kind { SYSTEM, PC, APPS, OTHER }
    data class Segment(val label: String, val bytes: Long, val kind: Kind)
    enum class Reason { DUPLICATE, COMPLETED, FINISHED, ABANDONED, IDLE, UNSTARTED }
    /** [days]: días sin jugarlo (para IDLE); [other]: la otra copia (para DUPLICATE). */
    data class Suggestion(val game: Game, val bytes: Long, val reason: Reason, val days: Int = 0, val other: String? = null)

    val total: Long get() = volumes.sumOf { it.total }
    val free: Long get() = volumes.sumOf { it.free }
    val used: Long get() = total - free
    val recoverable: Long get() = suggestions.sumOf { it.bytes }

    companion object {
        /** Días sin jugar para proponer archivarlo. */
        const val IDLE_DAYS = 120
        /** Juegos de menos de esto no se proponen (no merece la pena). */
        const val MIN_BYTES = 200L * 1024 * 1024

        /**
         * [romBytes]: lo que ocupa cada juego de emulador (id → bytes; los que no estén, desconocidos).
         * [pcBytes]: GameNative (los juegos de PC); [appBytes]: los emuladores. [label]: nombre de la consola de un juego.
         */
        fun build(volumes: List<StorageScan.Volume>, games: List<Game>, romBytes: Map<String, Long>, pcBytes: Long?,
                  appBytes: Long?, usageAccess: Boolean, label: (Game) -> String, now: Long = System.currentTimeMillis()): StorageReport {
            val emu = games.filter { it.source == com.repisa.app.model.Source.EMULATOR }
            val known = emu.filter { (romBytes[it.id] ?: 0L) > 0 }
            // Sistemas, de más a menos: los 4 primeros por su nombre y el resto juntos.
            val bySystem = known.groupBy(label).mapValues { e -> e.value.sumOf { romBytes.getValue(it.id) } }
                .entries.sortedByDescending { it.value }
            val segs = mutableListOf<Segment>()
            bySystem.take(4).forEach { segs += Segment(it.key, it.value, Kind.SYSTEM) }
            bySystem.drop(4).sumOf { it.value }.takeIf { it > 0 }?.let { segs += Segment("", it, Kind.SYSTEM) }
            pcBytes?.takeIf { it > 0 }?.let { segs += Segment("PC", it, Kind.PC) }
            appBytes?.takeIf { it > 0 }?.let { segs += Segment("", it, Kind.APPS) }
            val used = volumes.sumOf { it.total - it.free }
            (used - segs.sumOf { it.bytes }).takeIf { it > 0 }?.let { segs += Segment("", it, Kind.OTHER) }

            // Copias repetidas: el mismo juego dos veces en la misma consola (otra región, otra descarga).
            val dupes = known.groupBy { it.consoleId + "|" + (GoneMatch.key(it.title) ?: it.id) }.values.filter { it.size > 1 }
                .flatMap { copies ->
                    // Se queda la que más jugaste (o la más reciente); las demás se proponen.
                    val keep = copies.maxWith(compareBy<Game>({ it.totalMinutes }, { it.lastPlayedAny ?: 0L }))
                    copies.filter { it !== keep }.map { Suggestion(it, romBytes.getValue(it.id), Reason.DUPLICATE, other = keep.romName ?: keep.title) }
                }
            val dupeIds = dupes.map { it.game.id }.toSet()
            val day = 86_400_000L
            val others = known.filter { it.id !in dupeIds }.mapNotNull { g ->
                val bytes = romBytes.getValue(g.id)
                val last = g.lastPlayedAny
                val idle = last?.let { ((now - it) / day).toInt() }
                when (g.playStatus) {
                    PlayStatus.COMPLETED -> Suggestion(g, bytes, Reason.COMPLETED)
                    PlayStatus.FINISHED -> Suggestion(g, bytes, Reason.FINISHED)
                    PlayStatus.ABANDONED -> Suggestion(g, bytes, Reason.ABANDONED)
                    else -> when {
                        idle != null && idle >= IDLE_DAYS -> Suggestion(g, bytes, Reason.IDLE, days = idle)
                        last == null && g.totalMinutes == 0 -> Suggestion(g, bytes, Reason.UNSTARTED)
                        else -> null
                    }
                }
            }
            val suggestions = (dupes + others).filter { it.bytes >= MIN_BYTES }.sortedByDescending { it.bytes }.take(12)
            return StorageReport(volumes, segs, suggestions, emu.size - known.size, usageAccess)
        }
    }
}

/** «18,4 GB», «512 MB». */
fun formatBytes(b: Long): String {
    val gb = b / 1_073_741_824.0
    return if (gb >= 1) String.format(java.util.Locale.getDefault(), if (gb >= 100) "%.0f GB" else "%.1f GB", gb)
    else if (b >= 1_048_576) String.format(java.util.Locale.getDefault(), "%.0f MB", b / 1_048_576.0)
    // Archivos pequeños (copias de seguridad): en KB, no «0 MB».
    else if (b > 0) String.format(java.util.Locale.getDefault(), "%.0f KB", (b / 1024.0).coerceAtLeast(1.0))
    else "0 MB"
}
