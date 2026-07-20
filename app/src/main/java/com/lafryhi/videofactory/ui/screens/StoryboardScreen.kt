package com.lafryhi.videofactory.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import com.lafryhi.videofactory.data.ExportUiState
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.data.SceneItem
import com.lafryhi.videofactory.ui.components.EmptyStatePanel
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip

@Composable
fun StoryboardScreen(
    viewModel: ProjectViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val thumbnails by viewModel.thumbnails.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addImages(uris)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.storyboard_title),
            subtitle = stringResource(R.string.storyboard_subtitle),
            trailing = { StatusChip(text = stringResource(R.string.storyboard_scene_count, state.scenes.size)) },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.storyboard_add_images))
                }
                TextButton(onClick = { viewModel.resetProject() }) {
                    Text(stringResource(R.string.storyboard_new_project))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { onNavigate("preview") }) { Text(stringResource(R.string.storyboard_preview)) }
                TextButton(
                    onClick = { onNavigate("export") },
                    enabled = exportState !is ExportUiState.Preparing && exportState !is ExportUiState.Running && exportState !is ExportUiState.Copying,
                ) {
                    Text(stringResource(R.string.storyboard_export))
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.storyboard_summary_title),
            subtitle = stringResource(R.string.storyboard_summary_subtitle),
        ) {
            val activeScenes = state.scenes.count { it.enabled }
            val totalDuration = maxOf(viewModel.estimatedDurationMs() / 1000L, 1L)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SceneStat(stringResource(R.string.home_stat_images), "${state.scenes.size}", modifier = Modifier.weight(1f))
                SceneStat(stringResource(R.string.home_stat_active_scenes), "$activeScenes", modifier = Modifier.weight(1f))
                SceneStat(stringResource(R.string.home_stat_estimated_duration), "${totalDuration}s", modifier = Modifier.weight(1f))
                SceneStat(stringResource(R.string.storyboard_motion_types), "${state.scenes.map { it.motionType }.distinct().size}", modifier = Modifier.weight(1f))
            }
        }

        if (state.scenes.isEmpty()) {
            EmptyStatePanel(
                title = stringResource(R.string.storyboard_empty_title),
                body = stringResource(R.string.storyboard_empty_body),
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.scenes, key = { it.id }) { scene ->
                    SceneTimelineCard(
                        scene = scene,
                        thumbnail = thumbnails[scene.uri.toString()],
                        onMoveUp = { viewModel.moveScene(scene.id, -1) },
                        onMoveDown = { viewModel.moveScene(scene.id, 1) },
                        onDelete = { viewModel.removeScene(scene.id) },
                        onToggle = { viewModel.toggleScene(scene.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SceneTimelineCard(
    scene: SceneItem,
    thumbnail: Bitmap?,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            TimelineThumbnail(
                scene = scene,
                thumbnail = thumbnail,
                modifier = Modifier
                    .weight(0.28f)
                    .aspectRatio(1f),
            )

            Column(
                modifier = Modifier.weight(0.52f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.storyboard_scene_label, scene.order),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = scene.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "≡",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatusChip(text = stringResource(R.string.storyboard_scene_duration, (scene.durationMs / 1000L).coerceAtLeast(1L).toInt()))
                    StatusChip(text = stringResource(scene.motionType.labelRes))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatusChip(text = stringResource(R.string.storyboard_scene_single_image))
                    StatusChip(text = if (scene.enabled) stringResource(R.string.storyboard_scene_enabled) else stringResource(R.string.storyboard_scene_disabled))
                }
                InfoRow(label = stringResource(R.string.common_duration_value), value = formatDuration(scene.durationMs))
                InfoRow(label = stringResource(R.string.common_motion_value), value = stringResource(scene.motionType.labelRes))
            }

            Column(
                modifier = Modifier.weight(0.20f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Switch(checked = scene.enabled, onCheckedChange = { onToggle() })
                TextButton(onClick = onMoveUp, enabled = scene.order > 1) { Text("↑") }
                TextButton(onClick = onMoveDown) { Text("↓") }
                TextButton(onClick = onDelete) { Text(stringResource(R.string.storyboard_delete)) }
            }
        }
    }
}

@Composable
private fun TimelineThumbnail(
    scene: SceneItem,
    thumbnail: Bitmap?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    ) {
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail.asImageBitmap(),
                contentDescription = scene.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        ),
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.storyboard_scene_label, scene.order),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = scene.displayName.take(20),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SceneStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
