package com.example.compot.viewmodule

import android.app.Application
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.compot.data.BookEntity
import com.example.compot.data.BookRepository
import com.example.compot.data.ReadingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.State

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val _selectedBookUri = mutableStateOf<Uri?>(null)
    val selectedBookUri: State<Uri?> = _selectedBookUri
    private val _selectedBookTitle = mutableStateOf<String?>(null)
    val selectedBookTitle: State<String?> = _selectedBookTitle

    fun selectBookForReading(book: BookEntity) {
        _selectedBookUri.value = Uri.parse(book.fileUri)
        _selectedBookTitle.value = book.name
    }
    private val repository = BookRepository(application)

    val books: StateFlow<List<BookEntity>> = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    fun updateBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBook(book)
        }
    }

    fun cycleReadingStatus(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val nextStatus = when (book.status) {
                ReadingStatus.NOT_STARTED -> ReadingStatus.IN_PROGRESS
                ReadingStatus.IN_PROGRESS -> ReadingStatus.COMPLETED
                ReadingStatus.COMPLETED -> ReadingStatus.NOT_STARTED
            }
            val updatedBook = book.copy(status = nextStatus)
            repository.updateBook(updatedBook)
        }
    }

    fun addBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(book)
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.delete(book)
        }
    }

    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = book.copy(isFavorite = !book.isFavorite)
            repository.updateBook(updated)
        }
    }


    private val _selectedBook = MutableStateFlow<BookEntity?>(null)
    val selectedBook = _selectedBook.asStateFlow()

    private val _pageCount = MutableStateFlow(0)
    val pageCount = _pageCount.asStateFlow()

    fun loadBookById(id: Int) {
        viewModelScope.launch {
            _selectedBook.value = null
            _pageCount.value = 0

            val book = withContext(Dispatchers.IO) { repository.getBookById(id) }
            _selectedBook.value = book

            book?.let {
                loadPdfPageCount(Uri.parse(it.fileUri))
            }
        }
    }

    private fun loadPdfPageCount(pdfUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val pfd = getApplication<Application>().contentResolver.openFileDescriptor(pdfUri, "r")
                pfd?.use {
                    val renderer = PdfRenderer(it)
                    withContext(Dispatchers.Main) {
                        _pageCount.value = renderer.pageCount
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    _pageCount.value = 0
                }
            }
        }
    }
}
