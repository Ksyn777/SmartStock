package pl.smartstock

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import pl.smartstock.data.Product
import pl.smartstock.data.StockDatabase

class DatabaseTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun saveDecimalProduct() {
        val name = "test_new_stock.db"
        context.deleteDatabase(name)
        try {
            StockDatabase(context, name).use { db ->
                db.save(Product(name = "Mąka", quantity = 0.5, minimum = 0.2, unit = "kg"))
                val product = db.products().single()
                assertEquals(0.5, product.quantity, 0.0)
                assertEquals("kg", product.unit)
                assertEquals(1, db.history().size)
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test fun migrateOldDatabase() {
        val name = "test_old_stock.db"
        context.deleteDatabase(name)
        try {
            context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
                db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, barcode TEXT NOT NULL, quantity INTEGER NOT NULL, minimum INTEGER NOT NULL, expiry TEXT NOT NULL)")
                db.execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, product_name TEXT NOT NULL, description TEXT NOT NULL, date INTEGER NOT NULL)")
                db.execSQL("INSERT INTO products VALUES (1,'Mąka','',2,1,'')")
                db.execSQL("INSERT INTO history VALUES (1,'Mąka','Dodano',0)")
                db.version = 1
            }
            StockDatabase(context, name).use { db ->
                val product = db.products().single()
                assertEquals(1L, product.id)
                assertEquals(2.0, product.quantity, 0.0)
                assertEquals("szt.", product.unit)
                assertEquals(1, db.history().size)
                db.save(product.copy(quantity = 0.5, unit = "kg"))
                assertEquals(0.5, db.products().single().quantity, 0.0)
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
    @Test fun productCrudAndPersistence() {
        val name = "test_crud_stock.db"
        context.deleteDatabase(name)
        try {
            StockDatabase(context, name).use { db ->
                db.save(Product(name = "Ryż", quantity = 2.0, minimum = 1.0,
                    barcode = "5901234123457", unit = "kg", expiry = "2027-01-15"))
                assertEquals(1, db.products().size)
            }
            StockDatabase(context, name).use { db ->
                val product = db.products().single()
                assertEquals("Ryż", product.name)
                assertEquals("5901234123457", product.barcode)
                assertEquals("2027-01-15", product.expiry)
                db.save(product.copy(name = "Ryż biały", quantity = 0.5))
            }
            StockDatabase(context, name).use { db ->
                val product = db.products().single()
                assertEquals("Ryż biały", product.name)
                assertEquals(0.5, product.quantity, 0.0)
                db.delete(product)
            }
            StockDatabase(context, name).use { db ->
                assertTrue(db.products().isEmpty())
                val history = db.history()
                assertEquals(3, history.size)
                assertTrue(history[0].description.startsWith("Usunięto"))
                assertTrue(history[1].description.startsWith("Edycja"))
                assertTrue(history[2].description.startsWith("Dodano"))
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
