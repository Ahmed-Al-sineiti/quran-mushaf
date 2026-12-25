package app.quran.mushaf.features.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quran.mushaf.data.Ayah
import app.quran.mushaf.data.Bookmark
import app.quran.mushaf.data.Juzs
import app.quran.mushaf.data.MushafText
import app.quran.mushaf.data.Opening
import app.quran.mushaf.data.PageLine
import app.quran.mushaf.data.Surahs
import app.quran.mushaf.data.UserData
import app.quran.mushaf.data.surah
import app.quran.mushaf.data.surahAt
import app.quran.mushaf.design.AppHeader
import app.quran.mushaf.design.Button
import app.quran.mushaf.design.CardShape
import app.quran.mushaf.design.CutAyah
import app.quran.mushaf.design.Divider
import app.quran.mushaf.design.IconButton
import app.quran.mushaf.design.IconButtonStyle
import app.quran.mushaf.design.JuzRow
import app.quran.mushaf.design.Label
import app.quran.mushaf.design.ListScreen
import app.quran.mushaf.design.SearchButton
import app.quran.mushaf.design.Size
import app.quran.mushaf.design.Space
import app.quran.mushaf.design.SurahName
import app.quran.mushaf.design.SurahRow
import app.quran.mushaf.design.Tabs
import app.quran.mushaf.design.arabic
import app.quran.mushaf.design.colors
import app.quran.mushaf.design.press
import app.quran.mushaf.design.str
import app.quran.mushaf.design.type
import app.quran.mushaf.resources.Res
import app.quran.mushaf.resources.ayah_marker
import app.quran.mushaf.resources.ayah_number
import app.quran.mushaf.resources.ayah_page
import app.quran.mushaf.resources.bookmarks
import app.quran.mushaf.resources.continue_reading
import app.quran.mushaf.resources.icon_close_linear
import app.quran.mushaf.resources.index
import app.quran.mushaf.resources.juzs
import app.quran.mushaf.resources.mark_remove
import app.quran.mushaf.resources.no_bookmarks
import app.quran.mushaf.resources.no_bookmarks_note
import app.quran.mushaf.resources.open_mushaf
import app.quran.mushaf.resources.ribbon_ayah
import app.quran.mushaf.resources.search_hint
import app.quran.mushaf.resources.surahs
import app.quran.mushaf.resources.the_page_number
import app.quran.mushaf.resources.whole_page
import org.jetbrains.compose.resources.painterResource

/** A4 */
@Composable
fun IndexScreen(firstTab: Int, user: UserData, text: MushafText?, onBack: () -> Unit, onSearch: () -> Unit, onOpen: (page: Int, ayah: Ayah?) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(firstTab) }
    val header = @Composable { AppHeader(str(Res.string.index), onBack = onBack) }
    ListScreen(header) {
        item {
            Column(Modifier.padding(bottom = Space.s6)) {
                SearchButton(str(Res.string.search_hint), onSearch)
                Tabs(listOf(str(Res.string.surahs), str(Res.string.juzs), str(Res.string.bookmarks)), tab, { tab = it }, Modifier.padding(top = Space.s12))
            }
        }
        when (tab) {
            0 -> {
                item { Continue(user, text, onOpen) }
                items(Surahs, key = { it.number }) { SurahRow(it) { onOpen(it.page, null) } }
            }
            1 -> items(Juzs, key = { "juz${it.number}" }) { juz -> JuzRow(juz, text?.verse(Ayah(juz.surah, juz.ayah))?.opening(4) ?: Opening.None) { onOpen(juz.page, null) } }
            else -> bookmarks(user, text, onBack, onOpen)
        }
    }
}

