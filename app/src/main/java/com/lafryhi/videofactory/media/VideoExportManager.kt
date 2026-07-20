@file:Suppress("UnsafeOptInUsageError")
@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.lafryhi.videofactory.media

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.MimeTypes
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.data.ExportUiState
import com.lafryhi.videofactory.data.ProjectState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.withContext
import java.io.File

class VideoExportManager(private val context: Context) {
    private companion object {
        const val TAG = "VideoExportManager"
    }

    suspend fun export(
        state: ProjectState,
        onStateChange: (ExportUiState) -> Unit,
    ): ExportResult {
        Log.i(TAG, "Starting export with ${state.scenes.size} scenes")
        val plan = withContext(Dispatchers.IO) {
            VideoCompositionBuilder.buildPlan(context, state)
        }
        Log.i(
            TAG,
            "Plan ready: scenes=${plan.activeSceneCount}, duration=${plan.estimatedDurationMs}, size=${plan.outputWidth}x${plan.outputHeight}, warnings=${plan.warnings.size}",
        )
        val tempFile = withContext(Dispatchers.IO) {
            val file = File(context.cacheDir, plan.outputFileName)
            if (file.exists()) {
                file.delete()
            }
            file
        }

        val completion = CompletableDeferred<ExportResult>()
        val progressHolder = ProgressHolder()
        val transformer = withContext(Dispatchers.Main.immediate) {
            Transformer.Builder(context.applicationContext)
                .setVideoMimeType(MimeTypes.VIDEO_H264)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .setEncoderFactory(
                    DefaultEncoderFactory.Builder(context.applicationContext)
                        .setEnableFallback(false)
                        .build(),
                )
                .setPortraitEncodingEnabled(plan.outputHeight > plan.outputWidth)
                .setEnsureFileStartsOnVideoFrameEnabled(true)
                .build()
        }

        withContext(Dispatchers.Main.immediate) {
            transformer.addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: androidx.media3.transformer.ExportResult,
                ) {
                    Log.i(TAG, "Transformer completed successfully")
                    if (!completion.isCompleted) {
                        completion.complete(
                            ExportResult(
                                success = true,
                                message = context.getString(R.string.export_completed_successfully),
                            ),
                        )
                    }
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: androidx.media3.transformer.ExportResult,
                    exportException: ExportException,
                ) {
                    Log.e(TAG, "Transformer error ${exportException.errorCode}: ${exportException.message}", exportException)
                    if (!completion.isCompleted) {
                        completion.complete(
                            ExportResult(
                                success = false,
                                message = readableExportError(context, exportException),
                            ),
                        )
                    }
                }
            })
        }

        return try {
            coroutineScope {
                val progressJob = launch(Dispatchers.Main.immediate) {
                    while (isActive && !completion.isCompleted) {
                        val progressState = transformer.getProgress(progressHolder)
                        val message = when (progressState) {
                            Transformer.PROGRESS_STATE_AVAILABLE -> context.getString(R.string.export_rendering_percent, progressHolder.progress)
                            Transformer.PROGRESS_STATE_WAITING_FOR_AVAILABILITY -> context.getString(R.string.export_waiting_encoder)
                            Transformer.PROGRESS_STATE_UNAVAILABLE -> context.getString(R.string.export_rendering)
                            else -> context.getString(R.string.export_preparing)
                        }
                        val percent = if (progressState == Transformer.PROGRESS_STATE_AVAILABLE) progressHolder.progress.coerceIn(0, 100) else null
                        onStateChange(ExportUiState.Running(message, percent))
                        delay(300)
                    }
                }

                onStateChange(ExportUiState.Preparing(context.getString(R.string.export_transformer_preparing)))
                withContext(Dispatchers.Main.immediate) {
                    transformer.start(plan.composition, tempFile.absolutePath)
                }
                val result = completion.await()
                progressJob.cancelAndJoin()

                if (!result.success) {
                    onStateChange(ExportUiState.Failure(result.message))
                    withContext(Dispatchers.IO) {
                        tempFile.delete()
                    }
                    return@coroutineScope result
                }

                onStateChange(ExportUiState.Copying(context.getString(R.string.export_writing_media_store)))
                val outputUri = withContext(Dispatchers.IO) {
                    MediaStoreSaver.createVideoEntry(context, plan.outputFileName)
                } ?: run {
                    Log.e(TAG, "Unable to create MediaStore entry")
                    withContext(Dispatchers.IO) { tempFile.delete() }
                    return@coroutineScope ExportResult(false, context.getString(R.string.export_media_store_create_failed))
                }

                val copyResult = withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(outputUri)?.use { output ->
                        tempFile.inputStream().use { input -> input.copyTo(output) }
                    }
                }
                if (copyResult == null) {
                    Log.e(TAG, "Unable to open MediaStore output stream")
                    withContext(Dispatchers.IO) { tempFile.delete() }
                    return@coroutineScope ExportResult(false, context.getString(R.string.export_media_store_open_failed))
                }

                withContext(Dispatchers.IO) {
                    MediaStoreSaver.markVideoComplete(context, outputUri)
                    tempFile.delete()
                }

                val finalResult = ExportResult(
                    success = true,
                    message = context.getString(R.string.export_completed_successfully),
                    outputUri = outputUri,
                    fileName = plan.outputFileName,
                    durationMs = plan.estimatedDurationMs,
                    width = plan.outputWidth,
                    height = plan.outputHeight,
                    fps = state.videoSettings.fps,
                    warnings = plan.warnings,
                )
                onStateChange(
                    ExportUiState.Success(
                        message = finalResult.message,
                        outputUri = outputUri,
                        fileName = plan.outputFileName,
                        durationMs = plan.estimatedDurationMs,
                        width = plan.outputWidth,
                        height = plan.outputHeight,
                        fps = state.videoSettings.fps,
                        warnings = plan.warnings,
                    ),
                )
                Log.i(TAG, "Export completed and saved to $outputUri")
                return@coroutineScope finalResult
            }
        } catch (cancel: CancellationException) {
            Log.i(TAG, "Export cancelled")
            withContext(Dispatchers.Main.immediate) {
                transformer.cancel()
            }
            withContext(Dispatchers.IO) {
                tempFile.delete()
            }
            throw cancel
        } catch (error: Exception) {
            Log.e(TAG, "Export failed", error)
            withContext(Dispatchers.Main.immediate) {
                transformer.cancel()
            }
            withContext(Dispatchers.IO) {
                tempFile.delete()
            }
            val message = if (error is ExportException) {
                readableExportError(context, error)
            } else {
                error.message ?: context.getString(R.string.export_message_failure)
            }
            onStateChange(ExportUiState.Failure(message))
            ExportResult(false, message)
        }
    }

    private fun readableExportError(context: Context, error: ExportException): String {
        return when (error.errorCode) {
            ExportException.ERROR_CODE_ENCODER_INIT_FAILED -> context.getString(R.string.export_video_encoder_could_not_start)
            ExportException.ERROR_CODE_ENCODING_FAILED -> context.getString(R.string.export_video_encoding_failed)
            ExportException.ERROR_CODE_IO_FILE_NOT_FOUND -> context.getString(R.string.export_selected_file_missing)
            ExportException.ERROR_CODE_IO_NO_PERMISSION -> context.getString(R.string.export_storage_permission_missing)
            ExportException.ERROR_CODE_AUDIO_PROCESSING_FAILED -> context.getString(R.string.export_audio_processing_failed)
            ExportException.ERROR_CODE_VIDEO_FRAME_PROCESSING_FAILED -> context.getString(R.string.export_video_frame_processing_failed)
            ExportException.ERROR_CODE_MUXING_FAILED -> context.getString(R.string.export_muxing_failed)
            ExportException.ERROR_CODE_MUXING_TIMEOUT -> context.getString(R.string.export_muxing_timeout)
            else -> error.message ?: context.getString(R.string.export_failed_with_code, error.errorCode)
        }
    }
}
