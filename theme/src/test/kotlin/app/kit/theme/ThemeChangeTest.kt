package app.kit.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.view.WindowCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "notnight")
class ThemeChangeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val mode = mutableStateOf(ThemeMode.Light)

    @Test
    fun aThemeChangeFadesFromTheOldColorsToTheNewOnes() {
        val schemes = mutableListOf<ColorScheme>()
        compose.setContent { KitTheme(SampleBrand, mode.value, dynamicColor = false) { schemes += MaterialTheme.colorScheme } }
        compose.waitForIdle()
        assertSame(SampleBrand.light, schemes.last())
        schemes.clear()
        compose.runOnIdle { mode.value = ThemeMode.Dark }
        compose.waitForIdle()
        assertSame(SampleBrand.dark, schemes.last())
        val steps = schemes.map { it.surface.red }
        assertEquals("The surface must only get darker: $steps", steps.sortedDescending(), steps)
        assertEquals(true, schemes.any { it.surface.red > SampleBrand.dark.surface.red && it.surface.red < SampleBrand.light.surface.red })
    }

    @Test
    fun theLastStepOfTheFadeHasEveryColorOfTheTarget() {
        assertEquals(SampleBrand.dark.toString(), lerp(SampleBrand.light, SampleBrand.dark, 1f).toString())
        assertNotEquals(SampleBrand.dark.toString(), SampleBrand.light.toString())
    }

    private fun lightIcons(): List<Boolean> = compose.runOnIdle {
        val bars = WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView)
        listOf(!bars.isAppearanceLightStatusBars, !bars.isAppearanceLightNavigationBars)
    }

    private fun iconsFollowTheTheme() {
        compose.setContent { SystemBarIcons(mode.value) }
        assertEquals(listOf(false, false), lightIcons())
        compose.runOnIdle { mode.value = ThemeMode.Dark }
        assertEquals(listOf(true, true), lightIcons())
        compose.runOnIdle { mode.value = ThemeMode.System }
        assertEquals(listOf(false, false), lightIcons())
    }

    @Test
    fun systemBarIconsFollowTheTheme() = iconsFollowTheTheme()

    @Test
    @Config(sdk = [28])
    fun systemBarIconsFollowTheThemeBeforeAndroid10() {
        iconsFollowTheTheme()
        compose.runOnIdle { mode.value = ThemeMode.Dark }
        compose.waitForIdle()
        @Suppress("DEPRECATION")
        assertEquals(Color.argb(0x80, 0x1b, 0x1b, 0x1b), compose.activity.window.navigationBarColor)
    }
}
