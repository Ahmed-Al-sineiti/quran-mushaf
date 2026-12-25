package app.quran.mushaf.features.qiraat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Difference
import app.quran.mushaf.data.MushafPage
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.between
import app.quran.mushaf.data.difference
import app.quran.mushaf.data.differences
import app.quran.mushaf.data.numberIn
import app.quran.mushaf.data.reading
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.data.wordOf
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.CardSection
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Dot
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.MaxWidth
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.RiwayatSheet
import app.quran.mushaf.design.Screen
import app.quran.mushaf.design.SelectField
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.TextPlaceholder
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.bottomInset
import app.quran.mushaf.design.card
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.form
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.press
import app.quran.mushaf.design.short
import app.quran.mushaf.design.str
import app.quran.mushaf.design.topInset
import app.quran.mushaf.design.type
import app.quran.mushaf.mushaf.PageMarks
import app.quran.mushaf.mushaf.PageView
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_in_count
import app.quran.mushaf.resources.ayah_number
import app.quran.mushaf.resources.compare_base
import app.quran.mushaf.resources.compare_later
import app.quran.mushaf.resources.compare_no_sound
import app.quran.mushaf.resources.compare_no_words
import app.quran.mushaf.resources.compare_other
import app.quran.mushaf.resources.compare_sound
import app.quran.mushaf.resources.compare_swap
import app.quran.mushaf.resources.compare_words
import app.quran.mushaf.resources.comparison
import app.quran.mushaf.resources.count_words
import app.quran.mushaf.resources.difference_next
import app.quran.mushaf.resources.difference_previous
import app.quran.mushaf.resources.icon_alt_arrow_left_linear
import app.quran.mushaf.resources.icon_alt_arrow_right_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_transfer_horizontal_linear
import app.quran.mushaf.resources.listen_to
import app.quran.mushaf.resources.name_page_comma
import app.quran.mushaf.resources.on_page
import app.quran.mushaf.resources.sound_differs
import app.quran.mushaf.resources.sound_later
import app.quran.mushaf.resources.step_of
import app.quran.mushaf.resources.word_differs
import app.quran.mushaf.resources.words_differ

