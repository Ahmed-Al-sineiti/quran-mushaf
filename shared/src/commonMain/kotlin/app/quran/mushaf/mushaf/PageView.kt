package app.quran.mushaf.mushaf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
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
import app.quran.mushaf.data.QUARTER_SIGN
import app.quran.mushaf.data.Word
import app.quran.mushaf.data.letters
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.DarkColors
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.str
import app.quran.mushaf.design.surahGlyph
import app.quran.mushaf.design.surahGlyphScale
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_marker
import app.quran.mushaf.resources.ayah_sign
import app.quran.mushaf.resources.page_number
import app.quran.mushaf.resources.ribbon_ayah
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
    /** Words whose marks change while the page is open. They are drawn by themselves, and the rest is kept as a picture and not drawn again. */
    val apart: Set<Word>? = null,
)

/** [area] is where a touch counts, [body] the word itself and [end] the sign that ends its ayah. */
private class WordBox(val word: Word, val area: Rect, val body: Rect, val end: Rect?, val ink: Ink? = null, val endInk: Ink? = null)
private class PageLayout(val words: List<WordBox>, val titles: List<Pair<Int, Rect>>, val basmalahs: List<Rect>, val line: Float, val ink: PlacedInk? = null)

/** Where the lines and the words of a page stand in its view, for a screen that moves the page. */
class PagePlaces private constructor(private val words: List<Pair<Word, Rect>>, val top: Float, val bottom: Float) {
    fun of(word: (Word) -> Boolean): Rect? = words.find { word(it.first) }?.second

    internal companion object {
        internal fun of(words: List<Pair<Word, Rect>>, others: List<Rect>): PagePlaces {
            val all = words.map { it.second } + others
            return PagePlaces(words, all.minOf { it.top }, all.maxOf { it.bottom })
        }
    }
}

/** Where the drawing stands on the screen: its lines are moved apart to fill the height, and never stretched. */
private class PlacedInk(val page: PageInk, val scale: Float, val left: Float, private val middles: List<Float>) {
    fun top(line: Int): Float = middles[line] - page.line(line) * scale
    fun place(ink: Ink): Rect = with(ink.area) { Rect(this@PlacedInk.left + left * scale, top(ink.line) + top * scale, this@PlacedInk.left + right * scale, top(ink.line) + bottom * scale) }

    /** The sign of the design, in the middle of the place that the print gives its own. */
    fun sign(area: Rect, line: Int): Rect {
        val size = area.size * (SIGN_SIZE * scale)
        return Rect(Offset(left + area.center.x * scale - size.width / 2, top(line) + area.center.y * scale - size.height / 2), size)
    }
}

private fun DrawScope.draw(placed: PlacedInk, ink: Ink, color: Color) = withTransform({
    translate(placed.left, placed.top(ink.line))
    scale(placed.scale, placed.scale, Offset.Zero)
}) { ink.paths.forEach { drawPath(it, color) } }

/**
 * The page of the mushaf, drawn as one surface with the shapes of quran-engine. While ticket 301 tries it, only a few
 * pages have their shapes. On the others each word of the real text is a bar as long as the word.
 */
