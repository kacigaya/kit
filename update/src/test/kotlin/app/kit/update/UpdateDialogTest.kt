package app.kit.update

import android.app.Dialog
import androidx.activity.ComponentActivity
import androidx.activity.ComponentDialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

private val Strings = UpdateStrings(
    title = { "Kit $it is ready" },
    message = "You have version 1.0.0. The update keeps your data.",
    update = "Update",
    install = "Install",
    tryAgain = "Try again",
    later = "Later",
    cancel = "Cancel",
    downloading = { "Downloading… $it%" },
    failed = "Could not download the update. Check your connection and try again.",
)

private val Release = AppUpdate("1.1.0", "", "apk", "sums")

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class UpdateDialogTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var dismissed = 0

    private fun show(initial: UpdateState) {
        val state = mutableStateOf(initial)
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                UpdateDialog(state.value, Strings, ColorPainter(Color.Black), onUpdate = {}, onDismiss = { dismissed++ })
            }
        }
        compose.waitForIdle()
    }

    private fun pressBack(): Dialog {
        val dialog = requireNotNull(ShadowDialog.getLatestDialog()) as ComponentDialog
        dialog.onBackPressed()
        compose.waitForIdle()
        return dialog
    }

    @Test
    fun backDoesNotDismissWhileTheVerifiedApkWaits() {
        show(UpdateState.Ready(Release, File("x.apk")))
        val dialog = pressBack()
        assertEquals(0, dismissed)
        assertTrue(dialog.isShowing)
    }

    @Test
    fun backDismissesWhenAvailable() {
        show(UpdateState.Available(Release))
        pressBack()
        assertEquals(1, dismissed)
    }
}
