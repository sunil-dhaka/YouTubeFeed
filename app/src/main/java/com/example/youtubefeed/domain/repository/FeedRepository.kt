package com.example.youtubefeed.domain.repository

import com.example.youtubefeed.data.dao.ChannelDao
import com.example.youtubefeed.data.dao.VideoDao
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.network.HttpClient
import com.example.youtubefeed.network.ShortsProbe
import com.example.youtubefeed.network.YouTubeFeedParser
import com.example.youtubefeed.network.YouTubeUrlResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class FeedRepository(
    private val channelDao: ChannelDao,
    private val videoDao: VideoDao,
    private val client: OkHttpClient = HttpClient.instance,
    private val resolver: YouTubeUrlResolver = YouTubeUrlResolver(HttpClient.instance),
    private val shortsProbe: ShortsProbe = ShortsProbe(HttpClient.instance),
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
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

    suspend fun existingChannels(): List<ChannelEntity> = withContext(Dispatchers.IO) {
        channelDao.getAllOnce()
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
        insertVideos(parsed.videos)
        parsed.channel
    }

    suspend fun refreshChannel(channel: ChannelEntity): Int = withContext(Dispatchers.IO) {
        val parsed = fetchFeed(channel.feedUrl) ?: return@withContext 0
        val newCount = insertVideos(parsed.videos)
        channelDao.updateLastFetched(channel.id, System.currentTimeMillis())
        newCount
    }

    /**
     * Persists new videos immediately, then tags Shorts in the background. Probing Shorts is a
     * network HEAD per video, so doing it inline would stall every add/refresh — and a bulk OPML
     * import worst of all. Videos surface right away; [VideoEntity.isShort] defaults to false and
     * is corrected a moment later, so with "Hide Shorts" on a Short may flash briefly before hiding.
     */
    private suspend fun insertVideos(videos: List<VideoEntity>): Int {
        if (videos.isEmpty()) return 0
        val results = videoDao.insertNew(videos)
        val newIds = videos.zip(results).filter { it.second != -1L }.map { it.first.videoId }
        if (newIds.isNotEmpty()) backgroundScope.launch { tagShorts(newIds) }
        return newIds.size
    }

    private suspend fun tagShorts(videoIds: List<String>) {
        runCatching {
            shortsProbe.probeMany(videoIds).forEach { (id, isShort) ->
                if (isShort) videoDao.setIsShort(id, true)
            }
        }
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