@Composable
fun PageView(page: MushafPage, marks: PageMarks, modifier: Modifier = Modifier, onAyah: (Ayah) -> Unit = {}, onWord: ((Word) -> Unit)? = null, onAnyWord: ((Word) -> Unit)? = null, onPlaced: ((PagePlaces) -> Unit)? = null) {
    val c = colors
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val nameStyle = type.surahName
    val band = remember { SurahBand() }
    val numberStyle = type.captionS.copy(color = c.textSecondary)
    val ribbon = painterResource(Res.drawable.ribbon_ayah)
    val sign = painterResource(Res.drawable.ayah_sign)
    val marker = painterResource(Res.drawable.ayah_marker)
    val description = str(Res.string.page_number, page.number.arabic())
    val drawing by pageDrawing(page.number)
    BoxWithConstraints(modifier.semantics { contentDescription = description }) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val layout = remember(page, width, height, drawing) {
            when (val it = drawing) {
                null -> null
                is PageDrawing.Ready -> with(density) { arrange(page, it.ink, width, height, 6.dp.toPx(), 1.dp.toPx()) }
                PageDrawing.Missing -> with(density) { arrange(page, width, height, 38.dp.toPx(), 44.dp.toPx(), 1.dp.toPx()) }
            }
        } ?: return@BoxWithConstraints
        if (onPlaced != null) {
            val places = remember(layout) { PagePlaces.of(layout.words.map { it.word to it.area }, layout.titles.map { it.second } + layout.basmalahs) }
            SideEffect { onPlaced(places) }
        }
        val tap by rememberUpdatedState { at: Offset ->
            val hit = layout.words.filter { at.y in it.area.top..it.area.bottom }.minByOrNull { maxOf(it.area.left - at.x, at.x - it.area.right, 0f) }
            if (hit != null) if (onAnyWord != null) onAnyWord(hit.word) else if (onWord != null && marks.differs(hit.word)) onWord(hit.word) else onAyah(hit.word.ayah)
        }
        val drawWords: DrawScope.(List<WordBox>) -> Unit = { boxes ->
            val bar = layout.line * 0.3f
            boxes.forEach { box ->
                val ayah = box.word.ayah
                val chosen = ayah == marks.selected
                val lit = marks.lit(box.word)
                if (lit) drawRoundRect(c.actionHighlight, Offset(box.area.left, box.area.top + layout.line * 0.05f), GeometrySize(box.area.width, layout.line * 0.9f), CornerRadius(12.dp.toPx()))
                if (marks.hidden(box.word)) {
                    val tall = layout.line * 0.63f
                    drawRoundRect(c.surfaceMuted, Offset(box.body.left + 2.dp.toPx(), box.area.center.y - tall / 2), GeometrySize((box.body.width - 4.dp.toPx()).coerceAtLeast(tall / 2), tall), CornerRadius(8.dp.toPx()))
                } else {
                    val color = when {
                        lit || chosen || ayah == marks.playing -> c.textOnHighlight
                        marks.playing != null -> if (box.ink != null) c.textDimmed else c.textDimmed.copy(alpha = 0.3f)
                        marks.differs(box.word) -> c.textQiraah
                        marks.sounds(box.word) -> c.textPronunciation
                        box.ink != null -> c.textPrimary
                        else -> c.textDimmed.copy(alpha = 0.42f)
                    }
                    if (box.ink != null && layout.ink != null) {
                        draw(layout.ink, box.ink, color)
                    } else {
                        val gap = layout.line * 0.08f
                        drawRoundRect(color, Offset(box.body.left + gap, box.area.center.y - bar / 2), GeometrySize((box.body.width - 2 * gap).coerceAtLeast(bar), bar), CornerRadius(bar / 2))
                    }
                }
                box.end?.let { end ->
                    val center = end.center
                    val marked = ayah in marks.bookmarked
                    val radius = layout.line * 0.3f
                    if (box.endInk != null && layout.ink != null) {
                        val color = if (marked) c.textOnGold else if (chosen || ayah == marks.playing) c.textOnHighlight else if (marks.playing != null) c.textDimmed else c.textPrimary
                        translate(end.left, end.top) { with(if (marked) marker else sign) { draw(end.size, colorFilter = if (marked) null else ColorFilter.tint(color)) } }
                        val number = layout.ink.place(box.endInk)
                        translate(center.x - number.center.x, center.y + end.height * NUMBER_LOWER - number.center.y) { draw(layout.ink, box.endInk, color) }
                    } else {
                    if (marked) drawCircle(c.actionGold, radius, center) else drawCircle(c.borderStrong, radius, center, style = Stroke(1.dp.toPx()))
                    val text = measurer.measure(ayah.number.arabic(), numberStyle.copy(fontSize = 10.sp, lineHeight = 14.sp, color = if (marked) c.textOnGold else c.textSecondary))
                    drawText(text, topLeft = Offset(center.x - text.size.width / 2, center.y - text.size.height / 2))
                    }
                    if (marked) translate(-10.dp.toPx(), center.y - 9.dp.toPx()) { with(ribbon) { draw(GeometrySize(8.dp.toPx(), 18.dp.toPx())) } }
                }
            }
        }
        val apart = marks.apart
        val (quick, still) = remember(layout, apart) { if (apart == null) emptyList<WordBox>() to layout.words else layout.words.partition { it.word in apart } }
        if (quick.isNotEmpty()) Canvas(Modifier.fillMaxSize().graphicsLayer()) { drawWords(quick) }
        // A layer of its own, so turning the page moves the drawing without repeating it.
        Canvas(Modifier.fillMaxSize().graphicsLayer { if (apart != null) compositingStrategy = CompositingStrategy.Offscreen }.pointerInput(Unit) { detectTapGestures { tap(it) } }) {
            val bar = layout.line * 0.3f
            layout.titles.forEach { (surah, area) ->
                with(band) { draw(area, c.band) }
                val unit = area.height / SurahBand.HEIGHT
                val name = measurer.measure(surahGlyph(surah), nameStyle.copy(fontSize = (SurahBand.NAME * surahGlyphScale(surah) * unit).toSp()), softWrap = false, maxLines = 1)
                drawText(name, c.textPrimary, Offset(area.center.x - name.size.width / 2, area.top + SurahBand.NAME_LINE * unit - name.firstBaseline))
            }
            layout.ink?.let { placed ->
                (placed.page.basmalahs + placed.page.signs).forEach { draw(placed, it, if (marks.playing != null) c.textDimmed else c.textPrimary) }
            }
            layout.basmalahs.forEach { drawRoundRect(c.surfaceTrack, Offset(it.left, it.center.y - bar / 2), GeometrySize(it.width, bar), CornerRadius(bar / 2)) }
            // The dark design shows the recited ayah by its colour alone, over the light at the bottom of the screen.
            val raised = marks.selected ?: marks.playing.takeIf { c !== DarkColors }
            layout.words.filter { it.word.ayah == raised }.groupBy { it.area.top }.values.forEach { row ->
                val left = row.minOf { it.area.left }
                drawRoundRect(c.actionHighlight, Offset(left, row[0].area.top + layout.line * 0.03f), GeometrySize(row.maxOf { it.area.right } - left, layout.line * 0.94f), CornerRadius(12.dp.toPx()))
            }
            drawWords(still)
        }
    }
}

