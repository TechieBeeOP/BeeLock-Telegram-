package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CloudFolderEntity::class,
        CloudFileEntity::class,
        VaultEntryEntity::class,
        RecycleBinEntity::class,
        ShareLinkEntity::class,
        StarredDeviceFileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BeeLockDatabase : RoomDatabase() {
    abstract fun cloudFolderDao(): CloudFolderDao
    abstract fun cloudFileDao(): CloudFileDao
    abstract fun vaultEntryDao(): VaultEntryDao
    abstract fun recycleBinDao(): RecycleBinDao
    abstract fun shareLinkDao(): ShareLinkDao
    abstract fun starredDeviceFileDao(): StarredDeviceFileDao

    companion object {
        @Volatile
        private var INSTANCE: BeeLockDatabase? = null

        fun getInstance(context: Context): BeeLockDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BeeLockDatabase::class.java,
                    "beelock_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