/** A7 */
@Composable
fun PageComparisonScreen(number: Int, firstBase: Riwayah, firstOther: Riwayah, text: MushafText?, onBack: () -> Unit, onAyah: (Ayah, Riwayah, Riwayah) -> Unit) {
    var base by rememberSaveable { mutableStateOf(firstBase) }
    var other by rememberSaveable { mutableStateOf(firstOther) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val overlays = overlays
    val page = remember(text, number) { text?.page(number) }
    val all = remember(page) { page?.let(::differences).orEmpty() }
    val found = remember(all, base, other) { all.filter { it.between(base, other) } }
    val steps = remember(found) { page.inOrder(found) }
    val current = steps.getOrNull(step.coerceAtMost(steps.lastIndex))
    val top = @Composable {
        Row(Modifier.padding(bottom = Space.s14), Arrangement.spacedBy(Space.s8), Alignment.CenterVertically) {
            SelectField(base.short, str(Res.string.compare_base), { overlays.open { RiwayatSheet(base) { if (it != other) base = it } } }, Modifier.weight(1f), small = true)
            IconButton(Res.drawable.icon_transfer_horizontal_linear, str(Res.string.compare_swap), { val old = base; base = other; other = old }, style = IconButtonStyle.Secondary, size = Size.s44)
            SelectField(other.short, str(Res.string.compare_other), { overlays.open { RiwayatSheet(other) { if (it != base) other = it } } }, Modifier.weight(1f), small = true)
        }
        Tabs(listOf(str(Res.string.words_differ), str(Res.string.sound_differs), str(Res.string.on_page)), tab, { tab = it })
    }
    val header = @Composable { AppHeader(str(Res.string.comparison), onBack = onBack, subtitle = { Label(str(Res.string.name_page_comma, surahAt(number).name, number.arabic()), type.captionM, colors.textSecondary) }) }
    if (tab < 2) {
        Screen(header, gap = Space.s12) {
            Column { top() }
            val shown = found.filter { it.inWriting == (tab == 0) }
            Label(summary(all.isEmpty(), tab, shown.size, other), if (tab == 0) type.titleS else type.bodyM, modifier = Modifier.padding(horizontal = Space.s4))
            if (tab == 0) shown.forEach { DifferenceCard(it, base, other, text) { onAyah(it.ayah, base, other) } }
            else if (shown.isNotEmpty()) SoundCard(shown, base, other, text)
        }
    } else {
        Column(Modifier.fillMaxSize().background(colors.background).topInset(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.padding(horizontal = Space.s16)) { header() }
            Column(Modifier.widthIn(max = MaxWidth).padding(start = Space.s16, end = Space.s16, top = Space.s12)) { top() }
            if (page != null) {
                val marks = PageMarks(differs = { word -> found.any { it.inWriting && it.isWord(word) } }, sounds = { word -> found.any { !it.inWriting && it.isWord(word) } }, lit = { current?.isWord(it) == true })
                PageView(page, marks, Modifier.weight(1f).widthIn(max = MaxWidth).fillMaxWidth().padding(horizontal = Space.s12, vertical = Space.s8), onAnyWord = { word -> steps.indexOfFirst { it.isWord(word) }.let { if (it >= 0) step = it } })
            }
            if (current != null) StepPanel(current, step.coerceAtMost(steps.lastIndex), steps.size, base, other, text) { step = it }
        }
    }
}

@Composable
private fun summary(unknown: Boolean, tab: Int, count: Int, other: Riwayah): String = when {
    unknown -> str(Res.string.compare_later)
    count == 0 && tab == 0 -> str(Res.string.compare_no_words)
    count == 0 -> str(Res.string.compare_no_sound)
    tab == 0 -> count(Res.string.count_words, count) + " " + form(Res.string.compare_words, count)
    else -> str(Res.string.compare_sound, other.short)
}

@Composable
private fun DifferenceCard(difference: Difference, base: Riwayah, other: Riwayah, text: MushafText?, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().card().press(onClick = onClick).padding(horizontal = Space.s18, vertical = Space.s12)) {
        listOf(base, other).forEachIndexed { i, riwayah ->
            if (i > 0) Divider(Modifier.padding(vertical = Space.s10))
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Label(riwayah.short, type.captionM, colors.textSecondary)
                Label(difference.ayah.placeIn(riwayah), type.captionM, colors.textSecondary)
            }
            RiwayahText(difference, riwayah, text, 20.sp, colors.textPrimary, colors.actionHighlight, colors.textOnHighlight, colors.surfaceTrack)
        }
    }
}

/** The ayah as a riwayah reads it. Only the text of Hafs is in the app, so another one holds its place. */
@Composable
internal fun RiwayahText(difference: Difference?, riwayah: Riwayah, text: MushafText?, size: TextUnit, color: Color, fill: Color, marked: Color, empty: Color, ayah: Ayah? = difference?.ayah) {
    val verse = ayah?.let { text?.verse(it) } ?: return
    if (riwayah == Riwayah.Hafs) {
        val words = verse.text.split(' ')
        QuranText(verse.numbered, size, color, marked = words.indices.filter { difference?.isWord(words[it], it) == true }.toSet(), markFill = fill, markText = marked)
    } else {
        TextPlaceholder((verse.wordCount + 5) / 6, Modifier.padding(vertical = Space.s12), height = (size.value * 0.6f).dp, gap = (size.value * 1.1f).dp, color = empty)
    }
}

/** The place of an ayah as a riwayah counts it. */
@Composable
internal fun Ayah.placeIn(riwayah: Riwayah): String {
    val own = numberIn(riwayah) ?: return ""
    return if (own == number) str(Res.string.ayah_number, own.arabic()) else str(Res.string.ayah_in_count, own.arabic())
}

/** The differences in the order they are read. */
private fun MushafPage?.inOrder(found: List<Difference>): List<Difference> {
    val words = this?.lines.orEmpty().filterIsInstance<PageLine.Words>().flatMap { it.words }
    return found.sortedBy { difference -> words.indexOfFirst { difference.isWord(it) } }
}

