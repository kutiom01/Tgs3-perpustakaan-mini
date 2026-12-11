package com.eman.perpustakaanmini.data

import com.eman.perpustakaanmini.model.Book

/** Repository sementara: data masih berasal dari memori, belum menggunakan DB Room maupun API. */
class BookRepository {
    fun getAllBooks(): List<Book> = sampleBooks
}