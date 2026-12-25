package app.quran.mushaf.mushaf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size as GeometrySize
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.QUARTER_SIGN
import app.quran.mushaf.data.Word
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource

/** What is shown on the words of a page. */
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
) {
    /** Drawn in the colour of the text while no ayah is chosen or recited. */
    fun plain(word: Word): Boolean = !differs(word) && !sounds(word) && !lit(word) && !hidden(word)
}

/** [area] is where a touch counts, [body] the word itself and [end] the sign that ends its ayah. */
private class WordBox(val word: Word, val ink: Ink, val area: Rect, val body: Rect, val end: Rect?, val number: Ink?)
private class PageLayout(val words: List<WordBox>, val titles: List<Pair<Int, Rect>>, val line: Float, val ink: PlacedInk)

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

/** The number of an ayah, in the middle of its sign. */
private fun DrawScope.drawNumber(placed: PlacedInk, box: WordBox, color: Color) {
    val end = box.end ?: return
    val number = box.number ?: return
    val place = placed.place(number)
    translate(end.center.x - place.center.x, end.center.y + end.height * NUMBER_LOWER - place.center.y) { draw(placed, number, color) }
}

private fun DrawScope.draw(placed: PlacedInk, ink: Ink, color: Color) = withTransform({
    translate(placed.left, placed.top(ink.line))
    scale(placed.scale, placed.scale, Offset.Zero)
}) { ink.paths.forEach { drawPath(it, color) } }

/**
 * The words that have the colour of the text, as one picture without a colour. A page has more than a hundred shapes, and
 * drawing them for the first time while the page is moving is seen as a pause. This is done before, off the main thread.
 */
private suspend fun picture(layout: PageLayout, marks: PageMarks, width: Int, height: Int, density: Density): ImageBitmap = withContext(Dispatchers.Default) { Sheet.use(width, height) { image ->
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), GeometrySize(width.toFloat(), height.toFloat())) {
        drawRect(Color.Black, blendMode = BlendMode.Clear)
        layout.ink.page.run { basmalahs + signs }.forEach { draw(layout.ink, it, Color.Black) }
        layout.words.forEach { box ->
            ensureActive()
            if (marks.plain(box.word)) draw(layout.ink, box.ink, Color.Black)
            if (box.word.ayah !in marks.bookmarked) drawNumber(layout.ink, box, Color.Black)
        }
    }
    image.toGraphics()
} }

/** One sheet to draw every page on, because each new one would be megabytes that wait to be given back. */
private object Sheet {
    private val free = Mutex()
    private var image: ImageBitmap? = null

    suspend fun use(width: Int, height: Int, draw: CoroutineScope.(ImageBitmap) -> ImageBitmap): ImageBitmap = free.withLock {
        val sheet = image?.takeIf { it.width == width && it.height == height } ?: ImageBitmap(width, height).also { image?.release(); image = it }
        coroutineScope { draw(sheet) }
    }
}

