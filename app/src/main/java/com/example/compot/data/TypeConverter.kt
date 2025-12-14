
package com.example.compot.data

import androidx.room.TypeConverter

class BookTagConverter {
    @TypeConverter
    fun fromBookTag(tag: BookTag?): String? {
        return tag?.displayName
    }

    @TypeConverter
    fun toBookTag(displayName: String?): BookTag? {
        return displayName?.let { name ->
            BookTag.values().find { it.displayName == name }
        }
    }
}