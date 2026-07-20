@file:Suppress("UnsafeOptInUsageError")
@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.lafryhi.videofactory.media

import android.opengl.Matrix
import androidx.media3.effect.GlMatrixTransformation
import com.lafryhi.videofactory.data.MotionIntensity
import com.lafryhi.videofactory.data.MotionType
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

class SceneMotionEffect(
    private val motionType: MotionType,
    private val durationUs: Long,
    private val intensity: MotionIntensity,
) : GlMatrixTransformation {
    override fun getGlMatrixArray(presentationTimeUs: Long): FloatArray {
        val matrix = FloatArray(16)
        Matrix.setIdentityM(matrix, 0)

        val duration = max(durationUs, 1L).toFloat()
        val t = (presentationTimeUs.coerceIn(0L, durationUs).toFloat() / duration).coerceIn(0f, 1f)
        val eased = 0.5f - 0.5f * cos((Math.PI.toFloat() * t))
        val zoomDelta = when (intensity) {
            MotionIntensity.LOW -> 0.04f
            MotionIntensity.MEDIUM -> 0.07f
            MotionIntensity.HIGH -> 0.1f
        }
        val panDelta = when (intensity) {
            MotionIntensity.LOW -> 0.025f
            MotionIntensity.MEDIUM -> 0.04f
            MotionIntensity.HIGH -> 0.06f
        }

        val scale = when (motionType) {
            MotionType.ZOOM_IN -> 1f + zoomDelta * eased
            MotionType.ZOOM_OUT -> 1f + zoomDelta * (1f - eased)
            else -> 1f + zoomDelta * 0.5f
        }

        val (tx, ty) = when (motionType) {
            MotionType.PAN_LEFT -> lerp(panDelta, -panDelta, eased) to 0f
            MotionType.PAN_RIGHT -> lerp(-panDelta, panDelta, eased) to 0f
            MotionType.PAN_UP -> 0f to lerp(panDelta, -panDelta, eased)
            MotionType.PAN_DOWN -> 0f to lerp(-panDelta, panDelta, eased)
            MotionType.ZOOM_IN -> 0f to 0f
            MotionType.ZOOM_OUT -> 0f to 0f
        }

        Matrix.translateM(matrix, 0, tx, ty, 0f)
        Matrix.scaleM(matrix, 0, scale, scale, 1f)
        return matrix
    }

    private fun lerp(start: Float, end: Float, fraction: Float): Float {
        return start + (end - start) * fraction.coerceIn(0f, 1f)
    }
}
