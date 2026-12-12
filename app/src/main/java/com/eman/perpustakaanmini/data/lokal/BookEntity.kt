package com.eman.perpustakaanmini.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.eman.perpustakaanmini.model.Book

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val category: String,
    val stock: Int,
    val isFavorite: Boolean = false
)

fun BookEntity.toBook() = Book(id, title, author, category, stock)

fun Book.toEntity(isFavorite: Boolean = false) =
    BookEntity(id, title, author, category, stock, isFavorite)