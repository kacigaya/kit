package app.kit.update

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import app.kit.ui.SettingsGroup
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val Dot = ImageVector.Builder("dot", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.White)) {
    moveTo(12f, 2f)
    arcToRelative(10f, 10f, 0f, true, true, 0f, 20f)
    arcToRelative(10f, 10f, 0f, true, true, 0f, -20f)
    close()
}.build()

private val Strings = UpdateStrings(
    title = { "Kit $it is ready" },
    message = "You have version 1.0.0. The update keeps your data.",
    update = "Update",
    install = "Install",
    tryAgain = "Try again",
    later = "Later",
    cancel = "Cancel download",
    downloading = { "Downloading… $it%" },
    failed = "Could not download the update. Check your connection and try again.",
    downloadingUnknown = "Downloading…",
    verifying = "Verifying download…",
    hide = "Hide, keep downloading",
)

private val Release = AppUpdate("1.1.0", "## Changes\n- New About links.\n- `ThemePicker` follows the font size.", "apk", "sums")

@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class UpdateScreenshotTest(private val variant: String) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun variants() = listOf("light", "dark", "font200")
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val options = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            outputDirectoryPath = "build/outputs/roborazzi",
            imageComparator = SimpleImageComparator(maxDistance = 0.02f),
        ),
    )

    private fun themed(content: @Composable () -> Unit) {
        if (variant == "font200") RuntimeEnvironment.setFontScale(2f)
        compose.setContent {
            KitTheme(TestBrand, if (variant == "dark") ThemeMode.Dark else ThemeMode.Light, dynamicColor = false, content = content)
        }
    }

    private fun sheet(name: String, state: UpdateState) {
        themed {
            Surface(Modifier.fillMaxSize()) {}
            UpdateSheet(state, true, Strings, rememberVectorPainter(Dot), onUpdate = {}, onCancel = {}, onHide = {})
        }
        compose.waitForIdle()
        captureScreenRoboImage("src/test/screenshots/$name-$variant.png", options)
    }

    @Test
    fun available() = sheet("update-sheet-available", UpdateState.Available(Release))

    @Test
    fun downloading() = sheet("update-sheet-downloading", UpdateState.Downloading(Release, 0.4f))

    @Test
    fun downloadingUnknown() = sheet("update-sheet-downloading-unknown", UpdateState.Downloading(Release, null))

    @Test
    fun failed() = sheet("update-sheet-failed", UpdateState.Failed(Release))

    @Test
    fun ready() = sheet("update-sheet-ready", UpdateState.Ready(Release, File("ready.apk")))

    @Test
    fun checkRow() {
        themed {
            Surface(Modifier.fillMaxWidth().testTag("shot")) {
                Box(Modifier.padding(16.dp)) {
                    val dot = rememberVectorPainter(Dot)
                    SettingsGroup {
                        @Composable
                        fun row(index: Int, status: String, state: UpdateState, checking: Boolean = false) =
                            UpdateCheckRow("Kit 1.0.0", status, checking, "Check", "Check for updates", dot, {}, state, Strings, {}, icon = dot, index = index, count = 4)
                        row(0, "Last checked 2 hours ago", UpdateState.None)
                        row(1, "Checking for updates", UpdateState.None, checking = true)
                        row(2, "Version 1.1.0 is available", UpdateState.Available(Release))
                        row(3, "Downloading 1.1.0", UpdateState.Downloading(Release, 0.4f))
                    }
                }
            }
        }
        compose.onNodeWithTag("shot").captureRoboImage("src/test/screenshots/update-check-row-$variant.png", roborazziOptions = options)
    }
}
