package pl.smartstock.ui

import android.app.DatePickerDialog
import java.time.LocalDate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import pl.smartstock.StockViewModel
import pl.smartstock.data.Product
import pl.smartstock.data.units

@Composable
fun ProductForm(model: StockViewModel, products: List<Product>) {
    val context = LocalContext.current
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TextButton(onClick = { model.navigate("products") }, enabled = !model.busy) { Text("‹ Wróć") }
        PageTitle(if (model.editingId == 0L) "Nowy produkt" else "Edycja produktu",
            "Uzupełnij informacje o produkcie")
        StockCard(Paper) {
        SectionTitle("Informacje o produkcie")
        OutlinedTextField(model.name, { model.name = it }, label = { Text("Nazwa") },
            enabled = !model.busy, singleLine = true, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = Line))
        OutlinedTextField(model.barcode, { model.barcode = it }, label = { Text("Kod kreskowy") },
            enabled = !model.busy, singleLine = true, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = Line),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    GmsBarcodeScanning.getClient(context).startScan()
                        .addOnSuccessListener { result ->
                            result.rawValue?.let { model.lookup(it) }
                                ?: run { model.message = "Nie udało się odczytać kodu" }
                        }
                        .addOnFailureListener { model.message = "Skaner jest niedostępny. Wpisz kod ręcznie." }
                },
                enabled = !model.busy, modifier = Modifier.weight(1f)
            ) { Text("Skanuj") }
            OutlinedButton(onClick = { model.lookup(model.barcode.trim()) },
                enabled = !model.busy, modifier = Modifier.weight(1f)) { Text("Pobierz nazwę") }
        }
        }
        StockCard(Paper) {
        SectionTitle("Stan magazynowy")
        Text("Jednostka miary", color = Muted)
        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { unitMenu = true }, enabled = !model.busy,
                modifier = Modifier.fillMaxWidth()) {
                Text(model.unit)
                Spacer(Modifier.width(8.dp))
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
        OutlinedTextField(model.quantity, { model.quantity = it }, label = { Text("Ilość (${model.unit})") },
            enabled = !model.busy, singleLine = true, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = Line),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(model.minimum, { model.minimum = it }, label = { Text("Stan minimalny (${model.unit})") },
            enabled = !model.busy, singleLine = true, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, unfocusedBorderColor = Line),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        StockCard(Blue) {
        SectionTitle("Data ważności")
        Text("Pole opcjonalne", color = Muted)
        OutlinedButton(
            onClick = {
                val date = if (model.expiry.isBlank()) LocalDate.now() else LocalDate.parse(model.expiry)
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        model.expiry = LocalDate.of(year, month + 1, day).toString()
                    },
                    date.year, date.monthValue - 1, date.dayOfMonth
                ).show()
            },
            enabled = !model.busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (model.expiry.isBlank()) "Wybierz datę z kalendarza" else model.expiry)
        }
        if (model.expiry.isNotBlank()) {
            TextButton(onClick = { model.expiry = "" }, enabled = !model.busy) {
                Text("Usuń datę")
            }
        }
        }
        Button(onClick = model::save, enabled = !model.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
            Text("Zapisz")
        }
        if (model.editingId != 0L) {
            OutlinedButton(onClick = { confirmDelete = true }, enabled = !model.busy,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()) { Text("Usuń produkt") }
        }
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
