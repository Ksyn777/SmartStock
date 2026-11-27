package pl.smartstock

import org.junit.Assert.*
import org.junit.Test
import pl.smartstock.data.*
import java.time.LocalDate

class ProductTest {
    @Test fun correctProduct() {
        assertNull(validateProduct("Mleko", "5", "2", "2026-12-01"))
    }
    @Test fun emptyName() {
        assertNotNull(validateProduct("", "5", "2", ""))
    }
    @Test fun negativeQuantity() {
        assertNotNull(validateProduct("Mleko", "-1", "2", ""))
    }
    @Test fun wrongDate() {
        assertNotNull(validateProduct("Mleko", "5", "2", "2026-02-30"))
    }
    @Test fun minimumStock() {
        assertTrue(Product(name = "Mleko", quantity = 2, minimum = 2).isLow())
        assertFalse(Product(name = "Mleko", quantity = 3, minimum = 2).isLow())
    }
    @Test fun expiryWarning() {
        val today = LocalDate.of(2026, 11, 27)
        val product = Product(name = "Mleko", quantity = 5, minimum = 1, expiry = "2026-11-30")
        assertTrue(product.expiresSoon(today))
        assertFalse(product.copy(expiry = "2026-12-01").expiresSoon(today))
        assertTrue(product.copy(expiry = "2026-11-26").expiresSoon(today))
        assertFalse(product.copy(expiry = "").expiresSoon(today))
    }
}
