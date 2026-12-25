package app.quran.mushaf.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.quran_hafs
import org.jetbrains.compose.resources.Font

/** A few words of the Quran in a list, a card or a sheet. The mushaf page is not drawn with it. */
@Composable
fun QuranText(
    text: String,
    size: TextUnit = 20.sp,
    color: Color = colors.textPrimary,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign = TextAlign.Unspecified,
    marked: Set<Int> = emptySet(),
    markFill: Color = colors.actionHighlight,
    markText: Color = colors.textOnHighlight,
    markPadding: Dp = 5.dp,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    onLayout: (TextLayoutResult) -> Unit = {},
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val ranges = remember(text, marked) { if (marked.isEmpty()) emptyList() else wordRanges(text).filterIndexed { i, _ -> i in marked } }
    BasicText(
    if (marked.isEmpty()) AnnotatedString(text) else buildAnnotatedString {
        text.split(' ').forEachIndexed { i, word ->
            if (i > 0) append(' ')
            if (i in marked) withStyle(SpanStyle(color = markText)) { append(word) } else append(word)
        }
    },
    if (ranges.isEmpty()) modifier else modifier.drawBehind { layout?.let { highlight(it, ranges, markFill, markPadding.toPx(), size.toPx() * 1.5f) } },
    TextStyle(color, size, fontFamily = FontFamily(Font(Res.font.quran_hafs)), lineHeight = size * 1.95f, textAlign = align),
    onTextLayout = { layout = it; onLayout(it) },
    overflow = overflow,
    maxLines = maxLines,
    )
}

/**
 * Words of an ayah in one line, with dots where the ayah goes on before or after them. The dots are drawn beside the
 * words and never written into them, so they are not read aloud or copied. A line that is too long ends at a whole word.
 */
@Composable
fun CutAyah(text: String, before: Boolean, after: Boolean, modifier: Modifier = Modifier, size: TextUnit = 20.sp, marked: Set<Int> = emptySet()) {
    val line = remember { arrayOfNulls<TextLayoutResult>(1) }
    val dots = @Composable { Label("…", type.bodyL.copy(fontSize = size, lineHeight = size * 1.95f), modifier = Modifier.clearAndSetSemantics {}) }
    Layout({
        QuranText(text, size, maxLines = 1, marked = marked, overflow = TextOverflow.Clip, onLayout = { line[0] = it })
        dots()
        dots()
    }, modifier) { (words, first, last), constraints ->
        val gap = Space.s5.roundToPx()
        val free = Constraints()
        val start = if (before) first.measure(free) else null
        val room = constraints.maxWidth - if (start != null) start.width + gap else 0
        val end = if (after || words.maxIntrinsicWidth(constraints.maxHeight) > room) last.measure(free) else null
        val shown = words.measure(Constraints(maxWidth = (room - if (end != null) end.width + gap else 0).coerceAtLeast(0)))
        // A line that was cut keeps its full width, so the dots go to the end of its last word.
        val empty = line[0]?.let { if (it.lineCount > 0) it.getLineLeft(0).toInt() else 0 }?.coerceIn(0, shown.width) ?: 0
        val width = (constraints.maxWidth - room + shown.width - empty + if (end != null) end.width + gap else 0).coerceIn(constraints.minWidth, constraints.maxWidth)
        layout(width, maxOf(shown.height, constraints.minHeight)) {
            val right = width - if (start != null) start.width + gap else 0
            start?.place(width - start.width, 0)
            shown.place(right - shown.width, 0)
            end?.place(right - shown.width + empty - gap - end.width, 0)
        }
    }
}

private fun wordRanges(text: String): List<IntRange> {
    var at = 0
    return text.split(' ').map { word -> (at until at + word.length).also { at += word.length + 1 } }
}

/** A rounded highlight behind each marked word, as in the design. */
private fun DrawScope.highlight(layout: TextLayoutResult, words: List<IntRange>, fill: Color, side: Float, tall: Float) = words.forEach { word ->
    if (word.isEmpty() || word.last >= layout.getLineEnd(layout.lineCount - 1, visibleEnd = true)) return@forEach
    val area = layout.getPathForRange(word.first, word.last + 1).getBounds()
    val line = layout.getLineForOffset(word.first)
    val middle = (layout.getLineTop(line) + layout.getLineBottom(line)) / 2
    drawRoundRect(fill, Offset(area.left - side, middle - tall / 2), Size(area.width + 2 * side, tall), CornerRadius(Radius.r12.toPx()))
}

/** Holds the place of a text that is not in the app yet, such as a tafsir or another riwayah. */
@Composable
fun TextPlaceholder(lines: Int, modifier: Modifier = Modifier, height: Dp = 12.dp, gap: Dp = 18.dp, color: Color = colors.surfaceTrack) {
    Column(modifier.fillMaxWidth().clearAndSetSemantics {}, Arrangement.spacedBy(gap)) {
        repeat(lines) { i ->
            Box(Modifier.fillMaxWidth(if (i == lines - 1) 0.55f else 1f - (i % 3) * 0.04f).height(height).background(color, PillShape))
        }
    }
}
