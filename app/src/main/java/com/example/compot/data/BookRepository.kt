package com.example.compot.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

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
}
