package app.kit.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kit.theme.Space

/** The icon of [StatusMessage] on its shape. */
internal val StatusIconSize = 32.dp

/**
 * A message for empty, error and offline states. It takes the full width and the height that
 * [modifier] sets: pass `Modifier.fillMaxSize()` for a full pane, nothing for an inline message.
 * It centers in that height and scrolls when its content is taller. With [iconShape],
 * the icon sits on a tile of that shape; [animateIcon] scales it in and turns the tile slowly,
 * unless system animations are off. While [actionLoading], the button shows a loading indicator beside
 * [actionLabel] and ignores taps, so the page does not change until the result is there. [secondaryLabel] and
 * [onSecondary] add a text button below, for another way on, such as a photo from the library without the camera.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatusMessage(
    title: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    body: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    iconShape: Shape? = null,
    animateIcon: Boolean = false,
    actionLoading: Boolean = false,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scroll = rememberScrollState()
        val minHeight = with(LocalDensity.current) { constraints.minHeight.toDp() }
        Box(
            (if (constraints.hasBoundedHeight) Modifier.verticalScroll(scroll) else Modifier)
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(Space.S24),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.S16),
            ) {
                if (icon != null && iconShape == null) {
                    Icon(icon, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (icon != null && iconShape != null) {
                    val turn = animateIcon && animationsEnabled()
                    val scale = remember { Animatable(if (animateIcon) 0.75f else 1f) }
                    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                    LaunchedEffect(animateIcon) { scale.animateTo(1f, spec) }
                    Box(
                        Modifier.size(if (animateIcon) 96.dp else 72.dp)
                            .graphicsLayer { scaleX = scale.value; scaleY = scale.value },
                        contentAlignment = Alignment.Center,
                    ) {
                        val background = if (turn) {
                            val rotation by rememberInfiniteTransition(label = "statusIcon").animateFloat(
                                initialValue = 0f,
                                targetValue = 360f,
                                animationSpec = infiniteRepeatable(tween(45_000, easing = LinearEasing)),
                                label = "statusIconRotation",
                            )
                            Modifier.graphicsLayer { rotationZ = rotation }
                        } else {
                            Modifier
                        }
                        Box(
                            Modifier.matchParentSize().then(background).background(
                                if (animateIcon) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                iconShape,
                            ),
                        )
                        Icon(
                            icon, null, Modifier.size(StatusIconSize),
                            tint = if (animateIcon) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (body != null) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                val action = actionLabel != null && onAction != null
                val secondary = secondaryLabel != null && onSecondary != null
                if (action || secondary) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (action) {
                            FilledTonalButton(
                                onClick = { if (!actionLoading) onAction() },
                                shapes = ButtonDefaults.shapes(),
                                modifier = if (actionLoading) Modifier.semantics { disabled() } else Modifier,
                                contentPadding = ButtonDefaults.ContentPadding,
                            ) {
                                if (actionLoading) LoadingIndicator(Modifier.padding(end = Space.S8).size(24.dp), LocalContentColor.current)
                                Text(actionLabel)
                            }
                        }
                        if (secondary) TextButton(onSecondary, ButtonDefaults.shapes()) { Text(secondaryLabel) }
                    }
                }
            }
        }
    }
}

/**
 * An expressive loading indicator, centered in the full width and the height that [modifier]
 * sets. Screen readers announce [label].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingPane(label: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(Space.S32), contentAlignment = Alignment.Center) {
        LoadingIndicator(Modifier.semantics { contentDescription = label })
    }
}
