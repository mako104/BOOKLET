package com.example.compot.data


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "books_table")
@TypeConverters(ReadingStatusConverter::class)
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val author: String,
    val description: String,
    val fileUri: String,
    val coverImageUri: String?,
    val isFavorite: Boolean = false,
    val status: ReadingStatus = ReadingStatus.NOT_STARTED
)
