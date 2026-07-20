package com.lafryhi.videofactory.media

import com.lafryhi.videofactory.data.ExportRequest
import com.lafryhi.videofactory.data.ExportUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ExportRepository {
    private val _uiState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val uiState = _uiState.asStateFlow()

    @Volatile
    var currentRequest: ExportRequest? = null
        private set

    @Volatile
    var cancelRequested: Boolean = false
        private set

    fun submit(request: ExportRequest, preparingMessage: String) {
        currentRequest = request
        cancelRequested = false
        _uiState.value = ExportUiState.Preparing(preparingMessage)
    }

    fun updateState(state: ExportUiState) {
        _uiState.value = state
    }

    fun requestCancel() {
        cancelRequested = true
    }

    fun clear() {
        currentRequest = null
        cancelRequested = false
        _uiState.value = ExportUiState.Idle
    }
}
