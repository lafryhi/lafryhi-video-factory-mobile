package com.lafryhi.videofactory.media

import android.content.Context
import android.net.Uri

class MediaPickerManager(private val context: Context) {
    fun resolveDisplayName(uri: Uri): String? = context.contentResolver.query(
        uri,
        arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    )?.use { cursor ->
        val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (index != -1 && cursor.moveToFirst()) cursor.getString(index) else null
    }
}

