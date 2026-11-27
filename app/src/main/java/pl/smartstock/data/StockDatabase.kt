package pl.smartstock.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class StockDatabase(context: Context) : SQLiteOpenHelper(context, "stock.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                barcode TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity >= 0),
                minimum INTEGER NOT NULL CHECK(minimum >= 0),
                expiry TEXT NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_name TEXT NOT NULL,
                description TEXT NOT NULL,
                date INTEGER NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Pierwsza wersja bazy, migracje będą dodawane przy zmianach tabel.
    }

    fun products(): List<Product> {
        val result = mutableListOf<Product>()
        readableDatabase.rawQuery("SELECT id,name,barcode,quantity,minimum,expiry FROM products ORDER BY name COLLATE NOCASE", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(Product(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                    cursor.getInt(3), cursor.getInt(4), cursor.getString(5)))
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
                log(db, product.name, "Dodano produkt: ${product.quantity} szt.")
            } else {
                val old = products().first { it.id == product.id }
                check(db.update("products", values(product), "id = ?", arrayOf(product.id.toString())) == 1)
                log(db, product.name, "Edycja: ${old.quantity} → ${product.quantity} szt.")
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
