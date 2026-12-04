package br.com.antoniorafael.sidekicker.data

import br.com.antoniorafael.sidekicker.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val version: String,
    val pageUrl: String,
    val apkUrl: String?,
    val apkSize: Long = 0,
    val sha256Url: String? = null,
    val notes: String,
)

sealed interface UpdateResult {
    data class Available(val release: ReleaseInfo) : UpdateResult
    data object UpToDate : UpdateResult
    data class Failed(val message: String) : UpdateResult
}

/** Consulta o último release publicado no GitHub e compara com a versão instalada. */
object UpdateChecker {

    const val REPO_URL = "https://github.com/${BuildConfig.GITHUB_REPO}"
    const val RELEASES_URL = "$REPO_URL/releases"

    suspend fun check(currentVersion: String = BuildConfig.VERSION_NAME): UpdateResult =
        withContext(Dispatchers.IO) {
            try {
                val conn = URL("https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.setRequestProperty("User-Agent", "Sidekicker-Android")
                val code = conn.responseCode
                if (code == 404) return@withContext UpdateResult.UpToDate
                if (code !in 200..299) return@withContext UpdateResult.Failed("HTTP $code")
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val tag = json.optString("tag_name").removePrefix("v")
                val assets = json.optJSONArray("assets")
                var apk: String? = null
                var apkSize = 0L
                var sha: String? = null
                if (assets != null) for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val url = asset.optString("browser_download_url")
                    when {
                        url.endsWith(".apk") && apk == null -> { apk = url; apkSize = asset.optLong("size") }
                        url.endsWith(".apk.sha256") -> sha = url
                    }
                }
                val info = ReleaseInfo(
                    version = tag,
                    pageUrl = json.optString("html_url", RELEASES_URL),
                    apkUrl = apk,
                    apkSize = apkSize,
                    sha256Url = sha,
                    notes = json.optString("body"),
                )
                if (compareVersions(tag, currentVersion.substringBefore('-')) > 0) {
                    UpdateResult.Available(info)
                } else {
                    UpdateResult.UpToDate
                }
            } catch (e: Exception) {
                UpdateResult.Failed(e.message ?: e.javaClass.simpleName)
            }
        }

    /** Compara versões semânticas "1.2.10" x "1.2.9" numericamente. */
    fun compareVersions(a: String, b: String): Int {
        val pa = a.split('.').map { it.toIntOrNull() ?: 0 }
        val pb = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val d = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
            if (d != 0) return d
        }
        return 0
    }
}
