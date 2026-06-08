package com.example.youtubefeed.opml

import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.io.InputStream
import javax.xml.parsers.SAXParserFactory

/** A single subscription parsed out of an OPML file. */
data class OpmlEntry(
    val title: String,
    /** The feed (xmlUrl) or channel (htmlUrl) reference handed straight to the resolver. */
    val feedUrl: String,
    /** The "UC..." channel id when it can be read off the feed URL, for cheap dedup. */
    val channelId: String?,
)

/**
 * Parses a YouTube-subscriptions OPML export into a flat, de-duplicated list of channels.
 *
 * Deliberately lenient: walks every `<outline>` (categories nest arbitrarily), accepts an entry
 * whenever it carries an `xmlUrl` (preferred) or a YouTube `htmlUrl`, and keeps only references
 * that point at YouTube. Uses SAX rather than [android.util.Xml] so the logic is testable on a
 * plain JVM.
 */
object OpmlParser {

    private val channelIdRegex = Regex("channel_id=(UC[\\w-]+)")

    fun parse(input: InputStream): List<OpmlEntry> {
        // Keyed by feedUrl to drop duplicates while preserving the file's order.
        val entries = LinkedHashMap<String, OpmlEntry>()

        val handler = object : DefaultHandler() {
            override fun startElement(
                uri: String?,
                localName: String?,
                qName: String?,
                attributes: Attributes,
            ) {
                val tag = localName?.takeIf { it.isNotEmpty() } ?: qName.orEmpty()
                if (!tag.equals("outline", ignoreCase = true)) return

                val xmlUrl = attributes.valueCi("xmlUrl")?.trim()?.takeIf { it.isNotEmpty() }
                val htmlUrl = attributes.valueCi("htmlUrl")?.trim()?.takeIf { it.isNotEmpty() }
                val feedRef = xmlUrl?.takeIf { isYouTubeRef(it) }
                    ?: htmlUrl?.takeIf { isYouTubeRef(it) }
                    ?: return

                val title = (attributes.valueCi("title") ?: attributes.valueCi("text"))
                    ?.trim()?.takeIf { it.isNotEmpty() } ?: "Unknown channel"
                val channelId = channelIdRegex.find(feedRef)?.groupValues?.get(1)

                entries.putIfAbsent(feedRef, OpmlEntry(title, feedRef, channelId))
            }
        }

        SAXParserFactory.newInstance()
            .apply { isNamespaceAware = false }
            .newSAXParser()
            .parse(input, handler)

        return entries.values.toList()
    }

    private fun isYouTubeRef(url: String): Boolean {
        val u = url.lowercase()
        return "youtube.com" in u || "youtu.be" in u
    }

    /** Case-insensitive attribute lookup — OPML in the wild varies the casing of `xmlUrl`. */
    private fun Attributes.valueCi(name: String): String? {
        getValue(name)?.let { return it }
        for (i in 0 until length) {
            if (getQName(i).equals(name, ignoreCase = true) ||
                getLocalName(i).equals(name, ignoreCase = true)
            ) {
                return getValue(i)
            }
        }
        return null
    }
}
