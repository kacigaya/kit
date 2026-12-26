package app.kit.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.TimeScroll
import androidx.compose.material3.isInputValid
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.kit.theme.Space
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

private fun LocalDate.toPickerMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toPickerDate() = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/**
 * A dialog with a calendar to pick a day, which starts at [date]. [selectable] says which days the user can pick, such
 * as `{ it >= LocalDate.now() }`. The app removes the dialog in [onConfirm] and [onDismiss].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDialog(
    date: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String,
    cancelLabel: String,
    modifier: Modifier = Modifier,
    selectable: (LocalDate) -> Boolean = { true },
) {
    val allowed by rememberUpdatedState(selectable)
    val state = rememberDatePickerState(
        initialSelectedDateMillis = date?.toPickerMillis(),
        selectableDates = remember {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = allowed(utcTimeMillis.toPickerDate())
            }
        },
    )
    val picked = state.selectedDateMillis?.toPickerDate()?.takeIf(selectable)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        confirmButton = {
            Button({ picked?.let(onConfirm) }, ButtonDefaults.shapes(), Modifier.padding(end = Space.S8, bottom = Space.S8), enabled = picked != null) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onDismiss, ButtonDefaults.shapes(), Modifier.padding(bottom = Space.S8)) { Text(cancelLabel) } },
    ) { DatePicker(state, Modifier.verticalScroll(rememberScrollState())) }
}

/**
 * A dialog to pick a time of day, which starts at [time]. The user scrolls the hours and minutes, and a button
 * switches to the keyboard. It follows the system 12/24-hour setting. The app checks the time against the date, and
 * removes the dialog in [onConfirm] and [onDismiss].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeDialog(
    time: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    title: String,
    confirmLabel: String,
    cancelLabel: String,
    modifier: Modifier = Modifier,
) {
    val state = rememberTimePickerState(time.hour, time.minute, DateFormat.is24HourFormat(LocalContext.current))
    var typing by rememberSaveable { mutableStateOf(false) }
    val shapes = TimePickerDefaults.shapes()
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f).semantics { heading() })
                TimePickerDialogDefaults.ScrollDisplayModeToggle(
                    onDisplayModeChange = { typing = !typing },
                    displayMode = if (typing) TimePickerDisplayMode.Input else TimePickerDisplayMode.Scroll,
                )
            }
        },
        text = {
            Box(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                if (typing) TimeInput(state, shapes) else TimeScroll(state, shapes)
            }
        },
        confirmButton = {
            Button({ onConfirm(LocalTime.of(state.hour, state.minute)) }, ButtonDefaults.shapes(), enabled = state.isInputValid) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onDismiss, ButtonDefaults.shapes()) { Text(cancelLabel) } },
    )
}
