package com.pacer.app.data.update

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String
)

data class InstalledAppVersion(
    val versionCode: Int,
    val versionName: String
)

interface UpdateChecker {
    fun getInstalledVersion(context: Context): InstalledAppVersion
    suspend fun checkForUpdate(installedVersionCode: Int): AppUpdateInfo?
}

class GitHubReleaseUpdateChecker : UpdateChecker {
    override fun getInstalledVersion(context: Context): InstalledAppVersion = runCatching {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        InstalledAppVersion(
            versionCode = PackageInfoCompat.getLongVersionCode(packageInfo).toInt(),
            versionName = packageInfo.versionName ?: DEFAULT_VERSION_NAME
        )
    }.getOrDefault(
        InstalledAppVersion(
            versionCode = 1,
            versionName = DEFAULT_VERSION_NAME
        )
    )

    override suspend fun checkForUpdate(installedVersionCode: Int): AppUpdateInfo? =
        withContext(Dispatchers.IO) {
            runCatching {
                val body = fetchTextFollowingRedirects(VERSION_JSON_URL) ?: return@runCatching null
                parseUpdateJson(body, installedVersionCode)
            }.getOrNull()
        }

    private fun fetchTextFollowingRedirects(initialUrl: String): String? {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS + 1) {
            val connection = (URL(currentUrl).openConnection() as? HttpURLConnection)
                ?: return null
            connection.instanceFollowRedirects = false
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("User-Agent", "Pacer-Android")

            try {
                val code = connection.responseCode
                if (code in REDIRECT_CODES) {
                    val nextLocation = connection.getHeaderField("Location") ?: return null
                    if (!nextLocation.startsWith("https://")) return null
                    currentUrl = nextLocation
                } else if (code in 200..299) {
                    return connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    return null
                }
            } finally {
                connection.disconnect()
            }
        }
        return null
    }

    companion object {
        const val VERSION_JSON_URL =
            "https://github.com/Volpisiek/Pacer-android-app/releases/latest/download/version.json"

        private const val DEFAULT_VERSION_NAME = "0.1.0"
        private const val TIMEOUT_MS = 4_000
        private const val MAX_REDIRECTS = 5
        private val REDIRECT_CODES = setOf(
            HttpURLConnection.HTTP_MOVED_PERM,
            HttpURLConnection.HTTP_MOVED_TEMP,
            HttpURLConnection.HTTP_SEE_OTHER,
            307,
            308
        )
    }
}

private val VERSION_CODE_REGEX = Regex("\"versionCode\"\\s*:\\s*(\\d+)")
private val VERSION_NAME_REGEX = Regex("\"versionName\"\\s*:\\s*\"([^\"]+)\"")
private val APK_URL_REGEX = Regex("\"apkUrl\"\\s*:\\s*\"([^\"]+)\"")

internal fun parseUpdateJson(
    jsonText: String,
    installedVersionCode: Int
): AppUpdateInfo? {
    val remoteCode = VERSION_CODE_REGEX.find(jsonText)?.groupValues?.get(1)?.toIntOrNull()
        ?: return null
    if (remoteCode <= installedVersionCode) return null

    val remoteName = VERSION_NAME_REGEX.find(jsonText)?.groupValues?.get(1)?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return null
    val apkUrl = APK_URL_REGEX.find(jsonText)?.groupValues?.get(1)?.trim()
        ?.takeIf { it.startsWith("https://") }
        ?: return null

    return AppUpdateInfo(
        versionCode = remoteCode,
        versionName = remoteName,
        apkUrl = apkUrl
    )
}
