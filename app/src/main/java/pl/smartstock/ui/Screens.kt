package pl.smartstock.ui

import androidx.compose.foundation.layout.*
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
fun HomeScreen(products: List<Product>, model: StockViewModel) {
    val low = products.filter { it.isLow() }
    val soon = products.filter { it.expiresSoon() }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            PageTitle("SmartStock", "Twoje zapasy w jednym miejscu", 16)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                SectionTitle("Podsumowanie")
                TextButton(onClick = { model.navigate("products") }, enabled = !model.busy) {
                    Text("Wszystkie produkty")
                }
            }
            StockCard(Green) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RoundIcon(Icons.Default.List)
                    Spacer(Modifier.width(10.dp))
                    Text("Produkty w magazynie", fontWeight = FontWeight.SemiBold)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(products.size.toString(), fontSize = 48.sp, lineHeight = 52.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Button(onClick = { model.openForm() }, enabled = !model.busy,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                        Text("+ Dodaj produkt")
                    }
                }
                if (products.isEmpty()) Text("Dodaj swój pierwszy produkt", color = Muted, fontSize = 13.sp)
                products.groupBy { it.unit }.forEach { (unit, items) ->
                    val total = kotlin.math.round(items.sumOf { it.quantity } * 1000) / 1000
                    Text("Łącznie ${formatAmount(total)} $unit", color = Muted, fontSize = 13.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    SummaryCard("Niski stan", low.size, Lilac, Icons.Default.Warning)
                }
                Box(Modifier.weight(1f)) {
                    SummaryCard("Terminy", soon.size, Pink, Icons.Default.DateRange)
                }
            }
        }
        if (model.showAlerts) {
            item { SectionTitle("Do sprawdzenia") }
            if (low.isEmpty() && soon.isEmpty()) item {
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
            items((low + soon).distinctBy { it.id }, key = { it.id }) { product ->
                StockCard(Color.White) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoundIcon(if (product.isLow()) Icons.Default.Warning else Icons.Default.DateRange, Pink)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            if (product.isLow()) Text("Niski stan: ${formatAmount(product.quantity)} ${product.unit}", color = Muted, fontSize = 13.sp)
                            if (product.expiresSoon()) Text("Termin: ${displayDate(product.expiry)}", color = Muted, fontSize = 13.sp)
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

@Composable
fun SummaryCard(title: String, count: Int, color: Color, image: ImageVector) {
    StockCard(color, padding = 14) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RoundIcon(image, size = 30)
            Text(title, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp)
        }
        Text(count.toString(), fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold)
    }
}

fun displayDate(date: String): String {
    return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
}

@Composable
fun ProductsScreen(products: List<Product>, model: StockViewModel) {
    val filtered = products.filter {
        it.name.contains(model.search, ignoreCase = true) || it.barcode.contains(model.search)
    }
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 290.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                PageTitle("Produkty", "Zarządzaj stanem swoich zapasów")
                OutlinedTextField(
                    value = model.search, onValueChange = { model.search = it },
                    placeholder = { Text("Szukaj po nazwie lub kodzie") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Szukaj") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Paper, focusedContainerColor = Paper, unfocusedBorderColor = Line)
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text("Produkty (${filtered.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { model.refresh() }, enabled = !model.busy) {
                            Icon(Icons.Default.Refresh, contentDescription = "Odśwież listę")
                        }
                    }
                    Button(onClick = { model.openForm() }, enabled = !model.busy,
                        modifier = Modifier.heightIn(min = 48.dp)) { Text("+ Dodaj") }
                }
            }
        }
        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                StockCard(Paper) {
                    RoundIcon(Icons.Default.List)
                    Text("Brak produktów do wyświetlenia", fontWeight = FontWeight.SemiBold)
                    Text(if (products.isEmpty()) "Dodaj pierwszy produkt do magazynu." else "Spróbuj wpisać inną nazwę.", color = Muted)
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
    StockCard(Color.White) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(Icons.Default.List, if (product.isLow()) Pink else Green)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Minimum: ${formatAmount(product.minimum)} ${product.unit}", color = Muted, fontSize = 13.sp)
            }
            IconButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                Icon(Icons.Default.Edit, contentDescription = "Edytuj / usuń")
            }
        }
        Surface(color = Paper, shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { model.changeQuantity(product, -1) },
                    enabled = !model.busy && product.quantity > 0) {
                    Text("−", fontSize = 24.sp)
                }
                Text("${formatAmount(product.quantity)} ${product.unit}", fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = { model.changeQuantity(product, 1) }, enabled = !model.busy) {
                    Icon(Icons.Default.Add, contentDescription = "Zwiększ ilość")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallLabel(if (product.isLow()) "Niski stan" else "Stan prawidłowy",
                if (product.isLow()) Pink else Green)
            if (product.expiresSoon()) SmallLabel("Sprawdź termin", Lilac)
        }
        if (product.expiry.isNotBlank()) {
            Text("Ważne do: ${displayDate(product.expiry)}", color = Muted, fontSize = 13.sp)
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
        items(history, key = { it.id }) { change ->
            StockCard(Color.White) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundIcon(Icons.Default.DateRange, Blue)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(change.productName, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        Text(change.description)
                        Text(java.text.SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale("pl", "PL")).format(Date(change.date)),
                            fontSize = 12.sp, color = Muted)
                    }
                }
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
    }
}
