package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repisa.app.R
import com.repisa.app.data.StorageReport
import com.repisa.app.data.formatBytes
import com.repisa.app.model.label

private val Ink = Color(0xFFF3E6D3)
private val Muted = Color(0xFFBFA98A)
private val Gold = Color(0xFFFFD27A)
/** Colores de la barra: un color por sistema (en orden), y fijos para PC, emuladores, sistema y libre. */
private val SYSTEM_COLORS = listOf(Color(0xFF9B59B6), Color(0xFFF28C28), Color(0xFF2ECC71), Color(0xFFE74C3C), Color(0xFF8E7D6A))
private val PC_COLOR = Color(0xFF4A9FE8)
private val APPS_COLOR = Color(0xFFF4C430)
private val OTHER_COLOR = Color(0xFF6B5A4C)
private val FREE_COLOR = Color(0x33FFFFFF)

/**
 * Ajustes → Almacenamiento: cuánto ocupa cada sistema, los juegos de PC (GameNative), los emuladores y lo libre, y qué
 * juegos podrías archivar para hacer sitio. Borrar una ROM nunca borra sus partidas guardadas ni tus datos del juego.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoragePage(vm: LibraryViewModel) {
    val report by vm.storage.collectAsState()
    val progress by vm.storageProgress.collectAsState()
    var deleting by remember { mutableStateOf<StorageReport.Suggestion?>(null) }
    LaunchedEffect(Unit) { vm.scanStorage() }
    val ctx = androidx.compose.ui.platform.LocalContext.current

    Section("🗄 " + stringResource(R.string.storage_title)) {
        val r = report
        if (r == null) {
            Text(progress ?: stringResource(R.string.storage_measuring_start), color = Muted)
            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
            return@Section
        }
        // Lo ya medido se ve mientras se miden los juegos nuevos.
        progress?.let {
            Text(it, color = Muted, fontSize = 13.sp)
            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
        }
        // Si Android no dice el tamaño de la memoria, la barra se reparte entre lo que sí se sabe.
        val knownTotal = r.total > 0
        if (knownTotal) Text(stringResource(R.string.storage_used, formatBytes(r.used), formatBytes(r.total)), color = Ink, fontSize = 22.sp,
            fontWeight = FontWeight.Bold)
        // Barra: cada trozo del ancho que le toca, y lo libre al final.
        fun colorOf(i: Int, s: StorageReport.Segment) = when (s.kind) {
            StorageReport.Kind.SYSTEM -> SYSTEM_COLORS[minOf(i, SYSTEM_COLORS.lastIndex)]
            StorageReport.Kind.PC -> PC_COLOR
            StorageReport.Kind.APPS -> APPS_COLOR
            StorageReport.Kind.OTHER -> OTHER_COLOR
        }
        @Composable fun labelOf(s: StorageReport.Segment) = when (s.kind) {
            StorageReport.Kind.SYSTEM -> s.label.ifEmpty { stringResource(R.string.storage_other_systems) }
            StorageReport.Kind.PC -> stringResource(R.string.storage_pc)
            StorageReport.Kind.APPS -> stringResource(R.string.storage_apps)
            StorageReport.Kind.OTHER -> stringResource(R.string.storage_other)
        }
        var systemIndex = 0
        val colored = r.segments.map { s -> s to colorOf(if (s.kind == StorageReport.Kind.SYSTEM) systemIndex++ else 0, s) }
        Row(Modifier.fillMaxWidth().height(22.dp).clip(RoundedCornerShape(11.dp)).background(FREE_COLOR)) {
            val total = (if (knownTotal) r.total else r.segments.sumOf { it.bytes }).coerceAtLeast(1).toFloat()
            colored.forEach { (s, c) -> if (s.bytes > 0) Box(Modifier.weight(s.bytes / total).height(22.dp).background(c)) }
            if (r.free > 0) Spacer(Modifier.weight(r.free / total))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            colored.forEach { (s, c) -> Legend(c, labelOf(s), formatBytes(s.bytes)) }
            if (knownTotal) Legend(FREE_COLOR, stringResource(R.string.storage_free), formatBytes(r.free))
        }
        if (r.volumes.size > 1) Text(r.volumes.joinToString("  ·  ") {
            ctx.getString(R.string.storage_volume, it.name, formatBytes(it.total - it.free), formatBytes(it.total)) },
            color = Muted, fontSize = 12.sp)
        if (!r.usageAccess) {
            Text(stringResource(R.string.storage_need_access), color = Muted, fontSize = 12.sp)
            OutlinedButton(onClick = { runCatching { ctx.startActivity(com.repisa.app.launch.UsageTracker(ctx).permissionIntent()
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } }) { Text(stringResource(R.string.storage_grant), color = Color.White) }
        }
        if (r.unknown > 0) Text(stringResource(R.string.storage_unknown, r.unknown), color = Muted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { vm.scanStorage(force = true) }, enabled = progress == null) {
                Text("⟳ " + stringResource(R.string.storage_rescan), color = Color.White)
            }
            progress?.let { Text(it, color = Muted, fontSize = 12.sp) }
        }
    }

    val r = report ?: return
    Section("📦 " + stringResource(R.string.storage_suggest_title)) {
        Text(stringResource(R.string.storage_actions_hint), color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
        if (r.suggestions.isEmpty()) Text(stringResource(R.string.storage_suggest_none), color = Muted)
        r.suggestions.forEach { sug -> SuggestionRow(sug, onOpen = { vm.inSettings.value = false; vm.selectedId.value = sug.game.id },
            onDelete = { deleting = sug }) }
        if (r.suggestions.isNotEmpty()) Text(stringResource(R.string.storage_recoverable, formatBytes(r.recoverable)), color = Gold,
            fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp))
    }

    deleting?.let { sug ->
        val files = vm.romFilesOf(sug.game)
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("🗑 " + stringResource(R.string.storage_delete_title, sug.game.title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (files?.blocked == true) Text(stringResource(R.string.storage_blocked), color = Color(0xFFFFB4A8))
                    else {
                        Text(stringResource(R.string.storage_delete_body, formatBytes(sug.bytes)))
                        files?.names?.take(6)?.forEach { Text("• $it", color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        Text(stringResource(R.string.storage_delete_safe), color = Gold, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                if (files != null && !files.blocked && files.uris.isNotEmpty()) TextButton(onClick = { deleting = null; vm.deleteRom(sug.game) }) {
                    Text(stringResource(R.string.storage_delete_confirm), color = Color(0xFFFF8A80))
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Legend(c: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(c, CircleShape).border(1.dp, Color(0x44FFFFFF), CircleShape))
        Text("  $label ", color = Ink, fontSize = 13.sp)
        Text(value, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun SuggestionRow(s: StorageReport.Suggestion, onOpen: () -> Unit, onDelete: () -> Unit) {
    val reason = when (s.reason) {
        StorageReport.Reason.DUPLICATE -> stringResource(R.string.storage_reason_dupe, s.other.orEmpty())
        StorageReport.Reason.COMPLETED -> stringResource(R.string.storage_reason_completed)
        StorageReport.Reason.FINISHED -> stringResource(R.string.storage_reason_finished)
        StorageReport.Reason.ABANDONED -> stringResource(R.string.storage_reason_abandoned)
        StorageReport.Reason.IDLE -> stringResource(R.string.storage_reason_idle, s.days)
        StorageReport.Reason.UNSTARTED -> stringResource(R.string.storage_reason_unstarted)
    }
    Row(Modifier.fillMaxWidth().background(Color(0x33000000), RoundedCornerShape(10.dp)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        GameBox(s.game, 54.dp, showStatus = true)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(s.game.title, color = Ink, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(s.game.console.label + "  ·  " + reason, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(formatBytes(s.bytes), color = Gold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
        TextButton(onClick = onOpen) { Text(stringResource(R.string.storage_open), color = Color.White) }
        OutlinedButton(onClick = onDelete) { Text("🗑 " + stringResource(R.string.storage_delete_rom), color = Color(0xFFFFB4A8)) }
    }
}
