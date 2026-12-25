package app.quran.mushaf.features.ayah

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.app.QiraatTab
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Difference
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Readers
import app.quran.mushaf.data.Reading
import app.quran.mushaf.data.Riwayah
import app.quran.mushaf.data.TafsirReader
import app.quran.mushaf.data.Tafsirs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.difference
import app.quran.mushaf.data.differences
import app.quran.mushaf.data.reading
import app.quran.mushaf.data.surah
import app.quran.mushaf.data.wordOf
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.Radius
import app.quran.mushaf.design.SelectField
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.Tag
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.overlays
import app.quran.mushaf.design.place
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_number
import app.quran.mushaf.resources.compare_ayah
import app.quran.mushaf.resources.icon_arrow_left_linear
import app.quran.mushaf.resources.icon_arrow_right_linear
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.icon_transfer_horizontal_linear
import app.quran.mushaf.resources.listen_to
import app.quran.mushaf.resources.qiraat_later
import app.quran.mushaf.resources.sound_later
import app.quran.mushaf.resources.tab_qiraat
import app.quran.mushaf.resources.tafsir
import app.quran.mushaf.resources.word_ways
import app.quran.mushaf.resources.your_reading

/** B5. The tafsir of an ayah and its qiraat, in one place. [difference] is set when a coloured word was touched. */
@Composable
fun AyahSheet(
    first: Ayah,
    qiraat: Boolean,
    difference: Difference?,
    user: UserData,
    text: MushafText?,
    tafsirs: TafsirReader,
    onTafsirs: () -> Unit,
    onCompare: (Ayah) -> Unit,
) {
    var ayah by remember { mutableStateOf(first) }
    var tab by remember { mutableIntStateOf(if (qiraat) 1 else 0) }
    val tafsir = Tafsirs.first { it.id == user.tafsir }
    val page = tafsirPage(tafsirs, tafsir, ayah)
    val list = rememberLazyListState()
    LaunchedEffect(ayah, tafsir, tab) { list.scrollToItem(0) }
    // While the next words are being read, the buttons keep what they had.
    var ends by remember { mutableStateOf(ayah.number..ayah.number) }
    if (page != null) ends = page.first..page.last
    val note = page?.note.takeIf { tab == 0 }
    var covered by remember { mutableIntStateOf(0) }
    var bottom by remember { mutableFloatStateOf(0f) }
    if (note != null) {
        val overlays = overlays
        DisposableEffect(page) {
            overlays.inner = { page?.closeNote() }
            onDispose { overlays.inner = null }
        }
        // A number that the card would cover moves up over it.
        val room = with(LocalDensity.current) { Space.s24.toPx() }
        LaunchedEffect(note, covered) {
            val hidden = (page?.noteBottom ?: 0f) - (bottom - covered - room)
            if (covered > 0 && hidden > 0) list.animateScrollBy(hidden)
        }
    }
    val found = if (difference != null && ayah == first) listOf(difference) else differences(ayah)
    Sheet(ayah.place(), footer = {
        if (tab == 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s10)) {
                Move(ends.first - 1, ayah, Modifier.weight(1f)) { ayah = it }
                Move(ends.last + 1, ayah, Modifier.weight(1f)) { ayah = it }
            }
        } else {
            Button(str(Res.string.compare_ayah), { onCompare(ayah) }, Modifier.fillMaxWidth(), icon = Res.drawable.icon_transfer_horizontal_linear)
        }
    }, listState = list, over = {
        Box(Modifier.fillMaxWidth().onGloballyPositioned { bottom = it.positionInRoot().y + it.size.height }) {
            if (note != null) key(note) { NoteCard(note, user.tafsirSize, { covered = it }) { page?.closeNote() } }
        }
    }, list = {
        item { Tabs(listOf(str(Res.string.tafsir), str(Res.string.tab_qiraat)), tab, { tab = it }) }
        if (tab == 0) {
            item {
                SelectField(tafsir.name, tafsir.author, { page?.closeNote(); onTafsirs() }, Modifier.padding(top = Space.s14))
                if (page != null && page.layout.about.isNotEmpty()) SurahIntro(page, user.tafsirSize, Modifier.padding(top = Space.s12))
                QuranText(text?.verse(ayah)?.text.orEmpty(), 22.sp, colors.textQuote, Modifier.padding(horizontal = Space.s4, vertical = Space.s12))
            }
            tafsir(page, user.tafsirSize)
            if (note != null) item { Spacer(Modifier.height(with(LocalDensity.current) { covered.toDp() })) }
        } else {
            item { Column { QiraatTab(found, user.riwayah, text) } }
        }
    })
}

