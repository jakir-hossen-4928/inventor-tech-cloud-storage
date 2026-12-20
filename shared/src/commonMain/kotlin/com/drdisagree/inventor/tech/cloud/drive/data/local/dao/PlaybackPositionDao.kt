package com.drdisagree.inventor.tech.cloud.drive.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.drdisagree.inventor.tech.cloud.drive.data.local.entity.PlaybackPositionEntity

@Dao
interface PlaybackPositionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(position: PlaybackPositionEntity)

    @Query("SELECT positionMs FROM playback_positions WHERE fileId = :fileId")
    suspend fun positionOf(fileId: String): Long?

    @Query("DELETE FROM playback_positions WHERE fileId = :fileId")
    suspend fun delete(fileId: String)
}
