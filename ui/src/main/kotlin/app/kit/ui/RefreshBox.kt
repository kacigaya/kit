package app.kit.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Pull-to-refresh around a scrolling [content], with the expressive loading indicator. The app sets [refreshing]
 * while it loads. Not everyone can pull, so put a [RefreshButton] in the app bar of the page.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RefreshBox(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = { PullToRefreshDefaults.LoadingIndicator(state, refreshing, Modifier.align(Alignment.TopCenter)) },
        enabled = enabled,
        content = content,
    )
}

/**
 * The button for the same refresh as [RefreshBox], for people who cannot pull. Put it in the app bar. While
 * [refreshing], it is dimmed and ignores taps but keeps the focus, and the indicator of [RefreshBox] shows the work.
 */
@Composable
fun RefreshButton(refreshing: Boolean, onRefresh: () -> Unit, icon: Painter, label: String, modifier: Modifier = Modifier) {
    IconButton(
        onClick = { if (!refreshing) onRefresh() },
        shapes = IconButtonDefaults.shapes(),
        modifier = if (refreshing) modifier.semantics { disabled() } else modifier,
    ) {
        Icon(icon, label, Modifier.size(24.dp).alpha(if (refreshing) DisabledAlpha else 1f))
    }
}
