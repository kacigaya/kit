package app.kit.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val SearchIconSize = 24.dp

/**
 * A search field above the list that it filters. [label] is the hint, and a screen reader gets it as the name. The
 * button with [clearIcon] shows while [query] has text. The app filters the list, and says how many items are left
 * in a polite live region. Do not show [icon] at another size on the same screen: a vector painter keeps one size.
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    icon: Painter,
    clearLabel: String,
    clearIcon: Painter,
    modifier: Modifier = Modifier,
) = SearchField(query, onQueryChange, label, icon, clearLabel, clearIcon, SearchIconSize, modifier)

/**
 * A vector painter caches one image, so two sizes on screen can overwrite each other. [iconDrawnAt] is the size of
 * the other [icon] on the screen: the icon is drawn at that size and scaled down.
 */
@Composable
internal fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    icon: Painter,
    clearLabel: String,
    clearIcon: Painter,
    iconDrawnAt: Dp,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val container = MaterialTheme.colorScheme.surfaceContainerHigh
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        placeholder = { Text(label) },
        leadingIcon = {
            val size = Modifier.size(SearchIconSize)
            Icon(icon, contentDescription = null, if (iconDrawnAt == SearchIconSize) size else size.requiredSize(iconDrawnAt).scale(SearchIconSize / iconDrawnAt))
        },
        trailingIcon = if (query.isEmpty()) null else {
            { IconButton({ onQueryChange("") }, IconButtonDefaults.shapes()) { Icon(clearIcon, clearLabel, Modifier.size(24.dp)) } }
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
