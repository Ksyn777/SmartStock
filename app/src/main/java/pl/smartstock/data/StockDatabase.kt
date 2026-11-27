package pl.smartstock.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class StockDatabase(context: Context, name: String = "stock.db") : SQLiteOpenHelper(context, name, null, 2) {
    override fun onCreate(db: SQLiteDatabase) {
        createProductsTable(db)
        db.execSQL("""
            CREATE TABLE history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_name TEXT NOT NULL,
                description TEXT NOT NULL,
                date INTEGER NOT NULL
            )
        """.trimIndent())
    }

    private fun createProductsTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                barcode TEXT NOT NULL,
                quantity REAL NOT NULL CHECK(quantity >= 0),
                minimum REAL NOT NULL CHECK(minimum >= 0),
                expiry TEXT NOT NULL,
                unit TEXT NOT NULL DEFAULT 'szt.'
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Zachowujemy produkty z pierwszej wersji bazy.
            db.execSQL("ALTER TABLE products RENAME TO old_products")
            createProductsTable(db)
            db.execSQL("INSERT INTO products (id,name,barcode,quantity,minimum,expiry) SELECT id,name,barcode,quantity,minimum,expiry FROM old_products")
            db.execSQL("DROP TABLE old_products")
        }
    }

    fun products(): List<Product> {
        val result = mutableListOf<Product>()
        readableDatabase.rawQuery("SELECT id,name,barcode,quantity,minimum,expiry,unit FROM products ORDER BY name COLLATE NOCASE", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(Product(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                    cursor.getDouble(3), cursor.getDouble(4), cursor.getString(5), cursor.getString(6)))
            }
        }
        return result
    }

    fun history(): List<StockChange> {
        val result = mutableListOf<StockChange>()
        readableDatabase.rawQuery("SELECT id,product_name,description,date FROM history ORDER BY id DESC", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(StockChange(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getLong(3)))
            }
        }
        return result
    }

    private fun values(product: Product) = ContentValues().apply {
        put("name", product.name)
        put("barcode", product.barcode)
        put("quantity", product.quantity)
        put("minimum", product.minimum)
        put("expiry", product.expiry)
        put("unit", product.unit)
    }

    private fun log(db: SQLiteDatabase, name: String, description: String) {
        db.insertOrThrow("history", null, ContentValues().apply {
            put("product_name", name)
            put("description", description)
            put("date", System.currentTimeMillis())
        })
    }

    fun save(product: Product) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (product.id == 0L) {
                db.insertOrThrow("products", null, values(product))
                log(db, product.name, "Dodano produkt: ${formatAmount(product.quantity)} ${product.unit}")
            } else {
                val old = products().first { it.id == product.id }
                check(db.update("products", values(product), "id = ?", arrayOf(product.id.toString())) == 1)
                log(db, product.name, "Edycja: ${formatAmount(old.quantity)} ${old.unit} → ${formatAmount(product.quantity)} ${product.unit}")
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    fun delete(product: Product) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            check(db.delete("products", "id = ?", arrayOf(product.id.toString())) == 1)
            log(db, product.name, "Usunięto produkt")
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
}
