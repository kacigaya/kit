package app.kit.theme

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemProperties

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "night")
class SystemDarkeningTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun forceDark() = ShadowSystemProperties.override("debug.hwui.force_dark", "true")

    private fun darkeningOfEachWindow(): List<Any?> {
        compose.setContent {
            Text("Screen")
            Dialog({}) { Text("Dialog") }
            Popup { Text("Menu") }
        }
        compose.waitForIdle()
        val global = Class.forName("android.view.WindowManagerGlobal")
        val roots = global.getDeclaredField("mRoots").apply { isAccessible = true }
            .get(global.getMethod("getInstance").invoke(null)) as List<*>
        return roots.map { it!!.javaClass.getMethod("determineForceDarkType").invoke(it) }
    }

    @Test
    fun androidDarkensLightWindowsWithoutKit() = assertEquals(listOf(1, 1, 1), darkeningOfEachWindow())

    @Test
    fun setAppNightModeStopsItForTheScreenDialogsAndMenus() {
        compose.runOnUiThread { setAppNightMode(compose.activity, ThemeMode.System) }
        assertEquals(listOf(0, 0, 0), darkeningOfEachWindow())
    }

    private fun activityIsMarkedLight(): Boolean {
        compose.runOnUiThread { setAppNightMode(compose.activity, ThemeMode.Light) }
        val values = compose.activity.obtainStyledAttributes(intArrayOf(android.R.attr.isLightTheme))
        return values.getBoolean(0, false).also { values.recycle() }
    }

    @Test
    fun activityStaysMarkedLightBeforeAndroid16() = assertTrue(activityIsMarkedLight())

    @Test
    @Config(sdk = [36])
    fun activityIsNotMarkedLightFromAndroid16() = assertFalse(activityIsMarkedLight())
}
