package pl.smartstock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.smartstock.StockViewModel
import pl.smartstock.data.*
import java.text.DateFormat
import java.util.Date

@Composable
fun HomeScreen(products: List<Product>, model: StockViewModel) {
    val low = products.filter { it.isLow() }
    val soon = products.filter { it.expiresSoon() }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            PageTitle("SmartStock", "Twoje zapasy w jednym miejscu")
            StockCard(Green) {
                Text("Produkty w magazynie")
                Text(products.size.toString(), fontSize = 48.sp, fontWeight = FontWeight.Bold)
                if (products.isEmpty()) Text("Brak produktów")
                products.groupBy { it.unit }.forEach { (unit, items) ->
                    val total = kotlin.math.round(items.sumOf { it.quantity } * 1000) / 1000
                    Text("Łącznie ${formatAmount(total)} $unit")
                }
                Button(onClick = { model.openForm() }, enabled = !model.busy) {
                    Text("+ Dodaj produkt")
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    StockCard(Lilac) {
                        Text("Niski stan")
                        Text(low.size.toString(), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(Modifier.weight(1f)) {
                    StockCard(Pink) {
                        Text("Terminy")
                        Text(soon.size.toString(), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (model.showAlerts) {
            item { Text("Do sprawdzenia", fontSize = 20.sp, fontWeight = FontWeight.SemiBold) }
            if (low.isEmpty() && soon.isEmpty()) {
                item { StockCard(Paper) { Text("Brak ostrzeżeń") } }
            }
            items((low + soon).distinctBy { it.id }) { product ->
                StockCard(Paper) {
                    Text(product.name, fontWeight = FontWeight.Bold)
                    if (product.isLow()) Text("Niski stan: ${formatAmount(product.quantity)} ${product.unit}")
                    if (product.expiresSoon()) Text("Sprawdź termin: ${product.expiry}")
                    TextButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                        Text("Zobacz produkt")
                    }
                }
            }
        }
    }
}

@Composable
fun ProductsScreen(products: List<Product>, model: StockViewModel) {
    val filtered = products.filter {
        it.name.contains(model.search, ignoreCase = true) || it.barcode.contains(model.search)
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            PageTitle("Produkty", "Zarządzaj stanem swoich zapasów")
            OutlinedTextField(
                value = model.search, onValueChange = { model.search = it },
                label = { Text("Szukaj po nazwie lub kodzie") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { model.refresh() }, enabled = !model.busy) { Text("Odśwież") }
                Button(onClick = { model.openForm() }, enabled = !model.busy) { Text("+ Dodaj") }
            }
        }
        if (filtered.isEmpty()) item { Text("Brak produktów do wyświetlenia") }
        items(filtered, key = { it.id }) { product ->
            StockCard(if (product.isLow()) Pink else Paper) {
                Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Minimum: ${formatAmount(product.minimum)} ${product.unit}")
                if (product.expiry.isNotBlank()) Text("Ważne do: ${product.expiry}")
                if (product.isLow()) Text("Niski stan")
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { model.changeQuantity(product, -1) },
                        enabled = !model.busy && product.quantity > 0) { Text("−") }
                    Text("${formatAmount(product.quantity)} ${product.unit}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { model.changeQuantity(product, 1) },
                        enabled = !model.busy) { Text("+") }
                }
                TextButton(onClick = { model.openForm(product) }, enabled = !model.busy) {
                    Text("Edytuj / usuń")
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(history: List<StockChange>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item { PageTitle("Historia", "Ostatnie zmiany w magazynie") }
        if (history.isEmpty()) item { Text("Nie ma jeszcze żadnych zmian") }
        items(history, key = { it.id }) { change ->
            StockCard(Paper) {
                Text(change.productName, fontWeight = FontWeight.Bold)
                Text(change.description)
                Text(DateFormat.getDateTimeInstance().format(Date(change.date)),
                    fontSize = 12.sp, color = Color(0xFF5C625F))
            }
        }
    }
}

@Composable
fun SettingsScreen(model: StockViewModel) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("Ustawienia", "SmartStock 1.0") }
        item {
            StockCard(Paper) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ostrzeżenia na ekranie startowym", fontWeight = FontWeight.Bold)
                        Text("Niski stan i terminy ważności")
                    }
                    Switch(checked = model.showAlerts, onCheckedChange = model::setAlerts)
                }
            }
        }
        item {
            StockCard(Green) {
                Text("Dane lokalne")
                Text("Produkty i historia są zapisywane w pamięci telefonu. Internet jest potrzebny tylko do wyszukania produktu po kodzie.")
            }
        }
    }
}
