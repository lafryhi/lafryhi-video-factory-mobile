@file:Suppress("UnsafeOptInUsageError")
@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.lafryhi.videofactory.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.audio.DefaultGainProvider
import androidx.media3.common.audio.GainProcessor
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import com.lafryhi.videofactory.data.AspectRatioPreset
import com.lafryhi.videofactory.data.FillMode
import com.lafryhi.videofactory.data.MotionIntensity
import com.lafryhi.videofactory.data.ProjectState
import com.lafryhi.videofactory.data.SceneItem
import com.lafryhi.videofactory.data.VideoResolutionPreset
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class ExportPlan(
    val composition: Composition,
    val outputWidth: Int,
    val outputHeight: Int,
    val estimatedDurationMs: Long,
    val outputFileName: String,
    val warnings: List<String>,
    val activeSceneCount: Int,
)

object VideoCompositionBuilder {
    fun buildPlan(context: Context, state: ProjectState): ExportPlan {
        val activeScenes = state.scenes.filter { it.enabled }
        require(activeScenes.isNotEmpty()) { "Select at least one image before exporting." }
        val voiceUri = requireNotNull(state.voiceUri) { "Select a valid voice file before exporting." }
        val voiceDurationMs = state.voiceDurationMs ?: AudioDurationReader.readDurationMs(context, voiceUri)
        requireNotNull(voiceDurationMs) { "Unable to read the voice duration." }

        val (outputWidth, outputHeight) = resolveOutputSize(state.videoSettings.resolution, state.videoSettings.aspectRatio)
        val sceneDurationMs = max(ceil(voiceDurationMs.toDouble() / activeScenes.size.toDouble()).toLong(), 1000L)
        val estimatedDurationMs = sceneDurationMs * activeScenes.size

        val warnings = buildList {
            if (sceneDurationMs < 4000L) {
                add("Scene duration is below 4 seconds. The slideshow may feel fast.")
            }
            if (state.musicUri != null && state.videoSettings.musicVolumePercent <= 0) {
                add("Background music is selected but muted.")
            }
            if (estimatedDurationMs > voiceDurationMs + 1000L) {
                add("Video length exceeds narration slightly to respect the minimum scene timing.")
            }
        }

        val visualItems = activeScenes.map { scene ->
            buildVisualItem(
                scene = scene,
                durationMs = sceneDurationMs,
                outputWidth = outputWidth,
                outputHeight = outputHeight,
                fillMode = state.videoSettings.fillMode,
                motionIntensity = state.videoSettings.motionIntensity,
            )
        }

        val voiceSequence = buildVoiceSequence(
            voiceUri = voiceUri,
            voiceDurationMs = voiceDurationMs,
            estimatedDurationMs = estimatedDurationMs,
        )

        val sequences = mutableListOf(
            EditedMediaItemSequence.Builder(visualItems)
                .experimentalSetForceVideoTrack(true)
                .build(),
            voiceSequence,
        )

        state.musicUri?.let { musicUri ->
            sequences += buildMusicSequence(
                musicUri = musicUri,
                durationMs = estimatedDurationMs,
                volumePercent = state.videoSettings.musicVolumePercent,
            )
        }

        val composition = Composition.Builder(sequences).build()

        return ExportPlan(
            composition = composition,
            outputWidth = outputWidth,
            outputHeight = outputHeight,
            estimatedDurationMs = estimatedDurationMs,
            outputFileName = buildOutputFileName(),
            warnings = warnings,
            activeSceneCount = activeScenes.size,
        )
    }

    private fun buildVisualItem(
        scene: SceneItem,
        durationMs: Long,
        outputWidth: Int,
        outputHeight: Int,
        fillMode: FillMode,
        motionIntensity: MotionIntensity,
    ): EditedMediaItem {
        val effects = buildVideoEffects(
            scene = scene,
            durationMs = durationMs,
            outputWidth = outputWidth,
            outputHeight = outputHeight,
            fillMode = fillMode,
            motionIntensity = motionIntensity,
        )
        val mediaItem = MediaItem.Builder()
            .setUri(scene.uri)
            .setImageDurationMs(durationMs)
            .build()
        return EditedMediaItem.Builder(mediaItem)
            .setDurationUs(durationMs * 1000L)
            .setFrameRate(30)
            .setEffects(effects)
            .build()
    }

    private fun buildVideoEffects(
        scene: SceneItem,
        durationMs: Long,
        outputWidth: Int,
        outputHeight: Int,
        fillMode: FillMode,
        motionIntensity: MotionIntensity,
    ): Effects {
        val layout = when (fillMode) {
            FillMode.CROP_TO_FILL -> Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
            FillMode.BLURRED_BACKGROUND -> Presentation.LAYOUT_SCALE_TO_FIT
        }
        val videoEffects = mutableListOf<androidx.media3.common.Effect>(
            Presentation.createForWidthAndHeight(outputWidth, outputHeight, layout),
            SceneMotionEffect(scene.motionType, durationMs * 1000L, motionIntensity),
        )
        return Effects(emptyList(), videoEffects)
    }

    private fun buildVoiceSequence(
        voiceUri: android.net.Uri,
        voiceDurationMs: Long,
        estimatedDurationMs: Long,
    ): EditedMediaItemSequence {
        val voiceItem = EditedMediaItem.Builder(MediaItem.Builder().setUri(voiceUri).build())
            .setRemoveVideo(true)
            .setDurationUs(voiceDurationMs * 1000L)
            .setEffects(Effects.EMPTY)
            .build()
        val builder = EditedMediaItemSequence.Builder(listOf(voiceItem))
            .experimentalSetForceAudioTrack(true)
        val gapUs = max(estimatedDurationMs - voiceDurationMs, 0L) * 1000L
        if (gapUs > 0L) {
            builder.addGap(gapUs)
        }
        return builder.build()
    }

    private fun buildMusicSequence(
        musicUri: android.net.Uri,
        durationMs: Long,
        volumePercent: Int,
    ): EditedMediaItemSequence {
        val gain = (volumePercent.coerceIn(0, 100) / 100f).coerceIn(0f, 1f)
        val musicItem = EditedMediaItem.Builder(MediaItem.Builder().setUri(musicUri).build())
            .setRemoveVideo(true)
            .setDurationUs(durationMs * 1000L)
            .setEffects(
                Effects(
                    listOf(GainProcessor(DefaultGainProvider.Builder(gain).build())),
                    emptyList(),
                ),
            )
            .build()
        return EditedMediaItemSequence.Builder(listOf(musicItem))
            .setIsLooping(true)
            .experimentalSetForceAudioTrack(true)
            .build()
    }

    private fun resolveOutputSize(
        resolution: VideoResolutionPreset,
        aspectRatio: AspectRatioPreset,
    ): Pair<Int, Int> {
        val shortEdge = resolution.height
        return when (aspectRatio) {
            AspectRatioPreset.LANDSCAPE_16_9 -> {
                val width = (shortEdge * 16.0 / 9.0).roundToInt()
                width to shortEdge
            }
            AspectRatioPreset.VERTICAL_9_16 -> {
                shortEdge to (shortEdge * 16.0 / 9.0).roundToInt()
            }
            AspectRatioPreset.SQUARE_1_1 -> shortEdge to shortEdge
            AspectRatioPreset.PORTRAIT_4_5 -> {
                shortEdge to (shortEdge * 5.0 / 4.0).roundToInt()
            }
        }
    }

    private fun buildOutputFileName(): String {
        val timestamp = java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US),
        )
        return "LAFRYHI_Video_Factory_$timestamp.mp4"
    }
}
