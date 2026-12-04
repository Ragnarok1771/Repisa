package com.repisa.app.render

import android.graphics.Canvas
import android.view.View
import android.view.WindowManager

/**
 * Dibuja encima de [main] las demás ventanas abiertas (avisos, ventanas flotantes y menús desplegables) como las
 * pone Android: las ventanas, centradas y con el fondo oscurecido; los menús, en su sitio.
 */
fun drawOtherWindows(main: View, c: Canvas) {
    val wmg = Class.forName("android.view.WindowManagerGlobal").getMethod("getInstance").invoke(null)
    @Suppress("UNCHECKED_CAST")
    val roots = (wmg.javaClass.getDeclaredField("mViews").apply { isAccessible = true }.get(wmg) as List<View>)
        .filter { it !== main && it.isShown && it.width > 0 }
    roots.forEach { d ->
        val lp = d.layoutParams as? WindowManager.LayoutParams
        val popup = lp != null && lp.type in WindowManager.LayoutParams.FIRST_SUB_WINDOW..WindowManager.LayoutParams.LAST_SUB_WINDOW
        if (popup) {
            val loc = IntArray(2); d.getLocationOnScreen(loc)
            c.save(); c.translate((lp?.x ?: loc[0]).toFloat(), (lp?.y ?: loc[1]).toFloat()); d.draw(c); c.restore()
        } else {
            // Oscurecido según la ventana y en su sitio (centrada o, como el teclado del mando, abajo).
            val dim = if (lp != null && lp.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0) lp.dimAmount else 0.6f
            c.drawColor(((dim * 255).toInt().coerceIn(0, 255) shl 24))
            val bottom = lp != null && (lp.gravity and android.view.Gravity.VERTICAL_GRAVITY_MASK) == android.view.Gravity.BOTTOM
            c.save(); c.translate((main.width - d.width) / 2f, if (bottom) (main.height - d.height).toFloat() else (main.height - d.height) / 2f)
            d.draw(c); c.restore()
        }
    }
}
