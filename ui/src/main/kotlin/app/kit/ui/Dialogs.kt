package app.kit.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/**
 * Asks before an action, such as a delete that has no undo. [confirmLabel] names the action. A [destructive] action
 * has the error color. The app closes the dialog in [onConfirm] and [onDismiss].
 */
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    destructive: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = icon?.let { { Icon(it, contentDescription = null, Modifier.size(24.dp)) } },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shapes = ButtonDefaults.shapes(),
                colors = if (destructive) ButtonDefaults.buttonColors(scheme.error, scheme.onError) else ButtonDefaults.buttonColors(),
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onDismiss, ButtonDefaults.shapes()) { Text(cancelLabel) } },
    )
}

/** The longest name that [NameDialog] accepts, in characters, and the [error] for a longer one. */
class NameLimit(val max: Int, val error: String)

/**
 * Asks for one line of text, such as a new name. It opens with [initial] selected and the keyboard up. [onConfirm]
 * gets the text without outer spaces and line breaks, and only if it is not blank and within [limit]. The app closes the dialog in
 * [onConfirm] and [onDismiss].
 */
@Composable
fun NameDialog(
    title: String,
    label: String,
    confirmLabel: String,
    cancelLabel: String,
    clearIcon: Painter,
    clearLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initial: String = "",
    limit: NameLimit? = null,
) {
    val state = rememberTextFieldState(initial, TextRange(0, initial.length))
    val focus = remember { FocusRequester() }
    val name = state.text.lineSequence().joinToString(" ").trim()
    val tooLong = limit != null && name.length > limit.max
    val valid = name.isNotEmpty() && !tooLong
    val container = MaterialTheme.colorScheme.surfaceContainerLowest
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(title) },
        text = {
            LaunchedEffect(Unit) { focus.requestFocus() }
            TextField(
                state = state,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                label = { Text(label) },
                trailingIcon = if (state.text.isEmpty()) null else {
                    {
                        IconButton({ state.clearText() }, IconButtonDefaults.shapes()) { Icon(clearIcon, clearLabel, Modifier.size(24.dp)) }
                    }
                },
                supportingText = limit?.let {
                    {
                        Row(Modifier.fillMaxWidth()) {
                            Text(if (tooLong) it.error else "", Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite })
                            Text("${name.length} / ${it.max}", Modifier.padding(start = Space.S16))
                        }
                    }
                },
                isError = tooLong,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                onKeyboardAction = { if (valid) onConfirm(name) },
                lineLimits = TextFieldLineLimits.SingleLine,
                shape = TextFieldDefaults.roundedShape,
                colors = TextFieldDefaults.tonalColors().copy(focusedContainerColor = container, unfocusedContainerColor = container),
            )
        },
        confirmButton = { Button({ onConfirm(name) }, ButtonDefaults.shapes(), enabled = valid) { Text(confirmLabel) } },
        dismissButton = { TextButton(onDismiss, ButtonDefaults.shapes()) { Text(cancelLabel) } },
    )
}
