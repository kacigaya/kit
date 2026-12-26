# Changelog

`release.yml` copies the section of a version into its GitHub release.

## 0.5.0

### Upgrade from 0.4.1

- Add `downloadingUnknown` and `verifying` to `UpdateStrings`.
- Handle null in `UpdateState.Downloading.progress`. It is now `Float?`, and null means that the size is unknown.
- To keep the theme fade smooth, add `android:configChanges="uiMode"` to the activity in the manifest. Without it, Android recreates the activity after `setAppNightMode` and cuts the fade short.

### New

- `AdaptiveNavigation`: `FloatingNavBar` on a phone, and a navigation rail from 600 dp. The page keeps its state when the window changes size.
- `SelectionToolbar`: actions for selected items. The actions that do not fit move into a menu.
- `SearchField`, `SplitButton`, `DateDialog` and `TimeDialog`.
- `StatusMessage`: a second action with `secondaryLabel` and `onSecondary`.
- `KitScreen` is public, and has `actions` for the top bar.
- `SystemBarIcons`: keeps the system bar icons readable on Android 8 to 11 when the app is dark and the device is light.

### Changed

- `KitTheme` fades between color schemes, such as from light to dark. The change is instant while system animations are off.
- Five more buttons change shape on press, as the other buttons in kit do.
- An update that the user did not install comes back at each launch.

### Fixed

- The update sheet and row no longer stay at 0% when the server does not send the file size. They show progress without a percentage, also while kit checks the file.
- A screen reader no longer reads each percent of a download.
- Release notes that are `null` on GitHub stay empty.

## 0.4.1

### Fixed

- The search icon of the license screen is no longer clipped when nothing matches the search and the theme changes.

If your app shows one vector icon at two sizes, use one painter for each size to prevent the same problem.

## 0.4.0

### New

- `ActionSheet`: large buttons and rows with the actions for one item.
- `ConfirmDialog` and `NameDialog`. `NameDialog` trims the text, and refuses a blank name or one over `NameLimit`.
- `Banner`: a message for a state that lasts, such as no connection.
- `RefreshBox`: pull-to-refresh with the expressive loading indicator. `RefreshButton` does the same from the app bar.
- `RadioRow`, `SliderRow` and `ProgressRow`: new rows for a `SettingsGroup`.
- `NumberField`: a number that the user scrolls, or types with the keyboard.
- `FilterChips` for filters that combine, and `ChoiceMenu` for choices such as the sort order.
- `AddMenu`: a floating button that opens a menu. Put it last in a `Box` that fills the page, and do not align it.

## 0.3.0

### Upgrade from 0.2.0

- Use `UpdateSheet` instead of `UpdateDialog`. Pass `updates.visible`, `updates::cancel` and `updates::hide`.
- Pass `state`, `strings` and `onShow` to `UpdateCheckRow`.
- `SettingsRow` shows icons without a tile. To keep the tile, pass `plainIcon = false`.

### New

- About: `appIcon`, and a menu beside "What's new" (`AboutMenu`).
- Licenses: a search field (`LicenseSearch`) and rows that open in place (`LicenseDetails`).
- Updates: the user can hide the sheet, and the download continues in the settings row.
- `StatusMessage` shows a loading indicator in its button. `FloatingNavBar` can hide on scroll.
- The titles of the About and license screens are bold, and switches show a check or a cross.

## 0.2.0

### Upgrade from 0.1.0

- Use the same version for all kit modules, because the compiled signature of `SettingsRow` changed.

### New

- `SettingsRow(plainIcon = true)` shows a plain icon without the colored tile. The tile stays the default.

## 0.1.0

First public release, with `kit-theme`, `kit-ui` and `kit-update`.