/** The page of the mushaf, drawn as one surface with the shapes of quran-engine. [turned] is for a page that is turned with the finger. */
@Composable
fun PageView(page: MushafPage, marks: PageMarks, modifier: Modifier = Modifier, turned: Boolean = false, onAyah: (Ayah) -> Unit = {}, onWord: ((Word) -> Unit)? = null, onAnyWord: ((Word) -> Unit)? = null, onPlaced: ((PagePlaces) -> Unit)? = null) {
    val c = colors
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val nameStyle = type.surahName
    val band = remember { SurahBand() }
    val ribbon = painterResource(Res.drawable.ribbon_ayah)
    val sign = painterResource(Res.drawable.ayah_sign)
    val marker = painterResource(Res.drawable.ayah_marker)
    val description = str(Res.string.page_number, page.number.arabic())
    val ink by pageInk(page.number)
    BoxWithConstraints(modifier.semantics { contentDescription = description }) {
        val density = LocalDensity.current
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val layout = remember(page, width, height, ink) {
            ink?.let { with(density) { arrange(page, it, width, height, 6.dp.toPx(), 1.dp.toPx()) } }
        } ?: return@BoxWithConstraints
        if (onPlaced != null) {
            val places = remember(layout) { PagePlaces.of(layout.words.map { it.word to it.area }, layout.titles.map { it.second }) }
            SideEffect { onPlaced(places) }
        }
        val tap by rememberUpdatedState { at: Offset ->
            val hit = layout.words.filter { at.y in it.area.top..it.area.bottom }.minByOrNull { maxOf(it.area.left - at.x, at.x - it.area.right, 0f) }
            if (hit != null) if (onAnyWord != null) onAnyWord(hit.word) else if (onWord != null && marks.differs(hit.word)) onWord(hit.word) else onAyah(hit.word.ayah)
        }
        var picture by remember(layout, marks.bookmarked, marks.differs) { mutableStateOf<ImageBitmap?>(null) }
        var opened by remember(ink) { mutableStateOf(false) }
        val resting = turned && marks.selected == null && marks.playing == null
        if (resting) LaunchedEffect(layout, marks.bookmarked, marks.differs) {
            if (picture == null) picture = picture(layout, marks, constraints.maxWidth, constraints.maxHeight, density)
            opened = true
        }
        DisposableEffect(picture) {
            val shown = picture
            onDispose { shown?.release() }
        }
        // A page appears with its picture. Drawing its shapes while the picture is being made would be the same work twice.
        if (resting && !opened) return@BoxWithConstraints
        val ready = picture.takeIf { resting }
        val drawWords: DrawScope.(List<WordBox>) -> Unit = { boxes ->
            boxes.forEach { box ->
                val ayah = box.word.ayah
                val chosen = ayah == marks.selected
                val lit = marks.lit(box.word)
                if (lit) drawRoundRect(c.actionHighlight, Offset(box.area.left, box.area.top + layout.line * 0.05f), GeometrySize(box.area.width, layout.line * 0.9f), CornerRadius(12.dp.toPx()))
                if (marks.hidden(box.word)) {
                    val tall = layout.line * 0.63f
                    drawRoundRect(c.surfaceMuted, Offset(box.body.left + 2.dp.toPx(), box.area.center.y - tall / 2), GeometrySize((box.body.width - 4.dp.toPx()).coerceAtLeast(tall / 2), tall), CornerRadius(8.dp.toPx()))
                } else if (ready == null || !marks.plain(box.word)) {
                    val color = when {
                        lit || chosen || ayah == marks.playing -> c.textOnHighlight
                        marks.playing != null -> c.textDimmed
                        marks.differs(box.word) -> c.textQiraah
                        marks.sounds(box.word) -> c.textPronunciation
                        else -> c.textPrimary
                    }
                    draw(layout.ink, box.ink, color)
                }
                box.end?.let { end ->
                    val marked = ayah in marks.bookmarked
                    val color = if (marked) c.textOnGold else if (chosen || ayah == marks.playing) c.textOnHighlight else if (marks.playing != null) c.textDimmed else c.textPrimary
                    translate(end.left, end.top) { with(if (marked) marker else sign) { draw(end.size, colorFilter = if (marked) null else ColorFilter.tint(color)) } }
                    if (ready == null || marked) drawNumber(layout.ink, box, color)
                    if (marked) translate(-10.dp.toPx(), end.center.y - 9.dp.toPx()) { with(ribbon) { draw(GeometrySize(8.dp.toPx(), 18.dp.toPx())) } }
                }
            }
        }
        val apart = marks.apart
        val (quick, still) = remember(layout, apart) { if (apart == null) emptyList<WordBox>() to layout.words else layout.words.partition { it.word in apart } }
        if (quick.isNotEmpty()) Canvas(Modifier.fillMaxSize().graphicsLayer()) { drawWords(quick) }
        // A layer of its own, so turning the page moves the drawing without repeating it.
        Canvas(Modifier.fillMaxSize().graphicsLayer { if (apart != null) compositingStrategy = CompositingStrategy.Offscreen }.pointerInput(Unit) { detectTapGestures { tap(it) } }) {
            layout.titles.forEach { (surah, area) ->
                with(band) { draw(area, c.band) }
                val unit = area.height / SurahBand.HEIGHT
                val name = measurer.measure(surahGlyph(surah), nameStyle.copy(fontSize = (SurahBand.NAME * surahGlyphScale(surah) * unit).toSp()), softWrap = false, maxLines = 1)
                drawText(name, c.textPrimary, Offset(area.center.x - name.size.width / 2, area.top + SurahBand.NAME_LINE * unit - name.firstBaseline))
            }
            if (ready != null) drawImage(ready, colorFilter = ColorFilter.tint(c.textPrimary))
            else layout.ink.page.run { basmalahs + signs }.forEach { draw(layout.ink, it, if (marks.playing != null) c.textDimmed else c.textPrimary) }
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
    }
    // The sign of a quarter is a word of the text but not of the drawing.
    val found = page.lines.filterIsInstance<PageLine.Words>().flatMap { it.words }.filter { it.text != QUARTER_SIGN }.map { word ->
        Triple(word, shapes.next(), if (word.ends) ends.next() else null)
    }
    // The line is the one of the drawing: on pages 345 and 577 the text breaks a line one word later than the print.
    found.groupBy { (_, shape, _) -> shape.line }.forEach { (row, found) ->
        val y = top + rows.tops[row]
        val bodies = found.map { (_, shape, _) -> placed.place(shape) }
        val marks = found.map { (_, _, end) -> end?.let { (number, sign) -> placed.sign(sign, number.line) } }
        found.forEachIndexed { i, (word, shape, end) ->
            // Between two words a touch goes to the nearer one.
            val right = if (i == 0) bodies[i].right else ((marks[i - 1]?.left ?: bodies[i - 1].left) + bodies[i].right) / 2
            val edge = marks[i]?.left ?: bodies[i].left
            val next = if (i == found.lastIndex) edge else (edge + bodies[i + 1].right) / 2
            val area = Rect(minOf(next, right), y, right, y + line)
            words += WordBox(word, shape, area, Rect(bodies[i].left, y, bodies[i].right, y + line), marks[i], end?.first)
        }
    }
    return PageLayout(words, titles, line, placed)
}
