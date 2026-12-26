package app.kit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/** One open-source component: [name] and a [summary] such as its version. */
data class LicenseEntry(val name: String, val summary: String)

/** The components under one license, titled [license]. [summary] says in a sentence what the license allows. */
data class LicenseGroup(val license: String, val entries: List<LicenseEntry>, val summary: String? = null)

/**
 * The search field of [LicensesScreen]. It filters by component and by license name. While the user searches,
 * [results] gives the subtitle for the number of components. [emptyTitle] and [emptyText] show when nothing matches.
 */
class LicenseSearch(
    val label: String,
    val icon: Painter,
    val clearLabel: String,
    val clearIcon: Painter,
    val results: (count: Int) -> String,
    val emptyTitle: String,
    val emptyText: String? = null,
)

/**
 * Makes each row of [LicensesScreen] open in place, with [icon] as its arrow: the summary of the group, a
 * [readLabel] button for the license text, and a [websiteLabel] button when [onWebsite] is set too.
 */
class LicenseDetails(
    val icon: Painter,
    val readLabel: String,
    val websiteLabel: String? = null,
    val onWebsite: ((LicenseGroup, LicenseEntry) -> Unit)? = null,
)

internal class LicenseMatch(val index: Int, val group: LicenseGroup, val entries: List<LicenseEntry>)

internal fun List<LicenseGroup>.matching(query: String): List<LicenseMatch> = mapIndexedNotNull { index, group ->
    val text = query.trim()
    val entries = if (group.license.contains(text, ignoreCase = true)) group.entries
        else group.entries.filter { it.name.contains(text, ignoreCase = true) }
    if (entries.isEmpty()) null else LicenseMatch(index, group, entries)
}

/**
 * The open-source licenses screen: one group per license. A tap on an entry calls [onOpen], or opens the
 * row in place with [details]. Pass [search] for a search field above the groups.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LicensesScreen(
    title: String,
    groups: List<LicenseGroup>,
    onOpen: (LicenseGroup, LicenseEntry) -> Unit,
    openIcon: Painter,
    backIcon: Painter,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = Space.ScreenMargin, vertical = Space.S8),
    search: LicenseSearch? = null,
    details: LicenseDetails? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val matches = remember(groups, query) { groups.matching(query) }
    val shownSubtitle = if (search == null || query.isBlank()) subtitle else search.results(matches.sumOf { it.entries.size })
    KitScreen(title, backIcon, backLabel, onBack, modifier, shownSubtitle, contentPadding) {
        if (search != null) item(key = "license-search") { LicenseSearchField(search, query, sharesIcon = matches.isEmpty()) { query = it } }
        if (search != null && matches.isEmpty()) {
            item(key = "license-empty") {
                StatusMessage(
                    title = search.emptyTitle,
                    icon = search.icon,
                    body = search.emptyText,
                    actionLabel = search.clearLabel,
                    onAction = { query = "" },
                    iconShape = MaterialShapes.Pentagon.toShape(),
                )
            }
        }
        items(matches, key = { it.index }) { match ->
            val group = match.group
            Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
                Text(
                    buildAnnotatedString {
                        append(group.license)
                        append("  ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)) { append(match.entries.size.toString()) }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = Space.S8).semantics { heading() },
                )
                SettingsGroup {
                    match.entries.forEachIndexed { index, entry ->
                        if (details != null) key(entry) {
                            LicenseRow(group, entry, index, match.entries.size, details) { onOpen(group, entry) }
                        } else SettingsRow(
                            title = entry.name,
                            summary = entry.summary,
                            index = index,
                            count = match.entries.size,
                            trailing = { Icon(openIcon, contentDescription = null, Modifier.size(20.dp)) },
                            onClick = { onOpen(group, entry) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * A vector painter caches one image, so two sizes on screen can overwrite each other. With [sharesIcon],
 * the icon is drawn at the size of the empty state and scaled down.
 */
@Composable
private fun LicenseSearchField(search: LicenseSearch, query: String, sharesIcon: Boolean, onQueryChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = search.label },
        placeholder = { Text(search.label) },
        leadingIcon = {
            val size = Modifier.size(24.dp)
            Icon(search.icon, contentDescription = null, if (sharesIcon) size.requiredSize(StatusIconSize).scale(24.dp / StatusIconSize) else size)
        },
        trailingIcon = if (query.isEmpty()) null else {
            { IconButton(onClick = { onQueryChange("") }) { Icon(search.clearIcon, search.clearLabel, Modifier.size(24.dp)) } }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun LicenseRow(group: LicenseGroup, entry: LicenseEntry, index: Int, count: Int, details: LicenseDetails, onRead: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, motion.defaultEffectsSpec())
    val arrow by animateColorAsState(if (expanded) scheme.surfaceContainerHighest else scheme.surfaceContainer, motion.fastEffectsSpec())
    Surface(
        color = scheme.surfaceContainer,
        shape = if (expanded) MaterialTheme.shapes.large else ListItemDefaults.segmentedShapes(index, count).shape,
    ) {
        Column {
            SettingsRow(
                title = entry.name,
                modifier = Modifier.semantics {
                    if (expanded) collapse { expanded = false; true } else expand { expanded = true; true }
                },
                summary = entry.summary,
                index = index,
                count = count,
                trailing = {
                    Box(Modifier.size(32.dp).background(arrow, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(details.icon, contentDescription = null, Modifier.size(20.dp).rotate(rotation))
                    }
                },
                onClick = { expanded = !expanded },
            )
            AnimatedVisibility(
                expanded,
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) {
                Column(Modifier.fillMaxWidth().padding(start = Space.S16, end = Space.S16, bottom = Space.S8)) {
                    if (group.summary != null) {
                        Text(group.summary, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.S8)) {
                        LicenseButton(details.readLabel, onRead)
                        if (details.websiteLabel != null && details.onWebsite != null) {
                            LicenseButton(details.websiteLabel) { details.onWebsite.invoke(group, entry) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LicenseButton(label: String, onClick: () -> Unit) {
    val height = ButtonDefaults.ExtraSmallContainerHeight
    FilledTonalButton(onClick, Modifier.heightIn(height), contentPadding = ButtonDefaults.contentPaddingFor(height)) {
        Text(label, style = ButtonDefaults.textStyleFor(height))
    }
}

/** The text of one license, [paragraphs] in one selectable block. */
@Composable
fun LicenseTextScreen(
    title: String,
    paragraphs: List<String>,
    backIcon: Painter,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = Space.ScreenMargin, vertical = Space.S8),
) {
    KitScreen(title, backIcon, backLabel, onBack, modifier, subtitle, contentPadding) {
        item(key = "license-text") {
            SelectionContainer {
                Column(Modifier.fillMaxWidth().padding(horizontal = Space.S8), verticalArrangement = Arrangement.spacedBy(Space.S16)) {
                    paragraphs.forEach {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
