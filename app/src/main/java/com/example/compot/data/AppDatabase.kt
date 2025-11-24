package com.example.compot.data

import android.content.Context
import androidx.room.*


@Database(entities = [BookEntity::class], version = 2, exportSchema = false)
@TypeConverters(ReadingStatusConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "compot_database"
                ).build()
                INSTANCE = instance
                 instance
            }
        }
        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "compot-db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
