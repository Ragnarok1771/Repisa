package com.repisa.app.launch

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Cerrar del todo cualquier juego (emuladores, RetroArch, GameNative con los juegos de PC...) solo con Repisa.
 * Android no deja a una app cerrar otra que tiene un aviso de «se está ejecutando» (como Eden), pero sí deja que un
 * servicio de accesibilidad pulse botones: Repisa abre un instante la «Información de la app» del juego y pulsa
 * «Forzar detención» y «Aceptar», como harías tú a mano. Solo actúa cuando Repisa se lo pide al cerrar un juego.
 */
object ForceStop {
    /** Paquete que hay que cerrar ahora (null = nada pendiente) y hasta cuándo se intenta. */
    @Volatile var pending: String? = null
    @Volatile var deadline = 0L
    @Volatile private var clickedStop = false
    @Volatile private var startedAt = 0L

    /**
     * Cuándo empieza el desvanecimiento del cierre en curso (reloj uptimeMillis; 0 = aún no se sabe). Lo decide la capa
     * de arriba en cuanto Repisa está dibujada, y la pantalla de abajo lo espera para ir exactamente a la vez.
     */
    @Volatile var fadeStart = 0L

    /** true desde que sale «Cerrando…» hasta que se sabe cuándo empieza el desvanecimiento. */
    @Volatile var awaitingFade = false

    /** Las imágenes que pinta Repisa (arriba y abajo) al volver de un cierre: primera, última y cuántas. */
    @Volatile var firstDrawAt = 0L
    @Volatile var lastDrawAt = 0L
    @Volatile var draws = 0

    /** Repisa pintó algo (lo avisan sus dos pantallas mientras sale «Cerrando…»). */
    fun noteDraw() {
        if (!awaitingFade) return
        val now = android.os.SystemClock.uptimeMillis()
        if (draws == 0) firstDrawAt = now
        lastDrawAt = now; draws++
    }

    /**
     * ¿Se puede empezar a desvanecer? Cuando la barra está llena y Repisa ya terminó de cargarse: pintó al menos 3 veces
     * y lleva 150 ms sin cambiar nada (las dos pantallas). Si algo se anima sin parar (la batería cargando), a los 700 ms
     * de su primera imagen; y pase lo que pase, a los 2,5 s del cierre.
     */
    fun fadeReady(now: Long, finishedAt: Long, firstDraw: Long, lastDraw: Long, count: Int, fillMs: Long): Boolean {
        if (now >= finishedAt + 2500) return true
        if (now < finishedAt + fillMs || count == 0) return false
        return (count >= 3 && now - lastDraw >= 150) || now - firstDraw >= 700
    }

    /** Espera (como mucho 3 s) a que se sepa cuándo empieza el desvanecimiento; null si no hay cierre con capa. */
    suspend fun awaitFadeStart(): Long? {
        var waited = 0
        while (awaitingFade && waited < 3000) { kotlinx.coroutines.delay(16); waited += 16 }
        return fadeStart.takeIf { !awaitingFade && it != 0L && it > android.os.SystemClock.uptimeMillis() - 3000 }
    }

    /** true mientras el servicio está encendido (lo avisa él mismo al conectarse). */
    @Volatile var connected = false

    /**
     * ¿Está activado el servicio de Repisa? Android guarda el nombre a veces completo y a veces abreviado
     * («com.repisa.app/.launch.ForceStopService»): se comparan como componentes, no como texto.
     */
    fun isEnabled(ctx: Context): Boolean {
        if (connected) return true
        val me = ComponentName(ctx, ForceStopService::class.java)
        val list = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        if (list.split(':').mapNotNull { ComponentName.unflattenFromString(it.trim()) }.any { it == me }) return true
        val am = ctx.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
        return runCatching {
            am.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { it.resolveInfo?.serviceInfo?.let { s -> s.packageName == me.packageName && s.name == me.className } == true }
        }.getOrDefault(false)
    }

