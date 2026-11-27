package pl.smartstock

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pl.smartstock.data.*

class StockViewModel(application: Application) : AndroidViewModel(application) {
    private val database = StockDatabase(application)
    private val api = createProductApi()
    private val settings = application.getSharedPreferences("settings", 0)

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products = _products.asStateFlow()
    private val _history = MutableStateFlow<List<StockChange>>(emptyList())
    val history = _history.asStateFlow()

    var showWelcome by mutableStateOf(settings.getBoolean("show_welcome", true))
        private set
    var screen by mutableStateOf("home")
        private set
    var search by mutableStateOf("")
    var productFilter by mutableStateOf("Wszystkie")
    var sortByQuantity by mutableStateOf(false)
    var name by mutableStateOf("")
    var barcode by mutableStateOf("")
    var quantity by mutableStateOf("1")
    var minimum by mutableStateOf("1")
    var expiry by mutableStateOf("")
    var unit by mutableStateOf("szt.")
    var editingId by mutableStateOf(0L)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
    var showAlerts by mutableStateOf(settings.getBoolean("alerts", true))
        private set

    init { refresh() }

    fun navigate(destination: String) {
        if (busy) return
        message = ""
        screen = destination
    }

    fun finishWelcome() {
        showWelcome = false
        settings.edit().putBoolean("show_welcome", false).apply()
        screen = "home"
    }

    fun showWelcomeAgain() {
        if (busy) return
        message = ""
        showWelcome = true
        screen = "home"
    }

    fun openProducts(filter: String = "Wszystkie") {
        if (busy) return
        search = ""
        productFilter = filter
        navigate("products")
    }

    fun setAlerts(value: Boolean) {
        showAlerts = value
        settings.edit().putBoolean("alerts", value).apply()
    }

    fun openForm(product: Product? = null) {
        if (busy) return
        editingId = product?.id ?: 0
        name = product?.name ?: ""
        barcode = product?.barcode ?: ""
        quantity = product?.quantity?.let(::formatAmount) ?: "1"
        minimum = product?.minimum?.let(::formatAmount) ?: "1"
        expiry = product?.expiry ?: ""
        unit = product?.unit ?: "szt."
        navigate("form")
    }

    private suspend fun loadData() {
        val data = withContext(Dispatchers.IO) {
            database.products() to database.history()
        }
        _products.value = data.first
        _history.value = data.second
    }

    private fun runTask(errorMessage: String, task: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = ""
        viewModelScope.launch {
            try {
                task()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = errorMessage
            } finally {
                busy = false
            }
        }
    }

    fun refresh() = runTask("Nie udało się odczytać bazy danych") { loadData() }

    fun save() {
        if (busy) return
        val error = validateProduct(name.trim(), quantity, minimum, expiry.trim(), unit)
        if (error != null) {
            message = error
            return
        }
        if (barcode.isNotBlank() && !barcode.trim().matches(Regex("[0-9]{8,14}"))) {
            message = "Podaj poprawny kod kreskowy lub zostaw pole puste"
            return
        }
        val product = Product(editingId, name.trim(), barcode.trim(),
            parseAmount(quantity, unit)!!, parseAmount(minimum, unit)!!, expiry.trim(), unit)
        runTask("Nie udało się zapisać produktu. Odśwież listę.") {
            withContext(Dispatchers.IO) { database.save(product) }
            loadData()
            productFilter = "Wszystkie"
            search = ""
            screen = "products"
        }
    }

    fun delete(product: Product) = runTask("Nie udało się usunąć produktu") {
        withContext(Dispatchers.IO) { database.delete(product) }
        loadData()
        screen = "products"
    }

    fun changeQuantity(product: Product, change: Int) {
        val newQuantity = product.quantityAfterChange(change)
        if (newQuantity !in 0.0..1000000000.0) {
            message = "Nie można zmienić ilości"
            return
        }
        runTask("Nie udało się zmienić ilości") {
            withContext(Dispatchers.IO) { database.save(product.copy(quantity = newQuantity)) }
            loadData()
        }
    }

    fun lookup(code: String) {
        if (busy || screen != "form") return
        if (!code.matches(Regex("[0-9]{8,14}"))) {
            message = "Podaj kod kreskowy (8–14 cyfr)"
            return
        }
        barcode = code
        runTask("Nie udało się pobrać produktu z internetu. Możesz wpisać nazwę ręcznie.") {
            val response = try {
                api.findProduct(code)
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 404) {
                    message = "Brak produktu w API. Wpisz nazwę ręcznie."
                    return@runTask
                }
                throw e
            }
            val found = response.product?.product_name_pl?.takeIf { it.isNotBlank() }
                ?: response.product?.product_name
            if (response.status == 1 && !found.isNullOrBlank()) {
                name = found.take(100)
                message = "Pobrano nazwę produktu"
            } else {
                message = "Brak produktu w API. Wpisz nazwę ręcznie."
            }
        }
    }
}
