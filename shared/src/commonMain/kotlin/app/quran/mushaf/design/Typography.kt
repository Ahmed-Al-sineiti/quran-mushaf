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
import app.quran.mushaf.resources.amiri
import app.quran.mushaf.resources.rubik
import app.quran.mushaf.resources.surah_names
import org.jetbrains.compose.resources.Font

/** The Figma text styles: Heading/L is headingL. Rubik is for the interface, and Amiri for what the mushaf says of itself: a page, an ayah, a juz. */
@Immutable
class Typography(rubik: FontFamily, amiri: FontFamily, names: FontFamily) {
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
    val mushafXxl = amiri.style(FontWeight.Normal, 22, 26)
    val mushafXl = amiri.style(FontWeight.Normal, 20, 24)
    val mushafL = amiri.style(FontWeight.Normal, 19, 26)
    val mushafM = amiri.style(FontWeight.Normal, 18, 26)
    val mushafS = amiri.style(FontWeight.Normal, 17, 24)
    val mushafXs = amiri.style(FontWeight.Normal, 16, 20)
    val mushafXxs = amiri.style(FontWeight.Normal, 16, 18)

    /** Each glyph is the whole name of a surah. Only SurahName and the band of the page draw with it. */
    val surahName = TextStyle(fontFamily = names)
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
    val amiri = Font(Res.font.amiri)
    val names = Font(Res.font.surah_names)
    return remember(fonts, amiri, names) { Typography(FontFamily(fonts), FontFamily(amiri), FontFamily(names)) }
}

val LocalTypography = staticCompositionLocalOf<Typography> { error("Text is drawn inside Theme") }
