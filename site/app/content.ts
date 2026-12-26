export type Entry = { id: string; title: string; names: string[]; text: string; notes?: string[]; code: string };

export const site = {
  name: "kit",
  repo: "kacigaya/kit",
  title: "kit: Material 3 Expressive UI library for Jetpack Compose",
  description:
    "An Android UI library for Jetpack Compose: a Material 3 Expressive theme, the Allo typeface, tokens, and components for settings, About, licenses, navigation, loading and status screens.",
  headline: { before: "Material 3 ", mark: "Expressive", after: " parts for Compose." },
  lead: "kit is a UI library for Android apps. It gives your Jetpack Compose app a theme, a typeface, spacing tokens, and components for the screens that most apps share: settings, About, licenses, navigation, loading and errors.",
  themeColor: { light: "#faf8ff", dark: "#121318" },
};

export const central = "https://central.sonatype.com/artifact/io.github.kacigaya/kit-ui";

export const dependency = (version: string) => `implementation("io.github.kacigaya:kit-ui:${version}")`;

export const brand = `uv run https://raw.githubusercontent.com/kacigaya/kit/main/tools/gen_color_schemes.py "#3D5A98" \\
    app/src/main/kotlin/com/example/ui/theme/ExampleBrand.kt`;

export const theme = `KitTheme(
    brand = ExampleBrand,
    themeMode = themeMode,
    dynamicColor = dynamicColor,
) {
    App()
}`;

export const nightMode = `override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setAppNightMode(this, savedThemeMode)
    setContent {
        SystemBarIcons(themeMode)
        ExampleApp()
    }
}`;

export const themeNotes = [
  "`themeMode` is System, Light or Dark. The app saves the choice.",
  "`dynamicColor` uses the wallpaper colors on Android 12 and later. Without it, your brand colors apply, and they follow the system contrast setting on Android 14 and later.",
  "A change from light to dark fades. Android recreates the activity after `setAppNightMode`, so add `android:configChanges=\"uiMode\"` to the activity in the manifest to keep the fade whole.",
  "`SystemBarIcons` keeps the time and the battery readable when the app is dark and the device is light.",
  "`ExampleBrand.copy(rond = 100f)` makes the Allo typeface rounder. The value goes from 0 to 100, and the default is 50.",
];

export const tokens: [string, string][] = [
  ["Space.S2 to Space.S48", "Spacing: 2, 4, 8, 12, 16, 24, 32 and 48 dp"],
  ["Space.ScreenMargin", "Side margin: 16 dp, or 24 dp from a window width of 600 dp"],
  ["Space.CardPadding", "Padding in cards: 16 dp"],
  ["Space.ContentMaxWidth", "Maximum width of centered content: 840 dp"],
  ["screenCornerRadius()", "The corner radius of the display, or 28 dp before Android 12"],
  ["readableOn(container)", "A text color with a contrast of at least 4.5:1 on any color"],
];

export const requirements: [string, string][] = [
  ["Android", "8.0 or later (minSdk 26)"],
  ["compileSdk", "37.2"],
  ["Compose", "BOM 2026.12.00, with material3 1.5.0"],
  ["License of your app", "Compatible with the GPL, because kit is GPL-3.0-or-later"],
];

