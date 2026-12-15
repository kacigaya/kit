package app.kit.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp")
class KitThemeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun schemeFor(themeMode: ThemeMode, dynamicColor: Boolean = false): ColorScheme {
        lateinit var scheme: ColorScheme
        compose.setContent { KitTheme(SampleBrand, themeMode, dynamicColor) { scheme = MaterialTheme.colorScheme } }
        compose.waitForIdle()
        return scheme
    }

    private fun read(block: @Composable () -> Dp): Dp {
        var value = 0.dp
        compose.setContent { value = block() }
        compose.waitForIdle()
        return value
    }

    @Test
    fun lightModeUsesBrandLightScheme() = assertSame(SampleBrand.light, schemeFor(ThemeMode.Light))

    @Test
    fun darkModeUsesBrandDarkScheme() = assertSame(SampleBrand.dark, schemeFor(ThemeMode.Dark))

    @Test
    @Config(qualifiers = "notnight")
    fun systemModeFollowsLightSystem() = assertSame(SampleBrand.light, schemeFor(ThemeMode.System))

    @Test
    @Config(qualifiers = "night")
    fun systemModeFollowsDarkSystem() = assertSame(SampleBrand.dark, schemeFor(ThemeMode.System))

    @Test
    fun dynamicColorReplacesBrandOnApi31() {
        val scheme = schemeFor(ThemeMode.Light, dynamicColor = true)
        assertNotSame(SampleBrand.light, scheme)
    }

    @Test
    fun screenMarginIsCompactBelow600dp() = assertEquals(16.dp, read { Space.ScreenMargin })

    @Test
    @Config(qualifiers = "w600dp-h915dp")
    fun screenMarginIsWideFrom600dp() = assertEquals(24.dp, read { Space.ScreenMargin })
}
