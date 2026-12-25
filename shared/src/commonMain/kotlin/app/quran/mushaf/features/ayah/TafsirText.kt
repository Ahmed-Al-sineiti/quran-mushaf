package app.quran.mushaf.features.ayah

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Tafsir
import app.quran.mushaf.data.TafsirLayout
import app.quran.mushaf.data.TafsirNote
import app.quran.mushaf.data.TafsirParagraph
import app.quran.mushaf.data.TafsirReader
import app.quran.mushaf.data.TafsirSize
import app.quran.mushaf.data.layout
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.TextPlaceholder
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.exactLines
import app.quran.mushaf.design.str
import app.quran.mushaf.design.tafsirStyle
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.note_number
import app.quran.mushaf.resources.tafsir_range
import app.quran.mushaf.resources.tafsir_two
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What a book says of an ayah, ready to show. The words are read and separated away from the main thread. */
internal class TafsirPage(val tafsir: Tafsir, val ayah: Ayah, val first: Int, val last: Int, val layout: TafsirLayout) {
    /** The part about the surah is closed until it is asked for. */
    var aboutOpen by mutableStateOf(false)

    var note by mutableStateOf<TafsirNote?>(null)
        private set

    /** Where the number of the open note stood on the screen when it was touched. */
    var noteBottom = 0f
        private set

    fun touch(touched: TafsirNote, bottom: Float) {
        noteBottom = bottom
        note = touched.takeIf { it != note }
    }

    fun closeNote() { note = null }
}

/** Null until the words of this very ayah are here. */
@Composable
internal fun tafsirPage(reader: TafsirReader, tafsir: Tafsir, ayah: Ayah): TafsirPage? {
    val page by produceState<TafsirPage?>(null, tafsir, ayah) {
        value = withContext(Dispatchers.Default) { reader.read(tafsir, ayah)?.let { TafsirPage(tafsir, ayah, it.first, it.last, it.layout()) } }
    }
    return page?.takeIf { it.tafsir == tafsir && it.ayah == ayah }
}

/** Only the paragraphs on the screen are drawn, because one passage of al-Tabari can fill a hundred screens. */
internal fun LazyListScope.tafsir(page: TafsirPage?, size: TafsirSize) {
    if (page == null) {
        item { TextPlaceholder(6, Modifier.padding(horizontal = Space.s4), height = (size.text * 0.6f).dp, gap = (size.line - size.text * 0.6f).dp) }
        return
    }
    if (page.last > page.first) item {
        val title = if (page.last == page.first + 1) Res.string.tafsir_two else Res.string.tafsir_range
        Label(str(title, page.first.arabic(), page.last.arabic()), type.mushafXl, colors.textSecondary, Modifier.padding(start = Space.s4, end = Space.s4, bottom = Space.s4))
    }
    items(page.layout.tafsir) { Paragraph(it, page, size) }
}

