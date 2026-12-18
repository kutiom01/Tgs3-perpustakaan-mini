package com.eman.perpustakaanmini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eman.perpustakaanmini.data.BookRepository
import com.eman.perpustakaanmini.data.local.toBook
import com.eman.perpustakaanmini.model.Book
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.books.collect { entities ->
                _uiState.update { previous ->
                    previous.copy(
                        books = entities.map { it.toBook() },
                        favoriteIds = entities
                            .filter { it.isFavorite }
                            .map { it.id }
                            .toSet(),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun saveBook(book: Book) {
        viewModelScope.launch {
            repository.save(book)
        }
    }

    fun deleteBook(id: String) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun saveBookWithResult(
        book: Book,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.save(book)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onFailure(
                    e.message ?: "Gagal menyimpan buku"
                )
            }
        }
    }

    fun deleteBookWithResult(
        id: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onFailure(
                    e.message ?: "Gagal menghapus buku"
                )
            }
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun loadDemoBooks() {
        viewModelScope.launch {
            repository.seedDemoBooks()
        }
    }
}
