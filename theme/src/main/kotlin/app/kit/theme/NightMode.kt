package app.kit.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build

/**
 * Saves [themeMode] as the app's night mode in Android (12+), so the splash screen, the window
 * background and WebView content follow the in-app choice, also at the next launch. Call it when the
 * setting changes and once at startup. Before Android 12 it does nothing.
 */
fun setAppNightMode(context: Context, themeMode: ThemeMode) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(
        when (themeMode) {
            ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
        },
    )
}
