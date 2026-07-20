package com.lafryhi.videofactory.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.SystemClock
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.ExportUiState
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.MetricPill
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun ExportScreen(viewModel: ProjectViewModel) {
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isBusy = exportState is ExportUiState.Preparing || exportState is ExportUiState.Running || exportState is ExportUiState.Copying
    val elapsedMs = rememberElapsedMs(isBusy)
    val progress = when (val state = exportState) {
        is ExportUiState.Running -> state.progressPercent?.coerceIn(0, 100)?.div(100f)
        is ExportUiState.Copying -> 0.95f
        is ExportUiState.Success, is ExportUiState.Failure, is ExportUiState.Idle, is ExportUiState.Preparing -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.export_title),
            subtitle = stringResource(R.string.export_message_ready_detail),
            trailing = { StatusChip(text = phaseLabel(context, exportState)) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    when (exportState) {
                        is ExportUiState.Idle,
                        is ExportUiState.Preparing,
                        is ExportUiState.Running,
                        is ExportUiState.Copying -> {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        is ExportUiState.Success -> {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        is ExportUiState.Failure -> {
                            Text(
                                text = "!",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                AnimatedContent(targetState = exportState, label = "export-status") { state ->
                    when (state) {
                        is ExportUiState.Idle -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.export_message_ready))
                                Text(
                                    text = stringResource(R.string.export_message_ready_detail),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        is ExportUiState.Preparing -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(state.message)
                                Text(
                                    text = phaseLabel(context, state),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        is ExportUiState.Running -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(state.message)
                                LinearProgressIndicator(
                                    progress = { (state.progressPercent ?: 0).coerceIn(0, 100) / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                InfoRow(label = stringResource(R.string.export_info_progress), value = "${state.progressPercent ?: 0}%")
                                InfoRow(label = stringResource(R.string.export_info_elapsed), value = formatElapsed(elapsedMs))
                            }
                        }

                        is ExportUiState.Copying -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(state.message)
                                LinearProgressIndicator(
                                    progress = { 0.95f },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                InfoRow(label = stringResource(R.string.export_info_phase), value = stringResource(R.string.export_message_copying))
                                InfoRow(label = stringResource(R.string.export_info_elapsed), value = formatElapsed(elapsedMs))
                            }
                        }

                        is ExportUiState.Success -> {
                            val preview by rememberVideoFrame(context, state.outputUri)
                            val sizeText by rememberFileSize(context, state.outputUri)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SuccessPoster(
                                    bitmap = preview,
                                    fileName = state.fileName,
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    MetricPill(value = formatDuration(state.durationMs), label = stringResource(R.string.export_info_duration))
                                    MetricPill(value = "${state.width}x${state.height}", label = stringResource(R.string.export_info_resolution))
                                    MetricPill(value = "${state.fps}", label = stringResource(R.string.export_info_fps))
                                    MetricPill(value = sizeText, label = stringResource(R.string.export_info_size))
                                }
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                state.warnings.forEach { warning ->
                                    Text(
                                        text = warning,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(onClick = { openVideo(context, state.outputUri) }, modifier = Modifier.weight(1f)) {
                                        Text(stringResource(R.string.export_open_video))
                                    }
                                    Button(onClick = { shareVideo(context, state.outputUri) }, modifier = Modifier.weight(1f)) {
                                        Text(stringResource(R.string.export_share_video))
                                    }
                                }
                                Button(onClick = { viewModel.resetProject() }, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(R.string.export_new_project))
                                }
                            }
                        }

                        is ExportUiState.Failure -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = state.message,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Button(onClick = { viewModel.startExport() }) {
                                    Text(stringResource(R.string.export_retry))
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.startExport() },
                        modifier = Modifier.weight(1f),
                        enabled = !isBusy,
                    ) {
                        Text(stringResource(R.string.export_generate))
                    }
                    TextButton(
                        onClick = { viewModel.cancelExport() },
                        enabled = isBusy,
                    ) {
                        Text(stringResource(R.string.export_cancel_short))
                    }
                }
            }
        }
    }
}

@Composable
private fun SuccessPoster(
    bitmap: Bitmap?,
    fileName: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = fileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.export_success_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
            Text(
                text = fileName,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun rememberElapsedMs(active: Boolean): Long {
    var elapsed by remember { mutableLongStateOf(0L) }
    var startedAt by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(active) {
        if (active) {
            if (startedAt == null) {
                startedAt = SystemClock.elapsedRealtime()
            }
            while (isActive) {
                val start = startedAt ?: SystemClock.elapsedRealtime()
                elapsed = SystemClock.elapsedRealtime() - start
                delay(1000)
            }
        } else {
            startedAt = null
            elapsed = 0L
        }
    }

    return elapsed
}

@Composable
private fun rememberVideoFrame(
    context: android.content.Context,
    uri: Uri,
) = produceState<Bitmap?>(initialValue = null, key1 = uri) {
    value = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            retriever.release()
            frame
        }.getOrNull()
    }
}

@Composable
private fun rememberFileSize(
    context: android.content.Context,
    uri: Uri,
) = produceState(initialValue = context.getString(R.string.common_no_value), key1 = uri) {
    value = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index != -1 && cursor.moveToFirst()) {
                    formatBytes(cursor.getLong(index))
                } else {
                    context.getString(R.string.common_no_value)
                }
            } ?: context.getString(R.string.common_no_value)
        }.getOrDefault(context.getString(R.string.common_no_value))
    }
}

private fun formatElapsed(elapsedMs: Long): String {
    val seconds = (elapsedMs / 1000L).coerceAtLeast(0L)
    val minutes = seconds / 60L
    val remainder = seconds % 60L
    return "%02d:%02d".format(minutes, remainder)
}

private fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1000L).coerceAtLeast(1L)
    val minutes = seconds / 60L
    val remainder = seconds % 60L
    return if (minutes > 0) {
        "%d:%02d".format(minutes, remainder)
    } else {
        "${remainder}s"
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) {
        String.format("%.1f MB", mb)
    } else {
        String.format("%.0f KB", kb.coerceAtLeast(1.0))
    }
}

private fun phaseLabel(context: android.content.Context, state: ExportUiState): String = when (state) {
    is ExportUiState.Idle -> context.getString(R.string.export_phase_ready)
    is ExportUiState.Preparing -> context.getString(R.string.export_phase_preparing)
    is ExportUiState.Running -> context.getString(R.string.export_phase_running)
    is ExportUiState.Copying -> context.getString(R.string.export_phase_copying)
    is ExportUiState.Success -> context.getString(R.string.export_phase_done)
    is ExportUiState.Failure -> context.getString(R.string.export_phase_failed)
}

private fun openVideo(context: android.content.Context, uri: Uri) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/mp4")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, context.getString(R.string.toast_open_video_error), Toast.LENGTH_SHORT).show()
    }
}

private fun shareVideo(context: android.content.Context, uri: Uri) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.export_share_video)))
    }.onFailure {
        Toast.makeText(context, context.getString(R.string.toast_share_video_error), Toast.LENGTH_SHORT).show()
    }
}
