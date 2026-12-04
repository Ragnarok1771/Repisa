package com.repisa.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File

/**
 * Busca versiones nuevas en las releases de GitHub del proyecto y las instala:
 * descarga el APK y abre el instalador de Android («¿Quieres actualizar esta aplicación?").
 * Las versiones nuevas se instalan encima sin perder datos porque van firmadas con la misma clave.
 */
object Updater {
    /** Repositorio con las releases (si se renombra, GitHub redirige el nombre antiguo). */
    const val REPO = "Ragnarok1771/Repisa"

    /** GitHub respondió 404: el repositorio es privado (sin cuenta no se ven sus versiones) o no existe. */
    class NotVisible : Exception("404")

    /**
     * [mandatory]: la publicación lleva la marca `<!-- obligatoria -->` en sus notas (invisible en GitHub). Solo para
     * arreglos importantes (datos que se pierden, algo que no funciona): esa no se puede posponer ni omitir.
     */
    data class Release(val version: String, val notes: String, val apkUrl: String, val apkName: String,
                       val mandatory: Boolean = false) {
        /** Notas para leer: sin marcas de formato ni comentarios. */
        val cleanNotes: String get() = notes.replace(reComments, "").replace(reFormat, "").trim()
    }
    private val reComments = Regex("""<!--.*?-->""", RegexOption.DOT_MATCHES_ALL)
    private val reFormat = Regex("""\*\*|`|^#+\s*""", RegexOption.MULTILINE)
    private val reMandatory = Regex("""<!--\s*obligatori[ao]\s*-->""", RegexOption.IGNORE_CASE)

    /**
     * ¿Sale el aviso de [r]? Buscada a mano (Ajustes) u obligatoria: siempre. Si no, salvo que la omitieras («Omitir
     * esta versión») o la pospusieras en esta misma apertura de Repisa («Más tarde»: vuelve a salir al abrirla otra vez).
     */
    fun shouldAsk(r: Release, manual: Boolean, skipped: String?, postponed: String?): Boolean =
        manual || r.mandatory || (r.version != skipped && r.version != postponed)

    /** Última release publicada, o null si no hay o no se puede consultar (sin red, repositorio privado...). */
    suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("https://api.github.com/repos/$REPO/releases/latest")
            .header("Accept", "application/vnd.github+json").build()
        Http.client.newCall(req).execute().use { r ->
            if (r.code == 404) throw NotVisible()
            if (!r.isSuccessful) return@withContext null
            val json = Http.json.parseToJsonElement(r.body?.string().orEmpty())
            val tag = json["tag_name"].str ?: return@withContext null
            val apk = json["assets"].arr.firstOrNull { it["name"].str?.endsWith(".apk") == true } ?: return@withContext null
            val body = json["body"].str.orEmpty()
            Release(tag.removePrefix("v"), body, apk["browser_download_url"].str ?: return@withContext null,
                apk["name"].str ?: "Repisa.apk", mandatory = reMandatory.containsMatchIn(body))
        }
    }

    /** "0.12.0" > "0.11.4" (compara número a número). */
    fun isNewer(remote: String, local: String): Boolean {
        fun parts(v: String) = v.split('.', '-').map { it.toIntOrNull() ?: 0 }
        val a = parts(remote); val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    suspend fun download(context: Context, release: Release, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val out = File(dir, File(release.apkName).name.ifBlank { "Repisa.apk" })
        // Se descarga aparte y solo se da por buena si llegó entera (si se corta internet, el instalador de Android
        // daba «error al analizar el paquete» con el APK a medias).
        val part = File(dir, out.name + ".part")
        Http.client.newCall(Request.Builder().url(release.apkUrl).build()).execute().use { r ->
            if (!r.isSuccessful) error("HTTP ${r.code}")
            val body = r.body ?: error("sin datos")
            val total = body.contentLength().takeIf { it > 0 }
            var done = 0L
            body.byteStream().use { input ->
                part.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        output.write(buf, 0, n)
                        done += n
                        total?.let { onProgress(done.toFloat() / it) }
                    }
                }
            }
            if (total != null && done != total) { part.delete(); error("descarga incompleta") }
        }
        if (!part.renameTo(out)) { part.copyTo(out, overwrite = true); part.delete() }
        // Antes de abrir el instalador: el APK tiene que ser de Repisa y estar firmado con la misma clave que la app
        // instalada. Si alguien cambiara el archivo de la release, no se instala.
        verify(context, out)?.let { problem -> out.delete(); throw SecurityException(problem) }
        out
    }

    /** Huellas SHA-256 de los certificados que firman un paquete. */
    @Suppress("DEPRECATION")
    private fun signers(info: android.content.pm.PackageInfo?): Set<String> {
        if (info == null) return emptySet()
        val certs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.signingInfo?.let { si -> if (si.hasMultipleSigners()) si.apkContentsSigners else si.signingCertificateHistory }?.toList().orEmpty()
        } else info.signatures?.toList().orEmpty()
        val md = java.security.MessageDigest.getInstance("SHA-256")
        return certs.map { c -> md.digest(c.toByteArray()).joinToString("") { "%02x".format(it) } }.toSet()
    }

    /**
     * null si [apk] es una versión de Repisa firmada con la misma clave que la instalada; si no, el motivo.
     * (Android tampoco instalaría encima una app firmada con otra clave, pero así se avisa antes y se borra.)
     */
    @Suppress("DEPRECATION")
    fun verify(context: Context, apk: File): String? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            else android.content.pm.PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(apk.path, flags) ?: return "bad_apk"
        if (archive.packageName != context.packageName) return "other_app"
        val mine = signers(runCatching { pm.getPackageInfo(context.packageName, flags) }.getOrNull())
        val theirs = signers(archive)
        if (mine.isEmpty() || theirs.isEmpty() || theirs.none { it in mine }) return "bad_signature"
        return null
    }

    /** ¿Puede Repisa abrir el instalador? (Android pide permitir «instalar apps desconocidas» una vez). */
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun permissionIntent(context: Context): Intent =
        Intent(AndroidSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
