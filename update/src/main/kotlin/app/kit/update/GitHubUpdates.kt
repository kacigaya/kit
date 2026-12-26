package app.kit.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Build
import androidx.core.content.FileProvider
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Where an app publishes its releases: `github.com/<owner>/<repo>` with tags `v<version>`, each with
 * the APK [apkName] of its version and the checksum file [sumsName] in `sha256sum` format.
 */
class UpdateSource(
    val owner: String,
    val repo: String,
    val userAgent: String,
    val sumsName: String = "SHA256SUMS.txt",
    val apkName: (version: String) -> String,
) {
    internal val releases = "https://api.github.com/repos/$owner/$repo/releases?per_page=20"
    internal val downloads = "https://github.com/$owner/$repo/releases/download/"
}

/** A release newer than the installed version, with its notes and the URLs of its APK and checksum file. */
data class AppUpdate(val version: String, val notes: String, val apkUrl: String, val sumsUrl: String)

private const val MAX_APK_BYTES = 200L * 1024 * 1024
private const val MAX_TEXT_BYTES = 1024 * 1024
private val RELEASE_TAG = Regex("""v?(\d{1,5})\.(\d{1,5})\.(\d{1,5})(?:-(alpha|beta|rc)\.(\d{1,5}))?""")
private val SHA256 = Regex("[0-9a-f]{64}")
private val ASSET_HOSTS = setOf("objects.githubusercontent.com", "release-assets.githubusercontent.com")

private fun versionKey(version: String): List<Int>? {
    val (major, minor, patch, stage, number) = RELEASE_TAG.matchEntire(version)?.destructured ?: return null
    val rank = when (stage) {
        "alpha" -> 0
        "beta" -> 1
        "rc" -> 2
        else -> 3
    }
    return listOf(major.toInt(), minor.toInt(), patch.toInt(), rank, number.toIntOrNull() ?: 0)
}

private val keyOrder = Comparator<List<Int>> { a, b -> a.zip(b).map { (x, y) -> x.compareTo(y) }.firstOrNull { it != 0 } ?: 0 }

internal fun newestUpdate(releasesJson: String, current: String, source: UpdateSource): AppUpdate? {
    val installed = versionKey(current) ?: return null
    val releases = JSONArray(releasesJson)
    return (0 until releases.length()).asSequence().map { releases.getJSONObject(it) }
        .filter { !it.optBoolean("draft") }
        .mapNotNull { release ->
            val tag = release.optString("tag_name")
            val key = versionKey(tag)?.takeIf { tag.startsWith("v") } ?: return@mapNotNull null
            if (installed[3] == 3 && key[3] != 3) return@mapNotNull null
            if (keyOrder.compare(key, installed) <= 0) return@mapNotNull null
            val assets = release.optJSONArray("assets") ?: return@mapNotNull null
            fun asset(name: String) = (0 until assets.length()).map { assets.getJSONObject(it) }
                .firstOrNull { it.optString("name") == name }?.optString("browser_download_url")
                ?.takeIf { it == "${source.downloads}$tag/$name" }
            val version = tag.removePrefix("v")
            val apk = asset(source.apkName(version)) ?: return@mapNotNull null
            val sums = asset(source.sumsName) ?: return@mapNotNull null
            val notes = (if (release.isNull("body")) "" else release.optString("body")).lines().filterNot { it.startsWith("Requires Android") }.joinToString("\n").trim()
            key to AppUpdate(version, notes.take(4_000), apk, sums)
        }
        .maxWithOrNull(compareBy(keyOrder) { it.first })?.second
}

internal fun expectedSha256(sums: String, file: String): String? = sums.lineSequence()
    .map { it.trim().split(Regex("\\s+")) }
    .firstOrNull { it.size == 2 && it[1].removePrefix("*") == file }
    ?.get(0)?.lowercase()?.takeIf(SHA256::matches)

internal class HttpResponse(
    val code: Int,
    private val headers: Map<String, List<String>>,
    val contentLength: Long,
    val body: InputStream,
    private val onClose: () -> Unit = {},
) : Closeable {
    val isSuccessful get() = code in 200..299
    val isRedirect get() = code in setOf(300, 301, 302, 303, 307, 308)
    fun headers(name: String): List<String> = headers.filterKeys { it.equals(name, ignoreCase = true) }.values.flatten()
    fun header(name: String): String? = headers(name).firstOrNull()
    fun text(): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (out.size() < MAX_TEXT_BYTES) {
            val count = body.read(buffer, 0, minOf(buffer.size, MAX_TEXT_BYTES - out.size()))
            if (count < 0) break
            out.write(buffer, 0, count)
        }
        return out.toString(Charsets.UTF_8.name())
    }
    override fun close() {
        body.close()
        onClose()
    }
}

internal typealias Fetch = (url: String, accept: String, userAgent: String) -> HttpResponse

