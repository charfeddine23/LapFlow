package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val apkName: String?,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long?,
    val publishedAt: String
)

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(val currentVersion: String, val latestRelease: GitHubReleaseInfo?) : AppUpdateStatus
    data class UpdateAvailable(val currentVersion: String, val latestRelease: GitHubReleaseInfo) : AppUpdateStatus
    data class Error(val message: String) : AppUpdateStatus
}

object AppUpdateChecker {

    const val REPO_OWNER = "charfeddine23"
    const val REPO_NAME = "LapFlow"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    suspend fun checkLatestRelease(): AppUpdateStatus = withContext(Dispatchers.IO) {
        val currentVersion = BuildConfig.VERSION_NAME
        runCatching {
            val connection = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LapFlow-Android/${BuildConfig.VERSION_NAME}")
            }

            try {
                val code = connection.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return@withContext AppUpdateStatus.UpToDate(currentVersion, null)
                }
                if (code !in 200..299) {
                    return@withContext AppUpdateStatus.Error("GitHub API returned HTTP $code")
                }

                val bodyText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(bodyText)
                val tag = json.optString("tag_name", "").trim()
                val normalizedRemote = normalizeVersion(tag)
                val releaseTitle = json.optString("name", tag)
                val releaseNotes = json.optString("body", "")
                val htmlUrl = json.optString("html_url", RELEASES_PAGE_URL)
                val publishedAt = json.optString("published_at", "")

                var apkName: String? = null
                var apkDownloadUrl: String? = null
                var apkSizeBytes: Long? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkName = name
                            apkDownloadUrl = asset.optString("browser_download_url", "").takeIf { it.isNotBlank() }
                            apkSizeBytes = asset.optLong("size", 0L).takeIf { it > 0L }
                            break
                        }
                    }
                }

                val releaseInfo = GitHubReleaseInfo(
                    tagName = tag.ifBlank { "v$currentVersion" },
                    versionName = normalizedRemote,
                    releaseTitle = releaseTitle,
                    releaseNotes = releaseNotes,
                    releasePageUrl = htmlUrl,
                    apkName = apkName,
                    apkDownloadUrl = apkDownloadUrl,
                    apkSizeBytes = apkSizeBytes,
                    publishedAt = publishedAt
                )

                if (isNewerVersion(normalizedRemote, currentVersion)) {
                    AppUpdateStatus.UpdateAvailable(currentVersion, releaseInfo)
                } else {
                    AppUpdateStatus.UpToDate(currentVersion, releaseInfo)
                }
            } finally {
                connection.disconnect()
            }
        }.getOrElse { err ->
            AppUpdateStatus.Error(err.localizedMessage ?: "Unable to reach GitHub Releases")
        }
    }

    fun normalizeVersion(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
    }

    fun isNewerVersion(remoteRaw: String, localRaw: String): Boolean {
        val remoteParts = normalizeVersion(remoteRaw).split(".").map { it.toIntOrNull() ?: 0 }
        val localParts = normalizeVersion(localRaw).split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    fun openReleasePage(context: Context, url: String = RELEASES_PAGE_URL) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
