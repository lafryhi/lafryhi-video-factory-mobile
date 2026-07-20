package com.lafryhi.videofactory.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.ui.components.BrandMark
import com.lafryhi.videofactory.ui.components.InfoRow
import com.lafryhi.videofactory.ui.components.SectionCard
import com.lafryhi.videofactory.ui.components.StatusChip

@Composable
fun AboutScreen(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard(
            title = stringResource(R.string.about_title),
            subtitle = stringResource(R.string.about_subtitle),
            trailing = { StatusChip(text = stringResource(R.string.about_status)) },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                BrandMark()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.about_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.about_privacy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        SectionCard(
            title = stringResource(R.string.about_info_title),
            subtitle = stringResource(R.string.about_info_subtitle),
            trailing = null,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoRow(label = stringResource(R.string.about_status_label), value = stringResource(R.string.about_status_value))
                InfoRow(label = stringResource(R.string.about_export_label), value = stringResource(R.string.about_export_value))
                InfoRow(label = stringResource(R.string.about_processing_label), value = stringResource(R.string.about_processing_value))
                InfoRow(label = stringResource(R.string.about_platform_label), value = stringResource(R.string.about_platform_value))
            }
        }

        SectionCard(
            title = stringResource(R.string.about_flow_title),
            subtitle = stringResource(R.string.about_flow_subtitle),
            trailing = null,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.about_flow_step_1))
                Text(stringResource(R.string.about_flow_step_2))
                Text(stringResource(R.string.about_flow_step_3))
                Text(stringResource(R.string.about_flow_step_4))
            }
        }

        Button(
            onClick = { onNavigate("home") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.about_back_home))
        }
    }
}
