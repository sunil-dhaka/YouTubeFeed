package com.example.youtubefeed.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.ui.components.VideoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (VideoEntity) -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val filter by viewModel.filter.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val query by viewModel.query.collectAsState()
    val list by (if (query.isBlank()) viewModel.videos else viewModel.searchResults).collectAsState()

    var searchOpen by remember { mutableStateOf(false) }
    var confirmMarkAll by remember { mutableStateOf(false) }

    if (confirmMarkAll) {
        AlertDialog(
            onDismissRequest = { confirmMarkAll = false },
            title = { Text("Mark all videos as watched?") },
            text = { Text("This will mark every video in your feed as watched. You can still see them under All.") },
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
                title = {
                    if (searchOpen) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = viewModel::setQuery,
                            placeholder = { Text("Search videos") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        Text(
                            text = "YouTubeFeed",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(
                        onClick = {
                            searchOpen = !searchOpen
                            if (!searchOpen) viewModel.setQuery("")
                        },
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                    androidx.compose.material3.IconButton(onClick = { confirmMarkAll = true }) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all watched")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            FilterRow(
                selected = filter,
                onSelect = viewModel::setFilter,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )

            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (list.isEmpty()) {
                    EmptyState(filter = filter, modifier = Modifier.fillMaxSize())
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 0.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(list, key = { it.videoId }) { video ->
                            VideoCard(
                                video = video,
                                onClick = {
                                    viewModel.markWatched(video.videoId)
                                    onVideoClick(video)
                                },
                                onToggleSaved = { viewModel.toggleSaved(video) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    selected: HomeFilter,
    onSelect: (HomeFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HomeFilter.entries.forEach { f ->
            FilterChip(
                selected = selected == f,
                onClick = { onSelect(f) },
                label = { Text(f.label()) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun EmptyState(filter: HomeFilter, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                Icons.Outlined.VideoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(64.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = when (filter) {
                    HomeFilter.All -> "No videos yet"
                    HomeFilter.Unwatched -> "All caught up"
                    HomeFilter.Saved -> "Nothing saved"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = when (filter) {
                    HomeFilter.All -> "Add a YouTube channel from the Channels tab to see videos here."
                    HomeFilter.Unwatched -> "You've watched everything in your feed. Pull down to refresh."
                    HomeFilter.Saved -> "Tap the bookmark on a video to save it for later."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun HomeFilter.label() = when (this) {
    HomeFilter.All -> "All"
    HomeFilter.Unwatched -> "Unwatched"
    HomeFilter.Saved -> "Saved"
}
