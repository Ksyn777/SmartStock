package pl.smartstock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import java.time.ZoneId
import java.time.Instant
import java.time.format.TextStyle
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Add
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.smartstock.StockViewModel
import pl.smartstock.data.*
import java.util.Date

@Composable
fun RoundIcon(image: ImageVector, color: Color = Color.White, size: Int = 38) {
    Surface(color = color, shape = RoundedCornerShape(8.dp)) {
        Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) {
            Icon(image, contentDescription = null, tint = Ink, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun HomeScreen(products: List<Product>, history: List<StockChange>, model: StockViewModel) {
    val low = products.count { it.isLow() }
    val soon = products.count { it.expiresSoon() }
    val alerts = products.filter { it.isLow() || it.expiresSoon() }
    val good = products.size - alerts.size
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    PageTitle("SmartStock", "Mój magazyn", 0)
                    DataText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
                        color = Muted, size = 12)
                }
                IconButton(onClick = { model.navigate("settings") }, enabled = !model.busy) {
                    Icon(Icons.Default.Settings, contentDescription = "Otwórz ustawienia")
                }
            }
        }
        item {
            StockCard(Color.White) {
                Text("Stan magazynu", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiCell("Produkty", products.size.toString(), Ink, Modifier.weight(1f),
                        { model.openProducts() })
                    KpiCell("Niski stan", low.toString(), Amber, Modifier.weight(1f),
                        { model.openProducts("Niski stan") })
                    KpiCell("Terminy", soon.toString(), Red, Modifier.weight(1f),
                        { model.openProducts("Terminy") })
                }
                HorizontalDivider(color = Line)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("W normie", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    DataText(if (products.isEmpty()) "—" else "${good * 100 / products.size}%",
                        weight = FontWeight.SemiBold)
                }
                if (products.isNotEmpty()) {
                    Text("Zapasy wg jednostki", color = Muted, fontSize = 12.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        products.groupBy { it.unit }.forEach { (unit, items) ->
                            val total = kotlin.math.round(items.sumOf { it.quantity } * 1000) / 1000
                            SmallLabel("${formatAmount(total)} $unit")
                        }
                    }
                }
                Button(onClick = { model.openForm() }, enabled = !model.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(8.dp)) { Text("+ Dodaj produkt") }
            }
        }
        if (model.showAlerts) {
            item {
                SectionHeader("Do sprawdzenia", "Pokaż", { model.openProducts("Ostrzeżenia") })
                if (alerts.isEmpty()) {
                    StockCard(Color.White) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Muted)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Brak ostrzeżeń", fontWeight = FontWeight.SemiBold)
                                Text("Zapasy są w porządku.", color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            items(alerts.take(3), key = { "alert-${it.id}" }) { product ->
                StockCard(Color.White, padding = 10) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp))
                            .background(if (product.expiresSoon()) Red else Amber))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            if (product.isLow()) DataText("Niski stan: ${formatAmount(product.quantity)} ${product.unit}", color = Amber, size = 12)
                            if (product.expiresSoon()) Text(expiryLabel(product.expiry), color = Red, fontSize = 12.sp)
                        }
                        IconButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Zobacz produkt")
                        }
                    }
                }
            }
        }
        item {
            SectionHeader("Aktywność", "Historia", { model.navigate("history") })
            ActivityCard(history)
        }
        item {
            SectionHeader("Ostatnie zmiany", "Wszystkie", { model.navigate("history") })
            if (history.isEmpty()) Text("Nie ma jeszcze zapisanych operacji.", color = Muted, fontSize = 13.sp)
        }
        items(history.take(3), key = { "recent-${it.id}" }) { change -> HistoryRow(change) }
    }
}

