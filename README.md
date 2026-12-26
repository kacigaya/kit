<div align="center">

<picture><source media="(prefers-color-scheme: dark) and (max-width: 640px)" srcset="assets/readme/dark/banner-m.svg"><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/banner.svg"><source media="(max-width: 640px)" srcset="assets/readme/light/banner-m.svg"><img src="assets/readme/light/banner.svg" alt="kit: One design system for five Android apps" width="100%"></picture>

<a href="#install"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-install.svg"><img src="assets/readme/light/btn-install.svg" alt="Install"></picture></a>
<a href="#components"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-components.svg"><img src="assets/readme/light/btn-components.svg" alt="Components"></picture></a>
<a href="#rules"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-rules.svg"><img src="assets/readme/light/btn-rules.svg" alt="Rules"></picture></a>
<a href="https://kacigaya.github.io/kit/"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-documentation.svg"><img src="assets/readme/light/btn-documentation.svg" alt="Documentation"></picture></a>

<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-m3e.svg"><img src="assets/readme/light/badge-m3e.svg" alt="Material 3 Expressive"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-allo.svg"><img src="assets/readme/light/badge-allo.svg" alt="Allo typeface"></picture>

</div>

A Material 3 Expressive UI library for Jetpack Compose: a theme, typography, tokens and stateless components. Its code comes from five Android apps: light-sky, muzik, velin, itivio and cirvue.

- `:theme` (`io.github.kacigaya:kit-theme`): `KitTheme`, `KitBrand`, `ThemeMode`, Allo typography, tokens.
- `:ui` (`io.github.kacigaya:kit-ui`, depends on `:theme`): stateless components.
- `:update` (`io.github.kacigaya:kit-update`, depends on `:ui`, optional): the in-app update check for apps that publish their APK on GitHub releases.

<h2 id="features"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-features.svg"><img src="assets/readme/light/h-features.svg" alt="Features"></picture></h2>

<picture><source media="(prefers-color-scheme: dark) and (max-width: 640px)" srcset="assets/readme/dark/features-m.svg"><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/features.svg"><source media="(max-width: 640px)" srcset="assets/readme/light/features-m.svg"><img src="assets/readme/light/features.svg" alt="Features: one theme, Allo everywhere, predictive back, shared components, from one seed color, and tested in every theme" width="100%"></picture>

<details>
<summary><b>Screenshots</b></summary>

The screenshot tests use the sample brand (seed `#3D5A98`) with dynamic color off.

| About | Licenses | Back gesture |
|---|---|---|
| <img src="ui/src/test/screenshots/about-screen-light.png" width="240" alt="about screen, light theme"> | <img src="ui/src/test/screenshots/licenses-screen-light.png" width="240" alt="licenses screen, light theme"> | <img src="ui/src/test/screenshots/back-card-light.png" width="240" alt="back card, light theme"> |
| <img src="ui/src/test/screenshots/about-screen-dark.png" width="240" alt="about screen, dark theme"> | <img src="ui/src/test/screenshots/licenses-screen-dark.png" width="240" alt="licenses screen, dark theme"> | <img src="ui/src/test/screenshots/back-card-dark.png" width="240" alt="back card, dark theme"> |

