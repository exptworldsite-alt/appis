package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RecentVideoEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SafeWatchDatabase : RoomDatabase() {
    abstract fun recentVideoDao(): RecentVideoDao

    companion object {
        @Volatile
        private var INSTANCE: SafeWatchDatabase? = null

        fun getInstance(context: Context): SafeWatchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafeWatchDatabase::class.java,
                    "safewatch_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
