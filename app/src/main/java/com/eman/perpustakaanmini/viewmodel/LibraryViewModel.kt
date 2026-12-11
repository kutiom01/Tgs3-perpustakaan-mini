package com.eman.perpustakaanmini.viewmodel

import androidx.lifecycle.ViewModel
import com.eman.perpustakaanmini.data.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** State dikelola di ViewModel, bukan di Composable. */
class LibraryViewModel : ViewModel() {
    private val repository = BookRepository()

    private val _uiState = MutableStateFlow(
        LibraryUiState(books = repository.getAllBooks())
    )
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { current -> current.copy(searchQuery = query) }
    }

    fun toggleFavorite(bookId: String) {
        _uiState.update { current ->
            val nextIds = if (bookId in current.favoriteIds) {
                current.favoriteIds - bookId
            } else {
                current.favoriteIds + bookId
            }
            current.copy(favoriteIds = nextIds)
        }
    }
}


