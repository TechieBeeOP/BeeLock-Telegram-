package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CloudFolderDao {
    @Query("SELECT * FROM cloud_folders ORDER BY name ASC")
    fun observeAllFolders(): Flow<List<CloudFolderEntity>>

    @Query("SELECT * FROM cloud_folders WHERE parentId IS :parentId ORDER BY name ASC")
    fun observeFoldersByParent(parentId: Long?): Flow<List<CloudFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: CloudFolderEntity): Long

    @Query("DELETE FROM cloud_folders WHERE id = :id")
    suspend fun deleteFolder(id: Long)

    @Query("SELECT COUNT(*) FROM cloud_folders")
    suspend fun countFolders(): Int
}

@Dao
interface CloudFileDao {
    @Query("SELECT * FROM cloud_files ORDER BY updatedAt DESC")
    fun observeAllFiles(): Flow<List<CloudFileEntity>>

    @Query("SELECT * FROM cloud_files WHERE isStarred = 1 ORDER BY updatedAt DESC")
    fun observeStarredFiles(): Flow<List<CloudFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: CloudFileEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<CloudFileEntity>)

    @Update
    suspend fun updateFile(file: CloudFileEntity)

    @Query("UPDATE cloud_files SET isStarred = :starred WHERE id = :id")
    suspend fun setStarred(id: Long, starred: Boolean)

    @Query("UPDATE cloud_files SET cachedPath = :cachedPath WHERE id = :id")
    suspend fun setCachedPath(id: Long, cachedPath: String?)

    @Query("UPDATE cloud_files SET cachedPath = NULL")
    suspend fun clearAllCachedPaths()

    @Query("DELETE FROM cloud_files WHERE id = :id")
    suspend fun deleteFile(id: Long)

    @Query("SELECT COUNT(*) FROM cloud_files")
    suspend fun countFiles(): Int
}

@Dao
interface VaultEntryDao {
    @Query("SELECT * FROM vault_entries ORDER BY addedAt DESC")
    fun observeVaultEntries(): Flow<List<VaultEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: VaultEntryEntity): Long

    @Query("DELETE FROM vault_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)
}

@Dao
interface RecycleBinDao {
    @Query("SELECT * FROM recycle_bin ORDER BY deletedAt DESC")
    fun observeTrash(): Flow<List<RecycleBinEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrash(item: RecycleBinEntity): Long

    @Query("DELETE FROM recycle_bin WHERE id = :id")
    suspend fun deleteTrashById(id: Long)

    @Query("DELETE FROM recycle_bin")
    suspend fun emptyTrash()
}

@Dao
interface ShareLinkDao {
    @Query("SELECT * FROM share_links ORDER BY createdAt DESC")
    fun observeLinks(): Flow<List<ShareLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLink(link: ShareLinkEntity): Long

    @Query("UPDATE share_links SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean)

    @Query("UPDATE share_links SET downloadCount = downloadCount + 1 WHERE id = :id")
    suspend fun incrementDownloads(id: Long)

    @Query("DELETE FROM share_links WHERE id = :id")
    suspend fun deleteLink(id: Long)
}

@Dao
interface StarredDeviceFileDao {
    @Query("SELECT * FROM starred_device_files ORDER BY starredAt DESC")
    fun observeStarred(): Flow<List<StarredDeviceFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun star(item: StarredDeviceFileEntity)

    @Query("DELETE FROM starred_device_files WHERE path = :path")
    suspend fun unstar(path: String)
}
