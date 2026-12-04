package com.repisa.app.ui

import android.os.SystemClock
import android.view.Choreographer
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.abs
import kotlin.math.sign

/**
 * El joystick derecho como la rueda del ratón: mientras está inclinado, en cada fotograma desplaza lo que haya en el
 * centro de [root] (repisas, Ajustes, Diagnóstico, Estadísticas, la ficha...). Un poco inclinado va despacio (para
 * leer); a tope, deprisa (unas dos pantallas por segundo). Suelto, se para.
 */
class StickScroller(private val root: View) {
    /** Inclinación (−1 arriba … 1 abajo; 0 = suelto). */
    var y = 0f
    private var running = false
    private var last = 0L

    fun start() {
        if (running || y == 0f) return
        running = true; last = 0L
        Choreographer.getInstance().postFrameCallback(frame)
    }

    private val frame = object : Choreographer.FrameCallback {
        override fun doFrame(now: Long) {
            val v = y
            if (v == 0f || !root.isAttachedToWindow) { running = false; return }
            val dt = if (last == 0L) 1f / 60 else ((now - last) / 1e9f).coerceIn(0f, 0.05f)
            last = now
            scrollBy(sign(v) * speedDpPerSec(v) * root.resources.displayMetrics.density * dt)
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    /** Desplaza [px] lo que hay en el centro, como una rueda de ratón (positivo = hacia abajo). */
    fun scrollBy(px: Float) {
        if (px == 0f) return
        val factor = ViewConfiguration.get(root.context).scaledVerticalScrollFactor.takeIf { it > 0f } ?: 64f
        val props = arrayOf(MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_MOUSE })
        val coords = arrayOf(MotionEvent.PointerCoords().apply {
            x = root.width / 2f; y = root.height / 2f
            setAxisValue(MotionEvent.AXIS_VSCROLL, -px / factor)
        })
        val t = SystemClock.uptimeMillis()
        val ev = MotionEvent.obtain(t, t, MotionEvent.ACTION_SCROLL, 1, props, coords, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_MOUSE, 0)
        runCatching { root.dispatchGenericMotionEvent(ev) }
        ev.recycle()
    }

    companion object {
        /** Zona muerta (para que no se mueva solo con el joystick casi en el centro). */
        const val DEAD = 0.15f

        /** Velocidad (dp/s) para una inclinación: curva suave, ~30 dp/s apenas inclinado y ~1100 dp/s a tope. */
        fun speedDpPerSec(tilt: Float): Float {
            val t = ((abs(tilt) - DEAD) / (1f - DEAD)).coerceIn(0f, 1f)
            return if (abs(tilt) < DEAD) 0f else 30f + 1070f * t * t
        }
    }
}
