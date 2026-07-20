package com.lafryhi.videofactory.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.ui.components.BrandMark
import com.lafryhi.videofactory.ui.components.MetricPill
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip
import kotlin.math.max

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun HomeScreen(
    viewModel: ProjectViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeScenes = state.scenes.count { it.enabled }
    val totalScenes = state.scenes.size
    val estimatedSeconds = max(1, (viewModel.estimatedDurationMs() / 1000L).toInt())
    val musicLabel = if (state.musicUri == null) {
        stringResource(R.string.home_status_music_none)
    } else {
        stringResource(R.string.home_status_music_ready)
    }
    val voiceLabel = if (state.voiceUri == null) {
        stringResource(R.string.home_status_voice_none)
    } else {
        stringResource(R.string.home_status_voice_ready)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroSection(
            modifier = Modifier.padding(top = 4.dp),
            onStartProject = { onNavigate("storyboard") },
            onOpenPreview = { onNavigate("preview") },
        )

        SectionCard(
            title = stringResource(R.string.home_snapshot_title),
            subtitle = stringResource(R.string.home_snapshot_subtitle),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricPill(value = "$totalScenes", label = stringResource(R.string.home_stat_images))
                MetricPill(value = "$activeScenes", label = stringResource(R.string.home_stat_active_scenes))
                MetricPill(value = "${estimatedSeconds}s", label = stringResource(R.string.home_stat_estimated_duration))
                MetricPill(value = stringResource(R.string.common_mp4), label = stringResource(R.string.home_stat_export_format))
            }
        }

        SectionCard(
            title = stringResource(R.string.home_state_title),
            subtitle = stringResource(R.string.home_state_subtitle),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatusChip(text = voiceLabel)
                StatusChip(text = musicLabel)
                StatusChip(text = stringResource(R.string.common_local_only))
                StatusChip(text = stringResource(R.string.common_mp4))
            }
        }

        SectionCard(
            title = stringResource(R.string.home_quick_actions_title),
            subtitle = stringResource(R.string.home_quick_actions_subtitle),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onNavigate("storyboard") }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.home_hero_primary))
                }
                OutlinedButton(onClick = { onNavigate("preview") }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.home_hero_secondary))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onNavigate("audio") }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.nav_audio))
                }
                OutlinedButton(onClick = { onNavigate("settings") }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.nav_settings))
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.home_last_project_title),
            subtitle = stringResource(R.string.home_last_project_subtitle),
        ) {
            val outputText = state.outputFolderUri?.toString() ?: stringResource(R.string.home_last_project_none)
            Text(
                text = outputText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 12.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.background.copy(alpha = 0.01f),
        ) {}
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun HeroSection(
    modifier: Modifier = Modifier,
    onStartProject: () -> Unit,
    onOpenPreview: () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val wide = maxWidth > 600.dp
        SectionCard(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.home_brand_tagline),
            modifier = Modifier.fillMaxWidth(),
            trailing = { StatusChip(text = stringResource(R.string.app_version)) },
        ) {
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandMark(modifier = Modifier.weight(0.24f))
                    Column(
                        modifier = Modifier.weight(0.76f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_brand_description),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = onStartProject, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_hero_primary))
                            }
                            OutlinedButton(onClick = onOpenPreview, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_hero_secondary))
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatusChip(text = stringResource(R.string.home_brand_image))
                            StatusChip(text = stringResource(R.string.home_brand_voice))
                            StatusChip(text = stringResource(R.string.home_brand_music))
                            StatusChip(text = stringResource(R.string.home_brand_export))
                            StatusChip(text = stringResource(R.string.home_brand_highlight))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                        BrandMark()
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_hero_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.home_hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Button(onClick = onStartProject, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.home_hero_primary))
                    }
                    OutlinedButton(onClick = onOpenPreview, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.home_hero_secondary))
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusChip(text = stringResource(R.string.home_brand_highlight))
                        StatusChip(text = stringResource(R.string.common_mp4))
                        StatusChip(text = stringResource(R.string.home_brand_aspects))
                    }
                }
            }
        }
    }
}
