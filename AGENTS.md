# kit

Public Jetpack Compose UI library (GPL-3.0-or-later), also used by light-sky, muzik, velin, itivio and cirvue. Published as `io.github.kacigaya:kit-theme`, `kit-ui` and `kit-update`; the Kotlin packages are `app.kit.*`. A `v<version>` tag on `main` runs `release.yml`, which publishes to Maven Central and creates the GitHub release. A published version cannot change, so bump `VERSION_NAME` before each release. In the same commit, list the user-visible changes and upgrade steps in a `CHANGELOG.md` section `## <version>`. The workflow copies it into the GitHub release, and fails without it. `README.md` has the API, the install steps and the rules.

## Toolchain

- Gradle wrapper 9.9.3, AGP 9.5.3 (built-in Kotlin), Kotlin compose plugin 2.5.0, JDK 21.
- Compose BOM 2026.12.00 (material3 1.5.0). `compileSdk` android-37.2, `minSdk` 26.
- Set `sdk.dir` in `local.properties` (not committed), or set `ANDROID_HOME`. On this host: `/home/ubuntu/android-sdk`; `ANDROID_HOME` is not set here.
- `uv` runs the Python tools. They pin `materialyoucolor==3.1.0` in inline script metadata.

## Commands

```sh
./gradlew build                                          # compile, lint, API check, unit and screenshot tests
./gradlew metalavaGenerateSignatureRelease               # write */api.txt again after an intended API change
./gradlew publishToMavenLocal -PsignAllPublications=false   # test the artifacts without a GPG key
./gradlew :theme:testDebugUnitTest                       # contrast mapping, readableOn, generated brand, KitTheme schemes, ScreenMargin, night mode, forced dark opt-out, theme fade, system bar icons
./gradlew :ui:testDebugUnitTest                          # BackCard and component behavior, openLink, time text, screenshots compared with ui/src/test/screenshots/
./gradlew :update:testDebugUnitTest                      # release parsing, download checks, UpdateController, sheet screenshots
./gradlew :ui:testDebugUnitTest :update:testDebugUnitTest -Proborazzi.test.record=true   # write the screenshots again
uv run tools/test_gen_color_schemes.py                   # generator round trip, package and name checks
uv run tools/gen_color_schemes.py "#3D5A98" theme/src/test/kotlin/app/kit/theme/SampleBrand.kt   # regenerate the test brand
```

## Layout

- `theme/`: `KitTheme.kt` (theme, `KitBrand`, `ThemeMode`, contrast, the fade between schemes), `SystemBars.kt` (`SystemBarIcons`), `NightMode.kt` (`setAppNightMode`, which also applies `KitNoSystemDarkening` from `res/values/styles.xml` and `res/values-v36/styles.xml` to the activity and its window), `Typography.kt` (Allo), `Tokens.kt` (`Space`, `KitEasing`, `screenCornerRadius`, `readableOn`), `res/font/allo_variable.ttf`.
- `ui/`: one file per component group. Tests in `ui/src/test/`, reference images in `ui/src/test/screenshots/`.
- `update/`: `GitHubUpdates.kt` (`UpdateSource`, release parsing, verified download over `HttpURLConnection`), `UpdateController.kt` (state, 24 h interval), `UpdateSheet.kt` (`UpdateSheet`, `UpdateCheckRow`), manifest with the install permission and FileProvider. Ported from muzik's `Updates.kt`, `UpdateModel.kt` and `UpdateDialog.kt`. `TestBrand.kt` is a generated copy of the ui one.
- `gradle.properties`: group, version and shared POM values. `<module>/gradle.properties`: artifact name and description. `<module>/api.txt`: public API signatures.
- `tools/gen_color_schemes.py`: ported from velin. `SampleBrand.kt` (theme tests) and `TestBrand.kt` (ui and update tests) are generated from seed `#3D5A98` and match velin's `Color.kt`.

## Website

`site/` is the documentation page: a Next.js static export with plain CSS, at https://kacigaya.github.io/kit/. It needs Node 24 or later.

```sh
cd site
npm ci
npm test                                 # component names and parameters against */api.txt, demos, contrast
PAGES_BASE_PATH=/kit npm run build       # writes site/out/
```

- `app/content.ts` has all texts and code samples. When a public API or a component changes, update it.
- The components on the page are interactive HTML copies, not images. `app/kit.tsx` has the components, `app/demos.tsx` has one demo for each entry of `content.ts` and the app phones, and `app/demos.css` has the styles. When the look or behavior of a component changes, change its copy too.
- `app/demo-themes.css`: the light and dark schemes of the test brand, muzik, light-sky and itivio with `light-dark()`, and the `MaterialShapes` as polygons. Set `color-scheme` only in CSS classes, because the build rewrites `light-dark()` and ignores inline styles.
- `app/demo-data.ts`: icons and license lists copied from the apps.
- `scripts/assets.mjs` runs before the tests and the build. It makes `logo.svg` from `assets/icons/kit.svg`. The version comes from `VERSION_NAME`.
- The app phones show muzik, light-sky and itivio in the design of kit 0.4.0. The apps still use kit 0.2.0. `public/apps/muzik-settings-light.jpg` is a mockup for the social image.
- `app/fonts/`: Allo with `ROND` 50, Latin only, made with fontTools from `allo_variable.ttf`. Keep `OFL.txt` with it.
- `app/highlight.ts`: colors the Kotlin and shell samples at build time.
- `app/tokens.css`: the light and dark schemes of the test brand, seed `#3D5A98`.
- `.github/workflows/pages.yml` tests and builds on pull requests, and deploys on a push to `main` that changes the site, the API files or the version.

## Rules

- Copy and merge from the apps. Do not invent new designs. Exception: `AboutDeveloperRow`, the license screens, the About app icon and version menu, `UpdateSheet`, `SliderRow`, `NumberField`, `ProgressRow`, `FilterChips`, `ChoiceMenu`, `AddMenu`, `AdaptiveNavigation`, `SelectionToolbar`, `SplitButton`, `SearchField`, `DateDialog`, `TimeDialog` and the second action of `StatusMessage` come from mockups the owner approved.
- Draw icons plain, with no tile or shape behind them. The owner asked for this. `StatusMessage`, `UpdateSheet` and `IconTile` are older.
- Do not modify the apps from this repo.
- Keep app and owner content (avatars, names, links) out of the modules. Apps pass it in.
- The API check uses Metalava, because Kotlin 2.5.0 `abiValidation` does not work with the built-in Kotlin of AGP 9.5.3.
- `:update` is the only module with state and network access. The owner approved it. Keep `:theme` and `:ui` stateless.
- itivio's bottom-card screen motion stays in itivio.
- Lint reports six "newer version available" notices (Gradle 9.9.4, navigationevent 1.2.0, activity-compose 1.13.1, lifecycle-runtime-compose, core 1.20.0, Roborazzi 1.82.0). The versions match the apps on purpose. core 1.19.0 and lifecycle 2.10.0 are the versions the build resolves through Compose today.
- Screenshots: Robolectric SDK 35, `en-rGB-w412dp-h915dp-xhdpi`, NATIVE graphics, color distance 0.02. Each component has `light`, `dark` and `font200` images. After a UI change, record, inspect, then run `./gradlew build`.
- The Allo font file is unmodified upstream Allo (SHA-256 `216d1457…3c75`, the same file as light-sky). Keep `licenses/Allo-OFL.txt` with it. `theme/build.gradle.kts` packs every file in `licenses/` into the AAR.