@Composable
fun KpiCell(title: String, value: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
        .background(Background).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        DataText(value, color = color, size = 26, weight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionHeader(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { SectionTitle(title) }
        TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(action)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun ActivityCard(history: List<StockChange>) {
    val today = LocalDate.now()
    val days = (6L downTo 0L).map { today.minusDays(it) }
    val counts = days.map { day ->
        history.count { Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate() == day }
    }
    val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    StockCard(Color.White, padding = 12) {
        Text("Ostatnie 7 dni", color = Muted, fontSize = 13.sp)
        DataText("${counts.sum()} operacji", size = 20, weight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEachIndexed { index, day ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    DataText(counts[index].toString(), size = 11, color = Muted)
                    Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(4.dp)).background(Paper),
                        contentAlignment = Alignment.BottomCenter) {
                        if (counts[index] > 0) {
                            Box(Modifier.fillMaxWidth().fillMaxHeight(counts[index].toFloat() / max)
                                .clip(RoundedCornerShape(4.dp)).background(if (day == today) Ink else Inactive))
                        }
                    }
                    Text(day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("pl", "PL")).take(2),
                        fontSize = 11.sp, color = Muted)
                }
            }
        }
    }
}

fun expiryLabel(date: String): String {
    val days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date))
    return when {
        days < 0 -> "Po terminie"
        days == 0L -> "Termin dzisiaj"
        days == 1L -> "Termin jutro"
        else -> "Termin za $days dni"
    }
}

fun displayDate(date: String): String {
    return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
}

@Composable
fun ProductsScreen(products: List<Product>, model: StockViewModel) {
    val matching = products.filter {
        val matchesSearch = it.name.contains(model.search, ignoreCase = true) || it.barcode.contains(model.search)
        val matchesFilter = when (model.productFilter) {
            "Niski stan" -> it.isLow()
            "Terminy" -> it.expiresSoon()
            "Ostrzeżenia" -> it.isLow() || it.expiresSoon()
            else -> true
        }
        matchesSearch && matchesFilter
    }
    val filtered = if (model.sortByQuantity) matching.sortedWith(compareBy<Product> { it.unit }.thenBy { it.quantity }) else matching
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 380.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { PageTitle("Produkty", "Twój magazyn • ${products.size} produktów", 8) }
                    IconButton(onClick = { model.refresh() }, enabled = !model.busy,
                        modifier = Modifier.semantics { contentDescription = "Odśwież listę" }) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                    }
                }
                OutlinedTextField(
                    value = model.search, onValueChange = { model.search = it },
                    placeholder = { Text("Szukaj po nazwie lub kodzie") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") },
                    trailingIcon = { if (model.search.isNotEmpty()) IconButton(onClick = { model.search = "" }) { Icon(Icons.Default.Close, contentDescription = "Wyczyść wyszukiwanie") } },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = Line)
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Wszystkie", "Niski stan", "Terminy", "Ostrzeżenia").forEach { filter ->
                        FilterChip(selected = model.productFilter == filter,
                            onClick = { model.productFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink, selectedLabelColor = Color.White),
                            shape = RoundedCornerShape(8.dp))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Produkty (${filtered.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = { model.sortByQuantity = !model.sortByQuantity },
                            contentPadding = PaddingValues(0.dp)) {
                            Text(if (model.sortByQuantity) "Sortuj: jednostka / ilość" else "Sortuj: A–Z", fontSize = 12.sp)
                        }
                    }
                    Button(onClick = { model.openForm() }, enabled = !model.busy,
                        modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(8.dp)) { Text("+ Dodaj") }
                }
            }
        }
        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                StockCard(Color.White) {
                    RoundIcon(Icons.Default.List, Paper)
                    Text("Brak produktów do wyświetlenia", fontWeight = FontWeight.SemiBold)
                    Text(if (products.isEmpty()) "Dodaj pierwszy produkt do magazynu." else "Zmień filtr lub wyszukiwanie.", color = Muted)
                }
            }
        }
        items(filtered, key = { it.id }) { product ->
            ProductCard(product, model)
        }
    }
}

