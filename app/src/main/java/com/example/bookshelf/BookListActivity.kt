
package com.example.bookshelf

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import android.widget.CheckBox
import java.util.Calendar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bookshelf.adapters.BookAdapter
import com.example.bookshelf.database.DatabaseHelper
import com.example.bookshelf.models.Book

class BookListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var booksRecyclerView: RecyclerView
    private lateinit var emptyBooksText: TextView
    private lateinit var bookAdapter: BookAdapter

    private var searchTerm: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_list)

        dbHelper = DatabaseHelper(this)

        booksRecyclerView = findViewById(R.id.booksRecyclerView)
        emptyBooksText = findViewById(R.id.emptyBooksText)

        // Receive the optional search term
        searchTerm = intent.getStringExtra("search_term")

        booksRecyclerView.layoutManager = LinearLayoutManager(this)

        bookAdapter = BookAdapter(
            emptyList(),
            onDeleteClick = { book ->
                showDeleteConfirmation(book)
            },
            onEditClick = { book ->
                showEditBookDialog(book)
            }
        )

        booksRecyclerView.adapter = bookAdapter

        displayBooks()
    }

    // Display all books or filtered search results
    private fun displayBooks() {

        val books = if (searchTerm.isNullOrBlank()) {
            dbHelper.getAllBooks()
        } else {
            dbHelper.searchBooks(searchTerm!!)
        }

        bookAdapter.updateBooks(books)

        if (books.isEmpty()) {

            emptyBooksText.visibility = View.VISIBLE
            booksRecyclerView.visibility = View.GONE

            emptyBooksText.text = if (searchTerm.isNullOrBlank()) {
                "No books have been added yet."
            } else {
                "No books found matching \"$searchTerm\"."
            }

        } else {

            emptyBooksText.visibility = View.GONE
            booksRecyclerView.visibility = View.VISIBLE
        }
    }

    // Confirm before deleting a book
    private fun showDeleteConfirmation(book: Book) {

        AlertDialog.Builder(this)
            .setTitle("Delete Book")
            .setMessage("Are you sure you want to delete '${book.title}'?")
            .setPositiveButton("Delete") { _, _ ->

                val result = dbHelper.deleteBook(book.id)

                if (result > 0) {

                    Toast.makeText(
                        this,
                        "Book deleted successfully!",
                        Toast.LENGTH_SHORT
                    ).show()

                    displayBooks()

                } else {

                    Toast.makeText(
                        this,
                        "Failed to delete book.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // Edit an existing book
    private fun showEditBookDialog(book: Book) {

        val dialogView = layoutInflater.inflate(
            R.layout.dialog_add_book,
            null
        )

        val titleInput =
            dialogView.findViewById<EditText>(R.id.titleInput)

        val authorInput =
            dialogView.findViewById<EditText>(R.id.authorInput)

        val yearInput =
            dialogView.findViewById<EditText>(R.id.yearInput)

        val availableCheckbox =
            dialogView.findViewById<CheckBox>(R.id.availableCheckbox)

        titleInput.setText(book.title)
        authorInput.setText(book.author)
        yearInput.setText(book.yearPublished.toString())
        availableCheckbox.isChecked = book.available

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Book")
            .setView(dialogView)
            .setPositiveButton("Update", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val title = titleInput.text.toString().trim()
                    val author = authorInput.text.toString().trim()
                    val yearText = yearInput.text.toString().trim()

                    if (title.isEmpty()) {
                        titleInput.error = "Please enter the book title"
                        return@setOnClickListener
                    }

                    if (author.isEmpty()) {
                        authorInput.error = "Please enter the author's name"
                        return@setOnClickListener
                    }

                    if (yearText.isEmpty()) {
                        yearInput.error = "Please enter the publication year"
                        return@setOnClickListener
                    }

                    val year = yearText.toIntOrNull()
                    val currentYear = Calendar.getInstance()
                        .get(Calendar.YEAR)

                    if (year == null || year < 1900 || year > currentYear) {
                        yearInput.error =
                            "Enter a year between 1900 and $currentYear"
                        return@setOnClickListener
                    }

                    val updatedBook = Book(
                        id = book.id,
                        title = title,
                        author = author,
                        yearPublished = year,
                        available = availableCheckbox.isChecked
                    )

                    val result = dbHelper.updateBook(updatedBook)

                    if (result > 0) {

                        Toast.makeText(
                            this,
                            "Book updated successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        displayBooks()
                        dialog.dismiss()

                    } else {

                        Toast.makeText(
                            this,
                            "Failed to update book.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        dialog.show()
    }
}
