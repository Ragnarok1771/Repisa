package com.repisa.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * El icono de una app instalada, dibujado a [px] píxeles en segundo plano (null mientras carga o si no está instalada).
 * Lo usan la lista de Ajustes → Juegos de Android y el teléfono de la animación.
 */
@Composable
fun rememberAppIcon(pkg: String, px: Int): ImageBitmap? {
    val context = LocalContext.current
    val icon by produceState<ImageBitmap?>(null, pkg, px) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val d = context.packageManager.getApplicationIcon(pkg)
                val b = android.graphics.Bitmap.createBitmap(px, px, android.graphics.Bitmap.Config.ARGB_8888)
                d.setBounds(0, 0, px, px); d.draw(android.graphics.Canvas(b))
                b.asImageBitmap()
            }.getOrNull()
        }
    }
    return icon
}
