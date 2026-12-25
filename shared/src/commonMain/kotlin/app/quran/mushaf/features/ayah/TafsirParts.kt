package app.quran.mushaf.features.ayah

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.ABOUT_AIMS
import app.quran.mushaf.data.ABOUT_NAME
import app.quran.mushaf.data.TafsirNote
import app.quran.mushaf.data.TafsirSize
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.exactLines
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.tafsirStyle
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.close
import app.quran.mushaf.resources.icon_alt_arrow_down_linear
import app.quran.mushaf.resources.icon_alt_arrow_up_linear
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.note_number
import app.quran.mushaf.resources.surah_intro

private val IntroShape = RoundedCornerShape(26.dp)

/** Surah Intro in Figma: what al-Muyassar says of the surah. It opens in its place, before the tafsir of the first ayah. */
@Composable
internal fun SurahIntro(page: TafsirPage, size: TafsirSize, modifier: Modifier = Modifier) {
    val open = page.aboutOpen
    Column(modifier.fillMaxWidth().background(colors.surfaceSoft, IntroShape).animateContentSize(tween(200))) {
        Row(Modifier.fillMaxWidth().press(IntroShape) { page.aboutOpen = !open }.heightIn(min = Size.s52).padding(start = Space.s18, end = Space.s16), verticalAlignment = Alignment.CenterVertically) {
            Label(str(Res.string.surah_intro), type.titleS, modifier = Modifier.weight(1f))
            Icon(if (open) Res.drawable.icon_alt_arrow_up_linear else Res.drawable.icon_alt_arrow_down_linear, 22.dp)
        }
        if (open) Column(Modifier.padding(start = Space.s18, end = Space.s16, top = 2.dp, bottom = Space.s16), Arrangement.spacedBy(2.dp)) {
            page.layout.about.forEach {
                when (it.text) {
                    ABOUT_NAME -> Label(it.text, type.titleXs)
                    ABOUT_AIMS -> Label(it.text, type.titleXs, modifier = Modifier.padding(top = Space.s8))
                    else -> Words(it.text, smaller(size, 17f, 32f))
                }
            }
        }
    }
}

/** Footnote Card in Figma. It lies over the bottom of the sheet, and a long note scrolls inside it. */
@Composable
internal fun NoteCard(note: TafsirNote, size: TafsirSize, onHeight: (Int) -> Unit, onClose: () -> Unit) {
    val entry = remember { Animatable(1f) }
    LaunchedEffect(Unit) { entry.animateTo(0f, tween(180)) }
    Column(
        Modifier.padding(start = Space.s12, end = Space.s12, bottom = Space.s16).onSizeChanged { onHeight(it.height) }
            .graphicsLayer { translationY = 40.dp.toPx() * entry.value; alpha = 1f - entry.value }
            .fillMaxWidth().card(CardShape, colors.surfaceMuted, floating = true).pointerInput(Unit) {}
            .padding(start = Space.s16, end = Space.s16, top = Space.s12, bottom = Space.s20),
        Arrangement.spacedBy(Space.s4),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label(str(Res.string.note_number, note.number.arabic()), type.titleS, modifier = Modifier.weight(1f))
            IconButton(Res.drawable.icon_close_linear, str(Res.string.close), onClose, style = IconButtonStyle.Sheet, size = Size.s44)
        }
        Column(Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())) { Words(note.text, smaller(size, 18f, 34f)) }
    }
}

/** A text that is a little smaller than the tafsir, whose size in Figma is 19 on 38, and grows with it. */
@Composable
private fun smaller(size: TafsirSize, text: Float, line: Float): TextStyle =
    tafsirStyle(size).copy(fontSize = (size.text * text / TafsirSize.Normal.text).sp, lineHeight = (size.line * line / TafsirSize.Normal.line).sp)

@Composable
private fun Words(text: String, style: TextStyle) {
    val quote = colors.textQuote
    val words = remember(text, quote) { text.withQuotes(quote) }
    BasicText(words, Modifier.exactLines(style), style.copy(color = colors.textPrimary))
}