/** The rules of sound, with one word for each. */
@Composable
private fun SoundCard(rules: List<Difference>, base: Riwayah, other: Riwayah, text: MushafText?) {
    val overlays = overlays
    val later = str(Res.string.sound_later)
    CardSection {
        rules.groupBy { it.rule ?: it.reading(other).name }.entries.forEachIndexed { i, (rule, words) ->
            if (i > 0) Divider()
            Column(Modifier.padding(top = Space.s12, bottom = Space.s14)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(rule, type.titleS, modifier = Modifier.weight(1f))
                    Label(count(Res.string.count_words, words.sumOf { it.times }), type.captionM, colors.textSecondary)
                }
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.s16), Alignment.CenterVertically) {
                    SoundWord(words[0], base, text, colors.textPrimary)
                    SoundWord(words[0], other, text, colors.textPronunciation)
                    Spacer(Modifier.weight(1f))
                    IconButton(Res.drawable.icon_play_bold, str(Res.string.listen_to, other.fullName), { overlays.say(later) }, style = IconButtonStyle.Secondary, iconSize = 20.dp)
                }
            }
        }
    }
}

/** The text of Hafs is the only one in the app, so the word of another riwayah holds its place. */
@Composable
private fun SoundWord(difference: Difference, riwayah: Riwayah, text: MushafText?, color: Color) = Column(Modifier.width(100.dp)) {
    Label(riwayah.short, type.captionM, colors.textSecondary)
    val word = if (riwayah == Riwayah.Hafs) text?.verse(difference.ayah)?.text?.wordOf(difference) else null
    Box(Modifier.heightIn(min = 46.dp), Alignment.CenterStart) {
        if (word != null) QuranText(word, 25.sp, color, maxLines = 1) else Box(Modifier.size(72.dp, Space.s14).background(color, PillShape))
    }
}

@Composable
private fun StepPanel(difference: Difference, step: Int, count: Int, base: Riwayah, other: Riwayah, text: MushafText?, onStep: (Int) -> Unit) {
    Column(Modifier.widthIn(max = MaxWidth).fillMaxWidth().card(RoundedCornerShape(topStart = Radius.r32, topEnd = Radius.r32), colors.surfaceSheet, floating = true).bottomInset().padding(start = Space.s16, end = Space.s16, top = Space.s14, bottom = Space.s24)) {
        Row(Modifier.fillMaxWidth().padding(bottom = Space.s12), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            IconButton(Res.drawable.icon_alt_arrow_right_linear, str(Res.string.difference_previous), { onStep((step - 1).mod(count)) }, style = IconButtonStyle.Secondary, size = Size.s44)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s8), verticalAlignment = Alignment.CenterVertically) {
                    Dot(9.dp, if (difference.inWriting) colors.actionQiraah else colors.textPronunciation)
                    Label(if (difference.inWriting) str(Res.string.word_differs) else str(Res.string.sound_differs), type.titleM)
                }
                Label(str(Res.string.step_of, (step + 1).arabic(), count.arabic()), type.captionM, colors.textSecondary)
            }
            IconButton(Res.drawable.icon_alt_arrow_left_linear, str(Res.string.difference_next), { onStep((step + 1).mod(count)) }, style = IconButtonStyle.Secondary, size = Size.s44)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s10)) {
            WordPanel(difference, base, text, Modifier.weight(1f), colors.surfaceHero, colors.textOnHero, IconButtonStyle.White)
            WordPanel(difference, other, text, Modifier.weight(1f), colors.actionHighlightSolid, colors.textOnGold, IconButtonStyle.Ink)
        }
    }
}

@Composable
private fun WordPanel(difference: Difference, riwayah: Riwayah, text: MushafText?, modifier: Modifier, fill: Color, color: Color, button: IconButtonStyle) = Column(
    modifier.background(fill, RoundedCornerShape(Radius.r20)).padding(horizontal = Space.s14, vertical = Space.s10), horizontalAlignment = Alignment.CenterHorizontally,
) {
    val overlays = overlays
    val later = str(Res.string.sound_later)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label(riwayah.short, type.titleXs, color, Modifier.weight(1f))
        IconButton(Res.drawable.icon_play_bold, str(Res.string.listen_to, riwayah.fullName), { overlays.say(later) }, style = button, size = 36.dp, iconSize = 18.dp)
    }
    Box(Modifier.heightIn(min = 58.dp), Alignment.Center) {
        val word = if (riwayah == Riwayah.Hafs) text?.verse(difference.ayah)?.text?.wordOf(difference) else null
        if (word != null) QuranText(word, 28.sp, color) else Label(difference.reading(riwayah).name, type.titleM, color, align = TextAlign.Center, maxLines = 2)
    }
}
