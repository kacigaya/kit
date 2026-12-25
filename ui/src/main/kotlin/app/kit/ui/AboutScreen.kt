package app.kit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/**
 * The about screen: [appName], [version] text with an optional [action] beside it (such as
 * [AboutWhatsNewButton]). With [appIcon], they are centered below the icon, which sits on a
 * [MaterialShapes.Cookie9Sided] that turns into a circle while pressed. Then [content], usually [SettingsGroup]s of [AboutLinkRow]s. [contentPadding] pads the list;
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
    appIcon: Painter? = null,
    content: LazyListScope.() -> Unit,
) {
    KitScreen(title, backIcon, backLabel, onBack, modifier, contentPadding = contentPadding) {
        item(key = "about-app") {
            if (appIcon != null) AboutHero(appIcon, appName, version, action) else Column(Modifier.fillMaxWidth().padding(horizontal = Space.S8), verticalArrangement = Arrangement.spacedBy(Space.S4)) {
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutHero(icon: Painter, appName: String, version: String, action: (@Composable () -> Unit)?) {
    var pressed by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(112.dp)
                .clip(rememberMorphShape(if (pressed) MaterialShapes.Circle else MaterialShapes.Cookie9Sided))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    })
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, Modifier.size(32.dp), MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(
            appName,
            modifier = Modifier.padding(top = Space.S16),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        Text(version, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) Box(Modifier.padding(top = Space.S16)) { action() }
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
                title = { Text(title, Modifier.semantics { heading() }, fontWeight = FontWeight.Bold) },
                subtitle = subtitle?.let { { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(backIcon, backLabel) } },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = Space.ContentMaxWidth).fillMaxSize().imePadding(),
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

/** The [items] behind the arrow of [AboutWhatsNewButton]. [icon] is the arrow, and a screen reader gets [label]. */
class AboutMenu(val label: String, val icon: Painter, val items: List<AboutMenuItem>)

/** One action of [AboutMenu], such as "Check for updates". */
class AboutMenuItem(val label: String, val icon: Painter? = null, val onClick: () -> Unit)

/**
 * The "What's new" button for the `action` slot of [AboutScreen]. Open [ProjectLinks.release] in [onClick].
 * With [menu], it is a split button, and the arrow opens more actions for the version.
 */
@Composable
fun AboutWhatsNewButton(label: String, openIcon: Painter, onClick: () -> Unit, modifier: Modifier = Modifier, menu: AboutMenu? = null) {
    val content: @Composable RowScope.() -> Unit = {
        Icon(openIcon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Text(label, modifier = Modifier.padding(start = ButtonDefaults.IconSpacing))
    }
    if (menu == null) {
        FilledTonalButton(onClick = onClick, modifier = modifier, contentPadding = ButtonDefaults.ButtonWithIconContentPadding, content = content)
        return
    }
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec())
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = { SplitButtonDefaults.TonalLeadingButton(onClick = onClick, content = content) },
            trailingButton = {
                SplitButtonDefaults.TonalTrailingButton(
                    checked = expanded,
                    onCheckedChange = { expanded = it },
                    modifier = Modifier.semantics { contentDescription = menu.label },
                ) {
                    Icon(menu.icon, contentDescription = null, Modifier.size(SplitButtonDefaults.TrailingIconSize).rotate(rotation))
                }
            },
        )
        DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = 0, count = 1)) {
                menu.items.forEachIndexed { index, item ->
                    DropdownMenuItem(
                        onClick = {
                            expanded = false
                            item.onClick()
                        },
                        text = { Text(item.label) },
                        shape = MenuDefaults.itemShape(index, menu.items.size).shape,
                        leadingIcon = item.icon?.let { { Icon(it, contentDescription = null, Modifier.size(20.dp)) } },
                    )
                }
            }
        }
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
 * The developer row, [index] of [count] in its group: [avatar] in a 56 dp
 * [MaterialShapes.Cookie9Sided] that morphs to a circle while pressed, then [name] and [summary].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutDeveloperRow(
    name: String,
    summary: String,
    avatar: Painter,
    openIcon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
    count: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        modifier = modifier,
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        interactionSource = interactionSource,
        leadingContent = {
            Image(
                avatar,
                contentDescription = null,
                modifier = Modifier.size(56.dp).clip(rememberMorphShape(if (pressed) MaterialShapes.Circle else MaterialShapes.Cookie9Sided)),
                contentScale = ContentScale.Crop,
            )
        },
        supportingContent = { Text(summary) },
        trailingContent = { Icon(openIcon, contentDescription = null, Modifier.size(20.dp)) },
    ) {
        Text(name, style = MaterialTheme.typography.titleMedium)
    }
}
