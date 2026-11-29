package com.repisa.app.ui

import android.graphics.Bitmap
import coil3.size.Size
import coil3.transform.Transformation

/**
 * Desenfoque de la carátula para el fondo de la pantalla «cerrando el juego». Se hace a mano (tres pasadas de caja,
 * que equivalen a un desenfoque gaussiano) sobre una copia pequeña de la imagen: es rápido, se ve igual en todos los
 * Android y no deja cuadraditos al ampliarlo a pantalla completa.
 */
class SoftBlur(private val radius: Int, private val width: Int = 160) : Transformation() {
    override val cacheKey = "softblur-$radius-$width"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap = blur(input, radius, width)

    companion object {
        fun blur(input: Bitmap, radius: Int, width: Int = 160): Bitmap {
            val w = width
            val h = (width.toFloat() * input.height / input.width).toInt().coerceAtLeast(1)
            val small = Bitmap.createScaledBitmap(input.copy(Bitmap.Config.ARGB_8888, false), w, h, true)
            val px = IntArray(w * h)
            small.getPixels(px, 0, w, 0, 0, w, h)
            val tmp = IntArray(w * h)
            repeat(3) {
                boxPass(px, tmp, w, h, radius, horizontal = true)
                boxPass(tmp, px, w, h, radius, horizontal = false)
            }
            return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
        }

        /** Una pasada de media móvil en una dirección (los bordes repiten el último píxel). */
        private fun boxPass(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
            val lines = if (horizontal) h else w
            val len = if (horizontal) w else h
            val div = 2 * r + 1
            for (l in 0 until lines) {
                fun at(i: Int): Int { val c = i.coerceIn(0, len - 1); return if (horizontal) src[l * w + c] else src[c * w + l] }
                var sr = 0; var sg = 0; var sb = 0
                for (i in -r..r) { val p = at(i); sr += (p shr 16) and 255; sg += (p shr 8) and 255; sb += p and 255 }
                for (i in 0 until len) {
                    val o = if (horizontal) l * w + i else i * w + l
                    dst[o] = (0xFF shl 24) or ((sr / div) shl 16) or ((sg / div) shl 8) or (sb / div)
                    val add = at(i + r + 1); val sub = at(i - r)
                    sr += ((add shr 16) and 255) - ((sub shr 16) and 255)
                    sg += ((add shr 8) and 255) - ((sub shr 8) and 255)
                    sb += (add and 255) - (sub and 255)
                }
            }
        }
    }
}
