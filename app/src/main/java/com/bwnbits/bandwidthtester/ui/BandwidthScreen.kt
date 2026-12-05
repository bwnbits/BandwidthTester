package com.bwnbits.bandwidthtester.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bwnbits.bandwidthtester.DownloadService
import com.bwnbits.bandwidthtester.model.DownloadStats
import java.util.Locale

@Composable
fun BandwidthScreen(
    stats: DownloadStats,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    var showLaunchWarning by remember { mutableStateOf(true) }
    var showStartConfirmation by remember { mutableStateOf(false) }
    var isSettings by remember { mutableStateOf(false) }

    if (showLaunchWarning) {
        DataWarningDialog(
            title = "Important data usage warning",
            totalBytes = stats.totalBytesDownloaded,
            confirmLabel = "Continue",
            onDismiss = { showLaunchWarning = false },
            onConfirm = { showLaunchWarning = false }
        )
    }

    if (showStartConfirmation) {
        DataWarningDialog(
            title = "Confirm continuous download",
            totalBytes = stats.totalBytesDownloaded,
            confirmLabel = "Start download",
            onDismiss = { showStartConfirmation = false },
            onConfirm = {
                showStartConfirmation = false
                onStart()
            }
        )
    }

    if (isSettings) {
        SettingsScreen(onBack = { isSettings = false })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { isSettings = true }) {
                    Text("Settings")
                }
            }

            Text(
                text = "Bandwidth Tester",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(40.dp))

            Text(
                text = String.format(Locale.getDefault(), "%.2f Mbps", stats.currentSpeedMbps),
                style = MaterialTheme.typography.displayLarge
            )
            Text(
                text = String.format(Locale.getDefault(), "Average: %.2f Mbps", stats.averageSpeedMbps),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(20.dp))

            Text("Downloaded: ${formatTraffic(stats.totalBytesDownloaded)}")
            Text("Time: ${stats.elapsedSeconds}s")
            Text("Download threads: ${DownloadService.DOWNLOAD_THREAD_COUNT}")
            Text(stats.status)

            Spacer(Modifier.height(30.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Button(
                    onClick = { showStartConfirmation = true },
                    enabled = !stats.isRunning
                ) {
                    Text("START")
                }
                Button(onClick = onStop, enabled = stats.isRunning) {
                    Text("STOP")
                }
            }
        }
    }
}

@Composable
private fun DataWarningDialog(
    title: String,
    totalBytes: Long,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "This app continuously downloads data and discards it. " +
                        "It can consume many GB or TB and use mobile data until you manually stop it."
                )
                Text("Total data consumed: ${formatTraffic(totalBytes)}")
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Text("GitHub: github.com/bwnbits")
        Text(
            text = "Open GitHub profile",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable {
                uriHandler.openUri("https://github.com/bwnbits")
            }
        )
        Spacer(Modifier.height(24.dp))
        Text("MIT License", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Use at your own risk. This app can consume large amounts of data until " +
                "you stop it manually. You are responsible for data charges, overages, " +
                "loss, and other consequences. The app is provided as is; no warranty, " +
                "liability, or support is promised, to the maximum extent permitted by law."
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}

private fun formatTraffic(bytes: Long): String = when {
    bytes >= TERABYTE -> String.format(Locale.getDefault(), "%.2f TB", bytes / TERABYTE)
    bytes >= GIGABYTE -> String.format(Locale.getDefault(), "%.2f GB", bytes / GIGABYTE)
    else -> String.format(Locale.getDefault(), "%.2f MB", bytes / MEGABYTE)
}

private const val MEGABYTE = 1_000_000.0
private const val GIGABYTE = 1_000_000_000.0
private const val TERABYTE = 1_000_000_000_000.0
