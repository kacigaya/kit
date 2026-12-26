package app.kit.update

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException

private const val DOWNLOADS = "https://github.com/kacigaya/muzik/releases/download"
private val Source = UpdateSource("kacigaya", "muzik", "Muzik/test") { "muzik-$it.apk" }

private fun release(tag: String, draft: Boolean = false, host: String = DOWNLOADS, body: String = "Notes ${tag.removePrefix("v")}"): String {
    val version = tag.removePrefix("v")
    return """{"tag_name":"$tag","draft":$draft,"body":"$body","assets":[
        {"name":"muzik-$version.apk","browser_download_url":"$host/$tag/muzik-$version.apk"},
        {"name":"SHA256SUMS.txt","browser_download_url":"$host/$tag/SHA256SUMS.txt"}]}"""
}

private fun response(code: Int, body: String = "", headers: Map<String, List<String>> = emptyMap()) =
    HttpResponse(code, headers, body.length.toLong(), body.byteInputStream())

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GitHubUpdatesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun picksTheNewestStableReleaseAboveTheInstalledVersion() {
        val json = "[${release("v0.6.0")},${release("v0.10.0-alpha.1")},${release("v0.9.0")},${release("v0.11.0", draft = true)},${release("0.12.0")}]"
        val update = newestUpdate(json, "0.6.0", Source)
        assertEquals("0.9.0", update?.version)
        assertEquals("$DOWNLOADS/v0.9.0/muzik-0.9.0.apk", update?.apkUrl)
        assertEquals("Notes 0.9.0", update?.notes)
        assertNull(newestUpdate(json, "0.9.0", Source))
    }

    @Test
    fun dropsTheInstallFooterFromTheNotes() {
        val body = "- New About page.\\r\\n\\r\\nRequires Android 8.0 or later. Install `muzik-0.9.0.apk` over the previous version. Use `SHA256SUMS.txt` to check the file."
        assertEquals("- New About page.", newestUpdate("[${release("v0.9.0", body = body)}]", "0.6.0", Source)?.notes)
    }

    @Test
    fun aReleaseWithoutNotesHasEmptyNotes() {
        val json = "[${release("v0.9.0", body = "x")}]".replace("\"body\":\"x\"", "\"body\":null")
        assertEquals("", newestUpdate(json, "0.6.0", Source)?.notes)
    }

    private fun progressOf(size: Long): List<UpdateState.Downloading> {
        val update = requireNotNull(newestUpdate("[${release("v0.9.0")}]", "0.6.0", Source))
        val updates = GitHubUpdates(context, Source) { url, _, _ ->
            if (url == update.sumsUrl) response(200, "${"a".repeat(64)}  muzik-0.9.0.apk")
            else HttpResponse(200, emptyMap(), size, "APK bytes".byteInputStream())
        }
        val states = mutableListOf<UpdateState.Downloading>()
        assertThrows(IOException::class.java) { runBlocking { updates.download(update) { states += it } } }
        assertTrue(states.all { it.update == update })
        return states
    }

    @Test
    fun reportsNoProgressWhenTheServerDoesNotSendTheSize() =
        assertEquals(listOf(null to false, null to true), progressOf(-1).map { it.progress to it.verifying })

    @Test
    fun reportsTheProgressAndThenTheCheckOfTheFile() =
        assertEquals(listOf(1f to false, null to true), progressOf(9).map { it.progress to it.verifying })

    @Test
    fun offersPreReleasesOnlyToPreReleaseInstalls() {
        val json = "[${release("v0.7.0-alpha.2")},${release("v0.7.0-beta.1")}]"
        assertNull(newestUpdate(json, "0.6.0", Source))
        assertEquals("0.7.0-beta.1", newestUpdate(json, "0.7.0-alpha.1", Source)?.version)
    }

    @Test
    fun ignoresAssetsOutsideTheRepository() {
        assertNull(newestUpdate("[${release("v0.9.0", host = "https://example.com/kacigaya/muzik/releases/download")}]", "0.6.0", Source))
        assertNull(newestUpdate("[${release("v0.9.0")}]", "not a version", Source))
        assertNull(newestUpdate("[${release("v0.9.0")}]", "0.6.0", UpdateSource("kacigaya", "velin", "Velin/test") { "muzik-$it.apk" }))
    }

    @Test
    fun readsTheChecksumForTheApk() {
        val hash = "a".repeat(64)
        val sums = "${"b".repeat(64)}  muzik-0.8.0.apk\n${hash.uppercase()} *muzik-0.9.0.apk\n"
        assertEquals(hash, expectedSha256(sums, "muzik-0.9.0.apk"))
        assertNull(expectedSha256("short  muzik-0.9.0.apk", "muzik-0.9.0.apk"))
        assertNull(expectedSha256(sums, "muzik-1.0.0.apk"))
    }

    @Test
    fun findsTheNewestVersionAcrossReleasePages() {
        val pages = mutableListOf<String>()
        val updates = GitHubUpdates(context, Source) { url, _, userAgent ->
            assertEquals("Muzik/test", userAgent)
            val page = url.substringAfter("&page=")
            pages.add(page)
            val version = if (page == "1") "v0.8.0" else "v0.9.0"
            val link = if (page == "1") mapOf("Link" to listOf("<https://api.github.com/repos/kacigaya/muzik/releases?page=2>; rel=\"next\"")) else emptyMap()
            response(200, "[${release(version)}]", link)
        }
        assertEquals("0.9.0", runBlocking { updates.latest("0.6.0") }?.version)
        assertEquals(listOf("1", "2"), pages)
    }

    @Test
    fun leavesNoFilesAfterAFailedOrCancelledDownload() {
        val dir = File(context.cacheDir, "kit-updates").apply { mkdirs() }
        val update = requireNotNull(newestUpdate("[${release("v0.9.0")}]", "0.6.0", Source))
        val updates = GitHubUpdates(context, Source) { url, _, _ ->
            when (url) {
                update.sumsUrl -> response(200, "${"a".repeat(64)}  muzik-0.9.0.apk")
                update.apkUrl -> response(302, headers = mapOf("location" to listOf("https://objects.githubusercontent.com/muzik.apk")))
                "https://objects.githubusercontent.com/muzik.apk" -> response(200, "APK bytes")
                else -> error("Unexpected URL $url")
            }
        }
        File(dir, "previous.apk").apply { writeText("previous installer file") }
        assertThrows(IOException::class.java) {
            runBlocking { updates.download(update) {} }
        }
        assertTrue(dir.listFiles().isNullOrEmpty())
        assertThrows(CancellationException::class.java) {
            runBlocking { updates.download(update) { throw CancellationException() } }
        }
        assertTrue(dir.listFiles().isNullOrEmpty())
    }

    @Test
    fun refusesForeignRedirectsAndAssetUrls() {
        val update = requireNotNull(newestUpdate("[${release("v0.9.0")}]", "0.6.0", Source))
        val fetched = mutableListOf<String>()
        val updates = GitHubUpdates(context, Source) { url, _, _ ->
            fetched.add(url)
            when (url) {
                update.sumsUrl -> response(302, headers = mapOf("Location" to listOf("https://example.com/SHA256SUMS.txt")))
                else -> error("Unexpected URL $url")
            }
        }
        val redirect = assertThrows(IOException::class.java) { runBlocking { updates.download(update) {} } }
        assertEquals("Invalid update redirect.", redirect.message)
        val foreign = update.copy(apkUrl = "https://example.com/muzik-0.9.0.apk")
        val invalid = assertThrows(IOException::class.java) { runBlocking { updates.download(foreign) {} } }
        assertEquals("Invalid update.", invalid.message)
        assertEquals(listOf(update.sumsUrl), fetched)
    }

    @Test
    fun refusesEveryUnsafeRedirect() {
        val update = requireNotNull(newestUpdate("[${release("v0.9.0")}]", "0.6.0", Source))
        listOf("http://objects.githubusercontent.com/x", "https://objects.githubusercontent.com:8443/x", "https://user@objects.githubusercontent.com/x", "/x", null).forEach { location ->
            val updates = GitHubUpdates(context, Source) { url, _, _ ->
                when (url) {
                    update.sumsUrl -> response(302, headers = if (location == null) emptyMap() else mapOf("Location" to listOf(location)))
                    else -> error("Unexpected URL $url")
                }
            }
            val error = assertThrows(IOException::class.java) { runBlocking { updates.download(update) {} } }
            assertEquals(location.toString(), "Invalid update redirect.", error.message)
        }
    }

    @Test
    fun httpFetchRefusesPlainHttp() {
        assertThrows(IOException::class.java) { httpFetch("http://example.com/releases", "text/plain", "Kit/test") }
    }
}
