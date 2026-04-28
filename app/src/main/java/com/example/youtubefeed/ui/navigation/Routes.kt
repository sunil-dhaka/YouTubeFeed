package com.example.youtubefeed.ui.navigation

object Routes {
    const val Home = "home"
    const val Channels = "channels"
    const val Settings = "settings"
    const val Player = "player/{videoId}/{title}/{author}"
    const val ChannelDetail = "channels/{channelId}"

    fun player(videoId: String, title: String, author: String): String {
        val safeTitle = java.net.URLEncoder.encode(title, "UTF-8")
        val safeAuthor = java.net.URLEncoder.encode(author, "UTF-8")
        return "player/$videoId/$safeTitle/$safeAuthor"
    }

    fun channelDetail(id: String) = "channels/$id"
}
