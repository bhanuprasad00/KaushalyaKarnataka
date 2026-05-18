package com.example.kaushalyakarnataka.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Worker::class, Service::class, Review::class, PortfolioImage::class], version = 6, exportSchema = false)


abstract class AppDatabase : RoomDatabase() {
    abstract fun workerDao(): WorkerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "worker_database"
                )
                .fallbackToDestructiveMigration() // Reset DB for schema changes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
