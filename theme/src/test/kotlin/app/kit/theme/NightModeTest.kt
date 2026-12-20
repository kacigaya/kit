package app.kit.theme

import android.app.UiModeManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NightModeTest {
    @Test
    fun savesEachThemeModeAsTheAppNightMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = shadowOf(context.getSystemService(UiModeManager::class.java))
        for ((mode, night) in listOf(
            ThemeMode.Dark to UiModeManager.MODE_NIGHT_YES,
            ThemeMode.Light to UiModeManager.MODE_NIGHT_NO,
            ThemeMode.System to UiModeManager.MODE_NIGHT_AUTO,
        )) {
            setAppNightMode(context, mode)
            assertEquals(night, manager.applicationNightMode)
        }
    }
}
