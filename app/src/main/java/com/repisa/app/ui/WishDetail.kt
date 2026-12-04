package com.repisa.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repisa.app.R
import com.repisa.app.data.PriceHistory
import com.repisa.app.sources.Prices
import com.repisa.app.sources.StoreDeal
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private val Gold = Color(0xFFFFD27A)
private val Muted = Color(0xFFBFA98A)
private val Green = Color(0xFFA4E86A)
private val Card = Color(0x1FFFFFFF)

/** Bandera del país a partir de su código («CL» → 🇨🇱). */
private fun flag(cc: String) = if (cc.length == 2 && cc.all { it in 'A'..'Z' })
    String(Character.toChars(0x1F1E6 + (cc[0] - 'A'))) + String(Character.toChars(0x1F1E6 + (cc[1] - 'A'))) else "🏳"

private fun countryName(cc: String) = Locale("", cc).getDisplayCountry(Locale.getDefault()).ifBlank { cc }

/**
 * Ficha de un juego de la lista de deseos: carátula, botón a la tienda, precio en cada país (como la tabla de SteamDB,
 * pasado a tu moneda), Steam contra Epic y otras tiendas, mínimo histórico e historial de rebajas.
 */
@Composable
fun WishDetail(vm: LibraryViewModel) {
    val view by vm.priceView.collectAsState()
    val v = view ?: return
    val rates by vm.priceRates.collectAsState()
    val chosen by vm.priceCurrency.collectAsState()
    val report = v.report
    val regions = report?.regions.orEmpty()
    val cur = chosen ?: Prices.currencyOf(v.country, regions)
    val rows = remember(regions, cur, rates) { Prices.table(regions, cur, rates) }
    val mine = regions.firstOrNull { it.country == v.country }
    // null si ya está en tu moneda (así no sale «5 US$ ≈ 5 US$»).
    fun conv(amount: Double, from: String) = if (from == cur) null else Prices.convert(amount, from, cur, rates)?.let { Prices.format(it, cur) }

    Dialog(onDismissRequest = { vm.closeWish() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val maxH = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp - 40).coerceAtLeast(320).dp
        androidx.compose.material3.Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF2A211B),
            modifier = Modifier.widthIn(max = 1000.dp).fillMaxWidth(0.95f).height(maxH.coerceAtMost(520.dp))) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                // Cabecera: nombre, moneda, volver a consultar y cerrar.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐ " + v.item.name, color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = DisplayFont,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    CurrencyPicker(chosen, Prices.currencyOf(v.country, regions)) { vm.setPriceCurrency(it) }
                    TextButton(onClick = { vm.refreshPrices() }, enabled = !v.loading) { Text("🔄", fontSize = 16.sp) }
                    TextButton(onClick = { vm.closeWish() }) { Text("✕", color = Color.White, fontSize = 18.sp) }
                }
                Row(Modifier.weight(1f).padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Izquierda: carátula, precio actual y botones.
                    Column(Modifier.width(160.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GameBox(v.item.toGame(), 200.dp, showStatus = false)
                        // El recién consultado si lo hay (el de la lista puede ser de hace horas).
                        if (mine != null) CurrentPrice(mine.text, mine.initialText, mine.discount, mine.cents, mine.currency, ::conv, cur)
                        else CurrentPrice(v.item.price, v.item.originalPrice, v.item.discountPct, v.item.priceCents, null, ::conv, cur)
                        Button(onClick = { vm.launcher.openSteamStore("https://store.steampowered.com/app/${v.item.appId}") },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF2A1A0A)),
                            modifier = Modifier.fillMaxWidth()) { Text("🛒 " + stringResource(R.string.price_open_steam), fontWeight = FontWeight.Bold) }
                        // Otra tienda solo si de verdad sale más barata que Steam.
                        val best = report?.deals?.firstOrNull()
                        val steam = report?.deals?.firstOrNull { it.storeId == Prices.STEAM }
                        if (best != null && best.storeId != Prices.STEAM && (steam == null || best.usd < steam.usd - 0.005)) OutlinedButton(
                            onClick = { vm.launcher.openUrl(best.url) }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.price_cheapest_store, best.store), color = Color.White, fontSize = 12.sp, maxLines = 2)
                        }
                    }
                    // Centro: precio por país.
                    Column(Modifier.weight(1.35f)) {
                        Text("🌎 " + stringResource(R.string.price_by_country), color = Color.White, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.price_sorted, cur), color = Muted, fontSize = 11.sp)
                        when {
                            rows.isEmpty() && v.loading -> Loading(stringResource(R.string.price_loading, Prices.COUNTRIES.size))
                            // Steam respondió pero no lo vende en ningún país (gratis, sin salir...).
                            rows.isEmpty() && report != null -> Text(stringResource(R.string.wish_no_price), color = Muted, fontSize = 13.sp,
                                modifier = Modifier.padding(top = 12.dp))
                            rows.isEmpty() -> Column(Modifier.padding(top = 12.dp)) {
                                Text(v.error ?: stringResource(R.string.price_error), color = Color(0xFFFFB4A8), fontSize = 13.sp)
                                TextButton(onClick = { vm.refreshPrices() }) { Text("🔄 " + stringResource(R.string.price_retry), color = Gold) }
                            }
                            else -> LazyColumn(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                items(rows, key = { it.region.country }) { r -> CountryRow(r, r.region.country == v.country, cur) }
                            }
                        }
                    }
                    // Derecha: mínimos, tiendas e historial.
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Lowest(report, v, ::conv)
                        Stores(report?.deals, v.loading && report == null, ::conv, onOpen = { vm.launcher.openUrl(it) },
                            onSearchEpic = { vm.launcher.openUrl("https://store.epicgames.com/browse?q=" + android.net.Uri.encode(v.item.name)) })
                        History(v.history.filter { it.country == v.country })
                    }
                }
                val checked = report?.checkedAt?.takeIf { it > 0 }
                Text((if (checked != null) "🕒 " + stringResource(R.string.price_checked,
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(checked))) + " · " else "") +
                    stringResource(R.string.price_sources), color = Muted, fontSize = 10.sp, maxLines = 2, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun Loading(text: String) {
    Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CircularProgressIndicator(Modifier.size(22.dp), color = Gold, strokeWidth = 2.dp)
        Text(text, color = Muted, fontSize = 13.sp)
    }
}

