package app.quran.mushaf.features.hifz

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Juzs
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Opening
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.letters
import app.quran.mushaf.data.surah
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.JuzRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListScreen
import app.quran.mushaf.design.SearchField
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.SurahRow
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.juzs
import app.quran.mushaf.resources.place_nothing
import app.quran.mushaf.resources.search_juz
import app.quran.mushaf.resources.search_surah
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
    val openings = remember(text) { Juzs.map { text?.verse(Ayah(it.surah, it.ayah))?.opening(5) ?: Opening.None } }
    val surahs = if (wanted.isEmpty()) Surahs else Surahs.filter { it.number == number || wanted in letters(it.name) }
    // Memorising usually begins from the last juz.
    val juzs = Juzs.reversed().filter { wanted.isEmpty() || it.number == number || wanted in letters(openings[it.number - 1].text) }
    ListScreen({ AppHeader(title, onBack = onBack) }) {
        item {
            SearchField(query, { query = it }, if (tab == 0) str(Res.string.search_surah) else str(Res.string.search_juz))
            Tabs(listOf(str(Res.string.surahs), str(Res.string.juzs)), tab, { tab = it }, Modifier.padding(top = Space.s12, bottom = Space.s6))
            if (if (tab == 0) surahs.isEmpty() else juzs.isEmpty()) Label(str(Res.string.place_nothing), type.bodyL, colors.textSecondary, Modifier.padding(vertical = Space.s20))
        }
        if (tab == 0) items(surahs, key = { it.number }) { surah -> SurahRow(surah, arrow = true) { onSurah(surah.number) } }
        else items(juzs, key = { it.number }) { juz -> JuzRow(juz, openings[juz.number - 1], arrow = true) { onJuz(juz.number) } }
    }
}
