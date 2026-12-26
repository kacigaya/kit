package app.kit.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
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
 * menu is open. A tap on an action, on the button or outside, and a back gesture, close the menu. A tap outside does
 * nothing else on the page. Put it last in a `Box` that fills the page: it fills that `Box`, stands at the bottom end
 * with a 16 dp margin, and lets touches through while it is closed. For a single action, use a plain floating button.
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
    val close by rememberUpdatedState { onExpandedChange(false) }
    Box(modifier.fillMaxSize()) {
        if (expanded) {
            Box(
                Modifier.matchParentSize().pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown().consume()
                        close()
                    }
                },
            )
        }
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
            modifier = Modifier.align(Alignment.BottomEnd),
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
        }    }
}
