package com.repisa.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import java.io.IOException

/**
 * Estado de cada servicio del que depende Repisa (para Ajustes → Diagnóstico): si la última consulta salió bien y,
 * si no, el error concreto (no un «falló la sincronización» sin más). Casi todo se anota solo desde el cliente de red
 * ([interceptor]): cada consulta dice a qué servicio iba y cómo respondió. Lo que no es de red (carpetas, el grupo
 * familiar de Steam...) lo anota quien lo sabe con [ok] / [fail].
 */
object Health {
    const val STEAM = "steam"
    const val STEAM_FAMILY = "steam_family"
    const val EPIC = "epic"
    const val RA = "ra"
    const val SGDB = "sgdb"
    const val METACRITIC = "metacritic"
    const val HLTB = "hltb"
    const val WIKIDATA = "wikidata"
    const val WIKIPEDIA = "wikipedia"
    const val LIBRETRO = "libretro"
    const val GAMETDB = "gametdb"
    const val CHEAPSHARK = "cheapshark"
    const val RATES = "rates"
    const val GITHUB = "github"
    const val FOLDERS = "folders"
    const val EMULATORS = "emulators"
    const val ANDROID = "android"
    const val WISHLIST = "wishlist"

    /** Último resultado: [ok], cuándo, el error concreto y cuántas consultas bien/mal desde que se abrió Repisa. */
    @Serializable
    data class Status(val ok: Boolean, val at: Long, val error: String? = null, val detail: String? = null,
                      val okCount: Int = 0, val failCount: Int = 0, val lastOkAt: Long? = null)

    val states = MutableStateFlow<Map<String, Status>>(emptyMap())
    private var prefs: android.content.SharedPreferences? = null
    private var savedAt = 0L
    private val ser = MapSerializer(String.serializer(), Status.serializer())

    fun init(context: Context) {
        val p = context.getSharedPreferences("repisa_health", Context.MODE_PRIVATE)
        prefs = p
        val text = p.getString("states", null) ?: return
        val saved: Map<String, Status> = runCatching { Http.json.decodeFromString(ser, text) }.getOrNull() ?: return
        states.value = saved.mapValues { (_, v) -> v.copy(okCount = 0, failCount = 0) }
    }

    /** A qué servicio va una consulta, por su dirección. */
    fun serviceOf(host: String): String? = when {
        host.endsWith("steampowered.com") || host.endsWith("steamcommunity.com") || host.endsWith("steamstatic.com") -> STEAM
        host.contains("epicgames") || host.endsWith("unrealengine.com") -> EPIC
        host.endsWith("retroachievements.org") -> RA
        host.endsWith("steamgriddb.com") -> SGDB
        host.endsWith("metacritic.com") -> METACRITIC
        host.endsWith("howlongtobeat.com") -> HLTB
        host.endsWith("wikidata.org") -> WIKIDATA
        host.endsWith("wikipedia.org") || host.endsWith("wikimedia.org") -> WIKIPEDIA
        host.contains("libretro") -> LIBRETRO
        host.endsWith("gametdb.com") -> GAMETDB
        host.endsWith("cheapshark.com") -> CHEAPSHARK
        host.endsWith("er-api.com") -> RATES
        host.endsWith("github.com") || host.endsWith("githubusercontent.com") -> GITHUB
        else -> null
    }

    fun ok(service: String, detail: String? = null) = record(service, true, null, detail)
    fun fail(service: String, error: String) = record(service, false, error, null)
    fun fail(service: String, e: Throwable) = record(service, false, describe(e), null)

    /** El error en palabras: sin conexión, sesión caducada, demasiadas consultas, el servicio falla... (con su código). */
    fun describe(e: Throwable): String = when (e) {
        is HttpException -> describeCode(e.code)
        is java.net.UnknownHostException -> "no_internet"
        is java.net.SocketTimeoutException -> "timeout"
        is javax.net.ssl.SSLException -> "ssl"
        is IOException -> "io:" + (e.message ?: e.javaClass.simpleName)
        else -> "other:" + (e.message ?: e.javaClass.simpleName)
    }

    fun describeCode(code: Int): String = when (code) {
        401 -> "http401"
        403 -> "http403"
        429 -> "http429"
        in 500..599 -> "http5xx:$code"
        else -> "http:$code"
    }

    private fun record(service: String, ok: Boolean, error: String?, detail: String?) {
        val now = System.currentTimeMillis()
        var changed = false
        states.update { m ->
            val old = m[service]
            changed = old == null || old.ok != ok || old.error != error || (detail != null && old.detail != detail)
            m + (service to Status(ok, now, error, detail ?: old?.detail?.takeIf { ok },
                (old?.okCount ?: 0) + if (ok) 1 else 0, (old?.failCount ?: 0) + if (ok) 0 else 1, if (ok) now else old?.lastOkAt))
        }
        // Se guarda al cambiar algo (o como mucho cada minuto): miles de consultas al buscar carátulas no escriben miles de veces.
        if (changed || now - savedAt > 60_000) {
            savedAt = now
            prefs?.edit()?.putString("states", Http.json.encodeToString(ser, states.value))?.apply()
        }
    }

    /** Anota el resultado de cada consulta de red (lo usa [Http.client]). 404 = el servicio responde, solo que no lo tiene. */
    val interceptor = okhttp3.Interceptor { chain ->
        val service = serviceOf(chain.request().url.host)
        try {
            val r = chain.proceed(chain.request())
            if (service != null) {
                if (r.isSuccessful || r.code == 404 || r.code in 300..399) ok(service) else fail(service, describeCode(r.code))
            }
            r
        } catch (e: IOException) {
            // Una consulta cancelada (se cerró la pantalla, se buscó otra cosa) no es un fallo del servicio.
            if (service != null && e.message != "Canceled" && !chain.call().isCanceled()) fail(service, e)
            throw e
        }
    }
}
