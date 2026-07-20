package com.lafryhi.videofactory.data

import android.net.Uri

sealed interface ExportUiState {
    data object Idle : ExportUiState

    data class Preparing(val message: String) : ExportUiState

    data class Running(val message: String, val progressPercent: Int? = null) : ExportUiState

    data class Copying(val message: String) : ExportUiState

    data class Success(
        val message: String,
        val outputUri: Uri,
        val fileName: String,
        val durationMs: Long,
        val width: Int,
        val height: Int,
        val fps: Int,
        val warnings: List<String> = emptyList(),
    ) : ExportUiState

    data class Failure(val message: String) : ExportUiState
}
