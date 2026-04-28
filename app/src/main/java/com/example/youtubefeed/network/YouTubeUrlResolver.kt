package com.example.youtubefeed.network

import okhttp3.OkHttpClient
import okhttp3.Request

class YouTubeUrlResolver(private val client: OkHttpClient) {

    private val channelIdRegex = Regex("\"channelId\":\"(UC[\\w-]{20,})\"")
    private val externalIdRegex = Regex("\"externalId\":\"(UC[\\w-]{20,})\"")
    private val canonicalRegex = Regex("<link rel=\"canonical\" href=\"https://www\\.youtube\\.com/channel/(UC[\\w-]{20,})\"")
    private val ucPathRegex = Regex("youtube\\.com/channel/(UC[\\w-]{20,})")

    /**
     * Accepts: full RSS feed URL, channel URL, @handle, /c/, /user/, video URL, or bare channel id.
     * Returns the canonical Atom feed URL or null if it can't be resolved.
     */
    suspend fun resolveFeedUrl(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        // Already a feed URL
        if (trimmed.contains("/feeds/videos.xml")) return trimmed

        // Bare channel id
        if (trimmed.startsWith("UC") && trimmed.length in 22..30 && !trimmed.contains("/")) {
            return feedUrlFor(trimmed)
        }

        // /channel/UC... in URL
        ucPathRegex.find(trimmed)?.let { return feedUrlFor(it.groupValues[1]) }

        // Otherwise, fetch the page and extract the channel id
        val pageUrl = normalizeToYoutubeUrl(trimmed) ?: return null
        val html = fetch(pageUrl) ?: return null

        val channelId = canonicalRegex.find(html)?.groupValues?.get(1)
            ?: externalIdRegex.find(html)?.groupValues?.get(1)
            ?: channelIdRegex.find(html)?.groupValues?.get(1)
            ?: return null

        return feedUrlFor(channelId)
    }

    private fun feedUrlFor(channelId: String) =
        "https://www.youtube.com/feeds/videos.xml?channel_id=$channelId"

    private fun normalizeToYoutubeUrl(input: String): String? {
        if (input.startsWith("http://") || input.startsWith("https://")) return input
        if (input.startsWith("@")) return "https://www.youtube.com/$input"
        if (input.startsWith("youtube.com") || input.startsWith("www.youtube.com")) {
            return "https://$input"
        }
        // Treat anything else as a handle/name
        return "https://www.youtube.com/@${input.removePrefix("@")}"
    }

    private fun fetch(url: String): String? = try {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) Gecko/20100101 Firefox/120.0")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.string()
        }
    } catch (t: Throwable) {
        null
    }
}
