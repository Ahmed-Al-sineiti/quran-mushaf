package app.quran.mushaf.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.rubik
import org.jetbrains.compose.resources.Font

/** The Figma text styles: Heading/L is headingL. Tafsir/L and Tafsir/M come with their font, Amiri, in ticket 402. */
@Immutable
class Typography(rubik: FontFamily) {
    val displayXl = rubik.style(FontWeight.Medium, 92, 104)
    val displayL = rubik.style(FontWeight.Bold, 46, 60)
    val displayM = rubik.style(FontWeight.Bold, 28, 44)
    val headingL = rubik.style(FontWeight.Bold, 22, 34)
    val headingM = rubik.style(FontWeight.Bold, 20, 32)
    val headingS = rubik.style(FontWeight.Bold, 18, 28)
    val titleM = rubik.style(FontWeight.SemiBold, 16, 26)
    val titleS = rubik.style(FontWeight.SemiBold, 15, 24)
    val titleXs = rubik.style(FontWeight.SemiBold, 14, 22)
    val bodyXl = rubik.style(FontWeight.Normal, 21, 32)
    val bodyL = rubik.style(FontWeight.Normal, 16, 28)
    val bodyM = rubik.style(FontWeight.Normal, 15, 24)
    val bodyS = rubik.style(FontWeight.Normal, 14, 22)
    val labelM = rubik.style(FontWeight.Medium, 15, 24)
    val labelS = rubik.style(FontWeight.Medium, 14, 22)
    val captionM = rubik.style(FontWeight.Normal, 13, 20)
    val captionS = rubik.style(FontWeight.Medium, 12, 18)
}

private fun FontFamily.style(weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = this,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

/** One variable file holds every weight. Android 7 cannot read the weights and draws them all alike. */
@Composable
internal fun rememberTypography(): Typography {
    val fonts = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { Font(Res.font.rubik, it) }
    return remember(fonts) { Typography(FontFamily(fonts)) }
}

val LocalTypography = staticCompositionLocalOf<Typography> { error("Text is drawn inside Theme") }