| Component | Light | Dark |
|---|---|---|
| `FloatingNavBar` | <img src="ui/src/test/screenshots/floating-nav-bar-light.png" width="320" alt="FloatingNavBar, light theme"> | <img src="ui/src/test/screenshots/floating-nav-bar-dark.png" width="320" alt="FloatingNavBar, dark theme"> |
| `SelectionToolbar` | <img src="ui/src/test/screenshots/selection-toolbar-light.png" width="320" alt="SelectionToolbar, light theme"> | <img src="ui/src/test/screenshots/selection-toolbar-dark.png" width="320" alt="SelectionToolbar, dark theme"> |
| `SearchField` | <img src="ui/src/test/screenshots/search-field-light.png" width="320" alt="SearchField, light theme"> | <img src="ui/src/test/screenshots/search-field-dark.png" width="320" alt="SearchField, dark theme"> |
| `SplitButton` | <img src="ui/src/test/screenshots/split-button-light.png" width="320" alt="SplitButton, light theme"> | <img src="ui/src/test/screenshots/split-button-dark.png" width="320" alt="SplitButton, dark theme"> |
| `SettingsGroup`, `SettingsRow` | <img src="ui/src/test/screenshots/settings-light.png" width="320" alt="SettingsGroup and SettingsRow, light theme"> | <img src="ui/src/test/screenshots/settings-dark.png" width="320" alt="SettingsGroup and SettingsRow, dark theme"> |
| `ThemePicker` | <img src="ui/src/test/screenshots/theme-picker-light.png" width="320" alt="ThemePicker, light theme"> | <img src="ui/src/test/screenshots/theme-picker-dark.png" width="320" alt="ThemePicker, dark theme"> |
| `DynamicColorRow`, `LanguageRow` | <img src="ui/src/test/screenshots/appearance-settings-light.png" width="320" alt="ThemePicker, DynamicColorRow and LanguageRow, light theme"> | <img src="ui/src/test/screenshots/appearance-settings-dark.png" width="320" alt="ThemePicker, DynamicColorRow and LanguageRow, dark theme"> |
| `ChoiceButtons` | <img src="ui/src/test/screenshots/choice-buttons-light.png" width="320" alt="ChoiceButtons, light theme"> | <img src="ui/src/test/screenshots/choice-buttons-dark.png" width="320" alt="ChoiceButtons, dark theme"> |
| `StatusMessage` | <img src="ui/src/test/screenshots/status-message-light.png" width="320" alt="StatusMessage, light theme"> | <img src="ui/src/test/screenshots/status-message-dark.png" width="320" alt="StatusMessage, dark theme"> |
| `Skeleton`, `Bone` | <img src="ui/src/test/screenshots/skeleton-light.png" width="320" alt="Skeleton and Bone, light theme"> | <img src="ui/src/test/screenshots/skeleton-dark.png" width="320" alt="Skeleton and Bone, dark theme"> |
| `AboutDeveloperRow` | <img src="ui/src/test/screenshots/about-developer-row-light.png" width="320" alt="AboutDeveloperRow, light theme"> | <img src="ui/src/test/screenshots/about-developer-row-dark.png" width="320" alt="AboutDeveloperRow, dark theme"> |
| `ActionSheet` | <img src="ui/src/test/screenshots/action-sheet-light.png" width="320" alt="ActionSheet, light theme"> | <img src="ui/src/test/screenshots/action-sheet-dark.png" width="320" alt="ActionSheet, dark theme"> |
| `ConfirmDialog` | <img src="ui/src/test/screenshots/confirm-dialog-light.png" width="320" alt="ConfirmDialog, light theme"> | <img src="ui/src/test/screenshots/confirm-dialog-dark.png" width="320" alt="ConfirmDialog, dark theme"> |
| `NameDialog` | <img src="ui/src/test/screenshots/name-dialog-light.png" width="320" alt="NameDialog, light theme"> | <img src="ui/src/test/screenshots/name-dialog-dark.png" width="320" alt="NameDialog, dark theme"> |
| `Banner` | <img src="ui/src/test/screenshots/banner-light.png" width="320" alt="Banner, light theme"> | <img src="ui/src/test/screenshots/banner-dark.png" width="320" alt="Banner, dark theme"> |
| `RefreshBox` | <img src="ui/src/test/screenshots/refresh-box-light.png" width="320" alt="RefreshBox, light theme"> | <img src="ui/src/test/screenshots/refresh-box-dark.png" width="320" alt="RefreshBox, dark theme"> |
| `RadioRow` | <img src="ui/src/test/screenshots/radio-rows-light.png" width="320" alt="RadioRow, light theme"> | <img src="ui/src/test/screenshots/radio-rows-dark.png" width="320" alt="RadioRow, dark theme"> |
| `SliderRow` | <img src="ui/src/test/screenshots/slider-row-light.png" width="320" alt="SliderRow, light theme"> | <img src="ui/src/test/screenshots/slider-row-dark.png" width="320" alt="SliderRow, dark theme"> |
| `NumberField` | <img src="ui/src/test/screenshots/number-field-light.png" width="320" alt="NumberField, light theme"> | <img src="ui/src/test/screenshots/number-field-dark.png" width="320" alt="NumberField, dark theme"> |
| `ProgressRow` | <img src="ui/src/test/screenshots/progress-row-light.png" width="320" alt="ProgressRow, light theme"> | <img src="ui/src/test/screenshots/progress-row-dark.png" width="320" alt="ProgressRow, dark theme"> |
| `FilterChips` | <img src="ui/src/test/screenshots/filter-chips-light.png" width="320" alt="FilterChips, light theme"> | <img src="ui/src/test/screenshots/filter-chips-dark.png" width="320" alt="FilterChips, dark theme"> |
| `AddMenu` | <img src="ui/src/test/screenshots/add-menu-light.png" width="320" alt="AddMenu, light theme"> | <img src="ui/src/test/screenshots/add-menu-dark.png" width="320" alt="AddMenu, dark theme"> |

