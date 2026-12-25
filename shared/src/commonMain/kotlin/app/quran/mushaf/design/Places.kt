package app.quran.mushaf.design

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Surah
import app.quran.mushaf.data.TafsirSize
import app.quran.mushaf.data.surah
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_ayat
import app.quran.mushaf.resources.makki
import app.quran.mushaf.resources.medinan
import app.quran.mushaf.resources.place_ayah

/** "البقرة، الآية ١١" */
@Composable
fun Ayah.place(): String = str(Res.string.place_ayah, surah(surah).name, number.arabic())

/** "مكية · ٧ آيات" */
@Composable
fun Surah.about(between: String = " · "): String = (if (medinan) str(Res.string.medinan) else str(Res.string.makki)) + between + count(Res.string.count_ayat, ayat)

/** Room around what floats at the bottom of a screen. */
@Composable
fun Modifier.floating(): Modifier = windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets(Space.s16, 0.dp, Space.s16, Space.s20)).only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)).widthIn(max = MaxWidth)

/** The text of a tafsir. Its font, Amiri, comes with ticket 402. */
@Composable
fun tafsirStyle(size: TafsirSize): TextStyle = TextStyle(fontFamily = FontFamily.Serif, fontSize = size.text.sp, lineHeight = size.line.sp)
