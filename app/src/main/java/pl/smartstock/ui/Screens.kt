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
    Surface(color = color, shape = RoundedCornerShape(50)) {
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
    val wide = LocalWideLayout.current
    LazyVerticalGrid(columns = GridCells.Fixed(if (wide) 2 else 1),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MÓJ MAGAZYN", fontSize = 11.sp, letterSpacing = 2.sp,
                        color = Forest, fontWeight = FontWeight.SemiBold)
                    Text("SmartStock", fontSize = if (wide) 38.sp else 34.sp, lineHeight = if (wide) 46.sp else 42.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                    Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("pl", "PL"))),
                        color = Muted, fontSize = 13.sp)
                }
                IconButton(onClick = { model.navigate("settings") }, enabled = !model.busy,
                    modifier = Modifier.semantics { contentDescription = "Otwórz ustawienia" }) {
                    RoundIcon(Icons.Default.Settings, Paper, 44)
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            if (wide) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    HomeMainCard(products, good, model, Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SummaryCard("Niski stan", low, Lilac, Icons.Default.Warning, Purple,
                            { model.openProducts("Niski stan") }, Modifier.weight(1f).fillMaxWidth())
                        SummaryCard("Terminy", soon, Pink, Icons.Default.DateRange, Rose,
                            { model.openProducts("Terminy") }, Modifier.weight(1f).fillMaxWidth())
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    HomeMainCard(products, good, model)
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryCard("Niski stan", low, Lilac, Icons.Default.Warning, Purple,
                            { model.openProducts("Niski stan") }, Modifier.weight(1f).fillMaxHeight())
                        SummaryCard("Terminy", soon, Pink, Icons.Default.DateRange, Rose,
                            { model.openProducts("Terminy") }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
        if (model.showAlerts) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Do sprawdzenia", "Pokaż", { model.openProducts("Ostrzeżenia") })
                if (alerts.isEmpty()) {
                    StockCard(Paper) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoundIcon(Icons.Default.CheckCircle, Green)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Brak ostrzeżeń", fontWeight = FontWeight.SemiBold)
                                Text("Zapasy są w porządku.", color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
                }
            }
            if (alerts.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                alerts.take(3).forEach { product ->
                StockCard(Color.White, padding = 12) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoundIcon(if (product.isLow()) Icons.Default.Warning else Icons.Default.DateRange, Pink)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            if (product.isLow()) Text("Niski stan: ${formatAmount(product.quantity)} ${product.unit}", color = Muted, fontSize = 13.sp)
                            if (product.expiresSoon()) Text(expiryLabel(product.expiry), color = Muted, fontSize = 13.sp)
                        }
                        IconButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Zobacz produkt")
                        }
                    }
                }
            }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            if (wide) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                            SectionHeader("Aktywność", "Historia", { model.navigate("history") })
                        }
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                            SectionHeader("Ostatnie zmiany", "Wszystkie", { model.navigate("history") })
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ActivityCard(history, Modifier.weight(1f).fillMaxHeight())
                        RecentChangesCard(history, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader("Aktywność", "Historia", { model.navigate("history") })
                    ActivityCard(history)
                    SectionHeader("Ostatnie zmiany", "Wszystkie", { model.navigate("history") })
                    RecentChangesCard(history)
                }
            }
        }
    }
}