/** Precio actual en tu tienda (con la rebaja si la hay) y lo que es en la moneda elegida. */
@Composable
private fun CurrentPrice(text: String?, original: String?, discount: Int, cents: Long?, currency: String?,
                         conv: (Double, String) -> String?, cur: String) {
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (discount > 0) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Badge(discount)
            original?.let { Text(it, color = Color(0xFFAAAAAA), fontSize = 11.sp, style = TextStyle(textDecoration = TextDecoration.LineThrough)) }
        }
        Text(text ?: stringResource(R.string.wish_no_price), color = if (discount > 0) Color(0xFFBEEE62) else Color.White,
            fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        if (cents != null && currency != null && currency != cur) conv(cents / 100.0, currency)?.let {
            Text("≈ $it", color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Badge(pct: Int) {
    Text("−$pct%", color = Color(0xFF0E2A12), fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1,
        modifier = Modifier.background(Green, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp))
}

/** Una fila de la tabla por país: bandera y nombre, precio allí y lo que es en tu moneda. */
@Composable
private fun CountryRow(r: Prices.Row, you: Boolean, cur: String) {
    val p = r.region
    Row(Modifier.fillMaxWidth()
        .background(when { r.cheapest -> Color(0x3364C850); you -> Color(0x33FFD27A); else -> Color.Transparent }, RoundedCornerShape(6.dp))
        .padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(flag(p.country) + " " + countryName(p.country) + if (you) " (" + stringResource(R.string.price_you) + ")" else "",
            color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        // Columnas de ancho fijo para que todo quede alineado aunque el precio sea largo («COL$ 18.999»).
        Box(Modifier.width(44.dp)) { if (p.discount > 0) Badge(p.discount) }
        Text(p.text, color = if (p.discount > 0) Color(0xFFBEEE62) else Color(0xFFE8D5B5), fontSize = 12.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.width(88.dp))
        Text(when {
            r.converted == null -> ""
            p.currency == cur -> Prices.format(r.converted, cur)
            else -> "≈ " + Prices.format(r.converted, cur)
        }, color = if (r.cheapest) Green else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
            textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.width(86.dp))
        Text(if (r.cheapest) "🏆" else "", fontSize = 12.sp, modifier = Modifier.width(20.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
}

/** Mínimo histórico de todas las tiendas (CheapShark) y el más bajo que ha visto Repisa en tu tienda. */
@Composable
private fun Lowest(report: com.repisa.app.sources.PriceReport?, v: LibraryViewModel.PriceView, conv: (Double, String) -> String?) {
    val date = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("📉 " + stringResource(R.string.price_lowest_ever), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        val low = report?.lowestUsd
        if (low != null) Text(Prices.format(low, "USD") + (conv(low, "USD")?.let { "  ≈ $it" } ?: "") +
            (report.lowestAt?.let { " · " + date.format(Date(it)) } ?: ""), color = Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        else Text(if (v.loading) "…" else "—", color = Muted, fontSize = 12.sp)
        Text("👀 " + stringResource(R.string.price_lowest_seen), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp))
        val seen = PriceHistory.lowest(v.history, v.country)
        if (seen != null) Text(seen.text + " · " + date.format(Date(seen.at)) + if (seen.discount > 0) "  (−${seen.discount}%)" else "",
            color = Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        else Text(stringResource(R.string.price_lowest_none), color = Muted, fontSize = 11.sp)
    }
}

/** Steam y Epic siempre (aunque Epic no lo venda) y las otras tiendas con oferta, de más barata a más cara. */
@Composable
private fun Stores(deals: List<StoreDeal>?, loading: Boolean, conv: (Double, String) -> String?, onOpen: (String) -> Unit, onSearchEpic: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("🏪 " + stringResource(R.string.price_stores), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.price_stores_note), color = Muted, fontSize = 10.sp)
        if (deals == null) { Text(if (loading) "…" else "—", color = Muted, fontSize = 12.sp); return@Column }
        val shown = buildList {
            deals.firstOrNull { it.storeId == Prices.STEAM }?.let(::add)
            deals.firstOrNull { it.storeId == Prices.EPIC }?.let(::add)
            addAll(deals.filter { it.storeId != Prices.STEAM && it.storeId != Prices.EPIC }.take(3))
        }.sortedBy { it.usd }
        shown.forEach { d ->
            Row(Modifier.fillMaxWidth().clickable { onOpen(d.url) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(d.store, color = if (d.storeId == Prices.STEAM || d.storeId == Prices.EPIC) Gold else Color.White, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (d.discount > 0) { Badge(d.discount); Spacer(Modifier.width(4.dp)) }
                Text(Prices.format(d.usd, "USD") + (conv(d.usd, "USD")?.let { " ≈ $it" } ?: ""), color = Color(0xFFE8D5B5), fontSize = 12.sp, maxLines = 1)
                Text(" ›", color = Muted, fontSize = 12.sp)
            }
        }
        if (deals.none { it.storeId == Prices.EPIC }) Row(Modifier.fillMaxWidth().clickable(onClick = onSearchEpic).padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Epic Games Store", color = Gold, fontSize = 12.sp, maxLines = 1, modifier = Modifier.padding(end = 6.dp))
            Text(stringResource(R.string.price_not_sold) + " · 🔎 " + stringResource(R.string.price_search_epic), color = Muted, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.weight(1f))
        }
    }
}

/** Rebajas y cambios de precio que Repisa ha visto en tu tienda (lo más nuevo arriba). */
@Composable
private fun History(points: List<com.repisa.app.data.PricePoint>) {
    val date = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    Column(Modifier.fillMaxWidth().background(Card, RoundedCornerShape(10.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("🏷 " + stringResource(R.string.price_history), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (points.size < 2) Text(stringResource(R.string.price_history_none), color = Muted, fontSize = 11.sp)
        points.asReversed().take(12).forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(date.format(Date(p.at)), color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                if (p.discount > 0) { Badge(p.discount); Spacer(Modifier.width(4.dp)) }
                else Text(stringResource(R.string.price_regular) + "  ", color = Muted, fontSize = 10.sp)
                Text(p.text, color = if (p.discount > 0) Color(0xFFBEEE62) else Color(0xFFE8D5B5), fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}

/** Selector de moneda: «Automática» (la de tu tienda) o una a elegir; se usa en la ficha y en Ajustes. */
@Composable
fun CurrencyPicker(chosen: String?, auto: String, light: Boolean = true, onPick: (String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val locale = Locale.getDefault()
    fun name(code: String) = runCatching { java.util.Currency.getInstance(code).getDisplayName(locale) }.getOrDefault(code)
    Box {
        TextButton(onClick = { open = true }) {
            Text("💱 " + stringResource(R.string.price_currency) + ": ", color = Muted, fontSize = 12.sp)
            Text((chosen ?: stringResource(R.string.price_currency_auto, auto)) + " ▾", color = if (light) Color.White else Gold,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            DropdownMenuItem(text = { Text(stringResource(R.string.price_currency_auto, auto), fontWeight = if (chosen == null) FontWeight.Bold else null) },
                onClick = { open = false; onPick(null) })
            Prices.CURRENCIES.forEach { c ->
                DropdownMenuItem(text = { Text("$c · ${name(c)}", fontWeight = if (chosen == c) FontWeight.Bold else null) },
                    onClick = { open = false; onPick(c) })
            }
        }
    }
}
