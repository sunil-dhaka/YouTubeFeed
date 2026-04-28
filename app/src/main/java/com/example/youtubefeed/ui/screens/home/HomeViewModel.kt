package com.example.youtubefeed.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HomeFilter { All, Unwatched, Saved }

class HomeViewModel(
    private val repo: FeedRepository = YouTubeFeedApp.instance.repository,
) : ViewModel() {

    private val _filter = MutableStateFlow(HomeFilter.All)
    val filter: StateFlow<HomeFilter> = _filter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val videos: StateFlow<List<VideoEntity>> = _filter
        .flatMapLatest { f ->
            when (f) {
                HomeFilter.All -> repo.allVideos
                HomeFilter.Unwatched -> repo.unwatchedVideos
                HomeFilter.Saved -> repo.savedVideos
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<VideoEntity>> = _query
        .flatMapLatest { q -> if (q.isBlank()) repo.allVideos else repo.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(f: HomeFilter) { _filter.value = f }
    fun setQuery(q: String) { _query.value = q }

    fun toggleSaved(v: VideoEntity) {
        viewModelScope.launch { repo.setSaved(v.videoId, !v.saved) }
    }

    fun markWatched(videoId: String) {
        viewModelScope.launch { repo.setWatched(videoId, true) }
    }

    fun refresh() {
        viewModelScope.launch {
            _refreshing.value = true
            try { repo.refreshAll() } finally { _refreshing.value = false }
        }
    }
}
