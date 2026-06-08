package com.example.youtubefeed.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.data.preferences.SettingsStore
import com.example.youtubefeed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HomeFilter { All, Unwatched, Saved }

class HomeViewModel(
    private val repo: FeedRepository = YouTubeFeedApp.instance.repository,
    private val settings: SettingsStore = YouTubeFeedApp.instance.settings,
) : ViewModel() {

    private val _filter = MutableStateFlow(HomeFilter.All)
    val filter: StateFlow<HomeFilter> = _filter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    // False until the feed has emitted once, so the UI can show placeholders instead of flashing
    // the empty state on a cold start.
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    private val hideShorts = settings.snapshot.map { it.hideShorts }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val videos: StateFlow<List<VideoEntity>> = combine(_filter, hideShorts) { f, hs -> f to hs }
        .flatMapLatest { (f, hs) ->
            when (f) {
                HomeFilter.All -> repo.allVideos(hs)
                HomeFilter.Unwatched -> repo.unwatchedVideos(hs)
                HomeFilter.Saved -> repo.savedVideos(hs)
            }
        }
        .onEach { if (!_loaded.value) _loaded.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<VideoEntity>> = combine(_query, hideShorts) { q, hs -> q to hs }
        .flatMapLatest { (q, hs) -> if (q.isBlank()) repo.allVideos(hs) else repo.search(q, hs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(f: HomeFilter) { _filter.value = f }
    fun setQuery(q: String) { _query.value = q }

    fun toggleSaved(v: VideoEntity) {
        viewModelScope.launch { repo.setSaved(v.videoId, !v.saved) }
    }

    fun markWatched(videoId: String) {
        viewModelScope.launch {
            if (settings.snapshot.first().autoMarkWatched) repo.setWatched(videoId, true)
        }
    }

    fun markAllWatched() {
        viewModelScope.launch { repo.markAllWatched(null) }
    }

    fun refresh() {
        viewModelScope.launch {
            _refreshing.value = true
            try { repo.refreshAll() } finally { _refreshing.value = false }
        }
    }
}
