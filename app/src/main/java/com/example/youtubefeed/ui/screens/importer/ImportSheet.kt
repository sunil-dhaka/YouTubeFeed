package com.example.youtubefeed.ui.screens.importer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportSheet(
    onDismiss: () -> Unit,
    viewModel: ImportViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.importFromUri(uri) }

    fun launchPicker() = picker.launch(arrayOf("*/*"))

    // A reopened sheet shouldn't show the previous run's summary.
    LaunchedEffect(Unit) {
        val s = viewModel.state.value
        if (s is ImportState.Done || s is ImportState.Error) viewModel.reset()
    }

    // Dismissing mid-import leaves the import running in the ViewModel; only clear terminal states.
    fun dismiss() {
        val s = viewModel.state.value
        if (s !is ImportState.Importing && s !is ImportState.Reading) viewModel.reset()
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = { dismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .fillMaxWidth(),
        ) {
            AnimatedContent(
                targetState = state.phase(),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "import-phase",
            ) { phase ->
                when (phase) {
                    Phase.IDLE -> IdleContent(onChoose = ::launchPicker)
                    Phase.READING -> ReadingContent()
                    Phase.IMPORTING -> ImportingContent(
                        state = state as? ImportState.Importing ?: ImportState.Importing(0, 0, 0, 0, 0),
                        onCancel = viewModel::cancel,
                    )
                    Phase.DONE -> DoneContent(
                        state = state as? ImportState.Done ?: ImportState.Done(0, 0, 0, 0),
                        onDone = { dismiss() },
                    )
                    Phase.ERROR -> ErrorContent(
                        message = (state as? ImportState.Error)?.message.orEmpty(),
                        onRetry = ::launchPicker,
                        onClose = { dismiss() },
                    )
                }
            }
        }
    }
}

private enum class Phase { IDLE, READING, IMPORTING, DONE, ERROR }

private fun ImportState.phase(): Phase = when (this) {
    ImportState.Idle -> Phase.IDLE
    ImportState.Reading -> Phase.READING
    is ImportState.Importing -> Phase.IMPORTING
    is ImportState.Done -> Phase.DONE
    is ImportState.Error -> Phase.ERROR
}

@Composable
private fun IdleContent(onChoose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.UploadFile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = "Import subscriptions",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Add all your channels at once from a YouTube subscriptions OPML file. " +
                "Channels you already follow are skipped automatically.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onChoose, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Choose OPML file")
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Export an .opml from your subscription manager or apps like NewPipe.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReadingContent() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        Spacer(Modifier.size(16.dp))
        Text(
            text = "Reading your subscriptions…",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ImportingContent(state: ImportState.Importing, onCancel: () -> Unit) {
    val fraction by animateFloatAsState(
        targetValue = if (state.total > 0) state.done.toFloat() / state.total else 0f,
        label = "import-progress",
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Importing subscriptions",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(8.dp),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${state.done} of ${state.total}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = buildString {
                    append("${state.added} added")
                    if (state.skipped > 0) append("  ·  ${state.skipped} skipped")
                    if (state.failed > 0) append("  ·  ${state.failed} failed")
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text("Cancel") }
        }
    }
}

@Composable
private fun DoneContent(state: ImportState.Done, onDone: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = if (state.cancelled) "Import stopped" else "Import complete",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(12.dp))
        SummaryLine(
            value = state.added,
            label = "new ${channelWord(state.added)} added",
            color = MaterialTheme.colorScheme.primary,
        )
        if (state.skipped > 0) {
            SummaryLine(
                value = state.skipped,
                label = "already in your library",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (state.failed > 0) {
            SummaryLine(
                value = state.failed,
                label = "couldn't be added",
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Done") }
    }
}

@Composable
private fun SummaryLine(value: Int, label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit, onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = "Couldn't import",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
        )
        Spacer(Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onClose) { Text("Close") }
            Spacer(Modifier.size(8.dp))
            Button(onClick = onRetry) { Text("Choose another file") }
        }
    }
}

private fun channelWord(n: Int) = if (n == 1) "channel" else "channels"
