package app.kit.theme

import android.app.Activity
import android.content.ContextWrapper
import android.graphics.Color
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightScrim = Color.argb(0xe6, 0xff, 0xff, 0xff)
private val DarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

@Composable
internal fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

/**
 * Makes the icons of the status bar and the navigation bar readable on the colors of [themeMode]. After
 * `enableEdgeToEdge()` they follow the device, so on Android 8 to 11 a dark app on a light device has dark icons.
 * Put it in `setContent`, beside [KitTheme] with the same [themeMode]. It does nothing outside an activity.
 */
@Composable
fun SystemBarIcons(themeMode: ThemeMode) {
    val dark = themeMode.isDark()
    val view = LocalView.current
    SideEffect {
        val activity = generateSequence(view.context) { (it as? ContextWrapper)?.baseContext }.firstNotNullOfOrNull { it as? Activity }
        val window = activity?.window ?: return@SideEffect
        with(WindowCompat.getInsetsController(window, view)) {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) window.navigationBarColor = if (dark) DarkScrim else LightScrim
    }
}
