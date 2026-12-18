<div align="center">

<picture><source media="(prefers-color-scheme: dark) and (max-width: 640px)" srcset="assets/readme/dark/banner-m.svg"><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/banner.svg"><source media="(max-width: 640px)" srcset="assets/readme/light/banner-m.svg"><img src="assets/readme/light/banner.svg" alt="kit: One design system for five Android apps" width="100%"></picture>

<a href="#install"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-install.svg"><img src="assets/readme/light/btn-install.svg" alt="Install"></picture></a>
<a href="#components"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-components.svg"><img src="assets/readme/light/btn-components.svg" alt="Components"></picture></a>
<a href="#rules"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/btn-rules.svg"><img src="assets/readme/light/btn-rules.svg" alt="Rules"></picture></a>

<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-m3e.svg"><img src="assets/readme/light/badge-m3e.svg" alt="Material 3 Expressive"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-allo.svg"><img src="assets/readme/light/badge-allo.svg" alt="Allo typeface"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/badge-submodule.svg"><img src="assets/readme/light/badge-submodule.svg" alt="Git submodule"></picture>

</div>

The shared Jetpack Compose design system of light-sky, muzik, velin, itivio and cirvue. Its code is copied and merged from those apps. It is not a new design.

- `:theme` (`app.kit:theme`): `KitTheme`, `KitBrand`, `ThemeMode`, Allo typography, tokens.
- `:ui` (`app.kit:ui`, depends on `:theme`): stateless components.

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
| `SettingsGroup`, `SettingsRow` | <img src="ui/src/test/screenshots/settings-light.png" width="320" alt="SettingsGroup and SettingsRow, light theme"> | <img src="ui/src/test/screenshots/settings-dark.png" width="320" alt="SettingsGroup and SettingsRow, dark theme"> |
| `ThemePicker` | <img src="ui/src/test/screenshots/theme-picker-light.png" width="320" alt="ThemePicker, light theme"> | <img src="ui/src/test/screenshots/theme-picker-dark.png" width="320" alt="ThemePicker, dark theme"> |
| `ChoiceButtons` | <img src="ui/src/test/screenshots/choice-buttons-light.png" width="320" alt="ChoiceButtons, light theme"> | <img src="ui/src/test/screenshots/choice-buttons-dark.png" width="320" alt="ChoiceButtons, dark theme"> |
| `StatusMessage` | <img src="ui/src/test/screenshots/status-message-light.png" width="320" alt="StatusMessage, light theme"> | <img src="ui/src/test/screenshots/status-message-dark.png" width="320" alt="StatusMessage, dark theme"> |
| `Skeleton`, `Bone` | <img src="ui/src/test/screenshots/skeleton-light.png" width="320" alt="Skeleton and Bone, light theme"> | <img src="ui/src/test/screenshots/skeleton-dark.png" width="320" alt="Skeleton and Bone, dark theme"> |
| `AboutDeveloperRow` | <img src="ui/src/test/screenshots/about-developer-row-light.png" width="320" alt="AboutDeveloperRow, light theme"> | <img src="ui/src/test/screenshots/about-developer-row-dark.png" width="320" alt="AboutDeveloperRow, dark theme"> |

</details>

<h2 id="install"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-install.svg"><img src="assets/readme/light/h-install.svg" alt="Install"></picture></h2>

kit is not published to Maven. Each app adds it as a Git submodule at `<app>/kit` and includes its build.

```sh
git submodule add https://github.com/kacigaya/kit.git kit
```

`settings.gradle.kts`:

```kotlin
includeBuild("kit") {
    dependencySubstitution {
        substitute(module("app.kit:theme")).using(project(":theme"))
        substitute(module("app.kit:ui")).using(project(":ui"))
    }
}
```

`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("app.kit:ui")
}
```

kit is built from source with its own `local.properties`, which Git ignores. After a fresh clone, copy the app's `local.properties` into `kit/`, or set `ANDROID_HOME`, or the build fails with "SDK location not found". In CI, check out with `submodules: recursive` and set `ANDROID_HOME`.

Requirements for the app:
- The same Android Gradle Plugin version as kit (AGP 9.5.3). Gradle refuses two AGP versions in one build.
- `compileSdk` android-37.2 (`release(37) { minorApiLevel = 2 }`), because Compose UI 1.13 needs 37.1 or later.
- kit exposes Compose BOM 2026.12.00 (material3 1.5.0) and Kotlin stdlib 2.5.0. Gradle picks the highest version, so an app on an older BOM is upgraded when it adds kit.

To update kit, run `git submodule update --remote kit` and commit the new submodule commit.

<h2 id="theme"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-theme.svg"><img src="assets/readme/light/h-theme.svg" alt="Theme"></picture></h2>

Generate the app's fallback color schemes once, from the brand seed color:

```sh
uv run kit/tools/gen_color_schemes.py "#3D5A98" app/src/main/kotlin/app/example/ui/theme/ExampleBrand.kt
```

The script writes `val ExampleBrand = KitBrand(...)` (tonal spot, 2021 spec, standard, medium and high contrast, light and dark). It takes the package from the path after `src/<source set>/kotlin/` or `java/`, and the value name from the file name. It stops if a package segment or the file name is not a valid Kotlin name. Regenerate the file instead of editing it. kit holds no app colors.

```kotlin
KitTheme(brand = ExampleBrand.copy(rond = 100f), themeMode = themeMode) { App() }
```

