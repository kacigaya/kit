package app.kit.update

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class UpdateControllerTest {
    private val start = 1_700_000_000_000L
    private val update = AppUpdate("0.9.0", "Notes", "apk", "sums")
    private val source = UpdateSource("kacigaya", "muzik", "Muzik/test") { "muzik-$it.apk" }
    private val controller = UpdateController(
        ApplicationProvider.getApplicationContext<Context>(),
        CoroutineScope(Dispatchers.Main.immediate),
        source,
        "0.6.0",
    )

    @Test
    fun deletesDownloadsLeftFromAnEarlierRunOnlyForTheFirstController() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking { controller.cleanup?.join() }
        UpdateController.cacheCleared.set(false)
        val left = File(context.cacheDir, "kit-updates/left.apk").apply { parentFile?.mkdirs(); writeBytes(ByteArray(16)) }
        val first = UpdateController(context, CoroutineScope(Dispatchers.Main.immediate), source, "0.6.0")
        runBlocking { requireNotNull(first.cleanup).join() }
        assertFalse(left.exists())
        val second = File(context.cacheDir, "kit-updates/second.apk").apply { parentFile?.mkdirs(); writeBytes(ByteArray(16)) }
        assertNull(UpdateController(context, CoroutineScope(Dispatchers.Main.immediate), source, "0.6.0").cleanup)
        assertTrue(second.exists())
        second.delete()
    }

    @Test
    fun checksOncePerIntervalUnlessForcedAndOffersTheUpdate() {
        var checks = 0
        controller.latestUpdate = { checks++; update }
        assertEquals(LastCheck.Never, controller.lastCheck.value)
        controller.check(now = start)
        assertEquals(LastCheck.Done(start), controller.lastCheck.value)
        assertEquals(UpdateState.Available(update), controller.state.value)
        controller.check(now = start + UPDATE_CHECK_INTERVAL_MS - 1)
        assertEquals(1, checks)
        controller.check(now = start + 1_000, force = true)
        assertEquals(2, checks)
        controller.check(now = start + 1_000 + UPDATE_CHECK_INTERVAL_MS)
        assertEquals(3, checks)
        controller.latestUpdate = { throw IOException() }
        controller.check(now = start + 2_000, force = true)
        assertEquals(LastCheck.Failed, controller.lastCheck.value)
    }

    @Test
    fun changesStateOnTheMainThreadWithABackgroundScope() {
        val background = UpdateController(
            ApplicationProvider.getApplicationContext<Context>(),
            CoroutineScope(SupervisorJob() + Dispatchers.Default),
            source,
            "0.6.0",
        )
        val file = File.createTempFile("kit", ".apk")
        val installedOnMain = mutableListOf<Boolean>()
        background.latestUpdate = { update }
        background.downloadUpdate = { _, _ -> file }
        background.installUpdate = { installedOnMain.add(Looper.getMainLooper().isCurrentThread) }
        background.check(now = start)
        assertEquals(UpdateState.Available(update), background.state.value)
        background.install()
        assertEquals(UpdateState.Ready(update, file), background.state.value)
        assertEquals(listOf(true), installedOnMain)
        background.dismiss()
        assertFalse(file.exists())
    }

    @Test
    fun reportsAFailedDownloadAndClearsTheOfferOnDismiss() {
        controller.latestUpdate = { update }
        controller.downloadUpdate = { _, progress -> progress(UpdateState.Downloading(update, 0.5f)); throw IOException() }
        controller.check(now = start)
        controller.install()
        assertEquals(UpdateState.Failed(update), controller.state.value)
        controller.dismiss()
        assertEquals(UpdateState.None, controller.state.value)
    }

    @Test
    fun aFailedCheckDoesNotDelayTheNextAutomaticCheck() {
        var checks = 0
        controller.latestUpdate = { checks++; throw IOException() }
        controller.check(now = start)
        assertEquals(LastCheck.Failed, controller.lastCheck.value)
        controller.check(now = start + 1_000)
        assertEquals(2, checks)
    }

    @Test
    fun aVerifiedDownloadWaitsInReadyUntilDismissed() {
        var checks = 0
        val installs = mutableListOf<File>()
        val file = File.createTempFile("kit", ".apk")
        controller.latestUpdate = { checks++; update }
        controller.downloadUpdate = { _, _ -> file }
        controller.installUpdate = { installs.add(it) }
        controller.check(now = start)
        controller.install()
        assertEquals(UpdateState.Ready(update, file), controller.state.value)
        assertEquals(listOf(file), installs)
        assertTrue(file.exists())
        controller.install()
        assertEquals(UpdateState.Ready(update, file), controller.state.value)
        assertEquals(2, installs.size)
        controller.check(now = start + 1, force = true)
        assertEquals(2, checks)
        assertEquals(LastCheck.Done(start + 1), controller.lastCheck.value)
        assertEquals(UpdateState.Ready(update, file), controller.state.value)
        assertTrue(file.exists())
        controller.dismiss()
        assertEquals(UpdateState.None, controller.state.value)
        assertFalse(file.exists())
    }

    @Test
    fun aHiddenDownloadContinuesAndWaitsForTheUserToInstall() {
        val installs = mutableListOf<File>()
        val file = File.createTempFile("kit", ".apk")
        val download = CompletableDeferred<File>()
        controller.latestUpdate = { update }
        controller.downloadUpdate = { _, progress -> progress(UpdateState.Downloading(update, 0.5f)); download.await() }
        controller.installUpdate = { installs.add(it) }
        controller.show()
        assertFalse(controller.visible.value)
        controller.check(now = start)
        assertTrue(controller.visible.value)
        controller.install()
        controller.hide()
        assertEquals(UpdateState.Downloading(update, 0.5f), controller.state.value)
        download.complete(file)
        assertEquals(UpdateState.Ready(update, file), controller.state.value)
        assertFalse(controller.visible.value)
        assertEquals(emptyList<File>(), installs)
        controller.show()
        assertTrue(controller.visible.value)
        controller.install()
        assertEquals(listOf(file), installs)
        controller.dismiss()
        assertFalse(controller.visible.value)
        assertFalse(file.exists())
    }

    @Test
    fun cancelStopsTheDownloadAndOffersTheReleaseAgain() {
        val download = CompletableDeferred<File>()
        controller.latestUpdate = { update }
        controller.downloadUpdate = { _, _ -> download.await() }
        controller.check(now = start)
        controller.cancel()
        assertEquals(UpdateState.Available(update), controller.state.value)
        controller.install()
        controller.cancel()
        val late = File.createTempFile("kit", ".apk")
        download.complete(late)
        assertEquals(UpdateState.Available(update), controller.state.value)
        assertTrue(controller.visible.value)
        late.delete()
    }

    @Test
    fun aLaterCheckOffersAHiddenReleaseAgain() {
        val newer = update.copy(version = "1.0.0")
        controller.latestUpdate = { update }
        controller.check(now = start)
        controller.hide()
        assertEquals(UpdateState.Available(update), controller.state.value)
        controller.latestUpdate = { newer }
        controller.check(now = start + UPDATE_CHECK_INTERVAL_MS)
        assertEquals(UpdateState.Available(newer), controller.state.value)
        assertTrue(controller.visible.value)
    }

    @Test
    fun aMissingVerifiedFileIsDownloadedAgain() {
        var downloads = 0
        val installs = mutableListOf<File>()
        controller.latestUpdate = { update }
        controller.downloadUpdate = { _, _ -> downloads++; File.createTempFile("kit", ".apk") }
        controller.installUpdate = { installs.add(it) }
        controller.check(now = start)
        controller.install()
        val first = (controller.state.value as UpdateState.Ready).file
        assertEquals(1, downloads)
        first.delete()
        controller.install()
        val second = (controller.state.value as UpdateState.Ready).file
        assertEquals(2, downloads)
        assertEquals(UpdateState.Ready(update, second), controller.state.value)
        assertEquals(listOf(first, second), installs)
        controller.dismiss()
        assertFalse(second.exists())
    }

    @Test
    fun aLaterLaunchOffersTheReleaseAgainWithinTheInterval() {
        var checks = 0
        fun launch() = UpdateController(
            ApplicationProvider.getApplicationContext<Context>(), CoroutineScope(Dispatchers.Main.immediate), source, "0.6.0",
        ).also { it.latestUpdate = { checks++; update } }
        launch().check(now = start)
        val next = launch()
        next.check(now = start + 1_000)
        assertEquals(UpdateState.Available(update), next.state.value)
        assertTrue(next.visible.value)
        next.dismiss()
        next.check(now = start + 2_000)
        assertEquals(UpdateState.None, next.state.value)
        assertEquals(2, checks)
        val updated = launch()
        updated.latestUpdate = { checks++; null }
        updated.check(now = start + 3_000)
        launch().check(now = start + 4_000)
        assertEquals(3, checks)
    }

    @Test
    fun aNewDownloadHasNoProgressUntilTheSizeIsKnown() {
        val download = CompletableDeferred<File>()
        controller.latestUpdate = { update }
        controller.downloadUpdate = { _, _ -> download.await() }
        controller.check(now = start)
        controller.install()
        assertEquals(UpdateState.Downloading(update, null), controller.state.value)
        controller.cancel()
    }
}
