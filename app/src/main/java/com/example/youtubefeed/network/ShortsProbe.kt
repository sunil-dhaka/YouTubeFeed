package com.example.youtubefeed.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Detects whether a YouTube videoId is a Short by issuing a no-redirect HEAD request to
 * `https://www.youtube.com/shorts/{id}`:
 *   * `200` → it's a Short.
 *   * `303` (redirect to `/watch?v=...`) → it's a regular video.
 * Anything else (network error, 404 for deleted videos, etc.) → treat as not a Short.
 */
class ShortsProbe(client: OkHttpClient) {
    private val client = client.newBuilder().followRedirects(false).build()

    fun probe(videoId: String): Boolean = try {
        val req = Request.Builder()
            .url("https://www.youtube.com/shorts/$videoId")
            .head()
            .header(
                "User-Agent",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            )
            .build()
        client.newCall(req).execute().use { it.code == 200 }
    } catch (_: Throwable) {
        false
    }

    /** Probe many videoIds concurrently. */
    suspend fun probeMany(videoIds: List<String>): Map<String, Boolean> = coroutineScope {
        videoIds
            .map { id -> id to async(Dispatchers.IO) { probe(id) } }
            .associate { (id, deferred) -> id to deferred.await() }
    }
}
