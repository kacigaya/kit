package app.kit.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class ExpressiveTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val icon = ColorPainter(Color.Black)

    private fun show(content: @Composable () -> Unit) =
        compose.setContent { KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false, content = content) }

    @Test
    fun actionSheetClosesBeforeItRunsTheActionOnce() {
        val calls = mutableListOf<String>()
        val open = mutableStateOf(true)
        show {
            if (open.value) {
                ActionSheet(
                    title = "Night drive",
                    primary = listOf(SheetAction("Play next", icon) { calls += "play" }),
                    actions = listOf(
                        SheetAction("Delete", icon, destructive = true) { calls += "delete" },
                        SheetAction("Download", icon, summary = "Not available offline", enabled = false) { calls += "download" },
                    ),
                    onDismiss = {
                        calls += "dismiss"
                        open.value = false
                    },
                )
            }
        }
        compose.onNodeWithText("Download").assertIsNotEnabled()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Delete").performClick()
        assertEquals(emptyList<String>(), calls)
        compose.onNodeWithText("Delete").performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(listOf("dismiss", "delete"), calls)
        compose.onNodeWithText("Play next").assertDoesNotExist()
    }

    @Test
    fun confirmDialogReportsEachAnswer() {
        val calls = mutableListOf<String>()
        show { ConfirmDialog("Delete playlist?", "Its songs stay.", "Delete", "Cancel", { calls += "confirm" }, { calls += "dismiss" }) }
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("dismiss", "confirm"), calls)
    }

    @Test
    fun nameDialogConfirmsOnlyATrimmedNameWithinTheLimit() {
        val names = mutableListOf<String>()
        show {
            NameDialog("Rename", "Name", "Save", "Cancel", icon, "Clear", { names += it }, {}, initial = "Focus", limit = NameLimit(8, "Too long"))
        }
        val field = compose.onNode(hasSetTextAction()).assertIsFocused()
        compose.onNodeWithText("Save").assertIsEnabled()
        compose.onNodeWithContentDescription("Clear").performClick()
        compose.onNodeWithText("Save").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Clear").assertDoesNotExist()
        field.performTextReplacement("   ")
        field.performImeAction()
        field.performTextReplacement("Road trips")
        compose.onNodeWithText("Too long").assertIsDisplayed()
        compose.onNodeWithText("Save").assertIsNotEnabled()
        field.performImeAction()
        assertEquals(emptyList<String>(), names)
        field.performTextReplacement(" Running ")
        compose.onNodeWithText("Save").performClick()
        field.performTextReplacement("A\nrun\n")
        field.performImeAction()
        assertEquals(listOf("Running", "A run"), names)
    }

    @Test
    fun bannerRunsItsAction() {
        var taps = 0
        show { Banner("The server did not respond.", icon, title = "No update", error = true, actionLabel = "Try again", onAction = { taps++ }) }
        compose.onNodeWithText("Try again").performClick()
        assertEquals(1, taps)
    }

    @Test
    fun refreshBoxRefreshesOnAPullAndNotWhenDisabled() {
        var refreshes = 0
        val enabled = mutableStateOf(false)
        show {
            RefreshBox(refreshing = false, onRefresh = { refreshes++ }, modifier = Modifier.testTag("box"), enabled = enabled.value) {
                LazyColumn(Modifier.fillMaxSize()) { items(3) { Text("Row $it") } }
            }
        }
        compose.onNodeWithTag("box").performTouchInput { swipeDown() }
        compose.waitForIdle()
        assertEquals(0, refreshes)
        compose.runOnIdle { enabled.value = true }
        compose.onNodeWithTag("box").performTouchInput { swipeDown() }
        compose.waitForIdle()
        assertEquals(1, refreshes)
    }

    @Test
    fun radioRowSelects() {
        val selected = mutableIntStateOf(0)
        show {
            SettingsGroup(Modifier.selectableGroup()) {
                listOf("Low", "High").forEachIndexed { index, name -> RadioRow(name, index == selected.intValue, { selected.intValue = index }, index = index, count = 2) }
            }
        }
        compose.onNodeWithText("Low").assertIsSelected()
        compose.onNodeWithText("High").performClick().assertIsSelected()
        compose.onNodeWithText("Low").assertIsNotSelected()
    }

    @Test
    fun sliderRowSnapsToItsStepsAndReadsItsValueText() {
        val value = mutableFloatStateOf(4f)
        show { SliderRow("Crossfade", value.floatValue, { value.floatValue = it }, "${value.floatValue.toInt()} s", valueRange = 0f..12f, steps = 11) }
        val slider = compose.onNodeWithContentDescription("Crossfade")
        slider.assert(hasStateDescription("4 s"))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(7.2f) }
        slider.assert(hasStateDescription("7 s"))
        assertEquals(7f, value.floatValue, 0.001f)
    }

    private fun numberField(value: () -> Int, onChange: (Int) -> Unit) = show {
        NumberField("Minutes", value(), onChange, 1..90, icon, "Type the minutes", "Enter 1 to 90")
    }

    @Test
    fun numberFieldFollowsTheAppAndReportsAScroll() {
        val value = mutableIntStateOf(30)
        numberField({ value.intValue }) { value.intValue = it }
        val field = compose.onNodeWithContentDescription("Minutes")
        field.assert(hasStateDescription("30"))
        for (number in listOf(45, 30, 45)) {
            compose.runOnIdle { value.intValue = number }
            compose.waitForIdle()
            field.assert(hasStateDescription("$number"))
        }
        field.performTouchInput { down(center); moveBy(Offset(0f, -height * 0.7f)); up() }
        compose.waitForIdle()
        field.assert(hasStateDescription(value.intValue.toString()))
        assertEquals(true, value.intValue > 45)
    }

    @Test
    fun numberFieldGoesBackWhenTheAppKeepsItsValue() {
        val reported = mutableListOf<Int>()
        numberField({ 40 }) { reported += it }
        val field = compose.onNodeWithContentDescription("Minutes")
        field.performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        field.assert(hasStateDescription("40"))
        assertEquals(true, reported.max() > 41)
        assertEquals(false, 40 in reported)
    }

    @Test
    fun numberFieldReportsOnlyTypedNumbersInRange() {
        val value = mutableIntStateOf(30)
        val reported = mutableListOf<Int>()
        numberField({ value.intValue }) {
            reported += it
            value.intValue = it
        }
        compose.onNodeWithContentDescription("Type the minutes").performClick()
        val field = compose.onNode(hasSetTextAction())
        field.performTextReplacement("95")
        compose.onNodeWithText("Enter 1 to 90").assertIsDisplayed()
        field.performTextReplacement("")
        assertEquals(emptyList<Int>(), reported)
        field.performTextReplacement("7")
        compose.onNodeWithText("Enter 1 to 90").assertDoesNotExist()
        field.performImeAction()
        compose.waitForIdle()
        assertEquals(listOf(7), reported)
        compose.onNodeWithContentDescription("Minutes").assert(hasStateDescription("7"))
    }

    @Test
    fun numberFieldKeepsAChoiceThatTheAppStoresLate() {
        val value = mutableIntStateOf(30)
        val reported = mutableListOf<Int>()
        numberField({ value.intValue }) { reported += it }
        val field = compose.onNodeWithContentDescription("Minutes")
        field.performTouchInput { swipeUp() }
        compose.waitForIdle()
        val picked = reported.last()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        field.assert(hasStateDescription("30"))
        assertEquals(picked, reported.last())
        compose.runOnIdle { value.intValue = picked }
        compose.waitForIdle()
        field.assert(hasStateDescription("$picked"))
        assertEquals(picked, reported.last())
    }

    @Test
    fun numberFieldDropsATypedErrorWhenItsLayoutChanges() {
        val width = mutableStateOf(380.dp)
        show {
            Box(Modifier.width(width.value)) { NumberField("Minutes", 30, {}, 1..90, icon, "Type the minutes", "Enter 1 to 90") }
        }
        compose.onNodeWithContentDescription("Type the minutes").performClick()
        compose.onNode(hasSetTextAction()).performTextReplacement("95")
        compose.onNodeWithText("Enter 1 to 90").assertIsDisplayed()
        compose.runOnIdle { width.value = 250.dp }
        compose.waitForIdle()
        compose.onNodeWithText("Enter 1 to 90").assertDoesNotExist()
        compose.onNode(hasSetTextAction()).performImeAction()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Minutes").assert(hasStateDescription("30"))
    }

    @Test
    fun numbersOutsideTheRangeAreNotNumbers() {
        assertEquals(7, numberIn("07", 1..90))
        for (text in listOf("", "0", "91", "-5", "x", "99999999999")) assertNull(text, numberIn(text, 1..90))
    }

    @Test
    fun filterChipsToggleOneByOne() {
        val selected = mutableStateOf(emptySet<Int>())
        show { FilterChips(listOf("Downloaded", "50 songs or more"), selected.value, { selected.value = if (it in selected.value) selected.value - it else selected.value + it }) }
        compose.onNodeWithText("Downloaded").performClick()
        compose.onNodeWithText("50 songs or more").performClick()
        assertEquals(setOf(0, 1), selected.value)
        compose.onNodeWithText("Downloaded").performClick()
        assertEquals(setOf(1), selected.value)
    }

    @Test
    fun choiceMenuStaysOpenForAChoiceThatCombines() {
        val open = mutableStateOf(true)
        val calls = mutableListOf<String>()
        show {
            Box {
                ChoiceMenu(
                    open.value, { open.value = false },
                    listOf(
                        listOf(MenuChoice("Name", true) { calls += "name" }, MenuChoice("Most songs", false) { calls += "songs" }),
                        listOf(MenuChoice("Downloaded first", false, combines = true) { calls += "first" }),
                    ),
                )
            }
        }
        compose.onNodeWithText("Downloaded first").performClick()
        compose.onNodeWithText("Most songs").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Name").assertDoesNotExist()
        assertEquals(listOf("first", "songs"), calls)
    }

    @Test
    fun addMenuClosesOnBackAndBeforeAnAction() {
        val open = mutableStateOf(false)
        val calls = mutableListOf<String>()
        show {
            Box(Modifier.fillMaxSize()) {
                AddMenu(open.value, { open.value = it }, listOf(AddAction("New playlist", icon) { calls += "new, open ${open.value}" }, AddAction("Import", icon) {}), icon, "Add")
            }
        }
        compose.onNodeWithContentDescription("Add").performClick()
        compose.waitForIdle()
        assertEquals(true, open.value)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(false, open.value)
        compose.onNodeWithContentDescription("Add").performClick()
        compose.onNodeWithText("New playlist").performClick()
        assertEquals(listOf("new, open false"), calls)
    }

    @Test
    fun addMenuClosesOnATapOutsideThatDoesNothingElse() {
        val open = mutableStateOf(false)
        var rowTaps = 0
        show {
            Box(Modifier.fillMaxSize()) {
                SettingsRow("Night drive", onClick = { rowTaps++ })
                AddMenu(open.value, { open.value = it }, listOf(AddAction("New playlist", icon) {}, AddAction("Import", icon) {}), icon, "Add")
            }
        }
        compose.onNodeWithText("Night drive").performClick()
        assertEquals(1, rowTaps)
        compose.onNodeWithContentDescription("Add").performClick()
        compose.waitForIdle()
        assertEquals(true, open.value)
        compose.onNodeWithText("Night drive").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(false, open.value)
        assertEquals(1, rowTaps)
        compose.onNodeWithText("Night drive").performClick()
        assertEquals(2, rowTaps)
    }

    @Test
    fun numberFieldGrowsAsMuchAsAndroidEnlargesItsDigits() {
        val fontScale = mutableFloatStateOf(1f)
        show {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale.floatValue)) {
                NumberField("Minutes", 30, {}, 1..90, icon, "Type the minutes", "Enter 1 to 90")
            }
        }
        fun height() = compose.onNodeWithContentDescription("Minutes").fetchSemanticsNode().size.height / compose.density.density
        assertEquals(120f, height(), 0.5f)
        compose.runOnIdle { fontScale.floatValue = 2f }
        compose.waitForIdle()
        assertEquals(120f * 61.9f / 57f, height(), 0.5f)
    }

    @Test
    fun numberFieldMovesBelowALabelThatDoesNotFitBesideIt() {
        val label = "Minutes until the music stops"
        show {
            Column(Modifier.width(320.dp)) {
                NumberField("Minutes", 30, {}, 1..90, icon, "Type", "Enter 1 to 90")
                NumberField(label, 30, {}, 1..90, icon, "Type", "Enter 1 to 90")
            }
        }
        fun below(text: String) = compose.onNodeWithContentDescription(text).getBoundsInRoot().top > compose.onNodeWithText(text).getBoundsInRoot().bottom
        assertEquals(false, below("Minutes"))
        assertEquals(true, below(label))
    }

    @Test
    fun refreshButtonIgnoresTapsWhileItRefreshes() {
        val refreshing = mutableStateOf(false)
        var refreshes = 0
        show {
            RefreshButton(refreshing.value, {
                refreshes++
                refreshing.value = true
            }, icon, "Refresh")
        }
        compose.onNodeWithContentDescription("Refresh").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Refresh").assertIsNotEnabled().performClick()
        assertEquals(1, refreshes)
    }

    @Test
    fun progressRowKeepsTheHeightOfASettingsRow() {
        val fontScale = mutableFloatStateOf(1f)
        show {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale.floatValue)) {
                Column {
                    SettingsRow("Night drive", Modifier.testTag("settings"), summary = "42 songs", onClick = {})
                    ProgressRow("Night drive", { 0.4f }, "Downloading", Modifier.testTag("progress"), onClick = {})
                }
            }
        }
        for (scale in listOf(1f, 1.3f, 2f)) {
            compose.runOnIdle { fontScale.floatValue = scale }
            compose.waitForIdle()
            val heights = listOf("settings", "progress").map { compose.onNodeWithTag(it).fetchSemanticsNode().size.height }
            assertEquals("font scale $scale", heights[0].toFloat(), heights[1].toFloat(), 1f)
        }
        compose.onNodeWithContentDescription("Downloading").assertExists()
    }
}
