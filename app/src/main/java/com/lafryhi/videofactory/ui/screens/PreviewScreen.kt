package com.lafryhi.videofactory.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.AspectRatioPreset
import com.lafryhi.videofactory.data.ExportUiState
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.data.VideoSettings
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.MetricPill
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun PreviewScreen(viewModel: ProjectViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val thumbnails by viewModel.thumbnails.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.preview_title),
            subtitle = stringResource(R.string.preview_subtitle),
            trailing = {
                StatusChip(text = state.previewHint.ifBlank { stringResource(R.string.preview_status_ready) })
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(previewAspectRatio(state.videoSettings))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                            ),
                        ),
                    )
                    .padding(18.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.preview_section_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.preview_label_scenes, state.scenes.count { it.enabled }),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricPill(value = "${state.scenes.size}", label = stringResource(R.string.preview_label_images))
                            MetricPill(value = "${state.voiceDurationMs?.div(1000L) ?: 0}s", label = stringResource(R.string.preview_label_audio))
                            MetricPill(value = stringResource(state.videoSettings.fillMode.labelRes), label = stringResource(R.string.preview_label_fill))
                        }
                        InfoRow(
                            label = stringResource(R.string.preview_surface_note_title),
                            value = stringResource(R.string.preview_label_description),
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.startExport() },
                    modifier = Modifier.weight(1f),
                    enabled = exportState !is ExportUiState.Preparing && exportState !is ExportUiState.Running && exportState !is ExportUiState.Copying,
                ) {
                    Text(stringResource(R.string.preview_button_generate))
                }
                TextButton(
                    onClick = { viewModel.cancelExport() },
                    enabled = exportState is ExportUiState.Preparing || exportState is ExportUiState.Running || exportState is ExportUiState.Copying,
                ) {
                    Text(stringResource(R.string.preview_button_cancel_export))
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.preview_section_title),
            subtitle = stringResource(R.string.preview_section_subtitle),
        ) {
            if (state.scenes.isEmpty()) {
                Text(
                    text = stringResource(R.string.preview_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.scenes, key = { it.id }) { scene ->
                        PreviewSceneCard(
                            sceneTitle = scene.displayName,
                            order = scene.order,
                            enabled = scene.enabled,
                            motion = stringResource(scene.motionType.labelRes),
                            duration = scene.durationMs,
                            thumbnail = thumbnails[scene.uri.toString()],
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSceneCard(
    sceneTitle: String,
    order: Int,
    enabled: Boolean,
    motion: String,
    duration: Long,
    thumbnail: Bitmap?,
) {
    Card(
        modifier = Modifier
            .heightIn(min = 180.dp)
            .fillMaxWidth(0.42f),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = sceneTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(text = stringResource(R.string.preview_scene_label, order))
                }
            }
            Text(
                text = sceneTitle,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
            Text(
                text = if (enabled) stringResource(R.string.preview_scene_enabled) else stringResource(R.string.preview_scene_disabled),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            InfoRow(label = stringResource(R.string.preview_scene_motion), value = motion)
            InfoRow(label = stringResource(R.string.preview_scene_duration), value = "${(duration / 1000L).coerceAtLeast(1L)}s")
        }
    }
}

private fun previewAspectRatio(settings: VideoSettings): Float = when (settings.aspectRatio) {
    AspectRatioPreset.VERTICAL_9_16 -> 9f / 16f
    AspectRatioPreset.LANDSCAPE_16_9 -> 16f / 9f
    AspectRatioPreset.SQUARE_1_1 -> 1f
    AspectRatioPreset.PORTRAIT_4_5 -> 4f / 5f
}
