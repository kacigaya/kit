package app.kit.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/** One action of [AddMenu]. */
class AddAction(val label: String, val icon: Painter, val onClick: () -> Unit)

/**
 * A floating button that opens two to six ways to add something. [icon] is a plus: it turns into a cross while the
 * menu is open. A tap on an action, on the button or a back gesture closes the menu. Align it to the bottom end of
 * the page. It brings its own 16 dp margin. For a single action, use a plain floating button.
 */
@Composable
fun AddMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    actions: List<AddAction>,
    icon: Painter,
    label: String,
    modifier: Modifier = Modifier,
) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = expanded,
        onBackCompleted = { onExpandedChange(false) },
    )
    FloatingActionButtonMenu(
        expanded = expanded,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange,
                modifier = Modifier.semantics {
                    traversalIndex = -1f
                    contentDescription = label
                    if (expanded) {
                        collapse {
                            onExpandedChange(false)
                            true
                        }
                    } else {
                        expand {
                            onExpandedChange(true)
                            true
                        }
                    }
                },
            ) {
                Icon(icon, contentDescription = null, Modifier.rotate(45f * checkedProgress).animateIcon({ checkedProgress }))
            }
        },
        modifier = modifier,
    ) {
        for (action in actions) {
            FloatingActionButtonMenuItem(
                onClick = {
                    onExpandedChange(false)
                    action.onClick()
                },
                text = { Text(action.label) },
                icon = { Icon(action.icon, contentDescription = null, Modifier.size(24.dp)) },
            )
        }
    }
}
