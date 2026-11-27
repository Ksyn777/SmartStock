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
        assertTrue(Product(name = "Mleko", quantity = 2.0, minimum = 2.0).isLow())
        assertFalse(Product(name = "Mleko", quantity = 3.0, minimum = 2.0).isLow())
    }
    @Test fun expiryWarning() {
        val today = LocalDate.of(2026, 11, 27)
        val product = Product(name = "Mleko", quantity = 5.0, minimum = 1.0, expiry = "2026-11-30")
        assertTrue(product.expiresSoon(today))
        assertFalse(product.copy(expiry = "2026-12-01").expiresSoon(today))
        assertTrue(product.copy(expiry = "2026-11-26").expiresSoon(today))
        assertFalse(product.copy(expiry = "").expiresSoon(today))
    }
    @Test fun decimalAmounts() {
        assertNull(validateProduct("Mąka", "0,5", "0.2", "", "kg"))
        assertNotNull(validateProduct("Jajka", "0,5", "1", "", "szt."))
        assertNotNull(validateProduct("Mąka", "NaN", "1", "", "kg"))
        assertEquals("0,5", formatAmount(0.5))
    }

    @Test fun changeWeight() {
        val flour = Product(name = "Mąka", quantity = 0.5, minimum = 0.2, unit = "kg")
        assertEquals(0.6, flour.quantityAfterChange(1), 0.0)
        assertEquals(0.4, flour.quantityAfterChange(-1), 0.0)
        assertEquals(0.0, flour.copy(quantity = 0.05).quantityAfterChange(-1), 0.0)
    }
}
