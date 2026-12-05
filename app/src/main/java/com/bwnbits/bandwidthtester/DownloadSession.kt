package com.bwnbits.bandwidthtester

import com.bwnbits.bandwidthtester.model.DownloadStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

object DownloadSession {
    private val totalBytes = AtomicLong()
    private val _stats = MutableStateFlow(DownloadStats())
    val stats = _stats.asStateFlow()

    @Volatile
    private var startedAtNanos = 0L

    @Volatile
    private var lastSampleAtNanos = 0L

    @Volatile
    private var bytesAtLastSample = 0L

    @Volatile
    private var isRunning = false

    @Synchronized
    fun start(nowNanos: Long = System.nanoTime()) {
        totalBytes.set(0L)
        startedAtNanos = nowNanos
        lastSampleAtNanos = nowNanos
        bytesAtLastSample = 0L
        isRunning = true
        _stats.value = DownloadStats(isRunning = true, status = "Running")
    }

    @Synchronized
    fun recordBytes(bytes: Long) {
        if (isRunning) totalBytes.addAndGet(bytes)
    }

    @Synchronized
    fun update(nowNanos: Long = System.nanoTime()) {
        val bytes = totalBytes.get()
        val elapsedNanos = (nowNanos - startedAtNanos).coerceAtLeast(0L)
        val sampleNanos = (nowNanos - lastSampleAtNanos).coerceAtLeast(1L)
        val sampledBytes = (bytes - bytesAtLastSample).coerceAtLeast(0L)
        val elapsedSeconds = (elapsedNanos / NANOS_PER_SECOND).toLong()
        val averageSpeedMbps = if (elapsedNanos > 0) {
            bytes * BITS_PER_BYTE / elapsedNanos / BITS_PER_MEGABIT * NANOS_PER_SECOND
        } else {
            0.0
        }

        _stats.value = DownloadStats(
            currentSpeedMbps = sampledBytes * BITS_PER_BYTE /
                sampleNanos / BITS_PER_MEGABIT * NANOS_PER_SECOND,
            averageSpeedMbps = averageSpeedMbps,
            totalBytesDownloaded = bytes,
            elapsedSeconds = elapsedSeconds,
            isRunning = true,
            status = "Running"
        )
        bytesAtLastSample = bytes
        lastSampleAtNanos = nowNanos
    }

    @Synchronized
    fun stop(nowNanos: Long = System.nanoTime()) {
        isRunning = false
        update(nowNanos)
        _stats.value = _stats.value.copy(
            currentSpeedMbps = 0.0,
            isRunning = false,
            status = "Stopped"
        )
    }

    private const val NANOS_PER_SECOND = 1_000_000_000.0
    private const val BITS_PER_BYTE = 8.0
    private const val BITS_PER_MEGABIT = 1_000_000.0
}
