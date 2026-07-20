package com.lafryhi.videofactory.media

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.lafryhi.videofactory.data.ProjectViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object DebugExportBootstrapper {
    private val TEST_ROOTS = listOf(
        "/sdcard/Android/data/com.lafryhi.videofactory/files/LAFRYHI_Test",
        "/sdcard/Download/LAFRYHI_Test",
    )
    private const val TAG = "DebugExportBootstrapper"

    suspend fun loadAndStartExport(context: Context, viewModel: ProjectViewModel): String? {
        val assets = withContext(Dispatchers.IO) { resolveAssets(context) }
            ?: run {
                val message = "Missing test assets under one of: ${TEST_ROOTS.joinToString()}"
                Log.e(TAG, message)
                return message
            }

        Log.i(TAG, "Using cached test assets: images=${assets.images.size}, voice=${assets.voice.name}, music=${assets.music?.name ?: "none"}")
        viewModel.resetProject()
        viewModel.addImages(assets.images.map { it.toUri() })

        val voiceDurationMs = withContext(Dispatchers.IO) {
            AudioDurationReader.readDurationMs(context, assets.voice.toUri())
        }
        Log.i(TAG, "Voice duration read: ${voiceDurationMs ?: -1} ms")
        viewModel.setVoice(assets.voice.toUri(), voiceDurationMs)
        assets.music?.let { viewModel.setMusic(it.toUri()) }

        viewModel.startExport()
        return null
    }

    private fun resolveAssets(context: Context): SampleAssets? {
        val cacheRoot = File(context.cacheDir, "lafryhi_test_assets").apply { mkdirs() }

        for (rootPath in TEST_ROOTS) {
            val root = File(rootPath)
            val imagesDir = File(root, "images")
            val voiceDir = File(root, "voice")
            val musicDir = File(root, "music_optional")

            val imageSources = listOf(
                File(imagesDir, "01.png"),
                File(imagesDir, "02.png"),
                File(imagesDir, "03.png"),
                File(imagesDir, "04.png"),
                File(imagesDir, "05.png"),
            ).filter { it.exists() }

            val voiceSource = File(voiceDir, "voice.mp3").takeIf { it.exists() }
                ?: File(voiceDir, "voice.wav").takeIf { it.exists() }

            if (imageSources.isEmpty() || voiceSource == null) {
                continue
            }

            val images = imageSources.mapIndexedNotNull { index, source ->
                copyToCache(source, cacheRoot, "image_${index + 1}.png")
            }
            if (images.size != imageSources.size) {
                continue
            }

            val voice = copyToCache(voiceSource, cacheRoot, voiceSource.name) ?: continue

            val music = listOf(
                File(musicDir, "music.mp3"),
                File(musicDir, "music.wav"),
            ).firstOrNull { it.exists() }?.let { source ->
                copyToCache(source, cacheRoot, source.name)
            }

            Log.i(TAG, "Resolved assets from $rootPath")
            return SampleAssets(
                images = images,
                voice = voice,
                music = music,
            )
        }

        return resolveBundledAssets(context, cacheRoot)
    }

    private fun resolveBundledAssets(context: Context, cacheRoot: File): SampleAssets? {
        val assetRoot = "test_media"
        val imageNames = listOf("01.png", "02.png", "03.png", "04.png", "05.png")
        val images = imageNames.mapIndexedNotNull { index, name ->
            copyAssetToCache(context, "$assetRoot/images/$name", cacheRoot, "image_${index + 1}.png")
        }
        if (images.size != imageNames.size) return null

        val voice = copyAssetToCache(context, "$assetRoot/voice/voice.mp3", cacheRoot, "voice.mp3") ?: return null
        val music = copyAssetToCache(context, "$assetRoot/music_optional/music.wav", cacheRoot, "music.wav")
        Log.i(TAG, "Resolved bundled test assets from app/src/main/assets/$assetRoot")
        return SampleAssets(images = images, voice = voice, music = music)
    }

    private fun copyToCache(source: File, cacheRoot: File, targetName: String): File? {
        return try {
            val target = File(cacheRoot, targetName)
            source.inputStream().use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            target
        } catch (error: Exception) {
            Log.e(TAG, "Failed to cache ${source.absolutePath}", error)
            null
        }
    }

    private fun copyAssetToCache(context: Context, assetPath: String, cacheRoot: File, targetName: String): File? {
        return try {
            val target = File(cacheRoot, targetName)
            context.assets.open(assetPath).use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            target
        } catch (error: Exception) {
            Log.e(TAG, "Failed to cache bundled asset $assetPath", error)
            null
        }
    }

    private data class SampleAssets(
        val images: List<File>,
        val voice: File,
        val music: File?,
    )
}
