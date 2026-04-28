package com.example.youtubefeed

import android.app.Application
import com.example.youtubefeed.data.db.AppDatabase
import com.example.youtubefeed.data.preferences.SettingsStore
import com.example.youtubefeed.domain.repository.FeedRepository

class YouTubeFeedApp : Application() {
    lateinit var repository: FeedRepository
        private set
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        val db = AppDatabase.get(this)
        repository = FeedRepository(db.channelDao(), db.videoDao())
        settings = SettingsStore(this)
    }

    companion object {
        @Volatile lateinit var instance: YouTubeFeedApp
            private set
    }
}