@Composable
fun HomeMainCard(products: List<Product>, good: Int, model: StockViewModel,
    modifier: Modifier = Modifier) {
    val wide = LocalWideLayout.current
    StockCard(Green, padding = 20, modifier = modifier) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundIcon(Icons.Default.List)
                    Spacer(Modifier.width(10.dp))
                    Text("Stan magazynu", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(products.size.toString(), fontSize = 54.sp, lineHeight = 58.sp,
                            fontWeight = FontWeight.Bold)
                        Text("różnych produktów", color = Muted, fontSize = 13.sp)
                    }
                    Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { if (products.isEmpty()) 0f else good.toFloat() / products.size },
                            modifier = Modifier.fillMaxSize(), color = Forest, trackColor = Color.White,
                            strokeWidth = 9.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (products.isEmpty()) "—" else "${good * 100 / products.size}%",
                                fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Text("w normie", fontSize = 10.sp, color = Muted)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (products.isNotEmpty()) {
                    HorizontalDivider(color = Color.White)
                    Text("ZAPASY WG JEDNOSTKI", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        products.groupBy { it.unit }.forEach { (unit, items) ->
                            val total = kotlin.math.round(items.sumOf { it.quantity } * 1000) / 1000
                            SmallLabel("${formatAmount(total)} $unit", Color.White)
                        }
                    }
                }
                if (wide) Spacer(Modifier.weight(1f))
                Button(onClick = { model.openForm() }, enabled = !model.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = ActionShape) {
                    Text("+ Dodaj produkt")
                }
            }
}

@Composable
fun RecentChangesCard(history: List<StockChange>, modifier: Modifier = Modifier) {
    StockCard(Paper, padding = 18, modifier = modifier) {
        if (history.isEmpty()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 110.dp),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundIcon(Icons.Default.DateRange)
                    Text("Nie ma jeszcze zapisanych operacji.", color = Muted, fontSize = 14.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
        } else {
            history.take(3).forEachIndexed { index, change ->
                if (index > 0) HorizontalDivider(color = Line)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundIcon(Icons.Default.DateRange, Color.White, 32)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(change.productName, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text(change.description, fontSize = 13.sp, color = Muted)
                        Text(java.text.SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("pl", "PL"))
                            .format(Date(change.date)), fontSize = 12.sp, color = Muted)
                    }
                }
            }
        }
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
fun SummaryCard(title: String, count: Int, color: Color, image: ImageVector,
    accent: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val wide = LocalWideLayout.current
    StockCard(color, padding = 16,
        modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(image, size = 32)
            if (wide) {
                Spacer(Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.Medium, fontSize = 15.sp,
                    modifier = Modifier.weight(1f))
            } else Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, contentDescription = null,
                tint = Ink, modifier = Modifier.size(18.dp))
        }
        Text(count.toString(), fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
        if (!wide) Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(accent))
    }
}

