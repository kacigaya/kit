package app.kit.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode { System, Light, Dark }

/**
 * An app's brand: the six fallback color schemes, used when dynamic color is off or unavailable
 * (API < 31), and the Allo `ROND` axis value. Generate the schemes with `tools/gen_color_schemes.py`.
 */
@Immutable
data class KitBrand(
    val light: ColorScheme,
    val dark: ColorScheme,
    val lightMediumContrast: ColorScheme,
    val darkMediumContrast: ColorScheme,
    val lightHighContrast: ColorScheme,
    val darkHighContrast: ColorScheme,
    val rond: Float = 50f,
)

/**
 * Dynamic color on Android 12+. Otherwise the brand's fallback schemes, which follow the system
 * contrast setting (Android 14+), because dynamic schemes already do.
 */
@Composable
fun KitTheme(
    brand: KitBrand,
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    var contrast by remember(context) { mutableFloatStateOf(systemContrast(context)) }
    DisposableEffect(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val manager = context.getSystemService(UiModeManager::class.java)
            val listener = UiModeManager.ContrastChangeListener { contrast = it }
            manager?.addContrastChangeListener(context.mainExecutor, listener)
            contrast = manager?.contrast ?: 0f
            onDispose { manager?.removeContrastChangeListener(listener) }
        } else {
            onDispose {}
        }
    }
    val colorScheme = remember(context, brand, darkTheme, dynamicColor, contrast) {
        colorScheme(context, brand, darkTheme, dynamicColor, contrast)
    }
    val typography = remember(brand.rond) { kitTypography(brand.rond) }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = typography,
        content = content,
    )
}

private fun colorScheme(context: Context, brand: KitBrand, darkTheme: Boolean, dynamicColor: Boolean, contrast: Float): ColorScheme {
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return brand.scheme(darkTheme, contrastLevel(contrast))
}

internal enum class Contrast { Standard, Medium, High }

internal fun KitBrand.scheme(darkTheme: Boolean, contrast: Contrast): ColorScheme = when (contrast) {
    Contrast.Standard -> if (darkTheme) dark else light
    Contrast.Medium -> if (darkTheme) darkMediumContrast else lightMediumContrast
    Contrast.High -> if (darkTheme) darkHighContrast else lightHighContrast
}

private fun systemContrast(context: Context): Float {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return 0f
    return context.getSystemService(UiModeManager::class.java)?.contrast ?: 0f
}

/** Platform levels are 0 (standard), 0.5 (medium) and 1 (high). */
internal fun contrastLevel(level: Float): Contrast = when {
    level >= 0.75f -> Contrast.High
    level >= 0.25f -> Contrast.Medium
    else -> Contrast.Standard
}
