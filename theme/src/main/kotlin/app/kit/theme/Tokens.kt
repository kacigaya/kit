package app.kit.theme

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing on the 4 dp grid. */
object Space {
    val S2 = 2.dp
    val S4 = 4.dp
    val S8 = 8.dp
    val S12 = 12.dp
    val S16 = 16.dp
    val S24 = 24.dp
    val S32 = 32.dp
    val S48 = 48.dp
    val CardPadding = 16.dp

    /** Lines of text longer than this are hard to read on a wide screen. */
    val ContentMaxWidth = 840.dp

    /** 16 dp in compact windows, 24 dp from the medium width class (600 dp). */
    val ScreenMargin: Dp
        @Composable @ReadOnlyComposable
        get() = if (with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= 600.dp) 24.dp else 16.dp
}

object KitEasing {
    /** Maps back gesture progress to its preview: most of the movement comes early, as in the system back animations. */
    val BackGesture = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}

/** The radius of the `extraLarge` shape, for screens that give no corner radius. */
private val FallbackCornerRadius = 28.dp

/**
 * The corner radius of the screen, so sheets and screen cards have the shape of the device.
 * Android 12 and later give it. Older versions, square screens, and tests get 28 dp.
 */
@Composable
fun screenCornerRadius(): Dp {
    val view = LocalView.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    return remember(view, density, configuration) {
        val px = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            view.display?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius ?: 0
        } else {
            0
        }
        if (px > 0) with(density) { px.toDp() } else FallbackCornerRadius
    }
}

/**
 * A content color for text on [container]: [preferred] when it has a WCAG contrast of at least
 * 4.5:1, otherwise black or white, whichever has more contrast. A translucent [preferred] is
 * measured as drawn over [container].
 */
fun readableOn(container: Color, preferred: Color? = null): Color {
    fun contrast(content: Color): Float {
        val light = maxOf(container.luminance(), content.luminance())
        val dark = minOf(container.luminance(), content.luminance())
        return (light + 0.05f) / (dark + 0.05f)
    }
    if (preferred != null && contrast(preferred.compositeOver(container)) >= 4.5f) return preferred
    return if (contrast(Color.Black) >= contrast(Color.White)) Color.Black else Color.White
}
