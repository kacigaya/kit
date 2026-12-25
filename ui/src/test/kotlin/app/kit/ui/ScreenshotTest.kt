package app.kit.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val Dot = ImageVector.Builder("dot", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.White)) {
    moveTo(12f, 2f)
    arcToRelative(10f, 10f, 0f, true, true, 0f, 20f)
    arcToRelative(10f, 10f, 0f, true, true, 0f, -20f)
    close()
}.build()

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class ScreenshotTest(private val variant: String) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun variants() = listOf("light", "dark", "font200")
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(name: String, screen: Boolean = false, before: () -> Unit = {}, content: @Composable () -> Unit) {
        compose.setContent {
            KitTheme(TestBrand, if (variant == "dark") ThemeMode.Dark else ThemeMode.Light, dynamicColor = false) {
                val fontScale = if (variant == "font200") 2f else 1f
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    if (screen) {
                        Surface(Modifier.fillMaxSize()) { content() }
                    } else {
                        Surface(Modifier.fillMaxWidth().testTag("shot")) { Box(Modifier.padding(16.dp)) { content() } }
                    }
                }
            }
        }
        before()
        val node = if (screen) compose.onRoot() else compose.onNodeWithTag("shot")
        node.captureRoboImage(
            "src/test/screenshots/$name-$variant.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(
                    outputDirectoryPath = "build/outputs/roborazzi",
                    imageComparator = SimpleImageComparator(maxDistance = 0.02f),
                ),
            ),
        )
    }

    @Test
    fun backCard() {
        val input = DirectNavigationEventInput()
        val backStack = mutableStateListOf<Any>(HomeKey, DetailKey)
        compose.runOnUiThread { compose.activity.navigationEventDispatcher.addInput(input) }
        capture("back-card", screen = true, before = {
            compose.mainClock.autoAdvance = false
            compose.runOnUiThread { input.backStarted(NavigationEvent(touchY = 400f, swipeEdge = NavigationEvent.EDGE_LEFT)) }
            compose.runOnUiThread { input.backProgressed(NavigationEvent(touchY = 500f, progress = 0.5f, swipeEdge = NavigationEvent.EDGE_LEFT)) }
            compose.mainClock.advanceTimeBy(100)
        }) {
            val backCard = rememberBackCard { backStack.size }
            val pageCard = remember(backCard) { NavEntryDecorator<Any> { entry -> BackCardPage(backCard) { entry.Content() } } }
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), pageCard),
                predictivePopTransitionSpec = { BackCardTransform },
                entryProvider = entryProvider {
                    entry<HomeKey> { Text("Home", Modifier.padding(24.dp), style = MaterialTheme.typography.headlineMedium) }
                    entry<DetailKey> {
                        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                            Text("Detail", Modifier.fillMaxSize().padding(24.dp), style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                },
            )
        }
    }

    @Test
    fun floatingNavBar() = capture("floating-nav-bar") {
        val tab: @Composable () -> Unit = { Icon(rememberVectorPainter(Dot), null) }
        FloatingNavBar(listOf(Triple("now", "Now", tab), Triple("radar", "Radar", tab), Triple("alerts", "Alerts", tab)), "now", {})
    }

    @Test
    fun skeleton() = capture("skeleton") {
        Skeleton("Loading") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Bone(Modifier.size(40.dp))
                    Column {
                        TextBone(MaterialTheme.typography.titleMedium, Modifier.width(160.dp))
                        TextBone(MaterialTheme.typography.bodyMedium, Modifier.width(220.dp))
                    }
                }
                Bone(Modifier.fillMaxWidth().height(120.dp), MaterialTheme.shapes.large)
            }
        }
    }

    @Test
    fun statusMessage() = capture("status-message") {
        StatusMessage(
            title = "No connection",
            modifier = Modifier.height(400.dp),
            icon = rememberVectorPainter(Dot),
            body = "Check your network, then try again.",
            actionLabel = "Retry",
            onAction = {},
            iconShape = MaterialShapes.Cookie9Sided.toShape(),
        )
    }

    @Test
    fun statusMessageLoading() = capture("status-message-loading") {
        StatusMessage("No connection", body = "Check your network, then try again.", actionLabel = "Connecting", onAction = {}, actionLoading = true)
    }

    @Test
    fun loadingPane() = capture("loading-pane") {
        LoadingPane("Loading", Modifier.height(160.dp))
    }

    @Test
    fun settingsRows() = capture("settings") {
        SettingsGroup(title = "General") {
            SettingsRow("Language", summary = "English", icon = rememberVectorPainter(Dot), index = 0, count = 4, onClick = {})
            SettingsRow("Alerts", summary = "Rain and severe weather", icon = rememberVectorPainter(Dot), index = 1, count = 4, checked = true, onCheckedChange = {})
            SettingsRow("Reminders", summary = "Off", icon = rememberVectorPainter(Dot), index = 2, count = 4, checked = false, onCheckedChange = {})
            SettingsRow("Sync", summary = "Needs an account", icon = rememberVectorPainter(Dot), index = 3, count = 4, enabled = false, onClick = {})
        }
    }

    @Test
    fun settingsRowsWithIconTiles() = capture("settings-icon-tiles") {
        SettingsGroup {
            SettingsRow("Language", icon = rememberVectorPainter(Dot), index = 0, count = 3, plainIcon = false, onClick = {})
            SettingsRow("Storage", summary = "12 MB", index = 1, count = 3)
            SettingsRow("Offline mode", summary = "Watch without a connection", icon = rememberVectorPainter(Dot), index = 2, count = 3, enabled = false, plainIcon = false, checked = true, onCheckedChange = {})
        }
    }

    @Test
    fun choiceButtons() = capture("choice-buttons") {
        val dot = rememberVectorPainter(Dot)
        ChoiceButtons(listOf(Choice("Walk", dot), Choice("Bike", dot), Choice("Car", dot)), selected = 1, onSelect = {})
    }

    @Test
    fun themePicker() = capture("theme-picker") {
        val dot = rememberVectorPainter(Dot)
        ThemePicker(ThemeMode.Dark, {}, title = "Theme", label = { it.name }, icon = { dot })
    }

    @Test
    fun appearanceSettings() = capture("appearance-settings") {
        val dot = rememberVectorPainter(Dot)
        SettingsGroup(title = "Appearance") {
            ThemePicker(ThemeMode.System, {}, title = "Theme", label = { it.name }, icon = { dot }, index = 0, count = 3)
            DynamicColorRow(true, {}, title = "Dynamic color", summary = "Colors from your wallpaper", icon = dot, index = 1, count = 3)
            LanguageRow(title = "Language", summary = { language, _ -> "$language · follows the device" }, icon = dot, index = 2, count = 3, openIcon = dot)
        }
    }

    @Test
    fun sectionTitle() = capture("section-title") { SectionTitle("Appearance") }

    @Test
    fun iconTile() = capture("icon-tile") {
        val dot = rememberVectorPainter(Dot)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconTile(dot)
            IconTile(dot, Modifier.size(40.dp), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }

    @Test
    fun aboutScreen() = capture("about-screen", screen = true) {
        val dot = rememberVectorPainter(Dot)
        AboutScreen(
            title = "About",
            appName = "Kit",
            version = "Version 1.0.0",
            backIcon = dot,
            backLabel = "Back",
            onBack = {},
            action = {
                AboutWhatsNewButton("What's new", dot, {}, menu = AboutMenu("More version options", dot, listOf(AboutMenuItem("Check for updates") {})))
            },
            appIcon = dot,
        ) {
            item {
                SettingsGroup(title = "Credits") {
                    AboutLinkRow("Source code", "github.com/kacigaya/kit", dot, {}, icon = dot, index = 0, count = 4)
                    AboutLinkRow("Report an issue", "github.com/kacigaya/kit/issues", dot, {}, icon = dot, index = 1, count = 4)
                    AboutLinkRow("Privacy", "What the app stores and sends", dot, {}, icon = dot, index = 2, count = 4)
                    AboutLinkRow("Allo", "SIL Open Font License 1.1", dot, {}, icon = dot, index = 3, count = 4)
                }
            }
        }
    }

    @Test
    fun aboutDeveloperRow() = capture("about-developer-row") {
        val dot = rememberVectorPainter(Dot)
        AboutDeveloperRow("Gaya KACI", "github.com/kacigaya", ColorPainter(Color(0xFF3D5A98)), dot, {})
    }

    @Test
    fun licensesScreen() = capture("licenses-screen", screen = true, before = { compose.onNodeWithText("Media3").performClick() }) {
        val dot = rememberVectorPainter(Dot)
        LicensesScreen(
            title = "Licenses",
            subtitle = "5 open-source components",
            groups = listOf(
                LicenseGroup(
                    "Apache License 2.0",
                    listOf(
                        LicenseEntry("Jetpack Compose and Material 3", "BOM 2026.12.00"),
                        LicenseEntry("Media3", "1.11.1"),
                        LicenseEntry("Room", "2.8.5"),
                    ),
                    "You can use, change and share it. Keep the copyright and license notices.",
                ),
                LicenseGroup("GNU GPL 3.0", listOf(LicenseEntry("NewPipe Extractor", "v0.27.1"))),
                LicenseGroup("SIL Open Font License 1.1", listOf(LicenseEntry("Allo", "Typeface"))),
            ),
            onOpen = { _, _ -> },
            openIcon = dot,
            backIcon = dot,
            backLabel = "Back",
            onBack = {},
            search = LicenseSearch("Search components", dot, "Clear search", dot, { "$it of 5 components" }, "No component found"),
            details = LicenseDetails(dot, "Read license", "Website") { _, _ -> },
        )
    }

    @Test
    fun licenseTextScreen() = capture("license-text-screen", screen = true) {
        val dot = rememberVectorPainter(Dot)
        LicenseTextScreen(
            title = "Media3",
            subtitle = "Apache License 2.0",
            paragraphs = listOf(
                "Apache License\nVersion 2.0, January 2004\nhttp://www.apache.org/licenses/",
                "TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION",
                "1. Definitions.",
                "\"License\" shall mean the terms and conditions for use, reproduction, and distribution as defined by Sections 1 through 9 of this document.",
                "\"Licensor\" shall mean the copyright owner or entity authorized by the copyright owner that is granting the License.",
            ),
            backIcon = dot,
            backLabel = "Back",
            onBack = {},
        )
    }
}
