package com.example.compot.data

import android.content.Context
import androidx.room.*

@Database(
    entities = [BookEntity::class, UserEntity::class], // ✅ ДОБАВЛЕН UserEntity
    version = 3, // ✅ УВЕЛИЧЕНА версия до 3
    exportSchema = false
)
@TypeConverters(ReadingStatusConverter::class)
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