package com.example.compot.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class BookRepository(context: Context) {

    private val bookDao = AppDatabase.getDatabase(context).bookDao()

    fun getAll(): Flow<List<BookEntity>> {
        return bookDao.getAll()
    }

    suspend fun getBookById(id: Int): BookEntity? {
        return bookDao.getBookById(id)
    }

    suspend fun insert(book: BookEntity) {
        bookDao.insert(book)
    }

    suspend fun updateBook(book: BookEntity) {
        bookDao.updateBook(book)
    }

    suspend fun delete(book: BookEntity) {
        bookDao.delete(book)
    }

    fun searchBooks(
        query: String = "",
        tag: BookTag? = null,
        status: ReadingStatus? = null,
        sort: String = "ASC"
    ): Flow<List<BookEntity>> {
        return bookDao.searchBooks(query, tag, status, sort)
    }

    suspend fun updateNotes(bookId: Int, notes: String) {
        bookDao.updateNotes(bookId, notes)
    }

    suspend fun getFavoritesCount(): Int {
        return bookDao.getFavoritesCount()
    }

    suspend fun getFavorites(): List<BookEntity> {
        return bookDao.getFavorites()
    }

    suspend fun updateBookTag(bookId: Int, tag: BookTag) {
        val book = getBookById(bookId)
        book?.let {
            updateBook(it.copy(tag = tag))
        }
    }

    fun getBooksByTag(tag: BookTag): Flow<List<BookEntity>> {
        return searchBooks("", tag, null, "ASC")
    }

    fun getBooksByStatus(status: ReadingStatus): Flow<List<BookEntity>> {
        return searchBooks("", null, status, "ASC")
    }

    suspend fun getTotalBooksCount(): Int {
        return try {
            getAll().first().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getBooksCountByTag(tag: BookTag): Int {
        return try {
            getBooksByTag(tag).first().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getBooksCountByStatus(status: ReadingStatus): Int {
        return try {
            getBooksByStatus(status).first().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getCompletedBooksCount(): Int {
        return getBooksCountByStatus(ReadingStatus.COMPLETED)
    }

    suspend fun getInProgressBooksCount(): Int {
        return getBooksCountByStatus(ReadingStatus.IN_PROGRESS)
    }

    suspend fun getNotStartedBooksCount(): Int {
        return getBooksCountByStatus(ReadingStatus.NOT_STARTED)
    }

    fun getBooksSortedByNameAsc(): Flow<List<BookEntity>> {
        return searchBooks("", null, null, "ASC")
    }

    fun getBooksSortedByNameDesc(): Flow<List<BookEntity>> {
        return searchBooks("", null, null, "DESC")
    }

    fun searchByName(query: String): Flow<List<BookEntity>> {
        return searchBooks(query, null, null, "ASC")
    }

    fun searchByTag(tag: BookTag): Flow<List<BookEntity>> {
        return searchBooks("", tag, null, "ASC")
    }

    fun searchByStatus(status: ReadingStatus): Flow<List<BookEntity>> {
        return searchBooks("", null, status, "ASC")
    }

    fun complexSearch(
        nameQuery: String = "",
        tag: BookTag? = null,
        status: ReadingStatus? = null
    ): Flow<List<BookEntity>> {
        return searchBooks(nameQuery, tag, status, "ASC")
    }

    suspend fun getAllTagsFromBooks(): List<BookTag> {
        return try {
            val allBooks = getAll().first()
            allBooks.map { it.tag }.distinct()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllStatusesFromBooks(): List<ReadingStatus> {
        return try {
            val allBooks = getAll().first()
            allBooks.map { it.status }.distinct()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun searchBooksByNameOrAuthor(query: String): List<BookEntity> {
        return try {
            val allBooks = getAll().first()
            allBooks.filter { book ->
                book.name.contains(query, ignoreCase = true) ||
                        book.author.contains(query, ignoreCase = true)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getBooksByTagAndStatus(tag: BookTag, status: ReadingStatus): List<BookEntity> {
        return try {
            getBooksByTag(tag).first().filter { it.status == status }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getBooksCountByTagAndStatus(tag: BookTag, status: ReadingStatus): Int {
        return getBooksByTagAndStatus(tag, status).size
    }
}