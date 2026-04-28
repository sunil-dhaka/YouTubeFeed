package com.example.youtubefeed.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.youtubefeed.data.entity.VideoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY publishedAt DESC LIMIT 500")
    fun observeAll(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE channelId = :channelId ORDER BY publishedAt DESC")
    fun observeByChannel(channelId: String): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE saved = 1 ORDER BY publishedAt DESC")
    fun observeSaved(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE watched = 0 ORDER BY publishedAt DESC")
    fun observeUnwatched(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE title LIKE '%' || :query || '%' OR channelTitle LIKE '%' || :query || '%' ORDER BY publishedAt DESC")
    fun search(query: String): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNew(videos: List<VideoEntity>): List<Long>

    @Query("UPDATE videos SET watched = :watched WHERE videoId = :videoId")
    suspend fun setWatched(videoId: String, watched: Boolean)

    @Query("UPDATE videos SET saved = :saved WHERE videoId = :videoId")
    suspend fun setSaved(videoId: String, saved: Boolean)

    @Query("DELETE FROM videos WHERE channelId = :channelId")
    suspend fun deleteByChannel(channelId: String)

    @Query("SELECT COUNT(*) FROM videos WHERE channelId = :channelId AND watched = 0")
    fun unwatchedCount(channelId: String): Flow<Int>
}
