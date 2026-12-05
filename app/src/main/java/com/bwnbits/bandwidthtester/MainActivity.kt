package com.bwnbits.bandwidthtester

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.bwnbits.bandwidthtester.ui.BandwidthScreen
import com.bwnbits.bandwidthtester.ui.theme.BandwidthTheme



class MainActivity : ComponentActivity() {
    private val viewModel:
            BandwidthViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.start()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BandwidthTheme {
                val stats by
                viewModel.stats
                    .collectAsState()

                BandwidthScreen(
                    stats = stats,
                    onStart = ::startDownload,
                    onStop = viewModel::stop
                )
            }
        }
    }

    private fun startDownload() {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.start()
        }
    }
}
