package app.kit.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * The top-level pages of an app: [content] with a [FloatingNavBar] over it, or beside a navigation rail in a window
 * of 600 dp or wider. [tabs], [selected], [onSelect] and [scrollBehavior] are those of [FloatingNavBar]. [content]
 * keeps its state when the window changes size. Its padding is the height of the bar, without the system bars: add
 * it to the end of a list, so the last row can scroll above the bar.
 */
@Composable
fun <K> AdaptiveNavigation(
    tabs: List<Triple<K, String, @Composable () -> Unit>>,
    selected: K?,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: FloatingToolbarScrollBehavior? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val wide = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } >= 600.dp
    Row(modifier.fillMaxSize()) {
        if (wide) {
            WideNavigationRail {
                for ((key, label, icon) in tabs) {
                    WideNavigationRailItem(
                        selected = selected == key,
                        onClick = { onSelect(key) },
                        icon = icon,
                        label = { Text(label, textAlign = TextAlign.Center, style = LocalTextStyle.current.copy(hyphens = Hyphens.Auto)) },
                        railExpanded = false,
                    )
                }
            }
        }
        val insets = if (wide) Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start)) else Modifier
        Box(Modifier.weight(1f).fillMaxHeight().then(insets)) {
            content(PaddingValues(bottom = if (wide) 0.dp else FloatingToolbarDefaults.ContainerSize + FloatingToolbarDefaults.ScreenOffset))
            if (!wide) {
                FloatingNavBar(
                    tabs,
                    selected,
                    onSelect,
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = FloatingToolbarDefaults.ScreenOffset),
                    scrollBehavior,
                )
            }
        }
    }
}
