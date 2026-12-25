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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.quran_hafs
import app.quran.mushaf.resources.surah_name
import org.jetbrains.compose.resources.Font

/** The name of a surah. The calligraphy of quran-engine replaces this text in one place, here. */
@Composable
fun SurahName(name: String, size: TextUnit = 20.sp, color: Color = colors.textPrimary, modifier: Modifier = Modifier) =
    Label(str(Res.string.surah_name, name), type.headingM.copy(fontSize = size, lineHeight = size * 1.5f), color, modifier, maxLines = 1)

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
    onTextLayout = { layout = it },
    overflow = TextOverflow.Ellipsis,
    maxLines = maxLines,
    )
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
