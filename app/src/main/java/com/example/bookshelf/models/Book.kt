package com.example.bookshelf.models

data class Book(
    val id: Int = 0,
    val title: String,
    val author: String,
    val yearPublished: Int,
    val available: Boolean = true
)