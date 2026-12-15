package app.kit.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.width
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

internal data object HomeKey
internal data object DetailKey

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class BackCardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val input = DirectNavigationEventInput()
    private val backStack = mutableStateListOf<Any>(HomeKey, DetailKey)

    @Before
    fun setUp() {
        compose.runOnUiThread { compose.activity.navigationEventDispatcher.addInput(input) }
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                val backCard = rememberBackCard { backStack.size }
                val pageCard = remember(backCard) { NavEntryDecorator<Any> { entry -> BackCardPage(backCard) { entry.Content() } } }
                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), pageCard),
                    predictivePopTransitionSpec = { BackCardTransform },
                    entryProvider = entryProvider {
                        entry<HomeKey> { Box(Modifier.fillMaxSize().testTag("home")) { Text("Home") } }
                        entry<DetailKey> { Box(Modifier.fillMaxSize().testTag("detail")) { Text("Detail") } }
                    },
                )
            }
        }
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { input.backStarted(NavigationEvent(touchY = 400f, swipeEdge = NavigationEvent.EDGE_LEFT)) }
        compose.runOnUiThread { input.backProgressed(NavigationEvent(touchY = 500f, progress = 0.5f, swipeEdge = NavigationEvent.EDGE_LEFT)) }
        compose.mainClock.advanceTimeBy(100)
        assertTrue(width("detail") < rootWidth() * 0.95f)
        assertTrue(width("home") < rootWidth() * 0.95f)
    }

    @Test
    fun commitPopsAndKeepsOldPageDuringSettle() {
        compose.runOnUiThread { input.backCompleted() }
        compose.mainClock.advanceTimeBy(200)
        assertEquals(listOf<Any>(HomeKey), backStack.toList())
        compose.onNodeWithTag("detail").assertExists()
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithTag("detail").assertDoesNotExist()
        assertEquals(rootWidth(), width("home"), 0.5f)
    }

    @Test
    fun cancelReturnsBothPages() {
        compose.runOnUiThread { input.backCancelled() }
        compose.mainClock.advanceTimeBy(1000)
        assertEquals(listOf<Any>(HomeKey, DetailKey), backStack.toList())
        assertEquals(rootWidth(), width("detail"), 0.5f)
        compose.onNodeWithTag("home").assertDoesNotExist()
    }

    private fun width(tag: String) = compose.onNodeWithTag(tag).getBoundsInRoot().width.value

    private fun rootWidth() = compose.onRoot().getBoundsInRoot().width.value
}
