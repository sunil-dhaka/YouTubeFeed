package com.example.youtubefeed.ui.screens.channeldetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.data.preferences.SettingsStore
import com.example.youtubefeed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChannelDetailViewModel(
    val channelId: String,
    private val repo: FeedRepository = YouTubeFeedApp.instance.repository,
    private val settings: SettingsStore = YouTubeFeedApp.instance.settings,
) : ViewModel() {

    private val _channel = MutableStateFlow<ChannelEntity?>(null)
    val channel: StateFlow<ChannelEntity?> = _channel.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val hideShorts = settings.snapshot.map { it.hideShorts }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val videos: StateFlow<List<VideoEntity>> = hideShorts
        .flatMapLatest { hs -> repo.videosForChannel(channelId, hs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val unwatchedCount: StateFlow<Int> = repo.unwatchedCount(channelId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    init {
        viewModelScope.launch { _channel.value = repo.getChannel(channelId) }
    }

    fun toggleSaved(v: VideoEntity) {
        viewModelScope.launch { repo.setSaved(v.videoId, !v.saved) }
    }

    fun markWatched(videoId: String) {
        viewModelScope.launch {
            if (settings.snapshot.first().autoMarkWatched) repo.setWatched(videoId, true)
        }
    }

    fun markAllWatched() {
        viewModelScope.launch { repo.markAllWatched(channelId) }
    }

    fun refresh() {
        viewModelScope.launch {
            val ch = _channel.value ?: return@launch
            _refreshing.value = true
            try { repo.refreshChannel(ch) } finally { _refreshing.value = false }
        }
    }
}
