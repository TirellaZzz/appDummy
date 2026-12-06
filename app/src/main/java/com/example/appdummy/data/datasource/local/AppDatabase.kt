package com.example.appdummy.data.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.appdummy.data.model.Libro
import android.content.Context
import androidx.room.Room

@Database(
    entities = [Libro::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun libroDao(): LibrosDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appdummy_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}