@Composable
private fun Paragraph(paragraph: TafsirParagraph, page: TafsirPage, size: TafsirSize) {
    val side = Modifier.padding(start = Space.s4, end = Space.s4, bottom = Space.s14)
    if (paragraph.text.isEmpty() && paragraph.notes.isEmpty()) return Divider(side.padding(top = Space.s4))
    val c = colors
    val style = tafsirStyle(size)
    val number = type.captionM
    val open = page.note?.takeIf { it in paragraph.notes }
    val words = remember(paragraph, open, c, number) { paragraph.numbered(open, number.toSpanStyle(), c.textQuote, c.textOnGold) }
    val laid = remember(paragraph) { arrayOfNulls<TextLayoutResult>(1) }
    val placed = remember(paragraph) { arrayOfNulls<LayoutCoordinates>(1) }
    val noteName = str(Res.string.note_number, "%")
    BasicText(
        words.text,
        side.exactLines(style)
            .onPlaced { placed[0] = it }
            .semantics {
                if (paragraph.notes.isNotEmpty()) customActions = paragraph.notes.map { note ->
                    CustomAccessibilityAction(noteName.replace("%", note.number.arabic())) { page.touch(note, 0f); true }
                }
            }
            .pointerInput(paragraph, words) {
                if (paragraph.notes.isNotEmpty()) detectTapGestures { at ->
                    val text = laid[0] ?: return@detectTapGestures
                    // The number is small, so a touch near it counts, and between two the nearer is taken.
                    val (i, mark) = words.marks.indices.map { it to text.mark(words.marks[it], this) }.minBy { (_, mark) -> mark.distance(at) }
                    if (mark.distance(at) <= TOUCH.toPx()) page.touch(paragraph.notes[i], (placed[0]?.positionInRoot()?.y ?: 0f) + mark.bottom)
                }
            }
            .drawBehind {
                val text = laid[0] ?: return@drawBehind
                words.marks.forEachIndexed { i, mark ->
                    val place = text.mark(mark, this)
                    drawRoundRect(if (paragraph.notes[i] === open) c.actionHighlightSolid else c.surfaceMuted, place.topLeft, place.size, CornerRadius(place.height / 2))
                }
            },
        style.copy(color = c.textPrimary),
        onTextLayout = { laid[0] = it },
    )
}

/** How far from a number a touch still counts. */
private val TOUCH = 18.dp

private fun Rect.distance(at: Offset): Float = Offset(maxOf(left - at.x, 0f, at.x - right), maxOf(top - at.y, 0f, at.y - bottom)).getDistance()

/** Footnote Mark in Figma: 20 high, with 6 on each side of the number. */
private fun TextLayoutResult.mark(digits: IntRange, density: Density): Rect = with(density) {
    val boxes = digits.map(::getBoundingBox)
    val left = boxes.minOf { it.left } - 6.dp.toPx()
    val right = boxes.maxOf { it.right } + 6.dp.toPx()
    val middle = getLineBaseline(getLineForOffset(digits.first)) - 4.6f * fontScale * 1.dp.toPx()
    val height = 20.dp.toPx() * fontScale.coerceAtLeast(1f)
    Rect(Offset(left, middle - height / 2), Size(right - left, height))
}

/** The words of a paragraph with the number of each note in its place, and where the digits of each number stand. */
private class NumberedText(val text: AnnotatedString, val marks: List<IntRange>)

private fun TafsirParagraph.numbered(open: TafsirNote?, number: SpanStyle, quote: Color, onOpen: Color): NumberedText {
    val marks = ArrayList<IntRange>()
    val all = buildAnnotatedString {
        var from = 0
        notes.forEach { note ->
            append(text.shown(from, note.at))
            // The spaces are the room inside the shape, which is drawn behind them.
            pushStyle(number.copy(color = if (note === open) onOpen else quote))
            append(ROOM)
            val start = length
            append(note.number.arabic())
            marks += start until length
            append(ROOM)
            pop()
            from = note.at
        }
        append(text.shown(from, text.length))
    }
    return NumberedText(all.withQuotes(quote), marks)
}

private const val ROOM = "\u00A0\u00A0"
private val Quote = Regex("﴿[^﴿﴾]*﴾")

/** The ayat inside the words of a tafsir have a colour of their own. The numbers in them keep theirs. */
private fun AnnotatedString.withQuotes(color: Color): AnnotatedString {
    val quotes = Quote.findAll(text).map { it.range }.toList()
    if (quotes.isEmpty()) return this
    val plain = this
    return buildAnnotatedString {
        append(plain.text)
        quotes.forEach { addStyle(SpanStyle(color = color), it.first, it.last + 1) }
        plain.spanStyles.forEach { addStyle(it.item, it.start, it.end) }
    }
}

/** Words of a tafsir without notes, with the ayat in them coloured. */
internal fun String.withQuotes(color: Color): AnnotatedString = AnnotatedString(shown(0, length)).withQuotes(color)

/** The flower that starts a narration in al-Tabari is not in the font, so a point is drawn for it. */
private fun String.shown(from: Int, to: Int) = substring(from, to).replace('⁕', '•')
