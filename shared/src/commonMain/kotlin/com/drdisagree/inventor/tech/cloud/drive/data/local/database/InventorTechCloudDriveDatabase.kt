package com.drdisagree.inventor.tech.cloud.drive.data.local.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.BackupDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.CacheDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.ExclusionDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.FileDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.FilePartDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.ProxyDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.FolderDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.FolderTombstoneDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.PendingDeleteDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.PlaybackPositionDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.StorageChannelDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.ThumbnailDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.dao.TransferDao
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.BackupRecordEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.BackupSessionEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.CacheEntryEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.ExclusionEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FileEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FilePartEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.ProxyEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FolderEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.FolderTombstoneEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.PendingDeleteEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.PlaybackPositionEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.StorageChannelEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.ThumbnailEntity
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.TransferEntity

@Database(
    entities = [
        FileEntity::class,
        FolderEntity::class,
        TransferEntity::class,
        BackupSessionEntity::class,
        BackupRecordEntity::class,
        ExclusionEntity::class,
        ThumbnailEntity::class,
        CacheEntryEntity::class,
        StorageChannelEntity::class,
        PendingDeleteEntity::class,
        FilePartEntity::class,
        ProxyEntity::class,
        FolderTombstoneEntity::class,
        PlaybackPositionEntity::class
    ],
    version = 29,
    exportSchema = true
)
@ConstructedBy(InventorTechCloudDriveDatabaseConstructor::class)
abstract class InventorTechCloudDriveDatabase : RoomDatabase() {
    abstract fun fileDao(): FileDao
    abstract fun folderDao(): FolderDao
    abstract fun transferDao(): TransferDao
    abstract fun backupDao(): BackupDao
    abstract fun exclusionDao(): ExclusionDao
    abstract fun thumbnailDao(): ThumbnailDao
    abstract fun cacheDao(): CacheDao
    abstract fun storageChannelDao(): StorageChannelDao
    abstract fun pendingDeleteDao(): PendingDeleteDao
    abstract fun filePartDao(): FilePartDao
    abstract fun proxyDao(): ProxyDao
    abstract fun folderTombstoneDao(): FolderTombstoneDao
    abstract fun playbackPositionDao(): PlaybackPositionDao

    companion object {
        const val NAME = "inventor-tech-cloud-drive.db"
    }
}
