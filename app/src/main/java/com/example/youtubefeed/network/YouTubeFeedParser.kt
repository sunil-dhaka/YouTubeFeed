package com.example.youtubefeed.network

import android.util.Xml
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.data.entity.VideoEntity
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class ParsedFeed(
    val channel: ChannelEntity,
    val videos: List<VideoEntity>,
)

object YouTubeFeedParser {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private val isoFallback = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun parse(input: InputStream, feedUrl: String): ParsedFeed {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, null)
        }

        var channelId: String? = null
        var channelTitle: String? = null
        var channelAuthor: String? = null
        var inEntry = false

        // current entry fields
        var entryVideoId: String? = null
        var entryTitle: String? = null
        var entryAuthor: String? = null
        var entryThumb: String? = null
        var entryPublished: Long = 0L
        var entryDescription: String? = null
        var entryAuthorContext = false

        val videos = mutableListOf<VideoEntity>()

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val name = parser.name
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (!inEntry) {
                        when (name) {
                            "yt:channelId" -> channelId = parser.nextText().trim()
                            "title" -> if (channelTitle == null) channelTitle = parser.nextText().trim()
                            "author" -> entryAuthorContext = true
                            "name" -> if (entryAuthorContext && channelAuthor == null) {
                                channelAuthor = parser.nextText().trim()
                            }
                            "entry" -> {
                                inEntry = true
                                entryVideoId = null
                                entryTitle = null
                                entryAuthor = null
                                entryThumb = null
                                entryPublished = 0L
                                entryDescription = null
                            }
                        }
                    } else {
                        when (name) {
                            "yt:videoId" -> entryVideoId = parser.nextText().trim()
                            "title" -> entryTitle = parser.nextText().trim()
                            "name" -> if (entryAuthorContext) entryAuthor = parser.nextText().trim()
                            "author" -> entryAuthorContext = true
                            "media:thumbnail" -> entryThumb = parser.getAttributeValue(null, "url")
                            "media:description" -> entryDescription = parser.nextText().trim()
                            "published" -> entryPublished = parseDate(parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    when (name) {
                        "author" -> entryAuthorContext = false
                        "entry" -> {
                            val vid = entryVideoId
                            val title = entryTitle
                            val thumb = entryThumb ?: vid?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }
                            if (inEntry && vid != null && title != null && channelId != null) {
                                videos += VideoEntity(
                                    videoId = vid,
                                    channelId = channelId!!,
                                    channelTitle = channelTitle ?: "",
                                    title = title,
                                    author = entryAuthor ?: channelAuthor ?: "",
                                    thumbnailUrl = thumb ?: "",
                                    publishedAt = entryPublished,
                                    description = entryDescription,
                                )
                            }
                            inEntry = false
                        }
                    }
                }
            }
            event = parser.next()
        }

        val cid = channelId ?: error("Feed missing yt:channelId — not a YouTube channel feed")
        val channel = ChannelEntity(
            id = cid,
            title = channelTitle ?: channelAuthor ?: "Unknown",
            author = channelAuthor ?: channelTitle ?: "Unknown",
            feedUrl = feedUrl,
            avatarUrl = null,
        )
        return ParsedFeed(channel, videos)
    }

    private fun parseDate(raw: String): Long {
        val s = raw.trim()
        return runCatching { isoFormat.parse(s)!!.time }
            .recoverCatching { isoFallback.parse(s)!!.time }
            .getOrDefault(System.currentTimeMillis())
    }
}
