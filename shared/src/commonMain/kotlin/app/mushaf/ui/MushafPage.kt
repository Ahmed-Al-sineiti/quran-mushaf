package app.mushaf.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.mushaf.text.Line
import app.mushaf.text.Page
import app.mushaf.text.surahName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

/** The fifteen lines of a page. Measuring happens off the main thread, so turning pages never waits for it. */
@Composable
fun MushafPage(page: Page, font: FontFamily, modifier: Modifier = Modifier, onDrawn: () -> Unit = {}) {
    val colors = LocalColors.current
    val density = LocalDensity.current
    val resolver = LocalFontFamilyResolver.current
    BoxWithConstraints(modifier) {
        val size = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val sheet by produceState<Sheet?>(null, page, size, font) {
            value = withContext(Dispatchers.Default) {
                measure(page, size, TextMeasurer(resolver, density, LayoutDirection.Rtl, cacheSize = 0), density, font)
            }
            onDrawn()
        }
        // the layer keeps the drawn page, so a swipe moves it without drawing it again
        Canvas(Modifier.matchParentSize().graphicsLayer()) { sheet?.let { draw(it, colors) } }
    }
}

private class Placed(val text: TextLayoutResult, val x: Float, val ornament: Boolean)
private class Row(val words: List<Placed>, val scale: Float, val band: Boolean)
private class Sheet(val rows: List<Row>, val rowHeight: Float)

private fun measure(page: Page, size: Size, measurer: TextMeasurer, density: Density, font: FontFamily): Sheet {
    val rowHeight = size.height / LINES
    val fontSize = min(size.width / LINE_EMS, rowHeight * MAX_FONT_TO_ROW)
    val style = with(density) { TextStyle(fontFamily = font, fontSize = fontSize.toSp()) }
    val space = fontSize * SPACE_EMS
    val opening = page.number <= 2

    fun row(words: List<String>, ornaments: (Int) -> Boolean, centred: Boolean, band: Boolean = false): Row {
        val texts = words.map { measurer.measure(it, style, softWrap = false, maxLines = 1) }
        val widths = FloatArray(texts.size) { texts[it].size.width.toFloat() }
        val fit = fitLine(widths, space, size.width, centred)
        return Row(texts.mapIndexed { i, t -> Placed(t, fit.x[i], ornaments(i)) }, fit.scale, band)
    }

    val rows = page.lines.map { line ->
        when (line) {
            is Line.SurahName -> row(listOf("سُورَةُ", surahName(line.surah)), { false }, centred = true, band = true)
            is Line.Basmala -> row(line.words, { false }, centred = true)
            is Line.Words -> row(line.words.map { if (it.endsAyah) AS_ARABIC + it.text + AS_ARABIC_END else it.text }, { line.words[it].endsAyah }, centred = opening)
        }
    }
    return Sheet(rows, rowHeight)
}

private fun DrawScope.draw(sheet: Sheet, colors: Colors) {
    val top = (size.height - sheet.rowHeight * sheet.rows.size) / 2
    sheet.rows.forEachIndexed { i, row ->
        val y = top + i * sheet.rowHeight
        if (row.band) {
            val inset = 2.dp.toPx()
            val height = sheet.rowHeight - 2 * inset
            drawRoundRect(colors.surfaceTint, Offset(0f, y + inset), Size(size.width, height), CornerRadius(height / 2))
        }
        withTransform({ scale(row.scale, 1f, pivot = Offset(size.width, y)) }) {
            for (word in row.words) {
                val at = Offset(size.width - word.x - word.text.size.width, y + (sheet.rowHeight - word.text.size.height) / 2)
                drawText(word.text, color = if (word.ornament) colors.textDimmed else colors.textPrimary, topLeft = at)
            }
        }
    }
}

private const val LINES = 15
private const val LINE_EMS = 17.4f // nine lines in ten of the Hafs mushaf fit in this width
private const val SPACE_EMS = .24f
private const val MAX_FONT_TO_ROW = .6f

// ۝ and its digits count as a number, so Android draws them left to right and in no script, and the font then leaves the
// number outside the ornament. These invisible marks have the two drawn right to left as Arabic.
private const val AS_ARABIC = "\u202E\u061C"
private const val AS_ARABIC_END = "\u202C"
