package app.kit.ui

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class NavigationAndPickersTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val icon = ColorPainter(Color.Black)
    private val calls = mutableListOf<String>()

    private fun show(content: @Composable () -> Unit) =
        compose.setContent { KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false, content = content) }

    @Test
    fun backClosesTheAddMenuBeforeItLeavesThePage() {
        val open = mutableStateOf(true)
        show {
            BackHandler { calls += "leave" }
            Box(Modifier.fillMaxSize()) { AddMenu(open.value, { open.value = it }, listOf(AddAction("New playlist", icon) {}), icon, "Add") }
        }
        fun back() {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        back()
        assertEquals(false, open.value)
        assertEquals(emptyList<String>(), calls)
        back()
        assertEquals(listOf("leave"), calls)
    }

    @Test
    fun searchFieldReportsTheTextAndClearsIt() {
        var query by mutableStateOf("")
        show { SearchField(query, { query = it }, "Search playlists", icon, "Clear search", icon) }
        compose.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        compose.onNodeWithContentDescription("Search playlists").performTextInput("night")
        assertEquals("night", query)
        compose.onNodeWithContentDescription("Clear search").performClick()
        assertEquals("", query)
    }

    @Test
    fun splitButtonRunsItsActionAndTheActionsOfItsMenu() {
        val enabled = mutableStateOf(true)
        show {
            val menu = AboutMenu("More ways to send", icon, listOf(AboutMenuItem("Schedule send", icon) { calls += "schedule" }))
            SplitButton("Send now", { calls += "send" }, menu, icon = icon, enabled = enabled.value)
        }
        compose.onNodeWithText("Send now").performClick()
        compose.onNodeWithContentDescription("More ways to send").performClick()
        compose.onNodeWithText("Schedule send").performClick()
        compose.onNodeWithText("Schedule send").assertDoesNotExist()
        assertEquals(listOf("send", "schedule"), calls)
        compose.runOnIdle { enabled.value = false }
        compose.onNodeWithText("Send now").assertIsNotEnabled()
        compose.onNodeWithContentDescription("More ways to send").assertIsNotEnabled()
    }

    @Test
    fun selectionToolbarMovesTheActionsThatDoNotFitIntoAMenu() {
        show {
            SelectionToolbar(List(10) { SheetAction("Action $it", icon, enabled = it != 1) { calls += "$it" } })
        }
        compose.onNodeWithContentDescription("Action 0").performClick()
        compose.onNodeWithContentDescription("Action 1").assertIsNotEnabled()
        compose.onNodeWithText("Action 9").assertDoesNotExist()
        compose.onNodeWithContentDescription("More options").performClick()
        compose.onNodeWithText("Action 9").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Action 9").assertDoesNotExist()
        assertEquals(listOf("0", "9"), calls)
    }

    @Test
    fun selectionToolbarHasNoMenuWhenEveryActionFits() {
        show { SelectionToolbar(List(3) { SheetAction("Action $it", icon) {} }) }
        compose.onNodeWithContentDescription("Action 2").assertIsDisplayed()
        compose.onNodeWithContentDescription("More options").assertIsNotDisplayed()
    }

    @Test
    fun adaptiveNavigationKeepsThePageWhenTheBarBecomesARail() {
        val width = mutableIntStateOf(412)
        val selected = mutableStateOf("Library")
        lateinit var padding: PaddingValues
        show {
            val density = compose.density.density
            val window = object : WindowInfo {
                override val isWindowFocused = true
                override val containerSize get() = IntSize((width.intValue * density).toInt(), (915 * density).toInt())
            }
            CompositionLocalProvider(LocalWindowInfo provides window) {
                val tabs = listOf("Library", "Settings").map { Triple(it, it, @Composable { Icon(icon, null) }) }
                AdaptiveNavigation(tabs, selected.value, { selected.value = it }) {
                    padding = it
                    var taps by remember { mutableIntStateOf(0) }
                    TextButton({ taps++ }) { Text("Tapped $taps") }
                }
            }
        }
        compose.onNodeWithText("Tapped 0").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()
        assertEquals("Settings", selected.value)
        compose.runOnIdle { assertEquals(80.dp, padding.calculateBottomPadding()) }
        compose.runOnIdle { width.intValue = 600 }
        compose.onNodeWithText("Tapped 1").assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0.dp, padding.calculateBottomPadding()) }
        compose.onNodeWithText("Library").performClick()
        assertEquals("Library", selected.value)
    }

    @Test
    fun dateDialogReturnsTheDayAndRefusesOneThatIsNotSelectable() {
        val date = LocalDate.of(2026, 12, 27)
        val first = mutableStateOf(date)
        val picked = mutableListOf<LocalDate>()
        show { DateDialog(date, { picked += it }, { calls += "dismiss" }, "OK", "Cancel", selectable = { it >= first.value }) }
        compose.onNodeWithText("OK").performClick()
        assertEquals(listOf(date), picked)
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("dismiss"), calls)
        compose.runOnIdle { first.value = date.plusDays(1) }
        compose.onNodeWithText("OK").assertIsNotEnabled()
    }

    @Test
    fun timeDialogKeepsTheTimeWhenTheInputChanges() {
        Settings.System.putString(compose.activity.contentResolver, Settings.System.TIME_12_24, "24")
        val picked = mutableListOf<LocalTime>()
        show { TimeDialog(LocalTime.of(9, 30), { picked += it }, {}, "Choose time", "OK", "Cancel") }
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithContentDescription("Switch to text input mode", substring = true).performClick()
        compose.waitForIdle()
        assertEquals(true, compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithText("OK").assertIsEnabled().performClick()
        assertEquals(List(2) { LocalTime.of(9, 30) }, picked)
    }

    @Test
    fun statusMessageOffersASecondActionWhileTheFirstLoads() {
        show {
            StatusMessage(
                "Camera access is off", actionLabel = "Allow access", onAction = { calls += "allow" }, actionLoading = true,
                secondaryLabel = "Choose from library", onSecondary = { calls += "library" },
            )
        }
        compose.onNodeWithText("Allow access").performClick()
        compose.onNodeWithText("Choose from library").performClick()
        assertEquals(listOf("library"), calls)
        assertEquals(1, compose.onAllNodesWithText("Camera access is off").fetchSemanticsNodes().size)
    }

    @Test
    fun kitScreenShowsItsActionsInTheBar() {
        show { KitScreen("Settings", icon, "Back", { calls += "back" }, actions = { RefreshButton(false, { calls += "refresh" }, icon, "Refresh") }) {} }
        compose.onNodeWithContentDescription("Refresh").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("refresh", "back"), calls)
    }
}
