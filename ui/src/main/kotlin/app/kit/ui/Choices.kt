package app.kit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.kit.theme.Space

/**
 * Filters that combine: each chip of [labels] turns on or off by itself. A chip in [selected] has a round shape, the
 * secondary color and a check. The chips wrap to new lines. For one choice, use [ChoiceButtons].
 */
@Composable
fun FilterChips(
    labels: List<String>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(Space.S8)) {
        labels.forEachIndexed { index, label ->
            FilterChip(
                selected = index in selected,
                onClick = { onToggle(index) },
                label = { Text(label) },
                shapes = FilterChipDefaults.shapes(),
                leadingIcon = if (index in selected) {
                    { Icon(SwitchOn, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
                } else {
                    null
                },
            )
        }
    }
}

/**
 * One item of [ChoiceMenu]. A tap on an item closes the menu, unless it [combines] with the others, such as
 * "Downloaded first" beside a sort order.
 */
class MenuChoice(
    val label: String,
    val selected: Boolean,
    val enabled: Boolean = true,
    val combines: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * A menu to pick an option, such as a sort order. Each list of [groups] stands apart from the next by a gap. The
 * selected items have their own shape, color and a check. Put it in a `Box` with the button that opens it.
 */
@Composable
fun ChoiceMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    groups: List<List<MenuChoice>>,
    modifier: Modifier = Modifier,
) {
    DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismiss, modifier = modifier) {
        groups.forEachIndexed { groupIndex, group ->
            if (groupIndex > 0) Spacer(Modifier.height(MenuDefaults.GroupSpacing))
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(groupIndex, groups.size)) {
                group.forEachIndexed { index, choice ->
                    val shapes = MenuDefaults.itemShape(index, group.size)
                    val check: (@Composable () -> Unit)? = if (choice.selected) {
                        { Icon(SwitchOn, contentDescription = null, Modifier.size(MenuDefaults.TrailingIconSize)) }
                    } else {
                        null
                    }
                    if (choice.combines) {
                        CheckableDropdownMenuItem(
                            checked = choice.selected,
                            onCheckedChange = { choice.onClick() },
                            text = { Text(choice.label) },
                            shapes = shapes,
                            trailingContent = check,
                            enabled = choice.enabled,
                        )
                    } else {
                        SelectableDropdownMenuItem(
                            selected = choice.selected,
                            onClick = {
                                onDismiss()
                                choice.onClick()
                            },
                            text = { Text(choice.label) },
                            shapes = shapes,
                            trailingContent = check,
                            enabled = choice.enabled,
                        )
                    }
                }
            }
        }
    }
}
