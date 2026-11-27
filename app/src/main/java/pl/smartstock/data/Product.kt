package pl.smartstock.data

import java.time.LocalDate

data class Product(
    val id: Long = 0,
    val name: String,
    val barcode: String = "",
    val quantity: Double,
    val minimum: Double,
    val expiry: String = "",
    val unit: String = "szt."
)

data class StockChange(
    val id: Long,
    val productName: String,
    val description: String,
    val date: Long
)

val units = listOf("szt.", "kg", "g", "l", "ml", "opak.")

fun formatAmount(amount: Double): String {
    return java.math.BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString().replace('.', ',')
}

fun parseAmount(text: String, unit: String): Double? {
    val value = text.trim().replace(',', '.')
    if (!value.matches(Regex("[0-9]+([.][0-9]{1,3})?"))) return null
    val number = value.toDoubleOrNull() ?: return null
    if (number !in 0.0..1000000000.0) return null
    if ((unit == "szt." || unit == "opak.") && number % 1 != 0.0) return null
    return number
}

fun validateProduct(name: String, quantity: String, minimum: String, expiry: String, unit: String = "szt."): String? {
    if (name.isBlank()) return "Podaj nazwę produktu"
    if (name.length > 100) return "Nazwa jest za długa"
    if (unit !in units) return "Wybierz jednostkę miary"
    if (parseAmount(quantity, unit) == null) return "Podaj poprawną ilość"
    if (parseAmount(minimum, unit) == null) return "Podaj poprawny stan minimalny"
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

fun Product.quantityAfterChange(change: Int): Double {
    val step = if (unit == "kg" || unit == "l") 0.1 else 1.0
    return kotlin.math.round((quantity + change * step).coerceAtLeast(0.0) * 1000) / 1000
}
