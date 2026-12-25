package app.quran.mushaf.mushaf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.Word
import app.quran.mushaf.data.letters
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.page_number
import app.quran.mushaf.resources.ribbon_ayah
import app.quran.mushaf.resources.surah_name
import org.jetbrains.compose.resources.painterResource

/** What is shown on the words of a page. The same marks will be given to the real Hafs page. */
@Immutable
class PageMarks(
    val selected: Ayah? = null,
    /** The ayah being recited. The rest of the page is dimmed. */
    val playing: Ayah? = null,
    val bookmarked: Set<Ayah> = emptySet(),
    val differs: (Word) -> Boolean = { false },
    /** Words that differ in sound only. */
    val sounds: (Word) -> Boolean = { false },
    /** Words with a highlight of their own. */
    val lit: (Word) -> Boolean = { false },
    val hidden: (Word) -> Boolean = { false },
)

private class WordBox(val word: Word, val area: Rect, val end: Offset?)
private class PageLayout(val words: List<WordBox>, val titles: List<Pair<Int, Rect>>, val basmalahs: List<Rect>, val line: Float)

/**
 * The page of the mushaf, drawn as one surface. For now each word of the real text is a bar as long as the word,
 * so the page behaves like the real one. Ticket 301 draws the glyphs of quran-engine in its place.
 */
@Composable
fun PageView(page: MushafPage, marks: PageMarks, modifier: Modifier = Modifier, onAyah: (Ayah) -> Unit = {}, onWord: ((Word) -> Unit)? = null, onAnyWord: ((Word) -> Unit)? = null) {
    val c = colors
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val nameStyle = type.headingM.copy(color = c.textPrimary)
    val numberStyle = type.captionS.copy(color = c.textSecondary)
    val names = page.lines.filterIsInstance<PageLine.Title>().associate { it.surah to str(Res.string.surah_name, surah(it.surah).name) }
    val ribbon = painterResource(Res.drawable.ribbon_ayah)
    val description = str(Res.string.page_number, page.number.arabic())
    BoxWithConstraints(modifier.semantics { contentDescription = description }) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val layout = remember(page, width, height) { with(density) { arrange(page, width, height, 38.dp.toPx(), 44.dp.toPx()) } }
        val tap by rememberUpdatedState { at: Offset ->
            val hit = layout.words.filter { at.y in it.area.top..it.area.bottom }.minByOrNull { maxOf(it.area.left - at.x, at.x - it.area.right, 0f) }
            if (hit != null) if (onAnyWord != null) onAnyWord(hit.word) else if (onWord != null && marks.differs(hit.word)) onWord(hit.word) else onAyah(hit.word.ayah)
        }
        Canvas(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { tap(it) } }) {
            val bar = layout.line * 0.3f
            layout.titles.forEach { (surah, area) ->
                drawRoundRect(c.surfaceTint, area.topLeft, area.size, CornerRadius(area.height / 2))
                val text = measurer.measure(names.getValue(surah), nameStyle, maxLines = 1)
                drawText(text, topLeft = Offset(area.center.x - text.size.width / 2, area.center.y - text.size.height / 2))
            }
            layout.basmalahs.forEach { drawRoundRect(c.surfaceTrack, Offset(it.left, it.center.y - bar / 2), GeometrySize(it.width, bar), CornerRadius(bar / 2)) }
            layout.words.filter { it.word.ayah == marks.selected }.groupBy { it.area.top }.values.forEach { row ->
                val left = row.minOf { it.area.left }
                drawRoundRect(c.actionHighlight, Offset(left, row[0].area.top + layout.line * 0.03f), GeometrySize(row.maxOf { it.area.right } - left, layout.line * 0.94f), CornerRadius(12.dp.toPx()))
            }
            layout.words.forEach { box ->
                val ayah = box.word.ayah
                val chosen = ayah == marks.selected
                val lit = marks.lit(box.word)
                if (lit) drawRoundRect(c.actionHighlight, Offset(box.area.left, box.area.top + layout.line * 0.05f), GeometrySize(box.area.width, layout.line * 0.9f), CornerRadius(12.dp.toPx()))
                val free = if (box.end != null) layout.line * 0.72f else 0f
                if (marks.hidden(box.word)) {
                    val tall = layout.line * 0.63f
                    drawRoundRect(c.surfaceMuted, Offset(box.area.left + free + 2.dp.toPx(), box.area.center.y - tall / 2), GeometrySize((box.area.width - free - 4.dp.toPx()).coerceAtLeast(tall / 2), tall), CornerRadius(8.dp.toPx()))
                } else {
                    val color = when {
                        lit || chosen || ayah == marks.playing -> c.textOnHighlight
                        marks.playing != null -> c.textDimmed.copy(alpha = 0.3f)
                        marks.differs(box.word) -> c.textQiraah
                        marks.sounds(box.word) -> c.textPronunciation
                        else -> c.textDimmed.copy(alpha = 0.42f)
                    }
                    val right = box.area.right
                    val left = box.area.left + free
                    val gap = layout.line * 0.08f
                    drawRoundRect(color, Offset(left + gap, box.area.center.y - bar / 2), GeometrySize((right - left - 2 * gap).coerceAtLeast(bar), bar), CornerRadius(bar / 2))
                }
                box.end?.let { center ->
                    val marked = ayah in marks.bookmarked
                    val radius = layout.line * 0.3f
                    if (marked) drawCircle(c.actionGold, radius, center) else drawCircle(c.borderStrong, radius, center, style = Stroke(1.dp.toPx()))
                    val text = measurer.measure(ayah.number.arabic(), numberStyle.copy(fontSize = 10.sp, lineHeight = 14.sp, color = if (marked) c.textOnGold else c.textSecondary))
                    drawText(text, topLeft = Offset(center.x - text.size.width / 2, center.y - text.size.height / 2))
                    if (marked) translate(size.width + 4.dp.toPx(), box.area.top) { with(ribbon) { draw(GeometrySize(8.dp.toPx(), 18.dp.toPx())) } }
                }
            }
        }
    }
}

