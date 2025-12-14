package com.example.compot.data

import android.content.Context
import androidx.room.*

@Database(
    entities = [BookEntity::class, UserEntity::class],
    version = 7, // Увеличьте версию до 7
    exportSchema = false
)
@TypeConverters(ReadingStatusConverter::class, BookTagConverter::class) // 👈 Добавьте BookTagConverter
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "compot_database"
                )
                    .fallbackToDestructiveMigration() // ✅ ДОБАВЛЕНО: пересоздаст БД при изменении версии
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}