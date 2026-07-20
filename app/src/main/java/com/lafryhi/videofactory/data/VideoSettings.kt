package com.lafryhi.videofactory.data

import androidx.annotation.StringRes
import com.lafryhi.videofactory.R

data class VideoSettings(
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.VERTICAL_9_16,
    val resolution: VideoResolutionPreset = VideoResolutionPreset.P1080,
    val fps: Int = 30,
    val fillMode: FillMode = FillMode.BLURRED_BACKGROUND,
    val transitionDurationMs: Int = 500,
    val motionIntensity: MotionIntensity = MotionIntensity.LOW,
    val musicVolumePercent: Int = 10,
)

enum class AspectRatioPreset(
    @StringRes val labelRes: Int,
    @StringRes val shortLabelRes: Int,
    val width: Int,
    val height: Int,
) {
    VERTICAL_9_16(R.string.aspect_vertical_9_16, R.string.aspect_short_9_16, 1080, 1920),
    LANDSCAPE_16_9(R.string.aspect_landscape_16_9, R.string.aspect_short_16_9, 1920, 1080),
    SQUARE_1_1(R.string.aspect_square_1_1, R.string.aspect_short_1_1, 1080, 1080),
    PORTRAIT_4_5(R.string.aspect_portrait_4_5, R.string.aspect_short_4_5, 1080, 1350),
}

enum class VideoResolutionPreset(@StringRes val labelRes: Int, val width: Int, val height: Int) {
    P720(R.string.resolution_720p, 1280, 720),
    P1080(R.string.resolution_1080p, 1920, 1080),
}

enum class FillMode(@StringRes val labelRes: Int, @StringRes val shortLabelRes: Int) {
    CROP_TO_FILL(R.string.fill_crop_to_fill, R.string.fill_crop_short),
    BLURRED_BACKGROUND(R.string.fill_blurred_background, R.string.fill_blur_short),
}

enum class MotionIntensity(@StringRes val labelRes: Int) {
    LOW(R.string.motion_low),
    MEDIUM(R.string.motion_medium),
    HIGH(R.string.motion_high),
}