</details>

<h2 id="install"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-install.svg"><img src="assets/readme/light/h-install.svg" alt="Install"></picture></h2>

kit is on [Maven Central](https://central.sonatype.com/artifact/io.github.kacigaya/kit-ui). Add the modules you need to `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.kacigaya:kit-ui:0.5.0")
    implementation("io.github.kacigaya:kit-update:0.5.0") // only for the in-app update check
}
```

Before 1.0.0, a minor version can break the API. Use the same version for all kit modules.

Requirements for the app:
- `compileSdk` android-37.2 (`release(37) { minorApiLevel = 2 }`), because Compose UI 1.13 needs 37.1 or later. `minSdk` is 26 or later.
- kit exposes Compose BOM 2026.12.00 (material3 1.5.0) and Kotlin stdlib 2.5.0. Gradle picks the highest version, so an app on an older BOM is upgraded when it adds kit.
- A license compatible with the GPL. kit is `GPL-3.0-or-later`, so an app that you distribute with kit must follow the GPL too.

### Git submodule

You need this only to change kit together with your app. Add kit as a Git submodule at `<app>/kit` and include its build.

```sh
git submodule add https://github.com/kacigaya/kit.git kit
```

`settings.gradle.kts`:

```kotlin
includeBuild("kit") {
    dependencySubstitution {
        substitute(module("io.github.kacigaya:kit-theme")).using(project(":theme"))
        substitute(module("io.github.kacigaya:kit-ui")).using(project(":ui"))
        substitute(module("io.github.kacigaya:kit-update")).using(project(":update"))
    }
}
```

The dependencies are the same as above. An app that still uses the old `app.kit:theme`, `app.kit:ui` and `app.kit:update` names in both files keeps working.

kit is built from source with its own `local.properties`, which Git ignores. After a fresh clone, copy the app's `local.properties` into `kit/`, or set `ANDROID_HOME`, or the build fails with "SDK location not found". In CI, check out with `submodules: recursive` and set `ANDROID_HOME`.

The app needs the same Android Gradle Plugin version as kit (AGP 9.5.3), because Gradle refuses two AGP versions in one build.

To update kit, run `git submodule update --remote kit` and commit the new submodule commit.

<h2 id="theme"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-theme.svg"><img src="assets/readme/light/h-theme.svg" alt="Theme"></picture></h2>

Generate the app's fallback color schemes once, from the brand seed color:

```sh
uv run https://raw.githubusercontent.com/kacigaya/kit/main/tools/gen_color_schemes.py "#3D5A98" app/src/main/kotlin/app/example/ui/theme/ExampleBrand.kt
```

The script writes `val ExampleBrand = KitBrand(...)` (tonal spot, 2021 spec, standard, medium and high contrast, light and dark). It takes the package from the path after `src/<source set>/kotlin/` or `java/`, and the value name from the file name. It stops if a package segment or the file name is not a valid Kotlin name. Regenerate the file instead of editing it. kit holds no app colors.

```kotlin
KitTheme(brand = ExampleBrand.copy(rond = 100f), themeMode = themeMode) { App() }
```

- `KitTheme` wraps `MaterialExpressiveTheme` with `MotionScheme.expressive()`. A change of the colors, such as from light to dark, fades. It is instant while system animations are off.
- On API 31+ with `dynamicColor = true`, it uses dynamic color. Otherwise it uses the brand schemes for the system contrast level (API 34+ listens for changes).
- `ThemeMode` is `System`, `Light` or `Dark`. There is no AMOLED mode.
- `KitBrand.rond` sets the Allo `ROND` axis (0 to 100, default 50).
- `setAppNightMode(context, themeMode)` saves the choice as the app's night mode in Android 12+ (from velin). The splash screen, the window background and WebView content then follow it, also at the next launch. Call it in `onCreate` with the activity, and when the setting changes. Do not call it for a screen that is always dark.
- After a change, `setAppNightMode` makes Android recreate the activity, which cuts the fade short. To keep the activity, add `android:configChanges="uiMode"` to it in the manifest, or `uiMode` to the values that are there.
- `SystemBarIcons(themeMode)` keeps the icons of the system bars readable (from muzik, velin, itivio). After `enableEdgeToEdge()` they follow the device, so on Android 8 to 11 a dark app on a light device has dark icons. Put it in `setContent`, beside `KitTheme`.
- With an activity, `setAppNightMode` also stops Android from darkening its windows, dialogs and menus. If not, a phone in dark mode with "Expanded dark theme" (Android 16+) or a forced dark mode inverts the Light theme. Call it before the window attaches: a call from a composition, such as in a `LaunchedEffect`, is too late. Call it after `setTheme` and `installSplashScreen`, which can undo it.
- On Android 16+ the activity theme is then not marked as light. The text selection toolbar is dark, and a `WebView` reports a dark color scheme. Create a `WebView` with `ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault_DayNight)` to follow the choice.

### Typography

Allo 1.204 variable font (`wght` 100–900, `opsz` 9–32, `ROND` 0–100), bundled in `:theme` under the SIL Open Font License 1.1 (`licenses/Allo-OFL.txt`, also in the published artifact).

- Title, body and label styles use `opsz` 14. Display and headline styles use `opsz` 32.
- Each family has the weights 300 to 800.
- Every emphasized style uses Allo. Emphasized display and headline styles are bold.
- `kitTypography(rond)` and `alloFamily(opticalSize, rond)` are public for app-specific styles.

### Tokens

| Token | Value |
|---|---|
| `Space.S2` … `Space.S48` | 2, 4, 8, 12, 16, 24, 32, 48 dp (4 dp grid) |
| `Space.ScreenMargin` | 16 dp below 600 dp window width, 24 dp from 600 dp (`LocalWindowInfo`) |
| `Space.CardPadding` | 16 dp |
| `Space.ContentMaxWidth` | 840 dp |
| `KitEasing.BackGesture` | `CubicBezierEasing(0.1, 0.1, 0, 1)`, for back gesture progress |
| `KitEasing.EmphasizedDecelerate` | `CubicBezierEasing(0.05, 0.7, 0.1, 1)` |
| `KitEasing.EmphasizedAccelerate` | `CubicBezierEasing(0.3, 0, 0.8, 0.15)` |
| `screenCornerRadius()` | The display corner radius (API 31+), else 28 dp |
| `readableOn(container, preferred)` | `preferred` if its WCAG contrast (drawn over `container`) is at least 4.5:1, else black or white |

<h2 id="components"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-components.svg"><img src="assets/readme/light/h-components.svg" alt="Components"></picture></h2>

| Component | Source app |
|---|---|
| `BackCard`, `rememberBackCard`, `BackCardPage`, `BackCardTransform` | light-sky, muzik |
| `FloatingNavBar` | light-sky, muzik |
| `AdaptiveNavigation` | itivio, velin (the rail; approved mockup) |
| `SelectionToolbar` | velin (approved mockup) |
| `SplitButton` | velin (approved mockup) |
| `SearchField` | light-sky (approved mockup) |
| `DateDialog`, `TimeDialog` | light-sky, velin, itivio (approved mockup) |
| `KitScreen` | velin, muzik |
| `rememberMorphShape` | new (approved mockup) |
| `Skeleton`, `Bone`, `TextBone` | light-sky, itivio, muzik |
| `StatusMessage`, `LoadingPane` | velin, muzik, itivio |
| `SettingsGroup`, `SettingsRow`, `SectionTitle`, `IconTile` | velin, muzik, itivio |
| `DynamicColorRow`, `LanguageRow` | light-sky, velin (dynamic color), itivio (language) |
| `ChoiceButtons`, `Choice`, `ThemePicker` | itivio, velin |
| `RadioRow` | velin |
| `SliderRow`, `NumberField`, `ProgressRow` | new (approved mockup) |
| `ActionSheet`, `SheetAction` | muzik |
| `ConfirmDialog`, `NameDialog`, `NameLimit` | velin, muzik |
| `Banner` | velin, itivio |
| `RefreshBox`, `RefreshButton` | light-sky, muzik, velin (`RefreshButton`: new, approved mockup) |
| `FilterChips`, `ChoiceMenu`, `MenuChoice`, `AddMenu`, `AddAction` | new (approved mockup) |
| `AboutScreen`, `AboutLinkRow`, `AboutDeveloperRow`, `AboutWhatsNewButton`, `AboutMenu`, `AboutMenuItem`, `ProjectLinks` | velin, itivio (`AboutDeveloperRow`, the app icon and the menu: new, approved mockups) |
| `LicensesScreen`, `LicenseTextScreen`, `LicenseGroup`, `LicenseEntry`, `LicenseSearch`, `LicenseDetails` | new (approved mockup) |
| `openLink` | velin, muzik, cirvue |
| `rememberTimeFormatter`, `dayGroup`, `DayGroup`, `formatListDate` | itivio, velin, light-sky |

`ProjectLinks(repoUrl, version)` gives the pages every About screen links: `release` (`<repo>/releases/tag/v<version>`), `issues`, and `privacy` (`PRIVACY.md` on `main`). Pass `BuildConfig.VERSION_NAME` as `version`; the tag must match it. Put `AboutWhatsNewButton` in the `action` slot of `AboutScreen` to open `release`, and show `issues` and `privacy` as `AboutLinkRow`s. With `appIcon`, `AboutScreen` centers the name and version below the icon. With `menu = AboutMenu(...)`, the button is a split button, and its arrow opens more actions, such as a check for updates.

`LicensesScreen` filters by component and license name when you pass `search = LicenseSearch(...)`. With `details = LicenseDetails(...)`, a tap opens a row in place: it shows `LicenseGroup.summary` and a button that calls `onOpen`.

`AboutDeveloperRow` takes the developer avatar, name and summary from the app. Bundle the avatar as a drawable and pass `painterResource(R.drawable.developer_avatar)`, so the app makes no network request. `LicensesScreen` and `LicenseTextScreen` use the same top bar as `AboutScreen`, and the app passes the groups and reads each license text from its own resources. All three take `contentPadding` for the list (default: `Space.ScreenMargin` at the sides, 8 dp at the top and bottom). An app with a floating bar adds the bar height to the bottom, so the last row can scroll above the bar.

- `openLink(context, uri)` opens only `https`, `http`, `mailto` and `tel` links, as a browsable intent. It drops `intent:`, `file:`, `content:` and other schemes, and returns false when it drops the link or no app handles it. Use it for every link that comes from outside the app.
- `rememberTimeFormatter()` formats clock times in the current locale and follows the system 12/24-hour setting while the app runs. `formatListDate(instant, timeFormatter)` shows the time today, the month and day this year, else the short date. Pass `rememberTimeFormatter()` as `timeFormatter`; a formatter with `B` in its pattern throws before Android 14. `dayGroup` returns `Today`, `Yesterday` or `Earlier` for list headings; the app passes the words.
- `BackCard`: put `BackCardPage` in a `NavEntryDecorator` and pass `BackCardTransform` as `predictivePopTransitionSpec` of `NavDisplay`. `rememberBackCard { backStack.size }` follows the gesture through the navigation event dispatcher. `NavDisplay` keeps the back handler. Keep entry metadata maps stable (`remember` or a top-level `val`).
- `FloatingNavBar`: tabs are `Triple(key, label, icon)`. The icon slot gets the content color. To hide the bar on scroll, pass `FloatingToolbarDefaults.exitAlwaysScrollBehavior(FloatingToolbarExitDirection.Bottom)` as `scrollBehavior`, and the same value to `Modifier.nestedScroll` of the content.
- `rememberMorphShape(polygon)` gives a `MaterialShapes` polygon as a shape, and morphs to the next one when `polygon` changes.
- `Skeleton` pulses every 900 ms. It stops while system animations are off and follows changes to that setting.
- `AdaptiveNavigation` takes the tabs of `FloatingNavBar`. In a window of 600 dp or wider, it shows them on a navigation rail, and the page keeps its state. The page gets the height of the bar as padding, without the system bars.
- `SelectionToolbar` takes the actions as `SheetAction`s. The actions that do not fit move into a menu, so put the most used ones first.
- `SplitButton` runs `onClick`, and its arrow opens the items of an `AboutMenu`. Use `tonal = true` beside a more important button.
- `SearchField` does not filter. The app filters the list, and shows the number of items that are left in a polite live region.
- `DateDialog` and `TimeDialog` stay open until the app removes them in `onConfirm` and `onDismiss`. They give a `LocalDate` and a `LocalTime`. The app checks them together, such as for a time in the past.
- `KitScreen` is the page of `AboutScreen` and `LicensesScreen`: a large top bar whose title collapses on scroll, with `actions`, above a centered lazy list. Use it for settings.
- `StatusMessage` and `LoadingPane` take the full width and the height that `modifier` sets. Pass `Modifier.fillMaxSize()` for a full pane; pass nothing for an inline message. `StatusMessage` scrolls when its content is taller than its height. While `actionLoading` is true, its button shows a loading indicator and ignores taps. `secondaryLabel` and `onSecondary` add a text button below the first one.
- `SettingsRow` dims to 38 % when `enabled = false`, in every mode. The icon has no tile. With `plainIcon = false`, it sits on an `IconTile`, and `tileColor` and `iconColor` apply. The switch shows a check or a cross.
- `DynamicColorRow` shows nothing before Android 12 and `LanguageRow` before Android 13. Count them in the group only when `dynamicColorAvailable` or `appLanguageAvailable` is true. The app stores the dynamic color value and passes it to `KitTheme`.
- `LanguageRow` opens the Android language setting of the app. Its `summary` gets the language name and whether the user set it for the app. The app lists its locales with `generateLocaleConfig` or `android:localeConfig`. Pass `openIcon` to show that the row leaves the app.
- At font scales of 1.5 and above, `ChoiceButtons` becomes a radio list. For longer choices, use `RadioRow` inside `SettingsGroup(Modifier.selectableGroup())`.
- `SliderRow` shows app-provided `valueText` beside the title and above the handle while dragging.
- `NumberField` accepts 0–9999 by keyboard or wrapping scroll. Each value that scrolls past the center triggers `onValueChange`, so avoid expensive saves. Digits follow system text size. The field wraps below long labels.
- Swap a `SettingsRow` with a summary for `ProgressRow` without changing height.
- `ActionSheet` closes before callbacks can open dialogs. Its `primary` buttons stack at font scales of 1.5 and above.
- Remove `ConfirmDialog` and `NameDialog` in `onConfirm` and `onDismiss`. `NameDialog` trims input and rejects blanks. `limit = NameLimit(100, "...")` adds a counter and rejects longer names.
- Use `Banner` for persistent states and `AnimatedVisibility` for transitions.
- Give `RefreshBox` scrollable content. For users who cannot pull, add an app-bar `RefreshButton` sharing `refreshing` and `onRefresh`.
- `ChoiceMenu` closes after a tap. An item with `combines = true` turns on or off and keeps the menu open.
- `AddMenu` fills the page, so put it last in a `Box` that fills the page and do not align it. It closes on the back gesture, on a tap outside and before it runs an action. While it is closed, touches reach the page.

### Update check (`:update`)

Ported from muzik. It reads the GitHub releases of the app, downloads the APK of a newer release, checks it, and opens the system installer.

```kotlin
val updates = UpdateController(
    context = application,
    scope = viewModelScope,
    source = UpdateSource("kacigaya", "muzik", userAgent = "Muzik/${BuildConfig.VERSION_NAME}") { "muzik-$it.apk" },
    currentVersion = BuildConfig.VERSION_NAME,
)
updates.check()                  // at launch: at most once in 24 hours, or at each launch while an offer waits
updates.check(force = true)      // from the Check button
UpdateSheet(state, visible, strings, icon, onUpdate = updates::install, onCancel = updates::cancel, onHide = updates::hide)
UpdateCheckRow(title, status, checking = lastCheck == LastCheck.Checking, ..., state = state, strings = strings, onShow = updates::show)
```

- `UpdateSource.apkName` gives the APK asset name of a version, and `sumsName` the checksum file (default `SHA256SUMS.txt`, `sha256sum` format). Tags are `v<version>`, optionally with `-alpha.N`, `-beta.N` or `-rc.N`. A stable install is offered stable releases only.
- The app's `versionName` must use the tag format: `X.Y.Z`, optionally with `-alpha.N`, `-beta.N` or `-rc.N`. Other names, such as `1.2` or `1.2.0-debug`, never get an update offer. The check still reports success.
- Checks:
  - Asset URLs must be `github.com/<owner>/<repo>/releases/download/<tag>/<name>`.
  - Redirects go only to GitHub's asset hosts over HTTPS.
  - The APK is at most 200 MB, and its SHA-256 must match the checksum file.
  - The package name must match, and the version code must be higher.
  - Android refuses an APK signed with another key.
- `UpdateController.visible` says whether to show `UpdateSheet`. `hide()` closes the sheet, and the offer or the download continues in `UpdateCheckRow`. `show()` opens it again. `cancel()` stops a download and keeps the offer. A later `check()` shows a hidden offer again. While a release waits, the first `check()` of a controller always runs, so the offer comes back at each launch.
- After the download, the sheet stays open in the `Ready` state with an install button, because Android 10+ does not open the installer from the background. If the user hid the sheet, the installer does not open by itself. `install()` opens it, or downloads again if the file is gone. `dismiss()` drops the offer and deletes the file. A forced `check()` still runs in this state.
- `UpdateState.Downloading.progress` is null while the server does not give the size, and while `verifying` is true. The sheet and the row then show a progress without a percentage, with `UpdateStrings.downloadingUnknown` or `UpdateStrings.verifying`.
- The app writes the `status` of `UpdateCheckRow` for each state, such as "Version 1.1.0 is available".
- The module adds the `INTERNET` and `REQUEST_INSTALL_PACKAGES` permissions and the FileProvider `${applicationId}.kit.updates` to the app manifest. It uses `HttpURLConnection`, so it adds no HTTP library.
- Create one `UpdateController` per app, for example in the `Application` or one activity-scoped ViewModel. The first controller in a process deletes the downloads in `cacheDir/kit-updates` that an earlier run left. The scope only sets the lifetime; state changes run on the main thread.
- It stores the time and the result of the last successful check in the `kit_updates` preferences, so a failed check does not delay the next one. The app owns the setting that turns automatic checks off: if it is off, do not call `check()` at launch.
- An app that adds the module makes requests to the GitHub API, so add a line to the app's privacy notes. Do not add the module to a build for F-Droid or Google Play. Use a product flavor without it.

<h2 id="rules"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-rules.svg"><img src="assets/readme/light/h-rules.svg" alt="Rules"></picture></h2>

- Components are stateless. They take content as slots and parameters.
- `modifier: Modifier = Modifier` is the first optional parameter.
- Icons are a `Painter` from the app, usually `painterResource(R.drawable.ic_name)`. Use one painter for each icon size: a vector painter caches one image, so one of two sizes can look clipped or too large. For example, call `painterResource` again for the icon of `AboutWhatsNewButton` (18 dp) and of `AboutLinkRow` (20 dp). Exception: the check and the cross in the switch of `SettingsRow`, and the check in `FilterChips` and `ChoiceMenu`.
- kit has no string resources. Apps pass every text.
- Small view state stays inside the component that shows it, such as the search text and the open rows of `LicensesScreen`.
- kit has no DataStore, ViewModel or route types. Exception: `:update` keeps its check time in SharedPreferences and runs its work in the scope the app passes.
- Colors come from `MaterialTheme.colorScheme`, text from `MaterialTheme.typography`, spacing from `Space`.
- Motion uses `MaterialTheme.motionScheme` specs only. Exceptions: gesture-seeked transitions (`BackCard`) and infinite loops (`Skeleton`, `StatusMessage`).
- `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` only where material3 1.5.0 needs it (`LoadingIndicator`, `MaterialShapes`), and `ExperimentalMaterial3Api` only for the bottom sheet.
- Touch targets are at least 48 × 48 dp. Each component works at 200 % font scale.

<h2 id="icons"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-icons.svg"><img src="assets/readme/light/h-icons.svg" alt="Icons"></picture></h2>

Apps draw their own icons. kit's modules ship no UI icons, except the check and the cross in the switch. The icons in `assets/icons/` are for this README only.

- Vector drawable on a 24 dp canvas. The live area is 2 to 22.
- Strokes have round caps and round joins.
- Fill is white (`#FFFFFF`). Compose tints the icon.
- Selected navigation items use a filled twin of the outline icon.
- File name: `ic_<name>.xml`, and `ic_<name>_filled.xml` for the twin.

