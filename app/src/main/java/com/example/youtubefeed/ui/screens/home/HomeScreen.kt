package com.example.youtubefeed.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.youtubefeed.data.entity.VideoEntity
import com.example.youtubefeed.ui.components.EmptyState
import com.example.youtubefeed.ui.components.VideoCard
import com.example.youtubefeed.ui.components.VideoCardSkeleton
import com.example.youtubefeed.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (VideoEntity) -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val filter by viewModel.filter.collectAsState()
    val refreshing by viewModel.refreshing.collectAsState()
    val query by viewModel.query.collectAsState()
    val loaded by viewModel.loaded.collectAsState()
    val list by (if (query.isBlank()) viewModel.videos else viewModel.searchResults).collectAsState()

    var searchOpen by remember { mutableStateOf(false) }
    var confirmMarkAll by remember { mutableStateOf(false) }
    val searchFocus = remember { FocusRequester() }

    LaunchedEffect(searchOpen) {
        if (searchOpen) searchFocus.requestFocus()
    }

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
                        TextField(
                            value = query,
                            onValueChange = viewModel::setQuery,
                            placeholder = {
                                Text(
                                    "Search your feed",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocus),
                        )
                    } else {
                        Text(
                            text = "YouTubeFeed",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                actions = {
                    if (searchOpen) {
                        IconButton(onClick = {
                            searchOpen = false
                            viewModel.setQuery("")
                        }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close search")
                        }
                    } else {
                        IconButton(onClick = { searchOpen = true }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
                        }
                        IconButton(onClick = { confirmMarkAll = true }) {
                            Icon(Icons.Outlined.DoneAll, contentDescription = "Mark all watched")
                        }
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
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.xs),
            )

            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    !loaded && query.isBlank() -> SkeletonFeed()
                    list.isEmpty() -> FeedEmptyState(
                        filter = filter,
                        query = query,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(vertical = Spacing.xs),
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
                                modifier = Modifier.animateItem(),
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
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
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
private fun SkeletonFeed() {
    Column(modifier = Modifier.fillMaxSize()) {
        repeat(4) { VideoCardSkeleton() }
    }
}

@Composable
private fun FeedEmptyState(filter: HomeFilter, query: String, modifier: Modifier = Modifier) {
    if (query.isNotBlank()) {
        EmptyState(
            icon = Icons.Outlined.SearchOff,
            title = "No matches",
            message = "Nothing in your feed matches “$query”.",
            modifier = modifier,
        )
        return
    }
    val (icon, title, message) = when (filter) {
        HomeFilter.All -> Triple<ImageVector, String, String>(
            Icons.Outlined.VideoLibrary,
            "No videos yet",
            "Add a channel from the Channels tab and new videos will gather here.",
        )
        HomeFilter.Unwatched -> Triple(
            Icons.Outlined.Inbox,
            "All caught up",
            "You've watched everything in your feed. Pull down to refresh.",
        )
        HomeFilter.Saved -> Triple(
            Icons.Outlined.BookmarkBorder,
            "Nothing saved",
            "Tap the bookmark on any video to keep it here for later.",
        )
    }
    EmptyState(icon = icon, title = title, message = message, modifier = modifier)
}

private fun HomeFilter.label() = when (this) {
    HomeFilter.All -> "All"
    HomeFilter.Unwatched -> "Unwatched"
    HomeFilter.Saved -> "Saved"
}