    /** Ajustes de Android → Accesibilidad, para activar el servicio de Repisa. */
    fun settingsIntent() = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Información de la app de Repisa (para permitir los «ajustes restringidos» si Android lo pide). */
    fun appInfoIntent(ctx: Context) = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** Abre la información de la app de [pkg] para que el servicio pulse «Forzar detención». */
    fun start(ctx: Context, pkg: String, options: android.os.Bundle?, title: String? = null, coverUrl: String? = null) {
        pending = pkg; clickedStop = false; deadline = System.currentTimeMillis() + 6000; startedAt = System.currentTimeMillis()
        // La pantalla «Cerrando…» tapa la de arriba: no se ve Ajustes ni el aviso, solo Repisa al volver.
        fadeStart = 0L; firstDrawAt = 0L; lastDrawAt = 0L; draws = 0
        ForceStopService.instance?.let { awaitingFade = true; it.showCover(title, coverUrl); it.startPolling() }
        ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                Intent.FLAG_ACTIVITY_NO_ANIMATION), options)
    }

    internal fun onWindow(service: AccessibilityService, root: AccessibilityNodeInfo?) {
        val pkg = pending ?: return
        if (System.currentTimeMillis() > deadline) { finish(service); return }
        root ?: return
        val r = settingsRes(service)
        if (!clickedStop) {
            val stop = findButton(root, r.forceStop)
            if (stop != null) {
                // Desactivado = ya estaba detenido. Pero al abrir la página Ajustes tarda un instante en saberlo: se espera un poco.
                if (!stop.isEnabled) { if (System.currentTimeMillis() - startedAt > 900) finish(service); return }
                if (clickable(stop)?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) clickedStop = true
            }
        } else {
            // El aviso de confirmación: su botón «Aceptar».
            val ok = root.findAccessibilityNodeInfosByViewId("android:id/button1").firstOrNull()
                ?: findButton(root, r.ok)
            if (ok != null && clickable(ok)?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) finish(service)
        }
    }

    /** El paquete de la app de Ajustes de esta consola (la que abre la información de las apps). */
    fun settingsPackage(ctx: Context): String = runCatching {
        ctx.packageManager.resolveActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")), 0)
            ?.activityInfo?.packageName
    }.getOrNull() ?: "com.android.settings"

    /** Quita la capa que tapaba la pantalla (también si algo falló y se vuelve a Repisa sin más). */
    fun hideCover() { ForceStopService.instance?.hideCover() }

    /** Al volver a Repisa: quita la capa solo si se quedó puesta por error (si se está cerrando, se quita ella sola). */
    fun hideCoverIfIdle() { if (pending == null) ForceStopService.instance?.hideIfIdle() }

    /**
     * Termina: vuelve a Repisa en la pantalla de arriba. Mientras Repisa se dibuja, la barra se completa (medio segundo)
     * y la capa se desvanece; así no se ve Repisa a medio cargar.
     */
    private fun finish(service: AccessibilityService) {
        pending = null
        ForceStopService.instance?.finishCover()
        runCatching {
            service.startActivity(Intent(service, com.repisa.app.RepisaActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_NO_ANIMATION),
                android.app.ActivityOptions.makeBasic().setLaunchDisplayId(android.view.Display.DEFAULT_DISPLAY).toBundle())
        }
    }

    private data class Res(val forceStop: List<String>, val ok: List<String>)
    private var res: Res? = null

    /** Los textos exactos de Ajustes en el idioma de la consola (y los de respaldo en varios idiomas). */
    private fun settingsRes(ctx: Context): Res = res ?: run {
        fun fromSettings(name: String) = runCatching {
            val sp = settingsPackage(ctx)
            val r = ctx.packageManager.getResourcesForApplication(sp)
            r.getIdentifier(name, "string", sp).takeIf { it != 0 }?.let { r.getString(it) }
        }.getOrNull()
        val stop = listOfNotNull(fromSettings("force_stop")) + listOf("Force stop", "Forzar detención", "Forzar cierre", "Forzar parada",
            "Forçar parada", "Forçar paragem", "Forcer l'arrêt", "Forcer l’arrêt", "Beenden erzwingen", "Stopp erzwingen", "Arresto forzato", "Termina")
        val ok = listOfNotNull(fromSettings("dlg_ok"), ctx.getString(android.R.string.ok)) + listOf("OK", "Aceptar", "Accept")
        Res(stop.distinct(), ok.distinct()).also { res = it }
    }

    private fun findButton(root: AccessibilityNodeInfo, texts: List<String>): AccessibilityNodeInfo? {
        for (t in texts) {
            root.findAccessibilityNodeInfosByText(t).firstOrNull { n ->
                n.text?.toString()?.trim()?.equals(t, ignoreCase = true) == true ||
                    n.contentDescription?.toString()?.trim()?.equals(t, ignoreCase = true) == true
            }?.let { return it }
        }
        return null
    }

    /** El propio nodo o el primer padre que se puede pulsar. */
    private fun clickable(n: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var x = n
        while (x != null && !x.isClickable) x = x.parent
        return x
    }
}

