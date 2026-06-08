package com.example.youtubefeed.opml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class OpmlParserTest {

    private fun parse(xml: String) =
        OpmlParser.parse(ByteArrayInputStream(xml.toByteArray()))

    @Test
    fun parsesFlatYouTubeSubscriptions() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <opml version="1.1">
              <body>
                <outline text="YouTube Subscriptions" title="YouTube Subscriptions">
                  <outline text="MKBHD" title="MKBHD" type="rss"
                    xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCBJycsmduvYEL83R_U4JriQ"/>
                  <outline text="Linus Tech Tips" title="Linus Tech Tips" type="rss"
                    xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCXuqSBlHAE6Xw-yeJA0Tunw"/>
                </outline>
              </body>
            </opml>
        """.trimIndent()

        val entries = parse(xml)

        assertEquals(2, entries.size)
        assertEquals("MKBHD", entries[0].title)
        assertEquals("UCBJycsmduvYEL83R_U4JriQ", entries[0].channelId)
        assertEquals(
            "https://www.youtube.com/feeds/videos.xml?channel_id=UCBJycsmduvYEL83R_U4JriQ",
            entries[0].feedUrl,
        )
        assertEquals("UCXuqSBlHAE6Xw-yeJA0Tunw", entries[1].channelId)
    }

    @Test
    fun walksNestedCategoryFolders() {
        val xml = """
            <opml version="2.0"><body>
              <outline title="Tech">
                <outline title="A" xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCAAAAAAAAAAAAAAAAAAAAA1"/>
              </outline>
              <outline title="Music">
                <outline title="B" xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCBBBBBBBBBBBBBBBBBBBBB2"/>
              </outline>
            </body></opml>
        """.trimIndent()

        val entries = parse(xml)

        assertEquals(2, entries.size)
        assertEquals(setOf("A", "B"), entries.map { it.title }.toSet())
    }

    @Test
    fun dropsDuplicatesAndNonYouTubeFeeds() {
        val xml = """
            <opml><body>
              <outline title="A" xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCAAAAAAAAAAAAAAAAAAAAA1"/>
              <outline title="A again" xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCAAAAAAAAAAAAAAAAAAAAA1"/>
              <outline title="A blog" type="rss" xmlUrl="https://example.com/rss.xml"/>
            </body></opml>
        """.trimIndent()

        val entries = parse(xml)

        assertEquals(1, entries.size)
        assertEquals("A", entries[0].title)
    }

    @Test
    fun fallsBackToTextThenChannelUrlAndSkipsBareOutlines() {
        val xml = """
            <opml><body>
              <outline text="Only Text Attr"
                xmlUrl="https://www.youtube.com/feeds/videos.xml?channel_id=UCCCCCCCCCCCCCCCCCCCCCC3"/>
              <outline title="By Channel Page" htmlUrl="https://www.youtube.com/@somehandle"/>
              <outline title="A category with no url"/>
            </body></opml>
        """.trimIndent()

        val entries = parse(xml)

        assertEquals(2, entries.size)
        assertEquals("Only Text Attr", entries[0].title)
        assertEquals("UCCCCCCCCCCCCCCCCCCCCCC3", entries[0].channelId)
        // htmlUrl channel page has no channel_id to read off the URL
        assertEquals("https://www.youtube.com/@somehandle", entries[1].feedUrl)
        assertNull(entries[1].channelId)
    }

    @Test
    fun handlesCaseInsensitiveXmlUrlAttribute() {
        val xml = """
            <opml><body>
              <outline title="Cased" XMLURL="https://www.youtube.com/feeds/videos.xml?channel_id=UCDDDDDDDDDDDDDDDDDDDDD4"/>
            </body></opml>
        """.trimIndent()

        val entries = parse(xml)

        assertEquals(1, entries.size)
        assertTrue(entries[0].feedUrl.contains("UCDDDDDDDDDDDDDDDDDDDDD4"))
    }
}
