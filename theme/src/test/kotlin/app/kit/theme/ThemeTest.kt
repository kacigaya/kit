package app.kit.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ThemeTest {
    @Test
    fun contrastLevelMapsPlatformLevels() {
        assertEquals(Contrast.Standard, contrastLevel(-1f))
        assertEquals(Contrast.Standard, contrastLevel(0f))
        assertEquals(Contrast.Standard, contrastLevel(0.24f))
        assertEquals(Contrast.Medium, contrastLevel(0.25f))
        assertEquals(Contrast.Medium, contrastLevel(0.5f))
        assertEquals(Contrast.High, contrastLevel(0.75f))
        assertEquals(Contrast.High, contrastLevel(1f))
    }

    @Test
    fun brandPicksSchemeForModeAndContrast() {
        assertSame(SampleBrand.light, SampleBrand.scheme(darkTheme = false, Contrast.Standard))
        assertSame(SampleBrand.darkMediumContrast, SampleBrand.scheme(darkTheme = true, Contrast.Medium))
        assertSame(SampleBrand.lightHighContrast, SampleBrand.scheme(darkTheme = false, Contrast.High))
        assertSame(SampleBrand.darkHighContrast, SampleBrand.scheme(darkTheme = true, Contrast.High))
    }

    @Test
    fun readableOnKeepsPreferredColorAtFourAndHalfToOne() {
        assertEquals(Color.White, readableOn(Color(0xFF0E4298), preferred = Color.White))
        assertEquals(Color(0xFF767676), readableOn(Color.White, preferred = Color(0xFF767676)))
    }

    @Test
    fun readableOnReplacesPreferredColorBelowFourAndHalfToOne() {
        assertEquals(Color.Black, readableOn(Color.White, preferred = Color(0xFF777777)))
        assertEquals(Color.White, readableOn(Color.Black, preferred = Color(0xFF555555)))
    }

    @Test
    fun readableOnMeasuresTranslucentPreferredColorOverContainer() {
        assertEquals(Color.Black, readableOn(Color.White, preferred = Color.Transparent))
        assertEquals(Color.Black, readableOn(Color.White, preferred = Color.Black.copy(alpha = 0.3f)))
        assertEquals(Color.Black.copy(alpha = 0.9f), readableOn(Color.White, preferred = Color.Black.copy(alpha = 0.9f)))
    }

    @Test
    fun readableOnPicksBlackOrWhiteWithoutPreferredColor() {
        assertEquals(Color.Black, readableOn(Color(0xFFFFDE00)))
        assertEquals(Color.White, readableOn(Color(0xFF003F7F)))
    }

    @Test
    fun generatedSampleMatchesVelinReferenceValues() {
        assertEquals(Color(0xFF465D91), SampleBrand.light.primary)
        assertEquals(Color(0xFFD9E2FF), SampleBrand.light.primaryContainer)
        assertEquals(Color(0xFFAFC6FF), SampleBrand.light.inversePrimary)
        assertEquals(Color(0xFFFAF8FF), SampleBrand.light.surface)
    }
}