@Composable
fun ActivityCard(history: List<StockChange>, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val days = (6L downTo 0L).map { today.minusDays(it) }
    val counts = days.map { day ->
        history.count { Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate() == day }
    }
    val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
    StockCard(Paper, padding = 18, modifier = modifier) {
        Text("Ostatnie 7 dni", color = Muted, fontSize = 13.sp)
        Text("${counts.sum()} operacji", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEachIndexed { index, day ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(counts[index].toString(), fontSize = 12.sp, color = Muted)
                    Box(Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(9.dp)).background(Color.White),
                        contentAlignment = Alignment.BottomCenter) {
                        if (counts[index] > 0) {
                            Box(Modifier.fillMaxWidth().fillMaxHeight(counts[index].toFloat() / max)
                                .clip(RoundedCornerShape(9.dp)).background(if (day == today) Forest else Color(0xFFA6CBB3)))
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
    LazyVerticalGrid(columns = GridCells.Fixed(if (LocalWideLayout.current) 2 else 1),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { PageTitle("Produkty", "Twój magazyn • ${products.size} produktów", 8) }
                    IconButton(onClick = { model.refresh() }, enabled = !model.busy,
                        modifier = Modifier.semantics { contentDescription = "Odśwież listę" }) {
                        RoundIcon(Icons.Default.Refresh, Paper, 44)
                    }
                }
                OutlinedTextField(
                    value = model.search, onValueChange = { model.search = it },
                    placeholder = { Text("Szukaj po nazwie lub kodzie") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") },
                    trailingIcon = { if (model.search.isNotEmpty()) IconButton(onClick = { model.search = "" }) { Icon(Icons.Default.Close, contentDescription = "Wyczyść wyszukiwanie") } },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = ActionShape,
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Paper, focusedContainerColor = Paper, unfocusedBorderColor = Line)
                )
                Spacer(Modifier.height(14.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Wszystkie", "Niski stan", "Terminy", "Ostrzeżenia").forEach { filter ->
                        FilterChip(selected = model.productFilter == filter,
                            onClick = { model.productFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink, selectedLabelColor = Color.White),
                            shape = ActionShape)
                    }
                }
                Spacer(Modifier.height(10.dp))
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
                        modifier = Modifier.heightIn(min = 48.dp), shape = ActionShape) { Text("+ Dodaj") }
                }
            }
        }
        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                StockCard(Paper, padding = 20) {
                    RoundIcon(Icons.Default.List)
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
    val accent = if (product.isLow()) Rose else Forest
    val target = product.minimum * 2
    val progress = if (target > 0) (product.quantity / target).toFloat().coerceIn(0f, 1f)
        else if (product.quantity > 0) 1f else 0f
    StockCard(Color.White, padding = 16) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                .background(if (product.isLow()) Pink else Green), contentAlignment = Alignment.Center) {
                Text(product.name.take(2).uppercase(Locale("pl", "PL")), fontSize = 21.sp,
                    fontWeight = FontWeight.Bold, color = Ink)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(if (product.barcode.isBlank()) "Produkt lokalny" else product.barcode, color = Muted, fontSize = 12.sp)
            }
            IconButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                Icon(Icons.Default.Edit, contentDescription = "Edytuj / usuń")
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Aktualna ilość", color = Muted, fontSize = 12.sp)
                Text("${formatAmount(product.quantity)} ${product.unit}", fontSize = 25.sp,
                    lineHeight = 30.sp, fontWeight = FontWeight.Bold)
            }
            Surface(color = Paper, shape = ActionShape) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { model.changeQuantity(product, -1) },
                        enabled = !model.busy && product.quantity > 0,
                        modifier = Modifier.semantics { contentDescription = "Zmniejsz ilość" }) { Text("−", fontSize = 24.sp) }
                    FilledIconButton(onClick = { model.changeQuantity(product, 1) },
                        enabled = !model.busy, shape = ActionShape) { Icon(Icons.Default.Add, contentDescription = "Zwiększ ilość") }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Minimum: ${formatAmount(product.minimum)} ${product.unit}", color = Muted,
                fontSize = 12.sp, modifier = Modifier.weight(1f))
            SmallLabel(if (product.isLow()) "Niski stan" else "W normie", if (product.isLow()) Pink else Green)
        }
        if (target > 0) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp)
                .clip(RoundedCornerShape(50)), color = accent, trackColor = Paper)
            Text("Skala zapasu: 0–${formatAmount(target)} ${product.unit}", color = Muted, fontSize = 11.sp)
        }
        HorizontalDivider(color = Line)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.DateRange, contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (product.expiry.isBlank()) "Bez daty ważności" else displayDate(product.expiry),
                color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            if (product.expiry.isNotBlank() && product.expiresSoon()) SmallLabel(expiryLabel(product.expiry), Pink)
        }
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
            StockCard(Paper) {
                RoundIcon(Icons.Default.DateRange, Blue)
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
                if (added) Green else if (removed) Pink else Blue)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(change.productName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(change.description, fontSize = 13.sp)
                Text(java.text.SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("pl", "PL")).format(Date(change.date)),
                    fontSize = 11.sp, color = Muted)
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
            StockCard(Paper) {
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
            StockCard(Green) {
                RoundIcon(Icons.Default.Settings)
                Text("Dane lokalne", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Text("Produkty i historia są zapisywane w pamięci telefonu. Internet jest potrzebny tylko do wyszukania produktu po kodzie.")
            }
        }
        item {
            StockCard(Color.White) {
                Text("Ekran powitalny", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                Text("Zobacz ponownie wprowadzenie do aplikacji.", color = Muted, fontSize = 13.sp)
                OutlinedButton(onClick = model::showWelcomeAgain, enabled = !model.busy, shape = ActionShape) {
                    Text("Pokaż ponownie")
                }
            }
        }
    }
}
