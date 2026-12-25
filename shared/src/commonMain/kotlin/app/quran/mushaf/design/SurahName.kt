package app.quran.mushaf.design

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.surah
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.surah_name
import kotlin.math.roundToInt

/** The glyph that holds the name of a surah, in the font of quran-engine. */
fun surahGlyph(number: Int): String = Char(0xE000 + number).toString()

/** The font draws the names of the first two surahs smaller than the rest, so they are made bigger to look the same. */
fun surahGlyphScale(number: Int): Float = if (number <= 2) 1.22f else 1f

/**
 * The name of a surah in the calligraphy of the mushaf. The letters go far under and over a usual line, so the height is
 * counted here from the drawing itself, with the room of the design under it. Screens add no space of their own.
 * [size] is the size that a usual text of the same height would have. [inRow] is the closer cut of the index rows.
 */
@Composable
fun SurahName(number: Int, size: TextUnit = 24.sp, color: Color = colors.textPrimary, modifier: Modifier = Modifier, inRow: Boolean = false) {
    val name = str(Res.string.surah_name, surah(number).name)
    val measurer = rememberTextMeasurer(1)
    val style = type.surahName.copy(fontSize = size * GLYPH * surahGlyphScale(number))
    val glyph = remember(number, style, measurer) { measurer.measure(surahGlyph(number), style, softWrap = false, maxLines = 1) }
    val em = with(LocalDensity.current) { size.toPx() }
    Spacer(
        modifier
            .semantics { text = AnnotatedString(name) }
            .layout { measurable, constraints ->
                // A long name in a narrow place becomes smaller and is never cut.
                val width = glyph.size.width.coerceIn(constraints.minWidth, constraints.maxWidth)
                val height = (em * if (inRow) ROW_HEIGHT else HEIGHT).roundToInt()
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width, minHeight = height, maxHeight = height))
                layout(width, height) { placeable.place(0, 0) }
            }
            .drawBehind {
                val fit = (this.size.width / glyph.size.width).coerceAtMost(1f)
                val start = this.size.width - glyph.size.width
                val line = em * if (inRow) ROW_BASELINE else BASELINE
                scale(fit, Offset(this.size.width, line)) { drawText(glyph, color, Offset(start, line - glyph.firstBaseline)) }
            },
    )
}

/** Measured on the names in Figma, as parts of the size. */
private const val GLYPH = 2.47f
private const val HEIGHT = 1.5f
private const val BASELINE = 1.285f
private const val ROW_HEIGHT = 1.3f
private const val ROW_BASELINE = 1.19f
