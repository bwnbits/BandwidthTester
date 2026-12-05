package com.bwnbits.bandwidthtester

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.bwnbits.bandwidthtester.model.DownloadStats
import kotlinx.coroutines.flow.StateFlow

class BandwidthViewModel(application: Application) : AndroidViewModel(application) {
    val stats: StateFlow<DownloadStats> = DownloadSession.stats

    fun start() {
        val intent = Intent(getApplication(), DownloadService::class.java)
            .setAction(DownloadService.ACTION_START)
        ContextCompat.startForegroundService(getApplication(), intent)
    }

    fun stop() {
        val intent = Intent(getApplication(), DownloadService::class.java)
            .setAction(DownloadService.ACTION_STOP)
        getApplication<Application>().startService(intent)
    }
}
