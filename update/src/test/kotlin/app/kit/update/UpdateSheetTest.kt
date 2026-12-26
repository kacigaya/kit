package app.kit.update

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val Strings = UpdateStrings(
    title = { "Kit $it" },
    message = "Your data stays.",
    update = "Update",
    install = "Install",
    tryAgain = "Try again",
    later = "Later",
    cancel = "Cancel",
    downloading = { "Downloading $it%" },
    failed = "The download failed.",
    hide = "Hide",
)

private val Release = AppUpdate("1.1.0", "", "apk", "sums")

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class UpdateSheetTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val calls = mutableListOf<String>()
    private val state = mutableStateOf<UpdateState>(UpdateState.Available(Release))
    private val visible = mutableStateOf(true)

    private fun showSheet() = compose.setContent {
        KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
            UpdateSheet(
                state.value, visible.value, Strings, ColorPainter(Color.Black),
                onUpdate = { calls += "update" },
                onCancel = { calls += "cancel" },
                onHide = {
                    calls += "hide"
                    visible.value = false
                },
            )
        }
    }

    @Test
    fun releaseNotesLeaveOutHeadingsAndTheInstallLine() {
        val notes = "## 1.1.0\n\n- New About links.\n- Requires Android 12 for dynamic color.\n\nRequires Android 8.0 or later. Install `kit-1.1.0.apk` over the previous version."
        assertEquals("• New About links.\n• Requires Android 12 for dynamic color.", releaseNotes(notes))
        assertEquals("", releaseNotes("Requires Android 8.0 or later."))
    }

    @Test
    fun theButtonsFollowTheState() {
        showSheet()
        compose.onNodeWithText("Update").performClick()
        compose.runOnIdle { state.value = UpdateState.Downloading(Release, 0.4f) }
        compose.onNodeWithText("Downloading 40%").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { state.value = UpdateState.Failed(Release) }
        compose.onNodeWithText("The download failed.").assertIsDisplayed()
        compose.onNodeWithText("Try again").performClick()
        compose.runOnIdle { state.value = UpdateState.Ready(Release, File("x.apk")) }
        compose.onNodeWithText("Install").performClick()
        assertEquals(listOf("update", "cancel", "update", "update"), calls)
    }

    @Test
    fun hideClosesTheSheetAndItCanOpenAgain() {
        state.value = UpdateState.Downloading(Release, 0.4f)
        showSheet()
        compose.onNodeWithText("Hide").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Kit 1.1.0").assertDoesNotExist()
        assertEquals(listOf("hide"), calls)
        compose.runOnIdle { visible.value = true }
        compose.onNodeWithText("Kit 1.1.0").assertIsDisplayed()
    }

    @Test
    fun theRowOpensTheSheetForAnOfferAndADownload() {
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                UpdateCheckRow(
                    "Kit", "Status", false, "Check", "Check for updates", ColorPainter(Color.Black), { calls += "check" },
                    state.value, Strings, { calls += "show" },
                )
            }
        }
        compose.onNodeWithText("Update").performClick()
        compose.runOnIdle { state.value = UpdateState.Downloading(Release, 0.4f) }
        compose.onNodeWithContentDescription("Downloading 40%").performClick()
        compose.runOnIdle { state.value = UpdateState.None }
        compose.onNodeWithContentDescription("Check for updates").performClick()
        assertEquals(listOf("show", "show", "check"), calls)
    }
}
