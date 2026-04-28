package com.example.youtubefeed.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "videos",
    foreignKeys = [
        ForeignKey(
            entity = ChannelEntity::class,
            parentColumns = ["id"],
            childColumns = ["channelId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("channelId"), Index("publishedAt")],
)
data class VideoEntity(
    @PrimaryKey val videoId: String,
    val channelId: String,
    val channelTitle: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val publishedAt: Long,
    val description: String? = null,
    val watched: Boolean = false,
    val saved: Boolean = false,
    val isShort: Boolean = false,
)
