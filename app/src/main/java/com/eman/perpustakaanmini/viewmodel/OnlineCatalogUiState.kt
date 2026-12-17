package com.eman.perpustakaanmini.viewmodel

import com.eman.perpustakaanmini.model.OnlineBook

data class OnlineCatalogUiState(
    val query: String = "android programming",
    val books: List<OnlineBook> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)