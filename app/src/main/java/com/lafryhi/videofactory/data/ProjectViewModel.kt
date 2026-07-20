package com.lafryhi.videofactory.data

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.media.AudioDurationReader
import com.lafryhi.videofactory.media.ExportForegroundService
import com.lafryhi.videofactory.media.ExportRepository
import com.lafryhi.videofactory.media.VideoCompositionBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

class ProjectViewModel(application: Application) : AndroidViewModel(application) {
    private val nextId = AtomicLong(1L)
    private val _uiState = MutableStateFlow(ProjectState())
    val uiState: StateFlow<ProjectState> = _uiState.asStateFlow()

    val exportState = ExportRepository.uiState

    private val _thumbnails = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
    val thumbnails: StateFlow<Map<String, Bitmap>> = _thumbnails.asStateFlow()

    fun addImages(uris: List<Uri>) {
        val current = _uiState.value.scenes.toMutableList()
        val existingKeys = current.map { it.uri.toString() }.toSet()
        val filtered = uris.filter { it.toString() !in existingKeys }
        val start = current.size
        val context = getApplication<Application>()
        filtered.take(maxScenesRemaining(start)).forEachIndexed { index, uri ->
            current += SceneItem(
                id = nextId.getAndIncrement(),
                uri = uri,
                displayName = resolveDisplayName(uri) ?: context.getString(R.string.storyboard_image_name, (start + index + 1).toString()),
                order = start + index + 1,
                motionType = MotionType.entries[(start + index) % MotionType.entries.size],
            )
        }
        _uiState.update { it.copy(scenes = current.renumber()) }
        loadThumbnails(filtered.take(maxScenesRemaining(start)))
    }

    fun removeScene(id: Long) {
        _uiState.update { state ->
            state.copy(scenes = state.scenes.filterNot { it.id == id }.renumber())
        }
        val remainingKeys = _uiState.value.scenes.map { it.uri.toString() }.toSet()
        _thumbnails.update { thumbnails -> thumbnails.filterKeys { key -> key in remainingKeys } }
    }

    fun toggleScene(id: Long) {
        _uiState.update { state ->
            state.copy(scenes = state.scenes.map { scene -> if (scene.id == id) scene.copy(enabled = !scene.enabled) else scene })
        }
    }

    fun moveScene(id: Long, direction: Int) {
        val scenes = _uiState.value.scenes.toMutableList()
        val index = scenes.indexOfFirst { it.id == id }
        val target = index + direction
        if (index == -1 || target !in scenes.indices) return
        val scene = scenes.removeAt(index)
        scenes.add(target, scene)
        _uiState.update { it.copy(scenes = scenes.renumber()) }
    }

    fun setVoice(uri: Uri?, durationMs: Long? = null) {
        _uiState.update { it.copy(voiceUri = uri, voiceDurationMs = durationMs) }
        if (uri != null && durationMs == null) {
            viewModelScope.launch {
                val duration = withContext(Dispatchers.IO) {
                    AudioDurationReader.readDurationMs(getApplication(), uri)
                }
                _uiState.update { it.copy(voiceDurationMs = duration) }
            }
        }
    }

    fun setMusic(uri: Uri?) {
        _uiState.update { it.copy(musicUri = uri) }
    }

    fun setOutputFolder(uri: Uri?) {
        _uiState.update { it.copy(outputFolderUri = uri) }
    }

    fun setAspectRatio(value: AspectRatioPreset) = updateSettings { copy(aspectRatio = value) }
    fun setResolution(value: VideoResolutionPreset) = updateSettings { copy(resolution = value) }
    fun setFps(value: Int) = updateSettings { copy(fps = value) }
    fun setFillMode(value: FillMode) = updateSettings { copy(fillMode = value) }
    fun setTransitionDuration(value: Int) = updateSettings { copy(transitionDurationMs = value) }
    fun setMotionIntensity(value: MotionIntensity) = updateSettings { copy(motionIntensity = value) }
    fun setMusicVolume(value: Int) = updateSettings { copy(musicVolumePercent = value) }

    fun estimatedDurationMs(): Long {
        val activeCount = _uiState.value.scenes.count { it.enabled }
        if (activeCount == 0) return 0L
        val voiceDuration = audioDurationMs() ?: return activeCount.toLong() * 1000L
        return maxOf(voiceDuration, activeCount.toLong() * 1000L)
    }

    fun startExport() {
        val context = getApplication<Application>()
        val state = _uiState.value
        runCatching {
            VideoCompositionBuilder.buildPlan(context, state)
        }.onFailure { error ->
            ExportRepository.updateState(ExportUiState.Failure(error.message ?: context.getString(R.string.export_message_failure)))
            return
        }

        ExportRepository.submit(ExportRequest(state), context.getString(R.string.export_preparing))
        val intent = android.content.Intent(context, ExportForegroundService::class.java)
            .setAction(ExportForegroundService.ACTION_START)
        ContextCompat.startForegroundService(context, intent)
    }

    fun cancelExport() {
        ExportRepository.requestCancel()
        val context = getApplication<Application>()
        val intent = android.content.Intent(context, ExportForegroundService::class.java)
            .setAction(ExportForegroundService.ACTION_CANCEL)
        ContextCompat.startForegroundService(context, intent)
    }

    fun resetProject() {
        _uiState.value = ProjectState()
        ExportRepository.clear()
        _thumbnails.value = emptyMap()
    }

    fun audioDurationMs(): Long? {
        return uiState.value.voiceDurationMs
    }

    private fun maxScenesRemaining(start: Int): Int = maxOf(0, 30 - start)

    private fun updateSettings(transform: VideoSettings.() -> VideoSettings) {
        _uiState.update { state -> state.copy(videoSettings = transform(state.videoSettings)) }
    }

    private fun loadThumbnails(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val context = getApplication<Application>()
            val resolver = context.contentResolver
            val loaded = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri ->
                    val bitmap = loadBitmapThumbnail(resolver, uri, 512)
                    bitmap?.let { uri.toString() to it }
                }.toMap()
            }
            _thumbnails.update { it + loaded }
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        val resolver = getApplication<Application>().contentResolver
        return resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index != -1 && cursor.moveToFirst()) cursor.getString(index) else null
        }
    }

    private fun loadBitmapThumbnail(resolver: ContentResolver, uri: Uri, maxSize: Int): Bitmap? {
        return try {
            resolver.openInputStream(uri)?.use { input ->
                val bytes = input.readBytes()
                if (bytes.isEmpty()) return null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                val sampleSize = calculateInSampleSize(bounds, maxSize, maxSize)
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height, width) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun List<SceneItem>.renumber(): List<SceneItem> =
        mapIndexed { index, scene -> scene.copy(order = index + 1, motionType = MotionType.entries[index % MotionType.entries.size]) }
}
