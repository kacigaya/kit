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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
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
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.time.LocalDate
import java.time.LocalTime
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

    private val options = RoborazziOptions(
        compareOptions = RoborazziOptions.CompareOptions(
            outputDirectoryPath = "build/outputs/roborazzi",
            imageComparator = SimpleImageComparator(maxDistance = 0.02f),
        ),
    )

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
        node.captureRoboImage("src/test/screenshots/$name-$variant.png", roborazziOptions = options)
    }

    private fun captureWindows(name: String, content: @Composable () -> Unit) {
        if (variant == "font200") RuntimeEnvironment.setFontScale(2f)
        compose.setContent {
            KitTheme(TestBrand, if (variant == "dark") ThemeMode.Dark else ThemeMode.Light, dynamicColor = false) {
                Surface(Modifier.fillMaxSize()) { content() }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("src/test/screenshots/$name-$variant.png", options)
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
    fun searchField() = capture("search-field") {
        val dot = rememberVectorPainter(Dot)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SearchField("", {}, "Search playlists", dot, "Clear search", dot)
            SearchField("Night", {}, "Search playlists", dot, "Clear search", dot)
        }
    }

    @Test
    fun splitButton() = capture("split-button") {
        val dot = rememberVectorPainter(Dot)
        val arrow = rememberVectorPainter(Dot)
        val menu = AboutMenu("More ways to send", arrow, listOf(AboutMenuItem("Schedule send", dot) {}))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SplitButton("Send now", {}, menu, icon = dot)
            SplitButton("Send now", {}, menu, tonal = true)
            SplitButton("Send now", {}, menu, icon = dot, enabled = false)
        }
    }

    @Test
    fun selectionToolbar() = capture("selection-toolbar") {
        val dot = rememberVectorPainter(Dot)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SelectionToolbar(List(4) { SheetAction("Action $it", dot, enabled = it != 2) {} })
            SelectionToolbar(List(9) { SheetAction("Action $it", dot) {} })
        }
    }

    @Composable
    private fun navigationPage() {
        val dot = rememberVectorPainter(Dot)
        val tabs = listOf("Library", "Favorites", "Settings").map { Triple(it, it, @Composable { Icon(dot, null, Modifier.size(24.dp)) }) }
        AdaptiveNavigation(tabs, "Library", {}) { SettingsGroup(Modifier.padding(16.dp)) { SettingsRow("Night drive", summary = "42 songs") } }
    }

    @Test
    fun adaptiveNavigationBar() = capture("adaptive-navigation-bar", screen = true) { navigationPage() }

    @Test
    @Config(qualifiers = "w700dp-h500dp")
    fun adaptiveNavigationRail() = capture("adaptive-navigation-rail", screen = true) { navigationPage() }

    @Test
    fun dateDialog() = captureWindows("date-dialog") {
        DateDialog(LocalDate.of(2024, 2, 14), {}, {}, "OK", "Cancel", selectable = { it >= LocalDate.of(2024, 2, 10) })
    }

    @Test
    fun timeDialog() = captureWindows("time-dialog") { TimeDialog(LocalTime.of(9, 30), {}, {}, "Choose time", "OK", "Cancel") }

    @Test
    fun statusMessageSecondary() = capture("status-message-secondary") {
        StatusMessage(
            "Camera access is off", icon = rememberVectorPainter(Dot), body = "Allow camera access, or pick an image from your library.",
            actionLabel = "Allow access", onAction = {}, secondaryLabel = "Choose from library", onSecondary = {},
        )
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
    fun licensesEmptyScreenAfterAThemeChange() {
        var dark by mutableStateOf(variant != "dark")
        capture("licenses-empty-screen", screen = true, before = {
            compose.onNode(hasSetTextAction()).performTextInput("zzz")
            compose.onNode(hasSetTextAction()).performImeAction()
            compose.onRoot().captureToImage()
            dark = !dark
        }) {
            KitTheme(TestBrand, if (dark) ThemeMode.Dark else ThemeMode.Light, dynamicColor = false) {
                val dot = rememberVectorPainter(Dot)
                LicensesScreen(
                    title = "Licenses",
                    groups = listOf(LicenseGroup("GNU GPL 3.0", listOf(LicenseEntry("NewPipe Extractor", "v0.27.1")))),
                    onOpen = { _, _ -> },
                    openIcon = dot,
                    backIcon = rememberVectorPainter(Dot),
                    backLabel = "Back",
                    onBack = {},
                    search = LicenseSearch("Search components", dot, "Clear search", rememberVectorPainter(Dot), { "$it of 1 component" }, "No component found", "Try a shorter name."),
                )
            }
        }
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

    @Test
    fun actionSheet() = captureWindows("action-sheet") {
        val dot = rememberVectorPainter(Dot)
        ActionSheet(
            title = "Night drive",
            summary = "42 songs",
            icon = dot,
            primary = rememberVectorPainter(Dot).let { listOf(SheetAction("Play next", it) {}, SheetAction("Queue", it) {}) },
            actions = listOf(
                SheetAction("Download", dot, summary = "Not available offline", enabled = false) {},
                SheetAction("Rename", dot) {},
                SheetAction("Delete", dot, destructive = true) {},
            ),
            onDismiss = {},
        )
    }

    @Test
    fun confirmDialog() = captureWindows("confirm-dialog") {
        ConfirmDialog("Delete playlist?", "This deletes \u201cNight drive\u201d. Its songs stay in your library.", "Delete", "Cancel", {}, {}, icon = rememberVectorPainter(Dot))
    }

    @Test
    fun nameDialog() = captureWindows("name-dialog") {
        val dot = rememberVectorPainter(Dot)
        NameDialog("Rename playlist", "Name", "Save", "Cancel", dot, "Clear", {}, {}, initial = "Night drive", limit = NameLimit(100, "Use 100 characters or fewer"))
    }

    @Test
    fun nameDialogError() = captureWindows("name-dialog-error") {
        val dot = rememberVectorPainter(Dot)
        NameDialog("Rename playlist", "Name", "Save", "Cancel", dot, "Clear", {}, {}, initial = "Night drive", limit = NameLimit(8, "Use 8 characters or fewer"))
    }

    @Test
    fun banner() = capture("banner") {
        val dot = rememberVectorPainter(Dot)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Banner("You are offline. Downloaded songs still play.", dot)
            Banner("The server did not respond.", dot, title = "Playlists did not update", error = true, actionLabel = "Try again", onAction = {})
        }
    }

    @Test
    fun refreshBox() = capture("refresh-box") {
        RefreshBox(refreshing = true, onRefresh = {}, modifier = Modifier.height(200.dp)) {
            LazyColumn(Modifier.fillMaxSize()) { items(3) { SettingsRow("Playlist ${it + 1}", summary = "42 songs", index = it, count = 3, onClick = {}) } }
        }
    }

    @Test
    fun refreshButton() = capture("refresh-button") {
        val dot = rememberVectorPainter(Dot)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RefreshButton(refreshing = false, onRefresh = {}, icon = dot, label = "Refresh")
            RefreshButton(refreshing = true, onRefresh = {}, icon = dot, label = "Refresh")
        }
    }

    @Test
    fun radioRows() = capture("radio-rows") {
        SettingsGroup(Modifier.selectableGroup(), title = "Audio quality") {
            RadioRow("Low", false, {}, summary = "64 kbps, uses the least data", index = 0, count = 3)
            RadioRow("High", true, {}, summary = "256 kbps", index = 1, count = 3)
            RadioRow("Lossless", false, {}, summary = "Not available on this device", index = 2, count = 3, enabled = false)
        }
    }

    @Test
    fun sliderRow() = capture("slider-row") {
        val dot = rememberVectorPainter(Dot)
        SettingsGroup(title = "Playback") {
            SliderRow("Crossfade", 4f, {}, "4 s", valueRange = 0f..12f, steps = 11, icon = dot, index = 0, count = 3)
            SliderRow("Fade out", 0f, {}, "Off", valueRange = 0f..12f, steps = 11, icon = dot, index = 1, count = 3)
            SliderRow("Volume", 0.6f, {}, "60 %", icon = dot, index = 2, count = 3, enabled = false)
        }
    }

    @Test
    fun numberField() = capture("number-field") {
        val dot = rememberVectorPainter(Dot)
        SettingsGroup(title = "Sleep timer") {
            SettingsRow("Stop the music", summary = "In 30 min", icon = dot, index = 0, count = 2, checked = true, onCheckedChange = {})
            NumberField("Minutes", 30, {}, 1..90, dot, "Type the minutes", "Enter 1 to 90", index = 1, count = 2)
        }
    }

    @Test
    fun filterChips() = capture("filter-chips") {
        FilterChips(listOf("Downloaded", "50 songs or more", "Shared"), setOf(0), {})
    }

    @Test
    fun choiceMenu() = captureWindows("choice-menu") {
        Box(Modifier.padding(16.dp)) {
            ChoiceMenu(
                expanded = true,
                onDismiss = {},
                groups = listOf(
                    listOf(MenuChoice("Recently added", true) {}, MenuChoice("Name", false) {}, MenuChoice("Most songs", false) {}),
                    listOf(MenuChoice("Downloaded first", false, combines = true) {}),
                ),
            )
        }
    }

    @Test
    fun addMenu() = capture("add-menu") {
        val dot = rememberVectorPainter(Dot)
        Box(Modifier.fillMaxWidth().height(280.dp)) {
            AddMenu(true, {}, listOf(AddAction("New playlist", dot) {}, AddAction("Import from a link", dot) {}), dot, "Add")
        }
    }

    @Test
    fun progressRow() = capture("progress-row") {
        val dot = rememberVectorPainter(Dot)
        SettingsGroup {
            ProgressRow("Night drive", { 0.55f }, "Downloading", icon = dot, index = 0, count = 2)
            SettingsRow("Focus", summary = "118 songs, downloaded", icon = dot, index = 1, count = 2)
        }
    }
}
