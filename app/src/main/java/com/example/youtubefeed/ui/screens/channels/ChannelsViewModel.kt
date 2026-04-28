package com.example.youtubefeed.ui.screens.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.data.entity.ChannelEntity
import com.example.youtubefeed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AddState {
    data object Idle : AddState
    data object Loading : AddState
    data class Success(val channel: ChannelEntity) : AddState
    data class Error(val message: String) : AddState
}

class ChannelsViewModel(
    private val repo: FeedRepository = YouTubeFeedApp.instance.repository,
) : ViewModel() {
    val channels: StateFlow<List<ChannelEntity>> = repo.channels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _addState = MutableStateFlow<AddState>(AddState.Idle)
    val addState: StateFlow<AddState> = _addState.asStateFlow()

    fun addChannel(input: String) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _addState.value = AddState.Loading
            val ch = repo.addChannel(input)
            _addState.value = if (ch != null) AddState.Success(ch)
            else AddState.Error("Couldn't resolve a YouTube channel from that input.")
        }
    }

    fun resetAddState() { _addState.value = AddState.Idle }

    fun delete(id: String) {
        viewModelScope.launch { repo.deleteChannel(id) }
    }
}
