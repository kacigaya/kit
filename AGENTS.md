# kit

Shared Jetpack Compose design system for light-sky, muzik, velin, itivio and cirvue. `README.md` has the API, the install steps and the rules.

## Toolchain

- Gradle wrapper 9.9.3, AGP 9.5.3 (built-in Kotlin), Kotlin compose plugin 2.5.0, JDK 21.
- Compose BOM 2026.12.00 (material3 1.5.0). `compileSdk` android-37.2, `minSdk` 26.
- Set `sdk.dir` in `local.properties` (not committed), or set `ANDROID_HOME`. On this host: `/home/ubuntu/android-sdk`; `ANDROID_HOME` is not set here.
- `uv` runs the Python tools. They pin `materialyoucolor==3.1.0` in inline script metadata.

## Commands

```sh
./gradlew build                                          # compile, lint, unit and screenshot tests
./gradlew :theme:testDebugUnitTest                       # contrast mapping, readableOn, generated brand, KitTheme schemes, ScreenMargin
./gradlew :ui:testDebugUnitTest                          # BackCard and component behavior, screenshots compared with ui/src/test/screenshots/
./gradlew :ui:testDebugUnitTest -Proborazzi.test.record=true   # write the screenshots again
uv run tools/test_gen_color_schemes.py                   # generator round trip, package and name checks
uv run tools/gen_color_schemes.py "#3D5A98" theme/src/test/kotlin/app/kit/theme/SampleBrand.kt   # regenerate the test brand
```

## Layout

- `theme/`: `KitTheme.kt` (theme, `KitBrand`, `ThemeMode`, contrast), `Typography.kt` (Allo), `Tokens.kt` (`Space`, `KitEasing`, `screenCornerRadius`, `readableOn`), `res/font/allo_variable.ttf`.
- `ui/`: one file per component group. Tests in `ui/src/test/`, reference images in `ui/src/test/screenshots/`.
- `ui/src/main/res/drawable-nodpi/kit_developer_avatar.webp`: developer avatar for `AboutDeveloperRow` (GitHub avatar, 256 px WebP, about 7 KB).
- `tools/gen_color_schemes.py`: ported from velin. `SampleBrand.kt` (theme tests) and `TestBrand.kt` (ui tests) are generated from seed `#3D5A98` and match velin's `Color.kt`.

## Rules

- Copy and merge from the apps. Do not invent new designs. Exception: `AboutDeveloperRow` and the license screens come from a mockup the owner approved.
- Do not modify the apps from this repo.
- itivio's bottom-card screen motion stays in itivio.
- Lint reports three "newer version available" notices (Gradle 9.9.4, navigationevent 1.2.0, Roborazzi 1.82.0). The versions match the apps on purpose.
- Screenshots: Robolectric SDK 35, `en-rGB-w412dp-h915dp-xhdpi`, NATIVE graphics, color distance 0.02. Each component has `light`, `dark` and `font200` images. After a UI change, record, inspect, then run `./gradlew build`.
- The Allo font file is unmodified upstream Allo (SHA-256 `216d1457…3c75`, the same file as light-sky). Keep `licenses/Allo-OFL.txt` with it.
