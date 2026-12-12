package com.eman.perpustakaanmini.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val stock: Int
)