/** Gives every word its place. A line is as wide as the page, and a word as wide as its letters. */
private fun arrange(page: MushafPage, width: Float, height: Float, smallest: Float, largest: Float): PageLayout {
    val line = (height / maxOf(15, page.lines.size)).coerceAtMost(largest).coerceAtLeast(smallest * 0.6f)
    val short = page.number <= 2
    var top = if (short) (height - line * page.lines.size) / 2 else 0f
    val words = mutableListOf<WordBox>()
    val titles = mutableListOf<Pair<Int, Rect>>()
    val basmalahs = mutableListOf<Rect>()
    page.lines.forEach { item ->
        when (item) {
            is PageLine.Title -> titles += item.surah to Rect(4f, top + line * 0.04f, width - 4f, top + line * 0.96f)
            PageLine.Basmalah -> basmalahs += Rect(width * 0.27f, top, width * 0.73f, top + line)
            is PageLine.Words -> {
                val weights = item.words.map { word -> letters(word.text).length.coerceAtLeast(1) + 0.8f }
                val marks = item.words.count { it.ends } * line * 0.72f
                val space = if (short) width * 0.72f else width
                val natural = weights.sum() * line * 0.3f + marks
                val used = if (natural < space * 0.7f) natural else space
                val unit = (used - marks) / weights.sum()
                var right = (width + used) / 2
                item.words.forEachIndexed { i, word ->
                    val wide = weights[i] * unit + if (word.ends) line * 0.72f else 0f
                    val area = Rect(right - wide, top, right, top + line)
                    words += WordBox(word, area, if (word.ends) Offset(area.left + line * 0.36f, area.center.y) else null)
                    right -= wide
                }
            }
        }
        top += line
    }
    return PageLayout(words, titles, basmalahs, line)
}
