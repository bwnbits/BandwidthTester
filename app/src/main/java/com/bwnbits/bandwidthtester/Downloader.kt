package com.bwnbits.bandwidthtester

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class Downloader {
    private val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(true)
        .build()

    private val testUrl = "https://speedtest.tele2.net/100MB.zip"

    suspend fun startDownload(
        threadCount: Int,
        onBytesRead: (Long) -> Unit,
        onRetry: (String) -> Unit
    ) = coroutineScope {
        require(threadCount > 0) { "threadCount must be positive" }

        repeat(threadCount) {
            launch {
                while (currentCoroutineContext().isActive) {
                    try {
                        downloadOnce(onBytesRead)
                    } catch (exception: IOException) {
                        currentCoroutineContext().ensureActive()
                        onRetry(exception.localizedMessage ?: "Network request failed")
                        delay(RETRY_DELAY_MILLIS)
                    }
                }
            }
        }
    }

    private suspend fun downloadOnce(onBytesRead: (Long) -> Unit) =
        suspendCancellableCoroutine { continuation ->
            val call = client.newCall(
                Request.Builder()
                    .url(TEST_URL)
                    .build()
            )
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, exception: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        response.use {
                            if (!it.isSuccessful) {
                                throw IOException("Download failed with HTTP ${it.code}")
                            }
                            val body = it.body
                                ?: throw IOException("Download response had no body")
                            body.byteStream().use { input ->
                                val buffer = ByteArray(BUFFER_SIZE)
                                while (continuation.isActive) {
                                    val bytesRead = input.read(buffer)
                                    if (bytesRead == -1) break
                                    onBytesRead(bytesRead.toLong())
                                }
                            }
                        }
                        if (continuation.isActive) continuation.resume(Unit)
                    } catch (exception: Exception) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(exception)
                        }
                    }
                }
            })
        }

    private companion object {
        const val TEST_URL = "https://speed.cloudflare.com/__down?bytes=25000000"
        const val BUFFER_SIZE = 16 * 1024
        const val RETRY_DELAY_MILLIS = 2_000L
    }
}
