package app.kit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/** One open-source component: [name] and a [summary] such as its version. */
data class LicenseEntry(val name: String, val summary: String)

/** The components under one license, titled [license]. */
data class LicenseGroup(val license: String, val entries: List<LicenseEntry>)

/** The open-source licenses screen: one group per license. A tap on an entry calls [onOpen]. */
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
) {
    KitScreen(title, backIcon, backLabel, onBack, modifier, subtitle, contentPadding) {
        items(groups, key = { it.license }) { group ->
            Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
                Text(
                    buildAnnotatedString {
                        append(group.license)
                        append("  ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)) { append(group.entries.size.toString()) }
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = Space.S8).semantics { heading() },
                )
                SettingsGroup {
                    group.entries.forEachIndexed { index, entry ->
                        SettingsRow(
                            title = entry.name,
                            summary = entry.summary,
                            index = index,
                            count = group.entries.size,
                            trailing = { Icon(openIcon, contentDescription = null, Modifier.size(20.dp)) },
                            onClick = { onOpen(group, entry) },
                        )
                    }
                }
            }
        }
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
