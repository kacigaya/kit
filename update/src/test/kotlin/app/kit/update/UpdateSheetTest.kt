package app.kit.update

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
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
    downloadingUnknown = "Downloading",
    verifying = "Verifying",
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

    private fun announced(text: String) =
        SemanticsProperties.LiveRegion in compose.onNodeWithText(text).fetchSemanticsNode().config

    @Test
    fun anUnknownSizeShowsNoPercentAndOnlyThePercentIsNotAnnounced() {
        state.value = UpdateState.Downloading(Release, null)
        showSheet()
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertExists()
        assertEquals(true, announced("Downloading"))
        compose.runOnIdle { state.value = UpdateState.Downloading(Release, 0.4f) }
        assertEquals(false, announced("Downloading 40%"))
        compose.runOnIdle { state.value = UpdateState.Downloading(Release, null, verifying = true) }
        assertEquals(true, announced("Verifying"))
        compose.runOnIdle { state.value = UpdateState.Failed(Release) }
        assertEquals(true, announced("The download failed."))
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
