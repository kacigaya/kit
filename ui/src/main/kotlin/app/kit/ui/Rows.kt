package app.kit.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Label
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/** The colors of a segmented row on a page or a sheet. */
@Composable
internal fun rowColors(contentColor: Color = Color.Unspecified): ListItemColors {
    val scheme = MaterialTheme.colorScheme
    return ListItemDefaults.segmentedColors(
        containerColor = scheme.surfaceContainer,
        contentColor = contentColor,
        disabledContainerColor = scheme.surfaceContainer,
        selectedContainerColor = scheme.secondaryContainer,
    )
}

@Composable
internal fun RowIcon(icon: Painter, enabled: Boolean = true, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Icon(icon, contentDescription = null, Modifier.size(20.dp).alpha(if (enabled) 1f else DisabledAlpha), tint)
}

/**
 * One choice of a radio list, [index] of [count] in its group. The selected row has a round shape and the secondary
 * color. Put the rows in a [SettingsGroup] with `Modifier.selectableGroup()`. For two or three short choices, use
 * [ChoiceButtons].
 */
@Composable
fun RadioRow(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
    enabled: Boolean = true,
) {
    SegmentedListItem(
        selected = selected,
        onClick = onSelect,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        modifier = modifier,
        enabled = enabled,
        colors = rowColors(),
        leadingContent = icon?.let { { RowIcon(it, enabled) } },
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = { RadioButton(selected, onClick = null, enabled = enabled) },
        content = { Text(title, style = MaterialTheme.typography.titleMedium) },
    )
}

/**
 * A row for something that runs, such as a download: a wavy bar for [progress] (0 to 1) stands in place of the
 * summary of [SettingsRow], so the row keeps its height when the work ends. Screen readers get [progressLabel].
 */
@Composable
fun ProgressRow(
    title: String,
    progress: () -> Float,
    progressLabel: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    val leading: (@Composable () -> Unit)? = icon?.let { { RowIcon(it) } }
    val summaryStyle = MaterialTheme.typography.bodyMedium
    val summaryHeight = with(LocalDensity.current) { summaryStyle.fontSize.toDp() } * (summaryStyle.lineHeight.value / summaryStyle.fontSize.value)
    val bar: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().heightIn(min = summaryHeight), contentAlignment = Alignment.Center) {
            LinearWavyProgressIndicator(progress, Modifier.fillMaxWidth().semantics { contentDescription = progressLabel })
        }
    }
    val headline: @Composable () -> Unit = { Text(title, style = MaterialTheme.typography.titleMedium) }
    if (onClick != null) {
        SegmentedListItem(onClick, shapes, modifier, verticalAlignment = Alignment.CenterVertically, leadingContent = leading, trailingContent = trailing, supportingContent = bar, colors = rowColors(), content = headline)
    } else {
        SegmentedListItem(shapes, modifier, verticalAlignment = Alignment.CenterVertically, leadingContent = leading, trailingContent = trailing, supportingContent = bar, colors = rowColors(), content = headline)
    }
}

private val SliderTrackHeight = 40.dp
private val SliderIconSize = 24.dp
private val SliderIconPadding = 8.dp
private val SliderGap = 6.dp

/**
 * A slider below its [title], [index] of [count] in its group. [valueText] is the value as people read it, such as
 * "4 s": it shows beside the title, above the handle during a drag, and goes to screen readers. [icon] sits in the
 * track. [onValueChange] runs during the drag, and [onValueChangeFinished] when it ends.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueText: String,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val interactions = remember { MutableInteractionSource() }
    val state = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
    state.value = value
    val onActive = if (enabled) scheme.onPrimary else scheme.surfaceContainer
    val onInactive = if (enabled) scheme.onSecondaryContainer else scheme.onSurface.copy(alpha = DisabledAlpha)
    Surface(modifier.fillMaxWidth(), ListItemDefaults.segmentedShapes(index, count).shape, scheme.surfaceContainer) {
        Column(Modifier.padding(horizontal = Space.S16, vertical = Space.S12), verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            Row(
                Modifier.alpha(if (enabled) 1f else DisabledAlpha).clearAndSetSemantics {},
                horizontalArrangement = Arrangement.spacedBy(Space.S16),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(valueText, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
            Slider(
                state = state,
                onValueChange = onValueChange,
                modifier = Modifier.semantics {
                    contentDescription = title
                    stateDescription = valueText
                },
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                interactionSource = interactions,
                thumb = {
                    Label(
                        label = { PlainTooltip(Modifier.sizeIn(minWidth = 48.dp, minHeight = 44.dp)) { Text(valueText, Modifier.padding(PaddingValues(Space.S8))) } },
                        interactionSource = interactions,
                    ) {
                        SliderDefaults.Thumb(interactionSource = interactions, enabled = enabled, thumbSize = DpSize(4.dp, 52.dp))
                    }
                },
                track = {
                    SliderDefaults.Track(
                        sliderState = state,
                        trackCornerSize = 12.dp,
                        modifier = Modifier.height(SliderTrackHeight).drawWithContent {
                            drawContent()
                            if (icon == null) return@drawWithContent
                            val side = SliderIconSize.toPx()
                            val padding = SliderIconPadding.toPx()
                            val handle = size.width * (state.value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
                            val inActive = handle - SliderGap.toPx() >= side + 2 * padding
                            val start = if (inActive) padding else handle + SliderGap.toPx() + padding
                            val left = if (layoutDirection == LayoutDirection.Rtl) size.width - start - side else start
                            translate(left, (size.height - side) / 2) {
                                with(icon) { draw(Size(side, side), colorFilter = ColorFilter.tint(if (inActive) onActive else onInactive)) }
                            }
                        },
                        enabled = enabled,
                        drawTick = { _, _ -> },
                        thumbTrackGapSize = SliderGap,
                    )
                },
            )
        }
    }
}
