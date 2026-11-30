package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class PhpSyncSummary(
    val serverReachable: Boolean,
    val remoteResourceCount: Int,
    val message: String
)

class PhpBackendClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun checkServerStatus(baseUrl: String): Result<PhpSyncSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = baseUrl.trim().trimEnd('/')
            require(clean.startsWith("http://") || clean.startsWith("https://")) {
                "Server URL must start with http:// or https://"
            }
            val request = Request.Builder()
                .url("$clean/api/resources.php?action=stats")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Server responded with HTTP ${response.code}")
                }
                val body = response.body?.string() ?: error("Empty response from PHP server")
                val json = JSONObject(body)
                if (!json.optBoolean("ok", false)) {
                    error(json.optString("error", "Invalid MSOMAJI PHP API response"))
                }
                val total = json.optInt("total_resources", 0)
                val downloads = json.optInt("total_downloads", 0)
                PhpSyncSummary(
                    serverReachable = true,
                    remoteResourceCount = total,
                    message = "Connected to MSOMAJI PHP server ($total resources, $downloads downloads)."
                )
            }
        }
    }
}
