package com.lafryhi.videofactory.media

import android.net.Uri

data class ExportResult(
    val success: Boolean,
    val message: String,
    val outputUri: Uri? = null,
    val fileName: String? = null,
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val fps: Int = 30,
    val warnings: List<String> = emptyList(),
)