internal fun httpFetch(url: String, accept: String, userAgent: String): HttpResponse {
    if (!url.startsWith("https://")) throw IOException("Not an HTTPS URL.")
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.instanceFollowRedirects = false
    connection.connectTimeout = 15_000
    connection.readTimeout = 15_000
    connection.setRequestProperty("User-Agent", userAgent)
    connection.setRequestProperty("Accept", accept)
    try {
        val code = connection.responseCode
        val stream = (if (code >= 400) connection.errorStream else connection.inputStream) ?: ByteArrayInputStream(ByteArray(0))
        val headers = connection.headerFields.filterKeys { it != null }
        return HttpResponse(code, headers, connection.contentLengthLong, stream) { connection.disconnect() }
    } catch (cause: IOException) {
        connection.disconnect()
        throw cause
    }
}

class UpdateFileProvider : FileProvider()

/** Reads GitHub releases and hands a verified APK to the system installer. Android refuses an update signed with another key. */
internal class GitHubUpdates(context: Context, private val source: UpdateSource, private val fetch: Fetch = ::httpFetch) {
    private val context = context.applicationContext
    private val dir get() = File(context.cacheDir, "kit-updates")

    fun clearCache() {
        dir.deleteRecursively()
    }

    suspend fun latest(current: String): AppUpdate? = withContext(Dispatchers.IO) {
        var page = 1
        var newest: AppUpdate? = null
        do {
            ensureActive()
            val more = get("${source.releases}&page=$page", "application/vnd.github+json", asset = false).use { response ->
                val candidate = newestUpdate(response.text(), current, source)
                if (candidate != null && isNewer(candidate, newest)) newest = candidate
                response.headers("Link").any { it.contains("rel=\"next\"") }
            }
            page++
        } while (more && page <= 10)
        newest
    }

    private fun isNewer(candidate: AppUpdate, previous: AppUpdate?): Boolean =
        previous == null || keyOrder.compare(
            requireNotNull(versionKey(candidate.version)),
            requireNotNull(versionKey(previous.version)),
        ) > 0

    suspend fun download(update: AppUpdate, progress: suspend (UpdateState.Downloading) -> Unit): File {
        var pending: File? = null
        try {
            return withContext(Dispatchers.IO) {
                val name = source.apkName(update.version)
                val base = "${source.downloads}v${update.version}/"
                if (!RELEASE_TAG.matches("v${update.version}") ||
                    update.sumsUrl != "$base${source.sumsName}" || update.apkUrl != "$base$name"
                ) throw IOException("Invalid update.")
                dir.deleteRecursively()
                dir.mkdirs()
                val expected = get(update.sumsUrl, "text/plain", asset = true).use { expectedSha256(it.text(), name) }
                    ?: throw IOException("No checksum for $name.")
                ensureActive()
                val digest = MessageDigest.getInstance("SHA-256")
                val file = get(update.apkUrl, "application/octet-stream", asset = true).use { response ->
                    val total = response.contentLength
                    if (total > MAX_APK_BYTES) throw IOException("The update is too large.")
                    ensureActive()
                    val target = File.createTempFile("${source.repo}-", ".apk", dir).also { pending = it }
                    var read = 0L
                    response.body.use { input ->
                        target.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            var shown: Int? = null
                            while (true) {
                                ensureActive()
                                val count = input.read(buffer)
                                ensureActive()
                                if (count < 0) break
                                read += count
                                if (read > MAX_APK_BYTES) throw IOException("The update is too large.")
                                digest.update(buffer, 0, count)
                                output.write(buffer, 0, count)
                                val percent = if (total > 0) (read * 100 / total).toInt().coerceAtMost(100) else -1
                                if (percent != shown) {
                                    shown = percent
                                    progress(UpdateState.Downloading(update, if (percent < 0) null else percent / 100f))
                                }
                            }
                        }
                    }
                    target
                }
                progress(UpdateState.Downloading(update, null, verifying = true))
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                if (actual != expected) throw IOException("The downloaded update did not pass its checks.")
                val info = context.packageManager.getPackageArchiveInfo(file.path, 0)
                if (info == null || info.packageName != context.packageName || info.versionCode() <= installedVersionCode()) {
                    throw IOException("The downloaded update did not pass its checks.")
                }
                file
            }
        } catch (cause: Throwable) {
            pending?.delete()
            throw cause
        }
    }

    fun install(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.kit.updates", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun installedVersionCode() = context.packageManager.getPackageInfo(context.packageName, 0).versionCode()

    @Suppress("DEPRECATION")
    private fun PackageInfo.versionCode(): Long = if (Build.VERSION.SDK_INT >= 28) longVersionCode else versionCode.toLong()

    private fun get(url: String, accept: String, asset: Boolean): HttpResponse {
        var response = fetch(url, accept, source.userAgent)
        if (asset && response.isRedirect) {
            val location = response.use { it.header("Location") }
            val redirect = try {
                location?.let { URI(url).resolve(it) }
            } catch (_: URISyntaxException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
            if (redirect == null || redirect.scheme != "https" || redirect.port !in setOf(-1, 443) ||
                redirect.rawUserInfo != null || redirect.host !in ASSET_HOSTS
            ) throw IOException("Invalid update redirect.")
            response = fetch(redirect.toString(), accept, source.userAgent)
        }
        if (!response.isSuccessful) {
            response.close()
            throw IOException("HTTP ${response.code}")
        }
        return response
    }
}
