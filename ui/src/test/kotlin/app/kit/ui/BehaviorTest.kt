package app.kit.ui

import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import app.kit.theme.KitTheme
import app.kit.theme.ThemeMode
import androidx.compose.runtime.CompositionLocalProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper
import android.content.Context
import android.app.Application
import android.net.Uri

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rGB-w412dp-h915dp-xhdpi")
class BehaviorTest {
    @get:Rule
    val compose = createComposeRule()

    private fun setAnimatorScale(scale: Float) {
        val resolver = ApplicationProvider.getApplicationContext<Context>().contentResolver
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        resolver.notifyChange(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), null)
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
    }

    @Test
    fun animationsEnabledFollowsTheSystemSettingBothWays() {
        var enabled: Boolean? = null
        compose.setContent { enabled = animationsEnabled() }
        compose.waitForIdle()
        assertEquals(true, enabled)
        setAnimatorScale(0f)
        assertEquals(false, enabled)
        setAnimatorScale(1f)
        assertEquals(true, enabled)
    }

    @Test
    fun statusMessageScrollsToItsActionWhenTooTall() {
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    StatusMessage(
                        title = "No connection",
                        modifier = Modifier.height(240.dp),
                        body = "Check your network connection, then try again. ".repeat(6),
                        actionLabel = "Retry",
                        onAction = {},
                    )
                }
            }
        }
        compose.onNodeWithText("Retry").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun inlineStatusMessageTakesOnlyItsContentHeight() {
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                Column(Modifier.fillMaxSize()) {
                    Text("Above")
                    StatusMessage("Nothing here", Modifier.testTag("message"))
                    Text("Below", Modifier.testTag("below"))
                }
            }
        }
        val message = compose.onNodeWithTag("message").getBoundsInRoot()
        assertTrue("message height ${message.height}", message.height < 200.dp)
        assertEquals(message.bottom, compose.onNodeWithTag("below").getBoundsInRoot().top)
    }

    @Test
    fun aboutScreenScrollsItsLastRowAboveTheBottomPadding() {
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                AboutScreen(
                    title = "About",
                    appName = "App",
                    version = "Version 1.0",
                    backIcon = ColorPainter(Color.Black),
                    backLabel = "Back",
                    onBack = {},
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 200.dp),
                ) {
                    items(20) { Text("Row $it", Modifier.height(80.dp).testTag("row$it")) }
                }
            }
        }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(20)
        val last = compose.onNodeWithTag("row19").getBoundsInRoot()
        val root = compose.onRoot().getBoundsInRoot()
        assertEquals(root.bottom - 200.dp, last.bottom)
    }

    @Test
    fun licensesScreenShowsGroupsWithTheSameTitle() {
        compose.setContent {
            KitTheme(TestBrand, ThemeMode.Light, dynamicColor = false) {
                LicensesScreen(
                    title = "Licenses",
                    groups = listOf(
                        LicenseGroup("MIT License", listOf(LicenseEntry("a", "1.0"))),
                        LicenseGroup("MIT License", listOf(LicenseEntry("b", "2.0"))),
                    ),
                    onOpen = { _, _ -> },
                    openIcon = ColorPainter(Color.Black),
                    backIcon = ColorPainter(Color.Black),
                    backLabel = "Back",
                    onBack = {},
                )
            }
        }
        compose.onNodeWithText("a").assertIsDisplayed()
        compose.onNodeWithText("b").assertIsDisplayed()
    }

    @Test
    fun languageRowOpensTheAppLanguageSettingAndSaysItFollowsTheDevice() {
        compose.setContent {
            LanguageRow(title = "Language", summary = { language, setForApp -> "$language $setForApp" })
        }
        compose.onNodeWithText("English false").performClick()
        val app = ApplicationProvider.getApplicationContext<Application>()
        val intent = shadowOf(app).nextStartedActivity
        assertEquals(Settings.ACTION_APP_LOCALE_SETTINGS, intent.action)
        assertEquals(Uri.fromParts("package", app.packageName, null), intent.data)
    }

    @Test
    fun openLinkOpensWebMailAndPhoneLinksAndDropsOtherSchemes() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertTrue(openLink(app, "https://github.com/kacigaya/kit"))
        val intent = shadowOf(app).nextStartedActivity
        assertEquals(Uri.parse("https://github.com/kacigaya/kit"), intent.data)
        assertTrue(intent.hasCategory(android.content.Intent.CATEGORY_BROWSABLE))
        for (url in listOf("intent://x#Intent;end", "file:///sdcard/a.apk", "content://app/a", "javascript:alert(1)")) {
            assertEquals(url, false, openLink(app, url))
        }
        assertEquals(null, shadowOf(app).nextStartedActivity)
    }

    @Test
    fun openLinkLowercasesTheScheme() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertTrue(openLink(app, "HTTPS://github.com/kacigaya/kit"))
        assertEquals(Uri.parse("https://github.com/kacigaya/kit"), shadowOf(app).nextStartedActivity.data)
        for (url in listOf("FILE:///sdcard/a.apk", "INTENT://x#Intent;end")) {
            assertEquals(url, false, openLink(app, url))
        }
        assertEquals(null, shadowOf(app).nextStartedActivity)
    }
}
