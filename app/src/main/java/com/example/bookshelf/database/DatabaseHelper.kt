
package com.example.bookshelf.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.bookshelf.models.Book

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "library.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_BOOKS = "books"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_AUTHOR = "author"
        private const val COL_YEAR = "yearPublished"
        private const val COL_AVAILABLE = "available"
    }

    // Create the books table
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_BOOKS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_AUTHOR TEXT NOT NULL,
                $COL_YEAR INTEGER NOT NULL,
                $COL_AVAILABLE INTEGER NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    // Upgrade database when its version changes
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKS")
        onCreate(db)
    }

    // Add a new book
    fun addBook(book: Book): Long {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_TITLE, book.title)
            put(COL_AUTHOR, book.author)
            put(COL_YEAR, book.yearPublished)
            put(COL_AVAILABLE, if (book.available) 1 else 0)
        }

        return db.insert(TABLE_BOOKS, null, values)
    }

    // Retrieve all books
    fun getAllBooks(): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_BOOKS ORDER BY $COL_ID DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                books.add(
                    Book(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                        author = it.getString(it.getColumnIndexOrThrow(COL_AUTHOR)),
                        yearPublished = it.getInt(it.getColumnIndexOrThrow(COL_YEAR)),
                        available = it.getInt(
                            it.getColumnIndexOrThrow(COL_AVAILABLE)
                        ) == 1
                    )
                )
            }
        }

        return books
    }

    // Update an existing book
    fun updateBook(book: Book): Int {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_TITLE, book.title)
            put(COL_AUTHOR, book.author)
            put(COL_YEAR, book.yearPublished)
            put(COL_AVAILABLE, if (book.available) 1 else 0)
        }

        return db.update(
            TABLE_BOOKS,
            values,
            "$COL_ID = ?",
            arrayOf(book.id.toString())
        )
    }

    // Delete a book using its ID
    fun deleteBook(id: Int): Int {
        val db = writableDatabase

        return db.delete(
            TABLE_BOOKS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    // Search books by title or author
    fun searchBooks(searchTerm: String): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
            SELECT * FROM $TABLE_BOOKS
            WHERE $COL_TITLE LIKE ? OR $COL_AUTHOR LIKE ?
            ORDER BY $COL_TITLE ASC
            """.trimIndent(),
            arrayOf("%$searchTerm%", "%$searchTerm%")
        )

        cursor.use {
            while (it.moveToNext()) {
                books.add(
                    Book(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        title = it.getString(it.getColumnIndexOrThrow(COL_TITLE)),
                        author = it.getString(it.getColumnIndexOrThrow(COL_AUTHOR)),
                        yearPublished = it.getInt(it.getColumnIndexOrThrow(COL_YEAR)),
                        available = it.getInt(
                            it.getColumnIndexOrThrow(COL_AVAILABLE)
                        ) == 1
                    )
                )
            }
        }

        return books
    }

    // Get total number of books
    fun getBookCount(): Int {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_BOOKS",
            null
        )

        cursor.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }
}
