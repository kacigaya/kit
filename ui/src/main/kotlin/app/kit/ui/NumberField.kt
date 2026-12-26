package app.kit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollField
import androidx.compose.material3.ScrollFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberScrollFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private fun fieldWidth(digits: Int): Dp = when {
    digits <= 2 -> 112.dp
    digits == 3 -> 144.dp
    else -> 186.dp
}

private val TypeButtonSize = 48.dp

/** How long the app has to store a scrolled number before the field goes back to the value of the app. */
private const val RejectedAfterMillis = 500L

internal fun numberIn(text: CharSequence, range: IntRange): Int? = text.toString().toIntOrNull()?.takeIf { it in range }

/**
 * A row to pick a number from [range] with a scroll field, [index] of [count] in its group. The button with
 * [typeIcon] switches to the keyboard, and [errorText] shows while the typed number is not in [range].
 * [onValueChange] gets each number that the user moves past the center, and never one outside [range]. If the app keeps another
 * [value], the field goes back to it after half a second. [range] holds zero or
 * positive numbers of up to four digits. The field grows with the system text size. When [label] does not fit beside
 * it on one line, the field moves below.
 */
@Composable
fun NumberField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    typeIcon: Painter,
    typeLabel: String,
    errorText: String,
    modifier: Modifier = Modifier,
    index: Int = 0,
    count: Int = 1,
    enabled: Boolean = true,
) {
    require(range.first in 0..range.last && range.last <= 9999) { "range must be within 0..9999" }
    val scheme = MaterialTheme.colorScheme
    var typing by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current
    val digit = MaterialTheme.typography.displayLargeEmphasized.fontSize
    val scale = with(density) { digit.toDp() } / digit.value.dp
    val width = fieldWidth(range.last.toString().length)
    val height = ScrollFieldDefaults.ScrollFieldHeight
    val measurer = rememberTextMeasurer()
    val labelWidth = with(density) { measurer.measure(label, MaterialTheme.typography.titleMedium, maxLines = 1).size.width.toDp() }
    val field: @Composable (Modifier) -> Unit = { size ->
        CompositionLocalProvider(LocalDensity provides Density(density.density * scale, 1f)) {
            if (typing) {
                TypedNumber(label, value, onValueChange, range, errorText, enabled, error, { error = it }, { typing = false }, size)
            } else {
                key(range) { ScrolledNumber(label, value, onValueChange, range, enabled, size) }
            }
        }
    }
    val heading: @Composable RowScope.() -> Unit = {
        Column(Modifier.weight(1f).alpha(if (enabled) 1f else DisabledAlpha)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            if (error) {
                Text(
                    errorText,
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = scheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        IconToggleButton(
            checked = typing,
            onCheckedChange = {
                typing = it
                error = false
            },
            shapes = IconButtonDefaults.toggleableShapes(),
            enabled = enabled,
        ) { Icon(typeIcon, typeLabel, Modifier.size(24.dp)) }
    }
    Surface(modifier.fillMaxWidth(), ListItemDefaults.segmentedShapes(index, count).shape, scheme.surfaceContainer) {
        BoxWithConstraints(Modifier.padding(horizontal = Space.S16, vertical = Space.S12)) {
            val besideLabel = width * scale + TypeButtonSize + Space.S12 * 2
            if (labelWidth > maxWidth - besideLabel) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.S12)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.S12), verticalAlignment = Alignment.CenterVertically, content = heading)
                    field(Modifier.fillMaxWidth().height(height))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.S12), verticalAlignment = Alignment.CenterVertically) {
                    heading()
                    field(Modifier.size(width, height))
                }
            }
        }
    }
}

@Composable
private fun ScrolledNumber(label: String, value: Int, onValueChange: (Int) -> Unit, range: IntRange, enabled: Boolean, modifier: Modifier) {
    val state = rememberScrollFieldState(range.last - range.first + 1, value.coerceIn(range) - range.first)
    val change by rememberUpdatedState(onValueChange)
    val wanted = value.coerceIn(range) - range.first
    val sent = remember { mutableSetOf<Int>() }
    var returningTo by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(state) {
        snapshotFlow { state.selectedOption }.drop(1).collect {
            val picked = it != returningTo
            returningTo = null
            if (picked) {
                sent += range.first + it
                change(range.first + it)
            }
        }
    }
    LaunchedEffect(state.selectedOption, wanted) {
        while (state.selectedOption != wanted) {
            delay(RejectedAfterMillis)
            sent.clear()
            returningTo = wanted
            launch { state.scrollToOption(wanted) }.join()
        }
    }
    LaunchedEffect(value) {
        when (value) {
            range.first + state.selectedOption -> sent.clear()
            !in sent -> {
                sent.clear()
                returningTo = wanted
                state.scrollToOption(wanted)
            }
        }
    }
    val colors = ScrollFieldDefaults.colors()
    ScrollField(
        state = state,
        contentDescription = label,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        fieldAccessibilityDescription = { (range.first + it).toString() },
        field = { option, selected, on -> ScrollFieldDefaults.Item(range.first + option, selected, on, colors) },
    )
}

@Composable
private fun TypedNumber(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    errorText: String,
    enabled: Boolean,
    error: Boolean,
    onError: (Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val text = rememberTextFieldState(value.toString(), TextRange(0, value.toString().length))
    val change by rememberUpdatedState(onValueChange)
    val report by rememberUpdatedState(onError)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(text, range) {
        report(numberIn(text.text, range) == null)
        snapshotFlow { text.text.toString() }.drop(1).collect {
            val number = numberIn(it, range)
            report(number == null)
            if (number != null) change(number)
        }
    }
    Box(
        modifier.background(if (error) scheme.errorContainer else scheme.surfaceContainerLowest, ScrollFieldDefaults.shape),
        contentAlignment = Alignment.Center,
    ) {
        BasicTextField(
            state = text,
            modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics {
                contentDescription = label
                if (error) error(errorText)
            },
            enabled = enabled,
            inputTransformation = InputTransformation.maxLengthReject(range.last.toString().length),
            textStyle = MaterialTheme.typography.displayLargeEmphasized.copy(
                color = if (error) scheme.onErrorContainer else scheme.onSurface,
                textAlign = TextAlign.Center,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = { if (!error) onDone() },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(if (error) scheme.error else scheme.primary),
        )
    }
}
