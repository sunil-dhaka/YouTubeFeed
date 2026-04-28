package com.example.youtubefeed.domain.repository

import com.example.youtubefeed.data.dao.ChannelDao
import com.example.youtubefeed.data.dao.VideoDao
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.network.HttpClient
import com.example.youtubefeed.network.ShortsProbe
import com.example.youtubefeed.network.YouTubeFeedParser
import com.example.youtubefeed.network.YouTubeUrlResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class FeedRepository(
    private val channelDao: ChannelDao,
    private val videoDao: VideoDao,
    private val client: OkHttpClient = HttpClient.instance,
    private val resolver: YouTubeUrlResolver = YouTubeUrlResolver(HttpClient.instance),
    private val shortsProbe: ShortsProbe = ShortsProbe(HttpClient.instance),
) {
    val channels: Flow<List<ChannelEntity>> = channelDao.observeAll()

    fun allVideos(hideShorts: Boolean): Flow<List<VideoEntity>> =
        videoDao.observeAll(if (hideShorts) 1 else 0)

    fun savedVideos(hideShorts: Boolean): Flow<List<VideoEntity>> =
        videoDao.observeSaved(if (hideShorts) 1 else 0)

    fun unwatchedVideos(hideShorts: Boolean): Flow<List<VideoEntity>> =
        videoDao.observeUnwatched(if (hideShorts) 1 else 0)

    fun videosForChannel(id: String, hideShorts: Boolean): Flow<List<VideoEntity>> =
        videoDao.observeByChannel(id, if (hideShorts) 1 else 0)

    fun search(q: String, hideShorts: Boolean): Flow<List<VideoEntity>> =
        videoDao.search(q, if (hideShorts) 1 else 0)

    fun unwatchedCount(channelId: String): Flow<Int> = videoDao.unwatchedCount(channelId)

    suspend fun getChannel(id: String): ChannelEntity? = withContext(Dispatchers.IO) {
        channelDao.getById(id)
    }

    suspend fun markAllWatched(channelId: String? = null): Int = withContext(Dispatchers.IO) {
        if (channelId == null) videoDao.markAllWatched()
        else videoDao.markAllWatchedForChannel(channelId)
    }

    /**
     * Add a channel by any user input (URL, @handle, channel id, RSS URL).
     * Resolves to a canonical Atom feed, parses it, persists channel + videos.
     * @return the resolved [ChannelEntity] or null on failure.
     */
    suspend fun addChannel(input: String): ChannelEntity? = withContext(Dispatchers.IO) {
        val feedUrl = resolver.resolveFeedUrl(input) ?: return@withContext null
        val parsed = fetchFeed(feedUrl) ?: return@withContext null
        channelDao.upsert(parsed.channel.copy(lastFetchedAt = System.currentTimeMillis()))
        insertWithShortsProbe(parsed.videos)
        parsed.channel
    }

    suspend fun refreshChannel(channel: ChannelEntity): Int = withContext(Dispatchers.IO) {
        val parsed = fetchFeed(channel.feedUrl) ?: return@withContext 0
        val newCount = insertWithShortsProbe(parsed.videos)
        channelDao.updateLastFetched(channel.id, System.currentTimeMillis())
        newCount
    }

    private suspend fun insertWithShortsProbe(videos: List<VideoEntity>): Int {
        if (videos.isEmpty()) return 0
        val shortsMap = shortsProbe.probeMany(videos.map { it.videoId })
        val tagged = videos.map { v -> v.copy(isShort = shortsMap[v.videoId] ?: false) }
        val results = videoDao.insertNew(tagged)
        return results.count { it != -1L }
    }

    suspend fun refreshAll(): Int = withContext(Dispatchers.IO) {
        var newVideos = 0
        for (ch in channelDao.getAllOnce()) {
            newVideos += refreshChannel(ch)
        }
        newVideos
    }

    suspend fun deleteChannel(id: String) = withContext(Dispatchers.IO) {
        channelDao.deleteById(id)
    }

    suspend fun setWatched(videoId: String, watched: Boolean) = withContext(Dispatchers.IO) {
        videoDao.setWatched(videoId, watched)
    }

    suspend fun setSaved(videoId: String, saved: Boolean) = withContext(Dispatchers.IO) {
        videoDao.setSaved(videoId, saved)
    }

    private fun fetchFeed(url: String) = try {
        val req = Request.Builder().url(url).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.byteStream()?.let { stream ->
                YouTubeFeedParser.parse(stream, url)
            }
        }
    } catch (t: Throwable) {
        null
    }
}
