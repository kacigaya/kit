package app.kit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/**
 * A floating toolbar of tabs, each a (key, label, icon) triple. The selected tab widens and shows
 * its label. The icon slot gets the tab's content color; pass the filled icon for the selected tab.
 * With [scrollBehavior], the bar leaves the screen on scroll down and returns on scroll up. Pass the
 * same behavior to `Modifier.nestedScroll` of the content.
 */
@Composable
fun <K> FloatingNavBar(
    tabs: List<Triple<K, String, @Composable () -> Unit>>,
    selected: K?,
    onSelect: (K) -> Unit,
    modifier: Modifier = Modifier,
    scrollBehavior: FloatingToolbarScrollBehavior? = null,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.selectableGroup(),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
        scrollBehavior = scrollBehavior,
        expandedShadowElevation = 3.dp,
    ) {
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val scheme = MaterialTheme.colorScheme
        for ((key, label, icon) in tabs) {
            val on = selected == key
            val padding by animateDpAsState(if (on) Space.S16 + Space.S4 else Space.S12, spatial, label = "tab padding")
            val container by animateColorAsState(if (on) scheme.primaryContainer else Color.Transparent, MaterialTheme.motionScheme.fastEffectsSpec(), label = "tab container")
            val content by animateColorAsState(if (on) scheme.onPrimaryContainer else scheme.onSurfaceVariant, MaterialTheme.motionScheme.fastEffectsSpec(), label = "tab content")
            Row(
                Modifier.height(48.dp).clip(CircleShape).background(container)
                    .selectable(on, role = Role.Tab) { onSelect(key) }
                    .semantics { contentDescription = label }
                    .padding(horizontal = padding)
                    .animateContentSize(MaterialTheme.motionScheme.fastSpatialSpec()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalContentColor provides content) { icon() }
                AnimatedVisibility(
                    on,
                    enter = fadeIn(effects) + expandHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
                    exit = fadeOut(effects) + shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()),
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = content,
                        maxLines = 1,
                        modifier = Modifier.padding(start = Space.S8).clearAndSetSemantics {},
                    )
                }
            }
        }
    }
}