/** Gives every word its place. A line is as wide as the page, and a word as wide as its letters. */
private fun arrange(page: MushafPage, width: Float, height: Float, smallest: Float, largest: Float, dp: Float): PageLayout {
    val short = page.number <= 2
    val rows = Rows(page, height, dp * minOf(1f, width / (DESIGN_WIDTH * dp))) { it.coerceAtMost(largest).coerceAtLeast(smallest * 0.6f) }
    val line = rows.line
    val start = if (short) (height - rows.height) / 2 else 0f
    val words = mutableListOf<WordBox>()
    val titles = mutableListOf<Pair<Int, Rect>>()
    val basmalahs = mutableListOf<Rect>()
    page.lines.forEachIndexed { row, item ->
        val top = start + rows.tops[row]
        when (item) {
            is PageLine.Title -> titles += item.surah to Rect(4 * dp, top, width - 4 * dp, top + rows.heights[row])
            PageLine.Basmalah -> basmalahs += Rect(width * 0.27f, top, width * 0.73f, top + rows.heights[row])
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
                    val free = if (word.ends) line * 0.72f else 0f
                    words += WordBox(word, area, area.copy(left = area.left + free), if (word.ends) area.copy(right = area.left + free) else null)
                    right -= wide
                }
            }
        }
    }
    return PageLayout(words, titles, basmalahs, line)
}

/** The width of a page in Figma. On a narrower screen the band becomes smaller with the text. */
private const val DESIGN_WIDTH = 369f

/** Where the lines of a page stand. The band of a surah and its basmalah have the height of the design, and the text shares the rest. */
private class Rows(page: MushafPage, height: Float, unit: Float, fit: (Float) -> Float) {
    val line: Float
    val tops: List<Float>
    val heights: List<Float>
    val height: Float

