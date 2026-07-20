package com.lafryhi.videofactory.media

import android.annotation.SuppressLint
import android.Manifest
import android.content.pm.PackageManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lafryhi.videofactory.R
import com.lafryhi.videofactory.MainActivity
import com.lafryhi.videofactory.data.ExportRequest
import com.lafryhi.videofactory.data.ExportUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class ExportForegroundService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main.immediate + serviceJob)
    private var exportJob: Job? = null
    private val tag = "ExportForegroundService"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                Log.i(tag, "Cancel requested")
                ExportRepository.requestCancel()
                exportJob?.cancel()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                Log.i(tag, "Start requested")
                startExport()
            }
        }
        return START_STICKY
    }

    private fun startExport() {
        if (exportJob?.isActive == true) return
        val request = ExportRepository.currentRequest ?: run {
            Log.e(tag, "No export request found")
            ExportRepository.updateState(ExportUiState.Failure(getString(R.string.export_no_request)))
            stopSelf()
            return
        }

        Log.i(tag, "Starting foreground export job")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(getString(R.string.export_starting), 0, false),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification(getString(R.string.export_starting), 0, false))
        }
        exportJob = serviceScope.launch {
            val manager = VideoExportManager(applicationContext)
            val result = try {
                manager.export(request.project) { state ->
                    ExportRepository.updateState(state)
                    updateProgressNotification(state)
                }
            } catch (error: Exception) {
                Log.e(tag, "Export job failed", error)
                ExportRepository.updateState(ExportUiState.Failure(error.message ?: getString(R.string.export_failed)))
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return@launch
            }

            if (result.success) {
                ExportRepository.updateState(
                    ExportUiState.Success(
                        message = result.message,
                        outputUri = result.outputUri ?: run {
                            stopForeground(STOP_FOREGROUND_REMOVE)
                            stopSelf()
                            return@launch
                        },
                        fileName = result.fileName ?: run {
                            stopForeground(STOP_FOREGROUND_REMOVE)
                            stopSelf()
                            return@launch
                        },
                        durationMs = result.durationMs,
                        width = result.width,
                        height = result.height,
                        fps = result.fps,
                        warnings = result.warnings,
                    ),
                )
                updateProgressNotification(ExportRepository.uiState.value)
            } else {
                ExportRepository.updateState(ExportUiState.Failure(result.message))
                updateProgressNotification(ExportRepository.uiState.value)
            }
            Log.i(tag, "Stopping foreground service after export result: ${result.success}")
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    @SuppressLint("MissingPermission")
    private fun updateProgressNotification(state: ExportUiState) {
        val (message, progress, ongoing) = when (state) {
            is ExportUiState.Preparing -> Triple(state.message, 0, true)
            is ExportUiState.Running -> Triple(state.message, state.progressPercent ?: 0, true)
            is ExportUiState.Copying -> Triple(state.message, 95, true)
            is ExportUiState.Success -> Triple(state.message, 100, false)
            is ExportUiState.Failure -> Triple(state.message, 0, false)
            ExportUiState.Idle -> Triple(getString(R.string.export_idle), 0, false)
        }
        if (!canPostNotifications()) {
            Log.w(tag, "Skipping notification update because notification permission is unavailable")
            return
        }
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, buildNotification(message, progress, ongoing))
    }

    private fun canPostNotifications(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    private fun buildNotification(message: String, progress: Int, ongoing: Boolean) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_sys_upload)
        .setContentTitle(getString(R.string.export_notification_title))
        .setContentText(message)
        .setOngoing(ongoing)
        .setOnlyAlertOnce(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setProgress(100, progress.coerceIn(0, 100), progress < 0)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                pendingFlags(),
            ),
        )
        .addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            getString(R.string.export_notification_cancel),
            PendingIntent.getService(
                this,
                1,
                Intent(this, ExportForegroundService::class.java).setAction(ACTION_CANCEL),
                pendingFlags(),
            ),
        )
        .build()

    private fun pendingFlags(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.export_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        Log.i(tag, "Service destroyed")
        exportJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.lafryhi.videofactory.media.action.START_EXPORT"
        const val ACTION_CANCEL = "com.lafryhi.videofactory.media.action.CANCEL_EXPORT"
        private const val CHANNEL_ID = "lafryhi_video_factory_export"
        private const val NOTIFICATION_ID = 4010
    }
}
