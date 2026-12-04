package com.repisa.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.data.Updater

/**
 * Aviso de versión nueva con sus notas del parche y tres opciones:
 * - Actualizar ahora: descarga el APK (con su progreso) y abre el instalador de Android.
 * - Más tarde: se cierra y vuelve a salir la próxima vez que abras Repisa (atrás/B hace lo mismo).
 * - Omitir esta versión: no vuelve a avisar de ella (la siguiente sí; desde Ajustes se puede instalar igual).
 * Si la versión es obligatoria (arregla algo importante), solo se puede actualizar.
 */
@Composable
fun UpdateDialog(release: Updater.Release, progress: Float?, onUpdate: () -> Unit, onLater: () -> Unit, onSkip: () -> Unit) {
    val mandatory = release.mandatory
    val downloading = progress != null
    // Las notas se limpian una vez (mientras descarga, el aviso se redibuja con cada trozo del progreso).
    val notes = remember(release) { release.cleanNotes }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    AlertDialog(
        onDismissRequest = { if (!mandatory && !downloading) onLater() },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = !mandatory, dismissOnClickOutside = false, usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 720.dp).padding(horizontal = 24.dp),
        title = { Text(stringResource(R.string.update_title, release.version)) },
        text = {
            Column {
                Text(stringResource(R.string.update_current, com.repisa.app.BuildConfig.VERSION_NAME), fontSize = 13.sp,
                    color = Color(0xFFBFA98A), modifier = Modifier.padding(bottom = 6.dp))
                if (mandatory) Text(stringResource(R.string.update_required), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFFB4A8), modifier = Modifier.padding(bottom = 8.dp))
                Text(
                    notes.ifEmpty { stringResource(R.string.update_no_notes) },
                    fontSize = 14.sp, lineHeight = 20.sp,
                    modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()),
                )
                progress?.let {
                    LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                    Text(stringResource(R.string.update_downloading, (it * 100).toInt()), fontSize = 12.sp)
                }
            }
        },
        // Los tres en una fila: Omitir a la izquierda (lo menos habitual), Más tarde y Actualizar ahora a la derecha.
        confirmButton = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Descargando: ya no hay nada que elegir (solo se ve el progreso).
                val choices = !mandatory && !downloading
                if (choices) TextButton(onClick = onSkip) { Text(stringResource(R.string.update_skip), color = Color(0xFFBFA98A)) }
                Spacer(Modifier.weight(1f))
                if (choices) OutlinedButton(onClick = onLater) { Text(stringResource(R.string.update_later)) }
                Button(onClick = onUpdate, enabled = !downloading, modifier = Modifier.focusRequester(first)) {
                    Text(stringResource(R.string.update_now))
                }
            }
        },
    )
}
