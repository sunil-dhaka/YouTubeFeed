package com.example.youtubefeed.ui.screens.importer

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.youtubefeed.YouTubeFeedApp
import com.example.youtubefeed.domain.repository.FeedRepository
import com.example.youtubefeed.opml.OpmlEntry
import com.example.youtubefeed.opml.OpmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

sealed interface ImportState {
    data object Idle : ImportState
    data object Reading : ImportState
    data class Importing(
        val done: Int,
        val total: Int,
        val added: Int,
        val skipped: Int,
        val failed: Int,
    ) : ImportState

    data class Done(
        val added: Int,
        val skipped: Int,
        val failed: Int,
        val total: Int,
        val cancelled: Boolean = false,
    ) : ImportState

    data class Error(val message: String) : ImportState
}

class ImportViewModel(
    private val repo: FeedRepository = YouTubeFeedApp.instance.repository,
) : ViewModel() {

    private val _state = MutableStateFlow<ImportState>(ImportState.Idle)
    val state: StateFlow<ImportState> = _state.asStateFlow()

    private var job: Job? = null

    fun importFromUri(uri: Uri) {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            _state.value = ImportState.Reading
            val entries = withContext(Dispatchers.IO) {
                runCatching {
                    YouTubeFeedApp.instance.contentResolver
                        .openInputStream(uri)
                        ?.use { OpmlParser.parse(it) }
                }.getOrNull()
            }
            when {
                entries == null ->
                    _state.value = ImportState.Error(
                        "Couldn't read that file. Make sure it's a valid OPML export.",
                    )
                entries.isEmpty() ->
                    _state.value = ImportState.Error("No YouTube channels found in that file.")
                else -> runImport(entries)
            }
        }
    }

    private suspend fun runImport(entries: List<OpmlEntry>) {
        val total = entries.size

        // Snapshot the library once so already-subscribed channels are skipped without a network
        // call. Match on the canonical feed URL (the OPML xmlUrl is identical to the stored
        // feedUrl); also keep a UC-normalized id set, since YouTube reports yt:channelId without
        // the "UC" prefix that the OPML channel_id carries.
        val existing = repo.existingChannels()
        val knownFeedUrls = existing.mapTo(HashSet()) { it.feedUrl }
        val knownIds = existing.mapTo(HashSet()) { it.id.removePrefix("UC") }

        val mutex = Mutex()
        var added = 0
        var skipped = 0
        var failed = 0
        var done = 0
        _state.value = ImportState.Importing(0, total, 0, 0, 0)

        suspend fun record(outcome: Outcome) = mutex.withLock {
            when (outcome) {
                Outcome.ADDED -> added++
                Outcome.SKIPPED -> skipped++
                Outcome.FAILED -> failed++
            }
            done++
            _state.value = ImportState.Importing(done, total, added, skipped, failed)
        }

        // Modest concurrency keeps the import quick without hammering YouTube into rate limits.
        val gate = Semaphore(MAX_CONCURRENCY)
        coroutineScope {
            entries.map { entry ->
                async {
                    gate.withPermit { record(importOne(entry, knownFeedUrls, knownIds)) }
                }
            }.awaitAll()
        }

        _state.value = ImportState.Done(added, skipped, failed, total)
    }

    private suspend fun importOne(
        entry: OpmlEntry,
        knownFeedUrls: Set<String>,
        knownIds: Set<String>,
    ): Outcome = try {
        val alreadySubscribed = entry.feedUrl in knownFeedUrls ||
            entry.channelId?.removePrefix("UC")?.let { it in knownIds } == true
        when {
            alreadySubscribed -> Outcome.SKIPPED
            repo.addChannel(entry.feedUrl) != null -> Outcome.ADDED
            else -> Outcome.FAILED
        }
    } catch (t: Throwable) {
        Outcome.FAILED
    }

    fun cancel() {
        job?.cancel()
        _state.value = when (val s = _state.value) {
            is ImportState.Importing ->
                ImportState.Done(s.added, s.skipped, s.failed, s.total, cancelled = true)
            else -> ImportState.Idle
        }
    }

    fun reset() {
        job?.cancel()
        _state.value = ImportState.Idle
    }

    private enum class Outcome { ADDED, SKIPPED, FAILED }

    private companion object {
        const val MAX_CONCURRENCY = 4
    }
}
