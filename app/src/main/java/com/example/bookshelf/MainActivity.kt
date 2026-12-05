
package com.example.bookshelf

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.bookshelf.database.DatabaseHelper
import com.example.bookshelf.models.Book
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var totalBooksText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        totalBooksText = findViewById(R.id.totalBooksText)

        val addBookButton = findViewById<Button>(R.id.addBookButton)
        val viewBooksButton = findViewById<Button>(R.id.viewBooksButton)

        val searchBookInput = findViewById<EditText>(R.id.searchBookInput)
        val searchBookButton = findViewById<Button>(R.id.searchBookButton)

        // Open Add Book dialog
        addBookButton.setOnClickListener {
            showAddBookDialog()
        }

        // Display all books
        viewBooksButton.setOnClickListener {
            val intent = android.content.Intent(
                this,
                BookListActivity::class.java
            )
            startActivity(intent)
        }

        // Search books by title or author
        searchBookButton.setOnClickListener {

            val searchTerm = searchBookInput.text.toString().trim()

            if (searchTerm.isEmpty()) {
                searchBookInput.error = "Enter a book title or author"
                searchBookInput.requestFocus()
                return@setOnClickListener
            }

            val intent = android.content.Intent(
                this,
                BookListActivity::class.java
            )

            intent.putExtra("search_term", searchTerm)

            startActivity(intent)
        }

        updateBookCount()
    }

    override fun onResume() {
        super.onResume()
        updateBookCount()
    }

    private fun updateBookCount() {
        val count = dbHelper.getBookCount()
        totalBooksText.text = count.toString()
    }

    private fun showAddBookDialog() {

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

        val dialog = AlertDialog.Builder(this)
            .setTitle("Add New Book")
            .setView(dialogView)
            .setPositiveButton("Save", null)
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
                        titleInput.requestFocus()
                        return@setOnClickListener
                    }

                    if (author.isEmpty()) {
                        authorInput.error = "Please enter the author's name"
                        authorInput.requestFocus()
                        return@setOnClickListener
                    }

                    if (yearText.isEmpty()) {
                        yearInput.error = "Please enter the publication year"
                        yearInput.requestFocus()
                        return@setOnClickListener
                    }

                    val year = yearText.toIntOrNull()
                    val currentYear = Calendar.getInstance()
                        .get(Calendar.YEAR)

                    if (year == null || year < 1900 || year > currentYear) {
                        yearInput.error =
                            "Enter a year between 1900 and $currentYear"
                        yearInput.requestFocus()
                        return@setOnClickListener
                    }

                    val book = Book(
                        title = title,
                        author = author,
                        yearPublished = year,
                        available = availableCheckbox.isChecked
                    )

                    val result = dbHelper.addBook(book)

                    if (result != -1L) {
                        Toast.makeText(
                            this,
                            "Book added successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        updateBookCount()
                        dialog.dismiss()

                    } else {
                        Toast.makeText(
                            this,
                            "Failed to add book.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        dialog.show()
    }
}
