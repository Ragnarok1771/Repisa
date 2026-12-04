package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repisa.app.R
import com.repisa.app.i18n.L10n
import com.repisa.app.model.Game
import com.repisa.app.model.RatingScale
import com.repisa.app.model.formatPlaytime
import com.repisa.app.model.label
import com.repisa.app.model.playStatus
import kotlinx.coroutines.launch

private val CARD_W = 640.dp
private val CARD_H = 360.dp
private val Gold = Color(0xFFFFD27A)
private val Muted = Color(0xFFBFA98A)

/**
 * Compartir la ficha de un juego como imagen: carátula, tu nota con estrellas, tus aspectos, tu reseña, horas, estado,
 * logros y Metacritic. Se elige qué incluir y se comparte (Discord, WhatsApp...) o se guarda en la galería.
 */
@Composable
fun ShareCardDialog(game: Game, vm: LibraryViewModel, onClose: () -> Unit) {
    val scale by vm.ratingScale.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberCaptureLayer()
    var withAspects by remember { mutableStateOf(game.rating != null) }
    var withReview by remember { mutableStateOf(!game.rating?.note.isNullOrBlank() || !game.notes.isNullOrBlank()) }
    var note by remember { mutableStateOf<String?>(null) }
    val savedMsg = stringResource(R.string.share_saved)
    val failMsg = stringResource(R.string.share_failed)
    val shareText = game.rating?.let { stringResource(R.string.card_share_text_rated, game.title, scale.format(it.overall), scale.max) }
        ?: stringResource(R.string.card_share_text, game.title)
    val file = "Repisa-" + game.title.filter { it.isLetterOrDigit() || it == ' ' }.trim().replace(' ', '-').take(40)
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxWidth(0.95f).background(Color(0xF22A211B), RoundedCornerShape(20.dp)).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("📤 " + stringResource(R.string.card_title), color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                Spacer(Modifier.width(12.dp))
                if (game.rating != null) FilterChip(withAspects, { withAspects = !withAspects }, { Text(stringResource(R.string.card_with_aspects)) })
                FilterChip(withReview, { withReview = !withReview }, { Text(stringResource(R.string.card_with_review)) })
            }
            // La tarjeta a su tamaño de verdad, encogida para que quepa en la pantalla.
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f, fill = false), contentAlignment = Alignment.Center) {
                val avail = (LocalContext.current.resources.configuration.screenHeightDp - 170).coerceAtLeast(200).dp
                val fit = minOf(1f, maxWidth / CARD_W, avail / CARD_H)
                Box(Modifier.size(CARD_W * fit, CARD_H * fit), contentAlignment = Alignment.Center) {
                    Box(Modifier.requiredSize(CARD_W, CARD_H).graphicsLayer { scaleX = fit; scaleY = fit }) {
                        Capturable(layer) { GameCard(game, scale, withAspects, withReview) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { scope.launch { ImageExport.share(context, captureBitmap(layer), file, shareText) } },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0A84A), contentColor = Color(0xFF2A1C14))) {
                    Text("📤 " + stringResource(R.string.share_share))
                }
                Button(onClick = {
                    scope.launch {
                        note = if (ImageExport.saveToGallery(context, captureBitmap(layer), "$file-${System.currentTimeMillis() / 1000}")) savedMsg else failMsg
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0A84A), contentColor = Color(0xFF2A1C14))) {
                    Text("💾 " + stringResource(R.string.share_save))
                }
                OutlinedButton(onClick = onClose) { Text(stringResource(R.string.close), color = Color.White) }
            }
            note?.let { Text(it, color = Muted, fontSize = 12.sp) }
        }
    }
}

/** La tarjeta en sí (640 × 360): lo que sale en la imagen. */
@Composable
fun GameCard(game: Game, scale: RatingScale, withAspects: Boolean, withReview: Boolean) {
    val r = game.rating
    val review = (r?.note?.takeIf { it.isNotBlank() } ?: game.notes?.takeIf { it.isNotBlank() })?.trim()
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF3A2618), Color(0xFF1A110C), Color(0xFF2B1C12))))
        .border(2.dp, Color(0x66FFD27A), RoundedCornerShape(0.dp))) {
        Row(Modifier.fillMaxSize().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GameBox(game, 250.dp, showStatus = true)
            }
            Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(game.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 26.sp)
                Text(listOfNotNull(game.console.label, game.releaseYear?.toString(), game.developer, game.playStatus?.let { "${it.icon} ${it.label}" })
                    .joinToString(" · "), color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (r != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(scale.format(r.overall), color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                    Column {
                        Stars(r.stars, 16.dp)
                        Text(stringResource(R.string.card_my_score, scale.max), color = Muted, fontSize = 11.sp)
                    }
                }
                if (withAspects && r != null) Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    r.criteria.filter { it.weight > 0 }.take(8).chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            pair.forEach { c ->
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    Text(c.name, color = Color(0xFFE8D5B5), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(92.dp))
                                    Box(Modifier.weight(1f).height(7.dp).background(Color(0x22FFFFFF), RoundedCornerShape(3.dp))) {
                                        Box(Modifier.fillMaxWidth(c.score.coerceIn(0.02f, 1f)).height(7.dp).background(Color(0xFFE0A84A), RoundedCornerShape(3.dp)))
                                    }
                                    Text(scale.format(c.score), color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(start = 6.dp).width(30.dp))
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                if (withReview && review != null) Text("“$review”", color = Color(0xFFF3E6D3), fontSize = 13.sp, fontStyle = FontStyle.Italic,
                    maxLines = if (withAspects && r != null) 3 else 6, overflow = TextOverflow.Ellipsis, lineHeight = 17.sp)
                Spacer(Modifier.weight(1f))
                // Abajo: horas, logros y Metacritic; y la firma de Repisa.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(listOfNotNull(
                        game.totalMinutes.takeIf { it > 0 }?.let { "⏱ " + formatPlaytime(it) },
                        game.achTotal?.takeIf { it > 0 }?.let { "🏆 ${game.achUnlocked ?: 0}/$it" },
                        game.metascore?.let { "Metacritic $it" },
                    ).joinToString("   "), color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
                    Text("Repisa", color = Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont)
                }
            }
        }
    }
}