- `KitTheme` wraps `MaterialExpressiveTheme` with `MotionScheme.expressive()`.
- On API 31+ with `dynamicColor = true`, it uses dynamic color. Otherwise it uses the brand schemes for the system contrast level (API 34+ listens for changes).
- `ThemeMode` is `System`, `Light` or `Dark`. There is no AMOLED mode.
- `KitBrand.rond` sets the Allo `ROND` axis (0 to 100, default 50).

### Typography

Allo 1.204 variable font (`wght` 100–900, `opsz` 9–32, `ROND` 0–100), bundled in `:theme` under the SIL Open Font License 1.1 (`licenses/Allo-OFL.txt`).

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
| `Skeleton`, `Bone`, `TextBone` | light-sky, itivio, muzik |
| `StatusMessage`, `LoadingPane` | velin, muzik, itivio |
| `SettingsGroup`, `SettingsRow`, `SectionTitle`, `IconTile` | velin, muzik, itivio |
| `ChoiceButtons`, `Choice`, `ThemePicker` | itivio, velin |
| `AboutScreen`, `AboutLinkRow`, `AboutDeveloperRow` | velin, itivio (`AboutDeveloperRow`: new, approved mockup) |
| `LicensesScreen`, `LicenseTextScreen`, `LicenseGroup`, `LicenseEntry` | new (approved mockup) |

`AboutDeveloperRow` shows the developer avatar that kit bundles as `kit_developer_avatar`, so apps make no network request. The app passes the name and summary. `LicensesScreen` and `LicenseTextScreen` use the same top bar as `AboutScreen`, and the app passes the groups and reads each license text from its own resources. All three take `contentPadding` for the list (default: `Space.ScreenMargin` at the sides, 8 dp at the top and bottom). An app with a floating bar adds the bar height to the bottom, so the last row can scroll above the bar.

- `BackCard`: put `BackCardPage` in a `NavEntryDecorator` and pass `BackCardTransform` as `predictivePopTransitionSpec` of `NavDisplay`. `rememberBackCard { backStack.size }` follows the gesture through the navigation event dispatcher. `NavDisplay` keeps the back handler. Keep entry metadata maps stable (`remember` or a top-level `val`).
- `FloatingNavBar`: tabs are `Triple(key, label, icon)`. The icon slot gets the content color.
- `Skeleton` pulses every 900 ms. It stops while system animations are off and follows changes to that setting.
- `StatusMessage` and `LoadingPane` take the full width and the height that `modifier` sets. Pass `Modifier.fillMaxSize()` for a full pane; pass nothing for an inline message. `StatusMessage` scrolls when its content is taller than its height.
- `SettingsRow` dims to 38 % when `enabled = false`, in every mode.
- `ChoiceButtons` turns into a radio list from font scale 1.5.

<h2 id="rules"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-rules.svg"><img src="assets/readme/light/h-rules.svg" alt="Rules"></picture></h2>

- Components are stateless. They take content as slots and parameters.
- `modifier: Modifier = Modifier` is the first optional parameter.
- Icons are a `Painter` from the app, usually `painterResource(R.drawable.ic_name)`.
- kit has no string resources. Apps pass every text.
- kit has no DataStore, ViewModel or route types.
- Colors come from `MaterialTheme.colorScheme`, text from `MaterialTheme.typography`, spacing from `Space`.
- Motion uses `MaterialTheme.motionScheme` specs only. Exceptions: gesture-seeked transitions (`BackCard`) and infinite loops (`Skeleton`, `StatusMessage`).
- `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` only where material3 1.5.0 needs it (`LoadingIndicator`, `MaterialShapes`).
- Touch targets are at least 48 × 48 dp. Each component works at 200 % font scale.

<h2 id="icons"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-icons.svg"><img src="assets/readme/light/h-icons.svg" alt="Icons"></picture></h2>

Apps draw their own icons. kit's modules ship no UI icons. The icons in `assets/icons/` are for this README only.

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

- `./gradlew build` compiles both modules, runs lint, the unit tests, and the screenshot tests. The screenshot tests use Robolectric and Roborazzi, and compare each component in light, dark and 200 % font scale with the images in `ui/src/test/screenshots/`. To record new images after an intended change, add `-Proborazzi.test.record=true` to `./gradlew :ui:testDebugUnitTest`.
- `uv run tools/test_gen_color_schemes.py` checks the color generator: a round trip for seed `#3D5A98`, the package rules and name checks.

</details>

<h2 id="credits"><picture><source media="(prefers-color-scheme: dark)" srcset="assets/readme/dark/h-credits.svg"><img src="assets/readme/light/h-credits.svg" alt="Credits"></picture></h2>

The code is copied and merged from [light-sky](https://github.com/kacigaya/light-sky), [muzik](https://github.com/kacigaya/muzik), [velin](https://github.com/kacigaya/velin), [itivio](https://github.com/kacigaya/itivio) and [cirvue](https://github.com/kacigaya/cirvue). The text in kit and the README images use the [Allo](https://allo.joshpuckett.me/) typeface by Josh Puckett, under the SIL Open Font License 1.1 ([licenses/Allo-OFL.txt](licenses/Allo-OFL.txt)). The README icons are drawn for kit with the light-sky icon rules. The color generator uses [materialyoucolor](https://pypi.org/project/materialyoucolor/).

The kit code is free software under the [GNU General Public License v3.0 or later](LICENSE) (`GPL-3.0-or-later`).
