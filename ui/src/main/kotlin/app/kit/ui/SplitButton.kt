package app.kit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A button for the main action, with an arrow that opens the related actions of [menu], such as "Send now" with
 * "Schedule send" behind the arrow. A tap on an action first closes the menu. Use it filled for the one main action
 * of a screen, and [tonal] for a less important one.
 */
@Composable
fun SplitButton(
    label: String,
    onClick: () -> Unit,
    menu: AboutMenu,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    tonal: Boolean = false,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec())
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.padding(end = ButtonDefaults.IconSpacing).size(ButtonDefaults.IconSize))
        Text(label)
    }
    val arrow: @Composable () -> Unit = {
        Icon(menu.icon, contentDescription = null, Modifier.size(SplitButtonDefaults.TrailingIconSize).rotate(rotation))
    }
    val arrowModifier = Modifier.semantics { contentDescription = menu.label }
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                if (tonal) SplitButtonDefaults.TonalLeadingButton(onClick = onClick, enabled = enabled, content = content)
                else SplitButtonDefaults.LeadingButton(onClick = onClick, enabled = enabled, content = content)
            },
            trailingButton = {
                if (tonal) SplitButtonDefaults.TonalTrailingButton(expanded, { expanded = it }, arrowModifier, enabled) { arrow() }
                else SplitButtonDefaults.TrailingButton(expanded, { expanded = it }, arrowModifier, enabled) { arrow() }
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
