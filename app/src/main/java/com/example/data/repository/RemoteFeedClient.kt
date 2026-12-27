package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class RemoteFeedClient(private val context: Context) {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun fetchFeedJson(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        if (url.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Chưa nhập URL kho ứng dụng (JSON)"))
        }
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            return@withContext Result.failure(IllegalArgumentException("URL không hợp lệ (cần bắt đầu bằng https:// hoặc http://)"))
        }
        if (!isNetworkAvailable()) {
            return@withContext Result.failure(IllegalStateException("Không có kết nối mạng — đang hiển thị dữ liệu offline"))
        }

        runCatching {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json, text/plain, */*")
                .header("Cache-Control", "no-cache")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Máy chủ phản hồi lỗi HTTP ${response.code}")
                }
                val body = response.body?.string()?.trim().orEmpty()
                if (body.isEmpty()) {
                    error("Tệp JSON từ xa đang trống")
                }
                body
            }
        }
    }
}
