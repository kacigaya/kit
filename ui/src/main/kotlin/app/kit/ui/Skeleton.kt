package app.kit.ui

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.TextStyle

private const val PULSE_MILLIS = 900
private const val PULSE_LOW = 0.45f

/**
 * The loading state of a screen: [Bone] placeholders with the layout of the content to come, so
 * the screen does not jump when the content arrives. Everything pulses in step, in the draw phase
 * only. With system animations off, nothing pulses. A screen reader gets one [label].
 */
@Composable
fun Skeleton(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val pulse = if (animationsEnabled()) {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 1f,
            targetValue = PULSE_LOW,
            animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
            label = "skeleton pulse",
        )
    } else {
        null
    }
    Box(
        modifier
            .graphicsLayer { alpha = pulse?.value ?: 1f }
            .clearAndSetSemantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
    ) { content() }
}

/** A placeholder block. [modifier] gives its size. */
@Composable
fun Bone(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    Box(modifier.background(color, shape))
}

/**
 * A placeholder for one line of text in [style]. It takes the line height of the style, so it
 * grows with the user's text size. [modifier] gives its width.
 */
@Composable
fun TextBone(
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    val (line, bar) = with(LocalDensity.current) { style.lineHeight.toDp() to style.fontSize.toDp() * 0.7f }
    Box(modifier.height(line), contentAlignment = Alignment.CenterStart) {
        Bone(Modifier.fillMaxWidth().height(bar), color = color)
    }
}

/**
 * False while system animations are off (animator duration scale 0, or battery saver). It
 * follows changes to the developer setting while the caller stays composed.
 */
@Composable
internal fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var enabled by remember { mutableStateOf(ValueAnimator.areAnimatorsEnabled()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
            }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}
