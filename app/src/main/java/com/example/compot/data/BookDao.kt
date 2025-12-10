package com.example.compot.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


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

}