@Composable
fun ProductCard(product: Product, model: StockViewModel) {
    val accent = if (product.isLow()) Amber else Ink
    val target = product.minimum * 2
    val progress = if (target > 0) (product.quantity / target).toFloat().coerceIn(0f, 1f)
        else if (product.quantity > 0) 1f else 0f
    StockCard(Color.White, padding = 12) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (product.barcode.isBlank()) Text("Produkt lokalny", color = Muted, fontSize = 12.sp)
                else DataText(product.barcode, color = Muted, size = 11)
            }
            IconButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                Icon(Icons.Default.Edit, contentDescription = "Edytuj / usuń", modifier = Modifier.size(19.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Aktualna ilość", fontSize = 11.sp, color = Muted)
                DataText("${formatAmount(product.quantity)} ${product.unit}", size = 19, weight = FontWeight.SemiBold)
                DataText("Min. ${formatAmount(product.minimum)} ${product.unit}", color = Muted, size = 11)
            }
            Surface(shape = RoundedCornerShape(8.dp), color = Background,
                border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { model.changeQuantity(product, -1) },
                        enabled = !model.busy && product.quantity > 0,
                        modifier = Modifier.semantics { contentDescription = "Zmniejsz ilość" }) {
                        Text("−", fontSize = 22.sp)
                    }
                    Box(Modifier.width(1.dp).height(24.dp).background(Line))
                    IconButton(onClick = { model.changeQuantity(product, 1) }, enabled = !model.busy) {
                        Icon(Icons.Default.Add, contentDescription = "Zwiększ ilość")
                    }
                }
            }
        }
        if (target > 0) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(4.dp)
                .clip(RoundedCornerShape(2.dp)), color = accent, trackColor = Paper)
            DataText("Skala zapasu: 0–${formatAmount(target)} ${product.unit}", color = Muted, size = 10)
        }
        HorizontalDivider(color = Line)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallLabel(if (product.isLow()) "Niski stan" else "W normie",
                if (product.isLow()) AmberBg else Paper, if (product.isLow()) Amber else Muted)
            if (product.expiresSoon()) SmallLabel(expiryLabel(product.expiry), RedBg, Red)
        }
        DataText(if (product.expiry.isBlank()) "Bez daty ważności" else "Ważne do: ${displayDate(product.expiry)}",
            color = Muted, size = 11)
    }
}

@Composable
fun HistoryScreen(history: List<StockChange>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            PageTitle("Historia", "Ostatnie zmiany w magazynie")
            SectionTitle("Zapisane operacje (${history.size})")
        }
        if (history.isEmpty()) item {
            StockCard(Color.White) {
                RoundIcon(Icons.Default.DateRange, Paper)
                Text("Nie ma jeszcze żadnych zmian", fontWeight = FontWeight.SemiBold)
                Text("Dodawanie i zmiany produktów pojawią się tutaj.", color = Muted)
            }
        }
        items(history, key = { it.id }) { change -> HistoryRow(change) }
    }
}

@Composable
fun HistoryRow(change: StockChange) {
    val added = change.description.startsWith("Dodano")
    val removed = change.description.startsWith("Usunięto")
    StockCard(Color.White, padding = 12) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(if (added) Icons.Default.Add else if (removed) Icons.Default.Close else Icons.Default.Edit,
                Paper)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(change.productName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                DataText(change.description, size = 12)
                DataText(java.text.SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("pl", "PL")).format(Date(change.date)), color = Muted, size = 11)
            }
        }
    }
}

@Composable
fun SettingsScreen(model: StockViewModel) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item { PageTitle("Ustawienia", "SmartStock 1.0") }
        item {
            SectionTitle("Ostrzeżenia")
            Spacer(Modifier.height(12.dp))
            StockCard(Color.White) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ostrzeżenia na ekranie startowym", fontWeight = FontWeight.SemiBold)
                        Text("Niski stan i terminy ważności", color = Muted, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = model.showAlerts, onCheckedChange = model::setAlerts)
                }
            }
        }
        item {
            SectionTitle("Informacje")
            Spacer(Modifier.height(12.dp))
            StockCard(Color.White) {
                RoundIcon(Icons.Default.Settings, Paper)
                Text("Dane lokalne", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Text("Produkty i historia są zapisywane w pamięci telefonu. Internet jest potrzebny tylko do wyszukania produktu po kodzie.")
            }
        }
        item {
            StockCard(Color.White) {
                Text("Ekran powitalny", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Text("Zobacz ponownie wprowadzenie do aplikacji.", color = Muted, fontSize = 13.sp)
                OutlinedButton(onClick = model::showWelcomeAgain, enabled = !model.busy, shape = RoundedCornerShape(8.dp)) {
                    Text("Pokaż ponownie")
                }
            }
        }
    }
}
