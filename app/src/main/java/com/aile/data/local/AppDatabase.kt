package com.aile.data.local

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aile.data.local.dao.AppMetadataDao
import com.aile.data.local.entity.AppMetadataEntity

@Database(
    entities = [AppMetadataEntity::class],
    version = AppDatabase.DATABASE_VERSION,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appMetadataDao(): AppMetadataDao

    companion object {
        const val DATABASE_NAME = "aile.db"
        const val DATABASE_VERSION = 1

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { database ->
                    instance = database
                }
            }
        }

        fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            ).build()
        }

        @VisibleForTesting
        internal fun clearInstance() {
            synchronized(this) {
                instance?.close()
                instance = null
            }
        }
    }
}