/** Servicio de accesibilidad de Repisa: solo pulsa «Forzar detención» cuando Repisa cierra un juego. */
class ForceStopService : AccessibilityService() {
    // Solo recibe avisos de la app de Ajustes: nada del juego ni de otras apps (cero trabajo mientras juegas).
    private var cover: ClosingCover? = null
    private var finishing = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /** Mientras hay un cierre pendiente, mira la pantalla cada 40 ms (sin esperar a los avisos de Android). */
    fun startPolling() {
        handler.removeCallbacksAndMessages(POLL)
        val r = object : Runnable {
            override fun run() {
                if (ForceStop.pending == null) return
                runCatching { ForceStop.onWindow(this@ForceStopService, settingsRoot()) }
                if (ForceStop.pending != null) handler.postAtTime(this, POLL, android.os.SystemClock.uptimeMillis() + 40)
            }
        }
        handler.postAtTime(r, POLL, android.os.SystemClock.uptimeMillis() + 40)
    }

    // ------------------------------------------------------------------ Recuerdos (ver Recaps)

    /** Un solo hilo para reducir y guardar las capturas (sin tocar el hilo de la pantalla ni el del juego). */
    private val recapExec by lazy {
        // Prioridad de segundo plano: reducir y guardar una captura nunca le quita procesador al juego.
        java.util.concurrent.Executors.newSingleThreadExecutor { r ->
            Thread({ android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND); r.run() }, "repisa-recuerdos")
        }
    }

    /** Captura la pantalla del juego cada [com.repisa.app.data.Recaps.EVERY_MS] mientras dure la partida [s]. */
    fun startRecapCaptures(s: com.repisa.app.data.Recaps.Session) {
        handler.removeCallbacksAndMessages(RECAP)
        val r = object : Runnable {
            override fun run() {
                if (com.repisa.app.data.Recaps.active !== s) return
                capture(s) {}
                handler.postAtTime(this, RECAP, android.os.SystemClock.uptimeMillis() + s.every)
            }
        }
        handler.postAtTime(r, RECAP, android.os.SystemClock.uptimeMillis() + com.repisa.app.data.Recaps.FIRST_MS)
    }

    /**
     * Una captura de la pantalla de arriba (la del juego) para la partida [s]; [done] se llama al terminar, salga bien o
     * no (en el hilo de la pantalla). Android la hace sin avisar al juego; aquí solo se reduce y se guarda, en otro hilo.
     * Si un juego no deja capturar (ventana protegida), simplemente no hay foto.
     */
    fun capture(s: com.repisa.app.data.Recaps.Session, done: () -> Unit) {
        // Con la pantalla «Cerrando…» puesta, la captura sería esa pantalla: no se hace.
        if (cover != null || com.repisa.app.data.Recaps.active !== s) { done(); return }
        val finish = { handler.post(done); Unit }
        runCatching {
            takeScreenshot(android.view.Display.DEFAULT_DISPLAY, recapExec, object : TakeScreenshotCallback {
                override fun onSuccess(result: ScreenshotResult) {
                    val hb = result.hardwareBuffer
                    try {
                        val hw = android.graphics.Bitmap.wrapHardwareBuffer(hb, result.colorSpace) ?: return
                        val sw = hw.copy(android.graphics.Bitmap.Config.ARGB_8888, false)
                        hw.recycle()
                        if (sw == null) return
                        // Al tamaño de guardar, sin deformar (los juegos 4:3 siguen siendo 4:3).
                        val k = minOf(com.repisa.app.data.Recaps.H.toFloat() / sw.height, com.repisa.app.data.Recaps.W.toFloat() / sw.width, 1f)
                        val small = if (k < 1f) android.graphics.Bitmap.createScaledBitmap(sw, (sw.width * k).toInt().coerceAtLeast(1),
                            (sw.height * k).toInt().coerceAtLeast(1), true) else sw
                        if (small !== sw) sw.recycle()
                        com.repisa.app.data.Recaps.store(this@ForceStopService, s, small)
                        small.recycle()
                    } catch (_: Throwable) {
                    } finally {
                        runCatching { hb.close() }
                        finish()
                    }
                }
                override fun onFailure(errorCode: Int) { finish() }
            })
        }.onFailure { finish() }
    }

    /** La pantalla «Cerrando [juego]» sobre la de arriba mientras se fuerza la detención. */
    fun showCover(title: String?, coverUrl: String?) {
        if (cover != null) return
        val wm = getSystemService(android.view.WindowManager::class.java) ?: return
        finishing = false
        val v = ClosingCover(com.repisa.app.i18n.L10n.localize(this), title, coverUrl)
        val p = android.view.WindowManager.LayoutParams(
            android.view.WindowManager.LayoutParams.MATCH_PARENT, android.view.WindowManager.LayoutParams.MATCH_PARENT,
            android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            // Translúcida (aunque se ve opaca): si no, al bajarle la opacidad no se vería Repisa detrás y se quitaría de golpe.
            android.graphics.PixelFormat.TRANSLUCENT,
        ).apply { windowAnimations = 0 }
        runCatching { wm.addView(v, p); cover = v }
        // Seguridad: nunca se queda puesta (como mucho 11 s: 6 de intento + 2,5 de espera a Repisa + 1,5 del
        // desvanecimiento más lento + margen).
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ if (cover === v) hideCover() }, 11_000)
    }

    /**
     * El cierre terminó: la barra se llena (0,4 s) y la capa se desvanece poco a poco
     * (0,5 s, o lo elegido en Ajustes → Pantalla) dejando ver Repisa, que
     * ya está dibujada debajo. La pantalla de abajo de Repisa aparece fundiéndose a la vez (ver SecondScreen).
     */
    fun finishCover() {
        val v = cover ?: return
        if (finishing) return
        finishing = true
        val finishedAt = android.os.SystemClock.uptimeMillis()
        v.complete(FILL_MS) {}
        // El desvanecimiento empieza cuando la barra está llena y Repisa terminó de cargarse arriba y abajo (ver
        // ForceStop.fadeReady). Las dos pantallas arrancan en ese mismo instante.
        val check = object : Runnable {
            override fun run() {
                if (cover !== v) return
                val now = android.os.SystemClock.uptimeMillis()
                val ready = ForceStop.fadeReady(now, finishedAt, ForceStop.firstDrawAt, ForceStop.lastDrawAt, ForceStop.draws, FILL_MS)
                if (!ready) { handler.postDelayed(this, 16); return }
                ForceStop.fadeStart = now
                ForceStop.awaitingFade = false
                v.animate().alpha(0f).setDuration(com.repisa.app.data.Settings(this@ForceStopService).closeFadeMs.toLong())
                    .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
                    .withEndAction { if (cover === v) hideCover() }.start()
            }
        }
        handler.post(check)
    }

    /** Quita la capa si no se está cerrando nada (por si se quedó puesta). */
    fun hideIfIdle() { if (!finishing) hideCover() }

    fun hideCover() {
        ForceStop.awaitingFade = false
        val v = cover ?: return
        cover = null; finishing = false
        v.animate().cancel()
        v.release()
        runCatching { getSystemService(android.view.WindowManager::class.java)?.removeView(v) }
    }

    override fun onServiceConnected() {
        instance = this
        ForceStop.connected = true
        runCatching { serviceInfo = serviceInfo.apply { packageNames = arrayOf(ForceStop.settingsPackage(this@ForceStopService)) } }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (ForceStop.pending == null) return
        runCatching { ForceStop.onWindow(this, settingsRoot()) }
    }

    /**
     * La ventana de Ajustes, en cualquiera de las dos pantallas: la ✕ se toca abajo, así que la «ventana activa»
     * puede ser la de abajo mientras la información de la app se abre arriba.
     */
    private fun settingsRoot(): android.view.accessibility.AccessibilityNodeInfo? {
        val sp = ForceStop.settingsPackage(this)
        val all = runCatching {
            val byDisplay = windowsOnAllDisplays
            (0 until byDisplay.size()).flatMap { byDisplay.valueAt(it) }
        }.getOrElse { windows }
        return all.mapNotNull { runCatching { it.root }.getOrNull() }.firstOrNull { it.packageName == sp }
            ?: rootInActiveWindow?.takeIf { it.packageName == sp }
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        handler.removeCallbacksAndMessages(RECAP)
        ForceStop.connected = false
        hideCover(); instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(RECAP)
        ForceStop.connected = false
        hideCover(); instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: ForceStopService? = null
        const val FILL_MS = 400L
        private val POLL = Any()
        private val RECAP = Any()
    }
}
