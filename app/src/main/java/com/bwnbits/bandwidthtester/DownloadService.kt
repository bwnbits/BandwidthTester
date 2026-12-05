package com.bwnbits.bandwidthtester

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class DownloadService : Service() {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var downloaderJob: Job? = null
    private var statsJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopDownload()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelfResult(startId)
            return START_NOT_STICKY
        }

        startForeground(NOTIFICATION_ID, buildNotification())
        if (downloaderJob?.isActive != true) {
            DownloadSession.start()
            downloaderJob = scope.launch {
                Downloader().startDownload(
                    DOWNLOAD_THREAD_COUNT,
                    DownloadSession::recordBytes,
                    DownloadSession::reportRetry
                )
            }
            statsJob = scope.launch {
                while (isActive) {
                    DownloadSession.update()
                    updateNotification()
                    delay(STATS_INTERVAL_MILLIS)
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopDownload()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun stopDownload() {
        downloaderJob?.cancel()
        statsJob?.cancel()
        downloaderJob = null
        statsJob = null
        DownloadSession.stop()
    }

    private fun buildNotification() =
        NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Continuous download is running")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .build()

    private fun updateNotification() {
        val stats = DownloadSession.stats.value
        val text = String.format(
            Locale.getDefault(),
            "%.2f Mbps | %s downloaded",
            stats.currentSpeedMbps,
            formatTraffic(stats.totalBytesDownloaded)
        )
        val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .build()
        getSystemService(android.app.NotificationManager::class.java)
            .notify(NOTIFICATION_ID, notification)
    }

    private fun formatTraffic(bytes: Long): String = when {
        bytes >= TERABYTE -> String.format(Locale.getDefault(), "%.2f TB", bytes / TERABYTE)
        bytes >= GIGABYTE -> String.format(Locale.getDefault(), "%.2f GB", bytes / GIGABYTE)
        else -> String.format(Locale.getDefault(), "%.2f MB", bytes / MEGABYTE)
    }

    companion object {
        const val ACTION_START = "com.bwnbits.bandwidthtester.action.START"
        const val ACTION_STOP = "com.bwnbits.bandwidthtester.action.STOP"
        const val DOWNLOAD_THREAD_COUNT = 4
        private const val NOTIFICATION_ID = 1
        private const val STATS_INTERVAL_MILLIS = 1_000L
        private const val MEGABYTE = 1_000_000.0
        private const val GIGABYTE = 1_000_000_000.0
        private const val TERABYTE = 1_000_000_000_000.0
    }
}
