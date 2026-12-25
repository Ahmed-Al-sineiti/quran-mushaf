package app.quran.mushaf.features.listening

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.quran.mushaf.app.listen
import app.quran.mushaf.audio.Start
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.surah
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Icon
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.PillShape
import app.quran.mushaf.design.Sheet
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.from_page
import app.quran.mushaf.resources.from_surah
import app.quran.mushaf.resources.icon_play_bold
import app.quran.mushaf.resources.listen
import app.quran.mushaf.resources.listen_note
import app.quran.mushaf.resources.page_ayah
import app.quran.mushaf.resources.surah_first

/** B10 */
@Composable
fun ListenSheet(page: Int, text: MushafText?, onStart: (Ayah, Start) -> Unit) = Sheet(str(Res.string.listen)) {
    val first = remember(page, text) { text?.page(page)?.lines?.filterIsInstance<PageLine.Words>()?.first()?.words?.first()?.ayah } ?: Ayah(surahAt(page).number, 1)
    val start = Ayah(first.surah, 1)
    StartRow(str(Res.string.from_page), str(Res.string.page_ayah, page.arabic(), first.number.arabic())) { onStart(first, Start.Page) }
    Divider()
    StartRow(str(Res.string.from_surah), str(Res.string.surah_first, surah(first.surah).name)) { onStart(start, Start.Surah) }
    Label(str(Res.string.listen_note), type.bodyS, colors.textSecondary, Modifier.padding(top = Space.s10))
}

@Composable
private fun StartRow(title: String, note: String, onClick: () -> Unit) = Row(Modifier.fillMaxWidth().press(onClick = onClick).heightIn(min = 80.dp), Arrangement.spacedBy(Space.s16), Alignment.CenterVertically) {
    Box(Modifier.size(Size.s52).background(colors.actionPlay, PillShape), Alignment.Center) { Icon(Res.drawable.icon_play_bold, 24.dp, colors.textOnGold) }
    Column {
        Label(title, type.titleM)
        Label(note, type.mushafS, colors.textSecondary)
    }
}
