package app.kit.ui

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * A formatter for clock times (hours and minutes) in the current locale. It follows the system
 * 12/24-hour setting, also when the user changes it while the app runs.
 */
@Composable
fun rememberTimeFormatter(): DateTimeFormatter {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var use24Hour by remember(context, locale) { mutableStateOf(DateFormat.is24HourFormat(context)) }
    DisposableEffect(context, locale) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                use24Hour = DateFormat.is24HourFormat(context)
            }
        }
        val resolver = context.contentResolver
        resolver.registerContentObserver(Settings.System.getUriFor(Settings.System.TIME_12_24), false, observer)
        use24Hour = DateFormat.is24HourFormat(context)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return remember(locale, use24Hour) {
        val skeleton = if (use24Hour) "Hm" else "hm"
        DateTimeFormatter.ofPattern(javaTimePattern(DateFormat.getBestDateTimePattern(locale, skeleton)), locale)
    }
}

/**
 * Turns the flexible day-period letters of an ICU pattern (`B` or `b`) into `a`, which java.time
 * supports on every API level. Quoted literal text is kept as it is.
 */
internal fun javaTimePattern(icuPattern: String): String {
    val out = StringBuilder()
    var inQuote = false
    var i = 0
    while (i < icuPattern.length) {
        val c = icuPattern[i]
        if (c == '\'') {
            inQuote = !inQuote
            out.append(c)
        } else if (!inQuote && (c == 'B' || c == 'b')) {
            out.append('a')
            while (i + 1 < icuPattern.length && (icuPattern[i + 1] == 'B' || icuPattern[i + 1] == 'b')) i++
        } else {
            out.append(c)
        }
        i++
    }
    return out.toString()
}

/** The day of a date in a list, for headings such as "Today" and "Yesterday". The app passes the words. */
enum class DayGroup { Today, Yesterday, Earlier }

/** The [DayGroup] of [instant] in [zone]. Later days than [today] count as today. */
fun dayGroup(instant: Instant, today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): DayGroup {
    val day = instant.atZone(zone).toLocalDate()
    return when {
        day >= today -> DayGroup.Today
        day == today.minusDays(1) -> DayGroup.Yesterday
        else -> DayGroup.Earlier
    }
}

internal enum class DateStyle { Time, MonthDay, Date }

internal fun dateStyleFor(instant: Instant, now: Instant, zone: ZoneId): DateStyle {
    val date = instant.atZone(zone).toLocalDate()
    val today = now.atZone(zone).toLocalDate()
    return when {
        date == today -> DateStyle.Time
        date.year == today.year -> DateStyle.MonthDay
        else -> DateStyle.Date
    }
}

/**
 * A short date for a list row: the time with [timeFormatter] on the same day, the month and day in
 * the same year, else the short date. Pass [rememberTimeFormatter] to follow the 12/24-hour setting.
 * Do not pass a formatter whose pattern has `B`: java.time before Android 14 throws on it.
 */
fun formatListDate(
    instant: Instant,
    timeFormatter: DateTimeFormatter,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val formatter = when (dateStyleFor(instant, now, zone)) {
        DateStyle.Time -> timeFormatter
        DateStyle.MonthDay -> DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMd"), locale)
        DateStyle.Date -> DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
    }
    return formatter.withLocale(locale).format(instant.atZone(zone))
}
