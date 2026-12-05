package com.bwnbits.bandwidthtester

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DownloadSessionTest {
    @Test
    fun retryStatusIsVisibleUntilDownloadResumes() {
        DownloadSession.start(nowNanos = 0L)

        DownloadSession.reportRetry("Connection refused")
        DownloadSession.update(nowNanos = 1_000_000_000L)
        assertEquals("Retrying download: Connection refused", DownloadSession.stats.value.status)

        DownloadSession.recordBytes(16_384L)
        assertEquals("Running", DownloadSession.stats.value.status)

        DownloadSession.stop(nowNanos = 2_000_000_000L)
    }

    @Test
    fun updatesCurrentAndAverageSpeedAndRetainsTrafficOnStop() {
        DownloadSession.start(nowNanos = 0L)
        DownloadSession.recordBytes(1_000_000L)
        DownloadSession.update(nowNanos = 1_000_000_000L)

        assertEquals(8.0, DownloadSession.stats.value.currentSpeedMbps, 0.001)
        assertEquals(8.0, DownloadSession.stats.value.averageSpeedMbps, 0.001)

        DownloadSession.recordBytes(1_000_000L)
        DownloadSession.stop(nowNanos = 2_000_000_000L)

        assertEquals(2_000_000L, DownloadSession.stats.value.totalBytesDownloaded)
        assertEquals(8.0, DownloadSession.stats.value.averageSpeedMbps, 0.001)
        assertEquals(0.0, DownloadSession.stats.value.currentSpeedMbps, 0.001)
        assertFalse(DownloadSession.stats.value.isRunning)
        assertEquals(2L, DownloadSession.stats.value.elapsedSeconds)
    }
}
