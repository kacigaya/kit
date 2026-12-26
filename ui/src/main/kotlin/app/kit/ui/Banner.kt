package app.kit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/**
 * A message above the content that stays while its cause does, such as no connection. With [error], it has the error
 * colors. Screen readers announce it when it appears. For an empty page, use [StatusMessage].
 */
@Composable
fun Banner(
    text: String,
    icon: Painter,
    modifier: Modifier = Modifier,
    title: String? = null,
    error: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (error) scheme.errorContainer else scheme.secondaryContainer,
        contentColor = if (error) scheme.onErrorContainer else scheme.onSecondaryContainer,
    ) {
        Column(
            Modifier.padding(horizontal = Space.S16, vertical = Space.S12),
            verticalArrangement = Arrangement.spacedBy(Space.S12),
        ) {
            Row(
                Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                horizontalArrangement = Arrangement.spacedBy(Space.S12),
                verticalAlignment = if (title == null) Alignment.CenterVertically else Alignment.Top,
            ) {
                Icon(icon, contentDescription = null, Modifier.size(24.dp))
                Column(Modifier.weight(1f)) {
                    if (title != null) Text(title, style = MaterialTheme.typography.titleSmallEmphasized)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (actionLabel != null && onAction != null) {
                Button(onAction, ButtonDefaults.shapes(), Modifier.fillMaxWidth()) { Text(actionLabel) }
            }
        }
    }
}