@Composable
private fun Continue(user: UserData, text: MushafText?, onOpen: (Int, Ayah?) -> Unit) = Row(
    Modifier.padding(top = Space.s8).fillMaxWidth().press(CardShape) { onOpen(user.page, null) }.background(colors.surfaceMuted).padding(horizontal = Space.s18, vertical = Space.s12),
    verticalAlignment = Alignment.CenterVertically,
) {
    Column(Modifier.weight(1f)) {
        Label(str(Res.string.continue_reading), type.captionM, colors.textSecondary)
        SurahName(surahAt(user.page).number, 27.sp, modifier = Modifier.padding(top = Space.s6))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val first = remember(text, user.page) { text?.ayatOf(user.page)?.first }
        if (first != null) Label(str(Res.string.ayah_number, first.number.arabic()), type.mushafM)
        Label(str(Res.string.the_page_number, user.page.arabic()), type.mushafM)
    }
}

private fun LazyListScope.bookmarks(user: UserData, text: MushafText?, onBack: () -> Unit, onOpen: (Int, Ayah?) -> Unit) {
    if (user.bookmarks.isEmpty()) {
        item { NoBookmarks(onBack) }
        return
    }
    val order = compareBy<Bookmark>({ it.page }, { it.ayah?.surah ?: 0 }, { it.ayah?.number ?: 0 })
    user.bookmarks.sortedWith(order).groupBy { mark -> mark.ayah?.surah ?: surahAt(mark.page).number }.forEach { (number, marks) ->
        item(key = "surah$number") { SurahName(number, 27.sp, modifier = Modifier.padding(top = Space.s10)) }
        items(marks) { mark -> BookmarkRow(mark, text, onRemove = { user.remove(mark) }) { onOpen(mark.page, mark.ayah) } }
    }
}

@Composable
private fun BookmarkRow(mark: Bookmark, text: MushafText?, onRemove: () -> Unit, onClick: () -> Unit) {
    val ayah = mark.ayah
    val first = remember(mark, text) { ayah ?: text?.page(mark.page)?.lines?.filterIsInstance<PageLine.Words>()?.first()?.words?.first()?.ayah }
    Row(Modifier.fillMaxWidth().heightIn(min = 76.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).press(onClick = onClick), Arrangement.spacedBy(Space.s14), Alignment.CenterVertically) {
            Box(Modifier.size(36.dp, 48.dp), Alignment.Center) {
                Image(painterResource(if (ayah != null) Res.drawable.ayah_marker else Res.drawable.ribbon_ayah), null, Modifier.size(if (ayah != null) 36.dp else 18.dp, if (ayah != null) 48.dp else 40.dp))
                if (ayah != null) Label(ayah.number.arabic(), type.captionS, colors.textOnGold)
            }
            Column(Modifier.weight(1f)) {
                val opening = first?.let { text?.verse(it)?.opening(5) } ?: Opening.None
                CutAyah(opening.text, false, opening.goesOn)
                Label(if (ayah != null) str(Res.string.ayah_page, ayah.number.arabic(), mark.page.arabic()) else str(Res.string.whole_page, mark.page.arabic()), type.mushafXs, colors.textSecondary)
            }
        }
        IconButton(Res.drawable.icon_close_linear, str(Res.string.mark_remove), onRemove, style = IconButtonStyle.Ghost, size = Size.s44, iconSize = 20.dp)
    }
    Divider()
}

@Composable
private fun NoBookmarks(onMushaf: () -> Unit) = Column(Modifier.fillMaxWidth().padding(top = 72.dp, start = Space.s24, end = Space.s24), horizontalAlignment = Alignment.CenterHorizontally) {
    Image(painterResource(Res.drawable.ayah_marker), null, Modifier.size(84.dp, 112.dp))
    Label(str(Res.string.no_bookmarks), type.headingM, modifier = Modifier.padding(top = Space.s22, bottom = Space.s8))
    Label(str(Res.string.no_bookmarks_note), type.bodyL, colors.textSecondary, align = TextAlign.Center)
    Button(str(Res.string.open_mushaf), onMushaf, Modifier.padding(top = Space.s24).fillMaxWidth())
}
