package app.quran.mushaf.features.hifz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Juzs
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.letters
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Chevron
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListScreen
import app.quran.mushaf.design.QuranText
import app.quran.mushaf.design.SearchField
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.SurahName
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.about
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.count
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.count_pages
import app.quran.mushaf.resources.juzs
import app.quran.mushaf.resources.place_nothing
import app.quran.mushaf.resources.search_juz
import app.quran.mushaf.resources.search_surah
import app.quran.mushaf.resources.starts_from
import app.quran.mushaf.resources.surahs
import app.quran.mushaf.resources.which_juz
import app.quran.mushaf.resources.which_juz_revise
import app.quran.mushaf.resources.which_surah
import app.quran.mushaf.resources.which_surah_revise

/** A13. A surah or a juz, to memorise or to revise. */
@Composable
fun ChoosePlaceScreen(revision: Boolean, text: MushafText?, onBack: () -> Unit, onSurah: (Int) -> Unit, onJuz: (Int) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val title = if (tab == 0) if (revision) str(Res.string.which_surah_revise) else str(Res.string.which_surah)
    else if (revision) str(Res.string.which_juz_revise) else str(Res.string.which_juz)
    val wanted = letters(query.trim())
    val number = query.trim().map { if (it in '٠'..'٩') '0' + (it - '٠') else it }.joinToString("").toIntOrNull()
    val openings = remember(text) { Juzs.map { text?.verse(Ayah(it.surah, it.ayah))?.opening(5).orEmpty() } }
    val surahs = if (wanted.isEmpty()) Surahs else Surahs.filter { it.number == number || wanted in letters(it.name) }
    // Memorising usually begins from the last juz.
    val juzs = Juzs.reversed().filter { wanted.isEmpty() || it.number == number || wanted in letters(openings[it.number - 1]) }
    ListScreen({ AppHeader(title, onBack = onBack) }) {
        item {
            SearchField(query, { query = it }, if (tab == 0) str(Res.string.search_surah) else str(Res.string.search_juz))
            Tabs(listOf(str(Res.string.surahs), str(Res.string.juzs)), tab, { tab = it }, Modifier.padding(top = Space.s12, bottom = Space.s6))
            if (if (tab == 0) surahs.isEmpty() else juzs.isEmpty()) Label(str(Res.string.place_nothing), type.bodyL, colors.textSecondary, Modifier.padding(vertical = Space.s20))
        }
        if (tab == 0) items(surahs, key = { it.number }) { surah ->
            Row(Modifier.fillMaxWidth().press { onSurah(surah.number) }.heightIn(min = Size.s72), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
                Label(surah.number.arabic(), type.bodyM, colors.textSecondary, Modifier.width(28.dp))
                Column(Modifier.weight(1f)) {
                    SurahName(surah.name, 18.sp)
                    Label(surah.about(), type.captionM, colors.textSecondary)
                }
                Label(count(Res.string.count_pages, surah.pageCount), type.bodyS, colors.textSecondary)
                Chevron()
            }
            Divider()
        } else items(juzs, key = { it.number }) { juz ->
            Row(Modifier.fillMaxWidth().press { onJuz(juz.number) }.heightIn(min = Size.s76), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
                Label(juz.number.arabic(), type.headingS, modifier = Modifier.width(28.dp))
                Column(Modifier.weight(1f)) {
                    QuranText(openings[juz.number - 1], maxLines = 1)
                    Label(str(Res.string.starts_from, surah(juz.surah).name, juz.ayah.arabic()), type.captionM, colors.textSecondary)
                }
                Chevron()
            }
            Divider()
        }
    }
}
