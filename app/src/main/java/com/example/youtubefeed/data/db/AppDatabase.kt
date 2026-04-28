package com.example.youtubefeed.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.youtubefeed.data.dao.ChannelDao
import com.example.youtubefeed.data.dao.VideoDao
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.data.entity.VideoEntity

@Database(
    entities = [ChannelEntity::class, VideoEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao
    abstract fun videoDao(): VideoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "youtubefeed.db",
            ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}
