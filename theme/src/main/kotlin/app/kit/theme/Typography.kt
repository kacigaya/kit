package app.kit.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

private const val TextOpticalSize = 14f
private const val DisplayOpticalSize = 32f
private val Weights = listOf(300, 400, 500, 600, 700, 800)

private fun alloFont(weight: Int, opticalSize: Float, rond: Float) = Font(
    R.font.allo_variable,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight),
        FontVariation.Setting("opsz", opticalSize),
        FontVariation.Setting("ROND", rond),
    ),
)

/** The Allo variable font at one optical size, with every weight from 300 to 800. */
fun alloFamily(opticalSize: Float, rond: Float): FontFamily =
    FontFamily(Weights.map { alloFont(it, opticalSize, rond) })

/**
 * Allo for every style: text styles at `opsz` 14, display and headline at `opsz` 32, with the
 * brand's `ROND`. Emphasized display and headline styles are bold; the other emphasized styles
 * keep the Material weights.
 */
fun kitTypography(rond: Float): Typography {
    val text = alloFamily(TextOpticalSize, rond)
    val display = alloFamily(DisplayOpticalSize, rond)
    fun TextStyle.display() = copy(fontFamily = display)
    fun TextStyle.displayEmphasized() = copy(fontFamily = display, fontWeight = FontWeight.Bold)
    fun TextStyle.text() = copy(fontFamily = text)
    return with(Typography()) {
        Typography(
            displayLarge = displayLarge.display(),
            displayMedium = displayMedium.display(),
            displaySmall = displaySmall.display(),
            headlineLarge = headlineLarge.display(),
            headlineMedium = headlineMedium.display(),
            headlineSmall = headlineSmall.display(),
            titleLarge = titleLarge.text(),
            titleMedium = titleMedium.text(),
            titleSmall = titleSmall.text(),
            bodyLarge = bodyLarge.text(),
            bodyMedium = bodyMedium.text(),
            bodySmall = bodySmall.text(),
            labelLarge = labelLarge.text(),
            labelMedium = labelMedium.text(),
            labelSmall = labelSmall.text(),
            displayLargeEmphasized = displayLargeEmphasized.displayEmphasized(),
            displayMediumEmphasized = displayMediumEmphasized.displayEmphasized(),
            displaySmallEmphasized = displaySmallEmphasized.displayEmphasized(),
            headlineLargeEmphasized = headlineLargeEmphasized.displayEmphasized(),
            headlineMediumEmphasized = headlineMediumEmphasized.displayEmphasized(),
            headlineSmallEmphasized = headlineSmallEmphasized.displayEmphasized(),
            titleLargeEmphasized = titleLargeEmphasized.text(),
            titleMediumEmphasized = titleMediumEmphasized.text(),
            titleSmallEmphasized = titleSmallEmphasized.text(),
            bodyLargeEmphasized = bodyLargeEmphasized.text(),
            bodyMediumEmphasized = bodyMediumEmphasized.text(),
            bodySmallEmphasized = bodySmallEmphasized.text(),
            labelLargeEmphasized = labelLargeEmphasized.text(),
            labelMediumEmphasized = labelMediumEmphasized.text(),
            labelSmallEmphasized = labelSmallEmphasized.text(),
        )
    }
}
