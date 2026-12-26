package app.kit.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AppBarRow
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A floating toolbar with the [actions] for the selected items. The actions that do not fit move into a menu, so
 * put the most used ones first. Each icon shows its label on a long press or under a mouse. Show the toolbar while
 * something is selected, in place of [FloatingNavBar], with [modifier] for its place above the navigation bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionToolbar(actions: List<SheetAction>, modifier: Modifier = Modifier) {
    HorizontalFloatingToolbar(expanded = true, modifier = modifier, colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()) {
        AppBarRow {
            for (action in actions) {
                customItem(
                    appbarContent = {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                            tooltip = { PlainTooltip { Text(action.label) } },
                            state = rememberTooltipState(),
                        ) {
                            IconButton(action.onClick, IconButtonDefaults.shapes(), enabled = action.enabled) {
                                Icon(action.icon, action.label, Modifier.size(24.dp))
                            }
                        }
                    },
                    menuContent = { menu ->
                        DropdownMenuItem(
                            text = { Text(action.label) },
                            onClick = {
                                menu.dismiss()
                                action.onClick()
                            },
                            leadingIcon = { Icon(action.icon, contentDescription = null, Modifier.size(24.dp)) },
                            enabled = action.enabled,
                        )
                    },
                )
            }
        }
    }
}
