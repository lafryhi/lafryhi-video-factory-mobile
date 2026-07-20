package com.lafryhi.videofactory.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.AspectRatioPreset
import com.lafryhi.videofactory.data.FillMode
import com.lafryhi.videofactory.data.MotionIntensity
import com.lafryhi.videofactory.data.ProjectViewModel
import com.lafryhi.videofactory.data.VideoResolutionPreset
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.MetricPill
import com.lafryhi.videofactory.ui.components.SectionCard

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
fun SettingsScreen(viewModel: ProjectViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.videoSettings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill(value = stringResource(settings.aspectRatio.labelRes), label = stringResource(R.string.settings_label_ratio))
                MetricPill(value = stringResource(settings.resolution.labelRes), label = stringResource(R.string.settings_label_resolution))
                MetricPill(value = "${settings.fps}", label = stringResource(R.string.settings_label_fps))
                MetricPill(value = stringResource(settings.fillMode.shortLabelRes), label = stringResource(R.string.settings_label_fill))
            }
        }

        ChoiceCard(
            title = stringResource(R.string.settings_aspect_title),
            subtitle = stringResource(R.string.settings_aspect_subtitle),
        ) {
            ChoiceRow(
                selected = settings.aspectRatio,
                options = AspectRatioPreset.entries,
                labelFor = { stringResource(it.shortLabelRes) },
                onSelected = viewModel::setAspectRatio,
            )
        }

        ChoiceCard(
            title = stringResource(R.string.settings_resolution_title),
            subtitle = stringResource(R.string.settings_resolution_subtitle),
        ) {
            ChoiceRow(
                selected = settings.resolution,
                options = VideoResolutionPreset.entries,
                labelFor = { stringResource(it.labelRes) },
                onSelected = viewModel::setResolution,
            )
        }

        ChoiceCard(
            title = stringResource(R.string.settings_fill_title),
            subtitle = stringResource(R.string.settings_fill_subtitle),
        ) {
            ChoiceRow(
                selected = settings.fillMode,
                options = FillMode.entries,
                labelFor = { stringResource(it.shortLabelRes) },
                onSelected = viewModel::setFillMode,
            )
        }

        ChoiceCard(
            title = stringResource(R.string.settings_motion_title),
            subtitle = stringResource(R.string.settings_motion_subtitle),
        ) {
            ChoiceRow(
                selected = settings.motionIntensity,
                options = MotionIntensity.entries,
                labelFor = { stringResource(it.labelRes) },
                onSelected = viewModel::setMotionIntensity,
            )
        }

        ChoiceCard(
            title = stringResource(R.string.settings_fps_title),
            subtitle = stringResource(R.string.settings_fps_subtitle),
        ) {
            ChoiceRow(
                selected = settings.fps,
                options = listOf(24, 30),
                labelFor = { "$it" },
                onSelected = viewModel::setFps,
            )
        }

        ChoiceCard(
            title = stringResource(R.string.settings_transition_title),
            subtitle = stringResource(R.string.settings_transition_subtitle),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(label = stringResource(R.string.common_duration_value), value = "${settings.transitionDurationMs} ms")
                Slider(
                    value = settings.transitionDurationMs.toFloat(),
                    onValueChange = { viewModel.setTransitionDuration((it / 100f).toInt() * 100) },
                    valueRange = 300f..800f,
                    steps = 2,
                )
            }
        }

        ChoiceCard(
            title = stringResource(R.string.settings_music_volume_title),
            subtitle = stringResource(R.string.settings_music_volume_subtitle),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(label = stringResource(R.string.settings_label_volume), value = "${settings.musicVolumePercent}%")
                Slider(
                    value = settings.musicVolumePercent.toFloat(),
                    onValueChange = { viewModel.setMusicVolume(it.toInt()) },
                    valueRange = 0f..30f,
                    steps = 29,
                )
            }
        }
    }
}

@Composable
private fun ChoiceCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun <T> ChoiceRow(
    selected: T,
    options: List<T>,
    labelFor: @Composable (T) -> String,
    onSelected: (T) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelected(option) },
                shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size,
                ),
            ) {
                Text(labelFor(option))
            }
        }
    }
}
