package com.example.data.keys

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LocalKeyEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LocalKeysDatabase : RoomDatabase() {
    abstract fun localKeyDao(): LocalKeyDao

    companion object {
        @Volatile
        private var INSTANCE: LocalKeysDatabase? = null

        fun getInstance(context: Context): LocalKeysDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalKeysDatabase::class.java,
                    "app_local_keys.db"
                )
                    .createFromAsset("keys.db")
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
