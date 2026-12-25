package app.quran.mushaf.features.ayah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import app.quran.mushaf.data.ABOUT_AIMS
import app.quran.mushaf.data.ABOUT_NAME
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Tafsir
import app.quran.mushaf.data.TafsirLayout
import app.quran.mushaf.data.TafsirParagraph
import app.quran.mushaf.data.TafsirReader
import app.quran.mushaf.data.TafsirSize
import app.quran.mushaf.data.layout
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.SectionTitle
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.TextPlaceholder
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.exactLines
import app.quran.mushaf.design.str
import app.quran.mushaf.design.tafsirStyle
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.tafsir_range
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What a book says of an ayah, ready to show. The words are read and separated away from the main thread. */
internal class TafsirPage(val tafsir: Tafsir, val ayah: Ayah, val first: Int, val last: Int, val layout: TafsirLayout) {
    /** The numbers of the notes that were touched. */
    var opened by mutableStateOf(emptySet<Int>())
        private set

    fun touch(note: Int) { opened = if (note in opened) opened - note else opened + note }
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
    if (page.layout.about.isNotEmpty()) item { About(page.layout.about, size) }
    if (page.last > page.first) item { SectionTitle(str(Res.string.tafsir_range, page.first.arabic(), page.last.arabic()), Modifier.padding(bottom = Space.s12)) }
    itemsIndexed(page.layout.tafsir) { _, paragraph -> Paragraph(paragraph, page, size) }
}

/** What al-Muyassar says of the surah, before the tafsir of its first ayah. */
@Composable
private fun About(paragraphs: List<TafsirParagraph>, size: TafsirSize) {
    Column(
        Modifier.padding(bottom = Space.s20).fillMaxWidth().background(colors.surfaceSoft, RoundedCornerShape(Radius.r24)).padding(Space.s16),
        Arrangement.spacedBy(Space.s10),
    ) {
        paragraphs.forEach {
            if (it.text == ABOUT_NAME || it.text == ABOUT_AIMS) Label(it.text, type.titleS, colors.textSecondary) else Label(it.text, tafsirStyle(size))
        }
    }
}

@Composable
private fun Paragraph(paragraph: TafsirParagraph, page: TafsirPage, size: TafsirSize) {
    val side = Modifier.padding(start = Space.s4, end = Space.s4, bottom = Space.s14)
    if (paragraph.text.isEmpty() && paragraph.notes.isEmpty()) return Divider(side.padding(top = Space.s4))
    val style = tafsirStyle(size)
    Numbered(paragraph, style, side, page::touch)
    paragraph.notes.filter { it.number in page.opened }.forEach { note ->
        Column(side.fillMaxWidth().background(colors.surfaceMuted, RoundedCornerShape(Radius.r16)).padding(horizontal = Space.s14, vertical = Space.s10)) {
            Label("(${note.number.arabic()})", type.titleXs, colors.textLink)
            Label(note.text, tafsirStyle(TafsirSize.Small))
        }
    }
}

/** The words with the number of each note in its place. */
@Composable
private fun Numbered(paragraph: TafsirParagraph, style: TextStyle, modifier: Modifier, onNote: (Int) -> Unit) {
    val link = colors.textLink
    val text = remember(paragraph, link) { paragraph.withNumbers(link, onNote) }
    BasicText(text, modifier.exactLines(style), style.copy(color = colors.textPrimary))
}

private fun TafsirParagraph.withNumbers(color: Color, onNote: (Int) -> Unit) = buildAnnotatedString {
    var from = 0
    notes.forEach { note ->
        append(text.shown(from, note.at))
        withLink(LinkAnnotation.Clickable("note", TextLinkStyles(SpanStyle(color = color))) { onNote(note.number) }) { append("(${note.number.arabic()})") }
        from = note.at
    }
    append(text.shown(from, text.length))
}

/** The flower that starts a narration in al-Tabari is not in the font, so a point is drawn for it. */
private fun String.shown(from: Int, to: Int) = substring(from, to).replace('⁕', '•')
