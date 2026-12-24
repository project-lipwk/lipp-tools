package com.lipp.tools.util

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val maintenance: Boolean,
    val minVersion: Int,
    val latestVersion: Int,
    val apkUrl: String,
    val message: String
)

object UpdateManager {
    // ganti branch kalau update.json ditaruh di branch lain
    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/project-lipwk/lipp-tools/main/update.json"

    fun fetch(): UpdateInfo? {
        return try {
            val conn = (URL(CONFIG_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val j = JSONObject(body)
            UpdateInfo(
                maintenance = j.optBoolean("maintenance", false),
                minVersion = j.optInt("min_version", 0),
                latestVersion = j.optInt("latest_version", 0),
                apkUrl = j.optString("apk_url", ""),
                message = j.optString("message", "")
            )
        } catch (_: Throwable) {
            null
        }
    }
}
