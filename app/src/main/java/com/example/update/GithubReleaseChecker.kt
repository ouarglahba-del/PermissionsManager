package com.example.update

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releaseUrl: String,
    val isMandatory: Boolean,
    val isUpdateAvailable: Boolean
)

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data object Unavailable : UpdateCheckResult
}

object GithubReleaseChecker {
    const val REPO_OWNER = "ouarglahba-del"
    const val REPO_NAME = "PermissionsManager"
    const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
    const val RELEASES_PAGE_URL = "$REPO_URL/releases"
    const val LATEST_RELEASE_PAGE_URL = "$REPO_URL/releases/latest"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"

    private val mandatoryKeywords = listOf(
        "[required]",
        "[mandatory]",
        "[force]",
        "[إلزامي]",
        "[اجباري]",
        "[إجباري]",
        "تحديث إلزامي",
        "تحديث إجباري",
        "required_update",
        "force_update"
    )

    suspend fun fetchLatestRelease(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "DawatKhayr-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                if (connection.responseCode !in 200..299) return@runCatching null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                parseGithubReleaseJson(body, currentVersion)
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    fun parseGithubReleaseJson(
        json: String,
        currentVersion: String
    ): AppUpdateInfo? {
        val obj = runCatching { JSONObject(json) }.getOrNull() ?: return null
        if (obj.optBoolean("draft", false)) return null

        val rawTag = obj.optString("tag_name", "").trim()
        if (rawTag.isEmpty()) return null

        val cleanLatest = normalizeVersionLabel(rawTag)
        val releaseTitle = obj.optString("name", "").trim().ifEmpty { "v$cleanLatest" }
        val releaseNotes = obj.optString("body", "").trim()
        val htmlUrl = obj.optString("html_url", "").trim().ifEmpty { LATEST_RELEASE_PAGE_URL }

        val combinedText = "$releaseTitle\n$releaseNotes".lowercase()
        val isMandatory = mandatoryKeywords.any { it in combinedText }
        val isNewer = isNewerVersion(remoteTag = rawTag, currentVersion = currentVersion)

        return AppUpdateInfo(
            latestVersion = cleanLatest,
            releaseTitle = releaseTitle,
            releaseNotes = releaseNotes,
            releaseUrl = htmlUrl,
            isMandatory = isMandatory,
            isUpdateAvailable = isNewer
        )
    }

    fun normalizeVersionLabel(rawVersion: String): String {
        return rawVersion.trim().removePrefix("v").removePrefix("V")
    }

    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericParts(remoteTag)
        val currentParts = extractNumericParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun extractNumericParts(version: String): List<Int> {
        val cleaned = normalizeVersionLabel(version)
            .substringBefore('-')
            .substringBefore('+')
        return cleaned.split('.')
            .mapNotNull { segment ->
                segment.takeWhile { it.isDigit() }.toIntOrNull()
            }
    }
}
