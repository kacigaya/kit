package app.kit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import app.kit.theme.Space

/**
 * The about screen: [appName], [version] text with an optional [action] beside it (such as a
 * "What's new" button), then [content], usually [SettingsGroup]s of [AboutLinkRow]s. [contentPadding] pads the list;
 * add the height of a floating bar to its bottom so the last row can scroll above the bar.
 */
@Composable
fun AboutScreen(
    title: String,
    appName: String,
    version: String,
    backIcon: Painter,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = Space.ScreenMargin, vertical = Space.S8),
    content: LazyListScope.() -> Unit,
) {
    KitScreen(title, backIcon, backLabel, onBack, modifier, contentPadding = contentPadding) {
        item(key = "about-app") {
            Column(Modifier.fillMaxWidth().padding(horizontal = Space.S8), verticalArrangement = Arrangement.spacedBy(Space.S4)) {
                Text(appName, style = MaterialTheme.typography.headlineSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Space.S12),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(version, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    action?.invoke()
                }
            }
        }
        content()
    }
}

/** The scaffold of [AboutScreen] and the license screens: a large top bar with a back button above a centered list. */
@Composable
internal fun KitScreen(
    title: String,
    backIcon: Painter,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = Space.ScreenMargin, vertical = Space.S8),
    content: LazyListScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(title, Modifier.semantics { heading() }) },
                subtitle = subtitle?.let { { Text(it) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(backIcon, backLabel) } },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = Space.ContentMaxWidth).fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(Space.S24),
                content = content,
            )
        }
    }
}

/**
 * The pages every app links from its about screen, for the repository at [repoUrl] and the
 * installed [version] name: the release notes of `v<version>`, the issue tracker and `PRIVACY.md`
 * on the `main` branch.
 */
class ProjectLinks(repoUrl: String, version: String) {
    val source = repoUrl.trimEnd('/')
    val release = "$source/releases/tag/v$version"
    val issues = "$source/issues"
    val privacy = "$source/blob/main/PRIVACY.md"
}

/** The "What's new" button for the `action` slot of [AboutScreen]. Open [ProjectLinks.release] in [onClick]. */
@Composable
fun AboutWhatsNewButton(label: String, openIcon: Painter, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick = onClick, modifier = modifier, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
        Icon(openIcon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Text(label, modifier = Modifier.padding(start = ButtonDefaults.IconSpacing))
    }
}

/** A credit or link that opens its web page, [index] of [count] in its group. */
@Composable
fun AboutLinkRow(
    title: String,
    summary: String,
    openIcon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
) {
    SettingsRow(
        title = title,
        modifier = modifier,
        summary = summary,
        icon = icon,
        index = index,
        count = count,
        trailing = { Icon(openIcon, contentDescription = null, Modifier.size(20.dp)) },
        onClick = onClick,
    )
}

/**
 * The developer row, [index] of [count] in its group: kit's bundled avatar in a 56 dp
 * [MaterialShapes.Cookie9Sided] that morphs to a circle while pressed, then [name] and [summary].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutDeveloperRow(
    name: String,
    summary: String,
    openIcon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
    count: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Circle) }
    val progress by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled()) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
    )
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        interactionSource = interactionSource,
        leadingContent = {
            Image(
                painterResource(R.drawable.kit_developer_avatar),
                contentDescription = null,
                modifier = Modifier.size(56.dp).clip(MorphShape(morph, progress)),
                contentScale = ContentScale.Crop,
            )
        },
        supportingContent = { Text(summary) },
        trailingContent = { Icon(openIcon, contentDescription = null, Modifier.size(20.dp)) },
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium)
    }
}

private class MorphShape(private val morph: Morph, private val progress: Float) : Shape {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = morph.toPath(progress, Path())
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}
