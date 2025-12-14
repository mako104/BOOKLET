package com.example.compot.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.example.compot.data.BookEntity
@Dao
interface BookDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntity)

    @Delete
    suspend fun delete(book: BookEntity)

    @Query("SELECT * FROM books_table ORDER BY name ASC")
    fun getAll(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books_table WHERE id = :id")
    suspend fun getBookById(id: Int): BookEntity?

    @Update
    suspend fun updateBook(book: BookEntity)

    @Query("SELECT COUNT(*) FROM books_table WHERE isFavorite = 1")
    suspend fun getFavoritesCount(): Int

    @Query("SELECT * FROM books_table WHERE isFavorite = 1")
    suspend fun getFavorites(): List<BookEntity>

    @Query("UPDATE books_table SET lastReadMode = :mode, lastTextScrollOffset = :scrollOffset WHERE id = :bookId")
    suspend fun updateReaderState(bookId: Int, mode: String, scrollOffset: Int)
    @Query("""
        SELECT * FROM books_table 
        WHERE 
        (:query = '' OR name LIKE '%' || :query || '%') 
        AND (:tag IS NULL OR tag = :tag)
        AND (:status IS NULL OR status = :status)
        ORDER BY
        CASE WHEN :sort = 'ASC' THEN name END ASC,
        CASE WHEN :sort = 'DESC' THEN name END DESC
    """)
    fun searchBooks(
        query: String,
        tag: BookTag?,
        status: ReadingStatus?,
        sort: String
    ): Flow<List<BookEntity>>
    @Dao
    interface BookDao {
        @Query("UPDATE books_table SET notes = :notes WHERE id = :bookId")
        suspend fun updateNotes(bookId: Int, notes: String)

        // ✅ Добавьте этот метод для получения обновленной книги
        @Query("SELECT * FROM books_table WHERE id = :id")
        suspend fun getBookById(id: Int): BookEntity?
    }
    @Query("UPDATE books_table SET notes = :notes WHERE id = :bookId")
    suspend fun updateNotes(bookId: Int, notes: String)
}
