package pl.smartstock.data

import java.time.LocalDate

data class Product(
    val id: Long = 0,
    val name: String,
    val barcode: String = "",
    val quantity: Int,
    val minimum: Int,
    val expiry: String = ""
)

data class StockChange(
    val id: Long,
    val productName: String,
    val description: String,
    val date: Long
)

fun validateProduct(name: String, quantity: String, minimum: String, expiry: String): String? {
    if (name.isBlank()) return "Podaj nazwę produktu"
    if (name.length > 100) return "Nazwa jest za długa"
    if (quantity.toIntOrNull()?.let { it >= 0 } != true) return "Podaj poprawną ilość"
    if (minimum.toIntOrNull()?.let { it >= 0 } != true) return "Podaj poprawny stan minimalny"
    if (expiry.isNotBlank()) {
        try { LocalDate.parse(expiry) } catch (e: Exception) {
            return "Podaj datę w formacie RRRR-MM-DD"
        }
    }
    return null
}

fun Product.isLow(): Boolean = quantity <= minimum

fun Product.expiresSoon(today: LocalDate = LocalDate.now()): Boolean {
    if (expiry.isBlank()) return false
    return !LocalDate.parse(expiry).isAfter(today.plusDays(3))
}
