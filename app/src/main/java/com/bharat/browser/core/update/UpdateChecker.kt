package com.bharat.browser.core.update

import com.bharat.browser.core.common.Constants
import com.bharat.browser.core.datastore.PreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Result of an update check.
 */
data class UpdateInfo(
    val latestVersion: String,
    val downloadUrl: String,
    val releaseNotes: String,
    val isUpdateAvailable: Boolean
)

/**
 * Checks for app updates by querying the GitHub Releases API.
 *
 * Compares the latest release tag against [Constants.VERSION] and returns
 * [UpdateInfo] describing whether a newer version exists.
 */
class UpdateChecker private constructor(
    private val preferencesManager: PreferencesManager
) {

    private val GITHUB_API = "https://api.github.com/repos/spidertox/Bharat-Browser-/releases/latest"

    /**
     * Checks GitHub for a newer release. Returns [UpdateInfo] describing whether
     * an update is available. Network call runs off the caller's dispatcher.
     */
    suspend fun checkForUpdate(): UpdateInfo {
        return withContext(Dispatchers.Default) {
            try {
                val url = URL(GITHUB_API)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "BharatBrowser-UpdateChecker")
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                val responseCode = connection.responseCode
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    connection.disconnect()
                    UpdateInfo(
                        latestVersion = "",
                        downloadUrl = "",
                        releaseNotes = "",
                        isUpdateAvailable = false
                    )
                } else {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val response = reader.readText()
                    reader.close()
                    connection.disconnect()

                    val json = JSONObject(response)
                    val tagName = json.optString("tag_name", "")
                    val downloadUrl = json.optString("html_url", "")
                    val releaseNotes = json.optString("body", "")

                    val actualDownloadUrl = extractApkDownloadUrl(json)
                    val isNewer = isVersionNewer(tagName, Constants.VERSION)

                    UpdateInfo(
                        latestVersion = tagName,
                        downloadUrl = actualDownloadUrl.takeIf { it.isNotEmpty() } ?: downloadUrl,
                        releaseNotes = releaseNotes,
                        isUpdateAvailable = isNewer && tagName.isNotBlank()
                    )
                }
            } catch (e: Exception) {
                UpdateInfo(
                    latestVersion = "",
                    downloadUrl = "",
                    releaseNotes = "",
                    isUpdateAvailable = false
                )
            }
        }
    }

    private fun extractApkDownloadUrl(json: JSONObject): String {
        return try {
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i)
                    val name = asset?.optString("name", "") ?: ""
                    if (name.endsWith(".apk")) {
                        val url = asset.optString("browser_download_url", "")
                        if (url.isNotEmpty()) {
                            return url
                        }
                    }
                }
            }
            ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        val latestClean = latest.removePrefix("v").trim()
        val currentClean = current.removePrefix("v").trim()
        return compareVersions(latestClean, currentClean) > 0
    }

    private fun compareVersions(v1: String, v2: String): Int {
        val parts1 = v1.split(".").map { it.toIntOrNull() ?: 0 }
        val parts2 = v2.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val p1 = if (i < parts1.size) parts1[i] else 0
            val p2 = if (i < parts2.size) parts2[i] else 0
            if (p1 != p2) return if (p1 > p2) 1 else -1
        }
        return 0
    }

    companion object {
        @Volatile private var instance: UpdateChecker? = null

        fun getInstance(preferencesManager: PreferencesManager): UpdateChecker {
            return instance ?: synchronized(this) {
                instance ?: UpdateChecker(preferencesManager).also { instance = it }
            }
        }
    }
}