export const entries: Entry[] = [
  {
    id: "settings",
    title: "Settings rows",
    names: ["SettingsGroup", "SettingsRow", "SectionTitle", "IconTile"],
    text: "A titled group of rows. With `onCheckedChange`, the whole row is a switch. With `onClick`, it is a button. With neither, it only shows information.",
    notes: ["Give each row its `index` and the number of rows in the group. They set the corner shapes.", "The icon has no tile. For a tile, pass `plainIcon = false`."],
    code: `SettingsGroup(title = "General") {
    SettingsRow(
        title = "Language",
        summary = "English",
        icon = painterResource(R.drawable.ic_language),
        index = 0,
        count = 2,
        onClick = openLanguage,
    )
    SettingsRow(
        title = "Alerts",
        summary = "Rain and severe weather",
        icon = painterResource(R.drawable.ic_bell),
        index = 1,
        count = 2,
        checked = alerts,
        onCheckedChange = setAlerts,
    )
}`,
  },
  {
    id: "appearance",
    title: "Appearance settings",
    names: ["ThemePicker", "DynamicColorRow", "LanguageRow"],
    text: "Ready rows for the theme, the wallpaper colors and the app language. The language row opens the Android language setting of your app.",
    notes: ["`DynamicColorRow` shows nothing before Android 12, and `LanguageRow` before Android 13. Count them only if `dynamicColorAvailable` or `appLanguageAvailable` is true."],
    code: `SettingsGroup(title = "Appearance") {
    ThemePicker(
        themeMode = themeMode,
        onThemeModeChange = setThemeMode,
        title = "Theme",
        label = { it.name },
        index = 0,
        count = 2,
    )
    DynamicColorRow(
        checked = dynamicColor,
        onCheckedChange = setDynamicColor,
        title = "Dynamic color",
        summary = "Colors from your wallpaper",
        index = 1,
        count = 2,
    )
}`,
  },
  {
    id: "choices",
    title: "Choice buttons",
    names: ["ChoiceButtons", "Choice"],
    text: "One choice out of a few, as connected buttons. At large font sizes it becomes a vertical radio list, so each label stays readable.",
    code: `ChoiceButtons(
    choices = listOf(Choice("Walk"), Choice("Bike"), Choice("Car")),
    selected = selected,
    onSelect = { selected = it },
)`,
  },
  {
    id: "inputs",
    title: "Radio, slider and number rows",
    names: ["RadioRow", "SliderRow", "NumberField", "ProgressRow"],
    text: "Rows for the other kinds of settings: a radio list, a slider with an icon in its track, a number that you scroll or type, and the progress of a download.",
    notes: ["Put radio rows in `SettingsGroup(Modifier.selectableGroup())`.", "`NumberField` reports only numbers in its range."],
    code: `SettingsGroup(title = "Playback") {
    SliderRow(
        title = "Crossfade",
        value = crossfade,
        onValueChange = { crossfade = it },
        valueText = "\${crossfade.toInt()} s",
        valueRange = 0f..12f,
        steps = 11,
        icon = fadeIcon,
        index = 0,
        count = 2,
    )
    NumberField(
        label = "Minutes",
        value = minutes,
        onValueChange = { minutes = it },
        range = 1..90,
        typeIcon = editIcon,
        typeLabel = "Type the minutes",
        errorText = "Enter 1 to 90",
        index = 1,
        count = 2,
    )
}`,
  },
  {
    id: "filters",
    title: "Filters and menus",
    names: ["SearchField", "FilterChips", "ChoiceMenu", "MenuChoice", "AddMenu", "AddAction"],
    text: "A search field above a list, chips for filters that combine, a menu for a sort order, and a floating button that opens a few ways to add something.",
    notes: ["The app filters the list. Say how many items are left in a polite live region.", "A tap on a menu item closes the menu, unless the item has `combines = true`.", "Put `AddMenu` last in a `Box` that fills the page. A tap outside closes it."],
    code: `ChoiceMenu(
    expanded = sorting,
    onDismiss = { sorting = false },
    groups = listOf(
        listOf(
            MenuChoice("Name", selected = sort == Name) { sort = Name },
            MenuChoice("Most songs", selected = sort == Songs) { sort = Songs },
        ),
        listOf(
            MenuChoice("Downloaded first", first, combines = true) { first = !first },
        ),
    ),
)`,
  },
  {
    id: "dialogs",
    title: "Sheets and dialogs",
    names: ["ActionSheet", "SheetAction", "ConfirmDialog", "NameDialog", "NameLimit"],
    text: "The actions for one item in a bottom sheet, a question before a delete, and a field for a name. The sheet closes before it runs an action, so the action can open a dialog.",
    notes: ["`NameDialog` removes outer spaces and refuses a blank name."],
    code: `ActionSheet(
    title = playlist.name,
    summary = "42 songs",
    icon = playlistIcon,
    primary = listOf(SheetAction("Play next", playIcon) { play(playlist) }),
    actions = listOf(
        SheetAction("Rename", editIcon) { renaming = playlist },
        SheetAction("Delete", deleteIcon, destructive = true) { deleting = playlist },
    ),
    onDismiss = { selected = null },
)

NameDialog(
    title = "Rename playlist",
    label = "Name",
    confirmLabel = "Save",
    cancelLabel = "Cancel",
    clearIcon = clearIcon,
    clearLabel = "Clear",
    onConfirm = rename,
    onDismiss = { renaming = null },
    initial = playlist.name,
    limit = NameLimit(100, "Use 100 characters or fewer"),
)`,
  },
  {
    id: "navigation",
    title: "Navigation",
    names: ["FloatingNavBar", "AdaptiveNavigation"],
    text: "A floating toolbar of tabs. The selected tab widens and shows its label. Each tab is a key, a label and an icon. `AdaptiveNavigation` shows the same tabs on a rail when the window is 600 dp or wider, and the page keeps its state.",
    notes: ["`AdaptiveNavigation` gives the page the height of the bar as padding. Add it to the end of a list.", "To hide the bar on scroll, pass the same `scrollBehavior` to the bar and to `Modifier.nestedScroll` of the content."],
    code: `AdaptiveNavigation(
    tabs = listOf(
        Triple(Tab.Now, "Now") { Icon(nowIcon, contentDescription = null) },
        Triple(Tab.Radar, "Radar") { Icon(radarIcon, contentDescription = null) },
    ),
    selected = tab,
    onSelect = { tab = it },
) { padding ->
    Page(tab, padding)
}`,
  },
  {
    id: "selection",
    title: "Selection toolbar",
    names: ["SelectionToolbar"],
    text: "The actions for the selected items in a floating toolbar. The actions that do not fit move into a menu. A long press on an icon shows its label.",
    notes: ["Put the most used actions first.", "It takes the same `SheetAction` as `ActionSheet`."],
    code: `SelectionToolbar(
    actions = listOf(
        SheetAction("Add to favorites", heartIcon) { addToFavorites(selected) },
        SheetAction("Download", downloadIcon, enabled = online) { download(selected) },
        SheetAction("Share", shareIcon) { share(selected) },
    ),
    modifier = Modifier.align(Alignment.BottomCenter),
)`,
  },
  {
    id: "buttons",
    title: "Split button",
    names: ["SplitButton"],
    text: "One button for the main action, with an arrow that opens the related ones.",
    notes: ["Use `tonal = true` when the screen has a more important button."],
    code: `SplitButton(
    label = "Send now",
    onClick = send,
    menu = AboutMenu(
        "More ways to send",
        arrowIcon,
        listOf(AboutMenuItem("Schedule send", clockIcon) { scheduling = true }),
    ),
    icon = sendIcon,
)`,
  },
  {
    id: "pickers",
    title: "Date and time",
    names: ["DateDialog", "TimeDialog"],
    text: "A calendar to pick a day, and a scroll field to pick a time. The time follows the 12-hour or 24-hour setting of the device, and a button switches to the keyboard.",
    notes: ["`selectable` says which days the user can pick.", "The dialogs give a date and a time without a time zone. The app checks them together, such as for a time in the past."],
    code: `DateDialog(
    date = date,
    onConfirm = { date = it },
    onDismiss = { picking = false },
    confirmLabel = "OK",
    cancelLabel = "Cancel",
    selectable = { it >= LocalDate.now() },
)`,
  },
  {
    id: "about",
    title: "About screen",
    names: ["AboutScreen", "AboutLinkRow", "AboutDeveloperRow", "AboutWhatsNewButton", "AboutMenu", "ProjectLinks", "KitScreen"],
    text: "The app icon, its name and version, and groups of links. `ProjectLinks` builds the addresses of the release notes, the issues and the privacy policy from your GitHub repository.",
    notes: ["`KitScreen` is the same page without the app icon. Use it for settings, with `actions` in the bar."],
    code: `val links = ProjectLinks("https://github.com/example/app", versionName)

AboutScreen(
    title = "About",
    appName = "Example",
    version = "Version $versionName",
    backIcon = backIcon,
    backLabel = "Back",
    onBack = onBack,
    appIcon = appIcon,
    action = {
        AboutWhatsNewButton("What's new", newIcon, onClick = { openLink(context, links.release) })
    },
) {
    item {
        SettingsGroup(title = "Credits") {
            AboutLinkRow(
                title = "Source code",
                summary = "github.com/example/app",
                openIcon = openIcon,
                onClick = { openLink(context, links.source) },
            )
        }
    }
}`,
  },
  {
    id: "licenses",
    title: "Licenses",
    names: ["LicensesScreen", "LicenseTextScreen", "LicenseGroup", "LicenseEntry", "LicenseSearch", "LicenseDetails"],
    text: "The open-source components of your app, grouped by license. A second screen shows the text of one license. Your app passes the list and the texts.",
    notes: ["`LicenseSearch` adds a search field for components and licenses.", "With `LicenseDetails`, a row opens in place and shows what the license allows."],
    code: `LicensesScreen(
    title = "Licenses",
    groups = listOf(
        LicenseGroup(
            license = "Apache License 2.0",
            entries = listOf(LicenseEntry("Room", "2.8.5")),
            summary = "You can use, change and share it.",
        ),
    ),
    onOpen = { group, entry -> openLicense(group, entry) },
    openIcon = openIcon,
    backIcon = backIcon,
    backLabel = "Back",
    onBack = onBack,
    details = LicenseDetails(expandIcon, readLabel = "Read license"),
)`,
  },
  {
    id: "back",
    title: "Predictive back",
    names: ["rememberBackCard", "BackCardPage", "BackCardTransform"],
    text: "During the back gesture, the page becomes a card that follows the finger, and the previous page shows behind it. It works with Navigation 3, which keeps the back handling.",
    code: `val backCard = rememberBackCard { backStack.size }
val page = remember(backCard) {
    NavEntryDecorator<Any> { entry ->
        BackCardPage(backCard) { entry.Content() }
    }
}
NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        page,
    ),
    predictivePopTransitionSpec = { BackCardTransform },
    entryProvider = entries,
)`,
  },
  {
    id: "loading",
    title: "Loading",
    names: ["Skeleton", "Bone", "TextBone", "LoadingPane"],
    text: "Placeholders in the shape of the content. A screen reader gets one label for the whole skeleton. The pulse stops when the user turns system animations off.",
    notes: ["If you do not know the layout yet, use `LoadingPane`."],
    code: `Skeleton(label = "Loading songs") {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.S16)) {
        Bone(Modifier.size(40.dp))
        Column {
            TextBone(MaterialTheme.typography.titleMedium, Modifier.width(160.dp))
            TextBone(MaterialTheme.typography.bodyMedium, Modifier.width(220.dp))
        }
    }
}`,
  },
  {
    id: "status",
    title: "Empty and error states",
    names: ["StatusMessage", "Banner", "RefreshBox", "RefreshButton"],
    text: "A title, an explanation and one action, for empty, error and offline screens. It scrolls when the text does not fit.",
    notes: ["While `actionLoading` is true, the button shows a loading indicator.", "`secondaryLabel` and `onSecondary` add another way on, such as a photo from the library without the camera.", "If the page still has content, show a `Banner` above it instead.", "`RefreshBox` adds pull-to-refresh with the same loading indicator. Put `RefreshButton` in the app bar for people who cannot pull."],
    code: `StatusMessage(
    title = "No connection",
    modifier = Modifier.fillMaxSize(),
    icon = offlineIcon,
    body = "Check your network, then try again.",
    actionLabel = "Retry",
    onAction = retry,
)`,
  },
];

