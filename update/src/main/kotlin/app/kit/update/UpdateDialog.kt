package app.kit.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kit.theme.Space
import app.kit.ui.SettingsRow

/** The texts of [UpdateDialog]. kit has no strings, so the app passes them. */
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
)

internal fun releaseNotes(markdown: String): String = markdown.lines()
    .map { it.trim().replace("`", "") }
    .filterNot { it.startsWith("#") }
    .joinToString("\n") { if (it.startsWith("- ")) "• ${it.drop(2)}" else it }
    .replace(Regex("\n{3,}"), "\n\n")
    .trim()

/**
 * The update offer for [state]: the release notes, then the download progress, its failure, or the
 * verified download in [UpdateState.Ready] that waits for the installer. Shows nothing for
 * [UpdateState.None]. It can only be dismissed with its button while it downloads or waits in Ready.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdateDialog(
    state: UpdateState,
    strings: UpdateStrings,
    icon: Painter,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val update = when (state) {
        UpdateState.None -> return
        is UpdateState.Available -> state.update
        is UpdateState.Downloading -> state.update
        is UpdateState.Failed -> state.update
        is UpdateState.Ready -> state.update
    }
    val downloading = state as? UpdateState.Downloading
    val haptics = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = { if (state is UpdateState.Available || state is UpdateState.Failed) onDismiss() },
        modifier = modifier,
        icon = { Icon(icon, null) },
        title = { Text(strings.title(update.version)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.S12)) {
                Text(strings.message)
                val notes = releaseNotes(update.notes)
                if (notes.isNotEmpty()) {
                    Text(notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val status = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                when (state) {
                    is UpdateState.Downloading -> {
                        LinearWavyProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
                        Text(strings.downloading((state.progress * 100).toInt()), status, style = MaterialTheme.typography.labelLarge)
                    }
                    is UpdateState.Failed -> Text(strings.failed, status, color = MaterialTheme.colorScheme.error)
                    else -> Unit
                }
            }
        },
        confirmButton = {
            Button({
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                onUpdate()
            }, enabled = downloading == null, shapes = ButtonDefaults.shapes()) {
                Text(
                    when (state) {
                        is UpdateState.Failed -> strings.tryAgain
                        is UpdateState.Ready -> strings.install
                        else -> strings.update
                    },
                )
            }
        },
        dismissButton = {
            TextButton(onDismiss) { Text(if (downloading != null) strings.cancel else strings.later) }
        },
    )
}

/**
 * The update row, [index] of [count] in its group: [title] (such as the app name and version) and
 * [status] (such as the time of the last check), with a small [checkLabel] button, or a loading
 * indicator while [checking].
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
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    index: Int = 0,
    count: Int = 1,
) {
    val haptics = LocalHapticFeedback.current
    SettingsRow(
        title = title,
        modifier = modifier,
        summary = status,
        icon = icon,
        index = index,
        count = count,
        trailing = {
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                if (checking) {
                    LoadingIndicator(Modifier.size(32.dp))
                } else {
                    val height = ButtonDefaults.ExtraSmallContainerHeight
                    FilledTonalButton(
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
