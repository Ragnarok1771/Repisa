package com.repisa.app.launch

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import coil3.request.allowHardware
import coil3.toBitmap
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.ui.SoftBlur
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * La pantalla «Cerrando…» que tapa la de arriba mientras se fuerza la detención del juego: la carátula desenfocada
 * de fondo, la carátula nítida abajo a la izquierda con el nombre del juego y una barra dorada que se va llenando.
 * Está hecha con vistas normales de Android (es una capa del servicio de accesibilidad, fuera de Repisa).
 * Todo se mide respecto a la altura de la pantalla, así se ve igual con cualquier densidad.
 */
class ClosingCover(ctx: Context, title: String?, private val coverUrl: String?) : FrameLayout(ctx) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val backdrop = ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
    private val cover = ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP; visibility = GONE }
    private val bar = Bar(ctx)
    private var anim: ValueAnimator? = null

    init {
        setBackgroundColor(0xFF16100C.toInt())
        val h = ctx.resources.displayMetrics.heightPixels.toFloat()
        val w = ctx.resources.displayMetrics.widthPixels.toFloat()
        // 1 «u» = lo que medía 1 dp en el diseño elegido (pantalla de 540 de alto).
        val u = minOf(h, w * 9f / 16f) / 540f
        fun px(v: Float) = (v * u).toInt()

        addView(backdrop, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(View(ctx).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x8C000000.toInt(), 0xB3000000.toInt(), 0xE616100C.toInt()))
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        val font = runCatching { androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.fredoka) }.getOrNull()
        fun text(t: String, size: Float, color: Int, bold: Boolean, display: Boolean) = TextView(ctx).apply {
            text = t
            setTextSize(TypedValue.COMPLEX_UNIT_PX, size * u)
            setTextColor(color)
            if (display && font != null) { typeface = font; fontVariationSettings = "'wght' 700" }
            else if (bold) typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, 700, false)
            includeFontPadding = false
        }
        val name = title.orEmpty()
        val titleSize = when { name.length > 40 -> 26f; name.length > 24 -> 30f; else -> 34f }
        val label = text(L10n.s(R.string.closing_label).uppercase(L10n.current?.locale ?: java.util.Locale.getDefault()),
            13f, 0xFFFFD27A.toInt(), bold = true, display = false).apply { letterSpacing = 3f / 13f }
        val titleView = text(name, titleSize, 0xFFF3E6D3.toInt(), bold = true, display = true).apply {
            maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            setLineSpacing(0f, 1.1f)
            setPadding(0, px(3f), 0, px(3f))
            visibility = if (name.isBlank()) GONE else VISIBLE
        }
        val back = text(L10n.s(R.string.closing_back), 15f, 0xFFD9C7AE.toInt(), bold = false, display = false)

        val texts = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(label); addView(titleView); addView(back)
        }
        val coverH = px(170f)
        cover.apply {
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) = outline.setRoundRect(0, 0, view.width, view.height, 8f * u)
            }
            clipToOutline = true
            elevation = 14f * u
        }
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            addView(cover, LinearLayout.LayoutParams(coverH * 2 / 3, coverH).apply { marginEnd = px(24f) })
            addView(texts, LinearLayout.LayoutParams(minOf(px(600f), (w - px(80f) - coverH).toInt()), LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        val column = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(40f), px(40f), px(40f), px(40f))
            addView(row)
            addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, px(5f)).apply { topMargin = px(22f) })
        }
        addView(column, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))

        loadImages()
        // La barra avanza despacio mientras se cierra (nunca llega sola al final): se completa al terminar.
        anim = ValueAnimator.ofFloat(0f, 0.85f).apply {
            duration = 3200
            interpolator = DecelerateInterpolator(1.4f)
            addUpdateListener { bar.progress = it.animatedValue as Float }
            start()
        }
    }

    /** Carátula nítida delante y la misma, desenfocada (poco), de fondo. Desde la caché de Repisa: suele ser al momento. */
    private fun loadImages() {
        val url = coverUrl ?: return
        scope.launch {
            val bmp = runCatching {
                val loader = coil3.SingletonImageLoader.get(context)
                val req = coil3.request.ImageRequest.Builder(context).data(url)
                    .size(600, 900)
                    .allowHardware(false)
                    .build()
                (loader.execute(req) as? coil3.request.SuccessResult)?.image?.toBitmap()
            }.getOrNull() ?: return@launch
            cover.setImageBitmap(bmp); cover.visibility = VISIBLE
            val blurred = withContext(Dispatchers.Default) { runCatching { SoftBlur.blur(bmp, 2) }.getOrNull() }
            blurred?.let { backdrop.setImageBitmap(it) }
        }
    }

    /** Para las pruebas de dibujo: la barra quieta en [p]. */
    internal fun previewProgress(p: Float) { anim?.cancel(); bar.progress = p }

    /** El cierre terminó: la barra se llena en [ms] y luego se llama a [then]. */
    fun complete(ms: Long, then: () -> Unit) {
        anim?.cancel()
        anim = ValueAnimator.ofFloat(bar.progress, 1f).apply {
            duration = ms
            interpolator = DecelerateInterpolator()
            addUpdateListener { bar.progress = it.animatedValue as Float }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(a: android.animation.Animator) = then()
            })
            start()
        }
    }

    /** Se quita la capa: se para la animación y se sueltan las imágenes (no queda nada trabajando). */
    fun release() {
        anim?.removeAllListeners(); anim?.cancel(); anim = null
        scope.cancel()
        cover.setImageDrawable(null); backdrop.setImageDrawable(null)
    }

    /** Barra dorada redondeada sobre un fondo translúcido. */
    private class Bar(ctx: Context) : View(ctx) {
        var progress = 0f
            set(v) { field = v; invalidate() }
        private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33FFFFFF }
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFD27A.toInt() }
        private val r = RectF()
        override fun onDraw(c: Canvas) {
            val rad = height / 2f
            r.set(0f, 0f, width.toFloat(), height.toFloat()); c.drawRoundRect(r, rad, rad, track)
            if (progress > 0f) { r.set(0f, 0f, maxOf(height.toFloat(), width * progress), height.toFloat()); c.drawRoundRect(r, rad, rad, fill) }
        }
    }
}
