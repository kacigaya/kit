package app.kit.update

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import app.kit.ui.SettingsRow
import app.kit.ui.rememberMorphShape

/**
 * The texts of [UpdateSheet] and [UpdateCheckRow]. kit has no strings, so the app passes them. [downloadingUnknown] shows
 * while the size of the download is unknown, and [verifying] while the downloaded file is checked. [hide] closes the
 * sheet while the download continues.
 */
class UpdateStrings(
    val title: (version: String) -> String,
    val message: String,
    val update: String,
    val install: String,
    val tryAgain: String,
    val later: String,
    val cancel: String,
    val downloading: (percent: Int) -> String,
    val failed: String,
    val downloadingUnknown: String,
    val verifying: String,
    val hide: String = later,
)

internal fun releaseNotes(markdown: String): String = markdown.lines()
    .map { it.trim().replace("`", "") }
    .filterNot { it.startsWith("#") }
    .joinToString("\n") { if (it.startsWith("- ")) "• ${it.drop(2)}" else it }
    .replace(Regex("\n{3,}"), "\n\n")
    .trim()

private val UpdateState.offer: AppUpdate?
    get() = when (this) {
        UpdateState.None -> null
        is UpdateState.Available -> update
        is UpdateState.Downloading -> update
        is UpdateState.Failed -> update
        is UpdateState.Ready -> update
    }

internal fun UpdateStrings.status(state: UpdateState.Downloading): String = when {
    state.verifying -> verifying
    state.progress == null -> downloadingUnknown
    else -> downloading((state.progress * 100).toInt())
}

private fun UpdateStrings.action(state: UpdateState) = when (state) {
    is UpdateState.Failed -> tryAgain
    is UpdateState.Ready -> install
    else -> update
}

/**
 * The update offer for [state] in a modal bottom sheet: the release notes, then the download progress, its
 * failure, or the verified download in [UpdateState.Ready] that waits for the installer. The shape behind
 * [icon] changes with the state. It shows while [visible] is true and [state] is not [UpdateState.None].
 * [onHide] only closes the sheet, and [onCancel] stops the download.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateSheet(
    state: UpdateState,
    visible: Boolean,
    strings: UpdateStrings,
    icon: Painter,
    onUpdate: () -> Unit,
    onCancel: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheet = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    LaunchedEffect(visible) { if (!visible && sheet.isVisible) sheet.hide() }
    val update = state.offer
    if (update == null || !visible && !sheet.isVisible) return
    val haptics = LocalHapticFeedback.current
    ModalBottomSheet(onDismissRequest = onHide, modifier = modifier, sheetState = sheet) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = Space.S24, end = Space.S24, bottom = Space.S24),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val shape = rememberMorphShape(
                when (state) {
                    is UpdateState.Downloading -> MaterialShapes.Sunny
                    is UpdateState.Ready -> MaterialShapes.Circle
                    is UpdateState.Failed -> MaterialShapes.Pentagon
                    else -> MaterialShapes.Cookie9Sided
                },
            )
            Box(
                Modifier.size(72.dp).clip(shape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, Modifier.size(32.dp), MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(
                strings.title(update.version),
                modifier = Modifier.padding(top = Space.S16).semantics { heading() },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
            Text(
                strings.message,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val notes = releaseNotes(update.notes)
            if (notes.isNotEmpty()) {
                Text(notes, Modifier.fillMaxWidth().padding(top = Space.S16), style = MaterialTheme.typography.bodyLarge)
            }
            val status = Modifier.fillMaxWidth().padding(top = Space.S8)
            val announced = status.semantics { liveRegion = LiveRegionMode.Polite }
            when (state) {
                is UpdateState.Downloading -> {
                    val bar = Modifier.fillMaxWidth().padding(top = Space.S16)
                    val progress = state.progress
                    if (progress == null) LinearWavyProgressIndicator(bar) else LinearWavyProgressIndicator({ progress }, bar)
                    Text(strings.status(state), if (progress == null) announced else status, style = MaterialTheme.typography.labelLarge)
                }
                is UpdateState.Failed -> Text(strings.failed, announced, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                else -> Unit
            }
            val height = ButtonDefaults.MediumContainerHeight
            val button = Modifier.padding(top = Space.S24).fillMaxWidth().heightIn(height)
            val shapes = ButtonDefaults.shapesFor(height)
            if (state is UpdateState.Downloading) {
                FilledTonalButton(onCancel, shapes, button) { Text(strings.cancel, style = ButtonDefaults.textStyleFor(height)) }
            } else {
                Button({
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onUpdate()
                }, shapes, button) { Text(strings.action(state), style = ButtonDefaults.textStyleFor(height)) }
            }
            TextButton(onHide, Modifier.padding(top = Space.S8).fillMaxWidth()) {
                Text(if (state is UpdateState.Downloading) strings.hide else strings.later)
            }
        }
    }
}

/**
 * The update row, [index] of [count] in its group: [title] (such as the app name and version) and
 * [status] (such as the time of the last check). Its end follows [state]: a small [checkLabel] button, or a
 * loading indicator while [checking], then the download progress or a button for the offer. The last two call
 * [onShow], which opens [UpdateSheet].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateCheckRow(
    title: String,
    status: String,
    checking: Boolean,
    checkLabel: String,
    checkDescription: String,
    checkIcon: Painter,
    onCheck: () -> Unit,
    state: UpdateState,
    strings: UpdateStrings,
    onShow: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
) {
    val haptics = LocalHapticFeedback.current
    val height = ButtonDefaults.ExtraSmallContainerHeight
    SettingsRow(
        title = title,
        modifier = modifier,
        summary = status,
        icon = icon,
        index = index,
        count = count,
        trailing = {
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                when {
                    state is UpdateState.Downloading -> {
                        val ring = Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onShow).semantics {
                            contentDescription = strings.status(state)
                        }
                        val progress = state.progress
                        if (progress == null) CircularWavyProgressIndicator(ring) else CircularWavyProgressIndicator({ progress }, ring)
                    }
                    state != UpdateState.None -> Button(
                        onClick = onShow,
                        modifier = Modifier.heightIn(height),
                        contentPadding = ButtonDefaults.contentPaddingFor(height),
                    ) {
                        Text(strings.action(state), style = ButtonDefaults.textStyleFor(height))
                    }
                    checking -> LoadingIndicator(Modifier.size(32.dp))
                    else -> FilledTonalButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onCheck()
                        },
                        modifier = Modifier.heightIn(height).semantics { contentDescription = checkDescription },
                        contentPadding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true),
                    ) {
                        Icon(checkIcon, null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
                        Text(checkLabel, Modifier.padding(start = Space.S4).clearAndSetSemantics {}, style = ButtonDefaults.textStyleFor(height))
                    }
                }
            }
        },
    )
}
