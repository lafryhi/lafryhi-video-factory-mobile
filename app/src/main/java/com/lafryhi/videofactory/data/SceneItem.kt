package com.lafryhi.videofactory.data

import android.net.Uri
import androidx.annotation.StringRes
import com.lafryhi.videofactory.R

enum class MotionType(@StringRes val labelRes: Int) {
    ZOOM_IN(R.string.motion_zoom_in),
    ZOOM_OUT(R.string.motion_zoom_out),
    PAN_LEFT(R.string.motion_pan_left),
    PAN_RIGHT(R.string.motion_pan_right),
    PAN_UP(R.string.motion_pan_up),
    PAN_DOWN(R.string.motion_pan_down),
}

data class SceneItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val order: Int,
    val enabled: Boolean = true,
    val durationMs: Long = 4000L,
    val motionType: MotionType = MotionType.ZOOM_IN,
)
