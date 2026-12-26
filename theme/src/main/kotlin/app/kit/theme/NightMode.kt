package app.kit.theme

import android.app.Activity
import android.app.UiModeManager
import android.content.Context
import android.os.Build

/**
 * Saves [themeMode] as the app's night mode in Android (12+), so the splash screen, the window
 * background and WebView content follow the in-app choice, also at the next launch. Call it when the
 * setting changes, and in `onCreate` with the activity. Before Android 12 it does not save the mode.
 *
 * A change makes Android recreate the activity, which cuts the fade of [KitTheme] short. To keep the activity, add
 * `uiMode` to its `android:configChanges` in the manifest.
 *
 * With an activity, it also stops Android from darkening its windows, dialogs and menus. A phone in
 * dark mode with "Expanded dark theme" (Android 16+) or a forced dark mode inverts each window that
 * has a light theme, so the Light choice showed dark. Call it before the window attaches: a later
 * call, such as from a composition, can leave the window dark. Call it after `setTheme` and
 * `installSplashScreen`, which can undo it.
 *
 * On Android 16+ the activity theme is then not marked as light. The text selection toolbar is dark, and
 * a WebView reports a dark color scheme. Create a WebView with
 * `ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault_DayNight)` to follow the choice.
 */
fun setAppNightMode(context: Context, themeMode: ThemeMode) {
    if (context is Activity) {
        context.theme.applyStyle(R.style.KitNoSystemDarkening, true)
        context.window.decorView.context.theme.applyStyle(R.style.KitNoSystemDarkening, true)
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
        when (themeMode) {
            ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
        },
    )
}
