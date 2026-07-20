package com.lafryhi.videofactory.data

import android.net.Uri

data class ProjectState(
    val scenes: List<SceneItem> = emptyList(),
    val voiceUri: Uri? = null,
    val voiceDurationMs: Long? = null,
    val musicUri: Uri? = null,
    val outputFolderUri: Uri? = null,
    val videoSettings: VideoSettings = VideoSettings(),
    val exportStatus: String = "Ready",
    val previewHint: String = "Select images and audio, then open Preview.",
)