<h2 id="build"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-build.svg"><img src="assets/readme/light/h-build.svg" alt="Build and test"></picture></h2>

Requirements: JDK 21 and the Android SDK with platform `android-37.2`. Set `sdk.dir` in `local.properties` or set `ANDROID_HOME`.

```sh
git clone https://github.com/kacigaya/kit.git
cd kit
./gradlew build
uv run tools/test_gen_color_schemes.py
```

<details>
<summary><b>Tests</b></summary>

- `./gradlew build` compiles all modules, runs lint, the unit tests, and the screenshot tests. The screenshot tests use Robolectric and Roborazzi, and compare each component in light, dark and 200 % font scale with the images in `ui/src/test/screenshots/` and `update/src/test/screenshots/`. To record new images after an intended change, add `-Proborazzi.test.record=true` to `./gradlew :ui:testDebugUnitTest :update:testDebugUnitTest`.
- `uv run tools/test_gen_color_schemes.py` checks the color generator: a round trip for seed `#3D5A98`, the package rules and name checks.

</details>

<details>
<summary><b>API checks and releases</b></summary>

- `theme/api.txt`, `ui/api.txt` and `update/api.txt` list the public API. `./gradlew build` fails when a change breaks it. After an intended API change, run `./gradlew metalavaGenerateSignatureRelease` and commit the files.
- The version is `VERSION_NAME` in `gradle.properties`.
- To release, bump `VERSION_NAME`, add a section for the version to `CHANGELOG.md`, merge to `main`, and push the tag `v<version>`. `release.yml` runs the build, publishes the signed modules to Maven Central, and creates the GitHub release with that section as its notes. A published version cannot change. If the publish step fails but the version appears on Maven Central, run the failed jobs again: the workflow skips the upload and creates the GitHub release.
- The workflow needs three repository secrets: `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD` (a user token of the namespace `io.github.kacigaya`) and `SIGNING_KEY` (the armored private GPG key, without a passphrase).
- To test without a key, run `./gradlew publishToMavenLocal -PsignAllPublications=false`.

</details>

<h2 id="credits"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-credits.svg"><img src="assets/readme/light/h-credits.svg" alt="Credits"></picture></h2>

The code is copied and merged from [light-sky](https://github.com/kacigaya/light-sky), [muzik](https://github.com/kacigaya/muzik), [velin](https://github.com/kacigaya/velin), [itivio](https://github.com/kacigaya/itivio) and [cirvue](https://github.com/kacigaya/cirvue). The text in kit and the README images use the [Allo](https://allo.joshpuckett.me/) typeface by Josh Puckett, under the SIL Open Font License 1.1 ([licenses/Allo-OFL.txt](licenses/Allo-OFL.txt)). The README icons are drawn for kit with the light-sky icon rules. The color generator uses [materialyoucolor](https://pypi.org/project/materialyoucolor/).

The kit code is free software under the [GNU General Public License v3.0 or later](LICENSE) (`GPL-3.0-or-later`).
