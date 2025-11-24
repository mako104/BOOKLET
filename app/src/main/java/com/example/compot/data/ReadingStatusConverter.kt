package com.example.compot.data

import androidx.room.TypeConverter

class ReadingStatusConverter {
    @TypeConverter
    fun fromReadingStatus(status: ReadingStatus): String {
        return status.name
    }

    @TypeConverter
    fun toReadingStatus(statusString: String): ReadingStatus {
        return ReadingStatus.valueOf(statusString)
    }
}