export const helpers: [string, string][] = [
  ["openLink(context, url)", "Opens only web, mail and phone links. It returns false if it drops the link or if no app can open it."],
  ["rememberTimeFormatter()", "Formats times in the user's language, with the 12-hour or 24-hour setting of the device."],
  ["formatListDate(instant, formatter)", "Gives the time today, the month and day this year, and the short date before that."],
  ["dayGroup(instant, today)", "Gives Today, Yesterday or Earlier, for list headings."],
];

export const updateDependency = (version: string) => `implementation("io.github.kacigaya:kit-update:${version}")`;

export const updateCode = `val updates = UpdateController(
    context = application,
    scope = viewModelScope,
    source = UpdateSource("example", "app", userAgent = "Example/$versionName") {
        "example-$it.apk"
    },
    currentVersion = versionName,
)

updates.check()

UpdateSheet(
    state = state,
    visible = visible,
    strings = strings,
    icon = icon,
    onUpdate = updates::install,
    onCancel = updates::cancel,
    onHide = updates::hide,
)`;

export const updateNotes = [
  "It checks GitHub at most once in 24 hours, and at once with `check(force = true)`. If a release waits, it offers it again at each launch.",
  "The user can hide the sheet. The download continues, and `UpdateCheckRow` shows its progress. If the server does not send the size, the progress has no percentage.",
  "Before it opens the Android installer, it compares the file with `SHA256SUMS.txt` from the release, and checks the package name and the version.",
  "It adds the `INTERNET` and `REQUEST_INSTALL_PACKAGES` permissions. Do not add it to a Google Play or F-Droid build.",
];

export const skill = "npx skills add kacigaya/material-3-skill --skill kit-compose";

export const apps: { name: string; repo: "light-sky" | "itivio" | "muzik" }[] = [
  { name: "Light Sky", repo: "light-sky" },
  { name: "itivio", repo: "itivio" },
  { name: "Muzik", repo: "muzik" },
];
