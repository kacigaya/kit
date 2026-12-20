package app.kit.ui

import android.app.Application
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rUS", application = Application::class)
class TimeTextTest {
    @get:Rule val compose = createComposeRule()
    private val zone = ZoneId.of("Europe/Paris")
    private val now = Instant.parse("2026-11-08T08:00:00Z")

    @Test
    fun groupsByLocalDayAcrossMidnight() {
        val today = LocalDate.of(2026, 11, 8)
        assertEquals(DayGroup.Today, dayGroup(Instant.parse("2026-11-07T23:00:00Z"), today, zone))
        assertEquals(DayGroup.Yesterday, dayGroup(Instant.parse("2026-11-07T22:59:59Z"), today, zone))
        assertEquals(DayGroup.Earlier, dayGroup(Instant.parse("2026-11-06T22:59:59Z"), today, zone))
    }

    @Test
    fun listDatesShowTheTimeTodayTheMonthDayThisYearAndTheDateBefore() {
        assertEquals(DateStyle.Time, dateStyleFor(Instant.parse("2026-11-07T23:30:00Z"), now, zone))
        assertEquals(DateStyle.MonthDay, dateStyleFor(Instant.parse("2026-11-07T22:30:00Z"), now, zone))
        assertEquals(DateStyle.Date, dateStyleFor(Instant.parse("2025-12-31T12:00:00Z"), now, zone))
        assertEquals("Nov 7", formatListDate(Instant.parse("2026-11-07T12:00:00Z"), DateTimeFormatter.ofPattern("HH:mm", Locale.US), now = now, zone = zone, locale = Locale.US))
    }

    @Test
    fun javaTimePatternReplacesFlexibleDayPeriodOutsideQuotes() {
        assertEquals("ah:mm", javaTimePattern("Bh:mm"))
        assertEquals("h:mm a", javaTimePattern("h:mm B"))
        assertEquals("a h:mm", javaTimePattern("bbbb h:mm"))
        assertEquals("HH:mm", javaTimePattern("HH:mm"))
        assertEquals("h 'Bb' mm a", javaTimePattern("h 'Bb' mm B"))
        assertEquals("h:mm a", javaTimePattern("h:mm a"))
    }

    @Test
    fun taiwanTwelveHourPatternFormatsWithoutThrowing() {
        val formatted = DateTimeFormatter.ofPattern(javaTimePattern("Bh:mm"), Locale.TAIWAN).format(LocalTime.of(17, 30))
        assertTrue(formatted, formatted.contains("5:30"))
    }

    @Test
    fun clockFollowsThe12Or24HourSettingWhileTheAppRuns() {
        val resolver = RuntimeEnvironment.getApplication().contentResolver
        Settings.System.putString(resolver, Settings.System.TIME_12_24, "24")
        compose.setContent {
            Text(rememberTimeFormatter().withZone(ZoneId.of("Europe/Berlin")).format(Instant.parse("2026-11-10T16:30:00Z")))
        }
        compose.onNodeWithText("17:30").assertIsDisplayed()

        Settings.System.putString(resolver, Settings.System.TIME_12_24, "12")
        shadowOf(Looper.getMainLooper()).idle()
        compose.onNodeWithText("5:30", substring = true).assertIsDisplayed()
        compose.onNodeWithText("PM", substring = true).assertIsDisplayed()
    }
}