/** To the ayah before or after those that share this tafsir, without closing it. At an end of the surah its place stays empty. */
@Composable
private fun Move(number: Int, from: Ayah, modifier: Modifier, onMove: (Ayah) -> Unit) {
    val back = number < from.number
    if (number !in 1..surah(from.surah).ayat) return Spacer(modifier)
    Row(
        modifier.press(PillShape) { onMove(Ayah(from.surah, number)) }.background(colors.surfaceMuted).heightIn(min = Size.s56),
        Arrangement.spacedBy(Space.s8, Alignment.CenterHorizontally), Alignment.CenterVertically,
    ) {
        if (back) Icon(Res.drawable.icon_arrow_right_linear, 20.dp)
        Label(str(Res.string.ayah_number, number.arabic()), type.titleS)
        if (!back) Icon(Res.drawable.icon_arrow_left_linear, 20.dp)
    }
}

@Composable
private fun QiraatTab(found: List<Difference>, riwayah: Riwayah, text: MushafText?) {
    if (found.isEmpty()) {
        Label(str(Res.string.qiraat_later), type.bodyL, colors.textSecondary, Modifier.padding(horizontal = Space.s4, vertical = Space.s14))
        return
    }
    found.forEach { difference ->
        Label(str(Res.string.word_ways, difference.letters), type.bodyM, modifier = Modifier.padding(start = Space.s4, end = Space.s4, top = Space.s14, bottom = Space.s12))
        val mine = difference.reading(riwayah)
        Column(verticalArrangement = Arrangement.spacedBy(Space.s12)) {
            difference.readings.sortedByDescending { it == mine }.forEach { reading ->
                // The word itself is in the text of Hafs only. Other ways of writing it come with their own files.
                val word = if (reading == difference.reading(Riwayah.Hafs)) text?.verse(difference.ayah)?.text?.wordOf(difference) else null
                ReadingCard(reading, reading == mine, riwayah, word)
            }
        }
    }
}

@Composable
private fun ReadingCard(reading: Reading, mine: Boolean, riwayah: Riwayah, word: String?) {
    val overlays = overlays
    val later = str(Res.string.sound_later)
    val reader = Readers.first { riwayah in it.riwayat }.name
    Column(Modifier.fillMaxWidth().background(if (mine) colors.surfaceMuted else colors.surfaceSoft, RoundedCornerShape(Radius.r24)).padding(Space.s16)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s12), verticalAlignment = Alignment.CenterVertically) {
            IconButton(Res.drawable.icon_play_bold, str(Res.string.listen_to, reading.name), { overlays.say(later) }, style = if (mine) IconButtonStyle.Primary else IconButtonStyle.Track, iconSize = 22.dp)
            Column(Modifier.weight(1f)) {
                Label(reading.name, type.titleM)
                val now = str(Res.string.your_reading)
                Label(listOf(reading.note, if (mine) now else "").filter { it.isNotEmpty() }.joinToString(" · "), type.captionM, colors.textSecondary)
            }
            if (word != null) QuranText(word, 26.sp)
        }
        FlowRow(Modifier.padding(top = Space.s10), Arrangement.spacedBy(Space.s6), Arrangement.spacedBy(Space.s6)) {
            reading.readers.forEach { name ->
                val on = mine && name.startsWith(reader)
                Tag(name, if (on) colors.actionPrimary else colors.surfaceCard, if (on) colors.textOnPrimary else colors.textPrimary)
            }
        }
    }
}
