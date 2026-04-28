package com.example.youtubefeed.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.youtubefeed.data.entity.VideoEntity
import kotlinx.coroutines.flow.Flow

private const val NOT_SHORT = "(:hideShorts = 0 OR isShort = 0)"

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos WHERE $NOT_SHORT ORDER BY publishedAt DESC LIMIT 500")
    fun observeAll(hideShorts: Int): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE channelId = :channelId AND $NOT_SHORT ORDER BY publishedAt DESC")
    fun observeByChannel(channelId: String, hideShorts: Int): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE saved = 1 AND $NOT_SHORT ORDER BY publishedAt DESC")
    fun observeSaved(hideShorts: Int): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE watched = 0 AND $NOT_SHORT ORDER BY publishedAt DESC")
    fun observeUnwatched(hideShorts: Int): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE (title LIKE '%' || :query || '%' OR channelTitle LIKE '%' || :query || '%') AND $NOT_SHORT ORDER BY publishedAt DESC")
    fun search(query: String, hideShorts: Int): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNew(videos: List<VideoEntity>): List<Long>

    @Query("UPDATE videos SET watched = :watched WHERE videoId = :videoId")
    suspend fun setWatched(videoId: String, watched: Boolean)

    @Query("UPDATE videos SET saved = :saved WHERE videoId = :videoId")
    suspend fun setSaved(videoId: String, saved: Boolean)

    @Query("UPDATE videos SET watched = 1 WHERE channelId = :channelId AND watched = 0")
    suspend fun markAllWatchedForChannel(channelId: String): Int

    @Query("UPDATE videos SET watched = 1 WHERE watched = 0")
    suspend fun markAllWatched(): Int

    @Query("UPDATE videos SET isShort = :isShort WHERE videoId = :videoId")
    suspend fun setIsShort(videoId: String, isShort: Boolean)

    @Query("DELETE FROM videos WHERE channelId = :channelId")
    suspend fun deleteByChannel(channelId: String)

    @Query("SELECT COUNT(*) FROM videos WHERE channelId = :channelId AND watched = 0")
    fun unwatchedCount(channelId: String): Flow<Int>
}
