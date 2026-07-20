package com.lafryhi.videofactory.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.File

object AudioDurationReader {
    fun readDurationMs(context: Context, uri: Uri): Long? {
        return readDurationFromUri(context, uri) ?: copyAndReadDuration(context, uri)
    }

    private fun readDurationFromUri(context: Context, uri: Uri): Long? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    private fun copyAndReadDuration(context: Context, uri: Uri): Long? {
        val tempFile = File.createTempFile("lafryhi_audio_", ".tmp", context.cacheDir)
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(tempFile.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            } finally {
                retriever.release()
            }
        } catch (_: Exception) {
            null
        } finally {
            tempFile.delete()
        }
    }
}
