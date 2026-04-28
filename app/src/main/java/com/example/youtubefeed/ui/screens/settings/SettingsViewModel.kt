package com.example.youtubefeed.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.data.preferences.SettingsSnapshot
import com.example.youtubefeed.data.preferences.SettingsStore
import com.example.youtubefeed.data.preferences.ThemeMode
import com.example.youtubefeed.worker.SyncScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settings: SettingsStore = YouTubeFeedApp.instance.settings,
) : ViewModel() {

    val snapshot: StateFlow<SettingsSnapshot> = settings.snapshot
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsSnapshot())

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settings.setTheme(mode) }
    }

    fun setSyncInterval(minutes: Int) {
        viewModelScope.launch {
            settings.setSyncInterval(minutes)
            SyncScheduler.schedule(YouTubeFeedApp.instance, minutes)
        }
    }

    fun setNotify(enabled: Boolean) {
        viewModelScope.launch { settings.setNotify(enabled) }
    }

    fun setAutoMarkWatched(enabled: Boolean) {
        viewModelScope.launch { settings.setAutoMarkWatched(enabled) }
    }

    fun setHideShorts(enabled: Boolean) {
        viewModelScope.launch { settings.setHideShorts(enabled) }
    }
}
