package com.lafryhi.videofactory.ui.screens

import android.content.ContentResolver
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.ui.components.EmptyStatePanel
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AudioScreen(viewModel: ProjectViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val voiceDuration = state.voiceDurationMs
    val voiceName by rememberResolvedName(context.contentResolver, state.voiceUri?.toString())
    val musicName by rememberResolvedName(context.contentResolver, state.musicUri?.toString())
    val folderName by rememberResolvedName(context.contentResolver, state.outputFolderUri?.toString())

    val voicePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.setVoice(uri)
    }
    val musicPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.setMusic(uri)
    }
    val outputPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        viewModel.setOutputFolder(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.audio_title),
            subtitle = stringResource(R.string.audio_subtitle),
            trailing = { StatusChip(text = stringResource(R.string.audio_local_only)) },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatusChip(text = if (state.voiceUri != null) stringResource(R.string.audio_voice_ready) else stringResource(R.string.audio_voice_none))
                StatusChip(text = if (state.musicUri != null) stringResource(R.string.audio_music_ready) else stringResource(R.string.audio_music_none))
            }
        }

        AudioAssetCard(
            title = stringResource(R.string.audio_voice_title),
            description = stringResource(R.string.audio_voice_description),
            fileName = voiceName,
            durationLabel = voiceDuration?.let { formatDuration(it) },
            placeholder = stringResource(R.string.audio_voice_placeholder),
            actionLabel = stringResource(R.string.audio_voice_action),
            clearLabel = stringResource(R.string.storyboard_delete),
            onAction = { voicePicker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*")) },
            onClear = { viewModel.setVoice(null, null) },
        )

        AudioAssetCard(
            title = stringResource(R.string.audio_music_title),
            description = stringResource(R.string.audio_music_description),
            fileName = musicName,
            durationLabel = null,
            placeholder = stringResource(R.string.audio_music_placeholder),
            actionLabel = stringResource(R.string.audio_music_action),
            clearLabel = stringResource(R.string.storyboard_delete),
            onAction = { musicPicker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*")) },
            onClear = { viewModel.setMusic(null) },
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.audio_output_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.audio_output_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.outputFolderUri == null) {
                    EmptyStatePanel(
                        title = stringResource(R.string.audio_output_empty_title),
                        body = stringResource(R.string.audio_output_empty_body),
                    )
                } else {
                    InfoRow(label = stringResource(R.string.audio_folder), value = folderName ?: state.outputFolderUri.toString())
                }
                Button(onClick = { outputPicker.launch(null) }) {
                    Text(stringResource(R.string.audio_output_button))
                }
            }
        }

        Spacer(modifier = Modifier.height(1.dp))
    }
}

@Composable
private fun AudioAssetCard(
    title: String,
    description: String,
    fileName: String?,
    durationLabel: String?,
    placeholder: String,
    actionLabel: String,
    clearLabel: String,
    onAction: () -> Unit,
    onClear: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (fileName == null) {
                EmptyStatePanel(
                    title = placeholder,
                    body = stringResource(R.string.common_no_value),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(label = stringResource(R.string.audio_file_name), value = fileName)
                    if (durationLabel != null) {
                        InfoRow(label = stringResource(R.string.audio_duration), value = durationLabel)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
                TextButton(onClick = onClear, enabled = fileName != null) {
                    Text(clearLabel)
                }
            }
        }
    }
}

@Composable
private fun rememberResolvedName(
    contentResolver: ContentResolver,
    uriString: String?,
) = produceState<String?>(initialValue = null, key1 = uriString) {
    value = uriString?.let { raw ->
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = android.net.Uri.parse(raw)
                contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1 && cursor.moveToFirst()) {
                        cursor.getString(index)
                    } else {
                        uri.lastPathSegment ?: raw
                    }
                } ?: (uri.lastPathSegment ?: raw)
            }.getOrDefault(raw)
        }
    }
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
