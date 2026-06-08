package com.example.youtubefeed.ui.screens.channeldetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.ui.components.EmptyState
import com.example.youtubefeed.ui.components.VideoCard
import com.example.youtubefeed.ui.theme.Spacing

@Suppress("UNCHECKED_CAST")
private class ChannelDetailVMFactory(private val channelId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        ChannelDetailViewModel(channelId) as T
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelDetailScreen(
    channelId: String,
    onBack: () -> Unit,
    onVideoClick: (VideoEntity) -> Unit,
    viewModel: ChannelDetailViewModel = viewModel(
        factory = ChannelDetailVMFactory(channelId),
        key = "channel-$channelId",
    ),
) {
    val channel by viewModel.channel.collectAsState()
    val videos by viewModel.videos.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val unwatched by viewModel.unwatchedCount.collectAsState()

    var confirmMarkAll by remember { mutableStateOf(false) }

    if (confirmMarkAll) {
        AlertDialog(
            onDismissRequest = { confirmMarkAll = false },
            title = { Text("Mark all videos as watched?") },
            text = {
                Text(
                    "This will mark all ${unwatched} unwatched video(s) from " +
                        "${channel?.title ?: "this channel"} as watched."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.markAllWatched()
                    confirmMarkAll = false
                }) { Text("Mark all watched") }
            },
            dismissButton = {
                TextButton(onClick = { confirmMarkAll = false }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = channel?.title ?: "Channel",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (unwatched > 0) {
                            Text(
                                text = "$unwatched unwatched",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        enabled = unwatched > 0,
                        onClick = { confirmMarkAll = true },
                    ) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all watched")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            if (videos.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.VideoLibrary,
                    title = "No videos yet",
                    message = "Pull down to refresh and fetch this channel's latest uploads.",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = Spacing.xs),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(videos, key = { it.videoId }) { video ->
                        VideoCard(
                            video = video,
                            onClick = {
                                viewModel.markWatched(video.videoId)
                                onVideoClick(video)
                            },
                            onToggleSaved = { viewModel.toggleSaved(video) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}
