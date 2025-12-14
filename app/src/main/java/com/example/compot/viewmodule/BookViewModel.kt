package com.example.compot.viewmodule

import android.app.Application
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.compot.data.*
import com.example.compot.ui.theme.screens.ReaderMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor
import java.io.InputStream

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val _extractedText = MutableStateFlow<String?>(null)
    val extractedText: StateFlow<String?> = _extractedText.asStateFlow()

    private val repository = BookRepository(application)

    val books: StateFlow<List<BookEntity>> = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Поток для хранения детальной информации о книге, выбранной для просмотра
    private val _selectedBook = MutableStateFlow<BookEntity?>(null)
    val selectedBook = _selectedBook.asStateFlow()

    private val _pageCount = MutableStateFlow(0)
    val pageCount = _pageCount.asStateFlow()

    // 👇 НОВЫЕ ПОТОКИ ДЛЯ ПОИСКА И ФИЛЬТРОВ
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTag = MutableStateFlow<BookTag?>(null)
    val selectedTag: StateFlow<BookTag?> = _selectedTag.asStateFlow()

    private val _selectedStatus = MutableStateFlow<ReadingStatus?>(null)
    val selectedStatus: StateFlow<ReadingStatus?> = _selectedStatus.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.ASC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    enum class SortOrder {
        ASC,   // А-Я
        DESC   // Я-А
    }

    // 👇 ОТФИЛЬТРОВАННЫЕ И ОТСОРТИРОВАННЫЕ КНИГИ
    val filteredBooks: StateFlow<List<BookEntity>> = combine(
        books,
        searchQuery,
        selectedTag,
        selectedStatus,
        sortOrder
    ) { allBooks, query, tag, status, order ->
        var result = allBooks

        // Фильтр по названию или автору
        if (query.isNotBlank()) {
            result = result.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.author.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }

        // Фильтр по тегу
        if (tag != null) {
            result = result.filter { it.tag == tag }
        }

        // Фильтр по статусу
        if (status != null) {
            result = result.filter { it.status == status }
        }

        // Сортировка
        result = when (order) {
            SortOrder.ASC -> result.sortedBy { it.name }
            SortOrder.DESC -> result.sortedByDescending { it.name }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // 👇 МЕТОДЫ ДЛЯ УПРАВЛЕНИЯ ФИЛЬТРАМИ И ПОИСКОМ
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedTag(tag: BookTag?) {
        _selectedTag.value = tag
    }

    fun setSelectedStatus(status: ReadingStatus?) {
        _selectedStatus.value = status
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedTag.value = null
        _selectedStatus.value = null
        _sortOrder.value = SortOrder.ASC
    }

    // 👇 МЕТОД ДЛЯ ОБНОВЛЕНИЯ ЗАМЕТОК - ИСПРАВЛЕННЫЙ!
    fun updateNotes(bookId: Int, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            Log.d("NOTES_DEBUG", "Saving notes for book $bookId")

            // 1. Сохраняем в БД
            bookDao.updateNotes(bookId, notes)

            // 2. НЕМЕДЛЕННО обновляем selectedBook
            val updatedBook = bookDao.getBookById(bookId)
            if (updatedBook != null) {
                withContext(Dispatchers.Main) {
                    _selectedBook.value = updatedBook
                    Log.d("NOTES_DEBUG", "Updated selectedBook, notes: ${updatedBook.notes}")
                }
            }

            // 3. Также обновляем в списке книг
            updateBooksList(bookId, notes)
        }
    }

    private fun updateBooksList(bookId: Int, newNotes: String) {
        val currentBooks = books.value
        val updatedBooks = currentBooks.map { book ->
            if (book.id == bookId) book.copy(notes = newNotes) else book
        }
        // Если вы используете MutableStateFlow для books, обновите его:
        // _books.value = updatedBooks
    }

    // 👇 МЕТОД ДЛЯ ОБНОВЛЕНИЯ ТЕГА КНИГИ
    fun updateBookTag(bookId: Int, tag: BookTag) {
        viewModelScope.launch(Dispatchers.IO) {
            val book = repository.getBookById(bookId)
            book?.let {
                repository.updateBook(it.copy(tag = tag))
                // Обновляем selectedBook
                val updatedBook = bookDao.getBookById(bookId)
                withContext(Dispatchers.Main) {
                    _selectedBook.value = updatedBook
                }
            }
        }
    }

    /**
     * Основной метод для добавления новой книги.
     * Принимает все данные, копирует файл(ы) и сохраняет в БД.
     */
    fun addBook(
        name: String,
        author: String,
        description: String,
        fileUri: Uri,
        coverImageUri: Uri?,
        tag: BookTag = BookTag.HOBBY
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Копируем PDF-файл во внутреннее хранилище
            val internalFile = copyFileToInternalStorage(fileUri, "book_${System.currentTimeMillis()}.pdf")
                ?: return@launch // Если не удалось скопировать, выходим
            var internalCoverPath: String? = null // Переменная для пути к нашей копии
            if (coverImageUri != null) {
                val coverFileName = "cover_${System.currentTimeMillis()}.jpg"
                val internalCoverFile = copyFileToInternalStorage(coverImageUri, coverFileName)
                internalCoverPath = internalCoverFile?.absolutePath
            }
            // 2. Создаем BookEntity со всеми данными
            val newBook = BookEntity(
                name = name,
                author = author,
                description = description,
                fileUri = fileUri.toString(), // Оригинальный URI
                internalPath = internalFile.absolutePath, // Путь к нашей копии PDF
                coverImageUri = internalCoverPath, // Сохраняем как есть
                tag = tag // Добавляем тег
            )
            repository.insert(newBook)
        }
    }

    fun loadBookById(id: Int) {
        viewModelScope.launch {
            _selectedBook.value = null
            _pageCount.value = 0
            val book = withContext(Dispatchers.IO) { repository.getBookById(id) }
            _selectedBook.value = book
            book?.let { loadPdfPageCount(it) }
        }
    }

    fun getUriForReading(book: BookEntity): Uri {
        return book.internalPath?.let { path ->
            val internalFile = File(path)
            if (internalFile.exists()) {
                Uri.fromFile(internalFile)
            } else {
                Uri.parse(book.fileUri) // Аварийный случай
            }
        } ?: Uri.parse(book.fileUri)
    }

    fun updateBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBook(book)
            // Обновляем selectedBook если это та же книга
            if (_selectedBook.value?.id == book.id) {
                withContext(Dispatchers.Main) {
                    _selectedBook.value = book
                }
            }
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            book.internalPath?.let { File(it).delete() }
            book.coverImageUri?.let { File(it).delete() }
            repository.delete(book)
        }
    }

    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = book.copy(isFavorite = !book.isFavorite)
            repository.updateBook(updated)
            // Обновляем selectedBook если это та же книга
            if (_selectedBook.value?.id == book.id) {
                withContext(Dispatchers.Main) {
                    _selectedBook.value = updated
                }
            }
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
            // Обновляем selectedBook если это та же книга
            if (_selectedBook.value?.id == book.id) {
                withContext(Dispatchers.Main) {
                    _selectedBook.value = updatedBook
                }
            }
        }
    }

    // --- Приватные вспомогательные функции ---

    private fun loadPdfPageCount(book: BookEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val pdfUri = getUriForReading(book)
                val pfd = getApplication<Application>().contentResolver.openFileDescriptor(pdfUri, "r")
                pfd?.use {
                    val renderer = PdfRenderer(it)
                    _pageCount.value = renderer.pageCount
                    renderer.close()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _pageCount.value = 0
            }
        }
    }

    private fun copyFileToInternalStorage(uri: Uri, newFileName: String): File? {
        return try {
            val context = getApplication<Application>()
            val inputStream = context.contentResolver.openInputStream(uri)
            val newFile = File(context.filesDir, newFileName)
            val outputStream = FileOutputStream(newFile)

            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            newFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun updateLastReadPage(bookId: Int, page: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val book = repository.getBookById(bookId)
            if (book != null && book.lastReadPage != page) {
                repository.updateBook(book.copy(lastReadPage = page))
                // Обновляем selectedBook если это та же книга
                if (_selectedBook.value?.id == bookId) {
                    withContext(Dispatchers.Main) {
                        _selectedBook.value = book.copy(lastReadPage = page)
                    }
                }
            }
        }
    }

    fun extractTextFromBook(book: BookEntity) {
        if (_extractedText.value != null && book.id == selectedBook.value?.id) {
            return
        }

        _extractedText.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val bookUri = getUriForReading(book)
                val inputStream: InputStream? = context.contentResolver.openInputStream(bookUri)

                if (inputStream == null) {
                    Log.e("BookViewModel", "Не удалось открыть InputStream для URI: $bookUri")
                    return@launch
                }

                val stringBuilder = StringBuilder()
                val pdfReader = PdfReader(inputStream)
                val pdfDoc = com.itextpdf.kernel.pdf.PdfDocument(pdfReader)

                for (i in 1..pdfDoc.numberOfPages) {
                    val pageText = PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i))
                    stringBuilder.append(pageText)
                    stringBuilder.append("\n\n")
                }

                pdfDoc.close()
                pdfReader.close()

                _extractedText.value = stringBuilder.toString()
                Log.d("BookViewModel", "Текст успешно извлечен, длина: ${stringBuilder.length}")

            } catch (e: Exception) {
                Log.e("BookViewModel", "Ошибка при извлечении текста из PDF", e)
                _extractedText.value = "Ошибка при извлечении текста из книги."
            }
        }
    }

    private val bookDao = AppDatabase.getDatabase(application).bookDao()

    fun updateReaderState(bookId: Int, mode: ReaderMode, scrollOffset: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            bookDao.updateReaderState(bookId, mode.name, scrollOffset)
            Log.d("ReaderSave", "Сохранено состояние: ID=$bookId, Режим=${mode.name}, Позиция=$scrollOffset")
        }
    }

    fun updateHorizontalMode(bookId: Int, isHorizontal: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val book = repository.getBookById(bookId)
            if (book != null && book.isHorizontal != isHorizontal) {
                repository.updateBook(book.copy(isHorizontal = isHorizontal))
                Log.d("ReaderSave", "Сохранен режим прокрутки: Горизонтальный=$isHorizontal")
            }
        }
    }

    // 👇 НОВЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ ВСЕХ УНИКАЛЬНЫХ ТЕГОВ (для статистики)
    fun getAllTags(): List<BookTag> {
        return BookTag.values().toList()
    }

    // 👇 НОВЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ КОЛИЧЕСТВА КНИГ ПО ТЕГАМ
    fun getBooksCountByTag(tag: BookTag): Int {
        return books.value.count { it.tag == tag }
    }

    // 👇 НОВЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ КОЛИЧЕСТВА КНИГ ПО СТАТУСУ
    fun getBooksCountByStatus(status: ReadingStatus): Int {
        return books.value.count { it.status == status }
    }
}