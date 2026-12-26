package app.kit.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import kotlinx.coroutines.launch

/**
 * One action of [ActionSheet]. [summary] can say why the action is not [enabled]. A [destructive] action has the
 * error color and stands below the others.
 */
class SheetAction(
    val label: String,
    val icon: Painter,
    val summary: String? = null,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * The actions for one item in a modal bottom sheet, below its [title]. One or two [primary] actions are large
 * buttons; [actions] are rows. A tap first closes the sheet, then calls [onDismiss] and the action, so the action
 * can open a dialog. Show it while the app has an item to act on, and drop the item in [onDismiss].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionSheet(
    title: String,
    actions: List<SheetAction>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Painter? = null,
    primary: List<SheetAction> = emptyList(),
) {
    val sheet = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    var chosen by remember { mutableStateOf(false) }
    val choose = { action: SheetAction ->
        if (!chosen) {
            chosen = true
            scope.launch { sheet.hide() }.invokeOnCompletion {
                onDismiss()
                action.onClick()
            }
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = modifier, sheetState = sheet) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = Space.S16, end = Space.S16, bottom = Space.S16),
            verticalArrangement = Arrangement.spacedBy(Space.S12),
        ) {
            SheetHeader(title, summary, icon)
            if (primary.isNotEmpty()) PrimaryActions(primary, choose)
            Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
                for (group in actions.partition { !it.destructive }.toList()) {
                    if (group.isEmpty()) continue
                    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        group.forEachIndexed { index, action -> ActionRow(action, index, group.size) { choose(action) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, summary: String?, icon: Painter?) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Space.S16),
        horizontalArrangement = Arrangement.spacedBy(Space.S12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) RowIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(
                title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLargeEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (summary != null) {
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PrimaryActions(actions: List<SheetAction>, choose: (SheetAction) -> Unit) {
    if (LocalDensity.current.fontScale >= STACK_FONT_SCALE) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            actions.forEachIndexed { index, action ->
                PrimaryAction(action, index == 0, Modifier.fillMaxWidth(), remember { MutableInteractionSource() }) { choose(action) }
            }
        }
        return
    }
    ButtonGroup(
        overflowIndicator = {},
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Space.S8),
    ) {
        actions.forEachIndexed { index, action ->
            customItem(
                buttonGroupContent = {
                    val interactions = remember { MutableInteractionSource() }
                    PrimaryAction(action, index == 0, Modifier.weight(1f).animateWidth(interactions), interactions) { choose(action) }
                },
                menuContent = {},
            )
        }
    }
}

@Composable
private fun PrimaryAction(
    action: SheetAction,
    filled: Boolean,
    modifier: Modifier,
    interactions: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val height = ButtonDefaults.MediumContainerHeight
    val content: @Composable RowScope.() -> Unit = {
        Icon(action.icon, contentDescription = null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
        Text(
            action.label,
            Modifier.padding(start = ButtonDefaults.iconSpacingFor(height)),
            style = ButtonDefaults.textStyleFor(height),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    val sized = modifier.heightIn(height)
    val shapes = ButtonDefaults.shapesFor(height)
    val padding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true)
    if (filled) {
        Button(onClick, shapes, sized, action.enabled, contentPadding = padding, interactionSource = interactions, content = content)
    } else {
        FilledTonalButton(onClick, shapes, sized, action.enabled, contentPadding = padding, interactionSource = interactions, content = content)
    }
}

@Composable
private fun ActionRow(action: SheetAction, index: Int, count: Int, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val color = if (action.destructive) scheme.error else scheme.onSurface
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        enabled = action.enabled,
        colors = rowColors(contentColor = color),
        leadingContent = { RowIcon(action.icon, action.enabled, if (action.destructive) color else scheme.onSurfaceVariant) },
        supportingContent = action.summary?.let { { Text(it) } },
        content = { Text(action.label) },
    )
}
