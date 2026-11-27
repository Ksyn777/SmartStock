package pl.smartstock.ui

import android.app.DatePickerDialog
import java.time.LocalDate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import pl.smartstock.StockViewModel
import pl.smartstock.data.Product
import pl.smartstock.data.units

@Composable
fun ProductForm(model: StockViewModel, products: List<Product>) {
    val context = LocalContext.current
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }
    val wide = LocalWideLayout.current
    val productSection: @Composable () -> Unit = {
        StockCard(Color.White, padding = if (wide) 20 else 14) {
            FormSection("01", "Informacje o produkcie", Green)
            ProductField(model.name, { model.name = it }, "Nazwa", !model.busy)
            ProductField(model.barcode, { model.barcode = it }, "Kod kreskowy", !model.busy, KeyboardType.Number)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    GmsBarcodeScanning.getClient(context).startScan()
                        .addOnSuccessListener { result ->
                            result.rawValue?.let { model.lookup(it) }
                                ?: run { model.message = "Nie udało się odczytać kodu" }
                        }
                        .addOnFailureListener { model.message = "Skaner jest niedostępny. Wpisz kod ręcznie." }
                }, enabled = !model.busy, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = ActionShape, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Ink)) {
                    Text("Skanuj")
                }
                OutlinedButton(onClick = { model.lookup(model.barcode.trim()) },
                    enabled = !model.busy, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = ActionShape, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) { Text("Pobierz nazwę") }
            }

        }
    }
    val stockSection: @Composable () -> Unit = {
        StockCard(Color.White, padding = if (wide) 20 else 14) {
            FormSection("02", "Stan magazynowy", Lilac)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Jednostka miary", color = Muted, modifier = Modifier.weight(1f))
                Box {
                    OutlinedButton(onClick = { unitMenu = true }, enabled = !model.busy, shape = ActionShape,
                        modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(model.unit)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Rozwiń jednostki")
                    }
                    DropdownMenu(expanded = unitMenu, onDismissRequest = { unitMenu = false }) {
                        units.forEach { unit ->
                            DropdownMenuItem(text = { Text(unit) }, onClick = {
                                model.unit = unit
                                unitMenu = false
                            })
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    ProductField(model.quantity, { model.quantity = it }, "Ilość (${model.unit})",
                        !model.busy, KeyboardType.Decimal)
                }
                Box(Modifier.weight(1f)) {
                    ProductField(model.minimum, { model.minimum = it }, "Minimum (${model.unit})",
                        !model.busy, KeyboardType.Decimal)
                }
            }

        }
    }
    val expirySection: @Composable () -> Unit = {
        StockCard(Color.White, padding = if (wide) 20 else 14) {
            FormSection("03", "Data ważności", Pink)
            Text("Pole opcjonalne", color = Muted, fontSize = 13.sp)
            OutlinedButton(
                onClick = {
                    val date = if (model.expiry.isBlank()) LocalDate.now() else LocalDate.parse(model.expiry)
                    DatePickerDialog(context, { _, year, month, day ->
                        model.expiry = LocalDate.of(year, month + 1, day).toString()
                    }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                },
                enabled = !model.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = ActionShape
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (model.expiry.isBlank()) "Wybierz datę" else displayDate(model.expiry))
            }
            if (model.expiry.isNotBlank()) {
                TextButton(onClick = { model.expiry = "" }, enabled = !model.busy) { Text("Usuń datę") }
            }

            if (model.editingId != 0L) {
                TextButton(onClick = { confirmDelete = true }, enabled = !model.busy,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Text("Usuń produkt")
                }
            }

        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { model.navigate("products") }, enabled = !model.busy,
                contentPadding = PaddingValues(0.dp)) { Text("‹ Wróć") }
            Spacer(Modifier.weight(1f))
            SmallLabel(if (model.editingId == 0L) "NOWY WPIS" else "EDYCJA", Green)
        }
        Spacer(Modifier.height(8.dp))
        PageTitle(if (model.editingId == 0L) "Nowy produkt" else "Edycja produktu",
            "Uzupełnij informacje o produkcie", 18)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(Modifier.weight(1f)) { productSection() }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        stockSection()
                        expirySection()
                    }
                }
            } else {
                productSection()
                stockSection()
                expirySection()
            }
            Spacer(Modifier.height(8.dp))
        }
        HorizontalDivider(color = Line)
        Spacer(Modifier.height(16.dp))
        Button(onClick = model::save, enabled = !model.busy,
            modifier = Modifier.align(Alignment.End).widthIn(max = if (wide) 320.dp else 720.dp)
                .fillMaxWidth().heightIn(min = 52.dp), shape = ActionShape) { Text("Zapisz") }
        Spacer(Modifier.height(16.dp))
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Usunąć produkt?") },
            text = { Text("Produkt zniknie z listy, ale historia zostanie.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    products.find { it.id == model.editingId }?.let { model.delete(it) }
                }) { Text("Usuń") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Anuluj") } }
        )
    }
}

@Composable
fun ProductField(value: String, onChange: (String) -> Unit, label: String,
    enabled: Boolean, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) },
        enabled = enabled, singleLine = true, modifier = Modifier.fillMaxWidth(),
        shape = ActionShape,
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Paper,
            focusedContainerColor = Color.White, unfocusedBorderColor = Line),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard))
}

@Composable
fun FormSection(number: String, title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SmallLabel(number, color)
        Spacer(Modifier.width(8.dp))
        SectionTitle(title)
    }
}
