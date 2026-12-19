package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentVideoDao {
    @Query("SELECT * FROM recent_videos ORDER BY lastPlayedAt DESC")
    fun observeAll(): Flow<List<RecentVideoEntity>>

    @Query("SELECT * FROM recent_videos WHERE uri = :uri LIMIT 1")
    suspend fun getByUri(uri: String): RecentVideoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(video: RecentVideoEntity)

    @Query("DELETE FROM recent_videos WHERE uri = :uri")
    suspend fun deleteByUri(uri: String)

    @Query("DELETE FROM recent_videos")
    suspend fun clearAll()
}
