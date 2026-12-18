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
    const val UPDATE_CONFIG_URL =
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/update.json"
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
        fetchFromUpdateConfig(currentVersion) ?: fetchFromGithubReleasesApi(currentVersion)
    }

    private fun fetchFromUpdateConfig(currentVersion: String): AppUpdateInfo? {
        val minuteBucket = System.currentTimeMillis() / 60_000L
        val body = fetchUrlText("$UPDATE_CONFIG_URL?t=$minuteBucket") ?: return null
        return parseUpdateConfigJson(body, currentVersion)
    }

    private fun fetchFromGithubReleasesApi(currentVersion: String): AppUpdateInfo? {
        val body = fetchUrlText(
            url = LATEST_RELEASE_API_URL,
            acceptHeader = "application/vnd.github+json"
        ) ?: return null
        return parseGithubReleaseJson(body, currentVersion)
    }

    private fun fetchUrlText(
        url: String,
        acceptHeader: String = "application/json"
    ): String? = runCatching {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 5000
            useCaches = false
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("Accept", acceptHeader)
            setRequestProperty("User-Agent", "PermissionsScanner-Android/${BuildConfig.VERSION_NAME}")
        }
        try {
            if (connection.responseCode !in 200..299) return@runCatching null
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    fun parseUpdateConfigJson(
        json: String,
        currentVersion: String
    ): AppUpdateInfo? {
        val obj = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val rawVersion = obj.optString("latest_version", "")
            .ifBlank { obj.optString("version", "") }
            .trim()
        if (rawVersion.isEmpty()) return null

        val cleanLatest = normalizeVersionLabel(rawVersion)
        val title = obj.optString("title", "").trim().ifEmpty { "v$cleanLatest" }
        val notes = obj.optString("notes", "")
            .ifBlank { obj.optString("release_notes", "") }
            .trim()
        val downloadUrl = safeHttpUrl(
            candidate = obj.optString("download_url", "").trim(),
            fallback = RELEASES_PAGE_URL
        )

        val combinedText = "$title\n$notes".lowercase()
        val isMandatory = obj.optBoolean("mandatory", false) ||
            mandatoryKeywords.any { it in combinedText }
        val isNewer = isNewerVersion(remoteTag = rawVersion, currentVersion = currentVersion)

        return AppUpdateInfo(
            latestVersion = cleanLatest,
            releaseTitle = title,
            releaseNotes = notes,
            releaseUrl = downloadUrl,
            isMandatory = isMandatory,
            isUpdateAvailable = isNewer
        )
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
        val htmlUrl = safeHttpUrl(
            candidate = obj.optString("html_url", "").trim(),
            fallback = LATEST_RELEASE_PAGE_URL
        )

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

    private fun safeHttpUrl(candidate: String, fallback: String): String {
        val lower = candidate.lowercase()
        return if (lower.startsWith("https://") || lower.startsWith("http://")) {
            candidate
        } else {
            fallback
        }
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
