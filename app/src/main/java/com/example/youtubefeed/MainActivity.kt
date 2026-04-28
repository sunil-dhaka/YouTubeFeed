package com.example.youtubefeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.youtubefeed.data.preferences.ThemeMode
import com.example.youtubefeed.ui.navigation.AppScaffold
import com.example.youtubefeed.ui.theme.YouTubeFeedTheme
import com.example.youtubefeed.worker.SyncScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule background sync at app launch using current preference
        val app = applicationContext as YouTubeFeedApp
        SyncScheduler.schedule(this, intervalMinutes = 60)

        setContent {
            val settings by app.settings.snapshot.collectAsState(initial = com.example.youtubefeed.data.preferences.SettingsSnapshot())
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings.themeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Dark -> true
                ThemeMode.Light -> false
            }
            YouTubeFeedTheme(darkTheme = dark) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppScaffold()
                }
            }
        }
    }
}
