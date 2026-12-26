package app.kit.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.lerp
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
 * contrast setting (Android 14+), because dynamic schemes already do. A change of the colors, such as from light
 * to dark, fades. It is instant while system animations are off.
 */
@Composable
fun KitTheme(
    brand: KitBrand,
    themeMode: ThemeMode = ThemeMode.System,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = themeMode.isDark()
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
        colorScheme = faded(colorScheme),
        motionScheme = MotionScheme.expressive(),
        typography = typography,
        content = content,
    )
}

/** The first frame of a change still shows the old colors, so the fade starts from what is on the screen. */
@Composable
private fun faded(scheme: ColorScheme): ColorScheme {
    var from by remember { mutableStateOf(scheme) }
    var to by remember { mutableStateOf(scheme) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(scheme) {
        if (scheme === to) return@LaunchedEffect
        from = if (progress.value == 1f) to else lerp(from, to, progress.value)
        to = scheme
        progress.snapTo(0f)
        progress.animateTo(1f, MotionScheme.expressive().slowEffectsSpec())
    }
    return if (progress.value == 1f) to else lerp(from, to, progress.value)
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

internal fun lerp(from: ColorScheme, to: ColorScheme, fraction: Float): ColorScheme = ColorScheme(
    primary = lerp(from.primary, to.primary, fraction),
    onPrimary = lerp(from.onPrimary, to.onPrimary, fraction),
    primaryContainer = lerp(from.primaryContainer, to.primaryContainer, fraction),
    onPrimaryContainer = lerp(from.onPrimaryContainer, to.onPrimaryContainer, fraction),
    inversePrimary = lerp(from.inversePrimary, to.inversePrimary, fraction),
    secondary = lerp(from.secondary, to.secondary, fraction),
    onSecondary = lerp(from.onSecondary, to.onSecondary, fraction),
    secondaryContainer = lerp(from.secondaryContainer, to.secondaryContainer, fraction),
    onSecondaryContainer = lerp(from.onSecondaryContainer, to.onSecondaryContainer, fraction),
    tertiary = lerp(from.tertiary, to.tertiary, fraction),
    onTertiary = lerp(from.onTertiary, to.onTertiary, fraction),
    tertiaryContainer = lerp(from.tertiaryContainer, to.tertiaryContainer, fraction),
    onTertiaryContainer = lerp(from.onTertiaryContainer, to.onTertiaryContainer, fraction),
    background = lerp(from.background, to.background, fraction),
    onBackground = lerp(from.onBackground, to.onBackground, fraction),
    surface = lerp(from.surface, to.surface, fraction),
    onSurface = lerp(from.onSurface, to.onSurface, fraction),
    surfaceVariant = lerp(from.surfaceVariant, to.surfaceVariant, fraction),
    onSurfaceVariant = lerp(from.onSurfaceVariant, to.onSurfaceVariant, fraction),
    surfaceTint = lerp(from.surfaceTint, to.surfaceTint, fraction),
    inverseSurface = lerp(from.inverseSurface, to.inverseSurface, fraction),
    inverseOnSurface = lerp(from.inverseOnSurface, to.inverseOnSurface, fraction),
    error = lerp(from.error, to.error, fraction),
    onError = lerp(from.onError, to.onError, fraction),
    errorContainer = lerp(from.errorContainer, to.errorContainer, fraction),
    onErrorContainer = lerp(from.onErrorContainer, to.onErrorContainer, fraction),
    outline = lerp(from.outline, to.outline, fraction),
    outlineVariant = lerp(from.outlineVariant, to.outlineVariant, fraction),
    scrim = lerp(from.scrim, to.scrim, fraction),
    surfaceBright = lerp(from.surfaceBright, to.surfaceBright, fraction),
    surfaceDim = lerp(from.surfaceDim, to.surfaceDim, fraction),
    surfaceContainer = lerp(from.surfaceContainer, to.surfaceContainer, fraction),
    surfaceContainerHigh = lerp(from.surfaceContainerHigh, to.surfaceContainerHigh, fraction),
    surfaceContainerHighest = lerp(from.surfaceContainerHighest, to.surfaceContainerHighest, fraction),
    surfaceContainerLow = lerp(from.surfaceContainerLow, to.surfaceContainerLow, fraction),
    surfaceContainerLowest = lerp(from.surfaceContainerLowest, to.surfaceContainerLowest, fraction),
    primaryFixed = lerp(from.primaryFixed, to.primaryFixed, fraction),
    primaryFixedDim = lerp(from.primaryFixedDim, to.primaryFixedDim, fraction),
    onPrimaryFixed = lerp(from.onPrimaryFixed, to.onPrimaryFixed, fraction),
    onPrimaryFixedVariant = lerp(from.onPrimaryFixedVariant, to.onPrimaryFixedVariant, fraction),
    secondaryFixed = lerp(from.secondaryFixed, to.secondaryFixed, fraction),
    secondaryFixedDim = lerp(from.secondaryFixedDim, to.secondaryFixedDim, fraction),
    onSecondaryFixed = lerp(from.onSecondaryFixed, to.onSecondaryFixed, fraction),
    onSecondaryFixedVariant = lerp(from.onSecondaryFixedVariant, to.onSecondaryFixedVariant, fraction),
    tertiaryFixed = lerp(from.tertiaryFixed, to.tertiaryFixed, fraction),
    tertiaryFixedDim = lerp(from.tertiaryFixedDim, to.tertiaryFixedDim, fraction),
    onTertiaryFixed = lerp(from.onTertiaryFixed, to.onTertiaryFixed, fraction),
    onTertiaryFixedVariant = lerp(from.onTertiaryFixedVariant, to.onTertiaryFixedVariant, fraction),
)
