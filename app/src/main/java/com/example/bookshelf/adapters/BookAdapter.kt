
package com.example.bookshelf.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bookshelf.R
import com.example.bookshelf.models.Book

class BookAdapter(
    private var books: List<Book>,
    private val onDeleteClick: (Book) -> Unit,
    private val onEditClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val title: TextView = itemView.findViewById(R.id.bookTitle)
        val author: TextView = itemView.findViewById(R.id.bookAuthor)
        val year: TextView = itemView.findViewById(R.id.bookYear)
        val availability: TextView =
            itemView.findViewById(R.id.bookAvailability)

        val deleteButton: Button =
            itemView.findViewById(R.id.deleteBookButton)

        val editButton: Button =
            itemView.findViewById(R.id.editBookButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)

        return BookViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BookViewHolder,
        position: Int
    ) {
        val book = books[position]

        holder.title.text = book.title
        holder.author.text = "Author: ${book.author}"
        holder.year.text = "Published: ${book.yearPublished}"

        if (book.available) {
            holder.availability.text = "Available"
            holder.availability.setTextColor(
                android.graphics.Color.rgb(22, 131, 74)
            )
        } else {
            holder.availability.text = "Not Available"
            holder.availability.setTextColor(
                android.graphics.Color.RED
            )
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(book)
        }

        holder.editButton.setOnClickListener {
            onEditClick(book)
        }
    }

    override fun getItemCount(): Int {
        return books.size
    }

    fun updateBooks(newBooks: List<Book>) {
        books = newBooks
        notifyDataSetChanged()
    }
}
