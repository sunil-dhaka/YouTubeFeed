package com.example.youtubefeed.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val feedUrl: String,
    val avatarUrl: String? = null,
    val addedAt: Long = System.currentTimeMillis(),
    val lastFetchedAt: Long = 0L,
)
