package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ResourceEntity::class,
        DownloadLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MsomajiDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun resourceDao(): ResourceDao
    abstract fun downloadLogDao(): DownloadLogDao

    companion object {
        @Volatile
        private var INSTANCE: MsomajiDatabase? = null

        fun getInstance(context: Context): MsomajiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MsomajiDatabase::class.java,
                    "msomaji_library.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
