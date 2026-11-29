package com.repisa.app.ui

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.repisa.app.CompanionActivity
import com.repisa.app.RepisaApp
import kotlin.math.abs
import coil3.toBitmap
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Burbuja flotante de la partida: el panel de la pantalla de abajo se convierte en un botón pequeño (carátula y tiempo
 * de la sesión) que se puede arrastrar, y la pantalla queda libre para otras apps (un traductor, por ejemplo).
 * Al tocarla vuelve el panel. La sesión sigue contando igual. Vistas de Android sencillas: no gasta casi nada.
 */
class CompanionBubble : Service() {
    private var wm: WindowManager? = null
    private var view: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private var tick: Runnable? = null
    private val scope = kotlinx.coroutines.MainScope()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val displayId = intent?.getIntExtra(EXTRA_DISPLAY, -1) ?: -1
        if (view == null) show(displayId)
        return START_NOT_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun show(displayId: Int) {
        val dm = getSystemService(DisplayManager::class.java)
        val display = dm.getDisplay(displayId) ?: run { stopSelf(); return }
        val ctx = createDisplayContext(display).createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
        val wm = ctx.getSystemService(WindowManager::class.java).also { this.wm = it }
        fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

        val vm = (application as RepisaApp).library()
        val game = vm.playing.value?.let { id -> vm.displayGames.value.firstOrNull { it.id == id || id in it.copyIds } }
        val cover = ImageView(ctx).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(56))
            clipToOutline = true
            background = GradientDrawable().apply { cornerRadius = dp(6).toFloat(); setColor(0xFF3B2516.toInt()) }
        }
        // La carátula, de la caché de imágenes de Repisa (ya está descargada): sale al momento.
        game?.coverUrl?.let { url ->
            scope.launch {
                val req = coil3.request.ImageRequest.Builder(this@CompanionBubble).data(url).size(120, 168).build()
                val img = runCatching { coil3.SingletonImageLoader.get(this@CompanionBubble).execute(req).image }.getOrNull()
                img?.let { cover.setImageBitmap(it.toBitmap()) }
            }
        }
        val time = TextView(ctx).apply {
            setTextColor(0xFFFFD27A.toInt()); textSize = 15f; setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dp(10), 0, dp(6), 0)
        }
        val box = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat(); setColor(0xEE1E140E.toInt()); setStroke(dp(2), 0xFFFFD27A.toInt())
            }
            elevation = dp(6).toFloat()
            addView(cover); addView(time)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(16); y = dp(16) }

        // Arrastrar para moverla; tocar sin mover para volver al panel.
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
        box.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX; val dy = e.rawY - downY
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                    if (moved) {
                        // Siempre dentro de la pantalla: no se puede sacar por los bordes y perderla.
                        val b = wm.currentWindowMetrics.bounds
                        params.x = (startX + dx.toInt()).coerceIn(0, (b.width() - v.width).coerceAtLeast(0))
                        params.y = (startY + dy.toInt()).coerceIn(0, (b.height() - v.height).coerceAtLeast(0))
                        runCatching { wm.updateViewLayout(v, params) }
                    }
                }
                MotionEvent.ACTION_UP -> if (!moved) reopenPanel(displayId)
            }
            true
        }
        runCatching { wm.addView(box, params); view = box }.onFailure { stopSelf(); return }

        // Tiempo de la sesión: cada segundo, solo este texto pequeño.
        val start = vm.settings.pendingSessionStart.takeIf { it > 0 } ?: System.currentTimeMillis()
        tick = object : Runnable {
            override fun run() {
                if (vm.playing.value == null) { stopSelf(); return }
                val s = ((System.currentTimeMillis() - start) / 1000).coerceAtLeast(0)
                time.text = "⏱ %d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60)
                handler.postDelayed(this, 1000)
            }
        }.also { it.run() }
    }

    private fun reopenPanel(displayId: Int) {
        runCatching {
            startActivity(Intent(this, CompanionActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION),
                android.app.ActivityOptions.makeBasic().setLaunchDisplayId(displayId).toBundle())
        }
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        tick?.let { handler.removeCallbacks(it) }
        view?.let { v -> runCatching { wm?.removeView(v) } }
        view = null
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_DISPLAY = "display"

        fun canShow(ctx: Context) = Settings.canDrawOverlays(ctx)

        /** Pantalla de Android para dar el permiso «Mostrar sobre otras apps». */
        fun permissionIntent(ctx: Context) = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        fun start(ctx: Context, displayId: Int) {
            ctx.startService(Intent(ctx, CompanionBubble::class.java).putExtra(EXTRA_DISPLAY, displayId))
        }

        fun stop(ctx: Context) { runCatching { ctx.stopService(Intent(ctx, CompanionBubble::class.java)) } }
    }
}
