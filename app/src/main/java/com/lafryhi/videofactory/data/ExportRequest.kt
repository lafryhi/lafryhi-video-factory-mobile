package com.lafryhi.videofactory.data

data class ExportRequest(
    val project: ProjectState,
    val createdAtMs: Long = System.currentTimeMillis(),
)
