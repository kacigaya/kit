# kit

The shared Jetpack Compose design system of light-sky, muzik, velin, itivio and cirvue. Its code is copied and merged from those apps. It is not a new design.

- `:theme` (`app.kit:theme`): `KitTheme`, `KitBrand`, `ThemeMode`, Allo typography, tokens.
- `:ui` (`app.kit:ui`, depends on `:theme`): stateless components.

## Install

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

## Theme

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

## Components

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

`AboutDeveloperRow` shows the developer avatar that kit bundles as `kit_developer_avatar`, so apps make no network request. The app passes the name and summary. `LicensesScreen` and `LicenseTextScreen` use the same top bar as `AboutScreen`, and the app passes the groups and reads each license text from its own resources.

- `BackCard`: put `BackCardPage` in a `NavEntryDecorator` and pass `BackCardTransform` as `predictivePopTransitionSpec` of `NavDisplay`. `rememberBackCard { backStack.size }` follows the gesture through the navigation event dispatcher. `NavDisplay` keeps the back handler. Keep entry metadata maps stable (`remember` or a top-level `val`).
- `FloatingNavBar`: tabs are `Triple(key, label, icon)`. The icon slot gets the content color.
- `Skeleton` pulses every 900 ms. It stops while system animations are off and follows changes to that setting.
- `StatusMessage` and `LoadingPane` take the full width and the height that `modifier` sets. Pass `Modifier.fillMaxSize()` for a full pane; pass nothing for an inline message. `StatusMessage` scrolls when its content is taller than its height.
- `SettingsRow` dims to 38 % when `enabled = false`, in every mode.
- `ChoiceButtons` turns into a radio list from font scale 1.5.

## Rules

- Components are stateless. They take content as slots and parameters.
- `modifier: Modifier = Modifier` is the first optional parameter.
- Icons are a `Painter` from the app, usually `painterResource(R.drawable.ic_name)`.
- kit has no string resources. Apps pass every text.
- kit has no DataStore, ViewModel or route types.
- Colors come from `MaterialTheme.colorScheme`, text from `MaterialTheme.typography`, spacing from `Space`.
- Motion uses `MaterialTheme.motionScheme` specs only. Exceptions: gesture-seeked transitions (`BackCard`) and infinite loops (`Skeleton`, `StatusMessage`).
- `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` only where material3 1.5.0 needs it (`LoadingIndicator`, `MaterialShapes`).
- Touch targets are at least 48 × 48 dp. Each component works at 200 % font scale.

## Icons

Apps draw their own icons. kit ships none.

- Vector drawable on a 24 dp canvas. The live area is 2 to 22.
- Strokes have round caps and round joins.
- Fill is white (`#FFFFFF`). Compose tints the icon.
- Selected navigation items use a filled twin of the outline icon.
- File name: `ic_<name>.xml`, and `ic_<name>_filled.xml` for the twin.

## License

The Allo font is under the SIL Open Font License 1.1: `licenses/Allo-OFL.txt`.