    init {
        val lines = page.lines
        fun fixed(line: PageLine) = when (line) {
            is PageLine.Title -> SurahBand.HEIGHT * unit
            // The first two pages have room, so there it is a line like the others.
            PageLine.Basmalah -> if (page.number <= 2) null else 32 * unit
            is PageLine.Words -> null
        }
        fun before(row: Int) = if (lines[row] is PageLine.Title && row > 0) 6 * unit else if (row > 0 && lines[row - 1] is PageLine.Title) 10 * unit else 0f
        val taken = lines.indices.sumOf { (before(it) + (fixed(lines[it]) ?: 0f)).toDouble() }.toFloat()
        line = fit(minOf(height / 15, (height - taken) / lines.count { fixed(it) == null }))
        heights = lines.map { fixed(it) ?: line }
        var y = 0f
        tops = lines.indices.map { row -> (y + before(row)).also { y = it + heights[row] } }
        this.height = y
    }
}

/** The widest line of the print, in its units, and how much closer than the print its lines may stand on a short screen. */
private const val PRINT_WIDTH = 330.5f

private const val CLOSEST = 0.92f
private const val CLOSEST_WITH_BAND = 0.86f

/** The sign of an ayah in Figma, beside the one of the print, and how far its number stands below the middle. */
private const val SIGN_SIZE = 1.05f
private const val NUMBER_LOWER = 0.053f

/** Gives the shapes their place. The words of the text and of the drawing are the same, in the same order. */
private fun arrange(page: MushafPage, ink: PageInk, width: Float, height: Float, margin: Float, dp: Float): PageLayout {
    val short = page.number <= 2
    val closest = if (page.lines.any { it is PageLine.Title }) CLOSEST_WITH_BAND else CLOSEST
    var scale = 0f
    val rows = Rows(page, height, dp * minOf(1f, width / (DESIGN_WIDTH * dp))) { free ->
        scale = minOf((width - 2 * margin) / PRINT_WIDTH * (if (short) 1.2f else 1f), free / (ink.lineSpacing * closest))
        free.coerceAtMost(ink.lineSpacing * scale * 1.25f)
    }
    val line = rows.line
    val top = (height - rows.height) / 2
    val placed = PlacedInk(ink, scale, width / 2 - ink.block.center.x * scale, rows.tops.zip(rows.heights) { start, tall -> top + start + tall / 2 })
    // The band is a little wider than the text, as in the design.
    val left = ((width - PRINT_WIDTH * scale) / 2 - 2 * dp).coerceIn(0f, width / 4).let { if (short) 4 * dp else it }

    val titles = mutableListOf<Pair<Int, Rect>>()
    val words = mutableListOf<WordBox>()
    val shapes = ink.words.iterator()
    val ends = ink.ends.zip(ink.signAreas).iterator()
    page.lines.forEachIndexed { row, item ->
        val y = top + rows.tops[row]
        if (item is PageLine.Title) titles += item.surah to Rect(left, y, width - left, y + rows.heights[row])
        if (item !is PageLine.Words) return@forEachIndexed
        // The sign of a quarter is a word of the text but not of the drawing.
        val found = item.words.filter { it.text != QUARTER_SIGN }.map { word ->
            val shape = shapes.next()
            val end = if (word.ends) ends.next() else null
            Triple(word, shape, end)
        }
        val bodies = found.map { (_, shape, _) -> placed.place(shape) }
        val marks = found.map { (_, _, end) -> end?.let { (number, sign) -> placed.sign(sign, number.line) } }
        found.forEachIndexed { i, (word, shape, end) ->
            // Between two words a touch goes to the nearer one.
            val right = if (i == 0) bodies[i].right else ((marks[i - 1]?.left ?: bodies[i - 1].left) + bodies[i].right) / 2
            val edge = marks[i]?.left ?: bodies[i].left
            val next = if (i == found.lastIndex) edge else (edge + bodies[i + 1].right) / 2
            val area = Rect(minOf(next, right), y, right, y + line)
            words += WordBox(word, area, Rect(bodies[i].left, y, bodies[i].right, y + line), marks[i], shape, end?.first)
        }
    }
    return PageLayout(words, titles, emptyList(), line, placed)
}
